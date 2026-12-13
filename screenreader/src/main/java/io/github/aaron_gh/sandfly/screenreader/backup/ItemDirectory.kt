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

package io.github.aaron_gh.sandfly.screenreader.backup

import android.content.Context
import android.content.SharedPreferences
import android.text.InputType
import android.widget.Toast
import androidx.annotation.VisibleForTesting
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.account.AccountDialogs
import io.github.aaron_gh.sandfly.screenreader.account.AccountException
import io.github.aaron_gh.sandfly.screenreader.scripting.DirectoryBrowse
import io.github.aaron_gh.sandfly.screenreader.scripting.DirectoryItem
import io.github.aaron_gh.sandfly.screenreader.scripting.DirectoryKind
import io.github.aaron_gh.sandfly.screenreader.scripting.DirectoryRights
import io.github.aaron_gh.sandfly.screenreader.scripting.SandflyDirectory
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import java.io.File
import java.util.UUID
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * SandFly items in the SandFly directory: macros, gesture profiles, keymaps, and the gestures and
 * keyboard shortcuts of an app, each uploaded as an items file of [ItemFiles] with the macros it
 * runs. The directory keys an upload by its uploader and its name, or its package for an app, so
 * uploading the same name again is a new version of it, numbered by the directory.
 *
 * Items installed from the directory, and those uploaded from this phone, are remembered by their
 * kind and name with the directory item and version, to show newer versions.
 */
object ItemDirectory {
  /** The directory items installed or uploaded on this phone. */
  @VisibleForTesting const val KEY = "pref_directory_items"

  private const val MAX_DESCRIPTION = 2000

  /** The most items remembered; the oldest are forgotten. */
  private const val MAX_ORIGINS = 1000

  /** The item of [kind] named [name], or the app [name], from the directory item [id] at [version]. */
  data class Origin(
    val kind: DirectoryKind,
    val name: String,
    val id: String,
    val version: String,
    val description: String?,
  )

  /** The list of an items file that holds items of [kind]. */
  private fun listKind(kind: DirectoryKind): ItemFiles.Kind? =
    when (kind) {
      DirectoryKind.MACRO -> ItemFiles.Kind.MACROS
      DirectoryKind.GESTURE_PROFILE -> ItemFiles.Kind.GESTURE_PROFILES
      DirectoryKind.KEYMAP -> ItemFiles.Kind.KEYMAPS
      DirectoryKind.APP -> ItemFiles.Kind.APPS
      else -> null
    }

  private fun prefs(context: Context): SharedPreferences = SharedPreferencesUtils.getSharedPreferences(context)

  fun origins(prefs: SharedPreferences): List<Origin> {
    val array =
      try {
        JSONArray(prefs.getString(KEY, null) ?: return emptyList())
      } catch (e: JSONException) {
        return emptyList()
      }
    return (0 until array.length()).mapNotNull { index ->
      val o = array.optJSONObject(index) ?: return@mapNotNull null
      val kind = DirectoryKind.entries.firstOrNull { it.api == o.optString("kind") } ?: return@mapNotNull null
      Origin(
        kind,
        o.optString("name").ifEmpty { return@mapNotNull null },
        o.optString("id").ifEmpty { return@mapNotNull null },
        o.optString("version"),
        o.optString("description").ifEmpty { null },
      )
    }
  }

  /** Remembers [origin], in place of any other of its item or of the directory item. */
  @VisibleForTesting
  fun remember(prefs: SharedPreferences, origin: Origin) {
    val kept =
      origins(prefs)
        .filterNot { it.id == origin.id || (it.kind == origin.kind && same(it.name, origin.name)) }
        .takeLast(MAX_ORIGINS - 1)
    val array = JSONArray()
    for (o in kept + origin) {
      val json = JSONObject().put("kind", o.kind.api).put("name", o.name).put("id", o.id).put("version", o.version)
      o.description?.let { json.put("description", it) }
      array.put(json)
    }
    prefs.edit().putString(KEY, array.toString()).apply()
  }

  private fun same(a: String, b: String) = a.equals(b, ignoreCase = true)

  /** Where the item of [kind] named [name] came from or went to, or null. */
  fun originOf(prefs: SharedPreferences, kind: DirectoryKind, name: String): Origin? =
    origins(prefs).firstOrNull { it.kind == kind && same(it.name, name) }

  /** The version of the directory item [id] on this phone, or null when it isn't. */
  fun installedVersion(prefs: SharedPreferences, id: String): String? = origins(prefs).firstOrNull { it.id == id }?.version

  /**
   * The name of the item of [kind] in the items file [text], as [ItemFiles] imports it: the first
   * macro, the one gesture profile or keymap, or the app's package.
   */
  @VisibleForTesting
  fun mainName(text: String, kind: DirectoryKind): String? {
    val list = listKind(kind) ?: return null
    return try {
      val item = JSONObject(text).optJSONArray(list.key)?.optJSONObject(0) ?: return null
      item.optString(if (kind == DirectoryKind.APP) "package" else "name").trim().ifEmpty { null }
    } catch (e: JSONException) {
      null
    }
  }

