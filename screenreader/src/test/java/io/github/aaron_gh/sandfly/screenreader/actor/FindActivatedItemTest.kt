/*
 * Copyright 2026 SandFly contributors
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at https://www.apache.org/licenses/LICENSE-2.0
 */
package io.github.aaron_gh.sandfly.screenreader.actor

import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.AccessibilityFocusActionHistory.ActivatedItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Finding the activated list item again after Back, and how long that may take. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class FindActivatedItemTest {
  private val found = arrayOfNulls<ActivatedItem>(1)

  private fun node(vararg children: AccessibilityNodeInfo) =
    AccessibilityNodeInfo.obtain().apply {
      className = "android.widget.FrameLayout"
      packageName = "example.files"
      isVisibleToUser = true
      children.forEach { shadowOf(this).addChild(it) }
    }

  private fun row(name: String, top: Int) =
    node().apply {
      className = "android.view.ViewGroup"
      text = name
      isClickable = true
      isFocusable = true
      setBoundsInScreen(Rect(0, top, 1000, top + 100))
    }

  private fun folder(name: String, centerY: Int) =
    ActivatedItem(1, "android.view.ViewGroup", null, name, centerY)

  private fun find(root: AccessibilityNodeInfo, deadline: Long, vararg items: ActivatedItem) =
    FocusManagerInternal.findActivatedItem(
        AccessibilityNodeInfoCompat.wrap(root), items.toList(), found, IntArray(4), deadline)
      ?.unwrap()

  @Test
  fun theItemWhereItWasIsFound() {
    val music = row("Music", 300)
    val root = node(node(row("Music", 100), music, row("Music", 500)))
    val item = folder("Music", 350)
    assertEquals(music, find(root, Long.MAX_VALUE, item, folder("Home", 0)))
    assertEquals(item, found[0])
  }

  @Test
  fun theNearestItemIsFoundWhenTheListMoved() {
    val music = row("Music", 320)
    val root = node(node(row("Music", 100), music))
    assertEquals(music, find(root, Long.MAX_VALUE, folder("Music", 350)))
  }

  @Test
  fun theSearchStopsAtItsDeadline() {
    assertNull(find(node(row("Music", 300)), -1, folder("Music", 350)))
  }

  @Test
  fun theFirstSearchAfterBackGetsTheMostTime() {
    assertEquals(250, FocusManagerInternal.activatedItemSearchTime(0))
    assertEquals(150, FocusManagerInternal.activatedItemSearchTime(100))
    assertEquals(60, FocusManagerInternal.activatedItemSearchTime(240))
    assertEquals(60, FocusManagerInternal.activatedItemSearchTime(1000))
  }
}
