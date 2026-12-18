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

package io.github.aaron_gh.sandfly.utils.gestures

import android.accessibilityservice.AccessibilityGestureEvent
import android.accessibilityservice.AccessibilityService.GESTURE_SWIPE_RIGHT
import android.accessibilityservice.AccessibilityService.GESTURE_SWIPE_RIGHT_AND_LEFT
import android.content.Context
import android.os.SystemClock
import android.view.MotionEvent
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GestureConfigProvider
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

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SwipeAndHoldTest {
  private val context: Context = RuntimeEnvironment.getApplication()
  private val pixelsPerCm = context.resources.displayMetrics.xdpi / 2.54f
  private val completed = mutableListOf<Int>()
  private var assigned = true
  private var onLift = false
  private val config =
    object : GestureConfigProvider {
      override fun isGestureAssigned(gestureId: Int) = assigned

      override fun swipeHoldRunsOnLift(holdGestureId: Int) = onLift
    }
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
      config,
      {},
      0,
      ImmutableList.of(
        "MAPPER_GESTURE_SWIPE_RIGHT",
        "MAPPER_GESTURE_SWIPE_LEFT",
        "MAPPER_GESTURE_SWIPE_UP",
        "MAPPER_GESTURE_SWIPE_RIGHT_AND_LEFT",
        "MAPPER_GESTURE_SWIPE_LEFT_AND_UP",
      ),
    )
  }
  private val downTime = SystemClock.uptimeMillis()
  private var x = 5 * pixelsPerCm
  private var y = 10 * pixelsPerCm
  private val hold = GestureConfiguration.DEFAULT_SWIPE_HOLD_TIME_MS.toLong()

  @After
  fun resetHoldTime() = GestureConfiguration.setSwipeHoldTimeMs(hold.toInt())

  private fun send(action: Int) {
    val event = MotionEvent.obtain(downTime, SystemClock.uptimeMillis(), action, x, y, 0)
    manifold.onMotionEvent(null, event)
    event.recycle()
  }

  private fun waitMs(ms: Long) = ShadowLooper.idleMainLooper(ms, TimeUnit.MILLISECONDS)

  private fun move(dxCm: Float, dyCm: Float) {
    repeat(4) {
      waitMs(10)
      x += dxCm * pixelsPerCm / 4
      y += dyCm * pixelsPerCm / 4
      send(MotionEvent.ACTION_MOVE)
    }
  }

  // The finger stays where it is, as a resting finger keeps sending moves.
  private fun rest(ms: Long) {
    var left = ms
    while (left > 0) {
      val step = minOf(left, 50L)
      waitMs(step)
      left -= step
      send(MotionEvent.ACTION_MOVE)
    }
  }

  @Test
  fun swipeRightThenRestThenLift_isRightAndHold() {
    send(MotionEvent.ACTION_DOWN)
    move(2f, 0f)
    rest(hold)
    send(MotionEvent.ACTION_UP)
    assertEquals(listOf(HOLD_RIGHT), completed)
  }

  @Test
  fun aRestLongerThanASwipeMayPause_isStillAHold() {
    send(MotionEvent.ACTION_DOWN)
    move(2f, 0f)
    rest(1_000L)
    send(MotionEvent.ACTION_UP)
    assertEquals(listOf(HOLD_RIGHT), completed)
  }

  @Test
  fun withRunAfterLifting_aRestWaitsForTheLift() {
    onLift = true
    send(MotionEvent.ACTION_DOWN)
    move(2f, 0f)
    rest(hold + 200)
    assertEquals(emptyList<Int>(), completed)
    send(MotionEvent.ACTION_UP)
    assertEquals(listOf(HOLD_RIGHT), completed)
  }

  @Test
  fun withRunAfterLifting_aShortRestIsTheSwipe() {
    onLift = true
    send(MotionEvent.ACTION_DOWN)
    move(2f, 0f)
    rest(hold / 4)
    send(MotionEvent.ACTION_UP)
    assertEquals(false, completed.contains(HOLD_RIGHT))
  }

  @Test
  fun withRunAfterLifting_movingOnAfterTheHold_isTheHoldAtTheLift() {
    onLift = true
    send(MotionEvent.ACTION_DOWN)
    move(2f, 0f)
    rest(hold + 50)
    move(-2f, 0f)
    assertEquals(emptyList<Int>(), completed)
    send(MotionEvent.ACTION_UP)
    assertEquals(listOf(HOLD_RIGHT), completed)
  }

  @Test
  fun withRunAfterLifting_movingOnAfterALongRest_isTheHoldAtTheLift() {
    onLift = true
    send(MotionEvent.ACTION_DOWN)
    move(2f, 0f)
    rest(1_000L)
    move(0f, 2f)
    move(2f, 0f)
    assertEquals(emptyList<Int>(), completed)
    send(MotionEvent.ACTION_UP)
    assertEquals(listOf(HOLD_RIGHT), completed)
  }

  @Test
  fun withRunAfterLifting_movingOnAfterARestWithoutMoves_isTheHoldAtTheLift() {
    onLift = true
    send(MotionEvent.ACTION_DOWN)
    move(2f, 0f)
    waitMs(hold + 50)
    move(0f, -2f)
    send(MotionEvent.ACTION_UP)
    assertEquals(listOf(HOLD_RIGHT), completed)
  }

  @Test
  fun withRunAfterLifting_rightThenPauseShorterThanTheHoldThenLeft_isRightThenLeft() {
    onLift = true
    send(MotionEvent.ACTION_DOWN)
    move(2f, 0f)
    rest(hold - 100)
    move(-2f, 0f)
    send(MotionEvent.ACTION_UP)
    assertEquals(listOf(GESTURE_SWIPE_RIGHT_AND_LEFT), completed)
  }

  @Test
  fun withRunAfterLifting_leftThenUpThenRestThenMove_isTheAngleHold() {
    onLift = true
    send(MotionEvent.ACTION_DOWN)
    move(-2f, 0f)
    move(0f, -2f)
    rest(hold + 50)
    move(2f, 0f)
    send(MotionEvent.ACTION_UP)
    assertEquals(listOf(HOLD_LEFT_UP), completed)
  }

  @Test
  fun swipeRightThenRest_isRightAndHoldBeforeTheLift() {
    send(MotionEvent.ACTION_DOWN)
    move(2f, 0f)
    rest(hold)
    assertEquals(listOf(HOLD_RIGHT), completed)
  }

  @Test
  fun swipeRightThenRestWithoutMoves_isRightAndHoldBeforeTheLift() {
    send(MotionEvent.ACTION_DOWN)
    move(2f, 0f)
    waitMs(hold)
    assertEquals(listOf(HOLD_RIGHT), completed)
  }

  @Test
  fun theHoldTimeCountsFromTheLastMove() {
    send(MotionEvent.ACTION_DOWN)
    move(2f, 0f)
    move(2f, 0f)
    waitMs(hold - 20)
    assertTrue(completed.isEmpty())
    waitMs(30)
    assertEquals(listOf(HOLD_RIGHT), completed)
  }

  @Test
  fun liftingAfterTheHold_reportsItOnce() {
    send(MotionEvent.ACTION_DOWN)
    move(2f, 0f)
    rest(hold * 4)
    send(MotionEvent.ACTION_UP)
    assertEquals(listOf(HOLD_RIGHT), completed)
  }

  @Test
  fun swipeRightThenRestShorterThanTheHold_isNothingYet() {
    send(MotionEvent.ACTION_DOWN)
    move(2f, 0f)
    rest(hold - 100)
    assertTrue(completed.isEmpty())
  }

  @Test
  fun swipeRightThenLiftBeforeTheHoldTime_isTheSwipe() {
    send(MotionEvent.ACTION_DOWN)
    move(2f, 0f)
    rest(hold - 100)
    send(MotionEvent.ACTION_UP)
    assertEquals(listOf(GESTURE_SWIPE_RIGHT), completed)
  }

  @Test
  fun rightThenPauseShorterThanTheHoldThenLeft_isRightThenLeft() {
    send(MotionEvent.ACTION_DOWN)
    move(2f, 0f)
    rest(hold - 100)
    move(-2f, 0f)
    send(MotionEvent.ACTION_UP)
    assertEquals(listOf(GESTURE_SWIPE_RIGHT_AND_LEFT), completed)
  }

  @Test
  fun rightThenPauseForTheHoldThenLeft_isRightAndHold() {
    send(MotionEvent.ACTION_DOWN)
    move(2f, 0f)
    rest(hold + 50)
    move(-2f, 0f)
    send(MotionEvent.ACTION_UP)
    assertEquals(listOf(HOLD_RIGHT), completed)
  }

  @Test
  fun unassignedHold_movingOnAfterALongRestIsNoGesture() {
    assigned = false
    send(MotionEvent.ACTION_DOWN)
    move(2f, 0f)
    rest(1_000L)
    move(2f, 0f)
    send(MotionEvent.ACTION_UP)
    assertTrue(completed.isEmpty())
  }

  @Test
  fun movingAgain_startsTheRestAgain() {
    send(MotionEvent.ACTION_DOWN)
    move(2f, 0f)
    rest(hold - 100)
    move(1f, 0f)
    rest(hold - 100)
    send(MotionEvent.ACTION_UP)
    assertEquals(listOf(GESTURE_SWIPE_RIGHT), completed)
  }

  @Test
  fun leftThenUpThenRest_isOnlyTheAngleHold() {
    send(MotionEvent.ACTION_DOWN)
    move(-2f, 0f)
    move(0f, -2f)
    rest(hold)
    assertEquals(listOf(HOLD_LEFT_UP), completed)
  }

  @Test
  fun leftThenUpThenALongerHoldTime_isTheAngleHold() {
    GestureConfiguration.setSwipeHoldTimeMs(500)
    send(MotionEvent.ACTION_DOWN)
    move(-2f, 0f)
    move(0f, -2f)
    rest(500)
    assertEquals(listOf(HOLD_LEFT_UP), completed)
  }

  @Test
  fun unassignedHold_leavesTheSwipeAsBefore() {
    assigned = false
    send(MotionEvent.ACTION_DOWN)
    move(2f, 0f)
    rest(hold)
    send(MotionEvent.ACTION_UP)
    assertEquals(listOf(GESTURE_SWIPE_RIGHT), completed)
  }

  @Test
  fun unassignedHold_aLongRestStillCancelsTheSwipe() {
    assigned = false
    send(MotionEvent.ACTION_DOWN)
    move(2f, 0f)
    rest(1_000L)
    send(MotionEvent.ACTION_UP)
    assertTrue(completed.isEmpty())
  }

  @Test
  fun aShorterHoldTime_completesSooner() {
    GestureConfiguration.setSwipeHoldTimeMs(100)
    send(MotionEvent.ACTION_DOWN)
    move(2f, 0f)
    rest(100)
    assertEquals(listOf(HOLD_RIGHT), completed)
  }

  private companion object {
    const val HOLD_RIGHT = GestureManifold.GESTURE_SWIPE_RIGHT_AND_HOLD
    const val HOLD_LEFT_UP = GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_AND_HOLD
  }
}
