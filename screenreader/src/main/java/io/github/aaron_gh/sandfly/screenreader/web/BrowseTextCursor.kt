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

package io.github.aaron_gh.sandfly.screenreader.web

import android.icu.text.BreakIterator as CharacterBreaks
import android.os.SystemClock
import androidx.annotation.MainThread
import androidx.annotation.VisibleForTesting
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.utils.input.IndicMarkStops
import java.text.BreakIterator

/**
 * The text cursor of browse mode: a place in the text of the browse buffer's items, which moves
 * by character or word from item to item through the page, as in NVDA's browse mode, without the
 * page's own text navigation.
 */
@MainThread
object BrowseTextCursor {

  /**
   * A move: the text to speak, and the item to focus when the move went to another item. The text
   * moved over is [start] to [end] of [itemText], the text of the item [node] that the cursor is
   * in after the move; [node] is null for a move past the page's first or last text.
   */
  class Move(
    val text: CharSequence,
    val item: AccessibilityNodeInfoCompat?,
    val node: AccessibilityNodeInfoCompat? = null,
    val itemText: String = "",
    val start: Int = 0,
    val end: Int = 0,
  )

  private var root: AccessibilityNodeInfoCompat? = null
  private var item = -1

  /** The cursor's place in the text of [item]: before the character at this offset. */
  private var offset = 0

  /**
   * Moves by character, or by word if not [byCharacter], [forward] or back from the cursor in
   * [buffer]. The cursor is between characters, as in a text field: a move forward reads what is
   * after it and a move back what is before it, so that a move back after a move forward reads the
   * same word again. In [focused], unless the cursor was moved within it before, it is at the
   * start of the text for a move forward and at the end for a move back. Returns null if [focused]
   * is not on the page, and a move with no text past the page's first or last text.
   */
  @JvmStatic
  fun move(
    buffer: BrowseBuffer,
    focused: AccessibilityNodeInfoCompat,
    byCharacter: Boolean,
    forward: Boolean,
  ): Move? {
    val index = buffer.indexOf(focused)
    if (index < 0) return null
    val length = textOf(buffer, index).length
    if (root != buffer.root || item != index || offset > length) {
      root = buffer.root
      item = index
      offset = if (forward) 0 else length
    }
    val start = item
    val place =
      if (byCharacter) nextCharacter(buffer, item, offset, forward)
      else nextWord(buffer, item, offset, forward)
    if (place == null) return Move("", null)
    item = place.item
    offset = if (forward) place.end else place.start
    val itemText = textOf(buffer, item)
    val node = buffer.items[item].node
    return Move(
      itemText.subSequence(place.start, place.end),
      if (item != start) node else null,
      node,
      itemText,
      place.start,
      place.end,
    )
  }

  /** Where the page draws the characters of items, for moves by line. */
  @JvmStatic
  @VisibleForTesting
  var characterLocations: CharacterLocations = PageCharacterLocations

