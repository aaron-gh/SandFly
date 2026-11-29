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

package com.google.android.accessibility.talkback.gesture

import android.content.ComponentName
import android.content.Context
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.talkback.braillecommands.BrailleCommands
import com.google.android.accessibility.talkback.commands.Commands
import com.google.android.accessibility.talkback.gesture.EdgeSwipeTracker.MenuEdge
import com.google.android.accessibility.talkback.keyboard.TalkBackPhysicalKeyboardShortcut as Key
import com.google.android.accessibility.talkback.speech.VoiceProfileNames
import com.google.android.accessibility.utils.FormFactorUtils
import com.google.android.accessibility.utils.SharedPreferencesUtils
import com.google.android.accessibility.utils.output.VoiceProfiles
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
