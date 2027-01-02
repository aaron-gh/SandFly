/*
 * Copyright 2027 SandFly contributors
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

package io.github.aaron_gh.sandfly.brailleime.input

import android.content.res.Configuration
import android.graphics.PointF
import android.os.Looper
import android.os.SystemClock
import android.util.Size
import android.view.MotionEvent
import io.github.aaron_gh.sandfly.brailleime.BrailleInputOptions
import java.util.Optional
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Placing the dots one at a time on the phone layout, held with the screen away, in landscape. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BrailleInputPlaneDotPlacementTest {
  private val toPlace = mutableListOf<Pair<Int, Int>>()
  private val ended = mutableListOf<Int>()
  private val size = Size(2000, 1000)

  private val listener =
    object : BrailleInputPlane.CustomOnGestureListener {
      override fun detect(resultOptional: Optional<BrailleInputPlaneResult>) = false

      override fun onTwoStepCalibrationFailed() {}

      override fun onTwoStepCalibrationRetry(isFirstStep: Boolean) {}

      override fun onDotToPlace(dot: Int, tooCloseTo: Int) {
        toPlace += dot to tooCloseTo
      }

      override fun onDotPlacementEnded(result: Int) {
        ended += result
      }
    }

  private fun plane(): BrailleInputPlane =
    BrailleInputPlanePhone(
      RuntimeEnvironment.getApplication(),
      size,
      object : MultitouchHandler.HoldRecognizer {
        override fun isCalibrationHoldRecognized(pointersHeldCount: Int) = false

        override fun isHoldRecognized(pointersHeldCount: Int) = pointersHeldCount <= 3
      },
      Configuration.ORIENTATION_LANDSCAPE,
      BrailleInputOptions.builder().build(),
      listener,
    )

  /** The center of each dot, by dot number. */
  private fun centers(plane: BrailleInputPlane): Map<Int, PointF> =
    plane.dotTargets.associate { it.dotNumber to it.center }

  /** Holds one finger at [point] until it is held, then lifts it. */
  private fun hold(plane: BrailleInputPlane, point: PointF) {
    val down = SystemClock.uptimeMillis()
    plane.onTouchEvent(MotionEvent.obtain(down, down, MotionEvent.ACTION_DOWN, point.x, point.y, 0))
    shadowOf(Looper.getMainLooper()).idleFor(1, TimeUnit.SECONDS)
    val up = SystemClock.uptimeMillis()
    plane.onTouchEvent(MotionEvent.obtain(down, up, MotionEvent.ACTION_UP, point.x, point.y, 0))
  }

  private fun swipe(plane: BrailleInputPlane) {
    val down = SystemClock.uptimeMillis()
    plane.onTouchEvent(MotionEvent.obtain(down, down, MotionEvent.ACTION_DOWN, 500f, 500f, 0))
    plane.onTouchEvent(MotionEvent.obtain(down, down + 20, MotionEvent.ACTION_MOVE, 700f, 500f, 0))
    plane.onTouchEvent(MotionEvent.obtain(down, down + 40, MotionEvent.ACTION_MOVE, 900f, 500f, 0))
    plane.onTouchEvent(MotionEvent.obtain(down, down + 40, MotionEvent.ACTION_UP, 900f, 500f, 0))
  }

  private fun moved(point: PointF) = PointF(point.x + 15f, point.y - 10f)

  @Test
  fun eachDotGoesWhereItsFingerWasHeld_andIsSavedAsCalibrationSavesIt() {
    val plane = plane()
    val before = centers(plane)
    assertTrue(plane.startDotPlacement())
    assertTrue(plane.inDotPlacement())
    for (dot in 1..6) {
      hold(plane, moved(before.getValue(dot)))
    }
    assertEquals((2..6).map { it to 0 }, toPlace)
    assertEquals(listOf(DotPlacement.DONE), ended)
    assertFalse(plane.inDotPlacement())
    val after = centers(plane)
    for (dot in 1..6) {
      assertEquals(moved(before.getValue(dot)).x, after.getValue(dot).x, 0.01f)
      assertEquals(moved(before.getValue(dot)).y, after.getValue(dot).y, 0.01f)
    }
    // As the keyboard saves the positions after calibration; a new layout loads them.
    plane.storeLayoutPoints()
    val loaded = centers(plane())
    for (dot in 1..6) {
      assertEquals(after.getValue(dot).x, loaded.getValue(dot).x, 1f)
      assertEquals(after.getValue(dot).y, loaded.getValue(dot).y, 1f)
    }
  }

  @Test
  fun swipe_cancelsAndKeepsThePositions() {
    val plane = plane()
    val before = centers(plane)
    plane.startDotPlacement()
    hold(plane, moved(before.getValue(1)))
    hold(plane, moved(before.getValue(2)))
    swipe(plane)
    assertEquals(listOf(DotPlacement.CANCELLED), ended)
    assertFalse(plane.inDotPlacement())
    assertEquals(before.mapValues { it.value.x }, centers(plane).mapValues { it.value.x })
    assertEquals(before.mapValues { it.value.y }, centers(plane).mapValues { it.value.y })
  }

  @Test
  fun placeTooCloseToAPlacedDot_asksForTheSameDotAgain() {
    val plane = plane()
    val before = centers(plane)
    plane.startDotPlacement()
    hold(plane, before.getValue(1))
    hold(plane, moved(before.getValue(1)))
    assertEquals(listOf(2 to 0, 2 to 1), toPlace)
    assertTrue(plane.inDotPlacement())
  }

  @Test
  fun dotsOutOfBrailleOrder_keepThePositions() {
    val plane = plane()
    val before = centers(plane)
    plane.startDotPlacement()
    // Dots 1 and 4 where each other go.
    val places = listOf(4, 2, 3, 1, 5, 6).map { before.getValue(it) }
    for (place in places) {
      hold(plane, place)
    }
    assertEquals(listOf(DotPlacement.OUT_OF_ORDER), ended)
    assertEquals(before.mapValues { it.value.x }, centers(plane).mapValues { it.value.x })
  }

  @Test
  fun typing_isNotTypedWhileTheDotsArePlaced() {
    val plane = plane()
    plane.startDotPlacement()
    val point = centers(plane).getValue(3)
    val down = SystemClock.uptimeMillis()
    plane.onTouchEvent(MotionEvent.obtain(down, down, MotionEvent.ACTION_DOWN, point.x, point.y, 0))
    plane.onTouchEvent(MotionEvent.obtain(down, down + 50, MotionEvent.ACTION_UP, point.x, point.y, 0))
    // A tap asks for dot 1 again.
    assertEquals(listOf(1 to 0), toPlace)
    assertTrue(plane.inDotPlacement())
  }
}
