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

package io.github.aaron_gh.sandfly.screenreader.commands

import android.content.Context
import androidx.annotation.StringRes
import androidx.preference.ListPreference
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySuiteListPreference
import io.github.aaron_gh.sandfly.screenreader.R

/**
 * Back tap sensitivity and Shake sensitivity, the settings of the Back tap and Shake categories of
 * the Gestures screen, as rows of the screens that assign those gestures elsewhere: gesture
 * profiles, Gestures in apps and Gestures on items. Each row changes the one setting, which applies
 * to every gesture profile, app and item.
 */
internal object AccelerometerSensitivityRows {

  /** The kinds of accelerometer gestures with a sensitivity setting. */
  enum class Kind {
    BACK_TAP,
    SHAKE,
  }

  /** The kind of gestures of the Gestures screen category [categoryKey], or null for others. */
  fun kindOfCategory(context: Context, categoryKey: String?): Kind? =
    when (categoryKey) {
      context.getString(R.string.pref_category_back_tap_key) -> Kind.BACK_TAP
      context.getString(R.string.pref_category_shake_key) -> Kind.SHAKE
      else -> null
    }

  /** The kinds of accelerometer gestures among [baseKeys], gesture keys without a set, in order. */
  fun kindsOfGestures(context: Context, baseKeys: Collection<String>): List<Kind> {
    val backTaps =
      setOf(
        context.getString(R.string.pref_shortcut_back_tap_double_key),
        context.getString(R.string.pref_shortcut_back_tap_triple_key),
        context.getString(R.string.pref_shortcut_back_tap_quadruple_key),
      )
    val shake = context.getString(R.string.pref_shortcut_shake_key)
    return listOfNotNull(
      Kind.BACK_TAP.takeIf { baseKeys.any { it in backTaps } },
      Kind.SHAKE.takeIf { shake in baseKeys },
    )
  }

  /** A row that shows and changes the sensitivity setting of [kind]. */
  fun row(context: Context, kind: Kind): ListPreference =
    when (kind) {
      Kind.BACK_TAP ->
        row(
          context,
          R.string.pref_back_tap_sensitivity_key,
          R.string.pref_back_tap_sensitivity_default,
          R.string.title_pref_back_tap_sensitivity,
        )
      Kind.SHAKE ->
        row(
          context,
          R.string.pref_shake_sensitivity_key,
          R.string.pref_shake_sensitivity_default,
          R.string.title_pref_shake_sensitivity,
        )
    }

  private fun row(
    context: Context,
    @StringRes key: Int,
    @StringRes default: Int,
    @StringRes title: Int,
  ): ListPreference =
    AccessibilitySuiteListPreference(context).apply {
      // The setting's own key, saved where the Gestures screen saves it.
      this.key = context.getString(key)
      setDefaultValue(context.getString(default))
      setTitle(title)
      dialogTitle = context.getString(title)
      setEntries(R.array.pref_back_tap_sensitivity_entries)
      setEntryValues(R.array.pref_back_tap_sensitivity_values)
      summary = "%s"
      isIconSpaceReserved = false
    }
}
