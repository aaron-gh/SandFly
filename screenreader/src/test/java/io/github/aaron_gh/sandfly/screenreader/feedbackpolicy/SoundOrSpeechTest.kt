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

package io.github.aaron_gh.sandfly.screenreader.feedbackpolicy

import io.github.aaron_gh.sandfly.screenreader.directtouch.FakeSharedPreferences
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

class SoundOrSpeechTest {

  @After
  fun resetPlayable() {
    SoundOrSpeech.setPlayable(null)
  }

  @Test
  fun aSoundThatDoesNotPlayIsSpoken() {
    val prefs = FakeSharedPreferences()
    prefs.edit().putString(SoundOrSpeech.SCREEN_OFF.key, SoundOrSpeech.SOUND).apply()
    assertFalse(SoundOrSpeech.SCREEN_OFF.speaks(prefs, 1))
    SoundOrSpeech.setPlayable { it != 1 }
    assertTrue(SoundOrSpeech.SCREEN_OFF.playsSound(prefs))
    assertTrue(SoundOrSpeech.SCREEN_OFF.speaks(prefs, 1))
    assertFalse(SoundOrSpeech.SCREEN_OFF.speaks(prefs, 2))
  }

  @Test
  fun offStaysOffWhenTheSoundDoesNotPlay() {
    SoundOrSpeech.setPlayable { false }
    assertFalse(SoundOrSpeech.modeSpeaks(SoundOrSpeech.OFF, 1))
    assertFalse(SoundOrSpeech.modePlaysSound(SoundOrSpeech.OFF))
    assertTrue(SoundOrSpeech.modeSpeaks(SoundOrSpeech.SPEECH, 1))
    assertFalse(SoundOrSpeech.modePlaysSound(SoundOrSpeech.SPEECH))
    assertTrue(SoundOrSpeech.modeSpeaks(SoundOrSpeech.SOUND, 1))
  }

  @Test
  fun soundAndSpeechPlaysTheSoundAndSpeaks() {
    val prefs = FakeSharedPreferences()
    val all = SoundOrSpeech.ALL + SoundOrSpeech.CHARGING + SoundOrSpeech.DRAG_AND_DROP
    for (setting in all) {
      prefs.edit().putString(setting.key, SoundOrSpeech.SOUND_AND_SPEECH).apply()
      assertEquals(setting.key, SoundOrSpeech.SOUND_AND_SPEECH, setting.read(prefs))
      assertTrue(setting.key, setting.playsSound(prefs))
      assertTrue(setting.key, setting.speaks(prefs, 1))
    }
    // Also when the sound doesn't play; the sound is still requested, for its vibration.
    SoundOrSpeech.setPlayable { false }
    assertTrue(SoundOrSpeech.SCREEN_OFF.playsSound(prefs))
    assertTrue(SoundOrSpeech.SCREEN_OFF.speaks(prefs, 1))
  }

  @Test
  fun playSoundSpeaksOnlyWhenTheSoundDoesNotPlay() {
    val prefs = FakeSharedPreferences()
    prefs.edit().putString(SoundOrSpeech.UNLOCKED.key, SoundOrSpeech.SOUND).apply()
    assertTrue(SoundOrSpeech.UNLOCKED.playsSound(prefs))
    assertFalse(SoundOrSpeech.UNLOCKED.speaks(prefs, 1))
    SoundOrSpeech.setPlayable { false }
    assertTrue(SoundOrSpeech.UNLOCKED.speaks(prefs, 1))
  }

  @Test
  fun theListValuesAreTheConstants() {
    // Unit tests run in the module directory.
    val arrays =
      DocumentBuilderFactory.newInstance()
        .newDocumentBuilder()
        .parse(File("src/main/res/values/donottranslate.xml"))
        .getElementsByTagName("string-array")
    val values = mutableListOf<String>()
    val entries = mutableListOf<String>()
    for (i in 0 until arrays.length) {
      val array = arrays.item(i) as Element
      val target =
        when (array.getAttribute("name")) {
          "pref_sound_or_speech_values" -> values
          "pref_sound_or_speech_entries" -> entries
          else -> continue
        }
      val items = array.getElementsByTagName("item")
      for (j in 0 until items.length) target += items.item(j).textContent.trim()
    }
    assertEquals(
      listOf(
        SoundOrSpeech.SOUND,
        SoundOrSpeech.SPEECH,
        SoundOrSpeech.SOUND_AND_SPEECH,
        SoundOrSpeech.OFF,
      ),
      values,
    )
    assertEquals(
      listOf(
        "@string/value_sound_or_speech_sound",
        "@string/value_sound_or_speech_speech",
        "@string/value_sound_or_speech_sound_and_speech",
        "@string/value_sound_or_speech_off",
      ),
      entries,
    )
  }

