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

/**
 * The direction a swipe that runs Move reading control down or forward, or up or backward, sets,
 * whichever of the two commands the swipe runs. Values, such as a slider's or Speech rate's,
 * increase for swipes up and towards the end of a line and decrease for swipes down and towards
 * the start of a line. The Scroll reading control scrolls forward for swipes down and towards the
 * end of a line, and back for swipes up and towards the start of a line.
 */
object SwipeValueDirection {

  /** A straight swipe, by the direction it changes a value in and scrolls in. */
  enum class Swipe(val increases: Boolean, val scrollsForward: Boolean) {
    UP(increases = true, scrollsForward = false),
    DOWN(increases = false, scrollsForward = true),
    TOWARDS_LINE_END(increases = true, scrollsForward = true),
    TOWARDS_LINE_START(increases = false, scrollsForward = false),
  }

  /**
   * The straight swipe [gestureId] is, or null for a gesture that isn't a straight swipe. With
   * [rtl], lines start on the right, so swipes left go towards the end of a line.
   */
  @JvmStatic
  fun of(gestureId: Int, rtl: Boolean): Swipe? =
    when (gestureId) {
      AccessibilityService.GESTURE_SWIPE_UP,
      AccessibilityService.GESTURE_2_FINGER_SWIPE_UP,
      AccessibilityService.GESTURE_3_FINGER_SWIPE_UP,
      AccessibilityService.GESTURE_4_FINGER_SWIPE_UP -> Swipe.UP
      AccessibilityService.GESTURE_SWIPE_DOWN,
      AccessibilityService.GESTURE_2_FINGER_SWIPE_DOWN,
      AccessibilityService.GESTURE_3_FINGER_SWIPE_DOWN,
      AccessibilityService.GESTURE_4_FINGER_SWIPE_DOWN -> Swipe.DOWN
      AccessibilityService.GESTURE_SWIPE_RIGHT,
      AccessibilityService.GESTURE_2_FINGER_SWIPE_RIGHT,
      AccessibilityService.GESTURE_3_FINGER_SWIPE_RIGHT,
      AccessibilityService.GESTURE_4_FINGER_SWIPE_RIGHT ->
        if (rtl) Swipe.TOWARDS_LINE_START else Swipe.TOWARDS_LINE_END
      AccessibilityService.GESTURE_SWIPE_LEFT,
      AccessibilityService.GESTURE_2_FINGER_SWIPE_LEFT,
      AccessibilityService.GESTURE_3_FINGER_SWIPE_LEFT,
      AccessibilityService.GESTURE_4_FINGER_SWIPE_LEFT ->
        if (rtl) Swipe.TOWARDS_LINE_END else Swipe.TOWARDS_LINE_START
      else -> null
    }

  /**
   * Whether a command increases a value: as [swipe] says, or otherwise, for the commands' other
   * uses, when [isNext] is false, as Move reading control up or backward, on swipe up by default,
   * increases it.
   */
  @JvmStatic
  fun commandIncreases(isNext: Boolean, swipe: Swipe?): Boolean = swipe?.increases ?: !isNext

  /**
   * Whether a command scrolls forward with the Scroll reading control: as [swipe] says, or
   * otherwise, for keyboard shortcuts, braille displays and other gestures, when [isNext] is false,
   * as before.
   */
  @JvmStatic
  fun commandScrollsForward(isNext: Boolean, swipe: Swipe?): Boolean =
    swipe?.scrollsForward ?: !isNext
}
