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

import androidx.annotation.MainThread
import androidx.annotation.VisibleForTesting
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import java.text.BreakIterator

/**
 * The text cursor of browse mode: a place in the text of the browse buffer's items, which moves
 * by character or word from item to item through the page, as in NVDA's browse mode, without the
 * page's own text navigation.
 */
@MainThread
object BrowseTextCursor {

  /**
   * A move: the text to speak, the item to focus when the move went to another item, and where the
   * cursor is now, so that copying mode can keep the text the move covered.
   */
  class Move(
    val text: CharSequence,
    val item: AccessibilityNodeInfoCompat?,
    /** The item of the buffer the cursor is in, or -1 for a move past the page's text. */
    val index: Int = -1,
    val itemNode: AccessibilityNodeInfoCompat? = null,
    val itemText: String = "",
    val start: Int = -1,
    val end: Int = -1,
  )

  private var root: AccessibilityNodeInfoCompat? = null
  private var item = -1
  private var offset = 0

  /**
   * Moves by character, or by word if not [byCharacter], [forward] or back from the cursor in
   * [buffer], which is at the start of [focused] unless it was moved within it before. Returns null
   * if [focused] is not on the page, and a move with no text past the page's first or last text.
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
    if (root != buffer.root || item != index || offset > textOf(buffer, index).length) {
      root = buffer.root
      item = index
      offset = 0
    }
    val start = item
    val place =
      if (byCharacter) nextCharacter(buffer, item, offset, forward)
      else nextWord(buffer, item, offset, forward)
    if (place == null) return Move("", null)
    item = place.item
    offset = place.start
    val text = textOf(buffer, item).subSequence(place.start, place.end)
    return Move(
      text,
      if (item != start) buffer.items[item].node else null,
      item,
      buffer.items[item].node,
      textOf(buffer, item),
      place.start,
      place.end,
    )
  }

  /** Forgets the cursor, so that the next move starts at the start of the focused item. */
  @JvmStatic
  fun reset() {
    root = null
    item = -1
    offset = 0
  }

  private class Place(val item: Int, val start: Int, val end: Int)

  private fun nextCharacter(buffer: BrowseBuffer, item: Int, offset: Int, forward: Boolean): Place? {
    val text = textOf(buffer, item)
    val at = if (forward) offset + 1 else offset - 1
    if (at in text.indices) return Place(item, at, at + 1)
    val next = nextItemWithText(buffer, item, forward) ?: return null
    val nextText = textOf(buffer, next)
    val first = if (forward) 0 else nextText.length - 1
    return Place(next, first, first + 1)
  }

  private fun nextWord(buffer: BrowseBuffer, item: Int, offset: Int, forward: Boolean): Place? {
    val words = words(textOf(buffer, item))
    val inItem =
      if (forward) words.firstOrNull { it.first > offset } else words.lastOrNull { it.first < offset }
    if (inItem != null) return Place(item, inItem.first, inItem.last + 1)
    val next = nextItemWithText(buffer, item, forward) ?: return null
    val nextWords = words(textOf(buffer, next))
    val word = (if (forward) nextWords.firstOrNull() else nextWords.lastOrNull()) ?: return null
    return Place(next, word.first, word.last + 1)
  }

  private fun nextItemWithText(buffer: BrowseBuffer, item: Int, forward: Boolean): Int? {
    var i = if (forward) item + 1 else item - 1
    while (i in buffer.items.indices) {
      if (textOf(buffer, i).isNotBlank()) return i
      i += if (forward) 1 else -1
    }
    return null
  }

  /** The words of [text], as ranges of their characters. */
  @VisibleForTesting
  @JvmStatic
  fun words(text: String): List<IntRange> {
    val words = ArrayList<IntRange>()
    val iterator = BreakIterator.getWordInstance()
    iterator.setText(text)
    var start = iterator.first()
    var end = iterator.next()
    while (end != BreakIterator.DONE) {
      if ((start until end).any { Character.isLetterOrDigit(text[it]) }) words.add(start until end)
      start = end
      end = iterator.next()
    }
    return words
  }

  /** What an item says as text: its own text, or its description, as for a link. */
  @JvmStatic
  fun textOf(buffer: BrowseBuffer, index: Int): String = buffer.items[index].text
}
