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

package io.github.aaron_gh.sandfly.screenreader.overview

import android.accessibilityservice.AccessibilityService
import android.app.KeyguardManager
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.annotation.StringRes
import io.github.aaron_gh.sandfly.screenreader.Feedback
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.shizuku.ShizukuShell
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem
import io.github.aaron_gh.sandfly.utils.output.SpeechController
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions

/**
 * The Previous app and Next app commands: Previous app opens the app before the one on screen in the
 * recent apps, and repeated, goes further back; Next app goes forward again. Each opened app's name
 * is spoken. The steps keep the order of the apps as [AppStepOrder] describes.
 *
 * The recent tasks are read and opened through Shizuku, as for SandFly's overview. Without it, the
 * steps go through SandFly's own list of apps.
 *
 * Runs on the main thread.
 */
object RecentAppSteps {
  /** How long the tasks that were read and the Shizuku service are kept after a step. */
  private const val KEEP_MS = 5_000L

  private val handler = Handler(Looper.getMainLooper())

  private val order = AppStepOrder()
  /** Counts reads, so that a late one is ignored. */
  private var reads = 0
  private var reading = false
  /** The tasks, without the launcher, for steps that follow each other quickly. */
  private var tasks: List<RecentTask>? = null
  /** Whether [tasks] is SandFly's own list. */
  private var ownList = false
  /** Steps requested while the tasks were read: positive is back, negative forward. */
  private var pendingSteps = 0
  /** The position of the task opened last, or of the app on screen at the start; -1 for none. */
  private var index = -1
  /** The position Next app goes forward to at most: the app on screen at the start. */
  private var newest = 0
  /** When the read of the tasks started. */
  private var readSince = 0L
  /** Whether the Shizuku service is held for the next steps. */
  private var holding = false

  private val releaseLater = Runnable { release() }

  /** Takes a step: [back] toward the apps used before, otherwise forward. */
  @JvmStatic
  fun step(service: AccessibilityService, back: Boolean): Boolean {
    if (isLocked(service)) {
      return false
    }
    val step = if (back) 1 else -1
    val front = OverviewActivity.openedFrom() ?: RecentTasks.frontPackages(service)
    val now = SystemClock.uptimeMillis()
    if (reading && now - readSince <= PreviousApp.READ_LIMIT_MS) {
      // The steps are taken once the tasks are read.
      pendingSteps += step
      return true
    }
    val continues = order.continues(front, now)
    if (continues && tasks != null) {
      return move(service, step)
    }
    release()
    if (!continues) {
      order.end()
      // The app in front when SandFly started may have sent no event since.
      front.singleOrNull()?.let { RecentApps.onAppShown(service, it) }
    }
    if (!RecentTasks.isAvailable(service)) {
      return onRead(service, RecentApps.tasks(), own = true, step, front, continues)
    }
    read(service, step, front, continues)
    return true
  }

  private fun read(service: AccessibilityService, step: Int, front: List<String>, continues: Boolean) {
    val current = ++reads
    reading = true
    pendingSteps = step
    holding = true
    ShizukuShell.hold(service)
    readSince = SystemClock.uptimeMillis()
    RecentTasks.load(service) { result ->
      if (current != reads) return@load
      val steps = pendingSteps
      reading = false
      pendingSteps = 0
      when {
        // SandFly was turned off or suspended while the tasks were read.
        SandFlyService.getInstance() == null || !SandFlyService.isServiceActive() -> release()
        isLocked(service) -> release()
        SystemClock.uptimeMillis() - readSince > PreviousApp.READ_LIMIT_MS -> {
          release()
          say(R.string.overview_failed)
        }
        else ->
          onRead(service, result ?: RecentApps.tasks(), own = result == null, steps, front, continues)
      }
    }
  }

