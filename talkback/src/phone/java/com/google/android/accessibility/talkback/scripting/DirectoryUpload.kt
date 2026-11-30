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

import android.content.Context
import android.text.InputType
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.talkback.account.AccountDialogs
import com.google.android.accessibility.talkback.account.AccountException
import com.google.android.accessibility.talkback.soundthemes.SoundThemeManifest
import com.google.android.accessibility.talkback.soundthemes.SoundThemes
import com.google.android.accessibility.utils.SharedPreferencesUtils
import java.io.File
import java.io.IOException
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** Uploading scripts and sound themes to the SandFly directory, signed in to a SandFly account. */
object DirectoryUpload {
  /** Uploads the installed script [scriptId], signing in first if needed. */
  fun uploadScript(fragment: Fragment, scriptId: String) =
    AccountDialogs.withAccount(fragment) {
      val context = fragment.requireContext().applicationContext
      upload(fragment, DirectoryKind.SCRIPT) { file ->
        val files = ScriptStore.get(context).codeFilesOf(scriptId)
        val main = files[ScriptPackage.MAIN] ?: throw IOException("The script has no main.lua")
        if (files.size == 1) {
          file.writeBytes(main)
        } else {
          ZipOutputStream(file.outputStream()).use { zip ->
            for ((name, content) in files.toSortedMap()) {
              zip.putNextEntry(ZipEntry(name))
              zip.write(content)
              zip.closeEntry()
            }
          }
        }
      }
    }

  /**
   * Uploads the installed sound theme [themeId], asking for a version first if its theme.json has
   * none, and signing in if needed.
   */
  fun uploadTheme(fragment: Fragment, themeId: String) {
    val context = fragment.requireContext()
    val theme = SoundThemes.theme(context, themeId) ?: return
    if (theme.manifest.version.isNullOrBlank()) {
      AccountDialogs.askText(
        fragment,
        context.getString(R.string.sound_theme_set_version),
        context.getString(R.string.directory_theme_needs_version),
        context.getString(R.string.sound_theme_version),
        InputType.TYPE_CLASS_TEXT,
        "1.0",
        SoundThemeManifest.MAX_VERSION_LENGTH,
      ) { version ->
        if (version.isBlank()) return@askText
        try {
          SoundThemes.setVersion(context, themeId, version)
        } catch (e: IOException) {
          AccountDialogs.show(fragment, messageOf(context, e))
          return@askText
        }
        uploadTheme(fragment, themeId)
      }
      return
    }
    AccountDialogs.withAccount(fragment) {
      val app = context.applicationContext
      upload(fragment, DirectoryKind.THEME) { file ->
        file.outputStream().use {
          SoundThemes.export(app, SharedPreferencesUtils.getSharedPreferences(app), themeId, it)
        }
      }
    }
  }

  private fun upload(fragment: Fragment, kind: DirectoryKind, write: (File) -> Unit) {
    val context = fragment.requireContext().applicationContext
    Toast.makeText(context, R.string.directory_uploading, Toast.LENGTH_SHORT).show()
    AccountDialogs.background(fragment, {
      val file = File(context.cacheDir, "directory_upload_${UUID.randomUUID()}")
      try {
        write(file)
        SandflyDirectory.upload(context, kind, file)
      } finally {
        file.delete()
      }
    }) { result ->
      result.fold(
        { item ->
          val done = context.getString(R.string.directory_uploaded, item.name, item.version)
          AccountDialogs.show(
            fragment,
            if (kind == DirectoryKind.SCRIPT) done + "\n\n" + context.getString(R.string.directory_uploaded_script) else done,
          )
        },
        { error ->
          if (error is AccountException && error.code == "token") {
            AccountDialogs.signIn(fragment) { upload(fragment, kind, write) }
          } else {
            AccountDialogs.show(fragment, messageOf(context, error))
          }
        },
      )
    }
  }

  /** What a failed directory request means, for the person. */
  fun messageOf(context: Context, error: Throwable): String {
    if (error !is AccountException) return AccountDialogs.messageOf(context, error)
    val details = error.details
    return when (error.code) {
      "banned" -> context.getString(R.string.directory_error_banned)
      "taken" -> context.getString(R.string.directory_error_taken)
      "removed" -> context.getString(R.string.directory_error_removed)
      "version" -> context.getString(R.string.directory_error_version, details.optString("current"))
      "duplicate" -> context.getString(R.string.directory_error_duplicate, details.optString("of"))
      "large" -> context.getString(R.string.directory_error_large)
      "invalid" -> context.getString(R.string.directory_error_invalid, details.optString("message"))
      else -> AccountDialogs.messageOf(context, error)
    }
  }
}
