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
package io.github.aaron_gh.sandfly.screenreader.review

import android.accessibilityservice.AccessibilityService
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.Feedback
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.compositor.OwnInputFocus
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.AccessibilityFocusMonitor
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.NavigationTarget
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.TraversalTreeCache
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.action.NavigationAction
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.AccessibilityFocusActionHistory
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.AccessibilityFocusActionHistory.WEB_BOUNDARY_FOCUS_TIMEOUT_MS
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionInfo
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionRecord
import io.github.aaron_gh.sandfly.screenreader.keyboard.KeyComboManagerHelper
import io.github.aaron_gh.sandfly.screenreader.keyboard.SandFlyPhysicalKeyboardShortcut
import io.github.aaron_gh.sandfly.screenreader.keyboard.SandFlyPhysicalKeyboardShortcut as Key
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils
import io.github.aaron_gh.sandfly.utils.Filter
import io.github.aaron_gh.sandfly.utils.FocusFinder
import io.github.aaron_gh.sandfly.utils.Performance.EventId
import io.github.aaron_gh.sandfly.utils.Role
import io.github.aaron_gh.sandfly.utils.WebInterfaceUtils
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem
import io.github.aaron_gh.sandfly.utils.output.SpeechController
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions
import io.github.aaron_gh.sandfly.utils.traversal.OrderedTraversalStrategy
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategyUtils

/**
 * Moves SandFly focus through the tree of items as apps build it: to the item that contains the
 * focused one, the first item it contains, and the items beside it, including containers that
 * focus otherwise skips. Also moves input focus and SandFly focus together to the next or previous
 * item that can take input focus, as Tab does on a computer.
 */
