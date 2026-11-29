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

import android.content.Context
import android.content.SharedPreferences
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.talkback.braillecommands.BrailleCommands
import com.google.android.accessibility.talkback.commands.Commands
import com.google.android.accessibility.talkback.gesture.EdgeSwipeTracker.MenuEdge
import com.google.android.accessibility.talkback.keyboard.TalkBackPhysicalKeyboardShortcut as Key
import com.google.android.accessibility.talkback.speech.VoiceProfileNames
import com.google.android.accessibility.utils.SharedPreferencesUtils

/**
 * The settings of the menus along the left and right edges: a switch for each edge, a switch that
 * makes its menu go across the screen, and the commands of its menu in order, one setting for each
 * position.
 */
object EdgeMenus {
  /** The most commands a menu has. */
  const val MAX_ITEMS = 20

  private const val PREFIX = "pref_edge_menu_"

  /** The key of the switch that makes [edge] a menu. */
  @JvmStatic fun switchKey(edge: MenuEdge): String = PREFIX + edge.name.lowercase()

  /** The key of the switch that makes the menu of [edge] go across the screen instead of along it. */
  @JvmStatic fun horizontalKey(edge: MenuEdge): String = switchKey(edge) + "_horizontal"

  /** The key of the command at [position], from 1, in the menu along [edge]. */
  @JvmStatic fun itemKey(edge: MenuEdge, position: Int): String = "${switchKey(edge)}_$position"

  /** Whether [key] is one of the edge menus' settings. */
  @JvmStatic fun isKey(key: String?): Boolean = key != null && key.startsWith(PREFIX)

  /** The commands of the menu along [edge] in order, leaving out positions set to [unassigned]. */
  @JvmStatic
  fun items(prefs: SharedPreferences, edge: MenuEdge, unassigned: String): List<String> =
    (1..MAX_ITEMS).mapNotNull { position ->
      prefs.getString(itemKey(edge, position), null)?.takeIf { it.isNotEmpty() && it != unassigned }
    }

  /** Saves [items], at most [MAX_ITEMS] of them, as the menu along [edge], from position 1. */
  @JvmStatic
  fun setItems(prefs: SharedPreferences, edge: MenuEdge, items: List<String>) {
    val editor = prefs.edit()
    for (position in 1..MAX_ITEMS) {
      val item = items.getOrNull(position - 1)
      if (item == null) {
        editor.remove(itemKey(edge, position))
      } else {
        editor.putString(itemKey(edge, position), item)
      }
    }
    editor.apply()
  }

  /** The menu along [edge] as touch uses it: none while its switch is off or it has no commands. */
  @JvmStatic
  fun read(prefs: SharedPreferences, edge: MenuEdge, unassigned: String): Menu =
    if (prefs.getBoolean(switchKey(edge), false)) {
      Menu(items(prefs, edge, unassigned), prefs.getBoolean(horizontalKey(edge), false))
    } else {
      Menu.NONE
    }

  /**
   * The name an edge menu says for the command [value] when it is shorter than the name in the
   * command lists: profiles and apps name first, the web lists without "Show". Null for other
   * commands, and for a profile that was deleted.
   */
  @JvmStatic
  fun itemName(context: Context, value: String): String? {
    OpenAppActions.name(context, value)?.let {
      return it
    }
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    VoiceProfileNames.commandProfileName(context, prefs, value)?.let {
      return context.getString(R.string.edge_menu_voice_profile, it)
    }
    GestureProfiles.profileName(context, prefs, value)?.let {
      return context.getString(R.string.edge_menu_gesture_profile, it)
    }
    BrailleCommands.profileName(context, prefs, value)?.let {
      return context.getString(R.string.edge_menu_braille_command_profile, it)
    }
    val list =
      when (Commands.keyboardActionOf(context, value)) {
        Key.SHOW_HEADING_LIST -> R.string.edge_menu_headings_list
        Key.SHOW_LANDMARK_LIST -> R.string.edge_menu_landmarks_list
        Key.SHOW_LINK_LIST -> R.string.edge_menu_links_list
        Key.SHOW_CONTROL_LIST -> R.string.edge_menu_controls_list
        Key.SHOW_TABLE_LIST -> R.string.edge_menu_tables_list
        else -> return null
      }
    return context.getString(list)
  }

  /**
   * The commands of a menu, with their names, which are all looked up when one is first needed, and
   * whether it goes across the screen.
   */
  class Menu(private val commands: List<String>, val horizontal: Boolean = false) {
    private var names: List<String>? = null

    /** Whether the menu is the gesture trainer's sample menu, whose items run no commands. */
    private var sample = false

    val size: Int
      get() = commands.size

    /** The command at [index], or null when there is none. */
    fun command(index: Int): String? = if (sample) null else commands.getOrNull(index)

    /**
     * The name of the command at [index]: its [itemName], or the name the command lists show for
     * it.
     */
    fun name(context: Context, index: Int): String {
      if (index !in commands.indices) {
        return ""
      }
      val all = names ?: lookUpNames(context).also { names = it }
      return all[index]
    }

    private fun lookUpNames(context: Context): List<String> {
      val short = commands.map { itemName(context, it) }
      val rest = commands.filterIndexed { i, _ -> short[i] == null }
      val labels = Commands.labels(context, rest).iterator()
      return commands.mapIndexed { i, command ->
        short[i] ?: labels.next() ?: command
      }
    }

    companion object {
      @JvmField val NONE = Menu(emptyList())

      /** A menu of items named [names] that run no commands, for the gesture trainer. */
      @JvmStatic
      fun sample(names: List<String>): Menu =
        Menu(names).also {
          it.sample = true
          it.names = names
        }
    }
  }
}
