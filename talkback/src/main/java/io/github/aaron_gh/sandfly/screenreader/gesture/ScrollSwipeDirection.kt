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
import android.graphics.Rect
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat
import com.google.android.accessibility.talkback.focusmanagement.FocusProcessorForLogicalNavigation
import com.google.android.accessibility.utils.AccessibilityNodeInfoUtils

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
  fun forCommand(named: Int, gestureId: Int): Int =
    if (named != NONE) named else ofGesture(gestureId)

  /**
   * Whether [node] is a list the home app shows, such as its apps list, widget list or settings,
   * where scroll commands scroll instead of sending a swipe: it is shown, scrolls up and down and
   * covers half of the window [windowArea] pixels in size or more. Home screen pages scroll
   * sideways, and list widgets on them cover less.
   */
  @JvmStatic
  fun isHomeAppList(node: AccessibilityNodeInfoCompat, windowArea: Long): Boolean {
    if (windowArea <= 0 || !node.isVisibleToUser || !isVerticalList(node)) return false
    val bounds = Rect()
    node.getBoundsInScreen(bounds)
    return bounds.width().toLong() * bounds.height() * 2 >= windowArea
  }

  /**
   * Whether [node] scrolls up and down: it takes a scroll up, scroll down, page up or page down
   * action, or it is a collection that scrolls forward or back and not sideways. A view that only
   * scrolls forward or back with no collection, such as a launcher's home screen pages, doesn't
   * count.
   */
  @JvmStatic
  fun isVerticalList(node: AccessibilityNodeInfoCompat): Boolean {
    if (
      AccessibilityNodeInfoUtils.supportsAnyAction(
        node,
        AccessibilityActionCompat.ACTION_SCROLL_UP.id,
        AccessibilityActionCompat.ACTION_SCROLL_DOWN.id,
        AccessibilityActionCompat.ACTION_PAGE_UP.id,
        AccessibilityActionCompat.ACTION_PAGE_DOWN.id,
      )
    ) {
      return true
    }
    val forward = AccessibilityActionCompat.ACTION_SCROLL_FORWARD.id
    val backward = AccessibilityActionCompat.ACTION_SCROLL_BACKWARD.id
    return node.collectionInfo != null &&
      AccessibilityNodeInfoUtils.supportsAnyAction(node, forward, backward, forward, backward) &&
      !FocusProcessorForLogicalNavigation.scrollsSideways(node)
  }

  /**
   * Whether [node] is shown and can scroll its content up, toward its end, as Scroll up does: it
   * takes a page down or scroll down action, or scrolls forward and not sideways. On the lock
   * screen, such a notification list scrolls instead of the swipe that shows the PIN.
   */
  @JvmStatic
  fun scrollsTowardEnd(node: AccessibilityNodeInfoCompat): Boolean {
    if (!node.isVisibleToUser) return false
    val pageDown = AccessibilityActionCompat.ACTION_PAGE_DOWN.id
    val scrollDown = AccessibilityActionCompat.ACTION_SCROLL_DOWN.id
    if (
      AccessibilityNodeInfoUtils.supportsAnyAction(node, pageDown, scrollDown, pageDown, scrollDown)
    ) {
      return true
    }
    return AccessibilityNodeInfoUtils.supportsAction(
      node,
      AccessibilityActionCompat.ACTION_SCROLL_FORWARD.id,
    ) && !FocusProcessorForLogicalNavigation.scrollsSideways(node)
  }
}
