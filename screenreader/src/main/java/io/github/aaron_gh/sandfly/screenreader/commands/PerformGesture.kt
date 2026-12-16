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

package io.github.aaron_gh.sandfly.screenreader.commands

import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.gesture.AccelerometerGestures
import io.github.aaron_gh.sandfly.screenreader.preference.PreferencesActivityUtils
import io.github.aaron_gh.sandfly.screenreader.preference.base.GestureListPreference
import io.github.aaron_gh.sandfly.screenreader.preference.search.SettingsSearch
import io.github.aaron_gh.sandfly.screenreader.trainer.GestureCapture

/**
 * Perform gesture, at the top of the lists of gestures to choose from: a dialog shown while
 * [GestureCapture] takes the next gesture, which is chosen instead of running its command.
 */
object PerformGesture {

  /** Whether Perform gesture can be offered: the screen reader recognizes the gestures. */
  @JvmStatic fun isAvailable(): Boolean = SandFlyService.isServiceActive()

  /**
   * Shows the dialog over [fragment] and takes gestures until one of [keys] is performed, then passes
   * its key to [onPerformed]. [keyOf] returns the key of a gesture: by default its key without
   * gesture layout or set. [accelerometerKeyOf] returns the key of a back tap or the shake from its
   * preference key on the Gestures screen: by default that preference key. Other gestures are
   * announced as not available. The capture ends with that gesture, Cancel, Back, the dialog losing
   * window focus, [fragment] pausing (also when the screen turns off) or [GestureCapture.TIMEOUT_MS]
   * without a gesture, which is announced.
   */
  @JvmStatic
  fun start(
    fragment: Fragment,
    keys: Collection<String>,
    keyOf: ((gestureId: Int, fingerprint: Boolean) -> String?)? = null,
    accelerometerKeyOf: ((String) -> String?)? = null,
    onPerformed: (String) -> Unit,
  ) {
    val context = fragment.requireContext()
    val appContext = context.applicationContext
    val handler = Handler(Looper.getMainLooper())
    val dialog =
      AlertDialog.Builder(context)
        .setTitle(R.string.command_perform_gesture)
        .setMessage(R.string.command_perform_gesture_message)
        .setNegativeButton(android.R.string.cancel, null)
        .create()
    val capture =
      GestureCapture(
        keys,
        keyOf ?: { gestureId, fingerprint ->
          GestureCapture.baseKey(appContext, gestureId, fingerprint)
        },
        object : GestureCapture.Callback {
          override fun onCaptured(key: String) {
            dialog.dismiss()
            // Out of the gesture's handling; the screen may have closed meanwhile.
            handler.post {
              if (fragment.isAdded && fragment.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                onPerformed(key)
              }
            }
          }

          override fun onNotAvailable(gestureId: Int, fingerprint: Boolean) {
            PreferencesActivityUtils.announceText(
              appContext.getString(
                R.string.command_gesture_not_assignable,
                GestureCapture.gestureName(appContext, gestureId, fingerprint),
              ),
              appContext,
            )
          }

          override fun onAccelerometerGestureNotAvailable(key: String) {
            PreferencesActivityUtils.announceText(
              appContext.getString(
                R.string.command_gesture_not_assignable,
                AccelerometerGestures.title(appContext, key) ?: key,
              ),
              appContext,
            )
          }

          override fun onTimedOut() {
            dialog.dismiss()
            PreferencesActivityUtils.announceText(
              appContext.getString(
                R.string.command_perform_gesture_timeout,
                (GestureCapture.TIMEOUT_MS / 1000).toInt(),
              ),
              appContext,
            )
          }
        },
        handler,
        accelerometerKeyOf = accelerometerKeyOf ?: { it },
      )
    val pause = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_PAUSE) dialog.dismiss()
    }
    dialog.setOnDismissListener {
      capture.stop()
      fragment.lifecycle.removeObserver(pause)
    }
    dialog.setOnShowListener {
      // A window over the dialog, such as a call, gets its gestures as usual.
      dialog.window?.decorView?.viewTreeObserver?.addOnWindowFocusChangeListener { hasFocus ->
        if (!hasFocus) dialog.dismiss()
      }
    }
    fragment.lifecycle.addObserver(pause)
    dialog.show()
    capture.start()
  }

  /**
   * Perform gesture on a screen of gesture rows, [fragment]: the row of the gesture performed opens,
   * as if chosen. [baseKeyOf] returns the key of the gesture of a row without gesture layout, set,
   * profile or Quick Tasks.
   */
  @JvmStatic
  fun chooseRow(fragment: PreferenceFragmentCompat, baseKeyOf: (GestureListPreference) -> String?) {
    start(fragment, rows(fragment, baseKeyOf).keys) { baseKey ->
      rows(fragment, baseKeyOf)[baseKey]?.let { fragment.onDisplayPreferenceDialog(it) }
    }
  }

  /** The gesture rows shown on the screen of [fragment], also in collapsed categories, by key. */
  private fun rows(
    fragment: PreferenceFragmentCompat,
    baseKeyOf: (GestureListPreference) -> String?,
  ): Map<String, GestureListPreference> {
    val screen = fragment.preferenceScreen ?: return emptyMap()
    val rows = mutableListOf<Preference>()
    SettingsSearch.collectRows(screen, { it is GestureListPreference }, rows)
    return rows
      .filterIsInstance<GestureListPreference>()
      .mapNotNull { row -> baseKeyOf(row)?.let { it to row } }
      .toMap()
  }
}
