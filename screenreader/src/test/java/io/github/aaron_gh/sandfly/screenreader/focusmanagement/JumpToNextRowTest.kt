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
import android.view.View
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils
import io.github.aaron_gh.sandfly.utils.output.ScrollActionRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Checks when a swipe jumps straight to the next row of a list. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class JumpToNextRowTest {
  @Test
  fun aNextRowUnderTheNavigationBarEndsTheWaitOnceTheListSlows() {
    // Super Launcher's widget list (R1248): a strip at the bottom of the screen, its next row under
    // the navigation bar, scrolled 59 px per scroll action in steps of 52 and 7 px.
    val list = Rect(0, 2147, 1080, 2408)
    val bars = listOf(Rect(0, 2282, 1080, 2408))
    val pivotRow = Rect(34, 2147, 1046, 2297)
    val nextRow = node()
    nextRow.unwrap().isVisibleToUser = false
    nextRow.unwrap().setBoundsInScreen(Rect(34, 2319, 1046, 2408))
    assertTrue(
      FocusProcessorForLogicalNavigation.isPastItem(Rect(34, 2319, 1046, 2408), pivotRow, true)
    )
    assertTrue(SystemBarCover.isCovered(nextRow, list, bars))
    assertFalse(SystemBarCover.isCovered(nextRow, list, emptyList()))

    assertTrue(FocusProcessorForLogicalNavigation.slowedWithItemCovered(true, 2, 7, 52))
    // Still moving at speed, or only one event so far: wait as before.
    assertFalse(FocusProcessorForLogicalNavigation.slowedWithItemCovered(true, 2, 40, 52))
    assertFalse(FocusProcessorForLogicalNavigation.slowedWithItemCovered(true, 1, 52, 0))
    // Without a covered row the usual quiet time decides.
    assertFalse(FocusProcessorForLogicalNavigation.slowedWithItemCovered(false, 2, 7, 52))
  }

  @Test
  fun onlyAFreshVisibleMatchCanSupplyTheClippedRowBounds() {
    val list = node()
    val pivot = node(list)
    val next = node(list)
    val fresh = AccessibilityNodeInfoCompat.obtain(pivot)
    fresh.setBoundsInScreen(Rect(0, 0, 100, 50))
    fun match(vararg rows: AccessibilityNodeInfoCompat) =
      FocusProcessorForLogicalNavigation.visibleRowInFrame(list, rows.toList(), pivot)
    assertTrue(fresh === match(fresh, next))
    assertNull(match(fresh))
    assertNull(match(node(), next))
    fresh.isVisibleToUser = false
    assertNull(match(fresh, next))
    fresh.isVisibleToUser = true
    fresh.className = "android.view.ViewGroup"
    assertNull(match(fresh, next))
  }

  @Test
  fun parentReadsOnlyApplyToSmallPositionableViewsOutsideTheReader() {
    val list = node()
    fun eligible() = FocusProcessorForLogicalNavigation.canReadFromRow(list, "reader")
    list.unwrap().packageName = "other"
    node(list)
    assertFalse(eligible())
    list.unwrap().addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_TO_POSITION)
    assertTrue(eligible())
    list.unwrap().packageName = "reader"
    assertFalse(eligible())
    list.unwrap().packageName = "other"
    repeat(11) { node(list) }
    assertTrue(eligible())
    node(list)
    assertFalse(eligible())
    val horizontal = node()
    horizontal.unwrap().packageName = "other"
    node(horizontal)
    horizontal.unwrap().addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_TO_POSITION)
    horizontal.unwrap().addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_LEFT)
    assertFalse(FocusProcessorForLogicalNavigation.canReadFromRow(horizontal, "reader"))
  }

  @Test
  fun onlyTheRevealedRowCanBeStaleAfterMovingToItsControl() {
    val row = node()
    val other = node()
    fun canCheck(pivot: AccessibilityNodeInfoCompat?, serial: Int, elapsed: Long) =
      FocusProcessorForLogicalNavigation.canCheckRevealedRow(row, pivot, 12, serial, elapsed, false)
    assertTrue(canCheck(row, 14, 80))
    assertFalse(canCheck(row, 13, 80))
    assertFalse(canCheck(row, 15, 80))
    assertFalse(canCheck(other, 14, 80))
    assertFalse(canCheck(null, 14, 80))
    assertFalse(canCheck(row, 14, 5000))
  }

  @Test
  fun onlyAConfirmedSiblingAllowsOneMoreCheckOfTheSameStaleRow() {
    val row = node()
    fun check(pivot: AccessibilityNodeInfoCompat?, serial: Int, elapsed: Long, usedSibling: Boolean) =
      FocusProcessorForLogicalNavigation.canCheckRevealedRow(
        row, pivot, 558, serial, elapsed, usedSibling
      )
    assertTrue(check(row, 560, 535, false))
    assertFalse(check(row, 561, 584, false))
    assertTrue(check(row, 561, 584, true))
    assertFalse(check(row, 562, 585, true))
    assertFalse(check(node(), 561, 584, true))
    assertFalse(check(null, 561, 584, true))
    assertFalse(check(row, 561, 5000, true))
  }

  @Test
  fun acceptsOnlyASiblingInTheListThatRevealedTheRow() {
    val list = node()
    val row = node(list)
    val otherList = node()
    val reveal = ScrollActionRecord(1, null, list, ScrollActionRecord.ACTION_AUTO_SCROLL, 10,
      ScrollActionRecord.FOCUS)
    fun accepts(parent: AccessibilityNodeInfoCompat?) =
      FocusProcessorForLogicalNavigation.isSiblingInRevealedList(row, parent, reveal)
    assertFalse(accepts(row))
    assertTrue(accepts(list))
    assertFalse(accepts(null))
    assertFalse(accepts(otherList))
    assertFalse(FocusProcessorForLogicalNavigation.isSiblingInRevealedList(node(otherList), list, reveal))
    assertFalse(FocusProcessorForLogicalNavigation.isSiblingInRevealedList(row, list, null))
  }

  @Test
  fun readsTheItemsOfAScrollFrameUntilTheDeadline() {
    val list = node()
    val rows = List(3) { node(list) }
    val now = SystemClock.uptimeMillis()
    assertEquals(rows, FocusProcessorForLogicalNavigation.childrenOf(list, now + 300))
    // Past the deadline, no item is read: each could wait for the app's next frame.
    assertNull(FocusProcessorForLogicalNavigation.childrenOf(list, now))
    assertEquals(emptyList<AccessibilityNodeInfoCompat>(),
      FocusProcessorForLogicalNavigation.childrenOf(node(), now))
  }

  @Test
  fun neighboringRowSearchHasItsOwnBudget() {
    val start = 1_000L
    val rows = FocusProcessorForLogicalNavigation.itemReadDeadline(start, true)
    // Messenger's chat list reached the two-row check up to 119 ms into the frame (#453).
    assertTrue(rows > start + 119)
    // Well under the 288-350 ms stalls of #446.
    assertTrue(rows <= start + 150)
    // A frame without that search, and the whole-list read, keep the 50 ms limit (#446).
    assertEquals(start + 50, FocusProcessorForLogicalNavigation.itemReadDeadline(start, false))
    assertEquals(start + 50, FocusProcessorForLogicalNavigation.listReadDeadline(start))
  }

  @Test
  fun aPositionableViewNeedsACompleteFrameAndVerticalMotionInTheSwipeDirection() {
    val list = node()
    node(list)
    node(list)
    fun eligible(dy: Int, below: Boolean = true, read: Int = 2, elapsed: Long = 5) =
      FocusProcessorForLogicalNavigation.canRetryListRead(list, elapsed, read, dy, below)
    assertFalse(eligible(100))
    list.unwrap().addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_TO_POSITION)
    assertFalse(eligible(0))
    assertFalse(eligible(-100))
    assertFalse(eligible(100, below = false))
    assertFalse(eligible(100, read = 1))
    assertFalse(eligible(100, elapsed = 17))
    assertTrue(eligible(100, elapsed = 16))
    assertTrue(eligible(-100, below = false))
    list.unwrap().addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_RIGHT)
    assertFalse(eligible(100))
  }

  @Test
  fun aPositionableViewAlsoHasToStaySmall() {
    val list = node()
    list.unwrap().addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_TO_POSITION)
    fun eligible() =
      FocusProcessorForLogicalNavigation.canRetryListRead(list, 4, list.childCount, 100, true)
    node(list)
    assertFalse(eligible())
    repeat(11) { node(list) }
    assertTrue(eligible())
    node(list)
    assertFalse(eligible())
  }

  @Test
  fun aCheapFrameCanRetryASmallListButNotAGridOrAWebPage() {
    val list = node().apply { unwrap().className = "android.widget.ListView" }
    fun eligible(elapsed: Long) =
      FocusProcessorForLogicalNavigation.canRetryListRead(list, elapsed, 0, 0, false)
    node(list)
    assertFalse(eligible(1))
    node(list)
    assertTrue(eligible(16))
    assertFalse(eligible(17))
    list.unwrap().className = "android.widget.GridView"
    assertFalse(eligible(2))
    list.unwrap().className = "android.webkit.WebView"
    assertFalse(eligible(2))
    list.unwrap().className = "androidx.recyclerview.widget.RecyclerView"
    assertFalse(eligible(2))
    list.unwrap().className = "android.widget.ListView"
    repeat(10) { node(list) }
    assertTrue(eligible(5))
    node(list)
    assertFalse(eligible(5))
  }

  @Test
  fun letsTheParentExposeTheBottomOfAClippedList() {
    val list = node()
    list.unwrap().className = "androidx.recyclerview.widget.RecyclerView"
    list.unwrap().collectionInfo = AccessibilityNodeInfo.CollectionInfo(24, 1, false)
    list.unwrap().setBoundsInParent(Rect(0, 0, 100, 200))
    assertTrue(
      FocusProcessorForLogicalNavigation.hasClippedListViewport(list, Rect(0, 40, 100, 200))
    )
    // Once the header has collapsed, jumps are available again.
    assertFalse(
      FocusProcessorForLogicalNavigation.hasClippedListViewport(list, Rect(0, 0, 100, 200))
    )
    // A list entirely below a fixed toolbar can still show all of its own viewport.
    assertFalse(
      FocusProcessorForLogicalNavigation.hasClippedListViewport(list, Rect(0, 40, 100, 240))
    )
  }

  @Test
  fun leavesOtherListsAndGridsAlone() {
    val list = node()
    val shown = Rect(0, 20, 100, 100)
    list.unwrap().setBoundsInParent(Rect(0, 0, 100, 100))
    list.unwrap().collectionInfo = AccessibilityNodeInfo.CollectionInfo(40, 1, false)
    assertFalse(FocusProcessorForLogicalNavigation.hasClippedListViewport(list, shown))
    list.unwrap().className = "androidx.recyclerview.widget.RecyclerView"
    list.unwrap().collectionInfo = AccessibilityNodeInfo.CollectionInfo(40, 2, false)
    assertFalse(FocusProcessorForLogicalNavigation.hasClippedListViewport(list, shown))
    list.unwrap().collectionInfo = null
    assertFalse(FocusProcessorForLogicalNavigation.hasClippedListViewport(list, shown))
  }

  @Test
  fun recheckKeepsBothRowIdentitiesEvenWhenTheListMoved() {
    val list = node().apply { unwrap().className = "androidx.recyclerview.widget.RecyclerView" }
    val start = node(list)
    val next = node(list)
    val other = node(list)
    val rows = listOf(start, next, other)
    assertTrue(FocusProcessorForLogicalNavigation.canRecheckRows(list, rows, start, next, true))
    assertTrue(FocusProcessorForLogicalNavigation.canRecheckRows(list, rows, next, start, false))
    assertFalse(FocusProcessorForLogicalNavigation.canRecheckRows(list, rows, start, other, true))
    assertFalse(FocusProcessorForLogicalNavigation.canRecheckRows(list, rows, next, other, false))
    start.unwrap().setBoundsInScreen(Rect(0, 0, 100, 40))
    next.unwrap().setBoundsInScreen(Rect(0, 40, 100, 80))
    val partial = listOf(start, next)
    assertTrue(FocusProcessorForLogicalNavigation.canRecheckRows(list, partial, start, next, true))
    assertFalse(FocusProcessorForLogicalNavigation.hasAdjacentRows(list, partial, start, next, true))
    assertTrue(FocusProcessorForLogicalNavigation.hasAdjacentRows(list, rows, start, next, true))
    node(list)
    assertFalse(FocusProcessorForLogicalNavigation.canRecheckRows(list, partial, start, next, true))
  }

  @Test
  fun aChangedLabelOrNumberedRowCannotBeRechecked() {
    val list = node().apply { unwrap().className = "androidx.recyclerview.widget.RecyclerView" }
    val start = node(list)
    val next = node(list)
    val renamed = AccessibilityNodeInfoCompat.obtain(start)
    renamed.text = "Changed"
    assertFalse(
      FocusProcessorForLogicalNavigation.canRecheckRows(list, listOf(start, next), renamed, next, true)
    )
    next.unwrap().collectionItemInfo =
      AccessibilityNodeInfo.CollectionItemInfo.obtain(2, 1, 0, 1, false)
    assertFalse(
      FocusProcessorForLogicalNavigation.canRecheckRows(list, listOf(start, next), start, next, true)
    )
  }


  @Test
  fun readsLabelsInBreadthFirstOrderAndPrefersDescriptions() {
    val root = node()
    val branch = node(root)
    node(branch).text = "Grandchild"
    val sibling = node(root).apply {
      text = "Sibling"
      contentDescription = "Description"
    }
    assertEquals("Description", FocusProcessorForLogicalNavigation.firstText(root))
    sibling.contentDescription = null
    assertEquals("Sibling", FocusProcessorForLogicalNavigation.firstText(root))
    sibling.contentDescription = ""
    assertEquals("Grandchild", FocusProcessorForLogicalNavigation.firstText(root))
    root.text = "Parent"
    assertEquals("Parent", FocusProcessorForLogicalNavigation.firstText(root))
  }

  @Test
  fun theRootCountsTowardsTheTwelveLabels() {
    val root = node()
    val siblings = List(12) { node(root) }
    siblings[11].text = "Thirteenth"
    assertEquals("", FocusProcessorForLogicalNavigation.firstText(root))
    siblings[10].text = "Twelfth"
    assertEquals("Twelfth", FocusProcessorForLogicalNavigation.firstText(root))
  }

  @Test
  fun onlyTwoMissingRowsSuggestAnIncompleteBatch() {
    val rows = List(5) { node() }
    assertFalse(FocusProcessorForLogicalNavigation.missingSiblings(emptyList()) { false })
    assertFalse(FocusProcessorForLogicalNavigation.missingSiblings(rows) { true })
    assertFalse(FocusProcessorForLogicalNavigation.missingSiblings(rows) { it != rows[0] })
    var reads = 0
    assertTrue(FocusProcessorForLogicalNavigation.missingSiblings(rows) {
      reads++
      it == rows[1]
    })
    assertEquals(3, reads)
  }

  @Test
  fun reusesBoundsOnlyForTheSameVisibleDirectRowInACompleteColumn() {
    val list = numberedList()
    val pivot = numberedRow(list, 8, 0).apply { text = "Row" }
    val next = numberedRow(list, 9, 40)
    val fresh = AccessibilityNodeInfoCompat.obtain(pivot)
    val rows = listOf(fresh, next)
    fun same() = FocusProcessorForLogicalNavigation.rowFromBatch(list, rows, pivot, true)
    assertTrue(same() === fresh)
    assertNull(FocusProcessorForLogicalNavigation.rowFromBatch(list, rows, pivot, false))
    assertNull(FocusProcessorForLogicalNavigation.rowFromBatch(list, listOf(fresh), pivot, true))
    fresh.isVisibleToUser = false
    assertNull(same())
    fresh.isVisibleToUser = true
    fresh.isHeading = true
    assertNull(same())
    fresh.isHeading = false
    fresh.text = "Replacement"
    assertNull(same())
    fresh.text = "Row"
    list.unwrap().collectionInfo = AccessibilityNodeInfo.CollectionInfo(20, 2, false)
    assertNull(same())
    list.unwrap().collectionInfo = AccessibilityNodeInfo.CollectionInfo(20, 1, false)
    assertTrue(same() === fresh)
    fresh.unwrap().collectionItemInfo =
      AccessibilityNodeInfo.CollectionItemInfo.obtain(10, 1, 0, 1, false)
    assertNull(same())
  }

  private fun numberedRow(
    list: AccessibilityNodeInfoCompat,
    index: Int,
    y: Int,
  ) = node(list).apply {
    unwrap().setBoundsInScreen(Rect(0, y, 100, y + 40))
    unwrap().collectionItemInfo =
      AccessibilityNodeInfo.CollectionItemInfo.obtain(index, 1, 0, 1, false)
  }

  private fun numberedList() = node().apply {
    unwrap().className = "androidx.recyclerview.widget.RecyclerView"
    unwrap().collectionInfo = AccessibilityNodeInfo.CollectionInfo(40, 1, false)
  }

  @Test
  fun readsIntoAndOutOfAnInsetHeadingInEitherDirection() {
    val list = numberedList()
    val first = numberedRow(list, 8, 0)
    val title = node(list).apply {
      unwrap().className = "android.widget.TextView"
      unwrap().setBoundsInScreen(Rect(12, 40, 88, 60))
      unwrap().setBoundsInParent(Rect(0, 0, 76, 20))
      isHeading = true
      text = "Accounts"
    }
    val last = numberedRow(list, 10, 60)
    val rows = listOf(first, title, last)
    fun pair(from: Int, to: Int) =
      FocusProcessorForLogicalNavigation.sectionPair(list, rows, from, to)
    assertTrue(pair(0, 1))
    assertTrue(pair(1, 0))
    assertTrue(pair(1, 2))
    assertTrue(pair(2, 1))
    assertFalse(pair(0, 2))
    val texts = mapOf(title to "Accounts")
    fun decision() = FocusProcessorForLogicalNavigation.twoRowDecision(
      list, rows, title, last, Rect(0, 0, 100, 100), texts, true
    )
    assertEquals(FocusProcessorForLogicalNavigation.TwoRowDecision.SEARCH, decision())
    title.text = "Changed"
    assertEquals(FocusProcessorForLogicalNavigation.TwoRowDecision.SKIP_FOR_SCROLL, decision())
    title.text = "Accounts"
    title.isClickable = true
    assertFalse(pair(0, 1))
    assertEquals(FocusProcessorForLogicalNavigation.TwoRowDecision.USE_FULL_ORDER, decision())
    title.isClickable = false
    title.isHeading = false
    assertFalse(pair(2, 1))
    title.isHeading = true
    title.unwrap().setBoundsInScreen(Rect(12, 39, 88, 60))
    assertFalse(pair(1, 0))
    title.unwrap().setBoundsInScreen(Rect(12, 40, 88, 60))
    node(list)
    assertFalse(pair(1, 2))
  }

  @Test
  fun completeUnindexedRowsMustBeInOrderAndCannotOverlap() {
    val list = node()
    val a = node(list).apply { setBoundsInScreen(Rect(0, 0, 100, 42)) }
    val b = node(list).apply { setBoundsInScreen(Rect(0, 46, 100, 85)) }
    val c = node(list).apply { setBoundsInScreen(Rect(0, 88, 100, 100)) }
    node(a)
    node(b)
    val rows = listOf(a, b, c)
    fun pair(below: Boolean = true) = FocusProcessorForLogicalNavigation.unindexedPair(
      list, rows, if (below) a else b, if (below) b else a, below)
    assertTrue(pair())
    assertTrue(pair(false))
    assertFalse(FocusProcessorForLogicalNavigation.unindexedPair(list, listOf(a, b), a, b, true))
    assertFalse(FocusProcessorForLogicalNavigation.unindexedPair(list, rows, a, c, true))
    c.setBoundsInScreen(Rect(0, 71, 100, 100))
    assertFalse(pair())
    c.setBoundsInScreen(Rect(0, 88, 100, 100))
    b.setBoundsInScreen(Rect(1, 46, 100, 85))
    assertFalse(pair())
    b.setBoundsInScreen(Rect(0, 64, 100, 85))
    assertFalse(pair())
  }

  @Test
  fun aGapDoesNotProveThatTwoRowsAreNeighbors() {
    val list = numberedList()
    val first = numberedRow(list, 8, 0)
    val title = node(list).apply {
      unwrap().className = "android.widget.TextView"
      unwrap().setBoundsInScreen(Rect(12, 40, 88, 60))
      isHeading = true
      text = "Header"
    }
    val last = numberedRow(list, 11, 60)
    val rows = listOf(first, title, last)
    assertFalse(FocusProcessorForLogicalNavigation.sectionPair(list, rows, 0, 1))
    last.unwrap().collectionItemInfo =
      AccessibilityNodeInfo.CollectionItemInfo.obtain(10, 1, 0, 1, false)
    list.unwrap().collectionInfo = AccessibilityNodeInfo.CollectionInfo(20, 2, false)
    assertFalse(FocusProcessorForLogicalNavigation.sectionPair(list, rows, 1, 2))
    list.unwrap().collectionInfo = AccessibilityNodeInfo.CollectionInfo(20, 1, false)
    assertTrue(FocusProcessorForLogicalNavigation.sectionPair(list, rows, 1, 2))
    node(title)
    assertFalse(FocusProcessorForLogicalNavigation.sectionPair(list, rows, 1, 2))
  }

  @Test
  fun aDepartingRowOutsideThePairCanBeAbsentOnEitherSide() {
    val list = numberedList()
    val a = numberedRow(list, 8, 0)
    val b = numberedRow(list, 9, 40)
    val c = numberedRow(list, 10, 80)
    assertTrue(FocusProcessorForLogicalNavigation.hasAdjacentRows(list, listOf(a, b), b, a, false))
    assertTrue(FocusProcessorForLogicalNavigation.hasAdjacentRows(list, listOf(b, c), b, c, true))
  }

  @Test
  fun neverInferAdjacencyWhenTheMissingChildIsInBetween() {
    val list = numberedList()
    val a = numberedRow(list, 8, 0)
    node(list)
    val b = numberedRow(list, 9, 40)
    assertFalse(FocusProcessorForLogicalNavigation.hasAdjacentRows(list, listOf(a, b), a, b, true))
    assertFalse(FocusProcessorForLogicalNavigation.hasAdjacentRows(list, listOf(a, b), b, a, false))
  }

  @Test
  fun touchingRowsMayStillHaveANumberingGapOrBeInReverseOrder() {
    for (index in listOf(7, 8, 10)) {
      val list = numberedList()
      val a = numberedRow(list, 8, 0)
      val b = numberedRow(list, index, 40)
      assertFalse(FocusProcessorForLogicalNavigation.hasAdjacentRows(list, listOf(a, b), a, b, true))
    }
  }

  @Test
  fun doNotUseARecycledOrPartiallyNumberedPair() {
    val list = numberedList()
    val a = numberedRow(list, 8, 0)
    val b = numberedRow(list, 9, 40)
    val rows = listOf(a, b)
    assertFalse(FocusProcessorForLogicalNavigation.hasAdjacentRows(list, rows, a, node(), true))
    b.unwrap().collectionItemInfo = null
    assertFalse(FocusProcessorForLogicalNavigation.hasAdjacentRows(list, rows, a, b, true))
  }


  @Test
  fun acceptsTouchingRowsOfTheSameBatchInEitherDirection() {
    val list = node()
    list.unwrap().className = "androidx.recyclerview.widget.RecyclerView"
    val a = node(list)
    val b = node(list)
    a.unwrap().setBoundsInScreen(Rect(0, 0, 100, 40))
    b.unwrap().setBoundsInScreen(Rect(0, 40, 100, 90))
    val rows = listOf(a, b)
    assertTrue(FocusProcessorForLogicalNavigation.hasAdjacentRows(list, rows, a, b, true))
    assertTrue(FocusProcessorForLogicalNavigation.hasAdjacentRows(list, rows, b, a, false))
    assertFalse(FocusProcessorForLogicalNavigation.hasAdjacentRows(list, rows, b, a, true))
    node(list)
    // A missing child can be a previously hidden control.
    assertFalse(FocusProcessorForLogicalNavigation.hasAdjacentRows(list, rows, a, b, true))
  }

  @Test
  fun legacyRowsMustPassTheSameAdjacencyChecks() {
    val list = node().apply {
      className = "android.support.v7.widget.RecyclerView"
      unwrap().collectionInfo = AccessibilityNodeInfo.CollectionInfo(20, 1, false)
    }
    val a = node(list).apply { setBoundsInScreen(Rect(0, 0, 100, 40)) }
    val b = node(list).apply { setBoundsInScreen(Rect(0, 40, 100, 90)) }
    val rows = listOf(a, b)
    assertTrue(FocusProcessorForLogicalNavigation.hasAdjacentRows(list, rows, a, b, true))
    assertTrue(FocusProcessorForLogicalNavigation.hasAdjacentRows(list, rows, b, a, false))
    assertFalse(FocusProcessorForLogicalNavigation.hasAdjacentRows(list, rows, b, a, true))
    b.setBoundsInScreen(Rect(0, 41, 100, 90))
    assertFalse(FocusProcessorForLogicalNavigation.hasAdjacentRows(list, rows, a, b, true))
    b.setBoundsInScreen(Rect(0, 40, 100, 90))
    list.unwrap().collectionInfo = AccessibilityNodeInfo.CollectionInfo(20, 2, false)
    assertFalse(FocusProcessorForLogicalNavigation.hasAdjacentRows(list, rows, a, b, true))
    list.unwrap().collectionInfo = null
    assertFalse(FocusProcessorForLogicalNavigation.hasAdjacentRows(list, rows, a, b, true))
    list.unwrap().collectionInfo = AccessibilityNodeInfo.CollectionInfo(20, 1, false)
    list.unwrap().addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_LEFT)
    assertFalse(FocusProcessorForLogicalNavigation.hasAdjacentRows(list, rows, a, b, true))
    list.unwrap().removeAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_LEFT)
    node(list)
    assertFalse(FocusProcessorForLogicalNavigation.hasAdjacentRows(list, rows, a, b, true))
  }

  @Test
  fun readsAcrossOnlyADecorativeDividerBetweenConsecutiveRows() {
    val list = numberedList().apply {
      className = "android.support.v7.widget.RecyclerView"
    }
    val first = numberedRow(list, 8, 0).apply {
      setBoundsInParent(Rect(0, 0, 100, 40))
    }
    val divider = numberedRow(list, 9, 40).apply {
      setBoundsInScreen(Rect(0, 40, 100, 44))
      setBoundsInParent(Rect(0, 0, 100, 4))
    }
    val next = numberedRow(list, 10, 44).apply {
      setBoundsInParent(Rect(0, 0, 100, 40))
    }
    val viewport = Rect(0, 0, 100, 84)
    val rows = listOf(first, divider, next)
    fun across(from: Int = 0, below: Boolean = true) =
      FocusProcessorForLogicalNavigation.neighborBeyondDivider(list, rows, from, below, viewport)

    assertEquals(next, across())
    assertEquals(first, across(2, false))

    divider.isFocusable = true
    assertNull(across())
    divider.isFocusable = false
    divider.isScreenReaderFocusable = true
    assertNull(across(2, false))
    divider.isScreenReaderFocusable = false
    divider.contentDescription = "Separator with a label"
    assertNull(across())
    divider.contentDescription = null

    next.setBoundsInScreen(Rect(0, 44, 100, 75))
    assertNull(across())
    next.setBoundsInScreen(Rect(0, 44, 100, 84))
    next.unwrap().collectionItemInfo =
      AccessibilityNodeInfo.CollectionItemInfo.obtain(11, 1, 0, 1, false)
    assertNull(across())
    next.unwrap().collectionItemInfo =
      AccessibilityNodeInfo.CollectionItemInfo.obtain(10, 1, 0, 1, false)

    list.className = "androidx.recyclerview.widget.RecyclerView"
    assertNull(across())
    list.className = "android.support.v7.widget.RecyclerView"
    node(list)
    assertNull(across())
  }

  @Test
  fun aRowMayLoseVisibilityOnlyBehindTheSwipeAndOnlyIfItWasFullyShown() {
    val viewport = Rect(0, 0, 100, 100)
    val size = Rect(0, 0, 100, 40)
    val before = Rect(0, 30, 100, 70)
    val clippedTop = Rect(0, 0, 100, 27)
    val clippedBottom = Rect(0, 73, 100, 100)
    fun usable(shown: Rect, original: Rect?, forward: Boolean) =
      FocusProcessorForLogicalNavigation.wholeRowMovedPastViewportEdge(
        size, shown, original, viewport, forward
      )
    assertTrue(usable(clippedTop, before, true))
    assertTrue(usable(clippedBottom, before, false))
    assertFalse(usable(clippedTop, before, false))
    assertFalse(usable(clippedBottom, before, true))
    assertFalse(usable(clippedBottom, Rect(0, 0, 100, 39), false))
    assertFalse(usable(clippedTop, null, true))
  }

  @Test
  @Config(sdk = [32])
  fun legacyRowsStayOnTheUsualPathWithoutBatchPrefetch() {
    val list = node().apply {
      className = "android.support.v7.widget.RecyclerView"
      unwrap().collectionInfo = AccessibilityNodeInfo.CollectionInfo(20, 1, false)
    }
    val a = node(list).apply { setBoundsInScreen(Rect(0, 0, 100, 40)) }
    val b = node(list).apply {
      setBoundsInScreen(Rect(0, 40, 100, 43))
      setBoundsInParent(Rect(0, 0, 100, 3))
    }
    assertFalse(FocusProcessorForLogicalNavigation.hasAdjacentRows(list, listOf(a, b), a, b, true))
    assertFalse(FocusProcessorForLogicalNavigation.legacyDividerNeedsSettledOrder(
      list, b, Rect(0, 0, 100, 100), false))
  }

  @Test
  fun onlyTheBackwardEmptyLegacyDividerNeedsTheOrdinarySettledOrder() {
    val list = node().apply {
      className = "android.support.v7.widget.RecyclerView"
      unwrap().collectionInfo = AccessibilityNodeInfo.CollectionInfo(20, 1, false)
    }
    val viewport = Rect(0, 0, 100, 100)
    val divider = node(list).apply {
      setBoundsInScreen(Rect(0, 40, 100, 43))
      setBoundsInParent(Rect(0, 0, 100, 3))
    }
    fun waits(below: Boolean = false) =
      FocusProcessorForLogicalNavigation.legacyDividerNeedsSettledOrder(list, divider, viewport, below)
    assertTrue(waits())
    assertFalse(waits(true))
    divider.text = "Action"
    assertFalse(waits())
    divider.text = null
    divider.setBoundsInParent(Rect(0, 0, 100, 40))
    assertFalse(waits())
    divider.setBoundsInParent(Rect(0, 0, 100, 3))
    divider.isVisibleToUser = false
    assertFalse(waits())
    divider.isVisibleToUser = true
    list.className = "androidx.recyclerview.widget.RecyclerView"
    assertFalse(waits())
    list.className = "android.support.v7.widget.RecyclerView"
    list.unwrap().collectionInfo = AccessibilityNodeInfo.CollectionInfo(20, 2, false)
    assertFalse(waits())
  }

  @Test
  fun rejectsAnInvisibleRowAGridAndInconsistentBounds() {
    val list = node()
    list.unwrap().className = "androidx.recyclerview.widget.RecyclerView"
    val a = node(list)
    val b = node(list)
    a.unwrap().setBoundsInScreen(Rect(0, 0, 100, 40))
    fun eligible() =
      FocusProcessorForLogicalNavigation.hasAdjacentRows(list, listOf(a, b), a, b, true)
    b.unwrap().setBoundsInScreen(Rect(0, 41, 100, 90))
    assertFalse(eligible())
    b.unwrap().setBoundsInScreen(Rect(0, 25, 100, 90))
    assertFalse(eligible())
    b.unwrap().setBoundsInScreen(Rect(0, 40, 50, 90))
    assertFalse(eligible())
    b.unwrap().setBoundsInScreen(Rect(0, 40, 100, 90))
    b.unwrap().isVisibleToUser = false
    assertFalse(eligible())
    b.unwrap().isVisibleToUser = true
    list.unwrap().collectionInfo = AccessibilityNodeInfo.CollectionInfo(20, 2, false)
    assertFalse(eligible())
    list.unwrap().collectionInfo = null
    list.unwrap().className = "android.widget.ScrollView"
    assertFalse(eligible())
  }

  @Test
  fun recognizesOnlyTheMissingPartOfTheFocusedRow() {
    val list = Rect(46, 434, 1175, 2400)
    val full = Rect(0, 0, 1129, 239)
    val end = Rect(46, 2346, 1175, 2400)
    val start = Rect(46, 434, 1175, 488)
    assertEquals(185, FocusProcessorForLogicalNavigation.clippedFocusedRowDelta(list, end, full))
    assertEquals(-185, FocusProcessorForLogicalNavigation.clippedFocusedRowDelta(list, start, full))
    assertEquals(
      0,
      FocusProcessorForLogicalNavigation.clippedFocusedRowDelta(
        list,
        Rect(46, 2161, 1175, 2400),
        full,
      ),
    )
    assertEquals(
      0,
      FocusProcessorForLogicalNavigation.clippedFocusedRowDelta(
        list,
        Rect(46, 2346, 800, 2400),
        full,
      ),
    )
    assertEquals(
      0,
      FocusProcessorForLogicalNavigation.clippedFocusedRowDelta(
        list,
        end,
        Rect(0, 0, 1129, 1966),
      ),
    )
  }

  @Test
  fun anchorsThePreviousViewportUsingMeasuredRows() {
    val known = (9..17).associateWith { 239 }
    assertEquals(10, PreviousListRows.previousViewportAnchor(17, 1966, known))
    assertEquals(9, PreviousListRows.previousViewportAnchor(9, 1966, known))
  }

  @Test
  fun aPositionableListKeepsItsSingleTallRowAsAnItem() {
    val list = node()
    list.unwrap().addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_TO_POSITION)
    val tall = node(list)
    tall.setBoundsInParent(Rect(0, 0, 100, 140))
    val inner = node(tall)
    val pivot = node(inner)
    val event = AccessibilityEvent.obtain(AccessibilityEvent.TYPE_VIEW_SCROLLED).apply {
      eventTime = SystemClock.uptimeMillis()
      fromIndex = 5
      toIndex = 5
      itemCount = 25
      scrollDeltaY = -8
      scrollDeltaX = 0
    }
    assertEquals(inner, FocusProcessorForLogicalNavigation.itemParentOf(list, pivot))
    try {
      AccessibilityNodeInfoUtils.noteSingleRowScroll(list.unwrap(), event)
      assertEquals(list, FocusProcessorForLogicalNavigation.itemParentOf(list, pivot))
    } finally {
      AccessibilityNodeInfoUtils.noteSingleRowScroll(null, event)
    }
    assertEquals(inner, FocusProcessorForLogicalNavigation.itemParentOf(list, pivot))
  }

  @Test
  fun indexedTallRowRequiresACompleteFrameAndTheCurrentReportedIndex() {
    val list = node().apply {
      className = "androidx.recyclerview.widget.RecyclerView"
      setCollectionInfo(AccessibilityNodeInfoCompat.CollectionInfoCompat.obtain(10, 1, false))
    }
    val row = node(list).apply {
      setCollectionItemInfo(
        AccessibilityNodeInfoCompat.CollectionItemInfoCompat.obtain(2, 1, 0, 1, false)
      )
      contentDescription = "long item"
      setBoundsInParent(Rect(0, 0, 100, 240))
      setBoundsInScreen(Rect(0, 0, 100, 100))
    }
    fun eligible(index: Int = 2, count: Int = 10) =
      FocusProcessorForLogicalNavigation.singleIndexedTallRow(list, row, index, count)
    assertTrue(eligible())
    assertFalse(eligible(3))
    assertFalse(eligible(count = 9))
    row.setBoundsInScreen(Rect(0, 0, 100, 85))
    assertFalse(eligible())
    row.setBoundsInScreen(Rect(10, 0, 100, 100))
    assertFalse(eligible())
    row.setBoundsInScreen(Rect(0, 0, 100, 100))
    row.setBoundsInParent(Rect(0, 0, 100, 100))
    assertFalse(eligible())
    row.setBoundsInParent(Rect(0, 0, 100, 240))
    row.contentDescription = null
    assertFalse(eligible())
    row.contentDescription = "long item"
    node(list)
    assertFalse(eligible())
  }

  @Test
  fun indexedTallRowMustSlowWithinTheSameRowAndAction() {
    val motion = FocusProcessorForLogicalNavigation.IndexedTallRowMotion(2, 10, true)
    val list = node()
    fun record(id: Int) = ScrollActionRecord(id, null, list,
      ScrollActionRecord.ACTION_AUTO_SCROLL, SystemClock.uptimeMillis(), ScrollActionRecord.FOCUS)
    val first = record(7)
    val next = record(8)
    fun event(delta: Int, scroll: ScrollActionRecord = first,
      from: Int = 2, to: Int = 2, count: Int = 10) {
      motion.note(scroll, 0, delta, from, to, count)
    }
    event(500)
    assertFalse(motion.slowed())
    event(100)
    assertTrue(motion.slowed())
    event(10, to = 3)
    assertFalse(motion.slowed())
    event(500)
    assertFalse(motion.slowed())
    event(40, count = 11)
    assertFalse(motion.slowed())
    event(400)
    event(-30)
    assertFalse(motion.slowed())
    event(500)
    event(50, scroll = next)
    assertFalse(motion.slowed())
    event(10, scroll = next)
    assertTrue(motion.slowed())
    // A continuation can reuse an instance ID. It is still a new action.
    val retry = record(8)
    event(2, scroll = retry)
    assertFalse(motion.slowed())

    val backward = FocusProcessorForLogicalNavigation.IndexedTallRowMotion(5, 10, false)
    val back = record(9)
    backward.note(back, 0, -500, 5, 5, 10)
    backward.note(back, 0, -80, 5, 5, 10)
    assertTrue(backward.slowed())
    backward.note(back, 1, -8, 5, 5, 10)
    assertFalse(backward.slowed())
  }

  @Test
  fun failedEarlyReadCanFinishOnlyAfterItsOwnPixelMotionNearlyStops() {
    val list = node()
    val motion = FocusProcessorForLogicalNavigation.FailedReadMotion(20, true, 0, false)
    fun record(id: Int) = ScrollActionRecord(id, null, list,
      ScrollActionRecord.ACTION_AUTO_SCROLL, SystemClock.uptimeMillis(), ScrollActionRecord.FOCUS)
    val first = record(7)
    val next = record(7)
    fun event(delta: Int, scroll: ScrollActionRecord = first, dx: Int = 0,
      from: Int = 5, to: Int = 10, count: Int = 20) {
      motion.note(scroll, dx, delta, from, to, count)
    }
    event(1)
    event(1)
    assertFalse(motion.nearlyStopped()) // Index changes reported as one pixel are insufficient.
    event(400)
    event(115)
    event(18)
    assertFalse(motion.nearlyStopped())
    event(1)
    assertTrue(motion.nearlyStopped())
    event(2)
    assertTrue(motion.nearlyStopped())
    event(20)
    assertFalse(motion.nearlyStopped())
    event(400)
    event(2, scroll = next)
    assertFalse(motion.nearlyStopped())
    event(400)
    event(1, count = 21)
    assertFalse(motion.nearlyStopped())
    event(400)
    event(1, from = 10, to = 4)
    assertFalse(motion.nearlyStopped())
    event(400)
    event(-1)
    assertFalse(motion.nearlyStopped())
    event(400)
    event(1, dx = 2)
    assertFalse(motion.nearlyStopped())
    event(400)
    event(io.github.aaron_gh.sandfly.utils.AccessibilityEventUtils.DELTA_UNDEFINED)
    assertFalse(motion.nearlyStopped())
    event(400)
    event(0)
    assertFalse(motion.nearlyStopped())
  }

  @Test
  fun aBackwardFailedReadNeedsBackwardMotionFromFocusScrolling() {
    val list = node()
    val motion = FocusProcessorForLogicalNavigation.FailedReadMotion(20, false, 0, false)
    val focus = ScrollActionRecord(8, null, list, ScrollActionRecord.ACTION_AUTO_SCROLL,
      SystemClock.uptimeMillis(), ScrollActionRecord.FOCUS)
    val other = ScrollActionRecord(9, null, list, ScrollActionRecord.ACTION_AUTO_SCROLL,
      SystemClock.uptimeMillis(), ScrollActionRecord.SCROLL_AHEAD)
    motion.note(focus, 0, -400, 6, 9, 20)
    motion.note(focus, 0, -20, 5, 9, 20)
    motion.note(focus, 0, -2, 5, 8, 20)
    assertTrue(motion.nearlyStopped())
    motion.note(other, 0, -400, 5, 8, 20)
    motion.note(other, 0, -2, 5, 8, 20)
    assertFalse(motion.nearlyStopped())
  }

  @Test
  fun learnedPageCanConfirmTheEndOnlyWhenAllMotionWasObservedAndItSlowed() {
    val list = node()
    fun record(id: Int) = ScrollActionRecord(id, null, list,
      ScrollActionRecord.ACTION_AUTO_SCROLL, SystemClock.uptimeMillis(), ScrollActionRecord.FOCUS)
    val first = record(7)
    val known = FocusProcessorForLogicalNavigation.FailedReadMotion(20, true, 1661, true)
    fun event(motion: FocusProcessorForLogicalNavigation.FailedReadMotion, dy: Int,
      scroll: ScrollActionRecord = first) {
      motion.note(scroll, 0, dy, 5, 10, 20)
    }
    for (delta in listOf(1122, 404, 116)) {
      event(known, delta)
      assertFalse(known.closeToKnownPage())
    }
    event(known, 18)
    assertTrue(known.closeToKnownPage()) // One pixel of the learned, full page remains.
    assertFalse(known.nearlyStopped())
    assertFalse(known.measuredFullPage())
    event(known, 1)
    assertTrue(known.measuredFullPage())
    event(known, 12)
    assertFalse(known.closeToKnownPage())
    assertFalse(known.measuredFullPage())

    val unknown = FocusProcessorForLogicalNavigation.FailedReadMotion(20, true, 1661, false)
    listOf(1122, 404, 116, 18).forEach { event(unknown, it) }
    assertFalse(unknown.closeToKnownPage())
    event(unknown, 1)
    assertTrue(unknown.nearlyStopped())
    assertTrue(unknown.measuredFullPage()) // The ordinary page learner may keep the full size.

    val changed = FocusProcessorForLogicalNavigation.FailedReadMotion(20, true, 1661, true)
    event(changed, 200)
    val retry = record(7)
    listOf(1122, 404, 116, 18, 1).forEach { event(changed, it, retry) }
    assertTrue(changed.nearlyStopped())
    assertFalse(changed.measuredFullPage())
    assertFalse(changed.closeToKnownPage())

    val backward = FocusProcessorForLogicalNavigation.FailedReadMotion(20, false, 1661, true)
    listOf(-1181, -366, -99, -15).forEach { event(backward, it) }
    assertTrue(backward.closeToKnownPage()) // Android coalesced the last tiny event.
    assertFalse(backward.nearlyStopped())
  }

  @Test
  fun keepsUnknownAndOversizedRowsOutOfThePreviousViewport() {
    assertEquals(-1, PreviousListRows.previousViewportAnchor(17, 1966, mapOf(16 to 239)))
    assertEquals(-1, PreviousListRows.previousViewportAnchor(17, 1966, mapOf(17 to 1966)))
    assertEquals(16, PreviousListRows.previousViewportAnchor(17, 1966, mapOf(16 to 239, 17 to 239)))
    assertEquals(17, PreviousListRows.previousViewportAnchor(17, 1966, mapOf(16 to 2000, 17 to 239)))
  }


  @Test
  fun usesRowAfterSpan() {
    assertEquals(3, FocusProcessorForLogicalNavigation.rowAfter(2, 1, 10))
    assertEquals(5, FocusProcessorForLogicalNavigation.rowAfter(2, 3, 10))
    assertEquals(3, FocusProcessorForLogicalNavigation.rowAfter(2, 0, 10))
  }

  @Test
  fun noRowPastTheEnd() {
    assertEquals(-1, FocusProcessorForLogicalNavigation.rowAfter(9, 1, 10))
    assertEquals(-1, FocusProcessorForLogicalNavigation.rowAfter(8, 3, 10))
  }

  @Test
  fun noRowForIndexOutOfBounds() {
    assertEquals(-1, FocusProcessorForLogicalNavigation.rowAfter(-1, 1, 10))
    assertEquals(-1, FocusProcessorForLogicalNavigation.rowAfter(12, 1, 10))
  }

  @Test
  fun itemMustReachListBottom() {
    val list = Rect(0, 200, 1000, 2000)
    assertTrue(FocusProcessorForLogicalNavigation.reachesListBottom(Rect(0, 900, 1000, 2000), list, 0))
    assertFalse(
      FocusProcessorForLogicalNavigation.reachesListBottom(Rect(0, 900, 1000, 1990), list, 0)
    )
  }

  @Test
  fun itemEndingWithinSlackReachesListBottom() {
    // Nothing Phone (1) Developer options: the last row on screen ends 5 px above the list's bottom.
    val list = Rect(0, 556, 1080, 2400)
    assertTrue(
      FocusProcessorForLogicalNavigation.reachesListBottom(Rect(0, 2198, 1080, 2395), list, 32)
    )
    assertFalse(
      FocusProcessorForLogicalNavigation.reachesListBottom(Rect(0, 2000, 1080, 2300), list, 32)
    )
  }

  @Test
  fun emptyBoundsDoNotReachListBottom() {
    val list = Rect(0, 200, 1000, 2000)
    assertFalse(FocusProcessorForLogicalNavigation.reachesListBottom(Rect(), list, 32))
    assertFalse(
      FocusProcessorForLogicalNavigation.reachesListBottom(Rect(0, 900, 1000, 2000), Rect(), 32)
    )
  }

  @Test
  fun plainItemHasNoPartsTakingFocus() {
    val item = node()
    node(item)
    node(item)
    assertFalse(FocusProcessorForLogicalNavigation.hasPartsTakingFocus(item, item))
  }

  @Test
  fun clickableDescendantTakesFocus() {
    val item = node()
    val layout = node(item)
    node(layout).unwrap().isClickable = true
    assertTrue(FocusProcessorForLogicalNavigation.hasPartsTakingFocus(item, item))
  }

  @Test
  fun adjustableSliderTakesFocus() {
    val item = node()
    node(item).unwrap().className = "android.widget.SeekBar"
    assertTrue(FocusProcessorForLogicalNavigation.hasPartsTakingFocus(item, item))
  }

  @Test
  fun doesNotScrollAgainWhenFocusMovedOrTheRowWasRebound() {
    val pivot = node().apply { text = "Original" }
    val current = AccessibilityNodeInfoCompat.obtain(pivot)
    fun same() = FocusProcessorForLogicalNavigation.samePivotAfterRowDetached(pivot, current)
    assertFalse(same())
    current.isAccessibilityFocused = true
    assertTrue(same())
    current.isVisibleToUser = false
    assertFalse(same())
    current.isVisibleToUser = true
    current.text = "Replacement"
    assertFalse(same())
    val other = node().apply {
      text = "Original"
      isAccessibilityFocused = true
    }
    assertFalse(FocusProcessorForLogicalNavigation.samePivotAfterRowDetached(pivot, other))
  }

  @Test
  fun focusThatOnlyTheListMovedLeavesTheSwipeGoingOn() {
    val window = node()
    val list = node(window)
    val earlierRow = node(list)
    val earlierMessage = node(earlierRow)
    val lastRow = node(list)
    val pivot = node(lastRow)
    val composeBar = node(window)
    fun moved(focus: AccessibilityNodeInfoCompat, lastFocused: AccessibilityNodeInfoCompat?) =
      FocusProcessorForLogicalNavigation.movedByListOnly(focus, list, pivot, lastFocused)
    // WhatsApp's list put focus on an earlier message during the swipe's scroll.
    assertTrue(moved(earlierMessage, pivot))
    assertTrue(moved(lastRow, pivot))
    // Focus that SandFly moved since, such as by touch, has a newer record.
    assertFalse(moved(earlierMessage, earlierMessage))
    assertFalse(moved(earlierMessage, null))
    // Outside the list, on the pivot, or on the list itself: decided elsewhere.
    assertFalse(moved(composeBar, pivot))
    assertFalse(moved(pivot, pivot))
    assertFalse(moved(list, pivot))
  }

  @Test
  fun pivotInsideItemDoesNotCount() {
    val item = node()
    val pivot = node(item)
    pivot.unwrap().isFocusable = true
    assertFalse(FocusProcessorForLogicalNavigation.hasPartsTakingFocus(item, pivot))
  }

  @Test
  fun onlyTheGroupDescribesTheCompleteRow() {
    val item = textRow()
    assertEquals(item.getChild(0), FocusProcessorForLogicalNavigation.singleTextRowFocus(item))
  }

  @Test
  fun rowWithoutDescriptionKeepsPaging() {
    assertNull(FocusProcessorForLogicalNavigation.singleTextRowFocus(textRow(label = null)))
  }

  @Test
  fun anotherControlInTheRowKeepsPaging() {
    assertNull(FocusProcessorForLogicalNavigation.singleTextRowFocus(textRow(hasAnotherControl = true)))
  }

  @Test
  fun independentlyFocusableRowWrapperKeepsPaging() {
    val item = textRow()
    item.unwrap().isScreenReaderFocusable = true
    assertNull(FocusProcessorForLogicalNavigation.singleTextRowFocus(item))
  }

  private fun textRow(
    label: String? = "Full message",
    hasAnotherControl: Boolean = false,
  ): AccessibilityNodeInfoCompat {
    val item = node().apply { unwrap().className = "android.view.ViewGroup" }
    node(item).unwrap().apply {
      className = "android.view.ViewGroup"
      contentDescription = label
      isClickable = true
    }
    if (hasAnotherControl) {
      node(item).unwrap().isClickable = true
    }
    return item
  }

  @Test
  fun tooManyNodesCountAsPartsTakingFocus() {
    val item = node()
    repeat(101) { node(item) }
    assertTrue(FocusProcessorForLogicalNavigation.hasPartsTakingFocus(item, item))
  }

  @Test
  fun nodeOfASidewaysListMovesAndIsCutOffAtItsSides() {
    val list = Rect(0, 474, 1080, 810)
    // A card cut off by the list's right edge, as in a banking app's row of cards. Its top is at
    // the list's top, which doesn't cut it off.
    val card = Rect(480, 474, 1080, 762)
    assertTrue(FocusProcessorForLogicalNavigation.touchesScrollEdge(card, list, true))
    val inside = Rect(48, 474, 528, 762)
    assertFalse(FocusProcessorForLogicalNavigation.touchesScrollEdge(inside, list, true))
    // Moved 400 px left, measured by its left edge.
    val moved = Rect(80, 474, 680, 762)
    assertEquals(400, FocusProcessorForLogicalNavigation.trackedShift(card, moved, true))
    // Cut off at the list's left, only its right edge shows it moving on.
    val leaving = Rect(0, 474, 300, 762)
    val gone = Rect(0, 474, 100, 762)
    assertEquals(200, FocusProcessorForLogicalNavigation.trackedShift(leaving, gone, true))
  }

  @Test
  fun onlyANodeNarrowerThanASidewaysListShowsItMove() {
    val list = Rect(0, 474, 1080, 810)
    val card = Rect(480, 474, 1080, 762)
    assertTrue(FocusProcessorForLogicalNavigation.isNarrowerThanList(card, list))
    // A pager's page stays at the list's sides while the pager moves.
    assertFalse(FocusProcessorForLogicalNavigation.isNarrowerThanList(Rect(list), list))
    assertFalse(FocusProcessorForLogicalNavigation.isNarrowerThanList(Rect(), list))
  }

  @Test
  fun nodeOfAVerticalListThatGrowsWiderHasNotMoved() {
    // A time label in a list that scrolls up and down, changing from 9:59 to 10:00.
    val before = Rect(48, 900, 300, 960)
    val after = Rect(48, 900, 312, 960)
    assertEquals(0, FocusProcessorForLogicalNavigation.trackedShift(before, after, false))
  }

  @Test
  fun listWithoutScrollEventsWaitsBriefly() {
    assertTrue(FocusProcessorForLogicalNavigation.listStillMoving(1179, 1000, 0, 0, 0, 0))
    assertFalse(FocusProcessorForLogicalNavigation.listStillMoving(1180, 1000, 0, 0, 0, 0))
  }

  @Test
  fun listMovingAtSpeedKeepsWaiting() {
    // 20 px just after the scroll, then a full step: speeding up.
    assertTrue(FocusProcessorForLogicalNavigation.listStillMoving(1110, 1000, 2, 1100, 600, 20))
    // A step of at least half the one before.
    assertTrue(FocusProcessorForLogicalNavigation.listStillMoving(1210, 1000, 3, 1200, 300, 600))
    // One scroll event: nothing to compare yet.
    assertTrue(FocusProcessorForLogicalNavigation.listStillMoving(1110, 1000, 1, 1100, 5, 900))
  }

  @Test
  fun listSlowingDownCountsAsStopped() {
    assertFalse(FocusProcessorForLogicalNavigation.listStillMoving(1210, 1000, 3, 1200, 250, 600))
  }

  @Test
  fun listWithoutRecentScrollEventCountsAsStopped() {
    assertFalse(FocusProcessorForLogicalNavigation.listStillMoving(1250, 1000, 2, 1100, 600, 600))
  }

  @Test
  fun waitEndsAfterMaximum() {
    assertFalse(FocusProcessorForLogicalNavigation.listStillMoving(1270, 1000, 3, 1260, 600, 600))
  }

  @Test
  fun trackerIsTheSmallPartThatLeavesFirst() {
    val list = Rect(0, 200, 1000, 2200)
    val parts =
      listOf(
        Rect(0, 200, 1000, 2200), // as tall as the list
        Rect(125, 387, 1026, 472),
        Rect(125, 1500, 1026, 1600),
        Rect(0, 0, 0, 0), // empty
        Rect(125, 2400, 1026, 2500), // off screen
      )
    assertEquals(1, FocusProcessorForLogicalNavigation.pickTracker(list, parts, true))
    assertEquals(2, FocusProcessorForLogicalNavigation.pickTracker(list, parts, false))
    assertEquals(-1, FocusProcessorForLogicalNavigation.pickTracker(list, listOf(Rect(list)), true))
  }

  @Test
  fun trackerStepsFromCsrLogSlowDownOnlyAtTheEnd() {
    // Steps of a Nekogram message scrolled forward, every 30 ms.
    val steps = intArrayOf(542, 501, 301, 261, 165, 89, 56, 35)
    var moved = false
    var previous = 0
    for (step in steps) {
      assertFalse(FocusProcessorForLogicalNavigation.trackerSlowed(step, previous, moved))
      moved = true
      previous = step
    }
    assertTrue(FocusProcessorForLogicalNavigation.trackerSlowed(3, 35, true))
    assertTrue(FocusProcessorForLogicalNavigation.trackerSlowed(100, 542, true))
  }

  @Test
  fun trackerThatHasNotMovedHasNotSlowed() {
    assertFalse(FocusProcessorForLogicalNavigation.trackerSlowed(0, 0, false))
  }

  @Test
  fun rowAtTheListsBottomEndsItGoingForward() {
    val list = Rect(0, 200, 1080, 2520)
    assertTrue(FocusProcessorForLogicalNavigation.endsListOnScreen(Rect(0, 1932, 1080, 2520), list, true))
    assertFalse(FocusProcessorForLogicalNavigation.endsListOnScreen(Rect(0, 1932, 1080, 2400), list, true))
    assertFalse(FocusProcessorForLogicalNavigation.endsListOnScreen(Rect(0, 1932, 1080, 2520), list, false))
    assertTrue(FocusProcessorForLogicalNavigation.endsListOnScreen(Rect(0, 200, 1080, 900), list, false))
  }

  @Test
  fun narrowItemDoesntEndTheList() {
    val list = Rect(0, 200, 1080, 2520)
    // An item of a grid may have another beside it.
    assertFalse(FocusProcessorForLogicalNavigation.endsListOnScreen(Rect(0, 1932, 540, 2520), list, true))
    assertFalse(FocusProcessorForLogicalNavigation.endsListOnScreen(Rect(), list, true))
  }

  @Test
  fun composeStickyHeaderEndsWhereTheRowUnderItStarts() {
    // As a banking app's Compose list reported it: the row under the header starts at its bottom.
    val header = Rect(48, 870, 1032, 990)
    assertTrue(
      FocusProcessorForLogicalNavigation.endsAtItemFromListTop(header, rowUnderHeader, listBounds)
    )
    // The second row, below the first, isn't under the header.
    val secondRow = Rect(48, 1182, 1032, 1494)
    assertFalse(
      FocusProcessorForLogicalNavigation.endsAtItemFromListTop(header, secondRow, listBounds)
    )
    // A header in its place with a gap below it is before the row.
    val rowBelowGap = Rect(48, 996, 1032, 1188)
    assertFalse(
      FocusProcessorForLogicalNavigation.endsAtItemFromListTop(header, rowBelowGap, listBounds)
    )
  }

  @Test
  fun rowWithItsLabelUnderAComposeHeaderHasTheHeaderOverIt() {
    val list = composeListWithHeader(labelTop = 870)
    assertEquals(list.getChild(2), headerOver(list, list.getChild(0), rowUnderHeader))
  }

  @Test
  fun sectionsFirstRowStartingBelowAComposeHeaderHasTheHeaderBeforeIt() {
    // Nothing in the row reaches above it, so it really starts at the header's bottom.
    val list = composeListWithHeader(labelTop = 990)
    assertNull(headerOver(list, list.getChild(0), rowUnderHeader))
  }

  @Test
  fun badgeAboveASectionsFirstRowDoesntPutTheRowUnderTheHeader() {
    // The badge starts above the row, but it is much narrower than the row.
    val list = composeListWithHeader(labelTop = 990, badge = Rect(900, 970, 1000, 1030))
    assertNull(headerOver(list, list.getChild(0), rowUnderHeader))
  }

  @Test
  fun composeHeaderOverTheRowIsNoItemBeforeIt() {
    val list = composeListWithHeader(labelTop = 870)
    val row = list.getChild(0)
    val itemBefore = { header: AccessibilityNodeInfoCompat? ->
      FocusProcessorForLogicalNavigation.hasItemBeyond(list, row, rowUnderHeader, false, header)
    }
    assertTrue(itemBefore(null))
    assertFalse(itemBefore(list.getChild(2)))
  }

  @Test
  fun composeHeaderAtTheListsTopIsPinnedAndRowsComeInBelowIt() {
    val header = Rect(48, 870, 1032, 990)
    assertTrue(FocusProcessorForLogicalNavigation.pinnedAtTop(header, listBounds))
    assertEquals(990, FocusProcessorForLogicalNavigation.topEdgeBelow(header, listBounds))
  }

  @Test
  fun composeHeaderMovedDownIsNotPinnedAndRowsComeInAtTheListsTop() {
    // The scroll moved the header to its own place, above its section's first row.
    val header = Rect(48, 1200, 1032, 1320)
    assertFalse(FocusProcessorForLogicalNavigation.pinnedAtTop(header, listBounds))
    assertEquals(870, FocusProcessorForLogicalNavigation.topEdgeBelow(header, listBounds))
    assertEquals(870, FocusProcessorForLogicalNavigation.topEdgeBelow(null, listBounds))
  }

  @Test
  fun focusWaitsForTheRowsOnlyWhileTheHeaderIsPinned() {
    val list = composeListWithHeader(labelTop = 870)
    val header = list.getChild(2)
    val headerText = node(header)
    val rowAbove = list.getChild(1)
    val waits = { target: AccessibilityNodeInfoCompat, pinned: Boolean ->
      FocusProcessorForLogicalNavigation.waitsForRowsUnderHeader(target, header, list, pinned)
    }
    // A target in the pinned header isn't focused; the header moved down is, as any item.
    assertTrue(waits(header, true))
    assertTrue(waits(headerText, true))
    assertFalse(waits(header, false))
    assertFalse(waits(headerText, false))
    // Other targets are focused either way.
    assertFalse(waits(rowAbove, true))
    assertFalse(waits(node(rowAbove), true))
    assertFalse(
      FocusProcessorForLogicalNavigation.waitsForRowsUnderHeader(header, null, list, true)
    )
  }

  @Test
  fun headerPastTheChildrenReadIsReadOnItsOwn() {
    val list = composeListWithHeader(labelTop = 870)
    val rows = listOf(list.getChild(0), list.getChild(1))
    val header = list.getChild(2)
    assertTrue(FocusProcessorForLogicalNavigation.readsHeaderOnItsOwn(header, rows))
    assertFalse(FocusProcessorForLogicalNavigation.readsHeaderOnItsOwn(header, rows + header))
    assertFalse(FocusProcessorForLogicalNavigation.readsHeaderOnItsOwn(null, rows))
  }

  @Test
  fun itemKeptOffScreenBeforeTheRowsDoesntHideTheComposeHeader() {
    val list = node().apply { unwrap().setBoundsInScreen(listBounds) }
    node(list).unwrap().apply {
      isVisibleToUser = false
      setBoundsInScreen(Rect())
    }
    val row = node(list).apply { unwrap().setBoundsInScreen(rowUnderHeader) }
    node(row).unwrap().setBoundsInScreen(Rect(48, 870, 1032, 1176))
    node(list).unwrap().setBoundsInScreen(Rect(48, 870, 1032, 990))
    assertEquals(list.getChild(2), headerOver(list, row, rowUnderHeader))
  }

  @Test
  fun rowFurtherDownIsntCheckedForAComposeHeader() {
    val list = composeListWithHeader(labelTop = 870)
    assertNull(headerOver(list, list.getChild(1), Rect(48, 1182, 1032, 1494)))
  }

  @Test
  fun lastChildAtTheTopOfAListLaidOutFromTheBottomIsNoHeader() {
    // A chat laid out from the bottom up: the first child is the newest message, at the bottom.
    val list = node().apply { unwrap().setBoundsInScreen(listBounds) }
    node(list).unwrap().setBoundsInScreen(Rect(48, 1800, 1032, 2049))
    val second = node(list).apply { unwrap().setBoundsInScreen(rowUnderHeader) }
    node(second).unwrap().setBoundsInScreen(Rect(48, 870, 1032, 1176))
    node(list).unwrap().setBoundsInScreen(Rect(48, 870, 1032, 990))
    assertNull(headerOver(list, second, rowUnderHeader))
  }

  private val listBounds = Rect(0, 870, 1080, 2049)
  private val rowUnderHeader = Rect(48, 990, 1032, 1182)

  /**
   * A Compose list with a sticky header: a row under the header, whose label node starts at
   * [labelTop] and which may have a [badge], a second row, and the header, drawn last, at the
   * list's top.
   */
  private fun composeListWithHeader(
    labelTop: Int,
    badge: Rect? = null,
  ): AccessibilityNodeInfoCompat {
    val list = node().apply { unwrap().setBoundsInScreen(listBounds) }
    val row = node(list).apply { unwrap().setBoundsInScreen(rowUnderHeader) }
    node(row).unwrap().setBoundsInScreen(Rect(48, labelTop, 1032, 1176))
    badge?.let { node(row).unwrap().setBoundsInScreen(it) }
    node(list).unwrap().setBoundsInScreen(Rect(48, 1182, 1032, 1494))
    node(list).unwrap().setBoundsInScreen(Rect(48, 870, 1032, 990))
    return list
  }

  private fun headerOver(
    list: AccessibilityNodeInfoCompat,
    row: AccessibilityNodeInfoCompat,
    rowBounds: Rect,
  ): AccessibilityNodeInfoCompat? =
    FocusProcessorForLogicalNavigation.composeHeaderOver(list, row, rowBounds, Rect(listBounds))

  @Test
  fun itemStaysAfterAMeasuredPage() {
    val list = Rect(0, 0, 1080, 2520)
    // Cut off at the bottom: 2520 - 2200 = 320 px stay.
    assertTrue(FocusProcessorForLogicalNavigation.staysAfterPage(Rect(0, 361, 1080, 2520), list, 2200, 130, true))
    // A page as tall as the list leaves nothing.
    assertFalse(FocusProcessorForLogicalNavigation.staysAfterPage(Rect(0, 361, 1080, 2520), list, 2500, 130, true))
    // An item ending high up leaves with the page.
    assertFalse(FocusProcessorForLogicalNavigation.staysAfterPage(Rect(0, 1800, 1080, 2300), list, 2200, 130, true))
  }

  @Test
  fun itemStaysAfterAPageBack() {
    val list = Rect(0, 0, 1080, 2520)
    // Cut off at the top: its top moves down by the page and stays above the bottom.
    assertTrue(FocusProcessorForLogicalNavigation.staysAfterPage(Rect(0, 0, 1080, 2000), list, 2200, 130, false))
    assertFalse(FocusProcessorForLogicalNavigation.staysAfterPage(Rect(0, 400, 1080, 2000), list, 2200, 130, false))
  }

  @Test
  fun itemAtTheEdgeLeavesWithAPageNotMeasured() {
    // SandFly#72: a settings row ending at the bottom of a list 2112 px tall, whose page scrolled
    // 2120 px.
    val list = Rect(0, 364, 1220, 2476)
    assertFalse(FocusProcessorForLogicalNavigation.staysAfterPage(Rect(0, 2280, 1220, 2476), list, 0, 183, true))
    assertFalse(FocusProcessorForLogicalNavigation.staysAfterPage(Rect(0, 364, 1220, 560), list, 0, 183, false))
    // Reported past the edge by more than a page and the margin.
    assertTrue(FocusProcessorForLogicalNavigation.staysAfterPage(Rect(0, 1000, 1220, 2900), list, 0, 183, true))
    assertTrue(FocusProcessorForLogicalNavigation.staysAfterPage(Rect(0, -60, 1220, 1000), list, 0, 183, false))
  }

  @Test
  fun nextItemFollowsTheScrolledAwayItem() {
    // The row at 2280-2476 scrolled 2120 px up: the next row starts at 356.
    assertEquals(356, TraversalTreeCache.placeAfterScroll(2280, 2476, 2120, true))
    // A row at the top scrolled 2000 px down: the previous row ends at 2364.
    assertEquals(2364, TraversalTreeCache.placeAfterScroll(364, 560, -2000, false))
  }

  @Test
  fun scrolledAwayItemLeftTheList() {
    // FastSM's Compose list 2030 px tall: its scroll deltas added up to 2 for a page that moved the
    // item at 2198-2486 off the top, so the next item starts at the list's top.
    val list = Rect(0, 456, 1080, 2486)
    val shift = TraversalTreeCache.shiftOffList(2, Rect(0, 2198, 1080, 2486), list, true)
    assertEquals(2030, shift)
    assertEquals(456, TraversalTreeCache.placeAfterScroll(2198, 2486, shift, true))
    // Back: the item at the top went below the list's bottom.
    assertEquals(-2028, TraversalTreeCache.shiftOffList(-1, Rect(0, 458, 1080, 697), list, false))
    // Deltas in pixels already move the item off.
    val rows = Rect(0, 364, 1220, 2476)
    assertEquals(2120, TraversalTreeCache.shiftOffList(2120, Rect(0, 2280, 1220, 2476), rows, true))
    assertEquals(-2120, TraversalTreeCache.shiftOffList(-2120, Rect(0, 364, 1220, 560), rows, false))
  }

  @Test
  fun clippedTrackerTouchesTheListsEdge() {
    val list = Rect(0, 0, 1080, 2520)
    assertTrue(FocusProcessorForLogicalNavigation.touchesEdge(Rect(0, 0, 1080, 2000), list))
    assertTrue(FocusProcessorForLogicalNavigation.touchesEdge(Rect(0, 361, 1080, 2520), list))
    // A part reported where it is, off screen.
    assertFalse(FocusProcessorForLogicalNavigation.touchesEdge(Rect(125, -500, 1026, -400), list))
    assertFalse(FocusProcessorForLogicalNavigation.touchesEdge(Rect(125, 900, 1026, 1000), list))
  }

  @Test
  fun watchedListStopsOnlyAfterItsScrollEvents() {
    val moving = FocusProcessorForLogicalNavigation.LIST_MOVING
    val stopped = FocusProcessorForLogicalNavigation.LIST_STOPPED
    val notScrolled = FocusProcessorForLogicalNavigation.LIST_NOT_SCROLLED
    assertEquals(moving, FocusProcessorForLogicalNavigation.watchedListState(100, 0, 100))
    assertEquals(notScrolled, FocusProcessorForLogicalNavigation.watchedListState(180, 0, 180))
    assertEquals(moving, FocusProcessorForLogicalNavigation.watchedListState(300, 3, 60))
    assertEquals(stopped, FocusProcessorForLogicalNavigation.watchedListState(500, 5, 150))
    assertEquals(stopped, FocusProcessorForLogicalNavigation.watchedListState(1500, 9, 10))
  }

  @Test
  fun nextItemMeetsThePivotsItem() {
    val item = Rect(0, 1000, 1080, 1300)
    assertTrue(FocusProcessorForLogicalNavigation.meetsItem(Rect(0, 1300, 1080, 1600), item, true, 2000))
    // A gap of a whole row: another item may lie between.
    assertFalse(FocusProcessorForLogicalNavigation.meetsItem(Rect(0, 1600, 1080, 1900), item, true, 2000))
    assertTrue(FocusProcessorForLogicalNavigation.meetsItem(Rect(0, 700, 1080, 1000), item, false, 2000))
    assertFalse(FocusProcessorForLogicalNavigation.meetsItem(Rect(0, 400, 1080, 700), item, false, 2000))
  }

  @Test
  fun gridTargetAtOrPastTheSuggestedCellIsTheNextItem() {
    // File picker: suggested row 11 holds a section break; the next file is row 12.
    assertTrue(FocusProcessorForLogicalNavigation.isAtOrPastCell(12, 0, 11, 0, true))
    assertTrue(FocusProcessorForLogicalNavigation.isAtOrPastCell(11, 0, 11, 0, true))
    assertFalse(FocusProcessorForLogicalNavigation.isAtOrPastCell(10, 2, 11, 0, true))
    // Going back, the cell before the suggested one is past it.
    assertTrue(FocusProcessorForLogicalNavigation.isAtOrPastCell(9, 3, 10, 3, false))
    assertFalse(FocusProcessorForLogicalNavigation.isAtOrPastCell(11, 0, 10, 3, false))
  }

  @Test
  fun cardHoldsItsButton() {
    val remove = Rect(666, 684, 1053, 765)
    assertTrue(FocusProcessorForLogicalNavigation.holdsPivot(Rect(0, 538, 1080, 783), remove))
    assertFalse(FocusProcessorForLogicalNavigation.holdsPivot(Rect(remove), remove))
    assertFalse(FocusProcessorForLogicalNavigation.holdsPivot(Rect(0, 783, 1080, 1028), remove))
  }

  @Test
  fun otherWindowsScrollEventsAreLeftOutWhileAListIsFollowed() {
    assertTrue(FocusProcessorForLogicalNavigation.isOtherWindowScroll(7, 3, 1000, 1500))
    assertFalse(FocusProcessorForLogicalNavigation.isOtherWindowScroll(3, 3, 1000, 1500))
    // Long after the scroll, or with no list followed, every event counts.
    assertFalse(FocusProcessorForLogicalNavigation.isOtherWindowScroll(7, 3, 1000, 3000))
    assertFalse(FocusProcessorForLogicalNavigation.isOtherWindowScroll(7, -1, 1000, 1500))
  }

  @Test
  fun learnedPageNeedsTheSameListHeight() {
    assertTrue(FocusProcessorForLogicalNavigation.sameHeight(2000, 2000))
    assertTrue(FocusProcessorForLogicalNavigation.sameHeight(2000, 1950))
    // The keyboard came up or went away.
    assertFalse(FocusProcessorForLogicalNavigation.sameHeight(1100, 2000))
    assertFalse(FocusProcessorForLogicalNavigation.sameHeight(null, 2000))
  }

  @Test
  fun rememberedPlaceFollowsPixelScrolls() {
    assertEquals(500, TraversalTreeCache.placeAfterScrolls(2000, 1500))
    // Compose deltas of 1 per page aren't pixels.
    assertEquals(2000, TraversalTreeCache.placeAfterScrolls(2000, 16))
    assertEquals(Int.MIN_VALUE, TraversalTreeCache.placeAfterScrolls(Int.MIN_VALUE, 1500))
  }

  @Test
  fun itemLeftOnScreenByAPageWasDrawnAgain() {
    val list = Rect(0, 300, 1080, 2100)
    // Moved up 1300 px to 400..700: still in the list.
    assertTrue(ScrollAhead.stillOnScreenAfter(Rect(0, 1700, 1080, 2000), 1300, list))
    // Moved up 1500 px to 200..500: partly above the list, so it may have gone on further.
    assertFalse(ScrollAhead.stillOnScreenAfter(Rect(0, 1700, 1080, 2000), 1500, list))
    // Moved up 2000 px: gone above the list.
    assertFalse(ScrollAhead.stillOnScreenAfter(Rect(0, 1700, 1080, 2000), 2000, list))
    // Compose deltas tell nothing.
    assertFalse(ScrollAhead.stillOnScreenAfter(Rect(0, 1700, 1080, 2000), 1, list))
    assertFalse(ScrollAhead.stillOnScreenAfter(Rect(0, 1700, 1080, 2000), 1500, null))
  }

  @Test
  fun targetBeforeOrHoldingThePivotGoesBack() {
    // Facebook: the Remove button of a person, inside that person's card, after a page scroll.
    val remove = Rect(666, 684, 1053, 765)
    val card = Rect(0, 538, 1080, 783)
    val nextCard = Rect(0, 783, 1080, 1028)
    assertTrue(FocusProcessorForLogicalNavigation.goesBackFromPivot(card, remove, true))
    assertTrue(
      FocusProcessorForLogicalNavigation.goesBackFromPivot(Rect(0, 293, 1080, 538), remove, true)
    )
    assertFalse(FocusProcessorForLogicalNavigation.goesBackFromPivot(nextCard, remove, true))
    // The Add Friend button left of Remove on its row comes before it.
    assertTrue(
      FocusProcessorForLogicalNavigation.goesBackFromPivot(Rect(23, 684, 640, 765), remove, true)
    )
    // In a right-to-left layout the button right of the pivot comes before it.
    assertFalse(
      FocusProcessorForLogicalNavigation.goesBackFromPivot(
        Rect(23, 684, 640, 765), remove, true, true
      )
    )
    assertTrue(
      FocusProcessorForLogicalNavigation.goesBackFromPivot(
        Rect(1060, 684, 1080, 765), remove, true, true
      )
    )
    // Going up, the card before the button is the way on.
    assertFalse(FocusProcessorForLogicalNavigation.goesBackFromPivot(card, remove, false))
    assertTrue(FocusProcessorForLogicalNavigation.goesBackFromPivot(nextCard, remove, false))
    assertFalse(FocusProcessorForLogicalNavigation.goesBackFromPivot(Rect(), remove, true))
  }

  @Test
  fun moveFromTheLastRowGoesPastTheList() {
    assertTrue(FocusProcessorForLogicalNavigation.isPastLastRow(11, 11))
    assertTrue(FocusProcessorForLogicalNavigation.isPastLastRow(-1, 11))
    assertFalse(FocusProcessorForLogicalNavigation.isPastLastRow(10, 11))
    // Row count not known.
    assertFalse(FocusProcessorForLogicalNavigation.isPastLastRow(11, -1))
    assertFalse(FocusProcessorForLogicalNavigation.isPastLastRow(-1, 0))
  }

  @Test
  fun itemShownWholeOnlyWhenNotCutOff() {
    val list = Rect(0, 320, 1080, 2378)
    // CodeRelay's last message, 293 px, ending at the list's bottom.
    assertTrue(
      FocusProcessorForLogicalNavigation.isShownWhole(
        Rect(0, 0, 1080, 293), Rect(0, 2085, 1080, 2378), list
      )
    )
    // Taller than shown: cut off at the bottom.
    assertFalse(
      FocusProcessorForLogicalNavigation.isShownWhole(
        Rect(0, 0, 1080, 900), Rect(0, 2085, 1080, 2378), list
      )
    )
    assertFalse(
      FocusProcessorForLogicalNavigation.isShownWhole(
        Rect(0, 0, 1080, 293), Rect(0, 0, 0, 0), list
      )
    )
  }

  @Test
  fun oneEventListStopsAFrameAfterItsEvent() {
    val moving = FocusProcessorForLogicalNavigation.LIST_MOVING
    val stopped = FocusProcessorForLogicalNavigation.LIST_STOPPED
    val notScrolled = FocusProcessorForLogicalNavigation.LIST_NOT_SCROLLED
    assertEquals(moving, FocusProcessorForLogicalNavigation.watchedListState(30, 1, 10, true))
    assertEquals(stopped, FocusProcessorForLogicalNavigation.watchedListState(40, 1, 16, true))
    assertEquals(moving, FocusProcessorForLogicalNavigation.watchedListState(40, 1, 16, false))
    // No event yet: waits for it as any list does.
    assertEquals(moving, FocusProcessorForLogicalNavigation.watchedListState(100, 0, 100, true))
    assertEquals(notScrolled, FocusProcessorForLogicalNavigation.watchedListState(180, 0, 180, true))
    assertFalse(
      FocusProcessorForLogicalNavigation.listStillMoving(1040, 1000, 1, 1020, 1, 1, true)
    )
    assertTrue(
      FocusProcessorForLogicalNavigation.listStillMoving(1040, 1000, 1, 1020, 1, 1, false)
    )
    assertTrue(
      FocusProcessorForLogicalNavigation.listStillMoving(1030, 1000, 1, 1020, 1, 1, true)
    )
    assertTrue(FocusProcessorForLogicalNavigation.listStillMoving(1100, 1000, 0, 0, 0, 0, true))
  }

  @Test
  fun oneEventListNeedsTwoOneEventScrollsInARow() {
    assertEquals(1, FocusProcessorForLogicalNavigation.nextOneEventScrolls(0, true))
    assertEquals(2, FocusProcessorForLogicalNavigation.nextOneEventScrolls(1, true))
    assertEquals(2, FocusProcessorForLogicalNavigation.nextOneEventScrolls(2, true))
    assertEquals(0, FocusProcessorForLogicalNavigation.nextOneEventScrolls(2, false))
    assertEquals(0, FocusProcessorForLogicalNavigation.nextOneEventScrolls(1, false))
  }

  @Test
  fun oneEventScrollIsToldAfterTheQuietTime() {
    assertEquals(true, FocusProcessorForLogicalNavigation.oneEventScroll(1, 150))
    assertNull(FocusProcessorForLogicalNavigation.oneEventScroll(1, 16))
    assertNull(FocusProcessorForLogicalNavigation.oneEventScroll(0, 200))
    assertEquals(false, FocusProcessorForLogicalNavigation.oneEventScroll(2, 16))
  }

  @Test
  fun itemPastThePivotsItem() {
    val pivotItem = Rect(0, 200, 1080, 1500)
    assertTrue(FocusProcessorForLogicalNavigation.isPastItem(Rect(0, 1500, 1080, 2520), pivotItem, true))
    assertFalse(FocusProcessorForLogicalNavigation.isPastItem(Rect(0, 0, 1080, 200), pivotItem, true))
    assertTrue(FocusProcessorForLogicalNavigation.isPastItem(Rect(0, 0, 1080, 200), pivotItem, false))
    // The pivot's item has left the screen: every item on screen is past it.
    assertTrue(FocusProcessorForLogicalNavigation.isPastItem(Rect(0, 300, 1080, 600), null, true))
    assertFalse(FocusProcessorForLogicalNavigation.isPastItem(Rect(), null, true))
  }

  @Test
  fun pivotsItemLeavesRoomForTheNextItem() {
    val list = Rect(0, 0, 1080, 2520)
    // Going back, the item above appears once the pivot's item moves down from the top.
    assertFalse(FocusProcessorForLogicalNavigation.leavesRoomPast(Rect(0, 0, 1080, 2280), list, false))
    assertTrue(FocusProcessorForLogicalNavigation.leavesRoomPast(Rect(0, 400, 1080, 2520), list, false))
    assertFalse(FocusProcessorForLogicalNavigation.leavesRoomPast(Rect(0, 400, 1080, 2520), list, true))
    assertTrue(FocusProcessorForLogicalNavigation.leavesRoomPast(Rect(0, 0, 1080, 2000), list, true))
    assertTrue(FocusProcessorForLogicalNavigation.leavesRoomPast(null, list, true))
  }

  @Test
  fun cutOffItemIsShownAfterTheScroll() {
    val list = Rect(0, 200, 1080, 2520)
    assertTrue(FocusProcessorForLogicalNavigation.isCutOff(Rect(0, 2300, 1080, 2520), list))
    assertTrue(FocusProcessorForLogicalNavigation.isCutOff(Rect(0, 200, 1080, 400), list))
    assertFalse(FocusProcessorForLogicalNavigation.isCutOff(Rect(0, 600, 1080, 900), list))
    // An item as tall as the list can't be shown whole.
    assertFalse(FocusProcessorForLogicalNavigation.isCutOff(Rect(0, 200, 1080, 2520), list))
  }

  @Test
  fun onlyASingleQuietPageNoTallerThanTheListIsLearned() {
    assertTrue(FocusProcessorForLogicalNavigation.isReliablePage(2200, 2520, true, false))
    // Overlapping scrolls added up past the list's height.
    assertFalse(FocusProcessorForLogicalNavigation.isReliablePage(2884, 2520, true, false))
    assertFalse(FocusProcessorForLogicalNavigation.isReliablePage(2200, 2520, false, false))
    assertFalse(FocusProcessorForLogicalNavigation.isReliablePage(2200, 2520, true, true))
    assertFalse(FocusProcessorForLogicalNavigation.isReliablePage(0, 2520, true, false))
  }

  @Test
  fun swipeGoesOnInTheListOfTheScrolledAwayItem() {
    // FastSM's order: the window, the list, its items, then the title above the list.
    val list = Rect(0, 456, 1080, 2486)
    val bounds =
      listOf(
        Rect(0, 0, 1080, 2520),
        list,
        Rect(0, 456, 1080, 700),
        Rect(0, 700, 1080, 1900),
        Rect(0, 1900, 1080, 2486),
        Rect(36, 145, 185, 202),
      )
    val focusable = listOf(false, false, true, true, true, true)
    // Forward: the item at the list's top, not the title before it on screen.
    assertEquals(2, TraversalTreeCache.itemAfterScrolledAway(bounds, focusable, list, 456, true))
    // Back: the item at the list's bottom, though the title comes after it in the order.
    assertEquals(4, TraversalTreeCache.itemAfterScrolledAway(bounds, focusable, list, 2486, false))
    // A place between items: the next one starts below it, the previous one ends above it.
    assertEquals(3, TraversalTreeCache.itemAfterScrolledAway(bounds, focusable, list, 650, true))
    assertEquals(3, TraversalTreeCache.itemAfterScrolledAway(bounds, focusable, list, 2000, false))
    // No list known, or nothing of the list past the place.
    assertEquals(-1, TraversalTreeCache.itemAfterScrolledAway(bounds, focusable, Rect(), 456, true))
    assertEquals(-1, TraversalTreeCache.itemAfterScrolledAway(bounds, focusable, list, 2500, true))
  }

  @Test
  fun lastOfItemsEndingTogetherIsReachedFirstGoingBack() {
    val list = Rect(0, 0, 1080, 2000)
    val bounds = listOf(Rect(0, 1500, 1080, 2000), Rect(900, 1800, 1080, 2000))
    val focusable = listOf(true, true)
    assertEquals(1, TraversalTreeCache.itemAfterScrolledAway(bounds, focusable, list, 2000, false))
    assertEquals(0, TraversalTreeCache.itemAfterScrolledAway(bounds, focusable, list, 1500, true))
  }

  @Test
  fun pageShorterThanHalfTheListIsNotLearned() {
    // FastSM's Compose list: deltas of 1 and 2 for pages of a 2030 px list.
    assertFalse(FocusProcessorForLogicalNavigation.isReliablePage(1, 2030, true, false))
    assertFalse(FocusProcessorForLogicalNavigation.isReliablePage(2, 2030, true, false))
    assertFalse(FocusProcessorForLogicalNavigation.isReliablePage(1014, 2030, true, false))
    assertTrue(FocusProcessorForLogicalNavigation.isReliablePage(1015, 2030, true, false))
  }

  @Test
  fun itemClearOfTheListEdgesNeedsNoScroll() {
    val list = Rect(0, 0, 1080, 2520)
    assertTrue(FocusProcessorForLogicalNavigation.isClearOfEdges(Rect(0, 900, 1080, 1400), list))
    assertFalse(FocusProcessorForLogicalNavigation.isClearOfEdges(Rect(0, 2000, 1080, 2520), list))
    assertFalse(FocusProcessorForLogicalNavigation.isClearOfEdges(Rect(0, 0, 1080, 400), list))
    assertFalse(FocusProcessorForLogicalNavigation.isClearOfEdges(Rect(), list))
  }

  @Test
  fun lastWholeRowAboveAPartlyShownRowNeedsTheEdgeCheck() {
    // #76: Xiaomi Control Panel app list. The next row shows 24 px below the focused row, and
    // a show-on-screen scroll of the focused row reveals it.
    val list = Rect(0, 713, 1220, 2656)
    assertFalse(
      FocusProcessorForLogicalNavigation.isClearOfEdges(Rect(44, 2374, 1176, 2632), list)
    )
    // The row above it has a whole row's room below it.
    assertTrue(
      FocusProcessorForLogicalNavigation.isClearOfEdges(Rect(44, 2116, 1176, 2374), list)
    )
  }

  @Test
  fun cardBesideAPartlyShownCardNeedsTheEdgeCheck() {
    val carousel = Rect(0, 500, 1080, 900)
    // A card at the start of a horizontal list, the next card partly shown after it.
    assertFalse(
      FocusProcessorForLogicalNavigation.isClearOfEdges(Rect(40, 520, 860, 880), carousel)
    )
    // A tile with a whole tile's room on each side.
    assertTrue(
      FocusProcessorForLogicalNavigation.isClearOfEdges(Rect(400, 520, 680, 880), carousel)
    )
  }

  @Test
  fun scrollAheadTakesOverFromItsOwnPage() {
    // The list moves from a page scrolled ahead 100 ms ago, after the swipe's own scroll.
    assertTrue(ScrollAhead.isOwnPage(1900, 1000, 2000))
    // A swipe's scroll after the page: wait for it.
    assertFalse(ScrollAhead.isOwnPage(1000, 1900, 2000))
    assertFalse(ScrollAhead.isOwnPage(0, 0, 2000))
  }

  @Test
  fun scrollAheadWaitsForTheListToStop() {
    assertFalse(ScrollAhead.isQuiet(1149, 1000))
    assertTrue(ScrollAhead.isQuiet(1150, 1000))
  }

  @Test
  fun scrollViewItemsAreInItsOnlyChild() {
    // Nothing Phone (1) Settings home: a ScrollView whose one child lays out the rows.
    val scrollView = node()
    val layout = node(scrollView)
    val row = node(layout)
    node(layout)
    assertEquals(layout, FocusProcessorForLogicalNavigation.itemParentOf(scrollView, row))
  }

  @Test
  fun listWithManyChildrenHoldsItsItems() {
    val list = node()
    val row = node(list)
    node(list)
    assertEquals(list, FocusProcessorForLogicalNavigation.itemParentOf(list, row))
  }

  @Test
  fun onlyChildThatTakesFocusIsAnItem() {
    val scrollView = node()
    val row = node(scrollView)
    node(row)
    node(row)
    assertEquals(scrollView, FocusProcessorForLogicalNavigation.itemParentOf(scrollView, row))
    val other = node()
    val clickable = node(other)
    clickable.unwrap().isClickable = true
    node(clickable)
    node(clickable)
    assertEquals(other, FocusProcessorForLogicalNavigation.itemParentOf(other, node()))
  }

  private fun stalledList() = listViewOpenedAt(0).also { (list, rows) ->
    list.unwrap().apply {
      className = "androidx.recyclerview.widget.RecyclerView"
      setBoundsInScreen(Rect(0, 10, 100, 100))
      setBoundsInParent(Rect(0, 0, 100, 100))
      removeAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD)
    }
    rows[0].unwrap().collectionItemInfo = null
  }

  private fun recover(
    list: AccessibilityNodeInfoCompat,
    pivot: AccessibilityNodeInfoCompat,
    origin: AccessibilityNodeInfoCompat = list,
    row: Int = 2,
  ) = FocusProcessorForLogicalNavigation.canRecoverForwardPage(
    list, pivot, FocusProcessorForLogicalNavigation.ListRow(origin, row, 1)
  )

  @Test
  fun onlyTheSameSwipesFirstRetryOnTheSameListWaitsForItsPage() {
    val list = stalledList().first
    val from = FocusProcessorForLogicalNavigation.ListRow(list, 2, 1)
    fun retry(attempt: Int = 1, serial: Int = 7, target: AccessibilityNodeInfoCompat = list) =
      FocusProcessorForLogicalNavigation.followsPageRecovery(attempt, serial, 7, target, from)
    assertTrue(retry())
    assertFalse(retry(attempt = 0))
    assertFalse(retry(attempt = 2))
    assertFalse(retry(serial = 8))
    assertFalse(retry(target = stalledList().first))
    assertFalse(FocusProcessorForLogicalNavigation.followsPageRecovery(1, 7, 7, list, null))
  }

  @Test
  fun recoveryRequiresAnUnmovedFocusAndTimeToStartScrollingAfterTheActionReturned() {
    val pivot = stalledList().second[2]
    val start = Rect().also { pivot.getBoundsInScreen(it) }
    fun unchanged(elapsed: Long = 200, sinceAnswer: Long = 180, events: Int = 0) =
      FocusProcessorForLogicalNavigation.unchangedPage(elapsed, sinceAnswer, events, pivot, start)
    assertFalse(unchanged())
    pivot.unwrap().isAccessibilityFocused = true
    assertTrue(unchanged())
    assertFalse(unchanged(elapsed = 160, sinceAnswer = 155))
    assertFalse(unchanged(elapsed = 800, sinceAnswer = 20))
    assertFalse(unchanged(events = 1))
    pivot.unwrap().setBoundsInScreen(Rect(start).apply { offset(0, -1) })
    assertFalse(unchanged())
    pivot.unwrap().setBoundsInScreen(start)
    pivot.unwrap().isVisibleToUser = false
    assertFalse(unchanged())
  }

  @Test
  fun recoverOnlyWhereAVisibleSecondRowCanKeepThePivotOnScreen() {
    val (list, rows) = stalledList()
    assertTrue(recover(list, rows[2]))
    assertFalse(recover(list, rows[1], row = 1))
    assertFalse(recover(list, rows[2], origin = stalledList().first))
    assertFalse(recover(list, rows[2], row = 3))
    rows[1].unwrap().isVisibleToUser = false
    assertFalse(recover(list, rows[2]))
    rows[1].unwrap().isVisibleToUser = true
    rows[1].unwrap().setBoundsInScreen(Rect(0, 20, 100, 45))
    assertFalse(recover(list, rows[2]))
    rows[1].unwrap().setBoundsInScreen(Rect(0, 10, 100, 30))
    assertFalse(recover(list, rows[2]))
  }

  @Test
  fun noRecoveryOutsideTheStartOrWithoutAnotherPosition() {
    val (list, rows) = stalledList()
    fun allowed() = recover(list, rows[2])
    list.unwrap().addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD)
    assertFalse(allowed())
    list.unwrap().removeAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD)
    list.unwrap().removeAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD)
    assertFalse(allowed())
    list.unwrap().addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD)
    list.unwrap().removeAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_TO_POSITION)
    assertFalse(allowed())
    list.unwrap().addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_TO_POSITION)
    assertTrue(allowed())
    list.unwrap().collectionInfo = AccessibilityNodeInfo.CollectionInfo(3, 1, false)
    assertFalse(allowed())
    list.unwrap().collectionInfo = AccessibilityNodeInfo.CollectionInfo(14, 2, false)
    assertFalse(allowed())
    list.unwrap().collectionInfo = AccessibilityNodeInfo.CollectionInfo(14, 1, false)
    list.unwrap().setBoundsInScreen(Rect(0, 0, 100, 100))
    assertFalse(allowed())
  }

  @Test
  fun noRecoveryWithAnUnknownAnchorOrControlsWithinThePivot() {
    val (list, rows) = stalledList()
    node(rows[2]).unwrap().isClickable = true
    assertFalse(recover(list, rows[2]))
    val (other, items) = stalledList()
    items[1].unwrap().collectionItemInfo = null
    assertFalse(recover(other, items[2]))
  }

  @Test
  fun restoredFirstVisibleRowMayStartBelowTheViewportTop() {
    val list = node()
    val viewport = Rect(0, 0, 100, 100)
    val first = node(list)
    first.unwrap().setBoundsInScreen(Rect(0, 16, 100, 64))
    node(list).unwrap().setBoundsInScreen(Rect(0, 64, 100, 100))

    assertTrue(FocusProcessorForLogicalNavigation.isFirstVisibleChild(list, first, viewport, 16))
  }

  @Test
  fun partlyVisibleRowAboveRestoredRowKeepsItFromBeingTheFirstRow() {
    val list = node()
    val viewport = Rect(0, 0, 100, 100)
    node(list).unwrap().setBoundsInScreen(Rect(0, 0, 100, 16))
    val restored = node(list)
    restored.unwrap().setBoundsInScreen(Rect(0, 16, 100, 64))

    assertFalse(
      FocusProcessorForLogicalNavigation.isFirstVisibleChild(list, restored, viewport, 16)
    )
  }

  @Test
  fun aListViewOutsideTouchModeKeepsItsSelectedRow() {
    val (list, rows) = listViewOpenedAt(0)
    assertFalse(FocusProcessorForLogicalNavigation.keepsSelectedRow(list))

    rows[1].unwrap().apply {
      isSelected = true
      addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_CLEAR_SELECTION)
    }
    assertTrue(FocusProcessorForLogicalNavigation.keepsSelectedRow(list))
  }

  @Test
  fun onlyAListViewRowThatCanClearItsSelectionIsKept() {
    val (list, rows) = listViewOpenedAt(0)
    // A row that only shows a selected state, without the ListView's selection actions.
    rows[1].unwrap().isSelected = true
    assertFalse(FocusProcessorForLogicalNavigation.keepsSelectedRow(list))

    val (recycler, recyclerRows) = listViewOpenedAt(0)
    recycler.unwrap().className = "androidx.recyclerview.widget.RecyclerView"
    recyclerRows[1].unwrap().apply {
      isSelected = true
      addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_CLEAR_SELECTION)
    }
    assertFalse(FocusProcessorForLogicalNavigation.keepsSelectedRow(recycler))
  }

  @Test
  fun aListViewOpenedOnTheCheckedRowCanJumpBackWithoutHistory() {
    val (list, rows) = listViewOpenedAt(8)
    assertEquals(7, FocusProcessorForLogicalNavigation.previousPlainListViewRow(list, rows.first()))
  }

  @Test
  fun theTopListViewRowCanBePartlyClipped() {
    val (list, rows) = listViewOpenedAt(4)
    val pivot = rows.first()
    pivot.unwrap().setBoundsInParent(Rect(0, -8, 100, 20))
    assertEquals(3, FocusProcessorForLogicalNavigation.previousPlainListViewRow(list, pivot))
  }

  @Test
  fun aCompoundOrUnindexedVisibleRowKeepsThePageScroll() {
    val (compoundList, compoundRows) = listViewOpenedAt(4)
    node(compoundRows[1])
    assertEquals(
      -1,
      FocusProcessorForLogicalNavigation.previousPlainListViewRow(compoundList, compoundRows.first()),
    )

    val (unindexedList, unindexedRows) = listViewOpenedAt(4)
    unindexedRows[1].unwrap().collectionItemInfo = null
    assertEquals(
      -1,
      FocusProcessorForLogicalNavigation.previousPlainListViewRow(unindexedList, unindexedRows.first()),
    )
  }

  @Test
  fun onlyTheFirstVisibleItemOfAPositionableListViewCanJumpBack() {
    val (list, rows) = listViewOpenedAt(4)
    assertEquals(-1, FocusProcessorForLogicalNavigation.previousPlainListViewRow(list, rows[1]))
    list.unwrap().removeAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_TO_POSITION)
    assertEquals(-1, FocusProcessorForLogicalNavigation.previousPlainListViewRow(list, rows.first()))
    val (firstPage, firstRows) = listViewOpenedAt(0)
    assertEquals(
      -1,
      FocusProcessorForLogicalNavigation.previousPlainListViewRow(firstPage, firstRows.first()),
    )
  }

  private fun listWithHiddenPredecessor():
    Pair<AccessibilityNodeInfoCompat, List<AccessibilityNodeInfoCompat>> {
    val (list, rows) = listViewOpenedAt(4)
    list.unwrap().apply {
      className = "androidx.recyclerview.widget.RecyclerView"
      removeAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD)
    }
    rows[0].unwrap().apply {
      isVisibleToUser = false
      isClickable = true
      setBoundsInScreen(Rect(0, 0, 100, 10))
    }
    rows[1].unwrap().apply {
      isClickable = true
      setBoundsInScreen(Rect(0, 10, 100, 30))
    }
    return list to rows
  }

  @Test
  fun aClippedPredecessorAtTheEndOfAListCanBeRevealedByIndex() {
    val (list, rows) = listWithHiddenPredecessor()
    assertEquals(4, FocusProcessorForLogicalNavigation.clippedPreviousRow(list, rows[1], false))
    assertEquals(-1, FocusProcessorForLogicalNavigation.clippedPreviousRow(list, rows[2], false))
    rows[0].unwrap().isVisibleToUser = true
    assertEquals(-1, FocusProcessorForLogicalNavigation.clippedPreviousRow(list, rows[1], false))
  }

  @Test
  fun keepPagingUnlessAtTheEndOfAPositionableSingleColumnRecyclerView() {
    val (list, rows) = listWithHiddenPredecessor()
    fun target() = FocusProcessorForLogicalNavigation.clippedPreviousRow(list, rows[1], false)
    list.unwrap().addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD)
    assertEquals(-1, target())
    list.unwrap().removeAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD)
    list.unwrap().collectionInfo = AccessibilityNodeInfo.CollectionInfo.obtain(14, 2, false)
    assertEquals(-1, target())
    list.unwrap().collectionInfo = AccessibilityNodeInfo.CollectionInfo.obtain(14, 1, false)
    list.unwrap().removeAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_TO_POSITION)
    assertEquals(-1, target())
  }

  @Test
  fun keepPagingIfTheClippedRowIsNotAnImmediatePredecessor() {
    val (list, rows) = listWithHiddenPredecessor()
    fun target() = FocusProcessorForLogicalNavigation.clippedPreviousRow(list, rows[1], false)
    rows[0].unwrap().setBoundsInScreen(Rect(0, 0, 100, 8))
    assertEquals(-1, target())
    rows[0].unwrap().setBoundsInScreen(Rect(0, 0, 100, 10))
    for (index in listOf(3, 5, 6)) {
      rows[0].unwrap().collectionItemInfo =
        AccessibilityNodeInfo.CollectionItemInfo.obtain(index, 1, 0, 1, false, false)
      assertEquals(-1, target())
    }
    rows[0].unwrap().collectionItemInfo = null
    assertEquals(-1, target())
  }

  @Test
  fun aLaterStepStillRequiresAClippedAndConsecutivePredecessor() {
    val (list, rows) = listWithHiddenPredecessor()
    list.unwrap().addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD)
    fun target() = FocusProcessorForLogicalNavigation.clippedPreviousRow(list, rows[1], true)
    assertEquals(4, target())
    rows[0].unwrap().setBoundsInScreen(Rect(0, 0, 100, -29))
    assertEquals(-1, target())
    rows[0].unwrap().setBoundsInScreen(Rect(0, 0, 100, 10))
    rows[0].unwrap().collectionItemInfo =
      AccessibilityNodeInfo.CollectionItemInfo.obtain(3, 1, 0, 1, false, false)
    assertEquals(-1, target())
  }

  @Test
  fun rejectClippedRowsThatWouldPushThePivotOutOfTheViewport() {
    val (list, rows) = listWithHiddenPredecessor()
    fun target() = FocusProcessorForLogicalNavigation.clippedPreviousRow(list, rows[1], false)
    rows[0].unwrap().setBoundsInParent(Rect(0, 0, 100, 80))
    assertEquals(-1, target())
    rows[0].unwrap().setBoundsInParent(Rect(0, 0, 100, 20))
    rows[1].unwrap().setBoundsInScreen(Rect(0, 10, 100, 22))
    assertEquals(-1, target())
    rows[1].unwrap().setBoundsInScreen(Rect(1, 10, 101, 30))
    assertEquals(-1, target())
  }

  @Test
  fun ignoreRowsWithSeparateClickTargetsOrNoAction() {
    val (list, rows) = listWithHiddenPredecessor()
    fun target() = FocusProcessorForLogicalNavigation.clippedPreviousRow(list, rows[1], false)
    rows[0].unwrap().isClickable = false
    assertEquals(-1, target())
    rows[0].unwrap().isClickable = true
    rows[0].unwrap().isScrollable = true
    assertEquals(-1, target())
    rows[0].unwrap().isScrollable = false
    node(rows[0]).unwrap().isClickable = true
    assertEquals(-1, target())
  }

  @Test
  fun ignoreOtherContainersAndRowsSpanningMultipleCells() {
    val (list, rows) = listWithHiddenPredecessor()
    fun target() = FocusProcessorForLogicalNavigation.clippedPreviousRow(list, rows[1], false)
    list.unwrap().className = "android.widget.ListView"
    assertEquals(-1, target())
    list.unwrap().className = "androidx.recyclerview.widget.RecyclerView"
    rows[0].unwrap().collectionItemInfo =
      AccessibilityNodeInfo.CollectionItemInfo.obtain(4, 2, 0, 1, false, false)
    assertEquals(-1, target())
    rows[0].unwrap().collectionItemInfo =
      AccessibilityNodeInfo.CollectionItemInfo.obtain(4, 1, 1, 1, false, false)
    assertEquals(-1, target())
    rows[0].unwrap().collectionItemInfo =
      AccessibilityNodeInfo.CollectionItemInfo.obtain(4, 1, 0, 1, false, false)
    list.unwrap().removeAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD)
    assertEquals(-1, target())
  }

  @Test
  fun leaveAnExpandedHeaderAndANonActionablePivotAlone() {
    val (list, rows) = listWithHiddenPredecessor()
    fun target() = FocusProcessorForLogicalNavigation.clippedPreviousRow(list, rows[1], false)
    rows[1].unwrap().isClickable = false
    assertEquals(-1, target())
    rows[1].unwrap().isClickable = true
    list.unwrap().setBoundsInScreen(Rect(0, 20, 100, 100))
    list.unwrap().setBoundsInParent(Rect(0, 0, 100, 100))
    rows[0].unwrap().setBoundsInScreen(Rect(0, 20, 100, 30))
    rows[1].unwrap().setBoundsInScreen(Rect(0, 30, 100, 50))
    assertEquals(-1, target())
    list.unwrap().setBoundsInParent(Rect(0, 0, 100, 80))
    assertEquals(4, target())
  }

  private fun positionEvent(list: AccessibilityNodeInfoCompat) =
    AccessibilityEvent.obtain(AccessibilityEvent.TYPE_VIEW_SCROLLED).apply {
      className = list.className
      itemCount = 14
      fromIndex = 4
      setSource(View(RuntimeEnvironment.getApplication()))
    }

  @Test
  fun onlyTheNextSwipeAfterOneConfirmedPositionEventMaySkipTheWait() {
    val (list, _) = listWithHiddenPredecessor()
    val from = FocusProcessorForLogicalNavigation.ListRow(list, 5, 1)
    val reveal = FocusProcessorForLogicalNavigation.ClippedRowReveal(21, 100)
    val event = positionEvent(list)
    reveal.focused = true
    assertFalse(reveal.canSkipWait(22, 100))
    reveal.noteScroll(from, event, 101, 0, 0)
    assertTrue(reveal.canSkipWait(22, 101))
    // The same swipe and any later swipe must follow the ordinary rule.
    assertFalse(reveal.canSkipWait(21, 101))
    assertFalse(reveal.canSkipWait(23, 101))
    reveal.noteScroll(from, event, 102, 0, 0)
    assertFalse(reveal.canSkipWait(22, 102))
  }

  @Test
  fun aPositionEventBeforeFocusNeedsTheExactRowAndSuccessfulFocus() {
    val (list, _) = listWithHiddenPredecessor()
    val from = FocusProcessorForLogicalNavigation.ListRow(list, 5, 1)
    val event = positionEvent(list)
    fun confirmed(dx: Int = 0, dy: Int = 0): Boolean {
      val reveal = FocusProcessorForLogicalNavigation.ClippedRowReveal(21, 100)
      reveal.noteScroll(from, event, 101, dx, dy)
      assertFalse(reveal.canSkipWait(22, 101))
      reveal.focused = true
      return reveal.canSkipWait(22, 101)
    }
    assertTrue(confirmed())
    assertFalse(confirmed(dx = 3))
    assertFalse(confirmed(dy = 3))
    event.fromIndex = 3
    assertFalse(confirmed())
    event.fromIndex = 4
    event.itemCount = 12
    assertFalse(confirmed())
    event.itemCount = 14
    event.className = "android.widget.ListView"
    assertFalse(confirmed())
  }

  private fun listViewOpenedAt(
    first: Int,
  ): Pair<AccessibilityNodeInfoCompat, List<AccessibilityNodeInfoCompat>> {
    val list = node()
    list.unwrap().apply {
      className = "android.widget.ListView"
      isScrollable = true
      collectionInfo = AccessibilityNodeInfo.CollectionInfo.obtain(14, 1, false)
      addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_TO_POSITION)
      addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD)
      addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD)
    }
    val rows = List(3) { index ->
      node(list).also { row ->
        row.unwrap().apply {
          collectionItemInfo =
            AccessibilityNodeInfo.CollectionItemInfo.obtain(first + index, 1, 0, 1, false, false)
          val bounds = Rect(0, index * 20, 100, (index + 1) * 20)
          setBoundsInScreen(bounds)
          setBoundsInParent(bounds)
        }
      }
    }
    return list to rows
  }

  private fun node(parent: AccessibilityNodeInfoCompat? = null): AccessibilityNodeInfoCompat {
    val raw = AccessibilityNodeInfo.obtain()
    // Distinct sources keep the nodes unequal.
    raw.setSource(View(RuntimeEnvironment.getApplication()))
    raw.className = "android.view.View"
    raw.isVisibleToUser = true
    raw.setBoundsInScreen(Rect(0, 0, 100, 100))
    val node = AccessibilityNodeInfoCompat.wrap(raw)
    if (parent != null) {
      shadowOf(parent.unwrap()).addChild(raw)
    }
    return node
  }
}
