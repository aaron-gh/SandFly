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

import android.graphics.Rect
import android.os.SystemClock
import android.text.TextUtils
import android.view.accessibility.AccessibilityWindowInfo
import androidx.annotation.MainThread
import androidx.annotation.VisibleForTesting
import androidx.core.view.ViewCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils
import io.github.aaron_gh.sandfly.utils.Filter
import io.github.aaron_gh.sandfly.utils.LynxCards
import io.github.aaron_gh.sandfly.utils.Role
import io.github.aaron_gh.sandfly.utils.WebInterfaceUtils
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategyUtils
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils

/**
 * Items under the finger in app windows whose hover events find nothing, found from the window's
 * nodes.
 *
 * Some apps, such as Threads on its main tabs, report touch exploration's hover only for an empty
 * container as large as the window, while their items are in the node tree with correct bounds.
 * When SandFly detects gestures itself, it knows where the finger was when it requested touch
 * exploration. A hover entering such a container then focuses the item under that point instead.
 *
 * Everything here runs on the main thread.
 */
@MainThread
object HoverlessWindows {
  private const val TAG = "HoverlessWindows"

  /** The share of its window's area a hovered container covers for its hover to count as empty. */
  @VisibleForTesting const val MOST_OF_WINDOW = 0.75f

  /** How long after touch exploration starts its finger position is used for a hover. */
  private const val START_POINT_MS = 1_000L

  private var startX = 0f
  private var startY = 0f
  private var startTimeMs = 0L
  private var hasStart = false

  /**
   * Notes where the finger is as SandFly requests touch exploration for it, from the touch's motion
   * events, which stop once touch exploration starts.
   */
  @JvmStatic
  fun onTouchExplorationRequested(x: Float, y: Float) {
    startX = x
    startY = y
    startTimeMs = SystemClock.uptimeMillis()
    hasStart = true
    coverStartPending = true
    coverItem = null
    emptyCheckPending = true
    emptyCover = null
  }

  /** Forgets the finger position, as a new touch starts or SandFly stops detecting gestures. */
  @JvmStatic
  fun clearStart() {
    hasStart = false
    coverStartPending = false
    coverItem = null
    emptyCheckPending = false
    emptyCover = null
  }

