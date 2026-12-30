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

package io.github.aaron_gh.sandfly.screenreader.gesture

import android.content.Context
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.annotation.VisibleForTesting
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import java.util.function.Consumer
import org.json.JSONException
import org.json.JSONObject

/**
 * Quick Tasks, as in the BlackBerry 10 Screen Reader: for [TIMEOUT_MS] after the Quick Tasks
 * command, the gestures of Gestures > Quick Tasks run their commands there instead of their own. By
 * default, one finger up and down changes the speech volume, right and left the speech rate; two
 * fingers up repeat the last thing spoken, down spell it; a two-finger tap hides or shows the
 * screen. Each of them gives another [TIMEOUT_MS]. Any other gesture ends Quick Tasks and runs its
 * own command; running out of time ends them with the Quick Tasks ended sound and a vibration.
 * Two-finger swipes among them are taken while Quick Tasks are on, also where Handle two-finger
 * swipes in SandFly is off.
 */
object QuickTasks {

  const val TIMEOUT_MS = 3000L

  /**
   * The commands of the Quick Tasks gestures, a JSON object by gesture preference key without a
   * gesture layout or set. Unset, Quick Tasks have [DEFAULTS].
   */
  const val KEY = "pref_quick_tasks"

  /** Starts the key of a gesture's row on the Quick Tasks screen. */
  private const val ROW_PREFIX = "quick_tasks_row:"

  private val DEFAULTS =
    listOf(
      R.string.pref_shortcut_up_key to R.string.shortcut_value_increase_volume,
      R.string.pref_shortcut_down_key to R.string.shortcut_value_decrease_volume,
      R.string.pref_shortcut_right_key to R.string.shortcut_value_speech_rate_increase,
      R.string.pref_shortcut_left_key to R.string.shortcut_value_speech_rate_decrease,
      R.string.pref_shortcut_2finger_swipe_up_key to R.string.shortcut_value_repeat_last_spoken_phrase,
      R.string.pref_shortcut_2finger_swipe_down_key to R.string.shortcut_value_spell_last_spoken_phrase,
      R.string.pref_shortcut_2finger_1tap_key to R.string.shortcut_value_show_hide_screen,
    )

  private val handler by lazy { Handler(Looper.getMainLooper()) }

  @Volatile private var tasks: Map<String, String> = emptyMap()
  @Volatile private var until = 0L
  // Whether the Quick Tasks started last have a two-finger swipe or two-finger angle gesture.
  @Volatile private var hasTwoFingerSwipe = false
  // Told on the main thread when Quick Tasks start or stop taking two-finger swipes.
  private var twoFingerSwipesListener: Consumer<Boolean>? = null
  private var takingTwoFingerSwipes = false
  private var onTimeout: Runnable? = null
  private val timeout = Runnable {
    if (until != 0L) {
      until = 0L
      setTakingTwoFingerSwipes(false)
      val callback = onTimeout
      onTimeout = null
      callback?.run()
    }
  }

  /** The commands of the Quick Tasks gestures until they are changed, by gesture preference key. */
  @JvmStatic
  fun defaults(context: Context): Map<String, String> =
    DEFAULTS.associate { (key, value) -> context.getString(key) to context.getString(value) }

  /** The commands of the Quick Tasks gestures, by gesture preference key. */
  @JvmStatic
  fun read(context: Context, prefs: SharedPreferences): Map<String, String> {
    val json = prefs.getString(KEY, null) ?: return defaults(context)
    return try {
      val tasks = JSONObject(json)
      tasks.keys().asSequence().associateWith { tasks.optString(it) }.filterValues { it.isNotEmpty() }
    } catch (e: JSONException) {
      defaults(context)
    }
  }

  private fun write(prefs: SharedPreferences, tasks: Map<String, String>) {
    prefs.edit().putString(KEY, JSONObject(tasks.toSortedMap()).toString()).apply()
  }

  /** Gives Quick Tasks their default gestures again. */
  @JvmStatic
  fun reset(prefs: SharedPreferences) {
    prefs.edit().remove(KEY).apply()
  }

  /** Returns the key of the row of the gesture of preference key [gestureKey] on the Quick Tasks screen. */
  @JvmStatic fun rowKey(gestureKey: String): String = ROW_PREFIX + gestureKey

  /** Returns the gesture key of the row [key] of Gestures > Quick Tasks, or null for another key. */
  @JvmStatic
  fun rowGestureKey(key: String?): String? =
    key?.takeIf { it.startsWith(ROW_PREFIX) }?.removePrefix(ROW_PREFIX)

