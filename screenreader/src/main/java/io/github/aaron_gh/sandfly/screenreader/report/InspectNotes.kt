/*
 * Copyright 2027 SandFly contributors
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

package io.github.aaron_gh.sandfly.screenreader.report

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.annotation.MainThread
import androidx.annotation.VisibleForTesting
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat

/**
 * Notes for [ReportNotes.inspect], whatever the log level: each Inspect focused item, where it came
 * from, the item by class, view ID and app or that there was none, whether the item details screen
 * was started, and SandFly's tasks then; then when the screen was created and resumed, or that it
 * wasn't resumed within [RESUME_WAIT_MS] with SandFly's tasks at that time. Without texts.
 */
@MainThread
object InspectNotes {
  /** How long after the start the item details screen is expected to be resumed. */
  @VisibleForTesting const val RESUME_WAIT_MS = 3_000L

  /** The most tasks a note lists. */
  @VisibleForTesting const val MAX_TASKS = 5

  private const val NONE = -1L

  /** When the item details screen was last started, or [NONE]. */
  private var startedAtMs = NONE
  private var created = false
  private var resumed = false
  private var check: Runnable? = null
  private val handler by lazy { Handler(Looper.getMainLooper()) }

  /** Notes an Inspect focused item from [source] without a focused item. */
  @JvmStatic
  fun onNoItem(context: Context, source: String) {
    ReportNotes.inspect.add("$source: no item. Tasks: ${tasks(context)}")
  }

  /** Notes an Inspect focused item from [source] on [node] that failed with [error]. */
  @JvmStatic
  fun onFailed(
    context: Context,
    source: String,
    node: AccessibilityNodeInfoCompat,
    error: RuntimeException,
  ) {
    ReportNotes.inspect.add(
      "$source: ${ReportNotes.nodeName(node)}, not started: ${error.javaClass.name}. " +
        "Tasks: ${tasks(context)}"
    )
  }

  /**
   * Notes an Inspect focused item from [source] on [node] that started the item details screen,
   * and checks [RESUME_WAIT_MS] later that the screen was resumed.
   */
  @JvmStatic
  fun onStarted(context: Context, source: String, node: AccessibilityNodeInfoCompat) {
    ReportNotes.inspect.add(
      "$source: ${ReportNotes.nodeName(node)}, item details started. Tasks: ${tasks(context)}"
    )
    startedAtMs = SystemClock.uptimeMillis()
    created = false
    resumed = false
    check?.let(handler::removeCallbacks)
    val app = context.applicationContext ?: context
    val notResumed = Runnable {
      check = null
      if (!resumed) {
        ReportNotes.inspect.add(
          "Item details not resumed ${RESUME_WAIT_MS} ms after the start" +
            (if (created) ", created" else ", not created") +
            ". Tasks: ${tasks(app)}"
        )
      }
    }
    check = notResumed
    handler.postDelayed(notResumed, RESUME_WAIT_MS)
  }

  /** Notes the first creation of the item details screen after each start. */
  @JvmStatic
  fun onCreated() {
    if (startedAtMs == NONE || created) return
    created = true
    ReportNotes.inspect.add("Item details created ${sinceStart()} ms after the start")
  }

  /** Notes the first resume of the item details screen after each start. */
  @JvmStatic
  fun onResumed() {
    if (startedAtMs == NONE || resumed) return
    resumed = true
    ReportNotes.inspect.add("Item details resumed ${sinceStart()} ms after the start")
  }

  private fun sinceStart(): Long = SystemClock.uptimeMillis() - startedAtMs

  /** SandFly's tasks in this process's list, as [taskText] gives each. */
  @VisibleForTesting
  @JvmStatic
  fun tasks(context: Context): String {
    val manager = context.getSystemService(ActivityManager::class.java) ?: return "unknown"
    val tasks =
      try {
        manager.appTasks
      } catch (e: RuntimeException) {
        return "unknown, ${e.javaClass.simpleName}"
      }
    if (tasks.isEmpty()) return "none"
    val listed =
      tasks.take(MAX_TASKS).joinToString("; ") { task ->
        try {
          taskText(task.taskInfo)
        } catch (e: IllegalArgumentException) {
          // The task ended meanwhile.
          "ended"
        }
      }
    return if (tasks.size > MAX_TASKS) "$listed; ${tasks.size - MAX_TASKS} more" else listed
  }

  /** A task by its ID, base and top activities, number of activities and whether it runs. */
  @VisibleForTesting
  @JvmStatic
  fun taskText(info: ActivityManager.RecentTaskInfo?): String {
    info ?: return "no info"
    val text = StringBuilder()
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) text.append("task ").append(info.taskId).append(", ")
    text
      .append("base ")
      .append(info.baseActivity?.className?.substringAfterLast('.') ?: "none")
      .append(", top ")
      .append(info.topActivity?.className?.substringAfterLast('.') ?: "none")
      .append(", ")
      .append(info.numActivities)
      .append(" activities")
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      text.append(if (info.isRunning) ", running" else ", not running")
    }
    return text.toString()
  }

  @VisibleForTesting
  @JvmStatic
  fun clear() {
    check?.let(handler::removeCallbacks)
    check = null
    startedAtMs = NONE
    created = false
    resumed = false
  }
}
