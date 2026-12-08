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
import androidx.annotation.StringRes
import androidx.core.content.edit
import androidx.core.view.ViewCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat
import androidx.preference.Preference
import androidx.preference.PreferenceGroup
import androidx.preference.PreferenceViewHolder
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.gesture.EdgeMenus
import io.github.aaron_gh.sandfly.screenreader.gesture.EdgeSwipeTracker.MenuEdge
import io.github.aaron_gh.sandfly.screenreader.notifications.NotificationCodeFragment
import io.github.aaron_gh.sandfly.screenreader.preference.base.GestureListPreference
import io.github.aaron_gh.sandfly.screenreader.preference.base.announce
import io.github.aaron_gh.sandfly.screenreader.preference.base.moveOptions
import io.github.aaron_gh.sandfly.screenreader.preference.base.positionText
import io.github.aaron_gh.sandfly.screenreader.preference.base.setMoveActions

/**
 * Gestures > Edges > Left edge menu, Right edge menu, Top edge menu or Bottom edge menu: the switch
 * that makes the edge a menu, the switch that makes the menu go in from the edge, and the menu's commands and submenus in order.
 * The left and right edges also have the switch that splits the menu into halves; while it is on,
 * the screen has the commands and submenus of the top half and of the bottom half, each with its
 * own Add command and Add submenu.
 * Each command has Change command, Move up, Move down and Remove; each submenu has Open, Move up,
 * Move down, Rename and Delete.
 *
 * With [ARG_SUBMENU], the screen of that submenu: the switch that opens it on the other edge, its
 * commands and submenus, Rename and Delete.
 */
class EdgeMenuFragment : NotificationCodeFragment(R.string.title_pref_edge_menu_left) {

  private val edge: MenuEdge by lazy {
    MenuEdge.entries.firstOrNull { it.name == arguments?.getString(ARG_EDGE) } ?: MenuEdge.LEFT
  }

  // The submenu this screen shows, or null for the edge's own menu.
  private val submenuId: String? by lazy { arguments?.getString(ARG_SUBMENU) }

  // The list of items this screen shows.
  private val list: String by lazy { submenuId?.let(EdgeMenus::submenuList) ?: EdgeMenus.listName(edge) }

  private val unassigned: String
    get() = getString(R.string.shortcut_value_unassigned)

  override fun getTitle(): CharSequence =
    submenuId?.let { EdgeMenus.submenuName(prefs, it) } ?: getText(EdgeMenus.title(edge))

  override fun build(screen: PreferenceGroup) {
    val id = submenuId
    if (id == null) {
      EdgeMenus.deleteUnusedSubmenus(prefs, unassigned)
      buildSwitches(screen)
    } else {
      val otherEdgeKey = EdgeMenus.otherEdgeKey(id)
      screen.switch(getString(R.string.title_pref_edge_submenu_other_edge), prefs.getBoolean(otherEdgeKey, false)) {
        prefs.edit { putBoolean(otherEdgeKey, it) }
      }
    }
    if (id == null && EdgeMenus.isSplit(prefs, edge)) {
      // Each half with its own Add command and Add submenu.
      buildList(screen, list, R.string.edge_menu_top_half, inCategory = true)
      buildList(screen, EdgeMenus.bottomHalfList(edge), R.string.edge_menu_bottom_half, inCategory = true)
    } else {
      buildList(screen, list, R.string.item_list_current, inCategory = false)
    }
    if (id != null) {
      screen.action(getString(R.string.menu_rename)) { renameSubmenu(id) { activity?.title = it } }
      screen.action(getString(R.string.menu_delete)) {
        confirmDelete(id) { requireActivity().onBackPressedDispatcher.onBackPressed() }
      }
    }
  }

  /**
   * Adds the items of [list] under [title], followed by Add command and Add submenu, which go in the
   * category too when [inCategory] is true.
   */
  private fun buildList(screen: PreferenceGroup, list: String, @StringRes title: Int, inCategory: Boolean) {
    val context = requireContext()
    val items = EdgeMenus.items(prefs, list, unassigned)
    // Closes the gap left by a command changed to none.
    EdgeMenus.setItems(prefs, list, items)
    val category = screen.category(title)
    val labels = Commands.labels(context, items)
    val names =
      items.mapIndexed { index, value ->
        EdgeMenus.submenuId(value)?.let { EdgeMenus.itemName(context, value) } ?: labels[index] ?: value
      }
    items.indices.forEach { index -> category.addPreference(ItemRow(context, list, items, names, index)) }
    if (items.size < EdgeMenus.MAX_ITEMS) {
      val group = if (inCategory) category else screen
      group.link(getString(R.string.edge_menu_add_command), null, EdgeMenuAddCommandFragment::class.java) {
        putString(EdgeMenuAddCommandFragment.ARG_LIST, list)
      }
      group.action(getString(R.string.menu_add_submenu)) { addSubmenu(list) }
    }
  }

