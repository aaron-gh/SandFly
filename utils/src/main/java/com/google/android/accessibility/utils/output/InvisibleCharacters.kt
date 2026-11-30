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

package com.google.android.accessibility.utils.output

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
