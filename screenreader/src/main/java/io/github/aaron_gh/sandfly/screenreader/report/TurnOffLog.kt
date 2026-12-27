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

package io.github.aaron_gh.sandfly.screenreader.report

import android.content.Context
import android.os.Process
import android.provider.Settings
import androidx.annotation.VisibleForTesting
import io.github.aaron_gh.sandfly.screenreader.migration.AppIdMove
import io.github.aaron_gh.sandfly.screenreader.migration.ComponentLists
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Keeps SandFly's log from when its screen reader was last turned off, so that a problem report sent
 * after it can include it: on some phones, the log keeps only the last few minutes.
 */
object TurnOffLog {
  private const val TAG = "TurnOffLog"
  private const val FILE_NAME = "last_turn_off.txt"
  private const val LOG_LINES = 400
  internal const val MAX_CHARS = 60_000
  /** A turn-off older than this is left out of reports. */
  private const val MAX_AGE_MS = 7L * 24 * 60 * 60 * 1000

  /**
   * Records the turn-off now: whether the service is still among Android's enabled accessibility
   * services, [activeApp], the app in front, whether touch handling was given back to Android
   * ([touchHandlingReleased]), and the end of the log. The log is read on a thread of
   * its own.
   */
  @JvmStatic
  fun record(context: Context, activeApp: CharSequence?, touchHandlingReleased: Boolean) {
    val app = context.applicationContext
    val time = SimpleDateFormat("MM-dd HH:mm:ss.SSS", Locale.ROOT).format(Date())
    val enabled =
      runCatching {
          Settings.Secure.getString(app.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
        }
        .getOrNull()
    val stillOn = ComponentLists.contains(enabled, AppIdMove.serviceName(app.packageName))
    val head =
      "$time pid ${Process.myPid()}\n" +
        "Still an enabled accessibility service: ${if (stillOn) "yes" else "no"}\n" +
        "App in front: ${activeApp ?: "unknown"}\n" +
        "Touch handling given back to Android: ${if (touchHandlingReleased) "yes" else "no, already disconnected"}\n" +
        "Enabled accessibility services: $enabled\n\n"
    val pid = Process.myPid()
    Thread(
        {
          val log =
            ProblemReportSender.readLog(pid, LOG_LINES, ProblemReportSender.MAIN_LOG_PRIORITY)
              .orEmpty()
          try {
            file(app).writeText(compose(head, log))
          } catch (e: IOException) {
            LogUtils.w(TAG, "Cannot keep the turn-off log: %s", e)
          }
        },
        TAG,
      )
      .start()
  }

  /**
   * [head] and as many whole lines from the end of [log] as fit in [MAX_CHARS] with it. The head
   * is always kept: a log filled by a phone's own repeated lines used to push it out.
   */
  @VisibleForTesting
  internal fun compose(head: String, log: String): String {
    val room = (MAX_CHARS - head.length).coerceAtLeast(0)
    if (log.length <= room) return head + log
    return head + log.takeLast(room).substringAfter('\n')
  }

  /**
   * The last turn-off, if it was in the last week, or null. Of a turn-off more than an hour ago,
   * which the report is less likely to be about, only the end of the log comes, so that it leaves
   * the report's room to the log of the problem the reporter just met.
   */
  @JvmStatic
  fun read(context: Context): String? {
    val file = file(context.applicationContext)
    val age = System.currentTimeMillis() - file.lastModified()
    if (!file.isFile || age > MAX_AGE_MS) return null
    val text = runCatching { file.readText() }.getOrNull()?.takeIf { it.isNotBlank() } ?: return null
    return shorten(text, recent = age <= RECENT_MS)
  }

  /** [text] of a turn-off log with its log compacted, and with only its end if not [recent]. */
  @VisibleForTesting
  internal fun shorten(text: String, recent: Boolean): String {
    val split = text.indexOf("\n\n")
    if (split < 0) return text
    val head = text.substring(0, split + 2)
    val log = ProblemReportSender.compact(text.substring(split + 2))
    if (recent || log.length <= OLD_LOG_CHARS) return head + log
    return head + log.takeLast(OLD_LOG_CHARS).substringAfter('\n')
  }

  /** How long after a turn-off its whole log comes with reports. */
  private const val RECENT_MS = 60L * 60 * 1000

  /** The most characters of the log of an older turn-off in a report. */
  private const val OLD_LOG_CHARS = 10_000

  /** Forgets the last turn-off, once a report has carried it. */
  @JvmStatic
  fun clear(context: Context) {
    file(context.applicationContext).delete()
  }

  private fun file(app: Context) = File(app.createDeviceProtectedStorageContext().filesDir, FILE_NAME)
}
