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

package io.github.aaron_gh.sandfly.screenreader.focusmanagement

import android.graphics.Rect
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Checks which list items count as lying between the focused item and a swipe's target. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class CoveredItemTest {
  // Google Messages on a 1080 x 2400 screen: the compose bar covers y 2169 to 2316, and the
  // message between these two is cut to the strip above the bar.
  private val above = Rect(21, 1857, 966, 2151)
  private val covered = Rect(21, 2151, 448, 2169)
  private val below = Rect(21, 2268, 966, 2400)

  @Test
  fun anItemBetweenCountsGoingEitherWay() {
    assertTrue(FocusProcessorForLogicalNavigation.liesBetween(covered, above, below, true))
    assertTrue(FocusProcessorForLogicalNavigation.liesBetween(covered, below, above, false))
  }

  @Test
  fun aTargetOnTheWrongSideHasNothingBetween() {
    assertFalse(FocusProcessorForLogicalNavigation.liesBetween(covered, below, above, true))
    assertFalse(FocusProcessorForLogicalNavigation.liesBetween(covered, above, below, false))
  }

  @Test
  fun itemsOutsideTheGapDoNotCount() {
    val beforePivot = Rect(21, 1740, 402, 1862)
    val pastTarget = Rect(21, 2400, 966, 2500)
    assertFalse(FocusProcessorForLogicalNavigation.liesBetween(beforePivot, above, below, true))
    assertFalse(FocusProcessorForLogicalNavigation.liesBetween(pastTarget, above, below, true))
    assertFalse(FocusProcessorForLogicalNavigation.liesBetween(Rect(), above, below, true))
  }

  private val list = Rect(0, 63, 1080, 2400)

  // 32 dp at 2.625 pixels per dp.
  private val minGap = 84

  @Test
  fun aGapBeforeACutOffTargetHidesAnItem() {
    assertTrue(FocusProcessorForLogicalNavigation.hidesItemBetween(above, below, list, true, minGap))
    // Message 98 wasn't in the tree at all: 97 ended at 2187 and 99 started at 2304.
    assertTrue(
      FocusProcessorForLogicalNavigation.hidesItemBetween(
        Rect(21, 2019, 966, 2187),
        Rect(21, 2304, 966, 2400),
        list,
        true,
        minGap,
      )
    )
  }

  @Test
  fun adjoiningItemsHideNothing() {
    val next = Rect(21, 2146, 966, 2400)
    assertFalse(FocusProcessorForLogicalNavigation.hidesItemBetween(above, next, list, true, minGap))
  }

  @Test
  fun aTargetClearOfTheEdgeHidesNothing() {
    val shown = Rect(21, 2268, 966, 2390)
    assertFalse(FocusProcessorForLogicalNavigation.hidesItemBetween(above, shown, list, true, minGap))
  }

  @Test
  fun goingBackTheTargetMustBeCutOffAtTheTop() {
    val top = Rect(21, 63, 966, 200)
    val pivot = Rect(21, 400, 966, 600)
    assertTrue(FocusProcessorForLogicalNavigation.hidesItemBetween(pivot, top, list, false, minGap))
    assertFalse(
      FocusProcessorForLogicalNavigation.hidesItemBetween(pivot, Rect(21, 100, 966, 200), list, false, minGap)
    )
  }

  @Test
  fun itemsSideBySideHaveNothingBetween() {
    val left = Rect(0, 100, 500, 400)
    val right = Rect(500, 100, 1000, 400)
    assertFalse(
      FocusProcessorForLogicalNavigation.liesBetween(Rect(400, 150, 600, 350), left, right, true)
    )
  }
}
