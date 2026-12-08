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

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Checks when a swipe that keeps finding nothing after its pivot may scroll again. Robolectric runs
 * it because the class under test needs Android to load.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ScrollLimitTest {

  @Test
  fun limitsOnlyAPivotThatIsTheScrolledListItself() {
    assertTrue(FocusProcessorForLogicalNavigation.limitsRepeatedScroll(true, true))
    // A post taller than many screens, inside the list, scrolls until the next item shows.
    assertFalse(FocusProcessorForLogicalNavigation.limitsRepeatedScroll(false, true))
  }

  @Test
  fun leavesASearchThatDoesNotScrollAlone() {
    assertFalse(FocusProcessorForLogicalNavigation.limitsRepeatedScroll(true, false))
  }

  @Test
  fun offWatchesScrollsAgainAfterTenScrolls() {
    // The first scroll counts as attempt 0, so the eleventh scroll is the last.
    assertTrue(within(attempt = 1, maxAttempts = PHONE, deltaSumY = PAGE))
    assertTrue(within(attempt = PHONE, maxAttempts = PHONE, deltaSumY = PHONE * PAGE))
  }

  @Test
  fun offWatchesStopsAfterElevenScrolls() {
    assertFalse(within(attempt = PHONE + 1, maxAttempts = PHONE, deltaSumY = (PHONE + 1) * PAGE))
  }

  @Test
  fun onWatchesScrollsAgainUpToAHundredScrolls() {
    assertTrue(within(attempt = WATCH, maxAttempts = WATCH, deltaSumY = PAGE))
    assertFalse(within(attempt = WATCH + 1, maxAttempts = WATCH, deltaSumY = PAGE))
  }

  @Test
  fun stopsOnceTheScrollsHaveMovedTheListAHundredScreensDown() {
    assertTrue(within(attempt = 5, deltaSumY = 100 * HEIGHT - 1))
    assertFalse(within(attempt = 5, deltaSumY = 100 * HEIGHT))
  }

  @Test
  fun stopsOnceTheScrollsHaveMovedTheListAHundredScreensUp() {
    assertTrue(within(attempt = 5, deltaSumY = -(100 * HEIGHT - 1)))
    assertFalse(within(attempt = 5, deltaSumY = -100 * HEIGHT))
  }

  @Test
  fun stopsOnceTheScrollsHaveMovedTheListAHundredScreensSideways() {
    assertTrue(within(attempt = 5, deltaSumX = 100 * WIDTH - 1))
    assertFalse(within(attempt = 5, deltaSumX = 100 * WIDTH))
    assertTrue(within(attempt = 5, deltaSumX = -(100 * WIDTH - 1)))
    assertFalse(within(attempt = 5, deltaSumX = -100 * WIDTH))
  }

  @Test
  fun withoutScrollDeltasCountsOnlyTheScrolls() {
    // Before Android P the sums of the deltas stay 0.
    assertTrue(within(attempt = PHONE, maxAttempts = PHONE))
    assertFalse(within(attempt = PHONE + 1, maxAttempts = PHONE))
  }

  private fun within(
    attempt: Int,
    maxAttempts: Int = PHONE,
    deltaSumX: Int = 0,
    deltaSumY: Int = 0,
  ): Boolean =
    FocusProcessorForLogicalNavigation.withinScrollLimits(
      attempt,
      maxAttempts,
      deltaSumX,
      deltaSumY,
      WIDTH,
      HEIGHT,
    )

  private companion object {
    const val PHONE = FocusProcessorForLogicalNavigation.MAX_ELEMENT_AUTO_SCROLL_ATTEMPT
    const val WATCH = FocusProcessorForLogicalNavigation.MAX_MULTIPLE_AUTO_SCROLL_ATTEMPT
    const val WIDTH = 1080
    const val HEIGHT = 2244
    const val PAGE = 2000
  }
}
