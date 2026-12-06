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

package io.github.aaron_gh.sandfly.screenreader.keyboardinput

import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * Which apps may take keys from SandFly. Every app that declares it or holds the permission may,
 * until the user turns it off.
 */
object KeyboardInputSettings {
  /** The apps the user turned off. */
  const val PREF_APPS_OFF = "pref_keyboard_input_apps_off"

  fun isAppEnabled(prefs: SharedPreferences, pkg: String): Boolean = pkg !in appsOff(prefs)

  fun setAppEnabled(prefs: SharedPreferences, pkg: String, enabled: Boolean) {
    val apps = appsOff(prefs)
    prefs.edit { putStringSet(PREF_APPS_OFF, if (enabled) apps - pkg else apps + pkg) }
  }

  // A copy: the set that SharedPreferences returns must not be changed.
  private fun appsOff(prefs: SharedPreferences): Set<String> =
    prefs.getStringSet(PREF_APPS_OFF, emptySet()).orEmpty().toSet()
}
