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
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import com.google.android.accessibility.talkback.gesture.ScrollSwipeDirection.DOWN
import com.google.android.accessibility.talkback.gesture.ScrollSwipeDirection.LEFT
import com.google.android.accessibility.talkback.gesture.ScrollSwipeDirection.NONE
import com.google.android.accessibility.talkback.gesture.ScrollSwipeDirection.RIGHT
import com.google.android.accessibility.talkback.gesture.ScrollSwipeDirection.UP
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ScrollSwipeDirectionTest {
  @Test
  fun straightSwipes_giveTheirDirection_withAnyNumberOfFingers() {
    assertEquals(UP, direction(AccessibilityService.GESTURE_SWIPE_UP))
    assertEquals(UP, direction(AccessibilityService.GESTURE_3_FINGER_SWIPE_UP))
    assertEquals(DOWN, direction(AccessibilityService.GESTURE_2_FINGER_SWIPE_DOWN))
    assertEquals(LEFT, direction(AccessibilityService.GESTURE_4_FINGER_SWIPE_LEFT))
    assertEquals(RIGHT, direction(AccessibilityService.GESTURE_3_FINGER_SWIPE_RIGHT))
  }

  @Test
  fun otherGestures_giveNone() {
    assertEquals(NONE, direction(AccessibilityService.GESTURE_SWIPE_RIGHT_AND_LEFT))
    assertEquals(NONE, direction(AccessibilityService.GESTURE_3_FINGER_DOUBLE_TAP))
    assertEquals(NONE, direction(-1))
  }

  private fun direction(gestureId: Int) = ScrollSwipeDirection.ofGesture(gestureId)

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

  private fun node(
    className: String,
    vararg actions: AccessibilityAction,
    collection: AccessibilityNodeInfo.CollectionInfo? = null,
    bounds: Rect = Rect(0, 0, 1000, 2000),
    visible: Boolean = true,
  ): AccessibilityNodeInfoCompat {
    val node = AccessibilityNodeInfo()
    node.className = className
    node.isScrollable = actions.isNotEmpty()
    node.isVisibleToUser = visible
    node.setBoundsInScreen(bounds)
    actions.forEach { node.addAction(it) }
    node.collectionInfo = collection
    return AccessibilityNodeInfoCompat.wrap(node)
  }

  private val window = 1000L * 2000

  @Test
  fun appsList_isAHomeAppList_atTheTopToo() {
    val list =
      node(
        RECYCLER_VIEW,
        AccessibilityAction.ACTION_SCROLL_FORWARD,
        collection = AccessibilityNodeInfo.CollectionInfo(30, 5, false),
      )
    assertTrue(ScrollSwipeDirection.isHomeAppList(list, window))
  }

  @Test
  fun listWithScrollDown_isAHomeAppList() {
    val list = node("android.widget.ListView", AccessibilityAction.ACTION_SCROLL_DOWN)
    assertTrue(ScrollSwipeDirection.isHomeAppList(list, window))
  }

  @Test
  fun homeScreenPages_areNotAHomeAppList() {
    // Launcher3 pages: a ScrollView class name, forward and page right, no collection.
    val pages =
      node(
        "android.widget.ScrollView",
        AccessibilityAction.ACTION_SCROLL_FORWARD,
        AccessibilityAction.ACTION_PAGE_RIGHT,
      )
    assertFalse(ScrollSwipeDirection.isHomeAppList(pages, window))
    // Pages that only scroll forward and back, with no collection.
    val plainPages = node("android.view.ViewGroup", AccessibilityAction.ACTION_SCROLL_BACKWARD)
    assertFalse(ScrollSwipeDirection.isHomeAppList(plainPages, window))
  }

  @Test
  fun horizontalAppsPages_areNotAHomeAppList() {
    val pages =
      node(
        RECYCLER_VIEW,
        AccessibilityAction.ACTION_SCROLL_FORWARD,
        collection = AccessibilityNodeInfo.CollectionInfo(1, 4, false),
      )
    assertFalse(ScrollSwipeDirection.isHomeAppList(pages, window))
  }

  @Test
  fun listWidgetOnAPage_isNotAHomeAppList() {
    val widget =
      node(
        "android.widget.ListView",
        AccessibilityAction.ACTION_SCROLL_DOWN,
        bounds = Rect(0, 0, 1000, 600),
      )
    assertFalse(ScrollSwipeDirection.isHomeAppList(widget, window))
  }

  @Test
  fun hiddenList_isNotAHomeAppList() {
    val list = node(RECYCLER_VIEW, AccessibilityAction.ACTION_SCROLL_DOWN, visible = false)
    assertFalse(ScrollSwipeDirection.isHomeAppList(list, window))
  }

  @Test
  fun notificationListThatScrollsForward_scrollsTowardEnd() {
    val list = node("android.widget.ScrollView", AccessibilityAction.ACTION_SCROLL_FORWARD)
    assertTrue(ScrollSwipeDirection.scrollsTowardEnd(list))
    val scrollsDown = node(VIEW_GROUP, AccessibilityAction.ACTION_SCROLL_DOWN)
    assertTrue(ScrollSwipeDirection.scrollsTowardEnd(scrollsDown))
  }

  @Test
  fun listAtItsEndOrSidewaysPager_doesNotScrollTowardEnd() {
    val atEnd = node("android.widget.ScrollView", AccessibilityAction.ACTION_SCROLL_BACKWARD)
    assertFalse(ScrollSwipeDirection.scrollsTowardEnd(atEnd))
    val mediaCarousel =
      node(
        "android.widget.HorizontalScrollView",
        AccessibilityAction.ACTION_SCROLL_FORWARD,
      )
    assertFalse(ScrollSwipeDirection.scrollsTowardEnd(mediaCarousel))
  }

  private companion object {
    const val RECYCLER_VIEW = "androidx.recyclerview.widget.RecyclerView"
    const val VIEW_GROUP = "android.view.ViewGroup"
  }
}
