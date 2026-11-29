/*
 * Copyright 2026 Backtalk contributors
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

package com.google.android.accessibility.talkback.selector

import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.text.TextUtils
import android.view.accessibility.AccessibilityEvent
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat
import com.google.android.accessibility.talkback.Feedback
import com.google.android.accessibility.talkback.Pipeline
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.talkback.focusmanagement.AccessibilityFocusMonitor
import com.google.android.accessibility.talkback.focusmanagement.NavigationTarget
import com.google.android.accessibility.talkback.focusmanagement.WindowNodePrefetcher
import com.google.android.accessibility.talkback.focusmanagement.record.FocusActionInfo
import com.google.android.accessibility.utils.AccessibilityNodeInfoUtils
import com.google.android.accessibility.utils.Filter
import com.google.android.accessibility.utils.Performance.EventId
import com.google.android.accessibility.utils.Role
import com.google.android.accessibility.utils.WebInterfaceUtils
import com.google.android.accessibility.utils.input.ScrollEventInterpreter.ScrollTimeout
import com.google.android.accessibility.utils.output.ScrollActionRecord
import com.google.android.accessibility.utils.traversal.OrderedTraversalStrategy
import com.google.android.accessibility.utils.traversal.TraversalStrategy
import com.google.android.accessibility.utils.traversal.TraversalStrategyUtils
import com.google.android.accessibility.utils.monitor.InputModeTracker.INPUT_MODE_TOUCH
import com.google.android.libraries.accessibility.utils.log.LogUtils
import kotlin.math.abs

/**
 * Moves accessibility focus to the item below or above the focused one for the Vertical navigation
 * reading control. In a list, it stays in the list and scrolls it a page when no item below or
 * above is on screen.
 */
