/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.screenreader.compositor

import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionInfo
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class RefreshedBrowseTargetTest {
  private val node = AccessibilityNodeInfoCompat.wrap(
    AccessibilityNodeInfo.obtain(View(RuntimeEnvironment.getApplication()))
  )

  private fun action(refreshed: Boolean, source: Int = FocusActionInfo.LOGICAL_NAVIGATION) =
    FocusActionInfo.builder().setSourceAction(source).setBrowseTargetRefreshed(refreshed).build()

  @Test
  fun onlyThisActionsSuccessfulReadCanSupplyEarlySpeech() {
    val refreshed = action(true)
    assertTrue(EventFilter.canUseBrowseRead(node, refreshed))
    assertFalse(EventFilter.canUseBrowseRead(node, action(false)))
    assertFalse(EventFilter.canUseBrowseRead(node, FocusActionInfo.Builder(refreshed).build()))
    assertFalse(EventFilter.canUseBrowseRead(node, action(true, FocusActionInfo.TOUCH_EXPLORATION)))
  }

  @Test
  fun aRefocusMayHaveChangedTheItemByClearingFocusFirst() {
    node.isAccessibilityFocused = true
    assertFalse(EventFilter.canUseBrowseRead(node, action(true)))
  }
}
