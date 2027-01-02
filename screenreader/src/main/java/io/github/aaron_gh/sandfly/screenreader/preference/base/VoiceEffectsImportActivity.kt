/*
 * Copyright 2027 SandFly contributors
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

import android.content.ContentResolver
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.annotation.VisibleForTesting
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.IntentCompat
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.output.SpeechEqualizer
import io.github.aaron_gh.sandfly.utils.output.SpeechEqualizer.Values
import io.github.aaron_gh.sandfly.utils.output.VoiceEffectsFile
import java.util.concurrent.Executors

/**
 * Saves a voice effects file that another app opens with SandFly or shares to it, such as a file
 * from Share on the Voice effects screen, as a saved preset. The file is read and checked as Import
 * from file reads it, and nothing is saved until the person enters a name and chooses OK. The
 * preset is only saved, not used.
 */
class VoiceEffectsImportActivity : AppCompatActivity() {
  private val executor = Executors.newSingleThreadExecutor()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    // After a rotation the name dialog is gone with the activity; the file isn't read again.
    if (savedInstanceState != null) {
      finish()
      return
    }
    val uri = fileOf(intent)
    if (uri == null) {
      fail(R.string.speech_equalizer_file_not_read)
      return
    }
    if (isFull()) {
      fail(R.string.speech_equalizer_presets_full)
      return
    }
    val context = applicationContext
    executor.execute {
      val file =
        try {
          VoiceEffectsFileLauncher.readFile(context, uri)
        } catch (e: Throwable) {
          // Another app's file, read in the screen reader's process.
          LogUtils.w(TAG, "Voice effects file not read: %s", e)
          VoiceEffectsFileLauncher.FileRead(null, R.string.speech_equalizer_file_not_read)
        }
      val name =
        if (file.values == null) ""
        else VoiceEffectsFile.presetName(VoiceEffectsFileLauncher.displayName(context, uri))
      runOnUiThread {
        if (isFinishing || isDestroyed) return@runOnUiThread
        val values = file.values
        if (values == null) fail(file.problem) else askToSave(name, values)
      }
    }
  }

  override fun onDestroy() {
    super.onDestroy()
    executor.shutdown()
  }

  private fun isFull(): Boolean =
    SpeechEqualizer.readPresets(SharedPreferencesUtils.getSharedPreferences(this)).size >=
      SpeechEqualizer.MAX_SAVED_PRESETS

  /** Asks for a name, starting with [name], and saves [values] as a preset with it. */
  private fun askToSave(name: String, values: Values) {
    // Presets can have been saved on the Voice effects screen while the file was read.
    if (isFull()) {
      fail(R.string.speech_equalizer_presets_full)
      return
    }
    val prefs = SharedPreferencesUtils.getSharedPreferences(this)
    val dialog =
      SpeechEqualizerFragment.askForPresetName(
        this,
        prefs,
        R.string.voice_effects_preset_import,
        name.ifEmpty { null },
        /* except= */ null,
      ) { entered ->
        if (SpeechEqualizer.addPreset(prefs, entered, values)) {
          Toast.makeText(
              applicationContext,
              getString(R.string.speech_equalizer_preset_saved, entered),
              Toast.LENGTH_LONG,
            )
            .show()
        }
      }
    dialog.setOnDismissListener { finish() }
  }

  private fun fail(@StringRes message: Int) {
    AlertDialog.Builder(this)
      .setTitle(R.string.voice_effects_preset_import)
      .setMessage(message)
      .setPositiveButton(android.R.string.ok, null)
      .setOnDismissListener { finish() }
      .show()
  }

  companion object {
    private const val TAG = "VoiceEffectsImport"

    /**
     * The file that [intent] opens or shares, if it is a content URI. Another app could name a
     * file:// path that only SandFly may read, and SandFly would read it with its own permissions.
     */
    @VisibleForTesting
    fun fileOf(intent: Intent): Uri? {
      val uri =
        when (intent.action) {
          Intent.ACTION_VIEW -> intent.data
          Intent.ACTION_SEND ->
            IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
          else -> null
        }
      return uri?.takeIf { it.scheme == ContentResolver.SCHEME_CONTENT }
    }
  }
}
