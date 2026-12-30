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
import android.os.Bundle
import androidx.preference.Preference
import androidx.preference.PreferenceGroup
import androidx.preference.PreferenceScreen
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySuitePreference
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySuitePreferenceCategory
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.gesture.AppShortcutActions
import io.github.aaron_gh.sandfly.screenreader.gesture.SwipesBeforeLift
import io.github.aaron_gh.sandfly.screenreader.preference.base.SandFlyBaseFragment
import io.github.aaron_gh.sandfly.screenreader.preference.search.LiveSearch
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils

/**
 * Commands: a search field, which stays at the top, then one entry per category of commands. The
 * search field lists the commands whose names have the words typed in it.
 */
class CommandsFragment : SandFlyBaseFragment() {

  override fun getTitle(): CharSequence = getString(R.string.title_pref_commands)

  private var categories: List<Commands.Category> = emptyList()

  override fun createLiveSearch(): LiveSearch =
    LiveSearch(this, getString(R.string.commands_search_hint), R.plurals.commands_search_results) {
      words ->
      CommandSearch.find(categories, words.joinToString(" ")).map { result ->
        LiveSearch.Result(
          result.command.value,
          result.command.label,
          getString(result.category.titleRes),
          null,
          CommandFragment::class.java.name,
          Bundle().apply { putString(CommandFragment.ARG_COMMAND, result.command.value) },
        )
      }
    }

  override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
    preferenceManager.setStorageDeviceProtected()
    val context = requireContext()
    LogUtils.d(TAG, "Commands screen created")
    categories = Commands.categories(context)
    preferenceScreen = preferenceManager.createPreferenceScreen(context)
    addCategories(context, preferenceScreen)
    AppShortcutActions.refresh(context) {
      if (!isAdded) return@refresh
      val shown = categories.map { it.titleRes }
      categories = Commands.categories(context)
      // The categories, unless one came or went, stay as they are.
      if (categories.map { it.titleRes } != shown) {
        LogUtils.d(TAG, "App shortcuts changed the categories; showing them again")
        preferenceScreen.removeAll()
        addCategories(context, preferenceScreen)
      }
      liveSearch?.refresh()
    }
  }

  private fun addCategories(context: Context, screen: PreferenceScreen) {
    for (category in categories) {
      screen.addPreference(
        AccessibilitySuitePreference(context).apply {
          key = "pref_commands_${category.titleRes}"
          isPersistent = false
          isIconSpaceReserved = false
          title = getString(category.titleRes)
          fragment = CommandCategoryFragment::class.java.name
          extras.putInt(CommandCategoryFragment.ARG_CATEGORY, category.titleRes)
        }
      )
    }
  }

  private companion object {
    const val TAG = "CommandsFragment"
  }
}

/** The commands of one category, each with the gestures and keyboard shortcut that run it. */
class CommandCategoryFragment : SandFlyBaseFragment() {

  private val categoryTitle: Int
    get() = arguments?.getInt(ARG_CATEGORY) ?: 0

  override fun getTitle(): CharSequence =
    if (categoryTitle != 0) getString(categoryTitle) else getString(R.string.title_pref_commands)

  private var gestures: List<CommandBindings.GestureSlot> = emptyList()