  /**
   * Returns the item to focus for a hover entering [touched], which touch exploration found nothing
   * to focus for, or null. The item is the one at the finger's position as touch exploration
   * started, when [touched] is an empty container covering most of an app window. The container may
   * be focusable, as long as it has nothing to speak. With nothing at that position, the item for
   * [lastHovered], the node the app reported a hover for last, if the position is on it or within
   * [distancePx] of it as [startIsOn] counts it: Chrome reports no hover for the node it reported
   * last. Otherwise the nearest item within [distancePx], as [SingleTapZone] counts it on a
   * [screenWidth] by [screenHeight] screen: Chrome reports no hover in the gap beside a link.
   */
  @JvmStatic
  @JvmOverloads
  fun itemUnderFinger(
    touched: AccessibilityNodeInfoCompat,
    distancePx: Float = 0f,
    screenWidth: Int = 0,
    screenHeight: Int = 0,
    lastHovered: AccessibilityNodeInfoCompat? = null,
  ): AccessibilityNodeInfoCompat? {
    if (!hasStart || SystemClock.uptimeMillis() - startTimeMs > START_POINT_MS) {
      LogUtils.d(TAG, "Empty hover: no finger position for the touch")
      return null
    }
    if (
      !TextUtils.isEmpty(touched.text) ||
        !TextUtils.isEmpty(touched.contentDescription) ||
        touched.isClickable ||
        touched.isLongClickable ||
        touched.isScreenReaderFocusable
    ) {
      return null
    }
    val window = AccessibilityNodeInfoUtils.getWindow(touched)
    if (window == null || window.type != AccessibilityWindowInfo.TYPE_APPLICATION) {
      LogUtils.d(TAG, "Empty hover: not in an app window (%s)", window)
      return null
    }
    val windowBounds = Rect().also(window::getBoundsInScreen)
    val touchedBounds = Rect().also(touched::getBoundsInScreen)
    val x = startX.toInt()
    val y = startY.toInt()
    if (!windowBounds.contains(x, y) || !coversMostOf(touchedBounds, windowBounds)) {
      return null
    }
    val root = window.root
    if (root == null) {
      LogUtils.d(TAG, "Empty hover: the window has no root")
    }
    // ChatGPT's answers are in a view that it reports as not visible, so a lookup from the window's
    // root doesn't reach them, and their hover goes to a focusable container in that view.
    // A lookup from Chrome's window root doesn't reach its web page's nodes; one from the page's
    // root, found from the node the app reported a hover for last, does.
    val webRoot = lastHovered?.takeIf { it.windowId == touched.windowId }?.let(::webRootOf)
    val item =
      webRoot?.let { KeyboardExploration.nodeUnder(it, startX, startY) }
        ?: root?.let { KeyboardExploration.nodeUnder(it, startX, startY) }?.takeIf { it != touched }
        ?: KeyboardExploration.nodeUnder(touched, startX, startY)?.takeIf { it != touched }
        ?: lastHovered
          ?.takeIf {
            it.windowId == touched.windowId && startIsOn(it, distancePx, screenWidth, screenHeight)
          }
          ?.let { AccessibilityNodeInfoUtils.findFocusFromHover(it) }
          ?.also {
            LogUtils.d(TAG, "Empty hover: on the item hovered last, which the app doesn't report again")
          }
        ?: (webRoot ?: root)?.let {
          nearestItemWithin(it, touched, windowBounds, distancePx, screenWidth, screenHeight)
        }
    if (item == null || item == touched) {
      LogUtils.d(TAG, "Empty hover: no item at %d, %d in the window's nodes", x, y)
      return null
    }
    // Gemini's chat has a status item, "Response completed", that an empty touch found this way. An
    // item with no action that is a live region or as large as the window is not under the finger
    // in particular.
    val actionable = item.isClickable || item.isLongClickable || item.isFocusable
    if (
      !actionable &&
        (item.liveRegion != ViewCompat.ACCESSIBILITY_LIVE_REGION_NONE ||
          coversMostOf(Rect().also(item::getBoundsInScreen), windowBounds))
    ) {
      LogUtils.d(TAG, "Hover entered an empty container; the item at %d, %d is a status or backdrop", x, y)
      return null
    }
    LogUtils.d(TAG, "Hover entered an empty container; the item at %d, %d is focused", x, y)
    return item
  }

  /** Most parents read to find the root of a web page. */
  private const val MAX_WEB_ROOT_LEVELS = 60

  /** Returns the root of the web page that [node] is in, or null if it isn't in one. */
  private fun webRootOf(node: AccessibilityNodeInfoCompat): AccessibilityNodeInfoCompat? {
    var current: AccessibilityNodeInfoCompat? = node
    for (level in 0 until MAX_WEB_ROOT_LEVELS) {
      val checked = current ?: return null
      if (Role.getRole(checked) == Role.ROLE_WEB_VIEW) {
        return checked
      }
      current = checked.parent
    }
    return null
  }

  /** Most nodes read to find the nearest item beside the finger. */
  private const val MAX_NEAREST_NODES = 300

  /**
   * Returns the item nearest the finger's start position within [distancePx] of it, under [root]:
   * one that touch exploration focuses, not [touched] and not covering most of [windowBounds]. Only
   * nodes whose bounds reach within [distancePx] of the position are read.
   */
  private fun nearestItemWithin(
    root: AccessibilityNodeInfoCompat,
    touched: AccessibilityNodeInfoCompat,
    windowBounds: Rect,
    distancePx: Float,
    screenWidth: Int,
    screenHeight: Int,
  ): AccessibilityNodeInfoCompat? {
    if (distancePx <= 0f) {
      return null
    }
    val reach =
      Rect(
        (startX - distancePx).toInt(),
        (startY - distancePx).toInt(),
        (startX + distancePx).toInt() + 1,
        (startY + distancePx).toInt() + 1,
      )
    var best: AccessibilityNodeInfoCompat? = null
    var bestDistance = Float.MAX_VALUE
    var nodesLeft = MAX_NEAREST_NODES
    val bounds = Rect()
    val pending = ArrayDeque<Pair<AccessibilityNodeInfoCompat, Int>>()
    pending.add(root to 0)
    while (pending.isNotEmpty() && nodesLeft-- > 0) {
      val (node, depth) = pending.removeFirst()
      if (!node.isVisibleToUser) {
        continue
      }
      node.getBoundsInScreen(bounds)
      if (!Rect.intersects(bounds, reach)) {
        continue
      }
      if (
        node != touched &&
          !coversMostOf(bounds, windowBounds) &&
          SingleTapZone.contains(bounds, startX, startY, distancePx, screenWidth, screenHeight) &&
          AccessibilityNodeInfoUtils.FILTER_SHOULD_FOCUS_EXCEPT_WEB_VIEW.accept(node)
      ) {
        val dx = maxOf(bounds.left - startX, 0f, startX - bounds.right)
        val dy = maxOf(bounds.top - startY, 0f, startY - bounds.bottom)
        val distance = Math.hypot(dx.toDouble(), dy.toDouble()).toFloat()
        // A deeper item at the same distance, such as a link in its heading, is the one touched.
        if (distance <= bestDistance) {
          best = node
          bestDistance = distance
        }
      }
      if (depth < MAX_NEAREST_DEPTH) {
        for (i in 0 until node.childCount) {
          node.getChild(i)?.let { pending.add(it to depth + 1) }
        }
      }
    }
    if (best != null) {
      LogUtils.d(TAG, "Empty hover: the item %.0f px from %.0f, %.0f is focused", bestDistance, startX, startY)
    }
    return best
  }

