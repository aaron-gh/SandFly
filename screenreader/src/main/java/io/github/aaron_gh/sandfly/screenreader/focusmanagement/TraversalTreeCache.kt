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

package io.github.aaron_gh.sandfly.screenreader.focusmanagement

import android.annotation.SuppressLint
import android.graphics.Rect
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import androidx.annotation.VisibleForTesting
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils
import io.github.aaron_gh.sandfly.utils.AccessibilityWindowInfoUtils
import io.github.aaron_gh.sandfly.utils.NodeFocusCache
import io.github.aaron_gh.sandfly.utils.NodeOverrides
import io.github.aaron_gh.sandfly.utils.traversal.OrderedTraversalStrategy
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.abs

/**
 * Keeps the reading order of the window that the user last swiped in, so that swiping through a
 * screen that has not changed does not ask the app for every node again. Any event that can change
 * that window throws the order away, the same way the framework's own node cache is kept current.
 *
 * Filter logcat by the "SandFlyTreeCache" tag in debug builds to see how often the order is reused.
 */
object TraversalTreeCache {
  private const val TAG = "SandFlyTreeCache"
  private const val LOCAL_TAG = "SandFlyLocalOrder"

  /** Events that never change the nodes or their order. */
  internal const val IGNORED_EVENT_TYPES =
    AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED or
      AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUS_CLEARED or
      AccessibilityEvent.TYPE_VIEW_HOVER_ENTER or
      AccessibilityEvent.TYPE_VIEW_HOVER_EXIT or
      AccessibilityEvent.TYPE_TOUCH_EXPLORATION_GESTURE_START or
      AccessibilityEvent.TYPE_TOUCH_EXPLORATION_GESTURE_END or
      AccessibilityEvent.TYPE_TOUCH_INTERACTION_START or
      AccessibilityEvent.TYPE_TOUCH_INTERACTION_END or
      AccessibilityEvent.TYPE_GESTURE_DETECTION_START or
      AccessibilityEvent.TYPE_GESTURE_DETECTION_END or
      AccessibilityEvent.TYPE_ANNOUNCEMENT or
      AccessibilityEvent.TYPE_SPEECH_STATE_CHANGE or
      AccessibilityEvent.TYPE_VIEW_TEXT_TRAVERSED_AT_MOVEMENT_GRANULARITY or
      AccessibilityEvent.TYPE_ASSIST_READING_CONTEXT or
      AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED

  /**
   * Content changes that leave the nodes and their order as they are, such as a progress bar or a
   * clock that ticks. An app that shows one sends these events all the time, which would otherwise
   * throw the order away before every swipe.
   */
  private const val NON_STRUCTURAL_CHANGES =
    AccessibilityEvent.CONTENT_CHANGE_TYPE_TEXT or
      AccessibilityEvent.CONTENT_CHANGE_TYPE_STATE_DESCRIPTION

  /**
   * Events about a node that change its state at most, such as which item is selected or has input
   * focus, and not which nodes there are or their order. When a click or selection changes more,
   * the app sends a content change or window event for that as well. They are taken as the content
   * changes above are.
   */
  private const val STATE_EVENT_TYPES =
    AccessibilityEvent.TYPE_VIEW_CLICKED or
      AccessibilityEvent.TYPE_VIEW_LONG_CLICKED or
      AccessibilityEvent.TYPE_VIEW_FOCUSED or
      AccessibilityEvent.TYPE_VIEW_SELECTED

  /**
   * Changes of a window that leave its nodes and their order as they are: which window is active or
   * has input or accessibility focus, its title and its layer.
   */
  @SuppressLint("InlinedApi")
  private const val NODE_PRESERVING_WINDOW_CHANGES =
    AccessibilityEvent.WINDOWS_CHANGE_ACTIVE or
      AccessibilityEvent.WINDOWS_CHANGE_FOCUSED or
      AccessibilityEvent.WINDOWS_CHANGE_ACCESSIBILITY_FOCUSED or
      AccessibilityEvent.WINDOWS_CHANGE_TITLE or
      AccessibilityEvent.WINDOWS_CHANGE_LAYER

  /**
   * How long the order is kept after one of those changes. A text change can, rarely, make a node
   * speak that did not before, so the order is not trusted for long after one.
   */
  private const val MAX_AGE_AFTER_TEXT_CHANGE_MS = 1500L

  /** How long a Jetpack Compose window has no event before its order is built in the background. */
  private const val QUIET_MS = 150L

  /** How long after the last navigation in a window its order is built in the background. */
  private const val NAVIGATING_MS = 30_000L

  /** Background builds in a row not used before they stop until the next saved order. */
  private const val MAX_UNUSED_BUILDS = 3

  /** Node actions that only move focus, and so do not change the nodes or their order. */
  internal val FOCUS_ACTIONS =
    setOf(
      AccessibilityNodeInfoCompat.ACTION_ACCESSIBILITY_FOCUS,
      AccessibilityNodeInfoCompat.ACTION_CLEAR_ACCESSIBILITY_FOCUS,
      AccessibilityNodeInfoCompat.ACTION_FOCUS,
      AccessibilityNodeInfoCompat.ACTION_CLEAR_FOCUS,
    )

  /**
   * Showing a node on screen only scrolls when the node is near the edge, which on a round watch
   * screen is nearly every swipe, and a scroll sends its own event, which throws the order away if
   * it arrives. Throwing it away for the action as well rebuilt the order on every swipe there.
   */
  private val SHOW_ON_SCREEN = AccessibilityNodeInfoCompat.AccessibilityActionCompat.ACTION_SHOW_ON_SCREEN.id

