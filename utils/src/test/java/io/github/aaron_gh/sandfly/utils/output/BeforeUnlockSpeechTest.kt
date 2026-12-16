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

package io.github.aaron_gh.sandfly.utils.output

import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BeforeUnlockSpeechTest {
  private val prefs =
    RuntimeEnvironment.getApplication()
      .getSharedPreferences("before_unlock", Context.MODE_PRIVATE)

  private val available = listOf("com.google.android.tts", "com.samsung.SMT")

  @Test
  fun usualSettingsApplyByDefault() {
    assertNull(BeforeUnlockSpeech.engine(prefs, true, available))
    assertEquals(1.5f, BeforeUnlockSpeech.rate(prefs, true, 1.5f), 0f)
    assertEquals(0.8f, BeforeUnlockSpeech.pitch(prefs, true, 0.8f), 0f)
    assertEquals(70, BeforeUnlockSpeech.volume(prefs, true, 70))
  }

  @Test
  fun settingsApplyBeforeFirstUnlock() {
    set("com.samsung.SMT", "250", "120", "60")
    assertEquals("com.samsung.SMT", BeforeUnlockSpeech.engine(prefs, true, available))
    assertEquals(2.5f, BeforeUnlockSpeech.rate(prefs, true, 1.5f), 0.0001f)
    assertEquals(1.2f, BeforeUnlockSpeech.pitch(prefs, true, 0.8f), 0.0001f)
    assertEquals(60, BeforeUnlockSpeech.volume(prefs, true, 70))
  }

  @Test
  fun usualSettingsApplyAfterFirstUnlock() {
    set("com.samsung.SMT", "250", "120", "60")
    assertNull(BeforeUnlockSpeech.engine(prefs, false, available))
    assertEquals(1.5f, BeforeUnlockSpeech.rate(prefs, false, 1.5f), 0f)
    assertEquals(0.8f, BeforeUnlockSpeech.pitch(prefs, false, 0.8f), 0f)
    assertEquals(70, BeforeUnlockSpeech.volume(prefs, false, 70))
  }

  @Test
  fun engineThatCantRunIsNotUsed() {
    set("com.vocalizer.tts", "", "", "")
    assertNull(BeforeUnlockSpeech.engine(prefs, true, available))
  }

  @Test
  fun valuesOutsideTheRangesAreLimitedAndOthersIgnored() {
    set("", "900", "5", "abc")
    assertEquals(6f, BeforeUnlockSpeech.rate(prefs, true, 1f), 0.0001f)
    assertEquals(0.2f, BeforeUnlockSpeech.pitch(prefs, true, 1f), 0.0001f)
    assertEquals(100, BeforeUnlockSpeech.volume(prefs, true, 100))
  }

  @Test
  fun volumeGoesDownTo1() {
    set("", "", "", "1")
    assertEquals(1, BeforeUnlockSpeech.volume(prefs, true, 100))
    set("", "", "", "0")
    assertEquals(1, BeforeUnlockSpeech.volume(prefs, true, 100))
    assertEquals(1, BeforeUnlockSpeech.VOLUMES[0])
  }

  private fun set(engine: String, rate: String, pitch: String, volume: String) {
    prefs
      .edit()
      .putString(BeforeUnlockSpeech.PREF_ENGINE, engine)
      .putString(BeforeUnlockSpeech.PREF_RATE, rate)
      .putString(BeforeUnlockSpeech.PREF_PITCH, pitch)
      .putString(BeforeUnlockSpeech.PREF_VOLUME, volume)
      .commit()
  }
}
