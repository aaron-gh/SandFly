/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.screenreader.keyboard

import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class BrowseModeAnnouncementTest {
  private val context get() = RuntimeEnvironment.getApplication()

  private fun feedback() =
    KeyComboManager.browseModeFeedback(
        context,
        R.raw.browse_mode_off_v4_2,
        context.getString(R.string.browse_mode_off_hint),
        SpeakOptions.create(),
      )
      .build()

  private fun setAnnounce(on: Boolean) {
    SharedPreferencesUtils.getSharedPreferences(context)
      .edit()
      .putBoolean(context.getString(R.string.pref_announce_browse_mode_key), on)
      .commit()
  }

  @Test
  fun announcedByDefault() {
    val part = feedback()
    assertEquals("Browse mode off", part.speech()?.text().toString())
    assertEquals(R.raw.browse_mode_off_v4_2, part.sound()?.resourceId())
  }

  @Test
  fun offKeepsOnlyTheSound() {
    setAnnounce(false)
    val part = feedback()
    assertNull(part.speech())
    assertNotNull(part.sound())
    assertEquals(R.raw.browse_mode_off_v4_2, part.sound()?.resourceId())
  }

  @Test
  fun onAgainAnnounces() {
    setAnnounce(false)
    setAnnounce(true)
    assertNotNull(feedback().speech())
  }
}