  private fun buildSwitches(screen: PreferenceGroup) {
    val switchKey = EdgeMenus.switchKey(edge)
    // Which way the menu goes, and whether it is split, can only be changed while the edge is a
    // menu.
    lateinit var horizontalSwitch: Preference
    var halvesSwitch: Preference? = null
    screen.switch(
      getString(EdgeMenus.switchTitle(edge)),
      prefs.getBoolean(switchKey, false),
    ) {
      prefs.edit { putBoolean(switchKey, it) }
      horizontalSwitch.isEnabled = it
      halvesSwitch?.isEnabled = it
    }
    val horizontalKey = EdgeMenus.horizontalKey(edge)
    horizontalSwitch =
      screen.switch(
        getString(R.string.title_pref_edge_menu_horizontal),
        prefs.getBoolean(horizontalKey, false),
      ) {
        prefs.edit { putBoolean(horizontalKey, it) }
      }
    horizontalSwitch.isEnabled = prefs.getBoolean(switchKey, false)
    if (edge.side) {
      val halvesKey = EdgeMenus.halvesKey(edge)
      halvesSwitch =
        screen.switch(getString(R.string.title_pref_edge_menu_halves), prefs.getBoolean(halvesKey, false)) {
          prefs.edit { putBoolean(halvesKey, it) }
          rebuild()
        }
      halvesSwitch.isEnabled = prefs.getBoolean(switchKey, false)
    }
  }

  /** Opens the list of commands for [position], from 1, of [list], which saves the one chosen there. */
  private fun pickCommand(list: String, position: Int, title: CharSequence) {
    val preference =
      GestureListPreference(requireContext(), EdgeMenus.itemKey(list, position), title, unassigned)
    GestureListPreference.showCommandList(this, preference)
  }

  private fun askName(title: CharSequence, text: String = "", onName: (String) -> Unit) {
    askText(title, text, hint = getString(R.string.menu_name)) { name, _, _ ->
      val trimmed = name.trim()
      if (trimmed.isEmpty()) {
        ""
      } else {
        onName(trimmed)
        null
      }
    }
  }

  private fun addSubmenu(list: String) {
    askName(getString(R.string.menu_add_submenu)) { name ->
      EdgeMenus.addSubmenu(prefs, list, name, unassigned)
      rebuild()
    }
  }

  private fun open(id: String) {
    onPreferenceTreeClick(
      Preference(requireContext()).apply {
        fragment = EdgeMenuFragment::class.java.name
        extras.putString(ARG_EDGE, edge.name)
        extras.putString(ARG_SUBMENU, id)
      }
    )
  }

  private fun renameSubmenu(id: String, onRenamed: (String) -> Unit = {}) {
    askName(getString(R.string.menu_rename), EdgeMenus.submenuName(prefs, id)) { name ->
      prefs.edit { putString(EdgeMenus.nameKey(id), name) }
      onRenamed(name)
      rebuild()
    }
  }

  private fun confirmDelete(id: String, onDeleted: () -> Unit) {
    dialog()
      .setMessage(getString(R.string.menu_delete_confirm, EdgeMenus.submenuName(prefs, id)))
      .setPositiveButton(R.string.menu_delete) { _, _ ->
        // Taken out of the list that holds it first, so that no screen shows it half deleted.
        for (holder in holders(id)) {
          EdgeMenus.setItems(prefs, holder, EdgeMenus.items(prefs, holder, unassigned) - EdgeMenus.submenuValue(id))
        }
        EdgeMenus.deleteSubmenu(prefs, id, unassigned)
        onDeleted()
      }
      .setNegativeButton(android.R.string.cancel, null)
      .show()
  }

  // The lists that hold the submenu [id]: this screen's list, or, on the submenu's own screen, the
  // list it was opened from, found by looking through every edge and half.
  private fun holders(id: String): List<String> {
    val value = EdgeMenus.submenuValue(id)
    val found = ArrayList<String>()
    val seen = HashSet<String>()
    fun look(list: String) {
      for (item in EdgeMenus.items(prefs, list, unassigned)) {
        if (item == value) found += list
        val child = EdgeMenus.submenuId(item) ?: continue
        if (seen.add(child)) look(EdgeMenus.submenuList(child))
      }
    }
    EdgeMenus.topLists().forEach { look(it) }
    return found
  }

  private fun showActions(
    list: String,
    items: List<String>,
    names: List<CharSequence>,
    index: Int,
    name: CharSequence,
  ) {
    val id = EdgeMenus.submenuId(items[index])
    val actions = ArrayList<Pair<Int, () -> Unit>>()
    if (id != null) {
      actions += R.string.menu_open to { open(id) }
    } else {
      actions += R.string.edge_menu_change_command to { pickCommand(list, index + 1, name) }
    }
    actions += moveOptions(requireContext(), index, items.size, { names }) { move(list, items, index, it) }
    if (id != null) {
      actions += R.string.menu_rename to { renameSubmenu(id) }
      actions += R.string.menu_delete to { confirmDelete(id) { rebuild() } }
    } else {
      actions += R.string.quick_settings_remove to { remove(list, items, index, name) }
    }
    choose(name, actions.map { getString(it.first) }) { actions[it].second() }
  }

