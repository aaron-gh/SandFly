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

package com.google.android.accessibility.talkback.placemarkers

import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import com.google.android.accessibility.talkback.placemarkers.MarkerResolver.Entry

/**
 * The position to return to: where focus was before it jumped to a marker. Jumps from one marker
 * to the next keep the position, so it stays where they started, and returning makes the item
 * focus leaves the position, to return to it in turn. Kept only in memory, as it holds the text of
 * an item of another app. [N] is a node of the screen, and [same] tells whether two nodes read at
 * two times show the same item; used on the main thread.
 */
internal class ReturnPosition<N : Any>(private val same: (N, N) -> Boolean) {
  private class Position(val entry: Entry, val atMarker: Boolean)

  private var position: Position? = null

  /** The item the last jump to a marker moved focus to, while focus may still be on it. */
  private var landed: N? = null

  /** The position, described as a marker with the number [NUMBER], or null. */
  val entry: Entry?
    get() = position?.entry

  /**
   * Whether the item with [focus] is to be described for a jump to a marker, or back to the
   * position when [back], as it becomes the position unless the jump goes where focus is. A jump to
   * a marker from the item an earlier one moved focus to keeps the position.
   */
  fun describes(focus: N?, back: Boolean): Boolean = focus != null && (back || !onLanded(focus))

  /**
   * Notes that a jump to a marker, or back to the position when [back], moved focus from [focus]
   * to [to]. [from] describes [focus], when [describes] asked for it and focus moved, and becomes
   * the position.
   */
  fun jumped(back: Boolean, focus: N?, from: Entry?, to: N) {
    // Returning to a marker carries on the jumps between markers, which keep the position.
    val toMarker = !back || position?.atMarker == true
    if (from != null) {
      val atMarker = focus != null && onLanded(focus)
      position = Position(Entry(from.key, from.marker.copy(number = NUMBER)), atMarker)
    }
    landed = if (toMarker) to else null
  }

  private fun onLanded(focus: N): Boolean = landed?.let { same(focus, it) } == true

  /** Forgets the position, as when SandFly turns off. */
  fun clear() {
    position = null
    landed = null
  }

  companion object {
    /** The number of the position's marker, which no place marker has. */
    const val NUMBER = -1
  }
}

/**
 * Whether [a] and [b], read at two times, are one node showing the same item, as a list gives the
 * node of a row to another item when it scrolls.
 */
internal fun showsSameItem(a: AccessibilityNodeInfoCompat, b: AccessibilityNodeInfoCompat): Boolean =
  a == b &&
    a.text?.toString() == b.text?.toString() &&
    a.contentDescription?.toString() == b.contentDescription?.toString() &&
    a.collectionItemInfo?.rowIndex == b.collectionItemInfo?.rowIndex
