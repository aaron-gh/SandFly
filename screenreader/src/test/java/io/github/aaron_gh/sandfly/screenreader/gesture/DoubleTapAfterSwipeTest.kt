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

import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionInfo
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DoubleTapAfterSwipeTest {
  private val taps = DoubleTapAfterSwipe().apply { configure(enabled = true, limitMs = 0) }

  private fun focus(source: Int, node: Any? = "item", time: Long = 1000) =
    taps.onFocused(source, node, time)

  @Test
  fun taps_wait_after_a_swipe_or_a_command_only() {
    assertFalse(taps.waits(1000))
    focus(FocusActionInfo.LOGICAL_NAVIGATION)
    assertTrue(taps.waits(1000_000))
    focus(FocusActionInfo.TOUCH_EXPLORATION)
    assertFalse(taps.waits(1000_000))
    focus(FocusActionInfo.COMMAND)
    assertTrue(taps.waits(1000_000))
    focus(FocusActionInfo.SCREEN_STATE_CHANGE, "first item of a new screen")
    assertFalse(taps.waits(1000_000))
  }

  @Test
  fun the_same_item_focused_again_by_sandfly_or_the_app_keeps_taps_waiting() {
    focus(FocusActionInfo.LOGICAL_NAVIGATION)
    focus(FocusActionInfo.UNKNOWN)
    assertTrue(taps.waits(2000))
    focus(FocusActionInfo.UNKNOWN, node = null)
    assertFalse(taps.waits(2000))
  }

  @Test
  fun taps_wait_until_the_time_limit_after_the_last_swipe() {
    taps.configure(enabled = true, limitMs = 3000)
    focus(FocusActionInfo.LOGICAL_NAVIGATION, time = 1000)
    assertTrue(taps.waits(4000))
    assertFalse(taps.waits(4001))
    focus(FocusActionInfo.LOGICAL_NAVIGATION, "next item", time = 3000)
    assertTrue(taps.waits(6000))
    assertFalse(taps.waits(6001))
  }

  @Test
  fun a_double_tap_whose_first_tap_was_in_time_counts() {
    taps.configure(enabled = true, limitMs = 3000)
    focus(FocusActionInfo.LOGICAL_NAVIGATION, time = 1000)
    assertTrue(taps.onFirstTap(3990))
    assertTrue(taps.onDoubleTap())
    assertFalse(taps.onFirstTap(4100))
    assertFalse(taps.onDoubleTap())
  }

  @Test
  fun a_touched_item_between_the_taps_ends_the_double_tap() {
    focus(FocusActionInfo.LOGICAL_NAVIGATION)
    assertTrue(taps.onFirstTap(2000))
    focus(FocusActionInfo.TOUCH_EXPLORATION, "touched item")
    assertFalse(taps.onDoubleTap())
  }

  @Test
  fun off_no_tap_waits() {
    focus(FocusActionInfo.LOGICAL_NAVIGATION)
    taps.configure(enabled = false, limitMs = 0)
    assertFalse(taps.waits(1000))
    focus(FocusActionInfo.LOGICAL_NAVIGATION)
    assertFalse(taps.onFirstTap(1000))
    assertFalse(taps.onDoubleTap())
  }

  @Test
  fun a_swipe_within_the_focused_item_makes_taps_wait() {
    focus(FocusActionInfo.TOUCH_EXPLORATION)
    assertFalse(taps.waits(2000))
    // A swipe down by word leaves focus on the touched item.
    taps.onSwipe("item", 2000)
    assertTrue(taps.waits(2500))
    focus(FocusActionInfo.TOUCH_EXPLORATION, time = 3000)
    assertFalse(taps.waits(3500))
  }

  @Test
  fun each_swipe_starts_the_time_limit_again_for_the_focused_item() {
    taps.configure(enabled = true, limitMs = 2000)
    focus(FocusActionInfo.LOGICAL_NAVIGATION, time = 1000)
    // The caller no longer knows the focused item, as after content scrolled.
    taps.onSwipe(null, 2000)
    taps.onSwipe(null, 3000)
    assertTrue(taps.waits(5000))
    assertFalse(taps.waits(5001))
  }

  @Test
  fun a_swipe_after_a_touch_makes_taps_wait_without_the_callers_item() {
    focus(FocusActionInfo.TOUCH_EXPLORATION)
    taps.onSwipe(null, 2000)
    assertTrue(taps.waits(2500))
  }

  @Test
  fun focus_moved_soon_after_a_swipe_counts_as_the_swipes() {
    taps.onSwipe(null, 2000)
    focus(FocusActionInfo.UNKNOWN, "heading", time = 2400)
    assertTrue(taps.waits(2500))
    focus(FocusActionInfo.UNKNOWN, "other item", time = 9000)
    assertFalse(taps.waits(9500))
  }

  @Test
  fun swipes_do_nothing_while_the_setting_is_off() {
    taps.configure(enabled = false, limitMs = 0)
    taps.onSwipe("item", 2000)
    assertFalse(taps.waits(2500))
  }

}