  private fun move(list: String, items: List<String>, index: Int, offset: Int): Boolean {
    val target = index + offset
    if (index !in items.indices || target !in items.indices) {
      return false
    }
    val moved = items.toMutableList()
    moved.add(target, moved.removeAt(index))
    EdgeMenus.setItems(prefs, list, moved)
    rebuild()
    listView?.let { announce(it, positionText(it, target, moved.size)) }
    return true
  }

  private fun remove(list: String, items: List<String>, index: Int, name: CharSequence): Boolean {
    if (index !in items.indices) {
      return false
    }
    EdgeMenus.setItems(prefs, list, items.filterIndexed { i, _ -> i != index })
    rebuild()
    listView?.let { announce(it, getString(R.string.quick_settings_removed, name)) }
    return true
  }

  /** A command or submenu of the menu, at [index] of [items], the items of [list], whose names are [names]. */
  private inner class ItemRow(
    context: Context,
    private val list: String,
    private val items: List<String>,
    private val names: List<CharSequence>,
    private val index: Int,
  ) : Preference(context) {
    private val name: CharSequence = names[index]

    private val submenu: String? = EdgeMenus.submenuId(items[index])

    init {
      isPersistent = false
      isIconSpaceReserved = false
      title = name
      setOnPreferenceClickListener {
        showActions(list, items, names, index, name)
        true
      }
    }

    override fun onBindViewHolder(holder: PreferenceViewHolder) {
      super.onBindViewHolder(holder)
      // Rows are reused for other preferences, so every bind replaces all the actions.
      val row = holder.itemView
      val firstText = getString(if (submenu != null) R.string.menu_open else R.string.edge_menu_change_command)
      ViewCompat.replaceAccessibilityAction(
        row,
        AccessibilityActionCompat(R.id.accessibility_custom_action_3, firstText),
        firstText,
      ) { _, _ ->
        if (submenu != null) open(submenu) else pickCommand(list, index + 1, name)
        true
      }
      setMoveActions(row, index, items.size, { names }) { move(list, items, index, it) }
      val removeText = getString(if (submenu != null) R.string.menu_delete else R.string.quick_settings_remove)
      ViewCompat.replaceAccessibilityAction(
        row,
        AccessibilityActionCompat(R.id.accessibility_custom_action_2, removeText),
        removeText,
      ) { _, _ ->
        if (submenu != null) {
          confirmDelete(submenu) { rebuild() }
          true
        } else {
          remove(list, items, index, name)
        }
      }
    }
  }

  companion object {
    /** The argument naming the edge: LEFT, RIGHT, TOP or BOTTOM. */
    const val ARG_EDGE = "edge"

    /** The argument with the ID of the submenu the screen shows, absent for the edge's own menu. */
    const val ARG_SUBMENU = "submenu"
  }
}

/** The commands that can be added to an edge menu or a submenu of one, without those in it. */
class EdgeMenuAddCommandFragment : AddCommandFragment() {

  override fun leftOut(context: Context): Set<String> {
    val list = arguments?.getString(ARG_LIST) ?: return emptySet()
    return EdgeMenus.items(prefs, list, context.getString(R.string.shortcut_value_unassigned)).toSet()
  }

  override fun add(group: PreferenceGroup, row: Preference, command: Commands.Command) {
    val list = arguments?.getString(ARG_LIST) ?: return
    val context = requireContext()
    if (EdgeMenus.addCommand(prefs, list, command.value, context.getString(R.string.shortcut_value_unassigned))) {
      removeRow(group, row, context.getString(R.string.quick_settings_added, command.label))
    } else {
      // The screen's view, which shows also while the search field lists commands in place of the
      // list.
      view?.let { announce(it, context.getString(R.string.edge_menu_full, EdgeMenus.MAX_ITEMS)) }
    }
  }

  companion object {
    /** The argument with the name of the list of items that the commands are added to. */
    const val ARG_LIST = "list"
  }
}

/** Adds [command] to the end of the edge menu list [list], and returns what to say about it. */
internal fun addToEdgeMenu(
  context: Context,
  prefs: SharedPreferences,
  list: String,
  command: Commands.Command,
): String =
  if (EdgeMenus.addCommand(prefs, list, command.value, context.getString(R.string.shortcut_value_unassigned))) {
    context.getString(R.string.quick_settings_added, command.label)
  } else {
    context.getString(R.string.edge_menu_full, EdgeMenus.MAX_ITEMS)
  }
