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

package io.github.aaron_gh.sandfly.screenreader.keyboard

import android.content.SharedPreferences

/**
 * The apps that get the press and release of Ctrl on a physical keyboard. Elsewhere SandFly keeps
 * Ctrl from apps, so that Ctrl alone only pauses speech and apps such as YouTube don't show their
 * keyboard shortcuts. Remote desktop apps and Linux sessions need Ctrl itself.
 */
object CtrlToApps {
  const val PREF_APPS = "pref_ctrl_to_apps"

  @JvmStatic
  fun isOn(prefs: SharedPreferences, pkg: CharSequence?): Boolean =
    pkg != null && pkg.toString() in apps(prefs)

  fun setOn(prefs: SharedPreferences, pkg: String, on: Boolean) {
    val apps = apps(prefs)
    prefs.edit().putStringSet(PREF_APPS, if (on) apps + pkg else apps - pkg).apply()
  }

  /** Turns the setting on or off for [pkg]. Returns whether it is now on. */
  @JvmStatic
  fun toggle(prefs: SharedPreferences, pkg: String): Boolean {
    val on = !isOn(prefs, pkg)
    setOn(prefs, pkg, on)
    return on
  }

  // A copy: the set that SharedPreferences returns must not be changed.
  private fun apps(prefs: SharedPreferences): Set<String> =
    prefs.getStringSet(PREF_APPS, emptySet()).orEmpty().toSet()
}
