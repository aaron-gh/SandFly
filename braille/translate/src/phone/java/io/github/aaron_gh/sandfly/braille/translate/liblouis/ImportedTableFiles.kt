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

import java.nio.charset.Charset
import java.util.Locale
import java.util.zip.CRC32

/**
 * The checks of imported liblouis files that need no liblouis: their names, metadata and include
 * statements.
 */
object ImportedTableFiles {
  /** Files that are braille tables: each is a choice of braille language. */
  val TABLE_EXTENSIONS = setOf("ctb", "utb", "tbl")

  /** Files that tables include. */
  val INCLUDE_EXTENSIONS = setOf("cti", "uti", "dis")

  const val MAX_FILE_MEGABYTES = 4
  const val MAX_FILE_BYTES = MAX_FILE_MEGABYTES * 1024 * 1024
  const val MAX_TOTAL_MEGABYTES = 32
  const val MAX_TOTAL_BYTES = MAX_TOTAL_MEGABYTES * 1024 * 1024
  /** As many as there are IMPORTED_n braille language codes. */
  const val MAX_TABLES = 30
  const val MAX_FILES = 200

  /**
   * How long liblouis can take to compile one imported table. The time grows faster than the size
   * of a table with many rules of several characters: 4 MB of such rules took 12 s on a desktop
   * computer, and take several times that on a phone.
   */
  const val TABLE_TIMEOUT_SECONDS = 120

  /** How deep includes of imported files go; deeper is taken as a loop. */
  const val MAX_INCLUDE_DEPTH = 16

  private const val MAX_NAME_LENGTH = 100

  /** Characters other than these become underscores in file names. */
  private val UNSAFE = Regex("[^A-Za-z0-9._+-]")

  /**
   * The file name to keep [displayName] under: its last path segment, with characters other than
   * letters, digits, '.', '_', '+' and '-' replaced by '_', or null if it isn't a table or include
   * file, or is no name. When characters are replaced, a hash of the name before the extension is
   * added, so that names that differ only in those characters, such as two names in Devanagari,
   * don't replace each other's file.
   */
  @JvmStatic
  fun safeName(displayName: String?): String? {
    val last = fileName(displayName) ?: return null
    val extension = extension(last) ?: return null
    if (extension !in TABLE_EXTENSIONS && extension !in INCLUDE_EXTENSIONS) return null
    val dot = last.length - extension.length - 1
    val base = last.substring(0, dot)
    // No hidden files, no "." or "..".
    if (base.isEmpty() || base.startsWith(".")) return null
    val safeBase = UNSAFE.replace(base, "_")
    val suffix = if (safeBase == base) "" else "-" + hash(base)
    val kept = MAX_NAME_LENGTH - extension.length - 1 - suffix.length
    return safeBase.take(kept) + suffix + last.substring(dot)
  }

  /**
   * The name to show for the file [displayName]: its last path segment without the extension and
   * control characters, or null if that leaves nothing.
   */
  @JvmStatic
  fun shownName(displayName: String?): String? {
    val last = fileName(displayName) ?: return null
    val base = if (extension(last) != null) last.substringBeforeLast('.') else last
    return base.filterNot(Char::isISOControl).trim().take(MAX_NAME_LENGTH).ifEmpty { null }
  }

  /** The last path segment of [displayName], or null if there is none. */
  @JvmStatic
  fun fileName(displayName: String?): String? =
    displayName?.substringAfterLast('/')?.substringAfterLast('\\')?.trim()?.ifEmpty { null }

  private fun hash(text: String): String {
    val crc = CRC32()
    crc.update(text.toByteArray(Charsets.UTF_8))
    return String.format(Locale.ROOT, "%08x", crc.value)
  }

  /** Whether [name] is a braille table rather than a file that tables include. */
  @JvmStatic fun isTable(name: String): Boolean = extension(name) in TABLE_EXTENSIONS

  private fun extension(name: String): String? {
    val dot = name.lastIndexOf('.')
    if (dot < 0 || dot == name.length - 1) return null
    return name.substring(dot + 1).lowercase()
  }

  /** The text of a table file, which liblouis reads as UTF-16 with a byte order mark, or UTF-8. */
  @JvmStatic
  fun decode(bytes: ByteArray): String {
    if (bytes.size >= 2) {
      val first = bytes[0].toInt() and 0xFF
      val second = bytes[1].toInt() and 0xFF
      if (first == 0xFF && second == 0xFE) return String(bytes, 2, bytes.size - 2, Charsets.UTF_16LE)
      if (first == 0xFE && second == 0xFF) return String(bytes, 2, bytes.size - 2, Charsets.UTF_16BE)
    }
    val start = if (bytes.size >= 3 && bytes[0] == 0xEF.toByte() && bytes[1] == 0xBB.toByte() && bytes[2] == 0xBF.toByte()) 3 else 0
    return String(bytes, start, bytes.size - start, Charset.forName("UTF-8"))
  }

