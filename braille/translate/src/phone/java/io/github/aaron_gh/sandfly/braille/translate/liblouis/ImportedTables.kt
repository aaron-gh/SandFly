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

package io.github.aaron_gh.sandfly.braille.translate.liblouis

import android.content.Context
import android.util.AtomicFile
import android.util.Log
import androidx.core.content.ContextCompat
import io.github.aaron_gh.sandfly.braille.translate.liblouis.ImportedTableFiles.MAX_FILES
import io.github.aaron_gh.sandfly.braille.translate.liblouis.ImportedTableFiles.MAX_FILE_BYTES
import io.github.aaron_gh.sandfly.braille.translate.liblouis.ImportedTableFiles.MAX_TABLES
import io.github.aaron_gh.sandfly.braille.translate.liblouis.ImportedTableFiles.MAX_TOTAL_BYTES
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.util.Locale
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * liblouis tables that the user imported, each a braille language with the code IMPORTED_1 to
 * IMPORTED_30, and the files they include. The files are kept in device storage, in one directory,
 * so that liblouis finds the includes of a table next to it first, then among the bundled tables.
 *
 * A set of files is imported only when every imported table compiles with it, in [TableCheck]'s
 * own process, so that liblouis compiles no imported file in SandFly's process before then.
 */
object ImportedTables {
  const val CODE_PREFIX = "IMPORTED_"

  private const val TAG = "ImportedTables"
  private const val DIR = "braille_tables"
  private const val FILES = "files"
  private const val STAGING = "staging"
  private const val INDEX = "index.json"
  private const val EXTRACT_TIMEOUT_MS = 20_000L

  /**
   * An imported table: the braille language [slot], its file, the name of the file it was imported
   * from without the extension ([sourceName]), and what its metadata says.
   */
  class Table(
    @JvmField val slot: Int,
    @JvmField val file: String,
    @JvmField val sourceName: String?,
    @JvmField val displayName: String?,
    language: String?,
    @JvmField val eightDot: Boolean,
    @JvmField val contracted: Boolean,
  ) {
    /** The language of the table, or null if its metadata names none. */
    @JvmField val locale: Locale? = language?.let { Locale.forLanguageTag(it) }?.takeIf { it.language.isNotEmpty() }

    /** The name of the file it was imported from, without the extension. */
    val name: String
      get() = sourceName ?: file.substringBeforeLast('.')

    /** The name to show: the display name from its metadata, or [name]. */
    val title: String
      get() = displayName ?: name

    val code: String
      get() = CODE_PREFIX + slot

    internal fun toJson(): JSONObject =
      JSONObject()
        .put("slot", slot)
        .put("file", file)
        .putOpt("source", sourceName)
        .putOpt("name", displayName)
        .putOpt("language", locale?.toLanguageTag())
        .put("eightDot", eightDot)
        .put("contracted", contracted)
  }

  /** A file to import: its name as the file picker gives it, and its content. */
  class Source(val name: String?, val size: Long, val open: () -> InputStream?)

  sealed class Result {
    /**
     * [files] were imported, by the names the file picker gave; [added] are the tables that weren't
     * imported before.
     */
    class Imported(val files: List<String>, val added: List<Table>) : Result()

    /** [name] isn't a table or include file. */
    class NotTable(val name: String) : Result()

    class TooLarge(val name: String) : Result()

    /** More than [MAX_TABLES] tables, [MAX_FILES] files or [MAX_TOTAL_BYTES] in all. */
    object TooMany : Result()

    class NotRead(val name: String) : Result()

    /** [table] includes [include], which isn't imported or bundled. */
    class MissingInclude(val table: String, val include: String) : Result()

    /** liblouis can't compile [table], or its includes go in a loop. */
    class Invalid(val table: String) : Result()

    /** liblouis took longer than [ImportedTableFiles.TABLE_TIMEOUT_SECONDS] to compile [table]. */
    class TooSlow(val table: String) : Result()
  }

  private val lock = Any()

  /** The imported tables, by slot, once read. */
  @Volatile private var tables: Map<Int, Table>? = null

  /** The imported table [slot], or null if there is none or the tables aren't read yet. */
  @JvmStatic fun table(slot: Int): Table? = tables?.get(slot)

  /** The imported table [slot], or null if there is none. */
  @JvmStatic fun table(context: Context, slot: Int): Table? = load(context)[slot]

  /** The slot of the braille language [code], such as 3 for IMPORTED_3, or 0 if it isn't one. */
  @JvmStatic
  fun slotOf(code: String?): Int {
    if (code == null || !code.startsWith(CODE_PREFIX)) return 0
    val slot = code.substring(CODE_PREFIX.length).toIntOrNull() ?: return 0
    return if (slot in 1..MAX_TABLES) slot else 0
  }

  /** The imported tables, in the order of their slots. */
  @JvmStatic fun tables(context: Context): List<Table> = load(context).values.sortedBy { it.slot }

