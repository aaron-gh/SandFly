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

package io.github.aaron_gh.sandfly.screenreader.speech

import android.content.SharedPreferences

/**
 * Speech > Spelling speech rate: the rate of Spell last spoken phrase and Spell the password field,
 * as a percentage of the speech rate.
 */
object SpellingRate {

  const val KEY = "pref_spelling_rate"

  /** The percentages that can be chosen. */
  @JvmField val PERCENTS = intArrayOf(25, 50, 60, 70, 80, 90, 100, 125, 150, 200)

  /** The percentage used before one is chosen, and for a damaged setting: the speech rate. */
  const val PERCENT_DEFAULT = 100

  /** Returns the multiple of the speech rate to spell at, such as 0.5 for 50%. */
  @JvmStatic
  fun rateMultiple(prefs: SharedPreferences): Float = rateMultiple(prefs.getString(KEY, null))

  /** Returns the multiple of the speech rate for the percentage saved as [percent]. */
  @JvmStatic
  fun rateMultiple(percent: String?): Float {
    val value = percent?.trim()?.toIntOrNull()?.takeIf { it in PERCENTS } ?: PERCENT_DEFAULT
    return value / 100f
  }
}
