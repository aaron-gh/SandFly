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

package io.github.aaron_gh.sandfly.brailleime.input

import android.os.Looper
import android.os.SystemClock
import android.util.TypedValue
import android.view.MotionEvent
import android.view.MotionEvent.PointerCoords
import android.view.MotionEvent.PointerProperties
import android.view.ViewConfiguration
import java.util.Optional
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Taps are decided as the last finger lifts, timed by the touch events. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MultitouchHandlerTest {
  private val results = mutableListOf<MultitouchResult>()
  private val handler =
    MultitouchHandler(RuntimeEnvironment.getApplication().resources, /* holdRecognizer= */ null) {
      result: Optional<MultitouchResult> ->
      result.ifPresent { results.add(it) }
      true
    }

  private fun event(downTime: Long, time: Long, action: Int, vararg points: Pair<Int, Float>) =
    MotionEvent.obtain(
      downTime,
      time,
      action,
      points.size,
      points
        .map { (id, _) -> PointerProperties().apply { this.id = id } }
        .toTypedArray(),
      points
        .map { (_, x) ->
          PointerCoords().apply {
            this.x = x
            this.y = 100f
          }
        }
        .toTypedArray(),
      /* metaState= */ 0,
      /* buttonState= */ 0,
      /* xPrecision= */ 1f,
      /* yPrecision= */ 1f,
      /* deviceId= */ 0,
      /* edgeFlags= */ 0,
      /* source= */ 0,
      /* flags= */ 0,
    )

  private fun pointerAction(action: Int, index: Int) =
    action or (index shl MotionEvent.ACTION_POINTER_INDEX_SHIFT)

  @Test
  fun tapIsDecidedAtTheLift() {
    val down = SystemClock.uptimeMillis()
    handler.onTouchEvent(event(down, down, MotionEvent.ACTION_DOWN, 0 to 100f))
    handler.onTouchEvent(event(down, down + 50, MotionEvent.ACTION_UP, 0 to 100f))
    // No main-thread task runs in between: the result is already there.
    assertEquals(1, results.size)
    assertEquals(MultitouchResult.TYPE_TAP, results[0].type)
    assertEquals(1, results[0].releasedPoints!!.size)
  }

  @Test
  fun fingersLiftedJustBeforeCountHoweverLateTheLiftIsHandled() {
    // The events are handled long after they happened, as when the main thread was busy.
    val down = SystemClock.uptimeMillis() - 5_000
    handler.onTouchEvent(event(down, down, MotionEvent.ACTION_DOWN, 0 to 100f))
    handler.onTouchEvent(
      event(
        down,
        down + 10,
        pointerAction(MotionEvent.ACTION_POINTER_DOWN, 1),
        0 to 100f,
        1 to 300f,
      )
    )
    handler.onTouchEvent(
      event(
        down,
        down + 60,
        pointerAction(MotionEvent.ACTION_POINTER_UP, 1),
        0 to 100f,
        1 to 300f,
      )
    )
    handler.onTouchEvent(event(down, down + 100, MotionEvent.ACTION_UP, 0 to 100f))
    assertEquals(1, results.size)
    assertEquals(MultitouchResult.TYPE_TAP, results[0].type)
    assertEquals(2, results[0].releasedPoints!!.size)
  }

  @Test
  fun fingerInAnIgnoredArea_isLeftOutOfTheTap() {
    handler.setIgnoredArea { x, _ -> x < 50f }
    val down = SystemClock.uptimeMillis()
    // A hand rests on the edge first, then a finger taps and lifts while the hand stays.
    handler.onTouchEvent(event(down, down, MotionEvent.ACTION_DOWN, 0 to 10f))
    handler.onTouchEvent(
      event(down, down + 10, pointerAction(MotionEvent.ACTION_POINTER_DOWN, 1), 0 to 10f, 1 to 300f)
    )
    handler.onTouchEvent(
      event(down, down + 60, pointerAction(MotionEvent.ACTION_POINTER_UP, 1), 0 to 10f, 1 to 300f)
    )
    assertEquals(1, results.size)
    assertEquals(MultitouchResult.TYPE_TAP, results[0].type)
    assertEquals(listOf(300f), results[0].releasedPoints!!.map { it.x })
    handler.onTouchEvent(event(down, down + 100, MotionEvent.ACTION_UP, 0 to 10f))
    assertEquals(1, results.size)
  }

  @Test
  fun fingerInAnIgnoredArea_aloneTypesNothing() {
    handler.setIgnoredArea { x, _ -> x < 50f }
    val down = SystemClock.uptimeMillis()
    handler.onTouchEvent(event(down, down, MotionEvent.ACTION_DOWN, 0 to 10f))
    // Moving out of the area doesn't make it count.
    handler.onTouchEvent(event(down, down + 30, MotionEvent.ACTION_MOVE, 0 to 400f))
    handler.onTouchEvent(event(down, down + 60, MotionEvent.ACTION_UP, 0 to 400f))
    assertEquals(0, results.size)
    assertEquals(0, handler.activePoints.size)
  }

  /** Runs [steps] of (time offset, action, pointer index, fingers down then) from one gesture. */
  private fun gesture(vararg steps: Triple<Long, Int, List<Pair<Int, Float>>>) {
    val down = SystemClock.uptimeMillis()
    for ((offset, action, points) in steps) {
      handler.onTouchEvent(event(down, down + offset, action, *points.toTypedArray()))
    }
  }

  private fun down(index: Int) = pointerAction(MotionEvent.ACTION_POINTER_DOWN, index)

  private fun up(index: Int) = pointerAction(MotionEvent.ACTION_POINTER_UP, index)

  private fun tapsX() = results.map { result -> result.releasedPoints!!.map { it.x }.sorted() }

  @Test
  fun overlappingChord_isTypedWhenTheLastFingerOfTheChordBeforeLifts() {
    handler.setOverlappingChords(true)
    gesture(
      Triple(0L, MotionEvent.ACTION_DOWN, listOf(0 to 100f)),
      Triple(5L, down(1), listOf(0 to 100f, 1 to 300f)),
      Triple(60L, up(0), listOf(0 to 100f, 1 to 300f)),
      // The next chord goes down before the first chord's last finger lifts.
      Triple(70L, down(1), listOf(1 to 300f, 2 to 500f)),
      Triple(80L, up(0), listOf(1 to 300f, 2 to 500f)),
    )
    assertEquals(listOf(listOf(100f, 300f)), tapsX())
    gesture(Triple(130L, MotionEvent.ACTION_UP, listOf(2 to 500f)))
    assertEquals(listOf(listOf(100f, 300f), listOf(500f)), tapsX())
  }

  @Test
  fun overlappingChords_keepRolling() {
    handler.setOverlappingChords(true)
    gesture(
      Triple(0L, MotionEvent.ACTION_DOWN, listOf(0 to 100f)),
      Triple(5L, down(1), listOf(0 to 100f, 1 to 200f)),
      Triple(50L, up(0), listOf(0 to 100f, 1 to 200f)),
      Triple(55L, down(1), listOf(1 to 200f, 2 to 300f)),
      Triple(60L, down(2), listOf(1 to 200f, 2 to 300f, 3 to 400f)),
      Triple(65L, up(0), listOf(1 to 200f, 2 to 300f, 3 to 400f)),
      Triple(110L, up(0), listOf(2 to 300f, 3 to 400f)),
      Triple(115L, down(1), listOf(3 to 400f, 4 to 500f)),
      Triple(120L, up(0), listOf(3 to 400f, 4 to 500f)),
      Triple(170L, MotionEvent.ACTION_UP, listOf(4 to 500f)),
    )
    assertEquals(
      listOf(listOf(100f, 200f), listOf(300f, 400f), listOf(500f)),
      tapsX(),
    )
  }

  @Test
  fun overlappingChord_liftedBeforeTheChordBefore_isTypedAfterIt() {
    handler.setOverlappingChords(true)
    gesture(
      Triple(0L, MotionEvent.ACTION_DOWN, listOf(0 to 100f)),
      Triple(5L, down(1), listOf(0 to 100f, 1 to 300f)),
      Triple(60L, up(0), listOf(0 to 100f, 1 to 300f)),
      Triple(70L, down(1), listOf(1 to 300f, 2 to 500f)),
      Triple(90L, up(1), listOf(1 to 300f, 2 to 500f)),
      Triple(100L, MotionEvent.ACTION_UP, listOf(1 to 300f)),
    )
    assertEquals(listOf(listOf(100f, 300f), listOf(500f)), tapsX())
  }

  @Test
  fun overlappingChord_takingTheIdOfALiftedFinger_keepsBothChords() {
    handler.setOverlappingChords(true)
    gesture(
      Triple(0L, MotionEvent.ACTION_DOWN, listOf(0 to 100f)),
      Triple(5L, down(1), listOf(0 to 100f, 1 to 300f)),
      Triple(60L, up(0), listOf(0 to 100f, 1 to 300f)),
      // Android gives the next chord's finger the lifted finger's id.
      Triple(70L, down(0), listOf(0 to 500f, 1 to 300f)),
      Triple(80L, up(1), listOf(0 to 500f, 1 to 300f)),
      Triple(130L, MotionEvent.ACTION_UP, listOf(0 to 500f)),
    )
    assertEquals(listOf(listOf(100f, 300f), listOf(500f)), tapsX())
  }

  @Test
  fun overlappingChord_includingAllPressedDots_startsOnADotThatLifted() {
    handler.setOverlappingChords(true)
    handler.setAccumulationMode(true)
    handler.setDotFinder { point -> (point.x / 100).toInt() }
    gesture(
      Triple(0L, MotionEvent.ACTION_DOWN, listOf(0 to 100f)),
      Triple(5L, down(1), listOf(0 to 100f, 1 to 300f)),
      Triple(60L, up(0), listOf(0 to 100f, 1 to 300f)),
      // A finger on another dot first, then one on the dot that lifted.
      Triple(65L, down(0), listOf(0 to 500f, 1 to 300f)),
      Triple(68L, down(2), listOf(0 to 500f, 1 to 300f, 2 to 100f)),
      Triple(80L, up(1), listOf(0 to 500f, 1 to 300f, 2 to 100f)),
      Triple(120L, up(0), listOf(0 to 500f, 2 to 100f)),
      Triple(130L, MotionEvent.ACTION_UP, listOf(2 to 100f)),
    )
    assertEquals(listOf(listOf(100f, 300f), listOf(100f, 500f)), tapsX())
  }

  @Test
  fun overlappingChord_includingAllPressedDots_onOtherDots_joinsTheChord() {
    handler.setOverlappingChords(true)
    handler.setAccumulationMode(true)
    handler.setDotFinder { point -> (point.x / 100).toInt() }
    gesture(
      Triple(0L, MotionEvent.ACTION_DOWN, listOf(0 to 100f)),
      Triple(5L, down(1), listOf(0 to 100f, 1 to 300f)),
      Triple(60L, up(0), listOf(0 to 100f, 1 to 300f)),
      Triple(70L, down(0), listOf(0 to 500f, 1 to 300f)),
      Triple(80L, up(1), listOf(0 to 500f, 1 to 300f)),
      Triple(130L, MotionEvent.ACTION_UP, listOf(0 to 500f)),
    )
    assertEquals(listOf(listOf(100f, 300f, 500f)), tapsX())
  }

  @Test
  fun overlappingChords_off_makeOneChord() {
    handler.setOverlappingChords(false)
    gesture(
      Triple(0L, MotionEvent.ACTION_DOWN, listOf(0 to 100f)),
      Triple(5L, down(1), listOf(0 to 100f, 1 to 300f)),
      Triple(60L, up(0), listOf(0 to 100f, 1 to 300f)),
      Triple(70L, down(1), listOf(1 to 300f, 2 to 500f)),
      Triple(80L, up(0), listOf(1 to 300f, 2 to 500f)),
      Triple(130L, MotionEvent.ACTION_UP, listOf(2 to 500f)),
    )
    assertEquals(listOf(listOf(100f, 300f, 500f)), tapsX())
  }

  @Test
  fun swipesWhileADotIsHeld_eachCountTheirOwnFingersOnly() {
    val holdResults = mutableListOf<MultitouchResult>()
    val holdHandler =
      MultitouchHandler(
        RuntimeEnvironment.getApplication().resources,
        object : MultitouchHandler.HoldRecognizer {
          override fun isCalibrationHoldRecognized(pointersHeldCount: Int) = false

          override fun isHoldRecognized(pointersHeldCount: Int) = pointersHeldCount == 1
        },
      ) { result: Optional<MultitouchResult> ->
        result.ifPresent { holdResults.add(it) }
        true
      }
    val t0 = SystemClock.uptimeMillis()
    holdHandler.onTouchEvent(event(t0, t0, MotionEvent.ACTION_DOWN, 0 to 100f))
    // The finger is held.
    shadowOf(Looper.getMainLooper()).idleFor(1, TimeUnit.SECONDS)
    val start = SystemClock.uptimeMillis() - t0
    // Two quick one-finger swipes to the right while the dot stays held, 120 ms apart.
    for (swipeStart in listOf(start, start + 120)) {
      for ((offset, action, x) in
        listOf(
          Triple(0L, down(1), 300f),
          Triple(30L, MotionEvent.ACTION_MOVE, 450f),
          Triple(60L, MotionEvent.ACTION_MOVE, 600f),
          Triple(60L, up(1), 600f),
        )) {
        holdHandler.onTouchEvent(
          event(t0, t0 + swipeStart + offset, action, 0 to 100f, 1 to x)
        )
      }
    }
    val swipes = holdResults.filter { it.type == MultitouchResult.TYPE_HOLD_AND_SWIPE }
    assertEquals(listOf(1, 1), swipes.map { it.swipe!!.touchCount })
    assertEquals(
      listOf(Swipe.Direction.RIGHT, Swipe.Direction.RIGHT),
      swipes.map { it.swipe!!.direction },
    )
  }

  private val holdResults = mutableListOf<MultitouchResult>()

  /** A handler that holds one to three fingers, as the braille keyboard does. */
  private fun holdingHandler(holdDelayMillis: Long) =
    MultitouchHandler(
        RuntimeEnvironment.getApplication().resources,
        object : MultitouchHandler.HoldRecognizer {
          override fun isCalibrationHoldRecognized(pointersHeldCount: Int) = false

          override fun isHoldRecognized(pointersHeldCount: Int) = pointersHeldCount in 1..3
        },
      ) { result: Optional<MultitouchResult> ->
        result.ifPresent { holdResults.add(it) }
        true
      }
      .apply { setHoldDelayMillis(holdDelayMillis) }

  @Test
  fun dotHeldForTheHoldDelay_isHeld() {
    val holdHandler = holdingHandler(holdDelayMillis = 250)
    val t0 = SystemClock.uptimeMillis()
    holdHandler.onTouchEvent(event(t0, t0, MotionEvent.ACTION_DOWN, 0 to 100f))
    shadowOf(Looper.getMainLooper()).idleFor(240, TimeUnit.MILLISECONDS)
    assertEquals(emptyList<Int>(), holdResults.map { it.type })
    shadowOf(Looper.getMainLooper()).idleFor(20, TimeUnit.MILLISECONDS)
    assertEquals(listOf(MultitouchResult.TYPE_HOLD), holdResults.map { it.type })
    // Lifting the held dot types nothing.
    val up = SystemClock.uptimeMillis()
    holdHandler.onTouchEvent(event(t0, up, MotionEvent.ACTION_UP, 0 to 100f))
    assertEquals(listOf(MultitouchResult.TYPE_HOLD), holdResults.map { it.type })
  }

  @Test
  fun dotLiftedBeforeTheHoldDelay_isTyped() {
    val holdHandler = holdingHandler(holdDelayMillis = 250)
    val t0 = SystemClock.uptimeMillis()
    holdHandler.onTouchEvent(event(t0, t0, MotionEvent.ACTION_DOWN, 0 to 100f))
    shadowOf(Looper.getMainLooper()).idleFor(200, TimeUnit.MILLISECONDS)
    holdHandler.onTouchEvent(event(t0, t0 + 200, MotionEvent.ACTION_UP, 0 to 100f))
    shadowOf(Looper.getMainLooper()).idleFor(1, TimeUnit.SECONDS)
    assertEquals(listOf(MultitouchResult.TYPE_TAP), holdResults.map { it.type })
  }

  @Test
  fun holdDelayOfZero_isTheSystemTouchAndHoldDelay() {
    val holdHandler = holdingHandler(holdDelayMillis = 0)
    val system = ViewConfiguration.getLongPressTimeout().toLong()
    val t0 = SystemClock.uptimeMillis()
    holdHandler.onTouchEvent(event(t0, t0, MotionEvent.ACTION_DOWN, 0 to 100f))
    shadowOf(Looper.getMainLooper()).idleFor(system - 10, TimeUnit.MILLISECONDS)
    assertEquals(emptyList<Int>(), holdResults.map { it.type })
    shadowOf(Looper.getMainLooper()).idleFor(20, TimeUnit.MILLISECONDS)
    assertEquals(listOf(MultitouchResult.TYPE_HOLD), holdResults.map { it.type })
  }

  @Test
  fun heldDotsAndASwipe_afterAShortHoldDelay_makeAHoldAndSwipe() {
    val holdHandler = holdingHandler(holdDelayMillis = 250)
    val t0 = SystemClock.uptimeMillis()
    holdHandler.onTouchEvent(event(t0, t0, MotionEvent.ACTION_DOWN, 0 to 100f))
    shadowOf(Looper.getMainLooper()).idleFor(260, TimeUnit.MILLISECONDS)
    val start = SystemClock.uptimeMillis() - t0
    for ((offset, action, x) in
      listOf(
        Triple(0L, down(1), 300f),
        Triple(30L, MotionEvent.ACTION_MOVE, 450f),
        Triple(60L, MotionEvent.ACTION_MOVE, 600f),
        Triple(60L, up(1), 600f),
      )) {
      holdHandler.onTouchEvent(event(t0, t0 + start + offset, action, 0 to 100f, 1 to x))
    }
    val swipes = holdResults.filter { it.type == MultitouchResult.TYPE_HOLD_AND_SWIPE }
    assertEquals(listOf(Swipe.Direction.RIGHT), swipes.map { it.swipe!!.direction })
  }

  private fun mm(mm: Float) =
    TypedValue.applyDimension(
      TypedValue.COMPLEX_UNIT_MM,
      mm,
      RuntimeEnvironment.getApplication().resources.displayMetrics,
    )

  private fun swipes() =
    results
      .filter { it.type == MultitouchResult.TYPE_SWIPE }
      .map { it.swipe!!.direction to it.swipe!!.touchCount }

  @Test
  fun shortQuickSwipe_isASwipe() {
    gesture(
      Triple(0L, MotionEvent.ACTION_DOWN, listOf(0 to 100f)),
      Triple(20L, MotionEvent.ACTION_MOVE, listOf(0 to 100f + mm(3f))),
      Triple(40L, MotionEvent.ACTION_MOVE, listOf(0 to 100f + mm(6f))),
      Triple(40L, MotionEvent.ACTION_UP, listOf(0 to 100f + mm(6f))),
    )
    assertEquals(listOf(Swipe.Direction.RIGHT to 1), swipes())
  }

  @Test
  fun swipeLiftedAfterTheNextChordWentDown_isTypedBeforeIt() {
    val end = 100f + mm(15f)
    gesture(
      Triple(0L, MotionEvent.ACTION_DOWN, listOf(0 to 100f)),
      Triple(20L, MotionEvent.ACTION_MOVE, listOf(0 to 100f + mm(8f))),
      Triple(40L, MotionEvent.ACTION_MOVE, listOf(0 to end)),
      Triple(60L, down(1), listOf(0 to end, 1 to 600f)),
      Triple(70L, up(0), listOf(0 to end, 1 to 600f)),
    )
    assertEquals(listOf(Swipe.Direction.RIGHT to 1), swipes())
    gesture(Triple(130L, MotionEvent.ACTION_UP, listOf(1 to 600f)))
    assertEquals(listOf(MultitouchResult.TYPE_SWIPE, MultitouchResult.TYPE_TAP), results.map { it.type })
    assertEquals(listOf(600f), results[1].releasedPoints!!.map { it.x })
  }

  @Test
  fun swipeLiftedAfterTheNextChordLifted_isTypedBeforeIt() {
    val end = 100f + mm(15f)
    gesture(
      Triple(0L, MotionEvent.ACTION_DOWN, listOf(0 to 100f)),
      Triple(20L, MotionEvent.ACTION_MOVE, listOf(0 to 100f + mm(8f))),
      Triple(40L, MotionEvent.ACTION_MOVE, listOf(0 to end)),
      Triple(50L, down(1), listOf(0 to end, 1 to 600f)),
      Triple(90L, up(1), listOf(0 to end, 1 to 600f)),
      Triple(110L, MotionEvent.ACTION_UP, listOf(0 to end)),
    )
    assertEquals(listOf(MultitouchResult.TYPE_SWIPE, MultitouchResult.TYPE_TAP), results.map { it.type })
    assertEquals(Swipe.Direction.RIGHT to 1, swipes().single())
    assertEquals(listOf(600f), results[1].releasedPoints!!.map { it.x })
  }

  @Test
  fun twoFingerSwipe_staysOneSwipe() {
    gesture(
      Triple(0L, MotionEvent.ACTION_DOWN, listOf(0 to 100f)),
      Triple(30L, down(1), listOf(0 to 100f, 1 to 300f)),
      Triple(50L, MotionEvent.ACTION_MOVE, listOf(0 to 100f + mm(15f), 1 to 300f + mm(10f))),
      Triple(70L, up(0), listOf(0 to 100f + mm(15f), 1 to 300f + mm(15f))),
      Triple(80L, MotionEvent.ACTION_UP, listOf(1 to 300f + mm(15f))),
    )
    assertEquals(listOf(Swipe.Direction.RIGHT to 2), swipes())
    assertEquals(1, results.size)
  }

  @Test
  fun fingerDownBeforeTheSwipeMoved_isNotSeparated() {
    // A second finger that went down before the first moved further than a tap is the same gesture.
    val end = 100f + mm(15f)
    gesture(
      Triple(0L, MotionEvent.ACTION_DOWN, listOf(0 to 100f)),
      Triple(10L, down(1), listOf(0 to 100f, 1 to 600f)),
      Triple(40L, MotionEvent.ACTION_MOVE, listOf(0 to end, 1 to 600f)),
      Triple(60L, up(0), listOf(0 to end, 1 to 600f)),
      Triple(80L, MotionEvent.ACTION_UP, listOf(1 to 600f)),
    )
    assertEquals(listOf(MultitouchResult.TYPE_INVALID), results.map { it.type })
  }

  @Test
  fun oneFingerSwipe_givesWhereItStarted() {
    // A swipe from a dot is told by the dot where the finger went down.
    gesture(
      Triple(0L, MotionEvent.ACTION_DOWN, listOf(0 to 100f)),
      Triple(20L, MotionEvent.ACTION_MOVE, listOf(0 to 100f + mm(3f))),
      Triple(40L, MotionEvent.ACTION_MOVE, listOf(0 to 100f + mm(6f))),
      Triple(40L, MotionEvent.ACTION_UP, listOf(0 to 100f + mm(6f))),
    )
    assertEquals(listOf(Swipe.Direction.RIGHT to 1), swipes())
    assertEquals(listOf(100f), results.single().releasedPoints!!.map { it.x })
  }

  @Test
  fun swipeTypedBeforeTheNextChord_givesWhereItStarted() {
    val end = 100f + mm(15f)
    gesture(
      Triple(0L, MotionEvent.ACTION_DOWN, listOf(0 to 100f)),
      Triple(20L, MotionEvent.ACTION_MOVE, listOf(0 to 100f + mm(8f))),
      Triple(40L, MotionEvent.ACTION_MOVE, listOf(0 to end)),
      Triple(60L, down(1), listOf(0 to end, 1 to 600f)),
      Triple(70L, up(0), listOf(0 to end, 1 to 600f)),
    )
    assertEquals(listOf(100f), results.single().releasedPoints!!.map { it.x })
  }

  @Test
  fun swipeThresholdsAtTheDefaultSensitivity_areTheFixedOnes() {
    val default = MultitouchHandler.SWIPE_SENSITIVITY_DEFAULT
    assertEquals(45f, MultitouchHandler.swipeMinSpeedMmPerSecond(default))
    assertEquals(1.4f, MultitouchHandler.swipeMinRatio(default))
  }

  @Test
  fun higherSwipeSensitivity_takesSlowerAndLessStraightSwipes() {
    for (level in 1 until 9) {
      assertTrue(
        MultitouchHandler.swipeMinSpeedMmPerSecond(level + 1) <
          MultitouchHandler.swipeMinSpeedMmPerSecond(level)
      )
      assertTrue(MultitouchHandler.swipeMinRatio(level + 1) < MultitouchHandler.swipeMinRatio(level))
    }
    // Two steps halve the speed, and the ratio's excess over 1.
    assertEquals(22.5f, MultitouchHandler.swipeMinSpeedMmPerSecond(7), 0.001f)
    assertEquals(1.2f, MultitouchHandler.swipeMinRatio(7), 0.001f)
    assertEquals(180f, MultitouchHandler.swipeMinSpeedMmPerSecond(1), 0.001f)
    assertEquals(2.6f, MultitouchHandler.swipeMinRatio(1), 0.001f)
    // A perfect diagonal is never a swipe.
    assertTrue(MultitouchHandler.swipeMinRatio(9) > 1f)
  }

  /** A quick move of [length] millimeters to the right, in 40 ms. */
  private fun quickMove(length: Float) =
    gesture(
      Triple(0L, MotionEvent.ACTION_DOWN, listOf(0 to 100f)),
      Triple(20L, MotionEvent.ACTION_MOVE, listOf(0 to 100f + mm(length / 2))),
      Triple(40L, MotionEvent.ACTION_MOVE, listOf(0 to 100f + mm(length))),
      Triple(40L, MotionEvent.ACTION_UP, listOf(0 to 100f + mm(length))),
    )

  @Test
  fun quickMoveOf4mm_isATapAtTheDefaultMinimumSwipeDistance() {
    handler.setSwipeThresholds(5, MultitouchHandler.SWIPE_SENSITIVITY_DEFAULT)
    quickMove(4f)
    assertEquals(listOf(MultitouchResult.TYPE_TAP), results.map { it.type })
  }

  @Test
  fun quickMoveOf4mm_isASwipeWithAMinimumSwipeDistanceOf3mm() {
    handler.setSwipeThresholds(3, MultitouchHandler.SWIPE_SENSITIVITY_DEFAULT)
    quickMove(4f)
    assertEquals(listOf(Swipe.Direction.RIGHT to 1), swipes())
  }

  @Test
  fun quickMoveOf6mm_isNoSwipeWithAMinimumSwipeDistanceOf8mm() {
    handler.setSwipeThresholds(8, MultitouchHandler.SWIPE_SENSITIVITY_DEFAULT)
    quickMove(6f)
    assertEquals(emptyList<Pair<Swipe.Direction, Int>>(), swipes())
    handler.setSwipeThresholds(8, MultitouchHandler.SWIPE_SENSITIVITY_DEFAULT)
    quickMove(10f)
    assertEquals(listOf(Swipe.Direction.RIGHT to 1), swipes())
  }

  @Test
  fun slowMove_isASwipeOnlyAtAHigherSwipeSensitivity() {
    // 10 mm in 500 ms: 20 mm/s, slower than the 45 mm/s of the default.
    fun slowMove() =
      gesture(
        Triple(0L, MotionEvent.ACTION_DOWN, listOf(0 to 100f)),
        Triple(250L, MotionEvent.ACTION_MOVE, listOf(0 to 100f + mm(5f))),
        Triple(500L, MotionEvent.ACTION_MOVE, listOf(0 to 100f + mm(10f))),
        Triple(500L, MotionEvent.ACTION_UP, listOf(0 to 100f + mm(10f))),
      )
    handler.setSwipeThresholds(5, MultitouchHandler.SWIPE_SENSITIVITY_DEFAULT)
    slowMove()
    assertEquals(emptyList<Pair<Swipe.Direction, Int>>(), swipes())
    // 45 mm/s halved twice over four steps: 11.25 mm/s.
    handler.setSwipeThresholds(5, 9)
    slowMove()
    assertEquals(listOf(Swipe.Direction.RIGHT to 1), swipes())
  }
}
