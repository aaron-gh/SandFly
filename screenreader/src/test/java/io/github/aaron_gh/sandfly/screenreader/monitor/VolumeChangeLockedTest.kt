/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.screenreader.monitor

import android.app.KeyguardManager
import android.content.Context
import android.media.AudioManager
import io.github.aaron_gh.sandfly.screenreader.R
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Speak volume changes while the screen is locked, when off, leaves out the announcement there. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class VolumeChangeLockedTest {
  private val context: Context = RuntimeEnvironment.getApplication()
  private val prefs = context.getSharedPreferences("volume_change_locked_test", Context.MODE_PRIVATE)
  private val feedback = VolumeChangeFeedback(context)

  private fun setUp(speakWhenLocked: Boolean, locked: Boolean) {
    prefs
      .edit()
      .putString(
        context.getString(R.string.pref_volume_change_feedback_key),
        context.getString(R.string.value_volume_change_feedback_spoken),
      )
      .putBoolean(context.getString(R.string.pref_volume_change_speech_locked_key), speakWhenLocked)
      .commit()
    feedback.reload(prefs)
    shadowOf(context.getSystemService(KeyguardManager::class.java)).setKeyguardLocked(locked)
  }

  private fun announced(): Boolean =
    feedback.onVolumeChanged(AudioManager.STREAM_MUSIC, 5, 4, /* phoneCallActive= */ false)

  @Test
  fun lockedScreenIsAnnouncedByDefault() {
    prefs.edit().clear().commit()
    feedback.reload(prefs)
    shadowOf(context.getSystemService(KeyguardManager::class.java)).setKeyguardLocked(true)
    assertTrue(announced())
  }

  @Test
  fun lockedScreenIsQuietWithTheSwitchOff() {
    setUp(speakWhenLocked = false, locked = true)
    assertFalse(announced())
  }

  @Test
  fun unlockedScreenIsAnnouncedWithTheSwitchOff() {
    setUp(speakWhenLocked = false, locked = false)
    assertTrue(announced())
  }

  @Test
  fun lockedScreenIsAnnouncedWithTheSwitchOn() {
    setUp(speakWhenLocked = true, locked = true)
    assertTrue(announced())
  }
}
