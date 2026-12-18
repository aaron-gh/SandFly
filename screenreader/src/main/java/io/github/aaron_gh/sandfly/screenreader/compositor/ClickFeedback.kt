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

package io.github.aaron_gh.sandfly.screenreader.compositor

import android.content.Context
import android.os.SystemClock
import android.text.TextUtils
import android.view.accessibility.AccessibilityEvent
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import com.google.common.collect.ImmutableList
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.compositor.rule.EventTypeViewClickedFeedbackRule
import io.github.aaron_gh.sandfly.screenreader.scripting.Scripts
import io.github.aaron_gh.sandfly.screenreader.soundthemes.EventSounds
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils
import io.github.aaron_gh.sandfly.utils.Performance.EventId

/**
 * Feedback for the clicks SandFly sends itself, with a double tap, the activation key or a braille
 * display.
 *
 * The click sound and vibration are given as the click is sent. A new state, such as "On", is said
 * as soon as the app has carried the click out, interrupting what was said about the item. Without
 * this, both wait for the app's click event, which is handled 150 ms after it arrives so that the
 * item has time to update. The app's reports of the same click and state then give nothing more.
 *
 * Apps that update the item later than the click still have its state said from their own events.
 */
class ClickFeedback(
  private val compositor: Compositor,
  private val context: Context,
  private val globalVariables: GlobalVariables,
) {

  /**
   * Sends a click on [target] with [click] and gives its feedback. Returns what [click] returned.
   */
  fun click(target: AccessibilityNodeInfoCompat, eventId: EventId?, click: () -> Boolean): Boolean {
    compositor.giveClickCues(eventId)
    // Read after the cues, since a child that isn't cached waits for the app.
    val items = itemsWithState(target)
    val before = items?.let { stateOf(it) }
    // A button that expands an item above it, such as the expand button of a notification.
    val expander = if (items == null) expandableAncestor(target) else null
    val expandedBefore = expander?.let { expandedState(it) }
    val start = SystemClock.uptimeMillis()
    val success = click()
    val sent = SENT.add(start, SystemClock.uptimeMillis(), target.packageName?.toString())
    if (success && expander != null && expander.refresh()) {
      val sound = expandSound(expandedBefore, expandedState(expander))
      if (sound != -1 && !Scripts.isSilenced(target)) {
        EventSounds.play(sound)
      }
    }
    if (!success || items == null) {
      return success
    }
    // The copies are only updated by the app's events, which wait until this returns.
    if (!items.all { it.refresh() }) {
      return true
    }
    val after = stateOf(items) ?: return true
    if (TextUtils.equals(after.text, before?.text) || Scripts.isSilenced(after.node)) {
      return true
    }
    sent.said = after.text.toString()
    compositor.sayClickState(after.node, after.text, eventId)
    return true
  }

  /**
   * [feedback] for an app's [event], without what was already given for a click SandFly sent.
   * [type] is the compositor's event type.
   */
  fun filter(
    type: Int,
    event: AccessibilityEvent,
    source: AccessibilityNodeInfoCompat?,
    feedback: EventFeedback,
  ): EventFeedback {
    if (
      (type != Compositor.EVENT_TYPE_VIEW_CLICKED &&
        type != Compositor.EVENT_TYPE_WINDOW_CONTENT_CHANGED) || SENT.isEmpty()
    ) {
      return feedback
    }
    val time = event.eventTime
    val cuesGiven =
      type == Compositor.EVENT_TYPE_VIEW_CLICKED &&
        SENT.takeClickEvent(time, event.packageName?.toString())
    val tts = feedback.ttsOutput().orElse(null)
    val said =
      !TextUtils.isEmpty(tts) &&
        (SENT.isSaid(time, tts.toString()) ||
          (source != null && SENT.isSaid(time, stateDescriptionOf(source))))
    if (!cuesGiven && !said) {
      return feedback
    }
    val builder = feedback.toBuilder()
    if (cuesGiven) {
      builder.setEarcon(-1).setSecondEarcon(-1).setExtraEarcons(ImmutableList.of()).setHaptic(-1)
    }
    if (said) {
      // The state's sound played with it.
      builder.setTtsOutput(java.util.Optional.of("")).setExtraEarcons(ImmutableList.of())
    }
    return builder.build()
  }

  /**
   * [target] and its children whose state a click says, as copies, or null if the click says no
   * state for any of them.
   */
  private fun itemsWithState(target: AccessibilityNodeInfoCompat): List<AccessibilityNodeInfoCompat>? {
    val items = ArrayList<AccessibilityNodeInfoCompat>()
    items += copy(target)
    var any = hasState(target)
    for (i in 0 until minOf(target.childCount, MAX_CHILDREN)) {
      val child = target.getChild(i) ?: continue
      if (child.isCheckable || !TextUtils.isEmpty(AccessibilityNodeInfoUtils.getState(child))) {
        items += child
        any = true
      }
    }
    return if (any) items else null
  }

  private class State(val node: AccessibilityNodeInfoCompat, val text: CharSequence)

  /**
   * What a click says of [items], the target first: a checked state, as the app's click event says
   * it, or else a state description, as the app's state change event says it.
   */
  private fun stateOf(items: List<AccessibilityNodeInfoCompat>): State? {
    for (node in items) {
      val checked =
        EventTypeViewClickedFeedbackRule.getNodeCheckedStateText(node, context, globalVariables)
      if (!TextUtils.isEmpty(checked)) {
        return State(node, checked)
      }
    }
    val opened = AccessibilityNodeFeedbackUtils.getCollapsedOrExpandedStateText(items[0], context)
    if (!TextUtils.isEmpty(opened)) {
      return State(items[0], opened)
    }
    for (node in items) {
      val description = stateDescriptionOf(node)
      if (!TextUtils.isEmpty(description)) {
        return State(node, description)
      }
    }
    return null
  }

  private fun stateDescriptionOf(node: AccessibilityNodeInfoCompat): String =
    AccessibilityNodeFeedbackUtils.getNodeStateDescription(node, context, globalVariables)
      .toString()

  /**
   * A copy of the nearest of the first [MAX_ANCESTORS] ancestors of [node] that can be expanded or
   * collapsed, or null.
   */
  private fun expandableAncestor(node: AccessibilityNodeInfoCompat): AccessibilityNodeInfoCompat? {
    var ancestor = node.parent
    for (i in 0 until MAX_ANCESTORS) {
      if (ancestor == null) return null
      if (expandedState(ancestor) != null) return copy(ancestor)
      ancestor = ancestor.parent
    }
    return null
  }

  private fun hasState(node: AccessibilityNodeInfoCompat): Boolean =
    node.isCheckable ||
      AccessibilityNodeInfoUtils.isExpandable(node) ||
      AccessibilityNodeInfoUtils.isCollapsible(node) ||
      !TextUtils.isEmpty(AccessibilityNodeInfoUtils.getState(node))

  @Suppress("DEPRECATION") // A copy, so that refreshing it leaves other holders' nodes alone.
  private fun copy(node: AccessibilityNodeInfoCompat) = AccessibilityNodeInfoCompat.obtain(node)

  companion object {
    // Each child not in the cache waits for the app before the click.
    private const val MAX_CHILDREN = 8
    // The expand button of a notification is a few levels below the notification.
    private const val MAX_ANCESTORS = 8

    /**
     * Whether [node] is expanded, as its Expand or Collapse action tells, or null if it has neither
     * or both.
     */
    @JvmStatic
    fun expandedState(node: AccessibilityNodeInfoCompat): Boolean? {
      val expandable = AccessibilityNodeInfoUtils.isExpandable(node)
      val collapsible = AccessibilityNodeInfoUtils.isCollapsible(node)
      return if (expandable == collapsible) null else collapsible
    }

    /**
     * The Expanded or Collapsed sound for an item that a click changed from [before] to [after], as
     * [expandedState] gives them, if the theme gives it a sound, or -1.
     */
    @JvmStatic
    fun expandSound(before: Boolean?, after: Boolean?): Int =
      when {
        before == null || after == null || before == after -> -1
        after -> EventSounds.ifSet(R.id.item_expanded)
        else -> EventSounds.ifSet(R.id.item_collapsed)
      }

    private val SENT = SentClicks(SystemClock::uptimeMillis)

    /**
     * Whether [stateDescription], reported by an app at [eventTime], was already said for a click
     * SandFly sent.
     */
    @JvmStatic
    fun isSaid(eventTime: Long, stateDescription: CharSequence?): Boolean =
      !TextUtils.isEmpty(stateDescription) && SENT.isSaid(eventTime, stateDescription.toString())

    /** Forgets every click, such as when SandFly turns off. */
    @JvmStatic
    fun clear() = SENT.clear()
  }
}

