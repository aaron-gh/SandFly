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

package io.github.aaron_gh.sandfly.screenreader.gesture

import io.github.aaron_gh.sandfly.screenreader.macros.Macros.Direction
import io.github.aaron_gh.sandfly.screenreader.macros.TouchSegment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ItemSwipeTest {
  private val width = 1080
  private val height = 2400
  private val pxPerMm = 16f
  private val margin = ItemSwipe.EDGE_MARGIN_MM * pxPerMm

  private fun plan(item: Zoom.Box, direction: Direction): ItemSwipe.Line {
    val line = ItemSwipe.plan(item, width, height, pxPerMm, direction)
    assertNotNull(line)
    return line!!
  }

  @Test
  fun swipeStartsInTheMiddleOfTheItemAndGoesHalfTheScreen() {
    val item = Zoom.Box(100, 700, 500, 1000)
    assertEquals(ItemSwipe.Line(300f, 850f, 300f, 2050f, 250), plan(item, Direction.DOWN))
    assertEquals(ItemSwipe.Line(300f, 850f, 840f, 850f, 250), plan(item, Direction.RIGHT))
  }

  @Test
  fun swipeCutShortByTheEdgeKeepsTheSpeedOfAFullOne() {
    val item = Zoom.Box(100, 1000, 500, 1200)
    // 1,020 of 1,200 px.
    assertEquals(ItemSwipe.Line(300f, 1100f, 300f, margin, 213), plan(item, Direction.UP))
    // 220 of 540 px.
    assertEquals(ItemSwipe.Line(300f, 1100f, margin, 1100f, 102), plan(item, Direction.LEFT))
    // 119 of 1,200 px: no faster than the shortest time.
    val short = plan(Zoom.Box(0, 2100, 1080, 2300), Direction.DOWN)
    assertEquals(ItemSwipe.MIN_SWIPE_MS, short.durationMs)
  }

  @Test
  fun holdThenSwipeGoesAThirdOfTheScreen() {
    val line =
      ItemSwipe.plan(
        Zoom.Box(100, 1000, 500, 1200),
        width,
        height,
        pxPerMm,
        Direction.UP,
        ItemSwipe.HOLD_DISTANCE_SHARE,
      )
    assertEquals(ItemSwipe.Line(300f, 1100f, 300f, 300f, 250), line)
  }

  @Test
  fun swipeStartsInThePartOfTheItemOnTheScreen() {
    val line = plan(Zoom.Box(-200, 2000, 400, 2800), Direction.UP)
    assertEquals(200f, line.fromX)
    assertEquals(2200f, line.fromY)
    assertEquals(1000f, line.toY)
  }

  @Test
  fun swipeEndsAwayFromTheEdgeOfTheScreen() {
    val line = plan(Zoom.Box(0, 2100, 1080, 2300), Direction.DOWN)
    assertEquals(2200f, line.fromY)
    assertEquals(height - 1 - margin, line.toY)
  }

  @Test
  fun noSwipeForAnItemAtTheEdgeInItsDirectionOrOffTheScreen() {
    assertNull(ItemSwipe.plan(Zoom.Box(0, 2340, 1080, 2400), width, height, pxPerMm, Direction.DOWN))
    assertNull(ItemSwipe.plan(Zoom.Box(0, 2500, 1080, 2600), width, height, pxPerMm, Direction.UP))
    assertNull(ItemSwipe.plan(Zoom.Box(10, 10, 10, 20), width, height, pxPerMm, Direction.UP))
  }

  @Test
  fun swipeAloneIsOneMovingPartThatLifts() {
    val parts = ItemSwipe.segments(ItemSwipe.Line(10f, 300f, 10f, 0f), holdMs = null)
    assertEquals(listOf(TouchSegment(10f, 300f, 10f, 0f, ItemSwipe.SWIPE_MS, false)), parts)
  }

  @Test
  fun holdThenSwipeHoldsStillThenMovesWithoutLifting() {
    val parts = ItemSwipe.segments(ItemSwipe.Line(10f, 300f, 10f, 0f), holdMs = 800)
    assertEquals(2, parts.size)
    val hold = parts[0]
    assertFalse(hold.moves)
    assertTrue(hold.willContinue)
    assertEquals(800L, hold.durationMs)
    val swipe = parts[1]
    assertEquals(TouchSegment(10f, 300f, 10f, 0f, TouchSegment.SLIDE_MS, false), swipe)
  }

  @Test
  fun screenSwipeStartsInTheMiddleOfTheScreenWithoutTheSystemBars() {
    val area = ItemSwipe.screenArea(width, height, Zoom.Box(0, 80, 0, 120), Zoom.Box(0, 0, width, height))
    assertEquals(Zoom.Box(0, 80, width, 2280), area)
    // 1,100 of 1,200 px.
    assertEquals(ItemSwipe.Line(540f, 1180f, 540f, margin, 229), plan(area, Direction.UP))
    // 1,139 of 1,200 px.
    assertEquals(ItemSwipe.Line(540f, 1180f, 540f, height - 1 - margin, 237), plan(area, Direction.DOWN))
    // 460 of 540 px.
    assertEquals(ItemSwipe.Line(540f, 1180f, margin, 1180f, 213), plan(area, Direction.LEFT))
  }

  @Test
  fun screenSwipeStartsInTheAppWindowInSplitScreen() {
    val area = ItemSwipe.screenArea(width, height, Zoom.Box(0, 80, 0, 120), Zoom.Box(0, 0, width, 1180))
    assertEquals(Zoom.Box(0, 80, width, 1180), area)
    assertEquals(630f, plan(area, Direction.UP).fromY)
  }

  @Test
  fun screenSwipeUsesTheWholeScreenWithoutAWindowOrBarsThatFit() {
    val bars = Zoom.Box(0, 80, 0, 120)
    assertEquals(Zoom.Box(0, 80, width, 2280), ItemSwipe.screenArea(width, height, bars, null))
    assertEquals(
      Zoom.Box(0, 80, width, 2280),
      ItemSwipe.screenArea(width, height, bars, Zoom.Box(0, 2500, width, 2600)),
    )
    assertEquals(
      Zoom.Box(0, 0, width, height),
      ItemSwipe.screenArea(width, height, Zoom.Box(0, 1500, 0, 1500), null),
    )
  }

  @Test
  fun everyCommandHasItsOwnDirectionHoldAndPlace() {
    val kinds = ItemSwipe.Command.entries.map { Triple(it.direction, it.hold, it.onScreen) }
    assertEquals(kinds.size, kinds.toSet().size)
    assertEquals(12, kinds.size)
  }
}
