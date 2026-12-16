/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.screenreader.interpreters

import android.os.Looper
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.interpreter.ScreenStateMonitor
import io.github.aaron_gh.sandfly.screenreader.interpreters.ManualScrollInterpreter.ManualScrollInterpretation
import io.github.aaron_gh.sandfly.screenreader.monitor.InputMethodMonitor
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.monitor.TouchMonitor
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy
import java.time.Duration
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.LooperMode
import org.robolectric.util.ReflectionHelpers
import org.robolectric.util.ReflectionHelpers.ClassParameter

/** A scroll that the fingers made settles one frame after they lift. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
@LooperMode(LooperMode.Mode.PAUSED)
class ManualScrollSettleOnLiftTest {
  private val context = RuntimeEnvironment.getApplication()
  private val touch = TouchMonitor()
  private lateinit var interpreter: AccessibilityFocusInterpreter

  @After
  fun tearDown() {
    ReflectionHelpers.setStaticField(
      AccessibilityFocusInterpreter::class.java, "pageTurnSettlesUntil", 0L)
  }

  /** Schedules a pending scroll at [scrollTime] in a touch that starts at time 10. */
  private fun scheduleScroll(scrollTime: Long) {
    FormFactorUtils.initialize(context)
    touch.onAccessibilityEvent(
      AccessibilityEvent.obtain(AccessibilityEvent.TYPE_TOUCH_INTERACTION_START).apply {
        eventTime = 10
      })
    val monitor = ReflectionHelpers.callConstructor(ScreenStateMonitor::class.java,
      ClassParameter.from(android.accessibilityservice.AccessibilityService::class.java, null),
      ClassParameter.from(InputMethodMonitor::class.java, null))
    // Unstable windows end the handling of the scroll before it reads any nodes.
    ReflectionHelpers.setField(monitor, "areMainWindowsStable", false)
    interpreter = AccessibilityFocusInterpreter(context, null, monitor.state, touch, null)
    val event = AccessibilityEvent.obtain(AccessibilityEvent.TYPE_VIEW_SCROLLED).apply {
      eventTime = scrollTime
    }
    ReflectionHelpers.setField(interpreter, "pendingManualScroll",
      ManualScrollInterpretation.create(null, event, TraversalStrategy.SEARCH_FOCUS_FORWARD, true))
    ReflectionHelpers.callInstanceMethod<Unit>(interpreter, "schedulePendingManualScroll")
  }

  private fun lift() {
    touch.onAccessibilityEvent(
      AccessibilityEvent.obtain(AccessibilityEvent.TYPE_TOUCH_INTERACTION_END).apply {
        eventTime = 30
      })
    interpreter.onTouchInteractionEnd()
  }

  private fun pending(): ManualScrollInterpretation? =
    ReflectionHelpers.getField(interpreter, "pendingManualScroll")

  private fun idle(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

  @Test
  fun aFingerScrollSettlesOneFrameAfterTheLift() {
    scheduleScroll(scrollTime = 20)
    lift()
    idle(16)
    assertNull(pending())
  }

  @Test
  fun withoutALiftTheScrollWaitsTheFullDelay() {
    scheduleScroll(scrollTime = 20)
    idle(16)
    assertNotNull(pending())
    idle(134)
    assertNull(pending())
  }

  @Test
  fun aScrollFromBeforeTheTouchWaitsTheFullDelay() {
    scheduleScroll(scrollTime = 5)
    lift()
    idle(16)
    assertNotNull(pending())
    idle(134)
    assertNull(pending())
  }

  @Test
  fun aTurningPagerWaitsTheFullDelay() {
    scheduleScroll(scrollTime = 20)
    ReflectionHelpers.setStaticField(AccessibilityFocusInterpreter::class.java,
      "pageTurnSettlesUntil", SystemClock.uptimeMillis() + 1_000)
    lift()
    idle(16)
    assertNotNull(pending())
    idle(134)
    assertNull(pending())
  }
}
