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

package com.google.android.accessibility.talkback.commands

import android.content.Context
import androidx.core.content.edit
import androidx.core.view.ViewCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat
import androidx.preference.Preference
import androidx.preference.PreferenceGroup
import androidx.preference.PreferenceViewHolder
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.talkback.gesture.EdgeMenus
import com.google.android.accessibility.talkback.gesture.EdgeSwipeTracker.MenuEdge
import com.google.android.accessibility.talkback.notifications.NotificationCodeFragment
import com.google.android.accessibility.talkback.preference.base.GestureListPreference
import com.google.android.accessibility.talkback.preference.base.announce
import com.google.android.accessibility.talkback.preference.base.positionText
import com.google.android.accessibility.talkback.preference.base.setMoveActions

/**
 * Gestures > Edges > Left edge menu or Right edge menu: the switch that makes the edge a menu, the
 * switch that makes the menu go across the screen, and the menu's commands and submenus in order.
 * Each command has Change command, Move up, Move down and Remove; each submenu has Open, Move up,
 * Move down, Rename and Delete.
 *
 * With [ARG_SUBMENU], the screen of that submenu: the switch that opens it on the other edge, its
 * commands and submenus, Rename and Delete.
 */
class EdgeMenuFragment : NotificationCodeFragment(R.string.title_pref_edge_menu_left) {

  private val edge: MenuEdge by lazy {
    if (arguments?.getString(ARG_EDGE) == MenuEdge.RIGHT.name) MenuEdge.RIGHT else MenuEdge.LEFT
  }

  // The submenu this screen shows, or null for the edge's own menu.
  private val submenuId: String? by lazy { arguments?.getString(ARG_SUBMENU) }

  // The list of items this screen shows.
  private val list: String by lazy { submenuId?.let(EdgeMenus::submenuList) ?: EdgeMenus.listName(edge) }

  private val unassigned: String
    get() = getString(R.string.shortcut_value_unassigned)

  override fun getTitle(): CharSequence =
    submenuId?.let { EdgeMenus.submenuName(prefs, it) }
      ?: getText(
        if (edge == MenuEdge.LEFT) R.string.title_pref_edge_menu_left
        else R.string.title_pref_edge_menu_right
      )

  override fun build(screen: PreferenceGroup) {
    val context = requireContext()
    val items = EdgeMenus.items(prefs, list, unassigned)
    // Closes the gap left by a command changed to none.
    EdgeMenus.setItems(prefs, list, items)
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
    val category = screen.category(R.string.item_list_current)
    val labels = Commands.labels(context, items)
    items.forEachIndexed { index, value ->
      val name = EdgeMenus.submenuId(value)?.let { EdgeMenus.itemName(context, value) } ?: labels[index] ?: value
      category.addPreference(ItemRow(context, items, index, name))
    }
    if (items.size < EdgeMenus.MAX_ITEMS) {
      screen.action(getString(R.string.edge_menu_add_command)) {
        pickCommand(items.size + 1, getString(R.string.edge_menu_add_command))
      }
      screen.action(getString(R.string.menu_add_submenu)) { addSubmenu() }
    }
    if (id != null) {
      screen.action(getString(R.string.menu_rename)) { renameSubmenu(id) { activity?.title = it } }
      screen.action(getString(R.string.menu_delete)) {
        confirmDelete(id) { requireActivity().onBackPressedDispatcher.onBackPressed() }
      }
    }
  }

  private fun buildSwitches(screen: PreferenceGroup) {
    val switchKey = EdgeMenus.switchKey(edge)
    // Which way the menu goes can only be changed while the edge is a menu.
    lateinit var horizontalSwitch: Preference
    screen.switch(
      getString(
        if (edge == MenuEdge.LEFT) R.string.title_pref_edge_menu_left_switch
        else R.string.title_pref_edge_menu_right_switch
      ),
      prefs.getBoolean(switchKey, false),
    ) {
      prefs.edit { putBoolean(switchKey, it) }
      horizontalSwitch.isEnabled = it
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
  }

  /** Opens the list of commands for [position], from 1, which saves the one chosen there. */
  private fun pickCommand(position: Int, title: CharSequence) {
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

  private fun addSubmenu() {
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
  // list it was opened from, found by looking through both edges.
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
    MenuEdge.entries.forEach { look(EdgeMenus.listName(it)) }
    return found
  }

  private fun showActions(items: List<String>, index: Int, name: CharSequence) {
    val id = EdgeMenus.submenuId(items[index])
    val actions = ArrayList<Pair<Int, () -> Unit>>()
    if (id != null) {
      actions += R.string.menu_open to { open(id) }
    } else {
      actions += R.string.edge_menu_change_command to { pickCommand(index + 1, name) }
    }
    if (index > 0) actions += R.string.action_move_up to { move(items, index, -1) }
    if (index < items.size - 1) actions += R.string.action_move_down to { move(items, index, 1) }
    if (id != null) {
      actions += R.string.menu_rename to { renameSubmenu(id) }
      actions += R.string.menu_delete to { confirmDelete(id) { rebuild() } }
    } else {
      actions += R.string.quick_settings_remove to { remove(items, index, name) }
    }
    choose(name, actions.map { getString(it.first) }) { actions[it].second() }
  }

  private fun move(items: List<String>, index: Int, offset: Int): Boolean {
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

  private fun remove(items: List<String>, index: Int, name: CharSequence): Boolean {
    if (index !in items.indices) {
      return false
    }
    EdgeMenus.setItems(prefs, list, items.filterIndexed { i, _ -> i != index })
    rebuild()
    listView?.let { announce(it, getString(R.string.quick_settings_removed, name)) }
    return true
  }

  /** A command or submenu of the menu, at [index] of [items]. */
  private inner class ItemRow(
    context: Context,
    private val items: List<String>,
    private val index: Int,
    private val name: CharSequence,
  ) : Preference(context) {
    private val submenu: String? = EdgeMenus.submenuId(items[index])

    init {
      isPersistent = false
      isIconSpaceReserved = false
      title = name
      setOnPreferenceClickListener {
        showActions(items, index, name)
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
        if (submenu != null) open(submenu) else pickCommand(index + 1, name)
        true
      }
      setMoveActions(row, index, items.size) { move(items, index, it) }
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
          remove(items, index, name)
        }
      }
    }
  }

  companion object {
    /** The argument naming the edge, LEFT or RIGHT. */
    const val ARG_EDGE = "edge"

    /** The argument with the ID of the submenu the screen shows, absent for the edge's own menu. */
    const val ARG_SUBMENU = "submenu"
  }
}
