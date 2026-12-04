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
      val blockedMs = SystemClock.uptimeMillis() - dispatchStartMs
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
      installed =
        if (enabled) MainThreadStallLogger(Handler(HandlerThread(TAG).apply { start() }.looper))
        else null
      Looper.getMainLooper().setMessageLogging(installed)
    }
  }
}
