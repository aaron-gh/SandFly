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

package com.google.android.accessibility.talkback.selector

import android.accessibilityservice.AccessibilityService
import com.google.android.accessibility.talkback.selector.SwipeValueDirection.Swipe
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SwipeValueDirectionTest {

  private fun increases(gestureId: Int, rtl: Boolean): Boolean? =
    SwipeValueDirection.of(gestureId, rtl)?.increases

  private fun scrollsForward(gestureId: Int, rtl: Boolean): Boolean? =
    SwipeValueDirection.of(gestureId, rtl)?.scrollsForward

  @Test
  fun swipeUpIncreasesAndSwipeDownDecreases() {
    for (rtl in listOf(false, true)) {
      assertEquals(true, increases(AccessibilityService.GESTURE_SWIPE_UP, rtl))
      assertEquals(false, increases(AccessibilityService.GESTURE_SWIPE_DOWN, rtl))
    }
  }

  @Test
  fun swipeRightIncreasesAndSwipeLeftDecreases() {
    assertEquals(true, increases(AccessibilityService.GESTURE_SWIPE_RIGHT, /* rtl= */ false))
    assertEquals(false, increases(AccessibilityService.GESTURE_SWIPE_LEFT, /* rtl= */ false))
  }

  @Test
  fun rightToLeft_swipeLeftIncreasesAndSwipeRightDecreases() {
    assertEquals(true, increases(AccessibilityService.GESTURE_SWIPE_LEFT, /* rtl= */ true))
    assertEquals(false, increases(AccessibilityService.GESTURE_SWIPE_RIGHT, /* rtl= */ true))
  }

  @Test
  fun multiFingerSwipesFollowTheirDirection() {
    assertEquals(true, increases(AccessibilityService.GESTURE_2_FINGER_SWIPE_RIGHT, false))
    assertEquals(false, increases(AccessibilityService.GESTURE_3_FINGER_SWIPE_LEFT, false))
    assertEquals(true, increases(AccessibilityService.GESTURE_4_FINGER_SWIPE_UP, false))
    assertEquals(false, increases(AccessibilityService.GESTURE_2_FINGER_SWIPE_DOWN, false))
    assertEquals(true, scrollsForward(AccessibilityService.GESTURE_2_FINGER_SWIPE_RIGHT, false))
    assertEquals(false, scrollsForward(AccessibilityService.GESTURE_3_FINGER_SWIPE_LEFT, false))
    assertEquals(false, scrollsForward(AccessibilityService.GESTURE_4_FINGER_SWIPE_UP, false))
    assertEquals(true, scrollsForward(AccessibilityService.GESTURE_2_FINGER_SWIPE_DOWN, false))
  }

  @Test
  fun scroll_swipeDownAndRightScrollForward_swipeUpAndLeftScrollBack() {
    assertEquals(true, scrollsForward(AccessibilityService.GESTURE_SWIPE_DOWN, false))
    assertEquals(true, scrollsForward(AccessibilityService.GESTURE_SWIPE_RIGHT, false))
    assertEquals(false, scrollsForward(AccessibilityService.GESTURE_SWIPE_UP, false))
    assertEquals(false, scrollsForward(AccessibilityService.GESTURE_SWIPE_LEFT, false))
  }

  @Test
  fun scroll_rightToLeft_swipeLeftScrollsForwardAndSwipeRightBack() {
    assertEquals(true, scrollsForward(AccessibilityService.GESTURE_SWIPE_LEFT, /* rtl= */ true))
    assertEquals(false, scrollsForward(AccessibilityService.GESTURE_SWIPE_RIGHT, /* rtl= */ true))
    assertEquals(true, scrollsForward(AccessibilityService.GESTURE_SWIPE_DOWN, /* rtl= */ true))
    assertEquals(false, scrollsForward(AccessibilityService.GESTURE_SWIPE_UP, /* rtl= */ true))
  }

  @Test
  fun otherGesturesLeaveTheDirectionOpen() {
    for (gesture in
      listOf(
        AccessibilityService.GESTURE_DOUBLE_TAP,
        AccessibilityService.GESTURE_SWIPE_UP_AND_DOWN,
        AccessibilityService.GESTURE_SWIPE_RIGHT_AND_LEFT,
      )) {
      assertNull(SwipeValueDirection.of(gesture, /* rtl= */ false))
      assertNull(SwipeValueDirection.of(gesture, /* rtl= */ true))
    }
  }

  @Test
  fun withoutSwipe_moveUpOrBackwardIncreases() {
    // Keyboard, braille display and gestures other than straight swipes: Move reading control up
    // or backward, on swipe up by default, increases a slider.
    assertTrue(SwipeValueDirection.commandIncreases(/* isNext= */ false, null))
    assertFalse(SwipeValueDirection.commandIncreases(/* isNext= */ true, null))
  }

  @Test
  fun withoutSwipe_moveUpOrBackwardScrollsForward() {
    // Keyboard, braille display and gestures other than straight swipes keep the earlier scroll
    // direction: Move reading control down or forward scrolls back.
    assertTrue(SwipeValueDirection.commandScrollsForward(/* isNext= */ false, null))
    assertFalse(SwipeValueDirection.commandScrollsForward(/* isNext= */ true, null))
  }

  @Test
  fun reassignedSwipes_directionFollowsTheSwipe() {
    // Move reading control down or forward on swipe right (report #623) increases a slider and,
    // report #751, scrolls forward.
    assertTrue(SwipeValueDirection.commandIncreases(/* isNext= */ true, Swipe.TOWARDS_LINE_END))
    assertTrue(
      SwipeValueDirection.commandScrollsForward(/* isNext= */ true, Swipe.TOWARDS_LINE_END)
    )
    // Move reading control up or backward on swipe left decreases it and scrolls back.
    assertFalse(
      SwipeValueDirection.commandIncreases(/* isNext= */ false, Swipe.TOWARDS_LINE_START)
    )
    assertFalse(
      SwipeValueDirection.commandScrollsForward(/* isNext= */ false, Swipe.TOWARDS_LINE_START)
    )
  }

  @Test
  fun defaultSwipes_scrollDirection() {
    // Swipe down runs Move reading control down or forward by default and scrolls forward.
    assertTrue(SwipeValueDirection.commandScrollsForward(/* isNext= */ true, Swipe.DOWN))
    assertFalse(SwipeValueDirection.commandScrollsForward(/* isNext= */ false, Swipe.UP))
  }
}
