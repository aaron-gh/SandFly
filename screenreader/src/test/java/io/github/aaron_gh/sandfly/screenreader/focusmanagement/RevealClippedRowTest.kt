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
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.action.NavigationAction
import io.github.aaron_gh.sandfly.utils.monitor.InputModeTracker.INPUT_MODE_KEYBOARD
import io.github.aaron_gh.sandfly.utils.monitor.InputModeTracker.INPUT_MODE_TOUCH
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy.SEARCH_FOCUS_BACKWARD
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy.SEARCH_FOCUS_FORWARD
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers

/**
 * A backward swipe from a control of a row cut off at the top of a list shows the row first when a
 * control before it is above the list, and afterwards always focuses a control of the row or the
 * row itself while the row still shows the same item.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class RevealClippedRowTest {
  private val testWindowId = 41
  private var nextId = 1L

  private inner class Node(
    label: String?,
    bounds: Rect,
    clickable: Boolean = label != null,
    className: String = if (label != null) "android.widget.Button" else "android.view.ViewGroup",
  ) : AccessibilityNodeInfoCompat(
    AccessibilityNodeInfo.obtain().apply {
      ReflectionHelpers.setField(this, "mSourceNodeId", nextId++)
      ReflectionHelpers.setField(this, "mWindowId", testWindowId)
      this.className = className
      text = label
      isVisibleToUser = true
      isClickable = clickable
      isFocusable = clickable
      setBoundsInScreen(bounds)
    }
  ) {
    val kids = ArrayList<Node>()
    var up: Node? = null
    var valid = true
    var onRefresh: (() -> Unit)? = null

    fun add(vararg children: Node): Node {
      for (child in children) {
        kids.add(child)
        child.up = this
      }
      return this
    }

    override fun refresh(): Boolean {
      onRefresh?.invoke()
      return valid
    }

    override fun getChildCount(): Int = kids.size

    override fun getChild(index: Int): AccessibilityNodeInfoCompat? = kids[index]

    override fun getParent(): AccessibilityNodeInfoCompat? = up

    override fun getParent(prefetchingStrategy: Int): AccessibilityNodeInfoCompat? = up
  }

  /** Row 7 of a list whose top edge is at y = 100, cut off there, with its photo above the list. */
  @Suppress("DEPRECATION") // Bounds in parent give the row's unclipped height.
  private inner class Fixture {
    val list =
      Node(null, Rect(0, 100, 100, 500), className = "androidx.recyclerview.widget.RecyclerView")
        .apply {
          unwrap().addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD)
          unwrap().addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD)
          unwrap().addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_DOWN)
          unwrap().addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_UP)
          unwrap().collectionInfo = AccessibilityNodeInfo.CollectionInfo.obtain(20, 1, false)
        }
    val photo =
      Node("Photo", Rect(0, 40, 100, 90)).apply {
        isVisibleToUser = false
        setBoundsInParent(Rect(0, 0, 100, 50))
      }
    val pivot =
      Node("More", Rect(0, 100, 100, 140)).apply {
        setBoundsInParent(Rect(0, 0, 100, 40))
        isAccessibilityFocused = true
      }
    val row =
      Node(null, Rect(0, 100, 100, 160)).apply {
        setBoundsInParent(Rect(0, 0, 100, 120))
        unwrap().addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SHOW_ON_SCREEN)
        unwrap().collectionItemInfo =
          AccessibilityNodeInfo.CollectionItemInfo.obtain(7, 1, 0, 1, false)
        add(photo, pivot)
      }

    init {
      list.add(row)
    }

    fun reveal(
      direction: Int = SEARCH_FOCUS_BACKWARD,
      inputMode: Int = INPUT_MODE_TOUCH,
      attempt: Int = 0,
      scrollPending: Boolean = false,
    ): Int {
      val action =
        NavigationAction.Builder()
          .setAction(NavigationAction.DIRECTIONAL_NAVIGATION)
          .setDirection(direction)
          .setTarget(NavigationTarget.TARGET_DEFAULT)
          .setInputMode(inputMode)
          .setShouldScroll(true)
          .setAutoScrollAttempt(attempt)
          .build()
      return FocusProcessorForLogicalNavigation.rowToRevealBeforeFocus(
        pivot, row, action, direction, scrollPending,
      )
    }

    /** The row after the scroll: whole on screen with the photo visible. */
    fun shown() {
      row.setBoundsInScreen(Rect(0, 100, 100, 220))
      photo.isVisibleToUser = true
      photo.setBoundsInScreen(Rect(0, 100, 100, 150))
      pivot.setBoundsInScreen(Rect(0, 150, 100, 190))
    }

    fun focusAfterReveal(): AccessibilityNodeInfoCompat? =
      FocusProcessorForLogicalNavigation.focusAfterReveal(list, row, 7, pivot)
  }

  @Test
  fun firstBackwardTouchSwipeRevealsTheClippedRow() {
    assertEquals(7, Fixture().reveal())
  }

  @Test
  fun forwardSwipeDoesNotReveal() {
    assertEquals(-1, Fixture().reveal(direction = SEARCH_FOCUS_FORWARD))
  }

  @Test
  fun keyboardNavigationDoesNotReveal() {
    assertEquals(-1, Fixture().reveal(inputMode = INPUT_MODE_KEYBOARD))
  }

  @Test
  fun searchRepeatedAfterAScrollDoesNotRevealAgain() {
    assertEquals(-1, Fixture().reveal(attempt = 1))
  }

  @Test
  fun pendingScrollDoesNotReveal() {
    assertEquals(-1, Fixture().reveal(scrollPending = true))
  }

  @Test
  fun rowNotCutOffAtTheListTopDoesNotReveal() {
    val f = Fixture()
    f.row.setBoundsInScreen(Rect(0, 120, 100, 180))
    assertEquals(-1, f.reveal())
    f.shown()
    assertEquals(-1, f.reveal())
  }

  @Test
  fun multiColumnListDoesNotReveal() {
    val f = Fixture()
    f.list.unwrap().collectionInfo = AccessibilityNodeInfo.CollectionInfo.obtain(10, 2, false)
    assertEquals(-1, f.reveal())
  }

  @Test
  fun rowWithoutAClippedControlBeforeThePivotDoesNotReveal() {
    val f = Fixture()
    f.photo.isClickable = false
    f.photo.isFocusable = false
    assertEquals(-1, f.reveal())
  }

  @Test
  fun revealedControlBeforeThePivotIsFocused() {
    val f = Fixture()
    f.shown()
    assertEquals(f.photo, f.focusAfterReveal())
  }

  @Test
  fun pivotNoLongerFocusedFallsBackToTheRow() {
    val f = Fixture()
    f.shown()
    f.pivot.isAccessibilityFocused = false
    assertEquals(f.row, f.focusAfterReveal())
  }

  @Test
  fun pivotGoneOrHiddenFallsBackToTheRow() {
    val f = Fixture()
    f.shown()
    f.pivot.valid = false
    assertEquals(f.row, f.focusAfterReveal())
    f.pivot.valid = true
    f.pivot.isVisibleToUser = false
    assertEquals(f.row, f.focusAfterReveal())
  }

  @Test
  fun pivotWithAnotherLabelAfterTheScrollFallsBackToTheRow() {
    val f = Fixture()
    f.shown()
    f.pivot.onRefresh = { f.pivot.text = "Share" }
    assertEquals(f.row, f.focusAfterReveal())
  }

  @Test
  fun pivotMovedToAnotherRowFallsBackToTheRow() {
    val f = Fixture()
    f.shown()
    val other = Node(null, Rect(0, 220, 100, 300))
    f.row.kids.remove(f.pivot)
    f.list.add(other)
    other.add(f.pivot)
    assertEquals(f.row, f.focusAfterReveal())
  }

  @Test
  fun rowGoneHiddenOrShowingAnotherItemLeavesTheUsualSearch() {
    val f = Fixture()
    f.shown()
    f.row.valid = false
    assertNull(f.focusAfterReveal())
    f.row.valid = true
    f.row.isVisibleToUser = false
    assertNull(f.focusAfterReveal())
    f.row.isVisibleToUser = true
    f.row.unwrap().collectionItemInfo =
      AccessibilityNodeInfo.CollectionItemInfo.obtain(8, 1, 0, 1, false)
    assertNull(f.focusAfterReveal())
    f.row.unwrap().collectionItemInfo =
      AccessibilityNodeInfo.CollectionItemInfo.obtain(7, 1, 0, 1, false)
    f.row.up = Node(null, Rect(0, 100, 100, 500))
    assertNull(f.focusAfterReveal())
  }
}
