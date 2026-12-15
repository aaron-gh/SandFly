/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils.input

import android.view.View
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import io.github.aaron_gh.sandfly.utils.monitor.TouchMonitor
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** A fling that the user's fingers started is not taken for a scroll that playing media makes. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class FingerScrollTest {
  private val context = RuntimeEnvironment.getApplication()
  private val touch = TouchMonitor()
  private val interpreter = ScrollEventInterpreter(null, touch, false)
  private val list = AccessibilityNodeInfo.obtain(View(context))
  private val captions = AccessibilityNodeInfo.obtain(View(context))

  private fun touchEvent(type: Int, time: Long) =
    touch.onAccessibilityEvent(AccessibilityEvent.obtain(type).apply { eventTime = time })

  private fun scroll(time: Long, source: AccessibilityNodeInfo = list) =
    interpreter.isFingerScroll(
      AccessibilityEvent.obtain(AccessibilityEvent.TYPE_VIEW_SCROLLED).apply { eventTime = time },
      source,
    )

  @Test
  fun aScrollWithNoTouchIsNotTheFingers() {
    assertFalse(scroll(1_000))
  }

  @Test
  fun aFlingGoesOnAfterTheFingersLift() {
    touchEvent(AccessibilityEvent.TYPE_TOUCH_INTERACTION_START, 1_000)
    assertTrue(scroll(1_100))
    touchEvent(AccessibilityEvent.TYPE_TOUCH_INTERACTION_END, 1_150)
    var time = 1_200L
    while (time < 4_000) {
      assertTrue(scroll(time))
      time += 100
    }
  }

  @Test
  fun aQuickFlickIsTheFingersAlthoughItsFirstScrollFollowsTheLift() {
    touchEvent(AccessibilityEvent.TYPE_TOUCH_INTERACTION_START, 1_000)
    touchEvent(AccessibilityEvent.TYPE_TOUCH_INTERACTION_END, 1_080)
    assertTrue(scroll(1_300))
    assertTrue(scroll(1_700))
  }

  @Test
  fun aPauseInScrollingEndsTheFling() {
    touchEvent(AccessibilityEvent.TYPE_TOUCH_INTERACTION_START, 1_000)
    touchEvent(AccessibilityEvent.TYPE_TOUCH_INTERACTION_END, 1_100)
    assertTrue(scroll(1_200))
    assertFalse(scroll(2_000))
    assertFalse(scroll(2_400))
  }

  @Test
  fun anotherViewThatScrollsAfterTheLiftIsNotTheFingers() {
    touchEvent(AccessibilityEvent.TYPE_TOUCH_INTERACTION_START, 1_000)
    touchEvent(AccessibilityEvent.TYPE_TOUCH_INTERACTION_END, 1_100)
    assertTrue(scroll(1_200))
    assertTrue(scroll(1_600))
    assertFalse(scroll(1_700, captions))
  }

  @Test
  fun aFlingIsNotTakenToGoOnForever() {
    touchEvent(AccessibilityEvent.TYPE_TOUCH_INTERACTION_START, 1_000)
    touchEvent(AccessibilityEvent.TYPE_TOUCH_INTERACTION_END, 1_100)
    var time = 1_200L
    while (time <= 6_100) {
      assertTrue(scroll(time))
      time += 100
    }
    assertFalse(scroll(6_200))
  }
}
