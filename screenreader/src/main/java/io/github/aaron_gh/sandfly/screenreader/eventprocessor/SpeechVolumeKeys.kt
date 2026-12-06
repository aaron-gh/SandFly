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

package io.github.aaron_gh.sandfly.screenreader.eventprocessor

import android.content.Context
import android.media.AudioManager
import android.view.KeyEvent
import androidx.annotation.VisibleForTesting
import io.github.aaron_gh.sandfly.screenreader.report.VolumeKeyLog
import io.github.aaron_gh.sandfly.utils.FeatureSupport
import io.github.aaron_gh.sandfly.utils.compat.media.AudioManagerCompatUtils
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech

/**
 * Volume keys > Volume keys change speech volume while speaking, on phones other than Samsung ones:
 * Android may change the media volume for a volume key press while SandFly speaks, so the press is
 * kept from Android and changes the speech volume here. One UI does that itself; see
 * [AccessibilityAudioVolumeKeys].
 */
class SpeechVolumeKeys(private val context: Context) {
  private val audioManager = context.getSystemService(AudioManager::class.java)
  private val keptKeys = mutableSetOf<Int>()
  private var pressedAt = NEVER

  /** The switch. */
  var enabled = false

  /** Whether the last press, and those that follow it within [SERIES_MS], change the speech volume. */
  var changesSpeechVolume = false
    private set

  /**
   * Notes a volume key press, or a repeat of a held key, at [now]. [speaking] says whether SandFly
   * speaks now and may keep the press. A press soon after another changes the same volume, so a
   * series isn't split when speech ends or starts.
   */
  fun onVolumeKeyDown(now: Long, speaking: () -> Boolean) {
    if (!enabled) {
      changesSpeechVolume = false
      return
    }
    if (pressedAt == NEVER || now - pressedAt >= SERIES_MS) {
      changesSpeechVolume = speaking()
    }
    pressedAt = now
  }

  /** Handles a volume key event that runs no command, and returns whether it is kept from Android. */
  fun onKeyEvent(event: KeyEvent): Boolean {
    if (!VolumeKeyPresses.isVolumeKey(event.keyCode)) return false
    return when (event.action) {
      KeyEvent.ACTION_DOWN -> {
        if (adjust(event.keyCode)) {
          keptKeys.add(event.keyCode)
          true
        } else {
          keptKeys.remove(event.keyCode)
          false
        }
      }
      KeyEvent.ACTION_UP -> keptKeys.remove(event.keyCode)
      else -> false
    }
  }

  /**
   * Changes the speech volume one step for a press of [keyCode] if the last press does that. Returns
   * false otherwise.
   */
  fun adjust(keyCode: Int): Boolean {
    val audio = audioManager ?: return false
    if (!changesSpeechVolume) return false
    VolumeKeyLog.note("Volume key press changes the speech volume")
    AudioManagerCompatUtils.adjustStreamVolume(
      audio,
      FailoverTextToSpeech.getSpeechAudioStream(context),
      VolumeKeyVolume.direction(keyCode),
      AudioManager.FLAG_VIBRATE,
      SpeechVolumeKeys::class.java.name,
    )
    return true
  }

  companion object {
    private const val NEVER = Long.MIN_VALUE

    /** As ProcessorVolumeStream: a press this soon after the one before it belongs to its series. */
    @VisibleForTesting const val SERIES_MS = 1_000L

    /** Whether presses are taken here: speech has a volume of its own and One UI doesn't change it. */
    @JvmStatic
    fun isSupported(context: Context): Boolean =
      !AccessibilityAudioVolumeKeys.isSamsung() &&
        FeatureSupport.hasAccessibilityAudioStream(context)
  }
}
