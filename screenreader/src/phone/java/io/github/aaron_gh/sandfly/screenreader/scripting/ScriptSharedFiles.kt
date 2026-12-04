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

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.storage.StorageManager
import android.provider.Settings
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.screenreader.distribution.Distribution
import java.io.File
import java.io.IOException
import java.nio.file.DirectoryIteratorException
import java.nio.file.Files
import java.text.Normalizer
import java.util.Locale
import org.json.JSONArray

/**
 * Text files in shared storage, for scripts with the files permission. [roots] are the folders of
 * the storage volumes, the device's own first. Every path is resolved to its canonical form and
 * checked before it is used.
 */
class ScriptSharedFiles(private val roots: List<File>) {

  /** The text of the file at [path], or null if there is none. */
  fun read(path: String): String? = files {
    val file = resolve(path)
    if (!file.exists()) return null
    apiCheck(file.isFile) { "$path is a folder" }
    apiCheck(file.length() <= MAX_BYTES) { "Files are up to $MAX_MB MB: $path" }
    file.readBytes().decodeToString()
  }

  /** Replaces the file at [path] with [text], or adds [text] to it. Makes the folders it is in. */
  fun write(path: String, text: String, append: Boolean) = files {
    val file = resolve(path)
    apiCheck(!file.isDirectory) { "$path is a folder" }
    val bytes = text.toByteArray()
    val size = bytes.size + if (append) file.length() else 0L
    apiCheck(size <= MAX_BYTES) { "Files are up to $MAX_MB MB: $path" }
    file.parentFile?.mkdirs()
    if (append) file.appendBytes(bytes) else file.writeBytes(bytes)
  }

  /** The files and folders in the folder at [path], by name, or null if there is none. */
  fun list(path: String, isOvertime: () -> Boolean = { false }): JSONArray? = files {
    val folder = resolve(path, folder = true)
    if (!folder.isDirectory) return null
    val found = ArrayList<File>()
    Files.newDirectoryStream(folder.toPath()).use { entries ->
      for (entry in entries) {
        apiCheck(found.size < MAX_LISTED && !isOvertime()) { "$path has too many files to list" }
        found += entry.toFile()
      }
    }
    JSONArray(
      found
        .filterNot { folder in canonicalRoots() && isAndroidFolder(it.name) }
        .sortedBy { it.name.lowercase() }
        .map {
          jsonObject(
            "name" to it.name,
            "folder" to it.isDirectory,
            "size" to it.length(),
            "modified" to it.lastModified() / 1000,
          )
        }
    )
  }

  /** Deletes the file or empty folder at [path]. Returns whether it was deleted. */
  fun delete(path: String): Boolean = files { resolve(path).delete() }

  /**
   * The file at [path], which is from the first of [roots] unless it starts with a slash. Refuses
   * anything outside [roots], and the Android folder in them, which has the files of apps. The
   * folder of a root itself is given only for [folder].
   */
  internal fun resolve(path: String, folder: Boolean = false): File {
    apiCheck(path.length <= MAX_PATH && '\u0000' !in path) { "Not a path: $path" }
    val file = (if (path.startsWith("/")) File(path) else File(roots.first(), path)).canonicalFile
    val root = canonicalRoots().firstOrNull { file.startsWith(it) } ?: apiError("$path isn't in shared storage")
    if (file == root) {
      apiCheck(folder) { "$path is a folder" }
      return file
    }
    apiCheck(!isAndroidFolder(file.relativeTo(root).invariantSeparatorsPath.substringBefore('/'))) {
      "Scripts can't use the Android folder of shared storage"
    }
    return file
  }

  private fun canonicalRoots(): List<File> = roots.map(File::getCanonicalFile)

  private inline fun <T> files(block: () -> T): T =
    try {
      block()
    } catch (e: IOException) {
      apiError(e.message ?: "The file can't be used")
    } catch (e: DirectoryIteratorException) {
      apiError(e.message ?: "The folder can't be listed")
    } catch (e: SecurityException) {
      apiError(e.message ?: "Android refused access to the file")
    }

  companion object {
    private const val TAG = "ScriptSharedFiles"
    private const val MAX_MB = 1
    private const val MAX_BYTES = MAX_MB * 1024L * 1024
    private const val MAX_PATH = 1000
    private const val MAX_LISTED = 2000

    /** Letters that shared storage ignores in names. */
    private const val IGNORED_LETTERS = "ᅟᅠㅤﾠ"

    /**
     * Whether shared storage can take [name] for the folder Android. It ignores case and characters
     * that aren't shown, and some memory cards ignore dots and spaces at the end.
     */
    internal fun isAndroidFolder(name: String): Boolean =
      Normalizer.normalize(name, Normalizer.Form.NFKC)
        .filter { it.isLetterOrDigit() && it !in IGNORED_LETTERS }
        .lowercase(Locale.ROOT) == "android"

    /** The shared storage of [context]'s device. Needs Android 11 or later. */
    fun of(context: Context): ScriptSharedFiles {
      val volumes =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
          context.getSystemService(StorageManager::class.java)?.storageVolumes.orEmpty().mapNotNull { it.directory }
        } else {
          emptyList()
        }
      return ScriptSharedFiles((listOf(Environment.getExternalStorageDirectory()) + volumes).distinct())
    }

    /** Why scripts can't use shared storage here at all, or null. */
    fun unavailable(): String? =
      when {
        Distribution.IS_PLAY -> "The Google Play build of SandFly can't use shared storage"
        Build.VERSION.SDK_INT < Build.VERSION_CODES.R -> "Shared storage needs Android 11 or later"
        else -> null
      }

    /** Whether the user allowed All files access for SandFly in Android's settings. */
    fun isAllowed(): Boolean =
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && Environment.isExternalStorageManager()

    /** Opens the page of Android's settings with All files access for SandFly. */
    fun openSettings(context: Context) {
      if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return
      val page =
        Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
          .setData(Uri.fromParts("package", context.packageName, null))
      // Some devices have only the list of apps.
      for (intent in listOf(page, Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))) {
        try {
          context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
          return
        } catch (e: RuntimeException) {
          LogUtils.w(TAG, "All files access not opened: %s", e)
        }
      }
    }
  }
}
