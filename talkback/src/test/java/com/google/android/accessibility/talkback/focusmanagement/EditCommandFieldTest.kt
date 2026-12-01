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

package com.google.android.accessibility.talkback.focusmanagement

import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class EditCommandFieldTest {
  private var nextId = 1L
  private var top = 0

  private inner class Node(info: AccessibilityNodeInfo) : AccessibilityNodeInfoCompat(info) {
    val kids = ArrayList<Node>()
    var up: Node? = null

    fun add(vararg children: Node): Node {
      for (child in children) {
        kids.add(child)
        child.up = this
      }
      return this
    }

    override fun getChildCount(): Int = kids.size

    override fun getChild(index: Int): AccessibilityNodeInfoCompat? = kids[index]

    override fun getParent(): AccessibilityNodeInfoCompat? = up
  }

  /** A node below the one made before it, so that the reading order is the order made. */
  private fun node(
    className: String,
    editable: Boolean = false,
    visible: Boolean = true,
    enabled: Boolean = true,
  ): Node {
    val info = AccessibilityNodeInfo.obtain()
    ReflectionHelpers.setField(info, "mSourceNodeId", nextId++)
    info.setBoundsInScreen(Rect(0, top, 500, top + 100))
    top += 100
    info.className = className
    info.isEditable = editable
    info.isVisibleToUser = visible
    info.isEnabled = enabled
    info.isFocusable = true
    return Node(info)
  }

  private fun field(visible: Boolean = true, enabled: Boolean = true) =
    node("android.widget.EditText", editable = true, visible = visible, enabled = enabled)

  private fun text() = node("android.widget.TextView")

  private fun layout(): Node {
    val root = node("android.widget.FrameLayout")
    root.setBoundsInScreen(Rect(0, 0, 500, 2000))
    root.isFocusable = false
    return root
  }

  @Test
  fun takesTheFieldWithInputFocusWithoutReadingTheScreen() {
    val focused = field()
    var read = false
    val found =
      EditCommandField.find(focused) {
        read = true
        null
      }
    assertSame(focused, found)
    assertEquals(false, read)
  }

  @Test
  fun takesTheFirstFieldOnScreenWhenInputFocusIsNoField() {
    val root = layout()
    val first = field()
    val second = field()
    root.add(text(), first, text(), second)
    assertEquals(first, EditCommandField.find(text()) { root })
    assertEquals(first, EditCommandField.find(null) { root })
  }

  @Test
  fun takesTheOnlyField() {
    val root = layout()
    val only = field()
    root.add(text(), text(), only)
    assertEquals(only, EditCommandField.find(null) { root })
  }

  @Test
  fun skipsHiddenAndDisabledFields() {
    val root = layout()
    val usable = field()
    root.add(field(visible = false), field(enabled = false), usable)
    assertEquals(usable, EditCommandField.find(field(visible = false)) { root })
  }

  @Test
  fun findsNothingWithoutAField() {
    val root = layout()
    root.add(text(), text())
    assertNull(EditCommandField.find(null) { root })
    assertNull(EditCommandField.find(null) { null })
  }
}
