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
}
