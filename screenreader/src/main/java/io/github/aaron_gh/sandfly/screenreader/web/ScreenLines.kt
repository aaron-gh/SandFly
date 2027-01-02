/*
 * Copyright 2027 SandFly contributors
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

import android.graphics.Rect
import android.os.SystemClock
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils

/** Where the page draws the characters of an item's text, for moves by screen line. */
interface CharacterLocations {

  /** Whether [node] gives the places of the characters of [text], the text of its item. */
  fun supports(node: AccessibilityNodeInfoCompat, text: String): Boolean

  /**
   * The places on the screen of characters [start] until [end] of [text], the text of the item
   * [node]: one for each character, null for a character that has none, such as a line break.
   * Null if the page gives none.
   */
  fun of(node: AccessibilityNodeInfoCompat, text: String, start: Int, end: Int): List<Rect?>?
}

/**
 * The places of characters that Chrome gives for the text of a node, through
 * [AccessibilityNodeInfoUtils.getCharacterLocations], where the item's text is that text or a part
 * of it, such as the text without a list's bullet. Each request waits for the page, so requests
 * are kept short.
 */
object PageCharacterLocations : CharacterLocations {

  override fun supports(node: AccessibilityNodeInfoCompat, text: String): Boolean =
    AccessibilityNodeInfoUtils.supportsTextLocation(node) && offsetIn(node, text) >= 0

  override fun of(
    node: AccessibilityNodeInfoCompat,
    text: String,
    start: Int,
    end: Int,
  ): List<Rect?>? {
    val nodeText = node.text?.toString() ?: return null
    val base = offsetIn(node, text)
    if (base < 0 || base + end > nodeText.length) return null
    val places =
      AccessibilityNodeInfoUtils.getCharacterLocations(
        node,
        nodeText,
        base + start,
        base + end,
        /* useWindowBound= */ false,
      ) ?: return null
    if (places.size != end - start) return null
    // Chrome gives line breaks and ligatures the bounds of the whole node.
    val bounds = Rect().also { node.getBoundsInScreen(it) }
    return places.map { if (it == bounds) null else it }
  }

  /** Where [text] starts in the node's text, or -1 if it is not in it. */
  private fun offsetIn(node: AccessibilityNodeInfoCompat, text: String): Int {
    val nodeText = node.text?.toString() ?: return -1
    if (text.isEmpty()) return -1
    return if (nodeText == text) 0 else nodeText.indexOf(text)
  }
}

/**
 * The lines of [text], the text of the item [node], as the page shows them on the screen: a line
 * starts at a character drawn below the one before it, or after a line break. The places of the
 * characters are asked of [locations] in parts of [CHUNK] characters, within the requests and
 * time of [budget] for one move, and kept for the move. When a part can't be had, or the budget is
 * spent, [failed] is set and the lines can't be known.
 */
internal class ScreenLines(
  private val node: AccessibilityNodeInfoCompat,
  val text: String,
  private val locations: CharacterLocations,
  private val budget: Budget,
) {
  /**
   * The number of requests to the page that one move may still make, and the time on
   * [SystemClock.uptimeMillis] after which it makes no more, as each request waits for the page.
   */
  class Budget(var requests: Int, val until: Long)

  var failed = false
    private set

  private val chunks = HashMap<Int, List<Rect?>?>()

  /** Whether a line starts at [index]: the text's start, or a character on a lower line. */
  fun startsLine(index: Int): Boolean {
    if (index <= 0) return true
    if (index >= text.length) return false
    if (text[index - 1] == '\n') return true
    val chunk = index / CHUNK
    val from = chunkStart(chunk)
    val places = placesOf(chunk) ?: return false
    val place = places[index - from]?.takeIf { isDrawn(it) } ?: return false
    for (before in index - 1 downTo from) {
      val previous = places[before - from] ?: continue
      if (isDrawn(previous)) return isBelow(previous, place)
    }
    return false
  }

  /** The end of the line that [index] is in, or -1 if it can't be known. */
  fun lineEnd(index: Int): Int {
    var end = index + 1
    while (end < text.length && !startsLine(end)) {
      if (failed) return -1
      end++
    }
    return if (failed) -1 else minOf(end, text.length)
  }

  /** The start of the line that [index] is in, or -1 if it can't be known. */
  fun lineStart(index: Int): Int {
    var start = index
    while (start > 0 && !startsLine(start)) {
      if (failed) return -1
      start--
    }
    return if (failed) -1 else start
  }

  /** Whether the text is on more than one line, or null if it can't be known. */
  fun hasSeveralLines(): Boolean? {
    val end = lineEnd(0)
    return if (end < 0) null else end < text.length
  }

  /**
   * The line after [offset], from it to the end of its line, passing lines of nothing but spaces.
   * Null at the end of the text; an empty range if the lines can't be known.
   */
  fun lineAfter(offset: Int): IntRange? {
    var start = offset
    while (start < text.length) {
      val end = lineEnd(start)
      if (end < 0) return IntRange.EMPTY
      if (text.substring(start, end).isNotBlank()) return start until end
      start = end
    }
    return null
  }

  /**
   * The line before [offset], from the start of its line up to it, passing lines of nothing but
   * spaces. Null at the start of the text; an empty range if the lines can't be known.
   */
  fun lineBefore(offset: Int): IntRange? {
    var end = minOf(offset, text.length)
    while (end > 0) {
      val start = lineStart(end - 1)
      if (start < 0) return IntRange.EMPTY
      if (text.substring(start, end).isNotBlank()) return start until end
      end = start
    }
    return null
  }

  private fun chunkStart(chunk: Int): Int = maxOf(0, chunk * CHUNK - OVERLAP)

  /** The places of the characters of [chunk], with the [OVERLAP] characters before it. */
  private fun placesOf(chunk: Int): List<Rect?>? {
    if (chunks.containsKey(chunk)) return chunks[chunk]
    val from = chunkStart(chunk)
    val to = minOf(text.length, (chunk + 1) * CHUNK)
    var places: List<Rect?>? = null
    if (budget.requests > 0 && SystemClock.uptimeMillis() <= budget.until) {
      budget.requests--
      places = locations.of(node, text, from, to)?.takeIf { it.size == to - from }
    }
    if (places == null) failed = true
    chunks[chunk] = places
    return places
  }

  companion object {
    /** Characters asked for at once; Chrome gives at most 1024. */
    const val CHUNK = 256

    /**
     * Characters before a part asked for with it, so that whether a line starts at its first
     * character is found from places given together, even if the page scrolled in between.
     */
    const val OVERLAP = 16

    /** Whether [place] is drawn, rather than an empty place, as of a collapsed space. */
    private fun isDrawn(place: Rect): Boolean = place.height() > 0

    /**
     * Whether [place] is on a line below [previous]: its bottom is lower by at least three fifths
     * of the height of the taller of the two, which a raised or lowered character, as in a
     * superscript, or a larger one on the same line is not.
     */
    @JvmStatic
    fun isBelow(previous: Rect, place: Rect): Boolean =
      (place.bottom - previous.bottom) * 5 >= maxOf(previous.height(), place.height()) * 3
  }
}
