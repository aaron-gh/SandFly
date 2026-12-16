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
 *
 * Each grid has a column count: [AUTOMATIC], which depends on the screen width, or one from
 * [MIN_COLUMNS] to [MAX_COLUMNS]. The rows follow from the number of items.
 */
object ListGrid {
  /** Whether the lists of the Macros screens show as a grid. */
  const val MACROS_KEY = "pref_macros_grid"

  /** The IDs of the menus that show as a grid: [CommandMenus.SANDFLY_MENU] and custom menus. */
  const val MENUS_KEY = "pref_menus_grid"

  /** The IDs of the macro folders whose menus show as a grid. */
  const val MACRO_FOLDERS_KEY = "pref_macro_folders_grid"

  /** The column count of the grid of the Macros screens, when not [AUTOMATIC]. */
  const val MACROS_COLUMNS_KEY = "pref_macros_grid_columns"

  /** The column counts of the menus in [MENUS_KEY] that aren't [AUTOMATIC], as [entry]s. */
  const val MENU_COLUMNS_KEY = "pref_menus_grid_columns"

  /** The column counts of the macro folder menus in [MACRO_FOLDERS_KEY] that aren't [AUTOMATIC]. */
  const val MACRO_FOLDER_COLUMNS_KEY = "pref_macro_folders_grid_columns"

  /** The column count that depends on the screen width, as [columns] of a width gives it. */
  const val AUTOMATIC = 0
  const val MIN_COLUMNS = 2
  const val MAX_COLUMNS = 6

  /** The width, in dp, from which a grid has [WIDE_COLUMNS] columns instead of [COLUMNS]. */
  private const val WIDE_DP = 600
  private const val COLUMNS = 2
  private const val WIDE_COLUMNS = 3

  /** Whether lists can show as a grid on this device. */
  @JvmStatic fun isAvailable(): Boolean = !FormFactorUtils.isAndroidWear()

  /** The number of columns of a grid on a screen [widthDp] wide. */
  @JvmStatic fun columns(widthDp: Int): Int = if (widthDp >= WIDE_DP) WIDE_COLUMNS else COLUMNS

  /** The number of columns of a grid on a screen [widthDp] wide whose column count is [chosen]. */
  @JvmStatic
  fun columns(widthDp: Int, chosen: Int): Int = if (chosen in MIN_COLUMNS..MAX_COLUMNS) chosen else columns(widthDp)

  /** The number of columns of a grid shown in [context] whose column count is [chosen]. */
  @JvmStatic
  fun columns(context: Context, chosen: Int): Int = columns(context.resources.configuration.screenWidthDp, chosen)

  /** The column counts to choose from: [AUTOMATIC], then [MIN_COLUMNS] to [MAX_COLUMNS]. */
  val choices: List<Int> = listOf(AUTOMATIC) + (MIN_COLUMNS..MAX_COLUMNS)

  fun isMacros(prefs: SharedPreferences): Boolean = isAvailable() && prefs.getBoolean(MACROS_KEY, false)

  fun setMacros(prefs: SharedPreferences, grid: Boolean) {
    prefs.edit { if (grid) putBoolean(MACROS_KEY, true) else remove(MACROS_KEY) }
  }

  /** The column count of the grid of the Macros screens: [AUTOMATIC] or a number of columns. */
  fun macrosColumns(prefs: SharedPreferences): Int = valid(prefs.getInt(MACROS_COLUMNS_KEY, AUTOMATIC))

  fun setMacrosColumns(prefs: SharedPreferences, columns: Int) {
    prefs.edit { if (valid(columns) == AUTOMATIC) remove(MACROS_COLUMNS_KEY) else putInt(MACROS_COLUMNS_KEY, columns) }
  }

  /** Whether the menu [id], the SandFly menu or a custom menu, shows as a grid. */
  @JvmStatic fun isMenu(prefs: SharedPreferences, id: String): Boolean = isIn(prefs, MENUS_KEY, id)

  @JvmStatic fun setMenu(prefs: SharedPreferences, id: String, grid: Boolean) = setIn(prefs, MENUS_KEY, id, grid)

  /** The column count of the menu [id] as a grid: [AUTOMATIC] or a number of columns. */
  @JvmStatic fun menuColumns(prefs: SharedPreferences, id: String): Int = columnsIn(prefs, MENU_COLUMNS_KEY, id)

  @JvmStatic
  fun setMenuColumns(prefs: SharedPreferences, id: String, columns: Int) = setColumnsIn(prefs, MENU_COLUMNS_KEY, id, columns)

  /** Removes the choices of the menu [id], once the menu is deleted. */
  @JvmStatic
  fun removeMenu(prefs: SharedPreferences, id: String) {
    setMenu(prefs, id, false)
    setMenuColumns(prefs, id, AUTOMATIC)
  }

  /** Whether the menu of the macro folder [id] shows as a grid. */
  @JvmStatic fun isFolder(prefs: SharedPreferences, id: String): Boolean = isIn(prefs, MACRO_FOLDERS_KEY, id)

  @JvmStatic fun setFolder(prefs: SharedPreferences, id: String, grid: Boolean) = setIn(prefs, MACRO_FOLDERS_KEY, id, grid)

  /** The column count of the menu of the macro folder [id] as a grid: [AUTOMATIC] or a number. */
  @JvmStatic fun folderColumns(prefs: SharedPreferences, id: String): Int = columnsIn(prefs, MACRO_FOLDER_COLUMNS_KEY, id)

  @JvmStatic
  fun setFolderColumns(prefs: SharedPreferences, id: String, columns: Int) =
    setColumnsIn(prefs, MACRO_FOLDER_COLUMNS_KEY, id, columns)

  /** Removes the choices of the macro folder [id], once the folder is deleted. */
  @JvmStatic
  fun removeFolder(prefs: SharedPreferences, id: String) {
    setFolder(prefs, id, false)
    setFolderColumns(prefs, id, AUTOMATIC)
  }

  /** [columns], or [AUTOMATIC] when it isn't one of [choices]. */
  private fun valid(columns: Int): Int = if (columns in MIN_COLUMNS..MAX_COLUMNS) columns else AUTOMATIC

  /** The entry of a set that gives [id] [columns] columns. The count follows the last colon. */
  private fun entry(id: String, columns: Int): String = "$id:$columns"

  private fun columnsIn(prefs: SharedPreferences, key: String, id: String): Int {
    val prefix = "$id:"
    val entry = prefs.getStringSet(key, null)?.firstOrNull { it.startsWith(prefix) && it.indexOf(':', prefix.length) < 0 }
    return valid(entry?.substring(prefix.length)?.toIntOrNull() ?: AUTOMATIC)
  }

  private fun setColumnsIn(prefs: SharedPreferences, key: String, id: String, columns: Int) {
    val prefix = "$id:"
    val old = prefs.getStringSet(key, null).orEmpty()
    // The set that SharedPreferences returns must not be changed.
    val entries = old.filterNot { it.startsWith(prefix) && it.indexOf(':', prefix.length) < 0 }.toMutableSet()
    if (valid(columns) != AUTOMATIC) entries.add(entry(id, columns))
    if (entries == old) return
    prefs.edit { if (entries.isEmpty()) remove(key) else putStringSet(key, entries) }
  }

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
