/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.screenreader.focusmanagement

import android.graphics.Rect
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.web.BrowseBuffer
import io.github.aaron_gh.sandfly.screenreader.web.BrowseItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class BrowseTargetTest {
  private class Node(vararg val results: Boolean) :
    AccessibilityNodeInfoCompat(AccessibilityNodeInfo.obtain(View(RuntimeEnvironment.getApplication()))) {
    var child: Node? = null
    var reads = 0

    init {
      text = "Details"
      extras.putCharSequence("AccessibilityNodeInfo.chromeRole", "button")
    }

    override fun refresh(): Boolean = results[reads++]
    override fun getChildCount(): Int = if (child == null) 0 else 1
    override fun getChild(index: Int): AccessibilityNodeInfoCompat? = if (index == 0) child else null
  }

  private fun target(original: Node, replacement: Node? = null): AccessibilityNodeInfoCompat? {
    val page = Node(true).apply { child = replacement }
    val item = BrowseItem(original, Rect(), listOf(page), true, "Details", path = intArrayOf(0))
    return FocusProcessorForLogicalNavigation.refreshedBrowseTarget(BrowseBuffer(page, listOf(item)), 0)
  }

  @Test
  fun aLiveTargetIsReadOnce() {
    val live = Node(true)
    assertSame(live, target(live))
    assertEquals(1, live.reads)
  }

  @Test
  fun aReplacementIsStillCheckedBeforeFocus() {
    val replacement = Node(true)
    assertSame(replacement, target(Node(false), replacement))
    assertEquals(1, replacement.reads)
    assertNull(target(Node(false), Node(false)))
  }

  @Test
  fun withoutAReplacementTheOriginalStillGetsItsSecondChance() {
    val returned = Node(false, true)
    assertSame(returned, target(returned))
    assertEquals(2, returned.reads)
    assertNull(target(Node(false, false)))
  }
}
