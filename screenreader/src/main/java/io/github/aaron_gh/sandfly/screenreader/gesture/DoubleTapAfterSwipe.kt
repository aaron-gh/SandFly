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

/**
 * Whether taps wait for a double tap with Single-tap to activate: the Double-tap after a swipe
 * setting. They do from when a swipe or a command focuses an item, or a one-finger swipe moves within
 * the focused item, such as by word, until the user touches an item, SandFly or the app focuses
 * another one, or the time limit passes.
 *
 * Times are in [android.os.SystemClock.uptimeMillis] milliseconds. Main thread.
 */
class DoubleTapAfterSwipe {
  private var enabled = false
  private var limitMs = 0L

  // The item a swipe or a command focused, and when, or NONE if there is none. Always NONE while
  // the setting is off.
  private var item: Any? = null
  private var focusedTime = NONE

  // The item that focus events last reported focused, whatever moved focus there.
  private var focused: Any? = null

  // Whether the last tap waits for its second tap.
  private var firstTapWaits = false

  // When the last one-finger swipe ran, or NONE.
  private var swipeTime = NONE

  /** Sets whether taps wait, and for how long after the swipe or command, or 0 for no limit. */
  fun configure(enabled: Boolean, limitMs: Long) {
    this.enabled = enabled
    this.limitMs = limitMs
    if (!enabled) {
      stop()
      focused = null
    }
  }

  /** Notes that [node] took focus at [time], from [source], a [FocusActionInfo.SourceAction]. */
  fun onFocused(source: Int, node: Any?, time: Long) {
    if (!enabled) return
    focused = node
    when (source) {
      FocusActionInfo.LOGICAL_NAVIGATION,
      FocusActionInfo.COMMAND -> {
        item = node
        focusedTime = time
      }
      FocusActionInfo.TOUCH_EXPLORATION -> stop()
      else ->
        if (node != null && swipeTime != NONE && time - swipeTime <= SWIPE_FOCUS_MS) {
          // Focus that a swipe moved by a path that doesn't name the swipe, such as in a web page.
          item = node
          focusedTime = time
        } else if (node == null || node != item) {
          stop()
        }
    }
  }

  /**
   * Notes that a one-finger swipe ran at [time] with [focusedItem] focused, or null if unknown. The
   * swipe may move within the focused item, such as by word or line, without focusing another item.
   * Each swipe starts the time limit again.
   */
  fun onSwipe(focusedItem: Any?, time: Long) {
    if (!enabled) return
    swipeTime = time
    val node = focused ?: focusedItem ?: item
    if (node != null) {
      item = node
      focusedTime = time
    }
  }

  /** Returns whether a tap whose finger went down at [downTime] waits for a second tap. */
  fun waits(downTime: Long): Boolean =
    focusedTime != NONE && (limitMs == 0L || downTime - focusedTime <= limitMs)

  /**
   * Returns whether the tap that has just lifted, whose finger went down at [downTime], waits for a
   * second tap.
   */
  fun onFirstTap(downTime: Long): Boolean {
    firstTapWaits = waits(downTime)
    return firstTapWaits
  }

  /**
   * Returns whether the double tap that has just ended runs the double-tap command: its first tap
   * waited for it, even if the time limit has passed since, and focus is still where it was.
   */
  fun onDoubleTap(): Boolean = firstTapWaits.also { firstTapWaits = false }

  /** Returns whether the last tap waits for its second tap, without ending the wait. */
  fun firstTapWaits(): Boolean = firstTapWaits

  private fun stop() {
    item = null
    focusedTime = NONE
    firstTapWaits = false
    swipeTime = NONE
  }

  private companion object {
    const val NONE = Long.MIN_VALUE

    // How long after a swipe a focus change counts as the swipe's.
    const val SWIPE_FOCUS_MS = 1000L
  }
}
