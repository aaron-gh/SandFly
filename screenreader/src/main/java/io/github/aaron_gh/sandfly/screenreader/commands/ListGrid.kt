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
import io.github.aaron_gh.sandfly.utils.FormFactorUtils

/**
 * Which lists show as a grid instead of a list: the lists of the Macros screens, the SandFly menu
 * and custom menus by their IDs, and the menus of macro folders by the IDs of the folders. A menu
 * shows its submenus the same way. Watches always show lists.
 */
object ListGrid {
  /** Whether the lists of the Macros screens show as a grid. */
  const val MACROS_KEY = "pref_macros_grid"

  /** The IDs of the menus that show as a grid: [CommandMenus.SANDFLY_MENU] and custom menus. */
  const val MENUS_KEY = "pref_menus_grid"

  /** The IDs of the macro folders whose menus show as a grid. */
  const val MACRO_FOLDERS_KEY = "pref_macro_folders_grid"

  /** The width, in dp, from which a grid has [WIDE_COLUMNS] columns instead of [COLUMNS]. */
  private const val WIDE_DP = 600
  private const val COLUMNS = 2
  private const val WIDE_COLUMNS = 3

  /** Whether lists can show as a grid on this device. */
  @JvmStatic fun isAvailable(): Boolean = !FormFactorUtils.isAndroidWear()

  /** The number of columns of a grid on a screen [widthDp] wide. */
  @JvmStatic fun columns(widthDp: Int): Int = if (widthDp >= WIDE_DP) WIDE_COLUMNS else COLUMNS

  /** The number of columns of a grid shown in [context]. */
  @JvmStatic fun columns(context: Context): Int = columns(context.resources.configuration.screenWidthDp)

  fun isMacros(prefs: SharedPreferences): Boolean = isAvailable() && prefs.getBoolean(MACROS_KEY, false)

  fun setMacros(prefs: SharedPreferences, grid: Boolean) {
    prefs.edit { if (grid) putBoolean(MACROS_KEY, true) else remove(MACROS_KEY) }
  }

  /** Whether the menu [id], the SandFly menu or a custom menu, shows as a grid. */
  @JvmStatic fun isMenu(prefs: SharedPreferences, id: String): Boolean = isIn(prefs, MENUS_KEY, id)

  @JvmStatic fun setMenu(prefs: SharedPreferences, id: String, grid: Boolean) = setIn(prefs, MENUS_KEY, id, grid)

  /** Whether the menu of the macro folder [id] shows as a grid. */
  @JvmStatic fun isFolder(prefs: SharedPreferences, id: String): Boolean = isIn(prefs, MACRO_FOLDERS_KEY, id)

  @JvmStatic fun setFolder(prefs: SharedPreferences, id: String, grid: Boolean) = setIn(prefs, MACRO_FOLDERS_KEY, id, grid)

  private fun isIn(prefs: SharedPreferences, key: String, id: String): Boolean =
    isAvailable() && prefs.getStringSet(key, null)?.contains(id) == true

  private fun setIn(prefs: SharedPreferences, key: String, id: String, on: Boolean) {
    // The set that SharedPreferences returns must not be changed.
    val ids = prefs.getStringSet(key, null).orEmpty().toMutableSet()
    val changed = if (on) ids.add(id) else ids.remove(id)
    if (!changed) return
    prefs.edit { if (ids.isEmpty()) remove(key) else putStringSet(key, ids) }
  }
}
