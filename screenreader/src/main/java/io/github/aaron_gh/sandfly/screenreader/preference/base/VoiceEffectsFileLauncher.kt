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

package io.github.aaron_gh.sandfly.screenreader.preference.base

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.annotation.VisibleForTesting
import androidx.annotation.WorkerThread
import androidx.appcompat.app.AlertDialog
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.screenreader.BuildConfig
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.backup.ItemFileLauncher
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.output.SpeechEqualizer
import io.github.aaron_gh.sandfly.utils.output.SpeechEqualizer.Target
import io.github.aaron_gh.sandfly.utils.output.SpeechEqualizer.Values
import io.github.aaron_gh.sandfly.utils.output.VoiceEffectsFile
import io.github.aaron_gh.sandfly.utils.output.VoiceProfiles
import java.io.File
import java.io.IOException
import java.nio.charset.CharacterCodingException

/**
 * Export to file, Share and Import from file on the Voice effects screen: writes the voice effects
 * of one output, or of a saved preset, to a file that [VoiceEffectsFile] makes, or to a file in the
 * cache that the Android share sheet sends, and gives the output that
 * [target] returns, of the profile that [profileId] returns, the effects of a file, or passes the
 * effects of a file to [onPresetFileRead] to be saved as a preset. Files are read and written off
 * the main thread. Make it while [fragment] is created, as its file pickers are registered then.
 */
