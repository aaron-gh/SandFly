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

package io.github.aaron_gh.sandfly.screenreader.listreading

/**
 * Finds the items added to a list between two readings of the texts of its rows, in the order of
 * the rows. A list either adds items at its end and drops old ones at its top, as a chat does, or
 * adds them at its top and drops old ones at its end.
 */
object NewListItems {

  /** The most items read when no row of the list is the same as before. */
  const val MAX_WHEN_ALL_CHANGED = 3

  /**
   * Which end of a list gets new items: [END] for a list with the newest item last, [TOP] for one
   * with the newest item first.
   */
  enum class Direction {
    END,
    TOP,
  }

  /**
   * What changed: the [added] items, oldest first, and the [direction] they were added in, or null
   * when it is still unknown. [resync] is true when the rows changed in a way that adds no item,
   * such as a scroll back.
   */
  data class Result(val added: List<String>, val direction: Direction?, val resync: Boolean = false)

  /**
   * Returns the items of [current] that weren't in [previous]. [direction] is where the list was
   * last found to add items, or null when that isn't known yet; when null, [topAllowed] is whether
   * items may have been added at the top, which is false for a list that can scroll further up.
   */
  fun find(
    previous: List<String>,
    current: List<String>,
    direction: Direction?,
    topAllowed: Boolean = true,
  ): Result {
    if (previous.isEmpty() || current.isEmpty() || previous == current) {
      return Result(emptyList(), direction)
    }
    val atEnd = if (direction != Direction.TOP) appended(previous, current) else null
    val atTop =
      if (direction == Direction.TOP || (direction == null && topAllowed)) {
        appended(previous.asReversed(), current.asReversed())
      } else {
        null
      }
    // The end wins when both fit as well, as in most lists that get new items.
    val match =
      when {
        atEnd != null && atTop != null ->
          if (atTop.overlap > atEnd.overlap && atTop.added.isNotEmpty()) Direction.TOP to atTop
          else Direction.END to atEnd
        atEnd != null -> Direction.END to atEnd
        atTop != null -> Direction.TOP to atTop
        else -> null
      }
    if (match != null) {
      val (found, items) = match
      // An item added tells which end the list adds at; rows only dropped don't.
      return if (items.added.isEmpty()) Result(emptyList(), direction)
      else Result(items.added, direction ?: found)
    }
    // Nothing the same at either end: either every row is new, as when more items arrived than the
    // list shows, or the list moved, as after a scroll back, when some rows are still there.
    val before = previous.toHashSet()
    if (current.any { it in before }) return Result(emptyList(), direction, resync = true)
    val newest =
      if (direction == Direction.TOP) current.take(MAX_WHEN_ALL_CHANGED).asReversed()
      else current.takeLast(MAX_WHEN_ALL_CHANGED)
    return Result(newest, direction)
  }

  /** How [previous] and [current] line up: [overlap] rows kept, then the [added] items. */
  internal data class Match(val overlap: Int, val added: List<String>)

  /**
   * Returns how [current] continues [previous] at its end: the longest run of the last items of
   * [previous] that starts [current], and the items after it. The last item of the run may have
   * changed, as a row that counts gifts does, when at least one item before it is the same. Returns
   * null when no run fits.
   */
  internal fun appended(previous: List<String>, current: List<String>): Match? {
    for (dropped in previous.indices) {
      val overlap = previous.size - dropped
      if (overlap <= current.size && startsWith(current, previous, dropped, overlap)) {
        return Match(overlap, current.subList(overlap, current.size).toList())
      }
    }
    for (dropped in 0 until previous.size - 1) {
      val overlap = previous.size - dropped
      if (overlap <= current.size && startsWith(current, previous, dropped, overlap - 1)) {
        return Match(overlap, current.subList(overlap, current.size).toList())
      }
    }
    return null
  }

  /** Whether [current] starts with the [count] items of [previous] from [from]. */
  private fun startsWith(current: List<String>, previous: List<String>, from: Int, count: Int): Boolean {
    for (i in 0 until count) {
      if (current[i] != previous[from + i]) return false
    }
    return true
  }
}
