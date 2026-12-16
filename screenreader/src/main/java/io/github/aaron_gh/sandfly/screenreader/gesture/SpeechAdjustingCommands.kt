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

package io.github.aaron_gh.sandfly.screenreader.gesture

import android.content.Context
import androidx.annotation.VisibleForTesting
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.selector.SelectorController
import io.github.aaron_gh.sandfly.screenreader.selector.SelectorController.Setting

/**
 * The gesture commands that adjust speech or audio, which a gesture runs without stopping speech
 * when Stop speech when touching the screen is off: volume, speech rate and pitch, pause or resume,
 * ducking, the equalizer, voice profiles, selecting a reading control, and adjusting a reading
 * control that changes speech or audio.
 */
object SpeechAdjustingCommands {
  private val COMMANDS =
    intArrayOf(
      R.string.shortcut_value_increase_volume,
      R.string.shortcut_value_decrease_volume,
      R.string.shortcut_value_increase_media_volume,
      R.string.shortcut_value_decrease_media_volume,
      R.string.shortcut_value_speech_rate_increase,
      R.string.shortcut_value_speech_rate_decrease,
      R.string.shortcut_value_speech_pitch_increase,
      R.string.shortcut_value_speech_pitch_decrease,
      R.string.shortcut_value_pause_or_resume_feedback,
      R.string.shortcut_value_toggle_audio_ducking,
      R.string.shortcut_value_toggle_equalizer,
      R.string.shortcut_value_previous_voice_profile,
      R.string.shortcut_value_next_voice_profile,
      R.string.shortcut_value_select_next_setting,
      R.string.shortcut_value_select_previous_setting,
      R.string.shortcut_value_select_first_setting,
    )

  private val ADJUST_COMMANDS =
    intArrayOf(
      R.string.shortcut_value_selected_setting_next_action,
      R.string.shortcut_value_selected_setting_previous_action,
    )

  private val SPEECH_SETTINGS =
    setOf(
      Setting.SPEECH_RATE,
      Setting.SPEECH_RATE_BOOST,
      Setting.LANGUAGE,
      Setting.CHANGE_ACCESSIBILITY_VOLUME,
      Setting.MEDIA_VOLUME,
      Setting.CALL_VOLUME,
      Setting.RING_VOLUME,
      Setting.NOTIFICATION_VOLUME,
      Setting.ALARM_VOLUME,
      Setting.SOUND_MODE,
      Setting.AUDIO_FOCUS,
      Setting.SWITCH_TTS_ENGINE,
      Setting.SPEECH_STREAM,
      Setting.SWITCH_VOICE_PROFILE,
      Setting.AUDIO_OUTPUT,
    )

  /** Whether the gesture command [action] leaves speech playing; see [SpeechAdjustingCommands]. */
  @JvmStatic
  fun keepsSpeech(context: Context, action: String): Boolean {
    if (COMMANDS.any { action == context.getString(it) }) return true
    return ADJUST_COMMANDS.any { action == context.getString(it) } &&
      isSpeechSetting(SelectorController.getCurrentSetting(context))
  }

  /** Whether adjusting the reading control [setting] changes speech or audio. */
  @VisibleForTesting
  @JvmStatic
  fun isSpeechSetting(setting: Setting): Boolean =
    setting in SPEECH_SETTINGS || setting.name.startsWith(EQUALIZER)

  private const val EQUALIZER = "EQUALIZER"
}