  private fun onRead(
    service: AccessibilityService,
    result: List<RecentTask>,
    own: Boolean,
    steps: Int,
    front: List<String>,
    continues: Boolean,
  ): Boolean {
    val home = RecentTasks.homePackage(service)
    val apps = result.filter { it.packageName != home }
    val sequence = order.sequence(apps)
    val position = if (continues) order.currentIndex(sequence) else -1
    if (position >= 0) {
      tasks = sequence
      index = position
      newest = minOf(newest, position)
    } else {
      tasks = apps
      index = RecentTasks.frontIndex(apps, front)
      newest = maxOf(index, 0)
      order.start(apps, index, front)
    }
    ownList = own
    return move(service, steps)
  }

  private fun move(service: AccessibilityService, steps: Int): Boolean {
    val list = tasks ?: return false
    handler.removeCallbacks(releaseLater)
    handler.postDelayed(releaseLater, KEEP_MS)
    if (steps == 0) return true
    val target = target(index, steps, newest, list.size)
    if (target == index) {
      if (steps > 0 && ownList && !order.moved) {
        // SandFly's own list has only the apps used since SandFly started.
        return PreviousApp.performRecentsTwice(service)
      }
      say(if (steps > 0) R.string.overview_no_previous_app else R.string.overview_no_next_app)
      return true
    }
    index = target
    val task = list[target]
    order.onStep(task, SystemClock.uptimeMillis())
    speak(task.name(service))
    RecentTasks.open(service, task) { worked ->
      if (!worked) say(R.string.overview_failed)
    }
    return true
  }

  /** Ends the steps when the home screen or an app that they didn't open is shown. */
  internal fun onAppShown(packageName: String, home: Boolean) {
    order.onAppShown(packageName, home, SystemClock.uptimeMillis())
  }

  /** [tasks], most recent first, with the apps that were only stepped through where they were. */
  internal fun settled(tasks: List<RecentTask>): List<RecentTask> = order.settled(tasks)

  /**
   * The position [steps] away from [current] in a list of [size] tasks, positive toward older
   * tasks, going no further than the oldest task or than [newest] toward newer ones. Returns
   * [current] when there is no task that way.
   */
  internal fun target(current: Int, steps: Int, newest: Int, size: Int): Int =
    when {
      steps > 0 -> minOf(current + steps, size - 1).takeIf { it > current } ?: current
      steps < 0 -> maxOf(current + steps, newest).takeIf { it < current } ?: current
      else -> current
    }

  /** Ends the steps, so that the app opened next counts as opened by the user. */
  internal fun end() {
    release()
    order.end()
  }

  /**
   * Ends the steps and clears SandFly's own list of apps, as when SandFly is turned off, so that a
   * read under way opens no task.
   */
  @JvmStatic
  fun stop() {
    release()
    order.clear()
    RecentApps.clear()
  }

  /** Drops the tasks that were read. The next step reads them again and keeps their order. */
  private fun release() {
    handler.removeCallbacks(releaseLater)
    reads++
    reading = false
    pendingSteps = 0
    tasks = null
    if (holding) {
      holding = false
      ShizukuShell.release()
    }
  }

  private fun isLocked(service: AccessibilityService): Boolean =
    service.getSystemService(KeyguardManager::class.java).isKeyguardLocked

  private fun speak(text: CharSequence) {
    val sandFly = SandFlyService.getInstance() ?: return
    sandFly.feedbackReturner?.returnFeedback(
      EVENT_ID_UNTRACKED,
      Feedback.speech(
        text,
        SpeakOptions.create()
          // The app's window and focus are spoken after the name, not over it.
          .setQueueMode(SpeechController.QUEUE_MODE_INTERRUPT_AND_UNINTERRUPTIBLE_BY_NEW_SPEECH)
          .setFlags(FeedbackItem.FLAG_NO_HISTORY or FeedbackItem.FLAG_FORCE_FEEDBACK_ALL),
      ),
    )
  }

  private fun say(@StringRes text: Int) {
    val sandFly = SandFlyService.getInstance() ?: return
    sandFly.feedbackReturner?.returnFeedback(
      EVENT_ID_UNTRACKED,
      Feedback.requestedSpeech(sandFly.getString(text)),
    )
  }
}
