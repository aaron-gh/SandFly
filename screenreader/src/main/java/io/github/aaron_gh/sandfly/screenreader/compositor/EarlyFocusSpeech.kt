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

package io.github.aaron_gh.sandfly.screenreader.compositor

import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.TraversalTreeCache
import io.github.aaron_gh.sandfly.utils.AccessibilityEventUtils
import java.util.Locale

/** What Backtalk already did for an app's focus event before it arrived. */
enum class EarlyFocusMatch {
  /** Nothing: the event is handled as usual. */
  NONE,

  /** Its focus was spoken early, and the state that follows focus updated, so it is not spoken. */
  SPOKEN,

  /**
   * The state that follows focus was updated for it, but speaking it early failed, so it is spoken
   * without updating the state again.
   */
  STATE_UPDATED,

  /**
   * It was sent before the latest focus handled early was set, so it is out of date, and speaking
   * it would cut off the newer focus.
   */
  STALE,
}

/** What a change of the content description of a node is to the focus spoken early. */
enum class DescriptionChange {
  /** Not a reaction to focus spoken early: handled as usual. */
  OTHER,

  /**
   * The app's reaction to the focus, which repeats what was spoken, such as the One UI launcher
   * adding "Column 2" to a folder item's name: not spoken.
   */
  REPEATS_SPOKEN,

  /**
   * The app's reaction to the focus, which replaces what was spoken, such as Samsung Gallery
   * replacing "Button" with the date of a picture, before the app's focus event was handled. The
   * focus event is then spoken, from the node with its new description, and the change is not.
   */
  REPLACES_SPOKEN_BEFORE_FOCUS_EVENT,

  /** As [REPLACES_SPOKEN_BEFORE_FOCUS_EVENT], after the focus event: the change is spoken. */
  REPLACES_SPOKEN,
}

/**
 * Remembers the nodes whose accessibility focus was spoken as soon as Backtalk focused them, so
 * that the app's focus events for them, which come later, are not spoken again, nor the content
 * descriptions the app gives them in reaction to the focus.
 *
 * Each node is remembered for one focus event, for at most [MAX_WAIT_MS].
 */
class EarlyFocusSpeech(clock: () -> Long = SystemClock::uptimeMillis) {
  private val records =
    EarlyFocusRecords<AccessibilityNodeInfoCompat>(MAX_NODES, MAX_WAIT_MS, clock)

  /**
   * The items whose content description the app replaced in reaction to focus spoken early, by
   * package and view ID. Their focus is spoken from the app's focus event.
   */
  private val describedOnFocus = RecentKeys(MAX_DESCRIBED_ON_FOCUS)

  /**
   * Remembers that [node]'s focus has been spoken as [spokenText], after the focus action that
   * started at [actionTime], in [SystemClock.uptimeMillis] time.
   */
  fun addSpoken(
    node: AccessibilityNodeInfoCompat,
    actionTime: Long,
    spokenText: CharSequence? = null,
  ) = records.addSpoken(node, actionTime, spokenText)

  /**
   * Remembers that the state that follows focus was updated for [node], after the focus action that
   * started at [actionTime], but speaking it failed.
   */
  fun addStateUpdated(node: AccessibilityNodeInfoCompat, actionTime: Long) =
    records.addStateUpdated(node, actionTime)

  /**
   * Forgets [node], which Backtalk has focused again without speaking it early, such as by touch,
   * so that its next focus event is spoken.
   */
  fun forget(node: AccessibilityNodeInfoCompat) = records.forget(node)

  /** Forgets every node, such as when the events waiting to be spoken are thrown away. */
  fun clear() = records.clear()

