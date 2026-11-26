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

import kotlin.math.abs

/**
 * Where [MarkerScroller] looks for a marker's item in a list: first the [jumpRows], then a page at
 * a time as each of [steps] says in turn. [restoreRows] are rows on screen at the start, the last
 * one first, to jump back to.
 *
 * Pages are few, as a screen can show other content than the one a marker was set on, such as
 * every chat of an app whose chats share one activity: a page-by-page search goes no further than
 * [MAX_PAGES] from where the list was, and a marker further than that is not looked for.
 */
internal data class ScrollPlan(
  val jumpRows: List<Int>,
  val steps: List<Step>,
  val restoreRows: List<Int>,
) {

  /** Pages to scroll [down] or up, until the end of the list, [maxPages] or [MAX_PAGES]. */
  data class Step(val down: Boolean, val maxPages: Int)

  /**
   * A list when a search starts: the numbers of its [rows] on screen, from the top, its
   * [rowCount], or -1 when it doesn't tell, and whether it [canJump] to a row.
   */
  class Shown(val rows: List<Int>, val rowCount: Int, val canJump: Boolean)

  /** Where the item of a marker further down or up is looked for, and how many rows away it is. */
  class Beyond(val plan: ScrollPlan, val distance: Int)

  companion object {
    /** The most pages a search scrolls a list from where it was, either way. */
    const val MAX_PAGES = 10

    /** The pages looked through on each side of the row a marker was at. */
    private const val NEAR_PAGES = 3

    /** The pages scrolled past where a marker's row should be, as rows may have been added. */
    private const val EXTRA_PAGES = 2

    /** Whether one more page [down] or up keeps a list within [MAX_PAGES] of where it was. */
    fun mayPage(net: Int, down: Boolean): Boolean = abs(net + if (down) 1 else -1) <= MAX_PAGES

    /**
     * Where to look for the item of a marker at [place] in [list]: jumping to its row and looking
     * near it when the list can jump, else paging toward its row when that is near enough, or, when
     * the list doesn't number its rows, paging up and then down around where the list is. Null when
     * the marker isn't in a list, or can't be in this one.
     */
    fun toFind(place: ListPlace?, list: Shown): ScrollPlan? {
      val row = place?.row ?: return null
      if (!fits(row, list)) return null
      val restore = restoreRows(list.rows)
      if (row < 0 || list.rows.isEmpty()) {
        val around = listOf(Step(false, MAX_PAGES), Step(true, 2 * MAX_PAGES))
        return ScrollPlan(emptyList(), around, restore)
      }
      val jumps = jumpRows(place, list)
      val below = row > list.rows.max()
      val distance = if (below) row - list.rows.max() else maxOf(0, list.rows.min() - row)
      if (jumps.isNotEmpty() || distance == 0) {
        val near = listOf(Step(true, NEAR_PAGES), Step(false, 2 * NEAR_PAGES))
        return ScrollPlan(jumps, near, restore)
      }
      val pages = distance / list.rows.size
      if (pages > MAX_PAGES) return null
      val down = below == downward(list.rows)
      return ScrollPlan(emptyList(), listOf(Step(down, pages + NEAR_PAGES)), restore)
    }

    /**
     * Where to look for the item of a marker at [place] in [list], when its row is further down,
     * or up when not [forward], than the rows on screen and within reach. Null otherwise, and for a
     * list without row numbers, as nothing tells which way the item is.
     */
    fun beyond(place: ListPlace?, list: Shown, forward: Boolean): Beyond? {
      val row = place?.row ?: return null
      if (row < 0 || list.rows.isEmpty() || !fits(row, list)) return null
      val distance =
        if (forward == downward(list.rows)) row - list.rows.max() else list.rows.min() - row
      if (distance <= 0) return null
      val jumps = jumpRows(place, list)
      val pages = distance / list.rows.size
      if (jumps.isEmpty() && pages > MAX_PAGES) return null
      // Without jumps, as many pages as the rows in between take, and a little more.
      val step = Step(forward, if (jumps.isEmpty()) pages + EXTRA_PAGES else EXTRA_PAGES)
      return Beyond(ScrollPlan(jumps, listOf(step), restoreRows(list.rows)), distance)
    }

    /** Whether a marker at [row] can be in [list]: a row at or past its end is of another list. */
    private fun fits(row: Int, list: Shown): Boolean = list.rowCount <= 0 || row < list.rowCount

    /** Rows can be numbered from the bottom, as in a chat. */
    private fun downward(rows: List<Int>): Boolean = rows.size < 2 || rows.first() < rows.last()

    /**
     * The rows to jump to for the item at [place] when [list] can jump: its row from the start, and
     * from the end, as when rows were added at the end.
     */
    private fun jumpRows(place: ListPlace, list: Shown): List<Int> {
      if (place.row < 0 || list.rowCount <= 0 || !list.canJump) return emptyList()
      return listOf(place.row, list.rowCount - (place.rowCount - place.row))
        .filter { it in 0 until list.rowCount }
        .distinct()
    }

    /** The rows to jump to, the last one shown first, to bring the list back to show [rows]. */
    private fun restoreRows(rows: List<Int>): List<Int> =
      if (rows.isEmpty()) emptyList() else listOf(rows.last(), rows.first())
  }
}