/**
 * The clicks SandFly sent, by the [clock] time they were sent and returned, with the state said for
 * each. Apps send a click's events with the time they sent them. Most send its click event while
 * carrying it out, before the click returns; web content and some apps carry it out afterwards.
 */
class SentClicks(private val clock: () -> Long) {
  class Click(val start: Long, val end: Long, val packageName: String?) {
    /** The state said as soon as the click was carried out, or null. */
    var said: String? = null
    /** Whether the app's click event for it has been matched. */
    var eventTaken = false
  }

  private val clicks = RecentItems<Click>(MAX_CLICKS, MAX_AGE_MS, clock)

  fun add(start: Long, end: Long, packageName: String? = null): Click =
    Click(start, end, packageName).also { clicks.add(it) }

  fun isEmpty(): Boolean = clicks.isEmpty()

  /**
   * Whether a click event that [packageName] sent at [eventTime] is the app's report of a click
   * SandFly sent: the first from that app since the click was sent, and within [CLICK_EVENT_MS] of
   * its return. Each click matches one event.
   */
  fun takeClickEvent(eventTime: Long, packageName: String?): Boolean {
    val click =
      clicks.find {
        !it.eventTaken &&
          (it.packageName == null || packageName == null || it.packageName == packageName) &&
          eventTime >= it.start - CLOCK_SLACK_MS &&
          eventTime <= it.end + CLICK_EVENT_MS
      } ?: return false
    click.eventTaken = true
    return true
  }

  /**
   * Whether [text], reported at [eventTime] by an event sent while or soon after a click was
   * carried out, is the state said for that click.
   */
  fun isSaid(eventTime: Long, text: String): Boolean =
    clicks.find {
      val said = it.said
      said != null &&
        eventTime >= it.start - CLOCK_SLACK_MS &&
        eventTime <= it.end + REPORT_MS &&
        said.trim().equals(text.trim(), ignoreCase = true)
    } != null

  fun clear() = clicks.removeAll { true }

  private companion object {
    // Event times and the clock are both whole milliseconds of uptime.
    const val CLOCK_SLACK_MS = 1L
    // Web content and apps that carry out a click on another thread send its event after the click
    // returns, in testing 26 ms after.
    const val CLICK_EVENT_MS = 1_000L
    // Apps report a state change up to 100 ms after it, and some a frame or two after that.
    const val REPORT_MS = 600L
    const val MAX_CLICKS = 8
    // The click event is handled 150 ms after it arrives, and a busy app holds it back further.
    const val MAX_AGE_MS = 10_000L
  }
}
