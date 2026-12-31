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

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.backup.ItemFileLauncher
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.output.SpeechEqualizer
import io.github.aaron_gh.sandfly.utils.output.SpeechEqualizer.Target
import io.github.aaron_gh.sandfly.utils.output.SpeechEqualizer.Values
import io.github.aaron_gh.sandfly.utils.output.VoiceEffectsFile
import io.github.aaron_gh.sandfly.utils.output.VoiceProfiles
import java.nio.charset.CharacterCodingException

/**
 * Export to file and Import from file on the Voice effects screen: writes the voice effects of one
 * output to a file that [VoiceEffectsFile] makes, and gives the output that [target] returns, of
 * the profile that [profileId] returns, the effects of a file. Files are read and written off the
 * main thread. Make it while [fragment] is created, as its file pickers are registered then.
 */
class VoiceEffectsFileLauncher(
  private val fragment: Fragment,
  private val profileId: () -> String,
  private val target: () -> Target,
) {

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

  /** Asks where to save a file named [name] with [values], and writes it. */
  fun export(name: String, values: Values) {
    pending = VoiceEffectsFile.format(values)
    create.launch(ItemFileLauncher.fileName(name))
  }

  /** Asks for a file and gives its effects to the output of the screen. */
  fun importFile() {
    open.launch(ItemFileLauncher.MIME_TYPES)
  }

  /** Reads the file at [uri], off the main thread, and saves its effects for [target]. */
  private fun read(context: Context, uri: Uri, profileId: String, target: Target) {
    ItemFileLauncher.executor.execute {
      val message =
        try {
          val text = ItemFileLauncher.readText(context, uri, VoiceEffectsFile.MAX_BYTES)
          when (val result = text?.let { VoiceEffectsFile.parse(it) }) {
            is VoiceEffectsFile.Result.Read ->
              if (save(context, profileId, target, result.values)) {
                R.string.speech_equalizer_imported
              } else {
                R.string.speech_equalizer_file_not_read
              }
            VoiceEffectsFile.Result.Newer -> R.string.item_file_newer
            VoiceEffectsFile.Result.NotRead,
            null -> R.string.speech_equalizer_file_not_read
          }
        } catch (e: CharacterCodingException) {
          R.string.item_file_not_utf8
        } catch (e: RuntimeException) {
          // Such as a provider that doesn't know the URI.
          R.string.speech_equalizer_file_not_read
        }
      show(context, message, failed = message != R.string.speech_equalizer_imported)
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

  companion object {
    private const val MIME_TYPE = "application/json"

    /**
     * The text of the file being created, from the last export. Kept here rather than on the
     * screen, which is made again while the file picker is open when the device is rotated or
     * folded. Gone if SandFly's process was stopped.
     */
    @Volatile private var pending: String? = null
  }
}
