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

package com.google.android.accessibility.talkback.focusmanagement

import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import java.time.Duration
import com.google.android.accessibility.utils.traversal.OrderedTraversalStrategy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowSystemClock
import org.robolectric.util.ReflectionHelpers
import org.robolectric.util.ReflectionHelpers.ClassParameter

/** Which events throw the saved order away. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TraversalTreeCacheInvalidationTest {
  private val window = 7
  private val otherWindow = 8
  private lateinit var root: AccessibilityNodeInfoCompat

  @Before
  fun setUp() {
    TraversalTreeCache.clear("test")
    TraversalTreeCache.ownInputFocusUntil = 0L
    val info = AccessibilityNodeInfo.obtain()
    ReflectionHelpers.setField(info, "mSourceNodeId", 1L)
    ReflectionHelpers.setField(info, "mWindowId", window)
    info.isVisibleToUser = true
    root = AccessibilityNodeInfoCompat.wrap(info)
    TraversalTreeCache.put(root, OrderedTraversalStrategy(root))
  }

  private fun saved(): Boolean = TraversalTreeCache.rootFor(root) != null

  private fun event(type: Int, windowId: Int = window): AccessibilityEvent {
    val event = AccessibilityEvent(type)
    ReflectionHelpers.setField(event, "mSourceWindowId", windowId)
    return event
  }

  private fun windowsChanged(windowId: Int, changes: Int): AccessibilityEvent {
    val event = event(AccessibilityEvent.TYPE_WINDOWS_CHANGED, windowId)
    ReflectionHelpers.callInstanceMethod<Any>(
      event,
      "setWindowChanges",
      ClassParameter.from(Int::class.javaPrimitiveType, changes),
    )
    return event
  }

  @Test
  fun focusChangesOfTheWindowKeepTheOrder() {
    TraversalTreeCache.onAccessibilityEvent(
      windowsChanged(
        window,
        AccessibilityEvent.WINDOWS_CHANGE_ACTIVE or
          AccessibilityEvent.WINDOWS_CHANGE_FOCUSED or
          AccessibilityEvent.WINDOWS_CHANGE_ACCESSIBILITY_FOCUSED,
      )
    )
    TraversalTreeCache.onAccessibilityEvent(
      windowsChanged(window, AccessibilityEvent.WINDOWS_CHANGE_TITLE)
    )
    assertTrue(saved())
    assertTrue(TraversalTreeCache.holdsCurrent(root))
  }

  @Test
  fun changesOfOtherWindowsKeepTheOrder() {
    TraversalTreeCache.onAccessibilityEvent(
      windowsChanged(otherWindow, AccessibilityEvent.WINDOWS_CHANGE_ADDED)
    )
    TraversalTreeCache.onAccessibilityEvent(
      windowsChanged(otherWindow, AccessibilityEvent.WINDOWS_CHANGE_BOUNDS)
    )
    assertTrue(saved())
  }

  @Test
  fun boundsOrRemovalOfTheWindowThrowTheOrderAway() {
    TraversalTreeCache.onAccessibilityEvent(
      windowsChanged(window, AccessibilityEvent.WINDOWS_CHANGE_BOUNDS)
    )
    assertFalse(saved())
    setUp()
    TraversalTreeCache.onAccessibilityEvent(
      windowsChanged(window, AccessibilityEvent.WINDOWS_CHANGE_REMOVED)
    )
    assertFalse(saved())
  }

  @Test
  fun windowChangesThatDoNotSayWhatChangedThrowTheOrderAway() {
    TraversalTreeCache.onAccessibilityEvent(windowsChanged(window, 0))
    assertFalse(saved())
    setUp()
    TraversalTreeCache.onAccessibilityEvent(
      windowsChanged(-1, AccessibilityEvent.WINDOWS_CHANGE_CHILDREN)
    )
    assertFalse(saved())
  }

  @Test
  fun clicksSelectionAndInputFocusKeepTheOrderButNotItsNodesAsCurrent() {
    for (type in
      listOf(
        AccessibilityEvent.TYPE_VIEW_CLICKED,
        AccessibilityEvent.TYPE_VIEW_LONG_CLICKED,
        AccessibilityEvent.TYPE_VIEW_FOCUSED,
        AccessibilityEvent.TYPE_VIEW_SELECTED,
      )) {
      setUp()
      TraversalTreeCache.onAccessibilityEvent(event(type))
      assertTrue(saved())
      assertFalse(TraversalTreeCache.holdsCurrent(root))
      assertEquals(root, TraversalTreeCache.rootFor(root))
    }
  }

  @Test
  fun structuralEventsStillThrowTheOrderAway() {
    for (type in
      listOf(
        AccessibilityEvent.TYPE_VIEW_SCROLLED,
        AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED,
        AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED,
      )) {
      setUp()
      TraversalTreeCache.onAccessibilityEvent(event(type))
      assertFalse(saved())
    }
    setUp()
    val subtree = event(AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED)
    subtree.contentChangeTypes = AccessibilityEvent.CONTENT_CHANGE_TYPE_SUBTREE
    TraversalTreeCache.onAccessibilityEvent(subtree)
    assertNull(TraversalTreeCache.rootFor(root))
  }

  private fun undefinedContentChange(windowId: Int = window): AccessibilityEvent =
    event(AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED, windowId)

  @Test
  fun undefinedContentChangeThrowsTheOrderAway() {
    TraversalTreeCache.onAccessibilityEvent(undefinedContentChange())
    assertFalse(saved())
  }

  @Test
  fun undefinedContentChangeJustAfterOwnInputFocusKeepsTheOrder() {
    TraversalTreeCache.onOwnInputFocus(window)
    ShadowSystemClock.advanceBy(Duration.ofMillis(100))
    TraversalTreeCache.onAccessibilityEvent(undefinedContentChange())
    assertTrue(saved())
  }

  @Test
  fun ownInputFocusInAnotherWindowOrLongBeforeKeepsNothing() {
    TraversalTreeCache.onOwnInputFocus(otherWindow)
    TraversalTreeCache.onAccessibilityEvent(undefinedContentChange())
    assertFalse(saved())
    setUp()
    TraversalTreeCache.onOwnInputFocus(window)
    ShadowSystemClock.advanceBy(Duration.ofMillis(400))
    TraversalTreeCache.onAccessibilityEvent(undefinedContentChange())
    assertFalse(saved())
  }
}
