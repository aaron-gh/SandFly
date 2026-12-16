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
import android.accessibilityservice.FingerprintGestureController
import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.ContextThemeWrapper
import android.view.MotionEvent
import androidx.preference.PreferenceManager
import androidx.preference.PreferenceScreen
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.commands.CommandBindings
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold
import java.time.Duration
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Checks Perform gesture: which list entry a recognized gesture is, and when the capture ends. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class GestureCaptureTest {
  private lateinit var context: Context

  private val events = ArrayList<String>()

  private val callback =
    object : GestureCapture.Callback {
      override fun onCaptured(key: String) {
        events += "captured $key"
      }

      override fun onNotAvailable(gestureId: Int, fingerprint: Boolean) {
        events += "not available $gestureId"
      }

      override fun onAccelerometerGestureNotAvailable(key: String) {
        events += "not available $key"
      }

      override fun onTimedOut() {
        events += "timed out"
      }
    }

  @Before
  fun setUp() {
    val app = RuntimeEnvironment.getApplication()
    FormFactorUtils.initialize(app)
    context = ContextThemeWrapper(app, R.style.SandFlySettings)
    SharedPreferencesUtils.getSharedPreferences(context).edit().clear().commit()
  }

  @After
  fun tearDown() {
    GestureTrainerHooks.listener = null
    SharedPreferencesUtils.getSharedPreferences(context).edit().clear().commit()
  }

  @SuppressLint("RestrictedApi")
  private fun gesturesScreen(): PreferenceScreen =
    PreferenceManager(context).inflateFromResource(context, R.xml.gesture_preferences, null)

  private fun s(id: Int): String = context.getString(id)

  private fun capture(keys: Collection<String>): GestureCapture =
    GestureCapture(
      keys,
      { gestureId, fingerprint -> GestureCapture.baseKey(context, gestureId, fingerprint) },
      callback,
      Handler(Looper.getMainLooper()),
    )

  @Test
  fun backTapOfTheList_isCapturedAndTheAccelerometerIsReadForIt() {
    val double = s(R.string.pref_shortcut_back_tap_double_key)
    val triple = s(R.string.pref_shortcut_back_tap_triple_key)
    val shake = s(R.string.pref_shortcut_shake_key)
    val changes = ArrayList<Boolean>()
    GestureTrainerHooks.listenerChanged = Runnable {
      changes += GestureTrainerHooks.recognizesAccelerometerGesture(triple)
    }
    try {
      val capture = capture(listOf(triple))
      capture.start()
      assertTrue(GestureTrainerHooks.recognizesAccelerometerGesture(triple))
      assertFalse(GestureTrainerHooks.recognizesAccelerometerGesture(shake))

      assertTrue(GestureTrainerHooks.onAccelerometerGesture(double))
      assertTrue(capture.isActive)
      assertTrue(GestureTrainerHooks.onAccelerometerGesture(triple))
      assertFalse(capture.isActive)
      assertEquals(listOf("not available $double", "captured $triple"), events)
      assertFalse(GestureTrainerHooks.onAccelerometerGesture(triple))
      assertEquals(listOf(true, false), changes)
    } finally {
      GestureTrainerHooks.listenerChanged = null
    }
  }

  @Test
  fun backTapKeys_areMappedByTheAccelerometerKeyFunction() {
    val shake = s(R.string.pref_shortcut_shake_key)
    val capture =
      GestureCapture(
        listOf("shake"),
        { _, _ -> null },
        callback,
        Handler(Looper.getMainLooper()),
        accelerometerKeyOf = { if (it == shake) "shake" else null },
      )
    capture.start()
    assertTrue(GestureTrainerHooks.recognizesAccelerometerGesture(shake))
    assertTrue(GestureTrainerHooks.onAccelerometerGesture(shake))
    assertEquals(listOf("captured shake"), events)
  }

  private fun idleFor(ms: Long) {
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
  }

  @Test
  fun recognizedGesture_isTheEntryOfItsGestureInTheList() {
    val slots = CommandBindings.gesturesOf(CommandBindings.gestureCategories(context, gesturesScreen()))
    fun entry(gestureId: Int, fingerprint: Boolean = false) =
      GestureCapture.baseKey(context, gestureId, fingerprint)?.let { key ->
        slots.firstOrNull { it.baseKey == key }
      }

    assertEquals(s(R.string.pref_shortcut_right_key), entry(AccessibilityService.GESTURE_SWIPE_RIGHT)?.baseKey)
    assertEquals(
      s(R.string.pref_shortcut_up_and_left_key),
      entry(AccessibilityService.GESTURE_SWIPE_UP_AND_LEFT)?.baseKey,
    )
    assertEquals(
      s(R.string.pref_shortcut_3finger_1tap_key),
      entry(AccessibilityService.GESTURE_3_FINGER_SINGLE_TAP)?.baseKey,
    )
    // A double-tap activates; it has no entry.
    assertNull(entry(AccessibilityService.GESTURE_DOUBLE_TAP))
    assertNull(GestureCapture.baseKey(context, GESTURE_NONE, false))
  }

  @Test
  fun everyTouchGestureOfTheList_isReachedByARecognizedGesture() {
    val slots = CommandBindings.gesturesOf(CommandBindings.gestureCategories(context, gesturesScreen()))
    // Back taps and shake come from the accelerometer, not from the gesture recognizer.
    val accelerometer =
      setOf(
        s(R.string.pref_shortcut_back_tap_double_key),
        s(R.string.pref_shortcut_back_tap_triple_key),
        s(R.string.pref_shortcut_back_tap_quadruple_key),
        s(R.string.pref_shortcut_shake_key),
      )
    val reached =
      (-3000..2000).mapNotNull { GestureCapture.baseKey(context, it, false) }.toSet() +
        FINGERPRINT_GESTURES.mapNotNull { GestureCapture.baseKey(context, it, true) }
    val missed = slots.map { it.baseKey }.filter { it !in accelerometer && it !in reached }
    assertTrue(slots.size > 50)
    assertEquals(emptyList<String>(), missed)
  }

  @Test
  fun gestureOfTheList_endsTheCaptureAndIsTaken() {
    val right = s(R.string.pref_shortcut_right_key)
    val capture = capture(listOf(right))
    capture.start()
    assertTrue(GestureTrainerHooks.isWaitingForAttempts())

    assertTrue(GestureTrainerHooks.onGesture(AccessibilityService.GESTURE_SWIPE_RIGHT))

    assertEquals(listOf("captured $right"), events)
    assertFalse(capture.isActive)
    assertNull(GestureTrainerHooks.listener)
    // Gestures run their commands again, and the time runs out without effect.
    assertFalse(GestureTrainerHooks.onGesture(AccessibilityService.GESTURE_SWIPE_RIGHT))
    idleFor(GestureCapture.TIMEOUT_MS * 2)
    assertEquals(1, events.size)
  }

  @Test
  fun gestureOutsideTheList_isAnnouncedAndTheCaptureContinues() {
    val capture = capture(listOf(s(R.string.pref_shortcut_right_key)))
    capture.start()

    assertTrue(GestureTrainerHooks.onGesture(AccessibilityService.GESTURE_SWIPE_LEFT))
    assertTrue(GestureTrainerHooks.onGesture(GESTURE_NONE))

    assertEquals(
      listOf("not available ${AccessibilityService.GESTURE_SWIPE_LEFT}", "not available $GESTURE_NONE"),
      events,
    )
    assertTrue(capture.isActive)
    assertTrue(GestureTrainerHooks.isWaitingForAttempts())
  }

  @Test
  fun doubleTapOutsideTheList_activatesAsUsual() {
    val capture = capture(listOf(s(R.string.pref_shortcut_right_key)))
    capture.start()

    assertFalse(GestureTrainerHooks.onGesture(AccessibilityService.GESTURE_DOUBLE_TAP))
    assertFalse(GestureTrainerHooks.onGesture(AccessibilityService.GESTURE_DOUBLE_TAP_AND_HOLD))

    assertEquals(emptyList<String>(), events)
    assertTrue(capture.isActive)
  }

  @Test
  fun fingerprintGesture_isTakenByItsOwnKey() {
    val down = s(R.string.pref_shortcut_fingerprint_down_key)
    val capture = capture(listOf(down))
    capture.start()

    assertTrue(
      GestureTrainerHooks.onFingerprintGesture(FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_DOWN)
    )

    assertEquals(listOf("captured $down"), events)
    assertFalse(capture.isActive)
  }

  @Test
  fun noGesture_endsTheCaptureAfterTheTimeout() {
    val capture = capture(listOf(s(R.string.pref_shortcut_right_key)))
    capture.start()

    idleFor(GestureCapture.TIMEOUT_MS - 1)
    assertTrue(capture.isActive)
    idleFor(1)

    assertEquals(listOf("timed out"), events)
    assertFalse(capture.isActive)
    assertNull(GestureTrainerHooks.listener)
    assertFalse(GestureTrainerHooks.onGesture(AccessibilityService.GESTURE_SWIPE_RIGHT))
  }

  @Test
  fun gestureOutsideTheList_startsTheTimeoutAgain() {
    val capture = capture(listOf(s(R.string.pref_shortcut_right_key)))
    capture.start()

    idleFor(GestureCapture.TIMEOUT_MS - 1000)
    GestureTrainerHooks.onGesture(AccessibilityService.GESTURE_SWIPE_LEFT)
    idleFor(GestureCapture.TIMEOUT_MS - 1)
    assertTrue(capture.isActive)
    idleFor(1)

    assertEquals("timed out", events.last())
    assertFalse(capture.isActive)
  }

  @Test
  fun stop_endsTheCaptureWithoutTimeout() {
    val capture = capture(listOf(s(R.string.pref_shortcut_right_key)))
    capture.start()

    capture.stop()
    capture.stop()

    assertFalse(capture.isActive)
    assertNull(GestureTrainerHooks.listener)
    idleFor(GestureCapture.TIMEOUT_MS * 2)
    assertEquals(emptyList<String>(), events)
  }

  @Test
  fun stop_leavesAListenerThatTookOver() {
    val capture = capture(listOf(s(R.string.pref_shortcut_right_key)))
    capture.start()
    val trainer =
      object : GestureTrainerHooks.Listener {
        override val practisedGestureId = AccessibilityService.GESTURE_SWIPE_UP

        override fun onTouch(event: MotionEvent) {}

        override fun onGesture(gestureId: Int): Boolean = true
      }
    GestureTrainerHooks.listener = trainer

    capture.stop()
    idleFor(GestureCapture.TIMEOUT_MS * 2)

    assertSame(trainer, GestureTrainerHooks.listener)
    assertEquals(emptyList<String>(), events)
  }

  @Test
  fun gesturesOfTheList_areRecognizedWithoutACommand() {
    val capture =
      capture(
        listOf(
          s(R.string.pref_shortcut_right_key),
          s(R.string.pref_shortcut_4finger_1tap_top_key),
        )
      )
    assertFalse(GestureTrainerHooks.recognizes(AccessibilityService.GESTURE_SWIPE_RIGHT))
    capture.start()

    assertTrue(GestureTrainerHooks.recognizes(AccessibilityService.GESTURE_SWIPE_RIGHT))
    assertFalse(GestureTrainerHooks.recognizes(AccessibilityService.GESTURE_SWIPE_LEFT))
    // A four-finger tap at the top would take the place of every four-finger tap there.
    assertFalse(GestureTrainerHooks.recognizes(GestureManifold.GESTURE_4_FINGER_SINGLE_TAP_TOP))
    assertFalse(GestureTrainerHooks.isPractised(AccessibilityService.GESTURE_SWIPE_RIGHT))

    capture.stop()
    assertFalse(GestureTrainerHooks.recognizes(AccessibilityService.GESTURE_SWIPE_RIGHT))
  }

  @Test
  fun trainer_recognizesItsPractisedGestureByDefault() {
    GestureTrainerHooks.listener =
      object : GestureTrainerHooks.Listener {
        override val practisedGestureId = AccessibilityService.GESTURE_SWIPE_UP

        override fun onTouch(event: MotionEvent) {}

        override fun onGesture(gestureId: Int): Boolean = true
      }

    assertTrue(GestureTrainerHooks.recognizes(AccessibilityService.GESTURE_SWIPE_UP))
    assertFalse(GestureTrainerHooks.recognizes(AccessibilityService.GESTURE_SWIPE_DOWN))
    // The trainer leaves fingerprint gestures to their commands.
    assertFalse(
      GestureTrainerHooks.onFingerprintGesture(FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_UP)
    )
  }

  private companion object {
    // No gesture has this ID.
    const val GESTURE_NONE = 9999

    val FINGERPRINT_GESTURES =
      listOf(
        FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_UP,
        FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_DOWN,
        FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_LEFT,
        FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_RIGHT,
      )
  }
}
