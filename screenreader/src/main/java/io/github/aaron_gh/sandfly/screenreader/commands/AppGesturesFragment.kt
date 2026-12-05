/*
 * Copyright 2026 Backtalk contributors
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
import android.content.Intent
import android.os.Bundle
import androidx.preference.PreferenceGroup
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.backup.ItemDirectory
import io.github.aaron_gh.sandfly.screenreader.backup.ItemDirectoryFragment
import io.github.aaron_gh.sandfly.screenreader.backup.ItemFileLauncher
import io.github.aaron_gh.sandfly.screenreader.backup.ItemFiles
import io.github.aaron_gh.sandfly.screenreader.gesture.AppGestures
import io.github.aaron_gh.sandfly.screenreader.keyboard.KeyComboModel
import io.github.aaron_gh.sandfly.screenreader.notifications.NotificationCodeFragment
import io.github.aaron_gh.sandfly.screenreader.notifications.NotificationReader
import io.github.aaron_gh.sandfly.screenreader.preference.SandFlyPreferencesActivity
import io.github.aaron_gh.sandfly.screenreader.preference.SettingsScreenLauncher
import io.github.aaron_gh.sandfly.screenreader.preference.base.KeyboardShortcutDialogPreference
import io.github.aaron_gh.sandfly.utils.SettingsUtils
import io.github.aaron_gh.sandfly.utils.monitor.ScreenMonitor
import io.github.aaron_gh.sandfly.utils.preference.BasePreferencesActivity
import io.github.aaron_gh.sandfly.screenreader.scripting.DirectoryKind

/**
 * Gestures > Gestures in apps, and Keyboard shortcuts > Keyboard shortcuts in apps: the apps in
 * which gestures and keyboard shortcuts run other commands.
 */
class AppGesturesFragment : NotificationCodeFragment(R.string.title_pref_app_gestures) {

  private val files = ItemFileLauncher(this) { rebuild() }

  override fun getTitle(): CharSequence =
    getText(
      if (arguments?.getString(ARG_SHOWN_FROM) == FROM_KEYBOARD_SHORTCUTS) {
        R.string.title_pref_app_keyboard_shortcuts
      } else {
        R.string.title_pref_app_gestures
      }
    )

  override fun build(screen: PreferenceGroup) {
    val apps = AppGestures.read(prefs)
    screen.action(getString(R.string.app_gestures_add_app)) { chooseApp() }
    if (ItemFileLauncher.isAvailable) {
      screen.action(getString(R.string.item_file_import)) { files.importFile() }
      if (apps.isNotEmpty()) {
        screen.action(getString(R.string.item_file_export)) {
          files.export(getTitle().toString()) { ItemFiles.exportApps(it) }
        }
      }
      screen.link(getString(R.string.sandfly_directory), null, ItemDirectoryFragment::class.java) {
        putString(ItemDirectoryFragment.ARG_KIND, DirectoryKind.APP.api)
      }
    }
    apps.entries
      .sortedBy { it.value.name.lowercase() }
      .forEach { (packageName, app) ->
        screen.link(app.name, null, AppGestureFragment::class.java) {
          putString(AppGestureFragment.ARG_PACKAGE, packageName)
        }
      }
  }

  private fun chooseApp() {
    chooseApp { packageName, name ->
      val all = AppGestures.read(prefs)
      if (packageName !in all) {
        AppGestures.write(prefs, all + (packageName to AppGestures.App(name, emptyMap())))
      }
      rebuild()
    }
  }

  companion object {
    /** Which screen the list was opened from, which names it. */
    const val ARG_SHOWN_FROM = "shown_from"
    const val FROM_KEYBOARD_SHORTCUTS = "keyboard_shortcuts"
  }
}

/** The gestures and keyboard shortcuts that run other commands in one app. */
class AppGestureFragment : NotificationCodeFragment(R.string.title_pref_app_gestures) {

  private val files = ItemFileLauncher(this) { rebuild() }

  private val packageName: String by lazy { requireArguments().getString(ARG_PACKAGE).orEmpty() }

  // The gestures that can be assigned, named and in order as on the Gestures screen.
  private var slots: List<CommandBindings.GestureSlot> = emptyList()

