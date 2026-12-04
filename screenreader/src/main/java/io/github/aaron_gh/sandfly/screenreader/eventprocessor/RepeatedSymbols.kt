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

package io.github.aaron_gh.sandfly.screenreader.eventprocessor

import android.content.SharedPreferences

/**
 * Count repeated symbols: how many times a symbol must repeat for speech to say the number, or
 * [OFF]. It replaced the on/off switch [OLD_SWITCH], whose on is [DEFAULT].
 */
object RepeatedSymbols {
  /** The list, whose values are numbers saved as strings. */
  const val KEY = "pref_repeated_symbols_count"
  const val OLD_SWITCH = "pref_collapse_repeated_symbols"
  const val OFF = 0
  const val DEFAULT = 4
  private val VALUES = setOf(OFF, 2, 3, 4, 5)

  /** The number of repeats that are counted, or [OFF]. */
  @JvmStatic
  fun read(prefs: SharedPreferences): Int =
    prefs.getString(KEY, null)?.toIntOrNull()?.takeIf { it in VALUES }
      ?: if (prefs.getBoolean(OLD_SWITCH, true)) DEFAULT else OFF

  /**
   * Gives the list the old switch's matching value, unless the list has a value or [force], as
   * after importing a file that holds the old switch.
   */
  @JvmStatic
  @JvmOverloads
  fun migrate(prefs: SharedPreferences, force: Boolean = false) {
    if (!prefs.contains(OLD_SWITCH) || (!force && prefs.contains(KEY))) return
    prefs.edit().putString(KEY, oldValue(prefs.getBoolean(OLD_SWITCH, true))).apply()
  }

  /** The list's value for the old switch [on]. */
  @JvmStatic fun oldValue(on: Boolean): String = (if (on) DEFAULT else OFF).toString()
}
