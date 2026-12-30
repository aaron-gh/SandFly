/*
 * Copyright 2026 SandFly contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License. You may obtain a copy of
 * the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations under
 * the License.
 */

package io.github.aaron_gh.sandfly.utils.output

import android.content.Context
import android.text.SpannableString
import android.text.Spanned
import android.text.style.LocaleSpan
import androidx.core.content.edit
import java.util.Locale
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Keyboard echo marked as being in the language of SandFly's keyboard in use. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class KeyboardLanguageMarkTest {
  private val keyboard = Any()
  private val english = Locale.forLanguageTag("en-GB")
  private val spanish = Locale.forLanguageTag("es-MX")
  private val prefs =
    RuntimeEnvironment.getApplication()
      .getSharedPreferences("keyboard_language", Context.MODE_PRIVATE)

  @Before
  fun setUp() {
    prefs.edit { putString(LanguageVoices.PREF_LANGUAGES, "en-GB,es-MX") }
    LanguageVoices.read(prefs)
    LanguageSwitch.setVoiceLanguage(english)
  }

  @After
  fun tearDown() {
    LanguageSwitch.clearKeyboardLanguage(keyboard)
    prefs.edit { clear() }
    LanguageVoices.read(prefs)
    LanguageSwitch.setVoiceLanguage(Locale.getDefault())
  }

  private fun marks(text: CharSequence?): List<String> {
    if (text !is Spanned) return emptyList()
    return text.getSpans(0, text.length, LocaleSpan::class.java).map {
      text.subSequence(text.getSpanStart(it), text.getSpanEnd(it)).toString() +
        "=" +
        it.locale!!.toLanguageTag()
    }
  }

  @Test
  fun withoutAKeyboardLanguage_textIsUnchanged() {
    assertSame("hola", LanguageSwitch.markKeyboardLanguage("hola"))
    assertNull(LanguageSwitch.markKeyboardLanguage(null))
  }

  @Test
  fun anAddedLanguage_marksTheTextWithItsAddedForm() {
    LanguageSwitch.setKeyboardLanguage(keyboard, Locale.forLanguageTag("es-ES"))
    assertEquals(listOf("hola=es-MX"), marks(LanguageSwitch.markKeyboardLanguage("hola")))
  }

  @Test
  fun theVoiceLanguage_leavesTheTextUnmarked() {
    LanguageSwitch.setKeyboardLanguage(keyboard, Locale.US)
    assertSame("hello", LanguageSwitch.markKeyboardLanguage("hello"))
  }

  @Test
  fun aLanguageNotAdded_leavesTheTextUnmarked() {
    LanguageSwitch.setKeyboardLanguage(keyboard, Locale.GERMANY)
    assertSame("hallo", LanguageSwitch.markKeyboardLanguage("hallo"))
  }

  @Test
  fun anAppsMarkIsKept() {
    LanguageSwitch.setKeyboardLanguage(keyboard, Locale.forLanguageTag("es-ES"))
    val text = SpannableString("hola bonjour")
    text.setSpan(LocaleSpan(Locale.FRANCE), 5, 12, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    assertEquals(
      listOf("bonjour=fr-FR", "hola =es-MX"),
      marks(LanguageSwitch.markKeyboardLanguage(text)).sorted(),
    )
  }

  @Test
  fun onlyTheKeyboardThatSetTheLanguageClearsIt() {
    val other = Any()
    LanguageSwitch.setKeyboardLanguage(keyboard, Locale.forLanguageTag("es-ES"))
    LanguageSwitch.clearKeyboardLanguage(other)
    assertEquals(listOf("hola=es-MX"), marks(LanguageSwitch.markKeyboardLanguage("hola")))
    LanguageSwitch.clearKeyboardLanguage(keyboard)
    assertSame("hola", LanguageSwitch.markKeyboardLanguage("hola"))
  }

  @Test
  fun keyboardLanguageToMark_comparesLanguageCodes() {
    val added = listOf(english, spanish)
    assertEquals(
      spanish,
      LanguageSwitch.keyboardLanguageToMark(Locale.forLanguageTag("spa"), english, added),
    )
    assertNull(LanguageSwitch.keyboardLanguageToMark(Locale.forLanguageTag("eng"), english, added))
    assertNull(LanguageSwitch.keyboardLanguageToMark(Locale.ROOT, english, added))
  }
}