  @Test
  fun defaultsFollowTheOldSwitchDefaults() {
    val prefs = FakeSharedPreferences()
    assertEquals(SoundOrSpeech.OFF, SoundOrSpeech.FULL_CHARGE.read(prefs))
    assertEquals(SoundOrSpeech.SPEECH, SoundOrSpeech.KEYBOARD_SHOWN_HIDDEN.read(prefs))
    assertEquals(SoundOrSpeech.SPEECH, SoundOrSpeech.BROWSE_MODE.read(prefs))
    assertEquals(SoundOrSpeech.SPEECH, SoundOrSpeech.SCREEN_OFF.read(prefs))
    assertEquals(SoundOrSpeech.SPEECH, SoundOrSpeech.UNLOCKED.read(prefs))
  }

  @Test
  fun anOldSwitchOffKeepsWhatPlayed() {
    val prefs = FakeSharedPreferences()
    val edit = prefs.edit()
    SoundOrSpeech.ALL.forEach { edit.putBoolean(it.oldSwitch, false) }
    edit.apply()
    SoundOrSpeech.migrateAll(prefs)
    assertEquals(SoundOrSpeech.OFF, prefs.getString(SoundOrSpeech.FULL_CHARGE.key, null))
    for (setting in SoundOrSpeech.ALL - SoundOrSpeech.FULL_CHARGE) {
      assertEquals(setting.key, SoundOrSpeech.SOUND, prefs.getString(setting.key, null))
    }
  }

  @Test
  fun anOldSwitchOnBecomesSpeech() {
    val prefs = FakeSharedPreferences()
    prefs.edit().putBoolean(SoundOrSpeech.FULL_CHARGE.oldSwitch, true).apply()
    SoundOrSpeech.FULL_CHARGE.migrate(prefs)
    assertEquals(SoundOrSpeech.SPEECH, SoundOrSpeech.FULL_CHARGE.read(prefs))
  }

  @Test
  fun aListValueIsKeptUnlessForced() {
    val prefs = FakeSharedPreferences()
    prefs
      .edit()
      .putString(SoundOrSpeech.BROWSE_MODE.key, SoundOrSpeech.OFF)
      .putBoolean(SoundOrSpeech.BROWSE_MODE.oldSwitch, true)
      .apply()
    SoundOrSpeech.BROWSE_MODE.migrate(prefs)
    assertEquals(SoundOrSpeech.OFF, SoundOrSpeech.BROWSE_MODE.read(prefs))
    SoundOrSpeech.BROWSE_MODE.migrate(prefs, force = true)
    assertEquals(SoundOrSpeech.SPEECH, SoundOrSpeech.BROWSE_MODE.read(prefs))
  }

  @Test
  fun theSettingsScreensMatchTheKeysAndDefaults() {
    // Unit tests run in the module directory.
    val lists = mutableMapOf<String, String>()
    for (name in listOf("verbosity_preferences", "screen_announcement_preferences")) {
      val nodes =
        DocumentBuilderFactory.newInstance()
          .newDocumentBuilder()
          .parse(File("src/main/res/xml/$name.xml"))
          .getElementsByTagName(
            "io.github.aaron_gh.sandfly.material.preference.AccessibilitySuiteListPreference"
          )
      for (i in 0 until nodes.length) {
        val node = nodes.item(i) as Element
        if (node.getAttribute("android:entries") == "@array/pref_sound_or_speech_entries") {
          lists[node.getAttribute("android:key")] = node.getAttribute("android:defaultValue")
        }
      }
    }
    val prefs = FakeSharedPreferences()
    val all = SoundOrSpeech.ALL + SoundOrSpeech.CHARGING + SoundOrSpeech.DRAG_AND_DROP
    assertEquals(all.associate { it.key to it.read(prefs) }, lists)
  }

  @Test
  fun listsThatReplacedNoSwitchSpeakAsBeforeUntilSet() {
    val prefs = FakeSharedPreferences()
    for (setting in listOf(SoundOrSpeech.CHARGING, SoundOrSpeech.DRAG_AND_DROP)) {
      assertEquals(setting.key, SoundOrSpeech.SPEECH, setting.read(prefs))
      setting.migrate(prefs)
      assertFalse(setting.key, prefs.contains(setting.key))
      prefs.edit().putString(setting.key, SoundOrSpeech.SOUND).apply()
      assertTrue(setting.key, setting.playsSound(prefs))
      prefs.edit().putString(setting.key, SoundOrSpeech.OFF).apply()
      assertEquals(setting.key, SoundOrSpeech.OFF, setting.read(prefs))
    }
  }
}