  /**
   * Node actions that move a text cursor or selection, not nodes. A change they make to the text
   * or the nodes arrives as its own event. Throwing the order away for them rebuilt it on the first
   * swipe after every move by character, word or paragraph.
   */
  private val CURSOR_ACTIONS =
    setOf(
      AccessibilityNodeInfoCompat.ACTION_NEXT_AT_MOVEMENT_GRANULARITY,
      AccessibilityNodeInfoCompat.ACTION_PREVIOUS_AT_MOVEMENT_GRANULARITY,
      AccessibilityNodeInfoCompat.ACTION_SET_SELECTION,
    )

  private const val NO_WINDOW_ID = -1

  private var root: AccessibilityNodeInfoCompat? = null
  private var strategy: OrderedTraversalStrategy? = null

  /**
   * Whether [root] was read from its window for the saved order, rather than kept from an earlier
   * navigation; see [isReadForOrder].
   */
  private var rootReadForOrder = true
  private var lastClearReason = "start"
  private var firstIgnoredChangeTime = 0L
  private var hits = 0
  private var misses = 0

  /** The window whose incomplete order was last read again, until an event changes that window. */
  private var rereadWindowId = NO_WINDOW_ID

  /**
   * The root of a window where navigation can work out the next item around the focused node; see
   * [LocalTraversalOrder]. Either the window's order was last built there and every node in it that
   * set its own place moved next to a sibling, or no order has been built there since the window
   * showed its screen and the root was read from the window ([localRootUnbuilt]). Kept when the
   * order is thrown away, until the window shows another screen.
   */
  private var localRoot: AccessibilityNodeInfoCompat? = null

  /** Whether [localRoot] was read from its window rather than kept from a whole order of it. */
  private var localRootUnbuilt = false

  /**
   * Whether an event or node action that can change the nodes of the window of [localRoot] has come
   * since [localRoot] was read. A node lists the children it had when it was read, so a root kept
   * from before such a change leaves out what the app has shown since, such as a button or another
   * screen in the same window without a window state event; see [currentRoot].
   */
  private var localRootChanged = false

  /**
   * The window where navigation always uses the whole order, until it shows another screen: its
   * last whole order had a node that set its place other than next to a sibling, or
   * [LocalTraversalOrder] found Jetpack Compose content there ([wholeOrderForCompose]). Compose sets
   * the reading order of its nodes with traversal before and after across the whole window.
   */
  private var wholeOrderWindowId = NO_WINDOW_ID
  private var wholeOrderForCompose = false

  /**
   * The nodes last read around a focused node while no order was saved, see [LocalTraversalOrder].
   * They are held as the saved order's nodes are, until an event changes their window; see
   * [holds].
   */
  private var localTree: LocalTraversalOrder.Tree? = null
  private var localTreeWindowId = NO_WINDOW_ID

  /** Whether a text or state in the window of [localTree] has changed since it was read. */
  private var localTreeChanged = false

  /**
   * The pivot from which a swipe prediction's [LocalTraversalOrder] last went over its time or
   * node limit, and the search direction, or 0 when that was in finding the pivot in the order.
   * Kept until a structural event in the pivot's window or the next navigation; see
   * [takeLocalOverLimit].
   */
  private var overLimitPivot: AccessibilityNodeInfoCompat? = null
  private var overLimitDirection = 0

  /**
   * Changed by every event that can change the window being built in the background and by every
   * order saved or thrown away, see [startBackgroundBuild]. Written on the main thread only.
   */
  private val generation = AtomicInteger()

  /**
   * The root of the window marked by [useWholeOrderForCompose], whose whole order is built on a
   * background thread once the window has been quiet for [QUIET_MS] after its order was thrown
   * away, so that a swipe there finds it saved; see [startBackgroundBuild].
   */
  private var composeRoot: AccessibilityNodeInfoCompat? = null

  /** The package of the screen reader, set while it runs: background builds are made only then. */
  private var ownPackage: String? = null

  private val mainHandler by lazy { Handler(Looper.getMainLooper()) }
  private val backgroundBuildStarter = Runnable { startBackgroundBuild() }
  private var backgroundExecutor: ExecutorService? = null

  /** Reads the current root of the same window on the background thread. */
  @VisibleForTesting
  internal var readRootForBackground: (AccessibilityNodeInfoCompat) -> AccessibilityNodeInfoCompat? =
    { AccessibilityWindowInfoUtils.getRoot(AccessibilityNodeInfoUtils.getWindow(it)) }

  /** Makes the background thread; replaced in tests. */
  @VisibleForTesting
  internal var newBackgroundExecutor: () -> ExecutorService = {
    Executors.newSingleThreadExecutor { runnable ->
      Thread(runnable, "SandFlyOrderBuild").apply { isDaemon = true }
    }
  }
  private var backgroundBuilding = false

  /** Background builds in a row that were not used, because the window changed meanwhile. */
  private var unusedBackgroundBuilds = 0

  /** When navigation last started in [lastPivotWindowId], by [SystemClock.uptimeMillis]. */
  private var lastPivotTime = 0L

  /** Where the last navigation started, so a removed node does not send the user to the top. */
  private var lastPivotTop = Int.MIN_VALUE
  private var lastPivotWindowId = NO_WINDOW_ID

  /** The sum of scroll deltas when [lastPivotTop] was read, to follow the place as lists scroll. */
  private var lastPivotDeltaSum = 0

