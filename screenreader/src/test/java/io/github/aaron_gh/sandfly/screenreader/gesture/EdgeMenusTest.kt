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

package io.github.aaron_gh.sandfly.screenreader.gesture

import android.content.ComponentName
import android.content.Context
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.braillecommands.BrailleCommands
import io.github.aaron_gh.sandfly.screenreader.commands.Commands
import io.github.aaron_gh.sandfly.screenreader.gesture.EdgeSwipeTracker.MenuEdge
import io.github.aaron_gh.sandfly.screenreader.keyboard.SandFlyPhysicalKeyboardShortcut as Key
import io.github.aaron_gh.sandfly.screenreader.speech.VoiceProfileNames
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.output.VoiceProfiles
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class EdgeMenusTest {
  private val prefs =
    RuntimeEnvironment.getApplication().getSharedPreferences("edge_menus_test", Context.MODE_PRIVATE)

  @Test
  fun menuKeepsTwentyCommandsAndDropsMore() {
    prefs.edit().clear().commit()
    val commands = (1..21).map { "COMMAND_$it" }
    EdgeMenus.setItems(prefs, MenuEdge.RIGHT, commands)
    assertEquals(20, EdgeMenus.MAX_ITEMS)
    assertEquals(commands.take(20), EdgeMenus.items(prefs, MenuEdge.RIGHT, "UNASSIGNED"))
    assertNull(prefs.getString(EdgeMenus.itemKey(MenuEdge.RIGHT, 21), null))
  }

  @Test
  fun commandsAreAddedToTheEndUntilTheMenuIsFull() {
    prefs.edit().clear().commit()
    val left = EdgeMenus.listName(MenuEdge.LEFT)
    for (i in 1..20) assertTrue(EdgeMenus.addCommand(prefs, left, "COMMAND_$i", "UNASSIGNED"))
    assertFalse(EdgeMenus.addCommand(prefs, left, "COMMAND_21", "UNASSIGNED"))
    assertEquals((1..20).map { "COMMAND_$it" }, EdgeMenus.items(prefs, MenuEdge.LEFT, "UNASSIGNED"))
  }

  @Test
  fun submenusAreListedAfterTheMenuThatHoldsThem() {
    prefs.edit().clear().commit()
    val context = RuntimeEnvironment.getApplication()
    val left = EdgeMenus.listName(MenuEdge.LEFT)
    val media = EdgeMenus.addSubmenu(prefs, left, "Media", "UNASSIGNED")!!
    EdgeMenus.addSubmenu(prefs, EdgeMenus.submenuList(media), "Radio", "UNASSIGNED")
    val names = EdgeMenus.lists(context, prefs, "UNASSIGNED").map { it.second }
    assertEquals(listOf("Left edge menu", "Media", "Radio"), names[2])
    assertEquals(listOf("Left edge menu", "Media"), names[1])
    assertEquals(MenuEdge.entries.size + 2, names.size)
  }

  @Test
  fun shorterMenuRemovesTheLaterPositions() {
    prefs.edit().clear().commit()
    EdgeMenus.setItems(prefs, MenuEdge.LEFT, (1..20).map { "COMMAND_$it" })
    EdgeMenus.setItems(prefs, MenuEdge.LEFT, listOf("COMMAND_1", "COMMAND_2"))
    assertEquals(listOf("COMMAND_1", "COMMAND_2"), EdgeMenus.items(prefs, MenuEdge.LEFT, "UNASSIGNED"))
    assertNull(prefs.getString(EdgeMenus.itemKey(MenuEdge.LEFT, 20), null))
  }

  @Test
  fun horizontalSwitchIsReadWithTheMenu() {
    prefs.edit().clear().commit()
    EdgeMenus.setItems(prefs, MenuEdge.LEFT, listOf("COMMAND_1"))
    prefs
      .edit()
      .putBoolean(EdgeMenus.switchKey(MenuEdge.LEFT), true)
      .putBoolean(EdgeMenus.horizontalKey(MenuEdge.LEFT), true)
      .commit()
    EdgeMenus.setItems(prefs, MenuEdge.LEFT, listOf("COMMAND_1", "COMMAND_2"))
    assertTrue(EdgeMenus.isKey(EdgeMenus.horizontalKey(MenuEdge.LEFT)))
    val left = EdgeMenus.read(prefs, MenuEdge.LEFT, "UNASSIGNED")
    assertTrue(left.horizontal)
    assertEquals(2, left.size)
    assertFalse(EdgeMenus.read(prefs, MenuEdge.RIGHT, "UNASSIGNED").horizontal)
  }

  @Test
  fun menuSavedBeforeTheSplitIsTheTopHalf() {
    prefs.edit().clear().commit()
    prefs.edit().putBoolean(EdgeMenus.switchKey(MenuEdge.LEFT), true).commit()
    EdgeMenus.setItems(prefs, MenuEdge.LEFT, listOf("COMMAND_1", "COMMAND_2"))
    EdgeMenus.setItems(prefs, EdgeMenus.bottomHalfList(MenuEdge.LEFT), listOf("COMMAND_3"))
    // Not split: the saved menu as before, without the bottom half.
    val whole = EdgeMenus.read(prefs, MenuEdge.LEFT, "UNASSIGNED")
    assertEquals(2, whole.size)
    assertEquals(EdgeSwipeTracker.NOT_SPLIT, whole.topHalfItems)
    prefs.edit().putBoolean(EdgeMenus.halvesKey(MenuEdge.LEFT), true).commit()
    val split = EdgeMenus.read(prefs, MenuEdge.LEFT, "UNASSIGNED")
    assertEquals(3, split.size)
    assertEquals(2, split.topHalfItems)
    assertEquals(listOf("COMMAND_1", "COMMAND_2", "COMMAND_3"), (0 until 3).map { split.command(it) })
    assertTrue(EdgeMenus.isKey(EdgeMenus.halvesKey(MenuEdge.LEFT)))
    assertTrue(EdgeMenus.isKey(EdgeMenus.itemKey(EdgeMenus.bottomHalfList(MenuEdge.LEFT), 1)))
  }

  @Test
  fun splitMenuKeepsTheSubmenusOfEachHalf() {
    prefs.edit().clear().commit()
    prefs
      .edit()
      .putBoolean(EdgeMenus.switchKey(MenuEdge.RIGHT), true)
      .putBoolean(EdgeMenus.halvesKey(MenuEdge.RIGHT), true)
      .commit()
    val bottom = EdgeMenus.bottomHalfList(MenuEdge.RIGHT)
    val media = EdgeMenus.addSubmenu(prefs, bottom, "Media", "UNASSIGNED")!!
    EdgeMenus.addCommand(prefs, EdgeMenus.submenuList(media), "COMMAND_1", "UNASSIGNED")
    val menu = EdgeMenus.read(prefs, MenuEdge.RIGHT, "UNASSIGNED")
    assertEquals(0, menu.topHalfItems)
    assertEquals("Media", menu.submenu(0)!!.name)
    // Kept while the switch is off, so turning it on again brings the bottom half back.
    prefs.edit().putBoolean(EdgeMenus.halvesKey(MenuEdge.RIGHT), false).commit()
    EdgeMenus.deleteUnusedSubmenus(prefs, "UNASSIGNED")
    assertEquals("Media", EdgeMenus.submenuName(prefs, media))
    assertEquals(0, EdgeMenus.read(prefs, MenuEdge.RIGHT, "UNASSIGNED").size)
  }

  @Test
  fun splitMenuIsListedByHalves() {
    prefs.edit().clear().commit()
    val context = RuntimeEnvironment.getApplication()
    prefs.edit().putBoolean(EdgeMenus.halvesKey(MenuEdge.LEFT), true).commit()
    EdgeMenus.addSubmenu(prefs, EdgeMenus.bottomHalfList(MenuEdge.LEFT), "Media", "UNASSIGNED")
    val lists = EdgeMenus.lists(context, prefs, "UNASSIGNED")
    assertEquals(EdgeMenus.listName(MenuEdge.LEFT) to listOf("Left edge menu", "Top half"), lists[0])
    assertEquals(EdgeMenus.bottomHalfList(MenuEdge.LEFT) to listOf("Left edge menu", "Bottom half"), lists[1])
    assertEquals(listOf("Left edge menu", "Bottom half", "Media"), lists[2].second)
    assertEquals(listOf("Right edge menu"), lists[3].second)
  }

  @Test
  fun topAndBottomEdgesAreNeverSplit() {
    prefs.edit().clear().commit()
    prefs
      .edit()
      .putBoolean(EdgeMenus.switchKey(MenuEdge.TOP), true)
      .putBoolean(EdgeMenus.halvesKey(MenuEdge.TOP), true)
      .commit()
    EdgeMenus.setItems(prefs, MenuEdge.TOP, listOf("COMMAND_1"))
    assertFalse(EdgeMenus.isSplit(prefs, MenuEdge.TOP))
    assertEquals(EdgeSwipeTracker.NOT_SPLIT, EdgeMenus.read(prefs, MenuEdge.TOP, "UNASSIGNED").topHalfItems)
  }

  @Test
  fun submenuIsReadWithItsCommandsAndDeletedWithTheSubmenusInIt() {
    prefs.edit().clear().commit()
    prefs.edit().putBoolean(EdgeMenus.switchKey(MenuEdge.LEFT), true).commit()
    val left = EdgeMenus.listName(MenuEdge.LEFT)
    EdgeMenus.setItems(prefs, left, listOf("COMMAND_1"))
    val outer = EdgeMenus.addSubmenu(prefs, left, "Outer", "UNASSIGNED")!!
    EdgeMenus.setItems(prefs, EdgeMenus.submenuList(outer), listOf("COMMAND_2"))
    val inner = EdgeMenus.addSubmenu(prefs, EdgeMenus.submenuList(outer), "Inner", "UNASSIGNED")!!
    EdgeMenus.setItems(prefs, EdgeMenus.submenuList(inner), listOf("COMMAND_3"))
    prefs.edit().putBoolean(EdgeMenus.otherEdgeKey(inner), true).commit()

    val menu = EdgeMenus.read(prefs, MenuEdge.LEFT, "UNASSIGNED")
    assertEquals(2, menu.size)
    assertEquals("COMMAND_1", menu.command(0))
    assertNull(menu.command(1))
    val outerMenu = menu.submenu(1)!!
    assertEquals("Outer", outerMenu.name)
    assertFalse(outerMenu.otherEdge)
    val innerMenu = outerMenu.menu.submenu(1)!!
    assertTrue(innerMenu.otherEdge)
    assertEquals("COMMAND_3", innerMenu.menu.command(0))

    EdgeMenus.setItems(prefs, left, listOf("COMMAND_1"))
    EdgeMenus.deleteUnusedSubmenus(prefs, "UNASSIGNED")
    assertTrue(prefs.all.keys.none { it.contains(outer) || it.contains(inner) })
  }

  @Test
  fun submenuInsideItselfIsLeftOut() {
    prefs.edit().clear().commit()
    prefs.edit().putBoolean(EdgeMenus.switchKey(MenuEdge.RIGHT), true).commit()
    val right = EdgeMenus.listName(MenuEdge.RIGHT)
    val id = EdgeMenus.addSubmenu(prefs, right, "Loop", "UNASSIGNED")!!
    EdgeMenus.setItems(prefs, EdgeMenus.submenuList(id), listOf("COMMAND_1", EdgeMenus.submenuValue(id)))
    val loop = EdgeMenus.read(prefs, MenuEdge.RIGHT, "UNASSIGNED").submenu(0)!!
    assertEquals(1, loop.menu.size)
  }

  @Test
  fun openSubmenusGoBackOneLevelOnTheirEdge() {
    val own = EdgeMenus.Menu(listOf("OWN"))
    val first = EdgeMenus.Submenu("First", otherEdge = false, EdgeMenus.Menu(listOf("A")))
    val second = EdgeMenus.Submenu("Second", otherEdge = true, EdgeMenus.Menu(listOf("B")))
    val open = EdgeMenus.OpenSubmenus()
    assertEquals(MenuEdge.LEFT, open.open(MenuEdge.LEFT, first))
    assertEquals(MenuEdge.RIGHT, open.open(MenuEdge.LEFT, second))
    assertEquals(second.menu, open.menu(MenuEdge.RIGHT, own))
    assertEquals(first.menu, open.menu(MenuEdge.LEFT, own))
    // Going back on the left closes the submenu opened from it on the right too.
    assertTrue(open.back(MenuEdge.LEFT))
    assertTrue(open.isEmpty)
    open.open(MenuEdge.LEFT, first)
    assertFalse(open.back(MenuEdge.RIGHT))
    assertTrue(open.isEmpty)
  }

  private val context = RuntimeEnvironment.getApplication().also { FormFactorUtils.initialize(it) }
  private val shared = SharedPreferencesUtils.getSharedPreferences(context)

  @Test
  fun profilesAndAppsAreNamedFirst() {
    shared.edit().clear().commit()
    val spanish = VoiceProfiles.create(shared, "Spanish", "", "100", "1.0", "1.0", false, "", false)
    GestureProfiles.write(shared, listOf(GestureProfiles.Profile("d", "Driving", emptyMap())))
    BrailleCommands.write(
      shared,
      BrailleCommands.Config(
        null,
        emptyMap(),
        listOf(BrailleCommands.Profile("r", "Reading", emptyMap())),
      ),
    )
    val gmail = ComponentName("com.example.gmail", "com.example.gmail.Inbox")
    shadowOf(context.packageManager)
      .addOrUpdateActivity(
        ActivityInfo().apply {
          packageName = gmail.packageName
          name = gmail.className
          nonLocalizedLabel = "Gmail"
          applicationInfo = ApplicationInfo().apply { packageName = gmail.packageName }
        }
      )

    assertEquals(
      "Spanish, voice profile",
      EdgeMenus.itemName(context, VoiceProfileNames.commandOf(spanish)),
    )
    assertEquals(
      "SandFly default, voice profile",
      EdgeMenus.itemName(context, VoiceProfileNames.commandOf("")),
    )
    assertEquals(
      "Driving, gesture profile",
      EdgeMenus.itemName(context, GestureProfiles.valueOf("d")),
    )
    assertEquals(
      "Default, gesture profile",
      EdgeMenus.itemName(context, GestureProfiles.valueOf("")),
    )
    assertEquals(
      "Reading, braille command profile",
      EdgeMenus.itemName(context, BrailleCommands.valueOf("r")),
    )
    assertEquals("Gmail", EdgeMenus.itemName(context, OpenAppActions.valueOf(gmail)))
  }

  @Test
  fun webListsLeaveOutShow() {
    val lists =
      mapOf(
        Key.SHOW_HEADING_LIST to "Headings list",
        Key.SHOW_LANDMARK_LIST to "Landmarks list",
        Key.SHOW_LINK_LIST to "Links list",
        Key.SHOW_CONTROL_LIST to "Controls list",
        Key.SHOW_TABLE_LIST to "Tables list",
      )
    for ((action, name) in lists) {
      assertEquals(name, EdgeMenus.itemName(context, Commands.keyboardValue(context, action)))
    }
  }

  @Test
  fun otherCommandsKeepTheCommandListName() {
    shared.edit().clear().commit()
    val next = context.getString(R.string.shortcut_value_next)
    val readUrl = Commands.keyboardValue(context, Key.READ_CURRENT_URL)
    assertNull(EdgeMenus.itemName(context, next))
    assertNull(EdgeMenus.itemName(context, readUrl))
    // A deleted profile has no name of its own.
    val gone = GestureProfiles.valueOf("gone")
    assertNull(EdgeMenus.itemName(context, gone))
    val links = Commands.keyboardValue(context, Key.SHOW_LINK_LIST)

    val menu = EdgeMenus.Menu(listOf(next, links, gone, readUrl))
    assertEquals(Commands.label(context, next), menu.name(context, 0))
    assertEquals("Links list", menu.name(context, 1))
    assertEquals(gone, menu.name(context, 2))
    assertEquals(Commands.label(context, readUrl), menu.name(context, 3))
    assertEquals("", menu.name(context, 4))
  }

  @Test
  fun commandListsKeepTheLongNames() {
    assertEquals(
      context.getString(R.string.keycombo_menu_other_show_link_list),
      Commands.label(context, Commands.keyboardValue(context, Key.SHOW_LINK_LIST)),
    )
  }
}
