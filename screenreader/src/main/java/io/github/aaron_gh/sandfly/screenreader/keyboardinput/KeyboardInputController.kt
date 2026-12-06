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

package io.github.aaron_gh.sandfly.screenreader.keyboardinput

import android.accessibilityservice.AccessibilityService
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityWindowInfo
import androidx.core.content.ContextCompat
import io.github.aaron_gh.sandfly.screenreader.Feedback
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.monitor.RingerModeAndScreenMonitor
import io.github.aaron_gh.sandfly.utils.AccessibilityWindowInfoUtils.WINDOW_ID_NONE
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.utils.Performance
import io.github.aaron_gh.sandfly.utils.Performance.EventId
import io.github.aaron_gh.sandfly.utils.input.WindowEventInterpreter
import io.github.aaron_gh.sandfly.utils.input.WindowEventInterpreter.EventInterpretation
import io.github.aaron_gh.sandfly.utils.monitor.ScreenMonitor
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem.FLAG_FORCE_FEEDBACK_ALL
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem.FLAG_NO_HISTORY
import io.github.aaron_gh.sandfly.utils.output.SpeechController.QUEUE_MODE_QUEUE
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit

/** Where an app is, for [KeyboardInputPolicy.appTarget]. */
data class KeyboardInputPlace(val inFront: Boolean, val activity: String?, val deviceLocked: Boolean)

object KeyboardInputPolicy {
  /**
   * The keys an app takes: its request, else what its declaration gives in its activity and state.
   * Only parts that ask for it apply while the app isn't in front, and none while the device is
   * locked.
   */
  fun appTarget(
    request: KeyRequest?,
    declaration: KeyboardInputDeclaration?,
    state: String?,
    place: KeyboardInputPlace,
  ): KeyTarget {
    if (!place.inFront && place.deviceLocked) {
      return KeyTarget.NONE
    }
    if (request != null) {
      return if (place.inFront || request.background) request.target else KeyTarget.NONE
    }
    return declaration?.target(place.inFront, place.activity, state) ?: KeyTarget.NONE
  }
}

/**
 * Leaves keys to apps that take them through their manifest or [KeyboardInputService], while they
 * are in front or, when they ask for it, also while they aren't. See docs/keyboard-input-api.md.
 * The keys taken are worked out when windows, activities, requests or the lock state change, so
 * that a key press only looks them up. Used on the main thread only.
 */
