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

package io.github.aaron_gh.sandfly.screenreader.scripting

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.pm.PackageManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityWindowInfo
import java.util.concurrent.ConcurrentHashMap
import org.json.JSONObject

class ScriptActivation(private val service: AccessibilityService) {
  private val ownPackage = service.packageName
  private var activePackage: String? = null
  private var focusedPackage: String? = null
  private var metaDataPackage: String? = null
  private var metaData = JSONObject()

  var windowTitle: String? = null
    private set

  @Volatile
  var appInfo: JSONObject = JSONObject()
    private set

  val activity: String?
    get() = activePackage?.let(activityByPackage::get)

  /** The activity last in front in [packageName], or null when none is known. */
  fun activityOf(packageName: String): String? = activityByPackage[packageName]

  fun onWindowStateChanged(event: AccessibilityEvent) {
    val packageName = event.packageName?.toString() ?: return
    val className = event.className?.toString() ?: return
    // Dialogs, drawers, popups and other views of an app send window state changes with their own
    // class, and closing them sends none for the activity under them.
    if (!className.startsWith("android.") && isActivity(packageName, className)) {
      activityByPackage[packageName] = className
    }
  }

  /** Whether [className] is an activity, or activity alias, that [packageName] declares. */
  private fun isActivity(packageName: String, className: String): Boolean {
    val key = "$packageName/$className"
    knownActivities[key]?.let {
      return it
    }
    val activity =
      try {
        @Suppress("DEPRECATION")
        service.packageManager.getActivityInfo(
          ComponentName(packageName, className),
          PackageManager.MATCH_DISABLED_COMPONENTS,
        )
        true
      } catch (e: PackageManager.NameNotFoundException) {
        false
      }
    if (knownActivities.size >= MAX_KNOWN_ACTIVITIES) knownActivities.clear()
    knownActivities[key] = activity
    return activity
  }

  fun onFocusMoved(packageName: String?): Boolean =
    (packageName != focusedPackage).also { focusedPackage = packageName }

  fun refresh() {
    readActiveWindow()
    appInfo =
      jsonObject(
        "package" to activePackage,
        "activity" to activity,
        "window" to windowTitle,
        "meta" to frontAppMetaData(),
      )
  }

  /** The front app's manifest meta-data, read again only when another app comes to the front. */
  private fun frontAppMetaData(): JSONObject {
    val pkg = activePackage
    if (pkg != metaDataPackage) {
      metaDataPackage = pkg
      metaData = pkg?.let(::readMetaData) ?: JSONObject()
    }
    return metaData
  }

  private fun readMetaData(pkg: String): JSONObject {
    val meta = JSONObject()
    val bundle =
      try {
        service.packageManager.getApplicationInfo(pkg, PackageManager.GET_META_DATA).metaData
      } catch (e: PackageManager.NameNotFoundException) {
        null
      } ?: return meta
    for (key in bundle.keySet()) {
      @Suppress("DEPRECATION")
      when (val value = bundle.get(key)) {
        is Boolean,
        is Int,
        is Long,
        is String -> meta.put(key, value)
        // JSONObject refuses NaN and infinity, which an app's manifest can hold, such as "1e39".
        is Float -> if (value.isFinite()) meta.put(key, value.toDouble())
        is Double -> if (value.isFinite()) meta.put(key, value)
      }
    }
    return meta
  }

  /**
   * Whether a Backtalk screen is in front. Scripts change nothing there: one that silences speech,
   * hides items or takes over gestures would otherwise leave no way to reach Scripts in Backtalk's
   * settings and turn it off. Scripts for all apps stay loaded, so that their settings still reach
   * them.
   */
  @Volatile
  var inSandFly = false
    private set

  fun wants(script: InstalledScript): Boolean =
    script.enabled &&
      (script.manifest.isGlobal ||
        script.manifest.apps.any {
          it.packageName != ownPackage &&
            (it.matchesFront(activePackage, activity, windowTitle) ||
              (focusedPackage != activePackage && it.matchesOther(focusedPackage)))
        })

  /**
   * The package of the app in front now, or null when it isn't known. [appInfo] can still have the
   * app before, until the change of window is handled.
   */
  fun frontPackage(): String? = frontWindow()?.root?.packageName?.toString()

  private fun frontWindow(): AccessibilityWindowInfo? =
    frontWindow(runCatching { service.windows.orEmpty() }.getOrDefault(emptyList()))

  private fun readActiveWindow() {
    val active = frontWindow() ?: return
    activePackage = active.root?.packageName?.toString() ?: return
    // A script's own window is no SandFly setting: scripts run there as in any app.
    inSandFly = activePackage == ownPackage && active.id !in ScriptWindows.windowIds
    windowTitle = active.title?.toString()
  }

  internal companion object {
    /**
     * The window of the app in front. Android makes the window being touched the active window, so
     * while a key of the keyboard is touched the keyboard is active, and the window with input focus
     * becomes active again when the finger lifts. The keyboard is no app in front: the window with
     * input focus is taken instead, so scripts don't see an app change at each typed key.
     */
    fun frontWindow(windows: List<AccessibilityWindowInfo>): AccessibilityWindowInfo? {
      fun canBeFront(window: AccessibilityWindowInfo) =
        window.type != AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY &&
          window.type != AccessibilityWindowInfo.TYPE_INPUT_METHOD
      return windows.firstOrNull { it.isActive && canBeFront(it) }
        ?: windows.firstOrNull { it.isFocused && canBeFront(it) }
        ?: windows.firstOrNull { it.type == AccessibilityWindowInfo.TYPE_APPLICATION }
    }

    // An activity is only known from the app's window changes. Turning Backtalk off and on starts a
    // new service in the same process, with the app often still open and sending no window change,
    // so what is known outlives the service. It can be out of date if the app changed activity while
    // Backtalk was off, until the app's next window change.
    private val activityByPackage = ConcurrentHashMap<String, String>()

    // Whether each "package/class" seen in a window state change is an activity of the package.
    private val knownActivities = ConcurrentHashMap<String, Boolean>()
    private const val MAX_KNOWN_ACTIVITIES = 512
  }
}