  /** Returns whether [key] is the key of a gesture's row on the Quick Tasks screen. */
  @JvmStatic fun isRowKey(key: String?): Boolean = key != null && key.startsWith(ROW_PREFIX)

  private fun gestureKeyOf(key: String?): String? =
    if (isRowKey(key)) key!!.removePrefix(ROW_PREFIX).ifEmpty { null } else null

  /**
   * Returns the command of the gesture of row [key] in Quick Tasks, [GestureProfiles.DEFAULT_VALUE]
   * when it isn't one of them, or null when [key] isn't a row's key.
   */
  @JvmStatic
  fun rowValue(context: Context, prefs: SharedPreferences, key: String?): String? {
    val gestureKey = gestureKeyOf(key) ?: return null
    return read(context, prefs)[gestureKey] ?: GestureProfiles.DEFAULT_VALUE
  }

  /**
   * Makes the gesture of row [key] run [value] in Quick Tasks, or takes it out of them for
   * [GestureProfiles.DEFAULT_VALUE]. Returns false when [key] isn't a row's key.
   */
  @JvmStatic
  fun setRowValue(context: Context, prefs: SharedPreferences, key: String?, value: String): Boolean {
    val gestureKey = gestureKeyOf(key) ?: return false
    val all = read(context, prefs)
    write(prefs, if (value == GestureProfiles.DEFAULT_VALUE) all - gestureKey else all + (gestureKey to value))
    return true
  }

  /** Starts Quick Tasks; [onTimeout] runs on the main thread if they end by running out of time. */
  @JvmStatic
  fun start(context: Context, onTimeout: Runnable) {
    // Read each time, as the Quick Tasks screen can change them.
    tasks = read(context, SharedPreferencesUtils.getSharedPreferences(context))
    val twoFingerKeys = GestureShortcutMapping.twoFingerSwipeKeys(context)
    hasTwoFingerSwipe = tasks.keys.any { it in twoFingerKeys }
    this.onTimeout = onTimeout
    extend(SystemClock.uptimeMillis())
    setTakingTwoFingerSwipes(hasTwoFingerSwipe)
  }

  /**
   * Whether Quick Tasks are on and have a two-finger swipe, so that two-finger swipes are taken
   * from the app while they are on.
   */
  @JvmStatic
  fun takesTwoFingerSwipes(): Boolean = hasTwoFingerSwipe && isActive(SystemClock.uptimeMillis())

  /**
   * Sets [listener], or none for null, told on the main thread when Quick Tasks start or stop
   * taking two-finger swipes, such as to switch Android's two-finger passthrough.
   */
  @JvmStatic
  fun setTwoFingerSwipesListener(listener: Consumer<Boolean>?) {
    twoFingerSwipesListener = listener
    takingTwoFingerSwipes = false
  }

  private fun setTakingTwoFingerSwipes(taking: Boolean) {
    if (taking != takingTwoFingerSwipes) {
      takingTwoFingerSwipes = taking
      twoFingerSwipesListener?.accept(taking)
    }
  }

  /** Whether Quick Tasks are on. */
  @VisibleForTesting internal fun isActive(): Boolean = isActive(SystemClock.uptimeMillis())

  private fun isActive(now: Long): Boolean = until != 0L && now < until

  /**
   * Whether Quick Tasks are on and the gesture with preference key [key] is one of them, so that it
   * is recognized even when it runs no command of its own.
   */
  @JvmStatic
  fun takesGesture(key: String?): Boolean =
    key != null && isActive(SystemClock.uptimeMillis()) && key in tasks

  /**
   * Returns the command that the gesture with preference key [key] runs in Quick Tasks, which gives
   * them more time, or null when Quick Tasks are off or it isn't one of theirs, which ends them.
   */
  @JvmStatic fun action(key: String?): String? = action(key, SystemClock.uptimeMillis())

  @VisibleForTesting
  internal fun action(key: String?, now: Long): String? {
    if (!isActive(now)) return null
    val task = key?.let { tasks[it] }
    if (task == null) {
      stop()
      return null
    }
    extend(now)
    return task
  }

  /** Ends Quick Tasks without the vibration, as when the service stops. */
  @JvmStatic
  fun stop() {
    until = 0L
    onTimeout = null
    handler.removeCallbacks(timeout)
    setTakingTwoFingerSwipes(false)
  }

  private fun extend(now: Long) {
    until = now + TIMEOUT_MS
    handler.removeCallbacks(timeout)
    handler.postDelayed(timeout, TIMEOUT_MS)
  }
}
