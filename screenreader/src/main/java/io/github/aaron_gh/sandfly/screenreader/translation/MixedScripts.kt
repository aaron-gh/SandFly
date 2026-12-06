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

package io.github.aaron_gh.sandfly.screenreader.translation

import java.lang.Character.UnicodeScript

/**
 * Text with letters in more than one script, such as an item's English text followed by its role
 * and position in the device's language. Language identification can give the language of the
 * shorter part, so the text is identified again by the script most of its letters are in.
 */
internal object MixedScripts {
  /**
   * [text] with the letters of every other script left out, when its letters are in more than one
   * script and one of them has more than half of them; otherwise null. Han, kana and Hangul count
   * as one script, since Japanese and Korean text mixes them.
   */
  fun majorityScriptText(text: String): String? {
    val counts = HashMap<UnicodeScript, Int>()
    var letters = 0
    forEachLetter(text) { script ->
      counts[script] = (counts[script] ?: 0) + 1
      letters++
    }
    if (counts.size < 2) return null
    val (majority, count) = counts.maxBy { it.value }
    if (count * 2 <= letters) return null
    val kept = StringBuilder(text.length)
    var i = 0
    while (i < text.length) {
      val codePoint = text.codePointAt(i)
      val script = scriptOfLetter(codePoint)
      if (script == null || script == majority) kept.appendCodePoint(codePoint) else kept.append(' ')
      i += Character.charCount(codePoint)
    }
    return kept.toString().replace(WHITESPACE, " ").trim().ifEmpty { null }
  }

  private inline fun forEachLetter(text: String, action: (UnicodeScript) -> Unit) {
    var i = 0
    while (i < text.length) {
      val codePoint = text.codePointAt(i)
      scriptOfLetter(codePoint)?.let(action)
      i += Character.charCount(codePoint)
    }
  }

  /** The script of [codePoint] if it is a letter of one script, or null. */
  private fun scriptOfLetter(codePoint: Int): UnicodeScript? {
    if (!Character.isLetter(codePoint)) return null
    return when (val script = UnicodeScript.of(codePoint)) {
      UnicodeScript.COMMON,
      UnicodeScript.INHERITED,
      UnicodeScript.UNKNOWN -> null
      UnicodeScript.HIRAGANA,
      UnicodeScript.KATAKANA,
      UnicodeScript.BOPOMOFO,
      UnicodeScript.HANGUL -> UnicodeScript.HAN
      else -> script
    }
  }

  private val WHITESPACE = Regex("\\s+")
}