  private const val MAX_NEAREST_DEPTH = 40

  /**
   * Whether [touched] is an empty container covering most of an app window, with no label or
   * action of its own. Chrome reports a hover for its window's root view as touch exploration
   * starts, before its web view takes the hover, and again at times while the finger rests on a
   * link.
   */
  @JvmStatic
  fun isEmptyWindowCover(touched: AccessibilityNodeInfoCompat): Boolean {
    if (
      !TextUtils.isEmpty(touched.text) ||
        !TextUtils.isEmpty(touched.contentDescription) ||
        touched.isClickable ||
        touched.isLongClickable ||
        touched.isScreenReaderFocusable
    ) {
      return false
    }
    val window = AccessibilityNodeInfoUtils.getWindow(touched) ?: return false
    if (window.type != AccessibilityWindowInfo.TYPE_APPLICATION) {
      return false
    }
    val windowBounds = Rect().also(window::getBoundsInScreen)
    return coversMostOf(Rect().also(touched::getBoundsInScreen), windowBounds)
  }

  /**
   * Whether the finger was on [node] as touch exploration of the touch started, or within
   * [distancePx] of it as [SingleTapZone] counts it on a [screenWidth] by [screenHeight] screen,
   * and [node] is still shown there. The finger is on [node] also inside a parent that only wraps
   * it: one with no other child or with the same label, such as a heading around its link, which
   * is wider than the link's text and which Chrome's hit test takes for the link.
   */
  @JvmStatic
  fun startIsOn(
    node: AccessibilityNodeInfoCompat,
    distancePx: Float,
    screenWidth: Int,
    screenHeight: Int,
  ): Boolean {
    if (!hasStart || SystemClock.uptimeMillis() - startTimeMs > START_POINT_MS) {
      return false
    }
    if (!node.refresh() || !node.isVisibleToUser) {
      return false
    }
    val x = startX.toInt()
    val y = startY.toInt()
    val bounds = Rect()
    node.getBoundsInScreen(bounds)
    if (SingleTapZone.contains(bounds, startX, startY, distancePx, screenWidth, screenHeight)) {
      return true
    }
    val window = AccessibilityNodeInfoUtils.getWindow(node) ?: return false
    val windowBounds = Rect().also(window::getBoundsInScreen)
    val label = labelOf(node)
    var child = node
    for (level in 0 until MAX_WRAPPER_LEVELS) {
      val parent = child.parent ?: return false
      val wraps = parent.childCount == 1 || (label != null && label == labelOf(parent))
      parent.getBoundsInScreen(bounds)
      if (!wraps || coversMostOf(bounds, windowBounds)) {
        return false
      }
      if (SingleTapZone.contains(bounds, startX, startY, distancePx, screenWidth, screenHeight)) {
        LogUtils.d(TAG, "Touch at %d, %d on a parent that wraps the item hovered last", x, y)
        return true
      }
      child = parent
    }
    return false
  }

  /** How many parents up a node that only wraps the item hovered last is looked for. */
  private const val MAX_WRAPPER_LEVELS = 2

