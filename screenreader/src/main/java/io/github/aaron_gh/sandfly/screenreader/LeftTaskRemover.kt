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

package io.github.aaron_gh.sandfly.screenreader

import android.app.Activity
import android.app.ActivityManager
import android.app.Application
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.annotation.VisibleForTesting
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.HomeScreenPages
import io.github.aaron_gh.sandfly.screenreader.overview.SystemOverviewRedirect
import io.github.aaron_gh.sandfly.utils.FormFactorUtils

/**
 * Removes SandFly's own tasks from the recent apps once the user has left SandFly's screens for
 * another app and then shows the home screen. On many phones, such as OnePlus and OPPO ones, Close
 * all in the recent apps ends the process of every task it removes, which ends the screen reader
 * with it until Android starts it again. The task used last is brought to the front by Close all on
 * those phones instead, so SandFly's task stays while no other app has been used since. Nothing is
 * removed while the system's overview is in front, where a SandFly task may be about to be chosen.
 * Script windows stay: they are the script's, which ends them when they close. Editors stay too,
 * as they can hold text that isn't saved. Not on watches and TVs.
 *
 * Used on the main thread.
 */
object LeftTaskRemover {
  private const val TAG = "LeftTaskRemover"
  private const val PACKAGE = "io.github.aaron_gh.sandfly.screenreader"
  private const val SCRIPT_WINDOW_CLASS = "$PACKAGE.scripting.ScriptWindowActivity"

  /** Screens that can hold text that isn't saved: their tasks stay while they are on top. */
  private val EDITOR_CLASSES =
    setOf(
      "$PACKAGE.scripting.ScriptCodeActivity",
      "$PACKAGE.granularediting.GranularEditingActivity",
      "$PACKAGE.notificationlist.NotificationReplyActivity",
      "$PACKAGE.soundthemes.ThemeDraftActivity",
    )
  private const val SYSTEM_UI_PACKAGE = "com.android.systemui"

  /**
   * How long the home app's window has to stay in front before tasks are removed. Launchers whose
   * home screen also shows the overview set the overview's window title only once it has opened.
   */
  @VisibleForTesting internal const val SETTLE_MS = 1_000L

  private val handler = Handler(Looper.getMainLooper())
  private var application: Application? = null

  /** SandFly activities of this process that are started. */
  private var started = 0

  /**
   * Whether an app other than SandFly, the home app and System UI was shown after SandFly's own
   * screens. Cleared once SandFly's tasks are removed.
   */
  private var otherAppUsed = false

  /** Whether the home app's window was the last app window shown. */
  private var homeInFront = false

  private val removeIfSettled = Runnable { removeIfLeft() }

  /** Removes the tasks; returns false when one had to stay. Replaced by tests. */
  @VisibleForTesting internal var remover: (Context) -> Boolean = ::removeTasks

  /** Whether a package is a home app's. Replaced by tests. */
  @VisibleForTesting
  internal var isHome: (Context, CharSequence) -> Boolean = HomeScreenPages::isHomeAppPackage

  /** Whether the system's overview is in front. Replaced by tests. */
  @VisibleForTesting
  internal var isOverviewInFront: () -> Boolean = {
    SandFlyService.getInstance()?.let { SystemOverviewRedirect.isSystemOverviewActive(it) } == true
  }

  private val callbacks =
    object : Application.ActivityLifecycleCallbacks {
      override fun onActivityStarted(activity: Activity) {
        started++
        onSandFlyScreenShown()
      }

      override fun onActivityStopped(activity: Activity) {
        started = maxOf(0, started - 1)
        // Home was shown before SandFly's screen stopped, as it does when Home is pressed.
        if (started == 0 && homeInFront) scheduleRemoval()
      }

      override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}

      override fun onActivityResumed(activity: Activity) {}

      override fun onActivityPaused(activity: Activity) {}

