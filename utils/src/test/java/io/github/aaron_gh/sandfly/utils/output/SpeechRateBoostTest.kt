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
import android.content.SharedPreferences
import androidx.core.content.edit
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SpeechRateBoostTest {
  private lateinit var prefs: SharedPreferences

  @Before
  fun setUp() {
    prefs =
      RuntimeEnvironment.getApplication()
        .getSharedPreferences("SpeechRateBoostTest", Context.MODE_PRIVATE)
    prefs.edit(commit = true) { clear() }
  }

  @Test
  fun streamSpeedIsMultipliedUpToTheMost() {
    assertEquals(1f, SpeechRateBoost.streamSpeed(1f, 1f), 0f)
    assertEquals(2.5f, SpeechRateBoost.streamSpeed(1f, 2.5f), 0f)
    // On top of the speed-up of Google's newer voice model.
    assertEquals(3f, SpeechRateBoost.streamSpeed(1.5f, 2f), 0f)
    assertEquals(SpeechRateBoost.MAX_STREAM_SPEED, SpeechRateBoost.streamSpeed(2f, 6f), 0f)
  }

  @Test
  fun streamSpeedIsNeverSlowerThanWithoutTheBoost() {
    assertEquals(1.5f, SpeechRateBoost.streamSpeed(1.5f, 0.5f), 0f)
    assertEquals(1.5f, SpeechRateBoost.streamSpeed(1.5f, Float.NaN), 0f)
    assertEquals(1.5f, SpeechRateBoost.streamSpeed(1.5f, Float.POSITIVE_INFINITY), 0f)
    // Already past the most, which the player keeps to.
    assertEquals(7f, SpeechRateBoost.streamSpeed(7f, 2f), 0f)
  }

  @Test
  fun engineRateIsMultipliedUpToTheEnginesHighest() {
    assertEquals(150, SpeechRateBoost.engineRate(150, 1f, 400))
    assertEquals(300, SpeechRateBoost.engineRate(150, 2f, 400))
    assertEquals(188, SpeechRateBoost.engineRate(150, 1.25f, 400))
    assertEquals(400, SpeechRateBoost.engineRate(150, 6f, 400))
    assertEquals(600, SpeechRateBoost.engineRate(150, 6f, SpeechRateBoost.MAX_ENGINE_RATE))
  }

  @Test
  fun googlesEngineIsFastestAt400Percent() {
    assertEquals(400, SpeechRateBoost.maxEngineRate("com.google.android.tts"))
    assertEquals(SpeechRateBoost.MAX_ENGINE_RATE, SpeechRateBoost.maxEngineRate("com.example.tts"))
    assertEquals(SpeechRateBoost.MAX_ENGINE_RATE, SpeechRateBoost.maxEngineRate(null))
  }

  @Test
  fun engineRateIsNeverLowered() {
    assertEquals(500, SpeechRateBoost.engineRate(500, 2f, 400))
    assertEquals(150, SpeechRateBoost.engineRate(150, 0.5f, 400))
    assertEquals(150, SpeechRateBoost.engineRate(150, Float.NaN, 400))
  }

  @Test
  fun defaultAndProfilesHaveTheirOwnBoost() {
    assertEquals(SpeechRateBoost.PREF_KEY, SpeechRateBoost.key(""))
    assertEquals("pref_voice_profile_3_rateboost", SpeechRateBoost.key("3"))
    assertEquals(1f, SpeechRateBoost.boost(prefs, ""), 0f)
    prefs.edit(commit = true) {
      putString(SpeechRateBoost.PREF_KEY, "2.5")
      putString(SpeechRateBoost.key("3"), "1.5")
    }
    assertEquals(2.5f, SpeechRateBoost.boost(prefs, ""), 0f)
    assertEquals(1.5f, SpeechRateBoost.boost(prefs, "3"), 0f)
    assertEquals(1f, SpeechRateBoost.boost(prefs, "4"), 0f)
    // The voice in use is SandFly default until a profile is chosen.
    assertEquals(2.5f, SpeechRateBoost.activeBoost(prefs), 0f)
  }

  @Test
  fun damagedValuesAreOff() {
    for (damaged in listOf("7", "0.5", "x", "", "NaN")) {
      prefs.edit(commit = true) { putString(SpeechRateBoost.PREF_KEY, damaged) }
      assertEquals(damaged, SpeechRateBoost.OFF, SpeechRateBoost.value(prefs, ""))
    }
    prefs.edit(commit = true) { putInt(SpeechRateBoost.PREF_KEY, 2) }
    assertEquals(SpeechRateBoost.OFF, SpeechRateBoost.value(prefs, ""))
  }

  @Test
  fun stepGoesThroughTheValuesAndAround() {
    assertEquals("1.25", SpeechRateBoost.step(prefs, "", forward = true))
    assertEquals("1.25", SpeechRateBoost.value(prefs, ""))
    assertEquals(SpeechRateBoost.OFF, SpeechRateBoost.step(prefs, "", forward = false))
    assertEquals("6", SpeechRateBoost.step(prefs, "", forward = false))
    assertEquals(SpeechRateBoost.OFF, SpeechRateBoost.step(prefs, "", forward = true))
  }
}
