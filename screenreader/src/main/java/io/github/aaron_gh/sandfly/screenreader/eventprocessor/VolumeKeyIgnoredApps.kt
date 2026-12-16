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
import android.view.KeyEvent

/**
 * Volume keys > Ignore volume keys in apps: while one of these apps is in front, SandFly leaves
 * every volume key press and release to Android, as it does while Shortcut Menu is shown. For apps
 * that use the volume keys themselves, such as another screen reader. Touch lock and the resume key
 * of a paused SandFly are handled before this.
 */
class VolumeKeyIgnoredApps {
  /** The packages chosen, read once per preference change so each key event only looks them up. */
  @Volatile private var apps: Set<String> = emptySet()

  /** Whether the press of volume up, and its repeats and release, go to Android. */
  private var upPassed = false

  /** Whether the press of volume down, and its repeats and release, go to Android. */
  private var downPassed = false

  /** Reads the apps chosen from [prefs]. */
  fun reload(prefs: SharedPreferences) {
    apps = apps(prefs)
  }

  /**
   * Returns whether the key event of [keyCode] and [action] goes to Android untouched. A press,
   * [repeatCount] 0, goes to Android when [appShown], the package in front, is one of the apps
   * chosen; its repeats and its release go where it went, even if another app comes to the front
   * meanwhile. [appShown] is null while the key goes to SandFly in any app, such as while SandFly is
   * paused. Keys other than volume up and down never go to Android here.
   */
  fun passes(keyCode: Int, action: Int, repeatCount: Int, appShown: String?): Boolean {
    val up =
      when (keyCode) {
        KeyEvent.KEYCODE_VOLUME_UP -> true
        KeyEvent.KEYCODE_VOLUME_DOWN -> false
        else -> return false
      }
    val passed = if (up) upPassed else downPassed
    return when {
      action == KeyEvent.ACTION_DOWN && repeatCount == 0 -> {
        val pass = appShown != null && appShown in apps
        setPassed(up, pass)
        pass
      }
      action == KeyEvent.ACTION_UP -> {
        setPassed(up, false)
        passed
      }
      else -> passed
    }
  }

  private fun setPassed(up: Boolean, passed: Boolean) {
    if (up) upPassed = passed else downPassed = passed
  }

  companion object {
    const val PREF_APPS = "pref_volume_keys_ignored_apps"

    @JvmStatic
    fun isOn(prefs: SharedPreferences, pkg: CharSequence?): Boolean =
      pkg != null && pkg.toString() in apps(prefs)

    fun setOn(prefs: SharedPreferences, pkg: String, on: Boolean) {
      val apps = apps(prefs)
      prefs.edit().putStringSet(PREF_APPS, if (on) apps + pkg else apps - pkg).apply()
    }

    // A copy: the set that SharedPreferences returns must not be changed.
    private fun apps(prefs: SharedPreferences): Set<String> =
      prefs.getStringSet(PREF_APPS, emptySet()).orEmpty().toSet()
  }
}
