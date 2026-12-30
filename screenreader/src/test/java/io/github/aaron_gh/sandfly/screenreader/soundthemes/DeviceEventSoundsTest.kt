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

package io.github.aaron_gh.sandfly.screenreader.soundthemes

import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.directtouch.FakeSharedPreferences
import io.github.aaron_gh.sandfly.screenreader.individualfeedback.IndividualFeedbackSettings
import io.github.aaron_gh.sandfly.screenreader.individualfeedback.SoundVibrations
import java.io.File
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Reports #1103, #1194 and #1215: sounds for password and required fields, device events and
 * dismissed notifications, and the Window change sound left out for a theme's dialog sound.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DeviceEventSoundsTest {
  private val played = ArrayList<Int>()

  @After
  fun tearDown() {
    EventSounds.update(emptyMap(), soundFeedbackOn = true)
    EventSounds.setPlayer(null)
    EventSounds.setSoundPlayer(null)
  }

  private fun field(): AccessibilityNodeInfoCompat =
    AccessibilityNodeInfoCompat.wrap(AccessibilityNodeInfo()).apply {
      className = "android.widget.EditText"
      isEditable = true
    }

  @Test
  fun aPasswordFieldPlaysThePasswordFieldSound() {
    val node = field().apply { isPassword = true }
    assertEquals(listOf(R.raw.password_field), EventSounds.fieldSounds(node))
  }

  @Test
  fun aRequiredFieldPlaysTheRequiredFieldSound() {
    val node = field().apply { isFieldRequired = true }
    assertEquals(listOf(R.raw.required_field), EventSounds.fieldSounds(node))
  }

  @Test
  fun aRequiredPasswordFieldPlaysBoth() {
    val node =
      field().apply {
        isPassword = true
        isFieldRequired = true
      }
    assertEquals(listOf(R.raw.password_field, R.raw.required_field), EventSounds.fieldSounds(node))
  }

  @Test
  fun anOrdinaryFieldPlaysNoFieldSound() {
    assertTrue(EventSounds.fieldSounds(field()).isEmpty())
  }

  @Test
  fun theNewSoundsHaveFilesSwitchesAndThemeNames() {
    val keys =
      listOf(
        "password_field",
        "required_field",
        "progress_changed",
        "drag_started",
        "drag_dropped",
        "drag_cancelled",
        "notification_removed",
        "notifications_cleared",
        "charging_started",
        "charging_stopped",
        "battery_low",
        "quick_tasks_ended",
        "control_progress_bar",
      )
    for (key in keys) {
      assertTrue(key, IndividualFeedbackSettings.SOUNDS.any { it.key == key })
      assertTrue(key, IndividualFeedbackSettings.VIBRATIONS.any { it.key == "${key}_pattern" })
      assertTrue(key, key in SoundThemes.SOUND_KEYS)
      assertTrue(key, File("src/main/res/raw/$key.wav").isFile)
      assertEquals(key, "${key}_pattern", SoundVibrations.switchOf(key))
    }
    // Only the control sound has a vibration of SandFly's own, as every control sound does.
    for (key in keys - "control_progress_bar") {
      assertTrue(key, "${key}_pattern" in SoundVibrations.THEME_ONLY_PATTERNS)
    }
    assertFalse("control_progress_bar_pattern" in SoundVibrations.THEME_ONLY_PATTERNS)
  }

  @Test
  fun theProgressSoundIsTheScrollToneSoNothingChangesUntilItIsReplaced() {
    assertTrue(
      File("src/main/res/raw/progress_changed.wav")
        .readBytes()
        .contentEquals(File("src/main/res/raw/scroll_tone.wav").readBytes())
    )
  }

  @Test
  fun aDialogSoundJustBeforeTheWindowChangeBelongsToIt() {
    // The window change started at 1000, the dialog sound played at 1010, announced at 1600.
    assertTrue(EventSounds.isWindowSoundOf(1_010, 1_000, 1_600))
    // A pop-up window added a little before the first window event.
    assertTrue(EventSounds.isWindowSoundOf(900, 1_000, 1_600))
    // Without a known start, by the time since the sound alone.
    assertTrue(EventSounds.isWindowSoundOf(1_000, 0, 2_500))
  }

  @Test
  fun anOlderDialogSoundBelongsToAnotherWindowChange() {
    assertFalse(EventSounds.isWindowSoundOf(0, 1_000, 1_600))
    // Long before the change started.
    assertFalse(EventSounds.isWindowSoundOf(500, 1_000, 1_600))
    // Too long before the announcement.
    assertFalse(EventSounds.isWindowSoundOf(1_000, 0, 3_500))
    // After it.
    assertFalse(EventSounds.isWindowSoundOf(1_700, 1_000, 1_600))
  }

  @Test
  fun theWindowSoundStaysUnlessTheSwitchIsOnAndADialogSoundPlayed() {
    val prefs = FakeSharedPreferences()
    EventSounds.update(mapOf("dialog_opened" to "/theme/dialog.ogg"), soundFeedbackOn = true)
    EventSounds.setPlayer { played += it }
    val start = SystemClock.uptimeMillis()
    // Off by default.
    EventSounds.playWindowSound(R.id.dialog_opened)
    assertEquals(listOf(R.id.dialog_opened), played)
    assertFalse(EventSounds.replacesWindowSound(prefs, start, SystemClock.uptimeMillis()))
    prefs.edit().putBoolean(EventSounds.PREF_REPLACE_WINDOW_SOUND, true).apply()
    assertTrue(EventSounds.replacesWindowSound(prefs, start, SystemClock.uptimeMillis()))
  }

  @Test
  fun aDialogSoundWithoutAFileIsNotNoted() {
    val prefs = FakeSharedPreferences()
    prefs.edit().putBoolean(EventSounds.PREF_REPLACE_WINDOW_SOUND, true).apply()
    EventSounds.setPlayer { played += it }
    // A clock far ahead of any sound noted by another test.
    val now = SystemClock.uptimeMillis() + 60_000
    EventSounds.playWindowSound(R.id.popup_opened)
    assertTrue(played.isEmpty())
    assertFalse(EventSounds.replacesWindowSound(prefs, now - 100, now))
  }

  @Test
  fun deviceEventSoundsPlayThroughTheSoundPlayer() {
    EventSounds.playSound(R.raw.battery_low)
    assertTrue(played.isEmpty())
    EventSounds.setSoundPlayer { played += it }
    EventSounds.playSound(R.raw.battery_low)
    assertEquals(listOf(R.raw.battery_low), played)
  }
}