class VerticalNavigator(
  private val pipeline: Pipeline.FeedbackReturner,
  private val focusMonitor: AccessibilityFocusMonitor,
  /** SandFly's package, whose windows are not read ahead; see [WindowNodePrefetcher.prefetch]. */
  private val ownPackage: String,
) {
  private val handler = Handler(Looper.getMainLooper())

  /** The move waiting for its list to scroll, or null. */
  private var scrollWait: ScrollWait? = null

  /**
   * A move waiting for [list] to scroll, which was asked to at [startMs] and answered at
   * [deadlineMs] less [SCROLL_WAIT_MS].
   */
  private class ScrollWait(
    val eventId: EventId?,
    val focus: AccessibilityNodeInfoCompat,
    val content: String,
    val focusBefore: Rect,
    val list: AccessibilityNodeInfoCompat,
    val forward: Boolean,
    val startMs: Long,
    val deadlineMs: Long,
  ) {
    val motion = ListMotion()
    /** Whether the list has been seen to move, or the focused item to leave or change. */
    var scrolled = false
    /** The events since [startMs] that cleared nodes of the list's window from the node cache. */
    var clearings = 0
    var clearingsAtLastLook = 0
    var looks = 0
  }

  /** Moves down, or up. Plays the end sound when there is no item to move to. */
  fun move(eventId: EventId?, forward: Boolean) {
    cancel()
    val focus = focusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false)
    if (focus == null) {
      pipeline.returnFeedback(eventId, Feedback.focusTop(INPUT_MODE_TOUCH))
      return
    }
    val list = VerticalNavigation.listOf(focus)
    if (list != null) {
      VerticalNavigation.target(focus, forward, list, ownPackage)?.let {
        focus(eventId, it)
        return
      }
      // Read again, as the node can come from the node cache: where it is decides whether the list
      // has scrolled.
      focus.refresh()
      val content = contentOf(focus)
      val focusBefore = bounds(focus)
      val startMs = SystemClock.uptimeMillis()
      if (scroll(eventId, list, forward)) {
        val wait =
          ScrollWait(
            eventId,
            focus,
            content,
            focusBefore,
            list,
            forward,
            startMs,
            deadlineMs = SystemClock.uptimeMillis() + SCROLL_WAIT_MS,
          )
        scrollWait = wait
        lookAtList(wait)
        return
      }
    }
    // At the end of the list, or outside one: the next item below or above on screen.
    val target = VerticalNavigation.target(focus, forward, ownPackage = ownPackage)
    if (target != null) {
      focus(eventId, target)
    } else {
      pipeline.returnFeedback(eventId, Feedback.sound(R.raw.complete))
    }
  }

  /** Stops a move waiting for a list to scroll, such as when the user touches the screen. */
  fun cancel() {
    handler.removeCallbacksAndMessages(null)
    scrollWait = null
  }

  /** Notes events that clear nodes of the window of the list a move waits for from the node cache. */
  fun onAccessibilityEvent(event: AccessibilityEvent) {
    val wait = scrollWait ?: return
    if (
      event.windowId == wait.list.windowId &&
        event.eventTime >= wait.startMs &&
        WindowNodePrefetcher.clearsCachedNodes(event.eventType, event.contentChangeTypes)
    ) {
      wait.clearings++
    }
  }

  /**
   * Looks at the list of [wait] every [LOOK_MS] until it has stopped scrolling, then moves; at the
   * latest after [SCROLL_WAIT_MS]. Lists that scroll at once, or animate briefly, stop well before.
   * A list has stopped when the focused item, or the list's middle item once the focused one has
   * left the screen, is where it was at the last look. The target is found from where the items
   * are, so only then, and only when an event since the last look has cleared the list's nodes from
   * Android's node cache: nodes read while it moved would still be there.
   */
  private fun lookAtList(wait: ScrollWait) {
    if (scrollWait !== wait) return
    val now = SystemClock.uptimeMillis()
    var stopped = false
    if (now < wait.deadlineMs) {
      wait.looks++
      val cleared = wait.clearings > wait.clearingsAtLastLook
      wait.clearingsAtLastLook = wait.clearings
      val focus = wait.focus
      val shown = focus.refresh() && focus.isVisibleToUser
      val focusNow = if (shown) bounds(focus) else null
      val sameContent = shown && contentOf(focus) == wait.content
      if (VerticalNavigation.hasScrolled(shown, sameContent, wait.focusBefore, focusNow)) {
        wait.scrolled = true
      }
      stopped =
        if (focusNow != null) {
          wait.motion.look(focus, focusNow)
        } else {
          val child = middleChild(wait.list)
          wait.motion.look(child, child?.let { bounds(it) } ?: Rect())
        }
      if (!VerticalNavigation.isScrollDone(wait.scrolled, stopped, cleared)) {
        handler.postDelayed({ lookAtList(wait) }, minOf(LOOK_MS, wait.deadlineMs - now))
        return
      }
    }
    scrollWait = null
    LogUtils.d(
      TAG,
      "List scrolled, moving after %d ms, %d looks, %s",
      now - wait.startMs,
      wait.looks,
      if (stopped) "list stopped" else "time limit",
    )
    moveAfterScroll(wait.eventId, wait.focus, wait.content, wait.list, wait.forward)
  }

  /** The middle child of [list], read from the app, or null. */
  private fun middleChild(list: AccessibilityNodeInfoCompat): AccessibilityNodeInfoCompat? {
    if (!list.refresh()) return null
    val count = list.childCount
    if (count == 0) return null
    val child = list.getChild(count / 2) ?: return null
    // The child can come from the node cache, which doesn't have where it is now.
    return if (child.refresh()) child else null
  }

  private fun scroll(eventId: EventId?, list: AccessibilityNodeInfoCompat, forward: Boolean): Boolean {
    val action =
      if (forward) AccessibilityNodeInfoCompat.ACTION_SCROLL_FORWARD
      else AccessibilityNodeInfoCompat.ACTION_SCROLL_BACKWARD
    return AccessibilityNodeInfoUtils.supportsAction(list, action) &&
      pipeline.returnFeedback(
        eventId,
        // SandFly's own scroll, so focus doesn't follow it as it would the user's scrolling.
        Feedback.scroll(
          list,
          ScrollActionRecord.ACTION_AUTO_SCROLL,
          action,
          SCROLL_SOURCE,
          ScrollTimeout.SCROLL_TIMEOUT_SHORT,
          /* autoScrollAttempt= */ 0,
        ),
      )
  }

  private fun moveAfterScroll(
    eventId: EventId?,
    focus: AccessibilityNodeInfoCompat,
    content: String,
    list: AccessibilityNodeInfoCompat,
    forward: Boolean,
  ) {
    if (!list.refresh()) {
      pipeline.returnFeedback(eventId, Feedback.sound(R.raw.complete))
      return
    }
    // Lists reuse the views of items scrolled away for new ones, so the focused node may now show
    // another item. If it still shows the focused one, the item below or above it is the target;
    // otherwise, the list's first or last row, which follows the focused item.
    val stillShown = focus.refresh() && focus.isVisibleToUser && contentOf(focus) == content
    val target =
      if (stillShown) VerticalNavigation.target(focus, forward, list, ownPackage)
      else VerticalNavigation.edgeRow(list, first = forward, ownPackage)
    if (target != null) {
      focus(eventId, target)
    } else {
      pipeline.returnFeedback(eventId, Feedback.sound(R.raw.complete))
    }
  }

  /**
   * Focuses [target], first scrolling it wholly into view when part of it is off screen, as a swipe
   * does: parts that are off screen aren't spoken, so a row half under a toolbar would be read
   * without its title.
   */
  private fun focus(eventId: EventId?, target: AccessibilityNodeInfoCompat) {
    val list = VerticalNavigation.listOf(target)
    if (list != null &&
        hasPartOffScreen(target) &&
        // Recorded as SandFly's own scroll, so it isn't taken for the user's and focus stays.
        pipeline.returnFeedback(eventId, Feedback.scrollEnsureOnScreen(list, target))
    ) {
      lookAtTarget(eventId, target, SystemClock.uptimeMillis() + SHOW_ON_SCREEN_WAIT_MS)
      return
    }
    focusNow(eventId, target)
  }

  /**
   * Focuses [target] once it is wholly on screen, looking every [LOOK_MS]; at [deadlineMs], focuses
   * it if it is on screen at all, and otherwise plays the end sound.
   */
  private fun lookAtTarget(eventId: EventId?, target: AccessibilityNodeInfoCompat, deadlineMs: Long) {
    handler.postDelayed(
      {
        val shown = target.refresh() && target.isVisibleToUser
        val now = SystemClock.uptimeMillis()
        when {
          shown && (!hasPartOffScreen(target) || now >= deadlineMs) -> focusNow(eventId, target)
          now >= deadlineMs -> pipeline.returnFeedback(eventId, Feedback.sound(R.raw.complete))
          else -> lookAtTarget(eventId, target, deadlineMs)
        }
      },
      maxOf(0L, minOf(LOOK_MS, deadlineMs - SystemClock.uptimeMillis())),
    )
  }

  private fun focusNow(eventId: EventId?, target: AccessibilityNodeInfoCompat) {
    pipeline.returnFeedback(
      eventId,
      Feedback.focus(
        target,
        FocusActionInfo.builder().setSourceAction(FocusActionInfo.LOGICAL_NAVIGATION).build(),
      ),
    )
  }

  /** Whether the screen cuts off part of [node]: it is shown smaller than it is laid out. */
  private fun hasPartOffScreen(node: AccessibilityNodeInfoCompat): Boolean {
    val onScreen = Rect().also { node.getBoundsInScreen(it) }
    val laidOut = Rect().also { node.getBoundsInParent(it) }
    return onScreen.height() < laidOut.height() || onScreen.width() < laidOut.width()
  }

  private fun contentOf(node: AccessibilityNodeInfoCompat): String =
    TextUtils.concat(node.text ?: "", "\n", node.contentDescription ?: "").toString()

  private fun bounds(node: AccessibilityNodeInfoCompat): Rect =
    Rect().also { node.getBoundsInScreen(it) }

  private companion object {
    const val TAG = "VerticalNavigation"

    const val SCROLL_SOURCE = "VERTICAL_NAVIGATION"

    /** The longest wait for a list to scroll a page and lay it out. */
    const val SCROLL_WAIT_MS = 300L

    /** The longest wait for a list to bring an item wholly into view. */
    const val SHOW_ON_SCREEN_WAIT_MS = 150L

    /**
     * The time between looks at a scrolling list: two frames at 60 Hz. A list that is still
     * animating has moved by the next look.
     */
    const val LOOK_MS = 32L
  }
}

