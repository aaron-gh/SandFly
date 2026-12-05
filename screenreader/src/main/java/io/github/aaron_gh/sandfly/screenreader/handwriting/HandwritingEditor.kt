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
package io.github.aaron_gh.sandfly.screenreader.handwriting

import android.content.ClipboardManager
import android.content.Context
import android.view.inputmethod.InputConnection
import androidx.annotation.StringRes
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.compositor.CompositorUtils
import io.github.aaron_gh.sandfly.utils.ClipboardHistory
import io.github.aaron_gh.sandfly.utils.SpannableUtils
import io.github.aaron_gh.sandfly.utils.output.SpeechCleanupUtils
import java.text.BreakIterator
import java.util.Locale
import kotlin.math.abs

/**
 * The editing actions of the handwriting keyboard: cursor moves, selection mode, the clipboard and
 * reading the text. They edit the field through the keyboard's input connection and return what
 * to say, in the words SandFly uses for the same actions with the braille keyboard. The app's
 * field is hidden behind the keyboard, so SandFly doesn't say them.
 *
 * The text is read around the cursor, up to [MOVE_LIMIT] characters on each side for cursor moves
 * and [ALL_LIMIT] for the whole text. The position of the cursor is the length of the text before
 * it, or, when that is longer than was read, the start of the selection that the app last reported.
 */
class HandwritingEditor(private val context: Context) {
  /** Whether cursor moves select text, from [anchor] to [focus]. */
  var isSelecting = false
    private set

  /** Where the selection started, in the field. */
  private var anchor = 0

  /** The end of the selection that cursor moves move, in the field. */
  private var focus = 0

  /** Turns selection mode off without a word, as when the keyboard opens or types. */
  fun stopSelecting() {
    isSelecting = false
  }

  /**
   * Runs [action] in the field of [connection], and returns what to say, or null when it does
   * nothing. [knownStart] is the start of the selection the app last reported, or -1.
   */
  fun perform(action: HandwritingAction, connection: InputConnection, knownStart: Int = -1): CharSequence? =
    when (action) {
      HandwritingAction.NEXT_CHARACTER -> move(connection, TextUnit.CHARACTER, true, knownStart)
      HandwritingAction.PREVIOUS_CHARACTER -> move(connection, TextUnit.CHARACTER, false, knownStart)
      HandwritingAction.NEXT_WORD -> move(connection, TextUnit.WORD, true, knownStart)
      HandwritingAction.PREVIOUS_WORD -> move(connection, TextUnit.WORD, false, knownStart)
      HandwritingAction.NEXT_SENTENCE -> move(connection, TextUnit.SENTENCE, true, knownStart)
      HandwritingAction.PREVIOUS_SENTENCE -> move(connection, TextUnit.SENTENCE, false, knownStart)
      HandwritingAction.NEXT_PARAGRAPH -> move(connection, TextUnit.PARAGRAPH, true, knownStart)
      HandwritingAction.PREVIOUS_PARAGRAPH -> move(connection, TextUnit.PARAGRAPH, false, knownStart)
      HandwritingAction.START_OF_TEXT -> moveToEdge(connection, start = true, knownStart)
      HandwritingAction.END_OF_TEXT -> moveToEdge(connection, start = false, knownStart)
      HandwritingAction.SELECTION_MODE -> toggleSelectionMode(connection, knownStart)
      HandwritingAction.SELECT_ALL -> selectAll(connection, knownStart)
      HandwritingAction.CUT -> cut(connection)
      HandwritingAction.COPY -> copy(connection)
      HandwritingAction.PASTE -> paste(connection)
      HandwritingAction.DELETE_ALL -> deleteAll(connection, knownStart)
      HandwritingAction.READ_ALL -> readAll(connection, knownStart)
      else -> null
    }