  /**
   * Set when scrolling ahead moved the focused item off screen: its bounds and its list's before
   * the page, the sum of scroll deltas then (see
   * [FocusProcessorForLogicalNavigation.scrollDeltaSumY]) and which way the page went. The next
   * navigation goes on from the item next to it.
   */
  private var scrolledAwayBounds: Rect? = null
  private val scrolledAwayListBounds = Rect()
  private var scrolledAwayDeltaSum = 0
  private var scrolledAwayForward = true

  /** Returns the saved order of [root] if it has one and it contains [pivot]. */
  @JvmStatic
  fun get(
    root: AccessibilityNodeInfoCompat,
    pivot: AccessibilityNodeInfoCompat,
  ): OrderedTraversalStrategy? {
    rememberPivot(pivot)
    if (
      firstIgnoredChangeTime != 0L &&
        SystemClock.uptimeMillis() - firstIgnoredChangeTime > MAX_AGE_AFTER_TEXT_CHANGE_MS
    ) {
      clear("text changes")
    }
    val saved = strategy
    val result = saved?.takeIf { root == this.root && it.containsNode(pivot) }
    if (LogUtils.shouldLog(Log.DEBUG)) {
      if (result != null) {
        hits++
        Log.d(TAG, "Reused order ($hits reused, $misses built)")
      } else {
        misses++
        val reason =
          when {
            saved == null -> "cleared by $lastClearReason"
            root != this.root -> "different window"
            else -> "focused node not in order"
          }
        Log.d(TAG, "Building order, $reason ($hits reused, $misses built)")
      }
    }
    return result
  }

  /**
   * Whether the saved order holds [node]. Nothing that could remove a node from the window has
   * happened since the order was saved, so the node is still there.
   */
  @JvmStatic
  fun holds(node: AccessibilityNodeInfoCompat): Boolean =
    strategy?.containsNode(node) == true || localTree?.holds(node) == true

  /**
   * Whether the saved order holds [node] as the app has it now: nothing in its window has changed
   * since the order was read from the app, not even a text or state, so the node needs no second
   * read.
   */
  @JvmStatic
  fun holdsCurrent(node: AccessibilityNodeInfoCompat): Boolean =
    (firstIgnoredChangeTime == 0L && strategy?.containsNode(node) == true) ||
      (!localTreeChanged && localTree?.holds(node) == true)

  /**
   * The root of the window that [node] is in, if the saved order holds [node]: the root the order
   * was read from, as nothing that could change the window has happened since. Asking the window
   * for its root instead always waits for the app, because Android never answers that from its
   * node cache.
   */
  @JvmStatic
  fun rootFor(node: AccessibilityNodeInfoCompat): AccessibilityNodeInfoCompat? =
    root?.takeIf { it.windowId == node.windowId && strategy?.containsNode(node) == true }

  /**
   * Remembers where a navigation started. When the focused node is later removed — an app
   * re-laying-out its content, such as a blocked ad slot collapsing, does this — navigation carries
   * on from the node nearest this place instead of falling back to the top of the window.
   */
  @JvmStatic
  fun rememberPivot(pivot: AccessibilityNodeInfoCompat) {
    val bounds = Rect()
    pivot.getBoundsInScreen(bounds)
    lastPivotTop = bounds.top
    lastPivotWindowId = pivot.windowId
    lastPivotTime = SystemClock.uptimeMillis()
    lastPivotDeltaSum = FocusProcessorForLogicalNavigation.scrollDeltaSumY()
    scrolledAwayBounds = null
  }

  /**
   * Records that scrolling ahead moved the focused node of window [windowId] off screen. It was at
   * [bounds] in a list at [listBounds] when the sum of scroll deltas was [deltaSum], and the page
   * went [forward] or back.
   */
  @JvmStatic
  fun rememberScrolledAway(
    windowId: Int,
    bounds: Rect,
    listBounds: Rect,
    deltaSum: Int,
    forward: Boolean,
  ) {
    lastPivotWindowId = windowId
    scrolledAwayBounds = Rect(bounds)
    scrolledAwayListBounds.set(listBounds)
    scrolledAwayDeltaSum = deltaSum
    scrolledAwayForward = forward
  }

  /** Forgets the item that scrolling ahead moved off screen, once something else has focus. */
  @JvmStatic
  fun forgetScrolledAway() {
    scrolledAwayBounds = null
  }

  /**
   * Whether scrolling ahead moved the focused node of window [windowId] off screen and nothing has
   * had focus since: the next navigation goes on from it, so focus isn't put elsewhere meanwhile.
   */
  @JvmStatic
  fun continuesAfterScrolledAway(windowId: Int): Boolean =
    scrolledAwayBounds != null && windowId == lastPivotWindowId

  /**
   * Where the next item comes after a node at [top] to [bottom] has scrolled [shift] px up off
   * screen ([shift] is negative for a scroll down): the top of the item after it, going [forward],
   * or the bottom of the item before it.
   */
  @JvmStatic
  fun placeAfterScroll(top: Int, bottom: Int, shift: Int, forward: Boolean): Int =
    if (forward) bottom - shift else top - shift

  /**
   * How far an item at [item] in a list at [list] scrolled off it, given [shift] from the list's
   * scroll deltas: at least far enough to leave the list, as the deltas of some lists, such as
   * Compose lazy lists, aren't in pixels.
   */
  @JvmStatic
  fun shiftOffList(shift: Int, item: Rect, list: Rect, forward: Boolean): Int =
    if (list.isEmpty) {
      shift
    } else if (forward) {
      maxOf(shift, item.bottom - list.top)
    } else {
      minOf(shift, item.top - list.bottom)
    }