  /**
   * What [event] is to the focus spoken early: whether it is the first change of the content
   * description that the app made to a node in reaction to that focus, and whether the new
   * description repeats or replaces what was spoken. Later changes, and changes after the node or
   * another one was clicked or acted on, such as Play becoming Pause, are
   * [DescriptionChange.OTHER].
   *
   * An item whose description was replaced is remembered, so that its next focus is spoken from
   * the app's focus event, see [isDescribedOnFocus].
   */
  fun descriptionChangeFromFocus(event: AccessibilityEvent): DescriptionChange {
    when (event.eventType) {
      AccessibilityEvent.TYPE_VIEW_CLICKED,
      AccessibilityEvent.TYPE_VIEW_LONG_CLICKED -> {
        // Clicked some other way than by an action, such as by a gesture passed to the app.
        records.forgetSpokenFocus()
        return DescriptionChange.OTHER
      }
      AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED -> {}
      else -> return DescriptionChange.OTHER
    }
    records.forgetSpokenFocusBefore(lastNodeActionTime)
    if (
      (event.contentChangeTypes and AccessibilityEvent.CONTENT_CHANGE_TYPE_CONTENT_DESCRIPTION) ==
        0 || !records.hasSpokenFocus()
    ) {
      return DescriptionChange.OTHER
    }
    // Asked for only now, as it is a round trip to the app.
    val source = AccessibilityEventUtils.sourceCompat(event)
    val change =
      records.consumeDescriptionChange(
        source,
        event.eventTime,
        event.contentDescription ?: source?.contentDescription,
      )
    if (
      source != null &&
        (change == DescriptionChange.REPLACES_SPOKEN_BEFORE_FOCUS_EVENT ||
          change == DescriptionChange.REPLACES_SPOKEN)
    ) {
      describedOnFocusKey(source)?.let(describedOnFocus::add)
    }
    return change
  }

  /**
   * Whether the app replaced the content description of an item like [node], with the same package
   * and view ID, in reaction to focus spoken early. Until it is focused, such an item may describe
   * something else, such as "Button" for a picture in Samsung Gallery.
   */
  fun isDescribedOnFocus(node: AccessibilityNodeInfoCompat): Boolean =
    describedOnFocusKey(node)?.let(describedOnFocus::contains) ?: false

  /** Whether the state that follows focus has already been updated for [event], or it is stale. */
  fun isHandled(event: AccessibilityEvent): Boolean = match(event) != EarlyFocusMatch.NONE

  /** Returns what was already done for [event], without forgetting the node it matched. */
  fun match(event: AccessibilityEvent): EarlyFocusMatch = match(event, consume = false)

  /**
   * Returns what was already done for [event], and forgets the node it matched, so that a later
   * focus event for the same node is handled as usual.
   */
  fun consume(event: AccessibilityEvent): EarlyFocusMatch = match(event, consume = true)

  private fun match(event: AccessibilityEvent, consume: Boolean): EarlyFocusMatch {
    if (event.eventType != AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED) {
      return EarlyFocusMatch.NONE
    }
    // Only ask the event for its source, a round trip to the app, when a node could match it.
    val source = if (records.isEmpty()) null else AccessibilityEventUtils.sourceCompat(event)
    return records.match(source, event.eventTime, consume)
  }

  companion object {
    /** How long the app's focus event may take to arrive. */
    const val MAX_WAIT_MS = 2_000L

    /** How many nodes are remembered at once, for swipes faster than the app's events. */
    private const val MAX_NODES = 4

    /** How many kinds of item described only on focus are remembered. */
    private const val MAX_DESCRIBED_ON_FOCUS = 32

    /** The package and view ID of [node], or null if it has no view ID. */
    private fun describedOnFocusKey(node: AccessibilityNodeInfoCompat): String? {
      val viewId = node.viewIdResourceName
      if (viewId.isNullOrEmpty()) return null
      return "${node.packageName}/$viewId"
    }

    /**
     * Whether [description], which the app gave a node in reaction to its focus, repeats what was
     * spoken for the focus, [spokenText]: whether the first part of the description, up to the
     * first comma, was spoken, such as "Teams" of "Teams, Column 2". When either is unknown, it is
     * taken to repeat it.
     */
    @JvmStatic
    fun repeatsSpokenText(spokenText: CharSequence?, description: CharSequence?): Boolean {
      if (spokenText.isNullOrBlank() || description.isNullOrBlank()) return true
      val firstPart = description.toString().substringBefore(',').trim()
      if (firstPart.isEmpty()) return true
      return spokenText.toString().lowercase(Locale.ROOT).contains(firstPart.lowercase(Locale.ROOT))
    }

    /**
     * When Backtalk last performed an action other than focus on a node, such as a click, in
     * [SystemClock.uptimeMillis] time, or 0 if it has not.
     */
    @Volatile private var lastNodeActionTime = 0L

    /**
     * Notes that Backtalk performs [actionId] on a node. Description changes after a click or
     * another action that is not focus are the app's reaction to that action, not to the focus.
     */
    @JvmStatic
    fun onNodeAction(actionId: Int) {
      if (TraversalTreeCache.changesNodes(actionId)) {
        lastNodeActionTime = SystemClock.uptimeMillis()
      }
    }
  }
}