  /**
   * Runs [action] in one of SandFly's own fields, which answer on the thread the keyboard runs on,
   * so the keyboard can't read them: only the actions of the field's own menu run, and nothing is
   * said. Returns whether [action] is one of them.
   */
  fun performInOwnField(action: HandwritingAction, connection: InputConnection): Boolean {
    isSelecting = false
    when (action) {
      HandwritingAction.SELECT_ALL -> connection.performContextMenuAction(android.R.id.selectAll)
      HandwritingAction.CUT -> connection.performContextMenuAction(android.R.id.cut)
      HandwritingAction.COPY -> connection.performContextMenuAction(android.R.id.copy)
      HandwritingAction.PASTE -> connection.performContextMenuAction(android.R.id.paste)
      HandwritingAction.DELETE_ALL -> {
        connection.beginBatchEdit()
        connection.performContextMenuAction(android.R.id.selectAll)
        connection.commitText("", 1)
        connection.endBatchEdit()
      }
      else -> return false
    }
    return true
  }

  private enum class TextUnit {
    CHARACTER,
    WORD,
    SENTENCE,
    PARAGRAPH,
  }

  /**
   * The text read around the selection: [text] starts at [offset] in the field, and the selection
   * is [start] to [end] in [text].
   */
  private class Field(val text: String, val offset: Int, val start: Int, val end: Int)

  private fun read(connection: InputConnection, limit: Int, knownStart: Int): Field? {
    val before = connection.getTextBeforeCursor(limit, 0)?.toString() ?: return null
    val selected = connection.getSelectedText(0)?.toString().orEmpty()
    val after = connection.getTextAfterCursor(limit, 0)?.toString() ?: return null
    val start =
      when {
        before.length < limit -> before.length
        knownStart >= 0 -> knownStart
        else -> return null
      }
    return Field(before + selected + after, start - before.length, before.length, before.length + selected.length)
  }

  /** Starts selection mode again from the app's selection when it changed since the last move. */
  private fun syncSelection(field: Field) {
    if (!isSelecting) return
    val start = field.offset + field.start
    val end = field.offset + field.end
    if (minOf(anchor, focus) != start || maxOf(anchor, focus) != end) {
      anchor = start
      focus = end
    }
  }

  /**
   * Moves the cursor by one [unit] and returns the text moved over, or with selection mode on,
   * moves the end of the selection and returns the text selected or unselected.
   */
  private fun move(connection: InputConnection, unit: TextUnit, forward: Boolean, knownStart: Int): CharSequence? {
    val field = read(connection, MOVE_LIMIT, knownStart) ?: return null
    syncSelection(field)
    val text = field.text
    val from =
      when {
        isSelecting -> focus - field.offset
        forward -> field.end
        else -> field.start
      }
    if (from !in 0..text.length) return null
    val step = moveBy(text, from, forward, unit) ?: return edge(start = !forward)
    val to = step.position
    // A word move says the word, without the spaces and punctuation passed with it.
    val moved =
      if (unit == TextUnit.WORD) {
        spoken(text.substring(step.partStart, step.partEnd), unit)
      } else {
        spoken(text.substring(minOf(from, to), maxOf(from, to)), unit)
      }
    val target = field.offset + to
    if (!isSelecting) {
      connection.setSelection(target, target)
      return moved
    }
    val grew = abs(target - anchor) > abs(focus - anchor)
    focus = target
    connection.setSelection(anchor, focus)
    return format(if (grew) R.string.template_text_selected else R.string.template_text_unselected, moved)
  }

  /** Moves the cursor, or the end of the selection, to the start or end of the text. */
  private fun moveToEdge(connection: InputConnection, start: Boolean, knownStart: Int): CharSequence? {
    val field = read(connection, ALL_LIMIT, knownStart) ?: return null
    syncSelection(field)
    val target = if (start) 0 else field.offset + field.text.length
    if (!isSelecting) {
      connection.setSelection(target, target)
      return edge(start)
    }
    focus = target
    connection.setSelection(anchor, focus)
    val from = (minOf(anchor, focus) - field.offset).coerceIn(0, field.text.length)
    val to = (maxOf(anchor, focus) - field.offset).coerceIn(from, field.text.length)
    val selected = field.text.substring(from, to)
    return CompositorUtils.joinCharSequences(
      edge(start),
      if (selected.isEmpty()) null else format(R.string.template_text_selected, refine(selected, shorten = true)),
    )
  }