  private fun labelOf(node: AccessibilityNodeInfoCompat): String? =
    (node.contentDescription?.takeIf { it.isNotEmpty() } ?: node.text?.takeIf { it.isNotEmpty() })
      ?.toString()
      ?.trim()

  /**
   * Returns the item to focus in place of [focusable], which touch exploration found under the
   * finger, or null to focus [focusable]. That is when [focusable] has nothing to speak or scrolls,
   * covers most of an app window, and an item with something to speak is at the finger's position
   * as touch exploration started: the smallest such item, so that a button wins over the view
   * behind it.
   *
   * TikTok's video page is a clickable frame with no label as large as the page, and its hover
   * reaches only that frame and the feed's pager before it, wherever the finger is, though the Like
   * and Comment buttons are drawn over them. The page's children are not listed in the order they
   * are drawn, so the item can't be found from the last child under the finger.
   */
  @JvmStatic
  fun itemOverSilentCover(focusable: AccessibilityNodeInfoCompat): AccessibilityNodeInfoCompat? {
    val now = SystemClock.uptimeMillis()
    // TikTok reports one touch as hovers entering the pager and then the frame within a few
    // milliseconds. Both get the item found for the first.
    val found = coverItem
    if (found != null && now - coverItemTimeMs <= HOVER_BURST_MS && isSilentCover(focusable) != null) {
      return found
    }
    coverItem = null
    // Only the touch's first hover is at the finger's start position. A finger that starts on a
    // labelled button and slides onto a video surface must not take the button with it.
    if (!coverStartPending) {
      return null
    }
    coverStartPending = false
    if (!hasStart || now - startTimeMs > START_POINT_MS) {
      return null
    }
    val root = isSilentCover(focusable)
    if (root == null) {
      LogUtils.v(TAG, "First hover of the touch is not on a silent cover: %s", focusable)
      return null
    }
    val x = startX.toInt()
    val y = startY.toInt()
    val item = smallestSpeakingItemAt(root, x, y, focusable)
    if (item == null || item == focusable) {
      LogUtils.d(TAG, "Hover entered a silent cover; no item drawn over it at %d, %d", x, y)
      return null
    }
    LogUtils.d(TAG, "Hover entered a silent cover; the item at %d, %d is focused", x, y)
    coverItem = item
    coverItemTimeMs = now
    return item
  }

  /** Whether the next hover is the first of the touch, for [touchesEmptyPartOf]. */
  private var emptyCheckPending = false

  /** The container whose empty part the touch's first hover entered, for further hovers of it. */
  private var emptyCover: AccessibilityNodeInfoCompat? = null
  private var emptyCoverTimeMs = 0L

  /** Most nodes read to find the text that a container as large as its window reads. */
  private const val MAX_READ_NODES = 300

  /**
   * Whether the touch's first hover, entering [focusable], is on an empty part of it, so that the
   * touch counts as one on nothing. [focusable] is then a container as large as its app window,
   * with no label or action of its own, and none of the text it reads is at the finger's start
   * position. Gemini's chat is such a container, and the only text it reads is its "Response
   * completed" status: a touch on any empty part of the chat read the status.
   */
  @JvmStatic
  fun touchesEmptyPartOf(focusable: AccessibilityNodeInfoCompat): Boolean {
    val now = SystemClock.uptimeMillis()
    // Gemini reports one touch as hovers entering the container and the list in it at once.
    val found = emptyCover
    if (found != null && found == focusable && now - emptyCoverTimeMs <= HOVER_BURST_MS) {
      return true
    }
    emptyCover = null
    if (!emptyCheckPending) {
      return false
    }
    emptyCheckPending = false
    if (!hasStart || now - startTimeMs > START_POINT_MS) {
      return false
    }
    if (
      focusable.isClickable ||
        focusable.isLongClickable ||
        focusable.isScrollable ||
        !TextUtils.isEmpty(focusable.text) ||
        !TextUtils.isEmpty(focusable.contentDescription) ||
        !TextUtils.isEmpty(focusable.stateDescription) ||
        WebInterfaceUtils.supportsWebActions(focusable)
    ) {
      return false
    }
    val window = AccessibilityNodeInfoUtils.getWindow(focusable) ?: return false
    if (window.type != AccessibilityWindowInfo.TYPE_APPLICATION) {
      return false
    }
    val windowBounds = Rect().also(window::getBoundsInScreen)
    val x = startX.toInt()
    val y = startY.toInt()
    if (
      !windowBounds.contains(x, y) ||
        !coversMostOf(Rect().also(focusable::getBoundsInScreen), windowBounds) ||
        !readsNothingAt(focusable, x, y, windowBounds)
    ) {
      return false
    }
    LogUtils.d(TAG, "Hover entered an empty part of a container as large as the window at %d, %d", x, y)
    emptyCover = focusable
    emptyCoverTimeMs = now
    return true
  }

