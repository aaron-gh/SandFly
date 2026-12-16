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

import android.os.Bundle
import androidx.preference.Preference
import androidx.preference.PreferenceGroup
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySuitePreferenceCategory
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureProfiles
import io.github.aaron_gh.sandfly.screenreader.gesture.QuickTasks
import io.github.aaron_gh.sandfly.screenreader.notifications.NotificationCodeFragment
import io.github.aaron_gh.sandfly.screenreader.preference.base.GestureListPreference

/**
 * Gestures > Quick Tasks: the command each gesture runs while Quick Tasks are on, in the categories
 * of the Gestures screen, with the two-finger swipes and 2 finger angle gestures also while
 * two-finger swipes scroll in the app. A gesture that isn't one of them ends Quick Tasks and runs
 * its own command.
 */
class QuickTasksFragment : NotificationCodeFragment(R.string.shortcut_quick_tasks) {

  // The gestures that can be assigned, named, grouped and in order as on the Gestures screen.
  private var categories: List<CommandBindings.GestureCategory> = emptyList()

  override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
    preferenceManager.setStorageDeviceProtected()
    // Read from the Gestures screen, which the screen built in code then replaces.
    categories = readQuickTaskCategories(this)
    super.onCreatePreferences(savedInstanceState, rootKey)
  }

  override fun build(screen: PreferenceGroup) {
    // Opens the row of the gesture performed.
    screen.action(getString(R.string.command_perform_gesture)) {
      PerformGesture.chooseRow(this) { QuickTasks.rowGestureKey(it.key) }
    }.isEnabled = PerformGesture.isAvailable()
    screen.action(getString(R.string.title_pref_reset_quick_tasks)) {
      confirm(getString(R.string.quick_tasks_reset_confirm), R.string.reset_button_in_reset_gesture_settings_confirm_dialog) {
        QuickTasks.reset(prefs)
        rebuild()
      }
    }
    for (category in categories) {
      addCategory(screen, category)
    }
    collapseCategories(screen)
  }

  private fun addCategory(parent: PreferenceGroup, category: CommandBindings.GestureCategory) {
    val context = requireContext()
    val group = AccessibilitySuitePreferenceCategory(context)
    // The Gestures screen's key, which keeps whether it is expanded.
    group.key = category.key
    group.title = category.title
    parent.addPreference(group)
    for (slot in category.gestures) {
      GestureListPreference(context, QuickTasks.rowKey(slot.baseKey), slot.name, GestureProfiles.DEFAULT_VALUE).also {
        it.isPersistent = false
        it.isIconSpaceReserved = false
        group.addPreference(it)
      }
    }
    for (subcategory in category.subcategories) {
      addCategory(group, subcategory)
    }
  }

  override fun onDisplayPreferenceDialog(preference: Preference) {
    if (preference is GestureListPreference) {
      GestureListPreference.showCommandList(this, preference)
    } else {
      super.onDisplayPreferenceDialog(preference)
    }
  }
}