  /**
   * The imported files other than the tables: those that tables include, and any table file that
   * has no braille language, such as after the list of tables couldn't be written.
   */
  @JvmStatic
  fun otherFiles(context: Context): List<String> {
    val tableFiles = load(context).values.map { it.file }.toSet()
    return filesDir(context).list().orEmpty().filter { it !in tableFiles }.sorted()
  }

  /** The path of the file of the imported table [slot], or null if there is none. */
  @JvmStatic fun path(context: Context, slot: Int): String? = table(context, slot)?.let { File(filesDir(context), it.file).absolutePath }

  /**
   * Imports [sources] when they can all be imported, and each table that they add, or change through
   * its includes, compiles with them. Not on the main thread.
   */
  @JvmStatic
  fun importFiles(context: Context, sources: List<Source>): Result {
    if (sources.size > MAX_FILES) return Result.TooMany
    val incoming = LinkedHashMap<String, ByteArray>()
    // The names of the files as the file picker gives them, by the names they are kept under.
    val sourceNames = HashMap<String, String>()
    var incomingBytes = 0L
    for (source in sources) {
      val name = ImportedTableFiles.safeName(source.name) ?: return Result.NotTable(source.name.orEmpty())
      if (source.size > MAX_FILE_BYTES) return Result.TooLarge(name)
      val bytes =
        try {
          source.open()?.use { read(it) }
        } catch (e: IOException) {
          null
        } catch (e: SecurityException) {
          null
        } ?: return Result.NotRead(name)
      if (bytes.size > MAX_FILE_BYTES) return Result.TooLarge(name)
      incomingBytes += bytes.size - (incoming.put(name, bytes)?.size ?: 0)
      ImportedTableFiles.fileName(source.name)?.let { sourceNames[name] = it }
      if (incomingBytes > MAX_TOTAL_BYTES) return Result.TooMany
    }
    if (incoming.isEmpty()) return Result.Imported(emptyList(), emptyList())
    synchronized(lock) {
      val live = filesDir(context)
      val existing = live.list().orEmpty().toSet()
      val all = (existing + incoming.keys)
      val keptBytes = (existing - incoming.keys).sumOf { File(live, it).length() }
      if (all.size > MAX_FILES || all.count(ImportedTableFiles::isTable) > MAX_TABLES || incomingBytes + keptBytes > MAX_TOTAL_BYTES) {
        return Result.TooMany
      }
      // Only the includes of each file are kept, and the metadata of the new tables.
      val includes = HashMap<String, List<String>>()
      val metadata = HashMap<String, ImportedTableFiles.Metadata>()
      for (name in all) {
        val text = ImportedTableFiles.decode(incoming[name] ?: readFile(File(live, name)) ?: return Result.NotRead(name))
        includes[name] = ImportedTableFiles.includes(text)
        if (name in incoming && ImportedTableFiles.isTable(name)) metadata[name] = ImportedTableFiles.metadata(text)
      }
      val loader = LiblouisLoader.getInstance(context.applicationContext)
      if (!loader.awaitExtracted(EXTRACT_TIMEOUT_MS)) return Result.Invalid(incoming.keys.first())
      val bundled = File(LiblouisLoader.tablesDir(context), "liblouis/tables")
      // Other includes are bundled tables, by name only.
      ImportedTableFiles.problem(includes) { include -> '/' !in include && '\\' !in include && File(bundled, include).isFile }
        ?.let {
          return when (it) {
            is ImportedTableFiles.Problem.MissingInclude -> Result.MissingInclude(it.table, it.include)
            is ImportedTableFiles.Problem.IncludeLoop -> Result.Invalid(it.table)
          }
        }
      // The tables are compiled with the new files in a copy of the directory.
      val staging = File(root(context), STAGING)
      try {
        deleteAll(staging)
        if (!staging.mkdirs()) return Result.NotRead(incoming.keys.first())
        for (name in all) {
          val bytes = incoming[name]
          if (bytes != null) write(File(staging, name), bytes) else File(live, name).copyTo(File(staging, name))
        }
        // Tables that the new files don't reach compiled before and compile the same now.
        val tableNames = ImportedTableFiles.affectedTables(includes, incoming.keys)
        val check =
          TableCheck.check(
            context,
            LiblouisLoader.tablesDir(context).path,
            tableNames.map { File(staging, it).absolutePath },
          )
        if (check.failing >= 0) {
          val table = tableNames.getOrElse(check.failing) { tableNames.first() }
          return if (check.tooSlow) Result.TooSlow(table) else Result.Invalid(table)
        }
        val before = load(context)
        val updated = HashMap(before)
        val added = ArrayList<Table>()
        // Translations wait while the files change and the compiled tables are freed.
        synchronized(LouisTranslation.LOCK) {
          if (!live.isDirectory && !live.mkdirs()) return Result.NotRead(incoming.keys.first())
          for (name in incoming.keys) {
            val target = File(live, name)
            if (!File(staging, name).renameTo(target)) {
              write(target, incoming.getValue(name))
            }
          }
          for (name in incoming.keys.filter(ImportedTableFiles::isTable)) {
            val old = before.values.firstOrNull { it.file == name }
            val slot = old?.slot ?: (1..MAX_TABLES).firstOrNull { it !in updated } ?: return Result.TooMany
            val about = metadata.getValue(name)
            val table =
              Table(
                slot,
                name,
                ImportedTableFiles.shownName(sourceNames[name]),
                about.displayName,
                about.language,
                about.eightDot,
                about.contracted,
              )
            updated[slot] = table
            if (old == null) added += table
          }
          saveIndex(context, updated)
          tables = updated
          LouisTranslation.freeTables()
        }
        return Result.Imported(incoming.keys.map { sourceNames[it] ?: it }, added)
      } catch (e: IOException) {
        Log.w(TAG, "Import failed", e)
        return Result.NotRead(incoming.keys.first())
      } finally {
        deleteAll(staging)
      }
    }
  }

