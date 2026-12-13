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

package io.github.aaron_gh.sandfly.screenreader.scripting

import android.content.Context
import android.content.SharedPreferences
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.account.AccountDialogs

/** The order and category of the SandFly directory's lists, and the category of an upload. */
object DirectoryBrowse {
  /** The order the directory's lists are in, the same for every kind. */
  private const val KEY_SORT = "pref_directory_sort"

  fun sort(prefs: SharedPreferences): DirectorySort =
    DirectorySort.entries.firstOrNull { it.api == prefs.getString(KEY_SORT, null) } ?: DirectorySort.NAME

  /** Asks for the order of the lists, keeps it, and calls [changed] when it changed. */
  fun chooseSort(fragment: Fragment, prefs: SharedPreferences, changed: () -> Unit) {
    val context = fragment.requireContext()
    val current = sort(prefs)
    val sorts = DirectorySort.entries
    AlertDialog.Builder(context)
      .setTitle(R.string.directory_sort)
      .setSingleChoiceItems(sorts.map { context.getString(it.title) }.toTypedArray(), sorts.indexOf(current)) { dialog, which ->
        dialog.dismiss()
        if (sorts[which] != current) {
          prefs.edit().putString(KEY_SORT, sorts[which].api).apply()
          changed()
        }
      }
      .setNegativeButton(android.R.string.cancel, null)
      .show()
  }

  /** The category [filter] of a list: null for every category, [SandflyDirectory.NO_CATEGORY], or an ID. */
  fun filterName(context: Context, filter: String?, categories: List<DirectoryCategory>): String =
    when (filter) {
      null -> context.getString(R.string.directory_category_all)
      SandflyDirectory.NO_CATEGORY -> context.getString(R.string.directory_category_none)
      else -> categories.firstOrNull { it.id == filter }?.name ?: context.getString(R.string.directory_category_all)
    }

  /** Asks for the category of a list among [categories], each with how many items it holds. */
  fun chooseFilter(fragment: Fragment, filter: String?, categories: List<DirectoryCategory>, onChoose: (String?) -> Unit) {
    val context = fragment.requireContext()
    val ids = listOf(null, SandflyDirectory.NO_CATEGORY) + categories.map { it.id }
    val names =
      listOf(context.getString(R.string.directory_category_all), context.getString(R.string.directory_category_none)) +
        categories.map { context.resources.getQuantityString(R.plurals.directory_category_items, it.items, it.name, it.items) }
    AlertDialog.Builder(context)
      .setTitle(R.string.directory_category)
      .setSingleChoiceItems(names.toTypedArray(), ids.indexOf(filter).coerceAtLeast(0)) { dialog, which ->
        dialog.dismiss()
        if (ids[which] != filter) onChoose(ids[which])
      }
      .setNegativeButton(android.R.string.cancel, null)
      .show()
  }

  /** The line naming [item]'s category, or null without one. */
  fun categoryLine(context: Context, item: DirectoryItem): String? =
    item.categoryName?.let { context.getString(R.string.directory_category_value, it) }

  /**
   * Asks for the category of the account's upload [item], loading the categories for its kind, and
   * puts it there. Calls [done] with the changed item.
   */
  fun chooseCategory(fragment: Fragment, item: DirectoryItem, done: (DirectoryItem) -> Unit = {}) {
    val context = fragment.requireContext().applicationContext
    AccountDialogs.background(fragment, { SandflyDirectory.categories(item.kind) }) { result ->
      result.fold(
        { categories ->
          if (categories.isEmpty()) AccountDialogs.show(fragment, context.getString(R.string.directory_no_categories))
          else askCategory(fragment, item, categories, done)
        },
        { AccountDialogs.show(fragment, SandflyDirectory.messageOf(context, it)) },
      )
    }
  }

  private fun askCategory(fragment: Fragment, item: DirectoryItem, categories: List<DirectoryCategory>, done: (DirectoryItem) -> Unit) {
    if (!fragment.isAdded) return
    val context = fragment.requireContext()
    val ids = listOf<String?>(null) + categories.map { it.id }
    val names = listOf(context.getString(R.string.directory_category_none)) + categories.map { it.name }
    AlertDialog.Builder(context)
      .setTitle(context.getString(R.string.directory_category_of, item.name))
      .setSingleChoiceItems(names.toTypedArray(), ids.indexOf(item.category).coerceAtLeast(0)) { dialog, which ->
        dialog.dismiss()
        if (ids[which] != item.category) set(fragment, item, ids[which], done)
      }
      .setNegativeButton(android.R.string.cancel, null)
      .show()
  }

  private fun set(fragment: Fragment, item: DirectoryItem, category: String?, done: (DirectoryItem) -> Unit) {
    val context = fragment.requireContext().applicationContext
    AccountDialogs.background(fragment, { SandflyDirectory.setCategory(context, item.id, category) }) { result ->
      result.fold(
        { changed ->
          val text = categoryLine(context, changed) ?: context.getString(R.string.directory_category_none)
          Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
          done(changed)
        },
        { AccountDialogs.show(fragment, SandflyDirectory.messageOf(context, it)) },
      )
    }
  }

  /**
   * Shows [message] after uploading [item]. When the item has no category and there are categories
   * for its kind, the dialog also offers to choose one.
   */
  fun uploaded(fragment: Fragment, item: DirectoryItem, message: CharSequence) {
    if (item.category != null) {
      AccountDialogs.show(fragment, message)
      return
    }
    AccountDialogs.background(fragment, { SandflyDirectory.categories(item.kind) }) { result ->
      val categories = result.getOrNull().orEmpty()
      if (categories.isEmpty()) {
        AccountDialogs.show(fragment, message)
      } else {
        AlertDialog.Builder(fragment.requireContext())
          .setMessage(message)
          .setPositiveButton(R.string.directory_category_choose) { _, _ -> askCategory(fragment, item, categories) {} }
          .setNegativeButton(android.R.string.ok, null)
          .show()
      }
    }
  }
}
