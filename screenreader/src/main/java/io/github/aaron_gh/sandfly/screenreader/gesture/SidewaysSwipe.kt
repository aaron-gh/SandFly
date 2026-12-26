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

package io.github.aaron_gh.sandfly.screenreader.gesture

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Context
import android.graphics.Path
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import androidx.annotation.VisibleForTesting
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.HomeScreenPages
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils

/**
 * The swipe Scroll left and Scroll right send to a pager that has no scroll actions, such as the
 * folder tabs of Solid Explorer (report 540), sent to the app as it is; see [SyntheticTouches].
 * Only a pager gets it, the one around the focus or else the only one in the window: a sideways
 * swipe elsewhere could dismiss or archive a list item.
 */
object SidewaysSwipe {
  private const val TAG = "SidewaysSwipe"

  private val handler = Handler(Looper.getMainLooper())
  private var pending: Runnable? = null

  /**
   * Whether the swipe waiting is dropped if the home app reports that it moved; see
   * [sendUnlessHomeScreenMoves].
   */
  private var unlessHomeScreenMoves = false

  /**
   * Sends [line], from [swipeLine], once the gesture that asked for it has ended. Returns false
   * when SandFly can't send touches.
   */
  @JvmStatic
  fun send(service: AccessibilityService, line: FloatArray): Boolean =
    send(service, line, GESTURE_END_WAIT_MS)

  /**
   * Like [send], for a scroll command whose scroll action the home app reported as failed, but
   * waits longer and sends nothing if the home app reports a scroll or an announcement meanwhile:
   * the page moved after all, and the swipe would move it a second page.
   */
  @JvmStatic
  fun sendUnlessHomeScreenMoves(service: AccessibilityService, line: FloatArray): Boolean {
    if (!send(service, line, HOME_MOVE_WAIT_MS)) return false
    unlessHomeScreenMoves = true
    return true
  }

  /**
   * Drops the swipe waiting from [sendUnlessHomeScreenMoves] when [event] says the home app moved.
   */
  @JvmStatic
  fun onAccessibilityEvent(context: Context, event: AccessibilityEvent) {
    if (
      !unlessHomeScreenMoves ||
        pending == null ||
        !movesHomeScreen(event.eventType) ||
        !HomeScreenPages.isHomeAppPackage(context, event.packageName)
    ) {
      return
    }
    LogUtils.i(
      TAG,
      "Home app sent %s after its scroll action failed: no swipe sent.",
      AccessibilityEvent.eventTypeToString(event.eventType),
    )
    cancel()
  }

  /** Whether an event of [eventType] from the home app shows that its page moved. */
  @VisibleForTesting
  @JvmStatic
  fun movesHomeScreen(eventType: Int): Boolean =
    eventType == AccessibilityEvent.TYPE_VIEW_SCROLLED ||
      eventType == AccessibilityEvent.TYPE_ANNOUNCEMENT

  private fun send(service: AccessibilityService, line: FloatArray, waitMs: Long): Boolean {
    if (!SyntheticTouches.isAvailable()) return false
    cancel()
    val path =
      Path().apply {
        moveTo(line[1], line[0])
        lineTo(line[2], line[0])
      }
    val gesture =
      GestureDescription.Builder()
        .addStroke(GestureDescription.StrokeDescription(path, 0, SWIPE_DURATION_MS))
        .build()
    val send = Runnable {
      pending = null
      unlessHomeScreenMoves = false
      SyntheticTouches.dispatch(service, gesture, SWIPE_DURATION_MS)
    }
    pending = send
    handler.postDelayed(send, waitMs)
    return true
  }

  /** Stops a swipe that is waiting, such as when the user touches the screen or presses a key. */
  @JvmStatic
  fun cancel() {
    unlessHomeScreenMoves = false
    pending?.let {
      handler.removeCallbacks(it)
      pending = null
    }
  }

  /**
   * The closest ancestor of [node] that shows one page and holds others, as a pager does: the
   * child that holds [node] fills it, and another child of the same class isn't on the screen.
   */
  @JvmStatic
  fun pagerHolding(node: AccessibilityNodeInfoCompat): AccessibilityNodeInfoCompat? {
    var child = node
    var parent = node.parent
    val parentBounds = Rect()
    val childBounds = Rect()
    var depth = 0
    while (parent != null && depth < MAX_DEPTH) {
      parent.getBoundsInScreen(parentBounds)
      child.getBoundsInScreen(childBounds)
      if (fills(childBounds, parentBounds) && holdsHiddenPage(parent, child)) {
        return parent
      }
      child = parent
      parent = parent.parent
      depth++
    }
    return null
  }

