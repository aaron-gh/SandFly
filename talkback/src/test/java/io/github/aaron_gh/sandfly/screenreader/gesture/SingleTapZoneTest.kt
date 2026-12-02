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

import android.graphics.Rect
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SingleTapZoneTest {
  private val button = Rect(100, 1000, 500, 1100)

  @Test
  fun tap_on_the_item_is_in_the_zone() {
    assertTrue(SingleTapZone.contains(button, 300f, 1050f, 0f, W, H))
  }

  @Test
  fun tap_beside_the_item_counts_within_the_distance_only() {
    assertTrue(SingleTapZone.contains(button, 300f, 1150f, 60f, W, H))
    assertFalse(SingleTapZone.contains(button, 300f, 1170f, 60f, W, H))
    assertFalse(SingleTapZone.contains(button, 300f, 1150f, 0f, W, H))
    assertTrue(SingleTapZone.contains(button, 40f, 940f, 60f, W, H))
  }

  @Test
  fun item_over_half_the_screen_has_no_distance_around_it() {
    val page = Rect(0, 200, 1080, 2000)
    assertTrue(SingleTapZone.contains(page, 500f, 1000f, 200f, W, H))
    assertFalse(SingleTapZone.contains(page, 500f, 2100f, 200f, W, H))
  }

  @Test
  fun unknown_bounds_are_no_zone() {
    assertFalse(SingleTapZone.contains(Rect(), 0f, 0f, 200f, W, H))
  }

  private companion object {
    const val W = 1080
    const val H = 2400
  }
}
