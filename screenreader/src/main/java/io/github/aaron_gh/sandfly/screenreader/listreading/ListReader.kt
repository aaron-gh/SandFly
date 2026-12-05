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

package io.github.aaron_gh.sandfly.screenreader.listreading

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.Feedback
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.utils.AccessibilityEventListener
import io.github.aaron_gh.sandfly.utils.AccessibilityEventUtils
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import io.github.aaron_gh.sandfly.utils.Performance.EventId
import io.github.aaron_gh.sandfly.utils.monitor.RecentUserInput
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem
import io.github.aaron_gh.sandfly.utils.output.SpeechController

/**
 * Reads the items added to the lists in [ReadingLists] while their app shows them. Events from
 * other apps are passed over at once. When the app of a list changes its content or scrolls, the
 * rows of the list are read at most twice a second and compared with the rows read before; the new
 * ones are spoken after any speech in progress, one at a time and at most two a second. Speech the
 * user causes, such as moving focus, stops the item being read.
 */
class ListReader(private val context: Context, private val pipeline: Pipeline.FeedbackReturner) :
  AccessibilityEventListener {

  /** One list of the app in front: its node once found, its rows when last read, which end adds. */
  private class Shown(val list: ReadingList) {
    var node: AccessibilityNodeInfoCompat? = null
    var rows: List<String>? = null
    var direction: NewListItems.Direction? = null
  }

  private val handler = Handler(Looper.getMainLooper())
  private val queue = ReadQueue(MAX_PENDING, MIN_GAP_MS)

  private var lists: List<ReadingList> = emptyList()
  private var packages: Set<String> = emptySet()
  private var listsVersion = -1
  private var listsReadAt = Long.MIN_VALUE / 2

  /** The app whose lists are in [shown]. */
  private var shownPackage: String? = null
  private val shown = mutableListOf<Shown>()

  private var checkPosted = false
  private var lastCheck = Long.MIN_VALUE / 2
  private var lastLocate = Long.MIN_VALUE / 2
  private var scrolledSinceCheck = false

  /** Counts the items spoken, so that the end of an item read before a timeout is passed over. */
  private var spoken = 0

  private val check = Runnable {
    checkPosted = false
    checkLists()
  }
  private val speakNext = Runnable { speakNext() }
  private val speechTimeout = Runnable {
    queue.done()
    speakNext()
  }

  override fun getEventTypes(): Int =
    AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED or
      AccessibilityEvent.TYPE_VIEW_SCROLLED or
      AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED

  override fun onAccessibilityEvent(event: AccessibilityEvent, eventId: EventId?) {
    val packageName = event.packageName?.toString() ?: return
    readLists()
    if (packageName !in packages) {
      // Another app in front: what its lists showed before is read again as a start. SandFly's own
      // windows, such as its menus, leave them as they were.
      if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
        packageName != context.packageName &&
        shownPackage != null
      ) {
        forget()
      }
      return
    }
    if (shownPackage != packageName) {
      forget()
      shownPackage = packageName
      lists.filter { it.packageName == packageName }.mapTo(shown, ::Shown)
    }
    if (event.eventType == AccessibilityEvent.TYPE_VIEW_SCROLLED) scrolledSinceCheck = true
    if (shown.any { it.node == null }) locate(event)
    postCheck()
  }

  /**
   * Reads the lists again after they changed. [added] is a list whose new items are now read, which
   * is read as a start at once, so that the next item added to it is read.
   */
  fun onListsChanged(added: AccessibilityNodeInfoCompat?) {
    listsVersion = -1
    readLists()
    val packageName = added?.packageName?.toString()
    if (packageName != null && packageName != shownPackage) {
      forget()
      shownPackage = packageName
      lists.filter { it.packageName == packageName }.mapTo(shown, ::Shown)
    } else {
      // A list no longer read is left out; one added is put in.
      shown.removeAll { kept -> lists.none { it.sameAs(kept.list) } }
      lists
        .filter { it.packageName == shownPackage && shown.none { kept -> kept.list.sameAs(it) } }
        .mapTo(shown, ::Shown)
    }
    if (added != null) {
      shown.firstOrNull { it.node == null && ListReading.matches(added, it.list) }?.let {
        it.node = added
        it.rows = readRows(added, it.direction)
      }
    }
  }

  /** Stops reading, at shutdown. */
  fun shutdown() {
    forget()
    handler.removeCallbacksAndMessages(null)
    checkPosted = false
  }

  /** Reads [ReadingLists] again when it changed, and at most every few seconds for a restore. */
  private fun readLists() {
    val now = SystemClock.uptimeMillis()
    if (listsVersion == ReadingLists.version && now - listsReadAt < LISTS_READ_INTERVAL_MS) return
    listsReadAt = now
    val read = ReadingLists.lists(context)
    if (listsVersion == ReadingLists.version) return
    listsVersion = ReadingLists.version
    lists = read
    packages = read.mapTo(HashSet()) { it.packageName }
    // Lists no longer read stop at once.
    if (shownPackage != null && shownPackage !in packages) forget()
  }

  /** Forgets the lists of the app that was in front, and the items waiting to be read. */
  private fun forget() {
    shown.clear()
    shownPackage = null
    queue.clear()
    handler.removeCallbacks(check)
    handler.removeCallbacks(speakNext)
    handler.removeCallbacks(speechTimeout)
    checkPosted = false
    scrolledSinceCheck = false
  }

  /**
   * Looks for the lists not found yet from the source of [event], at most once a second: up from the
   * source, and by resource ID from the top of its window.
   */
  private fun locate(event: AccessibilityEvent) {
    val now = SystemClock.uptimeMillis()
    if (now - lastLocate < LOCATE_INTERVAL_MS) return
    lastLocate = now
    val source = AccessibilityEventUtils.sourceCompat(event) ?: return
    var top: AccessibilityNodeInfoCompat = source
    var node: AccessibilityNodeInfoCompat? = source
    var depth = 0
    while (node != null && depth < MAX_LOCATE_DEPTH) {
      val candidate: AccessibilityNodeInfoCompat = node
      for (missing in shown) {
        if (missing.node == null && ListReading.matches(candidate, missing.list)) found(missing, candidate)
      }
      top = candidate
      node = candidate.parent
      depth++
    }
    if (node != null) return
    for (missing in shown) {
      val viewId = missing.list.viewId ?: continue
      if (missing.node != null) continue
      top
        .findAccessibilityNodeInfosByViewId(viewId)
        .take(MAX_SAME_ID)
        .firstOrNull { it.isVisibleToUser && ListReading.matches(it, missing.list) }
        ?.let { found(missing, it) }
    }
  }

  /** Starts reading [list] at [node]: its rows now are the start, read as soon as it changes. */
  private fun found(list: Shown, node: AccessibilityNodeInfoCompat) {
    list.node = node
    list.rows = null
  }

  private fun postCheck() {
    if (checkPosted) return
    checkPosted = true
    val now = SystemClock.uptimeMillis()
    handler.postDelayed(check, maxOf(CHECK_DELAY_MS, lastCheck + MIN_CHECK_INTERVAL_MS - now))
  }

  /** Reads the rows of each list found and queues the items added since they were last read. */
  private fun checkLists() {
    lastCheck = SystemClock.uptimeMillis()
    // A scroll the user made shows rows that aren't new.
    val userScrolled = scrolledSinceCheck && RecentUserInput.isRecent()
    scrolledSinceCheck = false
    for (list in shown) {
      val node = list.node ?: continue
      if (!node.refresh() || !node.isVisibleToUser) {
        list.node = null
        list.rows = null
        continue
      }
      val rows = readRows(node, list.direction)
      val previous = list.rows
      list.rows = rows
      if (previous == null || userScrolled) continue
      val result =
        NewListItems.find(previous, rows, list.direction, topAllowed = !ListReading.canScrollBack(node))
      list.direction = result.direction
      queue.add(result.added)
    }
    speakNext()
  }

  /**
   * Returns the texts of the rows of [list] shown on the screen, in order: at most [MAX_ROWS], from
   * the end that gets new items, reading at most [MAX_NODES] nodes in all.
   */
  private fun readRows(list: AccessibilityNodeInfoCompat, direction: NewListItems.Direction?): List<String> {
    val count = list.childCount
    val fromTop = direction == NewListItems.Direction.TOP
    val indices = if (fromTop) 0 until count else (count - 1) downTo 0
    val rows = mutableListOf<String>()
    val budget = intArrayOf(MAX_NODES)
    for (index in indices) {
      if (rows.size >= MAX_ROWS || budget[0] <= 0) break
      val child = list.getChild(index) ?: continue
      budget[0]--
      if (!child.isVisibleToUser) continue
      RowText.of(child, budget)?.let(rows::add)
    }
    if (!fromTop) rows.reverse()
    return rows
  }

  private fun speakNext() {
    handler.removeCallbacks(speakNext)
    if (!SandFlyService.isServiceActive()) {
      queue.clear()
      return
    }
    val now = SystemClock.uptimeMillis()
    val wait = queue.waitMs(now)
    if (wait < 0) return
    if (wait > 0) {
      handler.postDelayed(speakNext, wait)
      return
    }
    val text = queue.take(now) ?: return
    val item = ++spoken
    handler.postDelayed(speechTimeout, SPEECH_TIMEOUT_MS)
    pipeline.returnFeedback(
      EVENT_ID_UNTRACKED,
      Feedback.speech(
        text,
        SpeechController.SpeakOptions.create()
          .setQueueMode(SpeechController.QUEUE_MODE_QUEUE)
          .setFlags(FeedbackItem.FLAG_FORCE_FEEDBACK_EVEN_IF_AUDIO_PLAYBACK_ACTIVE)
          .setCompletedAction {
            handler.post {
              if (item == spoken && queue.speaking) {
                handler.removeCallbacks(speechTimeout)
                queue.done()
                speakNext()
              }
            }
          },
      ),
    )
  }

  companion object {
    /** The most new items waiting to be read. */
    private const val MAX_PENDING = 5
    /** The least time between the starts of two items, so at most two a second. */
    private const val MIN_GAP_MS = 500L
    /** How long after an item starts the next may start when the end of the item isn't reported. */
    private const val SPEECH_TIMEOUT_MS = 15_000L
    /** How long after a change the rows are read, so that the changes of one update come together. */
    private const val CHECK_DELAY_MS = 150L
    /** The least time between two readings of the rows. */
    private const val MIN_CHECK_INTERVAL_MS = 500L
    private const val LOCATE_INTERVAL_MS = 1_000L
    private const val LISTS_READ_INTERVAL_MS = 3_000L
    private const val MAX_LOCATE_DEPTH = 40
    private const val MAX_SAME_ID = 10
    private const val MAX_ROWS = 30
    private const val MAX_NODES = 200
  }
}
