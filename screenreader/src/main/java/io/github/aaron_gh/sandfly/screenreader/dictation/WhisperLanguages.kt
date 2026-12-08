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

package io.github.aaron_gh.sandfly.screenreader.dictation

import java.util.Locale

/** Languages by the codes Whisper takes, and which one Whisper transcribes in. */
object WhisperLanguages {
  /** [locale]'s language as Whisper takes it. */
  fun code(locale: Locale): String =
    when (val code = locale.language) {
      "iw" -> "he"
      "in" -> "id"
      "ji" -> "yi"
      "fil" -> "tl"
      "nb" -> "no"
      "jv" -> "jw"
      else -> code
    }

  /**
   * The languages Whisper detects the speech's language among: Dictation languages, [languages] as
   * stored, by Whisper's codes, when there are two or more of them, else none.
   */
  fun candidates(languages: Set<String>): List<String> {
    val codes = languages.map { code(Locale.forLanguageTag(it)) }.distinct().sorted()
    return if (codes.size >= 2) codes else emptyList()
  }

  /**
   * The most probable of [languages] by [probabilities], in the same order, where a negative one is
   * a language the model doesn't know; null when it knows none of them.
   */
  fun mostProbable(languages: List<String>, probabilities: FloatArray): String? =
    languages.indices
      .filter { it < probabilities.size && probabilities[it] >= 0f }
      .maxByOrNull { probabilities[it] }
      ?.let { languages[it] }
}
