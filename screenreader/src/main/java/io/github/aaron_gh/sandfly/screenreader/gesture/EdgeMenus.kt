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

import android.content.Context
import android.content.SharedPreferences
import androidx.annotation.StringRes
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.braillecommands.BrailleCommands
import io.github.aaron_gh.sandfly.screenreader.commands.Commands
import io.github.aaron_gh.sandfly.screenreader.gesture.EdgeSwipeTracker.MenuEdge
import io.github.aaron_gh.sandfly.screenreader.keyboard.SandFlyPhysicalKeyboardShortcut as Key
import io.github.aaron_gh.sandfly.screenreader.speech.VoiceProfileNames
import io.github.aaron_gh.sandfly.utils.FeatureSupport
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import java.util.UUID

/**
 * The settings of the menus of the left, right, top and bottom edges: a switch for each edge, a
 * switch that makes its menu go in from the edge instead of along it, and the commands and submenus of its menu in order, one
 * setting for each position.
 *
 * A submenu has a name, a switch that opens it on the other edge, and its own commands and
 * submenus, saved the same way under a list name of its own.
 *
 * The left and right edges also have a switch that splits the menu into a top half and a bottom
 * half. The edge's own list is the top half, so the menu saved before the split stays there, and the
 * bottom half is a list of its own ([bottomHalfList]), kept while the switch is off.
 */
object EdgeMenus {
  /** The most commands a menu has. */
  const val MAX_ITEMS = 20

  /** The most levels of submenus used. */
  const val MAX_DEPTH = 12

  const val PREFIX = "pref_edge_menu_"
  private const val SUBMENU_LIST_PREFIX = "sub_"
  private const val SUBMENU_VALUE_PREFIX = "EDGE_SUBMENU:"

  /** The key of the switch that makes [edge] a menu. */
  @JvmStatic fun switchKey(edge: MenuEdge): String = PREFIX + listName(edge)

  /** The key of the switch that makes the menu of [edge] go in from the edge instead of along it. */
  @JvmStatic fun horizontalKey(edge: MenuEdge): String = switchKey(edge) + "_horizontal"

  /** The key of the switch that splits the menu of the left or right [edge] into halves. */
  @JvmStatic fun halvesKey(edge: MenuEdge): String = switchKey(edge) + "_halves"

  /** Whether the menu of [edge] is split into a top half and a bottom half. */
  @JvmStatic
  fun isSplit(prefs: SharedPreferences, edge: MenuEdge): Boolean =
    edge.side && prefs.getBoolean(halvesKey(edge), false)

  /** The name of the list of the bottom half of the menu of the left or right [edge]. */
  @JvmStatic fun bottomHalfList(edge: MenuEdge): String = listName(edge) + "_bottom_half"

  /** The lists that are no submenus: each edge's menu, and the bottom halves of the side edges. */
  @JvmStatic
  fun topLists(): List<String> =
    MenuEdge.entries.map(::listName) + MenuEdge.entries.filter { it.side }.map(::bottomHalfList)

  /** The key of the command at [position], from 1, in the menu along [edge]. */
  @JvmStatic fun itemKey(edge: MenuEdge, position: Int): String = itemKey(listName(edge), position)

  /** The key of the item at [position], from 1, in the list [list]. */
  @JvmStatic fun itemKey(list: String, position: Int): String = "$PREFIX${list}_$position"

  /** The name of the top list of the menu along [edge]. */
  @JvmStatic fun listName(edge: MenuEdge): String = edge.name.lowercase()

  /** The name of the list of the submenu [id]. */
  @JvmStatic fun submenuList(id: String): String = SUBMENU_LIST_PREFIX + id

  /** The value saved at a position for the submenu [id]. */
  @JvmStatic fun submenuValue(id: String): String = SUBMENU_VALUE_PREFIX + id

  /** The ID of the submenu saved as [value], or null when [value] is no submenu. */
  @JvmStatic
  fun submenuId(value: String?): String? =
    value?.takeIf { it.startsWith(SUBMENU_VALUE_PREFIX) }?.removePrefix(SUBMENU_VALUE_PREFIX)

  /** The key of the name of the submenu [id]. */
  @JvmStatic fun nameKey(id: String): String = PREFIX + submenuList(id) + "_name"

  /** The key of the switch that opens the submenu [id] on the other edge. */
  @JvmStatic fun otherEdgeKey(id: String): String = PREFIX + submenuList(id) + "_other_edge"

  @JvmStatic fun newSubmenuId(): String = UUID.randomUUID().toString()

  /** The name of the submenu [id]. */
  @JvmStatic fun submenuName(prefs: SharedPreferences, id: String): String = prefs.getString(nameKey(id), null).orEmpty()

