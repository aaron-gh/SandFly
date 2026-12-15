/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */

package io.github.aaron_gh.sandfly.screenreader.focusmanagement

import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.FocusProcessorForLogicalNavigation.TwoRowDecision.SEARCH
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.FocusProcessorForLogicalNavigation.TwoRowDecision.SKIP_FOR_SCROLL
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.FocusProcessorForLogicalNavigation.TwoRowDecision.USE_FULL_ORDER
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.FocusProcessorForLogicalNavigation.TwoRowDecision.WAIT_FOR_ROW
import io.github.aaron_gh.sandfly.utils.Filter
import io.github.aaron_gh.sandfly.utils.traversal.OrderedTraversalStrategy
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy.SEARCH_FOCUS_BACKWARD
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy.SEARCH_FOCUS_FORWARD
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers

/** An icon's container can be read before its child during an automatic scroll. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class EarlyScrollOrderTest {
  private var nextId = 1L

  private inner class Node(label: String?, bounds: Rect) :
    AccessibilityNodeInfoCompat(
      AccessibilityNodeInfo.obtain().apply {
        ReflectionHelpers.setField(this, "mSourceNodeId", nextId++)
        className = "android.view.View"
        text = label
        isVisibleToUser = true
        isFocusable = label != null
        isClickable = label != null
        setBoundsInScreen(bounds)
        setBoundsInParent(bounds)
      }
    ) {
    val children = mutableListOf<AccessibilityNodeInfoCompat?>()
    var parentNode: Node? = null
    var traversalBeforeNode: Node? = null

    override fun refresh() = true

    override fun getParent(): AccessibilityNodeInfoCompat? = parentNode

    override fun getTraversalBefore(): AccessibilityNodeInfoCompat? = traversalBeforeNode

    override fun getChildCount() = children.size

    override fun getChild(index: Int): AccessibilityNodeInfoCompat? = children[index]

    fun add(vararg nodes: Node?): Node {
      nodes.forEach {
        it?.parentNode = this
        children.add(it)
      }
      return this
    }
  }

  @Test
  fun aNewlyVisibleActionInTheStartingRowPrecedesTheNextRow() {
    val first = Node("Title", Rect(0, 0, 50, 20))
    val more = Node("More", Rect(50, 0, 100, 20))
    val current = Node(null, Rect(0, 0, 100, 20)).add(first, more)
    val below = Node("Below", Rect(0, 20, 100, 40))
    val above = Node("Above", Rect(0, -20, 100, 0))
    assertEquals(
      more,
      FocusProcessorForLogicalNavigation.nextInRows(current, below, first, SEARCH_FOCUS_FORWARD).target(),
    )
    assertEquals(
      first,
      FocusProcessorForLogicalNavigation.nextInRows(current, above, more, SEARCH_FOCUS_BACKWARD).target(),
    )
  }

  @Test
  fun enteringTheAdjacentRowKeepsItsFirstAndLastActions() {
    val first = Node("First", Rect(0, 20, 50, 40))
    val last = Node("Last", Rect(50, 20, 100, 40))
    val row = Node(null, Rect(0, 20, 100, 40)).add(first, last)
    val top = Node("Top", Rect(0, 0, 100, 20))
    val end = Node("Bottom", Rect(0, 40, 100, 60))
    assertEquals(
      first,
      FocusProcessorForLogicalNavigation.nextInRows(top, row, top, SEARCH_FOCUS_FORWARD).target(),
    )
    assertEquals(
      last,
      FocusProcessorForLogicalNavigation.nextInRows(end, row, end, SEARCH_FOCUS_BACKWARD).target(),
    )
  }

  @Test
  fun missingPivotAndUnreadChildrenFallBackAndNestedScrollersRejectTheRestOfTheScroll() {
    val first = Node("Title", Rect(0, 0, 100, 20))
    val current = Node(null, Rect(0, 0, 100, 20)).add(first)
    val next = Node("Next", Rect(0, 20, 100, 40))
    val missing = Node("Missing", Rect(0, 0, 100, 20))
    assertEquals(
      USE_FULL_ORDER,
      FocusProcessorForLogicalNavigation.nextInRows(current, next, missing, SEARCH_FOCUS_FORWARD)
        .decision(),
    )
    current.add(null)
    assertEquals(
      USE_FULL_ORDER,
      FocusProcessorForLogicalNavigation.nextInRows(current, next, first, SEARCH_FOCUS_FORWARD)
        .decision(),
    )
    val bottom = Node("Last", Rect(0, 40, 100, 60))
    next.add(Node("Nested", Rect(0, 20, 100, 30)).also { it.isScrollable = true })
    assertEquals(
      SKIP_FOR_SCROLL,
      FocusProcessorForLogicalNavigation.nextInRows(bottom, next, bottom, SEARCH_FOCUS_BACKWARD)
        .decision(),
    )
  }

  @Test
  fun aPivotRowMustBeShownWholeAndTakeAtLeastNinetyPercentOfTheListWidth() {
    val rows = TwoRows()
    assertEquals(SEARCH, rows.decision())
    rows.pivot.unwrap().setBoundsInParent(Rect(0, 20, 100, 50))
    assertEquals(USE_FULL_ORDER, rows.decision())

    val narrow = TwoRows()
    narrow.pivot.unwrap().setBoundsInScreen(Rect(0, 20, 89, 40))
    narrow.pivot.unwrap().setBoundsInParent(Rect(0, 20, 89, 40))
    assertEquals(USE_FULL_ORDER, narrow.decision())
  }

  @Test
  fun traversalOrderOnTheListOrEitherRowUsesTheFullOrderForTheScroll() {
    val list = TwoRows()
    list.list.traversalBeforeNode = list.pivot
    assertEquals(SKIP_FOR_SCROLL, list.decision())

    val row = TwoRows()
    row.adjacent.traversalBeforeNode = row.pivot
    assertEquals(SKIP_FOR_SCROLL, row.decision())
  }

  @Test
  fun composeAndWebRowsUseTheFullOrderForTheScroll() {
    val compose = TwoRows()
    compose.adjacent.unwrap().className = "androidx.compose.ui.platform.ComposeView"
    assertEquals(SKIP_FOR_SCROLL, compose.decision())

    val web = TwoRows()
    web.pivot.unwrap().addAction(AccessibilityNodeInfo.ACTION_NEXT_HTML_ELEMENT)
    web.pivot.unwrap().addAction(AccessibilityNodeInfo.ACTION_PREVIOUS_HTML_ELEMENT)
    assertEquals(SKIP_FOR_SCROLL, web.decision())
  }

  @Test
  fun aReboundRowCanKeepItsNodeIdAndHaveADifferentTitleInItsChild() {
    val starting = TwoRows()
    starting.pivotTitle.unwrap().text = "Rebound title"
    assertEquals(SKIP_FOR_SCROLL, starting.decision())

    val adjacent = TwoRows()
    adjacent.adjacentTitle.unwrap().text = "Another item using the same view"
    assertEquals(SKIP_FOR_SCROLL, adjacent.decision())
  }

  @Test
  fun aPartlyRevealedPreviousRowWithHiddenActionsWaitsForAnotherScrollCheck() {
    val rows = TwoRows()
    val hidden = Node("More actions", Rect(0, 0, 100, 8)).also { it.isVisibleToUser = false }
    hidden.parentNode = rows.adjacent
    rows.adjacent.children.add(0, hidden)
    assertEquals(WAIT_FOR_ROW, rows.decision(below = false))
    rows.adjacent.children.remove(hidden)
    assertEquals(SEARCH, rows.decision(below = false))
  }

  private inner class TwoRows {
    private val viewport = Rect(0, 0, 100, 100)
    val list = Node(null, viewport)
    val pivotTitle = Node("Starting row", Rect(0, 20, 100, 40))
    val adjacentTitle = Node("Adjacent row", Rect(0, 0, 100, 20))
    val pivot = Node(null, Rect(0, 20, 100, 40)).add(pivotTitle)
    val adjacent = Node(null, Rect(0, 0, 100, 20)).add(adjacentTitle)
    private val initialTexts =
      mapOf<AccessibilityNodeInfoCompat, String>(pivot to "Starting row", adjacent to "Adjacent row")

    init {
      list.add(adjacent, pivot)
    }

    fun decision(below: Boolean = false) =
      FocusProcessorForLogicalNavigation.twoRowDecision(
        list, list.children.filterNotNull(), pivot, adjacent, viewport, initialTexts, below,
      )
  }

  private fun checkDirection(forward: Boolean, unreadChild: Boolean = true) {
    val first = Node("First", Rect(0, 0, 100, 100))
    val middle = Node("Middle", Rect(0, 100, 100, 200))
    val middleContainer = Node(null, Rect(0, 100, 100, 200))
    if (unreadChild) middleContainer.add(null)
    val last = Node("Last", Rect(0, 200, 100, 300))
    val list = Node(null, Rect(0, 0, 100, 300)).add(first, middleContainer, last)
    list.addAction(AccessibilityActionCompat.ACTION_SCROLL_TO_POSITION)
    val pivot = if (forward) first else last
    val direction = if (forward) SEARCH_FOCUS_FORWARD else SEARCH_FOCUS_BACKWARD
    val filter = Filter.node { it.isClickable }
    val incomplete = OrderedTraversalStrategy(list)
    assertEquals(unreadChild, incomplete.missesChildren())

    // Moving past the empty container would skip Middle and focus the other end of the list.
    assertNull(
      FocusProcessorForLogicalNavigation.searchFocusRecoveringMissingPivot(
        incomplete, list, pivot, direction, filter, false, list.children.filterNotNull()
      )
    )

    if (unreadChild) middleContainer.children[0] = middle else middleContainer.children.add(middle)
    middle.parentNode = middleContainer
    val complete = OrderedTraversalStrategy(list)
    assertFalse(complete.missesChildren())
    assertEquals(
      middle,
      FocusProcessorForLogicalNavigation.searchFocusRecoveringMissingPivot(
        complete, list, pivot, direction, filter, false, list.children.filterNotNull()
      ),
    )
  }

  @Test fun unreadNextIconWaitsForTheNextCompleteOrder() = checkDirection(true)

  @Test fun unreadPreviousIconWaitsForTheNextCompleteOrder() = checkDirection(false)

  @Test fun emptyNextItemWaitsForItsIcon() = checkDirection(true, unreadChild = false)

  @Test fun emptyPreviousItemWaitsForItsIcon() = checkDirection(false, unreadChild = false)

  @Test
  fun anEmptyFocusableIndexedItemIsFocusedImmediately() {
    val first = Node("First", Rect(0, 0, 100, 100))
    val control = Node(null, Rect(0, 100, 100, 200)).apply { isClickable = true }
    val list = Node(null, Rect(0, 0, 100, 200)).add(first, control)
    list.addAction(AccessibilityActionCompat.ACTION_SCROLL_TO_POSITION)
    assertEquals(
      control,
      FocusProcessorForLogicalNavigation.searchFocusRecoveringMissingPivot(
        OrderedTraversalStrategy(list), list, first, SEARCH_FOCUS_FORWARD,
        Filter.node { it.isClickable }, false, list.children.filterNotNull()
      ),
    )
  }

  @Test
  fun anEmptyNonIndexedDecorationIsSkippedAsBefore() {
    val first = Node("First", Rect(0, 0, 100, 100))
    val decoration = Node(null, Rect(0, 100, 100, 200))
    val last = Node("Last", Rect(0, 200, 100, 300))
    val list = Node(null, Rect(0, 0, 100, 300)).add(first, decoration, last)
    assertEquals(
      last,
      FocusProcessorForLogicalNavigation.searchFocusRecoveringMissingPivot(
        OrderedTraversalStrategy(list), list, first, SEARCH_FOCUS_FORWARD,
        Filter.node { it.isClickable }, false, list.children.filterNotNull()
      ),
    )
  }
}
