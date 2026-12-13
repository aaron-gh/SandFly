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
import androidx.core.content.edit
import io.github.aaron_gh.sandfly.screenreader.braillecommands.BrailleCommands
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.gesture.AppGestures
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureProfiles
import io.github.aaron_gh.sandfly.screenreader.gesture.ItemGestures
import io.github.aaron_gh.sandfly.screenreader.keyboard.KeyComboModel

/** Finds whether the saved settings assign a command to anything, and takes it off them. */
object CommandAssignments {

  /**
   * Whether [saved], the preferences as [android.content.SharedPreferences.getAll] gives them,
   * assign the command saved as [value]: a gesture, arrow key or menu item saved as the value, the
   * value inside a list or a JSON setting such as app gestures and gesture profiles, or a keyboard
   * shortcut saved under the value. Commands assigned by default are not in [saved].
   */
  @JvmStatic
  fun isAssigned(saved: Map<String, *>, value: String): Boolean {
    if (value.isEmpty()) {
      return false
    }
    val shortcutKey = Commands.shortcutKey(value)
    return saved.any { (key, setting) ->
      when (setting) {
        is String -> containsValue(setting, value)
        is Set<*> -> setting.any { it is String && containsValue(it, value) }
        is Long ->
          setting != KeyComboModel.KEY_COMBO_CODE_UNASSIGNED.toLong() &&
            containsValue(key, shortcutKey)
        else -> false
      }
    }
  }

  /**
   * Takes the command saved as [value] off everything in [prefs] that runs it: a gesture, arrow key
   * or edge menu item saved as the value becomes unassigned, the gestures and keys of apps, rules of
   * Gestures on items and gesture profiles that run it go back to what they run without them, menus,
   * custom reading controls and braille commands lose it, and its keyboard shortcuts are removed.
   */
  @JvmStatic
  fun unassign(context: Context, prefs: SharedPreferences, value: String) {
    if (value.isEmpty()) {
      return
    }
    val unassigned = context.getString(R.string.shortcut_value_unassigned)
    val shortcutKey = Commands.shortcutKey(value)
    val saved = prefs.all
    prefs.edit {
      for ((key, setting) in saved) {
        when {
          setting is String && setting == value -> putString(key, unassigned)
          // The key combination and the trigger modifier switch of each keymap.
          (setting is Long || setting is Boolean) && containsValue(key, shortcutKey) -> remove(key)
        }
      }
    }
    val apps = AppGestures.read(prefs)
    if (apps.values.any { value in it.gestures.values || value in it.keys.values }) {
      AppGestures.write(
        prefs,
        apps.mapValues { (_, app) ->
          app.copy(
            gestures = app.gestures.filterValues { it != value },
            keys = app.keys.filterValues { it != value },
          )
        },
      )
    }
    val rules = ItemGestures.read(prefs)
    if (rules.any { value in it.gestures.values }) {
      ItemGestures.write(prefs, rules.map { rule -> rule.copy(gestures = rule.gestures.filterValues { it != value }) })
    }
    val profiles = GestureProfiles.read(prefs)
    if (profiles.any { value in it.gestures.values }) {
      GestureProfiles.write(
        prefs,
        profiles.map { profile -> profile.copy(gestures = profile.gestures.filterValues { it != value }) },
      )
    }
    CommandMenus.removeCommand(context, prefs, value)
    BrailleCommands.removeCommand(context, prefs, value)
    // The running screen reader keeps the shortcuts of its keymap in memory.
    val model = SandFlyService.getInstance()?.keyComboManager?.keyComboModel ?: return
    if (model.getKeyComboForKey(shortcutKey).keyComboCode != KeyComboModel.KEY_COMBO_CODE_UNASSIGNED.toLong()) {
      model.clearKeyCombo(shortcutKey)
    }
  }

  /** Whether [text] holds [value] whole, not as part of a longer value. */
  private fun containsValue(text: String, value: String): Boolean {
    var start = text.indexOf(value)
    while (start >= 0) {
      val end = start + value.length
      if (
        (start == 0 || !isValueChar(text[start - 1])) &&
          (end == text.length || !isValueChar(text[end]))
      ) {
        return true
      }
      start = text.indexOf(value, start + 1)
    }
    return false
  }

  private fun isValueChar(char: Char): Boolean = char.isLetterOrDigit() || char == '_'
}
