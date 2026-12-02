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

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.talkback.account.AccountDialogs
import com.google.android.libraries.accessibility.utils.log.LogUtils
import java.io.File
import java.io.IOException
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * The file of an installed script, as SandFly installs it: main.lua alone as a .lua file, or a
 * .zip file of every file for a script of several files.
 */
object ScriptFiles {
  private const val TAG = "ScriptFiles"
  private const val DIRECTORY = "shared_scripts"
  private const val KEPT_SHARES = 3

  /** Writes the script of [files] to [out]: a .zip file when it has more than main.lua. */
  @Throws(IOException::class)
  fun write(files: Map<String, ByteArray>, out: OutputStream) {
    val main = files[ScriptPackage.MAIN] ?: throw IOException("The script has no main.lua")
    if (files.size == 1) {
      out.write(main)
      return
    }
    val zip = ZipOutputStream(out)
    for ((name, content) in files.toSortedMap()) {
      zip.putNextEntry(ZipEntry(name))
      zip.write(content)
      zip.closeEntry()
    }
    zip.finish()
  }

  /** Sends the installed script [scriptId] through the Android share sheet. */
  fun share(fragment: Fragment, scriptId: String) {
    val context = fragment.requireContext().applicationContext
    val script = ScriptStore.get(context).find(scriptId) ?: return
    val name = fileNameOf(script.manifest.name).ifEmpty { fileNameOf(scriptId) }.ifEmpty { "script" }
    AccountDialogs.background(fragment, { save(context, scriptId, name) }) { result ->
      result.fold(
        { file -> send(fragment, file) },
        { error ->
          LogUtils.w(TAG, "Could not save the script file: %s", error)
          Toast.makeText(context, R.string.script_share_failed, Toast.LENGTH_LONG).show()
        },
      )
    }
  }

  /**
   * Saves the script in a folder of its own in the cache, so that its file keeps the script's name,
   * and deletes all but the newest [KEPT_SHARES] folders.
   */
  @Throws(IOException::class)
  private fun save(context: Context, scriptId: String, name: String): File {
    val files = ScriptStore.get(context).codeFilesOf(scriptId)
    val root = File(context.cacheDir, DIRECTORY)
    val dir = File(root, System.currentTimeMillis().toString())
    if (!dir.isDirectory && !dir.mkdirs()) throw IOException("Could not make $dir")
    val file = File(dir, if (files.size > 1) "$name.zip" else "$name.lua")
    try {
      file.outputStream().use { write(files, it) }
    } catch (e: IOException) {
      dir.deleteRecursively()
      throw e
    }
    root
      .listFiles()
      .orEmpty()
      .filter { it.isDirectory }
      .sortedByDescending { it.name.toLongOrNull() ?: 0L }
      .drop(KEPT_SHARES)
      .forEach { it.deleteRecursively() }
    return file
  }

  private fun send(fragment: Fragment, file: File) {
    val context = fragment.requireContext()
    val uri =
      try {
        FileProvider.getUriForFile(context, context.packageName + ".providers.FileProvider", file)
      } catch (e: IllegalArgumentException) {
        LogUtils.w(TAG, "Could not share the script file: %s", e)
        Toast.makeText(context, R.string.script_share_failed, Toast.LENGTH_LONG).show()
        return
      }
    val type = if (file.name.endsWith(".zip")) "application/zip" else "text/x-lua"
    val send =
      Intent(Intent.ACTION_SEND)
        .setType(type)
        .putExtra(Intent.EXTRA_STREAM, uri)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    send.clipData = ClipData.newRawUri("", uri)
    try {
      fragment.startActivity(Intent.createChooser(send, /* title= */ null))
    } catch (e: ActivityNotFoundException) {
      Toast.makeText(context, R.string.script_share_failed, Toast.LENGTH_LONG).show()
    }
  }

  /** [name] without the characters file names can't hold. */
  private fun fileNameOf(name: String): String =
    name.replace(Regex("[\\\\/:*?\"<>|\\p{Cntrl}]"), " ").replace(Regex("\\s+"), " ").trim().take(80)
}
