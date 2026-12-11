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

package io.github.aaron_gh.sandfly.screenreader.compositor

import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SelectedWithoutChoiceTest {
  @Test
  fun systemUiControlsAllSelectedAreSelectedWithoutChoice() {
    val clear = node(SYSTEM_UI, BUTTON, selected = true)
    parent(clear, node(SYSTEM_UI, BUTTON, selected = true))

    assertTrue(AccessibilityNodeFeedbackUtils.isSelectedWithoutChoice(wrap(clear)))
  }

  @Test
  fun systemUiControlWithoutSiblingsIsSelectedWithoutChoice() {
    val clear = node(SYSTEM_UI, BUTTON, selected = true)
    parent(clear, node(SYSTEM_UI, TEXT, selected = false))

    assertTrue(AccessibilityNodeFeedbackUtils.isSelectedWithoutChoice(wrap(clear)))
  }

  @Test
  fun systemUiTabChosenFromUnselectedTabsIsSelected() {
    val tab = node(SYSTEM_UI, TAB, selected = true)
    parent(tab, node(SYSTEM_UI, TAB, selected = false))

    assertFalse(AccessibilityNodeFeedbackUtils.isSelectedWithoutChoice(wrap(tab)))
  }

  @Test
  fun appControlsAreSelectedAsBefore() {
    val button = node(APP, BUTTON, selected = true)
    parent(button, node(APP, BUTTON, selected = true))

    assertFalse(AccessibilityNodeFeedbackUtils.isSelectedWithoutChoice(wrap(button)))
  }

  private fun node(packageName: String, className: String, selected: Boolean) =
    AccessibilityNodeInfo().apply {
      this.packageName = packageName
      this.className = className
      isSelected = selected
      isVisibleToUser = true
    }

  private fun parent(vararg children: AccessibilityNodeInfo) =
    AccessibilityNodeInfo().apply {
      packageName = children.first().packageName
      children.forEach { shadowOf(this).addChild(it) }
    }

  private fun wrap(node: AccessibilityNodeInfo) = AccessibilityNodeInfoCompat.wrap(node)

  private companion object {
    const val SYSTEM_UI = "com.android.systemui"
    const val APP = "com.example.app"
    const val BUTTON = "android.widget.Button"
    const val TEXT = "android.widget.TextView"
    const val TAB = "android.widget.LinearLayout"
  }
}