  /**
   * The node to search on from when the focused node has been removed: the last node above the
   * place the last navigation started, so a swipe forward lands on whatever now occupies that
   * place, rather than on the top of the page. Falls back to the first node when the removal was
   * above everything. Null when nothing was remembered, or the window has changed. After scrolling
   * ahead moved the focused item off its list, the search goes on from next to the list's item
   * beside the place it went from (see [itemAfterScrolledAway]).
   *
   * The content change that removes a node usually throws the saved order away as well — an ad slot
   * collapsing sends a content change of the undefined type, which is structural here — so a fresh
   * order is built when there is none. That build is on the swiping thread, so the window's nodes
   * are read first in one request, as a swipe reads them before building its order: read one at a
   * time, they took about a quarter of a second in a banking app's list, whose content changes
   * can take the focused item away between swipes.
   */
  @JvmStatic
  @JvmOverloads
  fun pivotAfterRemoval(
    root: AccessibilityNodeInfoCompat,
    forward: Boolean = true,
    lost: AccessibilityNodeInfoCompat? = null,
    previousItem: Boolean = false,
  ): AccessibilityNodeInfoCompat? {
    if (lastPivotWindowId == NO_WINDOW_ID || root.windowId != lastPivotWindowId) {
      return null
    }
    val order =
      strategy?.takeIf { root == this.root }
        ?: runCatching {
            ownPackage?.let { WindowNodePrefetcher.prefetchWindow(root, it) }
            OrderedTraversalStrategy(root)
          }
          .getOrNull()
        ?: return null
    val bounds = Rect()
    val away = scrolledAwayBounds
    if (away != null) {
      val shift =
        shiftOffList(
          FocusProcessorForLogicalNavigation.scrollDeltaSumY() - scrolledAwayDeltaSum,
          away,
          scrolledAwayListBounds,
          scrolledAwayForward,
        )
      val place = placeAfterScroll(away.top, away.bottom, shift, scrolledAwayForward)
      val nodes = order.dumpTree().filter { it.windowId == lastPivotWindowId }
      val target =
        itemAfterScrolledAway(
          nodes.map { node -> Rect().also { node.getBoundsInScreen(it) } },
          nodes.map { node ->
            node.isVisibleToUser &&
              AccessibilityNodeInfoUtils.shouldFocusNode(node, order.speakingNodesCache)
          },
          scrolledAwayListBounds,
          place,
          scrolledAwayForward,
        )
      if (target >= 0) {
        // The swipe searches on from the node next to the item in the order, so it lands on the
        // item; past either end of the order, it searches from the window's root.
        return nodes.getOrNull(if (scrolledAwayForward) target - 1 else target + 1)
      }
      if (!scrolledAwayForward) {
        // The item before the one scrolled away ends at the place; a swipe back from the first
        // node below it lands there.
        for (node in order.dumpTree()) {
          if (node.windowId != lastPivotWindowId) {
            continue
          }
          node.getBoundsInScreen(bounds)
          if (bounds.top >= place) {
            return node
          }
        }
        return null
      }
      return lastNodeAbove(order, place, bounds)
    }
    return nodeNearPlace(
      order,
      placeAfterScrolls(lastPivotTop, FocusProcessorForLogicalNavigation.scrollDeltaSumY() - lastPivotDeltaSum),
      bounds,
      forward,
      lost,
      previousItem,
    )
  }

  /** How far below the place a node drawn again for the lost one can start. */
  private const val SAME_PLACE_SLACK_PX = 4

  /**
   * The node to search on from for lost focus that was at [place]: the node drawn again for [lost]
   * at the place, if any; going [forward], the last node above the place, so the search lands on
   * what now occupies it; going back, the first node at the place, so the search lands on the item
   * before it. Nodes off screen, such as a pager's neighbour page, don't count.
   */
  private fun nodeNearPlace(
    order: OrderedTraversalStrategy,
    place: Int,
    bounds: Rect,
    forward: Boolean,
    lost: AccessibilityNodeInfoCompat?,
    previousItem: Boolean,
  ): AccessibilityNodeInfoCompat? {
    val lostLabel = lost?.let { it.contentDescription?.toString() ?: it.text?.toString() }
    var above: AccessibilityNodeInfoCompat? = null
    var atPlace: AccessibilityNodeInfoCompat? = null
    var listAtTop: AccessibilityNodeInfoCompat? = null
    for (node in order.dumpTree()) {
      if (node.windowId != lastPivotWindowId || !node.isVisibleToUser) {
        continue
      }
      node.getBoundsInScreen(bounds)
      if (bounds.top < place) {
        if (atPlace == null) {
          above = node
        }
        continue
      }
      if (bounds.top > place + SAME_PLACE_SLACK_PX) {
        if (atPlace == null) {
          atPlace = node
        }
        break
      }
      if (atPlace == null) {
        atPlace = node
      }
      // When focus disappears but the first row is still there, the row and its list
      // can start at the same pixel. Starting a backward search from the list would
      // jump out of it. A row whose children speak for it has no label to match below.
      if (previousItem && !forward && lost != null && lostLabel.isNullOrEmpty() && bounds.top == place) {
        if (node.isScrollable && AccessibilityNodeInfoUtils.isPlainViewScrollingWithoutAxis(node) &&
          AccessibilityNodeInfoUtils.supportsAction(node, AccessibilityNodeInfoCompat.ACTION_SCROLL_BACKWARD) &&
          AccessibilityNodeInfoUtils.supportsAction(
            node, AccessibilityNodeInfoCompat.AccessibilityActionCompat.ACTION_SCROLL_TO_POSITION.id
          )
        ) {
          listAtTop = node
        } else if (listAtTop != null && node == lost && !node.isScrollable &&
          node.isFocusable && lost.isFocusable && node.childCount > 0 && node.childCount == lost.childCount &&
          !node.isEditable && !node.isPassword && node.packageName == lost.packageName &&
          node.className == lost.className && node.contentDescription.isNullOrEmpty() &&
          node.text.isNullOrEmpty() && bounds == Rect().also { lost.getBoundsInScreen(it) } &&
          AccessibilityNodeInfoUtils.hasAncestor(node, listAtTop)
        ) {
          LogUtils.d(TAG, "Using the same visible row at the top edge of its list.")
          return node
        }
      }
      if (lostLabel != null && lostLabel.isNotEmpty() && node != lost &&
        node.className == lost.className &&
        lostLabel == (node.contentDescription?.toString() ?: node.text?.toString())
      ) {
        return node
      }
    }
    return if (forward) above ?: atPlace else atPlace ?: above
  }