/** The rules of [EarlyFocusSpeech], for any kind of [item], so that they can be tested. */
class EarlyFocusRecords<T>(
  maxItems: Int,
  maxAgeMs: Long,
  clock: () -> Long,
  private val reactionMs: Long = REACTION_MS,
) {
  private class Entry<T>(
    val item: T,
    val spoken: Boolean,
    val actionTime: Long,
    val spokenText: CharSequence? = null,
  )

  private val entries = RecentItems<Entry<T>>(maxItems, maxAgeMs, clock)

  /**
   * The items whose focus was spoken early in the last [reactionMs], kept after their focus events
   * have used their [entries], as the app may change them in reaction to the focus after sending
   * the focus event. Each is kept for one change.
   */
  private val spokenFocus = RecentItems<Entry<T>>(maxItems, reactionMs, clock)

  /** When the latest focus action handled early started, or 0 if none has. */
  private var lastActionTime = 0L

  fun addSpoken(item: T, actionTime: Long, spokenText: CharSequence? = null) {
    val entry = Entry(item, spoken = true, actionTime, spokenText)
    add(entry)
    spokenFocus.add(entry)
  }

  fun addStateUpdated(item: T, actionTime: Long) = add(Entry(item, spoken = false, actionTime))

  /**
   * Each item has at most one entry, for its latest focus. The event of an earlier focus of it is
   * then stale, as that focus moved away before the latest one.
   */
  private fun add(entry: Entry<T>) {
    forget(entry.item)
    entries.add(entry)
    lastActionTime = maxOf(lastActionTime, entry.actionTime)
  }

  fun forget(item: T) {
    entries.removeAll { it.item == item }
    spokenFocus.removeAll { it.item == item }
  }

  fun clear() {
    entries.clear()
    spokenFocus.clear()
  }

  fun isEmpty(): Boolean = entries.isEmpty()

  fun hasSpokenFocus(): Boolean = !spokenFocus.isEmpty()

  /** Forgets the spoken focus of every item, such as when one of them is clicked. */
  fun forgetSpokenFocus() = spokenFocus.clear()

  /**
   * Forgets the spoken focus of the items focused before [actionTime], when an action other than
   * focus was performed. Changes after it are the app's reaction to that action.
   */
  fun forgetSpokenFocusBefore(actionTime: Long) {
    if (actionTime > 0) spokenFocus.removeAll { it.actionTime < actionTime }
  }

  /**
   * What a change of the description of [item] (null when not looked up) to [description], sent at
   * [eventTime], is to the focus spoken early.
   *
   * It is a reaction to the focus if it came within [reactionMs] after the latest focus action that
   * focused the item and spoke it early, and is the first change since. The item's spoken focus is
   * then forgotten, so that later changes are spoken. An [eventTime] of 0 is unknown, and not
   * matched.
   *
   * When the description replaces what was spoken, and the item's focus event has not been handled
   * yet, that event is left to be spoken, without updating the state that follows focus again.
   */
  fun consumeDescriptionChange(
    item: T?,
    eventTime: Long,
    description: CharSequence? = null,
  ): DescriptionChange {
    if (item == null || eventTime <= 0) return DescriptionChange.OTHER
    val entry =
      spokenFocus.removeFirst {
        it.item == item && eventTime >= it.actionTime && eventTime - it.actionTime <= reactionMs
      } ?: return DescriptionChange.OTHER
    if (EarlyFocusSpeech.repeatsSpokenText(entry.spokenText, description)) {
      return DescriptionChange.REPEATS_SPOKEN
    }
    if (entries.removeFirst { it === entry } != null) {
      entries.add(Entry(item, spoken = false, entry.actionTime))
      return DescriptionChange.REPLACES_SPOKEN_BEFORE_FOCUS_EVENT
    }
    return DescriptionChange.REPLACES_SPOKEN
  }

  /**
   * Returns what was already done for the focus event of [item] (null when not looked up) sent at
   * [eventTime], and, if [consume], forgets the entry it matched.
   *
   * The app sends its focus event while Backtalk performs the focus action, so after the action
   * started. An event sent before the latest focus action handled early started is stale: that
   * action took the focus away from its node. An [eventTime] of 0 is unknown.
   */
  fun match(item: T?, eventTime: Long, consume: Boolean): EarlyFocusMatch {
    if (item != null) {
      val matches: (Entry<T>) -> Boolean = {
        it.item == item && (eventTime <= 0 || eventTime >= it.actionTime)
      }
      val entry = if (consume) entries.removeFirst(matches) else entries.find(matches)
      if (entry != null) {
        return if (entry.spoken) EarlyFocusMatch.SPOKEN else EarlyFocusMatch.STATE_UPDATED
      }
    }
    return if (eventTime > 0 && eventTime < lastActionTime) {
      EarlyFocusMatch.STALE
    } else {
      EarlyFocusMatch.NONE
    }
  }

  companion object {
    /**
     * How long after a focus action that spoke its node early a change the app makes to the node
     * counts as its reaction to the focus.
     */
    const val REACTION_MS = 1_000L
  }
}

