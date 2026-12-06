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

package io.github.aaron_gh.sandfly.screenreader.focusmanagement

import android.content.SharedPreferences
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils

/**
 * Focus text inside items separately: [OFF], [NOT_IN_LABEL] or [ALWAYS]. It replaced the on/off
 * switch [OLD_SWITCH], whose on is [ALWAYS].
 */
object TextInsideItemsSetting {
  /** The list. */
  const val KEY = "pref_focus_text_inside_items_choice"
  const val OLD_SWITCH = "pref_focus_text_inside_items"
  const val OFF = "off"
  const val NOT_IN_LABEL = "not_in_label"
  const val ALWAYS = "always"

  /** The choices in the order the command goes through them. */
  private val CHOICES = listOf(OFF, NOT_IN_LABEL, ALWAYS)

  /** The choice, one of [OFF], [NOT_IN_LABEL] and [ALWAYS]. */
  @JvmStatic
  fun read(prefs: SharedPreferences): String =
    prefs.getString(KEY, null)?.takeIf { it in CHOICES }
      ?: oldValue(prefs.getBoolean(OLD_SWITCH, false))

  /** The choice after [choice], for the command that goes through them. */
  @JvmStatic
  fun next(choice: String): String = CHOICES[(CHOICES.indexOf(choice) + 1) % CHOICES.size]

  /** [choice] as [AccessibilityNodeInfoUtils] takes it. */
  @JvmStatic
  @AccessibilityNodeInfoUtils.FocusTextInsideItems
  fun toNodeChoice(choice: String): Int =
    when (choice) {
      ALWAYS -> AccessibilityNodeInfoUtils.FOCUS_TEXT_INSIDE_ITEMS_ALWAYS
      NOT_IN_LABEL -> AccessibilityNodeInfoUtils.FOCUS_TEXT_INSIDE_ITEMS_NOT_IN_LABEL
      else -> AccessibilityNodeInfoUtils.FOCUS_TEXT_INSIDE_ITEMS_OFF
    }

  /**
   * Gives the list the old switch's matching value, unless the list has a value or [force], as
   * after importing a file that holds the old switch.
   */
  @JvmStatic
  @JvmOverloads
  fun migrate(prefs: SharedPreferences, force: Boolean = false) {
    if (!prefs.contains(OLD_SWITCH) || (!force && prefs.contains(KEY))) return
    prefs.edit().putString(KEY, oldValue(prefs.getBoolean(OLD_SWITCH, false))).apply()
  }

  /** The list's value for the old switch [on]. */
  @JvmStatic fun oldValue(on: Boolean): String = if (on) ALWAYS else OFF
}
