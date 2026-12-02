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

package com.google.android.accessibility.talkback.recognition

/** When the torch of the rear camera is on in Live recognition. */
internal object LiveTorch {
  /** Turn on the torch when dark: the torch follows the light sensor while the camera runs. */
  const val AUTO_PREF = "pref_live_recognition_torch"

  /** The light sensor reading, in lux, below which it is dark, as in Take picture and describe. */
  const val DARK_LUX = 10f

  /** The reading, in lux, from which it is no longer dark once it was. */
  const val BRIGHT_LUX = 50f

  /**
   * Whether it is dark at a reading of [lux], when it was [dark] before: dark below [DARK_LUX],
   * and once dark, until the reading reaches [BRIGHT_LUX].
   */
  fun isDark(lux: Float, dark: Boolean): Boolean = lux < if (dark) BRIGHT_LUX else DARK_LUX

  /**
   * Whether the torch can turn on by itself with the [enabled] modes: not with Light level or
   * Light level tone, which measure the light that the torch adds.
   */
  fun allowsAuto(enabled: Set<RecognitionMode>): Boolean =
    RecognitionMode.LIGHT !in enabled && RecognitionMode.LIGHT_TONE !in enabled

  /**
   * Whether the torch is on: as the user set it by hand ([manual]), otherwise when it turns on by
   * itself ([auto]) and it is [dark].
   */
  fun isLit(manual: Boolean?, auto: Boolean, dark: Boolean): Boolean = manual ?: (auto && dark)
}
