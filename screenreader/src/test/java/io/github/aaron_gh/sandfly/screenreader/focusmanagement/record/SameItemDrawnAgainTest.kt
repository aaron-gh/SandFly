/*
 * Copyright 2026 SandFly contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License. You may obtain a copy of
 * the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations under
 * the License.
 */

package io.github.aaron_gh.sandfly.screenreader.focusmanagement.record

import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Report 1141: Cricbuzz binds the rows of its commentary list again while an item is read. The row
 * that had focus is replaced by a new node with the same text at the same place, and focus put back
 * on it read the item again from the beginning. The new node is recognised as the same item, so
 * that focus is put back without speaking it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SameItemDrawnAgainTest {

  private class Node(label: String?, className: String) :
    AccessibilityNodeInfoCompat(
      AccessibilityNodeInfo.obtain(View(RuntimeEnvironment.getApplication()))
    ) {
    var owner: Node? = null
    val children = mutableListOf<Node>()

    init {
      text = label
      this.className = className
      packageName = "com.cricbuzz.android"
      isVisibleToUser = true
      isEnabled = true
    }

    fun add(vararg nodes: Node) = nodes.forEach {
      it.owner = this
      children.add(it)
    }

    override fun refresh() = true

    override fun getParent(): AccessibilityNodeInfoCompat? = owner

    override fun getParent(prefetchingStrategy: Int): AccessibilityNodeInfoCompat? = owner

    override fun getChildCount() = children.size

    override fun getChild(index: Int): AccessibilityNodeInfoCompat? = children.getOrNull(index)

    override fun getChild(index: Int, prefetchingStrategy: Int) = getChild(index)
  }

  /** A commentary row: a layout without text of its own, with the ball and its description. */
  private fun row(
    ball: String,
    description: String,
    list: Node,
  ): Node =
    Node(null, "android.widget.RelativeLayout").apply {
      viewIdResourceName = "com.cricbuzz.android:id/constraintLayout"
      isFocusable = true
      isClickable = true
      add(
        Node(ball, "android.widget.TextView"),
        Node(description, "android.widget.TextView"),
      )
      list.add(this)
    }

  private fun list() = Node(null, "androidx.recyclerview.widget.RecyclerView")

  private fun record(node: AccessibilityNodeInfoCompat) =
    FocusActionRecord(
      node,
      FocusActionInfo.builder().setSourceAction(FocusActionInfo.LOGICAL_NAVIGATION).build(),
      /* actionTime= */ 1000,
    )

  @Test
  fun rowBoundAgainWithTheSameText_isTheSameItem() {
    val list = list()
    val focused = row("28.1", "Gurnoor Brar to Kusal Mendis, no run", list)
    val record = record(focused)
    val boundAgain = row("28.1", "Gurnoor Brar to Kusal Mendis, no run", list())

    assertTrue(record.isSameItemDrawnAgain(boundAgain))
  }

  @Test
  fun rowWithOtherText_isNotTheSameItem() {
    val list = list()
    val focused = row("28.1", "Gurnoor Brar to Kusal Mendis, no run", list)
    val record = record(focused)
    val other = row("28.2", "Gurnoor Brar to Kusal Mendis, 1 run", list())

    assertFalse(record.isSameItemDrawnAgain(other))
  }

  @Test
  fun noNode_isNotTheSameItem() {
    val record = record(row("28.1", "Gurnoor Brar to Kusal Mendis, no run", list()))

    assertFalse(record.isSameItemDrawnAgain(null))
  }

  /**
   * Report 1145: the list binds the focused row's view again with the same text. The node is the
   * one focused, but focus was taken off it.
   */
  @Test
  fun sameNodeBoundAgainWithTheSameText_isTheSameItem() {
    val focused = row("28.1", "Gurnoor Brar to Kusal Mendis, no run", list())
    val record = record(focused)

    assertTrue(record.isSameItemDrawnAgain(focused))
  }

  @Test
  fun sameNodeBoundToAnotherRow_isNotTheSameItem() {
    val focused = row("28.1", "Gurnoor Brar to Kusal Mendis, no run", list())
    val record = record(focused)
    focused.children[0].text = "28.2"
    focused.children[1].text = "Gurnoor Brar to Kusal Mendis, 1 run"

    assertFalse(record.isSameItemDrawnAgain(focused))
  }

  /** The record's node is refreshed in place when focus is restored from it. */
  @Test
  fun sameNodeWithChangedState_isNotTheSameItem() {
    val focused = row("Notifications", "Match updates", list())
    val record = record(focused)
    focused.isCheckable = true
    focused.isChecked = true

    assertFalse(record.isSameItemDrawnAgain(focused))
  }

  @Test
  fun rowWithChangedState_isNotTheSameItem() {
    val focused = row("Notifications", "Match updates", list())
    val record = record(focused)
    val toggled =
      row("Notifications", "Match updates", list()).apply {
        isCheckable = true
        isChecked = true
      }

    assertFalse(record.isSameItemDrawnAgain(toggled))
  }

  @Test
  fun nodeOfAnotherKind_isNotTheSameItem() {
    val focused = row("28.1", "Gurnoor Brar to Kusal Mendis, no run", list())
    val record = record(focused)
    val other =
      row("28.1", "Gurnoor Brar to Kusal Mendis, no run", list()).apply {
        viewIdResourceName = "com.cricbuzz.android:id/header"
      }

    assertFalse(record.isSameItemDrawnAgain(other))
  }

  @Test
  fun recoveringAVisibleItemDoesNotWaitForAnUnfinishedHistoryRead() {
    val focused = Node("Long message", "android.widget.TextView")
    val pending = ArrayList<Runnable>()
    val record = FocusActionRecord(
      focused,
      FocusActionInfo.builder().setSourceAction(FocusActionInfo.LOGICAL_NAVIGATION).build(),
      1000,
      java.util.concurrent.Executor { pending.add(it) },
      null,
    )
    assertTrue(record.isPathCapturePending)
    assertFalse(record.matchesReadyRecordedItem(focused))
    pending.single().run()
    assertTrue(record.matchesReadyRecordedItem(focused))
    focused.text = "Different message"
    assertFalse(record.matchesReadyRecordedItem(focused))
  }

  @Test
  fun itemWithoutText_isNeverTheSameItem() {
    val focused = Node(null, "android.widget.ImageView").apply { list().add(this) }
    val record = record(focused)
    val other = Node(null, "android.widget.ImageView").apply { list().add(this) }

    assertFalse(record.isSameItemDrawnAgain(other))
  }
}