      override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}

      override fun onActivityDestroyed(activity: Activity) {}
    }

  /** Starts tracking SandFly's screens, except on watches and TVs. Called by the main process. */
  @JvmStatic
  fun install(app: Application) {
    if (FormFactorUtils.isAndroidWear() || FormFactorUtils.isAndroidTv()) return
    installForTesting(app)
  }

  @VisibleForTesting
  internal fun installForTesting(app: Application) {
    if (application === app) return
    application?.unregisterActivityLifecycleCallbacks(callbacks)
    application = app
    started = 0
    otherAppUsed = false
    homeInFront = false
    app.registerActivityLifecycleCallbacks(callbacks)
  }

  /**
   * Called by the screen reader when an app window comes to the front. [ownScreen] is whether a
   * window of SandFly's is one of its screens rather than an overlay; SandFly's overlays change
   * nothing. SandFly's screens of other processes, such as the tutorial, are only seen this way.
   */
  @JvmStatic
  fun onAppShown(context: Context, packageName: CharSequence?, ownScreen: Boolean) {
    if (application == null) return
    val name = packageName?.toString() ?: return
    if (name == context.packageName) {
      if (ownScreen) onSandFlyScreenShown()
      return
    }
    if (isHome(context, name)) {
      homeInFront = true
      scheduleRemoval()
    } else {
      homeInFront = false
      handler.removeCallbacks(removeIfSettled)
      if (name != SYSTEM_UI_PACKAGE) otherAppUsed = true
    }
  }

  private fun onSandFlyScreenShown() {
    otherAppUsed = false
    homeInFront = false
    handler.removeCallbacks(removeIfSettled)
  }

  private fun scheduleRemoval() {
    if (!otherAppUsed || started > 0) return
    handler.removeCallbacks(removeIfSettled)
    handler.postDelayed(removeIfSettled, SETTLE_MS)
  }

  private fun removeIfLeft() {
    val app = application ?: return
    if (!otherAppUsed || !homeInFront || started > 0) return
    // Shown again when the overview closes to the home screen, or tried at the next home screen.
    if (isOverviewInFront()) return
    if (remover(app)) otherAppUsed = false
  }

  /**
   * Removes SandFly's tasks of every process, except script windows, editors and shown ones; false
   * when one stayed.
   */
  private fun removeTasks(context: Context): Boolean {
    val manager = context.getSystemService(ActivityManager::class.java) ?: return true
    var removed = 0
    var left = false
    val tasks =
      try {
        manager.appTasks
      } catch (e: RuntimeException) {
        LogUtils.w(TAG, "Couldn't list SandFly's tasks: %s", e)
        return true
      }
    for (task in tasks) {
      try {
        val info = task.taskInfo ?: continue
        val base = info.baseActivity?.className
        if (base == SCRIPT_WINDOW_CLASS) continue
        // TaskInfo.isVisible is public from Android 12L. Before it, a task counts as not shown; the
        // main process's started screens keep their tasks anyway.
        val visible = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S_V2 && info.isVisible
        if (staysInRecents(base, info.topActivity?.className, visible)) {
          left = true
          continue
        }
        task.finishAndRemoveTask()
        removed++
      } catch (e: IllegalArgumentException) {
        // The task ended meanwhile.
      }
    }
    if (removed > 0) {
      LogUtils.w(TAG, "Removed %d SandFly tasks from the recent apps after another app was used", removed)
    }
    return !left
  }

  /**
   * Whether a task of SandFly's with activities [base] and [top] stays: script windows, editors
   * and shown tasks.
   */
  @VisibleForTesting
  internal fun staysInRecents(base: String?, top: String?, visible: Boolean): Boolean =
    base == SCRIPT_WINDOW_CLASS || top in EDITOR_CLASSES || visible

  @VisibleForTesting
  internal fun resetForTesting() {
    application?.unregisterActivityLifecycleCallbacks(callbacks)
    application = null
    handler.removeCallbacksAndMessages(null)
    remover = ::removeTasks
    isHome = HomeScreenPages::isHomeAppPackage
    isOverviewInFront = {
      SandFlyService.getInstance()?.let { SystemOverviewRedirect.isSystemOverviewActive(it) } == true
    }
  }
}
