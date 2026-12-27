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

package io.github.aaron_gh.sandfly.screenreader

import android.accessibilityservice.AccessibilityGestureEvent
import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityService.GESTURE_SWIPE_RIGHT
import android.accessibilityservice.AccessibilityService.GESTURE_SWIPE_UP
import android.accessibilityservice.TouchInteractionController
import android.accessibilityservice.TouchInteractionController.STATE_CLEAR
import android.accessibilityservice.TouchInteractionController.STATE_DELEGATING
import android.accessibilityservice.TouchInteractionController.STATE_DRAGGING
import android.accessibilityservice.TouchInteractionController.STATE_TOUCH_EXPLORING
import android.accessibilityservice.TouchInteractionController.STATE_TOUCH_INTERACTING
import android.hardware.display.DisplayManager
import android.graphics.Rect
import android.graphics.Region
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.Display
import android.view.MotionEvent
import android.view.MotionEvent.ACTION_DOWN
import android.view.MotionEvent.ACTION_MOVE
import android.view.MotionEvent.ACTION_POINTER_DOWN
import android.view.MotionEvent.ACTION_POINTER_UP
import android.view.MotionEvent.ACTION_UP
import android.view.ViewConfiguration
import android.view.accessibility.AccessibilityWindowInfo
import io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics
import io.github.aaron_gh.sandfly.screenreader.gesture.AppGestures
import io.github.aaron_gh.sandfly.screenreader.gesture.EdgeMenus
import io.github.aaron_gh.sandfly.screenreader.gesture.EdgeSwipeTracker.MenuEdge
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureShortcutMapping
import io.github.aaron_gh.sandfly.screenreader.gesture.TwoFingerRotationTracker
import io.github.aaron_gh.sandfly.screenreader.trainer.GestureTrainerHooks
import io.github.aaron_gh.sandfly.screenreader.trainer.TrainerExercises
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.gestures.GestureConfiguration
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_SWIPE_UP
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_TOP_AND_BOTTOM
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_1_FINGER_SWIPE_UP
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_2_FINGER_PINCH
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_2_FINGER_ROTATE_CLOCKWISE
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_2_FINGER_ROTATE_COUNTERCLOCKWISE
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_2_FINGER_SCRUB
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_2_FINGER_SPREAD
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_2_FINGER_SWIPE_DOWN_AND_LEFT
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_2_FINGER_SWIPE_DOWN_AND_RIGHT
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_2_FINGER_SWIPE_LEFT_AND_DOWN
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_2_FINGER_SWIPE_LEFT_AND_UP
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_2_FINGER_SWIPE_RIGHT_AND_DOWN
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_2_FINGER_SWIPE_RIGHT_AND_UP
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_2_FINGER_SWIPE_UP_AND_LEFT
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_2_FINGER_SWIPE_UP_AND_RIGHT
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_3_FINGER_QUADRUPLE_TAP
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_3_FINGER_SPREAD
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_4_FINGER_SINGLE_TAP_BOTTOM
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_4_FINGER_SINGLE_TAP_TOP
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_4_FINGER_PINCH
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_CORNER_BOTTOM_RIGHT_TRIPLE_TAP
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_CORNER_TOP_LEFT_DOUBLE_TAP
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_CORNER_TOP_LEFT_TAP
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_CORNER_TOP_RIGHT_DOUBLE_TAP_AND_HOLD
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_LONG_SWIPE_DOWN_FROM_TOP_RIGHT
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_LONG_SWIPE_UP_FROM_BOTTOM
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_SWIPE_UP_AND_HOLD
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_LONG_SWIPE_RIGHT_FROM_LEFT_BOTTOM
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_DOWN_FROM_TOP_LEFT
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_DOWN_FROM_TOP_RIGHT
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_LEFT_FROM_RIGHT_TOP
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_RIGHT_ALONG_BOTTOM
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_UP_ALONG_LEFT
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_UP_ALONG_RIGHT
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_EDGE_SWIPE_UP_FROM_BOTTOM
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_QUADRUPLE_TAP
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_AND_RIGHT
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_SWIPE_RIGHT_LIFT_SWIPE_UP
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_SWIPE_RIGHT_LIFT_SWIPE_UP_AND_LEFT
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_RIGHT
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_TRIPLE_TAP
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_FAKED_SPLIT_TYPING
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_LEFT
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_UP
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_HOLD_1_FINGER_DOUBLE_TAP
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_HOLD_2_FINGER_DOUBLE_TAP
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_TAP
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_HOLD_2_FINGER_ROTATE_CLOCKWISE
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_HOLD_2_FINGER_ROTATE_COUNTERCLOCKWISE
import io.github.aaron_gh.sandfly.utils.gestures.HoldGestureIds
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_FROM_BOTTOM
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_ALONG_RIGHT
import java.time.Duration
import kotlin.math.cos
import kotlin.math.sin
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

