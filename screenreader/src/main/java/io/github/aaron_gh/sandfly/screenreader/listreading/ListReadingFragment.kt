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

package io.github.aaron_gh.sandfly.screenreader.listreading

import android.content.Context
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.preference.Preference
import androidx.preference.PreferenceGroup
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.notifications.NotificationCodeFragment
import io.github.aaron_gh.sandfly.screenreader.notifications.RowAction

/**
 * The lists whose new items are read, opened from Verbosity, to remove them. Lists are added with
 * Read new items in this list, in the SandFly menu on an item in a list, or its command.
 */
class ListReadingFragment : NotificationCodeFragment(R.string.title_list_reading) {

  override fun build(screen: PreferenceGroup) {
    val context = requireContext()
    val lists = ReadingLists.lists(context)
    if (lists.isEmpty()) {
      screen.addPreference(
        Preference(context).apply {
          setTitle(R.string.list_reading_empty)
          isPersistent = false
          isSelectable = false
          isIconSpaceReserved = false
        }
      )
      return
    }
    val removeLabel = getString(R.string.list_reading_remove)
    lists.forEachIndexed { index, list ->
      val app = appName(context, list.packageName)
      val remove = { remove(list) }
      val row =
        screen.action(app, nameOf(list), listOf(RowAction(removeLabel, remove))) {
          choose(app, listOf(removeLabel)) { remove() }
        }
      // Rows are kept by their place, so that focus stays on the row of a removed list.
      row.key = "list$index"
    }
    screen.action(getString(R.string.list_reading_remove_all)) {
      confirmDeleteAll(lists.size) {
        ReadingLists.removeAll(context)
        changed()
      }
    }
  }

  private fun remove(list: ReadingList) {
    val context = requireContext()
    if (ReadingLists.remove(context, list)) {
      Toast.makeText(context, R.string.list_reading_removed, Toast.LENGTH_SHORT).show()
    }
    changed()
  }

  /** Has the service read the lists again, and shows them. */
  private fun changed() {
    SandFlyService.getInstance()?.listReader?.onListsChanged(null)
    rebuild()
  }

  companion object {
    /** The name of the app [packageName], or [packageName] when it isn't installed. */
    private fun appName(context: Context, packageName: String): String =
      try {
        val packageManager = context.packageManager
        packageManager
          .getApplicationLabel(packageManager.getApplicationInfo(packageName, 0))
          .toString()
          .ifBlank { packageName }
      } catch (e: PackageManager.NameNotFoundException) {
        packageName
      }

    /**
     * The name of [list]: the name it was saved with, else its resource ID as words, else its class
     * without its package.
     */
    internal fun nameOf(list: ReadingList): String =
      list.name
        ?: list.viewId?.substringAfter('/')?.replace('_', ' ')?.ifEmpty { null }
        ?: list.className?.substringAfterLast('.')?.ifEmpty { null }
        ?: list.packageName
  }
}