  /**
   * Whether [container] reads text, from descendants with no action of their own, none of which is
   * shown at [x], [y]. Text as large as [windowBounds] isn't at any point in particular. Text not
   * found within [MAX_READ_NODES] nodes counts as being there.
   */
  @VisibleForTesting
  @JvmStatic
  fun readsNothingAt(container: AccessibilityNodeInfoCompat, x: Int, y: Int, windowBounds: Rect): Boolean {
    val queue = ArrayDeque<AccessibilityNodeInfoCompat>()
    for (i in 0 until container.childCount) {
      container.getChild(i)?.let(queue::add)
    }
    val bounds = Rect()
    var read = 0
    var readsText = false
    while (queue.isNotEmpty()) {
      if (++read > MAX_READ_NODES) {
        return false
      }
      val node = queue.removeFirst()
      // An item of its own is focused by touching it; the container doesn't read it.
      if (node.isFocusable || node.isClickable || node.isLongClickable || node.isScreenReaderFocusable) {
        continue
      }
      if (!TextUtils.isEmpty(node.text) || !TextUtils.isEmpty(node.contentDescription)) {
        readsText = true
        node.getBoundsInScreen(bounds)
        if (node.isVisibleToUser && bounds.contains(x, y) && !coversMostOf(bounds, windowBounds)) {
          return false
        }
      }
      for (i in 0 until node.childCount) {
        node.getChild(i)?.let(queue::add)
      }
    }
    return readsText
  }

  /** How soon after the first hover of a touch the app's further hovers of it come. */
  private const val HOVER_BURST_MS = 150L

  /** Whether the next hover is the first of the touch, at the finger's start position. */
  private var coverStartPending = false

  /** The item found for the touch's first hover, for the app's further hovers of the same touch. */
  private var coverItem: AccessibilityNodeInfoCompat? = null
  private var coverItemTimeMs = 0L

  /**
   * Returns the root of [focusable]'s window if [focusable] is a silent cover: a view with nothing
   * to speak, a pager or list read only as its role, such as "Page", or a view that reads only text
   * that other items show, covering most of an app window that holds the finger's start position.
   * Otherwise null.
   */
  private fun isSilentCover(focusable: AccessibilityNodeInfoCompat): AccessibilityNodeInfoCompat? {
    val window = AccessibilityNodeInfoUtils.getWindow(focusable) ?: return null
    if (window.type != AccessibilityWindowInfo.TYPE_APPLICATION) {
      return null
    }
    val windowBounds = Rect().also(window::getBoundsInScreen)
    val focusableBounds = Rect().also(focusable::getBoundsInScreen)
    if (
      !windowBounds.contains(startX.toInt(), startY.toInt()) ||
        !coversMostOf(focusableBounds, windowBounds)
    ) {
      return null
    }
    if (
      !focusable.isScrollable &&
        AccessibilityNodeInfoUtils.isSpeakingNode(focusable, null) &&
        !speaksOnlyTextOfOtherItems(focusable, windowBounds)
    ) {
      return null
    }
    return window.root
  }

