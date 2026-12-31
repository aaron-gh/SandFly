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

package io.github.aaron_gh.sandfly.screenreader.gesture

import android.content.Context
import android.content.SharedPreferences
import android.os.Looper
import io.github.aaron_gh.sandfly.screenreader.keyboard.KeyCombo
import io.github.aaron_gh.sandfly.screenreader.notifications.NotificationReader
import java.util.function.BooleanSupplier
import org.json.JSONException
import org.json.JSONObject

/**
 * Settings > Gestures > Gestures in apps, and Keyboard shortcuts in apps: gestures and keyboard
 * shortcuts that run another command in one app, while that app's window is the last one shown.
 * Each gesture is named by its preference key on the Gestures screen, without a gesture set, each
 * keyboard shortcut by [keyName], and the command by its value.
 */
object AppGestures {

  const val KEY = "pref_app_gestures"

  /**
   * System UI, whose notification shade, quick settings and lock screen are system windows that
   * don't change the app in front: its gestures apply while one of them is the active window.
   */
  const val SYSTEM_UI = "com.android.systemui"

  private const val SWIPE_HOLD_ON_LIFT = "swipeHoldOnLift"

  private const val HELD_TOUCH_EXPLORES = "heldTouchExplores"

  private const val TWO_FINGER_SWIPES = "twoFingerSwipes"

  /** Starts the key of a gesture's row on an app's screen in Gestures in apps. */
  private const val ROW_PREFIX = "app_gestures_row:"

  /**
   * The gestures and keyboard shortcuts of an app: what each runs there, and the app's name for
   * the settings. [swipeHoldOnLift] is whether its swipe and hold gestures run after the finger
   * lifts, and [heldTouchExplores] whether the rest of the touch explores after its gestures that
   * run before lifting, and [twoFingerSwipes] whether SandFly handles two-finger swipes while the app
   * is shown; null follows Default.
   */
  data class App(
    val name: String,
    val gestures: Map<String, String>,
    val keys: Map<String, String> = emptyMap(),
    val swipeHoldOnLift: Boolean? = null,
    val heldTouchExplores: Boolean? = null,
    val twoFingerSwipes: Boolean? = null,
  )

  @Volatile private var apps: Map<String, App> = emptyMap()

  // Whether any app sets Handle two-finger swipes in SandFly, so that touches look up no app
  // otherwise.
  @Volatile private var anyTwoFingerSwipes = false

  // The keyboard shortcuts of each app, as key combinations.
  @Volatile private var appKeys: Map<String, List<Pair<KeyCombo, String>>> = emptyMap()

  // The package of the window shown last.
  @Volatile private var app: String = ""

  // Takes the app in front from the window list when it changed, before a gesture or key is looked
  // up, for window changes that sent no event.
  @Volatile private var frontAppRefresh: Runnable? = null

  // Tells whether a window of System UI is the active window.
  @Volatile private var systemUiActive: BooleanSupplier? = null

  // The app whose gestures apply, set by [withApp] for lookups on the main thread that take it
  // from there instead of from the window list.
  private var heldApp: String? = null

  /** Sets what takes the app in front from the window list, or null when nothing does. */
  @JvmStatic
  fun setFrontAppRefresh(refresh: Runnable?) {
    frontAppRefresh = refresh
  }

  /** Sets what tells whether a window of System UI is the active window, or null if nothing. */
  @JvmStatic
  fun setSystemUiActive(check: BooleanSupplier?) {
    systemUiActive = check
  }

  /**
   * The package whose commands apply among [configured]: System UI while one of its windows is
   * active and it has commands of its own, else the app in front.
   */
  private fun appInUse(configured: Map<String, *>): String {
    if (SYSTEM_UI in configured && Looper.myLooper() == Looper.getMainLooper()) {
      if (systemUiActive?.asBoolean == true) return SYSTEM_UI
    }
    return app
  }

  private fun refreshFrontApp() {
    val refresh = frontAppRefresh ?: return
    if (Looper.myLooper() == Looper.getMainLooper()) refresh.run()
  }

  @JvmStatic
  fun load(prefs: SharedPreferences) {
    val read = read(prefs)
    apps = read
    anyTwoFingerSwipes = read.values.any { it.twoFingerSwipes != null }
    appKeys =
      read
        .mapValues { (_, app) -> app.keys.mapNotNull { (name, value) -> keyCombo(name)?.let { it to value } } }
        .filterValues { it.isNotEmpty() }
  }

  /** The keyboard shortcuts of the app shown, with the command each runs there. */
  @JvmStatic
  fun keys(): List<Pair<KeyCombo, String>> {
    val appKeys = appKeys
    if (appKeys.isEmpty()) return emptyList()
    if (keysHeld && Looper.myLooper() == Looper.getMainLooper()) {
      val held = heldKeysApp ?: refreshedApp(appKeys).also { heldKeysApp = it }
      return appKeys[held].orEmpty()
    }
    return appKeys[refreshedApp(appKeys)].orEmpty()
  }

