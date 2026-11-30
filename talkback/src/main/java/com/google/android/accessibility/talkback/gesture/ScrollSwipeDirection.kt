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

/**
 * The direction of the swipe a scroll command sends to the lock screen or the home screen, which
 * never get the gesture that ran it, whatever gesture or number of fingers that is.
 */
object ScrollSwipeDirection {
  const val NONE = 0
  const val UP = 1
  const val DOWN = 2
  const val LEFT = 3
  const val RIGHT = 4

  /** The direction of the straight swipe [gestureId], with one to four fingers, or [NONE]. */
  @JvmStatic
  fun ofGesture(gestureId: Int): Int =
    when (gestureId) {
      AccessibilityService.GESTURE_SWIPE_UP,
      AccessibilityService.GESTURE_2_FINGER_SWIPE_UP,
      AccessibilityService.GESTURE_3_FINGER_SWIPE_UP,
      AccessibilityService.GESTURE_4_FINGER_SWIPE_UP -> UP
      AccessibilityService.GESTURE_SWIPE_DOWN,
      AccessibilityService.GESTURE_2_FINGER_SWIPE_DOWN,
      AccessibilityService.GESTURE_3_FINGER_SWIPE_DOWN,
      AccessibilityService.GESTURE_4_FINGER_SWIPE_DOWN -> DOWN
      AccessibilityService.GESTURE_SWIPE_LEFT,
      AccessibilityService.GESTURE_2_FINGER_SWIPE_LEFT,
      AccessibilityService.GESTURE_3_FINGER_SWIPE_LEFT,
      AccessibilityService.GESTURE_4_FINGER_SWIPE_LEFT -> LEFT
      AccessibilityService.GESTURE_SWIPE_RIGHT,
      AccessibilityService.GESTURE_2_FINGER_SWIPE_RIGHT,
      AccessibilityService.GESTURE_3_FINGER_SWIPE_RIGHT,
      AccessibilityService.GESTURE_4_FINGER_SWIPE_RIGHT -> RIGHT
      else -> NONE
    }

  /**
   * The direction of the swipe for a scroll command: [named], the direction of Scroll up, down,
   * left or right, or for Scroll forward and Scroll back, which name none, the direction of
   * [gestureId] when it is a straight swipe, such as three fingers up in the VoiceOver layout or
   * two fingers up for Scroll back in the BlackBerry layout.
   */
  @JvmStatic
  fun forCommand(named: Int, gestureId: Int): Int = if (named != NONE) named else ofGesture(gestureId)
}