/**
 * Tells when a list has stopped moving: an item in it is where it was at the last look.
 */
internal class ListMotion {
  private var lastItem: Any? = null
  private val lastBounds = Rect()

  /**
   * Notes that [item], or no item, is at [bounds] now. Returns whether it is the item of the last
   * look and still at the same place.
   */
  fun look(item: Any?, bounds: Rect): Boolean {
    val same = item != null && item == lastItem && bounds == lastBounds
    lastItem = item
    lastBounds.set(bounds)
    return same
  }
}

/**
 * Finds the item below or above the focused one for the Vertical navigation reading control, which
 * leaves out the other items of the same row, such as the buttons beside a video's title or a
 * file's name.
 */
object VerticalNavigation {

  /**
   * Returns the item of the row below or above [focus] that is in its column, or null when there is
   * none on screen. The row below starts with the first item after [focus], in reading order, whose
   * middle is below [focus]. With [within], only items in it are found. With [ownPackage], the
   * nodes are first read from the app on several threads; see [WindowNodePrefetcher.prefetch].
   */
  @JvmStatic
  @JvmOverloads
  fun target(
    focus: AccessibilityNodeInfoCompat,
    forward: Boolean,
    within: AccessibilityNodeInfoCompat? = null,
    ownPackage: String? = null,
  ): AccessibilityNodeInfoCompat? {
    val root = within ?: AccessibilityNodeInfoUtils.getRoot(focus) ?: return null
    val strategy = strategy(root, ownPackage)
    val focusable = focusable(strategy)
    val from = bounds(focus)
    val direction =
      if (forward) TraversalStrategy.SEARCH_FOCUS_FORWARD
      else TraversalStrategy.SEARCH_FOCUS_BACKWARD
    val found =
      TraversalStrategyUtils.searchFocus(
        strategy,
        focus,
        direction,
        filter {
          focusable?.accept(it) == true &&
            isOnOtherRow(bounds(it), from, forward) &&
            // Going up reaches a card before the button in it that has focus.
            !AccessibilityNodeInfoUtils.hasAncestor(focus, it)
        },
      ) ?: return null
    val target = wholeItem(found, root, focus, focusable) { isOnOtherRow(bounds(it), from, forward) }
    // Going up reaches the end of the row first.
    val start = rowStart(strategy, focusable, target, root)
    val row = rowItems(strategy, focusable, start, root)
    return row[columnItem(row.map { bounds(it) }, from)]
  }

