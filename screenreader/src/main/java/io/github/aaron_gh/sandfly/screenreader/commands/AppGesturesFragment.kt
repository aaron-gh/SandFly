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
import androidx.preference.Preference
import androidx.preference.PreferenceGroup
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySuitePreferenceCategory
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.backup.ItemDirectory
import io.github.aaron_gh.sandfly.screenreader.backup.ItemDirectoryFragment
import io.github.aaron_gh.sandfly.screenreader.backup.ItemFileLauncher
import io.github.aaron_gh.sandfly.screenreader.backup.ItemFiles
import io.github.aaron_gh.sandfly.screenreader.gesture.AppGestures
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureProfiles
import io.github.aaron_gh.sandfly.screenreader.gesture.SwipesBeforeLift
import io.github.aaron_gh.sandfly.screenreader.gesture.TwoFingerSwipes
import io.github.aaron_gh.sandfly.screenreader.keyboard.KeyComboManager
import io.github.aaron_gh.sandfly.screenreader.keyboard.KeyComboModel
import io.github.aaron_gh.sandfly.screenreader.macros.MacroFragment
import io.github.aaron_gh.sandfly.screenreader.macros.Macros
import io.github.aaron_gh.sandfly.screenreader.notifications.NotificationCodeFragment
import io.github.aaron_gh.sandfly.screenreader.notifications.NotificationReader
import io.github.aaron_gh.sandfly.screenreader.preference.SandFlyPreferencesActivity
import io.github.aaron_gh.sandfly.screenreader.preference.SettingsScreenLauncher
import io.github.aaron_gh.sandfly.screenreader.preference.base.GestureListPreference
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
class AppGestureFragment : GestureCommandsFragment(R.string.title_pref_app_gestures) {

  private val files = ItemFileLauncher(this) { rebuild() }

  private val packageName: String by lazy { requireArguments().getString(ARG_PACKAGE).orEmpty() }

  // Records the keys of a new keyboard shortcut, while its dialog is open.
  private var recorder: KeyboardShortcutDialogPreference? = null

  private val app: AppGestures.App?
    get() = AppGestures.read(prefs)[packageName]

  override fun getTitle(): CharSequence =
    app?.name ?: NotificationReader.appName(requireContext(), packageName)

  override fun handlesTwoFingerSwipes(): Boolean =
    TwoFingerSwipes.isOnIn(requireContext(), app?.twoFingerSwipes)