  private fun refreshedApp(configured: Map<String, *>): String {
    refreshFrontApp()
    return appInUse(configured)
  }

  // Whether a key event is being handled in [withKeysApp], and the app whose keyboard shortcuts
  // apply to it, once looked up. Main thread only.
  private var keysHeld = false
  private var heldKeysApp: String? = null

  /**
   * Runs [handle], the handling of one key event on the main thread, with the app whose keyboard
   * shortcuts apply taken from the window list at most once, so that its lookups don't each read
   * it.
   */
  @JvmStatic
  fun withKeysApp(handle: BooleanSupplier): Boolean {
    if (keysHeld || Looper.myLooper() != Looper.getMainLooper()) return handle.asBoolean
    keysHeld = true
    try {
      return handle.asBoolean
    } finally {
      keysHeld = false
      heldKeysApp = null
    }
  }

  /** The name a keyboard shortcut is kept under. */
  @JvmStatic
  fun keyName(keyCombo: KeyCombo): String =
    "${keyCombo.keyComboCode}:${keyCombo.isTriggerModifierUsed}"

  /** The key combination kept under [name], or null if it isn't one. */
  @JvmStatic
  fun keyCombo(name: String): KeyCombo? {
    val parts = name.split(':')
    val code = parts.getOrNull(0)?.toLongOrNull() ?: return null
    val trigger = parts.getOrNull(1)?.toBooleanStrictOrNull() ?: return null
    return KeyCombo(code, trigger)
  }

  /** Notes the app whose window is shown. */
  @JvmStatic
  fun onWindowShown(packageName: CharSequence?) {
    app = packageName?.toString().orEmpty()
  }

  /** The package of the app whose window was shown last. */
  @JvmStatic fun appShown(): String = app

  /**
   * Returns the command that the gesture of preference key [gestureKey] runs in the app shown, or
   * null when it runs what it runs everywhere.
   */
  @JvmStatic
  fun action(gestureKey: String?): String? {
    if (gestureKey == null) return null
    val apps = apps
    if (apps.isEmpty()) return null
    val held = if (Looper.myLooper() == Looper.getMainLooper()) heldApp else null
    if (held != null) return apps[held]?.gestures?.get(gestureKey)
    refreshFrontApp()
    return apps[appInUse(apps)]?.gestures?.get(gestureKey)
  }

  /**
   * Whether swipe and hold gestures run after the finger lifts in the app shown, as [action] finds
   * the app, or null when the app doesn't say.
   */
  @JvmStatic fun swipeHoldOnLift(): Boolean? = appInFrontGestures()?.swipeHoldOnLift

  /**
   * Whether the rest of the touch explores after gestures that run before lifting in the app shown,
   * as [action] finds the app, or null when the app doesn't say.
   */
  @JvmStatic fun heldTouchExplores(): Boolean? = appInFrontGestures()?.heldTouchExplores

  /**
   * Whether SandFly handles two-finger swipes in the app shown, as [action] finds the app, or null
   * when the app doesn't say.
   */
  @JvmStatic
  fun twoFingerSwipes(): Boolean? = if (anyTwoFingerSwipes) appInFrontGestures()?.twoFingerSwipes else null

  /** The app shown, as [action] finds it, or null when it has no gestures of its own. */
  private fun appInFrontGestures(): App? {
    val apps = apps
    if (apps.isEmpty()) return null
    val held = if (Looper.myLooper() == Looper.getMainLooper()) heldApp else null
    if (held != null) return apps[held]
    refreshFrontApp()
    return apps[appInUse(apps)]
  }

  /**
   * The package whose gestures apply now, taken from the window list, for [withApp]. Call on the
   * main thread.
   */
  @JvmStatic
  fun appForGestures(): String {
    val apps = apps
    if (apps.isEmpty()) return app
    refreshFrontApp()
    return appInUse(apps)
  }

  /**
   * Runs [lookUp] on the main thread with [app] as the app whose gestures apply, so that its
   * lookups don't read the window list again.
   */
  @JvmStatic
  fun withApp(app: String, lookUp: BooleanSupplier): Boolean {
    val previous = heldApp
    heldApp = app
    try {
      return lookUp.asBoolean
    } finally {
      heldApp = previous
    }
  }

  /**
   * The gestures of [gestureKeys] that run [command] while [app] is in front, in their order: those
   * [app] gives [command], and those it leaves out whose command elsewhere, which [elsewhere] gives
   * by gesture key, is [command].
   */
  @JvmStatic
  fun gesturesRunning(
    app: App?,
    gestureKeys: List<String>,
    command: String,
    elsewhere: (String) -> String,
  ): List<String> = gestureKeys.filter { (app?.gestures?.get(it) ?: elsewhere(it)) == command }

  /**
   * The names, as [keyName] gives them, of the keyboard shortcuts that run [command] while [app] is
   * in front: those [app] gives [command], then [elsewhere], the shortcut of [command] everywhere,
   * unless [app] gives those keys a command of its own.
   */
  @JvmStatic
  fun keysRunning(app: App?, command: String, elsewhere: String?): List<String> {
    val keys = app?.keys.orEmpty()
    val own = keys.filterValues { it == command }.keys.toList()
    return if (elsewhere == null || elsewhere in keys) own else own + elsewhere
  }

