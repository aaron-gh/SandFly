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
package io.github.aaron_gh.sandfly.screenreader.keyboard

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.keyboard.words.WordLanguage
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Report #1123: proofreading was in the keyboard's language whatever Spell checker language was. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SpellCheckLanguageTest {
  private lateinit var context: Context
  private lateinit var prefs: SharedPreferences

  @Before
  fun setUp() {
    context = RuntimeEnvironment.getApplication()
    prefs = SharedPreferencesUtils.getSharedPreferences(context)
    prefs.edit { clear() }
  }

  private fun set(key: Int, value: String) {
    prefs.edit { putString(context.getString(key), value) }
  }

  private fun chosen(): WordLanguage? = SpellingSettings.chosenLanguage(context, prefs)

  @Test
  fun noLanguageSet_isNone() {
    assertNull(chosen())
    set(R.string.pref_sandfly_keyboard_spell_language_key, "word_list")
    set(R.string.pref_sandfly_keyboard_word_language_key, "system")
    assertNull(chosen())
    assertNull(SandFlySpelling.Proofreading(context).language())
  }

  @Test
  fun spellCheckerLanguage_isChosen() {
    set(R.string.pref_sandfly_keyboard_word_language_key, "fr")
    set(R.string.pref_sandfly_keyboard_spell_language_key, "en_gb")
    assertEquals(WordLanguage.EN_GB, chosen())
    assertEquals(Locale.UK, SandFlySpelling.Proofreading(context).language())
  }

  @Test
  fun wordListLanguage_isChosenWhereSpellCheckerLanguageFollowsIt() {
    set(R.string.pref_sandfly_keyboard_spell_language_key, "word_list")
    set(R.string.pref_sandfly_keyboard_word_language_key, "de")
    assertEquals(WordLanguage.DE, SpellingSettings.chosenLanguage(context, prefs) { true })
  }

  /**
   * Without a physical keyboard the Word list language isn't shown, but keyboard language switching
   * can have set it: checks are in the keyboard's or Android's spell checker settings' language.
   */
  @Test
  fun wordListLanguage_isNotChosenWhereNotShown() {
    set(R.string.pref_sandfly_keyboard_spell_language_key, "word_list")
    set(R.string.pref_sandfly_keyboard_word_language_key, "en_us")
    assertNull(SpellingSettings.chosenLanguage(context, prefs) { false })
    // Robolectric has no physical keyboard.
    assertNull(chosen())
    assertNull(SandFlySpelling.Proofreading(context).language())
  }

  @Test
  fun spellCheckerLanguage_isChosenWithoutPhysicalKeyboard() {
    set(R.string.pref_sandfly_keyboard_word_language_key, "en_us")
    set(R.string.pref_sandfly_keyboard_spell_language_key, "en_gb")
    var asked = false
    val chosen =
      SpellingSettings.chosenLanguage(context, prefs) {
        asked = true
        false
      }
    assertEquals(WordLanguage.EN_GB, chosen)
    assertFalse(asked)
  }

  @Test
  fun spellCheckerOff_choosesNone() {
    set(R.string.pref_sandfly_keyboard_spell_language_key, "en_us")
    set(R.string.pref_sandfly_keyboard_spell_checker_key, "off")
    assertNull(chosen())
  }

  /**
   * Report R1252: with the system in Romanian, which has no word list, and the braille keyboard's
   * table in English, the downloaded dictionary checked in no language. It follows the keyboard's
   * language, with the Spell checker language where it is of that language.
   */
  @Test
  fun dictionaryChecks_followTheKeyboardsLanguage() {
    val system = Locale.getDefault()
    Locale.setDefault(Locale.forLanguageTag("ro-RO"))
    try {
      assertNull(SandFlySpelling.languages(context, prefs, null))
      assertEquals(
        WordLanguage.EN_US to WordLanguage.EN_US,
        SandFlySpelling.languages(context, prefs, Locale.ENGLISH),
      )
      assertNull(SandFlySpelling.languages(context, prefs, Locale.forLanguageTag("ro")))

      set(R.string.pref_sandfly_keyboard_spell_language_key, "en_gb")
      assertEquals(
        WordLanguage.EN_US to WordLanguage.EN_GB,
        SandFlySpelling.languages(context, prefs, Locale.ENGLISH),
      )
      assertEquals(
        WordLanguage.DE to WordLanguage.DE,
        SandFlySpelling.languages(context, prefs, Locale.GERMAN),
      )
      // Without the keyboard's language, as before.
      assertNull(SandFlySpelling.languages(context, prefs, null))
      set(R.string.pref_sandfly_keyboard_word_language_key, "en_us")
      assertEquals(
        WordLanguage.EN_US to WordLanguage.EN_GB,
        SandFlySpelling.languages(context, prefs, null),
      )
    } finally {
      Locale.setDefault(system)
    }
  }
}
