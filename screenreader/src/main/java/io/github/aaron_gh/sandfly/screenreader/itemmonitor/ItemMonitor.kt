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

package io.github.aaron_gh.sandfly.screenreader.itemmonitor

import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.Feedback
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.listreading.RowText
import io.github.aaron_gh.sandfly.utils.AccessibilityEventListener
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import io.github.aaron_gh.sandfly.utils.Performance.EventId
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem
import io.github.aaron_gh.sandfly.utils.output.SpeechController

/**
 * The command Turn monitoring of the focused item on or off: speaks the text of the item that had
 * SandFly focus when monitoring started each time it changes, such as a progress or status text,
 * also after focus moves away. While monitoring is off it takes no events. While it is on, only
 * content changes of the item's window make it read the item again, at most twice a second; the
 * newest text is spoken after any speech in progress. Monitoring stops when the item or its window
 * goes away.
 */
class ItemMonitor(private val context: Context, private val pipeline: Pipeline.FeedbackReturner) :
  AccessibilityEventListener {

  private val handler = Handler(Looper.getMainLooper())

  /** The monitored item, or null while monitoring is off. */
  private var node: AccessibilityNodeInfoCompat? = null
  private var windowId = -1
  private var queue = MonitorQueue(MIN_GAP_MS, null)

  private var checkPosted = false
  private var lastCheck = Long.MIN_VALUE / 2

  /** Counts the texts spoken, so that the end of a text spoken before a timeout is passed over. */
  private var spoken = 0

  private val check = Runnable {
    checkPosted = false
    checkItem()
  }
  private val speakNext = Runnable { speakNext() }
  private val speechTimeout = Runnable {
    queue.done()
    speakNext()
  }

  /** Whether an item is monitored. */
  val isOn: Boolean
    get() = node != null

  override fun getEventTypes(): Int =
    if (node == null) {
      0
    } else {
      AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED or
        AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or
        AccessibilityEvent.TYPE_WINDOWS_CHANGED
    }

  override fun onAccessibilityEvent(event: AccessibilityEvent, eventId: EventId?) {
    if (node == null) return
    if (event.eventType == AccessibilityEvent.TYPE_WINDOWS_CHANGED) {
      if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
        // Before Android 9 the event doesn't say which window changed: the item is read again.
        postCheck()
      } else if (
        event.windowId == windowId &&
          event.windowChanges and AccessibilityEvent.WINDOWS_CHANGE_REMOVED != 0
      ) {
        stop(gone = true)
      }
      return
    }
    if (event.windowId == windowId) postCheck()
  }

  /**
   * Starts monitoring [focus], the item with SandFly focus, or stops monitoring when it is on, and
   * says which.
   */
  fun toggle(focus: AccessibilityNodeInfoCompat?) {
    if (node != null) {
      stop(gone = false)
      return
    }
    if (focus == null) {
      say(context.getString(R.string.touch_hold_no_focus), SpeechController.QUEUE_MODE_INTERRUPT)
      return
    }
    node = focus
    windowId = focus.windowId
    queue = MonitorQueue(MIN_GAP_MS, textOf(focus))
    lastCheck = Long.MIN_VALUE / 2
    say(context.getString(R.string.item_monitoring_on), SpeechController.QUEUE_MODE_INTERRUPT)
  }

  /** Stops monitoring without speaking, when SandFly pauses or turns off. */
  fun shutdown() {
    forget()
  }

  /** Stops monitoring and says so: that the item or its window went away when [gone]. */
  private fun stop(gone: Boolean) {
    forget()
    say(
      context.getString(if (gone) R.string.item_monitoring_item_gone else R.string.item_monitoring_off),
      if (gone) SpeechController.QUEUE_MODE_QUEUE else SpeechController.QUEUE_MODE_INTERRUPT,
    )
  }

  private fun forget() {
    node = null
    windowId = -1
    queue = MonitorQueue(MIN_GAP_MS, null)
    handler.removeCallbacksAndMessages(null)
    checkPosted = false
  }

  private fun postCheck() {
    if (checkPosted) return
    checkPosted = true
    val now = SystemClock.uptimeMillis()
    handler.postDelayed(check, maxOf(CHECK_DELAY_MS, lastCheck + MIN_GAP_MS - now))
  }

  /** Reads the monitored item again and queues its text when it changed. */
  private fun checkItem() {
    val item = node ?: return
    lastCheck = SystemClock.uptimeMillis()
    if (!item.refresh()) {
      stop(gone = true)
      return
    }
    // Hidden for now, such as a progress bar between two downloads: nothing to say until it shows.
    if (!item.isVisibleToUser) return
    queue.offer(textOf(item))
    speakNext()
  }

  private fun speakNext() {
    handler.removeCallbacks(speakNext)
    if (node == null) return
    if (!SandFlyService.isServiceActive()) {
      forget()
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
    val current = queue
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
              if (item == spoken && current === queue && queue.speaking) {
                handler.removeCallbacks(speechTimeout)
                queue.done()
                speakNext()
              }
            }
          },
      ),
    )
  }

  private fun say(text: String, queueMode: Int) {
    pipeline.returnFeedback(
      EVENT_ID_UNTRACKED,
      Feedback.speech(
        text,
        SpeechController.SpeakOptions.create()
          .setQueueMode(queueMode)
          .setFlags(FeedbackItem.FLAG_NO_HISTORY or FeedbackItem.FLAG_FORCE_FEEDBACK_ALL),
      ),
    )
  }

  private companion object {
    /** The least time between two readings of the item, and between the starts of two texts. */
    const val MIN_GAP_MS = 500L
    /** How long after a change the item is read, so that the changes of one update come together. */
    const val CHECK_DELAY_MS = 100L
    /** How long after a text starts the next may start when the end of the text isn't reported. */
    const val SPEECH_TIMEOUT_MS = 15_000L
    /** The most nodes read for the text of the item and the nodes in it. */
    const val MAX_NODES = 12

    /** The text of [node] and the nodes in it, with their state descriptions. */
    fun textOf(node: AccessibilityNodeInfoCompat): String? =
      RowText.of(node, intArrayOf(MAX_NODES), states = true)
  }
}
