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

import com.google.android.accessibility.talkback.placemarkers.ScrollPlan.Companion.MAX_PAGES
import com.google.android.accessibility.talkback.placemarkers.ScrollPlan.Shown
import com.google.android.accessibility.talkback.placemarkers.ScrollPlan.Step
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScrollPlanTest {

  private fun place(row: Int, rowCount: Int = 1_000) =
    ListPlace(depth = 0, row = row, rowCount = rowCount)

  private fun shown(rows: IntRange, rowCount: Int = 1_000, canJump: Boolean = false) =
    Shown(rows.toList(), rowCount, canJump)

  @Test
  fun aMarkerFarAwayInAnotherChatIsNotPagedTo() {
    // Set on row 800 of one chat; another chat of the same screen shows rows 100 to 110 of 1,000.
    val list = shown(100..110)
    assertNull(ScrollPlan.toFind(place(800), list))
    assertNull(ScrollPlan.beyond(place(800), list, forward = true))
  }

  @Test
  fun aMarkerPastTheEndOfTheListIsNotLookedFor() {
    val list = shown(10..20, rowCount = 50, canJump = true)
    assertNull(ScrollPlan.toFind(place(800), list))
    assertNull(ScrollPlan.beyond(place(800), list, forward = true))
    assertNull(ScrollPlan.toFind(place(50), list))
  }

  @Test
  fun aListThatCanJumpJumpsToTheRowAsFarAsItIs() {
    val plan = ScrollPlan.toFind(place(800), shown(100..110, canJump = true))!!
    assertEquals(listOf(800), plan.jumpRows)
    assertEquals(listOf(Step(true, 3), Step(false, 6)), plan.steps)
    assertEquals(listOf(110, 100), plan.restoreRows)

    val beyond = ScrollPlan.beyond(place(800), shown(100..110, canJump = true), forward = true)!!
    assertEquals(690, beyond.distance)
    assertEquals(listOf(800), beyond.plan.jumpRows)
  }

  @Test
  fun aJumpAlsoTriesTheRowFromTheEnd() {
    // Set on row 40 of 50; 10 rows were added at the end since.
    val list = shown(0..9, rowCount = 60, canJump = true)
    val plan = ScrollPlan.toFind(place(40, rowCount = 50), list)!!
    assertEquals(listOf(40, 50), plan.jumpRows)
  }

  @Test
  fun aNearMarkerIsPagedTo() {
    // 11 rows on screen; row 130 is 20 rows below them.
    val plan = ScrollPlan.toFind(place(130), shown(100..110))!!
    assertEquals(emptyList<Int>(), plan.jumpRows)
    assertEquals(listOf(Step(true, 1 + 3)), plan.steps)

    // Numbered from the bottom, as in a chat: a higher row is further up.
    val chat = Shown((110 downTo 100).toList(), 1_000, canJump = false)
    assertEquals(listOf(Step(false, 1 + 3)), ScrollPlan.toFind(place(130), chat)!!.steps)

    val beyond = ScrollPlan.beyond(place(130), shown(100..110), forward = true)!!
    assertEquals(listOf(Step(true, 1 + 2)), beyond.plan.steps)
    assertNull(ScrollPlan.beyond(place(130), shown(100..110), forward = false))
  }

  @Test
  fun aListWithoutRowNumbersIsPagedAroundWhereItIs() {
    val list = Shown(emptyList(), rowCount = -1, canJump = false)
    val plan = ScrollPlan.toFind(place(-1, rowCount = -1), list)!!
    assertEquals(listOf(Step(false, MAX_PAGES), Step(true, 2 * MAX_PAGES)), plan.steps)
    assertNull(ScrollPlan.beyond(place(-1, rowCount = -1), Shown(emptyList(), -1, false), true))
  }

  @Test
  fun aMarkerOutsideAListIsNotScrolledFor() {
    assertNull(ScrollPlan.toFind(null, shown(0..10)))
    assertNull(ScrollPlan.beyond(null, shown(0..10), forward = true))
  }

  @Test
  fun pagesStayWithinTheLimitEitherWay() {
    assertTrue(ScrollPlan.mayPage(MAX_PAGES - 1, down = true))
    assertFalse(ScrollPlan.mayPage(MAX_PAGES, down = true))
    assertTrue(ScrollPlan.mayPage(MAX_PAGES, down = false))
    assertFalse(ScrollPlan.mayPage(-MAX_PAGES, down = false))
    // However long a step, a search pages at most MAX_PAGES up and MAX_PAGES down from the start.
    var net = 0
    var pages = 0
    for (down in listOf(false, true)) {
      while (pages < 100 && ScrollPlan.mayPage(net, down)) {
        net += if (down) 1 else -1
        pages++
      }
    }
    assertEquals(3 * MAX_PAGES, pages)
    assertEquals(MAX_PAGES, net)
  }
}
