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
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.DocumentsContract
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import java.io.IOException
import java.nio.charset.CharacterCodingException
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit

/**
 * Export to file and Import from file on a screen of items: writes a file that [ItemFiles] made,
 * and imports one, then calls [onImported] on the main thread. With [intoGestureLayout], a file's
 * gesture profile goes to the Gestures screen, as [ItemFiles.import] says. Make it while [fragment]
 * is created, as its file pickers are registered then.
 */
class ItemFileLauncher
@JvmOverloads
constructor(
  private val fragment: Fragment,
  private val intoGestureLayout: Boolean = false,
  private val onImported: () -> Unit,
) {

  private val create =
    fragment.registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
      val build = pending
      pending = null
      if (uri == null) return@registerForActivityResult
      if (build != null) {
        exportText(fragment.requireContext(), uri, build)
      } else {
        discard(fragment.requireContext(), uri)
      }
    }

  private val open =
    fragment.registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      uri?.let { read(fragment.requireContext().applicationContext, it) }
    }

  /** Asks where to save a file named [name] and writes it with [build], off the main thread. */
  fun export(name: String, build: (Context) -> String) {
    pending = build
    create.launch(fileName(name))
  }

  /** Asks for a file and imports its items. */
  fun importFile() {
    open.launch(MIME_TYPES)
  }

  /**
   * Reads the file at [uri] and imports it. When dictionary entries of the file would replace
   * entries with other replacements, asks first whether they replace them or are left out.
   */
  private fun read(context: Context, uri: Uri) {
    executor.execute {
      val text =
        try {
          readText(context, uri, ItemFiles.MAX_BYTES)
        } catch (e: CharacterCodingException) {
          return@execute show(context, ItemFiles.Result.NotUtf8)
        } catch (e: RuntimeException) {
          // Such as a provider that doesn't know the URI.
          null
        } ?: return@execute show(context, ItemFiles.Result.NotRead)
      val conflicts =
        try {
          ItemFiles.dictionaryConflicts(context, text)
        } catch (e: RuntimeException) {
          0
        }
      if (conflicts == 0) {
        importText(context, text, keepDictionaryEntries = false)
      } else {
        mainHandler.post { askAboutConflicts(context, text, conflicts) }
      }
    }
  }

  /** Asks whether the [conflicts] dictionary entries of the file in [text] replace those on the phone. */
  private fun askAboutConflicts(context: Context, text: String, conflicts: Int) {
    val activity = fragment.activity
    if (!fragment.isAdded || activity == null) {
      executor.execute { importText(context, text, keepDictionaryEntries = false) }
      return
    }
    AlertDialog.Builder(activity)
      .setTitle(R.string.item_file_import)
      .setMessage(context.resources.getQuantityString(R.plurals.item_file_dictionary_conflicts, conflicts, conflicts))
      .setPositiveButton(R.string.item_file_replace_entries) { _, _ ->
        executor.execute { importText(context, text, keepDictionaryEntries = false) }
      }
      .setNegativeButton(R.string.item_file_keep_entries) { _, _ ->
        executor.execute { importText(context, text, keepDictionaryEntries = true) }
      }
      .setNeutralButton(android.R.string.cancel, null)
      .show()
  }

  /** Off the main thread: imports the items file in [text] and says what was imported. */
  private fun importText(context: Context, text: String, keepDictionaryEntries: Boolean) {
    val result =
      try {
        ItemFiles.import(context, text, intoGestureLayout, keepDictionaryEntries)
      } catch (e: Throwable) {
        ItemFiles.Result.NotRead
      }
    show(context, result)
  }

  /**
   * Says what [result] imported: in a dialog when something was left out or nothing was read,
   * otherwise in a toast.
   */
  private fun show(context: Context, result: ItemFiles.Result) {
    val text = ItemFiles.describe(context, result)
    mainHandler.post {
      if (result is ItemFiles.Result.Imported && result.keyboardChanged) {
        // The keyboard shortcuts are read once, when the key combo model is built.
        SandFlyService.getInstance()?.keyComboManager?.refreshKeyComboModel()
      }
      val activity = fragment.activity
      val failed = result !is ItemFiles.Result.Imported || result.problems.isNotEmpty()
      if (failed && fragment.isAdded && activity != null) {
        AlertDialog.Builder(activity)
          .setTitle(R.string.item_file_import)
          .setMessage(text)
          .setPositiveButton(android.R.string.ok, null)
          .show()
      } else {
        Toast.makeText(context, text, Toast.LENGTH_LONG).show()
      }
      if (fragment.isAdded) onImported()
    }
  }

  companion object {
    /**
     * What the file being created is written with, from the last export. Kept here rather than on
     * the screen, which is made again while the file picker is open when the device is rotated or
     * folded; only one file picker is open at a time. Gone if SandFly's process was stopped.
     */
    @Volatile private var pending: ((Context) -> String)? = null

    /** Watches have no file picker. */
    @JvmStatic
    val isAvailable: Boolean
      get() = !FormFactorUtils.isAndroidWear()

    internal val MIME_TYPES = arrayOf("application/json", "text/*", "application/octet-stream")

    internal val mainHandler by lazy { Handler(Looper.getMainLooper()) }

    /** Files can be on a cloud provider, which downloads or uploads before the stream returns. */
    internal val executor = ThreadPoolExecutor(0, 1, 30, TimeUnit.SECONDS, LinkedBlockingQueue<Runnable>())

    /** [name] as a file name, without characters that file systems refuse. */
    internal fun fileName(name: String): String {
      val safe = name.replace(Regex("[\\\\/:*?\"<>|\\p{Cntrl}]"), " ").trim().take(80).ifEmpty { "SandFly" }
      return "$safe.json"
    }

    /**
     * Reads the text of [uri], or null when it is larger than [max] bytes or can't be opened.
     * Throws [CharacterCodingException] when it isn't UTF-8.
     */
    internal fun readText(context: Context, uri: Uri, max: Int): String? =
      try {
        context.contentResolver.openInputStream(uri)?.use { input ->
          val buffer = ByteArray(max + 1)
          var length = 0
          while (length < buffer.size) {
            val count = input.read(buffer, length, buffer.size - length)
            if (count < 0) break
            length += count
          }
          // Strictly UTF-8: text in another encoding would be imported with its letters changed.
          if (length > max) null else buffer.decodeToString(0, length, throwOnInvalidSequence = true)
        }
      } catch (e: CharacterCodingException) {
        throw e
      } catch (e: IOException) {
        null
      } catch (e: SecurityException) {
        null
      }

    /** Writes [text] to [uri] off the main thread, and says whether it was written. */
    @JvmStatic
    fun exportText(context: Context, uri: Uri, build: (Context) -> String) {
      val app = context.applicationContext
      executor.execute {
        val written =
          try {
            val text = build(app)
            app.contentResolver.openOutputStream(uri, "wt")?.use { it.write(text.toByteArray(Charsets.UTF_8)) } != null
          } catch (e: IOException) {
            false
          } catch (e: SecurityException) {
            // Access to the file was taken back.
            false
          } catch (e: IllegalArgumentException) {
            // A file provider that doesn't know the URI.
            false
          } catch (e: IllegalStateException) {
            false
          }
        toast(app, app.getString(if (written) R.string.item_file_exported else R.string.item_file_export_failed))
      }
    }

    /**
     * Deletes the empty file created for an export whose contents were lost, and says that the
     * export failed.
     */
    internal fun discard(context: Context, uri: Uri) {
      val app = context.applicationContext
      executor.execute {
        try {
          DocumentsContract.deleteDocument(app.contentResolver, uri)
        } catch (e: Exception) {
          // Some providers can't delete; the file stays empty.
        }
        toast(app, app.getString(R.string.item_file_export_failed))
      }
    }

    internal fun toast(context: Context, text: String) {
      mainHandler.post { Toast.makeText(context, text, Toast.LENGTH_LONG).show() }
    }
  }
}
