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
import java.util.Locale

/**
 * Removes SandFly's own tasks from the recent apps on OnePlus, OPPO and realme phones once the user
 * has left SandFly's screens for another app and then shows the home screen or the recent apps.
 * Close all in those phones' recent apps ends the process of every task it removes, which ends the
 * screen reader with it until Android starts it again. The task used last is brought to the front
 * by Close all instead, so SandFly's task stays while no other app has been used since. Script
 * windows stay: they are the script's, which ends them when they close.
 *
 * Used on the main thread.
 */
object LeftTaskRemover {
  private const val TAG = "LeftTaskRemover"
  private const val SCRIPT_WINDOW_CLASS =
    "io.github.aaron_gh.sandfly.screenreader.scripting.ScriptWindowActivity"
  private const val SYSTEM_UI_PACKAGE = "com.android.systemui"

  /** Makers whose Close all in the recent apps ends the processes of the tasks it removes. */
  private val MAKERS = setOf("oneplus", "oppo", "realme")

  private val handler = Handler(Looper.getMainLooper())
  private var application: Application? = null

  /** SandFly activities of this process that are started. */
  private var started = 0

  /** Whether an app other than SandFly, the home app and System UI was shown after SandFly's own. */
  private var otherAppUsed = false

  /** Whether the home app's window was the last app window shown. */
  private var homeInFront = false

  /** Whether SandFly may have tasks to remove; false after they are removed until one starts. */
  private var tasksMayExist = true

  /** Removes the tasks; returns false when one that is shown had to stay. Replaced by tests. */
  @VisibleForTesting internal var remover: (Context) -> Boolean = ::removeTasks

  /** Whether a package is a home app's. Replaced by tests. */
  @VisibleForTesting
  internal var isHome: (Context, CharSequence) -> Boolean = HomeScreenPages::isHomeAppPackage

  private val callbacks =
    object : Application.ActivityLifecycleCallbacks {
      override fun onActivityStarted(activity: Activity) {
        started++
        otherAppUsed = false
        homeInFront = false
        tasksMayExist = true
      }

      override fun onActivityStopped(activity: Activity) {
        started = maxOf(0, started - 1)
        // Home was shown before SandFly's screen stopped, as it does when Home is pressed.
        if (started == 0 && homeInFront) handler.post { removeIfLeft() }
      }

      override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}

      override fun onActivityResumed(activity: Activity) {}

      override fun onActivityPaused(activity: Activity) {}

      override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}

      override fun onActivityDestroyed(activity: Activity) {}
    }

  /** Starts tracking SandFly's screens on the phones that need it. Called by the main process. */
  @JvmStatic
  fun install(app: Application) {
    if (!isAffectedMaker(Build.MANUFACTURER)) return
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
    tasksMayExist = true
    app.registerActivityLifecycleCallbacks(callbacks)
  }

  /** Whether phones by [manufacturer] end the processes of the tasks that Close all removes. */
  @JvmStatic
  fun isAffectedMaker(manufacturer: String?): Boolean =
    manufacturer?.lowercase(Locale.ROOT)?.trim() in MAKERS

  /**
   * Called by the screen reader when an app window comes to the front. SandFly's own windows,
   * including its overlays over other apps, change nothing.
   */
  @JvmStatic
  fun onAppShown(context: Context, packageName: CharSequence?) {
    if (application == null) return
    val name = packageName?.toString() ?: return
    if (name == context.packageName) return
    if (isHome(context, name)) {
      homeInFront = true
      removeIfLeft()
    } else {
      homeInFront = false
      if (name != SYSTEM_UI_PACKAGE) otherAppUsed = true
    }
  }

  private fun removeIfLeft() {
    val app = application ?: return
    if (!tasksMayExist || !otherAppUsed || !homeInFront || started > 0) return
    tasksMayExist = !remover(app)
  }

  /** Removes SandFly's tasks except script windows and shown ones; false when one stayed shown. */
  private fun removeTasks(context: Context): Boolean {
    val manager = context.getSystemService(ActivityManager::class.java) ?: return true
    var removed = 0
    var shownLeft = false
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
        if (info.baseActivity?.className == SCRIPT_WINDOW_CLASS) continue
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && info.isVisible) {
          shownLeft = true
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
    return !shownLeft
  }

  @VisibleForTesting
  internal fun resetForTesting() {
    application?.unregisterActivityLifecycleCallbacks(callbacks)
    application = null
    handler.removeCallbacksAndMessages(null)
    remover = ::removeTasks
    isHome = HomeScreenPages::isHomeAppPackage
  }
}