  /** Whether the submenu [id] opens on the other edge. */
  @JvmStatic fun opensOnOtherEdge(prefs: SharedPreferences, id: String): Boolean = prefs.getBoolean(otherEdgeKey(id), false)

  /** Whether [key] is one of the edge menus' settings. */
  @JvmStatic fun isKey(key: String?): Boolean = key != null && key.startsWith(PREFIX)

  /** The commands of the menu along [edge] in order, leaving out positions set to [unassigned]. */
  @JvmStatic
  fun items(prefs: SharedPreferences, edge: MenuEdge, unassigned: String): List<String> =
    items(prefs, listName(edge), unassigned)

  /** The items of the list [list] in order, leaving out positions set to [unassigned]. */
  @JvmStatic
  fun items(prefs: SharedPreferences, list: String, unassigned: String): List<String> =
    (1..MAX_ITEMS).mapNotNull { position ->
      prefs.getString(itemKey(list, position), null)?.takeIf { it.isNotEmpty() && it != unassigned }
    }

  /** Saves [items], at most [MAX_ITEMS] of them, as the menu along [edge], from position 1. */
  @JvmStatic
  fun setItems(prefs: SharedPreferences, edge: MenuEdge, items: List<String>) {
    setItems(prefs, listName(edge), items)
  }

  /** Saves [items], at most [MAX_ITEMS] of them, as the list [list], from position 1. */
  @JvmStatic
  fun setItems(prefs: SharedPreferences, list: String, items: List<String>) {
    val editor = prefs.edit()
    for (position in 1..MAX_ITEMS) {
      val item = items.getOrNull(position - 1)
      if (item == null) {
        editor.remove(itemKey(list, position))
      } else {
        editor.putString(itemKey(list, position), item)
      }
    }
    editor.apply()
  }

  /** Whether this device has edge menus. */
  @JvmStatic
  fun areSupported(): Boolean =
    FeatureSupport.supportGestureDetection() && !FormFactorUtils.isAndroidWear()

  /**
   * Every list of the edge menus with the names that lead to it: each edge's menu, or each half of
   * a split one, followed by the submenus in it.
   */
  @JvmStatic
  fun lists(context: Context, prefs: SharedPreferences, unassigned: String): List<Pair<String, List<String>>> {
    val found = ArrayList<Pair<String, List<String>>>()
    val submenus = HashSet<String>()
    fun add(list: String, names: List<String>) {
      found += list to names
      for (value in items(prefs, list, unassigned)) {
        val id = submenuId(value) ?: continue
        if (submenus.add(id)) add(submenuList(id), names + submenuName(prefs, id))
      }
    }
    for (edge in MenuEdge.entries) {
      val title = context.getString(title(edge))
      if (isSplit(prefs, edge)) {
        add(listName(edge), listOf(title, context.getString(R.string.edge_menu_top_half)))
        add(bottomHalfList(edge), listOf(title, context.getString(R.string.edge_menu_bottom_half)))
      } else {
        add(listName(edge), listOf(title))
      }
    }
    return found
  }

  /** Adds the command [value] to the end of [list]. Returns false when it is full. */
  @JvmStatic
  fun addCommand(prefs: SharedPreferences, list: String, value: String, unassigned: String): Boolean {
    val items = items(prefs, list, unassigned)
    if (items.size >= MAX_ITEMS) {
      return false
    }
    setItems(prefs, list, items + value)
    return true
  }

  /** Adds a submenu named [name] to the end of [list], unless it is full. Returns its ID or null. */
  @JvmStatic
  fun addSubmenu(prefs: SharedPreferences, list: String, name: String, unassigned: String): String? {
    val items = items(prefs, list, unassigned)
    if (items.size >= MAX_ITEMS) {
      return null
    }
    val id = newSubmenuId()
    prefs.edit().putString(nameKey(id), name).apply()
    setItems(prefs, list, items + submenuValue(id))
    return id
  }

  /** Deletes the settings of the submenu [id] and the submenus in it. */
  @JvmStatic
  fun deleteSubmenu(prefs: SharedPreferences, id: String, unassigned: String) {
    val ids = HashSet<String>()
    collectSubmenus(prefs, submenuList(id), unassigned, ids)
    ids += id
    removeSubmenuKeys(prefs, ids)
  }

