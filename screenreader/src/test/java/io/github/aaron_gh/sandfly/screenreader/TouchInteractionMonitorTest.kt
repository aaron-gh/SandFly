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
import android.accessibilityservice.AccessibilityService.GESTURE_DOUBLE_TAP
import android.accessibilityservice.AccessibilityService.GESTURE_DOUBLE_TAP_AND_HOLD
import android.accessibilityservice.AccessibilityService.GESTURE_SWIPE_DOWN
import android.accessibilityservice.AccessibilityService.GESTURE_SWIPE_LEFT
import android.accessibilityservice.AccessibilityService.GESTURE_SWIPE_RIGHT
import android.accessibilityservice.AccessibilityService.GESTURE_SWIPE_UP
import android.accessibilityservice.TouchInteractionController
import android.accessibilityservice.TouchInteractionController.STATE_CLEAR
import android.accessibilityservice.TouchInteractionController.STATE_DELEGATING
import android.accessibilityservice.TouchInteractionController.STATE_TOUCH_EXPLORING
import android.accessibilityservice.TouchInteractionController.STATE_TOUCH_INTERACTING
import android.graphics.Rect
import android.graphics.Region
import android.hardware.display.DisplayManager
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.Display
import android.view.MotionEvent
import android.view.View
import io.github.aaron_gh.sandfly.screenreader.gesture.DoubleTapAndHold
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureShortcutMapping
import io.github.aaron_gh.sandfly.screenreader.gesture.LateTouchTimers
import io.github.aaron_gh.sandfly.screenreader.gesture.QuickTasks
import io.github.aaron_gh.sandfly.screenreader.gesture.TapToMoveFocus
import io.github.aaron_gh.sandfly.screenreader.report.ReportNotes
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_2_FINGER_ROTATE_CLOCKWISE
import android.view.MotionEvent.ACTION_DOWN
import android.view.MotionEvent.ACTION_MOVE
import android.view.MotionEvent.ACTION_UP
import android.view.ViewConfiguration
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityWindowInfo
import io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.FocusFeedbackMapper
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.FocusProcessorForTapAndTouchExploration
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.FocusProcessorForTapAndTouchExploration.TAP_TO_TYPE
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionInfo
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import java.time.Duration
import io.github.aaron_gh.sandfly.screenreader.scripting.Scripts
import io.github.aaron_gh.sandfly.screenreader.touchlock.TouchLock
import io.github.aaron_gh.sandfly.utils.gestures.GestureConfiguration
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold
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
import org.robolectric.shadows.ShadowSystemClock