  /** The least shift, in pixels, taken as scroll deltas in pixels rather than Compose's 1 each. */
  private const val MIN_PIXEL_SHIFT = 100

  /**
   * Where a place at [top] is after lists scrolled by [shift] pixels of deltas since it was read:
   * the content moves up as the deltas grow. Deltas too small to be pixels leave it where it was.
   */
  @JvmStatic
  fun placeAfterScrolls(top: Int, shift: Int): Int =
    if (top == Int.MIN_VALUE || abs(shift) < MIN_PIXEL_SHIFT) top else top - shift

  /**
   * The index of the item that a swipe [forward] or back goes to after the focused item scrolled
   * off the list at [list], among nodes at [bounds] in reading order of which [focusable] can take
   * focus: going forward, the item of the list nearest below [place], where the item after the one
   * scrolled away starts; going back, the item nearest above [place], where the item before it
   * ends. Ties go to the first node going forward and the last going back, as a swipe meets them.
   * -1 when no item of the list is there, or the list's bounds aren't known.
   */
  @JvmStatic
  fun itemAfterScrolledAway(
    bounds: List<Rect>,
    focusable: List<Boolean>,
    list: Rect,
    place: Int,
    forward: Boolean,
  ): Int {
    if (list.isEmpty) {
      return -1
    }
    var best = -1
    for (i in bounds.indices) {
      val item = bounds[i]
      if (!focusable[i] || item.isEmpty || !Rect.intersects(item, list)) {
        continue
      }
      if (forward) {
        if (item.top >= place && (best < 0 || item.top < bounds[best].top)) {
          best = i
        }
      } else if (item.bottom <= place && (best < 0 || item.bottom >= bounds[best].bottom)) {
        best = i
      }
    }
    return best
  }

  /** The last node of [order] above [place], or the first node if none is above it. */
  private fun lastNodeAbove(
    order: OrderedTraversalStrategy,
    place: Int,
    bounds: Rect,
  ): AccessibilityNodeInfoCompat? {
    var above: AccessibilityNodeInfoCompat? = null
    for (node in order.dumpTree()) {
      if (node.windowId != lastPivotWindowId) {
        continue
      }
      node.getBoundsInScreen(bounds)
      if (bounds.top >= place) {
        return above ?: node
      }
      above = node
    }
    return above
  }

  /**
   * Saves the order of [root], replacing any saved order. [rootRead] says whether [root] was read
   * from its window for this order, rather than kept from an earlier navigation; see
   * [isReadForOrder].
   */
  @JvmStatic
  @JvmOverloads
  fun put(
    root: AccessibilityNodeInfoCompat,
    strategy: OrderedTraversalStrategy,
    rootRead: Boolean = true,
  ) {
    generation.incrementAndGet()
    this.root = root
    this.strategy = strategy
    rootReadForOrder = rootRead
    firstIgnoredChangeTime = 0L
    localTree = null
    overLimitPivot = null
    val windowId = root.windowId
    if (strategy.movesOnlyAmongSiblings()) {
      localRoot = root
      localRootUnbuilt = false
      localRootChanged = false
      if (wholeOrderWindowId == windowId && !wholeOrderForCompose) {
        wholeOrderWindowId = NO_WINDOW_ID
      }
    } else {
      localRoot = null
      wholeOrderForCompose = wholeOrderForCompose && wholeOrderWindowId == windowId
      wholeOrderWindowId = windowId
    }
    if (wholeOrderForCompose && wholeOrderWindowId == windowId) {
      composeRoot = root
      unusedBackgroundBuilds = 0
    } else if (composeRoot?.windowId != wholeOrderWindowId || !wholeOrderForCompose) {
      composeRoot = null
    }
  }

  /**
   * Whether [order] is the saved order, was built from its window's root as read from the window
   * for it, and no text, state, click or focus change in the window has been let through since. A
   * root kept from an earlier navigation is a copy from then, and Android's node cache, which an
   * order built from it reads, can hold the window as it was then: a launcher shows its apps screen
   * in the window of its home screen without a window change. Reading the root from the window,
   * which also reads nodes below it again, was done for every order before roots were kept, and
   * clicks and focus changes threw the order away.
   */
  @JvmStatic
  fun isReadForOrder(order: TraversalStrategy?): Boolean =
    order != null && order === strategy && rootReadForOrder && firstIgnoredChangeTime == 0L

  /** Whether the root of the saved order was read from its window for it; see [isReadForOrder]. */
  @JvmStatic
  fun savedRootRead(): Boolean = strategy != null && rootReadForOrder

