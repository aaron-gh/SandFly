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

  /** Forgets the cursor, so that the next move starts at the start or end of the focused item. */
  @JvmStatic
  fun reset() {
    root = null
    item = -1
    offset = 0
  }

  private class Place(val item: Int, val start: Int, val end: Int)

  private fun nextCharacter(buffer: BrowseBuffer, item: Int, offset: Int, forward: Boolean): Place? {
    val text = textOf(buffer, item)
    if (forward && offset < text.length) return Place(item, offset, offset + 1)
    if (!forward && offset in 1..text.length) return Place(item, offset - 1, offset)
    val next = nextItem(buffer, item, forward) { it.isNotBlank() } ?: return null
    val nextText = textOf(buffer, next)
    val first = if (forward) 0 else nextText.length - 1
    return Place(next, first, first + 1)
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