  /** Whether any app gives the gesture of preference key [gestureKey] a command of its own. */
  @JvmStatic
  fun usesGesture(gestureKey: String): Boolean = apps.values.any { gestureKey in it.gestures }

  /** Returns the key of the row for the gesture of preference key [gestureKey] of [packageName]. */
  @JvmStatic
  fun rowKey(packageName: String, gestureKey: String): String = "$ROW_PREFIX$packageName:$gestureKey"

  /** Returns whether [key] is the key of a gesture's row on an app's screen. */
  @JvmStatic fun isRowKey(key: String?): Boolean = key != null && key.startsWith(ROW_PREFIX)

  /**
   * Returns the preference key of the gesture of row [key] of an app's screen, or null when [key]
   * isn't a row's key.
   */
  @JvmStatic fun rowGestureKey(key: String?): String? = parseRowKey(key)?.second

  /**
   * Returns the command that the gesture of row [key] runs in its app,
   * [GestureProfiles.DEFAULT_VALUE] when the app leaves it out, or null when [key] isn't a row's key.
   */
  @JvmStatic
  fun rowValue(prefs: SharedPreferences, key: String?): String? {
    val (packageName, gestureKey) = parseRowKey(key) ?: return null
    return read(prefs)[packageName]?.gestures?.get(gestureKey) ?: GestureProfiles.DEFAULT_VALUE
  }

  /**
   * Makes the gesture of row [key] run [value] in its app, adding the app to Gestures in apps, or
   * what it runs elsewhere for [GestureProfiles.DEFAULT_VALUE]. Returns false when [key] isn't a
   * row's key.
   */
  @JvmStatic
  fun setRowValue(context: Context, prefs: SharedPreferences, key: String?, value: String): Boolean {
    val (packageName, gestureKey) = parseRowKey(key) ?: return false
    val all = read(prefs)
    val app = all[packageName]
    if (value == GestureProfiles.DEFAULT_VALUE) {
      if (app != null && gestureKey in app.gestures) {
        write(prefs, all + (packageName to app.copy(gestures = app.gestures - gestureKey)))
      }
      return true
    }
    val changed =
      app?.copy(gestures = app.gestures + (gestureKey to value))
        ?: App(NotificationReader.appName(context, packageName), mapOf(gestureKey to value))
    write(prefs, all + (packageName to changed))
    return true
  }

  private fun parseRowKey(key: String?): Pair<String, String>? {
    if (!isRowKey(key)) return null
    val rest = key!!.removePrefix(ROW_PREFIX)
    val colon = rest.indexOf(':')
    if (colon <= 0 || colon == rest.length - 1) return null
    return rest.substring(0, colon) to rest.substring(colon + 1)
  }

  fun read(prefs: SharedPreferences): Map<String, App> = fromJson(prefs.getString(KEY, null))

  fun write(prefs: SharedPreferences, apps: Map<String, App>) {
    prefs.edit().putString(KEY, toJson(apps)).apply()
  }

  fun fromJson(json: String?): Map<String, App> {
    if (json.isNullOrEmpty()) return emptyMap()
    return try {
      val root = JSONObject(json)
      root.keys().asSequence().associateWith { packageName ->
        val app = root.getJSONObject(packageName)
        val gestures = app.optJSONObject("gestures") ?: JSONObject()
        val keys = app.optJSONObject("keys") ?: JSONObject()
        App(
          app.optString("name", packageName),
          gestures.keys().asSequence().associateWith { gestures.getString(it) },
          keys.keys().asSequence().associateWith { keys.getString(it) },
          if (app.has(SWIPE_HOLD_ON_LIFT)) app.optBoolean(SWIPE_HOLD_ON_LIFT) else null,
          if (app.has(HELD_TOUCH_EXPLORES)) app.optBoolean(HELD_TOUCH_EXPLORES) else null,
          if (app.has(TWO_FINGER_SWIPES)) app.optBoolean(TWO_FINGER_SWIPES) else null,
        )
      }
    } catch (e: JSONException) {
      emptyMap()
    }
  }

  fun toJson(apps: Map<String, App>): String {
    val root = JSONObject()
    for ((packageName, app) in apps) {
      val gestures = JSONObject()
      app.gestures.forEach { (key, value) -> gestures.put(key, value) }
      val keys = JSONObject()
      app.keys.forEach { (key, value) -> keys.put(key, value) }
      val json = JSONObject().put("name", app.name).put("gestures", gestures).put("keys", keys)
      app.swipeHoldOnLift?.let { json.put(SWIPE_HOLD_ON_LIFT, it) }
      app.heldTouchExplores?.let { json.put(HELD_TOUCH_EXPLORES, it) }
      app.twoFingerSwipes?.let { json.put(TWO_FINGER_SWIPES, it) }
      root.put(packageName, json)
    }
    return root.toString()
  }
}
