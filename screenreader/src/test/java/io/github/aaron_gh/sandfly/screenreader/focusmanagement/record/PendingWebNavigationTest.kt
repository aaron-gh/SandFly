/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.screenreader.focusmanagement.record

import android.os.SystemClock
import android.view.View
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.NavigationTarget
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.action.NavigationAction
import io.github.aaron_gh.sandfly.screenreader.review.ObjectNavigation.WebFocusRequest
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy
import java.time.Duration
import org.junit.Assert.*
import org.junit.Test
import org.junit.Before
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowSystemClock
import org.robolectric.util.ReflectionHelpers

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class PendingWebNavigationTest {
  @Before fun initializeFormFactor() {
    FormFactorUtils.initialize(RuntimeEnvironment.getApplication())
  }
  private val history = AccessibilityFocusActionHistory(RuntimeEnvironment.getApplication())
  private fun node(label: String, web: Boolean = true, window: Int = -1): AccessibilityNodeInfoCompat {
    val info = AccessibilityNodeInfo.obtain(View(RuntimeEnvironment.getApplication())).apply {
      if (window >= 0) ReflectionHelpers.setField(this, "mWindowId", window)
      text = label
      className = "android.widget.TextView"
      packageName = "example.web"
      isVisibleToUser = true
      isAccessibilityFocused = true
      if (web) addAction(AccessibilityNodeInfo.ACTION_NEXT_HTML_ELEMENT)
      ReflectionHelpers.callInstanceMethod<Any>(this, "setSealed",
        ReflectionHelpers.ClassParameter.from(Boolean::class.javaPrimitiveType!!, true))
    }
    return AccessibilityNodeInfoCompat.wrap(info)
  }
  private fun info(mute: Boolean = false) = FocusActionInfo.builder()
    .setSourceAction(FocusActionInfo.LOGICAL_NAVIGATION).setForceMuteFeedback(mute).build()
  private fun event(node: AccessibilityNodeInfoCompat, time: Long, action: Int = 0) =
    AccessibilityEvent.obtain(AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED).apply {
      eventTime = time
      this.action = action
      shadowOf(this).setSourceNode(node.unwrap())
    }

  @Test fun onlyAnEarlierEventInTheSameWindowCanOverlapTheFocusRead() {
    val pivot = node("pivot", window = 3)
    val reader = history.reader
    assertFalse(reader.hasNewerPendingWebNavigation(3, 99))
    history.onPendingWebNavigationAction(info(), 100, null, pivot)

    // The usual case: this event belongs to the only pending move.
    assertFalse(reader.hasNewerPendingWebNavigation(3, 117))
    assertFalse(reader.hasNewerPendingWebNavigation(3, 100))
    assertFalse(reader.hasNewerPendingWebNavigation(3, 0))
    assertFalse(reader.hasNewerPendingWebNavigation(4, 99))
    assertTrue(reader.hasNewerPendingWebNavigation(3, 99))
    history.clear()
    assertFalse(reader.hasNewerPendingWebNavigation(3, 99))
  }

  @Test fun aSecondMoveCanOvertakeAFocusEventWithoutConsumingIt() {
    val start = node("start", window = 3)
    val middle = node("middle", window = 3)
    val end = node("end", window = 3)
    val time = SystemClock.uptimeMillis()
    history.onPendingWebNavigationAction(info(), time, null, start)
    ShadowSystemClock.advanceBy(Duration.ofMillis(30))
    history.completePendingWebFocusFromPivot(middle)
    val next = info()
    history.onPendingWebNavigationAction(next, time + 30, null, middle)
    ShadowSystemClock.advanceBy(Duration.ofMillis(10))
    assertTrue(history.reader.hasNewerPendingWebNavigation(3, time + 10))
    assertNotNull(history.reader.matchFocusActionRecordFromEvent(event(middle, time + 10)))
    assertSame(next, history.pendingWebFocusActionInfo)
    assertFalse(history.reader.hasNewerPendingWebNavigation(3, time + 40))
    assertNotNull(history.reader.matchFocusActionRecordFromEvent(event(end, time + 40)))
    assertFalse(history.reader.hasNewerPendingWebNavigation(3, time + 10))
    history.onPendingAccessibilityFocusActionOnWebElement(info(), time + 50, null)
    assertFalse(history.reader.hasNewerPendingWebNavigation(3, time + 40))
  }

  private fun boundaryAction() = NavigationAction.Builder()
    .setAction(NavigationAction.DIRECTIONAL_NAVIGATION)
    .setTarget(NavigationTarget.TARGET_HTML_ELEMENT_FOCUSABLE_ITEM)
    .setDirection(TraversalStrategy.SEARCH_FOCUS_FORWARD)
    .setShouldContinueOutsideWeb(true)
    .build()

  private fun beginBoundaryMove(
    request: WebFocusRequest,
    start: AccessibilityNodeInfoCompat,
    time: Long,
  ): NavigationAction {
    val action = boundaryAction()
    val info = FocusActionInfo.builder()
      .setSourceAction(FocusActionInfo.LOGICAL_NAVIGATION)
      .setNavigationAction(action)
      .build()
    request.begin(action, time, start.windowId)
    history.onPendingWebNavigationAction(info, time, null, start)
    return action
  }

  private fun destination(
    request: WebFocusRequest,
    node: AccessibilityNodeInfoCompat,
    time: Long,
    action: Int = AccessibilityNodeInfo.ACTION_NEXT_HTML_ELEMENT,
  ): AccessibilityNodeInfoCompat? {
    val record = history.reader.matchFocusActionRecordFromEvent(event(node, time, action))
    return request.take(time, record, history.lastFocusActionRecord)
  }

  @Test fun matchingBoundaryEventConfirmsInputFocusOnce() {
    val request = WebFocusRequest()
    val start = node("start")
    val next = node("next")
    val time = SystemClock.uptimeMillis()
    beginBoundaryMove(request, start, time)
    assertEquals(next, destination(request, next, time + 10))
    assertNull(destination(request, next, time + 10))
  }

  @Test fun lateEventWithMatchingWebActionConfirmsTheMove() {
    val request = WebFocusRequest()
    val start = node("start")
    val next = node("next")
    val time = SystemClock.uptimeMillis()
    beginBoundaryMove(request, start, time)
    ShadowSystemClock.advanceBy(Duration.ofMillis(825))
    assertNull(destination(request, next, time + 800, action = 0))
    assertEquals(next, destination(request, next, time + 800))
  }

  @Test fun anEventBeforeTheCommandCannotSetInputFocus() {
    val request = WebFocusRequest()
    val time = SystemClock.uptimeMillis()
    val next = node("next")
    beginBoundaryMove(request, node("start"), time)
    assertNull(destination(request, next, time - 1))
    assertEquals(next, destination(request, next, time + 1))
  }

  @Test fun aFocusEventAfterTheTimeoutCannotSetInputFocus() {
    val request = WebFocusRequest()
    val time = SystemClock.uptimeMillis()
    val next = node("next")
    beginBoundaryMove(request, node("start"), time)
    val expires = time + AccessibilityFocusActionHistory.WEB_BOUNDARY_FOCUS_TIMEOUT_MS
    assertNull(destination(request, next, expires))
    assertFalse(request.isWaitingFor(expires))
  }

  @Test fun aRecordForAnotherActionCannotConfirmTheMove() {
    val request = WebFocusRequest()
    val time = SystemClock.uptimeMillis()
    val next = node("next")
    beginBoundaryMove(request, node("start"), time)
    val other = FocusActionRecord(next, info(), time - 1)
    assertNull(request.take(time + 2, other, other))
    assertEquals(next, destination(request, next, time + 3))
  }

  @Test fun aSecondMoveSupersedesTheFirstBeforeItsEvent() {
    val request = WebFocusRequest()
    val time = SystemClock.uptimeMillis()
    val middle = node("middle")
    val end = node("end")
    val first = beginBoundaryMove(request, node("start"), time)
    history.completePendingWebFocusFromPivot(middle)
    val second = beginBoundaryMove(request, middle, time + 30)
    assertNotSame(first, second)
    assertNull(destination(request, middle, time + 15))
    assertEquals(end, destination(request, end, time + 40))
  }

  @Test fun theFocusEventCompletesOneDefaultMove() {
    val start = node("start"); val next = node("next"); val time = SystemClock.uptimeMillis()
    history.onPendingWebNavigationAction(info(), time, null, start)
    ShadowSystemClock.advanceBy(Duration.ofMillis(30))
    val record = history.reader.matchFocusActionRecordFromEvent(event(next, time + 5))
    assertNotNull(record)
    assertEquals(next, record!!.focusedNode)
    assertNull(history.pendingWebFocusActionInfo)
  }

  @Test fun anOldPivotEventDoesNotCompleteTheMove() {
    val start = node("start"); val action = info(); val time = SystemClock.uptimeMillis()
    history.onPendingWebNavigationAction(action, time, null, start)
    ShadowSystemClock.advanceBy(Duration.ofMillis(20))
    assertNull(history.reader.matchFocusActionRecordFromEvent(event(start, time + 1)))
    assertSame(action, history.pendingWebFocusActionInfo)
  }

  @Test fun aNewCommandCanCompleteThePreviousMoveBeforeItsEventArrives() {
    val start = node("start"); val middle = node("middle"); val end = node("end")
    val time = SystemClock.uptimeMillis()
    history.onPendingWebNavigationAction(info(), time, null, start)
    ShadowSystemClock.advanceBy(Duration.ofMillis(10))
    history.completePendingWebFocusFromPivot(middle)
    val second = info(mute = true)
    history.onPendingWebNavigationAction(second, time + 10, null, middle)
    ShadowSystemClock.advanceBy(Duration.ofMillis(20))
    val firstRecord = history.reader.matchFocusActionRecordFromEvent(event(middle, time + 4))
    assertNotNull(firstRecord)
    assertFalse(firstRecord!!.extraInfo.forceMuteFeedback)
    assertSame(second, history.pendingWebFocusActionInfo)
    // A still older focus event is different from the new pivot but predates its command.
    history.reader.matchFocusActionRecordFromEvent(event(start, time + 2))
    assertSame(second, history.pendingWebFocusActionInfo)
    val last = history.reader.matchFocusActionRecordFromEvent(event(end, time + 12))
    assertNotNull(last)
    assertTrue(last!!.extraInfo.forceMuteFeedback)
    assertNull(history.pendingWebFocusActionInfo)
  }

  @Test fun aNativeFocusEventDoesNotConsumeWebNavigationMetadata() {
    val action = info(); val time = SystemClock.uptimeMillis()
    history.onPendingWebNavigationAction(action, time, null, node("web"))
    ShadowSystemClock.advanceBy(Duration.ofMillis(20))
    history.reader.matchFocusActionRecordFromEvent(event(node("native", web = false), time + 1))
    assertSame(action, history.pendingWebFocusActionInfo)
  }

  @Test fun aDefaultMoveAcceptsAnEventInTheSameMillisecondAsTheAction() {
    val time = SystemClock.uptimeMillis(); val next = node("next")
    history.onPendingWebNavigationAction(info(), time, null, node("start"))
    assertNotNull(history.reader.matchFocusActionRecordFromEvent(event(next, time)))
  }

  @Test fun theLegacyPendingPathKeepsItsStrictTimestampRule() {
    val time = SystemClock.uptimeMillis(); val action = info()
    history.onPendingAccessibilityFocusActionOnWebElement(action, time, null)
    history.reader.matchFocusActionRecordFromEvent(event(node("next"), time))
    assertSame(action, history.pendingWebFocusActionInfo)
  }
}
