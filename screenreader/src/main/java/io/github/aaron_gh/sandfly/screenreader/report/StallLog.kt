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

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.os.PowerManager
import android.os.Process
import android.os.SystemClock
import androidx.annotation.VisibleForTesting
import androidx.core.content.ContextCompat
import io.github.aaron_gh.sandfly.screenreader.gesture.AppGestures
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Records when the screen reader's main thread stops responding, so that a problem report can
 * include it: a hang writes no turn-off or crash record, and a restart clears the log.
 *
 * While the screen is on, a thread of its own posts to the main thread every few seconds. If the
 * post has not run after [StallDetector.STAGES_MS], it saves the stack of the main thread and of
 * the threads running SandFly's code, and the end of the log. The first stage is at 5 s, when
 * Android shows Not responding for a touch or key that the main thread hasn't taken, so the stack
 * is saved even when the user closes SandFly from that message at once.
 *
 * With the screen off, the checks stop once the last post has run, and start again when the
 * screen turns on. The screen's broadcasts are received on the checking thread, so that a main
 * thread that doesn't respond doesn't keep the checks stopped.
 */
object StallLog {
  private const val TAG = "StallLog"
  private const val DIR_NAME = "stalls"
  private const val LOG_LINES = 200
  private const val MAX_RECORD_CHARS = 30_000
  private const val MAX_STACK_FRAMES = 40
  private const val MAX_OTHER_THREADS = 12
  private const val MAX_OTHER_FRAMES = 12
  @VisibleForTesting internal const val MAX_RECORDS = 3
  /** A stall older than this is left out of reports. */
  private const val MAX_AGE_MS = 7L * 24 * 60 * 60 * 1000
  private const val APP_PACKAGE_PREFIX = "io.github.aaron_gh.sandfly"

  private var thread: HandlerThread? = null
  private var watcher: Handler? = null
  private var screenReceiver: BroadcastReceiver? = null
  private var appContext: Context? = null
  private val main = Handler(Looper.getMainLooper())

  // Used only on the watcher thread.
  private var detector = StallDetector()
  private var currentRecord: File? = null

  private val ping = Runnable {
    val answered = SystemClock.uptimeMillis()
    watcher?.post { onAnswered(answered) }
  }

  /** Starts watching the main thread, when the screen reader is turned on. */
  @JvmStatic
  @Synchronized
  fun start(context: Context) {
    if (thread != null) return
    val app = context.applicationContext
    detector = StallDetector()
    currentRecord = null
    val started = HandlerThread(TAG).apply { start() }
    val handler = Handler(started.looper)
    thread = started
    watcher = handler
    val power = app.getSystemService(PowerManager::class.java)
    // Set before the first check is posted, which makes it visible to the checking thread.
    var receivesScreenOn = false
    val checker =
      object : Runnable {
        override fun run() {
          val interactive = power?.isInteractive != false
          try {
            check(app, interactive)
          } catch (t: Throwable) {
            LogUtils.w(TAG, "Cannot check the main thread: %s", t)
          }
          // Off: no checks until the screen turns on, unless a post is still waiting.
          if (detector.keepsChecking(interactive) || !receivesScreenOn) {
            handler.postDelayed(this, StallDetector.checkInterval(interactive))
          }
        }
      }
    val receiver =
      object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
          if (intent.action != Intent.ACTION_SCREEN_ON) return
          // Runs on the checking thread: at once, and on the regular interval from now on.
          handler.removeCallbacks(checker)
          handler.post(checker)
        }
      }
    try {
      ContextCompat.registerReceiver(
        app,
        receiver,
        IntentFilter(Intent.ACTION_SCREEN_ON),
        null,
        handler,
        ContextCompat.RECEIVER_NOT_EXPORTED,
      )
      screenReceiver = receiver
      appContext = app
      receivesScreenOn = true
    } catch (e: RuntimeException) {
      LogUtils.w(TAG, "Cannot receive screen on: %s", e)
    }
    handler.post(checker)
  }

  /** Stops watching, when the screen reader is turned off. */
  @JvmStatic
  @Synchronized
  fun stop() {
    main.removeCallbacks(ping)
    screenReceiver?.let { receiver ->
      try {
        appContext?.unregisterReceiver(receiver)
      } catch (e: RuntimeException) {
        LogUtils.w(TAG, "Cannot stop receiving screen on: %s", e)
      }
    }
    screenReceiver = null
    appContext = null
    thread?.quit()
    thread = null
    watcher = null
  }

  private fun check(app: Context, interactive: Boolean) {
    val now = SystemClock.uptimeMillis()
    when (val decision = detector.tick(now, interactive)) {
      StallDetector.PING -> main.post(ping)
      StallDetector.NOTHING -> {}
      else -> record(app, decision)
    }
  }

  private fun onAnswered(answered: Long) {
    val stalled = detector.answered(answered) ?: return
    currentRecord?.let { file ->
      runCatching { file.appendText("\nMain thread responded after ${stalled / 1000} s.\n") }
    }
    currentRecord = null
  }

  private fun record(app: Context, stalledMs: Long) {
    val first = currentRecord == null
    val file = currentRecord ?: newRecord(app).also { currentRecord = it }
    val time = SimpleDateFormat("MM-dd HH:mm:ss.SSS", Locale.ROOT).format(Date())
    val text = buildString {
      append(time).append(" pid ").append(Process.myPid())
      append(": main thread not responding for ").append(stalledMs / 1000).append(" s\n")
      if (first) append("App in front: ").append(AppGestures.appShown().ifEmpty { "unknown" }).append('\n')
      if (first) {
        PreferenceChangeLog.read()?.let { append("Last preference changes:\n").append(it).append('\n') }
      }
      append(stacks())
      append('\n')
    }
    // The stacks go first: the process may not live until the log has been read.
    file.appendText(text.take(MAX_RECORD_CHARS))
    if (first) {
      val log =
        ProblemReportSender.readLog(
          Process.myPid(),
          LOG_LINES,
          ProblemReportSender.MAIN_LOG_PRIORITY,
        )
      if (log != null) file.appendText("Log:\n" + log.takeLast(MAX_RECORD_CHARS) + "\n")
    }
  }

  private fun newRecord(app: Context): File {
    val dir = dir(app).apply { mkdirs() }
    prune(dir, MAX_RECORDS - 1)
    return File(dir, "${System.currentTimeMillis()}.txt")
  }

  /** Deletes all but the [keep] newest records in [dir]. */
  @VisibleForTesting
  internal fun prune(dir: File, keep: Int) {
    val records = dir.listFiles()?.sortedBy { it.name.substringBefore('.').toLongOrNull() ?: 0L }
    records?.dropLast(keep)?.forEach { it.delete() }
  }

  private fun stacks(): String = buildString {
    val mainThread = Looper.getMainLooper().thread
    append("Main thread, ").append(mainThread.state).append(":\n")
    appendFrames(mainThread.stackTrace, MAX_STACK_FRAMES)
    var others = 0
    for ((other, frames) in Thread.getAllStackTraces()) {
      if (other === mainThread || others >= MAX_OTHER_THREADS) continue
      if (frames.none { it.className.startsWith(APP_PACKAGE_PREFIX) }) continue
      others++
      append(other.name).append(", ").append(other.state).append(":\n")
      appendFrames(frames, MAX_OTHER_FRAMES)
    }
  }

  private fun StringBuilder.appendFrames(frames: Array<StackTraceElement>, max: Int) {
    frames.take(max).forEach { append("\tat ").append(it).append('\n') }
  }

  /** The stalls recorded in the last week, oldest first, or null if there are none. */
  @JvmStatic
  fun read(context: Context): String? {
    val cutoff = System.currentTimeMillis() - MAX_AGE_MS
    val records =
      dir(context.applicationContext).listFiles()?.filter { it.lastModified() >= cutoff }
        ?.sortedBy { it.name.substringBefore('.').toLongOrNull() ?: 0L }
        ?: return null
    return records
      .mapNotNull { runCatching { it.readText() }.getOrNull() }
      .filter { it.isNotBlank() }
      .takeIf { it.isNotEmpty() }
      ?.joinToString("\n")
  }

  /** Forgets the stalls, once a report has carried them. */
  @JvmStatic
  fun clear(context: Context) {
    dir(context.applicationContext).listFiles()?.forEach { it.delete() }
  }

  private fun dir(app: Context) = File(app.createDeviceProtectedStorageContext().filesDir, DIR_NAME)
}

