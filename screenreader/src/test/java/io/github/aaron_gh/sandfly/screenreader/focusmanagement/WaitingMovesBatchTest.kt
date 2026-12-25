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
import android.os.Looper
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.ActorState
import io.github.aaron_gh.sandfly.screenreader.ActorStateWritable
import io.github.aaron_gh.sandfly.screenreader.Feedback
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.actor.AutoScrollActor
import io.github.aaron_gh.sandfly.screenreader.compositor.Compositor
import io.github.aaron_gh.sandfly.screenreader.compositor.GlobalVariables
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.action.NavigationAction
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.AccessibilityFocusActionHistory
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionInfo
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionRecord
import io.github.aaron_gh.sandfly.utils.Filter
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import io.github.aaron_gh.sandfly.utils.input.ScrollEventInterpreter
import io.github.aaron_gh.sandfly.utils.monitor.CollectionState
import io.github.aaron_gh.sandfly.utils.monitor.InputModeTracker
import io.github.aaron_gh.sandfly.utils.output.ScrollActionRecord
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy.SEARCH_FOCUS_BACKWARD
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy.SEARCH_FOCUS_FORWARD
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.annotation.RealObject
import org.robolectric.shadows.ShadowAccessibilityNodeInfo
import org.robolectric.util.ReflectionHelpers

