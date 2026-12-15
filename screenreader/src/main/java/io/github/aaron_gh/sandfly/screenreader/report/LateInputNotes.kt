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

package io.github.aaron_gh.sandfly.screenreader.report

import androidx.annotation.MainThread
import androidx.annotation.VisibleForTesting
import io.github.aaron_gh.sandfly.screenreader.MainThreadStallLogger
import java.util.Locale

/**
 * Notes for [ReportNotes.lateInput], whatever the log level:
 * - a touch end that the main thread handled [LATE_MS] or more after Android sent it, as when
 *   swipes wait behind other work and then run at once;
 * - a hover that took [SLOW_HOVER_MS] or more from Android sending it to SandFly having handled
 *   it, as when touch exploration lags behind the finger.
 *
 * Each note says how long after the last window change it came and, while debug logging is on, the
 * messages of [RECENT_MIN_MS][MainThreadStallLogger.RECENT_MIN_MS] or more that the main thread ran
 * in that time. Times are in [android.os.SystemClock.uptimeMillis] milliseconds.
 */
@MainThread
object LateInputNotes {
  @VisibleForTesting const val LATE_MS = 300L
  @VisibleForTesting const val SLOW_HOVER_MS = 200L

  /** How long after a window change a note still names it. */
  private const val WINDOW_CHANGE_MS = 10_000L

  private const val NONE = Long.MIN_VALUE

  private var windowChangeMs = NONE

  /** Notes that the windows changed or a window showed another screen at [nowMs]. */
  @JvmStatic
  fun onWindowChange(nowMs: Long) {
    windowChangeMs = nowMs
  }

  /** Notes the touch end that Android sent at [eventTimeMs], handled at [nowMs], if it is late. */
  @JvmStatic
  fun onTouchEnd(eventTimeMs: Long, nowMs: Long) {
    val lateMs = nowMs - eventTimeMs
    if (lateMs >= LATE_MS) {
      ReportNotes.lateInput.add(
        note(
          "Touch end handled $lateMs ms after Android sent it",
          windowChangeMs,
          eventTimeMs,
          MainThreadStallLogger.workSince(eventTimeMs),
        )
      )
    }
  }

  /**
   * Notes the hover that Android sent at [eventTimeMs], whose handling started at [startMs] and
   * ended at [endMs], if it took long.
   */
  @JvmStatic
  fun onHoverHandled(eventTimeMs: Long, startMs: Long, endMs: Long) {
    if (endMs - eventTimeMs >= SLOW_HOVER_MS) {
      ReportNotes.lateInput.add(
        note(
          "Hover handled ${endMs - eventTimeMs} ms after the app sent it, " +
            "in ${endMs - startMs} ms",
          windowChangeMs,
          eventTimeMs,
          MainThreadStallLogger.workSince(eventTimeMs),
        )
      )
    }
  }

  /**
   * A note that starts with [what], about an event sent at [eventTimeMs], with the time since the
   * window change at [windowChangeMs] and the [work] the main thread did, if known.
   */
  @VisibleForTesting
  @JvmStatic
  fun note(what: String, windowChangeMs: Long, eventTimeMs: Long, work: String?): String {
    val note = StringBuilder(what)
    val sinceChange = eventTimeMs - windowChangeMs
    if (windowChangeMs == NONE || sinceChange > WINDOW_CHANGE_MS) {
      note.append(", no window change in the ")
        .append(WINDOW_CHANGE_MS / 1000)
        .append(" s before")
    } else {
      note.append(", ")
        .append(String.format(Locale.ROOT, "%.1f s", sinceChange.coerceAtLeast(0) / 1000.0))
        .append(" after a window change")
    }
    if (work != null) {
      note.append(". Main thread: ").append(work)
    }
    return note.toString()
  }

  @VisibleForTesting
  @JvmStatic
  fun clear() {
    windowChangeMs = NONE
  }
}