class VoiceEffectsFileLauncher(
  private val fragment: Fragment,
  private val profileId: () -> String,
  private val target: () -> Target,
  private val onPresetFileRead: PresetFileListener,
) {

  /** Receives the effects of a file chosen to be saved as a preset, on the main thread. */
  fun interface PresetFileListener {
    /**
     * Called with [values] read from a file and [name], a preset name made from the file's name,
     * or empty, while the screen is shown.
     */
    fun onRead(name: String, values: Values)
  }

  private val create =
    fragment.registerForActivityResult(ActivityResultContracts.CreateDocument(MIME_TYPE)) { uri ->
      val text = pending
      pending = null
      if (uri == null) return@registerForActivityResult
      if (text != null) {
        ItemFileLauncher.exportText(fragment.requireContext(), uri) { text }
      } else {
        ItemFileLauncher.discard(fragment.requireContext(), uri)
      }
    }

  private val open =
    fragment.registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      // The screen's output and profile when the file was chosen, which stay its destination.
      uri?.let { read(fragment.requireContext().applicationContext, it, profileId(), target()) }
    }

  private val openPreset =
    fragment.registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      uri?.let { readPreset(fragment.requireContext().applicationContext, it) }
    }

  /** Asks where to save a file named [name] with [values], and writes it. */
  fun export(name: String, values: Values) {
    pending = VoiceEffectsFile.format(values)
    create.launch(ItemFileLauncher.fileName(name))
  }

  /**
   * Writes a file named [name] with [values] to the cache, off the main thread, in place of the
   * file shared before, and opens the Android share sheet with it.
   */
  fun share(name: String, values: Values) {
    val context = fragment.requireContext().applicationContext
    val text = VoiceEffectsFile.format(values)
    val fileName = ItemFileLauncher.fileName(name)
    ItemFileLauncher.executor.execute {
      val uri =
        try {
          writeSharedFile(File(context.cacheDir, SHARE_DIRECTORY), fileName, text)?.let {
            FileProvider.getUriForFile(context, AUTHORITY, it)
          }
        } catch (e: IOException) {
          LogUtils.w(TAG, "Voice effects file not written: %s", e)
          null
        } catch (e: IllegalArgumentException) {
          // The directory is missing from file_paths.xml.
          LogUtils.w(TAG, "Voice effects file not shared: %s", e)
          null
        }
      ItemFileLauncher.mainHandler.post {
        if (uri == null) {
          Toast.makeText(context, R.string.item_file_export_failed, Toast.LENGTH_LONG).show()
        } else if (fragment.isAdded) {
          send(uri)
        }
      }
    }
  }

  private fun send(uri: Uri) {
    val send =
      Intent(Intent.ACTION_SEND)
        .setType(MIME_TYPE)
        .putExtra(Intent.EXTRA_STREAM, uri)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    send.clipData = ClipData.newRawUri("", uri)
    try {
      fragment.startActivity(Intent.createChooser(send, /* title= */ null))
    } catch (e: ActivityNotFoundException) {
      Toast.makeText(fragment.requireContext(), R.string.item_file_export_failed, Toast.LENGTH_LONG)
        .show()
    }
  }

  /** Asks for a file and gives its effects to the output of the screen. */
  fun importFile() {
    open.launch(ItemFileLauncher.MIME_TYPES)
  }

  /** Asks for a file and passes its effects to [onPresetFileRead]. */
  fun importPreset() {
    openPreset.launch(ItemFileLauncher.MIME_TYPES)
  }

  /** Reads the file at [uri], off the main thread, and saves its effects for [target]. */
  private fun read(context: Context, uri: Uri, profileId: String, target: Target) {
    ItemFileLauncher.executor.execute {
      val file = readFile(context, uri)
      val values = file.values
      val message =
        when {
          values == null -> file.problem
          save(context, profileId, target, values) -> R.string.speech_equalizer_imported
          else -> R.string.speech_equalizer_file_not_read
        }
      show(context, message, failed = message != R.string.speech_equalizer_imported)
    }
  }

  /**
   * Reads the file at [uri], off the main thread, and passes its effects and a name made from its
   * file name to [onPresetFileRead]. Nothing is saved if the screen was closed meanwhile.
   */
  private fun readPreset(context: Context, uri: Uri) {
    ItemFileLauncher.executor.execute {
      val file = readFile(context, uri)
      val values = file.values
      if (values == null) {
        show(context, file.problem, failed = true)
        return@execute
      }
      val name = VoiceEffectsFile.presetName(displayName(context, uri))
      ItemFileLauncher.mainHandler.post {
        if (fragment.isAdded) onPresetFileRead.onRead(name, values)
      }
    }
  }

  /** Saves [values] for [target] of [profileId]; false if the profile was deleted meanwhile. */
  private fun save(context: Context, profileId: String, target: Target, values: Values): Boolean {
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    if (profileId.isNotEmpty() && profileId !in VoiceProfiles.ids(prefs)) return false
    // The screen's settings listener shows the new effects.
    SpeechEqualizer.save(prefs, profileId, values, target)
    return true
  }

  /** Says [message]: in a dialog when [failed] and the screen is shown, otherwise in a toast. */
  private fun show(context: Context, @StringRes message: Int, failed: Boolean) {
    ItemFileLauncher.mainHandler.post {
      val activity = fragment.activity
      if (failed && fragment.isAdded && activity != null) {
        AlertDialog.Builder(activity)
          .setTitle(R.string.item_file_import)
          .setMessage(message)
          .setPositiveButton(android.R.string.ok, null)
          .show()
      } else {
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
      }
    }
  }

  /** What reading a file gave: its effects, or the message that says why it wasn't read. */
  class FileRead(val values: Values?, @StringRes val problem: Int)

  companion object {
    private const val TAG = "VoiceEffectsFile"
    private const val MIME_TYPE = "application/json"

    /** The cache directory of shared files, as file_paths.xml shares it. */
    @VisibleForTesting const val SHARE_DIRECTORY = "shared_voice_effects"

    private const val AUTHORITY = BuildConfig.APPLICATION_ID + ".providers.FileProvider"

    /** Reads and checks the file at [uri], which can be another app's. Run off the main thread. */
    @WorkerThread
    fun readFile(context: Context, uri: Uri): FileRead =
      try {
        val text = ItemFileLauncher.readText(context, uri, VoiceEffectsFile.MAX_BYTES)
        when (val result = text?.let { VoiceEffectsFile.parse(it) }) {
          is VoiceEffectsFile.Result.Read -> FileRead(result.values, 0)
          VoiceEffectsFile.Result.Newer -> FileRead(null, R.string.item_file_newer)
          VoiceEffectsFile.Result.NotRead,
          null -> FileRead(null, R.string.speech_equalizer_file_not_read)
        }
      } catch (e: CharacterCodingException) {
        FileRead(null, R.string.item_file_not_utf8)
      } catch (e: RuntimeException) {
        // Such as a provider that doesn't know the URI.
        FileRead(null, R.string.speech_equalizer_file_not_read)
      }

    /** The name the provider gives the file at [uri], or null. Run off the main thread. */
    @WorkerThread
    fun displayName(context: Context, uri: Uri): String? =
      try {
        context.contentResolver
          .query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
          ?.use { if (it.moveToFirst()) it.getString(0) else null }
      } catch (e: RuntimeException) {
        null
      }

    /**
     * Writes [text] to a file named [fileName] in [dir], after deleting the files there before,
     * and returns it, or null when [dir] can't be made.
     */
    @VisibleForTesting
    @WorkerThread
    @Throws(IOException::class)
    fun writeSharedFile(dir: File, fileName: String, text: String): File? {
      if (!dir.isDirectory && !dir.mkdirs()) return null
      dir.listFiles().orEmpty().forEach { it.deleteRecursively() }
      return File(dir, fileName).apply { writeText(text) }
    }

    /**
     * The text of the file being created, from the last export. Kept here rather than on the
     * screen, which is made again while the file picker is open when the device is rotated or
     * folded. Gone if SandFly's process was stopped.
     */
    @Volatile private var pending: String? = null
  }
}
