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
import io.github.aaron_gh.sandfly.screenreader.gesture.CursorFormatting
import java.text.BreakIterator

/**
 * The text cursor of browse mode: a place in the text of the browse buffer's items, which moves
 * by character or word from item to item through the page, as in NVDA's browse mode, without the
 * page's own text navigation.
 */
@MainThread
object BrowseTextCursor {

  /** A move: the text to speak, and the item to focus when the move went to another item. */
  class Move(val text: CharSequence, val item: AccessibilityNodeInfoCompat?)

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
    return Move(text, if (item != start) buffer.items[item].node else null)
  }

  /**
   * Returns the character at the cursor, in the text of the node that shows it, if the cursor is in
   * the item of a page that [focused] is. An item can join the text of several nodes, as a paragraph
   * with bold text does; they are found one after the other in the item's text.
   */
  @JvmStatic
  fun placeIn(focused: AccessibilityNodeInfoCompat): CursorFormatting.Place? {
    if (root == null) return null
    val buffer = BrowseBuffers.bufferFor(focused) ?: return null
    // As for moves: accessibility focus can lag behind the item that the last move went to.
    val current = buffer.indexOf(BrowseBuffers.pivotFor(focused, buffer))
    if (root != buffer.root || item != current) return null
    return placeIn(buffer, item, offset)
  }

  @VisibleForTesting
  internal fun placeIn(buffer: BrowseBuffer, index: Int, offset: Int): CursorFormatting.Place? {
    val item = buffer.items.getOrNull(index) ?: return null
    val texts = ArrayList<AccessibilityNodeInfoCompat>()
    addTexts(item.node, texts, depth = 0)
    item.runs.forEach { addTexts(it, texts, depth = 0) }
    var from = 0
    for (node in texts) {
      val text = node.text
      val trimmed = text.trim().toString()
      val start = item.text.indexOf(trimmed, from)
      if (start < 0) continue
      from = start + trimmed.length
      // The item's text has the spaces around the node's text too, except at the item's ends.
      val leading = text.indexOfFirst { !it.isWhitespace() }
      val trailing = text.length - leading - trimmed.length
      if (offset < from + trailing) {
        return CursorFormatting.Place(text, maxOf(leading + offset - start, 0), node)
      }
    }
    return null
  }

  /** Adds the nodes with text of [node] and those inside it to [texts], in order. */
  private fun addTexts(
    node: AccessibilityNodeInfoCompat,
    texts: MutableList<AccessibilityNodeInfoCompat>,
    depth: Int,
  ) {
    if (texts.size >= MAX_TEXTS) return
    if (!node.text.isNullOrBlank()) {
      texts.add(node)
      return
    }
    if (depth >= MAX_TEXT_DEPTH) return
    for (i in 0 until node.childCount) {
      node.getChild(i)?.let { addTexts(it, texts, depth + 1) }
    }
  }

  private const val MAX_TEXTS = 100
  private const val MAX_TEXT_DEPTH = 6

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