/**
 * Runs the gestures that Backtalk recognizes while the fingers are down, the edge gestures, the
 * two-finger scrub and pinches and spreads, through the monitor, with Android's own
 * TouchInteractionController passing it the touch, as TouchInteractionMonitorTest does. The screen
 * is 320 by 470 pixels at 160 dpi, so a centimeter is 63 pixels: edge gestures start within 31
 * pixels of the edge, and reach their stages 63 and 315 pixels in.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w320dp-h470dp-mdpi")
class TrackedGestureTest {
  /** Records the gestures that reach the service. */
  class RecordingService : SandFlyService() {
    val gestures = mutableListOf<Int>()
    val commands = mutableListOf<String>()
    val stationaryTouches = mutableListOf<Pair<Float, Float>>()
    var mapping: GestureShortcutMapping? = null
    var displayWindows = listOf<AccessibilityWindowInfo>()

    override fun performCommand(value: String): Boolean {
      commands.add(value)
      return true
    }

    override fun getWindowsOnDisplay(displayId: Int): List<AccessibilityWindowInfo> = displayWindows

    override fun onGesture(accessibilityGestureEvent: AccessibilityGestureEvent): Boolean {
      gestures.add(accessibilityGestureEvent.gestureId)
      return true
    }

    override fun onGestureDetectionStarted() {}

    override fun onStationaryContinuedTouch(displayId: Int, x: Float, y: Float, tap: Boolean): Boolean {
      stationaryTouches.add(x to y)
      return true
    }

    override fun getGestureShortcutMapping(): GestureShortcutMapping? = mapping
  }

  private val main = Handler(Looper.getMainLooper())
  private val mainLooper: ShadowLooper = shadowOf(Looper.getMainLooper())
  private lateinit var service: RecordingService
  private lateinit var controller: TouchInteractionController
  private lateinit var monitor: TouchInteractionMonitor
  private var start = 0L
  private var downTime = 0L

  @Before
  fun setUp() {
    service = Robolectric.buildService(RecordingService::class.java).get()
    // TouchInteractionMonitor turns edge gestures off on watches.
    FormFactorUtils.initialize(service)
    service.mapping = GestureShortcutMapping(service)
    controller =
      TouchInteractionController::class
        .java
        .getDeclaredConstructor(
          AccessibilityService::class.java,
          Any::class.java,
          Int::class.javaPrimitiveType,
        )
        .apply { isAccessible = true }
        .newInstance(service, Any(), Display.DEFAULT_DISPLAY)
    val display =
      service.getSystemService(DisplayManager::class.java).getDisplay(Display.DEFAULT_DISPLAY)
    monitor =
      TouchInteractionMonitor(
        display,
        SharedPreferencesUtils.getSharedPreferences(service),
        controller,
        service,
        PrimesController(),
        TouchExplorationModeFailureReporter(object : SandFlyAnalytics {}),
        {},
        {},
      )
    monitor.setMultiFingerGesturesEnabled(true)
    monitor.setTwoFingerPassthroughEnabled(true)
    monitor.setServiceHandlesDoubleTap(true)
    controller.registerCallback(/* executor= */ null, monitor)
    TouchInteractionController::class.java.getDeclaredField("mServiceDetectsGestures").apply {
      isAccessible = true
      setBoolean(controller, true)
    }
    start = SystemClock.uptimeMillis()
  }

  @After
  fun tearDown() {
    monitor.stop()
    controller.unregisterCallback(monitor)
    GestureConfiguration.setSwipesBeforeLift(false)
    GestureConfiguration.setOneFingerTapTimeMs(0)
  }

  private fun callController(name: String, type: Class<*>, argument: Any) {
    TouchInteractionController::class
      .java
      .getDeclaredMethod(name, type)
      .apply { isAccessible = true }
      .invoke(controller, argument)
  }

  private fun stateChangeAt(state: Int, timeMs: Long) {
    main.postAtTime(
      { callController("onStateChanged", Int::class.javaPrimitiveType!!, state) },
      start + timeMs,
    )
  }

  /** The fingers are at [points], as x and y pairs, [timeMs] after the start. */
  private fun touchAt(action: Int, timeMs: Long, vararg points: Float, actionIndex: Int = 0) {
    val eventTime = start + timeMs
    if (action == ACTION_DOWN) {
      downTime = eventTime
    }
    val count = points.size / 2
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
          x = points[i * 2]
          y = points[i * 2 + 1]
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
        downTime,
        eventTime,
        fullAction,
        count,
        properties,
        coords,
        0,
        0,
        1f,
        1f,
        0,
        0,
        0,
        0,
      )
    main.postAtTime({ callController("onMotionEvent", MotionEvent::class.java, event) }, eventTime)
  }

  private fun runUntil(timeMs: Long) {
    mainLooper.idleFor(Duration.ofMillis(start + timeMs - SystemClock.uptimeMillis()))
  }

  /**
   * One finger rests at ([x], [fromY]) for [restMs], moving [driftX] pixels sideways meanwhile,
   * then slides to each y in [toY] in turn, in 8 steps of [stepMs] each, and lifts.
   */
  private fun slide(
    x: Float,
    fromY: Float,
    vararg toY: Float,
    stepMs: Long = 10,
    restMs: Long = 0,
    driftX: Float = 0f,
  ) {
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 0, x, fromY)
    var time = 0L
    var y = fromY
    var currentX = x
    val restSteps = restMs / 10
    while (time + 10 <= restMs) {
      time += 10
      currentX += driftX / restSteps
      touchAt(ACTION_MOVE, time, currentX, y)
    }
    for (target in toY) {
      val steps = 8
      val stepY = (target - y) / steps
      repeat(steps) {
        time += stepMs
        y += stepY
        touchAt(ACTION_MOVE, time, currentX, y)
      }
    }
    time += 10
    touchAt(ACTION_UP, time, currentX, y)
    runUntil(time + 500)
  }

  /**
   * One finger lands at ([fromX], [y]), slides to each x in [toX] in turn, in 8 steps of 10 ms
   * each, and lifts.
   */
  private fun slideSideways(y: Float, fromX: Float, vararg toX: Float) {
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 0, fromX, y)
    var time = 0L
    var x = fromX
    for (target in toX) {
      val stepX = (target - x) / 8
      repeat(8) {
        time += 10
        x += stepX
        touchAt(ACTION_MOVE, time, x, y)
      }
    }
    time += 10
    touchAt(ACTION_UP, time, x, y)
    runUntil(time + 500)
  }

  @Test
  fun swipeUpFromTheBottomEdgeIsTheFirstStage() {
    slide(160f, 465f, 380f)
    assertEquals(listOf(GESTURE_EDGE_SWIPE_UP_FROM_BOTTOM), service.gestures)
  }

  @Test
  fun slowSwipeUpFromTheBottomEdgeKeepsTouchExplorationWaiting() {
    // Reaches the first stage 180 ms after the touch, after touch exploration would start.
    slide(160f, 465f, 380f, stepMs = 30)
    assertEquals(listOf(GESTURE_EDGE_SWIPE_UP_FROM_BOTTOM), service.gestures)
  }

  @Test
  fun driftingSidewaysAtTheEdgeBeforeSlidingIsAnEdgeGesture() {
    // A finger that lands partly off the screen is reported at the edge until enough of it is on.
    slide(160f, 465f, 380f, restMs = 120, driftX = -15f)
    assertEquals(listOf(GESTURE_EDGE_SWIPE_UP_FROM_BOTTOM), service.gestures)
  }

  @Test
  fun restingAtTheEdgeBeforeSlidingIsNotAnEdgeGesture() {
    slide(160f, 465f, 380f, restMs = 250)
    assertEquals(false, service.gestures.contains(GESTURE_EDGE_SWIPE_UP_FROM_BOTTOM))
  }

  @Test
  fun longSwipeUpFromTheBottomEdgeIsTheSecondStage() {
    slide(160f, 465f, 130f)
    assertEquals(listOf(GESTURE_EDGE_LONG_SWIPE_UP_FROM_BOTTOM), service.gestures)
  }

  @Test
  fun slidingBackToTheSecondStageAndLiftingIsTheFirstStage() {
    slide(160f, 465f, 130f, 380f)
    assertEquals(listOf(GESTURE_EDGE_SWIPE_UP_FROM_BOTTOM), service.gestures)
  }

  @Test
  fun slidingBackToTheEdgeCancels() {
    slide(160f, 465f, 380f, 462f)
    assertEquals(listOf<Int>(), service.gestures)
  }

  @Test
  fun swipeDownFromTheTopIsBySide() {
    slide(60f, 5f, 90f)
    slide(260f, 5f, 90f)
    assertEquals(
      listOf(GESTURE_EDGE_SWIPE_DOWN_FROM_TOP_LEFT, GESTURE_EDGE_SWIPE_DOWN_FROM_TOP_RIGHT),
      service.gestures,
    )
  }

  @Test
  fun longSwipeDownFromTheTopIsTheSecondStage() {
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_edge_top_right_long_down_key)
    slide(260f, 5f, 90f, 360f)
    assertEquals(listOf(GESTURE_EDGE_LONG_SWIPE_DOWN_FROM_TOP_RIGHT), service.gestures)
  }

  @Test
  fun swipeDownFromTheTopIsTheFirstStageWhenTheLongSwipePassesThrough() {
    assign(
      R.string.shortcut_value_pass_through_next_gesture,
      R.string.pref_shortcut_edge_top_right_long_down_key,
    )
    slide(260f, 5f, 90f)
    slide(260f, 5f, 200f)
    assertEquals(
      listOf(GESTURE_EDGE_SWIPE_DOWN_FROM_TOP_RIGHT, GESTURE_EDGE_SWIPE_DOWN_FROM_TOP_RIGHT),
      service.gestures,
    )
  }

  @Test
  fun swipeInFromASideEdgeIsByHalf() {
    assign(
      R.string.shortcut_value_home,
      R.string.pref_shortcut_edge_right_top_left_key,
      R.string.pref_shortcut_edge_left_bottom_long_right_key,
    )
    slideSideways(100f, 315f, 230f)
    slideSideways(400f, 5f, 90f, 330f)
    assertEquals(
      listOf(GESTURE_EDGE_SWIPE_LEFT_FROM_RIGHT_TOP, GESTURE_EDGE_LONG_SWIPE_RIGHT_FROM_LEFT_BOTTOM),
      service.gestures,
    )
  }

  @Test
  fun swipeFromAnEdgeWhoseSwipeDoesNothingIsAnOrdinarySwipe() {
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_edge_left_bottom_long_right_key)
    slideSideways(400f, 5f, 90f, 200f)
    slideSideways(400f, 5f, 90f, 330f)
    assertEquals(
      listOf(GESTURE_SWIPE_RIGHT, GESTURE_EDGE_LONG_SWIPE_RIGHT_FROM_LEFT_BOTTOM),
      service.gestures,
    )
  }

  @Test
  fun longSwipeFromAnEdgeRunsInAnAppThatGivesItACommand() {
    val prefs = SharedPreferencesUtils.getSharedPreferences(service)
    AppGestures.write(
      prefs,
      mapOf(
        "com.example.videos" to
          AppGestures.App(
            "Videos",
            mapOf(
              service.getString(R.string.pref_shortcut_edge_left_bottom_long_right_key) to
                service.getString(R.string.shortcut_value_swipe_up_on_screen),
              service.getString(R.string.pref_shortcut_edge_bottom_long_up_key) to
                service.getString(R.string.shortcut_value_swipe_down_on_screen),
            ),
          )
      ),
    )
    AppGestures.load(prefs)
    AppGestures.onWindowShown("com.example.videos")
    GestureConfiguration.setSwipesBeforeLift(true)
    try {
      slideSideways(400f, 5f, 90f, 330f)
      slide(160f, 465f, 130f)
      assertEquals(
        listOf(GESTURE_EDGE_LONG_SWIPE_RIGHT_FROM_LEFT_BOTTOM, GESTURE_EDGE_LONG_SWIPE_UP_FROM_BOTTOM),
        service.gestures,
      )
    } finally {
      prefs.edit().remove(AppGestures.KEY).commit()
      AppGestures.load(prefs)
      AppGestures.onWindowShown(null)
    }
  }

  /** One finger swipes up 120 pixels in 80 ms, stays there for [restMs], and lifts. */
  private fun swipeUpAndRest(restMs: Long) {
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 0, 160f, 400f)
    var time = 0L
    var y = 400f
    repeat(8) {
      time += 10
      y -= 15f
      touchAt(ACTION_MOVE, time, 160f, y)
    }
    while (time < 80 + restMs) {
      time += 20
      touchAt(ACTION_MOVE, time, 160f, y)
    }
    time += 10
    touchAt(ACTION_UP, time, 160f, y)
    stateChangeAt(STATE_CLEAR, time + 5)
    runUntil(time + 500)
  }

  @Test
  fun swipeAndHoldIsItsGestureWhenAssigned() {
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_up_and_hold_key)
    swipeUpAndRest(400)
    assertEquals(listOf(GESTURE_SWIPE_UP_AND_HOLD), service.gestures)
  }

  @Test
  fun swipeAndHoldRunsInAnAppThatGivesItACommand() {
    val prefs = SharedPreferencesUtils.getSharedPreferences(service)
    AppGestures.write(
      prefs,
      mapOf(
        "com.example.videos" to
          AppGestures.App(
            "Videos",
            mapOf(
              service.getString(R.string.pref_shortcut_up_and_hold_key) to
                service.getString(R.string.shortcut_value_swipe_up_on_screen)
            ),
          )
      ),
    )
    AppGestures.load(prefs)
    AppGestures.onWindowShown("com.example.videos")
    GestureConfiguration.setSwipesBeforeLift(true)
    try {
      swipeUpAndRest(400)
      assertEquals(listOf(GESTURE_SWIPE_UP_AND_HOLD), service.gestures)
    } finally {
      prefs.edit().remove(AppGestures.KEY).commit()
      AppGestures.load(prefs)
      AppGestures.onWindowShown(null)
    }
  }

  @Test
  fun swipeAlongAnEdgeIsAnEdgeGesture() {
    assign(
      R.string.shortcut_value_home,
      R.string.pref_shortcut_edge_along_left_up_key,
      R.string.pref_shortcut_edge_along_bottom_right_key,
    )
    slide(5f, 300f, 200f)
    slideSideways(465f, 100f, 200f)
    assertEquals(
      listOf(GESTURE_EDGE_SWIPE_UP_ALONG_LEFT, GESTURE_EDGE_SWIPE_RIGHT_ALONG_BOTTOM),
      service.gestures,
    )
  }

  @Test
  fun swipeAlongAnUnassignedEdgeIsAnOrdinarySwipe() {
    slide(5f, 300f, 150f)
    assertEquals(listOf(GESTURE_SWIPE_UP), service.gestures)
  }

  @Test
  fun swipeUpTheLeftEdgeScrollsTheAppWhenTheLeftEdgeScrolls() {
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_edge_along_left_up_key)
    SharedPreferencesUtils.getSharedPreferences(service)
      .edit()
      .putBoolean(service.getString(R.string.pref_edge_scroll_left_key), true)
      .commit()
    slide(5f, 300f, 200f)
    assertEquals(true, requestedDelegating())
    assertEquals(listOf<Int>(), service.gestures)
  }

  @Test
  fun swipeUpTheRightEdgeIsItsGestureWhenOnlyTheLeftEdgeScrolls() {
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_edge_along_right_up_key)
    SharedPreferencesUtils.getSharedPreferences(service)
      .edit()
      .putBoolean(service.getString(R.string.pref_edge_scroll_left_key), true)
      .commit()
    slide(315f, 300f, 200f)
    assertEquals(false, requestedDelegating())
    assertEquals(listOf(GESTURE_EDGE_SWIPE_UP_ALONG_RIGHT), service.gestures)
  }

  @Test
  fun swipeUpFromTheBottomLeftCornerIsFromTheBottomEdge() {
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_edge_along_left_up_key)
    slide(5f, 465f, 380f)
    assertEquals(listOf(GESTURE_EDGE_SWIPE_UP_FROM_BOTTOM), service.gestures)
  }

  @Test
  fun swipeRightFromAnUnassignedSideEdgeIsAnOrdinarySwipe() {
    slideSideways(400f, 5f, 90f, 200f)
    assertEquals(listOf(GESTURE_SWIPE_RIGHT), service.gestures)
  }

  @Test
  fun longSwipeDownFromTheTopIsTheFirstStageWhenTheLongSwipeDoesNothing() {
    slide(60f, 5f, 90f, 360f)
    assertEquals(listOf(GESTURE_EDGE_SWIPE_DOWN_FROM_TOP_LEFT), service.gestures)
  }

  @Test
  fun swipeUpAwayFromTheEdgeIsAnOrdinarySwipe() {
    slide(160f, 400f, 300f)
    assertEquals(listOf(GESTURE_SWIPE_UP), service.gestures)
  }

  @Test
  fun unassignedEdgeLeavesAnOrdinarySwipe() {
    val unassigned = service.getString(R.string.shortcut_value_unassigned)
    SharedPreferencesUtils.getSharedPreferences(service)
      .edit()
      .putString(service.getString(R.string.pref_shortcut_edge_bottom_up_key), unassigned)
      .putString(service.getString(R.string.pref_shortcut_edge_bottom_long_up_key), unassigned)
      .commit()
    service.mapping = GestureShortcutMapping(service)
    slide(160f, 465f, 380f)
    assertEquals(listOf(GESTURE_SWIPE_UP), service.gestures)
  }

  /** Makes the left edge a menu of [commands], or only gives it them while [on] is false. */
  private fun leftEdgeMenu(vararg commands: Int, on: Boolean = true) {
    val prefs = SharedPreferencesUtils.getSharedPreferences(service)
    EdgeMenus.setItems(prefs, MenuEdge.LEFT, commands.map { service.getString(it) })
    prefs.edit().putBoolean(EdgeMenus.switchKey(MenuEdge.LEFT), on).commit()
  }

  @Test
  fun slidingAlongAMenuEdgeRunsTheItemTheFingerLiftsOn() {
    // Home is the top half of the edge and Back the bottom half.
    leftEdgeMenu(R.string.shortcut_value_home, R.string.shortcut_value_back)
    slide(5f, 100f, 300f)
    slide(5f, 400f, 150f)
    assertEquals(
      listOf(service.getString(R.string.shortcut_value_back), service.getString(R.string.shortcut_value_home)),
      service.commands,
    )
    assertEquals(listOf<Int>(), service.gestures)
  }

  @Test
  fun slidingInFromAHorizontalMenuEdgeRunsTheItemTheFingerLiftsOn() {
    // Home is the left half of the width beyond the first click and Back the right half.
    leftEdgeMenu(R.string.shortcut_value_home, R.string.shortcut_value_back)
    SharedPreferencesUtils.getSharedPreferences(service)
      .edit()
      .putBoolean(EdgeMenus.horizontalKey(MenuEdge.LEFT), true)
      .commit()
    slideSideways(200f, 5f, 300f)
    slideSideways(200f, 5f, 120f)
    assertEquals(
      listOf(service.getString(R.string.shortcut_value_back), service.getString(R.string.shortcut_value_home)),
      service.commands,
    )
    assertEquals(listOf<Int>(), service.gestures)
  }

  @Test
  fun practiceMenuOfAnEdgeWithoutCommandsGoesAlongItWithSlideInOn() {
    // The edge is a menu that slides in from the edge, but it has no commands, so the trainer
    // practises it with its sample menu, which goes along the edge as the trainer describes it.
    leftEdgeMenu()
    SharedPreferencesUtils.getSharedPreferences(service)
      .edit()
      .putBoolean(EdgeMenus.horizontalKey(MenuEdge.LEFT), true)
      .commit()
    val choices = ArrayList<Int>()
    GestureTrainerHooks.listener =
      object : GestureTrainerHooks.Listener {
        override val practisedGestureId = TrainerExercises.MENU_GESTURE_ID

        override fun onTouch(event: MotionEvent) {}

        override fun onGesture(gestureId: Int): Boolean = true

        override fun practiceMenuItems(edge: MenuEdge): List<String> = listOf("Option 1", "Option 2")

        override fun onEdgeMenuChoice(edge: MenuEdge, item: Int) {
          choices += item
        }
      }
    try {
      // The second option along the edge; a menu across the screen would give the first.
      slide(5f, 100f, 300f)
      slideSideways(200f, 5f, 120f)
    } finally {
      GestureTrainerHooks.listener = null
    }
    assertEquals(listOf(1), choices)
  }

  @Test
  fun menuEdgeWhoseSwitchIsOffIsAnOrdinarySwipe() {
    leftEdgeMenu(R.string.shortcut_value_home, on = false)
    slide(5f, 300f, 150f)
    assertEquals(listOf(GESTURE_SWIPE_UP), service.gestures)
    assertEquals(listOf<String>(), service.commands)
  }

  @Test
  fun menuEdgeOnTheKeyboardIsAnOrdinarySwipe() {
    service.displayWindows =
      listOf(
        window(AccessibilityWindowInfo.TYPE_INPUT_METHOD, Rect(0, 200, 320, 470)),
        window(AccessibilityWindowInfo.TYPE_APPLICATION, Rect(0, 0, 320, 470)),
      )
    leftEdgeMenu(R.string.shortcut_value_home)
    slide(5f, 430f, 280f)
    assertEquals(listOf(GESTURE_SWIPE_UP), service.gestures)
    assertEquals(listOf<String>(), service.commands)
  }

  /**
   * Makes the left edge a menu of Home and a submenu of [commands], which opens on the right edge
   * while [otherEdge] is true.
   */
  private fun leftEdgeMenuWithSubmenu(vararg commands: Int, otherEdge: Boolean = false) {
    leftEdgeMenu(R.string.shortcut_value_home)
    val prefs = SharedPreferencesUtils.getSharedPreferences(service)
    val unassigned = service.getString(R.string.shortcut_value_unassigned)
    val id = EdgeMenus.addSubmenu(prefs, EdgeMenus.listName(MenuEdge.LEFT), "Navigation", unassigned)!!
    EdgeMenus.setItems(prefs, EdgeMenus.submenuList(id), commands.map { service.getString(it) })
    prefs.edit().putBoolean(EdgeMenus.otherEdgeKey(id), otherEdge).commit()
  }

  @Test
  fun submenuOpensOnTheSameEdgeAndClosesAfterItsCommand() {
    // Home is the top half of the edge and the submenu the bottom half; in the submenu, Back is
    // the top half and Overview the bottom half.
    leftEdgeMenuWithSubmenu(R.string.shortcut_value_back, R.string.shortcut_value_overview)
    slide(5f, 100f, 400f)
    assertEquals(listOf<String>(), service.commands)
    slide(5f, 400f, 150f)
    slide(5f, 400f, 150f)
    assertEquals(
      listOf(service.getString(R.string.shortcut_value_back), service.getString(R.string.shortcut_value_home)),
      service.commands,
    )
    assertEquals(listOf<Int>(), service.gestures)
  }

  @Test
  fun submenuOpensOnTheOtherEdge() {
    leftEdgeMenuWithSubmenu(R.string.shortcut_value_back, R.string.shortcut_value_overview, otherEdge = true)
    slide(5f, 100f, 400f)
    // The right edge is no menu of its own, and shows the submenu.
    slide(315f, 100f, 400f)
    // The left edge still shows its own menu.
    slide(5f, 400f, 150f)
    assertEquals(
      listOf(service.getString(R.string.shortcut_value_overview), service.getString(R.string.shortcut_value_home)),
      service.commands,
    )
  }

  @Test
  fun liftingAwayFromASubmenuGoesBackToTheMenuBefore() {
    leftEdgeMenuWithSubmenu(R.string.shortcut_value_back, R.string.shortcut_value_overview)
    slide(5f, 100f, 400f)
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 0, 5f, 100f)
    touchAt(ACTION_MOVE, 10, 5f, 130f)
    touchAt(ACTION_MOVE, 20, 5f, 170f)
    touchAt(ACTION_MOVE, 30, 60f, 170f)
    touchAt(ACTION_MOVE, 40, 120f, 170f)
    touchAt(ACTION_MOVE, 50, 160f, 170f)
    touchAt(ACTION_UP, 60, 160f, 170f)
    runUntil(560)
    slide(5f, 400f, 150f)
    assertEquals(listOf(service.getString(R.string.shortcut_value_home)), service.commands)
  }

  @Test
  fun anotherTouchClosesTheOpenSubmenu() {
    leftEdgeMenuWithSubmenu(R.string.shortcut_value_back, R.string.shortcut_value_overview)
    slide(5f, 100f, 400f)
    slide(160f, 400f, 150f)
    slide(5f, 400f, 150f)
    assertEquals(listOf(service.getString(R.string.shortcut_value_home)), service.commands)
  }

  @Test
  fun emptySubmenuIsLeftOutOfTheMenu() {
    // With the submenu left out, Home is the whole edge.
    leftEdgeMenuWithSubmenu()
    slide(5f, 100f, 400f)
    assertEquals(listOf(service.getString(R.string.shortcut_value_home)), service.commands)
  }

  /** Makes [edge] a menu of [commands], going in from the edge while [slidesIn] is true. */
  private fun edgeMenu(edge: MenuEdge, vararg commands: Int, slidesIn: Boolean = false) {
    val prefs = SharedPreferencesUtils.getSharedPreferences(service)
    EdgeMenus.setItems(prefs, edge, commands.map { service.getString(it) })
    prefs
      .edit()
      .putBoolean(EdgeMenus.switchKey(edge), true)
      .putBoolean(EdgeMenus.horizontalKey(edge), slidesIn)
      .commit()
  }

  @Test
  fun slidingAlongTheBottomMenuEdgeRunsTheItemTheFingerLiftsOn() {
    // Home is the left half of the edge and Back the right half.
    edgeMenu(MenuEdge.BOTTOM, R.string.shortcut_value_home, R.string.shortcut_value_back)
    slideSideways(465f, 100f, 300f)
    slideSideways(465f, 200f, 40f)
    assertEquals(
      listOf(service.getString(R.string.shortcut_value_back), service.getString(R.string.shortcut_value_home)),
      service.commands,
    )
    assertEquals(listOf<Int>(), service.gestures)
  }

  @Test
  fun slidingAlongTheTopMenuEdgeStartsFromACorner() {
    edgeMenu(MenuEdge.TOP, R.string.shortcut_value_home, R.string.shortcut_value_back)
    slideSideways(5f, 5f, 300f)
    assertEquals(listOf(service.getString(R.string.shortcut_value_back)), service.commands)
  }

  @Test
  fun slidingDownFromATopMenuThatGoesInRunsTheItemTheFingerLiftsOn() {
    // Home is the upper half of the height beyond the first click and Back the lower half.
    edgeMenu(MenuEdge.TOP, R.string.shortcut_value_home, R.string.shortcut_value_back, slidesIn = true)
    slide(160f, 5f, 420f)
    slide(160f, 5f, 120f)
    assertEquals(
      listOf(service.getString(R.string.shortcut_value_back), service.getString(R.string.shortcut_value_home)),
      service.commands,
    )
    assertEquals(listOf<Int>(), service.gestures)
  }

  @Test
  fun bottomMenuThatGoesInReplacesTheSwipeUpFromTheBottom() {
    edgeMenu(MenuEdge.BOTTOM, R.string.shortcut_value_back, slidesIn = true)
    slide(160f, 465f, 380f)
    assertEquals(listOf(service.getString(R.string.shortcut_value_back)), service.commands)
    assertEquals(listOf<Int>(), service.gestures)
  }

  @Test
  fun bottomSubmenuOpensOnTheTopEdge() {
    edgeMenu(MenuEdge.BOTTOM, R.string.shortcut_value_home)
    val prefs = SharedPreferencesUtils.getSharedPreferences(service)
    val unassigned = service.getString(R.string.shortcut_value_unassigned)
    val id = EdgeMenus.addSubmenu(prefs, EdgeMenus.listName(MenuEdge.BOTTOM), "Navigation", unassigned)!!
    EdgeMenus.setItems(
      prefs,
      EdgeMenus.submenuList(id),
      listOf(service.getString(R.string.shortcut_value_back), service.getString(R.string.shortcut_value_overview)),
    )
    prefs.edit().putBoolean(EdgeMenus.otherEdgeKey(id), true).commit()
    // The submenu is the right half of the bottom edge; on the top edge, Overview is the right half.
    slideSideways(465f, 100f, 300f)
    slideSideways(5f, 100f, 300f)
    assertEquals(listOf(service.getString(R.string.shortcut_value_overview)), service.commands)
  }

  @Test
  fun leavingAMenuEdgeAndLiftingRunsNothing() {
    leftEdgeMenu(R.string.shortcut_value_home)
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 0, 5f, 100f)
    touchAt(ACTION_MOVE, 10, 5f, 130f)
    touchAt(ACTION_MOVE, 20, 5f, 170f)
    touchAt(ACTION_MOVE, 30, 60f, 170f)
    touchAt(ACTION_MOVE, 40, 120f, 170f)
    touchAt(ACTION_MOVE, 50, 160f, 170f)
    touchAt(ACTION_UP, 60, 160f, 170f)
    runUntil(560)
    assertEquals(listOf<String>(), service.commands)
    assertEquals(listOf<Int>(), service.gestures)
  }

  /** A window of [type] at [bounds], as Android describes it. */
  private fun window(type: Int, bounds: Rect): AccessibilityWindowInfo {
    val window = AccessibilityWindowInfo.obtain()
    AccessibilityWindowInfo::class
      .java
      .getDeclaredMethod("setType", Int::class.javaPrimitiveType)
      .invoke(window, type)
    AccessibilityWindowInfo::class
      .java
      .getDeclaredMethod("setRegionInScreen", Region::class.java)
      .invoke(window, Region(bounds))
    return window
  }

  /**
   * Two fingers 60 pixels apart move to each x in [xs] in turn, 8 steps of 10 ms each. If
   * [draggingAtMs] is set, the system passes the touch to the app as a drag then, as it does soon
   * after Backtalk asks it to.
   */
  private fun twoFingerMove(vararg xs: Float, draggingAtMs: Long? = null) {
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    draggingAtMs?.let { stateChangeAt(STATE_DRAGGING, it) }
    var x = xs[0]
    val y = 200f
    touchAt(ACTION_DOWN, 0, x, y)
    touchAt(ACTION_POINTER_DOWN, 5, x, y, x, y + 60f, actionIndex = 1)
    var time = 5L
    for (target in xs.drop(1)) {
      val stepX = (target - x) / 8
      repeat(8) {
        time += 10
        x += stepX
        touchAt(ACTION_MOVE, time, x, y, x, y + 60f)
      }
    }
    time += 10
    touchAt(ACTION_POINTER_UP, time, x, y, x, y + 60f, actionIndex = 1)
    touchAt(ACTION_UP, time + 5, x, y)
    runUntil(time + 500)
  }

  @Test
  fun oneWayAndBackIsAScrub() {
    twoFingerMove(100f, 200f, 100f, draggingAtMs = 40)
    assertEquals(listOf(GESTURE_2_FINGER_SCRUB), service.gestures)
  }

  @Test
  fun sidewaysTwoFingerSwipeScrollsTheApp() {
    twoFingerMove(100f, 220f)
    assertEquals(true, requestedDragging())
    assertEquals(false, service.gestures.contains(GESTURE_2_FINGER_SCRUB))
  }

  @Test
  fun twoFingerSwipeIsAGestureWhileSandFlyHandlesThem() {
    monitor.setTwoFingerPassthroughEnabled(false)
    twoFingerMove(100f, 300f)
    assertEquals(false, requestedDragging())
    assertEquals(listOf(AccessibilityService.GESTURE_2_FINGER_SWIPE_RIGHT), service.gestures)
  }

  /** Two fingers 200 px apart turn clockwise by [degrees] around their middle. */
  private fun twoFingerTurn(degrees: Double): Long {
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    val cx = 160f
    val cy = 300f
    val r = 100.0
    fun points(angle: Double): FloatArray {
      val a = Math.toRadians(angle)
      return floatArrayOf(
        (cx - r * Math.sin(a)).toFloat(),
        (cy - r * Math.cos(a)).toFloat(),
        (cx + r * Math.sin(a)).toFloat(),
        (cy + r * Math.cos(a)).toFloat(),
      )
    }
    val start = points(0.0)
    touchAt(ACTION_DOWN, 0, start[0], start[1])
    touchAt(ACTION_POINTER_DOWN, 5, *start, actionIndex = 1)
    var time = 5L
    val steps = 20
    for (step in 1..steps) {
      time += 15
      touchAt(ACTION_MOVE, time, *points(-degrees * step / steps))
    }
    val end = points(-degrees)
    time += 10
    touchAt(ACTION_POINTER_UP, time, *end, actionIndex = 1)
    val lift = time + 5
    touchAt(ACTION_UP, lift, end[0], end[1])
    return lift
  }

  @Test
  fun rotationWorksWhileSandFlyHandlesTwoFingerSwipes() {
    monitor.setTwoFingerPassthroughEnabled(false)
    runUntil(twoFingerTurn(60.0) + 500)
    assertEquals(true, service.gestures.isNotEmpty())
    assertEquals(
      true,
      service.gestures.all {
        it == GESTURE_2_FINGER_ROTATE_CLOCKWISE || it == GESTURE_2_FINGER_ROTATE_COUNTERCLOCKWISE
      },
    )
  }

  @Test
  fun touchAfterRotationIsExploredWhileAndroidContinuesTheInteraction() {
    val down = twoFingerTurn(45.0) + 130
    touchAt(ACTION_DOWN, down, 155f, 245f)
    runUntil(down + 150)

    assertEquals(true, service.gestures.isNotEmpty())
    assertEquals(listOf(155f to 245f), service.stationaryTouches)
    assertEquals(false, requestedState(STATE_TOUCH_EXPLORING))

    touchAt(ACTION_MOVE, down + 165, 160f, 250f)
    runUntil(down + 210)

    assertEquals(true, requestedState(STATE_TOUCH_EXPLORING))
    assertEquals(listOf(155f to 245f), service.stationaryTouches)
  }

  /** Four fingers tap together at [y]. */
  private fun fourFingerTap(y: Float) = fourFingerTap(floatArrayOf(y, y, y, y))

  /** Four fingers tap, the first at [ys][0] and the others at the rest of [ys], and lift last first. */
  private fun fourFingerTap(ys: FloatArray) {
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    val xs = floatArrayOf(60f, 100f, 140f, 180f)
    fun points(count: Int) = (0 until count).flatMap { listOf(xs[it], ys[it]) }.toFloatArray()
    touchAt(ACTION_DOWN, 0, *points(1))
    for (i in 1..3) {
      touchAt(ACTION_POINTER_DOWN, i * 5L, *points(i + 1), actionIndex = i)
    }
    for (i in 3 downTo 1) {
      touchAt(ACTION_POINTER_UP, 60L + (3 - i) * 5L, *points(i + 1), actionIndex = i)
    }
    touchAt(ACTION_UP, 80, *points(1))
    runUntil(600)
  }

  @Test
  fun fourFingerTapOnTopHalfIsItsOwnGestureWhenAssigned() {
    assign(R.string.shortcut_value_first_in_screen, R.string.pref_shortcut_4finger_1tap_top_key)
    fourFingerTap(40f)
    assertEquals(listOf(GESTURE_4_FINGER_SINGLE_TAP_TOP), service.gestures)
  }

  @Test
  fun fourFingerTapOnBottomHalfIsItsOwnGestureWhenAssigned() {
    assign(R.string.shortcut_value_last_in_screen, R.string.pref_shortcut_4finger_1tap_bottom_key)
    fourFingerTap(service.resources.displayMetrics.heightPixels - 40f)
    assertEquals(listOf(GESTURE_4_FINGER_SINGLE_TAP_BOTTOM), service.gestures)
  }

  @Test
  fun fourFingerTapWithFingersInBothHalvesIsTheFourFingerTap() {
    assign(R.string.shortcut_value_first_in_screen, R.string.pref_shortcut_4finger_1tap_top_key)
    assign(R.string.shortcut_value_last_in_screen, R.string.pref_shortcut_4finger_1tap_bottom_key)
    val height = service.resources.displayMetrics.heightPixels.toFloat()
    // The first finger, the last to lift, is in the top half, and the middle of the fingers too.
    fourFingerTap(floatArrayOf(40f, 60f, 80f, height - 40f))
    assertEquals(listOf(AccessibilityService.GESTURE_4_FINGER_SINGLE_TAP), service.gestures)
  }

  @Test
  fun fourFingerTapStaysOneGestureInDiagnosisMode() {
    SharedPreferencesUtils.getSharedPreferences(service)
      .edit()
      .putBoolean(service.getString(R.string.pref_diagnosis_mode_key), true)
      .commit()
    assign(R.string.shortcut_value_first_in_screen, R.string.pref_shortcut_4finger_1tap_top_key)
    fourFingerTap(40f)
    assertEquals(listOf(AccessibilityService.GESTURE_4_FINGER_SINGLE_TAP), service.gestures)
  }

  @Test
  fun fourFingerTapStaysOneGestureWhenItsHalfIsUnassigned() {
    assign(R.string.shortcut_value_first_in_screen, R.string.pref_shortcut_4finger_1tap_top_key)
    fourFingerTap(service.resources.displayMetrics.heightPixels - 40f)
    assertEquals(listOf(AccessibilityService.GESTURE_4_FINGER_SINGLE_TAP), service.gestures)
  }

  /** Two fingers at [firstY] and [secondY] double-tap, and the triple taps wait no more. */
  private fun twoFingerDoubleTapAt(firstY: Float, secondY: Float) {
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    for (downMs in longArrayOf(0, 150)) {
      touchAt(ACTION_DOWN, downMs, 100f, firstY)
      touchAt(ACTION_POINTER_DOWN, downMs + 5, 100f, firstY, 200f, secondY, actionIndex = 1)
      touchAt(ACTION_POINTER_UP, downMs + 60, 100f, firstY, 200f, secondY, actionIndex = 1)
      touchAt(ACTION_UP, downMs + 80, 100f, firstY)
    }
    runUntil(1300)
  }

  @Test
  fun twoFingerDoubleTapAtTopAndBottomIsItsOwnGestureWhenAssigned() {
    assign(
      R.string.shortcut_value_braille_keyboard,
      R.string.pref_shortcut_2finger_2tap_top_bottom_key,
    )
    // The screen is 470 pixels high: the top third ends at 156 and the bottom third starts at 313.
    twoFingerDoubleTapAt(80f, 400f)
    assertEquals(
      listOf(GESTURE_2_FINGER_DOUBLE_TAP_TOP_AND_BOTTOM),
      service.gestures,
    )
  }

  @Test
  fun twoFingerDoubleTapWithAFingerInTheMiddleStaysTheDoubleTap() {
    assign(
      R.string.shortcut_value_braille_keyboard,
      R.string.pref_shortcut_2finger_2tap_top_bottom_key,
    )
    twoFingerDoubleTapAt(80f, 240f)
    assertEquals(listOf(AccessibilityService.GESTURE_2_FINGER_DOUBLE_TAP), service.gestures)
  }

  @Test
  fun twoFingerDoubleTapAtTopAndBottomStaysTheDoubleTapWhileUnassigned() {
    twoFingerDoubleTapAt(80f, 400f)
    assertEquals(listOf(AccessibilityService.GESTURE_2_FINGER_DOUBLE_TAP), service.gestures)
  }

  /**
   * [fingers] fingers tap together [taps] times, 150 ms apart, and returns when the last finger
   * lifts.
   */
  private fun multiFingerTaps(fingers: Int, taps: Int): Long {
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    val xs = floatArrayOf(60f, 100f, 140f, 180f)
    val y = 200f
    fun points(count: Int) = (0 until count).flatMap { listOf(xs[it], y) }.toFloatArray()
    var upMs = 0L
    repeat(taps) { tap ->
      val downMs = tap * 150L
      touchAt(ACTION_DOWN, downMs, *points(1))
      for (i in 1 until fingers) {
        touchAt(ACTION_POINTER_DOWN, downMs + i * 5L, *points(i + 1), actionIndex = i)
      }
      for (i in fingers - 1 downTo 1) {
        touchAt(
          ACTION_POINTER_UP,
          downMs + 60L + (fingers - 1 - i) * 5L,
          *points(i + 1),
          actionIndex = i,
        )
      }
      upMs = downMs + 80L
      touchAt(ACTION_UP, upMs, *points(1))
    }
    return upMs
  }

  @Test
  fun threeFingerQuadrupleTapRunsAtItsLastTap() {
    val upMs = multiFingerTaps(fingers = 3, taps = 4)
    runUntil(upMs + 20)
    assertEquals(listOf(GESTURE_3_FINGER_QUADRUPLE_TAP), service.gestures)
  }

  @Test
  fun twoFingerDoubleTapWaitsForATripleTapThatHasACommand() {
    val upMs = multiFingerTaps(fingers = 2, taps = 2)
    runUntil(upMs + 20)
    assertEquals(listOf<Int>(), service.gestures)
    runUntil(upMs + 1000)
    assertEquals(listOf(AccessibilityService.GESTURE_2_FINGER_DOUBLE_TAP), service.gestures)
  }

  @Test
  fun twoFingerDoubleTapRunsAtItsLastTapWhenTheTripleTapsHaveNoCommand() {
    assign(
      R.string.shortcut_value_unassigned,
      R.string.pref_shortcut_2finger_3tap_key,
      R.string.pref_shortcut_2finger_3tap_hold_key,
    )
    val upMs = multiFingerTaps(fingers = 2, taps = 2)
    runUntil(upMs + 20)
    assertEquals(listOf(AccessibilityService.GESTURE_2_FINGER_DOUBLE_TAP), service.gestures)
  }

  /** Two fingers land [downMs] after the start at y 400, move 200 pixels up and lift. */
  private fun twoFingerSwipeUpAt(downMs: Long): Long {
    val xs = floatArrayOf(60f, 100f)
    var y = 400f
    touchAt(ACTION_DOWN, downMs, xs[0], y)
    touchAt(ACTION_POINTER_DOWN, downMs + 5, xs[0], y, xs[1], y, actionIndex = 1)
    var time = downMs + 5
    repeat(10) {
      time += 10
      y -= 20f
      touchAt(ACTION_MOVE, time, xs[0], y, xs[1], y)
    }
    touchAt(ACTION_POINTER_UP, time + 5, xs[0], y, xs[1], y, actionIndex = 1)
    touchAt(ACTION_UP, time + 10, xs[0], y)
    return time + 10
  }

  @Test
  fun twoFingerDoubleTapThenSwipeUpIsItsGestureWhenAssigned() {
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_2finger_2tap_swipe_up_key)
    val upMs = twoFingerSwipeUpAt(multiFingerTaps(fingers = 2, taps = 2) + 100)
    runUntil(upMs + 20)
    assertEquals(listOf(GESTURE_2_FINGER_DOUBLE_TAP_SWIPE_UP), service.gestures)
    assertEquals(false, requestedDragging())
    assertEquals(false, requestedDelegating())
  }

  @Test
  fun twoFingerDoubleTapThenSwipeUpIsNothingWhenUnassigned() {
    val upMs = twoFingerSwipeUpAt(multiFingerTaps(fingers = 2, taps = 2) + 100)
    runUntil(upMs + 1000)
    assertEquals(false, service.gestures.contains(GESTURE_2_FINGER_DOUBLE_TAP_SWIPE_UP))
  }

  /** One finger lands [downMs] after the start at (160, 400), moves 200 pixels up and lifts. */
  private fun oneFingerSwipeUpAt(downMs: Long): Long {
    var y = 400f
    touchAt(ACTION_DOWN, downMs, 160f, y)
    var time = downMs
    repeat(10) {
      time += 10
      y -= 20f
      touchAt(ACTION_MOVE, time, 160f, y)
    }
    touchAt(ACTION_UP, time + 10, 160f, y)
    return time + 10
  }

  @Test
  fun twoFingerTapThenOneFingerSwipeUpIsItsGestureWhenAssigned() {
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_2finger_1tap_1finger_swipe_up_key)
    val upMs = oneFingerSwipeUpAt(multiFingerTaps(fingers = 2, taps = 1) + 100)
    runUntil(upMs + 1000)
    // Not also the two-finger tap, which pauses speech by default, or a one-finger swipe.
    assertEquals(listOf(GESTURE_2_FINGER_SINGLE_TAP_1_FINGER_SWIPE_UP), service.gestures)
    assertEquals(false, requestedState(STATE_TOUCH_EXPLORING))
    assertEquals(false, requestedDelegating())
  }

  @Test
  fun twoFingerTapThenOneFingerSwipeUpIsNothingWhenUnassigned() {
    val upMs = oneFingerSwipeUpAt(multiFingerTaps(fingers = 2, taps = 1) + 100)
    runUntil(upMs + 1000)
    assertEquals(false, service.gestures.contains(GESTURE_2_FINGER_SINGLE_TAP_1_FINGER_SWIPE_UP))
  }

  /**
   * One finger lands at ([x], [y]) [downMs] after the start, moves by each pair of pixel offsets in
   * [moves] in turn, in 8 steps of 10 ms each, and lifts, and the interaction ends. Returns when it
   * lifted.
   */
  private fun oneFingerStroke(downMs: Long, x: Float, y: Float, vararg moves: Float): Long {
    stateChangeAt(STATE_TOUCH_INTERACTING, downMs)
    touchAt(ACTION_DOWN, downMs, x, y)
    var time = downMs
    var currentX = x
    var currentY = y
    for (i in moves.indices step 2) {
      repeat(8) {
        time += 10
        currentX += moves[i] / 8
        currentY += moves[i + 1] / 8
        touchAt(ACTION_MOVE, time, currentX, currentY)
      }
    }
    time += 10
    touchAt(ACTION_UP, time, currentX, currentY)
    stateChangeAt(STATE_CLEAR, time + 5)
    return time
  }

  @Test
  fun threePartSwipeIsItsGestureWhenAssigned() {
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_right_and_up_and_right_key)
    val upMs = oneFingerStroke(0, 60f, 300f, 90f, 0f, 0f, -90f, 90f, 0f)
    runUntil(upMs + 500)
    assertEquals(listOf(GESTURE_SWIPE_RIGHT_AND_UP_AND_RIGHT), service.gestures)
  }

  @Test
  fun threePartSwipeIsNothingWhenUnassigned() {
    val upMs = oneFingerStroke(0, 60f, 300f, 90f, 0f, 0f, -90f, 90f, 0f)
    runUntil(upMs + 500)
    assertEquals(false, service.gestures.contains(GESTURE_SWIPE_RIGHT_AND_UP_AND_RIGHT))
  }

  private fun setTwoStrokeTime(ms: Int) {
    SharedPreferencesUtils.getSharedPreferences(service)
      .edit()
      .putString(service.getString(R.string.pref_two_stroke_swipe_time_key), ms.toString())
      .commit()
  }

  @Test
  fun twoStrokeSwipeIsItsGestureWhenAssigned() {
    setTwoStrokeTime(1000)
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_right_lift_up_key)
    val firstUpMs = oneFingerStroke(0, 60f, 300f, 120f, 0f)
    runUntil(firstUpMs + 300)
    assertEquals(emptyList<Int>(), service.gestures)
    val secondUpMs = oneFingerStroke(firstUpMs + 400, 160f, 400f, 0f, -120f)
    runUntil(secondUpMs + 2000)
    assertEquals(listOf(GESTURE_SWIPE_RIGHT_LIFT_SWIPE_UP), service.gestures)
  }

  @Test
  fun twoStrokeFirstSwipeRunsWhenTheTimePasses() {
    setTwoStrokeTime(1000)
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_right_lift_up_key)
    val upMs = oneFingerStroke(0, 60f, 300f, 120f, 0f)
    runUntil(upMs + 900)
    assertEquals(emptyList<Int>(), service.gestures)
    runUntil(upMs + 1100)
    assertEquals(listOf(GESTURE_SWIPE_RIGHT), service.gestures)
  }

  @Test
  fun swipeWithNoAssignedTwoStrokeSwipeRunsAtOnce() {
    setTwoStrokeTime(2000)
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_right_lift_up_key)
    // Up starts no two-stroke swipe with a command.
    val upMs = oneFingerStroke(0, 160f, 400f, 0f, -120f)
    runUntil(upMs + 20)
    assertEquals(listOf(GESTURE_SWIPE_UP), service.gestures)
  }

  @Test
  fun twoStrokeSwipeStartingWithAnAngleIsItsGesture() {
    setTwoStrokeTime(1000)
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_up_and_left_lift_right_key)
    val firstUpMs = oneFingerStroke(0, 300f, 400f, 0f, -120f, -120f, 0f)
    runUntil(firstUpMs + 300)
    assertEquals(emptyList<Int>(), service.gestures)
    val secondUpMs = oneFingerStroke(firstUpMs + 400, 60f, 300f, 120f, 0f)
    runUntil(secondUpMs + 2000)
    assertEquals(listOf(GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_RIGHT), service.gestures)
  }

  @Test
  fun twoStrokeSwipeEndingWithAnAngleIsItsGesture() {
    setTwoStrokeTime(1000)
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_right_lift_up_and_left_key)
    val firstUpMs = oneFingerStroke(0, 60f, 300f, 120f, 0f)
    runUntil(firstUpMs + 300)
    val secondUpMs = oneFingerStroke(firstUpMs + 400, 300f, 400f, 0f, -120f, -120f, 0f)
    runUntil(secondUpMs + 2000)
    assertEquals(listOf(GESTURE_SWIPE_RIGHT_LIFT_SWIPE_UP_AND_LEFT), service.gestures)
  }

  @Test
  fun twoStrokeSwipeStartingWithAnAngleLeavesSwipesRunningAtOnce() {
    setTwoStrokeTime(2000)
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_up_and_left_lift_right_key)
    val upMs = oneFingerStroke(0, 160f, 400f, 0f, -120f)
    runUntil(upMs + 20)
    assertEquals(listOf(GESTURE_SWIPE_UP), service.gestures)
  }

  @Test
  fun angleWithoutACommandIsMatchedForItsTwoStrokeSwipe() {
    setTwoStrokeTime(1000)
    // Nothing else that starts upward has a command, so an up swipe alone runs before the lift.
    assign(
      R.string.shortcut_value_unassigned,
      R.string.pref_shortcut_up_and_down_key,
      R.string.pref_shortcut_up_and_left_key,
      R.string.pref_shortcut_up_and_right_key,
      R.string.pref_shortcut_up_and_hold_key,
      R.string.pref_shortcut_up_and_down_and_hold_key,
      R.string.pref_shortcut_up_and_left_and_hold_key,
      R.string.pref_shortcut_up_and_right_and_hold_key,
    )
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_up_and_left_lift_right_key)
    // Upward for 240 ms, past the wait for a second finger.
    val firstUpMs = oneFingerStroke(0, 300f, 400f, 0f, -50f, 0f, -50f, 0f, -50f, -150f, 0f)
    runUntil(firstUpMs + 300)
    val secondUpMs = oneFingerStroke(firstUpMs + 400, 60f, 300f, 120f, 0f)
    runUntil(secondUpMs + 2000)
    assertEquals(listOf(GESTURE_SWIPE_UP_AND_LEFT_LIFT_SWIPE_RIGHT), service.gestures)
  }

  @Test
  fun twoStrokeSwipesOffSwipeRunsAtOnce() {
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_right_lift_up_key)
    val upMs = oneFingerStroke(0, 60f, 300f, 120f, 0f)
    runUntil(upMs + 20)
    assertEquals(listOf(GESTURE_SWIPE_RIGHT), service.gestures)
  }

  /** Whether Backtalk asked the system to pass the touch to the app as it is. */
  private fun requestedDelegating(): Boolean = requestedState(STATE_DELEGATING)

  /** Whether Backtalk asked the system to pass the touch to the app as a drag. */
  private fun requestedDragging(): Boolean = requestedState(STATE_DRAGGING)

  private fun requestedState(state: Int): Boolean {
    val requests =
      TouchInteractionMonitor::class
        .java
        .getDeclaredField("callerInfos")
        .apply { isAccessible = true }
        .get(monitor) as Collection<*>
    return requests.any { request ->
      request!!.javaClass.getDeclaredField("state").apply { isAccessible = true }.getInt(request) ==
        state
    }
  }

  /**
   * Two fingers 60 pixels apart side by side land at (130, 235) and (190, 235), and move through
   * each offset from there in [legs], as x and y pairs, 8 steps of 10 ms for each, and lift.
   */
  private fun twoFingerPath(vararg legs: Float) {
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    var x = 130f
    var y = 235f
    touchAt(ACTION_DOWN, 0, x, y)
    touchAt(ACTION_POINTER_DOWN, 5, x, y, x + 60f, y, actionIndex = 1)
    var time = 5L
    for (leg in 0 until legs.size / 2) {
      val stepX = (130f + legs[leg * 2] - x) / 8
      val stepY = (235f + legs[leg * 2 + 1] - y) / 8
      repeat(8) {
        time += 10
        x += stepX
        y += stepY
        touchAt(ACTION_MOVE, time, x, y, x + 60f, y)
      }
    }
    time += 10
    touchAt(ACTION_POINTER_UP, time, x, y, x + 60f, y, actionIndex = 1)
    touchAt(ACTION_UP, time + 5, x, y)
    runUntil(time + 500)
  }

  /** Two fingers swipe 110 pixels by ([dx1], [dy1]) and then 110 pixels by ([dx2], [dy2]). */
  private fun twoFingerAngle(dx1: Float, dy1: Float, dx2: Float, dy2: Float) {
    monitor.setTwoFingerPassthroughEnabled(false)
    twoFingerPath(dx1 * 110f, dy1 * 110f, (dx1 + dx2) * 110f, (dy1 + dy2) * 110f)
  }

  @Test
  fun twoFingerSwipeUpThenLeft() {
    twoFingerAngle(0f, -1f, -1f, 0f)
    assertEquals(listOf(GESTURE_2_FINGER_SWIPE_UP_AND_LEFT), service.gestures)
  }

  @Test
  fun twoFingerSwipeUpThenRight() {
    twoFingerAngle(0f, -1f, 1f, 0f)
    assertEquals(listOf(GESTURE_2_FINGER_SWIPE_UP_AND_RIGHT), service.gestures)
  }

  @Test
  fun twoFingerSwipeDownThenLeft() {
    twoFingerAngle(0f, 1f, -1f, 0f)
    assertEquals(listOf(GESTURE_2_FINGER_SWIPE_DOWN_AND_LEFT), service.gestures)
  }

  @Test
  fun twoFingerSwipeDownThenRight() {
    twoFingerAngle(0f, 1f, 1f, 0f)
    assertEquals(listOf(GESTURE_2_FINGER_SWIPE_DOWN_AND_RIGHT), service.gestures)
  }

  @Test
  fun twoFingerSwipeLeftThenUp() {
    twoFingerAngle(-1f, 0f, 0f, -1f)
    assertEquals(listOf(GESTURE_2_FINGER_SWIPE_LEFT_AND_UP), service.gestures)
  }

  @Test
  fun twoFingerSwipeLeftThenDown() {
    twoFingerAngle(-1f, 0f, 0f, 1f)
    assertEquals(listOf(GESTURE_2_FINGER_SWIPE_LEFT_AND_DOWN), service.gestures)
  }

  @Test
  fun twoFingerSwipeRightThenUp() {
    twoFingerAngle(1f, 0f, 0f, -1f)
    assertEquals(listOf(GESTURE_2_FINGER_SWIPE_RIGHT_AND_UP), service.gestures)
  }

  @Test
  fun twoFingerSwipeRightThenDown() {
    twoFingerAngle(1f, 0f, 0f, 1f)
    assertEquals(listOf(GESTURE_2_FINGER_SWIPE_RIGHT_AND_DOWN), service.gestures)
  }

  @Test
  fun straightTwoFingerSwipeIsNotAnAngle() {
    monitor.setTwoFingerPassthroughEnabled(false)
    twoFingerPath(0f, -110f, 0f, -220f)
    assertEquals(listOf(AccessibilityService.GESTURE_2_FINGER_SWIPE_UP), service.gestures)
  }

  @Test
  fun scrubIsStillAScrubWhileSandFlyHandlesTwoFingerSwipes() {
    monitor.setTwoFingerPassthroughEnabled(false)
    twoFingerMove(100f, 200f, 100f)
    assertEquals(listOf(GESTURE_2_FINGER_SCRUB), service.gestures)
  }

  @Test
  fun upAndDownScrubIsStillAScrubWhileSandFlyHandlesTwoFingerSwipes() {
    monitor.setTwoFingerPassthroughEnabled(false)
    twoFingerPath(0f, -110f, 0f, 0f)
    assertEquals(listOf(GESTURE_2_FINGER_SCRUB), service.gestures)
  }

  @Test
  fun twoFingerAngleScrollsTheAppWhileTwoFingerSwipesScroll() {
    twoFingerPath(0f, -110f, 110f, -110f)
    assertEquals(true, requestedDragging())
    assertEquals(false, service.gestures.any { GestureConfiguration.isTwoFingerAngle(it) })
  }

  @Test
  fun twoFingerAngleIsOffWhileSwipesRunBeforeTheLift() {
    GestureConfiguration.setSwipesBeforeLift(true)
    twoFingerAngle(0f, -1f, 1f, 0f)
    assertEquals(false, service.gestures.contains(GESTURE_2_FINGER_SWIPE_UP_AND_RIGHT))
  }

  @Test
  fun moreStrokesAreStillOneScrub() {
    twoFingerMove(100f, 200f, 100f, 200f, draggingAtMs = 40)
    assertEquals(listOf(GESTURE_2_FINGER_SCRUB), service.gestures)
  }

  /** Assigns [action] to the gestures with the setting keys [keyIds]. */
  private fun assign(action: Int, vararg keyIds: Int) {
    val editor = SharedPreferencesUtils.getSharedPreferences(service).edit()
    for (keyId in keyIds) {
      editor.putString(service.getString(keyId), service.getString(action))
    }
    editor.commit()
    service.mapping = GestureShortcutMapping(service)
  }

  /**
   * [count] fingers land one by one around the middle of the screen, [fromRadius] pixels from it,
   * move to [toRadius] in 8 steps of 10 ms, turning by [turnDegrees] and all moving [shiftX]
   * pixels, and lift.
   */
  private fun fingersMove(
    count: Int,
    fromRadius: Float,
    toRadius: Float,
    shiftX: Float = 0f,
    turnDegrees: Float = 0f,
  ) {
    fun points(radius: Float, shift: Float, turn: Float, fingers: Int): FloatArray {
      val result = FloatArray(fingers * 2)
      for (i in 0 until fingers) {
        val angle = Math.toRadians((360.0 * i / count) + 45.0 + turn)
        result[i * 2] = 160f + shift + radius * cos(angle).toFloat()
        result[i * 2 + 1] = 235f + radius * sin(angle).toFloat()
      }
      return result
    }
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    var time = 0L
    touchAt(ACTION_DOWN, time, *points(fromRadius, 0f, 0f, 1))
    for (fingers in 2..count) {
      time += 5
      touchAt(ACTION_POINTER_DOWN, time, *points(fromRadius, 0f, 0f, fingers), actionIndex = fingers - 1)
    }
    var last = points(fromRadius, 0f, 0f, count)
    for (step in 1..8) {
      time += 10
      last =
        points(
          fromRadius + (toRadius - fromRadius) * step / 8,
          shiftX * step / 8,
          turnDegrees * step / 8,
          count,
        )
      touchAt(ACTION_MOVE, time, *last)
    }
    for (fingers in count downTo 2) {
      time += 5
      touchAt(ACTION_POINTER_UP, time, *last.copyOf(fingers * 2), actionIndex = fingers - 1)
    }
    touchAt(ACTION_UP, time + 5, *last.copyOf(2))
    runUntil(time + 500)
  }

  @Test
  fun unassignedPinchIsNotAGesture() {
    fingersMove(2, 100f, 50f)
    assertEquals(false, service.gestures.contains(GESTURE_2_FINGER_PINCH))
  }

  @Test
  fun twoFingerPinchAndSpread() {
    assign(
      R.string.shortcut_value_home,
      R.string.pref_shortcut_2finger_pinch_key,
      R.string.pref_shortcut_2finger_spread_key,
    )
    fingersMove(2, 100f, 50f)
    fingersMove(2, 60f, 110f)
    assertEquals(listOf(GESTURE_2_FINGER_PINCH, GESTURE_2_FINGER_SPREAD), service.gestures)
  }

  @Test
  fun threeFingerSpread() {
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_3finger_spread_key)
    fingersMove(3, 60f, 110f)
    assertEquals(listOf(GESTURE_3_FINGER_SPREAD), service.gestures)
  }

  @Test
  fun fourFingerPinch() {
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_4finger_pinch_key)
    fingersMove(4, 110f, 55f)
    assertEquals(listOf(GESTURE_4_FINGER_PINCH), service.gestures)
  }

  @Test
  fun twoFingersMovingTogetherAreNotAPinch() {
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_2finger_pinch_key)
    fingersMove(2, 80f, 80f, shiftX = 120f)
    assertEquals(false, service.gestures.contains(GESTURE_2_FINGER_PINCH))
  }

  @Test
  fun twoFingersTurningAreNotAPinch() {
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_2finger_spread_key)
    fingersMove(2, 70f, 75f, turnDegrees = 90f)
    assertEquals(false, service.gestures.contains(GESTURE_2_FINGER_SPREAD))
  }

  /**
   * One finger taps at ([x], [y]), landing at each time in [downMs] and lifting 50 ms later, and
   * the last tap lifts [lastUpMs] after landing.
   */
  private fun tapsAt(x: Float, y: Float, vararg downMs: Long, lastUpMs: Long = 50) {
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    downMs.forEachIndexed { i, time ->
      touchAt(ACTION_DOWN, time, x, y)
      val upMs = if (i == downMs.lastIndex) lastUpMs else 50L
      touchAt(ACTION_UP, time + upMs, x, y)
    }
    runUntil(downMs.last() + lastUpMs + 1000)
  }

  @Test
  fun tapInACornerIsItsGestureWhenAssigned() {
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_corner_top_left_tap_key)
    tapsAt(10f, 10f, 0)
    assertEquals(listOf(GESTURE_CORNER_TOP_LEFT_TAP), service.gestures)
    assertEquals(false, requestedState(STATE_TOUCH_EXPLORING))
  }

  @Test
  fun doubleTapInACornerIsItsGestureWhenAssigned() {
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_corner_top_left_double_tap_key)
    tapsAt(10f, 10f, 0, 150)
    assertEquals(listOf(GESTURE_CORNER_TOP_LEFT_DOUBLE_TAP), service.gestures)
  }

  @Test
  fun tripleTapInACornerIsItsGestureWhenAssigned() {
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_corner_bottom_right_triple_tap_key)
    tapsAt(310f, 460f, 0, 150, 300)
    assertEquals(listOf(GESTURE_CORNER_BOTTOM_RIGHT_TRIPLE_TAP), service.gestures)
  }

  @Test
  fun doubleTapAndHoldInACornerIsItsGestureWhenAssigned() {
    assign(
      R.string.shortcut_value_home,
      R.string.pref_shortcut_corner_top_right_double_tap_hold_key,
    )
    tapsAt(310f, 10f, 0, 150, lastUpMs = 900)
    assertEquals(listOf(GESTURE_CORNER_TOP_RIGHT_DOUBLE_TAP_AND_HOLD), service.gestures)
  }

  @Test
  fun doubleTapInACornerWithOnlyATapGestureIsADoubleTap() {
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_corner_top_left_tap_key)
    tapsAt(10f, 10f, 0, 150)
    assertEquals(listOf(AccessibilityService.GESTURE_DOUBLE_TAP), service.gestures)
  }

  @Test
  fun doubleTapInACornerWithOnlyATripleTapGestureIsADoubleTap() {
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_corner_top_left_triple_tap_key)
    tapsAt(10f, 10f, 0, 150)
    assertEquals(listOf(AccessibilityService.GESTURE_DOUBLE_TAP), service.gestures)
  }

  @Test
  fun tapInACornerWithOnlyADoubleTapGestureIsExplored() {
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_corner_top_left_double_tap_key)
    tapsAt(10f, 10f, 0)
    assertEquals(listOf<Int>(), service.gestures)
    assertEquals(true, requestedState(STATE_TOUCH_EXPLORING))
  }

  @Test
  fun tapsInAnUnassignedCornerAreOrdinary() {
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_corner_top_left_tap_key)
    tapsAt(310f, 460f, 0, 150)
    assertEquals(listOf(AccessibilityService.GESTURE_DOUBLE_TAP), service.gestures)
  }

  @Test
  fun doubleTapWhoseFirstTapIsOutsideACornerIsADoubleTap() {
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_corner_top_left_tap_key)
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 0, 45f, 45f)
    touchAt(ACTION_UP, 50, 45f, 45f)
    touchAt(ACTION_DOWN, 150, 20f, 20f)
    touchAt(ACTION_UP, 200, 20f, 20f)
    runUntil(1200)
    assertEquals(listOf(AccessibilityService.GESTURE_DOUBLE_TAP), service.gestures)
  }

  @Test
  fun releasingACornerHoldTooSoonOnlyExploresTheStationaryTouch() {
    assign(
      R.string.shortcut_value_home,
      R.string.pref_shortcut_corner_top_right_double_tap_hold_key,
    )
    tapsAt(310f, 10f, 0, 150, lastUpMs = 250)
    assertEquals(listOf<Int>(), service.gestures)
    assertEquals(listOf(310f to 10f), service.stationaryTouches)
    assertEquals(false, requestedState(STATE_TOUCH_EXPLORING))
  }

  @Test
  fun tapInACornerEndsWhenTheInteractionEnds() {
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_corner_top_left_tap_key)
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 0, 10f, 10f)
    touchAt(ACTION_UP, 50, 10f, 10f)
    stateChangeAt(STATE_CLEAR, 100)
    runUntil(110)
    assertEquals(listOf(GESTURE_CORNER_TOP_LEFT_TAP), service.gestures)
  }

  @Test
  fun tapInACornerRunsNothingAfterTheMonitorStops() {
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_corner_top_left_tap_key)
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 0, 10f, 10f)
    touchAt(ACTION_UP, 50, 10f, 10f)
    main.postAtTime({ monitor.stop() }, start + 100)
    runUntil(1000)
    assertEquals(listOf<Int>(), service.gestures)
  }

  @Test
  fun swipeFromACornerWithATapGestureIsAnEdgeGesture() {
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_corner_top_left_tap_key)
    slide(20f, 5f, 90f)
    assertEquals(listOf(GESTURE_EDGE_SWIPE_DOWN_FROM_TOP_LEFT), service.gestures)
  }

  @Test
  fun oneFingerTripleTapIsItsGestureWhenAssigned() {
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_1finger_3tap_key)
    tapsAt(160f, 240f, 0, 150, 300)
    assertEquals(listOf(GESTURE_TRIPLE_TAP), service.gestures)
  }

  @Test
  fun oneFingerQuadrupleTapIsItsGestureWhenAssigned() {
    assign(
      R.string.shortcut_value_home,
      R.string.pref_shortcut_1finger_3tap_key,
      R.string.pref_shortcut_1finger_4tap_key,
    )
    tapsAt(160f, 240f, 0, 150, 300, 450)
    assertEquals(listOf(GESTURE_QUADRUPLE_TAP), service.gestures)
  }

  @Test
  fun threeOneFingerTapsAreADoubleTapWhileTheTripleTapIsUnassigned() {
    tapsAt(160f, 240f, 0, 150, 300)
    assertEquals(listOf(AccessibilityService.GESTURE_DOUBLE_TAP), service.gestures)
  }

  @Test
  fun oneFingerDoubleTapRunsAtItsLastTapWhileNoTripleOrQuadrupleTapIsAssigned() {
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 0, 160f, 240f)
    touchAt(ACTION_UP, 50, 160f, 240f)
    touchAt(ACTION_DOWN, 150, 160f, 240f)
    touchAt(ACTION_UP, 200, 160f, 240f)
    runUntil(220)
    assertEquals(listOf(AccessibilityService.GESTURE_DOUBLE_TAP), service.gestures)
  }

  @Test
  fun oneFingerDoubleTapWaitsWhileTheTripleTapIsAssigned() {
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_1finger_3tap_key)
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 0, 160f, 240f)
    touchAt(ACTION_UP, 50, 160f, 240f)
    touchAt(ACTION_DOWN, 150, 160f, 240f)
    touchAt(ACTION_UP, 200, 160f, 240f)
    runUntil(220)
    assertEquals(listOf<Int>(), service.gestures)
    runUntil(1200)
    assertEquals(listOf(AccessibilityService.GESTURE_DOUBLE_TAP), service.gestures)
  }

  /** One finger taps twice at the middle of the screen, each tap down [tapMs]. */
  private fun longDoubleTap(tapMs: Long) {
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 0, 160f, 240f)
    touchAt(ACTION_UP, tapMs, 160f, 240f)
    touchAt(ACTION_DOWN, tapMs + 115, 160f, 240f)
    touchAt(ACTION_UP, 2 * tapMs + 115, 160f, 240f)
    runUntil(2 * tapMs + 1200)
  }

  @Test
  fun oneFingerDoubleTapWithTapsLongerThanTheTapTimeoutIsNoDoubleTap() {
    longDoubleTap(ViewConfiguration.getTapTimeout() + 5L)
    assertEquals(false, service.gestures.contains(AccessibilityService.GESTURE_DOUBLE_TAP))
  }

  /** One finger taps twice at the middle of the screen, the first tap down 70 ms, the last [lastMs]. */
  private fun doubleTapWithLastTap(lastMs: Long) {
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 0, 160f, 240f)
    touchAt(ACTION_UP, 70, 160f, 240f)
    touchAt(ACTION_DOWN, 145, 160f, 240f)
    touchAt(ACTION_UP, 145 + lastMs, 160f, 240f)
    runUntil(145 + lastMs + 1200)
  }

  @Test
  fun oneFingerDoubleTapWithALastTapLongerThanTheTapTimeoutIsADoubleTap() {
    // As in Android's own gesture detection, only the taps before the last have the tap timeout.
    doubleTapWithLastTap(ViewConfiguration.getTapTimeout() + 37L)
    assertEquals(listOf(AccessibilityService.GESTURE_DOUBLE_TAP), service.gestures)
  }

  @Test
  fun longestOneFingerTapAlsoLimitsTheLastTap() {
    GestureConfiguration.setOneFingerTapTimeMs(150)
    doubleTapWithLastTap(180)
    assertEquals(false, service.gestures.contains(AccessibilityService.GESTURE_DOUBLE_TAP))
  }

  @Test
  fun longestOneFingerTapAllowsLongerTapsInADoubleTap() {
    GestureConfiguration.setOneFingerTapTimeMs(200)
    longDoubleTap(ViewConfiguration.getTapTimeout() + 5L)
    assertEquals(listOf(AccessibilityService.GESTURE_DOUBLE_TAP), service.gestures)
  }

  @Test
  fun longestOneFingerTapStillRejectsTapsLongerThanIt() {
    GestureConfiguration.setOneFingerTapTimeMs(150)
    longDoubleTap(180)
    assertEquals(false, service.gestures.contains(AccessibilityService.GESTURE_DOUBLE_TAP))
  }

  @Test
  fun holdThenSwipeRightRunsAtEachSwipeWithTheFingerHeld() {
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_hold_1finger_swipe_right_key)
    holdDown()
    var time = heldStroke(500, listOf(200f to 235f), 100f, 0f)
    runUntil(time + 100)
    assertEquals(listOf(GESTURE_HOLD_1_FINGER_SWIPE_RIGHT), service.gestures)
    time = heldStroke(time + 200, listOf(200f to 235f), 100f, 0f)
    holdUp(time + 200)
    assertEquals(
      listOf(GESTURE_HOLD_1_FINGER_SWIPE_RIGHT, GESTURE_HOLD_1_FINGER_SWIPE_RIGHT),
      service.gestures,
    )
  }

  @Test
  fun holdThenSwipeIsNothingWhileNoHoldGestureIsAssigned() {
    holdDown()
    val time = heldStroke(500, listOf(200f to 235f), 100f, 0f)
    holdUp(time + 200)
    assertEquals(false, service.gestures.contains(GESTURE_HOLD_1_FINGER_SWIPE_RIGHT))
  }

  @Test
  fun holdThenBackAndForthAndAngleSwipes() {
    assign(
      R.string.shortcut_value_home,
      R.string.pref_shortcut_hold_1finger_swipe_right_and_left_key,
      R.string.pref_shortcut_hold_1finger_swipe_right_and_up_key,
    )
    holdDown()
    var time = heldStroke(500, listOf(150f to 235f), 100f, 0f, -100f, 0f)
    time = heldStroke(time + 200, listOf(150f to 300f), 100f, 0f, 0f, -100f)
    holdUp(time + 200)
    assertEquals(
      listOf(GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_LEFT, GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_UP),
      service.gestures,
    )
  }

  @Test
  fun holdThenTapWithoutItsOwnGestureIsASplitTap() {
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_hold_1finger_swipe_right_key)
    holdDown()
    val time = heldStroke(500, listOf(200f to 235f))
    holdUp(time + 600)
    assertEquals(listOf(GESTURE_FAKED_SPLIT_TYPING), service.gestures)
  }

  @Test
  fun holdThenDoubleTapWaitsForTheSecondTap() {
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_hold_1finger_2tap_key)
    holdDown()
    var time = heldStroke(500, listOf(200f to 235f))
    time = heldStroke(time + 100, listOf(200f to 235f))
    runUntil(time + 600)
    assertEquals(listOf(GESTURE_HOLD_1_FINGER_DOUBLE_TAP), service.gestures)
    holdUp(time + 700)
    assertEquals(listOf(GESTURE_HOLD_1_FINGER_DOUBLE_TAP), service.gestures)
  }

  @Test
  fun holdThenDoubleTapWithTwoFingers() {
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_hold_2finger_2tap_key)
    holdDown()
    var time = heldStroke(500, listOf(180f to 235f, 240f to 235f))
    time = heldStroke(time + 100, listOf(180f to 235f, 240f to 235f))
    holdUp(time + 600)
    assertEquals(listOf(GESTURE_HOLD_2_FINGER_DOUBLE_TAP), service.gestures)
  }

  @Test
  fun holdThenSwipeDownWithThreeFingers() {
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_hold_3finger_swipe_down_key)
    holdDown()
    val time =
      heldStroke(500, listOf(150f to 150f, 200f to 150f, 250f to 150f), 0f, 100f)
    holdUp(time + 200)
    assertEquals(listOf(GESTURE_HOLD_3_FINGER_SWIPE_DOWN), service.gestures)
  }

  @Test
  fun holdThenEdgeSwipes() {
    assign(
      R.string.shortcut_value_home,
      R.string.pref_shortcut_hold_edge_bottom_up_key,
      R.string.pref_shortcut_hold_edge_along_right_down_key,
    )
    holdDown()
    var time = heldStroke(500, listOf(200f to 465f), 0f, -100f)
    time = heldStroke(time + 200, listOf(316f to 150f), 0f, 100f)
    holdUp(time + 200)
    assertEquals(
      listOf(GESTURE_HOLD_EDGE_SWIPE_UP_FROM_BOTTOM, GESTURE_HOLD_EDGE_SWIPE_DOWN_ALONG_RIGHT),
      service.gestures,
    )
  }

  @Test
  fun holdThenCornerTap() {
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_hold_corner_top_right_tap_key)
    holdDown()
    val time = heldStroke(500, listOf(315f to 5f))
    holdUp(time + 600)
    assertEquals(listOf(GESTURE_HOLD_CORNER_TOP_RIGHT_TAP), service.gestures)
  }

  @Test
  fun holdInAQuarterRunsItsOwnGestureBeforeTheHalfAndAnywhere() {
    // The held finger is in the left half, in the middle of the screen's height: the bottom left
    // quarter, the bottom half and the left half.
    assign(
      R.string.shortcut_value_home,
      R.string.pref_shortcut_hold_1finger_swipe_right_key,
      R.string.pref_shortcut_hold_left_half_1finger_swipe_right_key,
      R.string.pref_shortcut_hold_bottom_left_quarter_1finger_swipe_right_key,
      R.string.pref_shortcut_hold_top_half_1finger_swipe_right_key,
    )
    holdDown()
    val time = heldStroke(500, listOf(200f to 300f), 100f, 0f)
    holdUp(time + 200)
    assertEquals(
      listOf(
        HoldGestureIds.inZone(
          HoldGestureIds.BOTTOM_LEFT_QUARTER,
          GESTURE_HOLD_1_FINGER_SWIPE_RIGHT,
        )
      ),
      service.gestures,
    )
  }

  @Test
  fun holdInAHalfRunsBeforeAnywhere() {
    assign(
      R.string.shortcut_value_home,
      R.string.pref_shortcut_hold_1finger_swipe_right_key,
      R.string.pref_shortcut_hold_left_half_1finger_swipe_right_key,
    )
    holdDown()
    val time = heldStroke(500, listOf(200f to 300f), 100f, 0f)
    holdUp(time + 200)
    assertEquals(
      listOf(HoldGestureIds.inZone(HoldGestureIds.LEFT_HALF, GESTURE_HOLD_1_FINGER_SWIPE_RIGHT)),
      service.gestures,
    )
  }

  @Test
  fun holdInAnotherZoneIsNothing() {
    assign(R.string.shortcut_value_home, R.string.pref_shortcut_hold_right_half_1finger_swipe_right_key)
    holdDown()
    val time = heldStroke(500, listOf(200f to 300f), 100f, 0f)
    holdUp(time + 200)
    assertEquals(emptyList<Int>(), service.gestures)
  }

  @Test
  fun holdThenRotateTwoFingersReportsEachStep() {
    assign(
      R.string.shortcut_value_home,
      R.string.pref_shortcut_hold_2finger_rotate_clockwise_key,
      R.string.pref_shortcut_hold_2finger_rotate_counterclockwise_key,
    )
    TwoFingerRotationTracker.setStepDegrees(30f)
    holdDown()
    // Two fingers 80 pixels apart around (220, 300) turn 70 degrees clockwise, then 70 back.
    var time = 500L
    fun at(degrees: Double): FloatArray {
      val radians = Math.toRadians(degrees)
      val dx = (40 * cos(radians)).toFloat()
      val dy = (40 * sin(radians)).toFloat()
      return floatArrayOf(HELD_X, HELD_Y, 220f - dx, 300f - dy, 220f + dx, 300f + dy)
    }
    touchAt(ACTION_POINTER_DOWN, time, *at(0.0).copyOf(4), actionIndex = 1)
    time += 5
    touchAt(ACTION_POINTER_DOWN, time, *at(0.0), actionIndex = 2)
    for (step in 1..14) {
      time += 10
      touchAt(ACTION_MOVE, time, *at(step * 5.0))
    }
    for (step in 13 downTo 0) {
      time += 10
      touchAt(ACTION_MOVE, time, *at(step * 5.0))
    }
    time += 5
    touchAt(ACTION_POINTER_UP, time, *at(0.0), actionIndex = 2)
    time += 5
    touchAt(ACTION_POINTER_UP, time, *at(0.0).copyOf(4), actionIndex = 1)
    holdUp(time + 200)
    // 20 degrees for the first step and 30 for each after it: 2 steps out, 2 back.
    assertEquals(
      listOf(
        GESTURE_HOLD_2_FINGER_ROTATE_CLOCKWISE,
        GESTURE_HOLD_2_FINGER_ROTATE_CLOCKWISE,
        GESTURE_HOLD_2_FINGER_ROTATE_COUNTERCLOCKWISE,
        GESTURE_HOLD_2_FINGER_ROTATE_COUNTERCLOCKWISE,
      ),
      service.gestures,
    )
  }

  /** One finger lands at ([HELD_X], [HELD_Y]) and is explored from 200 ms on. */
  private fun holdDown() {
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 0, HELD_X, HELD_Y)
    stateChangeAt(STATE_TOUCH_EXPLORING, 200)
  }

  /** The held finger lifts [timeMs] after the start, and the interaction ends. */
  private fun holdUp(timeMs: Long) {
    touchAt(ACTION_UP, timeMs, HELD_X, HELD_Y)
    stateChangeAt(STATE_CLEAR, timeMs + 5)
    runUntil(timeMs + 100)
  }

  /**
   * With the finger held, [fingers] land one by one, 5 ms apart, from [downMs] after the start,
   * move together through each offset in [legs], as x and y pairs, in 8 steps of 10 ms, and lift
   * one by one. Returns when the last lifted.
   */
  private fun heldStroke(downMs: Long, fingers: List<Pair<Float, Float>>, vararg legs: Float): Long {
    fun points(count: Int, dx: Float, dy: Float): FloatArray {
      val result = FloatArray((count + 1) * 2)
      result[0] = HELD_X
      result[1] = HELD_Y
      for (i in 0 until count) {
        result[(i + 1) * 2] = fingers[i].first + dx
        result[(i + 1) * 2 + 1] = fingers[i].second + dy
      }
      return result
    }
    var time = downMs
    for (i in fingers.indices) {
      touchAt(ACTION_POINTER_DOWN, time, *points(i + 1, 0f, 0f), actionIndex = i + 1)
      time += 5
    }
    var dx = 0f
    var dy = 0f
    for (leg in legs.indices step 2) {
      repeat(8) {
        time += 10
        dx += legs[leg] / 8
        dy += legs[leg + 1] / 8
        touchAt(ACTION_MOVE, time, *points(fingers.size, dx, dy))
      }
    }
    for (i in fingers.indices.reversed()) {
      time += 5
      touchAt(ACTION_POINTER_UP, time, *points(i + 1, dx, dy), actionIndex = i + 1)
    }
    runUntil(time + 10)
    return time
  }

  private companion object {
    const val HELD_X = 60f
    const val HELD_Y = 235f
  }
}
