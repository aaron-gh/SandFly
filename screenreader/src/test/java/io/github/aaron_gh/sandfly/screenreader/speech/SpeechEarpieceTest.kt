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

package io.github.aaron_gh.sandfly.screenreader.speech

import android.content.Context
import android.content.SharedPreferences
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech.PREF_SPEECH_STREAM_KEY
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech.STREAM_VALUE_ACCESSIBILITY
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech.STREAM_VALUE_CALL
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech.STREAM_VALUE_MEDIA
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech.STREAM_VALUE_RING
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SpeechEarpieceTest {
  private lateinit var context: Context
  private lateinit var prefs: SharedPreferences

  @Before
  fun setUp() {
    context = RuntimeEnvironment.getApplication()
    prefs = SharedPreferencesUtils.getSharedPreferences(context)
    prefs.edit().clear().commit()
  }

  @Test
  fun switchesToTheEarpieceAndBackToTheVolumeChosenBefore() {
    prefs.edit().putString(PREF_SPEECH_STREAM_KEY, STREAM_VALUE_RING).commit()

    assertEquals(STREAM_VALUE_CALL, SpeechEarpiece.toggle(prefs))
    assertEquals(STREAM_VALUE_CALL, FailoverTextToSpeech.chosenSpeechStream(prefs))
    assertEquals(STREAM_VALUE_RING, SpeechEarpiece.toggle(prefs))
    assertEquals(STREAM_VALUE_RING, FailoverTextToSpeech.chosenSpeechStream(prefs))
    assertNull(prefs.getString(SpeechEarpiece.PREF_STREAM_BEFORE_EARPIECE, null))
  }

  @Test
  fun startsFromTheOldMediaSwitch() {
    // Before Volume control for speech, a switch chose the accessibility or the media volume.
    prefs.edit().putBoolean(FailoverTextToSpeech.PREF_USE_ACCESSIBILITY_STREAM_KEY, false).commit()

    assertEquals(STREAM_VALUE_CALL, SpeechEarpiece.toggle(prefs))
    assertEquals(STREAM_VALUE_MEDIA, SpeechEarpiece.toggle(prefs))
  }

  @Test
  fun fromTheEarpieceWithoutAnEarlierVolumeGoesToTheAccessibilityVolume() {
    prefs.edit().putString(PREF_SPEECH_STREAM_KEY, STREAM_VALUE_CALL).commit()

    assertEquals(STREAM_VALUE_ACCESSIBILITY, SpeechEarpiece.toggle(prefs))
  }

  @Test
  fun ignoresAnUnknownEarlierVolume() {
    prefs
      .edit()
      .putString(PREF_SPEECH_STREAM_KEY, STREAM_VALUE_CALL)
      .putString(SpeechEarpiece.PREF_STREAM_BEFORE_EARPIECE, "bogus")
      .commit()

    assertEquals(STREAM_VALUE_ACCESSIBILITY, SpeechEarpiece.toggle(prefs))
  }

  @Test
  fun namesTheVolumeAsTheSettingDoes() {
    assertEquals(
      context.getString(R.string.speech_stream_call),
      SpeechEarpiece.streamName(context, STREAM_VALUE_CALL),
    )
    assertEquals(
      context.getString(R.string.speech_stream_accessibility),
      SpeechEarpiece.streamName(context, STREAM_VALUE_ACCESSIBILITY),
    )
  }
}
