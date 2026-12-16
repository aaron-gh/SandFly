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
  fun automaticColumnsFollowTheScreenWidth() {
    assertEquals(2, ListGrid.columns(360, ListGrid.AUTOMATIC))
    assertEquals(3, ListGrid.columns(600, ListGrid.AUTOMATIC))
  }

  @Test
  fun chosenColumnsDontDependOnTheScreenWidth() {
    assertEquals(5, ListGrid.columns(360, 5))
    assertEquals(2, ListGrid.columns(800, 2))
    assertEquals(6, ListGrid.columns(600, 6))
  }

  @Test
  fun columnsOutsideTheRangeAreAutomatic() {
    assertEquals(2, ListGrid.columns(360, 1))
    assertEquals(3, ListGrid.columns(600, 7))
    assertEquals(2, ListGrid.columns(360, -1))
  }

  @Test
  fun columnChoicesAreAutomaticThenTwoToSix() {
    assertEquals(listOf(ListGrid.AUTOMATIC, 2, 3, 4, 5, 6), ListGrid.choices)
  }

  @Test
  fun columnsAreAutomaticByDefault() {
    assertEquals(ListGrid.AUTOMATIC, ListGrid.macrosColumns(prefs))
    assertEquals(ListGrid.AUTOMATIC, ListGrid.menuColumns(prefs, CommandMenus.SANDFLY_MENU))
    assertEquals(ListGrid.AUTOMATIC, ListGrid.folderColumns(prefs, "f"))
  }

  @Test
  fun macrosScreensHaveOneColumnCount() {
    ListGrid.setMacrosColumns(prefs, 4)
    assertEquals(4, ListGrid.macrosColumns(prefs))
    ListGrid.setMacrosColumns(prefs, ListGrid.AUTOMATIC)
    assertFalse(prefs.contains(ListGrid.MACROS_COLUMNS_KEY))
    ListGrid.setMacrosColumns(prefs, 9)
    assertFalse(prefs.contains(ListGrid.MACROS_COLUMNS_KEY))
  }

  @Test
  fun eachMenuHasItsOwnColumnCount() {
    ListGrid.setMenuColumns(prefs, CommandMenus.SANDFLY_MENU, 4)
    ListGrid.setMenuColumns(prefs, "custom", 5)
    ListGrid.setMenuColumns(prefs, "custom", 6)
    assertEquals(4, ListGrid.menuColumns(prefs, CommandMenus.SANDFLY_MENU))
    assertEquals(6, ListGrid.menuColumns(prefs, "custom"))
    assertEquals(2, prefs.getStringSet(ListGrid.MENU_COLUMNS_KEY, null)!!.size)
    // An ID that starts like another one doesn't take its count.
    assertEquals(ListGrid.AUTOMATIC, ListGrid.menuColumns(prefs, "cust"))
    // Folders have counts of their own, apart from menus.
    assertEquals(ListGrid.AUTOMATIC, ListGrid.folderColumns(prefs, "custom"))
    ListGrid.setMenuColumns(prefs, CommandMenus.SANDFLY_MENU, ListGrid.AUTOMATIC)
    ListGrid.setMenuColumns(prefs, "custom", ListGrid.AUTOMATIC)
    assertFalse(prefs.contains(ListGrid.MENU_COLUMNS_KEY))
  }

  @Test
  fun idsWithColonsKeepTheirOwnColumnCounts() {
    ListGrid.setFolderColumns(prefs, "a", 3)
    ListGrid.setFolderColumns(prefs, "a:b", 5)
    assertEquals(3, ListGrid.folderColumns(prefs, "a"))
    assertEquals(5, ListGrid.folderColumns(prefs, "a:b"))
    ListGrid.setFolderColumns(prefs, "a", ListGrid.AUTOMATIC)
    assertEquals(ListGrid.AUTOMATIC, ListGrid.folderColumns(prefs, "a"))
    assertEquals(5, ListGrid.folderColumns(prefs, "a:b"))
  }

  @Test
  fun choosingListKeepsTheColumnCount() {
    ListGrid.setMenu(prefs, "custom", true)
    ListGrid.setMenuColumns(prefs, "custom", 4)
    ListGrid.setMenu(prefs, "custom", false)
    ListGrid.setMenu(prefs, "custom", true)
    assertEquals(4, ListGrid.menuColumns(prefs, "custom"))
  }

  @Test
  fun deletingACustomMenuForgetsItsChoice() {
    val menu = CommandMenus.Menu(CommandMenus.newId(), "Mine", emptyList())
    CommandMenus.writeCustom(prefs, listOf(menu))
    ListGrid.setMenu(prefs, menu.id, true)
    ListGrid.setMenuColumns(prefs, menu.id, 4)
    CommandMenus.delete(prefs, menu.id)
    assertFalse(ListGrid.isMenu(prefs, menu.id))
    assertFalse(prefs.contains(ListGrid.MENU_COLUMNS_KEY))
  }

  @Test
  fun deletingAMacroFolderForgetsItsChoice() {
    Macros.addFolder(prefs, "Messages", null)
    Macros.addFolder(prefs, "Calls", null)
    val messages = Macros.findFolder(prefs, null, "Messages")!!.id!!
    val calls = Macros.findFolder(prefs, null, "Calls")!!.id!!
    ListGrid.setFolder(prefs, messages, true)
    ListGrid.setFolder(prefs, calls, true)
    ListGrid.setFolderColumns(prefs, messages, 4)
    ListGrid.setFolderColumns(prefs, calls, 5)
    Macros.deleteFolder(prefs, null, "Messages")
    Macros.unassignFolderIfGone(context, prefs, messages)
    Macros.unassignFolderIfGone(context, prefs, calls)
    assertFalse(ListGrid.isFolder(prefs, messages))
    assertTrue(ListGrid.isFolder(prefs, calls))
    assertEquals(ListGrid.AUTOMATIC, ListGrid.folderColumns(prefs, messages))
    assertEquals(5, ListGrid.folderColumns(prefs, calls))
  }
}
