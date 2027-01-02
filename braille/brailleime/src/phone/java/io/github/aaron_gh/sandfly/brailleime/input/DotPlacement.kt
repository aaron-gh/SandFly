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

package io.github.aaron_gh.sandfly.brailleime.input

import android.graphics.PointF
import kotlin.math.hypot

/**
 * The dots of the braille keyboard placed one at a time, from dot 1 to the last dot, each where a
 * finger is held. A place closer than [minSpacing] to a dot placed before is refused, as dots closer
 * than that can't be told apart. Nothing is saved until every dot is placed; see
 * [BrailleInputPlane].
 */
class DotPlacement(private val dotCount: Int, private val minSpacing: Float) {

  private val placed = arrayOfNulls<PointF>(dotCount)

  /** The number of the dot to place next; past [dotCount] once all are placed. */
  var nextDot = 1
    private set

  /** Whether every dot is placed. */
  val isDone: Boolean
    get() = nextDot > dotCount

  /** How many dots are placed. */
  val placedCount: Int
    get() = nextDot - 1

  /**
   * Places [nextDot] at ([x], [y]). Returns 0, or, without placing it, the number of the dot placed
   * before that the place is too close to.
   */
  fun place(x: Float, y: Float): Int {
    if (isDone) {
      return 0
    }
    for (i in 0 until placedCount) {
      val point = placed[i] ?: continue
      if (hypot(point.x - x, point.y - y) < minSpacing) {
        return i + 1
      }
    }
    placed[nextDot - 1] = PointF(x, y)
    nextDot++
    return 0
  }

  /** The places of the dots, in dot number order, once all are placed; otherwise empty. */
  fun points(): List<PointF> = if (isDone) placed.map { it!! } else emptyList()

  companion object {
    /** Every dot was placed, and the positions are in use. */
    const val DONE = 0

    /** Placing ended before the last dot, and the positions are as they were. */
    const val CANCELLED = 1

    /**
     * The dots were placed in an order that the layout doesn't keep, such as dot 4 above dot 1
     * where the layout has it beside dot 1, so they would load as other dots; the positions are as
     * they were.
     */
    const val OUT_OF_ORDER = 2

    /**
     * Whether [sorted], the places of [byDot] in the order in which the layout sorts saved
     * positions, gives each place its own dot: the place at index i of [sorted] is the place of dot
     * [order] at i in [byDot], which lists the places by dot number from dot 1.
     */
    @JvmStatic
    fun matchesOrder(byDot: List<PointF>, sorted: List<PointF>, order: IntArray): Boolean {
      if (byDot.size != sorted.size || order.size != sorted.size) {
        return false
      }
      for (i in sorted.indices) {
        val dot = order[i]
        if (dot < 1 || dot > byDot.size || sorted[i] !== byDot[dot - 1]) {
          return false
        }
      }
      return true
    }
  }
}