class ObjectNavigation(
  private val service: AccessibilityService,
  private val pipeline: Pipeline.FeedbackReturner,
  private val focusMonitor: AccessibilityFocusMonitor,
  private val focusHistory: AccessibilityFocusActionHistory.Reader?,
) {
  private val webFocus = WebFocusRequest()

  /** A native Tab uses the app's tab order when it starts from the same web item as the reader. */
  fun webInputFocus(): AccessibilityNodeInfoCompat? {
    val focus = focusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false)
    return focus?.takeIf {
      WebInterfaceUtils.supportsWebActions(it) && (it.isFocused || it == focusMonitor.inputFocus)
    }
  }

  /** Makes the web field selected with Enter take the keys typed after activation. */
  fun focusWebFieldForActivation() {
    val target = focusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false) ?: return
    if (target.isEditable && !target.isFocused && WebInterfaceUtils.supportsWebActions(target)) {
      requestInputFocus(target)
    }
  }

  /** Follows the matching focus event when a web move selects its target asynchronously. */
  fun onAccessibilityEvent(event: AccessibilityEvent) {
    when (event.eventType) {
      AccessibilityEvent.TYPE_TOUCH_INTERACTION_START,
      AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> webFocus.clear()
      AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED -> {
        if (focusHistory == null ||
          !webFocus.isWaitingFor(SystemClock.uptimeMillis()) ||
          !webFocus.isWaitingFor(event.eventTime)) {
          return
        }
        val record = focusHistory.matchFocusActionRecordFromEvent(event)
        val target = webFocus.take(event.eventTime, record, focusHistory.lastFocusActionRecord)
        if (target != null && target.isEnabled && target.isFocusable) focusInput(target)
      }
    }
  }

  /** Runs an object navigation keyboard action. Returns false for actions it doesn't have. */
  fun perform(action: SandFlyPhysicalKeyboardShortcut, eventId: EventId?): Boolean {
    when (action) {
      Key.OBJECT_PARENT -> parent(eventId)
      Key.OBJECT_FIRST_CHILD -> firstChild(eventId)
      Key.OBJECT_NEXT -> sibling(forward = true, eventId)
      Key.OBJECT_PREVIOUS -> sibling(forward = false, eventId)
      Key.NAVIGATE_NEXT_FOCUSABLE -> focusable(forward = true, eventId)
      Key.NAVIGATE_PREVIOUS_FOCUSABLE -> focusable(forward = false, eventId)
      else -> return false
    }
    return true
  }

  /** SandFly focus, or input focus when there is none, or the active window. */
  private fun current(): AccessibilityNodeInfoCompat? =
    focusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false)
      ?: focusMonitor.inputFocus
      ?: service.rootInActiveWindow?.let { AccessibilityNodeInfoCompat.wrap(it) }

  private fun parent(eventId: EventId?) {
    var node = current()?.parent
    while (node != null && !node.isVisibleToUser) {
      node = node.parent
    }
    if (node == null) {
      speak(R.string.object_navigation_no_parent, eventId)
      return
    }
    focus(node, eventId)
  }

  private fun firstChild(eventId: EventId?) {
    val node = current()
    val child = node?.let { visibleChildren(it).firstOrNull() }
    if (child == null) {
      speak(R.string.object_navigation_no_child, eventId)
      return
    }
    focus(child, eventId)
  }

  private fun sibling(forward: Boolean, eventId: EventId?) {
    val node = current()
    val siblings = node?.parent?.let { visibleChildren(it) }.orEmpty()
    val index = siblings.indexOf(node)
    val target = if (index < 0) null else siblings.getOrNull(if (forward) index + 1 else index - 1)
    if (target == null) {
      speak(
        if (forward) R.string.object_navigation_no_next else R.string.object_navigation_no_previous,
        eventId,
      )
      return
    }
    focus(target, eventId)
  }

  private fun visibleChildren(node: AccessibilityNodeInfoCompat): List<AccessibilityNodeInfoCompat> =
    (0 until node.childCount).mapNotNull { node.getChild(it) }.filter { it.isVisibleToUser }

  /**
   * Moves to the next or previous item that can take input focus, in reading order, going round
   * the window at its ends.
   */
  private fun focusable(forward: Boolean, eventId: EventId?) {
    val start = current() ?: return
    val direction =
      if (forward) TraversalStrategy.SEARCH_FOCUS_FORWARD else TraversalStrategy.SEARCH_FOCUS_BACKWARD
    webFocus.clear()
    val inWeb = WebInterfaceUtils.supportsWebActions(start)
    if (inWeb && moveWebFocusable(start, direction, eventId)) return

    // The native traversal does not contain the page's descendants. At the end of the page,
    // continue in the surrounding controls from the node that represents the whole WebView.
    val pivot = if (inWeb) outerWebNode(start) else start
    // The window's root and reading order that swipes saved, when they hold the focused node: reading
    // the root again waits for the app, and building the order reads the whole window.
    val savedRoot = TraversalTreeCache.rootFor(pivot)
    // Whether the root was read from the window for an order built from it.
    val rootRead = savedRoot == null || TraversalTreeCache.savedRootRead()
    val root = savedRoot ?: AccessibilityNodeInfoUtils.getRoot(pivot) ?: return
    val strategy =
      TraversalTreeCache.get(root, pivot)
        ?: TraversalStrategyUtils.getTraversalStrategy(root, FocusFinder(service), direction).also {
          if (it is OrderedTraversalStrategy && !it.missesChildren()) {
            TraversalTreeCache.put(root, it, rootRead)
          }
        }
    val takesFocus =
      object : Filter<AccessibilityNodeInfoCompat>() {
        override fun accept(node: AccessibilityNodeInfoCompat?): Boolean =
          node != null &&
            node.isVisibleToUser &&
            node.isEnabled &&
            AccessibilityNodeInfoUtils.isFocusable(node)
      }
    // As Android's own Tab, a scrolling container takes input focus only when nothing in it can:
    // lists and scroll views give focus to their items first.
    val filter =
      object : Filter<AccessibilityNodeInfoCompat>() {
        override fun accept(node: AccessibilityNodeInfoCompat?): Boolean =
          node != null &&
            (isWebView(node) ||
              (takesFocus.accept(node) &&
                !(AccessibilityNodeInfoUtils.isScrollable(node) &&
                  AccessibilityNodeInfoUtils.hasMatchingDescendant(node, takesFocus))))
      }

    var after = pivot
    val tried = mutableSetOf<AccessibilityNodeInfoCompat>()
    while (true) {
      val target = TraversalStrategyUtils.searchFocus(strategy, after, direction, filter) ?: break
      if (!tried.add(target)) break
      if (moveToFocusable(target, direction, eventId)) return
      after = target
    }
    (strategy as? OrderedTraversalStrategy)?.dumpTree()?.let { order ->
      for (node in if (forward) order else order.asReversed()) {
        if (node !in tried && filter.accept(node) && moveToFocusable(node, direction, eventId)) return
      }
    }
    speak(R.string.no_focusable_item, eventId)
  }

  private fun isWebView(node: AccessibilityNodeInfoCompat): Boolean =
    node.isVisibleToUser && Role.getRole(node) == Role.ROLE_WEB_VIEW &&
      WebInterfaceUtils.supportsWebActions(node)

  private fun moveToFocusable(
    target: AccessibilityNodeInfoCompat,
    direction: Int,
    eventId: EventId?,
  ): Boolean {
    if (isWebView(target)) return moveWebFocusable(target, direction, eventId)
    // Read the item before requesting input focus, which waits for the app.
    focus(target, eventId, direction)
    focusInput(target)
    return true
  }

  private fun moveWebFocusable(
    start: AccessibilityNodeInfoCompat,
    direction: Int,
    eventId: EventId?,
  ): Boolean {
    val action = NavigationAction.Builder()
      .setAction(NavigationAction.DIRECTIONAL_NAVIGATION)
      .setTarget(NavigationTarget.TARGET_HTML_ELEMENT_FOCUSABLE_ITEM)
      .setDirection(direction)
      .setShouldContinueOutsideWeb(true)
      .build()
    val requestedAt = SystemClock.uptimeMillis()
    if (!pipeline.returnFeedback(eventId, Feedback.webDirectionHtml(start, action))) return false
    webFocus.begin(action, requestedAt, start.windowId)
    return true
  }

  /** Outermost web node in the native traversal order, above any iframe documents. */
  private fun outerWebNode(start: AccessibilityNodeInfoCompat): AccessibilityNodeInfoCompat {
    var outer = start
    var parent = start.parent
    while (parent != null) {
      if (WebInterfaceUtils.supportsWebActions(parent)) outer = parent
      parent = parent.parent
    }
    return outer
  }

  /**
   * Moves SandFly focus to [node]. With a search [direction], the move is a navigation in that
   * direction, which speaks the item before the focus action. No input mode: keyboard navigation
   * would give the item input focus before speaking it, which the caller does after.
   */
  private fun focus(node: AccessibilityNodeInfoCompat, eventId: EventId?, direction: Int? = null) {
    val info = FocusActionInfo.builder().setSourceAction(FocusActionInfo.LOGICAL_NAVIGATION)
    if (direction != null) {
      info.setNavigationAction(
        NavigationAction.Builder()
          .setAction(NavigationAction.DIRECTIONAL_NAVIGATION)
          .setDirection(direction)
          .build()
      )
    }
    pipeline.returnFeedback(eventId, Feedback.focus(node, info.build()).setForceRefocus(true))
    // A container with no name of its own says nothing else, so it says what it is.
    val role = Role.getRole(node)
    if (
      node.text.isNullOrBlank() &&
        node.contentDescription.isNullOrBlank() &&
        (role == Role.ROLE_NONE || role == Role.ROLE_VIEW_GROUP)
    ) {
      val count = visibleChildren(node).size
      if (count == 0) return
      pipeline.returnFeedback(
        eventId,
        Feedback.speech(
          service.resources.getQuantityString(R.plurals.object_navigation_group, count, count),
          QUEUED_OPTIONS,
        ),
      )
    }
  }

  private fun speak(textRes: Int, eventId: EventId?) {
    pipeline.returnFeedback(eventId, Feedback.speech(service.getString(textRes), SPEAK_OPTIONS))
  }

  /** Requests input focus according to the active keymap after moving the reading focus. */
  private fun focusInput(target: AccessibilityNodeInfoCompat) {
    if (KeyComboManagerHelper.isTextField(target) &&
      !KeyComboManagerHelper.tabStartsEditing(service)) {
      return
    }
    requestInputFocus(target)
  }

  private fun requestInputFocus(target: AccessibilityNodeInfoCompat) {
    OwnInputFocus.note(target)
    TraversalTreeCache.onOwnInputFocus(target.windowId)
    target.performAction(AccessibilityNodeInfoCompat.ACTION_FOCUS)
  }

  /** At most one command can still set input focus. An unconfirmed move expires quietly. */
  internal class WebFocusRequest {
    private var action: NavigationAction? = null
    private var requestedAt = 0L
    private var windowId = -1

    fun begin(action: NavigationAction, time: Long, windowId: Int) {
      this.action = action
      requestedAt = time
      this.windowId = windowId
    }

    fun clear() {
      action = null
    }

    fun isWaitingFor(eventTime: Long): Boolean {
      if (eventTime - requestedAt >= WEB_BOUNDARY_FOCUS_TIMEOUT_MS) clear()
      return action != null && eventTime >= requestedAt
    }

    fun take(
      eventTime: Long,
      record: FocusActionRecord?,
      latest: FocusActionRecord?,
    ): AccessibilityNodeInfoCompat? {
      if (!isWaitingFor(eventTime)) return null
      if (latest != null && latest.extraInfo.navigationAction !== action &&
        latest.actionTime > requestedAt) {
        clear()
        return null
      }
      if (record == null || record.extraInfo.navigationAction !== action) return null
      val target = record.focusedNode
      if (target.windowId != windowId) return null
      clear()
      return target
    }
  }

  private companion object {
    private val QUEUED_OPTIONS: SpeakOptions =
      SpeakOptions.create()
        .setQueueMode(SpeechController.QUEUE_MODE_QUEUE)
        .setFlags(FeedbackItem.FLAG_NO_HISTORY or FeedbackItem.FLAG_FORCE_FEEDBACK_ALL)

    private val SPEAK_OPTIONS: SpeakOptions =
      SpeakOptions.create()
        .setQueueMode(SpeechController.QUEUE_MODE_INTERRUPT)
        .setFlags(FeedbackItem.FLAG_NO_HISTORY or FeedbackItem.FLAG_FORCE_FEEDBACK_ALL)
  }
}