  private fun toggleSelectionMode(connection: InputConnection, knownStart: Int): CharSequence? {
    if (!isSelecting) {
      val field = read(connection, MOVE_LIMIT, knownStart) ?: return null
      isSelecting = true
      anchor = field.offset + field.start
      focus = field.offset + field.end
      return context.getString(R.string.notification_type_selection_mode_on)
    }
    isSelecting = false
    val selected = connection.getSelectedText(0)
    return CompositorUtils.joinCharSequences(
      context.getString(R.string.notification_type_selection_mode_off),
      if (selected.isNullOrEmpty()) {
        context.getString(R.string.template_no_text_selected)
      } else {
        format(R.string.template_announce_selected_text, refine(selected, shorten = true))
      },
    )
  }

  /** Selects the whole text and turns selection mode on, as SandFly's Select all does. */
  private fun selectAll(connection: InputConnection, knownStart: Int): CharSequence? {
    val field = read(connection, ALL_LIMIT, knownStart) ?: return null
    if (field.text.isEmpty()) return context.getString(R.string.handwriting_empty)
    val end = field.offset + field.text.length
    connection.setSelection(0, end)
    isSelecting = true
    anchor = 0
    focus = end
    return format(R.string.template_announce_selected_text, refine(field.text, shorten = true))
  }

  private fun cut(connection: InputConnection): CharSequence {
    isSelecting = false
    val selected = connection.getSelectedText(0)
    if (selected.isNullOrEmpty()) return context.getString(R.string.cannot_cut_feedback)
    val cleared =
      connection.getTextBeforeCursor(1, 0).isNullOrEmpty() && connection.getTextAfterCursor(1, 0).isNullOrEmpty()
    ClipboardHistory.copy(context, selected)
    connection.commitText("", 1)
    return CompositorUtils.joinCharSequences(
      format(R.string.template_text_cut, refine(selected)),
      if (cleared) context.getString(R.string.value_text_cleared) else null,
    )
  }

  private fun copy(connection: InputConnection): CharSequence {
    isSelecting = false
    val selected = connection.getSelectedText(0)
    if (selected.isNullOrEmpty()) return context.getString(R.string.cannot_copy_feedback)
    ClipboardHistory.copy(context, selected)
    return format(R.string.template_text_copied, refine(selected))
  }

  /**
   * Pastes the text on the clipboard, which the keyboard in use may read, or else the newest text
   * of the clipboard history. Text marked sensitive, such as a password, is said as "password".
   */
  private fun paste(connection: InputConnection): CharSequence {
    var sensitive = false
    val clipText =
      try {
        val clip = context.getSystemService(ClipboardManager::class.java)?.primaryClip
        sensitive = clip?.description?.extras?.getBoolean(EXTRA_IS_SENSITIVE) == true
        clip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(context)?.toString()
      } catch (e: RuntimeException) {
        // Clipboards some apps put content URIs on.
        null
      }
    val text = clipText?.takeIf { it.isNotEmpty() } ?: ClipboardHistory.current(context)
    if (text.isNullOrEmpty()) return context.getString(R.string.cannot_paste_feedback)
    isSelecting = false
    connection.commitText(text, 1)
    return format(
      R.string.template_text_pasted,
      if (sensitive) context.getString(R.string.value_password) else refine(text),
    )
  }

  /** Selects the whole text and deletes it. */
  private fun deleteAll(connection: InputConnection, knownStart: Int): CharSequence? {
    val field = read(connection, ALL_LIMIT, knownStart) ?: return null
    isSelecting = false
    if (field.text.isEmpty()) return context.getString(R.string.handwriting_empty)
    connection.beginBatchEdit()
    connection.setSelection(0, field.offset + field.text.length)
    connection.commitText("", 1)
    connection.endBatchEdit()
    return context.getString(R.string.value_text_cleared)
  }

  private fun readAll(connection: InputConnection, knownStart: Int): CharSequence? {
    val field = read(connection, ALL_LIMIT, knownStart) ?: return null
    return if (field.text.isBlank()) context.getString(R.string.handwriting_empty) else field.text
  }

