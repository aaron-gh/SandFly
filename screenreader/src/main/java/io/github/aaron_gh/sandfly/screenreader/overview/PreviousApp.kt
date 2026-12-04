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
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED

/**
 * Switches to the app used before the one on screen, for the Go to last app command, or before the one
 * that SandFly's overview was opened from, for the Overview action performed again while the overview
 * is on screen. Reads the recent tasks through Shizuku when it
 * runs and allows SandFly, and SandFly's own list of apps otherwise.
 *
 * Runs on the main thread.
 */
object PreviousApp {
  /** Time for the system's overview to open before the second Recents action. */
  private const val RECENTS_INTERVAL_MS = 500L

  /**
   * The longest a read of the recent tasks can take for its result to be acted on. It includes
   * starting the Shizuku service, which runs anew for each use from an ordinary app.
   */
  internal const val READ_LIMIT_MS = 5_000L

  /** What to do when the read of the recent tasks ends. */
  internal enum class AfterRead {
    NOTHING,
    SAY_FAILED,
    SWITCH,
  }

  private val handler = Handler(Looper.getMainLooper())

  /** Whether the second Recents action is still to be performed. */
  private var secondRecentsPending = false

  /**
   * Switches to the app used last, and back when run again. The switch ends the steps of Previous app
   * and Next app. When SandFly's own list has no other app, such as after SandFly starts, the system's
   * overview switches. Returns whether it started.
   */
  @JvmStatic
  fun switchToLast(service: AccessibilityService): Boolean {
    RecentAppSteps.end()
    return switchTo(service, withSystemOverview = OverviewActivity.openedFrom() == null)
  }

  /** Returns whether the switch started: false on the lock screen. */
  @JvmStatic
  fun switchTo(service: AccessibilityService): Boolean =
    switchTo(service, withSystemOverview = false)

  private fun switchTo(service: AccessibilityService, withSystemOverview: Boolean): Boolean {
    if (isLocked(service)) {
      return false
    }
    val front = OverviewActivity.openedFrom() ?: RecentTasks.frontPackages(service)
    if (!RecentTasks.isAvailable(service)) {
      return open(service, RecentApps.tasks(), front, withSystemOverview)
    }
    val requestedAt = SystemClock.uptimeMillis()
    RecentTasks.load(service) { tasks ->
      when (afterRead(SystemClock.uptimeMillis() - requestedAt, isLocked(service))) {
        AfterRead.NOTHING -> {}
        AfterRead.SAY_FAILED -> say(R.string.overview_failed)
        AfterRead.SWITCH ->
          open(
            service,
            tasks ?: RecentApps.tasks(),
            front,
            withSystemOverview = withSystemOverview && tasks == null,
          )
      }
    }
    return true
  }

  internal fun afterRead(elapsedMs: Long, locked: Boolean): AfterRead =
    when {
      locked -> AfterRead.NOTHING
      elapsedMs > READ_LIMIT_MS -> AfterRead.SAY_FAILED
      else -> AfterRead.SWITCH
    }

  private fun open(
    service: AccessibilityService,
    tasks: List<RecentTask>,
    front: List<String>,
    withSystemOverview: Boolean,
  ): Boolean {
    val previous =
      RecentTasks.previousTask(tasks, front, setOfNotNull(RecentTasks.homePackage(service)))
    if (previous == null) {
      if (withSystemOverview) return performRecentsTwice(service)
      say(R.string.overview_no_previous_app)
      return true
    }
    RecentTasks.open(service, previous) { worked ->
      if (!worked) {
        say(R.string.overview_failed)
      }
    }
    return true
  }

  private fun isLocked(service: AccessibilityService): Boolean =
    service.getSystemService(KeyguardManager::class.java).isKeyguardLocked

  /**
   * Switches to the previous app by performing the system's Recents action twice. Returns whether it
   * started.
   */
  fun performRecentsTwice(service: AccessibilityService): Boolean {
    if (secondRecentsPending) {
      return true
    }
    SystemOverviewRedirect.keepSystemOverview()
    if (!service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_RECENTS)) {
      return false
    }
    secondRecentsPending = true
    handler.postDelayed(
      {
        secondRecentsPending = false
        SandFlyService.getInstance()?.performGlobalAction(AccessibilityService.GLOBAL_ACTION_RECENTS)
      },
      RECENTS_INTERVAL_MS,
    )
    return true
  }

  private fun say(@StringRes text: Int) {
    val sandFly = SandFlyService.getInstance() ?: return
    sandFly.feedbackReturner?.returnFeedback(
      EVENT_ID_UNTRACKED,
      Feedback.requestedSpeech(sandFly.getString(text)),
    )
  }
}
