/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils

import android.graphics.Rect
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ReplacedWindowFocusTest {
  @After
  fun tearDown() = AccessibilityNodeInfoUtils.setReplacedWindow(AccessibilityWindowInfoUtils.WINDOW_ID_NONE)

  private fun button(windowId: Int) =
    AccessibilityNodeInfo.obtain().apply {
      setSource(View(RuntimeEnvironment.getApplication()))
      className = "android.widget.Button"
      packageName = "example.app"
      isVisibleToUser = true
      isImportantForAccessibility = true
      isClickable = true
      isFocusable = true
      addAction(AccessibilityNodeInfo.ACTION_CLICK)
      setBoundsInScreen(Rect(100, 100, 200, 200))
      text = "Start"
      AccessibilityNodeInfo::class.java.getDeclaredField("mWindowId").apply { isAccessible = true }.setInt(this, windowId)
    }

  private fun accepts(node: AccessibilityNodeInfo) =
    AccessibilityNodeInfoUtils.shouldFocusNode(AccessibilityNodeInfoCompat.wrap(node))

  @Test
  fun nodesOfTheReplacedWindowTakeNoFocus() {
    val app = button(windowId = 7)
    val keyboard = button(windowId = 8)
    assertTrue(accepts(app))
    AccessibilityNodeInfoUtils.setReplacedWindow(7)
    assertFalse(accepts(app))
    assertNull(AccessibilityNodeInfoUtils.findFocusFromHover(AccessibilityNodeInfoCompat.wrap(app)))
    assertTrue(accepts(keyboard))
    assertEquals(
      AccessibilityNodeInfoCompat.wrap(keyboard),
      AccessibilityNodeInfoUtils.findFocusFromHover(AccessibilityNodeInfoCompat.wrap(keyboard)),
    )
  }

  @Test
  fun nodesTakeFocusAgainOnceNoWindowIsReplaced() {
    val app = button(windowId = 7)
    AccessibilityNodeInfoUtils.setReplacedWindow(7)
    AccessibilityNodeInfoUtils.setReplacedWindow(AccessibilityWindowInfoUtils.WINDOW_ID_NONE)
    assertTrue(accepts(app))
  }
}
