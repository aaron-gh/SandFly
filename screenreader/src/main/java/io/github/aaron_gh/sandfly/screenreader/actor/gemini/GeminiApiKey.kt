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

  /** Saves [key] (which may contain multiple keys separated by newlines or commas), or removes it when blank. */
  fun setUserKey(prefs: SharedPreferences, key: String) {
    val cleaned = cleanKeys(key)
    if (cleaned.isEmpty()) {
      prefs.edit().remove(PREF_KEY).apply()
    } else {
      prefs.edit().putString(PREF_KEY, cleaned).apply()
    }
    ApiKeyPool.clearScope(AiProvider.GEMINI.id)
  }

  /**
   * Parses one or more API keys. Commas and semicolons always separate keys. Newlines or spaces
   * separate keys when every part looks like a complete key (at least [MIN_MULTI_KEY_LENGTH]
   * characters); shorter wrapped fragments are joined into a single key so line-wrapped pastes keep
   * working.
   */
  @JvmStatic
  fun parseKeys(raw: String?): List<String> {
    if (raw.isNullOrBlank()) return emptyList()
    if (raw.any { it == ',' || it == ';' }) {
      return raw
        .split(EXPLICIT_SEPARATORS)
        .map { clean(it) }
        .filter { it.isNotEmpty() }
        .distinct()
    }
    val parts = raw.trim().split(WHITESPACE_SEPARATORS).map { clean(it) }.filter { it.isNotEmpty() }
    if (parts.size > 1 && parts.all { it.length >= MIN_MULTI_KEY_LENGTH }) {
      return parts.distinct()
    }
    val single = clean(raw)
    return if (single.isEmpty()) emptyList() else listOf(single)
  }

  /** Normalizes one or more keys into newline-separated storage form. */
  @JvmStatic
  fun cleanKeys(raw: String?): String = parseKeys(raw).joinToString("\n")

  private const val MIN_MULTI_KEY_LENGTH = 12
  private val EXPLICIT_SEPARATORS = Regex("[,;\\r\\n]+")
  private val WHITESPACE_SEPARATORS = Regex("\\s+")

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
