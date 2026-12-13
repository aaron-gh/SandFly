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
import android.text.InputType
import android.view.View
import androidx.preference.PreferenceScreen
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.account.AccountDialogs
import io.github.aaron_gh.sandfly.screenreader.account.SandflyAccount
import io.github.aaron_gh.sandfly.screenreader.soundthemes.SoundThemeInstallActivity
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import java.util.concurrent.Executors

/**
 * The scripts in the SandFly directory, which SandFly users uploaded. Choosing one offers to
 * install or report it. Also signing in, and the uploads of the account signed in.
 */
open class ScriptDirectoryFragment : ScriptInstallFragment() {
  protected open val kind = DirectoryKind.SCRIPT
  private var items: List<DirectoryItem>? = null
  private var more = false
  private var loading = false
  private var error: String? = null
  private var query = ""
  /** The category listed: null for every category, [SandflyDirectory.NO_CATEGORY], or an ID. */
  private var category: String? = null
  private var categories: List<DirectoryCategory> = emptyList()
  /** Counts loads, so that a page loaded for an earlier search, order or category is dropped. */
  private var generation = 0
  private val prefs by lazy { SharedPreferencesUtils.getSharedPreferences(requireContext()) }

  public override fun getTitle(): CharSequence = getText(R.string.sandfly_directory)

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    if (items == null && !loading) load(reset = true)
  }

  override fun state(): Any? =
    listOf(items, more, loading, error, query, category, categories, DirectoryBrowse.sort(prefs), SandflyAccount.get(requireContext()))

  override fun build(screen: PreferenceScreen) {
    val context = requireContext()
    screen.action(getString(R.string.directory_search), query.ifEmpty { null }) { askQuery() }
    if (categories.isNotEmpty() || category != null) {
      screen.action(getString(R.string.directory_category), DirectoryBrowse.filterName(context, category, categories)) {
        DirectoryBrowse.chooseFilter(this, category, categories) {
          category = it
          load(reset = true)
        }
      }
    }
    screen.action(getString(R.string.directory_sort), getString(DirectoryBrowse.sort(prefs).title)) {
      DirectoryBrowse.chooseSort(this, prefs) { load(reset = true) }
    }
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
    shown.forEach { item -> screen.action(titleOf(item), summaryOf(item)) { choose(item) } }
    if (more) {
      screen.action(getString(if (loading) R.string.script_source_loading else R.string.directory_more)) {
        if (!loading) load(reset = false)
      }
    }
    val uploads = screen.category(getString(R.string.directory_uploads_category))
    uploads.action(getString(R.string.account_title), AccountDialogs.summary(context)) {
      AccountDialogs.manage(this) { rebuild() }
    }
    if (SandflyAccount.get(context) != null) {
      uploads.link(getString(R.string.directory_your_uploads), null, DirectoryUploadsFragment::class.java, "")
      uploads.link(getString(R.string.directory_notifications), null, DirectoryNotificationsFragment::class.java, "")
    }
  }

  private fun titleOf(item: DirectoryItem) = getString(R.string.directory_item_title, item.name, item.version)

  protected fun summaryOf(item: DirectoryItem): String {
    val lines = mutableListOf<String>()
    if (item.kind == DirectoryKind.SCRIPT) {
      lines += getString(if (item.signed) R.string.script_signed else R.string.script_unsigned)
    }
    item.uploader?.let { lines += getString(R.string.directory_uploaded_by, it) }
    DirectoryBrowse.categoryLine(requireContext(), item)?.let { lines += it }
    lines += DirectoryReviews.ratingSummary(requireContext(), item.rating, item.ratings)
    item.description?.let { lines += it }
    return lines.joinToString("\n")
  }

  private fun choose(item: DirectoryItem) {
    val actions =
      listOf(getString(R.string.directory_install), getString(R.string.directory_reviews), getString(R.string.directory_report))
    choose(titleOf(item), actions) { which ->
      when (which) {
        0 -> install(item)
        1 -> openReviews(item.id, item.name)
        else -> askReport(item)
      }
    }
  }

  protected open fun install(item: DirectoryItem) {
    toast(getString(R.string.script_source_downloading, item.name))
    read(ScriptFrom.Directory, SandflyDirectory.originOf(item.id)) {
      SandflyDirectory.download(item.id, ScriptPackage.MAX_BYTES, count = true)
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
          { AccountDialogs.show(this, DirectoryUpload.messageOf(context, it)) },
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
      query,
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
    val searched = query
    val sort = DirectoryBrowse.sort(prefs)
    val filter = category
    val kind = kind
    val loaded = ++generation
    executor.execute {
      val result = runCatching { SandflyDirectory.list(kind, searched, offset, sort, filter) }
      // The categories, with how many items each holds, are loaded again with each first page.
      val found = if (reset) runCatching { SandflyDirectory.categories(kind) }.getOrNull() else null
      view?.post {
        if (!isAdded || loaded != generation) return@post
        loading = false
        found?.let { categories = it }
        result.fold(
          { page ->
            items = items.orEmpty() + page.items
            more = page.more
          },
          {
            val message = DirectoryUpload.messageOf(requireContext(), it)
            error = message
            if (items != null) toast(message)
          },
        )
        rebuild()
      }
    }
  }

  private companion object {
    val executor = Executors.newSingleThreadExecutor()
  }
}

/** The sound themes in the SandFly directory. */
class ThemeDirectoryFragment : ScriptDirectoryFragment() {
  override val kind = DirectoryKind.THEME

  override fun install(item: DirectoryItem) {
    startActivity(
      SoundThemeInstallActivity.linkIntent(
        requireContext(),
        SandflyDirectory.fileUrl(item.id, count = true),
        SandflyDirectory.originOf(item.id),
      )
    )
  }
}
