/*
 * Copyright 2026 Backtalk contributors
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

package io.github.aaron_gh.sandfly.screenreader.status

import android.content.SharedPreferences

/**
 * Which status items are spoken, and in what order. The order holds every item, including turned
 * off ones, so that an item keeps its place when it is turned back on. An item missing from a
 * saved order, because it was added in a later version, goes after the item before it in the
 * default order. Items in [OFF_BY_DEFAULT] are spoken only once turned on; the others until turned
 * off.
 */
object StatusSettings {
  private const val PREF_ORDER = "pref_status_item_order"
  private const val PREF_DISABLED = "pref_status_items_disabled"
  private const val PREF_ENABLED = "pref_status_items_enabled"
  private const val SEPARATOR = ","

  /** Items that are off until turned on. They are stored in [PREF_ENABLED]. */
  @JvmField
  val OFF_BY_DEFAULT: Set<StatusItem> =
    setOf(
      StatusItem.DAY_OF_WEEK,
      StatusItem.DATE,
      StatusItem.WEEK_NUMBER,
      StatusItem.DATA_NETWORK,
      StatusItem.APP_WIDGETS,
    )

  fun order(prefs: SharedPreferences): List<StatusItem> {
    val order = parse(prefs.getString(PREF_ORDER, null)).toMutableList()
    var previous: StatusItem? = null
    for (item in StatusReader.DEFAULT_ITEMS) {
      if (item !in order) {
        order.add(previous?.let { order.indexOf(it) + 1 } ?: 0, item)
      }
      previous = item
    }
    return order
  }

  @JvmStatic
  fun enabledItems(prefs: SharedPreferences): List<StatusItem> {
    val disabled = parse(prefs.getString(PREF_DISABLED, null))
    val enabled = parse(prefs.getString(PREF_ENABLED, null))
    return order(prefs).filter { isEnabled(it, disabled, enabled) }
  }

  fun isEnabled(prefs: SharedPreferences, item: StatusItem): Boolean =
    isEnabled(
      item,
      parse(prefs.getString(PREF_DISABLED, null)),
      parse(prefs.getString(PREF_ENABLED, null)),
    )

  private fun isEnabled(
    item: StatusItem,
    disabled: List<StatusItem>,
    enabled: List<StatusItem>,
  ): Boolean = if (item in OFF_BY_DEFAULT) item in enabled else item !in disabled

  fun setEnabled(prefs: SharedPreferences, item: StatusItem, enabled: Boolean) {
    val key = if (item in OFF_BY_DEFAULT) PREF_ENABLED else PREF_DISABLED
    val items = parse(prefs.getString(key, null)).toMutableList()
    items.remove(item)
    if (enabled == (item in OFF_BY_DEFAULT)) {
      items += item
    }
    prefs.edit().putString(key, format(items)).apply()
  }

  /**
   * Moves an item by [offset] places among the items not in [hidden], which a device doesn't show.
   * Hidden items keep their places. Returns the item's new index among the shown items, or null if
   * it cannot move.
   */
  fun move(
    prefs: SharedPreferences,
    item: StatusItem,
    offset: Int,
    hidden: Set<StatusItem> = emptySet(),
  ): Int? {
    val full = order(prefs)
    val shown = full.filter { it !in hidden }.toMutableList()
    val newIndex = shown.indexOf(item) + offset
    if (item in hidden || newIndex !in shown.indices) {
      return null
    }
    shown.remove(item)
    shown.add(newIndex, item)
    val order = shown.toMutableList()
    full.forEachIndexed { index, it -> if (it in hidden) order.add(minOf(index, order.size), it) }
    prefs.edit().putString(PREF_ORDER, format(order)).apply()
    return newIndex
  }

  private fun parse(value: String?): List<StatusItem> =
    value
      .orEmpty()
      .split(SEPARATOR)
      .mapNotNull { name -> StatusItem.entries.firstOrNull { it.name == name } }
      .distinct()

  private fun format(items: List<StatusItem>): String = items.joinToString(SEPARATOR) { it.name }
}