  /** Deletes the imported file [name], and returns its table if it is one. */
  @JvmStatic
  fun delete(context: Context, name: String): Table? {
    synchronized(lock) {
      val table = load(context).values.firstOrNull { it.file == name }
      synchronized(LouisTranslation.LOCK) {
        val file = File(filesDir(context), name)
        // Only names listed in the directory, never a path.
        if (name in filesDir(context).list().orEmpty() && !file.delete()) {
          Log.w(TAG, "Not deleted: $name")
        }
        if (table != null) {
          val updated = HashMap(load(context))
          updated.remove(table.slot)
          saveIndex(context, updated)
          tables = updated
        }
        LouisTranslation.freeTables()
      }
      return table
    }
  }

  private fun load(context: Context): Map<Int, Table> {
    tables?.let {
      return it
    }
    synchronized(lock) {
      tables?.let {
        return it
      }
      val loaded = readIndex(context)
      tables = loaded
      return loaded
    }
  }

  private fun readIndex(context: Context): Map<Int, Table> {
    val file = AtomicFile(File(root(context), INDEX))
    val text =
      try {
        String(file.readFully(), Charsets.UTF_8)
      } catch (e: IOException) {
        return emptyMap()
      }
    val files = filesDir(context)
    val result = HashMap<Int, Table>()
    try {
      val array = JSONArray(text)
      for (i in 0 until array.length()) {
        val item = array.optJSONObject(i) ?: continue
        val slot = item.optInt("slot")
        val name = item.optString("file")
        // A table whose file is gone, or that a damaged index names twice, is left out.
        if (slot !in 1..MAX_TABLES || slot in result || ImportedTableFiles.safeName(name) != name || !File(files, name).isFile) continue
        result[slot] =
          Table(
            slot,
            name,
            item.optString("source").ifEmpty { null },
            item.optString("name").ifEmpty { null },
            item.optString("language").ifEmpty { null },
            item.optBoolean("eightDot"),
            item.optBoolean("contracted"),
          )
      }
    } catch (e: JSONException) {
      Log.w(TAG, "Index not read", e)
    }
    return result
  }

  private fun saveIndex(context: Context, tables: Map<Int, Table>) {
    val array = JSONArray()
    tables.values.sortedBy { it.slot }.forEach { array.put(it.toJson()) }
    val file = AtomicFile(File(root(context), INDEX))
    var out: FileOutputStream? = null
    try {
      root(context).mkdirs()
      out = file.startWrite()
      out.write(array.toString().toByteArray(Charsets.UTF_8))
      file.finishWrite(out)
    } catch (e: IOException) {
      Log.w(TAG, "Index not written", e)
      out?.let { file.failWrite(it) }
    }
  }

  private fun root(context: Context): File {
    val storage = ContextCompat.createDeviceProtectedStorageContext(context) ?: context
    return File(storage.noBackupFilesDir, DIR)
  }

  private fun filesDir(context: Context): File = File(root(context), FILES)

  /** The bytes of [input], at most one more than [MAX_FILE_BYTES]. */
  private fun read(input: InputStream): ByteArray {
    val out = ByteArrayOutputStream()
    val buffer = ByteArray(16 * 1024)
    while (out.size() <= MAX_FILE_BYTES) {
      val count = input.read(buffer, 0, minOf(buffer.size, MAX_FILE_BYTES + 1 - out.size()))
      if (count < 0) break
      out.write(buffer, 0, count)
    }
    return out.toByteArray()
  }

  private fun readFile(file: File): ByteArray? =
    try {
      if (file.length() > MAX_FILE_BYTES) null else file.inputStream().use { read(it) }
    } catch (e: IOException) {
      null
    }

  private fun write(file: File, bytes: ByteArray) {
    FileOutputStream(file).use { it.write(bytes) }
  }

  private fun deleteAll(dir: File) {
    dir.listFiles()?.forEach { it.delete() }
    dir.delete()
  }
}
