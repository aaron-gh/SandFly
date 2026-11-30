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

import android.accessibilityservice.AccessibilityService
import com.google.android.accessibility.talkback.gesture.ScrollSwipeDirection.DOWN
import com.google.android.accessibility.talkback.gesture.ScrollSwipeDirection.LEFT
import com.google.android.accessibility.talkback.gesture.ScrollSwipeDirection.NONE
import com.google.android.accessibility.talkback.gesture.ScrollSwipeDirection.RIGHT
import com.google.android.accessibility.talkback.gesture.ScrollSwipeDirection.UP
import org.junit.Assert.assertEquals
import org.junit.Test

class ScrollSwipeDirectionTest {
  @Test
  fun straightSwipes_giveTheirDirection_withAnyNumberOfFingers() {
    assertEquals(UP, ScrollSwipeDirection.ofGesture(AccessibilityService.GESTURE_SWIPE_UP))
    assertEquals(UP, ScrollSwipeDirection.ofGesture(AccessibilityService.GESTURE_3_FINGER_SWIPE_UP))
    assertEquals(DOWN, ScrollSwipeDirection.ofGesture(AccessibilityService.GESTURE_2_FINGER_SWIPE_DOWN))
    assertEquals(LEFT, ScrollSwipeDirection.ofGesture(AccessibilityService.GESTURE_4_FINGER_SWIPE_LEFT))
    assertEquals(RIGHT, ScrollSwipeDirection.ofGesture(AccessibilityService.GESTURE_3_FINGER_SWIPE_RIGHT))
  }

  @Test
  fun otherGestures_giveNone() {
    assertEquals(NONE, ScrollSwipeDirection.ofGesture(AccessibilityService.GESTURE_SWIPE_RIGHT_AND_LEFT))
    assertEquals(NONE, ScrollSwipeDirection.ofGesture(AccessibilityService.GESTURE_3_FINGER_DOUBLE_TAP))
    assertEquals(NONE, ScrollSwipeDirection.ofGesture(-1))
  }

  @Test
  fun namedDirection_winsOverTheGesture() {
    assertEquals(
      UP,
      ScrollSwipeDirection.forCommand(UP, AccessibilityService.GESTURE_3_FINGER_SWIPE_DOWN),
    )
    assertEquals(LEFT, ScrollSwipeDirection.forCommand(LEFT, -1))
  }

  @Test
  fun forwardAndBack_takeTheGestureDirection() {
    assertEquals(
      UP,
      ScrollSwipeDirection.forCommand(NONE, AccessibilityService.GESTURE_3_FINGER_SWIPE_UP),
    )
    assertEquals(
      RIGHT,
      ScrollSwipeDirection.forCommand(NONE, AccessibilityService.GESTURE_2_FINGER_SWIPE_RIGHT),
    )
    assertEquals(
      NONE,
      ScrollSwipeDirection.forCommand(NONE, AccessibilityService.GESTURE_SWIPE_LEFT_AND_RIGHT),
    )
  }
}
