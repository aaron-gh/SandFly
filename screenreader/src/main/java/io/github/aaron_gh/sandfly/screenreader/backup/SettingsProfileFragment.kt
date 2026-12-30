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

package io.github.aaron_gh.sandfly.screenreader.backup

import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import androidx.preference.PreferenceGroup
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.notifications.NotificationCodeFragment
import io.github.aaron_gh.sandfly.screenreader.notifications.NotificationReader
import io.github.aaron_gh.sandfly.screenreader.preference.SandFlyPreferencesActivity
import io.github.aaron_gh.sandfly.screenreader.preference.search.SettingsIndex
import io.github.aaron_gh.sandfly.screenreader.preference.search.SettingsSearch
import io.github.aaron_gh.sandfly.utils.FeatureSupport
import io.github.aaron_gh.sandfly.utils.FormFactorUtils

/**
 * One settings profile: Use now or Stop using, Change settings, when it is used automatically, in
 * which apps and with which keyboards, the settings it sets, and Rename, Move up, Move down and
 * Delete.
 */
class SettingsProfileFragment : NotificationCodeFragment(R.string.title_pref_settings_profiles) {

  private val files = ItemFileLauncher(this) { load() }

  private val id: String
    get() = arguments?.getString(ARG_ID).orEmpty()

  /** The settings the profile sets, once read. */
  private var profileSettings: Map<String, Any?>? = null

  /**
   * The title of each setting by its key, and the titles of the screens that lead to it, once the
   * settings screens are read.
   */
  private var titles: Map<String, Pair<String, List<String>>> = emptyMap()

  private var stopIndex: Runnable? = null

  override fun getTitle(): CharSequence =
    SettingsProfiles.loadedStore()?.profile(id)?.name ?: super.getTitle()