class KeyboardInputController(
  private val service: AccessibilityService,
  private val prefs: SharedPreferences,
  private val feedback: Pipeline.FeedbackReturner,
  /** Keeps the package of each window's root. */
  private val windowEventInterpreter: WindowEventInterpreter,
) : WindowEventInterpreter.WindowEventHandler, RingerModeAndScreenMonitor.ScreenChangedListener {

  private val handler = Handler(Looper.getMainLooper())

  /** The keys taken now, by every app together. */
  private var target = KeyTarget.NONE
  /** The app that takes every key, for announcements: the app in front if it does. */
  private var allKeysApp: String? = null

  private var mainWindowId = WINDOW_ID_NONE
  private var appInFront: String? = null
  // The declarations of the installed apps that have one, after the first read.
  private var declarations: Map<String, KeyboardInputDeclaration> = emptyMap()
  private var declarationsRead = false
  // The activity in front of each app whose declaration names activities.
  private val activityByPackage = HashMap<String, String>()
  // Whether "package/class" is an activity of the package, as the package manager says.
  private val knownActivities = HashMap<String, Boolean>()
  // Apps that took every key when the user turned SandFly keyboard input on, which take no keys
  // until they ask again or come to the front again.
  private val held = HashSet<String>()
  private var destroyed = false

  private val requestsChanged: (List<String>) -> Unit = { packages ->
    held.removeAll(packages.toSet())
    evaluate()
  }

  private val packageReceiver =
    object : BroadcastReceiver() {
      override fun onReceive(context: Context, intent: Intent) {
        val pkg = intent.data?.schemeSpecificPart ?: return
        activityByPackage.remove(pkg)
        knownActivities.keys.removeAll { it.startsWith("$pkg/") }
        val removed =
          intent.action == Intent.ACTION_PACKAGE_REMOVED &&
            !intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)
        readDeclaration(pkg, removed)
      }
    }

  // The system holds preference listeners weakly, so this must stay a field.
  private val prefsListener =
    SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
      if (key == KeyboardInputSettings.PREF_APPS_OFF) {
        evaluate()
      }
    }

  init {
    instance = this
    KeyboardInputRequests.onChanged = requestsChanged
    prefs.registerOnSharedPreferenceChangeListener(prefsListener)
    val filter =
      IntentFilter().apply {
        addAction(Intent.ACTION_PACKAGE_ADDED)
        addAction(Intent.ACTION_PACKAGE_REPLACED)
        addAction(Intent.ACTION_PACKAGE_CHANGED)
        addAction(Intent.ACTION_PACKAGE_REMOVED)
        addDataScheme("package")
      }
    ContextCompat.registerReceiver(
      service,
      packageReceiver,
      filter,
      ContextCompat.RECEIVER_NOT_EXPORTED,
    )
    val pm = service.packageManager
    executor.execute {
      val read =
        try {
          KeyboardInputApps.readAll(pm)
        } catch (t: Throwable) {
          LogUtils.e(TAG, "Reading declarations failed: %s", t)
          emptyMap()
        }
      handler.post {
        if (destroyed) {
          return@post
        }
        // Apps updated while the first read ran were read again since, and stay as read then.
        declarations = read + declarations
        declarationsRead = true
        if (read.isNotEmpty()) {
          LogUtils.i(TAG, "Apps that declare keyboard input: %s", read.keys.sorted())
        }
        evaluate()
      }
    }
  }

  /** Whether SandFly leaves the key with [keyCode] to Android. */
  fun takesKey(keyCode: Int): Boolean = target.takes(keyCode)

  /** Whether an app takes every key, so that SandFly keyboard input counts as off. */
  fun takesAllKeys(): Boolean = target.allKeys

  /**
   * Stops the apps that take every key from taking any, for turning SandFly keyboard input on,
   * until each asks again or comes to the front again. Says nothing.
   */
  fun holdAllKeysApps() {
    val takers = appTargets().filter { (_, keys) -> keys.allKeys }.keys
    if (takers.isEmpty()) {
      return
    }
    held += takers
    evaluate(announce = false)
  }

  /**
   * Lets the apps that [holdAllKeysApps] stopped take keys again, and says which app takes every
   * key. Returns false, and says nothing, when none was stopped or none takes every key now.
   */
  fun releaseHeldApps(): Boolean {
    if (held.isEmpty()) {
      return false
    }
    held.clear()
    evaluate(announce = false)
    val app = allKeysApp ?: return false
    speak(service.getString(R.string.keyboard_input_to_app, label(app)))
    return true
  }

  override fun handle(interpretation: EventInterpretation, eventId: EventId?) {
    mainWindowId = interpretation.windowA.id
    evaluate()
  }

  /** Raw events: follows the activity in front of apps whose declarations name activities. */
  fun onAccessibilityEvent(event: AccessibilityEvent) {
    if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
      return
    }
    val pkg = event.packageName?.toString() ?: return
    val className = event.className?.toString() ?: return
    val declaration = declarations[pkg] ?: return
    if (
      !declaration.namesActivities ||
        className.startsWith("android.") ||
        activityByPackage[pkg] == className ||
        !isActivity(pkg, className)
    ) {
      return
    }
    activityByPackage[pkg] = className
    evaluate()
  }

  // Locking and unlocking stop and start background apps' keys often, so they say nothing.
  override fun onScreenChanged(isInteractive: Boolean, eventId: EventId?) =
    evaluate(announce = false)

  /** For the unlock of the device, which lets background requests apply again. */
  fun onDeviceUnlocked() = evaluate(announce = false)

  fun shutdown() {
    destroyed = true
    if (instance === this) {
      instance = null
    }
    if (KeyboardInputRequests.onChanged === requestsChanged) {
      KeyboardInputRequests.onChanged = null
    }
    prefs.unregisterOnSharedPreferenceChangeListener(prefsListener)
    try {
      service.unregisterReceiver(packageReceiver)
    } catch (_: IllegalArgumentException) {}
    target = KeyTarget.NONE
    allKeysApp = null
  }

  /** Reads the declaration of [pkg] again after it was installed, updated or [removed]. */
  private fun readDeclaration(pkg: String, removed: Boolean) {
    if (removed) {
      declarations = declarations - pkg
      held.remove(pkg)
      evaluate()
      return
    }
    val pm = service.packageManager
    executor.execute {
      val declaration =
        try {
          KeyboardInputApps.read(pm, pkg)
        } catch (t: Throwable) {
          LogUtils.e(TAG, "Reading the declaration of %s failed: %s", pkg, t)
          null
        }
      handler.post {
        if (destroyed) {
          return@post
        }
        declarations =
          if (declaration == null) declarations - pkg else declarations + (pkg to declaration)
        evaluate()
      }
    }
  }

  /** Works out the keys taken, and says when an app starts or stops taking every key. */
  private fun evaluate(announce: Boolean = true) {
    if (destroyed) {
      return
    }
    val targets = appTargets()
    var newTarget = KeyTarget.NONE
    targets.values.forEach { newTarget += it }
    // The app in front first, since it comes first in the map.
    val newAllKeysApp = targets.entries.firstOrNull { it.value.allKeys }?.key
    target = newTarget
    if (newAllKeysApp == allKeysApp) {
      return
    }
    allKeysApp = newAllKeysApp
    LogUtils.i(TAG, "Every key goes to %s", newAllKeysApp ?: "SandFly")
    if (announce) {
      speak(
        if (newAllKeysApp == null) service.getString(R.string.keyboard_input_on)
        else service.getString(R.string.keyboard_input_to_app, label(newAllKeysApp))
      )
    }
  }

  /** The keys each app takes, the app in front first. Apps that take none are left out. */
  private fun appTargets(): Map<String, KeyTarget> {
    val candidates = LinkedHashSet<String>()
    val requested = KeyboardInputRequests.packages()
    // Without declarations or requests there is nothing to look at, not even the windows.
    if (declarations.isEmpty() && requested.isEmpty()) {
      appInFront = null
      return emptyMap()
    }
    val front = appInFront(service.windows.orEmpty())
    if (front != appInFront) {
      appInFront = front
      // An app the user stopped takes keys again when it comes back to the front.
      front?.let { held.remove(it) }
    }
    front?.let { candidates += it }
    candidates += declarations.keys
    candidates += requested
    val locked = ScreenMonitor.isDeviceLocked(service)
    val targets = LinkedHashMap<String, KeyTarget>()
    for (pkg in candidates) {
      if (pkg in held || !KeyboardInputSettings.isAppEnabled(prefs, pkg)) {
        continue
      }
      val keys =
        KeyboardInputPolicy.appTarget(
          KeyboardInputRequests.request(pkg),
          declarations[pkg],
          KeyboardInputRequests.state(pkg),
          KeyboardInputPlace(pkg == front, activityByPackage[pkg], locked),
        )
      if (!keys.isNone) {
        targets[pkg] = keys
      }
    }
    return targets
  }

  /**
   * The package of the app in front: the main window's, or else the active application window's.
   * Null for SandFly and System UI.
   */
  private fun appInFront(windows: List<AccessibilityWindowInfo>): String? {
    val window =
      windows.firstOrNull {
        it.id == mainWindowId && it.type == AccessibilityWindowInfo.TYPE_APPLICATION
      }
        ?: windows.firstOrNull {
          it.isActive && it.type == AccessibilityWindowInfo.TYPE_APPLICATION
        }
        ?: return null
    return windowEventInterpreter.getRootPackageName(window)?.toString()?.takeUnless {
      it in IGNORED_PACKAGES || it == service.packageName
    }
  }

  private fun isActivity(pkg: String, className: String): Boolean =
    knownActivities.getOrPut("$pkg/$className") {
      if (knownActivities.size >= MAX_KNOWN_ACTIVITIES) {
        knownActivities.clear()
      }
      try {
        @Suppress("DEPRECATION")
        service.packageManager.getActivityInfo(
          ComponentName(pkg, className),
          PackageManager.MATCH_DISABLED_COMPONENTS,
        )
        true
      } catch (_: PackageManager.NameNotFoundException) {
        false
      }
    }

  private fun label(pkg: String): CharSequence =
    try {
      val pm = service.packageManager
      pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0))
    } catch (_: PackageManager.NameNotFoundException) {
      pkg
    }

  private fun speak(text: CharSequence) {
    // The app may be playing audio, and speech is dropped while audio plays unless it is forced.
    val options =
      SpeakOptions.create()
        .setQueueMode(QUEUE_MODE_QUEUE)
        .setFlags(FLAG_NO_HISTORY or FLAG_FORCE_FEEDBACK_ALL)
    feedback.returnFeedback(Performance.EVENT_ID_UNTRACKED, Feedback.speech(text, options))
  }

  companion object {
    private const val TAG = "KeyboardInput"
    private const val MAX_KNOWN_ACTIVITIES = 500
    private val IGNORED_PACKAGES = setOf("com.android.systemui", "android")
    // One thread for reading manifests, which ends when idle.
    private val executor =
      ThreadPoolExecutor(1, 1, 10, TimeUnit.SECONDS, LinkedBlockingQueue()).apply {
        allowCoreThreadTimeOut(true)
      }

    /** The controller of the running service, for KeyComboManager. Main thread only. */
    private var instance: KeyboardInputController? = null

    /** Whether an app takes every key now. */
    @JvmStatic fun appTakesAllKeys(): Boolean = instance?.takesAllKeys() == true

    /** See [holdAllKeysApps]. */
    @JvmStatic fun holdApps() = instance?.holdAllKeysApps()

    /** See [releaseHeldApps]. */
    @JvmStatic fun releaseApps(): Boolean = instance?.releaseHeldApps() == true
  }
}
