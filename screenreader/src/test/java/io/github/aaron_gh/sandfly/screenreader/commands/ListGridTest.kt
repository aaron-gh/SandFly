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

package io.github.aaron_gh.sandfly.screenreader.commands

import android.content.Context
import android.content.SharedPreferences
import io.github.aaron_gh.sandfly.screenreader.macros.Macros
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ListGridTest {
  private lateinit var context: Context
  private lateinit var prefs: SharedPreferences

  @Before
  fun setUp() {
    context = RuntimeEnvironment.getApplication()
    FormFactorUtils.initialize(context)
    prefs = context.getSharedPreferences("list_grid_test", Context.MODE_PRIVATE)
    prefs.edit().clear().commit()
  }

  @Test
  fun listsShowAsListsByDefault() {
    assertFalse(ListGrid.isMacros(prefs))
    assertFalse(ListGrid.isMenu(prefs, CommandMenus.SANDFLY_MENU))
    assertFalse(ListGrid.isFolder(prefs, "f"))
  }

  @Test
  fun eachMenuHasItsOwnChoice() {
    ListGrid.setMenu(prefs, CommandMenus.SANDFLY_MENU, true)
    ListGrid.setMenu(prefs, "custom", true)
    ListGrid.setMenu(prefs, "custom", false)
    assertTrue(ListGrid.isMenu(prefs, CommandMenus.SANDFLY_MENU))
    assertFalse(ListGrid.isMenu(prefs, "custom"))
    // Folders have IDs of their own, apart from menus.
    assertFalse(ListGrid.isFolder(prefs, CommandMenus.SANDFLY_MENU))
    ListGrid.setMenu(prefs, CommandMenus.SANDFLY_MENU, false)
    assertFalse(prefs.contains(ListGrid.MENUS_KEY))
  }

  @Test
  fun macrosScreensHaveOneChoice() {
    ListGrid.setMacros(prefs, true)
    assertTrue(ListGrid.isMacros(prefs))
    ListGrid.setMacros(prefs, false)
    assertFalse(prefs.contains(ListGrid.MACROS_KEY))
  }

  @Test
  fun wideScreensHaveMoreColumns() {
    assertEquals(2, ListGrid.columns(360))
    assertEquals(2, ListGrid.columns(599))
    assertEquals(3, ListGrid.columns(600))
  }

  @Test
  fun deletingACustomMenuForgetsItsChoice() {
    val menu = CommandMenus.Menu(CommandMenus.newId(), "Mine", emptyList())
    CommandMenus.writeCustom(prefs, listOf(menu))
    ListGrid.setMenu(prefs, menu.id, true)
    CommandMenus.delete(prefs, menu.id)
    assertFalse(ListGrid.isMenu(prefs, menu.id))
  }

  @Test
  fun deletingAMacroFolderForgetsItsChoice() {
    Macros.addFolder(prefs, "Messages", null)
    Macros.addFolder(prefs, "Calls", null)
    val messages = Macros.findFolder(prefs, null, "Messages")!!.id!!
    val calls = Macros.findFolder(prefs, null, "Calls")!!.id!!
    ListGrid.setFolder(prefs, messages, true)
    ListGrid.setFolder(prefs, calls, true)
    Macros.deleteFolder(prefs, null, "Messages")
    Macros.unassignFolderIfGone(context, prefs, messages)
    Macros.unassignFolderIfGone(context, prefs, calls)
    assertFalse(ListGrid.isFolder(prefs, messages))
    assertTrue(ListGrid.isFolder(prefs, calls))
  }
}
