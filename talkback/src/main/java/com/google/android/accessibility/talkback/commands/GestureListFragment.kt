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

package com.google.android.accessibility.talkback.commands

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import androidx.preference.Preference
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceGroup
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.talkback.gesture.AppGestures
import com.google.android.accessibility.talkback.gesture.GestureProfiles
import com.google.android.accessibility.talkback.gesture.SwipesBeforeLift
import com.google.android.accessibility.talkback.notifications.NotificationCodeFragment
import com.google.android.accessibility.talkback.notifications.NotificationReader
import com.google.android.accessibility.talkback.preference.TalkBackPreferencesActivity
import com.google.android.accessibility.talkback.preference.search.SettingsSearch
import com.google.android.accessibility.utils.SettingsUtils
import com.google.android.accessibility.utils.SharedPreferencesUtils
import com.google.android.accessibility.utils.monitor.ScreenMonitor
import com.google.android.accessibility.utils.preference.BasePreferencesActivity

/**
 * The gestures that run commands, by the categories of the Gestures screen, for List gestures: in
 * the gesture profile in use, or with [ARG_PACKAGE], for List gestures in this app, the gestures
 * of Gestures in apps for that app. Activating a gesture leaves the list and runs its command in
 * the app shown before.
 */
class GestureListFragment : NotificationCodeFragment(R.string.title_pref_category_manage_gestures) {

  private val packageName: String? by lazy { arguments?.getString(ARG_PACKAGE) }

  // The gestures of the Gestures screen, by its categories, with the commands that screen gives.
  private var sections: List<GestureList.Section> = emptyList()

  override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
    preferenceManager.setStorageDeviceProtected()
    val context = requireContext()
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    val swipesBeforeLift =
      if (packageName == null) {
        GestureProfiles.activeSwipesBeforeLift(prefs) ?: SwipesBeforeLift.isOnByDefault(context)
      } else {
        SwipesBeforeLift.isOnByDefault(context)
      }
    // Read from the Gestures screen, which the screen built in code then replaces.
    sections = sections(context, prefs, readGestureCategories(this, swipesBeforeLift), emptyList())
    super.onCreatePreferences(savedInstanceState, rootKey)
  }

  override fun getTitle(): CharSequence {
    val context = requireContext()
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    packageName?.let {
      return AppGestures.read(prefs)[it]?.name ?: NotificationReader.appName(context, it)
    }
    val id = GestureProfiles.activeId(prefs)
    if (id.isEmpty()) return getText(R.string.title_pref_category_manage_gestures)
    val name = GestureProfiles.choices(context, prefs).firstOrNull { it.first == id }?.second
    return getString(R.string.list_gestures_profile_title, name.orEmpty())
  }

  override fun build(screen: PreferenceGroup) {
    val context = requireContext()
    val unassigned = getString(R.string.shortcut_value_unassigned)
    val app = packageName?.let { AppGestures.read(prefs)[it]?.gestures.orEmpty() }
    val shown =
      if (app != null) GestureList.inApp(sections, app)
      else GestureList.inUse(sections, activeProfile(prefs), unassigned)
    if (shown.isEmpty()) {
      screen.addPreference(
        Preference(context).apply {
          setTitle(R.string.list_gestures_none)
          isPersistent = false
          isSelectable = false
          isIconSpaceReserved = false
        }
      )
      return
    }
    val values = shown.flatMap { section -> section.gestures.map { it.value } }.distinct()
    val labels = values.zip(Commands.labels(context, values)).toMap()
    for (section in shown) {
      val category =
        PreferenceCategory(context).also {
          it.title = section.title
          it.isIconSpaceReserved = false
          screen.addPreference(it)
        }
      for (gesture in section.gestures) {
        val label =
          if (gesture.value == unassigned) getString(R.string.keycombo_unassigned)
          else labels[gesture.value] ?: gesture.value
        category.action(getString(R.string.command_gesture_assigned, gesture.name, label)) {
          if (gesture.value != unassigned) runInAppBehind(requireActivity(), gesture.value)
        }
      }
    }
  }

  companion object {
    const val ARG_PACKAGE = "package"

    /**
     * The gestures of [categories] and the categories inside them, with the commands the Gestures
     * screen gives them; each category inside another is titled with the path to it.
     */
    private fun sections(
      context: Context,
      prefs: SharedPreferences,
      categories: List<CommandBindings.GestureCategory>,
      path: List<CharSequence>,
    ): List<GestureList.Section> =
      categories.flatMap { category ->
        val titles = path + listOfNotNull(category.title)
        val gestures =
          category.gestures.map {
            GestureList.Gesture(it.baseKey, it.name, it.value(context, prefs))
          }
        val own =
          if (gestures.isEmpty()) emptyList()
          else listOf(GestureList.Section(SettingsSearch.path(titles), gestures))
        own + sections(context, prefs, category.subcategories, titles)
      }

    /** The gestures of the gesture profile in use, or null for Default. */
    private fun activeProfile(prefs: SharedPreferences): Map<String, String>? {
      val id = GestureProfiles.activeId(prefs)
      if (id.isEmpty()) return null
      return GestureProfiles.read(prefs).firstOrNull { it.id == id }?.gestures
    }

    /** Whether [packageName], the app in front, has gestures of its own in Gestures in apps. */
    @JvmStatic
    fun hasAppGestures(context: Context, packageName: String): Boolean =
      AppGestureFragment.canOpen(context, packageName) &&
        AppGestures.read(SharedPreferencesUtils.getSharedPreferences(context))[packageName]
          ?.gestures
          .orEmpty()
          .isNotEmpty()

    /**
     * Opens the list of gestures: of the app [packageName], or of the gesture profile in use for
     * null. Returns false while the device is locked or setup isn't complete.
     */
    @JvmStatic
    fun open(context: Context, packageName: String?): Boolean {
      if (
        ScreenMonitor.isDeviceLocked(context) || !SettingsUtils.allowLinksOutOfSettings(context)
      ) {
        return false
      }
      context.startActivity(
        Intent(context, TalkBackPreferencesActivity::class.java)
          .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
          .putExtra(BasePreferencesActivity.FRAGMENT_NAME, GestureListFragment::class.java.name)
          .putExtra(
            BasePreferencesActivity.FRAGMENT_ARGS,
            Bundle().apply { packageName?.let { putString(ARG_PACKAGE, it) } },
          )
      )
      return true
    }
  }
}
