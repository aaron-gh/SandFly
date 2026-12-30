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

package io.github.aaron_gh.sandfly.screenreader.nvdaremote

import android.os.Bundle
import androidx.preference.PreferenceGroup
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySuitePreferenceCategory
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.commands.CommandBindings
import io.github.aaron_gh.sandfly.screenreader.commands.PerformGesture
import io.github.aaron_gh.sandfly.screenreader.commands.readQuickTaskCategories
import io.github.aaron_gh.sandfly.screenreader.notifications.NotificationCodeFragment

/**
 * NVDA Remote > Gesture keys: the key or key combination each gesture sends to the computer while
 * gesture keys are on, in the categories of the Gestures screen, with the gestures that Quick Tasks
 * can take. A key is chosen from a list, then the modifier keys pressed with it.
 */
class GestureKeysFragment : NotificationCodeFragment(R.string.title_pref_nvda_remote_gesture_keys) {

  // The gestures that can be given keys, named, grouped and in order as on the Gestures screen.
  private var categories: List<CommandBindings.GestureCategory> = emptyList()

  // The name of each gesture, by gesture preference key.
  private val names = LinkedHashMap<String, CharSequence>()

  override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
    preferenceManager.setStorageDeviceProtected()
    // Read from the Gestures screen, which the screen built in code then replaces.
    categories = readQuickTaskCategories(this)
    names.clear()
    for (slot in CommandBindings.gesturesOf(categories)) names[slot.baseKey] = slot.name
    super.onCreatePreferences(savedInstanceState, rootKey)
  }

  override fun build(screen: PreferenceGroup) {
    // Opens the list of keys of the gesture performed.
    screen.action(getString(R.string.command_perform_gesture)) {
      PerformGesture.start(this, names.keys) { chooseKey(it) }
    }.isEnabled = PerformGesture.isAvailable()
    screen.action(getString(R.string.title_pref_reset_nvda_remote_gesture_keys)) {
      confirm(
        getString(R.string.nvda_remote_gesture_keys_reset_confirm),
        R.string.reset_button_in_reset_gesture_settings_confirm_dialog,
      ) {
        GestureKeys.reset(prefs)
        rebuild()
      }
    }
    val keys = GestureKeys.read(requireContext(), prefs)
    for (category in categories) {
      addCategory(screen, category, keys)
    }
    collapseCategories(screen)
  }

  private fun addCategory(
    parent: PreferenceGroup,
    category: CommandBindings.GestureCategory,
    keys: Map<String, GestureKeys.Combo>,
  ) {
    val context = requireContext()
    val group = AccessibilitySuitePreferenceCategory(context)
    // The Gestures screen's key, which keeps whether it is expanded.
    group.key = category.key
    group.title = category.title
    parent.addPreference(group)
    for (slot in category.gestures) {
      val combo = keys[slot.baseKey]
      val summary =
        if (combo == null) getString(R.string.keycombo_unassigned) else GestureKeys.label(context, combo)
      group.action(slot.name, summary) { chooseKey(slot.baseKey) }
    }
    for (subcategory in category.subcategories) {
      addCategory(group, subcategory, keys)
    }
  }

  /** Asks for the key of the gesture [gestureKey], then for its modifier keys, and saves them. */
  private fun chooseKey(gestureKey: String) {
    val name = names[gestureKey] ?: return
    val context = requireContext()
    val current = GestureKeys.read(context, prefs)[gestureKey]
    val items =
      listOf<CharSequence>(getString(R.string.keycombo_unassigned)) +
        GestureKeys.KEYS.map { GestureKeys.keyName(context, it) }
    val checked = if (current == null) 0 else GestureKeys.KEYS.indexOf(current.keyCode) + 1
    choose(name, items, checked) { index ->
      if (!isAdded) return@choose
      if (index == 0) {
        GestureKeys.set(requireContext(), prefs, gestureKey, null)
        rebuild()
        return@choose
      }
      val keyCode = GestureKeys.KEYS[index - 1]
      chooseModifiers(current?.modifiers ?: 0) { modifiers ->
        if (!isAdded) return@chooseModifiers
        GestureKeys.set(requireContext(), prefs, gestureKey, GestureKeys.Combo(modifiers, keyCode))
        rebuild()
      }
    }
  }

  /** Asks for the modifier keys, with those of [initial] checked, and calls [then] with them. */
  private fun chooseModifiers(initial: Int, then: (Int) -> Unit) {
    val context = requireContext()
    val bits = GestureKeys.MODIFIERS
    val checked = BooleanArray(bits.size) { initial and bits[it] != 0 }
    val labels = bits.map<Int, CharSequence> { GestureKeys.modifierName(context, it) }.toTypedArray()
    dialog()
      .setTitle(R.string.nvda_remote_gesture_key_modifiers)
      .setMultiChoiceItems(labels, checked) { _, which, isChecked -> checked[which] = isChecked }
      .setPositiveButton(android.R.string.ok) { _, _ ->
        then(bits.indices.filter { checked[it] }.fold(0) { modifiers, i -> modifiers or bits[i] })
      }
      .setNegativeButton(android.R.string.cancel, null)
      .show()
  }
}