  override fun build(screen: PreferenceGroup) {
    val gestures = app?.gestures.orEmpty()
    // Opens the row of the gesture performed.
    screen.action(getString(R.string.command_perform_gesture)) {
      PerformGesture.chooseRow(this) { AppGestures.rowGestureKey(it.key) }
    }.isEnabled = PerformGesture.isAvailable()
    if (SwipesBeforeLift.isSupported()) {
      screen.addPreference(
        SwipeHoldOnLiftSwitch.create(requireContext(), app?.swipeHoldOnLift) { value ->
          val all = AppGestures.read(prefs)
          val changed =
            all[packageName]?.copy(swipeHoldOnLift = value)
              ?: AppGestures.App(getTitle().toString(), emptyMap(), swipeHoldOnLift = value)
          AppGestures.write(prefs, all + (packageName to changed))
        }
      )
      screen.addPreference(
        HeldTouchExploresSwitch.create(requireContext(), app?.heldTouchExplores) { value ->
          val all = AppGestures.read(prefs)
          val changed =
            all[packageName]?.copy(heldTouchExplores = value)
              ?: AppGestures.App(getTitle().toString(), emptyMap(), heldTouchExplores = value)
          AppGestures.write(prefs, all + (packageName to changed))
        }
      )
    }
    if (TwoFingerSwipes.isSupported()) {
      screen.addPreference(
        TwoFingerSwipesSwitch.create(requireContext(), app?.twoFingerSwipes) { value ->
          val all = AppGestures.read(prefs)
          val changed =
            all[packageName]?.copy(twoFingerSwipes = value)
              ?: AppGestures.App(getTitle().toString(), emptyMap(), twoFingerSwipes = value)
          AppGestures.write(prefs, all + (packageName to changed))
          // The two-finger swipes are listed only while SandFly handles them.
          rebuild()
        }
      )
    }
    // The categories and rows of the Gestures screen, with the list of commands it opens.
    for (category in categories) {
      addCategory(screen, category)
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

    addMacros(screen, manager)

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
    collapseCategories(screen)
  }

  /**
   * Adds the Macros category: Add macro, which makes a macro that runs only in this app, then the
   * macros of the app, each opening its screen, with the gestures and keyboard shortcuts that run it
   * while the app is in front. They are set on the screen of the macro, in Gestures and keyboard
   * shortcut, or in the rows of this screen, which show the command each gesture runs.
   */
  private fun addMacros(screen: PreferenceGroup, manager: KeyComboManager) {
    val context = requireContext()
    val category = screen.category(R.string.title_pref_macros)
    category.action(getString(R.string.macro_add)) { addMacro() }
    val macros = Macros.read(prefs).filter { it.app == packageName }
    if (macros.isEmpty()) return
    val app = app
    val rows = slots
    val gestureKeys = rows.map { it.baseKey }
    val names = rows.associate { it.baseKey to it.name }
    val elsewhere = rows.associate { it.baseKey to it.value(context, prefs) }
    val model = manager.keyComboModel
    for (macro in macros) {
      val command = Macros.commandOf(macro.id)
      val gestures =
        AppGestures.gesturesRunning(app, gestureKeys, command) { elsewhere[it].orEmpty() }.mapNotNull { names[it] }
      // The keyboard shortcut of the macro everywhere, by the name the keys of apps are kept under.
      val everywhere =
        model
          ?.getKeyComboForKey(Commands.shortcutKey(command))
          ?.takeIf { it.keyComboCode != KeyComboModel.KEY_COMBO_CODE_UNASSIGNED.toLong() }
          ?.let { AppGestures.keyName(it) }
      val keys =
        AppGestures.keysRunning(app, command, everywhere).mapNotNull { name ->
          AppGestures.keyCombo(name)?.let { manager.getKeyComboStringRepresentation(it) }
        }
      val summary = (gestures + keys).joinToString(", ").ifEmpty { null }
      category.link(macro.name, summary, MacroFragment::class.java) {
        putString(MacroFragment.ARG_MACRO, macro.id)
      }.key = "app_macro_${macro.id}"
    }
  }

  /**
   * Asks for the name of a new macro that runs only in this app, and opens it. The app is added to
   * Gestures in apps, as Add app adds it, so that the macro is listed there.
   */
  private fun addMacro() {
    askText(getString(R.string.macro_add), hint = getString(R.string.menu_name)) { name, _, _ ->
      val trimmed = name.trim()
      if (trimmed.isEmpty()) return@askText ""
      val all = AppGestures.read(prefs)
      if (packageName !in all) {
        AppGestures.write(prefs, all + (packageName to AppGestures.App(getTitle().toString(), emptyMap())))
      }
      val macro = Macros.add(prefs, trimmed, packageName)
      rebuild()
      onPreferenceTreeClick(
        Preference(requireContext()).apply {
          fragment = MacroFragment::class.java.name
          extras.putString(MacroFragment.ARG_MACRO, macro.id)
        }
      )
      null
    }
  }

  private fun addCategory(parent: PreferenceGroup, category: CommandBindings.GestureCategory) {
    val context = requireContext()
    val group = AccessibilitySuitePreferenceCategory(context)
    // The Gestures screen's key, which keeps whether it is expanded.
    group.key = category.key
    group.title = category.title
    parent.addPreference(group)
    for (slot in category.gestures) {
      val key = AppGestures.rowKey(packageName, slot.baseKey)
      GestureListPreference(context, key, slot.name, GestureProfiles.DEFAULT_VALUE).also {
        it.isPersistent = false
        it.isIconSpaceReserved = false
        it.setCommandWithoutProfile(slot.value(context, prefs))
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

  private fun assignKeys(name: String, value: String) {
    save(keys = app?.keys.orEmpty() + (name to value))
  }

  private fun save(
    gestures: Map<String, String> = app?.gestures.orEmpty(),
    keys: Map<String, String> = app?.keys.orEmpty(),
  ) {
    val all = AppGestures.read(prefs)
    val name = all[packageName]?.name ?: NotificationReader.appName(requireContext(), packageName)
    val changed =
      all[packageName]?.copy(name = name, gestures = gestures, keys = keys)
        ?: AppGestures.App(name, gestures, keys)
    AppGestures.write(prefs, all + (packageName to changed))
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
