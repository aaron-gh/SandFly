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
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RuleScreenGridPointTest {
  private val context: Context = RuntimeEnvironment.getApplication()
  private val rule = RuleScreenGridPoint()

  private fun node(packageName: String): AccessibilityNodeInfoCompat =
    AccessibilityNodeInfoCompat.obtain().apply {
      this.packageName = packageName
      className = "android.widget.TextView"
      text = "Row 1, column 1"
    }

  @Test
  fun notShownWithoutTheGrid() {
    SharedPreferencesUtils.getSharedPreferences(context).edit().clear().commit()
    assertTrue(rule.isEnabled(context))
    for (node in listOf(node("com.example"), node(context.packageName))) {
      assertFalse(rule.accept(context, node))
      assertTrue(rule.getMenuItemsForNode(context, node, /* includeAncestors= */ true).isEmpty())
    }
  }

  @Test
  fun itIsAMenuOnlyCommandAndASandFlyMenuItem() {
    val value = context.getString(R.string.shortcut_value_name_grid_point)
    assertEquals("Name this point", Commands.find(context, value)?.label)
    val row = MenuCommands.rows(context).firstOrNull { it.value == value }
    assertNotNull(row)
    assertTrue(R.id.screen_grid_name_point_menu in row!!.ids)
    assertTrue(MenuCommands.isMenuOnly(context, value))
  }
}