  /**
   * The items file [text] as uploaded: with [description], without the folders of the macros, which
   * only list them on this phone, and for a macro, the macro [macroId] first, before the macros it
   * runs.
   */
  @VisibleForTesting
  fun uploadText(text: String, description: String, macroId: String?): String {
    val root = JSONObject(text)
    if (description.isNotBlank()) root.put("description", description.trim().take(MAX_DESCRIPTION))
    val macros = root.optJSONArray(ItemFiles.Kind.MACROS.key)
    if (macros != null) for (i in 0 until macros.length()) macros.optJSONObject(i)?.remove("folder")
    if (macroId != null && macros != null) {
      val sorted = (0 until macros.length()).mapNotNull { macros.optJSONObject(it) }.sortedBy { if (it.optString("id") == macroId) 0 else 1 }
      root.put(ItemFiles.Kind.MACROS.key, JSONArray(sorted))
    }
    return root.toString(2)
  }

  /**
   * Uploads the item of [kind] named [name], or the app with package [name], whose items file
   * [build] makes off the main thread. Asks for a description first, starting from the last one
   * uploaded, signs in if needed, and asks for the agreement of [DirectoryRights]. For a macro, [macroId] is its ID.
   */
  @JvmStatic
  fun upload(fragment: Fragment, kind: DirectoryKind, name: String, title: String, macroId: String?, build: (Context) -> String) {
    val context = fragment.requireContext()
    val previous = originOf(prefs(context), kind, name)?.description.orEmpty()
    AccountDialogs.askText(
      fragment,
      context.getString(R.string.directory_upload_title, title),
      null,
      context.getString(R.string.directory_description),
      InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES,
      previous,
      MAX_DESCRIPTION,
      multiLine = true,
    ) { description ->
      AccountDialogs.withAccount(fragment) {
        DirectoryRights.confirm(fragment) { send(fragment, kind, name, description, macroId, build) }
      }
    }
  }

  private fun send(
    fragment: Fragment,
    kind: DirectoryKind,
    name: String,
    description: String,
    macroId: String?,
    build: (Context) -> String,
  ) {
    val context = fragment.requireContext().applicationContext
    Toast.makeText(context, R.string.directory_uploading, Toast.LENGTH_SHORT).show()
    AccountDialogs.background(fragment, {
      val file = File(context.cacheDir, "directory_upload_${UUID.randomUUID()}.json")
      try {
        file.writeText(uploadText(build(context), description, macroId))
        SandflyDirectory.upload(context, kind, file)
      } finally {
        file.delete()
      }
    }) { result ->
      result.fold(
        { item ->
          remember(prefs(context), Origin(kind, name, item.id, item.version, description.ifBlank { null }))
          DirectoryBrowse.uploaded(fragment, item, context.getString(R.string.directory_uploaded_item, item.name, item.version))
        },
        { error ->
          if (error is AccountException && error.code == "token") {
            AccountDialogs.signIn(fragment) { send(fragment, kind, name, description, macroId, build) }
          } else {
            AccountDialogs.show(fragment, SandflyDirectory.messageOf(context, error))
          }
        },
      )
    }
  }

  /**
   * Downloads and imports [item], asking first when it replaces items on this phone that didn't
   * come from it, then calls [done].
   */
  fun install(fragment: Fragment, item: DirectoryItem, done: () -> Unit) {
    val context = fragment.requireContext().applicationContext
    Toast.makeText(context, context.getString(R.string.script_source_downloading, item.name), Toast.LENGTH_SHORT).show()
    AccountDialogs.background(fragment, {
      val text = SandflyDirectory.download(item.id, ItemFiles.MAX_BYTES, count = true).decodeToString()
      val name = mainName(text, item.kind)
      // An update of what was installed from this item replaces it, as asked.
      val updating = name != null && originOf(prefs(context), item.kind, name)?.id == item.id
      Triple(text, name, if (updating) emptyList() else ItemFiles.replaced(context, text))
    }) { result ->
      result.fold(
        { (text, name, replaced) ->
          if (replaced.isEmpty()) {
            importText(fragment, item, text, name, done)
          } else {
            AlertDialog.Builder(fragment.requireContext())
              .setTitle(item.name)
              .setMessage(context.getString(R.string.directory_replaces, replaced.joinToString(", ")))
              .setPositiveButton(R.string.directory_replace) { _, _ -> importText(fragment, item, text, name, done) }
              .setNegativeButton(android.R.string.cancel, null)
              .show()
          }
        },
        { AccountDialogs.show(fragment, SandflyDirectory.messageOf(context, it)) },
      )
    }
  }

  private fun importText(fragment: Fragment, item: DirectoryItem, text: String, name: String?, done: () -> Unit) {
    val context = fragment.requireContext().applicationContext
    AccountDialogs.background(fragment, { ItemFiles.import(context, text) }) { result ->
      val imported = result.getOrNull()
      if (imported is ItemFiles.Result.Imported) {
        if (imported.keyboardChanged) SandFlyService.getInstance()?.keyComboManager?.refreshKeyComboModel()
        if (name != null) remember(prefs(context), Origin(item.kind, name, item.id, item.version, item.description))
      }
      val message =
        result.fold({ ItemFiles.describe(context, it) }, { SandflyDirectory.messageOf(context, it) })
      if (imported is ItemFiles.Result.Imported && imported.problems.isEmpty()) {
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
      } else {
        AccountDialogs.show(fragment, message)
      }
      done()
    }
  }
}