  /** Returns the items of the row that starts with [start], in reading order. */
  private fun rowItems(
    strategy: OrderedTraversalStrategy,
    focusable: Filter<AccessibilityNodeInfoCompat>?,
    start: AccessibilityNodeInfoCompat,
    root: AccessibilityNodeInfoCompat,
  ): List<AccessibilityNodeInfoCompat> {
    val row = bounds(start)
    val items = mutableListOf(start)
    while (items.size < MAX_ROW_ITEMS) {
      val last = items.last()
      val after =
        TraversalStrategyUtils.searchFocus(
          strategy,
          last,
          TraversalStrategy.SEARCH_FOCUS_FORWARD,
          filter { focusable?.accept(it) == true },
        ) ?: break
      val item = wholeItem(after, root, last, focusable)
      if (item == last || item in items || !isOnSameRow(bounds(item), row)) break
      items.add(item)
    }
    return items
  }

  /**
   * Returns the index of the item of a row, laid out in [items], that is in the column of the item
   * laid out in [from]: the first one beside or under it, such as the key below on a keypad, or
   * otherwise the one nearest to it from side to side. An item as wide as the row, or a row's first
   * item, gets the start of the row.
   */
  @JvmStatic
  fun columnItem(items: List<Rect>, from: Rect): Int {
    val overlapping = items.indexOfFirst { it.left < from.right && it.right > from.left }
    if (overlapping >= 0) return overlapping
    return items.indices.minBy { abs(items[it].centerX() - from.centerX()) }
  }

