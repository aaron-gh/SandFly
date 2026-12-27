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

package io.github.aaron_gh.sandfly.utils.input

import android.os.SystemClock
import java.time.Duration
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowSystemClock

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NavigationScrollTest {
  @Before
  @After
  fun resetNavigation() {
    ScrollEventInterpreter.resetNavigation()
  }

  @Test
  fun scrollSoonAfterNavigationInItsWindowFollowsIt() {
    // Chrome scrolled 46 ms after a swipe to show the web element it focused.
    assertTrue(ScrollEventInterpreter.followsNavigation(12, 10_046, 12, 10_000))
    assertTrue(ScrollEventInterpreter.followsNavigation(12, 10_750, 12, 10_000))
  }

  @Test
  fun otherScrollsDontFollowNavigation() {
    assertFalse(ScrollEventInterpreter.followsNavigation(12, 10_751, 12, 10_000))
    assertFalse(ScrollEventInterpreter.followsNavigation(13, 10_046, 12, 10_000))
    assertFalse(ScrollEventInterpreter.followsNavigation(12, 9_990, 12, 10_000))
    // Cleared by a touch.
    assertFalse(ScrollEventInterpreter.followsNavigation(12, 10_046, 12, -1))
  }

  @Test
  fun lateWebScrollStillFollowsTheFirstFlickDuringTheNextFlick() {
    val first = SystemClock.uptimeMillis()
    ScrollEventInterpreter.onBrowseNavigation(12)
    ShadowSystemClock.advanceBy(Duration.ofMillis(200))
    ScrollEventInterpreter.onTouchInteractionStart()
    assertTrue(ScrollEventInterpreter.followsBrowseNavigation(12, first + 120))
    ScrollEventInterpreter.onBrowseNavigation(12)

    assertTrue(ScrollEventInterpreter.followsBrowseNavigation(12, first + 120))
    assertFalse(ScrollEventInterpreter.followsBrowseNavigation(13, first + 120))
    assertFalse(ScrollEventInterpreter.followsBrowseNavigation(12, first - 1))
    assertFalse(ScrollEventInterpreter.followsBrowseNavigation(12, first + 951))
  }

  @Test
  fun directScrollClearsBrowseAttribution() {
    val first = SystemClock.uptimeMillis()
    ScrollEventInterpreter.onBrowseNavigation(12)
    ShadowSystemClock.advanceBy(Duration.ofMillis(200))
    ScrollEventInterpreter.clearNavigationAt(SystemClock.uptimeMillis())

    assertFalse(ScrollEventInterpreter.followsBrowseNavigation(12, first + 240))
  }

  @Test
  fun delayedDirectTouchEndsTheOlderPartOfABrowseSeries() {
    val first = SystemClock.uptimeMillis()
    ScrollEventInterpreter.onBrowseNavigation(12)
    ShadowSystemClock.advanceBy(Duration.ofMillis(200))
    ScrollEventInterpreter.onBrowseNavigation(12)

    ScrollEventInterpreter.clearNavigationAt(first + 160)

    assertFalse(ScrollEventInterpreter.followsBrowseNavigation(12, first + 180))
    assertTrue(ScrollEventInterpreter.followsBrowseNavigation(12, first + 240))
  }

  @Test
  fun ordinaryFocusInSameWindowKeepsOnlyAlreadyGeneratedBrowseScrolls() {
    val first = SystemClock.uptimeMillis()
    ScrollEventInterpreter.onBrowseNavigation(12)
    ShadowSystemClock.advanceBy(Duration.ofMillis(200))
    ScrollEventInterpreter.onNavigation(12)

    assertTrue(ScrollEventInterpreter.followsBrowseNavigation(12, first + 120))
    assertFalse(ScrollEventInterpreter.followsBrowseNavigation(12, first + 200))
    assertTrue(ScrollEventInterpreter.followsCurrentNavigation(12, first + 210))

    ScrollEventInterpreter.onTouchInteractionStart()
    assertFalse(ScrollEventInterpreter.followsCurrentNavigation(12, first + 210))
    assertTrue(ScrollEventInterpreter.followsBrowseNavigation(12, first + 120))
  }

  @Test
  fun ordinaryFocusInAnotherWindowEndsTheBrowseSeries() {
    val first = SystemClock.uptimeMillis()
    ScrollEventInterpreter.onBrowseNavigation(12)
    ScrollEventInterpreter.onNavigation(13)

    assertFalse(ScrollEventInterpreter.followsBrowseNavigation(12, first + 1))
  }

  @Test
  fun plainTouchStillClearsNativeNavigationAttribution() {
    ScrollEventInterpreter.onNavigation(12)
    ScrollEventInterpreter.onTouchInteractionStart()
    assertFalse(ScrollEventInterpreter.followsCurrentNavigation(12, SystemClock.uptimeMillis()))
  }
}
