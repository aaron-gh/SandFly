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
package com.google.android.accessibility.talkback.keyboard

import android.content.Context
import android.content.SharedPreferences
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.talkback.keyboard.words.WordLanguage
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

  /** The Spell checker language: the setting's, else the [wordListLanguage]. */
  @JvmStatic
  fun language(context: Context, prefs: SharedPreferences): WordLanguage? {
    val value =
      prefs.getString(context.getString(R.string.pref_sandfly_keyboard_spell_language_key), null)
    return WordLanguage.fromCode(value) ?: wordListLanguage(context, prefs)
  }
}
