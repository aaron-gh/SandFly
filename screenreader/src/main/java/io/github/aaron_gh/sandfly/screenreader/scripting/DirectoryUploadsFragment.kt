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

import android.os.Bundle
import android.view.View
import androidx.preference.PreferenceGroup
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.account.AccountDialogs
import io.github.aaron_gh.sandfly.screenreader.notifications.NotificationCodeFragment

/** What the account signed in uploaded. Choosing an upload offers its reviews, or to delete it. */
class DirectoryUploadsFragment : NotificationCodeFragment(R.string.directory_your_uploads) {
  private var items: List<DirectoryItem>? = null
  private var error: String? = null

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    if (items == null) load()
  }

  override fun build(screen: PreferenceGroup) {
    when {
      error != null -> {
        screen.action(error.orEmpty()) {}.isSelectable = false
        screen.action(getString(R.string.script_source_retry)) { load() }
      }
      items == null -> screen.action(getString(R.string.script_source_loading)) {}.isSelectable = false
      items.isNullOrEmpty() -> screen.action(getString(R.string.directory_no_uploads)) {}.isSelectable = false
    }
    items.orEmpty().forEach { item ->
      val lines = mutableListOf(getString(item.kind.title))
      if (item.kind == DirectoryKind.SCRIPT) {
        lines += getString(if (item.signed) R.string.script_signed else R.string.script_unsigned)
      }
      if (item.deleted) {
        lines +=
          item.deletedReason?.let { getString(R.string.directory_review_removed_reason, it) }
            ?: getString(R.string.directory_removed_by_sandfly)
      } else {
        item.deletedVersions.forEach { (version, reason) ->
          lines += getString(R.string.directory_version_removed, version, reason)
        }
      }
      DirectoryBrowse.categoryLine(requireContext(), item)?.let { lines += it }
      lines += resources.getQuantityString(R.plurals.directory_downloads, item.downloads.toInt(), item.downloads.toInt())
      lines += DirectoryReviews.ratingSummary(requireContext(), item.rating, item.ratings)
      val title = getString(R.string.directory_item_title, item.name, item.version)
      screen.action(title, lines.joinToString("\n")) {
        val actions = listOf(getString(R.string.directory_reviews), getString(R.string.directory_delete))
        // An item SandFly removed can't be put in a category.
        choose(title, if (item.deleted) actions else actions + getString(R.string.directory_category)) { which ->
          if (which == 0) {
            openReviews(item.id, item.name)
          } else if (which == 2) {
            DirectoryBrowse.chooseCategory(this, item) { changed ->
              items = items?.map { if (it.id == changed.id) changed.copy(deletedVersions = it.deletedVersions) else it }
              rebuild()
            }
          } else {
            confirm(
              getString(R.string.directory_delete_title, item.name) + "\n\n" + getString(R.string.directory_delete_message),
              R.string.directory_delete,
            ) {
              delete(item)
            }
          }
        }
      }
    }
  }

  private fun delete(item: DirectoryItem) {
    val context = requireContext().applicationContext
    AccountDialogs.background(this, { SandflyDirectory.delete(context, item.id) }) { result ->
      result.exceptionOrNull()?.let { AccountDialogs.show(this, SandflyDirectory.messageOf(context, it)) }
      load()
    }
  }

  private fun load() {
    items = null
    error = null
    rebuild()
    val context = requireContext().applicationContext
    AccountDialogs.background(this, { SandflyDirectory.mine(context) }) { result ->
      result.fold({ items = it }, { error = SandflyDirectory.messageOf(context, it) })
      rebuild()
    }
  }
}
