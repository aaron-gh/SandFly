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

package io.github.aaron_gh.sandfly.addon

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import java.io.File
import java.io.FileNotFoundException

/**
 * Serves the downloaded update's APK, read only, to the system package installer, which gets a
 * grant for its URI. Not exported, and serves no other file.
 */
class UpdateApkProvider : ContentProvider() {
  override fun onCreate(): Boolean = true

  override fun getType(uri: Uri): String? = if (apkFor(uri) != null) APK_MIME_TYPE else null

  override fun query(
    uri: Uri,
    projection: Array<out String>?,
    selection: String?,
    selectionArgs: Array<out String>?,
    sortOrder: String?,
  ): Cursor? {
    val file = apkFor(uri) ?: return null
    val columns = projection ?: arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE)
    val row =
      Array<Any?>(columns.size) {
        when (columns[it]) {
          OpenableColumns.DISPLAY_NAME -> APK_NAME
          OpenableColumns.SIZE -> file.length()
          else -> null
        }
      }
    return MatrixCursor(columns, 1).apply { addRow(row) }
  }

  override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
    if (mode != "r") throw SecurityException("Read only")
    val file = apkFor(uri) ?: throw FileNotFoundException("No update APK")
    return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
  }

  override fun insert(uri: Uri, values: ContentValues?): Uri? = null

  override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0

  override fun update(
    uri: Uri,
    values: ContentValues?,
    selection: String?,
    selectionArgs: Array<out String>?,
  ): Int = 0

  private fun apkFor(uri: Uri): File? {
    val context = context ?: return null
    if (uri != contentUri(context)) return null
    return apkFile(context).takeIf { it.isFile }
  }

  companion object {
    const val APK_NAME = "addon-update.apk"
    const val APK_MIME_TYPE = "application/vnd.android.package-archive"

    /** The downloaded update. */
    fun apkFile(context: Context): File = File(context.cacheDir, APK_NAME)

    fun contentUri(context: Context): Uri =
      Uri.Builder()
        .scheme("content")
        .authority("${context.packageName}.update_apk")
        .appendPath(APK_NAME)
        .build()
  }
}