/**
 * Decides when a post to the main thread has taken long enough to record. It is called on one
 * thread only.
 */
internal class StallDetector {
  private var pingedAt: Long? = null
  private var stagesRecorded = 0

  /**
   * Returns [PING] to post to the main thread, the time in milliseconds it has not responded for
   * when that should be recorded, or [NOTHING]. [canPing] is false while the screen is off.
   */
  fun tick(now: Long, canPing: Boolean): Long {
    val pinged = pingedAt
    if (pinged == null) {
      if (!canPing) return NOTHING
      pingedAt = now
      return PING
    }
    val stalled = now - pinged
    if (stagesRecorded < STAGES_MS.size && stalled >= STAGES_MS[stagesRecorded]) {
      stagesRecorded++
      return stalled
    }
    return NOTHING
  }

  /**
   * Whether to check again with the screen [interactive] or off: off, only while a post to the
   * main thread hasn't run, so that a stall that started before the screen turned off is recorded.
   */
  fun keepsChecking(interactive: Boolean): Boolean = interactive || pingedAt != null

  /** The main thread ran the post. Returns how long it took if that was recorded, or null. */
  fun answered(now: Long): Long? {
    val pinged = pingedAt ?: return null
    val recorded = stagesRecorded > 0
    pingedAt = null
    stagesRecorded = 0
    return if (recorded) now - pinged else null
  }

  companion object {
    const val PING = -1L
    const val NOTHING = -2L
    /**
     * How long the main thread has not responded for at each record of its stacks. The first is
     * Android's timeout for input, after which it shows Not responding.
     */
    val STAGES_MS = longArrayOf(5_000, 10_000, 30_000, 60_000)

    /**
     * How often to check while the screen is on: half the first stage, so a stall of 5 s is seen
     * within 7.5 s of its start. With the screen off, the main thread isn't pinged, and a post
     * that hasn't run goes on being checked at the slower rate until it runs.
     */
    private const val CHECK_SCREEN_ON_MS = 2_500L
    private const val CHECK_SCREEN_OFF_MS = 5_000L

    /** The time until the next check, with the screen [interactive] or off. */
    @JvmStatic
    fun checkInterval(interactive: Boolean): Long =
      if (interactive) CHECK_SCREEN_ON_MS else CHECK_SCREEN_OFF_MS
  }
}
