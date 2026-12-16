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

import android.accessibilityservice.AccessibilityService

/**
 * Tap to move focus: while it is on, a one-finger tap runs what a one-finger swipe right runs, or
 * what a swipe left runs after a swipe left, until the next swipe right. A double tap still runs
 * the double-tap command, and a finger held or moved on the screen still explores it. Turned on
 * and off by its command; it is off each time SandFly starts.
 *
 * Only SandFly's own gesture detection, from Android 13, sees the taps.
 */
object TapToMoveFocus {
  @Volatile private var on = false

  // Whether a tap repeats a swipe right, rather than a swipe left.
  @Volatile private var forward = true

  /** Whether taps move focus. */
  @JvmStatic fun isOn(): Boolean = on

  /** Turns tap to move focus on or off, with taps moving forward. Returns whether it is on. */
  @JvmStatic
  fun toggle(): Boolean {
    forward = true
    on = !on
    return on
  }

  /** Notes that the one-finger gesture [gestureId] ran, which sets the direction of taps. */
  @JvmStatic
  fun onGesture(gestureId: Int) {
    if (!on) return
    when (gestureId) {
      AccessibilityService.GESTURE_SWIPE_RIGHT -> forward = true
      AccessibilityService.GESTURE_SWIPE_LEFT -> forward = false
    }
  }

  /** The gesture whose command a tap runs: a one-finger swipe right or left. */
  @JvmStatic
  fun tapGesture(): Int =
    if (forward) AccessibilityService.GESTURE_SWIPE_RIGHT else AccessibilityService.GESTURE_SWIPE_LEFT

  /** Turns tap to move focus off, as SandFly stops. */
  @JvmStatic
  fun stop() {
    on = false
    forward = true
  }
}
