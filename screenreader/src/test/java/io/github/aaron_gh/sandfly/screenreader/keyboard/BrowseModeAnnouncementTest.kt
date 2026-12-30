/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.screenreader.keyboard

import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.feedbackpolicy.SoundOrSpeech
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class BrowseModeAnnouncementTest {
  private val context get() = RuntimeEnvironment.getApplication()

  @After
  fun resetPlayable() {
    SoundOrSpeech.setPlayable(null)
  }

  private fun feedback() =
    KeyComboManager.browseModeFeedback(
        context,
        R.raw.browse_mode_off_v4_2,
        context.getString(R.string.browse_mode_off_hint),
        SpeakOptions.create(),
      )
      .build()

  private fun setAnnouncement(value: String) {
    SharedPreferencesUtils.getSharedPreferences(context)
      .edit()
      .putString(SoundOrSpeech.BROWSE_MODE.key, value)
      .commit()
  }

  @Test
  fun spokenWithoutTheSoundByDefault() {
    val part = feedback()
    assertEquals("Browse mode off", part.speech()?.text().toString())
    assertNull(part.sound())
  }

  @Test
  fun soundPlaysWithoutSpeech() {
    setAnnouncement(SoundOrSpeech.SOUND)
    val part = feedback()
    assertNull(part.speech())
    assertEquals(R.raw.browse_mode_off_v4_2, part.sound()?.resourceId())
  }

  @Test
  fun soundAndSpeechPlaysTheSoundAndSpeaks() {
    setAnnouncement(SoundOrSpeech.SOUND_AND_SPEECH)
    val part = feedback()
    assertEquals("Browse mode off", part.speech()?.text().toString())
    assertEquals(R.raw.browse_mode_off_v4_2, part.sound()?.resourceId())
  }

  @Test
  fun soundAndSpeechSpeaksOnceWhenTheSoundDoesNotPlay() {
    setAnnouncement(SoundOrSpeech.SOUND_AND_SPEECH)
    SoundOrSpeech.setPlayable { it != R.raw.browse_mode_off_v4_2 }
    val part = feedback()
    assertEquals("Browse mode off", part.speech()?.text().toString())
    assertEquals(R.raw.browse_mode_off_v4_2, part.sound()?.resourceId())
  }

  @Test
  fun offPlaysNothing() {
    setAnnouncement(SoundOrSpeech.OFF)
    val part = feedback()
    assertNull(part.speech())
    assertNull(part.sound())
  }

  @Test
  fun theOldSwitchOffKeepsTheSound() {
    SharedPreferencesUtils.getSharedPreferences(context)
      .edit()
      .putBoolean(SoundOrSpeech.BROWSE_MODE.oldSwitch, false)
      .commit()
    val part = feedback()
    assertNull(part.speech())
    assertNotNull(part.sound())
  }

  @Test
  fun aSoundThatDoesNotPlayIsAlsoSpoken() {
    setAnnouncement(SoundOrSpeech.SOUND)
    SoundOrSpeech.setPlayable { it != R.raw.browse_mode_off_v4_2 }
    val part = feedback()
    assertEquals("Browse mode off", part.speech()?.text().toString())
    assertEquals(R.raw.browse_mode_off_v4_2, part.sound()?.resourceId())
  }
}