  /**
   * Whether [cover] reads only text that other items read: it has no label or state of its own,
   * and each text it reads, from visible descendants with no focus of their own, is read by a
   * visible item with a focus of its own that is smaller than most of [windowBounds]. Touching that
   * item reads the text, so the cover itself has nothing to say.
   *
   * An item reads a text when its own text or content description holds it. A text field that
   * can't be focused, under the bounds of such an item, is read by that item too: it only shows
   * what the item opens, like TikTok's "Add comment..." field under its comment bar. Any other text,
   * a state, a check state or a card label that the cover reads, or text not found within
   * [MAX_READ_NODES] nodes, counts as the cover's own.
   *
   * TikTok's video page opened from a profile or a search has a clickable frame as large as the
   * window around the feed's page, whose only text is the "Add comment..." field at its bottom. The
   * field can't be focused, and the comment bar drawn over it can, though the bar has no text of
   * its own. The frame was read as "Add comment..., Edit box" when the video opened and for every
   * touch on the video.
   */
  @VisibleForTesting
  @JvmStatic
  fun speaksOnlyTextOfOtherItems(cover: AccessibilityNodeInfoCompat, windowBounds: Rect): Boolean {
    if (readsSomethingOfItsOwn(cover) || hasLabel(cover)) {
      return false
    }
    val queue = ArrayDeque<AccessibilityNodeInfoCompat>()
    for (i in 0 until cover.childCount) {
      cover.getChild(i)?.let(queue::add)
    }
    val items = ArrayList<Pair<Rect, String>>()
    val texts = ArrayList<AccessibilityNodeInfoCompat>()
    var read = 0
    while (queue.isNotEmpty()) {
      if (++read > MAX_READ_NODES) {
        return false
      }
      val node = queue.removeFirst()
      // The cover doesn't read what can't be seen, as in AccessibilityNodeInfoUtils.isSpeakingNode.
      if (!AccessibilityNodeInfoUtils.isVisible(node)) {
        continue
      }
      // An item of its own reads its own text; the cover doesn't read it.
      if (AccessibilityNodeInfoUtils.takesFocusWhenVisible(node)) {
        val bounds = Rect().also(node::getBoundsInScreen)
        // A view as large as the window, such as TikTok's "Video", isn't where any text is shown.
        if (!coversMostOf(bounds, windowBounds)) {
          items.add(bounds to "${node.text ?: ""}\n${node.contentDescription ?: ""}")
        }
        continue
      }
      if (readsSomethingOfItsOwn(node)) {
        return false
      }
      if (hasLabel(node)) {
        texts.add(node)
      }
      for (i in 0 until node.childCount) {
        node.getChild(i)?.let(queue::add)
      }
    }
    if (texts.isEmpty()) {
      return false
    }
    val readByItems = texts.all { text -> items.any { item -> itemReads(item, text) } }
    if (readByItems) {
      LogUtils.v(TAG, "The cover reads only text that other items read: %s", cover)
    }
    return readByItems
  }

  /** Whether [node] has text, a content description or a hint, which a view that reads it says. */
  private fun hasLabel(node: AccessibilityNodeInfoCompat): Boolean =
    !TextUtils.isEmpty(node.text) ||
      !TextUtils.isEmpty(node.contentDescription) ||
      !TextUtils.isEmpty(node.hintText)

  /**
   * Whether [node] has a state, a check state, a range or a card label, which a view that reads it
   * says, as AccessibilityNodeInfoUtils.isSpeakingNode counts it.
   */
  private fun readsSomethingOfItsOwn(node: AccessibilityNodeInfoCompat): Boolean =
    !TextUtils.isEmpty(node.stateDescription) ||
      node.isCheckable ||
      node.rangeInfo != null ||
      LynxCards.label(node) != null

  /**
   * Whether the item with [item]'s bounds and label reads [text]: its label holds each of the text's
   * text, content description and hint, or [text] is a text field that can't be focused under the
   * item's bounds.
   */
  private fun itemReads(item: Pair<Rect, String>, text: AccessibilityNodeInfoCompat): Boolean {
    val (bounds, label) = item
    val parts = listOf(text.text, text.contentDescription, text.hintText).filterNot(TextUtils::isEmpty)
    if (parts.all { label.contains(it.toString()) }) {
      return true
    }
    return Role.getRole(text) == Role.ROLE_EDIT_TEXT &&
      !text.isFocusable &&
      bounds.contains(Rect().also(text::getBoundsInScreen))
  }

