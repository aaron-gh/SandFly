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

package io.github.aaron_gh.sandfly.screenreader.compositor.roledescription

import android.view.View
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.compositor.GlobalVariables
import io.github.aaron_gh.sandfly.utils.monitor.CollectionState
import io.github.aaron_gh.sandfly.utils.monitor.InputModeTracker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * An app row at the bottom edge of the Google Play Store's Updates list, report #1156: the row is on
 * screen, but the app reports all its text as not visible and doesn't scroll it into view. Android
 * 12, since Robolectric doesn't read children with a prefetch, which is used on Android 13 and
 * later.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [32])
class HiddenTextOfFocusedItemTest {
  private val context = RuntimeEnvironment.getApplication()
  private lateinit var description: TreeNodesDescription

  @Before
  fun setUp() {
    val service = Robolectric.buildService(SandFlyService::class.java).get()
    val globalVariables = GlobalVariables(service, InputModeTracker(), CollectionState(), null)
    description =
      TreeNodesDescription(
        service,
        null,
        globalVariables,
        RoleDescriptionExtractor(service, null, globalVariables),
      )
  }

  // Each node gets a view of its own, so that nodes don't compare equal to each other.
  private fun node(className: String = "android.view.View", text: String? = null, visible: Boolean = true) =
    AccessibilityNodeInfo.obtain().apply {
      setSource(View(context))
      this.className = className
      packageName = "com.android.vending"
      isVisibleToUser = visible
      isImportantForAccessibility = true
      isEnabled = true
      this.text = text
    }

  private fun row(vararg children: AccessibilityNodeInfo) =
    node().apply {
      isFocusable = true
      isScreenReaderFocusable = true
      isClickable = true
      addAction(AccessibilityNodeInfo.ACTION_CLICK)
      children.forEach { shadowOf(this).addChild(it) }
    }

  private fun said(node: AccessibilityNodeInfo, eventType: Int) =
    description
      .aggregateNodeTreeDescription(
        AccessibilityNodeInfoCompat.wrap(node),
        AccessibilityEvent.obtain(eventType),
      )
      .toString()

  @Test
  fun focusedRowWithAllItsTextHiddenIsReadByThatText() {
    val row =
      row(
        node(text = "Gmail", visible = false),
        node(text = "20 MB", visible = false),
      )

    val said = said(row, AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED)

    assertTrue(said, said.contains("Gmail"))
    assertTrue(said, said.contains("20 MB"))
  }

  @Test
  fun hiddenTextOfARowWithVisibleTextIsLeftOut() {
    val row = row(node(text = "Gmail"), node(text = "20 MB", visible = false))

    assertEquals("Gmail", said(row, AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED))
  }

  @Test
  fun hiddenTextIsReadOnlyForFocus() {
    val row = row(node(text = "Gmail", visible = false))

    assertEquals("", said(row, AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED))
  }

  /** A collapsed Samsung notification with a hidden dismiss button, report #1182. */
  @Test
  fun hiddenButtonsOfARowAreLeftOut() {
    fun dismiss() =
      node(className = "android.widget.ImageButton", visible = false).apply {
        contentDescription = "veto"
        isClickable = true
        addAction(AccessibilityNodeInfo.ACTION_CLICK)
      }
    fun button() = node(className = "android.widget.Button", text = "Reply", visible = false)
    val focused = AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED

    assertEquals("", said(row(dismiss(), button()), focused))
    assertEquals("Messages", said(row(node(text = "Messages", visible = false), dismiss(), button()), focused))
  }

  @Test
  fun hiddenRowAndListsKeepTheirHiddenTextOut() {
    val focused = AccessibilityEvent.obtain(AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED)
    val hiddenRow = AccessibilityNodeInfoCompat.wrap(row().apply { isVisibleToUser = false })
    val list = AccessibilityNodeInfoCompat.wrap(node(className = "android.widget.ListView"))

    assertFalse(TreeNodesDescription.readsHiddenChildren(hiddenRow, focused))
    assertFalse(TreeNodesDescription.readsHiddenChildren(list, focused))
    assertTrue(TreeNodesDescription.readsHiddenChildren(AccessibilityNodeInfoCompat.wrap(row()), focused))
  }
}
