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
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.Feedback
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.compositor.Compositor
import io.github.aaron_gh.sandfly.screenreader.compositor.GlobalVariables
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.action.NavigationAction
import io.github.aaron_gh.sandfly.utils.Filter
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import io.github.aaron_gh.sandfly.utils.monitor.CollectionState
import io.github.aaron_gh.sandfly.utils.monitor.InputModeTracker
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy.SEARCH_FOCUS_BACKWARD
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy.SEARCH_FOCUS_FORWARD
import java.time.Duration
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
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
  private val feedback = ArrayList<Feedback>()
  private var nextId = 1L
  private var focusedNode: AccessibilityNodeInfoCompat? = null

  /** A node whose parent and children are set by the test. */
  private inner class Node(className: String, vararg actions: AccessibilityAction) :
    AccessibilityNodeInfoCompat(info(className, actions)) {
    var parentNode: Node? = null
    val children = mutableListOf<Node>()

    override fun getParent(): AccessibilityNodeInfoCompat? = parentNode

    override fun getParent(prefetchingStrategy: Int): AccessibilityNodeInfoCompat? = parentNode

    override fun refresh(): Boolean = true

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
    val service = Robolectric.buildService(SandFlyService::class.java).get()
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
                ?.let { target -> focusedNode = target }
              true
            }
          )
        }
  }

  @After
  fun tearDown() {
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
    shadowOf(pivot.unwrap()).setRefreshReturnValue(true)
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
    val pivot = list.children.last()
    assertEquals(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD, scrolls().single().nodeAction())

    // The app accepts both the forward page and the position request, but never moves the row.
    val page = ReflectionHelpers.getField<Any>(processor, "scrollCallback")
    assertTrue(
      ReflectionHelpers.callInstanceMethod<Boolean>(
        processor,
        "recoverUnmovedForwardPage",
        ReflectionHelpers.ClassParameter.from(page.javaClass, page),
        ReflectionHelpers.ClassParameter.from(AccessibilityNodeInfoCompat::class.java, list),
        ReflectionHelpers.ClassParameter.from(AccessibilityNodeInfoCompat::class.java, pivot),
        ReflectionHelpers.ClassParameter.from(Long::class.javaPrimitiveType, 200L),
        ReflectionHelpers.ClassParameter.from(Long::class.javaPrimitiveType, 180L),
      )
    )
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
