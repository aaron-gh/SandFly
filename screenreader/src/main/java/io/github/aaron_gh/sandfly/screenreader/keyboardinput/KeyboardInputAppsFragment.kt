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

import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.preference.CheckBoxPreference
import androidx.preference.Preference
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.directtouch.AppEntry
import io.github.aaron_gh.sandfly.screenreader.directtouch.DirectTouchApps
import io.github.aaron_gh.sandfly.screenreader.preference.base.SandFlyBaseFragment
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import java.util.concurrent.Executors

/** The apps that ask to take keys from SandFly, with a check box each, for Keyboard input to apps. */
class KeyboardInputAppsFragment : SandFlyBaseFragment() {
  private lateinit var prefs: SharedPreferences

  public override fun getTitle(): CharSequence = getText(R.string.title_pref_keyboard_input_apps)

  override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
    val context = requireContext()
    prefs = SharedPreferencesUtils.getSharedPreferences(context)
    preferenceScreen = preferenceManager.createPreferenceScreen(context)
    loadApps(context)
  }

  /** Lists the apps on a background thread, because reading every app's meta-data is slow. */
  private fun loadApps(context: Context) {
    val appContext = context.applicationContext
    executor.execute {
      val pm = appContext.packageManager
      val entries =
        KeyboardInputApps.packages(appContext)
          .filter { it != appContext.packageName }
          .map { pkg -> AppEntry(pkg, label(pm, pkg), KeyboardInputSettings.isAppEnabled(prefs, pkg)) }
      val sorted = DirectTouchApps.sort(entries)
      view?.post {
        if (!isAdded) {
          return@post
        }
        val screen = preferenceScreen ?: return@post
        screen.removeAll()
        if (sorted.isEmpty()) {
          screen.addPreference(
            Preference(requireContext()).apply {
              isPersistent = false
              isSelectable = false
              title = getText(R.string.keyboard_input_apps_none)
            }
          )
          return@post
        }
        sorted.forEachIndexed { index, entry ->
          screen.addPreference(appPreference(requireContext(), entry).apply { order = index })
        }
      }
    }
  }

  private fun label(pm: PackageManager, pkg: String): String =
    try {
      pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString()
    } catch (_: PackageManager.NameNotFoundException) {
      pkg
    }

  private fun appPreference(context: Context, entry: AppEntry) =
    CheckBoxPreference(context).apply {
      key = entry.packageName
      isPersistent = false
      layoutResource = R.layout.listitem_2texts
      title = entry.label
      isChecked = entry.enabled
      setOnPreferenceChangeListener { _, newValue ->
        KeyboardInputSettings.setAppEnabled(prefs, entry.packageName, newValue as Boolean)
        true
      }
    }

  private companion object {
    val executor = Executors.newSingleThreadExecutor()
  }
}
