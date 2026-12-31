/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.screenreader.interpreters

import android.view.accessibility.AccessibilityEvent
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.compositor.GlobalVariables
import io.github.aaron_gh.sandfly.utils.AccessibilityWindowInfoUtils
import io.github.aaron_gh.sandfly.utils.FocusFinder
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import io.github.aaron_gh.sandfly.utils.monitor.CollectionState
import io.github.aaron_gh.sandfly.utils.monitor.InputModeTracker
import java.util.concurrent.CopyOnWriteArrayList
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** R1298: SandFly's menu waited 300 ms for an input focus lookup that only it could answer. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class OwnWindowInputFocusTest {
  private lateinit var service: SandFlyService
  private lateinit var interpreter: InputFocusInterpreter
  private var focusedWindow = AccessibilityWindowInfoUtils.WINDOW_ID_NONE
  private val lookupThreads = CopyOnWriteArrayList<Thread>()

  @Before
  fun setUp() {
    service = Robolectric.buildService(SandFlyService::class.java).get()
    val focusFinder =
      object : FocusFinder(service) {
        override fun inputFocusWindowId(): Int = focusedWindow

        override fun findFocusCompat(focusType: Int): AccessibilityNodeInfoCompat? {
          lookupThreads.add(Thread.currentThread())
          return null
        }
      }
    interpreter =
      InputFocusInterpreter(
        { _, _, _ -> },
        focusFinder,
        GlobalVariables(service, InputModeTracker(), CollectionState(), null),
      )
  }

  private fun send(type: Int, packageName: String, windowId: Int) {
    val event =
      AccessibilityEvent.obtain(type).apply {
        this.packageName = packageName
        shadowOf(this).setWindowId(windowId)
      }
    interpreter.onAccessibilityEvent(event, EVENT_ID_UNTRACKED)
  }

  private fun lookupThread(): Thread {
    val end = System.currentTimeMillis() + 5_000
    while (lookupThreads.isEmpty() && System.currentTimeMillis() < end) {
      Thread.sleep(10)
    }
    assertEquals(1, lookupThreads.size)
    return lookupThreads[0]
  }

  @Test
  fun inputFocusInSandFlysWindowIsLookedUpOnTheMainThread() {
    // SandFly's menu opens over an app whose focus event came last.
    send(AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED, service.packageName, 3417)
    send(AccessibilityEvent.TYPE_VIEW_FOCUSED, "com.example.app", 20)
    focusedWindow = 3417
    interpreter.initLastEditableFocusForGlobalVariables()
    assertSame(Thread.currentThread(), lookupThread())
  }

  @Test
  fun inputFocusInAnAppIsLookedUpOnAWorker() {
    send(AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED, service.packageName, 3417)
    send(AccessibilityEvent.TYPE_VIEW_FOCUSED, "com.example.app", 20)
    focusedWindow = 20
    interpreter.initLastEditableFocusForGlobalVariables()
    assertNotSame(Thread.currentThread(), lookupThread())
  }

  @Test
  fun sandFlysWindowChangeLeavesTheLastFocusEventsPackage() {
    // A SandFly window that doesn't take input focus, such as an overlay, over a busy app.
    send(AccessibilityEvent.TYPE_VIEW_FOCUSED, "com.example.app", 20)
    send(AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED, service.packageName, 3417)
    focusedWindow = 20
    interpreter.initLastEditableFocusForGlobalVariables()
    assertNotSame(Thread.currentThread(), lookupThread())
  }
}