  private fun edge(start: Boolean): String =
    context.getString(
      if (start) R.string.notification_type_beginning_of_field else R.string.notification_type_end_of_field
    )

  /** The moved-over text to say: a character by its name, a longer part without the spaces around it. */
  private fun spoken(moved: String, unit: TextUnit): CharSequence {
    val trimmed = if (unit == TextUnit.CHARACTER) moved else moved.trim().ifEmpty { moved }
    return refine(trimmed)
  }

  private fun refine(text: CharSequence, shorten: Boolean = false): CharSequence {
    val refined = CompositorUtils.refineInputText(context, text)
    return if (shorten) SpeechCleanupUtils.shortenLongTextFeedback(context, refined) else refined
  }

  private fun format(@StringRes template: Int, text: CharSequence): CharSequence =
    SpannableUtils.getSpannedFormattedString(context.getString(template), text)

  companion object {
    /** ClipDescription.EXTRA_IS_SENSITIVE, which apps set before Android 13 too. */
    private const val EXTRA_IS_SENSITIVE = "android.content.extra.IS_SENSITIVE"

    /** The most characters read on each side of the cursor for a cursor move. */
    const val MOVE_LIMIT = 5_000

    /** The most characters read on each side of the cursor for the whole text. */
    const val ALL_LIMIT = 50_000

    /** Where a move goes, and the last part of the text it passed that counts, such as a word. */
    private class Step(val position: Int, val partStart: Int, val partEnd: Int)

    /**
     * Where the cursor goes from [from] in [text] when it moves by [unit], or null at the start or
     * end. A word move passes over a word with the spaces and punctuation before it, a sentence
     * or paragraph move over one with text in it.
     */
    private fun moveBy(text: String, from: Int, forward: Boolean, unit: TextUnit): Step? {
      val boundaries = boundaries(text, unit)
      val counts: (String) -> Boolean =
        when (unit) {
          TextUnit.CHARACTER -> { _ -> true }
          TextUnit.WORD -> { part -> part.any(Char::isLetterOrDigit) }
          TextUnit.SENTENCE,
          TextUnit.PARAGRAPH -> { part -> part.isNotBlank() }
        }
      var position = from
      while (true) {
        val next = if (forward) boundaries.following(position) else boundaries.preceding(position)
        if (next < 0 || next == position) {
          // Only spaces or punctuation up to the end: the move passes over them.
          return if (position != from) Step(position, minOf(from, position), maxOf(from, position)) else null
        }
        val partStart = minOf(position, next)
        val partEnd = maxOf(position, next)
        position = next
        if (counts(text.substring(partStart, partEnd))) return Step(position, partStart, partEnd)
      }
    }

    private interface Boundaries {
      /** The next boundary after [position], or -1. */
      fun following(position: Int): Int

      /** The boundary before [position], or -1. */
      fun preceding(position: Int): Int
    }

    private fun boundaries(text: String, unit: TextUnit): Boundaries =
      when (unit) {
        TextUnit.CHARACTER -> breakBoundaries(BreakIterator.getCharacterInstance(Locale.getDefault()), text)
        TextUnit.WORD -> breakBoundaries(BreakIterator.getWordInstance(Locale.getDefault()), text)
        TextUnit.SENTENCE -> breakBoundaries(BreakIterator.getSentenceInstance(Locale.getDefault()), text)
        TextUnit.PARAGRAPH ->
          // A paragraph ends after a line break.
          object : Boundaries {
            override fun following(position: Int): Int {
              if (position >= text.length) return -1
              val lineBreak = text.indexOf('\n', position)
              return if (lineBreak < 0) text.length else lineBreak + 1
            }

            override fun preceding(position: Int): Int =
              if (position <= 0) -1 else text.lastIndexOf('\n', position - 2) + 1
          }
      }

    private fun breakBoundaries(iterator: BreakIterator, text: String): Boundaries {
      iterator.setText(text)
      return object : Boundaries {
        override fun following(position: Int): Int =
          if (position >= text.length) -1 else iterator.following(position)

        override fun preceding(position: Int): Int =
          if (position <= 0) -1 else iterator.preceding(position)
      }
    }
  }
}