  /**
   * Whether [node] is a silent cover of its window: a view with nothing to speak, a pager or list
   * read only as its role, or a view that reads only text that other items show, covering most of
   * an app window. TikTok's first item in its window is such a frame, read as "Unlabelled" whenever
   * the app opens.
   */
  @JvmStatic
  fun coversWindowSilently(node: AccessibilityNodeInfoCompat): Boolean {
    // A pager or list is read as its role even with nothing else to say; one with a label isn't
    // silent.
    val readOnlyAsRole =
      node.isScrollable && TextUtils.isEmpty(node.text) && TextUtils.isEmpty(node.contentDescription)
    val window = AccessibilityNodeInfoUtils.getWindow(node) ?: return false
    if (window.type != AccessibilityWindowInfo.TYPE_APPLICATION) {
      return false
    }
    val windowBounds = Rect().also(window::getBoundsInScreen)
    val nodeBounds = Rect().also(node::getBoundsInScreen)
    if (!coversMostOf(nodeBounds, windowBounds)) {
      return false
    }
    return readOnlyAsRole ||
      !AccessibilityNodeInfoUtils.isSpeakingNode(node, null) ||
      speaksOnlyTextOfOtherItems(node, windowBounds)
  }

  /**
   * Returns the first item after [first], the first item of a window in [strategy]'s order, that
   * [filter] accepts and that has something to speak, if [first] is a silent cover of its window;
   * otherwise [first]. Focus that a window gets first then goes to an item that is read.
   */
  @JvmStatic
  fun firstSpokenItemAfterSilentCover(
    first: AccessibilityNodeInfoCompat?,
    strategy: TraversalStrategy,
    filter: Filter<AccessibilityNodeInfoCompat>,
  ): AccessibilityNodeInfoCompat? {
    if (first == null || !coversWindowSilently(first)) {
      return first
    }
    val spoken =
      TraversalStrategyUtils.searchFocus(
        strategy,
        first,
        TraversalStrategy.SEARCH_FOCUS_FORWARD,
        filter.and(
          Filter.node { node ->
            AccessibilityNodeInfoUtils.isSpeakingNode(node, strategy.speakingNodesCache) &&
              !(node.isScrollable && !node.isEditable)
          }
        ),
      )
    if (spoken != null) {
      LogUtils.d(TAG, "The window's first item is a silent cover; the first item read is focused")
    }
    return spoken ?: first
  }

  /** Most nodes read to find the item under the finger. */
  private const val MAX_NODES = 1500

  /**
   * Returns the smallest node under [root] at [x], [y] that would be focused, has something to
   * speak, does not scroll and is not drawn under [cover], or null. A text field that scrolls
   * counts. A scrim or overlay drawn over the page keeps its own hover. An item drawn under the
   * cover counts when the cover is a silent layer over it in the same page of a pager.
   *
   * Only bounds are read to collect the nodes under the finger. The nodes are then checked from
   * the smallest, which asks the app about their children, until one is found: checking every
   * container under the finger blocked the main thread for up to half a second on TikTok.
   */
  @VisibleForTesting
  @JvmStatic
  fun smallestSpeakingItemAt(
    root: AccessibilityNodeInfoCompat,
    x: Int,
    y: Int,
    cover: AccessibilityNodeInfoCompat? = null,
  ): AccessibilityNodeInfoCompat? {
    val underFinger = ArrayList<Pair<AccessibilityNodeInfoCompat, Long>>()
    val bounds = Rect()
    val queue = ArrayDeque<AccessibilityNodeInfoCompat>()
    queue.add(root)
    var read = 0
    while (queue.isNotEmpty() && read < MAX_NODES) {
      val node = queue.removeFirst()
      read++
      if (!node.isVisibleToUser) {
        continue
      }
      node.getBoundsInScreen(bounds)
      if (!bounds.contains(x, y)) {
        continue
      }
      // A pager or list is no item of its own: TikTok's feed pager is as large as the "Video" view
      // on its page, and is read only as "Page".
      if (node != cover && !(node.isScrollable && !node.isEditable)) {
        underFinger.add(node to bounds.width().toLong() * bounds.height())
      }
      for (i in 0 until node.childCount) {
        node.getChild(i)?.let(queue::add)
      }
    }
    underFinger.sortBy { it.second }
    val coverPath = cover?.let(::pathToRoot)
    val cache = HashMap<AccessibilityNodeInfoCompat, Boolean>()
    for ((node, _) in underFinger) {
      if (
        AccessibilityNodeInfoUtils.shouldFocusNode(node, cache) &&
          AccessibilityNodeInfoUtils.isSpeakingNode(node, cache) &&
          (coverPath == null ||
            !isDrawnUnder(node, coverPath) ||
            isSilentLayerOf(node, coverPath))
      ) {
        return node
      }
    }
    return null
  }

