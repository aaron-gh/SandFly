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

package io.github.aaron_gh.sandfly.screenreader.focusmanagement

import android.graphics.Rect
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.utils.traversal.OrderedTraversalStrategy
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers

/**
 * When the focused node was removed and its window has no saved order, the order built to go on
 * from the place of the last navigation reads the window's nodes in one request first, as a swipe
 * does before building its order.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TraversalTreeCacheRemovalTest {
  private val testWindow = 32
  private var nextId = 1L
  private lateinit var root: AccessibilityNodeInfoCompat
  private lateinit var item: AccessibilityNodeInfoCompat

  private class Node(info: AccessibilityNodeInfo) : AccessibilityNodeInfoCompat(info) {
    val kids = ArrayList<Node>()
    var up: Node? = null

    fun add(vararg children: Node): Node {
      for (child in children) {
        kids.add(child)
        child.up = this
      }
      return this
    }

    override fun getChildCount(): Int = kids.size

    override fun getChild(index: Int): AccessibilityNodeInfoCompat? = kids[index]

    override fun getParent(): AccessibilityNodeInfoCompat? = up
  }

  private fun node(text: String? = null) =
    Node(
      AccessibilityNodeInfo.obtain().apply {
        ReflectionHelpers.setField(this, "mSourceNodeId", nextId++)
        ReflectionHelpers.setField(this, "mWindowId", testWindow)
        setBoundsInScreen(Rect(0, 0, 100, 100))
        isVisibleToUser = true
        this.text = text
      }
    )

  @Before
  fun setUp() {
    // Forget the window that an earlier test read.
    WindowNodePrefetcher.onEvent(-1, AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED, 0)
    TraversalTreeCache.clear("test")
    TraversalTreeCache.startBackgroundBuilds("test.package")
    val list = node()
    item = node("Item")
    root = node().add(list.add(item as Node))
    // A swipe landed on the item; then the app removed it, which threw the order away.
    TraversalTreeCache.rememberPivot(item)
  }

  @After
  fun tearDown() {
    TraversalTreeCache.shutdown()
    TraversalTreeCache.clear("test")
    WindowNodePrefetcher.onEvent(-1, AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED, 0)
  }

  private fun rowAtTop(): Node {
    val row = node().apply {
      className = "android.view.ViewGroup"
      isFocusable = true
      setBoundsInScreen(Rect(8, 24, 95, 55))
    }
    val list = node().apply {
      className = "android.view.View"
      isScrollable = true
      addAction(AccessibilityNodeInfoCompat.ACTION_SCROLL_BACKWARD)
      addAction(AccessibilityNodeInfoCompat.AccessibilityActionCompat.ACTION_SCROLL_TO_POSITION)
      setBoundsInScreen(Rect(0, 24, 100, 100))
    }
    root = node().add(list.add(row.add(node("Message"))))
    TraversalTreeCache.rememberPivot(row)
    return row
  }

  // The fake keeps its children outside the platform node. Copy them as well.
  private fun snapshot(row: Node) =
    Node(AccessibilityNodeInfo.obtain(row.unwrap())).also { it.kids.addAll(row.kids) }

  @Test
  fun backwardFromAnUnlabelledRowStillAtTheTopUsesTheRowNotTheList() {
    val row = rowAtTop()
    val lost = snapshot(row)
    assertEquals(row, TraversalTreeCache.pivotAfterRemoval(root, false, lost, true))
  }

  @Test
  fun aReusedIdWithDifferentBoundsDoesNotRecoverTheRow() {
    val row = rowAtTop()
    val lost = snapshot(row)
    row.setBoundsInScreen(Rect(8, 24, 95, 40))
    assertEquals(row.parent, TraversalTreeCache.pivotAfterRemoval(root, false, lost, true))
  }

  @Test
  fun aDifferentRowAtTheSamePlaceDoesNotMatch() {
    val old = rowAtTop()
    val row = rowAtTop()
    assertEquals(row.parent, TraversalTreeCache.pivotAfterRemoval(root, false, old, true))
  }

  @Test
  fun aNodeThatGainedALabelDoesNotMatch() {
    val row = rowAtTop()
    val lost = snapshot(row)
    row.contentDescription = "Another item"
    assertEquals(row.parent, TraversalTreeCache.pivotAfterRemoval(root, false, lost, true))
  }

  @Test
  fun losingFocusDoesNotChangeTheForwardFallback() {
    val row = rowAtTop()
    assertNotEquals(row, TraversalTreeCache.pivotAfterRemoval(root, true, row, true))
  }

  @Test
  fun unlabelledNodesAtTheTopOfANonListStillUseTheFirstNode() {
    val row = rowAtTop()
    row.parent!!.isScrollable = false
    assertEquals(row.parent, TraversalTreeCache.pivotAfterRemoval(root, false, row, true))
  }

  @Test
  fun ordinaryRecoveryStillStartsFromTheList() {
    val row = rowAtTop()
    assertEquals(row.parent, TraversalTreeCache.pivotAfterRemoval(root, false, snapshot(row)))
  }

  @Test
  fun aListWithoutAPositionActionKeepsTheOldSearch() {
    val row = rowAtTop()
    row.parent!!.removeAction(AccessibilityNodeInfoCompat.AccessibilityActionCompat.ACTION_SCROLL_TO_POSITION)
    assertEquals(row.parent, TraversalTreeCache.pivotAfterRemoval(root, false, snapshot(row), true))
  }

  @Test
  fun withoutASavedOrderTheWindowIsReadFirst() {
    TraversalTreeCache.pivotAfterRemoval(root, /* forward= */ true, item)

    assertFalse(WindowNodePrefetcher.shouldReadWindow(testWindow, SystemClock.uptimeMillis()))
  }

  @Test
  fun aSavedOrderIsUsedWithoutReadingTheWindow() {
    TraversalTreeCache.put(root, OrderedTraversalStrategy(root))

    TraversalTreeCache.pivotAfterRemoval(root, /* forward= */ true, item)

    assertTrue(WindowNodePrefetcher.shouldReadWindow(testWindow, SystemClock.uptimeMillis()))
  }
}
