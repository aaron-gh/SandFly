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

package io.github.aaron_gh.sandfly.screenreader.braille

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.OpenableColumns
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.preference.PreferenceGroup
import io.github.aaron_gh.sandfly.braille.common.BrailleUserPreferences
import io.github.aaron_gh.sandfly.braille.common.R as BrailleR
import io.github.aaron_gh.sandfly.braille.common.translate.BrailleLanguages
import io.github.aaron_gh.sandfly.braille.interfaces.CustomBrailleCharacters
import io.github.aaron_gh.sandfly.braille.translate.liblouis.ImportedTableFiles
import io.github.aaron_gh.sandfly.braille.translate.liblouis.ImportedTables
import io.github.aaron_gh.sandfly.braille.translate.liblouis.ImportedTables.Result
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.backup.ItemFileLauncher
import io.github.aaron_gh.sandfly.screenreader.notifications.NotificationCodeFragment
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit

/**
 * Braille keyboard > Languages > Imported tables: liblouis tables and the files they include,
 * imported from files. Each table is a braille language of the braille keyboard and braille
 * displays; see [ImportedTables].
 */
class ImportedBrailleTablesFragment : NotificationCodeFragment(R.string.braille_imported_tables_title) {

  private val open =
    registerForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
      if (uris.isNotEmpty()) importFiles(requireContext().applicationContext, uris)
    }

  override fun build(screen: PreferenceGroup) {
    val context = requireContext()
    if (ItemFileLauncher.isAvailable) {
      // liblouis files have no MIME type of their own.
      screen.action(getString(R.string.item_file_import)) { open.launch(arrayOf("*/*")) }
    }
    for (table in ImportedTables.tables(context)) {
      screen.action(table.title, table.name.takeIf { it != table.title }) { askDelete(table.title, table.file) }
    }
    for (file in ImportedTables.otherFiles(context)) {
      screen.action(file) { askDelete(file, file) }
    }
  }

  private fun askDelete(title: String, file: String) {
    choose(title, listOf(getString(R.string.confirm_delete))) {
      val app = requireContext().applicationContext
      executor.execute {
        val deleted =
          try {
            ImportedTables.delete(app, file)
          } catch (e: Throwable) {
            Log.w(TAG, "Not deleted: $file", e)
            null
          }
        mainHandler.post {
          if (deleted != null) forget(app, deleted)
          if (isAdded) rebuild()
        }
      }
    }
  }

  private fun importFiles(app: Context, uris: List<Uri>) {
    Toast.makeText(app, R.string.braille_tables_compiling, Toast.LENGTH_SHORT).show()
    executor.execute {
      val result =
        try {
          ImportedTables.importFiles(app, uris.map { source(app, it) })
        } catch (e: Throwable) {
          Log.w(TAG, "Import failed", e)
          Result.NotRead(uris.firstOrNull()?.lastPathSegment.orEmpty())
        }
      val text = describe(app, result)
      mainHandler.post {
        if (result is Result.Imported) addToLanguages(app, result.added)
        Toast.makeText(app, text, Toast.LENGTH_LONG).show()
        if (isAdded) rebuild()
      }
    }
  }

  private companion object {
    const val TAG = "ImportedBrailleTables"

    val mainHandler by lazy { Handler(Looper.getMainLooper()) }

    /** Files can be on a cloud provider, which downloads before the stream returns. */
    val executor = ThreadPoolExecutor(0, 1, 30, TimeUnit.SECONDS, LinkedBlockingQueue<Runnable>())

    /** The file at [uri], with the name and size that its provider gives. */
    fun source(context: Context, uri: Uri): ImportedTables.Source {
      var name: String? = null
      var size = -1L
      try {
        context.contentResolver
          .query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)
          ?.use {
            if (it.moveToFirst()) {
              name = it.getString(0)
              if (!it.isNull(1)) size = it.getLong(1)
            }
          }
      } catch (e: RuntimeException) {
        // Read from the stream instead.
      }
      return ImportedTables.Source(name ?: uri.lastPathSegment, size) {
        context.contentResolver.openInputStream(uri)
      }
    }

    fun describe(context: Context, result: Result): String =
      when (result) {
        is Result.Imported -> context.getString(R.string.braille_table_imported, result.files.joinToString(", "))
        is Result.NotTable -> context.getString(R.string.braille_table_not_table, result.name)
        is Result.TooLarge ->
          context.getString(R.string.braille_table_too_large, ImportedTableFiles.MAX_FILE_MEGABYTES, result.name)
        is Result.TooMany ->
          context.getString(
            R.string.braille_table_too_many,
            ImportedTableFiles.MAX_TABLES,
            ImportedTableFiles.MAX_FILES,
            ImportedTableFiles.MAX_TOTAL_MEGABYTES,
          )
        is Result.NotRead -> context.getString(R.string.braille_table_not_read, result.name)
        is Result.MissingInclude -> context.getString(R.string.braille_table_missing_include, result.table, result.include)
        is Result.Invalid -> context.getString(R.string.braille_table_invalid, result.table)
        is Result.TooSlow ->
          context.getString(R.string.braille_table_too_slow, ImportedTableFiles.TABLE_TIMEOUT_SECONDS, result.table)
      }

    /** Adds the tables just imported to the braille languages. */
    fun addToLanguages(context: Context, tables: List<ImportedTables.Table>) {
      if (tables.isEmpty()) return
      val codes = BrailleUserPreferences.readAvailablePreferredCodes(context).toMutableList()
      for (table in tables) {
        val code = BrailleLanguages.Code.valueOf(table.code)
        if (code !in codes) codes += code
      }
      BrailleUserPreferences.writePreferredCodes(context, codes)
    }

    /**
     * Removes the deleted table from the braille languages, as the secondary table of braille
     * displays, and its custom braille characters, so that a table imported later with the same code
     * doesn't get them.
     */
    fun forget(context: Context, table: ImportedTables.Table) {
      val code = BrailleLanguages.Code.valueOf(table.code)
      BrailleUserPreferences.removePreferredCode(context, code)
      val braille =
        BrailleUserPreferences.getSharedPreferences(context, BrailleUserPreferences.BRAILLE_SHARED_PREFS_FILENAME)
      if (braille.getString(context.getString(BrailleR.string.pref_bd_secondary_output_code), "") == table.code) {
        BrailleUserPreferences.writeSecondaryOutputCode(context, null)
      }
      val prefs = CustomBrailleCharacters.prefs(context)
      val entries = CustomBrailleCharacters.read(prefs)
      val kept = entries.filter { it.table != table.code }
      if (kept.size != entries.size) CustomBrailleCharacters.write(prefs, kept)
    }
  }
}
