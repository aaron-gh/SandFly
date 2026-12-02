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

import android.graphics.Rect
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import com.google.android.accessibility.talkback.focusmanagement.action.NavigationAction
import com.google.android.accessibility.utils.traversal.OrderedTraversalStrategy
import com.google.android.accessibility.utils.traversal.TraversalStrategy
import com.google.android.accessibility.utils.traversal.TraversalStrategyUtils
import java.util.function.Supplier
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers

/**
 * A move that finds nothing after the focus, in an order worked out around the focus or built from
 * a root kept from an earlier navigation, reads the window again before stopping at the edge
 * (report 802: One UI Home's apps screen stopped after one or two apps).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NothingFoundReadAgainTest {
  private val testWindow = 31
  private val otherWindow = 32
  private var nextId = 1L

  private inner class Node(
    val name: String,
    bounds: Rect,
    text: String? = null,
    clickable: Boolean = false,
    windowId: Int = testWindow,
  ) : AccessibilityNodeInfoCompat(info(bounds, text, clickable, windowId)) {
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

    override fun getParent(prefetchingStrategy: Int): AccessibilityNodeInfoCompat? = up

    override fun toString() = name
  }

  private fun info(bounds: Rect, text: String?, clickable: Boolean, windowId: Int) =
    AccessibilityNodeInfo.obtain().apply {
      ReflectionHelpers.setField(this, "mSourceNodeId", nextId++)
      ReflectionHelpers.setField(this, "mWindowId", windowId)
      setBoundsInScreen(bounds)
      isVisibleToUser = true
      isClickable = clickable
      isFocusable = clickable
      this.text = text
      className = if (text != null) "android.widget.TextView" else "android.view.ViewGroup"
    }

  @Before
  fun setUp() {
    TraversalTreeCache.clear("test")
    stateChange(testWindow)
    stateChange(otherWindow)
  }

  @After
  fun tearDown() {
    TraversalTreeCache.clear("test")
    stateChange(testWindow)
    stateChange(otherWindow)
  }

  private fun stateChange(windowId: Int) {
    val event = AccessibilityEvent(AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED)
    ReflectionHelpers.setField(event, "mSourceWindowId", windowId)
    TraversalTreeCache.onAccessibilityEvent(event)
  }

  private fun textChange(windowId: Int) {
    val event = AccessibilityEvent(AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED)
    ReflectionHelpers.setField(event, "mSourceWindowId", windowId)
    event.contentChangeTypes = AccessibilityEvent.CONTENT_CHANGE_TYPE_TEXT
    TraversalTreeCache.onAccessibilityEvent(event)
  }

  /** A grid of three apps, as on an apps screen. */
  private fun apps(windowId: Int = testWindow): Node {
    val root = Node("root", Rect(0, 0, 1000, 2000), windowId = windowId)
    val grid = Node("grid", Rect(0, 100, 1000, 1900), windowId = windowId)
    for ((i, name) in listOf("Calendar", "Calculator", "Clock").withIndex()) {
      val left = i * 300
      grid.add(
        Node(name, Rect(left, 100, left + 300, 400), text = name, clickable = true,
          windowId = windowId)
      )
    }
    return root.add(grid)
  }

  private fun move(target: Int = NavigationTarget.TARGET_DEFAULT): NavigationAction =
    NavigationAction.Builder()
      .setAction(NavigationAction.DIRECTIONAL_NAVIGATION)
      .setDirection(TraversalStrategy.SEARCH_FOCUS_FORWARD)
      .setTarget(target)
      .build()

  private fun readsAgain(
    strategy: TraversalStrategy?,
    action: NavigationAction = move(),
    alreadyReadingAgain: Boolean = false,
    ignoreDescendants: Boolean = false,
    web: Boolean = false,
  ): Boolean =
    FocusProcessorForLogicalNavigation.readsWindowAgainAtEdge(
      alreadyReadingAgain, action, ignoreDescendants, web, strategy)

  @Test
  fun anOrderBuiltFromARootReadForItIsTrustedAtTheEdge() {
    val root = apps()
    val order = OrderedTraversalStrategy(root)
    TraversalTreeCache.put(root, order)
    assertTrue(TraversalTreeCache.isReadForOrder(order))
    assertFalse(readsAgain(order))
  }

  @Test
  fun anOrderBuiltFromAKeptRootReadsTheWindowAgain() {
    val root = apps()
    val order = OrderedTraversalStrategy(root)
    TraversalTreeCache.put(root, order, /* rootRead= */ false)
    assertFalse(TraversalTreeCache.isReadForOrder(order))
    assertFalse(TraversalTreeCache.savedRootRead())
    assertTrue(readsAgain(order))
  }

  @Test
  fun anOrderKeptThroughATextChangeReadsTheWindowAgain() {
    val root = apps()
    val order = OrderedTraversalStrategy(root)
    TraversalTreeCache.put(root, order)
    textChange(testWindow)
    assertSame(order, TraversalTreeCache.get(root, root.kids[0].kids[0]))
    assertTrue(readsAgain(order))
  }

  @Test
  fun anOrderThatIsNotTheSavedOneReadsTheWindowAgain() {
    val root = apps()
    val saved = OrderedTraversalStrategy(root)
    TraversalTreeCache.put(root, saved)
    assertTrue(readsAgain(OrderedTraversalStrategy(root)))
  }

  @Test
  fun theWalkAroundTheFocusAndItsWholeOrderReadTheWindowAgain() {
    val root = apps()
    val calculator = root.kids[0].kids[1]
    assertSame(root, TraversalTreeCache.localRootFor(calculator, /* readRoot= */ true))
    val walk =
      LocalTraversalOrder.start(
        calculator,
        root,
        // As the navigation builds it from the kept root.
        Supplier { OrderedTraversalStrategy(root).also { TraversalTreeCache.put(root, it, false) } },
      )!!
    assertTrue(readsAgain(walk))
    // Past the last app the walk reaches the end of the window and builds the whole order, which is
    // saved from the kept root.
    val clock = root.kids[0].kids[2]
    assertNull(
      TraversalStrategyUtils.searchFocus(
        walk,
        clock,
        TraversalStrategy.SEARCH_FOCUS_FORWARD,
        NavigationTarget.createNodeFilter(NavigationTarget.TARGET_DEFAULT, walk.speakingNodesCache),
      )
    )
    walk.finish()
    assertNotNull(TraversalTreeCache.rootFor(clock))
    assertFalse(TraversalTreeCache.savedRootRead())
  }

  @Test
  fun onlyMovesToTheNextOrPreviousItemFromNativeItemsReadAgainOnce() {
    val root = apps()
    val order = OrderedTraversalStrategy(root)
    TraversalTreeCache.put(root, order, /* rootRead= */ false)
    assertFalse(readsAgain(order, alreadyReadingAgain = true))
    assertFalse(readsAgain(order, ignoreDescendants = true))
    assertFalse(readsAgain(order, web = true))
    assertFalse(readsAgain(order, action = move(NavigationTarget.TARGET_HEADING)))
    assertFalse(readsAgain(null))
  }

  @Test
  fun forgettingAWindowDropsItsOrderAndRootOnly() {
    val other = apps(otherWindow)
    TraversalTreeCache.put(other, OrderedTraversalStrategy(other))
    TraversalTreeCache.forgetWindow(testWindow)
    assertNotNull(TraversalTreeCache.rootFor(other.kids[0].kids[0]))

    val root = apps()
    val calculator = root.kids[0].kids[1]
    TraversalTreeCache.put(root, OrderedTraversalStrategy(root), /* rootRead= */ false)
    assertSame(root, TraversalTreeCache.localRootFor(calculator))
    TraversalTreeCache.forgetWindow(testWindow)
    assertNull(TraversalTreeCache.rootFor(calculator))
    assertNull(TraversalTreeCache.localRootFor(calculator))
    assertFalse(TraversalTreeCache.savedRootRead())
  }
}
