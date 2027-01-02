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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DotPlacementTest {

  @Test
  fun dotsArePlacedInDotNumberOrder() {
    val placement = DotPlacement(dotCount = 6, minSpacing = 50f)
    assertEquals(1, placement.nextDot)
    for (dot in 1..6) {
      assertFalse(placement.isDone)
      assertEquals(0, placement.place(dot * 100f, 200f))
      assertEquals(dot, placement.placedCount)
    }
    assertTrue(placement.isDone)
    assertEquals(listOf(100f, 200f, 300f, 400f, 500f, 600f), placement.points().map { it.x })
  }

  @Test
  fun placeTooCloseToADotPlacedBefore_isRefused() {
    val placement = DotPlacement(dotCount = 6, minSpacing = 50f)
    placement.place(100f, 100f)
    placement.place(200f, 100f)
    // Dot 3 within 50 pixels of dot 1.
    assertEquals(1, placement.place(130f, 120f))
    assertEquals(3, placement.nextDot)
    assertEquals(2, placement.placedCount)
    assertEquals(0, placement.place(300f, 100f))
    assertEquals(4, placement.nextDot)
  }

  @Test
  fun eightDots_needEightPlaces() {
    val placement = DotPlacement(dotCount = 8, minSpacing = 10f)
    repeat(6) { placement.place(it * 100f, 0f) }
    assertFalse(placement.isDone)
    assertEquals(emptyList<PointF>(), placement.points())
    repeat(2) { placement.place(1000f + it * 100f, 0f) }
    assertTrue(placement.isDone)
    assertEquals(8, placement.points().size)
    // Nothing more is placed once done.
    assertEquals(0, placement.place(5000f, 0f))
    assertEquals(8, placement.points().size)
  }

  @Test
  fun matchesOrder_whenTheSortedPlacesGetTheirOwnDots() {
    val byDot = (1..6).map { PointF(it * 10f, 0f) }
    // The layout sorts dots 1 2 3 then 4 5 6, with dot numbers 1 2 3 4 5 6.
    assertTrue(DotPlacement.matchesOrder(byDot, byDot.toList(), intArrayOf(1, 2, 3, 4, 5, 6)))
    // A layout that sorts them 4 5 6 1 2 3, as reversed dots do.
    val reversedSort = byDot.subList(3, 6) + byDot.subList(0, 3)
    assertTrue(DotPlacement.matchesOrder(byDot, reversedSort, intArrayOf(4, 5, 6, 1, 2, 3)))
  }

  @Test
  fun matchesOrder_isFalseWhenAPlaceWouldLoadAsAnotherDot() {
    val byDot = (1..6).map { PointF(it * 10f, 0f) }
    // Dots 1 and 4 swapped places in the sort.
    val sorted = listOf(byDot[3], byDot[1], byDot[2], byDot[0], byDot[4], byDot[5])
    assertFalse(DotPlacement.matchesOrder(byDot, sorted, intArrayOf(1, 2, 3, 4, 5, 6)))
    // Equal coordinates aren't the same place.
    val copies = byDot.map { PointF(it.x, it.y) }
    assertFalse(DotPlacement.matchesOrder(byDot, copies, intArrayOf(1, 2, 3, 4, 5, 6)))
    assertFalse(DotPlacement.matchesOrder(byDot, byDot.take(5), intArrayOf(1, 2, 3, 4, 5)))
  }
}
