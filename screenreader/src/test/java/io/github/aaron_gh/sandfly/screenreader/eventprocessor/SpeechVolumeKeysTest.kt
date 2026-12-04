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

import android.media.AudioManager
import android.view.KeyEvent
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SpeechVolumeKeysTest {
  private val context = RuntimeEnvironment.getApplication()
  private val audio = context.getSystemService(AudioManager::class.java)
  private val stream = FailoverTextToSpeech.getSpeechAudioStream(context)
  private val keys = SpeechVolumeKeys(context).apply { enabled = true }

  private fun press(now: Long, speaking: Boolean): Boolean {
    keys.onVolumeKeyDown(now) { speaking }
    val down = keys.onKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_VOLUME_DOWN))
    // The release goes where the press went.
    assertEquals(
      down,
      keys.onKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_VOLUME_DOWN)),
    )
    return down
  }

  @Test
  fun aPressWhileSpeakingChangesTheSpeechVolume() {
    audio.setStreamVolume(stream, 5, 0)
    assertTrue(press(10_000, speaking = true))
    assertEquals(4, audio.getStreamVolume(stream))
  }

  @Test
  fun aPressInSilenceGoesToAndroid() {
    audio.setStreamVolume(stream, 5, 0)
    assertFalse(press(10_000, speaking = false))
    assertEquals(5, audio.getStreamVolume(stream))
  }

  @Test
  fun aSeriesOfPressesKeepsItsVolume() {
    assertTrue(press(10_000, speaking = true))
    assertTrue(press(10_900, speaking = false))
    assertTrue(press(11_800, speaking = false))
    assertFalse(press(12_800, speaking = false))
    assertFalse(press(13_700, speaking = true))
    assertTrue(press(14_700, speaking = true))
  }

  @Test
  fun offItTakesNoPress() {
    keys.enabled = false
    assertFalse(press(10_000, speaking = true))
  }
}
