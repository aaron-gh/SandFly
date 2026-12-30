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
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.ExtractedTextRequest
import android.view.inputmethod.InputConnection
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils

/**
 * The Abbreviations list ([Abbreviations]) on the on-screen braille keyboard: after the space or new
 * line that the keyboard types, an abbreviation before it, in the text that the braille was
 * translated to, is replaced by its text. Delete right after puts it back. The UEB contractions of
 * the SandFly keyboard aren't used, as the braille tables have their own. The braille keyboard's
 * Expand abbreviations setting decides whether it asks. Main thread.
 */
internal object BrailleKeyboardAbbreviations {

  /** The last expansion: where it starts, its text, and what was typed. */
  private class Made(val start: Int, val text: String, val original: String, val said: String)

  private var last: Made? = null

  /** The abbreviations last read, and the setting they were read from. */
  private var table: Map<String, String> = emptyMap()
  private var source: String? = null
  private var read = false

  /**
   * Puts the text of the abbreviation that ends before [ending], the last character before the
   * cursor of [connection], in its place, followed by [ending]. Returns the text, or null where
   * there is no abbreviation or the field of [info] takes no suggestions.
   */
  fun expand(
    context: Context,
    connection: InputConnection,
    info: EditorInfo,
    ending: Char,
  ): String? {
    last = null
    if (!WordInput.takesWords(info.inputType)) return null
    val table = table(context)
    if (table.isEmpty() || hasSelection(connection)) return null
    // As much text before the abbreviation as the SandFly keyboard reads, and the ending.
    val before =
      connection.getTextBeforeCursor(WordInput.MAX_BEFORE + 1, 0)?.toString() ?: return null
    if (before.lastOrNull() != ending) return null
    val found =
      Abbreviations.expansion(
        before.substring(0, before.length - 1),
        ending,
        table,
        sentenceStartWithoutText = before.length < WordInput.MAX_BEFORE + 1,
      ) ?: return null
    val typed = found.typed + ending
    val text = found.text + ending
    val cursor = cursorPosition(connection)
    val start = if (cursor == null) -1 else cursor - typed.length
    replace(connection, typed.length, text, start)
    last = Made(start, text, typed, found.typed)
    return found.word
  }

  /**
   * Puts back what was typed for the last expansion, where the cursor of [connection] is still at
   * its end. Returns what to say, or null where nothing was put back.
   */
  fun undo(context: Context, connection: InputConnection): String? {
    val made = last ?: return null
    last = null
    if (hasSelection(connection)) return null
    val before = connection.getTextBeforeCursor(made.text.length, 0)?.toString()
    if (before != made.text) return null
    val cursor = cursorPosition(connection)
    if (cursor != null && made.start >= 0 && cursor != made.start + made.text.length) return null
    val start = if (cursor == null) -1 else cursor - made.text.length
    replace(connection, made.text.length, made.original, start)
    return context.getString(R.string.sandfly_keyboard_expansion_undone, made.said)
  }

  /**
   * Replaces the [removed] characters before the cursor of [connection], which start at [start] or
   * at an unknown place where it is negative, with [text], in one edit that SandFly doesn't speak.
   */
  private fun replace(connection: InputConnection, removed: Int, text: String, start: Int) {
    SandFlyKeyboardHost.expectEdit(removed = removed, added = text.length)
    connection.beginBatchEdit()
    if (start >= 0) {
      // One change of the text, as the SandFly keyboard makes it.
      connection.setComposingRegion(start, start + removed)
    } else {
      connection.deleteSurroundingText(removed, 0)
    }
    connection.commitText(text, 1)
    connection.endBatchEdit()
  }

  /** The user's abbreviations, read again when they change. */
  private fun table(context: Context): Map<String, String> {
    val text =
      SharedPreferencesUtils.getSharedPreferences(context).getString(Abbreviations.KEY, null)
    if (!read || text != source) {
      table = Abbreviations.table(Abbreviations.parse(text), ueb = false)
      source = text
      read = true
    }
    return table
  }

  /** Whether text is selected in [connection], which the edit would replace. */
  private fun hasSelection(connection: InputConnection): Boolean =
    !connection.getSelectedText(0).isNullOrEmpty()

  /** Where the cursor of [connection] is, or null where there is a selection or no answer. */
  private fun cursorPosition(connection: InputConnection): Int? {
    val extracted = connection.getExtractedText(ExtractedTextRequest(), 0) ?: return null
    if (extracted.selectionStart < 0 || extracted.selectionStart != extracted.selectionEnd) {
      return null
    }
    return extracted.startOffset + extracted.selectionStart
  }

  /** Forgets the last expansion, for tests. */
  fun reset() {
    last = null
  }
}
