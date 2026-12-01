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

import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Checks which scrollable items Scroll up, down, left and right skip when they aren't focused. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ChangesValueWhenScrolledTest {

  private fun node(
    className: String,
    range: AccessibilityNodeInfo.RangeInfo? = null,
  ): AccessibilityNodeInfoCompat {
    val node = AccessibilityNodeInfo()
    node.className = className
    node.isScrollable = true
    node.addAction(AccessibilityAction.ACTION_SCROLL_FORWARD)
    node.addAction(AccessibilityAction.ACTION_SCROLL_BACKWARD)
    if (range != null) {
      node.addAction(AccessibilityAction.ACTION_SET_PROGRESS)
      node.rangeInfo = range
    }
    return AccessibilityNodeInfoCompat.wrap(node)
  }

  @Test
  fun seekBarChangesValue() {
    // As Tasker's max_tasks_seeker: a SeekBar with scroll forward and back.
    assertTrue(
      FocusProcessorForLogicalNavigation.changesValueWhenScrolled(
        node(
          "android.widget.SeekBar",
          AccessibilityNodeInfo.RangeInfo(
            AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_INT,
            0f,
            100f,
            10f,
          ),
        )
      )
    )
  }

  @Test
  fun numberPickerChangesValue() {
    assertTrue(
      FocusProcessorForLogicalNavigation.changesValueWhenScrolled(
        node("android.widget.NumberPicker")
      )
    )
  }

  @Test
  fun scrollViewDoesNotChangeValue() {
    assertFalse(
      FocusProcessorForLogicalNavigation.changesValueWhenScrolled(
        node("android.widget.ScrollView")
      )
    )
  }

  @Test
  fun listDoesNotChangeValue() {
    assertFalse(
      FocusProcessorForLogicalNavigation.changesValueWhenScrolled(
        node("androidx.recyclerview.widget.RecyclerView")
      )
    )
  }
}
