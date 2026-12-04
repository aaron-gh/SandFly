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

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import android.os.Process
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.HomeScreenPages
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.KeyboardUtils
import java.util.concurrent.Executors

/**
 * SandFly's own list of recent apps, for when the system's recent tasks can't be read through
 * Shizuku. It holds the packages of the apps whose windows came to the front, without home apps,
 * the keyboard, SandFly and apps that have no icon on the home screen. It is kept in memory only,
 * until SandFly is turned off, and isn't logged.
 *
 * Runs on the main thread.
 */
object RecentApps {
  private const val TAG = "RecentApps"
  internal const val MAX_APPS = 20

  private val labelLoader = Executors.newSingleThreadExecutor { Thread(it, TAG).apply { isDaemon = true } }
  private val handler = Handler(Looper.getMainLooper())

  /** Most recent first. */
  private val packages = ArrayList<String>()

  /** The package shown last, in the list or not, so that its further windows change nothing. */
  private var lastShown: String? = null

  /** Puts [packageName] first in the list when its window has come to the front. */
  @JvmStatic
  fun onAppShown(context: Context, packageName: CharSequence?) {
    val name = packageName?.toString() ?: return
    if (name == lastShown || name == context.packageName) return
    lastShown = name
    val home = HomeScreenPages.isHomeAppPackage(context, name)
    if (!home && (isKeyboard(context, name) || launchIntent(context, name) == null)) return
    RecentAppSteps.onAppShown(name, home)
    if (home) return
    packages.remove(name)
    packages.add(0, name)
    if (packages.size > MAX_APPS) {
      packages.removeAt(packages.lastIndex)
    }
  }

  /** Whether the list has an app to switch to besides the one used last. */
  fun canSwitch(): Boolean = packages.size > 1

  /** The apps, most recent first. Their names aren't read yet: [RecentTask.name] does that. */
  fun tasks(): List<RecentTask> =
    RecentAppSteps.settled(
      packages.map {
        RecentTask(
          id = RecentTask.NO_ID,
          packageName = it,
          component = null,
          user = Process.myUserHandle(),
          appLabel = "",
          title = null,
        )
      }
    )

  /** Reads the apps with their names, most recent first. */
  fun load(context: Context, onResult: (List<RecentTask>) -> Unit) {
    val appContext = context.applicationContext
    val apps = tasks()
    labelLoader.execute {
      val named = apps.map { it.copy(appLabel = label(appContext, it.packageName)) }
      handler.post { onResult(named) }
    }
  }

  /** The name of the app [packageName]. */
  fun label(context: Context, packageName: String): String =
    try {
      val packageManager = context.packageManager
      packageManager.getApplicationLabel(packageManager.getApplicationInfo(packageName, 0)).toString()
    } catch (e: PackageManager.NameNotFoundException) {
      packageName
    }

  /** Opens [packageName] as its icon on the home screen does. Returns whether it worked. */
  fun open(context: Context, packageName: String): Boolean {
    val intent = launchIntent(context, packageName)
    if (intent == null) {
      packages.remove(packageName)
      return false
    }
    return try {
      context.startActivity(intent)
      true
    } catch (e: ActivityNotFoundException) {
      LogUtils.w(TAG, "App not found")
      false
    } catch (e: SecurityException) {
      LogUtils.w(TAG, "App not allowed")
      false
    }
  }

  internal fun clear() {
    packages.clear()
    lastShown = null
  }

  private fun isKeyboard(context: Context, packageName: String): Boolean =
    KeyboardUtils.getCurrentInputMethod(context)?.substringBefore('/') == packageName

  private fun launchIntent(context: Context, packageName: String): Intent? {
    val categories = listOf(Intent.CATEGORY_LAUNCHER, Intent.CATEGORY_LEANBACK_LAUNCHER)
    for (category in if (FormFactorUtils.isAndroidTv()) categories.asReversed() else categories) {
      val intent = Intent(Intent.ACTION_MAIN).addCategory(category)
      val activity =
        context.packageManager
          .queryIntentActivities(Intent(intent).setPackage(packageName), /* flags= */ 0)
          .firstOrNull()
          ?.activityInfo ?: continue
      return intent
        .setClassName(activity.packageName, activity.name)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
    }
    return null
  }
}
