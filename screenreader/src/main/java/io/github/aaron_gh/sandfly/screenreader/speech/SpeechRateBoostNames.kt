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

import android.content.Context
import androidx.preference.ListPreference
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.output.SpeechRateBoost
import java.text.NumberFormat

/** The names of the [SpeechRateBoost] values, as shown and said. */
object SpeechRateBoostNames {
  /** "Off" for [SpeechRateBoost.OFF], otherwise the multiple, such as "1.5x". */
  @JvmStatic
  fun of(context: Context, value: String): String =
    if (value == SpeechRateBoost.OFF) {
      context.getString(R.string.value_off)
    } else {
      context.getString(
        R.string.template_speech_rate_boost,
        NumberFormat.getInstance().format(value.toDouble()),
      )
    }

  /** Lists the values in [list], whose setting is [SpeechRateBoost.key]. */
  @JvmStatic
  fun setUp(context: Context, list: ListPreference) {
    val values = SpeechRateBoost.VALUES
    list.entries = Array<CharSequence>(values.size) { of(context, values[it]) }
    list.entryValues = Array<CharSequence>(values.size) { values[it] }
    if (list.value !in SpeechRateBoost.VALUES) list.value = SpeechRateBoost.OFF
  }
}
