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

package com.google.android.accessibility.talkback.gesture

import android.content.Context
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.talkback.selector.SelectorController.Setting
import com.google.android.accessibility.utils.SharedPreferencesUtils
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Checks which gesture commands leave speech playing with touch-stops-speech off. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SpeechAdjustingCommandsTest {
  private val context: Context = RuntimeEnvironment.getApplication()
  private val prefs = SharedPreferencesUtils.getSharedPreferences(context)

  @Before
  fun setUp() {
    prefs.edit().clear().commit()
  }

  private fun keeps(command: Int) =
    SpeechAdjustingCommands.keepsSpeech(context, context.getString(command))

  private fun selectReadingControl(valueResId: Int) {
    prefs
      .edit()
      .putString(
        context.getString(R.string.pref_current_selector_setting_key),
        context.getString(valueResId),
      )
      .commit()
  }

  @Test
  fun volumeRatePitchAndPause_keepSpeech() {
    assertTrue(keeps(R.string.shortcut_value_increase_volume))
    assertTrue(keeps(R.string.shortcut_value_decrease_media_volume))
    assertTrue(keeps(R.string.shortcut_value_speech_rate_increase))
    assertTrue(keeps(R.string.shortcut_value_speech_pitch_decrease))
    assertTrue(keeps(R.string.shortcut_value_pause_or_resume_feedback))
    assertTrue(keeps(R.string.shortcut_value_select_next_setting))
  }

  @Test
  fun navigationCommands_stopSpeech() {
    assertFalse(keeps(R.string.shortcut_value_next))
    assertFalse(keeps(R.string.shortcut_value_scroll_forward))
    assertFalse(keeps(R.string.shortcut_value_repeat_last_spoken_phrase))
  }

  @Test
  fun adjustingSpeechRate_keepsSpeech() {
    selectReadingControl(R.string.selector_speech_rate)
    assertTrue(keeps(R.string.shortcut_value_selected_setting_next_action))
    assertTrue(keeps(R.string.shortcut_value_selected_setting_previous_action))
  }

  @Test
  fun adjustingGranularity_stopsSpeech() {
    selectReadingControl(R.string.selector_granularity)
    assertFalse(keeps(R.string.shortcut_value_selected_setting_next_action))
  }

  @Test
  fun speechSettings() {
    assertTrue(SpeechAdjustingCommands.isSpeechSetting(Setting.CHANGE_ACCESSIBILITY_VOLUME))
    assertTrue(SpeechAdjustingCommands.isSpeechSetting(Setting.EQUALIZER_1K))
    assertTrue(SpeechAdjustingCommands.isSpeechSetting(Setting.SWITCH_VOICE_PROFILE))
    assertFalse(SpeechAdjustingCommands.isSpeechSetting(Setting.GRANULARITY_HEADINGS))
    assertFalse(SpeechAdjustingCommands.isSpeechSetting(Setting.CHANGE_BRIGHTNESS))
  }
}
