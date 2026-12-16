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

import android.media.AudioAttributes
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator

/**
 * The Vibration strength and Vibration type in use, for vibrations played outside
 * [FeedbackController]: theme vibrations and the braille keyboard.
 */
object VibrationSettings {
  @Volatile @JvmStatic var strength = 1f
  @Volatile @JvmStatic var type: String? = null

  /** A parser for [vibrator] with the current strength and type. */
  @JvmStatic
  fun parser(vibrator: Vibrator): HapticPatternParser =
    HapticPatternParser(vibrator).apply {
      setStrength(strength)
      setType(type)
    }

  /**
   * Plays [effect] with the accessibility vibration usage, so the system Touch feedback intensity
   * scales it after Vibration strength.
   */
  @JvmStatic
  fun vibrate(vibrator: Vibrator, effect: VibrationEffect) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      vibrator.vibrate(effect, VibrationAttributes.createForUsage(VibrationAttributes.USAGE_ACCESSIBILITY))
    } else {
      @Suppress("DEPRECATION") // The only overload with a usage before API 33.
      vibrator.vibrate(effect, AUDIO_ATTRIBUTES)
    }
  }

  /**
   * Plays [pattern], in the format [HapticPatternParser] reads, with the current strength and type.
   * Starting a vibration waits for the system, so it is done off the caller's thread, in order with
   * SandFly's other vibrations.
   */
  @JvmStatic
  fun playPattern(vibrator: Vibrator, pattern: IntArray) {
    FeedbackController.VIBRATION_EXECUTOR.execute {
      try {
        if (!vibrator.hasVibrator()) return@execute
        vibrate(vibrator, parser(vibrator).parse(pattern))
      } catch (e: Throwable) {
        // A pattern that the device refuses plays nothing.
      }
    }
  }

  private val AUDIO_ATTRIBUTES: AudioAttributes =
    AudioAttributes.Builder()
      .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
      .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
      .build()
}
