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

import android.content.SharedPreferences
import androidx.core.content.edit
import io.github.aaron_gh.sandfly.utils.ValueSteps
import kotlin.math.roundToInt

/**
 * The Speech rate boost setting: a multiple of the speech rate applied on top of the engine's own.
 * Low-latency speech is time-stretched by [LowLatencyAudio] at the same pitch; speech the engine
 * plays itself is sent at the engine rate times the boost, up to the engine's highest rate. Each
 * voice profile has its own, and SandFly default has [PREF_KEY].
 */
object SpeechRateBoost {
  /** SandFly default's boost. */
  const val PREF_KEY = "pref_speech_rate_boost"

  /** The value with no boost. */
  const val OFF = "1"

  /** The values that can be chosen, in order. */
  @JvmField
  val VALUES: List<String> = listOf(OFF, "1.25", "1.5", "2", "2.5", "3", "3.5", "4", "5", "6")

  /** The fastest low-latency speech is played, as a multiple of the engine's speed. */
  const val MAX_STREAM_SPEED = 6f

  /** The highest rate, as sent to the engine, of an engine with no lower limit known. */
  const val MAX_ENGINE_RATE = 600

  /** The rate, as sent to [engine], above which it speaks no faster. */
  @JvmStatic
  fun maxEngineRate(engine: String?): Int =
    if (engine == FailoverTextToSpeech.PACKAGE_GOOGLE_TTS) FailoverTextToSpeech.GOOGLE_MAX_RATE
    else MAX_ENGINE_RATE

  /** The setting that holds the boost of profile [profileId], or of SandFly default if empty. */
  @JvmStatic
  fun key(profileId: String): String =
    if (profileId.isEmpty()) PREF_KEY else VoiceProfiles.key(profileId, VoiceProfiles.RATE_BOOST)

  /** The value saved for [profileId], or [OFF] if it is missing or not one of [VALUES]. */
  @JvmStatic
  fun value(prefs: SharedPreferences, profileId: String): String {
    val saved =
      try {
        prefs.getString(key(profileId), OFF)
      } catch (e: ClassCastException) {
        null
      }
    return if (saved in VALUES) saved!! else OFF
  }

  /** The boost of [profileId], 1 for none. */
  @JvmStatic fun boost(prefs: SharedPreferences, profileId: String): Float = value(prefs, profileId).toFloat()

  /** The boost of the voice in use: the active profile's, or SandFly default's. */
  @JvmStatic
  fun activeBoost(prefs: SharedPreferences): Float = boost(prefs, VoiceProfiles.activeId(prefs))

  /** Saves the value after or before the one of [profileId] and returns it. */
  @JvmStatic
  fun step(prefs: SharedPreferences, profileId: String, forward: Boolean): String {
    val next = VALUES[ValueSteps.step(VALUES.indexOf(value(prefs, profileId)), VALUES.size, forward)]
    prefs.edit { putString(key(profileId), next) }
    return next
  }

  /**
   * The speed low-latency speech is played at, a multiple of the engine's: [speed], SandFly's own
   * change, times [boost], to at most [MAX_STREAM_SPEED] and never slower than [speed].
   */
  @JvmStatic
  fun streamSpeed(speed: Float, boost: Float): Float {
    if (!(boost > 1f) || !boost.isFinite()) return speed
    return maxOf(speed, minOf(speed * boost, MAX_STREAM_SPEED))
  }

  /**
   * The rate to send an engine that plays speech itself: [rate], as sent to the engine with 100 the
   * normal rate, times [boost], to at most [maxRate], the engine's highest. A rate already above
   * [maxRate] is kept.
   */
  @JvmStatic
  fun engineRate(rate: Int, boost: Float, maxRate: Int): Int {
    if (!(boost > 1f) || !boost.isFinite()) return rate
    return maxOf(rate, minOf((rate * boost).roundToInt(), maxRate))
  }
}
