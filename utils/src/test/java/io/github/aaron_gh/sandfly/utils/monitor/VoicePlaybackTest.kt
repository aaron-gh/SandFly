/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils.monitor

import android.media.AudioAttributes
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Which players of other apps count as a voice message or other audio that isn't media. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class VoicePlaybackTest {
  private fun description(state: String) =
    "AudioPlaybackConfiguration piid:63 deviceIds:[2] type:android.media.MediaPlayer u/pid:10321/" +
      "5222 state:$state attr:AudioAttributes: usage=USAGE_VOICE_COMMUNICATION " +
      "content=CONTENT_TYPE_SPEECH flags=0x800 tags= bundle=null sessionId:1753 mutedBy:"

  @Test
  fun callAudioThatPlaysCounts() {
    assertTrue(
      AudioPlaybackMonitor.isVoicePlayback(
        AudioAttributes.USAGE_VOICE_COMMUNICATION,
        description("started"),
      )
    )
  }

  @Test
  fun audioWithNoUsageCounts() {
    assertTrue(
      AudioPlaybackMonitor.isVoicePlayback(AudioAttributes.USAGE_UNKNOWN, description("started"))
    )
  }

  @Test
  fun pausedOrIdlePlayersDontCount() {
    for (state in listOf("paused", "stopped", "idle", "released")) {
      assertFalse(
        state,
        AudioPlaybackMonitor.isVoicePlayback(
          AudioAttributes.USAGE_VOICE_COMMUNICATION,
          description(state),
        ),
      )
    }
  }

  @Test
  fun aPlayerWithNoStateInItsDescriptionCounts() {
    assertTrue(
      AudioPlaybackMonitor.isVoicePlayback(AudioAttributes.USAGE_VOICE_COMMUNICATION, "player")
    )
  }

  @Test
  fun accessibilityNotificationAndTouchSoundsDontCount() {
    for (usage in
      listOf(
        AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY,
        AudioAttributes.USAGE_ASSISTANCE_SONIFICATION,
        AudioAttributes.USAGE_NOTIFICATION,
        AudioAttributes.USAGE_NOTIFICATION_RINGTONE,
        AudioAttributes.USAGE_ALARM,
      )) {
      assertFalse(AudioPlaybackMonitor.isVoicePlayback(usage, description("started")))
    }
  }

  @Test
  fun mediaIsLeftToTheMediaCheck() {
    assertFalse(
      AudioPlaybackMonitor.isVoicePlayback(AudioAttributes.USAGE_MEDIA, description("started"))
    )
  }
}
