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

package io.github.aaron_gh.sandfly.brailleime.input

import io.github.aaron_gh.sandfly.brailleime.input.Swipe.Direction

/**
 * The ignored edges of the braille keyboard: margins along its edges where a finger that goes down
 * is ignored until it lifts.
 *
 * The user sets a margin for each edge as the device is held: the top edge is the one that a swipe
 * up moves toward, as the keyboard names its swipes, and so on. Those follow the layout: the
 * screen-away and tabletop modes turn and mirror them to face the user, and the slate layouts keep
 * them as the screen is displayed. The margins are applied in the coordinates of the layout, whose
 * left, top, right and bottom edges are found from the user edge that a swipe toward each one is.
 */
object EdgeMargins {
  /** Indexes of the user edges, in the order that BrailleUserPreferences.readIgnoredEdgesMm reads. */
  const val TOP = 0
  const val RIGHT = 1
  const val BOTTOM = 2
  const val LEFT = 3

  /** Indexes of the layout edges in the margins that [contains] takes. */
  const val LAYOUT_LEFT = 0
  const val LAYOUT_TOP = 1
  const val LAYOUT_RIGHT = 2
  const val LAYOUT_BOTTOM = 3

  /** The swipe direction, in layout coordinates, that moves toward each layout edge. */
  @JvmField
  val TOWARD_LAYOUT_EDGE: Array<Direction> =
    arrayOf(Direction.LEFT, Direction.UP, Direction.RIGHT, Direction.DOWN)

  /** The user edge that a swipe in [direction], as the keyboard reports it, moves toward. */
  @JvmStatic
  fun userEdge(direction: Direction): Int =
    when (direction) {
      Direction.UP -> TOP
      Direction.RIGHT -> RIGHT
      Direction.DOWN -> BOTTOM
      Direction.LEFT -> LEFT
    }

  /**
   * The margins of the layout edges (left, top, right, bottom) from the margins of the user edges
   * [userMargins] (top, right, bottom, left), where [userEdgeOfLayoutEdge] is the user edge that
   * each layout edge is.
   */
  @JvmStatic
  fun layoutMargins(userMargins: FloatArray, userEdgeOfLayoutEdge: IntArray): FloatArray =
    FloatArray(4) { userMargins[userEdgeOfLayoutEdge[it]] }

  /**
   * Whether ([x], [y]) is in the margins (left, top, right, bottom) of a layout of [width] by
   * [height]. A margin of 0 ignores nothing, even outside the layout. Margins that together cover
   * the whole width, or the whole height, aren't applied, so the keyboard can't be closed off.
   */
  @JvmStatic
  fun contains(x: Float, y: Float, width: Float, height: Float, margins: FloatArray): Boolean {
    val left = margins[LAYOUT_LEFT]
    val top = margins[LAYOUT_TOP]
    val right = margins[LAYOUT_RIGHT]
    val bottom = margins[LAYOUT_BOTTOM]
    if (left + right < width) {
      if (left > 0 && x < left) return true
      if (right > 0 && x > width - right) return true
    }
    if (top + bottom < height) {
      if (top > 0 && y < top) return true
      if (bottom > 0 && y > height - bottom) return true
    }
    return false
  }
}
