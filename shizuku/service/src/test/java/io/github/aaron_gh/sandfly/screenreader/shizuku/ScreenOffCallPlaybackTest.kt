/*
 * Copyright 2026 SandFly contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.aaron_gh.sandfly.screenreader.shizuku

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.AudioPlaybackConfiguration
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [26, 34], manifest = Config.NONE)
class ScreenOffCallPlaybackTest {
  private val audio = RuntimeEnvironment.getApplication().getSystemService(Context.AUDIO_SERVICE) as AudioManager

  private fun player(usage: Int, state: String): AudioPlaybackConfiguration {
    val attributes = AudioAttributes.Builder().setUsage(usage).build()
    shadowOf(audio).setActivePlaybackConfigurationsFor(listOf(attributes))
    val playback = audio.activePlaybackConfigurations.single()
    val playerState =
      ReflectionHelpers.getStaticField<Int>(AudioPlaybackConfiguration::class.java, "PLAYER_STATE_$state")
    ReflectionHelpers.setField(playback, "mPlayerState", playerState)
    return playback
  }

  @Test
  fun inactiveVoicePlayersAreNotCallsEvenWhileMediaPlays() {
    val media = player(AudioAttributes.USAGE_MEDIA, "STARTED")
    for (state in listOf("IDLE", "PAUSED", "STOPPED")) {
      val voice = player(AudioAttributes.USAGE_VOICE_COMMUNICATION, state)
      assertFalse(
        ScreenOffVolumeKeyCapture.isAppCall(
          listOf(voice, media),
          AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY,
          AudioManager.MODE_NORMAL,
        )
      )
    }
  }

  @Test
  fun activeVoicePlayerStillCountsAsCall() {
    val activeVoice = player(AudioAttributes.USAGE_VOICE_COMMUNICATION, "STARTED")
    val idleVoice = player(AudioAttributes.USAGE_VOICE_COMMUNICATION, "IDLE")
    assertTrue(
      ScreenOffVolumeKeyCapture.isAppCall(
        listOf(idleVoice, activeVoice),
        AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY,
        AudioManager.MODE_NORMAL,
      )
    )
  }

  @Test
  fun speechOnCallVolumeStillUsesCommunicationMode() {
    val activeVoice = player(AudioAttributes.USAGE_VOICE_COMMUNICATION, "STARTED")
    assertFalse(
      ScreenOffVolumeKeyCapture.isAppCall(
        listOf(activeVoice),
        AudioAttributes.USAGE_VOICE_COMMUNICATION,
        AudioManager.MODE_NORMAL,
      )
    )
    assertTrue(
      ScreenOffVolumeKeyCapture.isAppCall(
        emptyList(),
        AudioAttributes.USAGE_VOICE_COMMUNICATION,
        AudioManager.MODE_IN_COMMUNICATION,
      )
    )
  }
}
