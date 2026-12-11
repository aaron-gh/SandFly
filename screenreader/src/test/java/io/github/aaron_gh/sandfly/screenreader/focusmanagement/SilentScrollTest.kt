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

package io.github.aaron_gh.sandfly.screenreader.focusmanagement

import android.graphics.Rect
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Checks when a list that sent no scroll event is taken as scrolled, as the OnePlus launcher. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SilentScrollTest {

  // Bounds the OnePlus launcher gave its icons off screen, past the left and the right edge.
  private val offLeft = Rect(0, 1530, -49, 1800)
  private val offRight = Rect(1129, 180, 1080, 450)

  @Test
  fun pivotThatMovedOffScreenInsideTheList_showsAScroll() {
    val list = node()
    assertTrue(scrolledSilently(list, hidden(node(list), offLeft)))
    assertTrue(scrolledSilently(list, hidden(node(list), offRight)))
  }

  @Test
  fun pivotHiddenWhereItWas_doesNotShowAScroll() {
    val list = node()
    val pivot = hidden(node(list), Rect(786, 1530, 1032, 1800))
    assertFalse(scrolledSilently(list, pivot))
  }

  @Test
  fun pivotCollapsedWhereItWas_doesNotShowAScroll() {
    val list = node()
    val pivot = hidden(node(list), Rect(786, 1530, 1032, 1530))
    assertFalse(scrolledSilently(list, pivot))
  }

  @Test
  fun pivotCollapsedAtTheListsEdge_doesNotShowAScroll() {
    val list = node()
    assertFalse(scrolledSilently(list, hidden(node(list), Rect(48, 0, 1032, 0))))
    assertFalse(scrolledSilently(list, hidden(node(list), Rect(48, 2244, 1032, 2244))))
    assertFalse(scrolledSilently(list, hidden(node(list), Rect(0, 1530, 0, 1800))))
  }

  @Test
  fun listBelowAToolbar_pivotPastItsTopShowsAScroll_oneAtItsTopDoesNot() {
    val list = node()
    list.unwrap().setBoundsInScreen(Rect(0, 288, 1080, 2244))
    assertTrue(scrolledSilently(list, hidden(node(list), Rect(48, 288, 1032, 250))))
    assertFalse(scrolledSilently(list, hidden(node(list), Rect(48, 288, 1032, 288))))
  }

  @Test
  fun pivotNoLongerInsideTheList_doesNotShowAScroll() {
    val list = node()
    val pivot = hidden(node(node()), offLeft)
    assertFalse(scrolledSilently(list, pivot))
  }

  @Test
  fun pivotNotShownWhenTheScrollStarted_doesNotShowAScroll() {
    val list = node()
    val pivot = hidden(node(list), offLeft)
    assertFalse(scrolledSilently(list, pivot, shownAtStart = false))
  }

  @Test
  fun listKnownToSendOneScrollEventForAPage_doesNotShowAScroll() {
    val list = node()
    val pivot = hidden(node(list), offLeft)
    assertFalse(scrolledSilently(list, pivot, oneEventList = true))
  }

  @Test
  fun pivotStillShown_doesNotShowAScroll() {
    val list = node()
    val pivot = node(list)
    pivot.unwrap().setBoundsInScreen(Rect(786, 1400, 1032, 1670))
    assertFalse(scrolledSilently(list, pivot))
  }

  private fun scrolledSilently(
    list: AccessibilityNodeInfoCompat,
    pivot: AccessibilityNodeInfoCompat,
    shownAtStart: Boolean = true,
    oneEventList: Boolean = false,
  ): Boolean =
    FocusProcessorForLogicalNavigation.scrolledSilently(list, pivot, shownAtStart, oneEventList)

  private fun hidden(node: AccessibilityNodeInfoCompat, bounds: Rect): AccessibilityNodeInfoCompat {
    node.unwrap().isVisibleToUser = false
    node.unwrap().setBoundsInScreen(bounds)
    return node
  }

  private fun node(parent: AccessibilityNodeInfoCompat? = null): AccessibilityNodeInfoCompat {
    val raw = AccessibilityNodeInfo.obtain()
    // Distinct sources keep the nodes unequal.
    raw.setSource(View(RuntimeEnvironment.getApplication()))
    raw.className = "android.view.View"
    raw.isVisibleToUser = true
    raw.setBoundsInScreen(Rect(0, 0, 1080, 2244))
    val node = AccessibilityNodeInfoCompat.wrap(raw)
    if (parent != null) {
      shadowOf(parent.unwrap()).addChild(raw)
    }
    return node
  }
}
