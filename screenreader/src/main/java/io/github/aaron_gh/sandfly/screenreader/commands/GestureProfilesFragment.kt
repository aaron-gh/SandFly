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
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySuiteSwitchPreference
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.backup.ItemDirectory
import io.github.aaron_gh.sandfly.screenreader.backup.ItemDirectoryFragment
import io.github.aaron_gh.sandfly.screenreader.backup.ItemFileLauncher
import io.github.aaron_gh.sandfly.screenreader.backup.ItemFiles
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureProfiles
import io.github.aaron_gh.sandfly.screenreader.gesture.SwipesBeforeLift
import io.github.aaron_gh.sandfly.screenreader.gesture.TwoFingerSwipes
import io.github.aaron_gh.sandfly.screenreader.notifications.NotificationCodeFragment
import io.github.aaron_gh.sandfly.screenreader.preference.base.GestureListPreference
import io.github.aaron_gh.sandfly.screenreader.scripting.DirectoryKind

/** Gestures > Gesture profiles: the profile in use, and the profiles to add, change or delete. */
class GestureProfilesFragment : NotificationCodeFragment(R.string.title_pref_gesture_profiles) {

  private val files = ItemFileLauncher(this) { rebuild() }

  override fun build(screen: PreferenceGroup) {
    val context = requireContext()
    val profiles = GestureProfiles.read(prefs)
    val choices = GestureProfiles.choices(context, prefs)
    val activeId = GestureProfiles.activeId(prefs)
    val active = choices.indexOfFirst { it.first == activeId }
    screen.action(getString(R.string.title_pref_gesture_profile_in_use), choices[active].second) {
      choose(getString(R.string.title_pref_gesture_profile_in_use), choices.map { it.second }, active) {
        GestureProfiles.select(context, prefs, choices[it].first)
        rebuild()
      }
    }
    screen.action(getString(R.string.title_pref_add_gesture_profile)) { add() }
    if (ItemFileLauncher.isAvailable) {
      screen.action(getString(R.string.item_file_import)) { files.importFile() }
      if (profiles.isNotEmpty()) {
        screen.action(getString(R.string.item_file_export)) {
          files.export(getString(R.string.title_pref_gesture_profiles)) { ItemFiles.exportGestureProfiles(it) }
        }
      }
      screen.link(getString(R.string.sandfly_directory), null, ItemDirectoryFragment::class.java) {
        putString(ItemDirectoryFragment.ARG_KIND, DirectoryKind.GESTURE_PROFILE.api)
      }
    }
    for (profile in profiles) {
      screen.link(profile.name, null, GestureProfileFragment::class.java) {
        putString(GestureProfileFragment.ARG_ID, profile.id)
      }
    }
  }

  private fun add() {
    val profiles = GestureProfiles.read(prefs)
    var number = profiles.size + 1
    while (nameTaken(profiles, getString(R.string.gesture_profile_new_name, number), null)) {
      number++
    }
    val suggested = getString(R.string.gesture_profile_new_name, number)
    askText(getString(R.string.title_pref_add_gesture_profile), hint = suggested) { entered, _, _ ->
      val name = entered.ifEmpty { suggested }
      val all = GestureProfiles.read(prefs)
      when {
        nameTaken(all, name, null) -> getString(R.string.gesture_profile_name_taken, name)
        else -> {
          GestureProfiles.write(prefs, all + GestureProfiles.Profile(GestureProfiles.newId(), name, emptyMap()))
          rebuild()
          null
        }
      }
    }
  }
}

/** One gesture profile: its name, its place in the list, and what each gesture runs in it. */
class GestureProfileFragment : NotificationCodeFragment(R.string.title_pref_gesture_profiles) {

  private val files = ItemFileLauncher(this) { rebuild() }

  private val id: String by lazy { requireArguments().getString(ARG_ID).orEmpty() }

  // The gestures that can be assigned, named, grouped and in order as on the Gestures screen.
  private var categories: List<CommandBindings.GestureCategory> = emptyList()