  /**
   * Whether the cover whose path to the root is [coverPath] is a silent layer over [node] in the
   * page of a pager: the nearest scrolling view that holds them both is a pager. On many of
   * TikTok's videos, the frame with no label is drawn over the whole page, its buttons and its
   * "Video" view included, and takes every touch. A scrim or overlay over the content of the
   * window, such as a dialog's, is outside the pages and no such layer.
   */
  @VisibleForTesting
  @JvmStatic
  fun isSilentLayerOf(
    node: AccessibilityNodeInfoCompat,
    coverPath: List<AccessibilityNodeInfoCompat>,
  ): Boolean {
    // A node that holds the cover, such as the page itself, isn't under it.
    if (coverPath.indexOf(node) > 0) return false
    var parent: AccessibilityNodeInfoCompat? = node.parent
    var depth = 0
    while (parent != null && depth <= MAX_DEPTH) {
      val index = coverPath.indexOf(parent)
      if (index > 0) {
        for (i in index until coverPath.size) {
          val ancestor = coverPath[i]
          if (ancestor.isScrollable && !ancestor.isEditable) {
            return Role.getRole(ancestor) == Role.ROLE_PAGER
          }
        }
        return false
      }
      parent = parent.parent
      depth++
    }
    return false
  }

  /** [node] and its ancestors, from [node] up to the root. */
  private fun pathToRoot(node: AccessibilityNodeInfoCompat): List<AccessibilityNodeInfoCompat> {
    val path = ArrayList<AccessibilityNodeInfoCompat>()
    var current: AccessibilityNodeInfoCompat? = node
    while (current != null && path.size <= MAX_DEPTH) {
      path.add(current)
      current = current.parent
    }
    return path
  }

  private const val MAX_DEPTH = 60

  /**
   * Whether [node] is drawn under the cover whose path to the root is [coverPath]: [node] holds the
   * cover, or below their nearest common ancestor the branch with [node] is drawn before the branch
   * with the cover. The drawing order of the two branches decides; if Android reports the same for
   * both, the later child is taken as drawn over the earlier one. An item inside the cover is drawn
   * over it.
   */
  @VisibleForTesting
  @JvmStatic
  fun isDrawnUnder(
    node: AccessibilityNodeInfoCompat,
    coverPath: List<AccessibilityNodeInfoCompat>,
  ): Boolean {
    val cover = coverPath.firstOrNull() ?: return false
    if (coverPath.indexOf(node) > 0) {
      return true
    }
    var child: AccessibilityNodeInfoCompat = node
    var parent: AccessibilityNodeInfoCompat? = node.parent
    var depth = 0
    while (parent != null && depth <= MAX_DEPTH) {
      if (parent == cover) {
        return false
      }
      val index = coverPath.indexOf(parent)
      if (index > 0) {
        val coverBranch = coverPath[index - 1]
        val nodeOrder = child.drawingOrder
        val coverOrder = coverBranch.drawingOrder
        val under =
          if (nodeOrder != coverOrder) nodeOrder < coverOrder
          else childIndex(parent, child) < childIndex(parent, coverBranch)
        LogUtils.v(
          TAG,
          "Drawn %s the cover: %s (order %d) against %s (order %d)",
          if (under) "under" else "over",
          child.viewIdResourceName,
          nodeOrder,
          coverBranch.viewIdResourceName,
          coverOrder,
        )
        return under
      }
      child = parent
      parent = parent.parent
      depth++
    }
    return false
  }

  private fun childIndex(parent: AccessibilityNodeInfoCompat, child: AccessibilityNodeInfoCompat): Int {
    for (i in 0 until parent.childCount) {
      if (parent.getChild(i) == child) {
        return i
      }
    }
    return -1
  }

  /** Whether [node] covers at least [MOST_OF_WINDOW] of [window]'s area. */
  @JvmStatic
  fun coversMostOf(node: Rect, window: Rect): Boolean {
    val overlap = Rect()
    if (window.isEmpty || !overlap.setIntersect(node, window)) {
      return false
    }
    val overlapArea = overlap.width().toLong() * overlap.height()
    val windowArea = window.width().toLong() * window.height()
    return overlapArea >= MOST_OF_WINDOW * windowArea
  }

  @VisibleForTesting
  fun clear() {
    clearStart()
  }
}