  /**
   * The item that [node] is part of: its outermost ancestor below [root] that can be focused too,
   * other than one holding [focus]. Going up reaches a row's parts, such as a setting's summary,
   * before the row itself, which is what going down focuses.
   */
  private fun wholeItem(
    node: AccessibilityNodeInfoCompat,
    root: AccessibilityNodeInfoCompat,
    focus: AccessibilityNodeInfoCompat,
    focusable: Filter<AccessibilityNodeInfoCompat>?,
    fits: (AccessibilityNodeInfoCompat) -> Boolean = { true },
  ): AccessibilityNodeInfoCompat {
    // In web content every container can be focused, so climbing would reach the whole page.
    if (WebInterfaceUtils.supportsWebActions(node)) return node
    var item = node
    var ancestor = node.parent
    while (ancestor != null && ancestor != root) {
      if (ancestor == focus || AccessibilityNodeInfoUtils.hasAncestor(focus, ancestor)) break
      if (focusable?.accept(ancestor) == true && fits(ancestor)) item = ancestor
      ancestor = ancestor.parent
    }
    return item
  }

  /** Returns the start of the first or last row of [list] on screen. */
  @JvmStatic
  @JvmOverloads
  fun edgeRow(
    list: AccessibilityNodeInfoCompat,
    first: Boolean,
    ownPackage: String? = null,
  ): AccessibilityNodeInfoCompat? {
    val strategy = strategy(list, ownPackage)
    val focusable = focusable(strategy)
    val direction =
      if (first) TraversalStrategy.SEARCH_FOCUS_FORWARD
      else TraversalStrategy.SEARCH_FOCUS_BACKWARD
    val edge =
      TraversalStrategyUtils.findFirstFocusInNodeTree(
        strategy,
        list,
        direction,
        filter { focusable?.accept(it) == true },
      ) ?: return null
    // Nothing in the list has focus, so the list itself is the node to stay out of.
    val item = wholeItem(edge, list, list, focusable)
    return if (first) item else rowStart(strategy, focusable, item, list)
  }

  /**
   * Returns the nearest ancestor of [node] that scrolls up and down, or null. Rows that scroll
   * sideways, such as a carousel in a list, and pagers are passed over.
   */
  @JvmStatic
  fun listOf(node: AccessibilityNodeInfoCompat): AccessibilityNodeInfoCompat? =
    AccessibilityNodeInfoUtils.getMatchingAncestor(node, filter { scrollsVertically(it) })

  /** Whether [node] is shown and scrolls up and down, unlike a slider, a pager or a carousel. */
  @JvmStatic
  fun scrollsVertically(node: AccessibilityNodeInfoCompat): Boolean {
    if (!node.isVisibleToUser || !AccessibilityNodeInfoUtils.isScrollable(node)) return false
    when (Role.getRole(node)) {
      Role.ROLE_SEEK_CONTROL,
      Role.ROLE_HORIZONTAL_SCROLL_VIEW,
      Role.ROLE_PAGER -> return false
    }
    val actions = node.actionList
    val vertical =
      actions.contains(AccessibilityActionCompat.ACTION_SCROLL_DOWN) ||
        actions.contains(AccessibilityActionCompat.ACTION_SCROLL_UP)
    val sideways =
      actions.contains(AccessibilityActionCompat.ACTION_SCROLL_LEFT) ||
        actions.contains(AccessibilityActionCompat.ACTION_SCROLL_RIGHT)
    if (vertical) return true
    if (sideways) return false
    // A list of one row, such as a horizontal RecyclerView.
    val info = node.collectionInfo
    return info == null || info.rowCount != 1 || info.columnCount <= 1
  }