  /**
   * Forgets everything kept about window [windowId]: its saved order, its root and the nodes read
   * around the focus there, so that the next navigation there reads the window again. Used when a
   * move finds nothing after the focused node in an order that was not read from the window for
   * it; see [isReadForOrder].
   */
  @JvmStatic
  fun forgetWindow(windowId: Int) {
    if (localRoot?.windowId == windowId) {
      localRoot = null
      localRootUnbuilt = false
    }
    if (localTreeWindowId == windowId) {
      localTree = null
    }
    if (overLimitPivot?.windowId == windowId) {
      overLimitPivot = null
    }
    if (root?.windowId == windowId) {
      clear(if (LogUtils.shouldLog(Log.DEBUG)) "nothing found after the focus" else "")
    }
  }

  /**
   * The root of the window of [node], if the next item there can be worked out around the focused
   * node: in the last order built of that window, nodes set their own place only next to a sibling,
   * or no order has been built there since the window showed its screen, and the window has shown
   * no other screen since. In a window without an order, the root is read from the window when
   * [readRoot], which waits for the app, and kept; otherwise there is none until a navigation reads
   * it. Never in a window where the whole order is needed, see [wholeOrderWindowId], nor while a
   * script can set the place of nodes in the order, which can move any node in the window.
   */
  @JvmStatic
  @JvmOverloads
  fun localRootFor(
    node: AccessibilityNodeInfoCompat,
    readRoot: Boolean = false,
  ): AccessibilityNodeInfoCompat? {
    val windowId = node.windowId
    if (windowId == NO_WINDOW_ID || windowId == wholeOrderWindowId) {
      return null
    }
    val kept = localRoot?.takeIf { it.windowId == windowId }
    if (kept != null) {
      return kept.takeUnless { localRootUnbuilt && NodeOverrides.ordersNodes() }
    }
    if (!readRoot || NodeOverrides.ordersNodes()) {
      return null
    }
    val root =
      AccessibilityNodeInfoUtils.getRoot(node)?.takeIf { it.windowId == windowId } ?: return null
    localRoot = root
    localRootUnbuilt = true
    localRootChanged = false
    if (LogUtils.shouldLog(Log.DEBUG)) {
      Log.d(LOCAL_TAG, "Window $windowId has no order yet: working out items around the focus")
    }
    return root
  }

  /**
   * [root] as the app has it now, for a whole order to be built from it. The root kept by
   * [localRootFor] is read from the app again first if its window may have changed since it was
   * read: built from the children it listed then, the order left out nodes added since, the focused
   * node among them, so a search from there found nothing and stopped at a false edge, and the
   * order, never holding the focused node, was built again on every swipe. Other roots are returned
   * as they are.
   */
  @JvmStatic
  fun currentRoot(root: AccessibilityNodeInfoCompat): AccessibilityNodeInfoCompat {
    if (root !== localRoot || !localRootChanged) {
      return root
    }
    localRootChanged = false
    // Read again in place, so that the saved order and the nodes read around the focus keep the
    // same root.
    val read = root.refresh()
    if (LogUtils.shouldLog(Log.DEBUG)) {
      Log.d(
        LOCAL_TAG,
        "Kept root of window ${root.windowId} read again: ${if (read) "done" else "failed"}",
      )
    }
    if (!read) {
      // The root can't be read, so the next navigation reads the window's root instead.
      localRoot = null
    }
    return root
  }

  /**
   * Has navigation in the window of [root] use the whole order until the window shows another
   * screen, as [LocalTraversalOrder] found Jetpack Compose content there.
   */
  @JvmStatic
  fun useWholeOrderForCompose(root: AccessibilityNodeInfoCompat) {
    if (wholeOrderWindowId == root.windowId && wholeOrderForCompose) {
      return
    }
    wholeOrderWindowId = root.windowId
    wholeOrderForCompose = true
    composeRoot = root
    unusedBackgroundBuilds = 0
    if (LogUtils.shouldLog(Log.DEBUG)) {
      Log.d(LOCAL_TAG, "Window ${root.windowId} has Jetpack Compose content: whole order only")
    }
  }

  /**
   * Keeps [tree], read around a focused node, so that its nodes count as held, and later navigation
   * carries on with it, until an event changes its window.
   */
  @JvmStatic
  fun putLocal(tree: LocalTraversalOrder.Tree) {
    if (tree !== localTree) {
      localTree = tree
      localTreeWindowId = tree.root.windowId
      localTreeChanged = false
    }
  }

  /** Keeps where a swipe prediction's local order went over its limit; see [overLimitPivot]. */
  @JvmStatic
  fun rememberLocalOverLimit(pivot: AccessibilityNodeInfoCompat, direction: Int) {
    overLimitPivot = pivot
    overLimitDirection = direction
  }

  /**
   * Whether a swipe prediction's local order went over its time or node limit from [pivot] in
   * [direction], with no structural change in the window since, so that a local order from there
   * would read the same nodes again. Forgets it.
   */
  @JvmStatic
  fun takeLocalOverLimit(pivot: AccessibilityNodeInfoCompat, direction: Int): Boolean {
    val overLimit =
      overLimitPivot == pivot && (overLimitDirection == 0 || overLimitDirection == direction)
    overLimitPivot = null
    return overLimit
  }

  /** The nodes kept by [putLocal] for the window of [root], if nothing there has changed since. */
  @JvmStatic
  fun localTreeFor(root: AccessibilityNodeInfoCompat): LocalTraversalOrder.Tree? =
    localTree?.takeIf { !localTreeChanged && !it.broken && it.root == root }

  /**
   * Whether an incomplete order of window [windowId] may be read from the app again with one bulk
   * request now. Allowed once until an event or a node action can have changed that window, so that
   * a window that stays incomplete is not read in bulk on every swipe.
   */
  @JvmStatic
  fun startReread(windowId: Int): Boolean {
    if (windowId == rereadWindowId) {
      return false
    }
    rereadWindowId = windowId
    return true
  }

