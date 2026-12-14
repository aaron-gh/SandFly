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

package io.github.aaron_gh.sandfly.screenreader.selector

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Vibrator
import android.provider.Settings
import androidx.annotation.StringRes
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.quicksettings.SoundMode
import io.github.aaron_gh.sandfly.utils.ValueSteps
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils

/** Moves the ringer between sound, vibrate and mute for the Sound mode reading control. */
internal object SoundModeControl {
  private const val TAG = "SoundModeControl"

  /** Returns the name of the sound mode in use. */
  @JvmStatic
  fun current(context: Context): String {
    val ringerMode = context.getSystemService(AudioManager::class.java)?.ringerMode
    val mode = SoundMode.entries.firstOrNull { it.ringerMode == ringerMode } ?: SoundMode.SOUND
    return context.getString(mode.title)
  }

  /**
   * Sets the next or previous sound mode, as [ValueSteps] goes, and returns its name to speak.
   * Vibrate is left out without a vibrator. Turning Mute on or off needs Do Not Disturb access;
   * without it, the setting for it opens.
   */
  @JvmStatic
  fun change(context: Context, next: Boolean): String {
    val audio = context.getSystemService(AudioManager::class.java)
    val modes =
      SoundMode.entries.filter {
        it != SoundMode.VIBRATE ||
          context.getSystemService(Vibrator::class.java)?.hasVibrator() == true
      }
    val index = modes.indexOfFirst { it.ringerMode == audio.ringerMode }
    val mode = modes[ValueSteps.step(index, modes.size, next)]
    if (mode.ringerMode == audio.ringerMode) {
      // At the first or last mode, with wrapping off.
      return context.getString(mode.title)
    }
    val togglesMute =
      mode == SoundMode.MUTE || audio.ringerMode == AudioManager.RINGER_MODE_SILENT
    val hasAccess =
      context.getSystemService(NotificationManager::class.java).isNotificationPolicyAccessGranted
    if (togglesMute && !hasAccess) {
      return needsAccess(context)
    }
    try {
      audio.ringerMode = mode.ringerMode
    } catch (e: SecurityException) {
      LogUtils.w(TAG, "Cannot change the sound mode: %s", e)
      return needsAccess(context)
    }
    return context.getString(mode.title)
  }

  /**
   * Opens the system setting for Do Not Disturb access and returns [message], which asks for it,
   * to speak.
   */
  fun needsAccess(
    context: Context,
    @StringRes message: Int = R.string.sound_mode_needs_access,
  ): String {
    try {
      context.startActivity(
        Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
          .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      )
    } catch (e: RuntimeException) {
      LogUtils.w(TAG, "No Do Not Disturb access settings: %s", e)
    }
    return context.getString(message)
  }
}
