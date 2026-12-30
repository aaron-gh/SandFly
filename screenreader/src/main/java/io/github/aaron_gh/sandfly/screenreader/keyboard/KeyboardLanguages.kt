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
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.keyboard.words.WordLanguage

/**
 * The Keyboard languages of the SandFly keyboard: the word list languages that Ctrl + Space and the
 * Next and Previous keyboard language commands switch between. The language in use is the Word list
 * language setting, which the spell checker follows unless it has a language of its own.
 */
object KeyboardLanguages {
  /** The languages chosen in Keyboard languages, in the order of the setting's list. */
  @JvmStatic
  fun chosen(context: Context, prefs: SharedPreferences): List<WordLanguage> =
    chosen(prefs.getStringSet(context.getString(R.string.pref_sandfly_keyboard_languages_key), null))

  /** The languages of the codes [codes], in the order of [WordLanguage]; unknown codes are left out. */
  fun chosen(codes: Set<String>?): List<WordLanguage> {
    if (codes.isNullOrEmpty()) return emptyList()
    return WordLanguage.entries.filter { it.code in codes }
  }

  /** Whether two or more languages are chosen, so that the keyboard switches between them. */
  @JvmStatic
  fun switches(context: Context, prefs: SharedPreferences): Boolean =
    chosen(context, prefs).size >= 2

  /**
   * The language after [current] among [chosen], or with [next] false the one before it, wrapping
   * around; the first, or the last, where [current] isn't chosen. Null with fewer than two chosen.
   */
  fun step(chosen: List<WordLanguage>, current: WordLanguage?, next: Boolean): WordLanguage? {
    if (chosen.size < 2) return null
    val index = chosen.indexOf(current)
    if (index < 0) return if (next) chosen.first() else chosen.last()
    return chosen[(index + if (next) 1 else chosen.size - 1) % chosen.size]
  }

  /**
   * Makes the next or previous chosen language the Word list language. Returns it, or null with
   * fewer than two chosen.
   */
  @JvmStatic
  fun switchLanguage(context: Context, prefs: SharedPreferences, next: Boolean): WordLanguage? {
    val language =
      step(chosen(context, prefs), SpellingSettings.wordListLanguage(context, prefs), next)
        ?: return null
    setCurrent(context, prefs, language)
    return language
  }

  /**
   * The language the keyboard types in, which keyboard echo is said in: the Word list language
   * where it is one of the chosen Keyboard languages, else null.
   */
  @JvmStatic
  fun typingLanguage(context: Context, prefs: SharedPreferences): WordLanguage? {
    val current = SpellingSettings.wordListLanguage(context, prefs) ?: return null
    return current.takeIf { it in chosen(context, prefs) }
  }

  /** Makes [language] the Word list language. */
  @JvmStatic
  fun setCurrent(context: Context, prefs: SharedPreferences, language: WordLanguage) {
    prefs
      .edit()
      .putString(context.getString(R.string.pref_sandfly_keyboard_word_language_key), language.code)
      .apply()
  }
}
