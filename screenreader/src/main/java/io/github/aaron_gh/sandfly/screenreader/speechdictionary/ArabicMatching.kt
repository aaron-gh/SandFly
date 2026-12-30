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

package io.github.aaron_gh.sandfly.screenreader.speechdictionary

/**
 * Arabic text as the speech dictionary matches it with Ignore Arabic diacritics and letter forms
 * on: without diacritics (tashkeel, U+064B to U+0652, and the superscript alef U+0670) or tatweel
 * (U+0640), with أ إ آ ٱ as ا and ى as ي. Other text is left as it is.
 */
internal object ArabicMatching {

  /**
   * [text] normalized, with, for each of its characters, the index in the original text of the
   * character it came from. [starts] is null when normalizing changed nothing.
   */
  class Normalized(val text: String, private val original: Int, private val starts: IntArray?) {
    /** Where the normalized [start] is in the original text. */
    fun originalStart(start: Int): Int = starts?.get(start) ?: start

    /**
     * Where the normalized [end] is in the original text. Removed characters right after the last
     * character, such as its diacritics, are within it.
     */
    fun originalEnd(end: Int): Int =
      when {
        starts == null -> end
        end >= text.length -> original
        else -> starts[end]
      }
  }

  /** Whether [text] has a character of the Arabic block. */
  fun hasArabic(text: CharSequence): Boolean = text.any { it in '؀'..'ۿ' }

  /** [text] normalized, with where each of its characters was. */
  fun normalize(text: String): Normalized {
    // Most speech has no character that changes.
    if (text.none { removed(it, null) || it != letter(it) || it in 'ٓ'..'ٕ' }) {
      return Normalized(text, text.length, null)
    }
    val out = StringBuilder(text.length)
    val starts = IntArray(text.length)
    var kept: Char? = null
    for ((i, c) in text.withIndex()) {
      if (removed(c, kept)) continue
      starts[out.length] = i
      kept = letter(c)
      out.append(kept)
    }
    return Normalized(out.toString(), text.length, starts.copyOf(out.length))
  }

  /** [text] normalized. */
  fun normalized(text: String): String = normalize(text).text

  /**
   * Whether [c] is left out after the character [before]: diacritics and tatweel, and the madda
   * and hamza marks (U+0653 to U+0655) after alef, which make أ إ آ when text is decomposed.
   */
  private fun removed(c: Char, before: Char?): Boolean =
    c in 'ً'..'ْ' ||
      c == 'ٰ' ||
      c == 'ـ' ||
      (c in 'ٓ'..'ٕ' && before == 'ا')

  /** [c] with its alef and ya forms made one letter. */
  private fun letter(c: Char): Char =
    when (c) {
      'آ', 'أ', 'إ', 'ٱ' -> 'ا'
      'ى' -> 'ي'
      else -> c
    }
}
