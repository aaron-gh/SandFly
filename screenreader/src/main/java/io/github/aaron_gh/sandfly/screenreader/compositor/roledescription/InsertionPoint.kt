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

package io.github.aaron_gh.sandfly.screenreader.compositor.roledescription

import android.content.Context
import android.content.SharedPreferences
import android.text.TextUtils
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils
import io.github.aaron_gh.sandfly.utils.output.SpeechCleanupUtils

/**
 * The cursor position in a text field, spoken when the field has input focus and gets
 * accessibility focus, and when the field is activated: "Insertion point at start", "Insertion
 * point at end" or "Insertion point before" the word or character after the cursor.
 */
object InsertionPoint {
  /** Whether the insertion point is spoken. Off by default. */
  const val PREF_SPEAK = "pref_speak_insertion_point"

  /** The longest word spoken after "Insertion point before". */
  private const val MAX_WORD_LENGTH = 64

  @JvmStatic fun isSpoken(prefs: SharedPreferences): Boolean = prefs.getBoolean(PREF_SPEAK, false)

  /**
   * The cursor position in [node]. A password field gives the character number instead of the
   * character. Empty when the field doesn't report its cursor and has text.
   */
  @JvmStatic
  fun describe(context: Context, node: AccessibilityNodeInfoCompat): CharSequence {
    val text = node.text
    val hintText = node.hintText
    // Some fields give their placeholder as their text without marking it as hint text.
    if (
      TextUtils.isEmpty(text) ||
        node.isShowingHintText ||
        (!TextUtils.isEmpty(hintText) && TextUtils.equals(text, hintText))
    ) {
      return context.getString(R.string.value_insertion_point_at_start)
    }
    val start = node.textSelectionStart
    val end = node.textSelectionEnd
    if (start < 0 || end < 0) {
      // A field without the set selection action is empty; its text is a placeholder.
      return if (AccessibilityNodeInfoUtils.isEmptyEditTextRegardlessOfHint(node)) {
        context.getString(R.string.value_insertion_point_at_start)
      } else {
        ""
      }
    }
    val length = text!!.length
    val offset = end.coerceIn(0, length)
    if (offset == 0) {
      return context.getString(R.string.value_insertion_point_at_start)
    }
    if (offset == length) {
      return context.getString(R.string.value_insertion_point_at_end)
    }
    if (node.isPassword) {
      return context.getString(R.string.template_insertion_point_at_character, offset + 1, length)
    }
    val target = targetAt(context, text, offset)
    return if (TextUtils.isEmpty(target)) {
      ""
    } else {
      context.getString(R.string.template_insertion_point_before, target)
    }
  }

  /** The word starting at [offset], or else the character at [offset], as spoken. */
  private fun targetAt(context: Context, text: CharSequence, offset: Int): CharSequence {
    if (
      Character.isLetterOrDigit(text[offset]) && !Character.isLetterOrDigit(text[offset - 1])
    ) {
      var wordEnd = offset + 1
      val limit = minOf(text.length, offset + MAX_WORD_LENGTH)
      while (wordEnd < limit && Character.isLetterOrDigit(text[wordEnd])) {
        wordEnd++
      }
      return text.subSequence(offset, wordEnd)
    }
    val codePoint = Character.codePointAt(text, offset)
    val raw = text.subSequence(offset, minOf(text.length, offset + Character.charCount(codePoint)))
    val cleaned = SpeechCleanupUtils.cleanUp(context, raw)
    return if (TextUtils.isEmpty(cleaned)) raw else cleaned
  }
}
