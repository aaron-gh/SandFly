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

package com.google.android.accessibility.utils.gestures

import android.accessibilityservice.AccessibilityGestureEvent
import android.accessibilityservice.AccessibilityService.GESTURE_2_FINGER_DOUBLE_TAP_AND_HOLD
import android.content.Context
import android.os.SystemClock
import android.view.MotionEvent
import android.view.MotionEvent.ACTION_DOWN
import android.view.MotionEvent.ACTION_POINTER_DOWN
import android.view.MotionEvent.ACTION_POINTER_UP
import android.view.MotionEvent.ACTION_UP
import android.view.ViewConfiguration
import com.google.android.accessibility.utils.gestures.GestureManifold.GestureConfigProvider
import com.google.common.collect.ImmutableList
import java.util.concurrent.TimeUnit
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

/** Tap and hold gestures complete after the Tap and hold time, or Android's touch and hold delay. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TapHoldTimeTest {
  private val context: Context = RuntimeEnvironment.getApplication()
  private val completed = mutableListOf<Int>()
  private val manifold by lazy {
    GestureManifold(
        context,
        object : GestureManifold.Listener {
          override fun onGestureStarted(gestureId: Int) {}

          override fun onGestureCompleted(gestureEvent: AccessibilityGestureEvent) {
            completed += gestureEvent.gestureId
          }

          override fun onGestureCancelled(gestureId: Int) {}
        },
        object : GestureConfigProvider {
          override fun isGestureAssigned(gestureId: Int): Boolean =
            gestureId == GESTURE_2_FINGER_DOUBLE_TAP_AND_HOLD

          override fun tapsRunWhenNothingFollows(): Boolean = true
        },
        {},
        0,
        ImmutableList.of("MAPPER_GESTURE_2_FINGER_DOUBLE_TAP_AND_HOLD"),
      )
      .apply { setMultiFingerGesturesEnabled(true) }
  }
  private val xs = floatArrayOf(100f, 160f)
  private var downTime = 0L

  @After
  fun tearDown() {
    GestureConfiguration.setTapHoldTimeMs(0)
  }

  private fun idle(ms: Long) = ShadowLooper.idleMainLooper(ms, TimeUnit.MILLISECONDS)

  private fun send(action: Int, actionIndex: Int, count: Int) {
    val properties =
      Array(count) { i ->
        MotionEvent.PointerProperties().apply {
          id = i
          toolType = MotionEvent.TOOL_TYPE_FINGER
        }
      }
    val coords =
      Array(count) { i ->
        MotionEvent.PointerCoords().apply {
          x = xs[i]
          y = 300f
          pressure = 1f
          size = 1f
        }
      }
    val fullAction =
      if (action == ACTION_POINTER_DOWN || action == ACTION_POINTER_UP) {
        action or (actionIndex shl MotionEvent.ACTION_POINTER_INDEX_SHIFT)
      } else {
        action
      }
    val event =
      MotionEvent.obtain(
        downTime, SystemClock.uptimeMillis(), fullAction, count, properties, coords,
        0, 0, 1f, 1f, 0, 0, 0, 0,
      )
    manifold.onMotionEvent(null, event)
    event.recycle()
  }

  /** Two fingers tap, then land again 100 ms later and stay down. */
  private fun doubleTapAndHold() {
    downTime = SystemClock.uptimeMillis()
    send(ACTION_DOWN, 0, 1)
    idle(5)
    send(ACTION_POINTER_DOWN, 1, 2)
    idle(50)
    send(ACTION_POINTER_UP, 1, 2)
    idle(5)
    send(ACTION_UP, 0, 1)
    idle(100)
    downTime = SystemClock.uptimeMillis()
    send(ACTION_DOWN, 0, 1)
    idle(5)
    send(ACTION_POINTER_DOWN, 1, 2)
  }

  @Test
  fun tapAndHoldWaitsForAndroidsTouchAndHoldDelayByDefault() {
    val delay = ViewConfiguration.getLongPressTimeout().toLong()
    assertEquals(delay, GestureConfiguration.getTapHoldTimeMs().toLong())
    doubleTapAndHold()
    idle(delay - 50)
    assertEquals(listOf<Int>(), completed)
    idle(100)
    assertEquals(listOf(GESTURE_2_FINGER_DOUBLE_TAP_AND_HOLD), completed)
  }

  @Test
  fun tapAndHoldWaitsForTheTapAndHoldTime() {
    GestureConfiguration.setTapHoldTimeMs(1500)
    doubleTapAndHold()
    idle(1400)
    assertEquals(listOf<Int>(), completed)
    idle(150)
    assertEquals(listOf(GESTURE_2_FINGER_DOUBLE_TAP_AND_HOLD), completed)
  }

  @Test
  fun timesOutsideTheChoicesUseAndroidsDelay() {
    val delay = ViewConfiguration.getLongPressTimeout()
    GestureConfiguration.setTapHoldTimeMs(20)
    assertEquals(delay, GestureConfiguration.getTapHoldTimeMs())
    GestureConfiguration.setTapHoldTimeMs(60_000)
    assertEquals(delay, GestureConfiguration.getTapHoldTimeMs())
    GestureConfiguration.setTapHoldTimeMs(150)
    assertEquals(delay, GestureConfiguration.getTapHoldTimeMs())
    GestureConfiguration.setTapHoldTimeMs(2500)
    assertEquals(delay, GestureConfiguration.getTapHoldTimeMs())
    GestureConfiguration.setTapHoldTimeMs(200)
    assertEquals(200, GestureConfiguration.getTapHoldTimeMs())
    GestureConfiguration.setTapHoldTimeMs(2000)
    assertEquals(2000, GestureConfiguration.getTapHoldTimeMs())
  }

  @Test
  fun shortTapAndHoldTimeWaitsPastTheMultiFingerTapTimeout() {
    GestureConfiguration.setTapHoldTimeMs(200)
    val lift = GestureConfiguration.multiFingerTapLiftTimeoutMs(2).toLong()
    val hold = GestureConfiguration.multiFingerTapHoldTimeMs(2).toLong()
    assertTrue(hold > lift)
    assertTrue(hold >= 200)
    doubleTapAndHold()
    idle(lift)
    assertEquals(listOf<Int>(), completed)
    idle(hold - lift + 20)
    assertEquals(listOf(GESTURE_2_FINGER_DOUBLE_TAP_AND_HOLD), completed)
  }

  @Test
  fun tapThatLiftsWithinTheMultiFingerTapTimeoutIsNoHold() {
    GestureConfiguration.setTapHoldTimeMs(200)
    val lift = GestureConfiguration.multiFingerTapLiftTimeoutMs(2).toLong()
    doubleTapAndHold()
    // Each lift comes within the tap timeout of the event before it, as MultiFingerMultiTap
    // accepts, and the last one after the hold time.
    idle(lift - 10)
    send(ACTION_POINTER_UP, 1, 2)
    idle(lift - 10)
    send(ACTION_UP, 0, 1)
    idle(1000)
    assertEquals(listOf<Int>(), completed)
  }

  @Test
  fun longTapAndHoldTimeIsUsedForMultiFingerHolds() {
    GestureConfiguration.setTapHoldTimeMs(1500)
    assertEquals(1500, GestureConfiguration.multiFingerTapHoldTimeMs(4))
  }
}
