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

package com.google.android.accessibility.talkback.gesture

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExploredTapDoubleTapTest {
  private val taps = ExploredTapDoubleTap()

  private fun exploredTap(down: Long = 1000, end: Long = 1080) =
    taps.onExploredTouchEnded(down, end, 100f, 200f, MAX_TAP)

  @Test
  fun explored_tap_then_quick_tap_nearby_is_a_double_tap() {
    exploredTap()
    assertTrue(taps.onDown(1200, 110f, 210f, GAP, SLOP))
    assertTrue(taps.onUp(1260, 112f, 212f, MAX_TAP, TOUCH_SLOP))
  }

  @Test
  fun explored_touch_longer_than_a_tap_is_no_first_tap() {
    exploredTap(end = 1000 + MAX_TAP + 1)
    assertFalse(taps.onDown(1250, 100f, 200f, GAP, SLOP))
  }

  @Test
  fun second_touch_too_late_or_too_far_is_no_second_tap() {
    exploredTap()
    assertFalse(taps.onDown(1080 + GAP + 1, 100f, 200f, GAP, SLOP))
    exploredTap()
    assertFalse(taps.onDown(1200, 100f + SLOP + 1, 200f, GAP, SLOP))
  }

  @Test
  fun second_touch_held_or_moved_is_no_tap() {
    exploredTap()
    taps.onDown(1200, 100f, 200f, GAP, SLOP)
    assertFalse(taps.onUp(1200 + MAX_TAP + 1, 100f, 200f, MAX_TAP, TOUCH_SLOP))
    exploredTap()
    taps.onDown(1200, 100f, 200f, GAP, SLOP)
    assertFalse(taps.onUp(1250, 100f + TOUCH_SLOP + 1, 200f, MAX_TAP, TOUCH_SLOP))
  }

  @Test
  fun a_first_tap_serves_one_double_tap_only() {
    exploredTap()
    assertTrue(taps.onDown(1200, 100f, 200f, GAP, SLOP))
    assertTrue(taps.onUp(1250, 100f, 200f, MAX_TAP, TOUCH_SLOP))
    assertFalse(taps.onDown(1300, 100f, 200f, GAP, SLOP))
    assertFalse(taps.onUp(1350, 100f, 200f, MAX_TAP, TOUCH_SLOP))
  }

  @Test
  fun reset_forgets_the_waiting_tap() {
    exploredTap()
    taps.onDown(1200, 100f, 200f, GAP, SLOP)
    taps.reset()
    assertFalse(taps.onUp(1250, 100f, 200f, MAX_TAP, TOUCH_SLOP))
  }

  @Test
  fun up_without_a_possible_second_tap_is_nothing() {
    assertFalse(taps.onUp(1250, 100f, 200f, MAX_TAP, TOUCH_SLOP))
  }

  private companion object {
    const val MAX_TAP = 150L
    const val GAP = 250L
    const val SLOP = 260f
    const val TOUCH_SLOP = 21f
  }
}
