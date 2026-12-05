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
@Config(sdk = [35])
class VisibleDescendantTest {
  private fun node(visible: Boolean = true, vararg children: AccessibilityNodeInfo) =
    AccessibilityNodeInfo.obtain().apply {
      className = "android.view.View"
      packageName = "example.app"
      isVisibleToUser = visible
      children.forEach { shadowOf(this).addChild(it) }
    }

  private fun target(visible: Boolean = true) = node(visible).apply { viewIdResourceName = "app:id/target" }

  private val isTarget =
    Filter.node { it.viewIdResourceName == "app:id/target" }

  private fun found(root: AccessibilityNodeInfo, maxNodes: Int = 150) =
    AccessibilityNodeInfoUtils.hasMatchingVisibleDescendant(
      AccessibilityNodeInfoCompat.wrap(root),
      isTarget,
      maxNodes,
    )

  @Test
  fun findsAMatchOnTheShownPage() {
    assertTrue(found(node(true, node(true, node(true, target())))))
  }

  @Test
  fun skipsPagesThatAreNotShown() {
    val hiddenPage = node(false, node(true, target()))
    val shownPage = node(true, node(true), node(true))
    assertFalse(found(node(true, shownPage, hiddenPage)))
  }

  @Test
  fun stopsAtTheLimit() {
    val wide = node(true, *Array(20) { node(true) }, target())
    assertFalse(found(wide, maxNodes = 10))
    assertTrue(found(wide, maxNodes = 30))
  }
}