  override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
    super.onCreatePreferences(savedInstanceState, rootKey)
    stopIndex =
      // A profile can set settings that the screens hide now, or on this device.
      SettingsIndex.buildInBackground(requireContext(), includeHidden = true) { entries ->
        val byKey = mutableMapOf<String, Pair<String, List<String>>>()
        for (entry in entries) {
          val key = entry.key ?: continue
          byKey.putIfAbsent(key, entry.title to entry.path)
        }
        titles = byKey
        if (isAdded) rebuild()
      }
  }

  override fun onResume() {
    super.onResume()
    // Coming back from changing the settings ends it.
    SettingsProfiles.finishEditing(requireContext()) { said -> load(said) }
  }

  override fun onDestroy() {
    stopIndex?.run()
    super.onDestroy()
  }

  /** Reads the profile's settings, then shows them and says [said], if anything. */
  private fun load(said: String? = null) {
    if (!isAdded) return
    val id = id
    SettingsProfiles.inBackground(requireContext(), { SettingsProfiles.settingsOf(it, id) }) {
      profileSettings = it
      // The profiles may have been read only now.
      if (isAdded) activity?.title = getTitle()
      done(said)
    }
  }

  override fun build(screen: PreferenceGroup) {
    val store = SettingsProfiles.loadedStore() ?: return
    val profile = store.profile(id) ?: return
    val manual = store.manual()?.id == profile.id
    screen.action(
      getString(if (manual) R.string.settings_profile_stop_using else R.string.settings_profile_use_now),
      if (profile.id in SettingsProfiles.inUse()) getString(R.string.settings_profile_in_use) else null,
    ) {
      SettingsProfiles.switchTo(requireContext(), if (manual) "" else profile.id) { said -> load(said) }
    }
    screen.action(getString(R.string.settings_profile_change_settings)) { changeSettings(profile) }

    val triggers = profile.triggers
    val automatic = screen.category(R.string.settings_profile_use_automatically)
    automatic.switch(getString(R.string.settings_profile_web), triggers.web) {
      setTriggers(profile, triggers.copy(web = it))
    }
    automatic.switch(getString(R.string.settings_profile_reading), triggers.reading) {
      setTriggers(profile, triggers.copy(reading = it))
    }
    automatic.switch(getString(R.string.settings_profile_text_editing), triggers.editing) {
      setTriggers(profile, triggers.copy(editing = it))
    }
    automatic.switch(getString(R.string.settings_profile_selection_mode), triggers.selection) {
      setTriggers(profile, triggers.copy(selection = it))
    }
    // Braille commands show on phones and tablets from Android 11.
    if (FeatureSupport.supportPassthrough() && !FormFactorUtils.isAndroidWear()) {
      automatic.switch(getString(R.string.title_braille_commands), triggers.brailleCommands) {
        setTriggers(profile, triggers.copy(brailleCommands = it))
      }
    }

    val apps = screen.category(R.string.settings_profile_apps)
    apps.action(getString(R.string.settings_profile_add_app)) {
      chooseApp { packageName, _ ->
        if (packageName.isNotEmpty()) {
          setTriggers(profile, triggers.copy(apps = triggers.apps + packageName))
        }
      }
    }
    val context = requireContext()
    val names = triggers.apps.associateWith { NotificationReader.appName(context, it) }
    for (packageName in triggers.apps.sortedBy { names.getValue(it).lowercase() }) {
      val name = names.getValue(packageName)
      apps.action(name) {
        confirm(getString(R.string.settings_profile_remove_confirm, name, profile.name), R.string.quick_settings_remove) {
          setTriggers(profile, triggers.copy(apps = triggers.apps - packageName))
        }
      }
    }

    keyboards(screen, profile)

    val list = screen.category(R.string.settings_profile_settings)
    profileSettings?.let { settings ->
      if (settings.isEmpty()) {
        list.action(getString(R.string.settings_profile_no_settings)) {}.isEnabled = false
      }
      val shown =
        settings.keys.map { key ->
          val name = SettingsBackup.keyOf(key)
          val found = titles[name] ?: CodeSettingTitles.of(context, name, titles)
          val (title, path) = found ?: (name to emptyList())
          Triple(key, title, path.takeIf { it.isNotEmpty() }?.let { SettingsSearch.path(it) })
        }
      for ((key, title, path) in shown.sortedBy { it.second.lowercase() }) {
        list.action(title, path) {
          confirm(getString(R.string.settings_profile_remove_confirm, title, profile.name), R.string.quick_settings_remove) {
            SettingsProfiles.inBackground(requireContext(), {
              SettingsProfiles.removeSetting(it, profile.id, key)
              SettingsProfiles.settingsOf(it, profile.id)
            }) {
              profileSettings = it
              done(null)
            }
          }
        }
      }
    }

    val index = store.profiles().indexOfFirst { it.id == profile.id }
    screen.action(getString(R.string.voice_profile_rename)) { rename(store, profile) }
    if (index > 0) {
      screen.action(getString(R.string.voice_profile_move_up)) { move(profile, -1) }
    }
    if (index < store.profiles().size - 1) {
      screen.action(getString(R.string.voice_profile_move_down)) { move(profile, 1) }
    }
    if (ItemFileLauncher.isAvailable) {
      screen.action(getString(R.string.item_file_export)) {
        files.export(profile.name) { ItemFiles.exportSettingsProfiles(it, setOf(profile.id)) }
      }
    }
    screen.action(getString(R.string.voice_profile_delete)) { delete(profile) }
  }

  /** Add keyboard and the keyboards that, while shown, use the profile. */
  private fun keyboards(screen: PreferenceGroup, profile: SettingsProfileStore.Profile) {
    val triggers = profile.triggers
    val manager = requireContext().getSystemService(InputMethodManager::class.java) ?: return
    val packageManager = requireContext().packageManager
    val names =
      manager.inputMethodList.associate { it.id to it.loadLabel(packageManager).toString() }
    val addable =
      manager.enabledInputMethodList
        .filter { it.id !in triggers.keyboards }
        .map { it.id to (names[it.id] ?: it.id) }
        .sortedBy { it.second.lowercase() }
    val keyboards = screen.category(R.string.settings_profile_keyboards)
    if (addable.isNotEmpty()) {
      keyboards.action(getString(R.string.settings_profile_add_keyboard)) {
        choose(getString(R.string.settings_profile_add_keyboard), addable.map { it.second }) {
          setTriggers(profile, triggers.copy(keyboards = triggers.keyboards + addable[it].first))
        }
      }
    }
    val added = triggers.keyboards.associateWith { names[it] ?: it }
    for (id in triggers.keyboards.sortedBy { added.getValue(it).lowercase() }) {
      val name = added.getValue(id)
      keyboards.action(name) {
        confirm(
          getString(R.string.settings_profile_remove_confirm, name, profile.name),
          R.string.quick_settings_remove,
        ) {
          setTriggers(profile, triggers.copy(keyboards = triggers.keyboards - id))
        }
      }
    }
  }

  /** Sends the settings changed from here to the profile, and opens the settings. */
  private fun changeSettings(profile: SettingsProfileStore.Profile) {
    val context = requireContext()
    SettingsProfiles.startEditing(context, profile.id) { said ->
      if (!isAdded || said == null) return@startEditing
      listView?.announceForAccessibility(said)
      if (SettingsProfiles.editing() == profile.id) {
        startActivity(Intent(context, SandFlyPreferencesActivity.SandFlySubSettings::class.java))
      }
    }
  }

  private fun setTriggers(profile: SettingsProfileStore.Profile, triggers: SettingsProfileStore.Triggers) {
    SettingsProfiles.inBackground(requireContext(), { SettingsProfiles.setTriggers(it, profile.id, triggers) }) {
      done(null)
    }
  }

  private fun move(profile: SettingsProfileStore.Profile, by: Int) {
    SettingsProfiles.inBackground(requireContext(), { SettingsProfiles.move(it, profile.id, by) }) {
      done(null)
    }
  }

  private fun rename(store: SettingsProfileStore, profile: SettingsProfileStore.Profile) {
    askText(
      getString(R.string.voice_profile_rename),
      profile.name,
      hint = getString(R.string.title_pref_voice_profile_name),
    ) { entered, _, _ ->
      val name = entered.take(SettingsProfileStore.MAX_NAME_LENGTH)
      when {
        name.isEmpty() -> ""
        store.isNameTaken(name, profile.id) -> getString(R.string.settings_profile_name_taken, name)
        else -> {
          SettingsProfiles.inBackground(requireContext(), { store.rename(profile.id, name) }) {
            activity?.title = getTitle()
            done(null)
          }
          null
        }
      }
    }
  }

  private fun delete(profile: SettingsProfileStore.Profile) {
    confirm(getString(R.string.voice_profile_delete_confirm, profile.name), R.string.voice_profile_delete) {
      SettingsProfiles.inBackground(requireContext(), { SettingsProfiles.delete(it, profile.id) }) {
        if (isAdded) activity?.onBackPressedDispatcher?.onBackPressed()
      }
    }
  }

  /** Says [said], if anything, and shows the profile as it is now. */
  private fun done(said: String?) {
    if (!isAdded) return
    rebuild()
    said?.let { listView?.announceForAccessibility(it) }
  }

  companion object {
    const val ARG_ID = "id"
  }
}
