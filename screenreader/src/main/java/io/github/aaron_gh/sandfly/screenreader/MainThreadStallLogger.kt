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

package io.github.aaron_gh.sandfly.screenreader

import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.util.Printer
import androidx.annotation.VisibleForTesting
import io.github.aaron_gh.sandfly.screenreader.report.ReportNotes

/**
 * Debug tool that logs the main thread stack while one message blocks it for too long. Filter
 * logcat by the "SandFlyStall" tag to find what TalkBack was waiting on during lag.
 */
internal class MainThreadStallLogger private constructor(private val watchdog: Handler) : Printer {
  private val mainThread = Looper.getMainLooper().thread
  private val logStack = Runnable { logMainThreadStack() }
  private var dispatchStartMs = 0L

  // Where the main thread was when it had been blocked for the threshold, on the watchdog thread.
  @Volatile private var stalledAt: Array<StackTraceElement>? = null

  override fun println(message: String) {
    if (message.startsWith(">>>>>")) {
      dispatchStartMs = SystemClock.uptimeMillis()
      stalledAt = null
      watchdog.postDelayed(logStack, STALL_THRESHOLD_MS)
    } else if (message.startsWith("<<<<<")) {
      watchdog.removeCallbacks(logStack)
      val now = SystemClock.uptimeMillis()
      val blockedMs = now - dispatchStartMs
      if (blockedMs >= RECENT_MIN_MS) {
        addRecent(Work(now, blockedMs, describeMessage(message)))
      }
      if (blockedMs >= STALL_THRESHOLD_MS) {
        Log.w(TAG, "Main thread was blocked for $blockedMs ms by $message")
        ReportNotes.shortStalls.add(stallNote(blockedMs, stalledAt))
      }
    }
  }

  private fun logMainThreadStack() {
    val trace = mainThread.stackTrace
    if (stalledAt == null) stalledAt = trace
    val stack = trace.joinToString(separator = "") { "\n  at $it" }
    val blockedMs = SystemClock.uptimeMillis() - dispatchStartMs
    Log.w(TAG, "Main thread blocked for $blockedMs ms so far:$stack")
    watchdog.postDelayed(logStack, STALL_THRESHOLD_MS)
  }

  companion object {
    private const val TAG = "SandFlyStall"
    private const val STALL_THRESHOLD_MS = 100L

    private const val NOTED_FRAMES = 12

    /** How long a message runs for [workSince] to name it. */
    @VisibleForTesting const val RECENT_MIN_MS = 25L

    /** The most messages [workSince] keeps and names. */
    @VisibleForTesting const val MAX_RECENT = 16

    /** A message that ran for [ms] until [endMs], in [SystemClock.uptimeMillis] time. */
    private class Work(val endMs: Long, val ms: Long, val what: String)

    // The last messages that ran for RECENT_MIN_MS or more, oldest first. Main thread.
    private val recent = ArrayDeque<Work>()

    private fun addRecent(work: Work) {
      recent.addLast(work)
      while (recent.size > MAX_RECENT) recent.removeFirst()
    }

    /**
     * The messages of [RECENT_MIN_MS] or more that the main thread finished from [startMs] on, in
     * [SystemClock.uptimeMillis] time, as "180 ms HandlerCaller$MyHandler, ...", oldest first, or
     * null when there were none or stalls aren't logged. Main thread.
     */
    @JvmStatic
    fun workSince(startMs: Long): String? {
      if (installed == null) return null
      val since = recent.filter { it.endMs >= startMs }
      return if (since.isEmpty()) null else since.joinToString(", ") { "${it.ms} ms ${it.what}" }
    }

    /**
     * What a message was, from the line Android's looper logs when it finishes, such as "<<<<<
     * Finished to Handler (android.os.Handler) {b542f04} com.example.Foo$$Lambda3@880e57": the
     * class of its callback, or of its handler when it has none.
     */
    @VisibleForTesting
    @JvmStatic
    fun describeMessage(message: String): String {
      val handlerStart = message.indexOf(" (")
      val handlerEnd = message.indexOf(") {", handlerStart + 1)
      if (handlerStart < 0 || handlerEnd < 0) return message.take(MAX_DESCRIPTION)
      val handler = message.substring(handlerStart + 2, handlerEnd)
      val callbackStart = message.indexOf("} ", handlerEnd)
      val callback =
        if (callbackStart < 0) "null"
        else message.substring(callbackStart + 2).substringBefore(' ').substringBefore(':')
      val name = if (callback == "null" || callback.isEmpty()) handler else callback
      return name.substringBefore('@').substringAfterLast('.').take(MAX_DESCRIPTION)
    }

    private const val MAX_DESCRIPTION = 80

    /** A note of a stall of [blockedMs] with the innermost frames of [stack], on one line. */
    @VisibleForTesting
    fun stallNote(blockedMs: Long, stack: Array<StackTraceElement>?): String =
      "Blocked for $blockedMs ms" +
        if (stack == null) ""
        else
          stack.take(NOTED_FRAMES).joinToString(separator = " < ", prefix = ": ") {
            "${it.className.substringAfterLast('.')}.${it.methodName}:${it.lineNumber}"
          }

    private var installed: MainThreadStallLogger? = null

    /**
     * Logs stalls only while debug logging is on, since Android builds two strings for every
     * message the main thread runs while a logger is set.
     */
    @JvmStatic
    fun setEnabled(enabled: Boolean) {
      if (enabled == (installed != null)) {
        return
      }
      installed?.watchdog?.looper?.quit()
      recent.clear()
      installed =
        if (enabled) MainThreadStallLogger(Handler(HandlerThread(TAG).apply { start() }.looper))
        else null
      Looper.getMainLooper().setMessageLogging(installed)
    }
  }
}