  override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
    preferenceManager.setStorageDeviceProtected()
    gestures = readGestures(this) + CommandBindings.arrowKeys(requireContext())
    preferenceScreen = preferenceManager.createPreferenceScreen(requireContext())
    if (categoryTitle == R.string.title_pref_app_shortcuts) {
      AppShortcutActions.refresh(requireContext()) { if (isAdded) fill() }
    }
  }

  override fun onResume() {
    super.onResume()
    // Gestures and shortcuts change on the command screens opened from here.
    fill()
  }

  /**
   * Adds a row for each command the first time, and updates what runs each command after. Rows of
   * commands no longer in the category, such as a removed app shortcut, are removed. A category
   * with groups, such as Scripts, lists a collapsible group for each, with its commands.
   */
  private fun fill() {
    val context = requireContext()
    val screen = preferenceScreen
    val category = Commands.categories(context).firstOrNull { it.titleRes == categoryTitle }
    val commands = category?.commands.orEmpty()
    val parents = HashMap<String, PreferenceGroup>()
    val groupKeys = HashSet<String>()
    val newGroups = mutableListOf<AccessibilitySuitePreferenceCategory>()
    for ((index, part) in category?.groups.orEmpty().withIndex()) {
      val key = "pref_command_group_${part.group.id}"
      val group: PreferenceGroup =
        screen.findPreference<PreferenceGroup>(key)
          ?: AccessibilitySuitePreferenceCategory(context).apply {
            this.key = key
            isIconSpaceReserved = false
            screen.addPreference(this)
            newGroups += this
          }
      group.title = part.group.title
      group.order = index
      groupKeys += key
      part.commands.forEach { parents[it.value] = group }
    }
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    val manager = CommandBindings.keyComboManager(context)
    val model = manager.keyComboModel
    val keys = HashSet<String>()
    for ((index, command) in commands.withIndex()) {
      val names = gestures.filter { it.value(context, prefs) == command.value }.map { it.name }
      val shortcut =
        model?.let {
          CommandBindings.keyboardShortcutText(
            manager,
            CommandBindings.keyboardKey(context, it, command),
          )
        }
      val summary = (names + listOfNotNull(shortcut)).joinToString(", ").ifEmpty { null }
      val key = "pref_command_${command.value}"
      val parent = parents[command.value] ?: screen
      val row: Preference =
        screen.findPreference(key)
          ?: AccessibilitySuitePreference(context).apply {
            this.key = key
            isPersistent = false
            isIconSpaceReserved = false
            fragment = CommandFragment::class.java.name
            extras.putString(CommandFragment.ARG_COMMAND, command.value)
            parent.addPreference(this)
          }
      row.title = if (parent === screen) command.label else command.labelInGroup
      row.summary = summary
      row.order = index
      keys += key
    }
    remove(screen, keys, groupKeys)
    for (group in newGroups) {
      group.setCollapsible(getString(R.string.category_collapsed), getString(R.string.category_expanded))
    }
  }

  /** Removes the rows of [group] whose keys aren't in [keys], and groups not in [groupKeys]. */
  private fun remove(group: PreferenceGroup, keys: Set<String>, groupKeys: Set<String>) {
    for (i in group.preferenceCount - 1 downTo 0) {
      val row = group.getPreference(i)
      when {
        row is PreferenceGroup && row.key in groupKeys -> remove(row, keys, groupKeys)
        row.key !in keys -> group.removePreference(row)
      }
    }
  }

  companion object {
    const val ARG_CATEGORY = "category"
  }
}

/**
 * Returns the gestures that can be assigned, read from the Gestures screen, which [fragment] shows
 * only until it sets its own screen.
 */
internal fun readGestures(fragment: SandFlyBaseFragment): List<CommandBindings.GestureSlot> {
  fragment.addPreferencesFromResource(R.xml.gesture_preferences)
  return CommandBindings.gestures(fragment.requireContext(), fragment.preferenceScreen)
}

/**
 * Returns the categories of Gestures > Quick Tasks, with their gestures, read from the Gestures
 * screen as [readGestureCategories] reads them.
 */
internal fun readQuickTaskCategories(
  fragment: SandFlyBaseFragment
): List<CommandBindings.GestureCategory> {
  fragment.addPreferencesFromResource(R.xml.gesture_preferences)
  return CommandBindings.quickTaskCategories(fragment.requireContext(), fragment.preferenceScreen)
}

/** Returns the categories of the Gestures screen, with their gestures, as [readGestures] reads them. */
internal fun readGestureCategories(
  fragment: SandFlyBaseFragment,
  swipesBeforeLift: Boolean = SwipesBeforeLift.isOnByDefault(fragment.requireContext()),
  twoFingerSwipes: Boolean = false,
): List<CommandBindings.GestureCategory> {
  fragment.addPreferencesFromResource(R.xml.gesture_preferences)
  return CommandBindings.gestureCategories(
    fragment.requireContext(),
    fragment.preferenceScreen,
    swipesBeforeLift,
    twoFingerSwipes,
  )
}
