/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.screenreader.interpreters

import android.graphics.Rect
import android.view.View
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.ActorState
import io.github.aaron_gh.sandfly.screenreader.ActorStateWritable
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.AccessibilityFocusActionHistory
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionInfo
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionRecord
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.NodePathDescription
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.input.ScrollEventInterpreter
import io.github.aaron_gh.sandfly.utils.input.ScrollEventInterpreter.ScrollEventInterpretation
import io.github.aaron_gh.sandfly.utils.monitor.TouchMonitor
import io.github.aaron_gh.sandfly.utils.output.ScrollActionRecord
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy
import java.util.ArrayDeque
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers
import org.robolectric.util.ReflectionHelpers.ClassParameter

/** A native scroll event does not wait for a focus path that is still being read from the app. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ManualScrollPendingPathTest {
  private val context = RuntimeEnvironment.getApplication()

  @Before
  fun start() {
    FormFactorUtils.initialize(context)
    ScrollEventInterpreter.resetNavigation()
  }

  private fun node(bounds: Rect, windowId: Int = 1, scrollable: Boolean = false) =
    AccessibilityNodeInfo.obtain(View(context)).apply {
      setBoundsInScreen(bounds)
      if (scrollable) addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_DOWN)
      ReflectionHelpers.setField(this, "mWindowId", windowId)
      ReflectionHelpers.callInstanceMethod<Unit>(
        this,
        "setSealed",
        ClassParameter.from(Boolean::class.javaPrimitiveType, true),
      )
    }

  private fun scroll(focusBounds: Rect, pending: Boolean): Pair<Int, ManualScrollInterpreter.ManualScrollInterpretation?> {
    val source = node(Rect(0, 100, 1000, 2000), scrollable = true)
    val focus = AccessibilityNodeInfoCompat.wrap(node(focusBounds))
    val history = AccessibilityFocusActionHistory(context)
    var pathReads = 0
    val record =
      object : FocusActionRecord(focus, FocusActionInfo.builder().build(), 1) {
        override fun isPathCapturePending() = pending

        override fun getAncestorIdentityPath(): NodePathDescription {
          pathReads++
          if (pending) fail("A scroll event must not wait for a focus path still being read")
          return NodePathDescription.obtain(AccessibilityNodeInfoCompat.wrap(source))
        }
      }
    ReflectionHelpers.getField<ArrayDeque<FocusActionRecord>>(history, "focusActionRecordList")
      .add(record)
    val actorState =
      ActorState(
        ActorStateWritable(
          null, null, null, null, history.reader, null, null, null, null, null, null, null, null,
          null,
        )
      )
    val touch = TouchMonitor()
    touch.onAccessibilityEvent(
      AccessibilityEvent.obtain(AccessibilityEvent.TYPE_TOUCH_INTERACTION_START).apply {
        eventTime = 10
      }
    )
    val listener = AccessibilityFocusInterpreter(context, null, null, touch, null)
    listener.setActorState(actorState)
    val interpreter =
      ManualScrollInterpreter().apply {
        setActorState(actorState)
        setListener(listener)
      }
    val event =
      AccessibilityEvent.obtain(AccessibilityEvent.TYPE_VIEW_SCROLLED).apply {
        eventTime = 20
        shadowOf(this).setSourceNode(source)
      }
    interpreter.onScrollEvent(
      event,
      ScrollEventInterpretation(
        ScrollActionRecord.ACTION_MANUAL_SCROLL,
        TraversalStrategy.SEARCH_FOCUS_FORWARD,
        true,
        false,
        true,
        false,
        -1,
        false,
        false,
        false,
      ),
      null,
    )
    return pathReads to
      ReflectionHelpers.getField<ManualScrollInterpreter.ManualScrollInterpretation>(
        listener,
        "pendingManualScroll",
      )
  }

  @Test
  fun aPendingPathIsNotWaitedForWhenTheFocusIsInsideTheList() {
    val (reads, pending) = scroll(Rect(0, 200, 1000, 300), pending = true)
    assertEquals(0, reads)
    assertNotNull(pending)
    assertTrue(pending!!.scrolledHoldsFocus())
  }

  @Test
  fun aPendingPathIsNotWaitedForWhenTheFocusIsOutsideTheList() {
    val (reads, pending) = scroll(Rect(0, 0, 1000, 80), pending = true)
    assertEquals(0, reads)
    assertNull(pending)
  }

  @Test
  fun aReadPathIsStillUsed() {
    val (reads, pending) = scroll(Rect(0, 0, 1000, 80), pending = false)
    assertEquals(1, reads)
    // The path read says the list holds the focus, although its bounds don't.
    assertTrue(pending!!.scrolledHoldsFocus())
  }

  @Test
  fun focusInAnotherWindowIsNotHeld() {
    val list = AccessibilityNodeInfoCompat.wrap(node(Rect(0, 0, 1000, 2000), windowId = 1))
    val focus = AccessibilityNodeInfoCompat.wrap(node(Rect(0, 200, 1000, 300), windowId = 2))
    assertFalse(ManualScrollInterpreter.boundsHoldFocus(list, focus))
  }

  @Test
  fun focusWithNoBoundsIsNotHeld() {
    val list = AccessibilityNodeInfoCompat.wrap(node(Rect(0, 0, 1000, 2000)))
    val focus = AccessibilityNodeInfoCompat.wrap(node(Rect()))
    assertFalse(ManualScrollInterpreter.boundsHoldFocus(list, focus))
  }
}
