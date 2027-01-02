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

package io.github.aaron_gh.sandfly.utils.output

import android.text.SpannableStringBuilder
import android.text.Spanned

/**
 * SandFly: Removes characters inside words that are never shown or said: soft hyphens, which mark
 * where a word may be hyphenated, and the word joiners U+2060 and U+FEFF. Speech engines such as
 * eSpeak NG and RHVoice split a word at them, so "ko\u00ADrzystać" was said as two words.
 */
object InvisibleCharacters {

  @JvmStatic
  fun isInvisible(c: Char): Boolean = c == '\u00AD' || c == '\u2060' || c == '\uFEFF'

  /**
   * Whether [c] is a mark with no glyph and nothing to say that only sets the direction of the text
   * around it or whether a line may break there: the direction marks U+200E, U+200F and U+061C, the
   * embeddings and overrides U+202A to U+202E, the isolates U+2066 to U+2069, the zero width space
   * U+200B and the word joiners U+2060 and U+FEFF. Apps put them around names and messages. Moving
   * by character passes over them. Soft hyphens, which show at the end of a line, the joiners
   * U+200C and U+200D, which change the letters or emoji around them, and the invisible math
   * operators U+2061 to U+2064 aren't marks.
   */
  @JvmStatic
  fun isDirectionOrBreakMark(c: Char): Boolean =
    c == '\u200B' ||
      c == '\u200E' ||
      c == '\u200F' ||
      c == '\u061C' ||
      c in '\u202A'..'\u202E' ||
      c in '\u2066'..'\u2069' ||
      c == '\u2060' ||
      c == '\uFEFF'

  /** Whether [text] from [start] to [end] has only [isDirectionOrBreakMark] characters. */
  @JvmStatic
  fun hasOnlyDirectionOrBreakMarks(text: CharSequence, start: Int, end: Int): Boolean =
    start < end && (start until end).all { isDirectionOrBreakMark(text[it]) }

  /**
   * Returns [text] without its invisible characters, or null when it has none, or nothing else, so
   * that a soft hyphen on its own, such as one read by character, keeps its name. Spans keep their
   * place in the text around them.
   */
  @JvmStatic
  fun strip(text: CharSequence): CharSequence? {
    if (text.none(::isInvisible) || text.all(::isInvisible)) return null
    if (text is Spanned) {
      val builder = SpannableStringBuilder(text)
      // From the end, so that earlier positions stay where they were.
      for (i in builder.length - 1 downTo 0) {
        if (isInvisible(builder[i])) builder.delete(i, i + 1)
      }
      return builder
    }
    return text.filterNot(::isInvisible).toString()
  }
}