  // Records the keys of a new keyboard shortcut, while its dialog is open.
  private var recorder: KeyboardShortcutDialogPreference? = null

  override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
    preferenceManager.setStorageDeviceProtected()
    // Read from the Gestures screen, which the screen built in code then replaces.
    slots = readGestures(this)
    super.onCreatePreferences(savedInstanceState, rootKey)
  }

  private val app: AppGestures.App?
    get() = AppGestures.read(prefs)[packageName]

  override fun getTitle(): CharSequence =
    app?.name ?: NotificationReader.appName(requireContext(), packageName)

  override fun build(screen: PreferenceGroup) {
    val gestures = app?.gestures.orEmpty()
    val gestureCategory = screen.category(R.string.command_gestures)
    gestureCategory.action(getString(R.string.command_add_gesture)) { chooseGesture() }
    for (slot in slots) {
      val value = gestures[baseKey(slot)] ?: continue
      entry(gestureCategory, slot.name, value, { chooseCommand { assignGesture(slot, it) } }) {
        save(gestures = gestures - baseKey(slot))
      }
    }

    val keys = app?.keys.orEmpty()
    val keyCategory = screen.category(R.string.title_pref_manage_keyboard_shortcuts)
    keyCategory.action(getString(R.string.app_keys_add)) { recordKeys() }.apply {
      // Recording keys needs the screen reader's key events.
      isEnabled = SandFlyService.isServiceActive()
    }
    val manager = CommandBindings.keyComboManager(requireContext())
    for ((name, value) in keys) {
      val keyCombo = AppGestures.keyCombo(name) ?: continue
      entry(keyCategory, manager.getKeyComboStringRepresentation(keyCombo), value, { chooseCommand { assignKeys(name, it) } }) {
        save(keys = keys - name)
      }
    }

    if (ItemFileLauncher.isAvailable && app != null) {
      screen.action(getString(R.string.item_file_export)) {
        files.export(getTitle().toString()) { ItemFiles.exportApps(it, setOf(packageName)) }
      }
      screen.action(getString(R.string.directory_upload)) {
        ItemDirectory.upload(this, DirectoryKind.APP, packageName, getTitle().toString(), null) {
          ItemFiles.exportApps(it, setOf(packageName))
        }
      }
    }
    if (ItemFileLauncher.isAvailable) {
      // Others' gestures and keyboard shortcuts for this app.
      screen.link(getString(R.string.sandfly_directory), null, ItemDirectoryFragment::class.java) {
        putString(ItemDirectoryFragment.ARG_KIND, DirectoryKind.APP.api)
        putString(ItemDirectoryFragment.ARG_QUERY, packageName)
      }
    }
    // Gestures for this app opens the screen of an app that has no gestures of its own yet.
    if (app != null) {
      screen.action(getString(R.string.app_gestures_remove_app)) {
        val remove: () -> Unit = {
          AppGestures.write(prefs, AppGestures.read(prefs) - packageName)
          requireActivity().onBackPressedDispatcher.onBackPressed()
        }
        confirmDeleteAll(gestures.size + keys.size, remove)
      }
    }
  }

  /** Adds a gesture or keyboard shortcut named [name] that runs [value], to change or remove. */
  private fun entry(
    group: PreferenceGroup,
    name: CharSequence,
    value: String,
    change: () -> Unit,
    remove: () -> Unit,
  ) {
    val title = getString(R.string.command_gesture_assigned, name, label(value))
    group.action(title) {
      choose(
        title,
        listOf(getString(R.string.app_gestures_choose_command), getString(R.string.notification_remove)),
      ) {
        if (it == 0) change() else remove()
      }
    }
  }

  private fun label(value: String): String =
    if (value == getString(R.string.shortcut_value_unassigned)) getString(R.string.keycombo_unassigned)
    else Commands.label(requireContext(), value) ?: value

  /** The gesture's key on the Gestures screen, without the gesture set. */
  private fun baseKey(slot: CommandBindings.GestureSlot): String = slot.baseKey

  /** Lists the gestures to choose, with Perform gesture first while the screen reader is on. */
  private fun chooseGesture() {
    val context = requireContext()
    val perform = PerformGesture.isAvailable()
    val names =
      listOfNotNull(if (perform) getString(R.string.command_perform_gesture) else null) +
        slots.map { "${it.name}: ${label(it.value(context, prefs))}" }
    choose(getString(R.string.command_choose_gesture), names) { index ->
      if (perform && index == 0) {
        PerformGesture.start(this, slots.map { it.baseKey }) { baseKey ->
          slots.firstOrNull { it.baseKey == baseKey }?.let { slot ->
            // Named by the gesture performed, to choose its command or cancel.
            chooseCommand(slot.name) { assignGesture(slot, it) }
          }
        }
        return@choose
      }
      val slot = slots[if (perform) index - 1 else index]
      chooseCommand { assignGesture(slot, it) }
    }
  }

  /** Records keys, then asks for the command they run in the app. */
  private fun recordKeys() {
    val context = requireContext()
    val dialog = KeyboardShortcutDialogPreference(context, RECORD_KEY, getTitle())
    dialog.setRecordListener { keyCombo ->
      recorder = null
      if (keyCombo.keyComboCode != KeyComboModel.KEY_COMBO_CODE_UNASSIGNED.toLong()) {
        chooseCommand { assignKeys(AppGestures.keyName(keyCombo), it) }
      }
    }
    recorder = dialog
    dialog.showRecordDialog()
  }

  /**
   * Asks for a command, first its group in a list titled [title], and gives its value to [then].
   */
  private fun chooseCommand(
    title: CharSequence = getString(R.string.app_gestures_choose_command),
    then: (String) -> Unit,
  ) {
    val context = requireContext()
    val categories = Commands.categories(context)
    val groups = listOf(getString(R.string.keycombo_unassigned)) + categories.map { getString(it.titleRes) }
    choose(title, groups) { group ->
      if (group == 0) {
        then(getString(R.string.shortcut_value_unassigned))
        return@choose
      }
      chooseCommandIn(categories[group - 1], groups[group]) { then(it.value) }
    }
  }

  private fun assignGesture(slot: CommandBindings.GestureSlot, value: String) {
    save(gestures = app?.gestures.orEmpty() + (baseKey(slot) to value))
  }

  private fun assignKeys(name: String, value: String) {
    save(keys = app?.keys.orEmpty() + (name to value))
  }

  private fun save(
    gestures: Map<String, String> = app?.gestures.orEmpty(),
    keys: Map<String, String> = app?.keys.orEmpty(),
  ) {
    val all = AppGestures.read(prefs)
    val name = all[packageName]?.name ?: NotificationReader.appName(requireContext(), packageName)
    AppGestures.write(prefs, all + (packageName to AppGestures.App(name, gestures, keys)))
    rebuild()
  }

  companion object {
    const val ARG_PACKAGE = "package"

    /** Whether Gestures for this app can open the screen of [packageName], the app in front. */
    @JvmStatic
    fun canOpen(context: Context, packageName: String): Boolean =
      packageName.isNotEmpty() && packageName != context.packageName

    /**
     * Opens the screen of [packageName], the app in front, for Gestures for this app. Returns false
     * when there is no app in front, SandFly is, the device is locked or setup isn't complete.
     */
    @JvmStatic
    fun open(context: Context, packageName: String): Boolean {
      if (
        !canOpen(context, packageName) ||
          ScreenMonitor.isDeviceLocked(context) ||
          !SettingsUtils.allowLinksOutOfSettings(context)
      ) {
        return false
      }
      SettingsScreenLauncher.start(
        context,
        Intent(context, SandFlyPreferencesActivity::class.java)
          .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
          .putExtra(BasePreferencesActivity.FRAGMENT_NAME, AppGestureFragment::class.java.name)
          .putExtra(
            BasePreferencesActivity.FRAGMENT_ARGS,
            Bundle().apply { putString(ARG_PACKAGE, packageName) },
          )
      )
      return true
    }

    // The key the recording dialog is made for, which has no shortcut in the keymap.
    private const val RECORD_KEY = "pref_app_keys_record"
  }
}