  /**
   * Lets the whole order of Jetpack Compose windows be built on a background thread while the
   * screen reader of [packageName] runs, until [shutdown].
   */
  @JvmStatic
  fun startBackgroundBuilds(packageName: String) {
    ownPackage = packageName
  }

  /** Stops background builds and their thread, when the screen reader shuts down. */
  @JvmStatic
  fun shutdown() {
    ownPackage = null
    composeRoot = null
    generation.incrementAndGet()
    mainHandler.removeCallbacks(backgroundBuildStarter)
    backgroundExecutor?.shutdownNow()
    backgroundExecutor = null
    backgroundBuilding = false
  }

  /**
   * Builds the whole order of the Jetpack Compose window again once it has had no event for
   * [QUIET_MS], unless it has an order. Called whenever its order is thrown away or it changes
   * without one.
   */
  private fun scheduleBackgroundBuild() {
    val target = composeRoot ?: return
    if (ownPackage == null || (strategy != null && root == target)) {
      return
    }
    mainHandler.removeCallbacks(backgroundBuildStarter)
    mainHandler.postDelayed(backgroundBuildStarter, QUIET_MS)
  }

  private class BackgroundOrder(
    val root: AccessibilityNodeInfoCompat,
    val strategy: OrderedTraversalStrategy,
  )

  /**
   * Builds the whole order of the Jetpack Compose window on one background thread, as a swipe
   * there would on the main thread, and saves it unless an event changed the window or an order
   * was saved or thrown away meanwhile. A swipe never waits for it. Only while the user navigates
   * in that window, and not after [MAX_UNUSED_BUILDS] builds in a row were not used, until the next
   * order is saved, so that a window that changes all the time is not read again and again.
   */
  private fun startBackgroundBuild() {
    val target = composeRoot ?: return
    val packageName = ownPackage ?: return
    val now = SystemClock.uptimeMillis()
    if (
      backgroundBuilding ||
        (strategy != null && root == target) ||
        !wholeOrderForCompose ||
        wholeOrderWindowId != target.windowId ||
        lastPivotWindowId != target.windowId ||
        now - lastPivotTime > NAVIGATING_MS ||
        unusedBackgroundBuilds >= MAX_UNUSED_BUILDS
    ) {
      return
    }
    val started = generation.get()
    // Use the copy to identify the window while the main thread can refresh the saved node.
    val keptRoot = AccessibilityNodeInfoCompat.obtain(target)
    val executor = backgroundExecutor ?: newBackgroundExecutor().also { backgroundExecutor = it }
    backgroundBuilding = true
    try {
      executor.execute {
        val startMs = SystemClock.uptimeMillis()
        val built =
          try {
            // The kept node can describe the screen before a content change in the same window.
            val freshRoot = readRootForBackground(keptRoot)
            if (
              freshRoot != null &&
                freshRoot.windowId == keptRoot.windowId &&
                generation.get() == started
            ) {
              WindowNodePrefetcher.prefetch(freshRoot, packageName)
              BackgroundOrder(
                freshRoot,
                OrderedTraversalStrategy(freshRoot) { generation.get() != started },
              )
            } else {
              null
            }
          } catch (t: Throwable) {
            Log.w(TAG, "Could not build the order in the background", t)
            null
          }
        val buildMs = SystemClock.uptimeMillis() - startMs
        mainHandler.post { publishBackgroundBuild(keptRoot, built, started, buildMs) }
      }
    } catch (e: RejectedExecutionException) {
      backgroundBuilding = false
    }
  }

  /** Saves an order built in the background if nothing has changed since it began. */
  private fun publishBackgroundBuild(
    keptRoot: AccessibilityNodeInfoCompat,
    built: BackgroundOrder?,
    started: Int,
    buildMs: Long,
  ) {
    backgroundBuilding = false
    if (ownPackage == null) {
      return
    }
    val unusedReason =
      when {
        generation.get() != started -> "window changed"
        built == null -> "failed"
        built.strategy.missesChildren() -> "incomplete"
        (built.strategy.speakingNodesCache as? NodeFocusCache)?.isCurrent() == false ->
          "settings changed"
        composeRoot != keptRoot || strategy != null -> "not needed"
        else -> null
      }
    if (unusedReason == null) {
      val order = built!!
      put(order.root, order.strategy, rootRead = true)
      if (LogUtils.shouldLog(Log.DEBUG)) {
        Log.d(TAG, "Built order of window ${order.root.windowId} in the background in $buildMs ms")
      }
      return
    }
    if (LogUtils.shouldLog(Log.DEBUG)) {
      Log.d(TAG, "Order built in the background in $buildMs ms not used: $unusedReason")
    }
    if (unusedReason == "window changed" && strategy == null) {
      unusedBackgroundBuilds++
      scheduleBackgroundBuild()
    }
  }

  /** Throws away the saved order. */
  @JvmStatic
  fun clear(reason: String) {
    generation.incrementAndGet()
    rereadWindowId = NO_WINDOW_ID
    // Whatever threw the order away, such as a click or scroll before the app's event about it,
    // can have changed the children of the kept root too.
    localRootChanged = true
    localTree = null
    overLimitPivot = null
    if (strategy == null) {
      return
    }
    root = null
    strategy = null
    rootReadForOrder = true
    firstIgnoredChangeTime = 0L
    lastClearReason = reason
    scheduleBackgroundBuild()
  }

