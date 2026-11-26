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

package com.google.android.accessibility.talkback.placemarkers

import android.accessibilityservice.AccessibilityService
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityWindowInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat
import com.google.android.accessibility.talkback.Feedback
import com.google.android.accessibility.talkback.Pipeline
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.talkback.focusmanagement.AccessibilityFocusMonitor
import com.google.android.accessibility.talkback.focusmanagement.record.FocusActionInfo
import com.google.android.accessibility.talkback.placemarkers.MarkerResolver.Entry
import com.google.android.accessibility.talkback.placemarkers.PlaceMarkerCommands.Command
import com.google.android.accessibility.talkback.scripting.Scripts
import com.google.android.accessibility.talkback.selector.ItemFocuser
import com.google.android.accessibility.utils.AccessibilityNodeInfoUtils
import com.google.android.accessibility.utils.AccessibilityServiceCompatUtils
import com.google.android.accessibility.utils.AccessibilityWindowInfoUtils
import com.google.android.accessibility.utils.NodeQueryExecutor
import com.google.android.accessibility.utils.Performance.EventId
import com.google.android.accessibility.utils.WebInterfaceUtils
import com.google.android.accessibility.utils.monitor.ScreenMonitor
import com.google.android.libraries.accessibility.utils.log.LogUtils
import java.util.concurrent.RejectedExecutionException

/**
 * Runs the place marker commands and the Place markers reading control. The screen is read on a
 * background thread, within a time limit; focus, speech and scrolling happen on the main thread.
 * Only the way an item was found and how long it took are logged, never its text.
 */
