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
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.view.WindowManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.talkback.soundthemes.SoundThemeManifest
import com.google.android.accessibility.talkback.soundthemes.SoundThemes
import com.google.android.accessibility.utils.SharedPreferencesUtils
import com.google.android.accessibility.utils.widget.KeyboardSafeEditText
import java.io.File
import java.io.IOException
import java.util.UUID
import java.util.concurrent.Executors
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** Signing in to the SandFly directory and uploading scripts and sound themes to it. */
object DirectoryUpload {
  private val executor = Executors.newSingleThreadExecutor()
  private val main by lazy { Handler(Looper.getMainLooper()) }

  /** Uploads the installed script [scriptId], signing in first if needed. */
  fun uploadScript(fragment: Fragment, scriptId: String) =
    withAccount(fragment) {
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
      askText(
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
          show(fragment, messageOf(context, e))
          return@askText
        }
        uploadTheme(fragment, themeId)
      }
      return
    }
    withAccount(fragment) {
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
    background(fragment, {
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
          show(fragment, if (kind == DirectoryKind.SCRIPT) done + "\n\n" + context.getString(R.string.directory_uploaded_script) else done)
        },
        { error ->
          if (error is DirectoryException && error.code == "token") {
            signIn(fragment) { upload(fragment, kind, write) }
          } else {
            show(fragment, messageOf(context, error))
          }
        },
      )
    }
  }

  /** Runs [then] once signed in to the directory. */
  fun withAccount(fragment: Fragment, then: () -> Unit) {
    if (SandflyDirectory.account(fragment.requireContext()) != null) then() else signIn(fragment, then)
  }

  /** Asks for an email address, sends it a code, and signs in with the code. */
  fun signIn(fragment: Fragment, then: () -> Unit) {
    val context = fragment.requireContext()
    askText(
      fragment,
      context.getString(R.string.directory_sign_in),
      context.getString(R.string.directory_sign_in_message),
      context.getString(R.string.directory_email),
      InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
      "",
      254,
    ) { email ->
      if (email.isBlank()) return@askText
      background(fragment, { SandflyDirectory.startSignIn(email) }) { result ->
        result.fold({ askCode(fragment, email, then) }, { show(fragment, messageOf(context, it)) })
      }
    }
  }

  private fun askCode(fragment: Fragment, email: String, then: () -> Unit) {
    val context = fragment.requireContext()
    askText(
      fragment,
      context.getString(R.string.directory_sign_in),
      context.getString(R.string.directory_code_message, email),
      context.getString(R.string.directory_code),
      InputType.TYPE_CLASS_NUMBER,
      "",
      6,
    ) { code ->
      if (code.isBlank()) return@askText
      verify(fragment, email, code, null, then)
    }
  }

  private fun verify(fragment: Fragment, email: String, code: String, name: String?, then: () -> Unit) {
    val context = fragment.requireContext().applicationContext
    background(fragment, { SandflyDirectory.signIn(context, email, code, name) }) { result ->
      result.fold(
        { then() },
        { error ->
          // A new account: the name to show on its uploads.
          if (error is DirectoryException && error.code == "name") {
            askName(fragment, null) { verify(fragment, email, code, it, then) }
          } else {
            show(fragment, messageOf(context, error))
          }
        },
      )
    }
  }

  /** Asks for the name shown on uploads. */
  fun askName(fragment: Fragment, current: String?, onName: (String) -> Unit) {
    val context = fragment.requireContext()
    askText(
      fragment,
      context.getString(R.string.directory_name),
      context.getString(R.string.directory_name_message),
      context.getString(R.string.directory_name),
      InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS,
      current.orEmpty(),
      40,
    ) { name ->
      if (name.isNotBlank()) onName(name)
    }
  }

  /** What a failed directory request means, for the person. */
  fun messageOf(context: Context, error: Throwable): String {
    if (error !is DirectoryException) {
      return context.getString(R.string.directory_failed, error.message ?: error.javaClass.simpleName)
    }
    val details = error.details
    return when (error.code) {
      "banned" -> context.getString(R.string.directory_error_banned)
      "rate" -> context.getString(R.string.directory_error_rate)
      "email" -> context.getString(R.string.directory_error_email)
      "code" -> context.getString(R.string.directory_error_code)
      "name" -> context.getString(R.string.directory_error_name)
      "unavailable" -> context.getString(R.string.directory_error_unavailable)
      "token" -> context.getString(R.string.directory_error_token)
      "taken" -> context.getString(R.string.directory_error_taken)
      "removed" -> context.getString(R.string.directory_error_removed)
      "version" -> context.getString(R.string.directory_error_version, details.optString("current"))
      "duplicate" -> context.getString(R.string.directory_error_duplicate, details.optString("of"))
      "large" -> context.getString(R.string.directory_error_large)
      "invalid" -> context.getString(R.string.directory_error_invalid, details.optString("message"))
      else -> context.getString(R.string.directory_failed, "HTTP ${error.status} ${error.code}")
    }
  }

  /** Runs [work] off the main thread, then [done] on it while [fragment] is shown. */
  fun <T> background(fragment: Fragment, work: () -> T, done: (Result<T>) -> Unit) {
    executor.execute {
      val result = runCatching(work)
      main.post { if (fragment.isAdded) done(result) }
    }
  }

  fun show(fragment: Fragment, message: CharSequence) {
    if (!fragment.isAdded) return
    AlertDialog.Builder(fragment.requireContext())
      .setMessage(message)
      .setPositiveButton(android.R.string.ok, null)
      .show()
  }

  /** A dialog with one text field, labelled [label], below [message]. */
  fun askText(
    fragment: Fragment,
    title: CharSequence,
    message: CharSequence?,
    label: CharSequence,
    inputType: Int,
    initial: String,
    maxLength: Int,
    multiLine: Boolean = false,
    onOk: (String) -> Unit,
  ) {
    if (!fragment.isAdded) return
    val context = fragment.requireContext()
    val padding = (24 * context.resources.displayMetrics.density).toInt()
    val field: EditText =
      KeyboardSafeEditText(context).apply {
        id = android.view.View.generateViewId()
        this.inputType = inputType or if (multiLine) InputType.TYPE_TEXT_FLAG_MULTI_LINE else 0
        isSingleLine = !multiLine
        filters = arrayOf(android.text.InputFilter.LengthFilter(maxLength))
        setText(initial)
      }
    val layout =
      LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(padding, 0, padding, 0)
        addView(TextView(context).apply { text = label; labelFor = field.id })
        addView(field)
      }
    val dialog =
      AlertDialog.Builder(context)
        .setTitle(title)
        .apply { message?.let { setMessage(it) } }
        .setView(layout)
        .setPositiveButton(android.R.string.ok) { _, _ -> onOk(field.text.toString().trim()) }
        .setNegativeButton(android.R.string.cancel, null)
        .show()
    dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE)
    field.requestFocus()
  }
}
