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

package io.github.aaron_gh.sandfly.material.preference

import android.app.Activity
import android.os.Looper
import android.view.View
import android.view.accessibility.AccessibilityManager
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction
import android.widget.Button
import android.widget.FrameLayout
import androidx.preference.Preference
import androidx.preference.PreferenceGroupAdapter
import androidx.preference.PreferenceManager
import androidx.preference.PreferenceRecyclerViewAccessibilityDelegate
import androidx.preference.PreferenceViewHolder
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** The accessibility delegate of a collapsible category's row in a settings list. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CollapsibleCategoryDelegateTest {
  private val activity = Robolectric.buildActivity(Activity::class.java).setup().get()

  private fun category(key: String, collapsible: Boolean): AccessibilitySuitePreferenceCategory {
    val screen = PreferenceManager(activity).createPreferenceScreen(activity)
    val category = AccessibilitySuitePreferenceCategory(activity).apply { this.key = key }
    screen.addPreference(category)
    category.addPreference(Preference(activity).apply { this.key = "$key.child" })
    if (collapsible) {
      category.setCollapsible("Collapsed", "Expanded")
    }
    return category
  }

  private fun idle() = shadowOf(Looper.getMainLooper()).idle()

  private fun RecyclerView.layOut() {
    measure(
      View.MeasureSpec.makeMeasureSpec(480, View.MeasureSpec.EXACTLY),
      View.MeasureSpec.makeMeasureSpec(800, View.MeasureSpec.EXACTLY),
    )
    layout(0, 0, 480, 800)
    idle()
  }

  private fun View.hasAction(action: AccessibilityAction): Boolean =
    createAccessibilityNodeInfo().actionList.contains(action)

  @Test
  fun rowBoundAgainInTheListHasItsActionsWithoutALoop() {
    shadowOf(activity.getSystemService(AccessibilityManager::class.java)).setEnabled(true)
    val category = category("loop", collapsible = true)
    val list =
      RecyclerView(activity).apply {
        layoutManager = LinearLayoutManager(activity)
        // Without change animations, a changed row is bound again in the same view.
        itemAnimator = null
        adapter = PreferenceGroupAdapter(category.parent!!)
      }
    activity.setContentView(list)
    list.layOut()
    val row = list.getChildAt(0)
    repeat(3) {
      list.adapter!!.notifyItemChanged(0)
      list.layOut()
    }
    assertEquals(row, list.getChildAt(0))

    val info = row.createAccessibilityNodeInfo()
    assertEquals(Button::class.java.name, info.className)
    assertTrue(info.actionList.contains(AccessibilityAction.ACTION_EXPAND))

    assertTrue(row.performAccessibilityAction(AccessibilityNodeInfo.ACTION_EXPAND, null))
    assertFalse(category.isCollapsed)
  }

  /** A list as PreferenceFragmentCompat makes it, whose delegate replaces the row's own. */
  @Suppress("DEPRECATION")
  private fun settingsList(category: AccessibilitySuitePreferenceCategory): RecyclerView =
    RecyclerView(activity).apply {
      layoutManager = LinearLayoutManager(activity)
      itemAnimator = null
      setAccessibilityDelegateCompat(PreferenceRecyclerViewAccessibilityDelegate(this))
      adapter = PreferenceGroupAdapter(category.parent!!)
    }

  @Test
  fun rowInASettingsListHasItsStateAndActions() {
    shadowOf(activity.getSystemService(AccessibilityManager::class.java)).setEnabled(true)
    val category = category("settings", collapsible = true)
    val list = settingsList(category)
    activity.setContentView(list)
    list.layOut()

    val collapsed = list.getChildAt(0).createAccessibilityNodeInfo()
    assertEquals(Button::class.java.name, collapsed.className)
    assertTrue(collapsed.actionList.contains(AccessibilityAction.ACTION_EXPAND))
    assertFalse(collapsed.actionList.contains(AccessibilityAction.ACTION_COLLAPSE))

    assertTrue(list.getChildAt(0).performAccessibilityAction(AccessibilityNodeInfo.ACTION_EXPAND, null))
    assertFalse(category.isCollapsed)
    list.layOut()

    val expanded = list.getChildAt(0).createAccessibilityNodeInfo()
    assertEquals(Button::class.java.name, expanded.className)
    assertTrue(expanded.actionList.contains(AccessibilityAction.ACTION_COLLAPSE))
    assertFalse(expanded.actionList.contains(AccessibilityAction.ACTION_EXPAND))

    assertTrue(list.getChildAt(0).performAccessibilityAction(AccessibilityNodeInfo.ACTION_COLLAPSE, null))
    assertTrue(category.isCollapsed)
  }

  @Test
  fun rowReusedForACategoryThatDoesNotCollapseHasNoCollapseActions() {
    val row = FrameLayout(activity)
    val holder = PreferenceViewHolder.createInstanceForTests(row)
    category("first", collapsible = true).onBindViewHolder(holder)
    idle()
    assertTrue(row.hasAction(AccessibilityAction.ACTION_EXPAND))

    category("second", collapsible = false).onBindViewHolder(holder)
    idle()

    assertFalse(row.hasAction(AccessibilityAction.ACTION_EXPAND))
    assertFalse(row.hasAction(AccessibilityAction.ACTION_COLLAPSE))
  }
}