  override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
    preferenceManager.setStorageDeviceProtected()
    // Read from the Gestures screen, which the screen built in code then replaces. All of them,
    // since the profile's own Recognize swipes before lifting and Handle two-finger swipes in
    // SandFly decide which are shown.
    categories = readGestureCategories(this, swipesBeforeLift = false, twoFingerSwipes = true)
    super.onCreatePreferences(savedInstanceState, rootKey)
  }

  private val profile: GestureProfiles.Profile?
    get() = GestureProfiles.read(prefs).firstOrNull { it.id == id }

  override fun getTitle(): CharSequence = profile?.name ?: getText(R.string.title_pref_gesture_profiles)

  override fun build(screen: PreferenceGroup) {
    val profile = profile
    if (profile == null) {
      // Deleted, or restored settings without it.
      activity?.onBackPressedDispatcher?.onBackPressed()
      return
    }
    val all = GestureProfiles.read(prefs)
    val index = all.indexOfFirst { it.id == id }
    // Opens the row of the gesture performed.
    screen.action(getString(R.string.command_perform_gesture)) {
      PerformGesture.chooseRow(this) { GestureProfiles.rowGestureKey(it.key) }
    }.isEnabled = PerformGesture.isAvailable()
    screen.action(getString(R.string.voice_profile_rename)) { rename() }
    if (index > 0) {
      screen.action(getString(R.string.voice_profile_move_up)) { move(-1) }
    }
    if (index < all.size - 1) {
      screen.action(getString(R.string.voice_profile_move_down)) { move(1) }
    }
    if (ItemFileLauncher.isAvailable) {
      screen.action(getString(R.string.item_file_export)) {
        files.export(profile.name) { ItemFiles.exportGestureProfiles(it, setOf(id)) }
      }
      screen.action(getString(R.string.directory_upload)) {
        ItemDirectory.upload(this, DirectoryKind.GESTURE_PROFILE, profile.name, profile.name, null) {
          ItemFiles.exportGestureProfiles(it, setOf(id))
        }
      }
    }
    screen.action(getString(R.string.title_pref_delete_gesture_profile)) {
      confirm(getString(R.string.voice_profile_delete_confirm, profile.name), R.string.voice_profile_delete) {
        GestureProfiles.write(prefs, GestureProfiles.read(prefs).filterNot { it.id == id })
        if (prefs.getString(GestureProfiles.ACTIVE_KEY, "") == id) {
          GestureProfiles.select(requireContext(), prefs, "")
        }
        activity?.onBackPressedDispatcher?.onBackPressed()
      }
    }

    val context = requireContext()
    val swipesBeforeLift = SwipesBeforeLift.isOnInProfile(context, profile)
    if (SwipesBeforeLift.isSupported()) {
      screen.addPreference(
        AccessibilitySuiteSwitchPreference(context).apply {
          isPersistent = false
          isIconSpaceReserved = false
          setTitle(R.string.title_pref_swipes_before_lift)
          setSummary(R.string.summary_pref_swipes_before_lift)
          isChecked = swipesBeforeLift
          setOnPreferenceChangeListener { _, newValue ->
            val value = SwipesBeforeLift.profileValue(context, newValue == true)
            update { it.copy(swipesBeforeLift = value) }
            true
          }
        }
      )
    }
    if (SwipesBeforeLift.isSupported()) {
      screen.addPreference(
        SwipeHoldOnLiftSwitch.create(context, profile.swipeHoldOnLift) { value ->
          update { it.copy(swipeHoldOnLift = value) }
        }
      )
      screen.addPreference(
        HeldTouchExploresSwitch.create(context, profile.heldTouchExplores) { value ->
          update { it.copy(heldTouchExplores = value) }
        }
      )
    }
    if (TwoFingerSwipes.isSupported()) {
      screen.addPreference(
        TwoFingerSwipesSwitch.create(context, profile.twoFingerSwipes) { value ->
          update { it.copy(twoFingerSwipes = value) }
        }
      )
    }

    // The categories and rows of the Gestures screen, with the list of commands it opens.
    val twoFingerSwipes = TwoFingerSwipes.isOnIn(context, profile.twoFingerSwipes)
    val shown =
      if (twoFingerSwipes) categories else CommandBindings.withoutTwoFingerSwipes(context, categories)
    for (category in shown) {
      // Back-and-forth and angle gestures are off while swipes run before the finger lifts.
      if (SwipesBeforeLift.hidesCategory(context, category.key, swipesBeforeLift, twoFingerSwipes)) {
        continue
      }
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
      val key = GestureProfiles.rowKey(id, slot.baseKey)
      GestureListPreference(context, key, slot.name, GestureProfiles.DEFAULT_VALUE).also {
        it.isPersistent = false
        it.isIconSpaceReserved = false
        it.setCommandWithoutProfile(slot.value(context, prefs))
        group.addPreference(it)
      }
    }
    // Back tap sensitivity and Shake sensitivity apply to every profile, as on the Gestures screen.
    AccelerometerSensitivityRows.kindOfCategory(context, category.key)?.let {
      group.addPreference(AccelerometerSensitivityRows.row(context, it))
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

  private fun rename() {
    val profile = profile ?: return
    askText(getString(R.string.voice_profile_rename), profile.name, hint = getString(R.string.title_pref_voice_profile_name)) {
      name, _, _ ->
      when {
        name.isEmpty() -> ""
        nameTaken(GestureProfiles.read(prefs), name, id) -> getString(R.string.gesture_profile_name_taken, name)
        else -> {
          update { it.copy(name = name) }
          requireActivity().title = name
          null
        }
      }
    }
  }

  private fun move(by: Int) {
    val all = GestureProfiles.read(prefs).toMutableList()
    val index = all.indexOfFirst { it.id == id }
    val target = index + by
    if (index < 0 || target !in all.indices) return
    all.add(target, all.removeAt(index))
    GestureProfiles.write(prefs, all)
    rebuild()
    val neighbour = all[target - by].name
    announce(
      getString(if (by < 0) R.string.voice_profile_moved_above else R.string.voice_profile_moved_below, neighbour)
    )
  }

  private fun announce(text: CharSequence) {
    listView?.announceForAccessibility(text)
  }

  private fun update(change: (GestureProfiles.Profile) -> GestureProfiles.Profile) {
    GestureProfiles.write(prefs, GestureProfiles.read(prefs).map { if (it.id == id) change(it) else it })
    rebuild()
  }

  companion object {
    const val ARG_ID = "id"
  }
}

/** Whether a profile other than [exceptId], or Default, is called [name]. */
private fun NotificationCodeFragment.nameTaken(
  profiles: List<GestureProfiles.Profile>,
  name: String,
  exceptId: String?,
): Boolean =
  name.equals(getString(R.string.gesture_profile_default), ignoreCase = true) ||
    profiles.any { it.id != exceptId && it.name.equals(name, ignoreCase = true) }
