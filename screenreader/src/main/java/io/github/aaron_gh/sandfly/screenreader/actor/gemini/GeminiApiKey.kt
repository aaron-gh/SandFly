/*
 * Copyright 2026 Backtalk contributors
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

package io.github.aaron_gh.sandfly.screenreader.actor.gemini

import android.content.SharedPreferences

/**
 * The Gemini API key that Describe image and Describe screen send to Google.
 *
 * The user enters it in Automatic descriptions settings. A key built into the app from
 * local.properties is used only while the user has not entered one, so that developer builds keep
 * working.
 */
object GeminiApiKey {
  const val PREF_KEY = "pref_gemini_api_key"

  /** Where to get a key. */
  const val GET_KEY_URL = "https://aistudio.google.com/apikey"

  /** All user-entered keys in order, or an empty list. */
  @JvmStatic
  fun userKeys(prefs: SharedPreferences): List<String> = parseKeys(prefs.getString(PREF_KEY, null))

  /** The first key the user entered, or an empty string. */
  fun userKey(prefs: SharedPreferences): String = userKeys(prefs).firstOrNull().orEmpty()

  /** All user-entered keys formatted one per line for editing. */
  fun rawUserKeys(prefs: SharedPreferences): String = userKeys(prefs).joinToString("\n")

  /** Saves a single [key] (cleaning line breaks and invisible characters), or removes it when blank. */
  fun setUserKey(prefs: SharedPreferences, key: String) {
    val cleaned = clean(key)
    if (cleaned.isEmpty()) {
      prefs.edit().remove(PREF_KEY).apply()
    } else {
      prefs.edit().putString(PREF_KEY, cleaned).apply()
    }
  }

  /** Saves [keys] one per line, or removes the preference when none are non-blank. */
  fun setUserKeys(prefs: SharedPreferences, keys: List<String>) {
    val joined = joinKeys(keys)
    if (joined.isEmpty()) {
      prefs.edit().remove(PREF_KEY).apply()
    } else {
      prefs.edit().putString(PREF_KEY, joined).apply()
    }
  }

  /**
   * Parses one or more API keys stored one per line. Each line is cleaned with [clean]; blank lines
   * and duplicates are dropped while preserving order. Commas and semicolons are left intact so
   * existing single-key values containing them keep working.
   */
  @JvmStatic
  fun parseKeys(raw: String?): List<String> {
    if (raw.isNullOrBlank()) return emptyList()
    return raw.split('\n').map { clean(it) }.filter { it.isNotEmpty() }.distinct()
  }

  /** Normalizes [keys] into newline-separated storage form. */
  @JvmStatic
  fun joinKeys(keys: List<String>): String =
    keys.map { clean(it) }.filter { it.isNotEmpty() }.distinct().joinToString("\n")

  /** Normalizes one or more keys into newline-separated storage form. */
  @JvmStatic
  fun cleanKeys(raw: String?): String = parseKeys(raw).joinToString("\n")

  /**
   * An API key without the spaces, line breaks and invisible characters a paste can bring along. Keys
   * of all these services are printable ASCII, and a request header with anything else fails with
   * IllegalArgumentException before it is sent.
   */
  @JvmStatic
  fun clean(key: String?): String = key.orEmpty().filter { it in '!'..'~' }

  /** All keys to use: the user's, or else [builtInKey], which may be empty. */
  @JvmStatic
  fun effectiveKeys(prefs: SharedPreferences, builtInKey: String): List<String> =
    userKeys(prefs).ifEmpty { parseKeys(builtInKey) }

  /** The primary key to use: the user's first key, or else the [builtInKey], which may be empty. */
  @JvmStatic
  fun effectiveKey(prefs: SharedPreferences, builtInKey: String): String =
    effectiveKeys(prefs, builtInKey).firstOrNull().orEmpty()
}