  private fun rowStart(
    strategy: OrderedTraversalStrategy,
    focusable: Filter<AccessibilityNodeInfoCompat>?,
    target: AccessibilityNodeInfoCompat,
    root: AccessibilityNodeInfoCompat,
  ): AccessibilityNodeInfoCompat {
    val row = bounds(target)
    var start: AccessibilityNodeInfoCompat = target
    while (true) {
      val before =
        TraversalStrategyUtils.searchFocus(
          strategy,
          start,
          TraversalStrategy.SEARCH_FOCUS_BACKWARD,
          filter { focusable?.accept(it) == true },
        ) ?: break
      val item = wholeItem(before, root, start, focusable)
      if (item == start || !isOnSameRow(bounds(item), row)) break
      start = item
    }
    return start
  }

  /** The most items of a row looked at, for a row that doesn't end, such as a broken layout. */
  private const val MAX_ROW_ITEMS = 50

  /**
   * The reading order below [root]. Building it asks the app for one node at a time, and a list
   * that has just scrolled has none of its nodes in Android's node cache, so with [ownPackage] they
   * are read first on several threads, as for a swipe.
   */
  private fun strategy(root: AccessibilityNodeInfoCompat, ownPackage: String?): OrderedTraversalStrategy {
    if (ownPackage != null) {
      WindowNodePrefetcher.prefetch(root, ownPackage)
    }
    return OrderedTraversalStrategy(
      root,
      /* includeChildrenOfNodesWithWebActions= */ true,
      /* makeFabFirst= */ false,
    )
  }

  private fun focusable(strategy: OrderedTraversalStrategy): Filter<AccessibilityNodeInfoCompat>? =
    NavigationTarget.createNodeFilter(NavigationTarget.TARGET_DEFAULT, strategy.speakingNodesCache)

  /**
   * Whether an item with [bounds] is below [from], going [forward], or above it: its middle is past
   * the edge of [from].
   */
  @JvmStatic
  fun isOnOtherRow(bounds: Rect, from: Rect, forward: Boolean): Boolean =
    if (forward) bounds.centerY() >= from.bottom else bounds.centerY() <= from.top

  /**
   * Whether a list has scrolled since a move asked it to: the focused item, laid out in [before]
   * then, is no longer [shown], no longer shows [sameContent], or is laid out [now] somewhere else.
   */
  @JvmStatic
  fun hasScrolled(shown: Boolean, sameContent: Boolean, before: Rect, now: Rect?): Boolean =
    !shown || !sameContent || before != now

  /**
   * Whether a move waiting for its list to scroll finds its target now: the list has [scrolled],
   * has [stopped] since the last look, and an event since the last look has [cleared] its nodes
   * from the node cache.
   */
  @JvmStatic
  fun isScrollDone(scrolled: Boolean, stopped: Boolean, cleared: Boolean): Boolean =
    scrolled && stopped && cleared

  /** Whether an item with [bounds] is in the row of the item with [row]: its middle is within it. */
  @JvmStatic
  fun isOnSameRow(bounds: Rect, row: Rect): Boolean =
    bounds.centerY() > row.top && bounds.centerY() < row.bottom

  private fun bounds(node: AccessibilityNodeInfoCompat): Rect =
    Rect().also { node.getBoundsInScreen(it) }

  private fun filter(accept: (AccessibilityNodeInfoCompat) -> Boolean) =
    object : Filter<AccessibilityNodeInfoCompat>() {
      override fun accept(node: AccessibilityNodeInfoCompat?): Boolean =
        node != null && accept(node)
    }
}
