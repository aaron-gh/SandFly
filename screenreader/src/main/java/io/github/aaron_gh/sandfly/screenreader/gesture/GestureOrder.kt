/*
 * Copyright 2026 Backtalk contributors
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

package io.github.aaron_gh.sandfly.screenreader.gesture

import android.content.Context
import android.content.SharedPreferences
import androidx.annotation.StringRes
import io.github.aaron_gh.sandfly.screenreader.R

/**
 * The order of Gestures > Gesture order: which of the gesture profile in use, scripts, Gestures on
 * items and Gestures in apps decides the command of a gesture that more than one of them gives a
 * command. The Gestures screen comes after all of them.
 */
object GestureOrder {
  const val KEY = "pref_gesture_order"

  enum class Source(val token: String, @StringRes val title: Int) {
    PROFILE("profile", R.string.title_pref_gesture_profiles),
    SCRIPTS("scripts", R.string.title_pref_scripts),
    ITEMS("items", R.string.title_pref_item_gestures),
    APP("app", R.string.title_pref_app_gestures),
  }

  @JvmField val DEFAULT: List<Source> = Source.entries.toList()

  @Volatile private var order: List<Source> = DEFAULT

  @JvmStatic
  fun load(prefs: SharedPreferences) {
    order = parse(prefs.getString(KEY, null))
  }

  /** The sources in order, scripts included. */
  @JvmStatic fun order(): List<Source> = order

  /** Whether [source] comes before scripts. */
  @JvmStatic
  fun beforeScripts(source: Source): Boolean {
    val sources = order
    return sources.indexOf(source) < sources.indexOf(Source.SCRIPTS)
  }

  /**
   * The sources of the saved [value], in order. Unknown and repeated names are left out, and
   * sources it leaves out follow in the default order.
   */
  @JvmStatic
  fun parse(value: String?): List<Source> {
    val named =
      value
        .orEmpty()
        .split(',')
        .mapNotNull { token -> Source.entries.firstOrNull { it.token == token.trim() } }
        .distinct()
    return named + DEFAULT.filter { it !in named }
  }

  @JvmStatic fun value(sources: List<Source>): String = sources.joinToString(",") { it.token }

  @JvmStatic
  fun read(prefs: SharedPreferences): List<Source> = parse(prefs.getString(KEY, null))

  @JvmStatic
  fun summary(context: Context, prefs: SharedPreferences): String =
    read(prefs).joinToString(", ") { context.getString(it.title) }
}
