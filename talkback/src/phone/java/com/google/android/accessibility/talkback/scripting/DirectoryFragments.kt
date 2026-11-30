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

package com.google.android.accessibility.talkback.scripting

import android.os.Bundle
import android.text.InputType
import android.view.View
import androidx.preference.PreferenceScreen
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.talkback.soundthemes.SoundThemeInstallActivity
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

  public override fun getTitle(): CharSequence = getText(R.string.sandfly_directory)

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    if (items == null && !loading) load(reset = true)
  }

  override fun state(): Any? =
    listOf(items, more, loading, error, query, SandflyDirectory.account(requireContext()))

  override fun build(screen: PreferenceScreen) {
    val context = requireContext()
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
    shown.forEach { item -> screen.action(titleOf(item), summaryOf(item)) { choose(item) } }
    if (more) {
      screen.action(getString(if (loading) R.string.script_source_loading else R.string.directory_more)) {
        if (!loading) load(reset = false)
      }
    }
    val account = SandflyDirectory.account(context)
    val uploads = screen.category(getString(R.string.directory_uploads_category))
    if (account == null) {
      uploads.action(getString(R.string.directory_sign_in)) {
        DirectoryUpload.signIn(this) { rebuild() }
      }
    } else {
      uploads.link(getString(R.string.directory_your_uploads), null, DirectoryUploadsFragment::class.java, "")
      uploads.action(
        getString(R.string.directory_name),
        getString(R.string.directory_signed_in_as, account.name, account.email),
      ) {
        DirectoryUpload.askName(this, account.name) { name ->
          DirectoryUpload.background(this, { SandflyDirectory.rename(context.applicationContext, name) }) { result ->
            result.exceptionOrNull()?.let { DirectoryUpload.show(this, DirectoryUpload.messageOf(context, it)) }
            rebuild()
          }
        }
      }
      uploads.action(getString(R.string.directory_sign_out)) {
        DirectoryUpload.background(this, { SandflyDirectory.signOut(context.applicationContext) }) { rebuild() }
      }
    }
  }

  private fun titleOf(item: DirectoryItem) = getString(R.string.directory_item_title, item.name, item.version)

  protected fun summaryOf(item: DirectoryItem): String {
    val lines = mutableListOf<String>()
    if (item.kind == DirectoryKind.SCRIPT) {
      lines += getString(if (item.signed) R.string.script_signed else R.string.script_unsigned)
    }
    item.uploader?.let { lines += getString(R.string.directory_uploaded_by, it) }
    item.description?.let { lines += it }
    return lines.joinToString("\n")
  }

  private fun choose(item: DirectoryItem) {
    val actions = listOf(getString(R.string.directory_install), getString(R.string.directory_report))
    choose(titleOf(item), actions) { which -> if (which == 0) install(item) else askReport(item) }
  }

  protected open fun install(item: DirectoryItem) {
    toast(getString(R.string.script_source_downloading, item.name))
    read(ScriptFrom.Directory, SandflyDirectory.originOf(item.id)) {
      SandflyDirectory.download(item.id, ScriptPackage.MAX_BYTES, count = true)
    }
  }

  private fun askReport(item: DirectoryItem) {
    val context = requireContext().applicationContext
    DirectoryUpload.askText(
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
      DirectoryUpload.background(this, { SandflyDirectory.report(item.id, reason) }) { result ->
        result.fold(
          { toast(R.string.directory_reported) },
          { DirectoryUpload.show(this, DirectoryUpload.messageOf(context, it)) },
        )
      }
    }
  }

  private fun askQuery() {
    DirectoryUpload.askText(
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
    executor.execute {
      val result = runCatching { SandflyDirectory.list(kind, searched, offset) }
      view?.post {
        if (!isAdded || searched != query) return@post
        loading = false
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

/** What the account signed in uploaded. Choosing an upload offers to delete it. */
class DirectoryUploadsFragment : ScriptScreenFragment() {
  private var items: List<DirectoryItem>? = null
  private var error: String? = null

  public override fun getTitle(): CharSequence = getText(R.string.directory_your_uploads)

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    if (items == null) load()
  }

  override fun state(): Any? = items to error

  override fun build(screen: PreferenceScreen) {
    when {
      error != null -> {
        screen.info(error.orEmpty())
        screen.action(getString(R.string.script_source_retry)) { load() }
      }
      items == null -> screen.info(getString(R.string.script_source_loading))
      items.isNullOrEmpty() -> screen.info(getString(R.string.directory_no_uploads))
    }
    items.orEmpty().forEach { item ->
      val lines = mutableListOf(
        getString(if (item.kind == DirectoryKind.SCRIPT) R.string.directory_kind_script else R.string.directory_kind_theme)
      )
      if (item.kind == DirectoryKind.SCRIPT) {
        lines += getString(if (item.signed) R.string.script_signed else R.string.script_unsigned)
      }
      if (item.deleted) lines += getString(R.string.directory_removed_by_sandfly)
      lines += resources.getQuantityString(R.plurals.directory_downloads, item.downloads.toInt(), item.downloads.toInt())
      screen.action(getString(R.string.directory_item_title, item.name, item.version), lines.joinToString("\n")) {
        confirm(
          getString(R.string.directory_delete_title, item.name),
          getString(R.string.directory_delete_message),
          R.string.directory_delete,
        ) {
          delete(item)
        }
      }
    }
  }

  private fun delete(item: DirectoryItem) {
    val context = requireContext().applicationContext
    DirectoryUpload.background(this, { SandflyDirectory.delete(context, item.id) }) { result ->
      result.exceptionOrNull()?.let { DirectoryUpload.show(this, DirectoryUpload.messageOf(context, it)) }
      load()
    }
  }

  private fun load() {
    items = null
    error = null
    rebuild()
    val context = requireContext().applicationContext
    DirectoryUpload.background(this, { SandflyDirectory.mine(context) }) { result ->
      result.fold({ items = it }, { error = DirectoryUpload.messageOf(context, it) })
      rebuild()
    }
  }
}