  /**
   * Moves by line [forward] or back from the cursor in [buffer]: by the lines that the page shows
   * on the screen in the text of an item that takes more than one, with the cursor between lines
   * as between characters, so that in [focused], unless the cursor was moved within it before, a
   * move forward reads its first line and a move back its last. Past the last or first line of the
   * item, the move goes into the next or previous item, reading its first or last line if it has
   * several lines too.
   *
   * Returns null to move by item instead, as NVDA moves by line through items of one line: when
   * the item that the move reaches is on one line, or the page doesn't give where its characters
   * are, as for an item of several runs of text, or where the characters are can't be had now.
   * The caller then forgets the cursor.
   */
  @JvmStatic
  fun moveByLine(
    buffer: BrowseBuffer,
    focused: AccessibilityNodeInfoCompat,
    forward: Boolean,
  ): Move? {
    val index = buffer.indexOf(focused)
    if (index < 0 || !buffer.isAtOrInside(focused, index)) return null
    val budget =
      ScreenLines.Budget(MAX_LINE_REQUESTS, SystemClock.uptimeMillis() + MAX_LINE_MILLIS)
    val lines = linesOf(buffer, index, budget)
    if (lines != null) {
      val several = lines.hasSeveralLines() ?: return null
      if (several) {
        val text = lines.text
        val at =
          if (root == buffer.root && item == index && offset <= text.length) offset
          else if (forward) 0
          else text.length
        val line = if (forward) lines.lineAfter(at) else lines.lineBefore(at)
        if (line != null) {
          return if (line.isEmpty()) null else lineMove(buffer, index, line, forward, null)
        }
      }
    }
    // Past the item's lines: into the next item, by its lines if it has several.
    val next = buffer.next(index, forward) { true }
    if (next < 0) return null
    val nextLines = linesOf(buffer, next, budget) ?: return null
    if (nextLines.hasSeveralLines() != true) return null
    val line =
      (if (forward) nextLines.lineAfter(0) else nextLines.lineBefore(nextLines.text.length))
        ?.takeUnless { it.isEmpty() } ?: return null
    return lineMove(buffer, next, line, forward, buffer.items[next].node)
  }

  /** The lines of the item at [index], or null if the page gives no places for its characters. */
  private fun linesOf(buffer: BrowseBuffer, index: Int, budget: ScreenLines.Budget): ScreenLines? {
    val item = buffer.items[index]
    // The text of an item of several runs is in several nodes.
    if (item.runs.isNotEmpty() || item.text.isBlank()) return null
    if (!characterLocations.supports(item.node, item.text)) return null
    return ScreenLines(item.node, item.text, characterLocations, budget)
  }

  private fun lineMove(
    buffer: BrowseBuffer,
    index: Int,
    line: IntRange,
    forward: Boolean,
    focus: AccessibilityNodeInfoCompat?,
  ): Move {
    val text = textOf(buffer, index)
    val end = line.last + 1
    root = buffer.root
    item = index
    offset = if (forward) end else line.first
    return Move(
      text.substring(line.first, end).trim(),
      focus,
      buffer.items[index].node,
      text,
      line.first,
      end,
    )
  }

  /** Forgets the cursor, so that the next move starts at the start or end of the focused item. */
  @JvmStatic
  fun reset() {
    root = null
    item = -1
    offset = 0
  }

  /**
   * Requests for the places of characters that one move by line may make, each of
   * [ScreenLines.CHUNK] characters, as each waits for the page.
   */
  private const val MAX_LINE_REQUESTS = 8

  /** Time after which a move by line asks the page for no more places, and moves by item. */
  private const val MAX_LINE_MILLIS = 400L

  private class Place(val item: Int, val start: Int, val end: Int)

  private fun nextCharacter(buffer: BrowseBuffer, item: Int, offset: Int, forward: Boolean): Place? {
    character(textOf(buffer, item), offset, forward)?.let {
      return Place(item, it.first, it.last + 1)
    }
    val next = nextItem(buffer, item, forward) { it.isNotBlank() } ?: return null
    val nextText = textOf(buffer, next)
    val first = character(nextText, if (forward) 0 else nextText.length, forward) ?: return null
    return Place(next, first.first, first.last + 1)
  }

