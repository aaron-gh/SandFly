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

  /** Forgets the cursor, so that the next move starts at the start or end of the focused item. */
  @JvmStatic
  fun reset() {
    root = null
    item = -1
    offset = 0
  }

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
    return start until end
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
