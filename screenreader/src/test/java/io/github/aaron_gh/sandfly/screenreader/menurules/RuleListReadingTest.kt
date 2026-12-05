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

package io.github.aaron_gh.sandfly.screenreader.menurules

import android.content.Context
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.commands.Commands
import io.github.aaron_gh.sandfly.screenreader.commands.MenuCommands
import io.github.aaron_gh.sandfly.screenreader.listreading.ListReading
import io.github.aaron_gh.sandfly.screenreader.listreading.ReadingLists
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RuleListReadingTest {
  private val context: Context = RuntimeEnvironment.getApplication()
  private val rule = RuleListReading(null)

  @Before
  @After
  fun clear() {
    FormFactorUtils.initialize(context)
    SharedPreferencesUtils.getSharedPreferences(context).edit().clear().commit()
    ReadingLists.removeAll(context)
  }

  private fun node(packageName: String, className: String): AccessibilityNodeInfoCompat =
    @Suppress("DEPRECATION")
    AccessibilityNodeInfoCompat.obtain().apply {
      this.packageName = packageName
      this.className = className
      viewIdResourceName = "$packageName:id/chat"
    }

  @Test
  fun aListShowsReadNewItemsAndThenStopReading() {
    val list = node("com.zhiliaoapp.musically", "android.widget.ListView")
    assertTrue(rule.isEnabled(context))
    assertTrue(rule.accept(context, list))
    val items = rule.getMenuItemsForNode(context, list, /* includeAncestors= */ true)
    assertEquals(listOf("Read new items in this list"), items.map { it.title.toString() })
    assertEquals(R.id.list_reading_menu, items[0].itemId)

    ReadingLists.add(context, ListReading.describe(list)!!)
    assertEquals(
      listOf("Stop reading new items in this list"),
      rule.getMenuItemsForNode(context, list, true).map { it.title.toString() },
    )
  }

  @Test
  fun notOutsideAListNorInSandFly() {
    assertFalse(rule.accept(context, node("com.example", "android.widget.TextView")))
    assertFalse(rule.accept(context, node(context.packageName, "android.widget.ListView")))
  }

  @Test
  fun theActionsMenuHasNoListReadingItem() {
    val list = node("com.zhiliaoapp.musically", "android.widget.ListView")
    val actions = CustomActionMenu(null, null)
    assertFalse(actions.accept(context, list))
    assertTrue(actions.getMenuItemsForNode(context, list, true).isEmpty())
  }

  @Test
  fun itIsACommandAndASandFlyMenuItem() {
    val value = context.getString(R.string.shortcut_value_toggle_list_reading)
    assertEquals("Read new items in this list", Commands.find(context, value)?.label)
    val row = MenuCommands.rows(context).firstOrNull { it.value == value }
    assertNotNull(row)
    assertTrue(R.id.list_reading_menu in row!!.ids)
    assertFalse(MenuCommands.isMenuOnly(context, value))
  }
}