  /**
   * The character after [offset] in [text], or before it if not [forward], as the range of its
   * UTF-16 units: a whole grapheme cluster, such as an emoji of two surrogates or of several
   * joined by zero-width joiners, a flag, a letter with combining marks, or an Indic consonant
   * with its vowel sign, as text fields move by character. An offset inside a cluster, as after
   * the text changed, gives the cluster it is in. Null at the end of the text, or at its start
   * if not [forward].
   */
  @VisibleForTesting
  @JvmStatic
  fun character(text: String, offset: Int, forward: Boolean): IntRange? {
    if (if (forward) offset !in text.indices else offset !in 1..text.length) return null
    val characters = CharacterBreaks.getCharacterInstance()
    characters.setText(text)
    val start: Int
    val end: Int
    if (forward) {
      start = if (characters.isBoundary(offset)) offset else characters.preceding(offset)
      end = if (start == CharacterBreaks.DONE) CharacterBreaks.DONE else characters.following(start)
    } else {
      end = if (characters.isBoundary(offset)) offset else characters.following(offset)
      start = if (end == CharacterBreaks.DONE) CharacterBreaks.DONE else characters.preceding(end)
    }
    if (start == CharacterBreaks.DONE || end == CharacterBreaks.DONE || start >= end) return null
    if (IndicMarkStops.isOn() && IndicMarkStops.splits(text, start, end)) {
      return markStop(text, start, end, offset, forward)
    }
    return start until end
  }

  /**
   * The stop at [offset] in the character from [start] to [end], which Stop on each mark in Indic
   * scripts splits: the letter or one mark, with a nukta or joiner after it.
   */
  private fun markStop(text: String, start: Int, end: Int, offset: Int, forward: Boolean): IntRange {
    var stopStart: Int
    var stopEnd: Int
    if (forward) {
      stopStart = offset.coerceIn(start, end - 1)
      while (stopStart > start && IndicMarkStops.staysWithPrevious(text[stopStart])) stopStart--
      stopEnd = stopStart + 1
    } else {
      stopEnd = offset.coerceIn(start + 1, end)
      stopStart = stopEnd - 1
      while (stopStart > start && IndicMarkStops.staysWithPrevious(text[stopStart])) stopStart--
    }
    while (stopEnd < end && IndicMarkStops.staysWithPrevious(text[stopEnd])) stopEnd++
    return stopStart until stopEnd
  }

  private fun nextWord(buffer: BrowseBuffer, item: Int, offset: Int, forward: Boolean): Place? {
    val words = words(textOf(buffer, item))
    val inItem =
      if (forward) words.firstOrNull { it.last >= offset } else words.lastOrNull { it.first < offset }
    if (inItem != null) return Place(item, inItem.first, inItem.last + 1)
    val next = nextItem(buffer, item, forward) { words(it).isNotEmpty() } ?: return null
    val nextWords = words(textOf(buffer, next))
    val word = if (forward) nextWords.first() else nextWords.last()
    return Place(next, word.first, word.last + 1)
  }

  /** The first item after [item], or before it if not [forward], whose text [accept] accepts. */
  private fun nextItem(
    buffer: BrowseBuffer,
    item: Int,
    forward: Boolean,
    accept: (String) -> Boolean,
  ): Int? {
    var i = if (forward) item + 1 else item - 1
    while (i in buffer.items.indices) {
      if (accept(textOf(buffer, i))) return i
      i += if (forward) 1 else -1
    }
    return null
  }

  /**
   * The words of [text], as ranges of their characters. Punctuation and other symbols are words of
   * their own, as in Chrome's own moves by word, so that a move by word stops at the end of each
   * sentence; spaces and invisible characters are not.
   */
  @VisibleForTesting
  @JvmStatic
  fun words(text: String): List<IntRange> {
    val words = ArrayList<IntRange>()
    val iterator = BreakIterator.getWordInstance()
    iterator.setText(text)
    var start = iterator.first()
    var end = iterator.next()
    while (end != BreakIterator.DONE) {
      if ((start until end).any { isShown(text[it]) }) words.add(start until end)
      start = end
      end = iterator.next()
    }
    return words
  }

  /** Whether [c] is a character that shows, rather than a space or an invisible control. */
  private fun isShown(c: Char): Boolean =
    !Character.isWhitespace(c) &&
      !Character.isSpaceChar(c) &&
      !Character.isISOControl(c) &&
      Character.getType(c) != Character.FORMAT.toInt()

  /** What an item says as text: its own text, or its description, as for a link. */
  @JvmStatic
  fun textOf(buffer: BrowseBuffer, index: Int): String = buffer.items[index].text
}