class PlaceMarkerNavigator(
  private val service: AccessibilityService,
  private val pipeline: Pipeline.FeedbackReturner,
  private val focusMonitor: AccessibilityFocusMonitor,
) {
  private val main = Handler(Looper.getMainLooper())
  private val executor = NodeQueryExecutor("PlaceMarkers", /* threads= */ 1, /* capacity= */ 4)
  private val live = LiveNodes()
  private val resolver = MarkerResolver(live)
  private val focuser = ItemFocuser(pipeline)
  private val scroller = MarkerScroller(pipeline, ::inBackground)
  private val flush = Runnable { PlaceMarkerStore.flush(service) }
  private val returnPosition = ReturnPosition(::showsSameItem)

  /** The number of the last command, so that the result of one replaced by another is dropped. */
  private var request = 0

  /** The item focus was on when the last command ran, to become the position to return to. */
  private var commandFocus: AccessibilityNodeInfoCompat? = null

  /** Runs [command], saying what it did. */
  fun run(eventId: EventId?, command: Command) {
    cancelPending()
    if (ScreenMonitor.isDeviceLocked(service)) {
      say(eventId, service.getString(R.string.place_markers_locked), failed = true)
      return
    }
    val focus = focusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false)
    commandFocus = focus
    // Read here, as a jump changes the position to return to on the main thread when it ends.
    val describe =
      returnPosition.describes(focus, back = command == PlaceMarkerCommands.ReturnFromMarker)
    val position = returnPosition.entry
    val needsFocus =
      command is PlaceMarkerCommands.SetNumber ||
        command == PlaceMarkerCommands.SetAny ||
        command == PlaceMarkerCommands.Delete
    if (focus == null && needsFocus) {
      say(eventId, service.getString(R.string.touch_hold_no_focus), failed = true)
      return
    }
    val packageName =
      focus?.packageName?.toString() ?: AccessibilityServiceCompatUtils.getActiveWindowPackageName(service)
    if (packageName == null) {
      if (command == PlaceMarkerCommands.Manage) PlaceMarkersFragment.open(service, null) else end(eventId)
      return
    }
    val activity = Scripts.activityOf(packageName)
    // The background thread works on its own copy of the focused node.
    val focused = focus?.let(AccessibilityNodeInfoCompat::obtain)
    val id = ++request
    val started = SystemClock.uptimeMillis()
    executor.start()
    val sent = inBackground {
      val outcome =
        try {
          work(command, focused, packageName, activity, describe, position)
        } catch (t: Throwable) {
          LogUtils.e(TAG, "Place marker command failed: %s", t.javaClass.simpleName)
          // The list opens even when the screen it was opened from can't be told.
          if (command == PlaceMarkerCommands.Manage) Outcome.Manage(null) else Outcome.End
        }
      main.post {
        if (id == request) {
          LogUtils.d(TAG, "%s in %d ms", outcome.javaClass.simpleName, SystemClock.uptimeMillis() - started)
          apply(eventId, outcome)
        }
      }
    }
    if (!sent) {
      if (command == PlaceMarkerCommands.Manage) PlaceMarkersFragment.open(service, null) else end(eventId)
    }
  }

  /** Moves to the next or previous marker, for the Place markers reading control. */
  fun move(eventId: EventId?, forward: Boolean) =
    run(eventId, if (forward) PlaceMarkerCommands.Next else PlaceMarkerCommands.Previous)

  /** Stops a command still reading the screen or scrolling, such as when the user touches it. */
  fun cancelPending() {
    request++
    scroller.cancel()
    focuser.cancel()
  }

  /** Stops everything and writes the markers' uses, as when SandFly turns off. */
  fun shutdown() {
    cancelPending()
    main.removeCallbacks(flush)
    PlaceMarkerStore.flush(service)
    live.clear()
    returnPosition.clear()
    commandFocus = null
    // The next command starts the reads again.
    executor.shutdown()
  }

  /** Takes the events SandFly gets, for the scroll events of a list being searched. */
  fun onAccessibilityEvent(event: AccessibilityEvent) {
    if (event.eventType == AccessibilityEvent.TYPE_VIEW_SCROLLED) scroller.onScrolled(event)
  }

  private fun inBackground(work: Runnable): Boolean =
    try {
      executor.execute(work)
      true
    } catch (e: RejectedExecutionException) {
      false
    }

  /**
   * Runs [command] on the background thread. [describe] tells whether a jump describes [focus], to
   * become the position to return to, and [position] is that position.
   */
  private fun work(
    command: Command,
    focus: AccessibilityNodeInfoCompat?,
    packageName: String,
    activity: String?,
    describe: Boolean,
    position: Entry?,
  ): Outcome {
    val deadline = Deadline(SEARCH_MS)
    val windows = appWindows(packageName)
    val roots = windows.map { it.root }
    val browser = WebInterfaceUtils.isBrowser(packageName)
    val url = if (browser) roots.firstNotNullOfOrNull(WebInterfaceUtils::currentUrl) else null
    val key = ScreenKey.of(packageName, activity, url)
    // Markers are set only where they are found again: a known activity, and a known page in a
    // browser, where each page has its own.
    val settable = key.activity != null && (key.page != null || !browser)
    val unknown = Outcome.Say(service.getString(R.string.place_marker_screen_unknown), failed = true)
    return when (command) {
      is PlaceMarkerCommands.GoTo -> goTo(command.number, key, focus, roots, deadline, describe)
      PlaceMarkerCommands.Next -> move(forward = true, key, focus, roots, deadline, describe)
      PlaceMarkerCommands.Previous -> move(forward = false, key, focus, roots, deadline, describe)
      PlaceMarkerCommands.ReturnFromMarker -> returnTo(position, key, focus, roots, deadline, describe)
      PlaceMarkerCommands.SetAny -> if (settable) set(null, key, focus!!, windows, browser, deadline) else unknown
      is PlaceMarkerCommands.SetNumber ->
        if (settable) set(command.number, key, focus!!, windows, browser, deadline) else unknown
      PlaceMarkerCommands.Delete -> if (settable) delete(key, focus!!, roots, deadline) else unknown
      PlaceMarkerCommands.DeleteAll -> if (settable) deleteAll(key) else unknown
      PlaceMarkerCommands.Manage -> Outcome.Manage(key)
    }
  }

  private fun goTo(
    number: Int,
    key: ScreenKey,
    focus: AccessibilityNodeInfoCompat?,
    roots: List<AccessibilityNodeInfoCompat>,
    deadline: Deadline,
    describe: Boolean,
  ): Outcome {
    val entries = entriesShownAt(key).filter { it.marker.number == number }
    if (entries.isEmpty()) {
      return Outcome.Say(service.getString(R.string.place_marker_none_numbered, number), failed = true)
    }
    val notFound = Outcome.Say(service.getString(R.string.place_marker_not_found, number), failed = true)
    return reach(entries, notFound, key, focus, roots, deadline, describe)
  }

  /** Returns to [position], where focus jumped to a marker from, when it was on this screen. */
  private fun returnTo(
    position: Entry?,
    key: ScreenKey,
    focus: AccessibilityNodeInfoCompat?,
    roots: List<AccessibilityNodeInfoCompat>,
    deadline: Deadline,
    describe: Boolean,
  ): Outcome {
    if (position == null || !key.mayShow(position.key)) {
      return Outcome.Say(service.getString(R.string.place_marker_no_return_position), failed = true)
    }
    val notFound =
      Outcome.Say(service.getString(R.string.place_marker_return_position_not_found), failed = true)
    return reach(listOf(position), notFound, key, focus, roots, deadline, describe)
  }

  /**
   * Moves to the item of the one of [entries] found on the screen, or scrolls its list for it, or
   * else gives [notFound], as when more than one is found.
   */
  private fun reach(
    entries: List<Entry>,
    notFound: Outcome,
    key: ScreenKey,
    focus: AccessibilityNodeInfoCompat?,
    roots: List<AccessibilityNodeInfoCompat>,
    deadline: Deadline,
    describe: Boolean,
  ): Outcome {
    val resolutions = resolver.resolveAll(entries, roots, deadline)
    if (resolutions.any { it.ambiguous }) return notFound
    val found = entries.indices.filter { resolutions[it].node != null }.distinctBy { resolutions[it].node }
    if (found.size > 1) return notFound
    found.singleOrNull()?.let {
      LogUtils.d(TAG, "Marker found by %s", resolutions[it].tier)
      return focusOutcome(entries[it], resolutions[it].node!!, key, focus, describe)
    }
    val entry = entries.singleOrNull() ?: return notFound
    // With time of its own, as the search above may have used it all.
    val list = resolver.listOf(entry.marker, roots, Deadline(SEARCH_MS)) ?: return notFound
    val plan = ScrollPlan.toFind(entry.marker.list, shownOf(list)) ?: return notFound
    val origin = origin(key, focus)
    return Outcome.ScrollFor(listOf(entry), list, plan, forward = true, notFound, origin, origin.takeIf { describe })
  }

  /**
   * Focuses [node], the item of [entry]. Describes [focus], to become the position to return to,
   * when [describe] asks for it and focus moves: before it moves, as moving can scroll the list it
   * is in and give its row to another item.
   */
  private fun focusOutcome(
    entry: Entry,
    node: AccessibilityNodeInfoCompat,
    key: ScreenKey,
    focus: AccessibilityNodeInfoCompat?,
    describe: Boolean,
  ): Outcome =
    Outcome.FocusOn(entry, node, if (describe && node != focus) origin(key, focus, RETURN_CAPTURE_MS) else null)

  private fun move(
    forward: Boolean,
    key: ScreenKey,
    focus: AccessibilityNodeInfoCompat?,
    roots: List<AccessibilityNodeInfoCompat>,
    deadline: Deadline,
    describe: Boolean,
  ): Outcome {
    val entries = entriesShownAt(key)
    if (entries.isEmpty()) {
      return Outcome.Say(service.getString(R.string.place_markers_none), failed = true)
    }
    val found = found(entries, roots, deadline)
    DocumentOrder(roots).nearest(found, focus, forward, deadline) { it.node }?.let {
      return focusOutcome(it.entry, it.node, key, focus, describe)
    }
    val shown = found.map { it.entry }.toSet()
    scrollToMarkerBeyond(forward, entries.filter { it !in shown }, focus, key, roots, describe)?.let {
      return it
    }
    return if (found.isEmpty()) {
      Outcome.Say(service.getString(R.string.place_markers_not_found), failed = true)
    } else {
      Outcome.End
    }
  }

  /**
   * Scrolls to the nearest of the [unfound] markers that lie further down, or up when not
   * [forward], in a list on screen, by the rows they were found at, as [ScrollPlan.beyond] says.
   */
  private fun scrollToMarkerBeyond(
    forward: Boolean,
    unfound: List<Entry>,
    focus: AccessibilityNodeInfoCompat?,
    key: ScreenKey,
    roots: List<AccessibilityNodeInfoCompat>,
    describe: Boolean,
  ): Outcome? {
    // With time of its own, as the search for the markers on screen may have used it all.
    val deadline = Deadline(SEARCH_MS)
    class Beyond(val entry: Entry, val list: AccessibilityNodeInfoCompat, val found: ScrollPlan.Beyond)
    val beyond =
      unfound.mapNotNull { entry ->
        if ((entry.marker.list?.row ?: -1) < 0 || deadline.passed()) return@mapNotNull null
        val list = resolver.listOf(entry.marker, roots, deadline) ?: return@mapNotNull null
        ScrollPlan.beyond(entry.marker.list, shownOf(list), forward)?.let { Beyond(entry, list, it) }
      }
    val nearest = beyond.minByOrNull { it.found.distance } ?: return null
    val sameList = beyond.filter { it.list == nearest.list }.map { it.entry }
    val origin = origin(key, focus)
    val plan = nearest.found.plan
    return Outcome.ScrollFor(sameList, nearest.list, plan, forward, Outcome.End, origin, origin.takeIf { describe })
  }

  private fun set(
    requested: Int?,
    key: ScreenKey,
    focus: AccessibilityNodeInfoCompat,
    windows: List<AppWindow>,
    browser: Boolean,
    deadline: Deadline,
  ): Outcome {
    val now = System.currentTimeMillis()
    val markers = PlaceMarkerStore.screen(service, key)?.markers.orEmpty()
    val existing = ownerOf(focus, key, windows.map { it.root }, deadline)?.marker?.number
    // Read after the search above, which has the command's time.
    val title = titleOf(windows, focus, browser)
    val capture = MarkerCapture.capture(focus, Deadline(CAPTURE_MS))
    val (outcome, updated) =
      MarkerNumbers.assign(markers, existing, requested, now) { number -> capture(number, now) }
    PlaceMarkerStore.put(service, key, updated, now, title)
    if (outcome is SetOutcome.Renumbered) live.remove(key, outcome.from)
    live.put(key, outcome.number, focus)
    val text =
      when (outcome) {
        is SetOutcome.Placed -> service.getString(R.string.place_marker_set, outcome.number)
        is SetOutcome.AlreadyMarked -> service.getString(R.string.place_marker_number, outcome.number)
        is SetOutcome.Renumbered ->
          service.getString(R.string.place_marker_renumbered, outcome.from, outcome.number)
        is SetOutcome.Moved ->
          if (outcome.oldText == null) service.getString(R.string.place_marker_moved_here, outcome.number)
          else service.getString(R.string.place_marker_moved_here_from, outcome.number, outcome.oldText.take(OLD_TEXT_SPOKEN))
      }
    return Outcome.Say(text, failed = false)
  }

  private fun delete(
    key: ScreenKey,
    focus: AccessibilityNodeInfoCompat,
    roots: List<AccessibilityNodeInfoCompat>,
    deadline: Deadline,
  ): Outcome {
    val owner =
      ownerOf(focus, key, roots, deadline)
        ?: return Outcome.Say(service.getString(R.string.place_marker_none_here), failed = true)
    PlaceMarkerStore.remove(service, key, owner.marker.number)
    live.remove(key, owner.marker.number)
    return Outcome.Say(service.getString(R.string.place_marker_deleted, owner.marker.number), failed = false)
  }

  private fun deleteAll(key: ScreenKey): Outcome {
    val screen =
      PlaceMarkerStore.screen(service, key)
        ?: return Outcome.Say(service.getString(R.string.place_markers_none), failed = true)
    val count = PlaceMarkerStore.removeScreen(service, key)
    screen.markers.forEach { live.remove(key, it.number) }
    return Outcome.Say(service.resources.getQuantityString(R.plurals.place_markers_deleted, count, count), failed = false)
  }

  /**
   * The title of the screen, to name it in the list of markers: in a browser, the page's, which the
   * outermost web document has; otherwise, or when the page has none, the active window's.
   */
  private fun titleOf(windows: List<AppWindow>, focus: AccessibilityNodeInfoCompat, browser: Boolean): String? {
    fun textOf(text: CharSequence?) = text?.toString()?.trim()?.ifEmpty { null }
    if (browser) {
      val document = MarkerCapture.ancestors(focus, Deadline(CAPTURE_MS)).lastOrNull(AccessibilityNodeInfoUtils::isWebDocument)
      document?.let { textOf(it.text) ?: textOf(it.contentDescription) }?.let { return it }
    }
    return textOf(windows.firstOrNull()?.window?.let(AccessibilityWindowInfoUtils::getTitle))
  }

  /** The marker of the screen with [key] whose item is [focus], or null. */
  private fun ownerOf(
    focus: AccessibilityNodeInfoCompat,
    key: ScreenKey,
    roots: List<AccessibilityNodeInfoCompat>,
    deadline: Deadline,
  ): Entry? {
    val entries = PlaceMarkerStore.screen(service, key)?.markers.orEmpty().map { Entry(key, it) }
    return found(entries, roots, deadline).firstOrNull { it.node == focus }?.entry
  }

  /** The markers of the screens that may be shown, most recently used first. */
  private fun entriesShownAt(key: ScreenKey): List<Entry> =
    PlaceMarkerStore.screensShownAt(service, key)
      .flatMap { screen -> screen.markers.map { Entry(screen.key, it) } }
      .sortedByDescending { it.marker.lastUsed }

  /** The markers of [entries] whose items are found, each item once, for the one used last. */
  private fun found(entries: List<Entry>, roots: List<AccessibilityNodeInfoCompat>, deadline: Deadline): List<FoundMarker> {
    val resolutions = resolver.resolveAll(entries, roots, deadline)
    return entries.indices
      .mapNotNull { i -> resolutions[i].node?.let { FoundMarker(entries[i], it) } }
      .distinctBy { it.node }
  }

  /** What [list] shows, for a search in it. */
  private fun shownOf(list: AccessibilityNodeInfoCompat): ScrollPlan.Shown =
    ScrollPlan.Shown(
      shownRows(list),
      list.collectionInfo?.rowCount ?: -1,
      AccessibilityNodeInfoUtils.supportsAction(list, AccessibilityActionCompat.ACTION_SCROLL_TO_POSITION.id),
    )

  /** The rows of [list] on screen, from the top, by their numbers in the list. */
  private fun shownRows(list: AccessibilityNodeInfoCompat): List<Int> {
    val rows = mutableListOf<Pair<Int, Int>>()
    for (i in 0 until list.childCount) {
      val child = list.getChild(i) ?: continue
      val row = child.collectionItemInfo?.rowIndex ?: continue
      if (!child.isVisibleToUser) continue
      rows += Rect().also(child::getBoundsInScreen).top to row
    }
    return rows.sortedBy { it.first }.map { it.second }
  }

  /**
   * The focused item, described as a marker within [millis], to focus again after a search moved
   * the list, or to return to.
   */
  private fun origin(key: ScreenKey, focus: AccessibilityNodeInfoCompat?, millis: Long = CAPTURE_MS): Entry? =
    focus?.let { Entry(key, MarkerCapture.capture(it, Deadline(millis))(0, 0)) }

  private fun apply(eventId: EventId?, outcome: Outcome) {
    when (outcome) {
      is Outcome.Say -> say(eventId, outcome.text, outcome.failed)
      is Outcome.FocusOn -> focusOn(eventId, outcome.entry, outcome.node, outcome.from)
      is Outcome.ScrollFor -> scrollFor(eventId, outcome)
      is Outcome.Manage -> PlaceMarkersFragment.open(service, outcome.current)
      Outcome.End -> end(eventId)
    }
  }

  private fun scrollFor(eventId: EventId?, outcome: Outcome.ScrollFor) {
    val id = request
    scroller.start(eventId, outcome.list, outcome.plan, find = { list -> findInList(outcome, list) }) { found ->
      if (id != request) return@start
      if (found != null) {
        found.place?.let { PlaceMarkerStore.update(service, found.entry.key, found.entry.marker.copy(list = it)) }
        focusOn(eventId, found.entry, found.node, outcome.from)
      } else {
        refocusOrigin(eventId, outcome, id)
      }
    }
  }

  // Runs on the background thread, after each scroll.
  private fun findInList(outcome: Outcome.ScrollFor, list: AccessibilityNodeInfoCompat): FoundMarker? {
    val deadline = Deadline(SEARCH_MS)
    val resolutions = resolver.resolveInList(outcome.entries.map { it.marker }, list, deadline)
    val found =
      outcome.entries.indices.mapNotNull { i -> resolutions[i].node?.let { FoundMarker(outcome.entries[i], it) } }
    val target = DocumentOrder(listOf(list)).nearest(found, null, outcome.forward, deadline) { it.node } ?: return null
    // The row the item is at now, so that the next search jumps right to it.
    val chain = MarkerCapture.ancestors(target.node, deadline)
    val listAt = chain.indexOf(list)
    val row = if (listAt > 0) MarkerCapture.rowOf(chain, listAt) else -1
    val rowCount = list.collectionInfo?.rowCount ?: -1
    val place = target.entry.marker.list
    return if (place != null && row >= 0 && rowCount > 0 && (row != place.row || rowCount != place.rowCount)) {
      target.copy(place = place.copy(row = row, rowCount = rowCount))
    } else {
      target
    }
  }

  /**
   * After a search that didn't find its item, focuses again, without speaking, the item that had
   * focus, as the list may have reused its row for another while it scrolled, and then says what
   * wasn't found.
   */
  private fun refocusOrigin(eventId: EventId?, outcome: Outcome.ScrollFor, id: Int) {
    val origin = outcome.origin
    val sent =
      origin != null &&
        inBackground {
          val node =
            try {
              val roots = appWindows(origin.key.packageName).map { it.root }
              resolver.resolveAll(listOf(origin), roots, Deadline(SEARCH_MS)).single().node
            } catch (t: Throwable) {
              null
            }
          main.post {
            if (id != request) return@post
            if (node != null && !node.isAccessibilityFocused) {
              pipeline.returnFeedback(
                eventId,
                Feedback.focus(
                  node,
                  FocusActionInfo.builder()
                    .setSourceAction(FocusActionInfo.LOGICAL_NAVIGATION)
                    .setForceMuteFeedback(true)
                    .build(),
                ),
              )
            }
            apply(eventId, outcome.notFound)
          }
        }
    if (!sent) apply(eventId, outcome.notFound)
  }

  /**
   * Focuses [node], the item of [entry], a marker or the position to return to. [from] describes
   * the item focus moves from, to become the position to return to, or is null to keep it.
   */
  private fun focusOn(eventId: EventId?, entry: Entry, node: AccessibilityNodeInfoCompat, from: Entry?) {
    live.put(entry.key, entry.marker.number, node)
    focuser.focus(eventId, node, forceRefocus = true)
    val back = entry.marker.number == ReturnPosition.NUMBER
    val origin = commandFocus
    returnPosition.jumped(back, origin, from, node)
    if (from != null && origin != null) live.put(from.key, ReturnPosition.NUMBER, origin)
    if (back) return
    PlaceMarkerStore.markUsed(service, entry.key, entry.marker.number, System.currentTimeMillis())
    main.removeCallbacks(flush)
    main.postDelayed(flush, FLUSH_DELAY_MS)
  }

  private fun say(eventId: EventId?, text: String, failed: Boolean) {
    pipeline.returnFeedback(eventId, Feedback.speech(text))
    if (failed) end(eventId)
  }

  private fun end(eventId: EventId?) {
    pipeline.returnFeedback(eventId, Feedback.sound(R.raw.complete))
  }

  /** The windows of [packageName] with their roots, the active one first, without keyboards. */
  private fun appWindows(packageName: String): List<AppWindow> =
    AccessibilityServiceCompatUtils.getWindows(service)
      .filter {
        it.type != AccessibilityWindowInfo.TYPE_INPUT_METHOD &&
          it.type != AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY
      }
      .sortedByDescending { it.isActive }
      .mapNotNull { window -> AccessibilityWindowInfoUtils.getRootCompat(window)?.let { AppWindow(window, it) } }
      .filter { it.root.packageName?.toString() == packageName }

  private class AppWindow(val window: AccessibilityWindowInfo, val root: AccessibilityNodeInfoCompat)

  private data class FoundMarker(val entry: Entry, val node: AccessibilityNodeInfoCompat, val place: ListPlace? = null)

  private sealed interface Outcome {
    data class Say(val text: String, val failed: Boolean) : Outcome

    /**
     * Focuses [node], the item of [entry]; [from] describes the item to become the position to
     * return to.
     */
    data class FocusOn(val entry: Entry, val node: AccessibilityNodeInfoCompat, val from: Entry?) : Outcome

    /**
     * Scrolls [list] by [plan] for the items of [entries], else gives [notFound]. [origin] describes
     * the item focus was on, to focus it again after a search that found nothing, and [from] is
     * [origin] when it is to become the position to return to.
     */
    data class ScrollFor(
      val entries: List<Entry>,
      val list: AccessibilityNodeInfoCompat,
      val plan: ScrollPlan,
      val forward: Boolean,
      val notFound: Outcome,
      val origin: Entry?,
      val from: Entry?,
    ) : Outcome

    /** Opens the list of markers, with the screen with [current] first. */
    data class Manage(val current: ScreenKey?) : Outcome

    data object End : Outcome
  }

  companion object {
    private const val TAG = "PlaceMarkers"

    /** The longest a command reads the screen for. */
    private const val SEARCH_MS = 300L

    /** The longest setting a marker reads its item's surroundings for. */
    private const val CAPTURE_MS = 300L

    /** The longest a jump reads the item it leaves for, to return to, as the jump waits for it. */
    private const val RETURN_CAPTURE_MS = 100L

    /** The time after a marker is used until its use is written. */
    private const val FLUSH_DELAY_MS = 10_000L

    /** The most characters said of the item a moved marker was on. */
    private const val OLD_TEXT_SPOKEN = 60
  }
}
