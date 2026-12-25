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
import androidx.annotation.VisibleForTesting
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.keyboard.words.WordLanguage
import io.github.aaron_gh.sandfly.utils.monitor.InputDeviceMonitor
import java.util.Locale

/** The word list and spell checker settings of the SandFly keyboard. */
object SpellingSettings {
  /** What checks spelling: the values of the Spell checker setting. */
  enum class Checker(val value: String) {
    /** Android's spell checker, such as Gboard's. */
    SYSTEM("system"),
    /** The downloaded Hunspell dictionary ([SpellDictionaries]). */
    DICTIONARY("dictionary"),
    OFF("off"),
  }

  /** The Word list language: the setting's, else the system's, or null if none has a list. */
  @JvmStatic
  fun wordListLanguage(context: Context, prefs: SharedPreferences): WordLanguage? {
    val value =
      prefs.getString(context.getString(R.string.pref_sandfly_keyboard_word_language_key), null)
    return WordLanguage.fromCode(value) ?: WordLanguage.forLocale(Locale.getDefault())
  }

  @JvmStatic
  fun checker(context: Context, prefs: SharedPreferences): Checker {
    val value =
      prefs.getString(
        context.getString(R.string.pref_sandfly_keyboard_spell_checker_key),
        context.getString(R.string.pref_sandfly_keyboard_spell_checker_default),
      )
    return Checker.entries.firstOrNull { it.value == value } ?: Checker.SYSTEM
  }

  /**
   * The language chosen for spell checking: the Spell checker language, else the Word list
   * language, where one is set rather than following the system's; null where neither is or Spell
   * checker is Off. Proofreading checks in it in place of the keyboard's language. The Word list
   * language counts only while a physical keyboard is connected, as the setting is shown only then;
   * keyboard language switching can set it.
   */
  @JvmStatic
  fun chosenLanguage(context: Context, prefs: SharedPreferences): WordLanguage? =
    chosenLanguage(context, prefs) { InputDeviceMonitor(context).hasPhysicalKeyboard() }

  /** As [chosenLanguage], with [wordListShown] telling whether the Word list language is shown. */
  @VisibleForTesting
  internal fun chosenLanguage(
    context: Context,
    prefs: SharedPreferences,
    wordListShown: () -> Boolean,
  ): WordLanguage? {
    if (checker(context, prefs) == Checker.OFF) return null
    val spell =
      prefs.getString(context.getString(R.string.pref_sandfly_keyboard_spell_language_key), null)
    WordLanguage.fromCode(spell)?.let { return it }
    val list =
      prefs.getString(context.getString(R.string.pref_sandfly_keyboard_word_language_key), null)
    return WordLanguage.fromCode(list)?.takeIf { wordListShown() }
  }

  /** The Spell checker language: the setting's, else the [wordListLanguage]. */
  @JvmStatic
  fun language(context: Context, prefs: SharedPreferences): WordLanguage? {
    val value =
      prefs.getString(context.getString(R.string.pref_sandfly_keyboard_spell_language_key), null)
    return WordLanguage.fromCode(value) ?: wordListLanguage(context, prefs)
  }
}
