/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.screenreader.actor

import android.os.SystemClock
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.Feedback
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.WebActor
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.NavigationTarget
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.action.NavigationAction
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.AccessibilityFocusActionHistory
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionInfo
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class WebActorBoundaryTest {
  @Test fun explicitlySettingAccessibilityFocusCancelsThePendingMove() {
    val history = AccessibilityFocusActionHistory(RuntimeEnvironment.getApplication())
    val pending = FocusActionInfo.builder()
      .setSourceAction(FocusActionInfo.LOGICAL_NAVIGATION)
      .setNavigationAction(NavigationAction.Builder().setShouldContinueOutsideWeb(true).build())
      .build()
    val current = AccessibilityNodeInfoCompat.obtain().apply { isAccessibilityFocused = true }
    history.onPendingWebNavigationAction(pending, SystemClock.uptimeMillis(), null, current)
    val manager = FocusManagerInternal(null, null, null, history, null)
    assertTrue(manager.setAccessibilityFocus(current, false,
      FocusActionInfo.builder().setSourceAction(FocusActionInfo.LOGICAL_NAVIGATION).build(), null))
    assertNull(history.pendingWebFocusActionInfo)
  }

  @Test fun anUnsuccessfulMoveThroughFocusableItemsLetsTheCallerContinueSilently() {
    val service = Robolectric.buildService(SandFlyService::class.java).get()
    val feedback = mutableListOf<Feedback>()
    val actor = WebActor(service, null)
    actor.setPipeline(object : Pipeline.FeedbackReturner {
      override fun returnFeedback(value: Feedback): Boolean {
        feedback.add(value)
        return true
      }
    })
    val node = AccessibilityNodeInfo.obtain(View(service)).apply {
      addAction(AccessibilityNodeInfo.ACTION_NEXT_HTML_ELEMENT)
      ReflectionHelpers.callInstanceMethod<Any>(this, "setSealed",
        ReflectionHelpers.ClassParameter.from(Boolean::class.javaPrimitiveType!!, true))
    }
    shadowOf(node).setOnPerformActionListener { _, _ -> false }
    val start = AccessibilityNodeInfoCompat.wrap(node)
    val builder = NavigationAction.Builder()
      .setTarget(NavigationTarget.TARGET_HTML_ELEMENT_FOCUSABLE_ITEM)
      .setDirection(TraversalStrategy.SEARCH_FOCUS_FORWARD)

    assertFalse(actor.navigateToHtmlElement(start, builder.setShouldContinueOutsideWeb(true).build(), null))
    assertEquals(0, feedback.size)
    assertFalse(actor.navigateToHtmlElement(start, builder.setShouldContinueOutsideWeb(false).build(), null))
    assertEquals(1, feedback.size)
  }
}
