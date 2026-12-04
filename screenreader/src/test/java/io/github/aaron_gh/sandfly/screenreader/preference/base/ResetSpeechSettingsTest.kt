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

import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.directtouch.FakeSharedPreferences
import io.github.aaron_gh.sandfly.utils.output.VoiceProfiles
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ResetSpeechSettingsTest {
  @Test
  fun resetKeepsVoiceProfilesAndTheEngine() {
    val context = RuntimeEnvironment.getApplication()
    val prefs = FakeSharedPreferences()
    val profileRate = VoiceProfiles.key("1", VoiceProfiles.RATE)
    prefs
      .edit()
      .putString(context.getString(R.string.pref_speech_rate_key), "2.0")
      .putString(context.getString(R.string.pref_speech_pitch_key), "0.5")
      .putString(context.getString(R.string.pref_speech_volume_key), "40")
      .putString(context.getString(R.string.pref_tts_engine_key), "engine")
      .putString(VoiceProfiles.PREF_ACTIVE, "1")
      .putString(profileRate, "3.0")
      .apply()
    TextToSpeechSettingsFragment.resetSpeechSettings(context, prefs)
    for (key in
      listOf(R.string.pref_speech_rate_key, R.string.pref_speech_pitch_key, R.string.pref_speech_volume_key)) {
      assertFalse(prefs.contains(context.getString(key)))
    }
    assertEquals("", prefs.getString(VoiceProfiles.PREF_ACTIVE, null))
    assertEquals("3.0", prefs.getString(profileRate, null))
    assertEquals("engine", prefs.getString(context.getString(R.string.pref_tts_engine_key), null))
  }
}
