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

package io.github.aaron_gh.sandfly.screenreader.preference

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.Intent
import android.os.Bundle
import io.github.aaron_gh.sandfly.screenreader.userguide.UserGuideActivity
import io.github.aaron_gh.sandfly.utils.preference.BasePreferencesActivity
import java.lang.ref.WeakReference

/**
 * Starts settings screens that a gesture, command or menu opens from the service.
 *
 * With a SandFly settings screen in front, the screen opens on top of it in the same task, so Back
 * returns to the screen that was in front. Otherwise the intent starts with the flags the caller
 * gave it, which for most screens clear the settings task so that Back leaves settings.
 */
object SettingsScreenLauncher {
  /** Flags that start a screen in a new or cleared task; dropped while settings are in front. */
  private const val TASK_FLAGS =
    Intent.FLAG_ACTIVITY_NEW_TASK or
      Intent.FLAG_ACTIVITY_CLEAR_TASK or
      Intent.FLAG_ACTIVITY_MULTIPLE_TASK or
      Intent.FLAG_ACTIVITY_CLEAR_TOP

  /** The resumed SandFly settings activity, if any. Written on the main thread only. */
  @Volatile private var front: WeakReference<Activity>? = null

  private var application: Application? = null

  private val callbacks =
    object : Application.ActivityLifecycleCallbacks {
      override fun onActivityResumed(activity: Activity) {
        if (isSettingsScreen(activity)) front = WeakReference(activity)
      }

      override fun onActivityPaused(activity: Activity) = clear(activity)

      override fun onActivityDestroyed(activity: Activity) = clear(activity)

      override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}

      override fun onActivityStarted(activity: Activity) {}

      override fun onActivityStopped(activity: Activity) {}

      override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
    }

  /** Starts tracking the settings screen in front. Called once by the application. */
  @JvmStatic
  fun install(app: Application) {
    if (application === app) return
    // Only tests create a second application.
    application?.unregisterActivityLifecycleCallbacks(callbacks)
    front = null
    application = app
    app.registerActivityLifecycleCallbacks(callbacks)
  }

  /** Whether [activity] is a SandFly settings screen, where a gesture-opened screen stacks. */
  @JvmStatic
  fun isSettingsScreen(activity: Activity): Boolean =
    activity is BasePreferencesActivity || activity is UserGuideActivity

  /** The intent's flags for opening on top of a settings screen in the same task. */
  @JvmStatic fun flagsOnTop(flags: Int): Int = flags and TASK_FLAGS.inv()

  /** The settings screen in front that can start another one, or null. */
  @JvmStatic
  fun frontScreen(): Activity? {
    val activity = front?.get() ?: return null
    return if (activity.isFinishing || activity.isDestroyed) null else activity
  }

  /**
   * Starts [intent], which carries the flags for when no settings screen is in front. With one in
   * front, the intent starts from that screen without task flags. Throws as
   * [Context.startActivity] does.
   */
  @JvmStatic
  fun start(context: Context, intent: Intent) {
    val activity = frontScreen()
    if (activity == null) {
      context.startActivity(intent)
      return
    }
    intent.flags = flagsOnTop(intent.flags)
    activity.startActivity(intent)
  }

  private fun clear(activity: Activity) {
    if (front?.get() === activity) front = null
  }
}