  /**
   * Deletes the settings of submenus that no edge menu holds, such as ones restored alone. Those of
   * a bottom half are kept while its edge is not split.
   */
  @JvmStatic
  fun deleteUnusedSubmenus(prefs: SharedPreferences, unassigned: String) {
    val used = HashSet<String>()
    for (list in topLists()) {
      collectSubmenus(prefs, list, unassigned, used)
    }
    val saved = HashSet<String>()
    val listPrefix = PREFIX + SUBMENU_LIST_PREFIX
    for (key in prefs.all.keys) {
      // The keys end with _<position>, _name or _other_edge after the ID, which has no "_".
      if (key.startsWith(listPrefix)) {
        saved += key.removePrefix(listPrefix).substringBefore('_')
      }
    }
    removeSubmenuKeys(prefs, saved - used)
  }

  // Adds the submenus in [list] and in them to [found], stopping at one already found.
  private fun collectSubmenus(prefs: SharedPreferences, list: String, unassigned: String, found: MutableSet<String>) {
    for (value in items(prefs, list, unassigned)) {
      val id = submenuId(value) ?: continue
      if (found.add(id)) {
        collectSubmenus(prefs, submenuList(id), unassigned, found)
      }
    }
  }

  private fun removeSubmenuKeys(prefs: SharedPreferences, ids: Set<String>) {
    if (ids.isEmpty()) {
      return
    }
    val editor = prefs.edit()
    for (id in ids) {
      editor.remove(nameKey(id)).remove(otherEdgeKey(id))
      for (position in 1..MAX_ITEMS) {
        editor.remove(itemKey(submenuList(id), position))
      }
    }
    editor.apply()
  }

  /**
   * The menu along [edge] as touch uses it: none while its switch is off or it has no commands.
   * Submenus without commands, and a submenu inside itself, are left out. A split menu has the
   * items of its top half followed by those of its bottom half.
   */
  @JvmStatic
  fun read(prefs: SharedPreferences, edge: MenuEdge, unassigned: String): Menu {
    if (!prefs.getBoolean(switchKey(edge), false)) {
      return Menu.NONE
    }
    val horizontal = prefs.getBoolean(horizontalKey(edge), false)
    val menu = read(prefs, listName(edge), horizontal, unassigned, emptySet())
    if (!isSplit(prefs, edge)) {
      return menu
    }
    return Menu.halves(menu, read(prefs, bottomHalfList(edge), horizontal, unassigned, emptySet()))
  }

  private fun read(
    prefs: SharedPreferences,
    list: String,
    horizontal: Boolean,
    unassigned: String,
    open: Set<String>,
  ): Menu {
    val commands = ArrayList<String>()
    val submenus = ArrayList<Submenu?>()
    for (value in items(prefs, list, unassigned)) {
      val id = submenuId(value)
      if (id == null) {
        commands += value
        submenus += null
        continue
      }
      if (id in open || open.size >= MAX_DEPTH) {
        continue
      }
      val menu = read(prefs, submenuList(id), horizontal, unassigned, open + id)
      if (menu.size == 0) {
        continue
      }
      commands += value
      submenus += Submenu(submenuName(prefs, id), opensOnOtherEdge(prefs, id), menu)
    }
    return Menu(commands, horizontal, submenus)
  }

  /** The opposite edge: right for left, bottom for top, and the other way round. */
  @JvmStatic
  fun other(edge: MenuEdge): MenuEdge =
    when (edge) {
      MenuEdge.LEFT -> MenuEdge.RIGHT
      MenuEdge.RIGHT -> MenuEdge.LEFT
      MenuEdge.TOP -> MenuEdge.BOTTOM
      MenuEdge.BOTTOM -> MenuEdge.TOP
    }

  /** The title of the screen of the menu of [edge], also spoken when the edge returns to it. */
  @JvmStatic
  @StringRes
  fun title(edge: MenuEdge): Int =
    when (edge) {
      MenuEdge.LEFT -> R.string.title_pref_edge_menu_left
      MenuEdge.RIGHT -> R.string.title_pref_edge_menu_right
      MenuEdge.TOP -> R.string.title_pref_edge_menu_top
      MenuEdge.BOTTOM -> R.string.title_pref_edge_menu_bottom
    }

  /** The title of the switch that makes [edge] a menu. */
  @JvmStatic
  @StringRes
  fun switchTitle(edge: MenuEdge): Int =
    when (edge) {
      MenuEdge.LEFT -> R.string.title_pref_edge_menu_left_switch
      MenuEdge.RIGHT -> R.string.title_pref_edge_menu_right_switch
      MenuEdge.TOP -> R.string.title_pref_edge_menu_top_switch
      MenuEdge.BOTTOM -> R.string.title_pref_edge_menu_bottom_switch
    }