/**
 * Runs the monitor with Android's own TouchInteractionController passing it touch state changes and
 * motion events on the main thread, as Android does. The main looper is paused, so each test
 * decides when it runs, and can keep it busy while the user's finger moves on.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TouchInteractionMonitorTest {
  /** Records the gestures and other results that reach the service, and their threads. */
  class RecordingService : SandFlyService() {
    val gestures = mutableListOf<Int>()
    val threads = mutableSetOf<Thread>()
    var tapsToType = 0
    val fingerAtScreenEdge = mutableListOf<Boolean>()
    var tapActivatesAtOnce = false
    var tapExplorations = 0
    val stationaryTouches = mutableListOf<Pair<Float, Float>>()
    var stationaryTargetFound = true

    override fun onStationaryContinuedTouch(displayId: Int, x: Float, y: Float, tap: Boolean): Boolean {
      stationaryTouches.add(x to y)
      if (stationaryTargetFound && tap) onTapExploration()
      return stationaryTargetFound
    }
    val touchExplorerResets = mutableListOf<String>()
    var mapping: GestureShortcutMapping? = null

    override fun getGestureShortcutMapping(): GestureShortcutMapping? = mapping

    override fun resetTouchExplorer(reason: String) {
      touchExplorerResets.add(reason)
    }

    override fun quickTapActivatesAtOnce(): Boolean = tapActivatesAtOnce

    override fun shouldUseSandFlyGestureDetection(): Boolean = true

    override fun onTapExploration() {
      tapExplorations++
    }

    val droppedTapExplorations = mutableListOf<Pair<Float, Float>>()

    override fun onTapExplorationDropped(displayId: Int, x: Float, y: Float) {
      droppedTapExplorations.add(x to y)
    }

    override fun setFingerAtScreenEdge(atEdge: Boolean) {
      fingerAtScreenEdge.add(atEdge)
    }
    var displayWindows = listOf<AccessibilityWindowInfo>()

    override fun onTapToType() {
      tapsToType++
    }

    var windowReads = 0

    override fun getWindowsOnDisplay(displayId: Int): List<AccessibilityWindowInfo> {
      windowReads++
      return displayWindows
    }

    override fun onGesture(accessibilityGestureEvent: AccessibilityGestureEvent): Boolean {
      threads.add(Thread.currentThread())
      gestures.add(accessibilityGestureEvent.gestureId)
      return true
    }

    override fun onGestureDetectionStarted() {
      threads.add(Thread.currentThread())
    }

    var doubleTapStarts = 0

    override fun onDoubleTapStarted() {
      doubleTapStarts++
    }
  }

  /** Records the threads that ask the controller for touch exploration. */
  private class RecordingReporter :
    TouchExplorationModeFailureReporter(object : SandFlyAnalytics {}) {
    val requests = mutableListOf<Thread>()

    override fun onRequestTouchExploration() {
      requests.add(Thread.currentThread())
      super.onRequestTouchExploration()
    }
  }

  private val mainThread: Thread = Looper.getMainLooper().thread
  private val main = Handler(Looper.getMainLooper())
  private val mainLooper: ShadowLooper = shadowOf(Looper.getMainLooper())
  private val reporter = RecordingReporter()
  private val provisioned = mutableListOf<Boolean>()
  private val provisionThreads = mutableListOf<Thread>()
  private lateinit var service: RecordingService
  private lateinit var controller: TouchInteractionController
  private lateinit var monitor: TouchInteractionMonitor
  private var start = 0L
  private var downTime = 0L

  // A stored Focus delay just under 0.1 seconds applied (0.09 seconds), where a tap on or near the
  // focused item runs the double-tap command as it lifts, and a tap lifts before touch exploration.
  private val ZONE_FOCUS_DELAY = "140"

  // Where an item focused by a swipe is, away from where the tests tap.
  private val swipedItem = Rect(20, 400, 120, 440)

  @Before
  fun setUp() {
    service = Robolectric.buildService(RecordingService::class.java).get()
    // TouchInteractionMonitor turns edge gestures off on watches.
    FormFactorUtils.initialize(service)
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
    // As SandFlyService.registerGestureDetection() sets the monitor up and registers it: with no
    // executor, the controller calls the monitor on the main thread as each event comes in.
    monitor =
      TouchInteractionMonitor(
        display,
        SharedPreferencesUtils.getSharedPreferences(service),
        controller,
        service,
        PrimesController(),
        reporter,
        { enabled ->
          provisionThreads.add(Thread.currentThread())
          provisioned.add(enabled)
        },
        {},
      )
    monitor.setMultiFingerGesturesEnabled(true)
    monitor.setTwoFingerPassthroughEnabled(true)
    monitor.setServiceHandlesDoubleTap(true)
    controller.registerCallback(/* executor= */ null, monitor)
    // Without a connection to Android, the controller would refuse every state change.
    TouchInteractionController::class.java.getDeclaredField("mServiceDetectsGestures").apply {
      isAccessible = true
      setBoolean(controller, true)
    }
    start = SystemClock.uptimeMillis()
  }

  @After
  fun tearDown() {
    FocusFeedbackMapper.setTouchStopsSpeech(true)
    monitor.stop()
    controller.unregisterCallback(monitor)
  }

  private fun callController(name: String, type: Class<*>, argument: Any) {
    TouchInteractionController::class
      .java
      .getDeclaredMethod(name, type)
      .apply { isAccessible = true }
      .invoke(controller, argument)
  }

  /** Android changes the touch state [timeMs] after the start, through the main thread. */
  private fun stateChangeAt(state: Int, timeMs: Long) {
    main.postAtTime(
      { callController("onStateChanged", Int::class.javaPrimitiveType!!, state) },
      start + timeMs,
    )
  }

  /** The finger touches at ([x], [y]) [timeMs] after the start; Android passes it on through the main thread. */
  private fun touchAt(action: Int, x: Float, y: Float, timeMs: Long) {
    val eventTime = start + timeMs
    if (action == ACTION_DOWN) {
      downTime = eventTime
    }
    val event = MotionEvent.obtain(downTime, eventTime, action, x, y, 0)
    main.postAtTime({ callController("onMotionEvent", MotionEvent::class.java, event) }, eventTime)
  }

  /** Runs the main thread until [timeMs] after the start. */
  private fun runUntil(timeMs: Long) {
    mainLooper.idleFor(Duration.ofMillis(start + timeMs - SystemClock.uptimeMillis()))
  }

  /** Lets time pass until [timeMs] after the start while the main thread is busy with other work. */
  private fun mainThreadBusyUntil(timeMs: Long) {
    ShadowSystemClock.advanceBy(Duration.ofMillis(start + timeMs - SystemClock.uptimeMillis()))
  }

  /** Android's touch explorer ends a touch at [timeMs] without reaching the clear state. */
  private fun touchEndsInTouchExplorationAt(timeMs: Long) {
    stateChangeAt(STATE_TOUCH_INTERACTING, timeMs)
    stateChangeAt(STATE_TOUCH_EXPLORING, timeMs + 1)
  }

  @Test
  fun touchesThatEndInTouchExplorationSetUpTheTouchExplorerAgain() {
    // A touch explorer that keeps lifted fingers starts each touch in touch exploration.
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    stateChangeAt(STATE_TOUCH_EXPLORING, 10)
    touchEndsInTouchExplorationAt(500)
    runUntil(600)
    assertEquals(listOf<String>(), service.touchExplorerResets)

    touchEndsInTouchExplorationAt(1000)
    runUntil(1100)
    assertEquals(1, service.touchExplorerResets.size)

    // The count starts again after a reset.
    touchEndsInTouchExplorationAt(1500)
    runUntil(1600)
    assertEquals(1, service.touchExplorerResets.size)
  }

  @Test
  fun touchExplorationThatEndsInTheClearStateLeavesTheTouchExplorerAsItIs() {
    for (i in 0 until 3) {
      val at = i * 1000L
      stateChangeAt(STATE_TOUCH_INTERACTING, at)
      stateChangeAt(STATE_TOUCH_EXPLORING, at + 10)
      // A finger down again before the end of the last touch, then lifted.
      touchEndsInTouchExplorationAt(at + 500)
      stateChangeAt(STATE_TOUCH_INTERACTING, at + 700)
      stateChangeAt(STATE_CLEAR, at + 701)
    }
    runUntil(3000)

    assertEquals(listOf<String>(), service.touchExplorerResets)
  }

  @Test
  fun fastTypingWhoseTouchesOverlapLeavesTheTouchExplorerAsItIs() {
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 300f, 1800f, 1)
    stateChangeAt(STATE_TOUCH_EXPLORING, 10)
    for (i in 1..4) {
      val at = i * 200L
      // The finger lifts, and the next key's finger goes down before the touch ends, so the touch
      // ends in touch exploration with Android reporting the new finger.
      stateChangeAt(STATE_TOUCH_INTERACTING, at)
      touchAt(ACTION_DOWN, 300f + i * 50f, 1800f, at + 20)
      stateChangeAt(STATE_TOUCH_EXPLORING, at + 30)
    }
    runUntil(1000)

    assertEquals(listOf<String>(), service.touchExplorerResets)
  }

  @Test
  fun fingerSlidOffTheBottomOfTheScreenIsAtTheEdgeAndMovingBackInIsNot() {
    val height =
      service
        .getSystemService(DisplayManager::class.java)
        .getDisplay(Display.DEFAULT_DISPLAY)
        .let { display -> android.graphics.Point().also { display.getRealSize(it) } }
        .y
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 160f, 200f, 0)
    touchAt(ACTION_MOVE, 160f, height - 40f, 300)
    touchAt(ACTION_MOVE, 160f, height - 1f, 320)
    runUntil(330)
    assertEquals(listOf(false, true), service.fingerAtScreenEdge)
    touchAt(ACTION_MOVE, 160f, height - 40f, 340)
    runUntil(350)
    assertEquals(listOf(false, true, false), service.fingerAtScreenEdge)
  }

  /** A touch of the user's touch screen, which, unlike a gesture a service sends, has a device. */
  private fun userTouchAt(action: Int, x: Float, y: Float, timeMs: Long) {
    val eventTime = start + timeMs
    if (action == ACTION_DOWN) {
      downTime = eventTime
    }
    val event =
      MotionEvent.obtain(downTime, eventTime, action, x, y, 1f, 1f, 0, 1f, 1f, /* deviceId= */ 5, 0)
    main.postAtTime({ callController("onMotionEvent", MotionEvent::class.java, event) }, eventTime)
  }

  @Test
  fun touchesDoNothingWhileTouchIsLocked() {
    val lockChanges = mutableListOf<Boolean>()
    TouchLock.start(
      service,
      object : TouchLock.Host {
        override fun isAvailable() = true

        override fun speak(text: CharSequence) {}

        override fun lockedTouch(feedback: TouchLock.LockedTouchFeedback) {}

        override fun onLockChanged(locked: Boolean) {
          lockChanges.add(locked)
        }

        override fun onVolumeKeysTaken() {}
      },
    )
    try {
      TouchLock.toggle()
      // A finger held still, then a swipe right.
      stateChangeAt(STATE_TOUCH_INTERACTING, 0)
      userTouchAt(ACTION_DOWN, 160f, 200f, 0)
      userTouchAt(ACTION_UP, 160f, 200f, 400)
      userTouchAt(ACTION_DOWN, 40f, 200f, 500)
      for (step in 1..6) {
        userTouchAt(ACTION_MOVE, 40f + 40f * step, 200f, 500L + 15 * step)
      }
      userTouchAt(ACTION_UP, 280f, 200f, 600)
      runUntil(1000)
      assertEquals(listOf<Thread>(), reporter.requests)
      assertEquals(listOf<Int>(), service.gestures)

      // A touch with no device, as Android may give the user's touches, isn't sent to the app.
      touchAt(ACTION_DOWN, 160f, 200f, 700)
      runUntil(710)
      fun field(name: String) =
        TouchInteractionMonitor::class.java.getDeclaredField(name).apply { isAccessible = true }
      assertEquals(false, field("passingSyntheticTouch").getBoolean(monitor))
      assertEquals(true, field("ignoringLockedTouch").getBoolean(monitor))
      touchAt(ACTION_UP, 160f, 200f, 750)
      runUntil(800)
      assertEquals(listOf<Thread>(), reporter.requests)

      // Unlocked, the same swipe is a gesture.
      TouchLock.toggle()
      userTouchAt(ACTION_DOWN, 40f, 200f, 1100)
      for (step in 1..6) {
        userTouchAt(ACTION_MOVE, 40f + 40f * step, 200f, 1100L + 15 * step)
      }
      userTouchAt(ACTION_UP, 280f, 200f, 1200)
      runUntil(1500)
      assertEquals(listOf(GESTURE_SWIPE_RIGHT), service.gestures)
      assertEquals(listOf(true, false), lockChanges)
    } finally {
      TouchLock.stop()
    }
  }

  /** A one-finger swipe from ([fromX], 200) to ([toX], 200), starting [timeMs] after the start. */
  private fun swipeAt(fromX: Float, toX: Float, timeMs: Long) {
    stateChangeAt(STATE_TOUCH_INTERACTING, timeMs)
    touchAt(ACTION_DOWN, fromX, 200f, timeMs)
    for (step in 1..6) {
      touchAt(ACTION_MOVE, fromX + (toX - fromX) * step / 6, 200f, timeMs + 15 * step)
    }
    touchAt(ACTION_UP, toX, 200f, timeMs + 100)
  }

  /** A one-finger tap at (160, 200), [timeMs] after the start, in a touch Android then ends. */
  private fun tapAt(timeMs: Long) {
    stateChangeAt(STATE_TOUCH_INTERACTING, timeMs)
    touchAt(ACTION_DOWN, 160f, 200f, timeMs)
    touchAt(ACTION_UP, 160f, 200f, timeMs + 50)
    stateChangeAt(STATE_CLEAR, timeMs + 350)
  }

  @Test
  fun tapsRunTheLastSwipeRightOrLeftWithTapToMoveFocusOn() {
    TapToMoveFocus.toggle()
    try {
      // Before any swipe, a tap runs swipe right's command, without touch exploration, once no
      // second tap came.
      tapAt(0)
      runUntil(299)
      assertEquals(listOf<Int>(), service.gestures)
      runUntil(400)
      assertEquals(listOf(GESTURE_SWIPE_RIGHT), service.gestures)
      assertEquals(listOf<Thread>(), reporter.requests)
      assertEquals(0, service.tapExplorations)

      // After a swipe left, taps run swipe left's command, until a swipe right.
      swipeAt(280f, 40f, 1000)
      tapAt(2000)
      tapAt(3000)
      swipeAt(40f, 280f, 4000)
      tapAt(5000)
      runUntil(5500)
      assertEquals(
        listOf(
          GESTURE_SWIPE_RIGHT,
          GESTURE_SWIPE_LEFT,
          GESTURE_SWIPE_LEFT,
          GESTURE_SWIPE_LEFT,
          GESTURE_SWIPE_RIGHT,
          GESTURE_SWIPE_RIGHT,
        ),
        service.gestures,
      )
      assertEquals(listOf<Thread>(), reporter.requests)

      // A double tap still runs the double-tap command.
      doubleTapAt(160f, 200f, 6000)
      runUntil(6600)
      assertEquals(GESTURE_DOUBLE_TAP, service.gestures.last())
      assertEquals(7, service.gestures.size)
      assertEquals(listOf<Thread>(), reporter.requests)

      // A finger held still is explored, and moves no focus as it lifts.
      stateChangeAt(STATE_TOUCH_INTERACTING, 7000)
      touchAt(ACTION_DOWN, 160f, 200f, 7000)
      runUntil(7400)
      assertEquals(listOf(mainThread), reporter.requests)
      touchAt(ACTION_UP, 160f, 200f, 7500)
      stateChangeAt(STATE_CLEAR, 7510)
      runUntil(8000)
      assertEquals(7, service.gestures.size)

      // Turned off, a tap is explored again.
      TapToMoveFocus.toggle()
      tapAt(9000)
      runUntil(9500)
      assertEquals(7, service.gestures.size)
      assertEquals(2, reporter.requests.size)
    } finally {
      TapToMoveFocus.stop()
    }
  }

  @Test
  fun quickTasksWithATwoFingerSwipeTakeTwoFingerSwipesFromTheNextTouch() {
    fun twoFingerPassthrough(): Boolean {
      val detector =
        TouchInteractionMonitor::class.java.getDeclaredField("gestureDetector").apply {
          isAccessible = true
        }.get(monitor) as GestureManifold
      return detector.isTwoFingerPassthroughEnabled
    }
    try {
      stateChangeAt(STATE_TOUCH_INTERACTING, 0)
      touchAt(ACTION_DOWN, 160f, 200f, 0)
      touchAt(ACTION_UP, 160f, 200f, 50)
      runUntil(100)
      assertEquals(true, twoFingerPassthrough())

      // The default Quick Tasks have two-finger swipe up and down.
      QuickTasks.start(service) {}
      assertEquals(true, twoFingerPassthrough())
      touchAt(ACTION_DOWN, 160f, 200f, 200)
      runUntil(210)
      assertEquals(false, twoFingerPassthrough())
      touchAt(ACTION_UP, 160f, 200f, 250)

      QuickTasks.stop()
      touchAt(ACTION_DOWN, 160f, 200f, 400)
      runUntil(410)
      assertEquals(true, twoFingerPassthrough())
      touchAt(ACTION_UP, 160f, 200f, 450)
      runUntil(500)
    } finally {
      QuickTasks.stop()
    }
  }

  private fun rotorTouchAt(action: Int, degrees: Double, timeMs: Long) {
    val angle = Math.toRadians(degrees)
    val dx = (120 * kotlin.math.cos(angle)).toFloat()
    val dy = (120 * kotlin.math.sin(angle)).toFloat()
    val props =
      Array(2) { index ->
        MotionEvent.PointerProperties().apply {
          id = index
          toolType = MotionEvent.TOOL_TYPE_FINGER
        }
      }
    val coords =
      Array(2) { index ->
        MotionEvent.PointerCoords().apply {
          val direction = if (index == 0) -1 else 1
          x = 420f + direction * dx
          y = 440f + direction * dy
          pressure = 1f
          size = 1f
        }
      }
    val eventTime = start + timeMs
    val event = MotionEvent.obtain(downTime, eventTime, action, 2, props, coords, 0, 0, 1f,
      1f, 0, 0, android.view.InputDevice.SOURCE_TOUCHSCREEN, 0)
    main.postAtTime({ callController("onMotionEvent", MotionEvent::class.java, event) }, eventTime)
  }

  /** Lifting and landing again can happen before Android reports a new interaction. */
  private fun rotorAt(timeMs: Long, firstFingerMoves: Boolean, turn: Boolean) {
    touchAt(ACTION_DOWN, if (firstFingerMoves) 92f else 300f, 440f, timeMs)
    if (firstFingerMoves) {
      touchAt(ACTION_MOVE, 160f, 440f, timeMs + 15)
      touchAt(ACTION_MOVE, 230f, 440f, timeMs + 30)
      touchAt(ACTION_MOVE, 300f, 440f, timeMs + 45)
    }
    rotorTouchAt(MotionEvent.ACTION_POINTER_DOWN or (1 shl 8), 0.0, timeMs + 55)
    if (turn) {
      rotorTouchAt(ACTION_MOVE, 12.0, timeMs + 72)
      rotorTouchAt(ACTION_MOVE, 23.0, timeMs + 89)
      rotorTouchAt(ACTION_MOVE, 37.0, timeMs + 106)
    }
    rotorTouchAt(MotionEvent.ACTION_POINTER_UP or (1 shl 8), if (turn) 37.0 else 0.0, timeMs + 122)
    touchAt(ACTION_UP, 324f, 368f, timeMs + 140)
  }

  @Test
  fun rotorCanStartWhenTheFirstFingerStartedAnUnfinishedSwipe() {
    service.mapping = GestureShortcutMapping(service)
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    rotorAt(0, firstFingerMoves = true, turn = true)
    runUntil(185)

    assertEquals(listOf(GESTURE_2_FINGER_ROTATE_CLOCKWISE), service.gestures)
  }

  @Test
  fun anInterruptedSwipeDoesNotBlockTheNextRotorTurn() {
    service.mapping = GestureShortcutMapping(service)
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    rotorAt(0, firstFingerMoves = true, turn = false)
    rotorAt(188, firstFingerMoves = false, turn = true)
    runUntil(365)

    assertEquals(listOf(GESTURE_2_FINGER_ROTATE_CLOCKWISE), service.gestures)
  }


  @Test
  fun fingerHeldStillAsksForTouchExplorationOnTheMainThreadAfterTheDelay() {
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 160f, 200f, 0)

    runUntil(90)
    assertEquals(listOf<Thread>(), reporter.requests)
    runUntil(150)
    assertEquals(listOf(mainThread), reporter.requests)
  }

  @Test
  fun touchExplorationDelayCountsFromTheFingerDownRatherThanItsHandling() {
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 160f, 200f, 0)
    // The finger down is handled 60 ms after it happened.
    mainThreadBusyUntil(60)
    runUntil(99)
    assertEquals(listOf<Thread>(), reporter.requests)
    runUntil(100)
    assertEquals(listOf(mainThread), reporter.requests)
  }

  @Test
  fun fingerDownHandledAfterTheDelayIsExploredAtOnce() {
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 160f, 200f, 0)
    mainThreadBusyUntil(150)
    runUntil(151)
    assertEquals(listOf(mainThread), reporter.requests)
  }

  /** Swipes, then puts a finger down before Android closes the swipe's interaction. */
  private fun swipeThenTouch(y: Float = 230f) {
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 40f, 200f, 0)
    touchAt(ACTION_MOVE, 110f, 200f, 20)
    touchAt(ACTION_MOVE, 195f, 200f, 40)
    touchAt(ACTION_UP, 255f, 200f, 65)
    touchAt(ACTION_DOWN, 170f, y, 190)
  }

  @Test
  fun continuedTouchIsReadWhileStillAndUsesAndroidOnTheFirstMove() {
    swipeThenTouch()
    runUntil(350)

    assertEquals(listOf(GESTURE_SWIPE_RIGHT), service.gestures)
    assertEquals(listOf(170f to 230f), service.stationaryTouches)
    assertEquals(emptyList<Thread>(), reporter.requests)

    touchAt(ACTION_MOVE, 175f, 230f, 365)
    runUntil(400)

    assertEquals(listOf(mainThread), reporter.requests)
    assertEquals(listOf(170f to 230f), service.stationaryTouches)
    assertEquals(0, service.tapExplorations)
  }

  @Test
  fun whenTheStationaryLookupFindsNothingAndroidStillExploresTheTap() {
    service.displayWindows =
      listOf(window(AccessibilityWindowInfo.TYPE_APPLICATION, Rect(0, 0, 1080, 2400)))
    service.stationaryTargetFound = false
    swipeThenTouch()
    touchAt(ACTION_UP, 170f, 230f, 230)
    runUntil(570)

    assertEquals(listOf(170f to 230f), service.stationaryTouches)
    assertEquals(listOf(mainThread), reporter.requests)
    assertEquals(1, service.tapExplorations)
  }

  private fun swipeThenMissInApp() {
    service.displayWindows =
      listOf(window(AccessibilityWindowInfo.TYPE_APPLICATION, Rect(0, 0, 1080, 2400)))
    service.stationaryTargetFound = false
    swipeThenTouch()
    runUntil(350)
  }

  @Test
  fun movingAfterAMissStartsExplorationOnTheFirstMove() {
    swipeThenMissInApp()
    assertEquals(listOf(GESTURE_SWIPE_RIGHT), service.gestures)
    assertEquals(listOf(170f to 230f), service.stationaryTouches)
    assertEquals(emptyList<Thread>(), reporter.requests)

    touchAt(ACTION_MOVE, 175f, 230f, 365)
    touchAt(ACTION_MOVE, 181f, 242f, 375)
    runUntil(400)

    assertEquals(listOf(mainThread), reporter.requests)
    assertEquals(0, service.tapExplorations)
  }

  @Test
  fun liftingAfterAMissStillRequestsExplorationWithoutTurningAHoldIntoATap() {
    swipeThenMissInApp()
    assertEquals(emptyList<Thread>(), reporter.requests)
    touchAt(ACTION_UP, 170f, 230f, 410)
    runUntil(450)

    assertEquals(listOf(mainThread), reporter.requests)
    assertEquals(0, service.tapExplorations)
  }

  @Test
  fun cancellingAfterAMissDoesNotExploreTheNextTouch() {
    swipeThenMissInApp()
    touchAt(MotionEvent.ACTION_CANCEL, 170f, 240f, 360)
    stateChangeAt(STATE_CLEAR, 361)
    stateChangeAt(STATE_TOUCH_INTERACTING, 420)
    touchAt(ACTION_DOWN, 210f, 260f, 420)
    touchAt(ACTION_MOVE, 215f, 260f, 440)
    runUntil(465)
    assertEquals(emptyList<Thread>(), reporter.requests)
    runUntil(600)
    assertEquals(listOf(mainThread), reporter.requests)
  }

  @Test
  fun aContinuedTouchOverAnAccessibilityOverlayStillUsesAndroidAtOnce() {
    service.displayWindows =
      listOf(
        window(AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY, Rect(0, 0, 1080, 2400)),
        window(AccessibilityWindowInfo.TYPE_APPLICATION, Rect(0, 0, 1080, 2400)),
      )
    service.stationaryTargetFound = false
    swipeThenTouch()
    runUntil(350)
    assertEquals(listOf(mainThread), reporter.requests)
  }

  @Test
  fun aContinuedTouchOnAnInputMethodWindowUsesNativeExploration() {
    service.displayWindows =
      listOf(
        window(AccessibilityWindowInfo.TYPE_INPUT_METHOD, Rect(0, 1000, 1080, 1600)),
        window(AccessibilityWindowInfo.TYPE_APPLICATION, Rect(0, 0, 1080, 2400)),
      )
    swipeThenTouch(y = 1200f)
    runUntil(350)

    assertEquals(listOf(mainThread), reporter.requests)
    assertEquals(emptyList<Pair<Float, Float>>(), service.stationaryTouches)
  }

  private fun typeWithoutGesturesOnTheKeyboard() {
    service.displayWindows =
      listOf(
        window(AccessibilityWindowInfo.TYPE_INPUT_METHOD, Rect(0, 1000, 1080, 1600)),
        window(AccessibilityWindowInfo.TYPE_APPLICATION, Rect(0, 0, 1080, 2400)),
      )
    SharedPreferencesUtils.getSharedPreferences(service)
      .edit()
      .putString(
        service.getString(R.string.pref_typing_confirmation_key),
        FocusProcessorForTapAndTouchExploration.KEYBOARD_WITHOUT_GESTURES.toString(),
      )
      .commit()
  }

  private fun swipeRightAt(y: Float) {
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 40f, y, 0)
    for (step in 1..6) {
      touchAt(ACTION_MOVE, 40f + 40f * step, y, 10 + 15L * step)
    }
    touchAt(ACTION_UP, 280f, y, 110)
    stateChangeAt(STATE_CLEAR, 400)
  }

  @Test
  fun withoutGesturesOnTheKeyboardATouchThereExploresAtOnceAndIsNoGesture() {
    typeWithoutGesturesOnTheKeyboard()
    swipeRightAt(1200f)

    runUntil(5)
    assertEquals(listOf(mainThread), reporter.requests)
    runUntil(500)
    assertEquals(emptyList<Int>(), service.gestures)
  }

  @Test
  fun withoutGesturesOnTheKeyboardASwipeOutsideTheKeyboardIsAGesture() {
    typeWithoutGesturesOnTheKeyboard()
    swipeRightAt(500f)
    runUntil(500)

    assertEquals(listOf<Thread>(), reporter.requests)
    assertEquals(listOf(GESTURE_SWIPE_RIGHT), service.gestures)
  }

  @Test
  fun aCancelledContinuedTouchDoesNotStartExplorationOnTheNextTouch() {
    swipeThenTouch(y = 240f)
    runUntil(350)
    assertEquals(listOf(170f to 240f), service.stationaryTouches)

    touchAt(MotionEvent.ACTION_CANCEL, 170f, 240f, 360)
    stateChangeAt(STATE_CLEAR, 361)
    stateChangeAt(STATE_TOUCH_INTERACTING, 420)
    touchAt(ACTION_DOWN, 210f, 260f, 420)
    touchAt(ACTION_MOVE, 215f, 260f, 440)

    runUntil(465)
    assertEquals(emptyList<Thread>(), reporter.requests)

    runUntil(600)
    assertEquals(listOf(mainThread), reporter.requests)
  }

  @Test
  fun swipeThatWaitedOnTheBusyMainThreadIsAGestureRatherThanTouchExploration() {
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 40f, 200f, 0)
    runUntil(10)
    // The finger swipes right while the main thread is busy for longer than the touch exploration
    // delay. The delay ends after the moves came in, so the moves come first.
    for (step in 1..6) {
      touchAt(ACTION_MOVE, 40f + 40f * step, 200f, 10L + 15 * step)
    }
    touchAt(ACTION_UP, 280f, 200f, 110)
    mainThreadBusyUntil(400)
    runUntil(450)

    assertEquals(listOf<Thread>(), reporter.requests)
    assertEquals(listOf(GESTURE_SWIPE_RIGHT), service.gestures)
    assertEquals(setOf(mainThread), service.threads)
  }

  @Test
  fun swipeThatEndedWhileTheMainThreadWasBusyIsAGestureAfterTheTouchStateClears() {
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 40f, 200f, 0)
    runUntil(10)
    // A search of the app's nodes holds the main thread for about 800 ms, as one did after a
    // two-finger scroll of a web page. Android ends the touch interaction while it runs.
    for (step in 1..6) {
      touchAt(ACTION_MOVE, 40f + 40f * step, 200f, 10L + 15 * step)
    }
    touchAt(ACTION_UP, 280f, 200f, 110)
    stateChangeAt(STATE_CLEAR, 410)
    mainThreadBusyUntil(830)
    runUntil(900)

    assertEquals(listOf<Thread>(), reporter.requests)
    assertEquals(listOf(GESTURE_SWIPE_RIGHT), service.gestures)
  }

  @Test
  fun swipeMadeWhileTheMainThreadWasBusyIsAGestureAfterTheTouchStateClears() {
    // The main thread is busy before the finger goes down, and until the touch has ended.
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 40f, 200f, 0)
    for (step in 1..6) {
      touchAt(ACTION_MOVE, 40f + 40f * step, 200f, 10L + 15 * step)
    }
    touchAt(ACTION_UP, 280f, 200f, 110)
    stateChangeAt(STATE_CLEAR, 410)
    mainThreadBusyUntil(830)
    runUntil(900)

    assertEquals(listOf<Thread>(), reporter.requests)
    assertEquals(listOf(GESTURE_SWIPE_RIGHT), service.gestures)
  }

  @Test
  fun quickSwipesWhileTheMainThreadIsBusyAreAllGestures() {
    // Swipes 300 ms apart: Android keeps the touch interaction going between them.
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    for (swipe in 0..2) {
      val at = 300L * swipe
      touchAt(ACTION_DOWN, 40f, 200f, at)
      for (step in 1..6) {
        touchAt(ACTION_MOVE, 40f + 40f * step, 200f, at + 10 + 15 * step)
      }
      touchAt(ACTION_UP, 280f, 200f, at + 110)
    }
    stateChangeAt(STATE_CLEAR, 1010)
    runUntil(120)
    mainThreadBusyUntil(940)
    runUntil(1100)

    assertEquals(listOf<Thread>(), reporter.requests)
    assertEquals(
      listOf(GESTURE_SWIPE_RIGHT, GESTURE_SWIPE_RIGHT, GESTURE_SWIPE_RIGHT),
      service.gestures,
    )
  }

  /**
   * One touch that moves 2 cm in each of [parts], as (x, y) steps, in four moves of 15 ms each, and
   * lifts, with every gesture given a command, as a three-part swipe assigned in SandFly's layout.
   */
  private fun strokeWithEveryGestureAssigned(vararg parts: Pair<Float, Float>) {
    Scripts.captureNext {}
    try {
      val cm = service.resources.displayMetrics.xdpi / 2.54f
      var x = service.resources.displayMetrics.widthPixels / 4f
      var y = service.resources.displayMetrics.heightPixels / 4f
      stateChangeAt(STATE_TOUCH_INTERACTING, 0)
      touchAt(ACTION_DOWN, x, y, 0)
      var at = 0L
      for ((dx, dy) in parts) {
        repeat(4) {
          x += dx * cm / 2
          y += dy * cm / 2
          at += 15
          touchAt(ACTION_MOVE, x, y, at)
        }
      }
      touchAt(ACTION_UP, x, y, at + 10)
      stateChangeAt(STATE_CLEAR, at + 300)
      runUntil(at + 400)
    } finally {
      Scripts.captureNext(null)
    }
  }

  @Test
  fun threePartSwipeIsAGestureWithoutTouchExplorationAtTheLift() {
    strokeWithEveryGestureAssigned(1f to 0f, 0f to 1f, 1f to 0f)

    assertEquals(listOf<Thread>(), reporter.requests)
    assertEquals(0, service.tapExplorations)
    assertEquals(listOf(GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_AND_RIGHT), service.gestures)
  }

  @Test
  fun strokeInFourPartsIsNoGestureAndExploresWhereTheFingerLifted() {
    strokeWithEveryGestureAssigned(1f to 0f, 0f to 1f, 1f to 0f, 0f to -1f)

    assertEquals(listOf(mainThread), reporter.requests)
    assertEquals(listOf<Int>(), service.gestures)
  }

  @Test
  fun doubleTapThatWaitedOnTheBusyMainThreadIsNotTakenForAHold() {
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 160f, 200f, 0)
    touchAt(ACTION_UP, 160f, 200f, 50)
    touchAt(ACTION_DOWN, 160f, 200f, 150)
    runUntil(160)
    // The finger lifts 50 ms after it went down again, while the main thread is busy until after
    // the hold would have completed. A hold goes to the controller, not to the service.
    touchAt(ACTION_UP, 160f, 200f, 200)
    val holdEnds = 150 + ViewConfiguration.getLongPressTimeout().toLong()
    mainThreadBusyUntil(holdEnds + 100)
    runUntil(holdEnds + 110)

    assertEquals(listOf(GESTURE_DOUBLE_TAP), service.gestures)
    assertEquals(setOf(mainThread), service.threads)
  }

  @Test
  fun secondTapWithinTheTimeBetweenTapsAfterTheFirstEndsMakesADoubleTap() {
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 160f, 200f, 0)
    touchAt(ACTION_UP, 160f, 200f, 80)
    // 200 ms after the first tap ended, within the time between taps, but after the touch
    // exploration delay counted from the first tap's start.
    touchAt(ACTION_DOWN, 160f, 200f, 280)
    runUntil(270)
    assertEquals(listOf<Thread>(), reporter.requests)
    touchAt(ACTION_UP, 160f, 200f, 340)
    runUntil(500)

    assertEquals(listOf(GESTURE_DOUBLE_TAP), service.gestures)
  }

  /**
   * One tap at 0-80 ms with a [timeMs] time between one-finger taps. Its touch exploration starts
   * and ends, and Android ends the touch interaction, by 340 ms.
   */
  private fun tapExploredBeforeTheInteractionEnds(timeMs: Int) {
    GestureConfiguration.setMultiTapTimeoutMs(timeMs)
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 160f, 200f, 0)
    touchAt(ACTION_UP, 160f, 200f, 80)
    stateChangeAt(STATE_TOUCH_EXPLORING, 335)
    stateChangeAt(STATE_TOUCH_INTERACTING, 336)
    stateChangeAt(STATE_CLEAR, 337)
    runUntil(340)
  }

  @Test
  fun tapIsExploredBeforeAndroidEndsTheTouchInteractionWithALongTimeBetweenTaps() {
    try {
      // Android ends the interaction the system double-tap timeout, 300 ms, after the lift.
      tapExploredBeforeTheInteractionEnds(2000)

      assertEquals(listOf(mainThread), reporter.requests)
      assertEquals(1, service.tapExplorations)
    } finally {
      GestureConfiguration.setMultiTapTimeoutMs(GestureConfiguration.DOUBLE_TAP_TIMEOUT_MS)
    }
  }

  @Test
  fun secondTapAfterAndroidEndsTheTouchInteractionMakesADoubleTapWithinALongTimeBetweenTaps() {
    try {
      tapExploredBeforeTheInteractionEnds(2000)
      stateChangeAt(STATE_TOUCH_INTERACTING, 1000)
      touchAt(ACTION_DOWN, 160f, 200f, 1000)
      touchAt(ACTION_UP, 160f, 200f, 1060)
      runUntil(1100)

      assertEquals(listOf(GESTURE_DOUBLE_TAP), service.gestures)
      assertEquals(1, service.tapExplorations)
    } finally {
      GestureConfiguration.setMultiTapTimeoutMs(GestureConfiguration.DOUBLE_TAP_TIMEOUT_MS)
    }
  }

  @Test
  fun swipeSoonAfterATapIsASwipeWithALongTimeBetweenTaps() {
    try {
      tapExploredBeforeTheInteractionEnds(2000)
      stateChangeAt(STATE_TOUCH_INTERACTING, 1000)
      touchAt(ACTION_DOWN, 40f, 200f, 1000)
      for (step in 1..6) {
        touchAt(ACTION_MOVE, 40f + 40f * step, 200f, 1010L + 15 * step)
      }
      touchAt(ACTION_UP, 280f, 200f, 1110)
      runUntil(1200)

      assertEquals(listOf(GESTURE_SWIPE_RIGHT), service.gestures)
    } finally {
      GestureConfiguration.setMultiTapTimeoutMs(GestureConfiguration.DOUBLE_TAP_TIMEOUT_MS)
    }
  }

  @Test
  fun singleTapIsExploredTheTimeBetweenTapsAfterItsLift() {
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 160f, 200f, 0)
    touchAt(ACTION_UP, 160f, 200f, 50)

    // Android ends the interaction 300 ms after the lift. The time between taps, 250 ms, is over
    // 50 ms before then.
    runUntil(299)
    assertEquals(listOf<Thread>(), reporter.requests)
    runUntil(300)
    assertEquals(listOf(mainThread), reporter.requests)
    assertEquals(1, service.tapExplorations)
  }

  @Test
  fun tapLiftedWhileTheMainThreadWasBusyIsExploredTheTimeBetweenTapsAfterItsLift() {
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 160f, 200f, 0)
    touchAt(ACTION_UP, 160f, 200f, 50)
    runUntil(10)
    // The lift is handled 100 ms after it happened.
    mainThreadBusyUntil(150)
    runUntil(299)
    assertEquals(listOf<Thread>(), reporter.requests)
    runUntil(300)
    assertEquals(listOf(mainThread), reporter.requests)
  }

  @Test
  fun tapWhoseTouchExplorationAndroidDroppedIsExploredWhereItLifted() {
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 160f, 200f, 0)
    touchAt(ACTION_UP, 160f, 200f, 50)
    // The request came after Android ended the interaction: the state clears without touch
    // exploration.
    stateChangeAt(STATE_CLEAR, 350)
    runUntil(400)

    assertEquals(listOf(mainThread), reporter.requests)
    assertEquals(listOf(160f to 200f), service.droppedTapExplorations)
  }

  @Test
  fun tapThatAndroidExploredIsNotExploredAgain() {
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 160f, 200f, 0)
    touchAt(ACTION_UP, 160f, 200f, 50)
    stateChangeAt(STATE_TOUCH_EXPLORING, 310)
    stateChangeAt(STATE_TOUCH_INTERACTING, 311)
    stateChangeAt(STATE_CLEAR, 312)
    runUntil(400)

    assertEquals(listOf(mainThread), reporter.requests)
    assertEquals(listOf<Pair<Float, Float>>(), service.droppedTapExplorations)
  }

  @Test
  fun secondTapJustWithinTheTimeBetweenTapsMakesADoubleTapWithoutExploringTheFirst() {
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 160f, 200f, 0)
    touchAt(ACTION_UP, 160f, 200f, 50)
    touchAt(ACTION_DOWN, 160f, 200f, 295)
    touchAt(ACTION_UP, 160f, 200f, 340)
    runUntil(600)

    assertEquals(listOf<Thread>(), reporter.requests)
    assertEquals(listOf(GESTURE_DOUBLE_TAP), service.gestures)
  }

  /**
   * Android holds a touch back, as it does to check for a magnification triple tap, and starts its
   * interaction at [passedOnMs]: its events, which happened at their own times, come one after
   * another from then on.
   */
  private fun heldBackTouch(passedOnMs: Long, vararg events: Pair<Int, Long>) {
    main.postAtTime({ monitor.onTouchInteractionStart(start + passedOnMs) }, start + passedOnMs)
    stateChangeAt(STATE_TOUCH_INTERACTING, passedOnMs)
    events.forEachIndexed { index, (action, timeMs) ->
      val eventTime = start + timeMs
      if (action == ACTION_DOWN) {
        downTime = eventTime
      }
      val event = MotionEvent.obtain(downTime, eventTime, action, 160f, 200f, 0)
      main.postAtTime(
        { callController("onMotionEvent", MotionEvent::class.java, event) },
        start + passedOnMs + 1 + index,
      )
    }
  }

  @Test
  fun doubleTapThatAndroidHeldBackIsADoubleTapWithoutExploringTheFirstTap() {
    heldBackTouch(
      400,
      ACTION_DOWN to 0L,
      ACTION_UP to 50L,
      ACTION_DOWN to 150L,
      ACTION_UP to 200L,
    )
    runUntil(800)

    assertEquals(listOf<Thread>(), reporter.requests)
    assertEquals(listOf(GESTURE_DOUBLE_TAP), service.gestures)
  }

  @Test
  fun tapThatAndroidHeldBackIsStillExplored() {
    heldBackTouch(400, ACTION_DOWN to 0L, ACTION_UP to 50L)
    runUntil(400 + LateTouchTimers.BURST_WAIT_MS)
    assertEquals(listOf<Thread>(), reporter.requests)
    runUntil(500)

    assertEquals(listOf(mainThread), reporter.requests)
    assertEquals(1, service.tapExplorations)
  }

  /**
   * With Single-tap to activate, two quick taps at the same place. The first is explored as it
   * lifts. The focus event of its item comes after [focusEventMs], or not at all if that is null.
   */
  private fun twoQuickTapsWithSingleTapToActivate(focusEventMs: Long?) {
    SharedPreferencesUtils.getSharedPreferences(service)
      .edit()
      .putBoolean(service.getString(R.string.pref_single_tap_key), true)
      .putString(service.getString(R.string.pref_touch_focus_time_out_key), ZONE_FOCUS_DELAY)
      .commit()
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 160f, 200f, 0)
    touchAt(ACTION_UP, 160f, 200f, 50)
    stateChangeAt(STATE_TOUCH_EXPLORING, 55)
    stateChangeAt(STATE_TOUCH_INTERACTING, 56)
    stateChangeAt(STATE_CLEAR, 57)
    stateChangeAt(STATE_TOUCH_INTERACTING, 120)
    touchAt(ACTION_DOWN, 160f, 200f, 120)
    if (focusEventMs != null) {
      main.postAtTime({ focusItem(Rect(100, 150, 300, 250)) }, start + focusEventMs)
    }
    touchAt(ACTION_UP, 160f, 200f, 170)
    runUntil(200)
  }

  /** The focus event of an item at [bounds] arrives; by default, the user touched it. */
  private fun focusItem(bounds: Rect, source: Int = FocusActionInfo.TOUCH_EXPLORATION) {
    @Suppress("DEPRECATION") val node = AccessibilityNodeInfo.obtain()
    node.setBoundsInScreen(bounds)
    node.isVisibleToUser = true
    node.text = "Item"
    monitor.newItemFocused(
      node,
      Interpretation.AccessibilityFocused.create(
        FocusActionInfo.builder().setSourceAction(source).build(),
        /* needsCaption= */ false,
      ),
    )
  }

  @Test
  fun secondTapOnTheItemTheFirstFocusedActivatesItWhenTheFocusEventComesLate() {
    twoQuickTapsWithSingleTapToActivate(focusEventMs = 130)

    assertEquals(listOf(GESTURE_DOUBLE_TAP), service.gestures)
    // Only the first tap is explored.
    assertEquals(1, reporter.requests.size)
  }

  @Test
  fun secondTapIsExploredWhenTheFirstFocusedNothing() {
    twoQuickTapsWithSingleTapToActivate(focusEventMs = null)

    assertEquals(listOf<Int>(), service.gestures)
    assertEquals(2, reporter.requests.size)
    assertEquals(2, service.tapExplorations)
  }

  /**
   * Two lists at the same place, as the item lookup reads some apps' screens, such as Nekogram's
   * chat list: at a row of the first list, the lookup finds a row of the second. Turns Single-tap to
   * activate on, focuses the row of the first list by touch and returns the two rows.
   */
  private fun focusRowWithAnotherListAtIt(): Pair<AccessibilityNodeInfo, AccessibilityNodeInfo> {
    fun node(bounds: Rect, order: Int, text: String? = null) =
      AccessibilityNodeInfo.obtain(View(service)).apply {
        setBoundsInScreen(bounds)
        setVisibleToUser(true)
        setDrawingOrder(order)
        if (text != null) {
          isFocusable = true
          contentDescription = text
        }
      }
    val root = node(Rect(0, 0, 1080, 2000), 0)
    val firstList = node(Rect(0, 0, 1080, 2000), 1)
    val secondList = node(Rect(0, 0, 1080, 2000), 2)
    val focusedRow = node(Rect(0, 400, 1080, 600), 1, "Focused chat")
    val otherRow = node(Rect(0, 400, 1080, 600), 1, "Other chat")
    shadowOf(firstList).addChild(focusedRow)
    shadowOf(secondList).addChild(otherRow)
    shadowOf(root).addChild(firstList)
    shadowOf(root).addChild(secondList)
    SharedPreferencesUtils.getSharedPreferences(service)
      .edit()
      .putBoolean(service.getString(R.string.pref_single_tap_key), true)
      .putString(service.getString(R.string.pref_touch_focus_time_out_key), ZONE_FOCUS_DELAY)
      .commit()
    mainLooper.idle()
    focusNode(focusedRow)
    return focusedRow to otherRow
  }

  private fun focusNode(node: AccessibilityNodeInfo) {
    monitor.newItemFocused(
      node,
      Interpretation.AccessibilityFocused.create(
        FocusActionInfo.builder().setSourceAction(FocusActionInfo.TOUCH_EXPLORATION).build(),
        /* needsCaption= */ false,
      ),
    )
  }

  /**
   * Two taps on the focused row at 0 and [secondDownMs]. The first is explored as it lifts, if
   * [explored], and touch exploration focuses [focusedByExploration] at 100 ms, if not null.
   */
  private fun doubleTapOnFocusedRow(
    secondDownMs: Long,
    explored: Boolean = true,
    focusedByExploration: AccessibilityNodeInfo? = null,
  ) {
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 540f, 500f, 0)
    touchAt(ACTION_UP, 540f, 500f, 50)
    if (explored) {
      stateChangeAt(STATE_TOUCH_EXPLORING, 55)
      stateChangeAt(STATE_TOUCH_INTERACTING, 56)
    }
    stateChangeAt(STATE_CLEAR, 57)
    if (focusedByExploration != null) {
      main.postAtTime({ focusNode(focusedByExploration) }, start + 100)
    }
    stateChangeAt(STATE_TOUCH_INTERACTING, secondDownMs)
    touchAt(ACTION_DOWN, 540f, 500f, secondDownMs)
    touchAt(ACTION_UP, 540f, 500f, secondDownMs + 60)
    runUntil(secondDownMs + 400)
  }

  @Test
  fun doubleTapRunsTheCommandWhenTouchExplorationOfTheFirstTapKeepsTheFocusedItem() {
    focusRowWithAnotherListAtIt()
    doubleTapOnFocusedRow(secondDownMs = 150)

    assertEquals(listOf(GESTURE_DOUBLE_TAP), service.gestures)
    // Only the first tap is explored.
    assertEquals(1, reporter.requests.size)
  }

  @Test
  fun doubleTapIsTwoTapsWhenTouchExplorationOfTheFirstTapFocusesTheOtherItem() {
    val (_, otherRow) = focusRowWithAnotherListAtIt()
    doubleTapOnFocusedRow(secondDownMs = 150, focusedByExploration = otherRow)

    assertEquals(listOf<Int>(), service.gestures)
    assertEquals(2, service.tapExplorations)
  }

  @Test
  fun doubleTapIsTwoTapsWhenItEndsBeforeAFocusEventOfTheFirstTapWouldHaveCome() {
    focusRowWithAnotherListAtIt()
    doubleTapOnFocusedRow(secondDownMs = 80)

    assertEquals(listOf<Int>(), service.gestures)
    assertEquals(2, service.tapExplorations)
  }

  @Test
  fun doubleTapIsTwoTapsWhenTheFirstTapWasNotExplored() {
    focusRowWithAnotherListAtIt()
    doubleTapOnFocusedRow(secondDownMs = 150, explored = false)

    assertEquals(listOf<Int>(), service.gestures)
  }

  private fun doubleTapAt(x: Float, y: Float, timeMs: Long) {
    stateChangeAt(STATE_TOUCH_INTERACTING, timeMs)
    touchAt(ACTION_DOWN, x, y, timeMs)
    touchAt(ACTION_MOVE, x, y, timeMs + 60)
    touchAt(ACTION_UP, x, y, timeMs + 80)
    touchAt(ACTION_DOWN, x, y, timeMs + 180)
    touchAt(ACTION_MOVE, x, y, timeMs + 240)
    touchAt(ACTION_UP, x, y, timeMs + 260)
    stateChangeAt(STATE_CLEAR, timeMs + 500)
  }

  @Test
  fun doubleTapsRunAgainOnceSingleTapToActivateIsOffAndTheFocusDelayIsRaised() {
    SharedPreferencesUtils.getSharedPreferences(service)
      .edit()
      .putBoolean(service.getString(R.string.pref_single_tap_key), true)
      .putString(service.getString(R.string.pref_touch_focus_time_out_key), "60")
      .commit()
    mainLooper.idle()
    focusItem(Rect(100, 150, 300, 250), FocusActionInfo.LOGICAL_NAVIGATION)
    // Single tap on the item, a tap elsewhere, a double tap on the item, a double tap elsewhere.
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 160f, 200f, 0)
    touchAt(ACTION_MOVE, 160f, 200f, 60)
    touchAt(ACTION_UP, 160f, 200f, 80)
    stateChangeAt(STATE_CLEAR, 400)
    doubleTapAt(160f, 200f, 1000)
    doubleTapAt(600f, 900f, 2000)
    runUntil(2900)
    SharedPreferencesUtils.getSharedPreferences(service)
      .edit()
      .putBoolean(service.getString(R.string.pref_single_tap_key), false)
      .commit()
    mainLooper.idle()
    // With a Focus delay under 0.1 seconds, two taps away from the item are no double tap.
    val gesturesBefore = service.gestures.size
    doubleTapAt(600f, 900f, 3000)
    runUntil(3900)
    assertEquals(gesturesBefore, service.gestures.size)
    SharedPreferencesUtils.getSharedPreferences(service)
      .edit()
      .putString(service.getString(R.string.pref_touch_focus_time_out_key), "150")
      .commit()
    mainLooper.idle()
    val before = service.gestures.size
    val requestsBefore = reporter.requests.size
    doubleTapAt(600f, 900f, 4000)
    doubleTapAt(160f, 200f, 5000)
    runUntil(5900)
    assertEquals(listOf(GESTURE_DOUBLE_TAP, GESTURE_DOUBLE_TAP), service.gestures.drop(before))
    assertEquals(requestsBefore, reporter.requests.size)
  }

  @Test
  fun quickDoubleTapWithAShortFocusDelayAndSingleTapOffIsTwoTaps() {
    SharedPreferencesUtils.getSharedPreferences(service)
      .edit()
      .putBoolean(service.getString(R.string.pref_single_tap_key), false)
      .putString(service.getString(R.string.pref_touch_focus_time_out_key), "60")
      .commit()
    mainLooper.idle()
    focusItem(Rect(100, 150, 300, 250), FocusActionInfo.LOGICAL_NAVIGATION)
    // Two quick taps on the focused item, with no move events.
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 160f, 200f, 0)
    touchAt(ACTION_UP, 160f, 200f, 40)
    touchAt(ACTION_DOWN, 160f, 200f, 120)
    touchAt(ACTION_UP, 160f, 200f, 160)
    runUntil(600)

    assertEquals(listOf<Int>(), service.gestures)
    // The second tap is explored instead.
    assertEquals(1, service.tapExplorations)
  }

  /**
   * Turns Single-tap to activate on with the stored Focus delay [focusDelay] and focuses an item at
   * (100, 150, 300, 250), where the tests tap.
   */
  private fun singleTapOnFocusedItem(focusDelay: String) {
    SharedPreferencesUtils.getSharedPreferences(service)
      .edit()
      .putBoolean(service.getString(R.string.pref_single_tap_key), true)
      .putString(service.getString(R.string.pref_touch_focus_time_out_key), focusDelay)
      .commit()
    mainLooper.idle()
    focusItem(Rect(100, 150, 300, 250), FocusActionInfo.LOGICAL_NAVIGATION)
  }

  @Test
  fun singleTapOnTheFocusedItemIsExploredAfterTheTimeBetweenTapsWithAFocusDelayOfATenthOfASecond() {
    singleTapOnFocusedItem("150")
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 160f, 200f, 0)
    touchAt(ACTION_MOVE, 160f, 200f, 40)
    touchAt(ACTION_UP, 160f, 200f, 60)
    runUntil(299)
    assertEquals(listOf<Thread>(), reporter.requests)
    runUntil(800)

    // Touch exploration of the tap clicks the focused item; the touch monitor runs no command.
    assertEquals(listOf<Int>(), service.gestures)
    assertEquals(1, service.tapExplorations)
  }

  @Test
  fun doubleTapAwayFromTheFocusedItemWithSingleTapToActivateRunsTheDoubleTapCommand() {
    singleTapOnFocusedItem("150")
    doubleTapAt(600f, 900f, 0)
    runUntil(900)

    assertEquals(listOf(GESTURE_DOUBLE_TAP), service.gestures)
    assertEquals(listOf<Thread>(), reporter.requests)
  }

  @Test
  fun doubleTapOnTheFocusedItemWithSingleTapToActivateRunsTheDoubleTapCommandOnce() {
    FocusFeedbackMapper.setTouchStopsSpeech(false)
    singleTapOnFocusedItem("150")
    doubleTapAt(160f, 200f, 0)
    runUntil(900)

    assertEquals(listOf(GESTURE_DOUBLE_TAP), service.gestures)
    assertEquals(listOf<Thread>(), reporter.requests)
    // Speech stops as the second finger goes down, as for any double tap.
    assertEquals(1, service.doubleTapStarts)
  }

  @Test
  fun doubleTapAndHoldOnTheFocusedItemWithSingleTapToActivateRunsItsCommand() {
    SharedPreferencesUtils.getSharedPreferences(service)
      .edit()
      .putString(service.getString(R.string.pref_double_tap_and_hold_key), DoubleTapAndHold.COMMAND)
      .commit()
    singleTapOnFocusedItem("150")
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 160f, 200f, 0)
    touchAt(ACTION_UP, 160f, 200f, 60)
    touchAt(ACTION_DOWN, 160f, 200f, 160)
    for (step in 1..10) {
      touchAt(ACTION_MOVE, 160f, 200f, 160L + 100 * step)
    }
    runUntil(1150)

    assertEquals(listOf(GESTURE_DOUBLE_TAP_AND_HOLD), service.gestures)
  }

  @Test
  fun singleTapOnTheFocusedItemRunsTheDoubleTapCommandAsItLiftsWithAShortFocusDelay() {
    singleTapOnFocusedItem("60")
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 160f, 200f, 0)
    touchAt(ACTION_MOVE, 160f, 200f, 40)
    touchAt(ACTION_UP, 160f, 200f, 60)
    runUntil(61)

    assertEquals(listOf(GESTURE_DOUBLE_TAP), service.gestures)
  }

  /**
   * Turns Single-tap to activate and Double-tap after a swipe on with No delay, and focuses an item
   * at (100, 150, 300, 250), where the tests tap, as a swipe does.
   */
  private fun itemFocusedBySwipeUnderTheTaps() {
    SharedPreferencesUtils.getSharedPreferences(service)
      .edit()
      .putBoolean(service.getString(R.string.pref_single_tap_key), true)
      .putBoolean(service.getString(R.string.pref_double_tap_after_swipe_key), true)
      .putString(service.getString(R.string.pref_touch_focus_time_out_key), "60")
      .commit()
    mainLooper.idle()
    focusItem(Rect(100, 150, 300, 250), FocusActionInfo.LOGICAL_NAVIGATION)
  }

  @Test
  fun singleTapOnTheItemASwipeFocusedWaitsForASecondTapWithDoubleTapAfterASwipe() {
    itemFocusedBySwipeUnderTheTaps()
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 160f, 200f, 0)
    touchAt(ACTION_MOVE, 160f, 200f, 40)
    touchAt(ACTION_UP, 160f, 200f, 60)
    runUntil(61)
    assertEquals(listOf<Int>(), service.gestures)
    assertEquals(listOf<Thread>(), reporter.requests)
    runUntil(900)

    // No second tap: the tap is explored, and nothing is activated.
    assertEquals(listOf<Int>(), service.gestures)
    assertEquals(1, reporter.requests.size)
  }

  @Test
  fun doubleTapOnTheItemASwipeFocusedRunsTheDoubleTapCommandOnceWithDoubleTapAfterASwipe() {
    itemFocusedBySwipeUnderTheTaps()
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 160f, 200f, 0)
    touchAt(ACTION_MOVE, 160f, 200f, 40)
    touchAt(ACTION_UP, 160f, 200f, 60)
    touchAt(ACTION_DOWN, 160f, 200f, 160)
    touchAt(ACTION_MOVE, 160f, 200f, 200)
    touchAt(ACTION_UP, 160f, 200f, 220)
    runUntil(900)

    assertEquals(listOf(GESTURE_DOUBLE_TAP), service.gestures)
    assertEquals(listOf<Thread>(), reporter.requests)
  }

  @Test
  fun fingerHeldOnTheItemASwipeFocusedRunsTheDoubleTapAndHoldCommandWithDoubleTapAfterASwipe() {
    SharedPreferencesUtils.getSharedPreferences(service)
      .edit()
      .putString(service.getString(R.string.pref_double_tap_and_hold_key), DoubleTapAndHold.COMMAND)
      .commit()
    itemFocusedBySwipeUnderTheTaps()
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 160f, 200f, 0)
    val holdMs = ViewConfiguration.getLongPressTimeout().toLong()
    for (step in 1..(holdMs / 100 + 1)) {
      touchAt(ACTION_MOVE, 160f, 200f, 100 * step)
    }
    runUntil(holdMs + 150)

    assertEquals(listOf(GESTURE_DOUBLE_TAP_AND_HOLD), service.gestures)
  }

  /**
   * Turns Single-tap to activate on, with Double-tap after a swipe set to [afterSwipe], and focuses
   * an item away from where the tests tap.
   */
  private fun singleTapToActivateAfterASwipe(
    afterSwipe: Boolean = true,
    focusDelay: String? = ZONE_FOCUS_DELAY,
  ) {
    SharedPreferencesUtils.getSharedPreferences(service)
      .edit()
      .putBoolean(service.getString(R.string.pref_single_tap_key), true)
      .putBoolean(service.getString(R.string.pref_double_tap_after_swipe_key), afterSwipe)
      .apply { focusDelay?.let { putString(service.getString(R.string.pref_touch_focus_time_out_key), it) } }
      .commit()
    mainLooper.idle()
    focusItem(swipedItem, FocusActionInfo.LOGICAL_NAVIGATION)
  }

  @Test
  fun doubleTapAfterASwipeRunsTheDoubleTapCommandWithoutExploring() {
    singleTapToActivateAfterASwipe()
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 160f, 200f, 0)
    touchAt(ACTION_UP, 160f, 200f, 50)
    touchAt(ACTION_DOWN, 160f, 200f, 150)
    touchAt(ACTION_UP, 160f, 200f, 200)
    runUntil(700)

    assertEquals(listOf(GESTURE_DOUBLE_TAP), service.gestures)
    assertEquals(listOf<Thread>(), reporter.requests)
  }

  /** A one-finger swipe from (160, [fromY]) to (160, [toY]), starting at [timeMs]. */
  private fun verticalSwipeAt(fromY: Float, toY: Float, timeMs: Long) {
    stateChangeAt(STATE_TOUCH_INTERACTING, timeMs)
    touchAt(ACTION_DOWN, 160f, fromY, timeMs)
    for (step in 1..6) {
      touchAt(ACTION_MOVE, 160f, fromY + (toY - fromY) * step / 6, timeMs + 15 * step)
    }
    touchAt(ACTION_UP, 160f, toY, timeMs + 100)
    stateChangeAt(STATE_CLEAR, timeMs + 120)
  }

  @Test
  fun eachSwipeWithinTheFocusedItemStartsTheDoubleTapTimeAgainAfterContentScrolled() {
    SharedPreferencesUtils.getSharedPreferences(service)
      .edit()
      .putString(service.getString(R.string.pref_double_tap_after_swipe_time_key), "2000")
      .commit()
    singleTapToActivateAfterASwipe()
    // Content scrolled, such as to show the focused item, so single taps forget where it is.
    monitor.onContentMoved()
    verticalSwipeAt(600f, 900f, 1000)
    runUntil(2000)
    verticalSwipeAt(900f, 600f, 2000)
    runUntil(3000)
    stateChangeAt(STATE_TOUCH_INTERACTING, 3000)
    touchAt(ACTION_DOWN, 160f, 200f, 3000)
    touchAt(ACTION_UP, 160f, 200f, 3050)
    touchAt(ACTION_DOWN, 160f, 200f, 3150)
    touchAt(ACTION_UP, 160f, 200f, 3200)
    runUntil(3700)

    assertEquals(listOf(GESTURE_SWIPE_DOWN, GESTURE_SWIPE_UP, GESTURE_DOUBLE_TAP), service.gestures)
    assertEquals(listOf<Thread>(), reporter.requests)
  }

  /** Two taps at ([x], [y]), the second going down at 150 ms; returns the speech stops by then. */
  private fun doubleTapStartsAtSecondDown(x: Float = 160f, y: Float = 200f): Int {
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, x, y, 0)
    touchAt(ACTION_UP, x, y, 50)
    runUntil(149)
    assertEquals(0, service.doubleTapStarts)
    touchAt(ACTION_DOWN, x, y, 150)
    runUntil(151)
    val starts = service.doubleTapStarts
    touchAt(ACTION_UP, x, y, 200)
    runUntil(700)
    return starts
  }

  @Test
  fun secondFingerOfADoubleTapStopsSpeechAsItGoesDownWithTouchNotStoppingSpeech() {
    FocusFeedbackMapper.setTouchStopsSpeech(false)

    assertEquals(1, doubleTapStartsAtSecondDown())
    assertEquals(listOf(GESTURE_DOUBLE_TAP), service.gestures)
    assertEquals(1, service.doubleTapStarts)
  }

  @Test
  fun doubleTapLeavesSpeechToTheTouchWhenTouchStopsSpeech() {
    assertEquals(0, doubleTapStartsAtSecondDown())
    assertEquals(listOf(GESTURE_DOUBLE_TAP), service.gestures)
  }

  @Test
  fun singleTapDoesNotStopSpeechAsADoubleTap() {
    FocusFeedbackMapper.setTouchStopsSpeech(false)
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 160f, 200f, 0)
    touchAt(ACTION_UP, 160f, 200f, 50)
    runUntil(700)

    assertEquals(0, service.doubleTapStarts)
  }

  @Test
  fun twoTapsWithSingleTapToActivateDoNotStopSpeechAsADoubleTap() {
    FocusFeedbackMapper.setTouchStopsSpeech(false)
    singleTapToActivateAfterASwipe(afterSwipe = false)

    assertEquals(0, doubleTapStartsAtSecondDown())
  }

  @Test
  fun doubleTapAfterASwipeWithSingleTapToActivateStopsSpeechAsItsSecondFingerGoesDown() {
    FocusFeedbackMapper.setTouchStopsSpeech(false)
    singleTapToActivateAfterASwipe()

    assertEquals(1, doubleTapStartsAtSecondDown())
    assertEquals(listOf(GESTURE_DOUBLE_TAP), service.gestures)
  }

  @Test
  fun twoQuickTapsWithAShortFocusDelayDoNotStopSpeechAsADoubleTap() {
    FocusFeedbackMapper.setTouchStopsSpeech(false)
    SharedPreferencesUtils.getSharedPreferences(service)
      .edit()
      .putBoolean(service.getString(R.string.pref_single_tap_key), false)
      .putString(service.getString(R.string.pref_touch_focus_time_out_key), "60")
      .commit()
    mainLooper.idle()

    assertEquals(0, doubleTapStartsAtSecondDown())
  }

  @Test
  fun tapAfterASwipeIsExploredOnceNoSecondTapFollows() {
    singleTapToActivateAfterASwipe()
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 160f, 200f, 0)
    touchAt(ACTION_UP, 160f, 200f, 50)
    runUntil(299)
    assertEquals(listOf<Thread>(), reporter.requests)
    runUntil(300)
    assertEquals(1, reporter.requests.size)
  }

  @Test
  fun tapAfterATouchIsExploredAsItLifts() {
    singleTapToActivateAfterASwipe()
    focusItem(swipedItem)
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 160f, 200f, 0)
    touchAt(ACTION_UP, 160f, 200f, 50)
    runUntil(51)
    assertEquals(1, reporter.requests.size)
  }

  @Test
  fun tapAfterASwipeIsExploredAsItLiftsWithDoubleTapAfterASwipeOff() {
    singleTapToActivateAfterASwipe(afterSwipe = false)
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 160f, 200f, 0)
    touchAt(ACTION_UP, 160f, 200f, 50)
    runUntil(51)
    assertEquals(1, reporter.requests.size)
  }

  @Test
  fun doubleTapAfterASwipeIsNotExploredByAShortFocusDelay() {
    // Applied as 10 ms, which the taps outlast.
    singleTapToActivateAfterASwipe(focusDelay = "60")
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 160f, 200f, 0)
    touchAt(ACTION_MOVE, 160f, 200f, 70)
    touchAt(ACTION_UP, 160f, 200f, 80)
    touchAt(ACTION_DOWN, 160f, 200f, 180)
    touchAt(ACTION_MOVE, 160f, 200f, 250)
    touchAt(ACTION_UP, 160f, 200f, 260)
    runUntil(700)

    assertEquals(listOf(GESTURE_DOUBLE_TAP), service.gestures)
    assertEquals(listOf<Thread>(), reporter.requests)
  }

  @Test
  fun aShortFocusDelayExploresAHeldFingerAtOnceWithDoubleTapAfterASwipeOff() {
    singleTapToActivateAfterASwipe(afterSwipe = false, focusDelay = "60")
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 160f, 200f, 0)
    runUntil(70)
    assertEquals(1, reporter.requests.size)
  }

  @Test
  fun touchExplorationTurnedOffDuringATouchChangesWhenTheTouchEnds() {
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 160f, 200f, 0)
    runUntil(10)

    monitor.requestA11yTouchExploreState(false)
    runUntil(20)
    assertEquals(listOf<Boolean>(), provisioned)

    touchAt(ACTION_UP, 160f, 200f, 50)
    stateChangeAt(STATE_CLEAR, 50)
    runUntil(60)
    assertEquals(listOf(false), provisioned)
    assertEquals(listOf(mainThread), provisionThreads)
  }

  @Test
  fun touchExplorationTurnedOffAfterTheLastFingerLiftsChangesBeforeTheInteractionEnds() {
    // A double tap opens the braille keyboard; Android ends the interaction about 300 ms after
    // the second tap lifts.
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 160f, 200f, 0)
    touchAt(ACTION_UP, 160f, 200f, 50)
    touchAt(ACTION_DOWN, 160f, 200f, 150)
    touchAt(ACTION_UP, 160f, 200f, 200)
    stateChangeAt(STATE_CLEAR, 500)
    runUntil(240)

    monitor.requestA11yTouchExploreState(false)
    assertEquals(listOf(false), provisioned)

    runUntil(510)
    assertEquals(listOf(false), provisioned)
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

  /** The keyboard covers the bottom of the screen, over the app. */
  private fun showKeyboardAndTapToType() {
    service.displayWindows =
      listOf(
        window(AccessibilityWindowInfo.TYPE_INPUT_METHOD, Rect(0, 1000, 1080, 1600)),
        window(AccessibilityWindowInfo.TYPE_APPLICATION, Rect(0, 0, 1080, 2400)),
      )
    SharedPreferencesUtils.getSharedPreferences(service)
      .edit()
      .putString(service.getString(R.string.pref_typing_confirmation_key), TAP_TO_TYPE.toString())
      .commit()
  }

  /** A quick tap at ([x], [y]) [timeMs] after the start, explored as touch exploration starts. */
  private fun tapAt(x: Float, y: Float, timeMs: Long) {
    stateChangeAt(STATE_TOUCH_INTERACTING, timeMs)
    touchAt(ACTION_DOWN, x, y, timeMs)
    touchAt(ACTION_UP, x, y, timeMs + 50)
  }

  @Test
  fun quickTapsOnTheKeyboardTypeOneKeyEachRatherThanMakingADoubleTap() {
    showKeyboardAndTapToType()
    tapAt(160f, 1200f, 0)
    stateChangeAt(STATE_TOUCH_EXPLORING, 60)
    stateChangeAt(STATE_CLEAR, 70)
    tapAt(160f, 1200f, 120)
    runUntil(600)

    assertEquals(2, service.tapsToType)
    assertEquals(listOf(mainThread, mainThread), reporter.requests)
    assertEquals(listOf<Int>(), service.gestures)
  }

  @Test
  fun fingerDownsReadTheWindowsOnlyAfterTheyChange() {
    showKeyboardAndTapToType()
    tapAt(160f, 1200f, 0)
    stateChangeAt(STATE_TOUCH_EXPLORING, 60)
    stateChangeAt(STATE_CLEAR, 70)
    tapAt(160f, 1200f, 120)
    stateChangeAt(STATE_TOUCH_EXPLORING, 180)
    stateChangeAt(STATE_CLEAR, 190)
    runUntil(300)
    assertEquals(1, service.windowReads)
    assertEquals(2, service.tapsToType)

    // The keyboard closes.
    service.displayWindows =
      listOf(window(AccessibilityWindowInfo.TYPE_APPLICATION, Rect(0, 0, 1080, 2400)))
    monitor.onWindowsChanged()
    tapAt(160f, 1200f, 400)
    runUntil(1000)
    assertEquals(2, service.windowReads)
    assertEquals(2, service.tapsToType)
  }

  @Test
  fun aKeyboardThatOpensIsFoundOnTheNextFingerDown() {
    showKeyboardAndTapToType()
    service.displayWindows =
      listOf(window(AccessibilityWindowInfo.TYPE_APPLICATION, Rect(0, 0, 1080, 2400)))
    tapAt(160f, 1200f, 0)
    stateChangeAt(STATE_TOUCH_EXPLORING, 310)
    stateChangeAt(STATE_CLEAR, 320)
    runUntil(500)
    assertEquals(0, service.tapsToType)

    showKeyboardAndTapToType()
    monitor.onWindowsChanged()
    tapAt(160f, 1200f, 600)
    runUntil(700)
    assertEquals(1, service.tapsToType)
  }

  @Test
  fun quickTapsActivateAtOnceRatherThanMakingADoubleTapWhenTapToActivateAllows() {
    service.tapActivatesAtOnce = true
    tapAt(160f, 200f, 0)
    stateChangeAt(STATE_TOUCH_EXPLORING, 60)
    stateChangeAt(STATE_CLEAR, 70)
    tapAt(160f, 200f, 120)
    runUntil(600)

    assertEquals(2, service.tapExplorations)
    assertEquals(listOf(mainThread, mainThread), reporter.requests)
    assertEquals(listOf<Int>(), service.gestures)
  }

  @Test
  fun quickTapsStillMakeADoubleTapWhenFocusMovedRecently() {
    service.tapActivatesAtOnce = false
    tapAt(160f, 200f, 0)
    tapAt(160f, 200f, 120)
    runUntil(600)

    assertEquals(0, service.tapExplorations)
    assertEquals(listOf(GESTURE_DOUBLE_TAP), service.gestures)
  }

  @Test
  fun quickTapsAboveTheKeyboardStillMakeADoubleTap() {
    showKeyboardAndTapToType()
    tapAt(160f, 200f, 0)
    tapAt(160f, 200f, 120)
    runUntil(600)

    assertEquals(0, service.tapsToType)
    assertEquals(listOf(GESTURE_DOUBLE_TAP), service.gestures)
  }

  @Test
  fun dragOnTheKeyboardExploresRatherThanTyping() {
    showKeyboardAndTapToType()
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 160f, 1200f, 0)
    touchAt(ACTION_MOVE, 180f, 1200f, 100)
    touchAt(ACTION_MOVE, 200f, 1200f, 200)
    runUntil(300)

    assertEquals(0, service.tapsToType)
    assertEquals(listOf(mainThread), reporter.requests)
  }

  @Test
  fun fingerHeldOnTheKeyboardWaitsForTheTypingFocusDelay() {
    showKeyboardAndTapToType()
    SharedPreferencesUtils.getSharedPreferences(service)
      .edit()
      .putString(service.getString(R.string.pref_touch_focus_time_out_key), "200")
      .putString(service.getString(R.string.pref_typing_focus_time_out_key), "400")
      .commit()
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 160f, 1200f, 0)

    runUntil(300)
    assertEquals(listOf<Thread>(), reporter.requests)
    runUntil(400)
    assertEquals(listOf(mainThread), reporter.requests)
  }

  @Test
  fun fingerHeldAboveTheKeyboardWaitsForTheFocusDelay() {
    showKeyboardAndTapToType()
    SharedPreferencesUtils.getSharedPreferences(service)
      .edit()
      .putString(service.getString(R.string.pref_touch_focus_time_out_key), "200")
      .putString(service.getString(R.string.pref_typing_focus_time_out_key), "400")
      .commit()
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 160f, 200f, 0)

    runUntil(200)
    assertEquals(listOf(mainThread), reporter.requests)
  }

  @Test
  fun quickTapOnTheKeyboardWithAnotherTypingMethodIsNotTyped() {
    showKeyboardAndTapToType()
    SharedPreferencesUtils.getSharedPreferences(service)
      .edit()
      .putString(service.getString(R.string.pref_typing_confirmation_key), "2")
      .commit()
    tapAt(160f, 1200f, 0)
    runUntil(600)

    assertEquals(0, service.tapsToType)
  }

  @Test
  fun focusDelayApplied_isFiftyMsLessUpTo300_andAsStoredAbove() {
    assertEquals(50, TouchInteractionMonitor.appliedTouchFocusDelay(100))
    assertEquals(100, TouchInteractionMonitor.appliedTouchFocusDelay(150))
    assertEquals(250, TouchInteractionMonitor.appliedTouchFocusDelay(300))
    assertEquals(500, TouchInteractionMonitor.appliedTouchFocusDelay(500))
  }

  /**
   * A double tap and hold from touch exploration at [holdAtMs]: the finger goes down again at
   * [downAtMs], Android starts delegating for the long press 15 ms after the gesture, and ends the
   * delegation at [leftAtMs] with the end of touch exploration.
   */
  private fun doubleTapAndHoldFromTouchExploration(downAtMs: Long, holdAtMs: Long, leftAtMs: Long?) {
    ReportNotes.activation.clear()
    stateChangeAt(STATE_TOUCH_INTERACTING, downAtMs)
    touchAt(ACTION_DOWN, 160f, 200f, downAtMs)
    stateChangeAt(STATE_TOUCH_EXPLORING, downAtMs + 17)
    main.postAtTime(
      {
        monitor.onGestureCompleted(
          AccessibilityGestureEvent(GESTURE_DOUBLE_TAP_AND_HOLD, Display.DEFAULT_DISPLAY, listOf())
        )
      },
      start + holdAtMs,
    )
    stateChangeAt(STATE_DELEGATING, holdAtMs + 15)
    if (leftAtMs != null) {
      stateChangeAt(STATE_TOUCH_INTERACTING, leftAtMs)
    }
  }

  @Test
  fun longPressDelegationLeftDuringTheHoldIsDelegatedAgain() {
    doubleTapAndHoldFromTouchExploration(downAtMs = 0, holdAtMs = 500, leftAtMs = 516)
    runUntil(600)

    assertEquals(true, ReportNotes.activation.read()?.contains("during the hold, delegating again"))
  }

  @Test
  fun longPressDelegationLeftAfterTheLiftIsOnlyNoted() {
    doubleTapAndHoldFromTouchExploration(downAtMs = 0, holdAtMs = 500, leftAtMs = 530)
    touchAt(ACTION_UP, 160f, 200f, 520)
    runUntil(600)

    val notes = ReportNotes.activation.read()
    assertEquals(true, notes?.contains("after the lift"))
    assertEquals(false, notes?.contains("delegating again"))
  }

  @Test
  fun longPressDelegationThatEndsWithTheLiftIsLeftAsItIs() {
    doubleTapAndHoldFromTouchExploration(downAtMs = 0, holdAtMs = 500, leftAtMs = null)
    stateChangeAt(STATE_CLEAR, 2000)
    // The next touch starts in touch interacting without a long press.
    stateChangeAt(STATE_TOUCH_INTERACTING, 2500)
    runUntil(2600)

    assertEquals(false, ReportNotes.activation.read()?.contains("Android left the delegation"))
  }

  @Test
  fun heldKeyDelegationLeftDuringTheHoldIsDelegatedAgain() {
    ReportNotes.activation.clear()
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    touchAt(ACTION_DOWN, 160f, 200f, 0)
    stateChangeAt(STATE_TOUCH_EXPLORING, 17)
    // Hold keys presses the key down at the touch and hold delay.
    var held = false
    main.postAtTime({ held = monitor.holdFocusedItemDown() }, start + 1000)
    stateChangeAt(STATE_DELEGATING, 1007)
    stateChangeAt(STATE_TOUCH_INTERACTING, 1009)
    runUntil(1100)

    assertEquals(true, held)
    assertEquals(true, ReportNotes.activation.read()?.contains("during the hold, delegating again"))
  }

  @Test
  fun gestureWhileAndroidHasLeftTheLongPressDelegationIsDropped() {
    doubleTapAndHoldFromTouchExploration(downAtMs = 0, holdAtMs = 500, leftAtMs = 516)
    // The finger still holds the long press; SandFly has asked to delegate again.
    main.postAtTime(
      {
        monitor.onGestureCompleted(
          AccessibilityGestureEvent(GESTURE_SWIPE_RIGHT, Display.DEFAULT_DISPLAY, listOf())
        )
      },
      start + 520,
    )
    runUntil(600)

    assertEquals(listOf<Int>(), service.gestures)
  }

  @Test
  fun gestureOfTheTouchAfterADelegatedTouchRuns() {
    stateChangeAt(STATE_TOUCH_INTERACTING, 0)
    stateChangeAt(STATE_DELEGATING, 50)
    stateChangeAt(STATE_CLEAR, 300)
    stateChangeAt(STATE_TOUCH_INTERACTING, 500)
    main.postAtTime(
      {
        monitor.onGestureCompleted(
          AccessibilityGestureEvent(GESTURE_SWIPE_RIGHT, Display.DEFAULT_DISPLAY, listOf())
        )
      },
      start + 600,
    )
    runUntil(700)

    assertEquals(listOf(GESTURE_SWIPE_RIGHT), service.gestures)
  }

  /** Fingers at [points] [timeMs] after the start, with [action] for the last of them. */
  private fun fingersAt(action: Int, points: List<Pair<Float, Float>>, timeMs: Long) {
    val props =
      Array(points.size) { index ->
        MotionEvent.PointerProperties().apply {
          id = index
          toolType = MotionEvent.TOOL_TYPE_FINGER
        }
      }
    val coords =
      Array(points.size) { index ->
        MotionEvent.PointerCoords().apply {
          x = points[index].first
          y = points[index].second
          pressure = 1f
          size = 1f
        }
      }
    val eventTime = start + timeMs
    val event =
      MotionEvent.obtain(downTime, eventTime, action, points.size, props, coords, 0, 0, 1f, 1f, 0,
        0, android.view.InputDevice.SOURCE_TOUCHSCREEN, 0)
    main.postAtTime({ callController("onMotionEvent", MotionEvent::class.java, event) }, eventTime)
  }

  @Test
  fun secondFingerOnAFingerHeldAtAnEdgeIsNotExplored() {
    Scripts.captureNext {}
    try {
      val size =
        android.graphics.Point().also {
          service
            .getSystemService(DisplayManager::class.java)
            .getDisplay(Display.DEFAULT_DISPLAY)
            .getRealSize(it)
        }
      val first = size.x / 2f to size.y - 2f
      val second = size.x / 2f to size.y / 2f
      stateChangeAt(STATE_TOUCH_INTERACTING, 0)
      touchAt(ACTION_DOWN, first.first, first.second, 0)
      // Touch exploration of the held finger waits for the edge swipe, which the second finger
      // rejects before the finger has stopped long enough to reject it.
      runUntil(160)
      assertEquals(listOf<Thread>(), reporter.requests)
      val held =
        TouchInteractionMonitor::class.java.getDeclaredField("touchExplorationHeldForEdgeSwipe").apply {
          isAccessible = true
        }
      assertEquals(true, held.getBoolean(monitor))
      fingersAt(
        MotionEvent.ACTION_POINTER_DOWN or (1 shl MotionEvent.ACTION_POINTER_INDEX_SHIFT),
        listOf(first, second),
        170,
      )
      runUntil(260)

      assertEquals(listOf<Thread>(), reporter.requests)
    } finally {
      Scripts.captureNext(null)
    }
  }

  @Test
  fun swipesOfAnyLengthAreSwipes_swipeAndHoldAndOtherGesturesAreNot() {
    for (id in listOf(
      GESTURE_SWIPE_UP,
      AccessibilityService.GESTURE_SWIPE_DOWN_AND_RIGHT,
      GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_AND_UP,
      GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_AND_RIGHT,
    )) {
      assertEquals("$id", true, TouchInteractionMonitor.isOneFingerSwipeOfAnyLength(id))
    }
    for (id in listOf(
      GestureManifold.GESTURE_SWIPE_UP_AND_HOLD,
      GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_AND_HOLD,
      GESTURE_DOUBLE_TAP_AND_HOLD,
      GestureManifold.GESTURE_2_FINGER_TRIPLE_TAP_1_FINGER_SWIPE_RIGHT,
      GestureManifold.GESTURE_SWIPE_UP_LIFT_SWIPE_UP,
    )) {
      assertEquals("$id", false, TouchInteractionMonitor.isOneFingerSwipeOfAnyLength(id))
    }
  }
}