  /** What the metadata of a table says, from lines such as `#-display-name: …` and `#+dots: 8`. */
  data class Metadata(
    val displayName: String?,
    val language: String?,
    val eightDot: Boolean,
    val contracted: Boolean,
  )

  /** The metadata of the table [text]. The first line of each field counts. */
  @JvmStatic
  fun metadata(text: String): Metadata {
    val fields = HashMap<String, String>()
    for (raw in text.lineSequence()) {
      val line = raw.trim()
      if (line.length < 3 || line[0] != '#' || (line[1] != '+' && line[1] != '-')) continue
      val colon = line.indexOf(':')
      if (colon < 0) continue
      val key = line.substring(2, colon).trim().lowercase()
      val value = line.substring(colon + 1).trim()
      if (key.isNotEmpty() && value.isNotEmpty()) fields.putIfAbsent(key, value)
    }
    val contraction = fields["contraction"]?.lowercase()
    val grade = fields["grade"]?.trim()
    return Metadata(
      displayName = fields["display-name"]?.take(MAX_NAME_LENGTH),
      language = fields["language"]?.takeIf { LANGUAGE_TAG.matches(it) },
      eightDot = fields["dots"] == "8",
      contracted = contraction == "full" || contraction == "partial" || grade == "2" || grade == "3",
    )
  }

  private val LANGUAGE_TAG = Regex("[A-Za-z]{2,8}(-[A-Za-z0-9]{1,8})*")

  /** The files that the table or include file [text] includes, in order. */
  @JvmStatic
  fun includes(text: String): List<String> {
    val names = ArrayList<String>()
    for (raw in text.lineSequence()) {
      val line = raw.trim()
      if (!line.startsWith("include")) continue
      val parts = line.split(WHITESPACE, limit = 3)
      if (parts.size >= 2 && parts[0] == "include") names += parts[1]
    }
    return names
  }

  private val WHITESPACE = Regex("\\s+")

  /**
   * The tables among [files], the includes of each imported file by name, that are among [changed]
   * or include one of them, directly or through other imported files: the tables whose compiling
   * the change can alter.
   */
  @JvmStatic
  fun affectedTables(files: Map<String, List<String>>, changed: Set<String>): List<String> {
    val affected = HashMap<String, Boolean>()
    fun reaches(name: String, depth: Int): Boolean {
      affected[name]?.let {
        return it
      }
      // Loops are refused by [problem] before this is asked; the depth keeps it finite anyway.
      affected[name] = false
      val result =
        name in changed ||
          (depth < MAX_INCLUDE_DEPTH && files[name].orEmpty().any { it in files && reaches(it, depth + 1) })
      affected[name] = result
      return result
    }
    return files.keys.filter(::isTable).filter { reaches(it, 0) }.sorted()
  }

  /** Why a set of files can't be imported, for the table [table]. */
  sealed class Problem {
    abstract val table: String

    /** [table] includes [include], which is neither imported nor a bundled table. */
    data class MissingInclude(override val table: String, val include: String) : Problem()

    /** The includes of [table] go in a loop, or deeper than [MAX_INCLUDE_DEPTH]. */
    data class IncludeLoop(override val table: String) : Problem()
  }

  /**
   * The first problem with the includes of the tables among [files], the [includes] of each
   * imported file by name, or null if there is none. An include that isn't one of [files] must
   * exist, as [exists] says, which is how liblouis finds bundled tables.
   */
  @JvmStatic
  fun problem(files: Map<String, List<String>>, exists: (String) -> Boolean): Problem? {
    fun includesOf(name: String) = files.getValue(name)
    // Files whose includes were all found, so that shared includes are read once.
    val checked = HashSet<String>()
    for (table in files.keys.filter(::isTable).sorted()) {
      // Depth-first through the imported files, with the path so far to find loops.
      val path = ArrayList<String>()
      fun visit(name: String): Problem? {
        if (name in path || path.size >= MAX_INCLUDE_DEPTH) return Problem.IncludeLoop(table)
        if (name in checked) return null
        path += name
        for (include in includesOf(name)) {
          val problem =
            if (include in files) visit(include)
            else if (!exists(include)) Problem.MissingInclude(table, include)
            else null
          if (problem != null) return problem
        }
        path.removeAt(path.size - 1)
        checked += name
        return null
      }
      visit(table)?.let {
        return it
      }
    }
    return null
  }
}