  /** What is spoken when a submenu opens on [edge], with the submenu's name as the argument. */
  @JvmStatic
  @StringRes
  fun submenuOnEdgeText(edge: MenuEdge): Int =
    when (edge) {
      MenuEdge.LEFT -> R.string.edge_submenu_on_left_edge
      MenuEdge.RIGHT -> R.string.edge_submenu_on_right_edge
      MenuEdge.TOP -> R.string.edge_submenu_on_top_edge
      MenuEdge.BOTTOM -> R.string.edge_submenu_on_bottom_edge
    }

  /**
   * The name an edge menu says for the command [value] when it is shorter than the name in the
   * command lists: profiles and apps name first, the web lists without "Show", and submenus with
   * "menu" after their names. Null for other commands, and for a profile that was deleted.
   */
  @JvmStatic
  fun itemName(context: Context, value: String): String? {
    submenuId(value)?.let {
      val prefs = SharedPreferencesUtils.getSharedPreferences(context)
      return context.getString(R.string.template_radial_menu_submenu, submenuName(prefs, it))
    }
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
   * The submenus opened from the edge menus, in the order they were opened, each on the edge that
   * shows it in place of that edge's own menu.
   */
  class OpenSubmenus {
    private val open = ArrayList<Pair<MenuEdge, Submenu>>()

    val isEmpty: Boolean
      get() = open.isEmpty()

    /** The menu [edge] shows: the last submenu opened on it, or [own], its own menu. */
    fun menu(edge: MenuEdge, own: Menu): Menu = submenuOn(edge)?.menu ?: own

    /** The last submenu opened on [edge], or null. */
    fun submenuOn(edge: MenuEdge): Submenu? = open.lastOrNull { it.first == edge }?.second

    /** Opens [submenu], chosen on [from], and returns the edge that shows it. */
    fun open(from: MenuEdge, submenu: Submenu): MenuEdge {
      val edge = if (submenu.otherEdge) other(from) else from
      open += edge to submenu
      return edge
    }

    /**
     * Closes the submenu shown on [edge] and those opened after it. Closes all of them when [edge]
     * shows its own menu. Returns whether [edge] showed a submenu.
     */
    fun back(edge: MenuEdge): Boolean {
      val index = open.indexOfLast { it.first == edge }
      if (index < 0) {
        open.clear()
        return false
      }
      while (open.size > index) {
        open.removeAt(open.size - 1)
      }
      return true
    }

    fun clear() {
      open.clear()
    }
  }

  /** A submenu as touch uses it: its name, whether it opens on the other edge, and its items. */
  class Submenu(val name: String, val otherEdge: Boolean, val menu: Menu)

  /**
   * The commands and submenus of a menu, with their names, which are all looked up when one is
   * first needed, and whether it goes across the screen. [submenus] has the submenu at each index
   * that is one, and null at the others.
   */
  class Menu(
    private val commands: List<String>,
    val horizontal: Boolean = false,
    private val submenus: List<Submenu?> = emptyList(),
    /**
     * How many of the items are in the top half of the edge, the rest being in the bottom half, or
     * [EdgeSwipeTracker.NOT_SPLIT].
     */
    val topHalfItems: Int = EdgeSwipeTracker.NOT_SPLIT,
  ) {
    private var names: List<String>? = null

    /** Whether the menu is the gesture trainer's sample menu, whose items run no commands. */
    private var sample = false

    val size: Int
      get() = commands.size

    /** The command at [index], or null when there is none or it is a submenu. */
    fun command(index: Int): String? =
      if (sample || submenus.getOrNull(index) != null) null else commands.getOrNull(index)

    /** The submenu at [index], or null when there is none. */
    fun submenu(index: Int): Submenu? = if (sample) null else submenus.getOrNull(index)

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
      val short =
        commands.mapIndexed { i, command ->
          submenus.getOrNull(i)?.let { context.getString(R.string.template_radial_menu_submenu, it.name) }
            ?: itemName(context, command)
        }
      val rest = commands.filterIndexed { i, _ -> short[i] == null }
      val labels = Commands.labels(context, rest).iterator()
      return commands.mapIndexed { i, command ->
        short[i] ?: labels.next() ?: command
      }
    }

    companion object {
      @JvmField val NONE = Menu(emptyList())

      /** The menu of an edge split into [top] and [bottom] halves, which go the same way. */
      @JvmStatic
      fun halves(top: Menu, bottom: Menu): Menu {
        if (top.size + bottom.size == 0) {
          return NONE
        }
        fun submenusOf(menu: Menu) = List(menu.size) { menu.submenus.getOrNull(it) }
        return Menu(
          top.commands + bottom.commands,
          top.horizontal,
          submenusOf(top) + submenusOf(bottom),
          top.size,
        )
      }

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
