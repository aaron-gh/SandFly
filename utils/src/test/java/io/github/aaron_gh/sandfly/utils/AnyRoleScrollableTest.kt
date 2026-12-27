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

package io.github.aaron_gh.sandfly.utils

import android.graphics.Rect
import android.os.Looper
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.utils.traversal.OrderedTraversalStrategy
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategyUtils
import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers

/**
 * Moving to the next item scrolls a container of any role, such as a NestedScrollView or a
 * Compose scrollable, when no list, grid or scroll view can scroll, but never a pager or a
 * container that scrolls only sideways.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AnyRoleScrollableTest {
  private var nextId = 1L

  /** A node whose parent and children are set by the test. */
  private inner class Node(className: String, vararg actions: AccessibilityAction) :
    AccessibilityNodeInfoCompat(info(className, actions)) {
    var parentNode: Node? = null
    val children = mutableListOf<Node>()

    override fun getParent(): AccessibilityNodeInfoCompat? = parentNode

    override fun getChildCount(): Int = children.size

    override fun getChild(index: Int): AccessibilityNodeInfoCompat? = children[index]

    fun add(vararg nodes: Node): Node {
      nodes.forEach {
        it.parentNode = this
        children.add(it)
      }
      return this
    }
  }

  private fun info(className: String, actions: Array<out AccessibilityAction>) =
    AccessibilityNodeInfo.obtain().apply {
      ReflectionHelpers.setField(this, "mSourceNodeId", nextId++)
      this.className = className
      isVisibleToUser = true
      setBoundsInScreen(Rect(0, 0, 100, 100))
      actions.forEach { addAction(it) }
      isScrollable = actions.any { it.id != AccessibilityNodeInfo.ACTION_CLICK }
    }

  private fun item() =
    Node("android.widget.TextView", AccessibilityAction.ACTION_CLICK).apply {
      isFocusable = true
      isClickable = true
      text = "item"
    }

  private fun verticalScroller(className: String = "android.widget.FrameLayout") =
    Node(
      className,
      AccessibilityAction.ACTION_SCROLL_FORWARD,
      AccessibilityAction.ACTION_SCROLL_DOWN,
    )

  private fun findAnyRole(pivot: AccessibilityNodeInfoCompat, direction: Int) =
    ScrollableNodeInfo.findAnyRoleScrollableNodeForDirection(
      direction,
      pivot,
      /* includeSelf= */ false,
      /* rtl= */ false,
    )

  private fun assertNoScrollTarget(pivot: AccessibilityNodeInfoCompat) {
    assertNull(findAnyRole(pivot, TraversalStrategy.SEARCH_FOCUS_FORWARD))
    assertNull(findAnyRole(pivot, TraversalStrategy.SEARCH_FOCUS_BACKWARD))
  }

  private fun findList(pivot: AccessibilityNodeInfoCompat, direction: Int) =
    ScrollableNodeInfo.findScrollableNodeForDirection(
      direction,
      pivot,
      /* includeSelf= */ false,
      /* rtl= */ false,
    )

  @Test
  fun aViewGroupThatScrollsDownIsFoundOnlyByTheAnyRoleSearch() {
    val pivot = item()
    val scroller = verticalScroller().add(pivot)

    assertNull(findList(pivot, TraversalStrategy.SEARCH_FOCUS_FORWARD))
    val found = findAnyRole(pivot, TraversalStrategy.SEARCH_FOCUS_FORWARD)
    assertNotNull(found)
    assertEquals(scroller, found!!.node)
    assertTrue(found.isAnyRole)
    assertSame(AccessibilityNodeInfoUtils.FILTER_AUTO_SCROLL_ANY_ROLE, found.containerFilter)
  }

  @Test
  fun aComposeScrollableIsFoundForDown() {
    val pivot = item()
    val scroller = verticalScroller("android.view.View").add(pivot)

    assertEquals(scroller, findAnyRole(pivot, TraversalStrategy.SEARCH_FOCUS_DOWN)?.node)
  }

  @Test
  fun aListIsStillFoundByTheListSearch() {
    val pivot = item()
    val list =
      Node("android.widget.ListView", AccessibilityAction.ACTION_SCROLL_FORWARD).add(pivot)

    val found = findList(pivot, TraversalStrategy.SEARCH_FOCUS_FORWARD)
    assertEquals(list, found?.node)
    assertFalse(found!!.isAnyRole)
    assertSame(AccessibilityNodeInfoUtils.FILTER_AUTO_SCROLL, found.containerFilter)
  }

  @Test
  fun leftAndRightFindNothing() {
    val pivot = item()
    Node(
        "android.widget.FrameLayout",
        AccessibilityAction.ACTION_SCROLL_FORWARD,
        AccessibilityAction.ACTION_SCROLL_RIGHT,
        AccessibilityAction.ACTION_SCROLL_DOWN,
      )
      .add(pivot)

    assertNull(findAnyRole(pivot, TraversalStrategy.SEARCH_FOCUS_RIGHT))
    assertNull(findAnyRole(pivot, TraversalStrategy.SEARCH_FOCUS_LEFT))
  }

  @Test
  fun aPagerAndASidewaysCarouselArePassedForTheVerticalScrollerAroundThem() {
    val pivot = item()
    val carousel =
      Node(
          "android.widget.FrameLayout",
          AccessibilityAction.ACTION_SCROLL_FORWARD,
          AccessibilityAction.ACTION_SCROLL_RIGHT,
        )
        .add(pivot)
    val pager =
      Node(
          "android.widget.FrameLayout",
          AccessibilityAction.ACTION_SCROLL_FORWARD,
          AccessibilityAction.ACTION_PAGE_DOWN,
        )
        .add(carousel)
    val outer = verticalScroller().add(pager)

    assertEquals(outer, findAnyRole(pivot, TraversalStrategy.SEARCH_FOCUS_FORWARD)?.node)
  }

  @Test
  fun aPagerAloneIsNotScrolled() {
    val pivot = item()
    Node(
        "android.widget.FrameLayout",
        AccessibilityAction.ACTION_SCROLL_FORWARD,
        AccessibilityAction.ACTION_PAGE_RIGHT,
      )
      .add(pivot)

    assertNull(findAnyRole(pivot, TraversalStrategy.SEARCH_FOCUS_FORWARD))
  }

  @Test
  fun aFlutterPageViewAndTheTabBarViewAroundItAreNotScrolled() {
    // Report 485: Flutter's PageView is an android.view.View that scrolls forward and back only.
    val pivot = item()
    val zones =
      Node(
          "android.view.View",
          AccessibilityAction.ACTION_SCROLL_FORWARD,
          AccessibilityAction.ACTION_SCROLL_BACKWARD,
        )
        .add(pivot)
    Node(
        "android.view.View",
        AccessibilityAction.ACTION_SCROLL_FORWARD,
        AccessibilityAction.ACTION_SCROLL_BACKWARD,
      )
      .add(Node("android.view.View").add(zones))

    assertNull(findAnyRole(pivot, TraversalStrategy.SEARCH_FOCUS_BACKWARD))
    assertNull(findAnyRole(pivot, TraversalStrategy.SEARCH_FOCUS_FORWARD))
    assertTrue(AccessibilityNodeInfoUtils.isPlainViewScrollingWithoutAxis(zones))
  }

  private fun renamedViewPager(viewId: String = "com.ss.android.ugc.trill:id/viewpager") =
    Node("X.05R6", AccessibilityAction.ACTION_SCROLL_FORWARD).apply {
      setViewIdResourceName(viewId)
    }

  @Test
  fun aPagerWithARenamedClassIsNotScrolledFromItsLastTab() {
    // Reports 1216, 1234, 1247 and 1250: TikTok's ViewPager, renamed X.05R6, holds the video feed
    // and the tab bar; scrolling it from the Profile tab opened the video author's profile.
    val profile = item()
    val pager = renamedViewPager().add(Node("android.widget.FrameLayout").add(item(), profile))

    assertNull(findAnyRole(profile, TraversalStrategy.SEARCH_FOCUS_FORWARD))
    assertFalse(AccessibilityNodeInfoUtils.FILTER_AUTO_SCROLL_ANY_ROLE.accept(pager))
    assertTrue(AccessibilityNodeInfoUtils.isPagerWithRenamedClass(renamedViewPager("a:id/vPager")))
    assertTrue(AccessibilityNodeInfoUtils.isPagerWithRenamedClass(renamedViewPager("view_pager")))
  }

  @Test
  fun aVerticalScrollerAroundARenamedPagerIsStillScrolled() {
    val pivot = item()
    val outer = verticalScroller().add(renamedViewPager().add(pivot))

    assertEquals(outer, findAnyRole(pivot, TraversalStrategy.SEARCH_FOCUS_FORWARD)?.node)
  }

  @Test
  fun aRenamedClassIsStillScrolledWithoutAPagerIdOrWithAnAxis() {
    val filter = AccessibilityNodeInfoUtils.FILTER_AUTO_SCROLL_ANY_ROLE
    assertTrue(filter.accept(renamedViewPager("com.example:id/content")))
    assertTrue(filter.accept(Node("X.05R6", AccessibilityAction.ACTION_SCROLL_FORWARD)))
    assertTrue(
      filter.accept(
        verticalScroller("X.05R6").apply { setViewIdResourceName("com.example:id/pager_list") }
      )
    )
    val list = renamedViewPager()
    list.setCollectionInfo(AccessibilityNodeInfoCompat.CollectionInfoCompat.obtain(20, 1, false))
    assertTrue(filter.accept(list))
  }

  private fun stackedView(vararg rows: Node) =
    Node(
      "android.view.View",
      AccessibilityAction.ACTION_SCROLL_FORWARD,
      AccessibilityAction.ACTION_SCROLL_BACKWARD,
      AccessibilityAction.ACTION_SCROLL_TO_POSITION,
    ).add(*rows)

  private fun positioned(bounds: Rect) = item().apply { setBoundsInScreen(bounds) }

  @Test
  fun aPositionableViewWithStackedRowsScrollsInEitherDirection() {
    val top = positioned(Rect(0, -20, 100, 40))
    val bottom = positioned(Rect(0, 45, 100, 120))
    val list = stackedView(top, bottom)

    assertEquals(list, findAnyRole(top, TraversalStrategy.SEARCH_FOCUS_BACKWARD)?.node)
    assertEquals(list, findAnyRole(bottom, TraversalStrategy.SEARCH_FOCUS_FORWARD)?.node)
    assertTrue(AccessibilityNodeInfoUtils.isPlainViewScrollingWithoutAxis(list))
  }

  @Test
  fun aBriefMismatchRequiresAnAlmostFullHeightRow() {
    val row = positioned(Rect(0, 1, 100, 100))
    row.setBoundsInParent(Rect(0, 0, 100, 152))
    val list = stackedView(row)
    val filter = AccessibilityNodeInfoUtils.FILTER_AUTO_SCROLL_ANY_ROLE
    val event = AccessibilityEvent.obtain(AccessibilityEvent.TYPE_VIEW_SCROLLED).apply {
      eventTime = android.os.SystemClock.uptimeMillis()
      fromIndex = 5
      toIndex = 6
      itemCount = 20
      scrollDeltaY = 48
      scrollDeltaX = 0
    }
    try {
      AccessibilityNodeInfoUtils.noteSingleRowScroll(list.unwrap(), event)
      assertTrue(filter.accept(list))
      io.github.aaron_gh.sandfly.utils.input.ScrollEventInterpreter.resetNavigation()
      assertFalse(filter.accept(list))
      AccessibilityNodeInfoUtils.noteSingleRowScroll(list.unwrap(), event)
      val off = positioned(Rect(0, -22, 100, -1)).apply { isVisibleToUser = false }
      list.add(off)
      assertTrue(filter.accept(list))
      off.setBoundsInScreen(Rect(0, 5, 100, 15))
      off.isVisibleToUser = true
      assertFalse(filter.accept(list))
      off.isVisibleToUser = false
      row.setBoundsInScreen(Rect(0, 3, 100, 100))
      assertFalse(filter.accept(list))
      row.setBoundsInScreen(Rect(0, 1, 100, 100))
      event.eventTime = android.os.SystemClock.uptimeMillis() - 1500
      AccessibilityNodeInfoUtils.noteSingleRowScroll(list.unwrap(), event)
      assertFalse(filter.accept(list))
      event.eventTime = android.os.SystemClock.uptimeMillis()
      event.scrollDeltaX = 2
      AccessibilityNodeInfoUtils.noteSingleRowScroll(list.unwrap(), event)
      assertFalse(filter.accept(list))
    } finally {
      AccessibilityNodeInfoUtils.noteSingleRowScroll(null, event)
    }
  }

  @Test
  fun aSingleTallRowNeedsAVerticalScrollOfThatList() {
    val child = positioned(Rect(0, 0, 100, 98))
    child.setBoundsInParent(Rect(0, 0, 100, 140))
    val list = stackedView(child)
    val filter = AccessibilityNodeInfoUtils.FILTER_AUTO_SCROLL_ANY_ROLE
    val event = AccessibilityEvent.obtain(AccessibilityEvent.TYPE_VIEW_SCROLLED).apply {
      eventTime = android.os.SystemClock.uptimeMillis()
      fromIndex = 5
      toIndex = 5
      itemCount = 10
      scrollDeltaY = 12
      scrollDeltaX = 0
    }
    try {
      assertFalse(filter.accept(list))
      event.scrollDeltaY = -1
      AccessibilityNodeInfoUtils.noteSingleRowScroll(list.unwrap(), event)
      assertFalse(filter.accept(list))
      event.scrollDeltaY = 12
      AccessibilityNodeInfoUtils.noteSingleRowScroll(list.unwrap(), event)
      assertTrue(filter.accept(list))
      assertEquals(list, findAnyRole(child, TraversalStrategy.SEARCH_FOCUS_FORWARD)?.node)
      assertEquals(list, findAnyRole(child, TraversalStrategy.SEARCH_FOCUS_BACKWARD)?.node)
      assertFalse(filter.accept(stackedView(positioned(Rect(0, 0, 100, 98)).apply {
        setBoundsInParent(Rect(0, 0, 100, 140))
      })))
      child.setBoundsInParent(Rect(0, 0, 100, 100))
      assertFalse(filter.accept(list))
      child.setBoundsInParent(Rect(0, 0, 100, 140))
      event.scrollDeltaY = -30
      AccessibilityNodeInfoUtils.noteSingleRowScroll(list.unwrap(), event)
      assertTrue(filter.accept(list))
      event.scrollDeltaX = 2
      AccessibilityNodeInfoUtils.noteSingleRowScroll(list.unwrap(), event)
      assertFalse(filter.accept(list))
      event.scrollDeltaX = 0
      event.toIndex = 6
      AccessibilityNodeInfoUtils.noteSingleRowScroll(list.unwrap(), event)
      assertFalse(filter.accept(list))
    } finally {
      AccessibilityNodeInfoUtils.noteSingleRowScroll(null, event)
    }
    assertFalse(filter.accept(list))
  }

  @Test
  fun aConfirmedTallRowRemainsScrollableAfterAReadingPause() {
    val child = positioned(Rect(0, 0, 100, 100)).apply {
      setBoundsInParent(Rect(0, 0, 100, 500))
    }
    val list = stackedView(child).apply { viewIdResourceName = "app:id/messages" }
    // The event holds its own node snapshot; the next swipe reads a new node for that view.
    val source = AccessibilityNodeInfo.obtain(list.unwrap())
    shadowOf(source).addChild(child.unwrap())
    assertEquals(1, source.childCount)
    val event = AccessibilityEvent.obtain(AccessibilityEvent.TYPE_VIEW_SCROLLED).apply {
      eventTime = SystemClock.uptimeMillis()
      fromIndex = 5
      toIndex = 5
      itemCount = 10
      scrollDeltaY = 48
      scrollDeltaX = 0
    }
    val filter = AccessibilityNodeInfoUtils.FILTER_AUTO_SCROLL_ANY_ROLE
    try {
      AccessibilityNodeInfoUtils.noteSingleRowScroll(source, event)
      shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMinutes(2))
      assertEquals(list, findAnyRole(child, TraversalStrategy.SEARCH_FOCUS_FORWARD)?.node)
      assertEquals(list, findAnyRole(child, TraversalStrategy.SEARCH_FOCUS_BACKWARD)?.node)

      // Old motion is usable only for a complete viewport-filling row of that same view.
      child.setBoundsInScreen(Rect(0, 20, 100, 100))
      assertNoScrollTarget(child)
      child.setBoundsInScreen(Rect(0, 10, 100, 110))
      list.setBoundsInScreen(Rect(0, 10, 100, 110))
      assertNoScrollTarget(child)
      list.setBoundsInScreen(Rect(0, 0, 100, 100))
      child.setBoundsInScreen(Rect(0, 0, 100, 100))
      list.viewIdResourceName = "app:id/other"
      assertNoScrollTarget(child)
      list.viewIdResourceName = "app:id/messages"
      assertTrue(filter.accept(list))
      val otherRow = positioned(Rect(0, 0, 100, 100)).apply {
        setBoundsInParent(Rect(0, 0, 100, 500))
      }
      stackedView(otherRow)
      assertNoScrollTarget(otherRow)
      AccessibilityNodeInfoUtils.clearSingleRowScroll()
      assertNoScrollTarget(child)
    } finally {
      AccessibilityNodeInfoUtils.clearSingleRowScroll()
    }
  }

  @Test
  fun anAmbiguousOrContradictoryScrollCannotKeepTheViewEligibleAfterAPause() {
    val child = positioned(Rect(0, 0, 100, 100)).apply {
      setBoundsInParent(Rect(0, 0, 100, 500))
    }
    val list = stackedView(child)
    val source = AccessibilityNodeInfo.obtain(list.unwrap())
    shadowOf(source).addChild(child.unwrap())
    val clock = shadowOf(Looper.getMainLooper())
    val event = AccessibilityEvent.obtain(AccessibilityEvent.TYPE_VIEW_SCROLLED).apply {
      fromIndex = 5
      toIndex = 6
      itemCount = 10
      scrollDeltaY = 48
      scrollDeltaX = 0
    }
    fun note() {
      event.eventTime = SystemClock.uptimeMillis()
      AccessibilityNodeInfoUtils.noteSingleRowScroll(source, event)
    }
    try {
      // The former frame reported two rows. It is not lasting evidence for this single row.
      note()
      assertEquals(list, findAnyRole(child, TraversalStrategy.SEARCH_FOCUS_FORWARD)?.node)
      clock.idleFor(Duration.ofSeconds(2))
      assertNoScrollTarget(child)

      event.toIndex = event.fromIndex
      event.scrollDeltaY = -1
      AccessibilityNodeInfoUtils.clearSingleRowScroll()
      note()
      clock.idleFor(Duration.ofSeconds(2))
      assertNoScrollTarget(child)

      event.scrollDeltaY = 48
      note()
      clock.idleFor(Duration.ofSeconds(2))
      assertEquals(list, findAnyRole(child, TraversalStrategy.SEARCH_FOCUS_BACKWARD)?.node)

      // A new horizontal event invalidates even the earlier confirmed axis.
      event.scrollDeltaX = 30
      note()
      assertNoScrollTarget(child)

      // A new source which cannot scroll to a position must not establish retained evidence.
      event.scrollDeltaX = 0
      source.removeAction(AccessibilityAction.ACTION_SCROLL_TO_POSITION)
      note()
      clock.idleFor(Duration.ofSeconds(2))
      assertNoScrollTarget(child)
    } finally {
      AccessibilityNodeInfoUtils.clearSingleRowScroll()
    }
  }

  @Test
  fun aLaterMultiRowRangeDoesNotEraseAConfirmedVerticalAxis() {
    val child = positioned(Rect(0, 0, 100, 100)).apply {
      setBoundsInParent(Rect(0, 0, 100, 500))
    }
    val list = stackedView(child).apply { viewIdResourceName = "app:id/messages" }
    val source = AccessibilityNodeInfo.obtain(list.unwrap())
    shadowOf(source).addChild(child.unwrap())
    val clock = shadowOf(Looper.getMainLooper())
    val event = AccessibilityEvent.obtain(AccessibilityEvent.TYPE_VIEW_SCROLLED).apply {
      fromIndex = 5
      toIndex = 5
      itemCount = 10
      scrollDeltaY = 48
      scrollDeltaX = 0
    }
    fun note(current: AccessibilityNodeInfo = source) {
      event.eventTime = SystemClock.uptimeMillis()
      AccessibilityNodeInfoUtils.noteSingleRowScroll(current, event)
    }
    try {
      note()
      clock.idleFor(Duration.ofMillis(200))
      event.toIndex = 6
      note()
      // A final singleton event with an undefined delta cannot renew the motion time.
      event.toIndex = 5
      event.scrollDeltaY = -1
      note()
      clock.idleFor(Duration.ofSeconds(2))
      assertEquals(list, findAnyRole(child, TraversalStrategy.SEARCH_FOCUS_FORWARD)?.node)
      assertEquals(list, findAnyRole(child, TraversalStrategy.SEARCH_FOCUS_BACKWARD)?.node)

      // A multi-row frame from an identity that replaced this view cannot inherit its proof.
      event.toIndex = 6
      event.scrollDeltaY = 48
      val replacement = AccessibilityNodeInfo.obtain(source).apply {
        viewIdResourceName = "app:id/other"
      }
      note(replacement)
      clock.idleFor(Duration.ofSeconds(2))
      assertNoScrollTarget(child)
      note()
      clock.idleFor(Duration.ofSeconds(2))
      assertNoScrollTarget(child)
    } finally {
      AccessibilityNodeInfoUtils.clearSingleRowScroll()
    }
  }

  @Test
  fun overlappingTallRowsCanContinueOnlyAConfirmedVerticalScroll() {
    val first = positioned(Rect(0, 0, 100, 70)).apply {
      setBoundsInParent(Rect(0, 0, 100, 500))
    }
    val second = positioned(Rect(0, 60, 100, 100)).apply {
      setBoundsInParent(Rect(0, 0, 100, 90))
    }
    val list = stackedView(first)
    val initial = AccessibilityNodeInfo.obtain(list.unwrap())
    shadowOf(initial).addChild(first.unwrap())
    val clock = shadowOf(Looper.getMainLooper())
    val event = AccessibilityEvent.obtain(AccessibilityEvent.TYPE_VIEW_SCROLLED).apply {
      fromIndex = 5
      toIndex = 5
      itemCount = 10
      scrollDeltaY = 48
      scrollDeltaX = 0
    }
    fun note(source: AccessibilityNodeInfo) {
      event.eventTime = SystemClock.uptimeMillis()
      AccessibilityNodeInfoUtils.noteSingleRowScroll(source, event)
    }
    try {
      note(initial)
      list.add(second)
      val moving = AccessibilityNodeInfo.obtain(initial)
      shadowOf(moving).addChild(second.unwrap())
      event.toIndex = 6
      note(moving)
      assertEquals(list, findAnyRole(first, TraversalStrategy.SEARCH_FOCUS_FORWARD)?.node)
      assertEquals(list, findAnyRole(second, TraversalStrategy.SEARCH_FOCUS_BACKWARD)?.node)

      // The exception only applies during actual vertical movement.
      clock.idleFor(Duration.ofSeconds(2))
      assertNoScrollTarget(first)
      assertNoScrollTarget(second)
      note(moving)
      second.setBoundsInScreen(Rect(0, 0, 100, 100))
      assertNoScrollTarget(first)
      second.setBoundsInScreen(Rect(10, 60, 100, 100))
      assertNoScrollTarget(first)
      second.setBoundsInScreen(Rect(0, 60, 100, 100))
      first.setBoundsInParent(Rect(0, 0, 100, 90))
      assertNoScrollTarget(first)
      first.setBoundsInParent(Rect(0, 0, 100, 500))
      event.scrollDeltaX = 20
      note(moving)
      assertNoScrollTarget(first)
      event.scrollDeltaX = 0
      note(moving)
      // A multi-row event alone is insufficient even when its movement is vertical.
      assertNoScrollTarget(first)
    } finally {
      AccessibilityNodeInfoUtils.clearSingleRowScroll()
    }
  }

  @Test
  fun aPositionActionDoesNotTurnPagesOrOverlappingViewsIntoRows() {
    val filter = AccessibilityNodeInfoUtils.FILTER_AUTO_SCROLL_ANY_ROLE
    assertFalse(filter.accept(stackedView(item())))
    assertFalse(filter.accept(stackedView(item(), item())))
    assertFalse(
      filter.accept(stackedView(positioned(Rect(0, 0, 50, 100)), positioned(Rect(50, 0, 100, 100))))
    )
    assertFalse(
      filter.accept(stackedView(positioned(Rect(0, 0, 100, 60)), positioned(Rect(0, 55, 100, 100))))
    )
  }

  @Test
  fun twoVisibleRowsAndPositionSupportAreBothNeeded() {
    val filter = AccessibilityNodeInfoUtils.FILTER_AUTO_SCROLL_ANY_ROLE
    val top = positioned(Rect(0, 0, 100, 50))
    val bottom = positioned(Rect(0, 50, 100, 100))
    val plain = Node("android.view.View", AccessibilityAction.ACTION_SCROLL_FORWARD)
    assertFalse(filter.accept(plain.add(top, bottom)))
    bottom.isVisibleToUser = false
    assertFalse(filter.accept(stackedView(top, bottom)))
    assertFalse(filter.accept(stackedView(top, positioned(Rect(0, 100, 100, 200)))))
    assertFalse(filter.accept(stackedView(top, positioned(Rect(15, 50, 100, 100)))))
  }


  @Test
  fun aPlainViewWithAnAxisOrCollectionInfoIsStillScrolled() {
    val filter = AccessibilityNodeInfoUtils.FILTER_AUTO_SCROLL_ANY_ROLE
    assertTrue(filter.accept(verticalScroller("android.view.View")))
    val list = Node("android.view.View", AccessibilityAction.ACTION_SCROLL_FORWARD)
    list.setCollectionInfo(AccessibilityNodeInfoCompat.CollectionInfoCompat.obtain(20, 0, false))
    assertTrue(filter.accept(list))
    // Other classes that scroll forward and back only are scrolled as before.
    assertTrue(
      filter.accept(Node("android.widget.FrameLayout", AccessibilityAction.ACTION_SCROLL_FORWARD))
    )
  }

  @Test
  fun aOneRowCollectionIsNotScrolled() {
    val pivot = item()
    val row =
      Node("android.widget.FrameLayout", AccessibilityAction.ACTION_SCROLL_FORWARD).add(pivot)
    row.setCollectionInfo(AccessibilityNodeInfoCompat.CollectionInfoCompat.obtain(1, 6, false))

    assertNull(findAnyRole(pivot, TraversalStrategy.SEARCH_FOCUS_FORWARD))
  }

  @Test
  fun aScrollerOffScreenIsNotScrolled() {
    val pivot = item()
    verticalScroller().add(pivot).isVisibleToUser = false

    assertNull(findAnyRole(pivot, TraversalStrategy.SEARCH_FOCUS_FORWARD))
  }

  @Test
  fun aScrollerThatCannotScrollBackIsNotFoundForBackward() {
    val pivot = item()
    verticalScroller().add(pivot)

    assertNull(findAnyRole(pivot, TraversalStrategy.SEARCH_FOCUS_BACKWARD))
  }

  @Test
  fun theAnyRoleFilterLeavesOutSeekBarsAndPickers() {
    val filter = AccessibilityNodeInfoUtils.FILTER_AUTO_SCROLL_ANY_ROLE
    assertTrue(filter.accept(verticalScroller()))
    assertFalse(filter.accept(verticalScroller("android.widget.SeekBar")))
    assertFalse(filter.accept(verticalScroller("android.widget.NumberPicker")))
    assertFalse(filter.accept(verticalScroller("android.widget.EditText")))
    assertFalse(filter.accept(verticalScroller("android.webkit.WebView")))
    assertFalse(filter.accept(item()))
  }

  @Test
  fun theLastItemInAnAnyRoleScrollerIsAtItsEdge() {
    val first = item()
    val last = item()
    val scroller = verticalScroller().add(first, last)
    val root = Node("android.widget.FrameLayout").add(scroller)
    val strategy = OrderedTraversalStrategy(root)

    val forward = TraversalStrategy.SEARCH_FOCUS_FORWARD
    val found = findAnyRole(last, forward)!!
    assertTrue(
      TraversalStrategyUtils.isAutoScrollEdgeListItem(
        last,
        found,
        /* ignoreDescendantsOfPivot= */ false,
        forward,
        /* focusFinder= */ null,
        strategy,
      )
    )
    // The next item is in the same scroller, so the move needn't scroll.
    assertFalse(
      TraversalStrategyUtils.isAutoScrollEdgeListItem(
        first,
        findAnyRole(first, forward)!!,
        /* ignoreDescendantsOfPivot= */ false,
        forward,
        /* focusFinder= */ null,
        strategy,
      )
    )
    assertEquals(scroller, found.node)
  }
}
