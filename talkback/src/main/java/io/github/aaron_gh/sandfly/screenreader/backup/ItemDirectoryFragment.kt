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

package com.google.android.accessibility.talkback.backup

import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.Toast
import androidx.preference.Preference
import androidx.preference.PreferenceGroup
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.talkback.account.AccountDialogs
import com.google.android.accessibility.talkback.account.SandflyAccount
import com.google.android.accessibility.talkback.notifications.NotificationCodeFragment
import com.google.android.accessibility.talkback.scripting.DirectoryItem
import com.google.android.accessibility.talkback.scripting.DirectoryKind
import com.google.android.accessibility.talkback.scripting.DirectoryNotificationsFragment
import com.google.android.accessibility.talkback.scripting.DirectoryReviews
import com.google.android.accessibility.talkback.scripting.DirectoryUploadsFragment
import com.google.android.accessibility.talkback.scripting.SandflyDirectory
import com.google.android.accessibility.talkback.scripting.openReviews
import java.util.concurrent.Executors

/**
 * The macros, gesture profiles, keymaps or app setups in the SandFly directory, of the kind
 * [ARG_KIND], searched for [ARG_QUERY] at first. Newer versions of those installed or uploaded on
 * this phone are listed first. Choosing an item offers to install or report it.
 */
class ItemDirectoryFragment : NotificationCodeFragment(R.string.sandfly_directory) {
  private val kind: DirectoryKind by lazy {
    val api = requireArguments().getString(ARG_KIND)
    DirectoryKind.entries.firstOrNull { it.api == api } ?: DirectoryKind.MACRO
  }
  private var items: List<DirectoryItem>? = null
  private var updates: List<DirectoryItem> = emptyList()
  private var more = false
  private var loading = false
  private var error: String? = null
  private var query: String? = null

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    if (query == null) query = arguments?.getString(ARG_QUERY).orEmpty()
    if (items == null && !loading) load(reset = true)
  }

  private fun PreferenceGroup.info(text: CharSequence): Preference = action(text) {}.also { it.isSelectable = false }

  override fun build(screen: PreferenceGroup) {
    val context = requireContext()
    val query = query.orEmpty()
    if (updates.isNotEmpty()) {
      val category = screen.category(R.string.directory_updates_category)
      updates.forEach { item ->
        val installed = ItemDirectory.installedVersion(prefs, item.id).orEmpty()
        category.action(
          item.name,
          getString(R.string.directory_update_available, item.version, installed),
        ) {
          choose(item)
        }
      }
    }
    screen.action(getString(R.string.directory_search), query.ifEmpty { null }) { askQuery() }
    val shown = items.orEmpty()
    when {
      error != null && shown.isEmpty() -> {
        screen.info(error.orEmpty())
        screen.action(getString(R.string.script_source_retry)) { load(reset = true) }
      }
      items == null -> screen.info(getString(R.string.script_source_loading))
      shown.isEmpty() ->
        screen.info(getString(if (query.isEmpty()) R.string.directory_empty else R.string.directory_none_found))
    }
    shown.forEach { item -> screen.action(item.name, summaryOf(item)) { choose(item) } }
    if (more) {
      screen.action(getString(if (loading) R.string.script_source_loading else R.string.directory_more)) {
        if (!loading) load(reset = false)
      }
    }
    val uploads = screen.category(R.string.directory_uploads_category)
    uploads.action(getString(R.string.account_title), AccountDialogs.summary(context)) {
      AccountDialogs.manage(this) { rebuild() }
    }
    if (SandflyAccount.get(context) != null) {
      uploads.link(getString(R.string.directory_your_uploads), null, DirectoryUploadsFragment::class.java) {}
      uploads.link(getString(R.string.directory_notifications), null, DirectoryNotificationsFragment::class.java) {}
    }
  }

  private fun summaryOf(item: DirectoryItem): String {
    val lines = mutableListOf<String>()
    val installed = ItemDirectory.installedVersion(prefs, item.id)
    lines +=
      when {
        installed == null -> getString(R.string.directory_version, item.version)
        SandflyDirectory.compareVersions(item.version, installed) > 0 ->
          getString(R.string.directory_update_available, item.version, installed)
        else -> getString(R.string.directory_installed_version, installed)
      }
    item.uploader?.let { lines += getString(R.string.directory_uploaded_by, it) }
    lines += DirectoryReviews.ratingSummary(requireContext(), item.rating, item.ratings)
    item.description?.let { lines += it }
    return lines.joinToString("\n")
  }

  private fun choose(item: DirectoryItem) {
    val actions =
      listOf(getString(R.string.directory_install), getString(R.string.directory_reviews), getString(R.string.directory_report))
    choose(item.name, actions) { which ->
      when (which) {
        0 -> install(item)
        1 -> openReviews(item.id, item.name)
        else -> askReport(item)
      }
    }
  }

  private fun install(item: DirectoryItem) {
    ItemDirectory.install(this, item) {
      updates = updates.filterNot { it.id == item.id }
      rebuild()
    }
  }

  private fun askReport(item: DirectoryItem) {
    val context = requireContext().applicationContext
    AccountDialogs.askText(
      this,
      getString(R.string.directory_report_title, item.name),
      getString(R.string.directory_report_message),
      getString(R.string.directory_report_reason),
      InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES,
      "",
      1000,
      multiLine = true,
    ) { reason ->
      if (reason.isBlank()) return@askText
      AccountDialogs.background(this, { SandflyDirectory.report(item.id, reason) }) { result ->
        result.fold(
          { toast(R.string.directory_reported) },
          { AccountDialogs.show(this, SandflyDirectory.messageOf(context, it)) },
        )
      }
    }
  }

  private fun askQuery() {
    AccountDialogs.askText(
      this,
      getString(R.string.directory_search),
      null,
      getString(R.string.directory_search),
      InputType.TYPE_CLASS_TEXT,
      query.orEmpty(),
      40,
    ) {
      query = it
      load(reset = true)
    }
  }

  private fun load(reset: Boolean) {
    if (reset) {
      items = null
      more = false
    }
    loading = true
    error = null
    rebuild()
    val offset = items?.size ?: 0
    val searched = query.orEmpty()
    val kind = kind
    // Newer versions of the items on this phone, looked up with the first page.
    val installed = if (reset) ItemDirectory.origins(prefs).filter { it.kind == kind } else emptyList()
    executor.execute {
      val result = runCatching { SandflyDirectory.list(kind, searched, offset) }
      val found =
        runCatching {
          if (installed.isEmpty()) emptyList()
          else
            SandflyDirectory.versions(installed.map { it.id }).values.filter { item ->
              val origin = installed.first { it.id == item.id }
              SandflyDirectory.compareVersions(item.version, origin.version) > 0
            }
        }
      view?.post {
        if (!isAdded || searched != query.orEmpty()) return@post
        loading = false
        if (reset) updates = found.getOrDefault(emptyList()).sortedBy { it.name.lowercase() }
        result.fold(
          { page ->
            items = items.orEmpty() + page.items
            more = page.more
          },
          {
            val message = SandflyDirectory.messageOf(requireContext(), it)
            error = message
            if (items != null) Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
          },
        )
        rebuild()
      }
    }
  }

  companion object {
    /** The [DirectoryKind.api] of the items listed. */
    const val ARG_KIND = "kind"

    /** What the list is searched for when it opens, such as an app's package. */
    const val ARG_QUERY = "query"

    private val executor = Executors.newSingleThreadExecutor()
  }
}
