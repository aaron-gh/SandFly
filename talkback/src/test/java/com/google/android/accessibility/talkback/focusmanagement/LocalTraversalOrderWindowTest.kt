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
import com.google.android.accessibility.utils.NodeOverrides
import com.google.android.accessibility.utils.traversal.OrderedTraversalStrategy
import com.google.android.accessibility.utils.traversal.TraversalStrategy
import com.google.android.accessibility.utils.traversal.TraversalStrategyUtils
import java.util.function.Supplier
import org.junit.After
import org.junit.Assert.assertEquals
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
 * Which windows work out the next item around the focused node without a whole order, and which
 * keep the whole order: Jetpack Compose content and nodes that set their place across the window.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LocalTraversalOrderWindowTest {
  private val testWindow = 21
  private var nextId = 1L
  private var builds = 0

  private inner class Node(
    val name: String,
    bounds: Rect,
    text: String? = null,
    clickable: Boolean = false,
    compose: Boolean = false,
  ) : AccessibilityNodeInfoCompat(info(bounds, text, clickable, compose)) {
    val kids = ArrayList<Node>()
    var up: Node? = null
    var before: Node? = null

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

    override fun getTraversalBefore(): AccessibilityNodeInfoCompat? = before

    override fun toString() = name
  }

  private fun info(bounds: Rect, text: String?, clickable: Boolean, compose: Boolean) =
    AccessibilityNodeInfo.obtain().apply {
      ReflectionHelpers.setField(this, "mSourceNodeId", nextId++)
      ReflectionHelpers.setField(this, "mWindowId", testWindow)
      setBoundsInScreen(bounds)
      isVisibleToUser = true
      isClickable = clickable
      isFocusable = clickable
      this.text = text
      className = if (text != null) "android.widget.TextView" else "android.view.ViewGroup"
      if (compose) {
        availableExtraData = listOf("androidx.compose.ui.semantics.id")
      }
    }

  @Before
  fun setUp() {
    TraversalTreeCache.clear("test")
    stateChange()
    builds = 0
  }

  @After
  fun tearDown() {
    NodeOverrides.set(null)
    stateChange()
  }

  private fun stateChange() {
    val event = AccessibilityEvent(AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED)
    ReflectionHelpers.setField(event, "mSourceWindowId", testWindow)
    TraversalTreeCache.onAccessibilityEvent(event)
  }

  /** A title, three clickable rows and a button; rows are Compose content when [compose]. */
  private fun screen(compose: Boolean = false): Node {
    val root = Node("root", Rect(0, 0, 1000, 2000))
    val list = Node("list", Rect(0, 100, 1000, 1900), compose = compose)
    for (i in 0 until 3) {
      val top = 100 + i * 100
      list.add(
        Node("row$i", Rect(0, top, 1000, top + 100), text = "Row $i", clickable = true,
          compose = compose)
      )
    }
    return root.add(
      Node("title", Rect(0, 0, 1000, 100), text = "Title"),
      list,
      Node("button", Rect(0, 1900, 1000, 2000), text = "OK", clickable = true),
    )
  }

  private fun start(pivot: Node, root: Node): LocalTraversalOrder? =
    LocalTraversalOrder.start(
      pivot,
      root,
      Supplier {
        builds++
        OrderedTraversalStrategy(root).also { TraversalTreeCache.put(root, it) }
      },
    )

  private fun next(order: TraversalStrategy, pivot: Node) =
    TraversalStrategyUtils.searchFocus(
      order,
      pivot,
      TraversalStrategy.SEARCH_FOCUS_FORWARD,
      NavigationTarget.createNodeFilter(NavigationTarget.TARGET_DEFAULT, order.speakingNodesCache),
    )

  @Test
  fun composeContentIsRecognised() {
    val root = screen(compose = true)
    assertTrue(LocalTraversalOrder.isCompose(root.kids[1]))
    assertFalse(LocalTraversalOrder.isCompose(root.kids[0]))
    val host = Node("host", Rect(0, 0, 10, 10))
    host.unwrap().className = "androidx.compose.ui.platform.ComposeView"
    assertTrue(LocalTraversalOrder.isCompose(host))
  }

  @Test
  fun aWindowWithoutAnOrderIsWalkedAroundTheFocusWithoutBuildingOne() {
    val root = screen()
    val row = root.kids[1].kids[1]
    assertNull(TraversalTreeCache.localRootFor(row))
    assertSame(root, TraversalTreeCache.localRootFor(row, /* readRoot= */ true))
    // Kept for the swipe prediction, which reads nothing from the window.
    assertSame(root, TraversalTreeCache.localRootFor(row))
    val order = start(row, root)!!
    assertEquals("row2", next(order, row).toString())
    order.finish()
    assertEquals(0, builds)
  }

  @Test
  fun composeContentAroundTheFocusKeepsTheWholeOrder() {
    val root = screen(compose = true)
    val row = root.kids[1].kids[1]
    assertSame(root, TraversalTreeCache.localRootFor(row, /* readRoot= */ true))
    assertNull(start(row, root))
    assertNull(TraversalTreeCache.localRootFor(row, /* readRoot= */ true))
    // A whole order without moves doesn't make a Compose window local again.
    TraversalTreeCache.put(root, OrderedTraversalStrategy(root))
    TraversalTreeCache.clear("test")
    assertNull(TraversalTreeCache.localRootFor(row, /* readRoot= */ true))
    stateChange()
    assertNotNull(TraversalTreeCache.localRootFor(row, /* readRoot= */ true))
  }

  @Test
  fun composeContentReachedByTheWalkBuildsTheWholeOrder() {
    val root = Node("root", Rect(0, 0, 1000, 2000))
    val title = Node("title", Rect(0, 0, 1000, 100), text = "Title")
    // Compose content below a plain container is read only once the walk reaches it.
    val content = Node("content", Rect(0, 100, 1000, 2000))
    val host = Node("host", Rect(0, 100, 1000, 2000), compose = true)
    host.add(Node("item", Rect(0, 100, 1000, 200), text = "Item", compose = true))
    content.add(host)
    root.add(title, content)
    assertNotNull(TraversalTreeCache.localRootFor(title, /* readRoot= */ true))
    val order = start(title, root)!!
    assertEquals("item", next(order, title).toString())
    order.finish()
    assertEquals(1, builds)
    assertNull(TraversalTreeCache.localRootFor(title, /* readRoot= */ true))
  }

  @Test
  fun anOrderWithMovesAcrossParentsKeepsTheWholeOrder() {
    val root = screen()
    val row = root.kids[1].kids[1]
    // The first row is read before the title, a node under another parent.
    val first = root.kids[1].kids[0]
    first.before = root.kids[0]
    TraversalTreeCache.put(root, OrderedTraversalStrategy(root))
    TraversalTreeCache.clear("test")
    assertNull(TraversalTreeCache.localRootFor(row, /* readRoot= */ true))
    // Without the move, the next whole order makes the window local again.
    first.before = null
    TraversalTreeCache.put(root, OrderedTraversalStrategy(root))
    TraversalTreeCache.clear("test")
    assertSame(root, TraversalTreeCache.localRootFor(row, /* readRoot= */ true))
  }

  @Test
  fun scriptsThatOrderNodesKeepTheWholeOrderInWindowsWithoutOne() {
    val root = screen()
    val row = root.kids[1].kids[1]
    NodeOverrides.set(
      object : NodeOverrides.Source {
        override fun role(node: AccessibilityNodeInfoCompat): Int? = null

        override fun state(node: AccessibilityNodeInfoCompat): CharSequence? = null

        override fun hidden(node: AccessibilityNodeInfoCompat) = false

        override fun heading(node: AccessibilityNodeInfoCompat): Boolean? = null

        override fun grouped(node: AccessibilityNodeInfoCompat) = false

        override fun order(node: AccessibilityNodeInfoCompat): NodeOverrides.Order? = null
      }
    )
    assertNull(TraversalTreeCache.localRootFor(row, /* readRoot= */ true))
  }
}
