/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.screenreader.focusmanagement

import android.graphics.Rect
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.web.BrowseBuffer
import io.github.aaron_gh.sandfly.screenreader.web.BrowseItem
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** A move whose item the page removed goes on to the next item still on the page. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BrowseItemGoneTest {
  private class Node(private val live: Boolean) :
    AccessibilityNodeInfoCompat(AccessibilityNodeInfo.obtain(View(RuntimeEnvironment.getApplication()))) {
    var reads = 0

    override fun refresh(): Boolean {
      reads++
      return live
    }
  }

  private fun pageOf(vararg nodes: Node): BrowseBuffer {
    val page = Node(true)
    return BrowseBuffer(page, nodes.map { BrowseItem(it, Rect(), listOf(page), true) })
  }

  @Test
  fun theNextItemStillOnThePageIsTakenInTheMovesDirection() {
    val page = pageOf(Node(true), Node(false), Node(false), Node(true), Node(true))
    assertEquals(3, FocusProcessorForLogicalNavigation.liveItemAfter(page, 1, true))
    assertEquals(0, FocusProcessorForLogicalNavigation.liveItemAfter(page, 2, false))
  }

  @Test
  fun noItemPastTheEndOfThePage() {
    val last = Node(true)
    val page = pageOf(Node(true), Node(false), last)
    assertEquals(-1, FocusProcessorForLogicalNavigation.liveItemAfter(page, 2, true))
    assertEquals(0, last.reads)
  }

  @Test
  fun aFewItemsAreTriedAtMost() {
    val nodes = Array(8) { Node(it == 7) }
    val page = pageOf(*nodes)
    assertEquals(-1, FocusProcessorForLogicalNavigation.liveItemAfter(page, 0, true))
    assertEquals(0, nodes[5].reads)
    assertEquals(1, nodes[4].reads)
  }
}
