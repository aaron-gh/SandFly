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

package io.github.aaron_gh.sandfly.screenreader.trainer

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureShortcutMapping
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold
import java.util.concurrent.ConcurrentHashMap

/**
 * Perform gesture: takes the gestures that SandFly recognizes, through [GestureTrainerHooks],
 * instead of running their commands, until one of [keys] is performed. [keyOf] returns the key of a
 * gesture, such as [baseKey], or null for none. [accelerometerKeyOf] returns the key of a back tap
 * or the shake from its preference key on the Gestures screen, by default that preference key; the
 * accelerometer is read while one of them is in [keys].
 *
 * - A gesture of [keys] ends the capture and goes to [Callback.onCaptured].
 * - A double-tap or a double-tap and hold that isn't one of them runs its command as usual, so that
 *   Cancel in the dialog on the screen can be activated.
 * - Any other gesture runs nothing and goes to [Callback.onNotAvailable]; the capture continues.
 *
 * The capture ends after [timeoutMs] without a gesture ([Callback.onTimedOut]), or on [stop]. Every
 * gesture of [keys] is recognized as if it had a command, except the variants of a gesture that
 * would take its place: a four-finger tap at the top or bottom and a two-finger double-tap at the top
 * and bottom are recognized only while they have a command. Call [start] and [stop] on the thread of
 * [handler].
 */
class GestureCapture(
  keys: Collection<String>,
  private val keyOf: (gestureId: Int, fingerprint: Boolean) -> String?,
  private val callback: Callback,
  private val handler: Handler = Handler(Looper.getMainLooper()),
  private val timeoutMs: Long = TIMEOUT_MS,
  private val accelerometerKeyOf: (String) -> String? = { it },
) {
  interface Callback {
    /** The gesture of [key] was performed. The capture has ended. */
    fun onCaptured(key: String)

    /** A gesture without one of the keys was performed. The capture continues. */
    fun onNotAvailable(gestureId: Int, fingerprint: Boolean)

    /**
     * A back tap or shake, of preference key [key] on the Gestures screen, without one of the keys
     * was performed. The capture continues.
     */
    fun onAccelerometerGestureNotAvailable(key: String)

    /** No gesture came within the time. The capture has ended. */
    fun onTimedOut()
  }

  private val keys: Set<String> = keys.toSet()

  /** Whether the gestures are taken. */
  var isActive: Boolean = false
    private set

  // Whether each gesture is recognized as if it had a command, asked also off the main thread.
  private val recognized = ConcurrentHashMap<Int, Boolean>()

  private val timeout = Runnable {
    if (isActive) {
      stop()
      callback.onTimedOut()
    }
  }

  private val hooks =
    object : GestureTrainerHooks.Listener {
      override val practisedGestureId: Int = NO_GESTURE

      override fun onTouch(event: MotionEvent) {}

      override fun recognizes(gestureId: Int): Boolean =
        isActive &&
          gestureId !in VARIANTS &&
          recognized.getOrPut(gestureId) { keyOf(gestureId, false) in this@GestureCapture.keys }

      override fun onGesture(gestureId: Int): Boolean = take(gestureId, fingerprint = false)

      override fun onFingerprintGesture(gestureId: Int): Boolean =
        take(gestureId, fingerprint = true)

      override fun recognizesAccelerometerGesture(key: String): Boolean =
        isActive && accelerometerKeyOf(key) in this@GestureCapture.keys

      override fun onAccelerometerGesture(key: String): Boolean {
        if (!isActive) {
          return false
        }
        val captured = accelerometerKeyOf(key)
        if (captured != null && captured in this@GestureCapture.keys) {
          stop()
          callback.onCaptured(captured)
        } else {
          restartTimeout()
          callback.onAccelerometerGestureNotAvailable(key)
        }
        return true
      }
    }

  /** Starts taking gestures, in place of the gesture trainer if it was waiting for gestures. */
  fun start() {
    isActive = true
    GestureTrainerHooks.listener = hooks
    restartTimeout()
  }

  /** Stops taking gestures. Does nothing once the capture has ended. */
  fun stop() {
    isActive = false
    handler.removeCallbacks(timeout)
    if (GestureTrainerHooks.listener === hooks) {
      GestureTrainerHooks.listener = null
    }
  }

  /** Returns whether the gesture is taken: [onGesture] of the hooks. */
  private fun take(gestureId: Int, fingerprint: Boolean): Boolean {
    if (!isActive) {
      return false
    }
    val key = keyOf(gestureId, fingerprint)
    if (key != null && key in keys) {
      stop()
      callback.onCaptured(key)
      return true
    }
    if (!fingerprint && gestureId in ACTIVATIONS) {
      return false
    }
    restartTimeout()
    callback.onNotAvailable(gestureId, fingerprint)
    return true
  }

  private fun restartTimeout() {
    handler.removeCallbacks(timeout)
    handler.postDelayed(timeout, timeoutMs)
  }

  companion object {
    /** How long the capture waits for a gesture, from its start and from each gesture not taken. */
    const val TIMEOUT_MS = 10_000L

    // No gesture is practised.
    private const val NO_GESTURE = Int.MIN_VALUE

    private val ACTIVATIONS =
      setOf(AccessibilityService.GESTURE_DOUBLE_TAP, AccessibilityService.GESTURE_DOUBLE_TAP_AND_HOLD)

    private val VARIANTS =
      setOf(
        GestureManifold.GESTURE_4_FINGER_SINGLE_TAP_TOP,
        GestureManifold.GESTURE_4_FINGER_SINGLE_TAP_BOTTOM,
        GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_TOP_AND_BOTTOM,
      )

    /**
     * Returns the key of the gesture setting of [gestureId], without gesture layout or set, or null
     * when no setting assigns it.
     */
    @JvmStatic
    fun baseKey(context: Context, gestureId: Int, fingerprint: Boolean): String? =
      GestureShortcutMapping.getGestureBaseKey(context, gestureId, fingerprint)

    /** Returns the name of [gestureId], as the Gestures screen shows it, or its number. */
    @JvmStatic
    fun gestureName(context: Context, gestureId: Int, fingerprint: Boolean): String =
      (if (fingerprint) GestureShortcutMapping.getFingerprintGestureString(context, gestureId)
      else GestureShortcutMapping.getGestureString(context, gestureId))
        ?: gestureId.toString()
  }
}
