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

import org.junit.Assert.assertEquals
import org.junit.Test

class SwipeReportDelayTest {
  private val delay = SwipeReportDelay()

  @Test
  fun before_enough_swipes_the_default_holds() {
    repeat(3) { delay.record(8) }
    assertEquals(SwipeReportDelay.DEFAULT_FLOOR_MS, delay.floorMs())
  }

  @Test
  fun a_screen_that_reports_movement_late_raises_the_floor() {
    // The Nothing Phone (3a) reported swipes' first movement 35-46 ms after the finger down.
    listOf(42L, 46L, 39L, 35L, 23L, 35L, 39L, 39L, 44L, 38L, 43L, 39L).forEach(delay::record)
    assertEquals(53, delay.floorMs())
  }

  @Test
  fun a_screen_that_reports_movement_early_lowers_it() {
    repeat(8) { delay.record(8) }
    assertEquals(18, delay.floorMs())
  }

  @Test
  fun only_recent_swipes_count() {
    repeat(16) { delay.record(80) }
    repeat(16) { delay.record(8) }
    assertEquals(18, delay.floorMs())
  }
}
