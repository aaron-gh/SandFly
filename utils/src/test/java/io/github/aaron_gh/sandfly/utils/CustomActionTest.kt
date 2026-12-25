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

package io.github.aaron_gh.sandfly.utils

import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CustomActionTest {
  private fun isCustom(id: Int, label: CharSequence?) =
    AccessibilityNodeInfoUtils.isCustomAction(AccessibilityActionCompat(id, label))

  @Test
  fun actionWithAnAppsOwnIdIsCustom() {
    assertTrue(isCustom(0x7f0a0001, "Archive"))
  }

  @Test
  fun labelledActionWithAnUnusedAndroidIdIsCustom() {
    assertTrue(isCustom(android.R.id.button1, "Archive"))
    assertTrue(isCustom(android.R.id.copy, "Copy link"))
    // An ID of another of Android's resource types, such as a string.
    assertTrue(isCustom(android.R.string.ok, "Confirm"))
  }

  @Test
  fun androidsOwnActionsAreNotCustomEvenWithALabel() {
    assertFalse(isCustom(AccessibilityNodeInfoCompat.ACTION_CLICK, "Open"))
    assertFalse(isCustom(android.R.id.accessibilityActionShowOnScreen, "Show"))
    assertFalse(isCustom(android.R.id.accessibilityActionPageDown, "Next page"))
    assertFalse(isCustom(AccessibilityActionCompat.ACTION_SCROLL_IN_DIRECTION.id, "Scroll"))
  }

  @Test
  @Config(sdk = [30])
  fun actionsOfNewerAndroidVersionsKnownToAndroidXAreNotCustom() {
    assertFalse(isCustom(AccessibilityActionCompat.ACTION_DRAG_START.id, "Drag"))
    assertFalse(isCustom(AccessibilityActionCompat.ACTION_SCROLL_IN_DIRECTION.id, "Scroll"))
  }

  @Test
  fun actionWithAnAndroidIdAndNoLabelIsNotCustom() {
    assertFalse(isCustom(android.R.id.button1, null))
    assertFalse(isCustom(android.R.id.button1, ""))
  }

  @Test
  fun customActionsOfAnItemIncludeOnesWithAndroidIds() {
    val node = AccessibilityNodeInfoCompat.obtain()
    node.addAction(AccessibilityActionCompat.ACTION_CLICK)
    node.addAction(AccessibilityActionCompat(android.R.id.button1, "Archive"))
    node.addAction(AccessibilityActionCompat(0x7f0a0001, "Delete"))
    assertEquals(
      listOf("Archive", "Delete"),
      AccessibilityNodeInfoUtils.getCustomActions(node).map { it.label.toString() },
    )
  }
}