  /**
   * The only pager in the window of [root] that has no scroll actions, as [pagerHolding] tells a
   * pager: for Scroll left and Scroll right while the focus is in no pager, such as when nothing
   * has focus yet after an app opens (report 1212). A pager with scroll actions here is one that
   * moves up and down, such as a video feed. Null when there is none or more than one, or when the
   * window has more nodes than are read.
   */
  @JvmStatic
  fun onlyPagerUnder(root: AccessibilityNodeInfoCompat): AccessibilityNodeInfoCompat? {
    var found: AccessibilityNodeInfoCompat? = null
    val pending = ArrayDeque<AccessibilityNodeInfoCompat>()
    pending.add(root)
    var nodesLeft = MAX_WINDOW_NODES
    val parentBounds = Rect()
    val childBounds = Rect()
    while (pending.isNotEmpty()) {
      if (nodesLeft-- <= 0) {
        LogUtils.d(TAG, "No pager looked for: the window has more than %d nodes", MAX_WINDOW_NODES)
        return null
      }
      val node = pending.removeFirst()
      // The pages off the screen are not read.
      if (!node.isVisibleToUser) continue
      val count = node.childCount
      if (count >= 2) {
        node.getBoundsInScreen(parentBounds)
        val page =
          (0 until minOf(count, MAX_PAGES)).firstNotNullOfOrNull { i ->
            node.getChild(i)?.takeIf {
              it.isVisibleToUser &&
                fills(childBounds.also { bounds -> it.getBoundsInScreen(bounds) }, parentBounds)
            }
          }
        if (page != null && holdsHiddenPage(node, page) && !hasScrollActions(node)) {
          if (found != null) {
            LogUtils.d(TAG, "No pager swiped: the window has more than one")
            return null
          }
          found = node
        }
      }
      for (i in 0 until count) {
        node.getChild(i)?.let(pending::add)
      }
    }
    return found
  }

  /** Whether [child] fills nine tenths or more of the width and height of [parent]. */
  private fun fills(child: Rect, parent: Rect): Boolean =
    !parent.isEmpty &&
      child.width() * 10 >= parent.width() * 9 &&
      child.height() * 10 >= parent.height() * 9

  private fun hasScrollActions(node: AccessibilityNodeInfoCompat): Boolean =
    node.isScrollable || node.actionList.any { it.id in SCROLL_ACTION_IDS }

  private val SCROLL_ACTION_IDS =
    listOf(
        AccessibilityActionCompat.ACTION_SCROLL_FORWARD,
        AccessibilityActionCompat.ACTION_SCROLL_BACKWARD,
        AccessibilityActionCompat.ACTION_SCROLL_UP,
        AccessibilityActionCompat.ACTION_SCROLL_DOWN,
        AccessibilityActionCompat.ACTION_SCROLL_LEFT,
        AccessibilityActionCompat.ACTION_SCROLL_RIGHT,
        AccessibilityActionCompat.ACTION_PAGE_UP,
        AccessibilityActionCompat.ACTION_PAGE_DOWN,
        AccessibilityActionCompat.ACTION_PAGE_LEFT,
        AccessibilityActionCompat.ACTION_PAGE_RIGHT,
      )
      .map { it.id }
      .toSet()

  private fun holdsHiddenPage(
    parent: AccessibilityNodeInfoCompat,
    page: AccessibilityNodeInfoCompat,
  ): Boolean {
    val className = page.className ?: return false
    for (i in 0 until minOf(parent.childCount, MAX_PAGES)) {
      val other = parent.getChild(i) ?: continue
      if (other != page && !other.isVisibleToUser && className == other.className) return true
    }
    return false
  }

  /**
   * The swipe over [pagerBounds] on [screen], kept away from the screen edges: its y, then the x
   * it starts and ends at, or null when too little of the pager is on the screen. Scroll left moves
   * the content left to show the page on the right, as the page action does, so the finger moves
   * left.
   */
  @JvmStatic
  fun swipeLine(pagerBounds: Rect, screen: Rect, left: Boolean): FloatArray? {
    val margin = screen.width() * EDGE_FRACTION
    val area = Rect(screen)
    area.inset(margin.toInt(), 0)
    if (area.isEmpty || !area.intersect(pagerBounds) || area.width() < margin) return null
    val y = area.exactCenterY()
    val right = area.left + area.width() * RIGHT_FRACTION
    val leftX = area.left + area.width() * LEFT_FRACTION
    return if (left) floatArrayOf(y, right, leftX) else floatArrayOf(y, leftX, right)
  }

  /** How many levels above the focus a pager is looked for. */
  private const val MAX_DEPTH = 30

  /** How many children of a pager are looked at for another page. */
  private const val MAX_PAGES = 30

  /** How many nodes of a window are read to find its only pager. */
  private const val MAX_WINDOW_NODES = 500

  /** The part of the screen width on each side the swipe stays out of, for system gestures. */
  private const val EDGE_FRACTION = 0.08f

  /** Where the swipe starts and ends, as shares of the width it goes over. */
  private const val LEFT_FRACTION = 0.25f
  private const val RIGHT_FRACTION = 0.75f

  private const val SWIPE_DURATION_MS = 250L

  /** How long the gesture that asked for the swipe has to end. */
  private const val GESTURE_END_WAIT_MS = 150L

  /**
   * How long the home app has to report that its page moved, after its scroll action reported
   * failure. A view reports a scroll about 100 ms after it starts to move.
   */
  private const val HOME_MOVE_WAIT_MS = 400L
}