  /**
   * Throws away the saved order before TalkBack performs [actionId] on a node, unless the action
   * only moves focus. A scroll or click changes the screen before the app's change event reaches
   * us, and TalkBack can navigate again in between, such as right after it scrolls a list.
   */
  @JvmStatic
  fun onNodeAction(actionId: Int) {
    if (changesNodes(actionId)) {
      clear(if (LogUtils.shouldLog(Log.DEBUG)) AccessibilityNodeInfoUtils.actionToString(actionId) else "")
    }
  }

  /** Whether [actionId] can change the nodes before the app's event about it arrives. */
  @JvmStatic
  fun changesNodes(actionId: Int): Boolean =
    actionId !in FOCUS_ACTIONS && actionId != SHOW_ON_SCREEN && actionId !in CURSOR_ACTIONS

  /** Throws away the saved order if [event] can change its window. */
  @JvmStatic
  fun onAccessibilityEvent(event: AccessibilityEvent) {
    val type = event.eventType
    if (type and IGNORED_EVENT_TYPES != 0) {
      return
    }
    if (
      rereadWindowId != NO_WINDOW_ID &&
        affectsWindow(event, rereadWindowId) &&
        !isNonStructural(event)
    ) {
      rereadWindowId = NO_WINDOW_ID
    }
    localRoot?.let {
      if (!localRootChanged && affectsWindow(event, it.windowId) && !isNonStructural(event)) {
        localRootChanged = true
      }
    }
    composeRoot?.let {
      if (affectsWindow(event, it.windowId)) {
        generation.incrementAndGet()
        // The window has not been quiet, so the build waits again.
        if (strategy == null) {
          scheduleBackgroundBuild()
        }
      }
    }
    if (type == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
      val windowId = event.windowId
      localRoot?.let {
        if (windowId == NO_WINDOW_ID || windowId == it.windowId) {
          localRoot = null
        }
      }
      if (
        wholeOrderWindowId != NO_WINDOW_ID &&
          (windowId == NO_WINDOW_ID || windowId == wholeOrderWindowId)
      ) {
        wholeOrderWindowId = NO_WINDOW_ID
        wholeOrderForCompose = false
      }
      composeRoot?.let {
        if (windowId == NO_WINDOW_ID || windowId == it.windowId) {
          composeRoot = null
          mainHandler.removeCallbacks(backgroundBuildStarter)
        }
      }
    }
    overLimitPivot?.let {
      if (affectsWindow(event, it.windowId) && !isNonStructural(event)) {
        overLimitPivot = null
      }
    }
    if (localTree != null && affectsWindow(event, localTreeWindowId)) {
      if (isNonStructural(event)) {
        localTreeChanged = true
      } else {
        localTree = null
      }
    }
    val savedRoot = root ?: return
    if (affectsWindow(event, savedRoot.windowId)) {
      if (isNonStructural(event)) {
        if (firstIgnoredChangeTime == 0L) {
          firstIgnoredChangeTime = SystemClock.uptimeMillis()
        }
        // Which nodes take focus can depend on their texts and states.
        (strategy?.speakingNodesCache as? NodeFocusCache)?.clearFocusResults()
        return
      }
      clear(
        if (LogUtils.shouldLog(Log.DEBUG)) {
          AccessibilityEvent.eventTypeToString(type) +
            " 0x" +
            Integer.toHexString(event.contentChangeTypes)
        } else {
          ""
        }
      )
    }
  }

  private fun affectsWindow(event: AccessibilityEvent, windowId: Int): Boolean {
    val type = event.eventType
    if (type == AccessibilityEvent.TYPE_WINDOWS_CHANGED) {
      return (event.windowId == NO_WINDOW_ID || event.windowId == windowId) &&
        changesWindowNodes(event)
    }
    return type == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED ||
      event.windowId == NO_WINDOW_ID ||
      event.windowId == windowId
  }

  /**
   * Whether a window change can change the nodes of its window or their order: any change other
   * than those in [NODE_PRESERVING_WINDOW_CHANGES], and any change that does not say what changed.
   */
  @VisibleForTesting
  internal fun changesWindowNodes(event: AccessibilityEvent): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
      return true
    }
    val changes = event.windowChanges
    return changes == 0 || changes and NODE_PRESERVING_WINDOW_CHANGES.inv() != 0
  }

  // The window SandFly gave input focus to an item in, and until when, in uptime milliseconds.
  private var ownInputFocusWindowId = -1
  @VisibleForTesting internal var ownInputFocusUntil = 0L

  // How long the app's content change for an input focus move that SandFly asked for may take.
  private const val OWN_INPUT_FOCUS_CHANGE_MS = 300L

  /**
   * Notes that SandFly is giving input focus to an item in window [windowId]. The app redraws the
   * item for it and reports a content change that doesn't say what changed; the order is kept
   * through it, as through a change of text or state.
   */
  @JvmStatic
  fun onOwnInputFocus(windowId: Int) {
    ownInputFocusWindowId = windowId
    ownInputFocusUntil = SystemClock.uptimeMillis() + OWN_INPUT_FOCUS_CHANGE_MS
  }

  private fun isNonStructural(event: AccessibilityEvent): Boolean {
    if (event.eventType and STATE_EVENT_TYPES != 0) {
      return true
    }
    val changes = event.contentChangeTypes
    if (
      event.eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED &&
        changes == 0 &&
        event.windowId == ownInputFocusWindowId &&
        SystemClock.uptimeMillis() <= ownInputFocusUntil
    ) {
      return true
    }
    return event.eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED &&
      changes != 0 &&
      changes and NON_STRUCTURAL_CHANGES.inv() == 0
  }
}