/** Keys remembered at most [maxKeys] at once, the one added longest ago forgotten first. */
class RecentKeys(private val maxKeys: Int) {
  private val keys = LinkedHashSet<String>()

  fun add(key: String) {
    keys.remove(key)
    keys.add(key)
    while (keys.size > maxKeys) keys.remove(keys.first())
  }

  fun contains(key: String): Boolean = key in keys
}

/**
 * Items remembered for at most [maxAgeMs] each, and at most [maxItems] at once, the oldest
 * forgotten first.
 */
class RecentItems<T>(
  private val maxItems: Int,
  private val maxAgeMs: Long,
  private val clock: () -> Long,
) {
  private class Entry<T>(val item: T, val time: Long)

  private val entries = ArrayDeque<Entry<T>>()

  fun add(item: T) {
    removeExpired()
    entries.addLast(Entry(item, clock()))
    while (entries.size > maxItems) entries.removeFirst()
  }

  fun isEmpty(): Boolean {
    removeExpired()
    return entries.isEmpty()
  }

  fun contains(item: T): Boolean = find { it == item } != null

  /** Returns the oldest item that matches [predicate], or null. */
  fun find(predicate: (T) -> Boolean): T? {
    removeExpired()
    return entries.firstOrNull { predicate(it.item) }?.item
  }

  /** Forgets the oldest entry equal to [item], and returns whether there was one. */
  fun remove(item: T): Boolean = removeFirst { it == item } != null

  /** Forgets the oldest item that matches [predicate], and returns it, or null if none did. */
  fun removeFirst(predicate: (T) -> Boolean): T? {
    removeExpired()
    val index = entries.indexOfFirst { predicate(it.item) }
    if (index < 0) return null
    return entries.removeAt(index).item
  }

  /** Forgets every item that matches [predicate]. */
  fun removeAll(predicate: (T) -> Boolean) {
    entries.removeAll { predicate(it.item) }
  }

  fun clear() = entries.clear()

  private fun removeExpired() {
    val now = clock()
    while (entries.isNotEmpty() && now - entries.first().time > maxAgeMs) entries.removeFirst()
  }
}