/**
 * Moves that waited for a list to scroll run together: the items before the last move's item are
 * passed without being focused, and only that item is focused. A move that would scroll or stop at
 * an edge runs on its own from the focused item, as before.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class WaitingMovesBatchTest {
  private lateinit var processor: FocusProcessorForLogicalNavigation
  private lateinit var service: SandFlyService
  private val feedback = ArrayList<Feedback>()
  private val focusRecords = mutableListOf<FocusActionRecord>()
  private var nextId = 1L
  private var failedFocus: ((AccessibilityNodeInfoCompat) -> Unit)? = null
  private var focusedNode: AccessibilityNodeInfoCompat? = null
  private val previousScroll = FocusProcessorForLogicalNavigation.lastScrollEventUptime()

  /** A node whose parent and children are set by the test. */
  private inner class Node(className: String, vararg actions: AccessibilityAction) :
    AccessibilityNodeInfoCompat(info(className, actions)) {
    var parentNode: Node? = null
    val children = mutableListOf<Node>()
    var childReads = 0

    override fun getParent(): AccessibilityNodeInfoCompat? = parentNode

    override fun getParent(prefetchingStrategy: Int): AccessibilityNodeInfoCompat? = parentNode

    override fun refresh(): Boolean = true

    override fun getChildCount(): Int = children.size

    override fun getChild(index: Int): AccessibilityNodeInfoCompat? {
      childReads++
      return children[index]
    }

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
      actions.forEach { addAction(it) }
      isScrollable = actions.any { it.id != AccessibilityNodeInfo.ACTION_CLICK }
    }

  /** Rows 100 high from 300 down, each a row clear of the edges of a list from 0 to 1000. */
  private fun rows(count: Int): List<Node> =
    List(count) { index ->
      Node("android.widget.TextView", AccessibilityAction.ACTION_CLICK).apply {
        setBoundsInScreen(Rect(0, 300 + index * 100, 200, 400 + index * 100))
        isFocusable = true
        isClickable = true
        text = "Row $index"
      }
    }

  private fun window(rows: List<Node>): Node {
    val list =
      Node(
          "android.widget.ListView",
          AccessibilityAction.ACTION_SCROLL_FORWARD,
          AccessibilityAction.ACTION_SCROLL_BACKWARD,
        )
        .apply { setBoundsInScreen(Rect(0, 0, 200, 1000)) }
        .add(*rows.toTypedArray())
    return Node("android.widget.FrameLayout").apply { setBoundsInScreen(Rect(0, 0, 200, 1000)) }
      .add(list)
  }

  @Before
  fun setUp() {
    service = Robolectric.buildService(SandFlyService::class.java).get()
    FormFactorUtils.initialize(service)
    TraversalTreeCache.clear("test")
    val monitor =
      object : AccessibilityFocusMonitor(service, null, null) {
        override fun getAccessibilityFocus(
          useInputFocusIfEmpty: Boolean,
          requireEditable: Boolean,
          isCurrent: Filter<AccessibilityNodeInfoCompat>?,
        ): AccessibilityNodeInfoCompat? = focusedNode
      }
    processor =
      FocusProcessorForLogicalNavigation(
          service,
          null,
          monitor,
          null,
          null,
          Compositor.TextComposer { _, _, _ -> null },
          GlobalVariables(service, InputModeTracker(), CollectionState(), null),
        )
        .apply {
          setPipeline(
            Pipeline.FeedbackReturner {
              feedback.add(it)
              it.failovers()
                .firstNotNullOfOrNull { part -> part.focus()?.target() }
                ?.let { target ->
                  failedFocus?.let {
                    it(target)
                    return@FeedbackReturner false
                  }
                  focusedNode = target
                }
              true
            }
          )
        }
  }

  @After
  fun tearDown() {
    // Let path reads finish before Robolectric changes the node shadow for the next test.
    focusRecords.forEach { it.nodePathDescription }
    ReflectionHelpers.setStaticField(
      FocusProcessorForLogicalNavigation::class.java, "lastScrollEventUptime", previousScroll
    )
    // clear() keeps the window root. A later test can reuse the same window and node IDs.
    focusedNode?.let { TraversalTreeCache.forgetWindow(it.windowId) }
    TraversalTreeCache.clear("test")
  }

  private fun action(
    direction: Int = SEARCH_FOCUS_FORWARD,
    target: Int = NavigationTarget.TARGET_DEFAULT,
  ) =
    NavigationAction.Builder()
      .setAction(NavigationAction.DIRECTIONAL_NAVIGATION)
      .setDirection(direction)
      .setTarget(target)
      .setShouldScroll(true)
      .build()

  private fun focusTargets(): List<AccessibilityNodeInfoCompat> =
    feedback.flatMap { it.failovers() }.mapNotNull { it.focus()?.target() }

  /** The scrolls of a node, leaving out resets of the scroll record. */
  private fun scrolls(): List<Feedback.Scroll> =
    feedback
      .flatMap { it.failovers() }
      .mapNotNull { it.scroll() }
      .filter { it.nodeCompat() != null }

  private fun waiting(): Int =
    ReflectionHelpers.getField<java.util.ArrayDeque<*>>(processor, "deferredNavigations").size

  /** Makes moves wait, as while an earlier swipe's scroll is still to focus the next item. */
  private fun startScrollWait() {
    ReflectionHelpers.setField(processor, "lastAutoScrollUptime", SystemClock.uptimeMillis())
    ReflectionHelpers.setField(
      processor,
      "pendingScrollSearchSerial",
      ReflectionHelpers.getField<Int>(processor, "navigationSerial"),
    )
  }

  private fun endScrollWait() {
    ReflectionHelpers.setField(processor, "pendingScrollSearchSerial", -1)
  }

  private fun runWaitingMoves() {
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
  }

  @Test
  fun impossibleFirstScrollAheadDoesNotLookForAnotherVisibleRow() {
    for (forward in listOf(true, false)) {
      val rows = rows(3)
      val list = window(rows).children.single()
      FocusProcessorForLogicalNavigation.forgetPage(list)
      val nextShown = booleanArrayOf(true)
      val pivot = rows[1]

      assertNull(processor.planScrollAhead(pivot, 48, forward, false, nextShown))
      assertFalse(nextShown[0])
      val firstReads = list.childReads
      assertEquals(0, firstReads)

      list.childReads = 0
      assertNull(processor.planScrollAhead(pivot, 48, forward, true, nextShown))
      assertTrue(nextShown[0])
      assertTrue(list.childReads > firstReads)
    }
  }

  @Test
  fun impossibleFirstPageDoesNotReadTheListWhenNoNeighborIsVisible() {
    for (forward in listOf(true, false)) {
      val pivot = rows(1).single()
      val list = window(listOf(pivot)).children.single()
      FocusProcessorForLogicalNavigation.forgetPage(list)
      val nextShown = booleanArrayOf(false)
      assertNull(processor.planScrollAhead(pivot, 48, forward, false, nextShown))
      assertFalse(nextShown[0])
      assertEquals(0, list.childReads)

      assertNull(processor.planScrollAhead(pivot, 48, forward, true, nextShown))
      assertFalse(nextShown[0])
      assertTrue(list.childReads > 0)
    }
  }

  @Test
  fun unsafeMeasuredFirstPageSkipsOtherItemsInBothDirections() {
    for (forward in listOf(true, false)) {
      val rows = rows(3)
      val list = window(rows).children.single()
      FocusProcessorForLogicalNavigation.forgetPage(list)
      try {
        FocusProcessorForLogicalNavigation.learnPage(list, 980, true, false)
        assertEquals(980, FocusProcessorForLogicalNavigation.learnedPage(list))
        val nextShown = booleanArrayOf(false)
        list.childReads = 0
        assertNull(processor.planScrollAhead(rows[1], 48, forward, false, nextShown))
        assertFalse(nextShown[0])
        assertEquals(0, list.childReads)

        assertNull(processor.planScrollAhead(rows[1], 48, forward, true, nextShown))
        assertTrue(nextShown[0])
        assertTrue(list.childReads > 0)
        assertEquals(980, FocusProcessorForLogicalNavigation.learnedPage(list))
      } finally {
        FocusProcessorForLogicalNavigation.forgetPage(list)
      }
    }
  }

  @Test
  fun firstScrollAheadStillPlansASafeMeasuredPageInBothDirections() {
    for (forward in listOf(true, false)) {
      val rows = rows(2)
      rows[0].setBoundsInScreen(Rect(0, 0, 200, 150))
      rows[1].setBoundsInScreen(Rect(0, 850, 200, 1000))
      val list = window(rows).children.single()
      FocusProcessorForLogicalNavigation.forgetPage(list)
      try {
        FocusProcessorForLogicalNavigation.learnPage(list, 750, true, false)
        val nextShown = booleanArrayOf(false)
        val pivot = if (forward) rows.last() else rows.first()
        val plan = processor.planScrollAhead(pivot, 48, forward, false, nextShown)
        assertEquals(list, plan?.list)
        assertEquals(750, plan?.pagePx)
        assertEquals(
          if (forward) AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
          else AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD,
          plan?.scrollAction,
        )
        assertFalse(nextShown[0])
      } finally {
        FocusProcessorForLogicalNavigation.forgetPage(list)
      }
    }
  }

  @Test
  fun unmeasuredPageCanStillScrollAheadOfATallItem() {
    for (forward in listOf(true, false)) {
      val row = rows(1).single()
      row.setBoundsInScreen(
        if (forward) Rect(0, 800, 200, 1200) else Rect(0, -200, 200, 150)
      )
      val list = window(listOf(row)).children.single()
      FocusProcessorForLogicalNavigation.forgetPage(list)
      val nextShown = booleanArrayOf(false)
      val plan = processor.planScrollAhead(row, 48, forward, false, nextShown)
      assertEquals(list, plan?.list)
      assertEquals(0, plan?.pagePx)
      assertFalse(nextShown[0])
    }
  }

  @Test
  fun safeFirstPageStillChecksWhetherTheNextItemIsAlreadyVisible() {
    for (forward in listOf(true, false)) {
      val rows = rows(3)
      rows[0].setBoundsInScreen(Rect(0, 100, 200, 250))
      rows[1].setBoundsInScreen(Rect(0, 300, 200, 700))
      rows[2].setBoundsInScreen(Rect(0, 750, 200, 900))
      val list = window(rows).children.single()
      FocusProcessorForLogicalNavigation.forgetPage(list)
      try {
        FocusProcessorForLogicalNavigation.learnPage(list, 550, true, false)
        val nextShown = booleanArrayOf(false)
        list.childReads = 0
        assertNull(processor.planScrollAhead(rows[1], 48, forward, false, nextShown))
        assertTrue(nextShown[0])
        assertTrue(list.childReads > 0)
      } finally {
        FocusProcessorForLogicalNavigation.forgetPage(list)
      }
    }
  }

  @Test
  fun editableAndWebFocusStillDeclineScrollAheadBeforeReadingListItems() {
    val pivot = rows(1).single().apply { setBoundsInScreen(Rect(0, 800, 200, 1000)) }
    val list = window(listOf(pivot)).children.single()
    FocusProcessorForLogicalNavigation.forgetPage(list)
    try {
      FocusProcessorForLogicalNavigation.learnPage(list, 700, true, false)
      val nextShown = booleanArrayOf(false)
      assertEquals(list, processor.planScrollAhead(pivot, 48, true, false, nextShown)?.list)

      pivot.isEditable = true
      list.childReads = 0
      assertNull(processor.planScrollAhead(pivot, 48, true, false, nextShown))
      assertFalse(nextShown[0])
      assertEquals(0, list.childReads)

      pivot.isEditable = false
      pivot.unwrap().addAction(AccessibilityNodeInfo.ACTION_NEXT_HTML_ELEMENT)
      assertNull(processor.planScrollAhead(pivot, 48, true, false, nextShown))
      assertFalse(nextShown[0])
      assertEquals(0, list.childReads)
    } finally {
      FocusProcessorForLogicalNavigation.forgetPage(list)
    }
  }

  @Test
  fun firstScrollAheadStillForgetsAnOverlongMeasuredPage() {
    val row = rows(1).single()
    row.setBoundsInScreen(Rect(0, 810, 200, 960))
    val list = window(listOf(row)).children.single()
    FocusProcessorForLogicalNavigation.forgetPage(list)
    try {
      FocusProcessorForLogicalNavigation.learnPage(list, 990, true, false)
      list.setBoundsInScreen(Rect(0, 0, 200, 960))
      assertEquals(990, FocusProcessorForLogicalNavigation.learnedPage(list))
      val nextShown = booleanArrayOf(false)
      assertNull(processor.planScrollAhead(row, 48, true, false, nextShown))
      assertEquals(0, FocusProcessorForLogicalNavigation.learnedPage(list))
      assertFalse(nextShown[0])
    } finally {
      FocusProcessorForLogicalNavigation.forgetPage(list)
    }
  }

  /** Sends a newly focused node through the actual scroll-ahead handler. */
  private fun scheduleScrollAhead(node: Node, forward: Boolean) {
    ReflectionHelpers.setStaticField(
      FocusProcessorForLogicalNavigation::class.java,
      "lastScrollEventUptime",
      SystemClock.uptimeMillis() - ScrollAhead.QUIET_MS,
    )
    ReflectionHelpers.setField(
      processor, "lastLogicalDirection", if (forward) SEARCH_FOCUS_FORWARD else SEARCH_FOCUS_BACKWARD
    )
    ReflectionHelpers.setField(processor, "lastLogicalDirectionUptime", SystemClock.uptimeMillis())
    val ahead = ReflectionHelpers.getField<ScrollAhead>(processor, "scrollAhead")
    ReflectionHelpers.callInstanceMethod<Unit>(
      ahead, "onFocused",
      ReflectionHelpers.ClassParameter.from(AccessibilityNodeInfoCompat::class.java, node),
    )
  }

  @Test
  fun scrollAheadActuallyMovesAPageAndPreparesTheNextItemWhenItAppears() {
    val wasEnabled = ReflectionHelpers.getStaticField<Boolean>(ScrollAhead::class.java, "enabled")
    val oldCallback = ReflectionHelpers.getStaticField<Runnable?>(ScrollAhead::class.java, "onNextItemShown")
    try {
      ScrollAhead.setEnabled(true)
      for (forward in listOf(true, false)) {
        feedback.clear()
        var prepared = 0
        ScrollAhead.setOnNextItemShown { prepared++ }
        val pivot = rows(1).single()
        pivot.setBoundsInScreen(
          if (forward) Rect(0, 800, 200, 1000) else Rect(0, 0, 200, 200)
        )
        val list = window(listOf(pivot)).children.single()
        FocusProcessorForLogicalNavigation.forgetPage(list)
        try {
          FocusProcessorForLogicalNavigation.learnPage(list, 700, true, false)
          scheduleScrollAhead(pivot, forward)
          shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(1))

          val page = scrolls().single()
          assertEquals(list, page.nodeCompat())
          assertEquals(ScrollActionRecord.SCROLL_AHEAD, page.source())
          assertEquals(
            if (forward) AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
            else AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD,
            page.nodeAction(),
          )
          assertEquals(0, prepared)

          // The page reveals the neighbor. Another page would now carry the current focus off
          // screen, but the follow-up check must still see and prepare the revealed neighbor.
          pivot.setBoundsInScreen(
            if (forward) Rect(0, 100, 200, 300) else Rect(0, 700, 200, 900)
          )
          val neighbor = rows(1).single().apply {
            text = "Revealed row"
            setBoundsInScreen(Rect(0, 400, 200, 600))
          }
          neighbor.parentNode = list
          list.children.add(if (forward) list.children.size else 0, neighbor)
          shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(250))

          assertEquals(1, scrolls().size)
          assertTrue(focusTargets().isEmpty())
          assertEquals(1, prepared)
        } finally {
          ScrollAhead.cancelAll("test")
          FocusProcessorForLogicalNavigation.forgetPage(list)
        }
      }
    } finally {
      ScrollAhead.cancelAll("test")
      ScrollAhead.setOnNextItemShown(oldCallback)
      ScrollAhead.setEnabled(wasEnabled)
    }
  }

  @Test
  fun turningOffScrollAheadOrStartingATouchCancelsTheScheduledFirstPlan() {
    val wasEnabled = ReflectionHelpers.getStaticField<Boolean>(ScrollAhead::class.java, "enabled")
    try {
      for (turnOff in listOf(true, false)) {
        ScrollAhead.setEnabled(true)
        val pivot = rows(1).single().apply { setBoundsInScreen(Rect(0, 800, 200, 1000)) }
        val list = window(listOf(pivot)).children.single()
        try {
          FocusProcessorForLogicalNavigation.learnPage(list, 700, true, false)
          list.childReads = 0
          scheduleScrollAhead(pivot, true)
          if (turnOff) {
            ScrollAhead.setEnabled(false)
            // A new focus while the setting is off must not schedule another attempt either.
            scheduleScrollAhead(pivot, true)
          } else {
            ScrollAhead.onAccessibilityEvent(
              AccessibilityEvent.obtain(AccessibilityEvent.TYPE_TOUCH_INTERACTION_START)
            )
          }
          shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(250))
          assertEquals(0, list.childReads)
          assertTrue(scrolls().isEmpty())
        } finally {
          ScrollAhead.cancelAll("test")
          FocusProcessorForLogicalNavigation.forgetPage(list)
        }
      }
    } finally {
      ScrollAhead.cancelAll("test")
      ScrollAhead.setEnabled(wasEnabled)
    }
  }

  @Test
  fun onlyTheQueueBehindARecoveredPageVisitsEachWaitingTarget() {
    val rows = rows(8)
    window(rows)
    focusedNode = rows[0]
    startScrollWait()
    val serial = ReflectionHelpers.getField<Int>(processor, "navigationSerial")
    ReflectionHelpers.setField(processor, "recoveredPageAt", serial)
    ReflectionHelpers.setField(processor, "drainRecoveryQueueAt", serial)
    repeat(3) { assertTrue(processor.onNavigationAction(action(), EVENT_ID_UNTRACKED)) }
    endScrollWait()
    // The first waiting move can have its own jump and follow-up page on this same list.
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    assertEquals(2, waiting())
    assertEquals(serial, ReflectionHelpers.getField<Int>(processor, "recoveredPageAt"))
    runWaitingMoves()
    assertEquals(rows.slice(1..3), focusTargets())
    assertEquals(0, waiting())

    startScrollWait()
    repeat(2) { assertTrue(processor.onNavigationAction(action(), EVENT_ID_UNTRACKED)) }
    endScrollWait()
    runWaitingMoves()
    assertEquals(listOf(rows[1], rows[2], rows[3], rows[5]), focusTargets())
    assertEquals(0, waiting())
  }

  @Suppress("DEPRECATION")
  private fun swipeAtBottomOfFirstPage(clipped: Boolean): Node {
    val rows = rows(3)
    val root = window(rows)
    val list = root.children.single()
    val afterList = rows(1).single().apply { setBoundsInScreen(Rect(0, 900, 200, 980)) }
    root.add(afterList)
    list.unwrap().apply {
      className = "androidx.recyclerview.widget.RecyclerView"
      setBoundsInScreen(Rect(0, 100, 200, 600))
      setBoundsInParent(Rect(0, 0, 200, if (clipped) 600 else 500))
      collectionInfo = AccessibilityNodeInfo.CollectionInfo.obtain(10, 1, false)
      removeAction(AccessibilityAction.ACTION_SCROLL_BACKWARD)
      addAction(AccessibilityAction.ACTION_SCROLL_TO_POSITION)
    }
    rows.forEachIndexed { index, item ->
      item.unwrap().collectionItemInfo =
        AccessibilityNodeInfo.CollectionItemInfo.obtain(index, 1, 0, 1, false, false)
    }
    val pivot = rows.last()
    focusedNode = pivot
    pivot.unwrap().isAccessibilityFocused = true
    // trackScroll refreshes platform copies of both the list and its focused row.
    shadowOf(list.unwrap()).setRefreshReturnValue(true)
    shadowOf(pivot.unwrap()).setRefreshReturnValue(true)
    root.children.forEach { shadowOf(root.unwrap()).addChild(it.unwrap()) }
    rows.forEach { shadowOf(list.unwrap()).addChild(it.unwrap()) }
    val swipe =
      NavigationAction.Builder.copy(action()).setInputMode(InputModeTracker.INPUT_MODE_TOUCH).build()
    // Let the test clock pass the interval in which the list counts as still moving.
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1))
    assertTrue(processor.onNavigationAction(swipe, EVENT_ID_UNTRACKED))
    return root
  }

  @Test
  fun positioningThatLeavesTheFocusedRowInPlaceDoesNotPageAgain() {
    val root = swipeAtBottomOfFirstPage(clipped = true)
    val (list, afterList) = root.children
    assertEquals(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD, scrolls().single().nodeAction())

    // The app accepts both the forward page and the position request, but never moves the row.
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1))
    assertEquals(
      listOf(
        AccessibilityNodeInfo.ACTION_SCROLL_FORWARD,
        AccessibilityAction.ACTION_SCROLL_TO_POSITION.id,
      ),
      scrolls().map { it.nodeAction() },
    )
    assertEquals(listOf<AccessibilityNodeInfoCompat>(afterList), focusTargets())
  }

  private fun stalledPage(): Node {
    val list = swipeAtBottomOfFirstPage(clipped = true).children.first()
    val clock = shadowOf(Looper.getMainLooper())
    clock.idleFor(Duration.ofMillis(160))
    assertEquals(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD, scrolls().single().nodeAction())
    clock.idleFor(Duration.ofMillis(40))
    assertEquals(AccessibilityAction.ACTION_SCROLL_TO_POSITION.id, scrolls()[1].nodeAction())
    assertTrue(focusTargets().isEmpty())
    // A real refresh would copy the new geometry into the node obtained for the position action.
    val callback = ReflectionHelpers.getField<Any>(processor, "scrollCallback")
    val moved = ReflectionHelpers.getField<AccessibilityNodeInfoCompat>(callback, "pivot")
    moved.setBoundsInScreen(Rect(0, 300, 200, 400))
    list.children.forEachIndexed { index, item ->
      item.setBoundsInScreen(Rect(0, 100 + 100 * index, 200, 200 + 100 * index))
    }
    return list
  }

  @Suppress("DEPRECATION")
  private fun Node.reveal(index: Int?, top: Int): Node {
    val row = rows(1).single()
    row.text = if (index == null) "Heading" else "Row $index"
    row.setBoundsInScreen(Rect(0, top, 200, top + 60))
    if (index == null) {
      row.isHeading = true
    } else {
      row.unwrap().collectionItemInfo =
        AccessibilityNodeInfo.CollectionItemInfo.obtain(index, 1, 0, 1, false, false)
    }
    shadowOf(row.unwrap()).setRefreshReturnValue(true)
    // The position request can carry a platform copy of the list.
    val page = scrolls().last().nodeCompat()!!
    val before = page.childCount
    shadowOf(unwrap()).addChild(row.unwrap())
    if (page.unwrap() !== unwrap() && page.childCount == before) {
      shadowOf(page.unwrap()).addChild(row.unwrap())
    }
    add(row)
    return row
  }

  @Test
  fun stalledPageRevealsTheHeadingBeforeTheNextNumberedRow() {
    val list = stalledPage()
    val heading = list.reveal(null, 400)
    val next = list.reveal(3, 460)
    runWaitingMoves()
    assertEquals(listOf(heading), focusTargets())
    assertTrue(processor.onNavigationAction(action(), EVENT_ID_UNTRACKED))
    assertEquals(listOf(heading, next), focusTargets())
    assertEquals(2, scrolls().size)
  }

  @Implements(AccessibilityNodeInfo::class)
  class SectionRows : ShadowAccessibilityNodeInfo() {
    @RealObject private lateinit var node: AccessibilityNodeInfo

    @Implementation(minSdk = 33)
    protected fun getChild(index: Int, flags: Int): AccessibilityNodeInfo? {
      // Count only subtree reads by WindowNodePrefetcher.Walk. A worker fetching just
      // siblings for the focus path can still be running when the scroll frame starts.
      if (
        flags and AccessibilityNodeInfo.FLAG_PREFETCH_DESCENDANTS_HYBRID != 0 &&
          Looper.myLooper() != Looper.getMainLooper()
      ) {
        if (index == 0) fullReads.incrementAndGet()
        onSubtreeRead?.invoke(node, index)
      }
      return getChild(index)
    }

    companion object {
      val fullReads = java.util.concurrent.atomic.AtomicInteger()
      @Volatile var onSubtreeRead: ((AccessibilityNodeInfo, Int) -> Unit)? = null
    }
  }

  @Suppress("DEPRECATION")
  private fun swipeAcrossSection(fromHeading: Boolean, lowerIndex: Int, fullReads: Int) {
    val title = Node("android.widget.TextView").apply {
      text = "Section"
      isHeading = true
    }
    val items = rows(5).toMutableList().apply { add(4, title) }
    val pivot = if (fromHeading) 4 else 3
    val root = window(items.take(pivot + 1))
    val list = root.children.single()
    list.className = "androidx.recyclerview.widget.RecyclerView"
    list.packageName = "app"
    list.unwrap().collectionInfo = AccessibilityNodeInfo.CollectionInfo.obtain(20, 1, false)
    list.setBoundsInScreen(Rect(0, 300, 200, 700))
    shadowOf(list.unwrap()).setRefreshReturnValue(true)
    shadowOf(root.unwrap()).addChild(list.unwrap())
    fun placeRows(last: Int) {
      items.forEachIndexed { index, item ->
        val top = 600 + (index - last) * 100
        val inset = if (item == title) 20 else 0
        item.setBoundsInScreen(Rect(inset, top, 200 - inset, top + 100))
        item.unwrap().setBoundsInParent(Rect(0, 0, 200 - 2 * inset, 100))
      }
    }
    placeRows(pivot)
    items.forEachIndexed { index, item ->
      if (item != title) {
        val number = if (index == 5) lowerIndex else 5 + index
        item.unwrap().collectionItemInfo =
          AccessibilityNodeInfo.CollectionItemInfo.obtain(number, 1, 0, 1, false, false)
      }
      shadowOf(item.unwrap()).setRefreshReturnValue(true)
      if (index <= pivot) shadowOf(list.unwrap()).addChild(item.unwrap())
    }
    focusedNode = items[pivot]
    items[pivot].isAccessibilityFocused = true
    val swipe =
      NavigationAction.Builder.copy(action()).setInputMode(InputModeTracker.INPUT_MODE_TOUCH).build()
    val clock = shadowOf(Looper.getMainLooper())
    clock.idleFor(Duration.ofSeconds(1))
    assertTrue(processor.onNavigationAction(swipe, EVENT_ID_UNTRACKED))
    val page = scrolls().single().nodeCompat()!!
    placeRows(items.lastIndex)
    for (index in pivot + 1..items.lastIndex) {
      val item = items[index]
      list.add(item)
      shadowOf(list.unwrap()).addChild(item.unwrap())
      if (page.childCount == index) shadowOf(page.unwrap()).addChild(item.unwrap())
    }
    SectionRows.fullReads.set(0)
    scrollEvent()
    clock.idleFor(Duration.ofMillis(16))
    assertEquals(listOf<AccessibilityNodeInfoCompat>(items[pivot + 1]), focusTargets())
    assertEquals(fullReads, SectionRows.fullReads.get())
  }

  @Test
  @Config(shadows = [ClearListCache::class, SectionRows::class])
  fun swipeAcrossSectionFocusesTheHeadingFromRowEightWithoutReadingTheList() {
    swipeAcrossSection(fromHeading = false, lowerIndex = 10, fullReads = 0)
  }

  @Test
  @Config(shadows = [ClearListCache::class, SectionRows::class])
  fun swipeAcrossSectionFocusesRowTenFromTheHeadingWithoutReadingTheList() {
    swipeAcrossSection(fromHeading = true, lowerIndex = 10, fullReads = 0)
  }

  @Test
  @Config(shadows = [ClearListCache::class, SectionRows::class])
  fun swipeAcrossSectionReadsTheListIfRowElevenFollowsTheHeading() {
    swipeAcrossSection(fromHeading = false, lowerIndex = 11, fullReads = 1)
  }

  @Suppress("DEPRECATION")
  private fun swipeAcrossUnindexedRows(inset: Boolean, fullReads: Int, changed: Boolean = false) {
    val items = rows(5)
    val root = window(items.take(4))
    val list = root.children.single()
    list.className = "android.view.View"
    list.packageName = "app"
    list.unwrap().addAction(AccessibilityAction.ACTION_SCROLL_TO_POSITION)
    list.setBoundsInScreen(Rect(0, 200, 200, 700))
    shadowOf(list.unwrap()).setRefreshReturnValue(true)
    shadowOf(root.unwrap()).addChild(list.unwrap())
    items.forEachIndexed { index, item ->
      item.packageName = "app"
      val part = Node("android.view.View")
      item.add(part)
      shadowOf(item.unwrap()).addChild(part.unwrap())
      shadowOf(item.unwrap()).setRefreshReturnValue(true)
      if (index < 4) shadowOf(list.unwrap()).addChild(item.unwrap())
    }
    focusedNode = items[3]
    items[3].isAccessibilityFocused = true
    val swipe =
      NavigationAction.Builder.copy(action()).setInputMode(InputModeTracker.INPUT_MODE_TOUCH).build()
    val clock = shadowOf(Looper.getMainLooper())
    clock.idleFor(Duration.ofSeconds(1))
    assertTrue(processor.onNavigationAction(swipe, EVENT_ID_UNTRACKED))
    val page = scrolls().single().nodeCompat()!!
    items.forEachIndexed { index, item ->
      val left = if (index == 1 && inset) 20 else 0
      val top = 200 + index * 100
      item.setBoundsInScreen(Rect(left, top, 200, top + 100))
      item.unwrap().setBoundsInParent(Rect(0, 0, 200 - left, 100))
      item.children.single().setBoundsInScreen(Rect(20, top, 180, top + 100))
    }
    list.add(items.last())
    shadowOf(list.unwrap()).addChild(items.last().unwrap())
    if (page.childCount == 4) shadowOf(page.unwrap()).addChild(items.last().unwrap())
    if (changed) items[3].text = "Replacement"
    SectionRows.fullReads.set(0)
    val secondRowRequested = CountDownLatch(1)
    val independentRowReads = AtomicBoolean()
    if (changed) {
      // The positionable-list fallback submits each direct row independently. Hold the
      // first request until the second arrives. A whole-list walk reads them in sequence.
      SectionRows.onSubtreeRead = { node, index ->
        if (node == list.unwrap()) {
          if (index == 0) independentRowReads.set(secondRowRequested.await(2, TimeUnit.SECONDS))
          if (index == 1) secondRowRequested.countDown()
        }
      }
    }
    try {
      scrollEvent()
      clock.idleFor(Duration.ofMillis(16))
    } finally {
      SectionRows.onSubtreeRead = null
    }
    assertEquals(listOf<AccessibilityNodeInfoCompat>(items.last()), focusTargets())
    // Counting getChild(0) calls from the prefetch worker. Two row reads on the
    // short path, or the list itself and all five rows on the ordinary path.
    assertEquals(fullReads, SectionRows.fullReads.get())
    if (changed) {
      assertTrue("The fallback must submit the direct rows independently", independentRowReads.get())
    }
  }

  @Test
  @Config(shadows = [ClearListCache::class, SectionRows::class])
  fun swipeInASingleColumnCanReadOnlyTheTwoUnnumberedRows() {
    swipeAcrossUnindexedRows(inset = false, fullReads = 2)
  }

  @Test
  @Config(shadows = [ClearListCache::class, SectionRows::class])
  fun changedStartingRowUsesTheOrdinaryListSearch() {
    swipeAcrossUnindexedRows(inset = false, fullReads = 6, changed = true)
  }

  @Test
  @Config(shadows = [ClearListCache::class, SectionRows::class])
  fun swipeUsesTheWholeListWhenAnUnnumberedRowIsInset() {
    swipeAcrossUnindexedRows(inset = true, fullReads = 6)
  }

  /** Robolectric implements getChild(index) but not the overload used for a batch read. */
  @Implements(AccessibilityNodeInfo::class)
  class ListNodes : ShadowAccessibilityNodeInfo() {
    @Implementation(minSdk = 33)
    protected fun getChild(index: Int, flags: Int): AccessibilityNodeInfo? {
      if (flags and AccessibilityNodeInfo.FLAG_PREFETCH_SIBLINGS != 0) batches++
      return getChild(index)
    }

    companion object {
      var batches = 0
    }
  }

  private fun scrollEvent() {
    FocusProcessorForLogicalNavigation.onScrollEventReceived(
      AccessibilityEvent(AccessibilityEvent.TYPE_VIEW_SCROLLED).apply { scrollDeltaY = 100 }
    )
  }

  @Suppress("DEPRECATION")
  @Test
  @Config(shadows = [ListNodes::class])
  fun onlyTheRecoveredSwipeWaitsForItsFollowUpPageToStop() {
    val list = stalledPage()
    val clock = shadowOf(Looper.getMainLooper())
    runWaitingMoves()
    assertEquals(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD, scrolls()[2].nodeAction())
    val next = list.reveal(3, 400)
    ListNodes.batches = 0
    scrollEvent()
    runWaitingMoves()
    assertTrue(focusTargets().isEmpty())
    assertEquals(0, ListNodes.batches)
    clock.idleFor(Duration.ofMillis(180))
    assertEquals(listOf(next), focusTargets())

    // On the same list, a later swipe's ordinary jump stays put. Its first retry should
    // see the next row while the list is moving, without waiting for the scroll to stop.
    list.unwrap().setBoundsInParent(Rect(0, 0, 200, 500))
    list.children[2].unwrap().isAccessibilityFocused = false
    next.unwrap().isAccessibilityFocused = true
    next.setBoundsInScreen(Rect(0, 500, 200, 600))
    focusedNode = next
    val swipe =
      NavigationAction.Builder.copy(action()).setInputMode(InputModeTracker.INPUT_MODE_TOUCH).build()
    assertTrue(processor.onNavigationAction(swipe, EVENT_ID_UNTRACKED))
    assertEquals(AccessibilityAction.ACTION_SCROLL_TO_POSITION.id, scrolls()[3].nodeAction())
    clock.idleFor(Duration.ofMillis(300))
    assertEquals(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD, scrolls()[4].nodeAction())
    next.setBoundsInScreen(Rect(0, 400, 200, 500))
    val following = list.reveal(4, 500)
    ListNodes.batches = 0
    scrollEvent()
    runWaitingMoves()
    assertTrue(ListNodes.batches > 0)
    assertEquals(listOf(next, following), focusTargets())
  }

  @Test
  fun anOrdinaryJumpThatLeavesTheRowInPlaceStillFallsBackToAPage() {
    swipeAtBottomOfFirstPage(clipped = false)
    assertEquals(AccessibilityAction.ACTION_SCROLL_TO_POSITION.id, scrolls().single().nodeAction())
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(320))
    assertEquals(
      listOf(
        AccessibilityAction.ACTION_SCROLL_TO_POSITION.id,
        AccessibilityNodeInfo.ACTION_SCROLL_FORWARD,
      ),
      scrolls().map { it.nodeAction() },
    )
  }

  @Test
  fun aNewMoveDoesNotReplaceACancelledMoveInTheRecoveryQueue() {
    val items = rows(7)
    window(items)
    focusedNode = items.first()
    startScrollWait()
    val serial = ReflectionHelpers.getField<Int>(processor, "navigationSerial")
    ReflectionHelpers.setField(processor, "recoveredPageAt", serial)
    ReflectionHelpers.setField(processor, "drainRecoveryQueueAt", serial)
    repeat(3) { assertTrue(processor.onNavigationAction(action(), EVENT_ID_UNTRACKED)) }
    endScrollWait()
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    assertEquals(2, waiting())
    assertTrue(processor.onNavigationAction(action(SEARCH_FOCUS_BACKWARD), EVENT_ID_UNTRACKED))
    repeat(2) { assertTrue(processor.onNavigationAction(action(), EVENT_ID_UNTRACKED)) }
    runWaitingMoves()
    assertEquals(listOf(items[1], items[2], items[4]), focusTargets())
    assertEquals(0, waiting())
  }

  @Test
  fun movesQueuedAfterTouchDropsTheRestOfADrainAreBatched() {
    val items = rows(7)
    window(items)
    focusedNode = items.first()
    startScrollWait()
    val serial = ReflectionHelpers.getField<Int>(processor, "navigationSerial")
    ReflectionHelpers.setField(processor, "drainRecoveryQueueAt", serial)
    repeat(3) { assertTrue(processor.onNavigationAction(action(), EVENT_ID_UNTRACKED)) }
    endScrollWait()
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    assertEquals(2, waiting())
    assertEquals(listOf(items[1]), focusTargets())

    val history = AccessibilityFocusActionHistory(org.robolectric.RuntimeEnvironment.getApplication())
    focusedNode = items[2]
    history.onAccessibilityFocusAction(
      items[2], FocusActionInfo.builder().setSourceAction(FocusActionInfo.TOUCH_EXPLORATION).build(),
      SystemClock.uptimeMillis(), null,
    )
    processor.setActorState(ActorState(ActorStateWritable(
      null, null, null, null, history.reader, null, null, null, null, null, null, null, null, null,
    )))
    runWaitingMoves()
    assertEquals(0, waiting())
    assertEquals(listOf(items[1]), focusTargets())

    // The navigation serial is still the same, but these are new moves.
    startScrollWait()
    repeat(2) { assertTrue(processor.onNavigationAction(action(), EVENT_ID_UNTRACKED)) }
    endScrollWait()
    runWaitingMoves()
    assertEquals(0, waiting())
    assertEquals(listOf(items[1], items[4]), focusTargets())
  }

  @Test
  fun waitingMovesBatchAgainWhenTheNextScrollIsNotPartOfTheRecovery() {
    val first = rows(4)
    window(first)
    focusedNode = first.last()
    startScrollWait()
    val serial = ReflectionHelpers.getField<Int>(processor, "navigationSerial")
    ReflectionHelpers.setField(processor, "recoveredPageAt", serial)
    ReflectionHelpers.setField(processor, "drainRecoveryQueueAt", serial)
    assertTrue(processor.onNavigationAction(action(), EVENT_ID_UNTRACKED))
    endScrollWait()
    runWaitingMoves()
    assertEquals(1, scrolls().size)
    // The swipe arriving during the last queued swipe's scroll starts another page.
    assertTrue(processor.onNavigationAction(action(), EVENT_ID_UNTRACKED))
    val second = rows(4)
    window(second)
    focusedNode = second.last()
    ReflectionHelpers.setField(processor, "scrollCallback", null)
    runWaitingMoves()
    assertEquals(2, scrolls().size)
    repeat(2) { assertTrue(processor.onNavigationAction(action(), EVENT_ID_UNTRACKED)) }
    val third = rows(4)
    window(third)
    focusedNode = third.first()
    ReflectionHelpers.setField(processor, "scrollCallback", null)
    runWaitingMoves()
    assertEquals(0, waiting())
    assertEquals(listOf(third[2]), focusTargets())
  }

  @Test
  fun movesArrivingWhileTheLastWaitingMoveScrollsStillVisitEachItem() {
    val firstPage = rows(4)
    window(firstPage)
    focusedNode = firstPage.last()
    startScrollWait()
    val serial = ReflectionHelpers.getField<Int>(processor, "navigationSerial")
    ReflectionHelpers.setField(processor, "recoveredPageAt", serial)
    ReflectionHelpers.setField(processor, "drainRecoveryQueueAt", serial)
    assertTrue(processor.onNavigationAction(action(), EVENT_ID_UNTRACKED))
    endScrollWait()
    runWaitingMoves()
    assertEquals(0, waiting())
    assertEquals(1, scrolls().size)

    // Two more swipes arrive before the first waiting swipe has focused its item.
    repeat(2) { assertTrue(processor.onNavigationAction(action(), EVENT_ID_UNTRACKED)) }
    assertEquals(2, waiting())
    val nextPage = rows(5)
    window(nextPage)
    focusedNode = nextPage[0]
    ReflectionHelpers.setField(processor, "scrollCallback", null)
    runWaitingMoves()
    assertEquals(nextPage.slice(1..2), focusTargets())
    assertEquals(serial, ReflectionHelpers.getField<Int>(processor, "recoveredPageAt"))
  }

  @Test
  fun threeWaitingMovesFocusOnlyTheThirdItem() {
    val rows = rows(6)
    window(rows)
    focusedNode = rows[0]
    startScrollWait()
    repeat(3) { assertTrue(processor.onNavigationAction(action(), EVENT_ID_UNTRACKED)) }
    assertEquals(3, waiting())

    endScrollWait()
    runWaitingMoves()

    assertEquals(listOf<AccessibilityNodeInfoCompat>(rows[3]), focusTargets())
    assertTrue(scrolls().isEmpty())
    assertEquals(0, waiting())
  }

  @Implements(AccessibilityNodeInfo::class)
  class ParentBatch : ShadowAccessibilityNodeInfo() {
    @Implementation(minSdk = 33)
    protected fun getParent(flags: Int): AccessibilityNodeInfo? {
      if (flags and AccessibilityNodeInfo.FLAG_PREFETCH_DESCENDANTS_BREADTH_FIRST != 0) {
        requests.add(flags)
        return reply
      }
      return getParent()
    }

    @Implementation(minSdk = 33)
    protected fun getChild(index: Int, flags: Int): AccessibilityNodeInfo? = getChild(index)

    companion object {
      val requests = mutableListOf<Int>()
      var reply: AccessibilityNodeInfo? = null
    }
  }

  private fun positionableFrame(wrongParent: Boolean) {
    val items = rows(5)
    val root = window(items.take(4))
    val list = root.children.single()
    list.className = "android.view.View"
    list.packageName = "app"
    list.unwrap().addAction(AccessibilityAction.ACTION_SCROLL_TO_POSITION)
    list.setBoundsInScreen(Rect(0, 300, 200, 700))
    shadowOf(list.unwrap()).setRefreshReturnValue(true)
    shadowOf(root.unwrap()).addChild(list.unwrap())
    items.take(4).forEach { shadowOf(list.unwrap()).addChild(it.unwrap()) }
    items.forEach { shadowOf(it.unwrap()).setRefreshReturnValue(true) }
    focusedNode = items[3]
    items[3].isAccessibilityFocused = true
    val swipe =
      NavigationAction.Builder.copy(action()).setInputMode(InputModeTracker.INPUT_MODE_TOUCH).build()
    val clock = shadowOf(Looper.getMainLooper())
    clock.idleFor(Duration.ofSeconds(1))
    assertTrue(processor.onNavigationAction(swipe, EVENT_ID_UNTRACKED))
    val page = scrolls().single().nodeCompat()!!
    items.forEachIndexed { index, item ->
      item.setBoundsInScreen(Rect(0, 200 + index * 100, 200, 300 + index * 100))
    }
    list.add(items.last())
    shadowOf(list.unwrap()).addChild(items.last().unwrap())
    if (page.childCount == 4) shadowOf(page.unwrap()).addChild(items.last().unwrap())
    ParentBatch.requests.clear()
    ParentBatch.reply = if (wrongParent) root.unwrap() else list.unwrap()
    try {
      scrollEvent()
      clock.idleFor(Duration.ofMillis(16))
      assertEquals(
        listOf(AccessibilityNodeInfo.FLAG_PREFETCH_DESCENDANTS_BREADTH_FIRST or
          AccessibilityNodeInfo.FLAG_PREFETCH_UNINTERRUPTIBLE),
        ParentBatch.requests
      )
      assertEquals(listOf<AccessibilityNodeInfoCompat>(items.last()), focusTargets())
    } finally {
      ParentBatch.reply = null
    }
  }

  @Test
  @Config(shadows = [TimedListReads::class, ParentBatch::class])
  fun swipeReadsThePositionableListThroughItsStartingRow() {
    positionableFrame(wrongParent = false)
  }

  @Test
  @Config(shadows = [TimedListReads::class, ParentBatch::class])
  fun swipeFallsBackToTheListWhenTheStartingRowHasAnotherParent() {
    positionableFrame(wrongParent = true)
  }

  /** The app returns the first row, but the batch leaves two siblings out of the cache. */
  @org.robolectric.annotation.Implements(android.accessibilityservice.AccessibilityService::class)
  class PartialCache : org.robolectric.shadows.ShadowAccessibilityService() {
    @org.robolectric.annotation.Implementation(minSdk = 33)
    protected fun clearCachedSubtree(node: AccessibilityNodeInfo) = true

    @org.robolectric.annotation.Implementation(minSdk = 33)
    protected fun isNodeInCache(node: AccessibilityNodeInfo) = node.text !in setOf("Row 2", "Row 3")
  }

  @org.robolectric.annotation.Implements(AccessibilityNodeInfo::class)
  class BatchRead : org.robolectric.shadows.ShadowAccessibilityNodeInfo() {
    @org.robolectric.annotation.Implementation(minSdk = 33)
    protected fun getChild(index: Int, flags: Int): AccessibilityNodeInfo? {
      if (flags == 0) reads[index] = SystemClock.uptimeMillis()
      return getChild(index)
    }

    companion object {
      val reads = java.util.concurrent.ConcurrentHashMap<Int, Long>()
    }
  }

  @Suppress("DEPRECATION")
  @Test
  @Config(shadows = [PartialCache::class, BatchRead::class])
  fun aScrollFrameReadsMissingSiblingsBeforeFocusingTheNextRow() {
    val items = rows(5)
    val root = window(items)
    val list = root.children.single()
    list.unwrap().apply {
      className = "androidx.recyclerview.widget.RecyclerView"
      packageName = "app"
      setBoundsInScreen(Rect(0, 300, 200, 700))
      collectionInfo = AccessibilityNodeInfo.CollectionInfo.obtain(10, 1, false)
    }
    shadowOf(list.unwrap()).setRefreshReturnValue(true)
    shadowOf(root.unwrap()).addChild(list.unwrap())
    items.forEachIndexed { index, item ->
      item.unwrap().collectionItemInfo =
        AccessibilityNodeInfo.CollectionItemInfo.obtain(index, 1, 0, 1, false, false)
      item.unwrap().setBoundsInParent(Rect(0, 0, 200, 100))
      shadowOf(item.unwrap()).setRefreshReturnValue(true)
      if (index < 4) shadowOf(list.unwrap()).addChild(item.unwrap())
    }
    val pivot = items[3]
    focusedNode = pivot
    pivot.isAccessibilityFocused = true
    list.children.removeAt(4)
    val swipe =
      NavigationAction.Builder.copy(action()).setInputMode(InputModeTracker.INPUT_MODE_TOUCH).build()
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1))
    assertTrue(processor.onNavigationAction(swipe, EVENT_ID_UNTRACKED))
    assertEquals(1, scrolls().size)
    val page = scrolls().single().nodeCompat()!!
    val before = page.childCount
    items.forEachIndexed { i, item ->
      item.setBoundsInScreen(Rect(0, 200 + i * 100, 200, 300 + i * 100))
    }
    shadowOf(list.unwrap()).addChild(items.last().unwrap())
    if (page.unwrap() !== list.unwrap() && page.childCount == before) {
      shadowOf(page.unwrap()).addChild(items.last().unwrap())
    }
    list.add(items.last())
    BatchRead.reads.clear()
    val start = SystemClock.uptimeMillis()
    runWaitingMoves()
    assertEquals(listOf<AccessibilityNodeInfoCompat>(items.last()), focusTargets())
    val deadline = FocusProcessorForLogicalNavigation.itemReadDeadline(start, true)
    for (index in 2..3) assertTrue(BatchRead.reads.getValue(index) in start until deadline)
  }

  @Implements(android.accessibilityservice.AccessibilityService::class)
  class TimedListReads : org.robolectric.shadows.ShadowAccessibilityService() {
    @Implementation(minSdk = 33)
    protected fun clearCachedSubtree(node: AccessibilityNodeInfo): Boolean {
      if (node.className == "android.widget.ListView" || node.className == "android.view.View") {
        onClear?.invoke()
      }
      return true
    }

    companion object {
      var onClear: (() -> Unit)? = null
    }
  }

  @Suppress("DEPRECATION")
  private fun swipeWithSlowListReads(
    misses: Int,
    positionable: Boolean = false,
    recycled: Boolean = false,
    otherSource: Boolean = false,
  ) {
    val items = rows(5)
    val root = window(items.take(4))
    val list = root.children.single()
    if (positionable) {
      list.unwrap().className = "android.view.View"
      list.unwrap().addAction(AccessibilityAction.ACTION_SCROLL_TO_POSITION)
    }
    list.packageName = "app"
    list.setBoundsInScreen(Rect(0, 300, 200, 700))
    shadowOf(list.unwrap()).setRefreshReturnValue(true)
    shadowOf(root.unwrap()).addChild(list.unwrap())
    items.take(4).forEach { shadowOf(list.unwrap()).addChild(it.unwrap()) }
    items.forEach { shadowOf(it.unwrap()).setRefreshReturnValue(true) }
    focusedNode = items[3]
    items[3].isAccessibilityFocused = true
    val swipe =
      NavigationAction.Builder.copy(action()).setInputMode(InputModeTracker.INPUT_MODE_TOUCH).build()
    val clock = shadowOf(Looper.getMainLooper())
    clock.idleFor(Duration.ofSeconds(1))
    assertTrue(processor.onNavigationAction(swipe, EVENT_ID_UNTRACKED))
    val page = scrolls().single().nodeCompat()!!
    items.forEachIndexed { index, item ->
      // The next row is inset, so the single full-width row shortcut cannot answer the swipe.
      val left = if (index == 4) 40 else 0
      item.setBoundsInScreen(Rect(left, 200 + index * 100, 200, 300 + index * 100))
    }
    list.add(items.last())
    shadowOf(list.unwrap()).addChild(items.last().unwrap())
    if (page.childCount == 4) shadowOf(page.unwrap()).addChild(items.last().unwrap())

    if (recycled) {
      // The node at the first position is now at the bottom. Its bounds suggest
      // a scroll in the opposite direction to the one reported by the list.
      items.first().setBoundsInScreen(Rect(0, 620, 200, 700))
    }
    var reads = 0
    fun frame() {
      scrollEvent()
      if (recycled) {
        FocusProcessorForLogicalNavigation.onFocusedRowRevealScroll(
          ScrollActionRecord(
            7, null, if (otherSource) root else list, ScrollActionRecord.ACTION_AUTO_SCROLL,
            SystemClock.uptimeMillis(), ScrollActionRecord.FOCUS,
          ),
          0,
          100,
        )
      }
      var clears = 0
      TimedListReads.onClear = {
        // The first clear refreshes the direct children. The second starts the list read.
        clears++
        if (clears == 2) {
          reads++
          // Advance Robolectric's clock past the whole-list deadline before prefetch starts.
          if (reads <= misses) SystemClock.sleep(51)
        }
      }
      try {
        clock.idleFor(Duration.ofMillis(16))
      } finally {
        TimedListReads.onClear = null
      }
      assertTrue("The list was still being tracked", clears > 0)
      if (positionable && reads == 2 && misses == 2) {
        assertTrue("Do not start a second prefetch on the retry", clears <= 2)
      }
    }
    frame()
    assertEquals(1, reads)
    assertTrue(focusTargets().isEmpty())
    frame()
    if (otherSource) {
      assertEquals(1, reads)
      assertTrue(focusTargets().isEmpty())
      return
    }
    assertEquals(2, reads)
    if (misses == 1) {
      assertEquals(listOf<AccessibilityNodeInfoCompat>(items.last()), focusTargets())
    } else {
      repeat(5) {
        frame()
        assertEquals("No further retry while scrolling", 2, reads)
        assertTrue(focusTargets().isEmpty())
      }
      // Once the events stop, the ordinary end-of-scroll search can finish the move.
      clock.idleFor(Duration.ofSeconds(1))
      assertEquals(listOf<AccessibilityNodeInfoCompat>(items.last()), focusTargets())
    }
  }

  @Suppress("DEPRECATION")
  private fun swipeThroughTallIndexedRow(
    reportedRow: Int, otherList: Boolean = false, directTouch: Boolean = false,
    lostFocus: Boolean = false, fillsViewport: Boolean = true, backward: Boolean = false,
  ) {
    val pivot = rows(1).single().apply {
      className = "android.view.ViewGroup"
      contentDescription = "Long message"
      setBoundsInScreen(if (backward) Rect(0, 100, 200, 390) else Rect(0, 310, 200, 600))
      setBoundsInParent(Rect(0, 0, 200, 1600))
      setCollectionItemInfo(
        AccessibilityNodeInfoCompat.CollectionItemInfoCompat.obtain(2, 1, 0, 1, false)
      )
      isAccessibilityFocused = true
    }
    val root = window(listOf(pivot))
    val list = root.children.single().apply {
      className = "androidx.recyclerview.widget.RecyclerView"
      packageName = "app"
      setCollectionInfo(AccessibilityNodeInfoCompat.CollectionInfoCompat.obtain(10, 1, false))
      setBoundsInScreen(Rect(0, 100, 200, 600))
      setBoundsInParent(Rect(0, 0, 200, 500))
    }
    root.packageName = "app"
    pivot.packageName = "app"
    focusedNode = pivot
    (listOf(root, list, pivot)).forEach { shadowOf(it.unwrap()).setRefreshReturnValue(true) }
    shadowOf(root.unwrap()).addChild(list.unwrap())
    shadowOf(list.unwrap()).addChild(pivot.unwrap())

    val clock = shadowOf(Looper.getMainLooper())
    clock.idleFor(Duration.ofSeconds(1))
    val swipe = NavigationAction.Builder.copy(action(
        if (backward) SEARCH_FOCUS_BACKWARD else SEARCH_FOCUS_FORWARD))
      .setInputMode(InputModeTracker.INPUT_MODE_TOUCH).build()
    assertTrue(processor.onNavigationAction(swipe, EVENT_ID_UNTRACKED))
    val scrollAction = if (backward) AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD
      else AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
    assertEquals(listOf(scrollAction), scrolls().map { it.nodeAction() })

    // The row now fills the viewport, and its own scrolling reports two events in the same row.
    pivot.setBoundsInScreen(if (fillsViewport) Rect(0, 100, 200, 600)
      else Rect(0, 100, 200, 570))
    val record = ScrollActionRecord(7, null, if (otherList) root else list,
      ScrollActionRecord.ACTION_AUTO_SCROLL, SystemClock.uptimeMillis(), ScrollActionRecord.FOCUS)
    fun onScroll(delta: Int) {
      FocusProcessorForLogicalNavigation.onScrollEventReceived(
        AccessibilityEvent(AccessibilityEvent.TYPE_VIEW_SCROLLED).apply { scrollDeltaY = delta }
      )
      FocusProcessorForLogicalNavigation.onFocusedRowRevealScroll(
        record, 0, delta, reportedRow, reportedRow, 10
      )
      clock.idleFor(Duration.ofMillis(20))
    }
    // At this point only 380 of the 500 viewport pixels have been reported. That is
    // enough to pass the page learning size check, but the page is not complete.
    onScroll(if (backward) -300 else 300)
    assertEquals(1, scrolls().size)
    val interpreter = ScrollEventInterpreter::class.java
    val lastDirectTouch = ReflectionHelpers.getStaticField<Long>(interpreter, "lastDirectTouchUptime")
    try {
      if (directTouch) {
        ReflectionHelpers.setStaticField(interpreter, "lastDirectTouchUptime", SystemClock.uptimeMillis())
      }
      if (lostFocus) {
        pivot.isAccessibilityFocused = false
      }
      onScroll(if (backward) -80 else 80)
    } finally {
      ReflectionHelpers.setStaticField(interpreter, "lastDirectTouchUptime", lastDirectTouch)
    }
    assertTrue(focusTargets().isEmpty())
    // The early check is still well before the usual 150 ms quiet interval.
    val expectedPages = if (reportedRow == 2 && !otherList && !directTouch && !lostFocus
        && fillsViewport) 2 else 1
    assertEquals(expectedPages, scrolls().size)
    assertEquals(0, FocusProcessorForLogicalNavigation.learnedPage(list))
  }

  @Test
  @Config(shadows = [ClearListCache::class, ListNodes::class])
  fun swipeContinuesOnceItsTallIndexedRowFillsTheListAndSlows() {
    swipeThroughTallIndexedRow(reportedRow = 2)
  }

  @Test
  @Config(shadows = [ClearListCache::class, ListNodes::class])
  fun aDifferentReportedRowCannotAccelerateTallRowScrolling() {
    swipeThroughTallIndexedRow(reportedRow = 3)
  }

  @Test
  @Config(shadows = [ClearListCache::class, ListNodes::class])
  fun anotherListsMotionCannotAccelerateTallRowScrolling() {
    swipeThroughTallIndexedRow(reportedRow = 2, otherList = true)
  }

  @Test
  @Config(shadows = [ClearListCache::class, ListNodes::class])
  fun directScrollingDoesNotAccelerateTheEarlierSwipe() {
    swipeThroughTallIndexedRow(reportedRow = 2, directTouch = true)
  }

  @Test
  @Config(shadows = [ClearListCache::class, ListNodes::class])
  fun aRowThatLostFocusCannotAccelerateScrolling() {
    swipeThroughTallIndexedRow(reportedRow = 2, lostFocus = true)
  }

  @Test
  @Config(shadows = [ClearListCache::class, ListNodes::class])
  fun aPartlyVisibleIndexedRowDoesNotRequestAnotherPageEarly() {
    swipeThroughTallIndexedRow(reportedRow = 2, fillsViewport = false)
  }

  @Test
  @Config(shadows = [ClearListCache::class, ListNodes::class])
  fun backwardSwipeContinuesOnceItsTallIndexedRowFillsTheListAndSlows() {
    swipeThroughTallIndexedRow(reportedRow = 2, backward = true)
  }

  @Test
  @Config(shadows = [TimedListReads::class, LocalRows::class])
  fun swipeRetriesASlowListReadOnTheNextFastFrame() {
    swipeWithSlowListReads(misses = 1)
  }

  @Test
  @Config(shadows = [TimedListReads::class, LocalRows::class])
  fun swipeDoesNotReadTheWholeListAgainAfterTwoSlowReads() {
    swipeWithSlowListReads(misses = 2)
  }

  @Test
  @Config(shadows = [TimedListReads::class, LocalRows::class])
  fun swipeInAPositionableViewCanRecoverBeforeTheListStops() {
    swipeWithSlowListReads(misses = 1, positionable = true)
  }

  @Test
  @Config(shadows = [TimedListReads::class, LocalRows::class])
  fun aPositionableViewDoesNotGetASecondRetry() {
    swipeWithSlowListReads(misses = 2, positionable = true)
  }

  @Test
  @Config(shadows = [TimedListReads::class, LocalRows::class])
  fun useThisScrollsDirectionWhenTheFirstRowIdWasRecycled() {
    swipeWithSlowListReads(misses = 1, positionable = true, recycled = true)
  }

  @Test
  @Config(shadows = [TimedListReads::class, LocalRows::class])
  fun anotherListsEventCannotOverrideTheRowsDirection() {
    swipeWithSlowListReads(misses = 1, positionable = true, recycled = true, otherSource = true)
  }

  /** A large scroll delta must not move the pivot away from an unchanged visible tall item. */
  @Suppress("DEPRECATION")
  private fun swipeAfterTallFocusCleared(
    forward: Boolean,
    changedText: Boolean = false,
    shortItem: Boolean = false,
    differentList: Boolean = false,
    touch: Boolean = true,
  ) {
    val windowId = 52
    val top = rows(1).single().apply { setBoundsInScreen(Rect(0, 0, 200, 90)) }
    val bottom = rows(1).single().apply { setBoundsInScreen(Rect(0, 610, 200, 700)) }
    val tallBounds = if (forward) Rect(10, 350, 190, 600) else Rect(10, 100, 190, 350)
    val tallSize = Rect(0, 0, 180, if (shortItem) 250 else 1800)
    val label = Node("android.widget.TextView").apply {
      text = "Long message"
      setBoundsInScreen(tallBounds)
      setBoundsInParent(tallSize)
    }
    val tall = Node("android.view.ViewGroup", AccessibilityAction.ACTION_CLICK).apply {
      isFocusable = true
      isClickable = true
      isAccessibilityFocused = true
      setBoundsInScreen(tallBounds)
      setBoundsInParent(tallSize)
      add(label)
    }
    val tallRow = Node("android.view.ViewGroup").apply {
      setBoundsInScreen(if (forward) Rect(0, 350, 200, 600) else Rect(0, 100, 200, 350))
      setBoundsInParent(Rect(0, 0, 200, tallSize.height()))
      add(tall)
    }
    val neighbor = rows(1).single().apply {
      text = "Neighbor"
      setBoundsInScreen(if (forward) Rect(0, 100, 200, 340) else Rect(0, 360, 200, 600))
    }
    val list = Node("android.view.View", AccessibilityAction.ACTION_SCROLL_FORWARD,
      AccessibilityAction.ACTION_SCROLL_BACKWARD, AccessibilityAction.ACTION_SCROLL_TO_POSITION).apply {
      setBoundsInScreen(Rect(0, 100, 200, 600))
      if (forward) add(neighbor, tallRow) else add(tallRow, neighbor)
    }
    val root = Node("android.widget.FrameLayout").apply {
      setBoundsInScreen(Rect(0, 0, 200, 700))
      add(top, list, bottom)
    }
    fun wire(node: Node) {
      node.packageName = "app"
      ReflectionHelpers.setField(node.unwrap(), "mWindowId", windowId)
      shadowOf(node.unwrap()).setRefreshReturnValue(true)
      node.children.forEach {
        shadowOf(node.unwrap()).addChild(it.unwrap())
        wire(it)
      }
    }
    wire(root)
    shadowOf(service).setRootInActiveWindow(root.unwrap())
    TraversalTreeCache.put(root, io.github.aaron_gh.sandfly.utils.traversal.OrderedTraversalStrategy(root))
    val history = AccessibilityFocusActionHistory(org.robolectric.RuntimeEnvironment.getApplication())
    history.onAccessibilityFocusAction(
      tall, FocusActionInfo.builder().setSourceAction(FocusActionInfo.LOGICAL_NAVIGATION).build(),
      SystemClock.uptimeMillis(), null,
    )
    history.reader.lastFocusActionRecord!!.let { record ->
      record.nodePathDescription
    }
    val scroller = AutoScrollActor().apply { setPipeline(Pipeline.FeedbackReturner { true }) }
    processor.setActorState(ActorState(ActorStateWritable(
      null, null, null, scroller.stateReader, history.reader, null, null, null, null, null, null,
      null, null, null,
    )))
    val oldDelta = ReflectionHelpers.getStaticField<Int>(
      FocusProcessorForLogicalNavigation::class.java, "scrollDeltaSumY")
    try {
      TraversalTreeCache.rememberPivot(tall)
      ReflectionHelpers.setStaticField(FocusProcessorForLogicalNavigation::class.java,
        "scrollDeltaSumY", oldDelta + if (forward) 3000 else -3000)
      val oldList = if (differentList) Node("android.view.View", AccessibilityAction.ACTION_SCROLL_FORWARD,
        AccessibilityAction.ACTION_SCROLL_BACKWARD, AccessibilityAction.ACTION_SCROLL_TO_POSITION).apply {
        setBoundsInScreen(Rect(0, 100, 200, 600))
        wire(this)
      } else list
      ReflectionHelpers.setField(processor, "listAtScrollStart", oldList)
      ReflectionHelpers.setField(processor, "lastAutoScrollUptime", SystemClock.uptimeMillis())
      tall.isAccessibilityFocused = false
      focusedNode = null
      if (changedText) label.text = "Different message"
      val swipe = NavigationAction.Builder.copy(action(
        if (forward) SEARCH_FOCUS_FORWARD else SEARCH_FOCUS_BACKWARD))
        .setUseInputFocusAsPivotIfEmpty(true)
        .setInputMode(if (touch) InputModeTracker.INPUT_MODE_TOUCH else InputModeTracker.INPUT_MODE_KEYBOARD)
        .build()
      processor.onNavigationAction(swipe, EVENT_ID_UNTRACKED)
      if (!changedText && !shortItem && !differentList && touch) {
        val expected = if (forward) AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
          else AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD
        assertEquals(listOf(expected), scrolls().map { it.nodeAction() })
        assertEquals(list, scrolls().single().nodeCompat())
        assertTrue(focusTargets().isEmpty())
      } else {
        assertTrue(scrolls().isEmpty())
      }
    } finally {
      ReflectionHelpers.setStaticField(FocusProcessorForLogicalNavigation::class.java,
        "scrollDeltaSumY", oldDelta)
      TraversalTreeCache.forgetWindow(windowId)
      TraversalTreeCache.clear("test")
    }
  }

  @Test
  @Config(shadows = [LocalRows::class, ClearListCache::class])
  fun aForwardSwipeAfterTallFocusWasClearedContinuesFromTheSameItem() {
    swipeAfterTallFocusCleared(forward = true)
  }

  @Test
  @Config(shadows = [LocalRows::class, ClearListCache::class])
  fun aBackwardSwipeAfterTallFocusWasClearedContinuesFromTheSameItem() {
    swipeAfterTallFocusCleared(forward = false)
  }

  @Test
  @Config(shadows = [LocalRows::class, ClearListCache::class])
  fun aRecycledTallItemWithDifferentTextCannotRecoverThePivot() {
    swipeAfterTallFocusCleared(forward = true, changedText = true)
  }

  @Test
  @Config(shadows = [LocalRows::class, ClearListCache::class])
  fun anOrdinaryShortItemDoesNotUseTallFocusRecovery() {
    swipeAfterTallFocusCleared(forward = true, shortItem = true)
  }

  @Test
  @Config(shadows = [LocalRows::class, ClearListCache::class])
  fun tallFocusRecoveryCannotUseAnotherList() {
    swipeAfterTallFocusCleared(forward = true, differentList = true)
  }

  @Test
  @Config(shadows = [LocalRows::class, ClearListCache::class])
  fun aKeyboardMoveDoesNotUseTheTouchTallFocusRecovery() {
    swipeAfterTallFocusCleared(forward = true, touch = false)
  }

  @Test
  fun waitingMovesBackFocusOnlyTheLastItem() {
    val rows = rows(6)
    window(rows)
    focusedNode = rows[4]
    startScrollWait()
    repeat(2) {
      assertTrue(processor.onNavigationAction(action(SEARCH_FOCUS_BACKWARD), EVENT_ID_UNTRACKED))
    }

    endScrollWait()
    runWaitingMoves()

    assertEquals(listOf<AccessibilityNodeInfoCompat>(rows[2]), focusTargets())
  }

  @Test
  fun aMoveThatScrollsRunsFromTheFocusedItem() {
    val rows = rows(4)
    window(rows)
    focusedNode = rows[2]
    startScrollWait()
    repeat(3) { assertTrue(processor.onNavigationAction(action(), EVENT_ID_UNTRACKED)) }

    endScrollWait()
    runWaitingMoves()

    // The second move would scroll the list from the last row, so the first focuses that row and
    // the second runs from it; the third waits for the scroll.
    assertEquals(listOf<AccessibilityNodeInfoCompat>(rows[3]), focusTargets())
    assertEquals(1, scrolls().size)
    assertEquals(1, waiting())
  }

  @org.robolectric.annotation.Implements(android.accessibilityservice.AccessibilityService::class)
  class ClearListCache : org.robolectric.shadows.ShadowAccessibilityService() {
    @org.robolectric.annotation.Implementation(minSdk = 33)
    protected fun clearCachedSubtree(node: AccessibilityNodeInfo) = true
  }

  /** Android keeps reporting the revealed row while the app confirms each new focus action. */
  @Suppress("DEPRECATION")
  private fun swipesAfterReveal(withControl: Boolean) {
    val items = rows(6)
    val root = window(items)
    val list = root.children.single()
    val row = items.first()
    list.className = "androidx.recyclerview.widget.RecyclerView"
    list.unwrap().collectionInfo = AccessibilityNodeInfo.CollectionInfo.obtain(50, 1, false)
    list.setBoundsInScreen(Rect(0, 340, 200, 1000))
    row.setBoundsInScreen(Rect(0, 340, 200, 400))
    row.unwrap().setBoundsInParent(Rect(0, 0, 200, 100))
    (listOf(root, list) + items).forEach {
      ReflectionHelpers.setField(it.unwrap(), "mWindowId", 42)
      shadowOf(it.unwrap()).setRefreshReturnValue(true)
    }
    shadowOf(root.unwrap()).addChild(list.unwrap())
    items.forEach { shadowOf(list.unwrap()).addChild(it.unwrap()) }
    val history = AccessibilityFocusActionHistory(org.robolectric.RuntimeEnvironment.getApplication())
    val scroller = AutoScrollActor().apply { setPipeline(Pipeline.FeedbackReturner { true }) }
    processor.setActorState(ActorState(ActorStateWritable(
      null, null, null, scroller.stateReader, history.reader, null, null, null, null, null, null,
      null, null, null,
    )))
    processor.setPipeline(Pipeline.FeedbackReturner { message ->
      feedback.add(message)
      message.failovers().firstNotNullOfOrNull { it.scroll() }?.let { scroll ->
        scroll.nodeToMoveOnScreen()?.let {
          scroller.ensureOnScreen(
            scroll.userAction(), scroll.nodeCompat()!!, it, scroll.source(), scroll.timeout(),
            EVENT_ID_UNTRACKED,
          )
        }
      }
      true
    })
    var confirmed = items[1]
    fun swipe(direction: Int, expected: Node) {
      val request = NavigationAction.Builder.copy(action(direction))
        .setInputMode(InputModeTracker.INPUT_MODE_TOUCH).build()
      val before = focusTargets().size
      assertTrue(processor.onNavigationAction(request, EVENT_ID_UNTRACKED))
      assertEquals(listOf(expected), focusTargets().drop(before))
      val focus = feedback.flatMap { it.failovers() }.mapNotNull { it.focus() }.last()
      confirmed.isAccessibilityFocused = false
      confirmed = expected
      confirmed.isAccessibilityFocused = true
      history.onAccessibilityFocusAction(
        expected, focus.focusActionInfo()!!, SystemClock.uptimeMillis(), null,
      )
      history.reader.lastFocusActionRecord?.let { focusRecords.add(it) }
    }

    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1))
    focusedNode = confirmed
    confirmed.isAccessibilityFocused = true
    swipe(SEARCH_FOCUS_BACKWARD, row)
    assertEquals(row, scrolls().single().nodeToMoveOnScreen())
    // Keep the monitor's answer fixed. Only the focus action history advances with each swipe.
    focusedNode = row
    items.forEachIndexed { index, item ->
      item.setBoundsInScreen(Rect(0, 340 + 100 * index, 200, 440 + 100 * index))
    }
    if (withControl) {
      val control = rows(1).single().apply {
        text = "Control"
        setBoundsInScreen(Rect(20, 350, 180, 400))
        ReflectionHelpers.setField(unwrap(), "mWindowId", 42)
        shadowOf(unwrap()).setRefreshReturnValue(true)
      }
      row.add(control)
      shadowOf(row.unwrap()).addChild(control.unwrap())
      TraversalTreeCache.clear("control appeared with the revealed row")
      swipe(SEARCH_FOCUS_FORWARD, control)
      swipe(SEARCH_FOCUS_FORWARD, items[1])
      swipe(SEARCH_FOCUS_FORWARD, control)
    } else {
      swipe(SEARCH_FOCUS_FORWARD, items[1])
      swipe(SEARCH_FOCUS_FORWARD, items[2])
      swipe(SEARCH_FOCUS_FORWARD, items[3])
      swipe(SEARCH_FOCUS_FORWARD, items[1])
    }
  }

  @Test
  @Config(shadows = [LocalRows::class, ClearListCache::class])
  fun swipesUseTheConfirmedSiblingForOneExtraMoveThenUseTheReportedRow() {
    swipesAfterReveal(withControl = false)
  }

  @Test
  @Config(shadows = [LocalRows::class, ClearListCache::class])
  fun swipesUseAControlOfTheRevealedRowOnlyOnTheNextMove() {
    swipesAfterReveal(withControl = true)
  }

  /** Local order uses the two-argument overload, which Robolectric does not shadow. */
  @org.robolectric.annotation.Implements(AccessibilityNodeInfo::class)
  class LocalRows : org.robolectric.shadows.ShadowAccessibilityNodeInfo() {
    @org.robolectric.annotation.Implementation(minSdk = 33)
    protected fun getChild(index: Int, flags: Int): AccessibilityNodeInfo? = getChild(index)
  }

  private fun swipeToDepartingRow(focusMoves: Boolean) {
    val items = rows(4)
    val root = window(items)
    val list = root.children.single()
    val departing = items[0]
    val pivot = items[1]
    list.unwrap().className = "androidx.recyclerview.widget.RecyclerView"
    list.unwrap().collectionInfo = AccessibilityNodeInfo.CollectionInfo.obtain(50, 1, false)
    list.setBoundsInScreen(Rect(0, 399, 200, 700))
    departing.setBoundsInScreen(Rect(0, 399, 200, 400))
    (listOf(root, list) + items).forEach {
      ReflectionHelpers.setField(it.unwrap(), "mWindowId", 42)
      shadowOf(it.unwrap()).setRefreshReturnValue(true)
    }
    shadowOf(root.unwrap()).addChild(list.unwrap())
    items.forEach { shadowOf(list.unwrap()).addChild(it.unwrap()) }
    focusedNode = pivot
    pivot.isAccessibilityFocused = true
    failedFocus = { target ->
      assertEquals(departing, target)
      shadowOf(target.unwrap()).setRefreshReturnValue(false)
      departing.isVisibleToUser = false
      pivot.setBoundsInScreen(Rect(0, 399, 200, 499))
      if (focusMoves) {
        pivot.isAccessibilityFocused = false
        focusedNode = items[2]
      }
    }
    val swipe =
      NavigationAction.Builder.copy(action(SEARCH_FOCUS_BACKWARD))
        .setInputMode(InputModeTracker.INPUT_MODE_TOUCH)
        .build()
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1))
    processor.onNavigationAction(swipe, EVENT_ID_UNTRACKED)
    assertEquals(listOf<AccessibilityNodeInfoCompat>(departing), focusTargets())
    if (focusMoves) {
      assertTrue(scrolls().isEmpty())
    } else {
      val scroll = scrolls().single()
      assertEquals(AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD, scroll.nodeAction())
      assertEquals(list, scroll.nodeCompat())
      val callback = ReflectionHelpers.getField<Any>(processor, "scrollCallback")
      assertEquals(pivot, ReflectionHelpers.getField<AccessibilityNodeInfoCompat>(callback, "pivot"))
    }
  }

  @Test
  @Config(shadows = [ClearListCache::class, LocalRows::class])
  fun scrollsOnceFromThePivotIfThePreviousRowDisappearsDuringFocus() {
    swipeToDepartingRow(focusMoves = false)
  }

  @Test
  @Config(shadows = [ClearListCache::class, LocalRows::class])
  fun doesNotScrollIfFocusMovedAsThePreviousRowDisappeared() {
    swipeToDepartingRow(focusMoves = true)
  }

  @Test
  fun theBatchStopsBeforeAMoveThatScrolls() {
    val rows = rows(4)
    window(rows)
    focusedNode = rows[0]
    startScrollWait()
    repeat(4) { assertTrue(processor.onNavigationAction(action(), EVENT_ID_UNTRACKED)) }

    endScrollWait()
    runWaitingMoves()

    // Rows 1 and 2 are passed and row 3 is focused; the fourth move then scrolls from row 3.
    assertEquals(listOf<AccessibilityNodeInfoCompat>(rows[3]), focusTargets())
    assertEquals(1, scrolls().size)
    assertEquals(0, waiting())
  }

  @Test
  fun movesOfAnotherKindRunOneByOne() {
    val rows = rows(6)
    rows.forEach { it.isHeading = true }
    window(rows)
    focusedNode = rows[0]
    startScrollWait()
    assertTrue(processor.onNavigationAction(action(), EVENT_ID_UNTRACKED))
    assertTrue(
      processor.onNavigationAction(
        action(target = NavigationTarget.TARGET_HEADING),
        EVENT_ID_UNTRACKED,
      )
    )

    endScrollWait()
    runWaitingMoves()

    assertEquals(listOf<AccessibilityNodeInfoCompat>(rows[1], rows[2]), focusTargets())
  }

  @Test
  fun oneWaitingMoveRunsAsBefore() {
    val rows = rows(6)
    window(rows)
    focusedNode = rows[0]
    startScrollWait()
    assertTrue(processor.onNavigationAction(action(), EVENT_ID_UNTRACKED))

    endScrollWait()
    runWaitingMoves()

    assertEquals(listOf<AccessibilityNodeInfoCompat>(rows[1]), focusTargets())
  }
}
