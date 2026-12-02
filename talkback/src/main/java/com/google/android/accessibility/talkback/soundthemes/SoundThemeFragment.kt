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

package com.google.android.accessibility.talkback.soundthemes

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.preference.Preference
import androidx.preference.TwoStatePreference
import com.google.android.accessibility.material.preference.AccessibilitySuiteListPreference
import com.google.android.accessibility.material.preference.AccessibilitySuitePreference
import com.google.android.accessibility.material.preference.AccessibilitySuiteSwitchPreference
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.talkback.controlsounds.ControlSoundsSettings
import com.google.android.accessibility.talkback.preference.base.TalkbackBaseFragment
import com.google.android.accessibility.utils.SharedPreferencesUtils
import java.io.IOException
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * One installed sound theme, in use or not: using it, its control sound settings, its sounds, and
 * describing, saving, uploading or removing it. The settings and sounds of a theme that isn't in use
 * are changed in the theme, and the theme in use stays as it is.
 */
class SoundThemeFragment : TalkbackBaseFragment() {
  private lateinit var prefs: SharedPreferences
  private var themeId = ""
  private val executor: ExecutorService = Executors.newSingleThreadExecutor()

  private val exportFile: ActivityResultLauncher<String> =
    registerForActivityResult(ActivityResultContracts.CreateDocument(MIME_ZIP)) { uri ->
      if (uri != null) export(uri)
    }

  // Saves the settings of the theme in use to it as soon as they change.
  private val settingsListener =
    SharedPreferences.OnSharedPreferenceChangeListener { prefs, key ->
      if (key in SETTING_KEYS && SoundThemes.activeId(prefs) == themeId) {
        SoundThemes.saveSettings(requireContext(), prefs)
      }
    }

  public override fun getTitle(): CharSequence {
    val context = requireContext()
    val theme = SoundThemes.theme(context, arguments?.getString(ARG_THEME).orEmpty())
    return theme?.let { SoundThemesFragment.nameOf(context, it) }
      ?: getText(R.string.title_pref_sound_themes)
  }

  override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
    val context = requireContext()
    prefs = SharedPreferencesUtils.getSharedPreferences(context)
    themeId = arguments?.getString(ARG_THEME).orEmpty()
    // The settings of the theme in use save to SandFly's settings, in device protected storage.
    preferenceManager.setStorageDeviceProtected()
    preferenceScreen = preferenceManager.createPreferenceScreen(context)
  }

  override fun onResume() {
    super.onResume()
    rebuild()
    prefs.registerOnSharedPreferenceChangeListener(settingsListener)
  }

  override fun onPause() {
    super.onPause()
    prefs.unregisterOnSharedPreferenceChangeListener(settingsListener)
  }

  override fun onDestroy() {
    super.onDestroy()
    executor.shutdown()
  }

  private fun rebuild() {
    val context = requireContext()
    val screen = preferenceScreen
    screen.removeAll()
    val theme = SoundThemes.theme(context, themeId)
    if (theme == null || SoundThemes.isDraft(themeId)) {
      // Removed meanwhile.
      activity?.onBackPressedDispatcher?.onBackPressed()
      return
    }
    val inUse = themeId == SoundThemes.activeId(prefs)

    if (!inUse) {
      screen.addPreference(
        action(context, getString(R.string.sound_theme_use)) {
          SoundThemes.activate(context, prefs, themeId)
          rebuild()
        }
      )
    }
    addSettings(context, theme, inUse)
    screen.addPreference(
      AccessibilitySuitePreference(context).apply {
        fragment = ThemeSoundsFragment::class.java.name
        extras.putString(ThemeSoundsFragment.ARG_THEME, themeId)
        key = "pref_sound_theme_sounds"
        setTitle(R.string.title_pref_theme_sounds)
        setSummary(R.string.summary_pref_theme_sounds)
        isPersistent = false
        isIconSpaceReserved = false
      }
    )
    screen.addPreference(action(context, getString(R.string.sound_theme_about)) { showAbout(theme) })
    screen.addPreference(
      action(context, getString(R.string.sound_theme_export)) {
        launchExport(this, exportFile, SoundThemesFragment.nameOf(context, theme))
      }
    )
    if (!theme.isBuiltIn) {
      screen.addPreference(
        action(context, getString(R.string.sound_theme_set_version)) { askVersion(theme) }
      )
      if (SoundThemeSourcesScreen.UPDATES) {
        screen.addPreference(
          action(context, getString(R.string.directory_upload)) {
            SoundThemeSourcesScreen.upload(this, themeId)
          }
        )
      }
      screen.addPreference(
        action(context, getString(R.string.sound_theme_remove)) {
          confirmRemove(this, prefs, theme) { activity?.onBackPressedDispatcher?.onBackPressed() }
        }
      )
    }
  }

  /**
   * Control sounds, 3D audio and saying the kind of control. For the theme in use they are
   * SandFly's settings; for another theme they are read from and written to the theme.
   */
  private fun addSettings(context: Context, theme: SoundTheme, inUse: Boolean) {
    val screen = preferenceScreen
    val saved = SoundThemes.settingsOf(theme)
    val on =
      AccessibilitySuiteSwitchPreference(context).apply {
        setTitle(R.string.title_pref_control_sounds)
        isIconSpaceReserved = false
      }
    val audio3d =
      AccessibilitySuiteListPreference(context).apply {
        setTitle(R.string.title_pref_control_sounds_3d)
        setDialogTitle(R.string.title_pref_control_sounds_3d)
        setEntries(R.array.pref_control_sounds_3d_entries)
        setEntryValues(R.array.pref_control_sounds_3d_values)
        summary = "%s"
        isIconSpaceReserved = false
      }
    val speakRoles =
      AccessibilitySuiteSwitchPreference(context).apply {
        setTitle(R.string.title_pref_control_sounds_speak_roles)
        isIconSpaceReserved = false
      }
    if (inUse) {
      on.key = ControlSoundsSettings.PREF_ON
      on.setDefaultValue(false)
      audio3d.key = ControlSoundsSettings.PREF_3D
      audio3d.setDefaultValue(ControlSoundsSettings.VALUE_3D_WITH_HEADPHONES)
      speakRoles.key = ControlSoundsSettings.PREF_SPEAK_ROLES
      speakRoles.setDefaultValue(ControlSoundsSettings.speakRolesDefault(themeId))
      screen.addPreference(on)
      screen.addPreference(audio3d)
      screen.addPreference(speakRoles)
      // Placed sounds and the kind of control only matter with control sounds on.
      audio3d.dependency = ControlSoundsSettings.PREF_ON
      speakRoles.dependency = ControlSoundsSettings.PREF_ON
      return
    }
    for (preference in listOf<Preference>(on, audio3d, speakRoles)) {
      preference.isPersistent = false
      screen.addPreference(preference)
    }
    on.isChecked = saved.controlSounds
    audio3d.value = saved.audio3d
    speakRoles.isChecked = saved.speakRoles
    fun enable(controlSounds: Boolean) {
      audio3d.isEnabled = controlSounds
      speakRoles.isEnabled = controlSounds
    }
    enable(saved.controlSounds)
    fun save(settings: SoundThemes.ThemeSettings): Boolean =
      try {
        SoundThemes.setSettings(context, themeId, settings)
        true
      } catch (e: IOException) {
        showMessage(this, getString(R.string.theme_create_save_failed))
        false
      }
    on.setOnPreferenceChangeListener { _, value ->
      val settings = current(on, audio3d, speakRoles).copy(controlSounds = value as Boolean)
      save(settings).also { if (it) enable(value) }
    }
    audio3d.setOnPreferenceChangeListener { _, value ->
      save(current(on, audio3d, speakRoles).copy(audio3d = value as String))
    }
    speakRoles.setOnPreferenceChangeListener { _, value ->
      save(current(on, audio3d, speakRoles).copy(speakRoles = value as Boolean))
    }
  }

  private fun current(
    on: TwoStatePreference,
    audio3d: AccessibilitySuiteListPreference,
    speakRoles: TwoStatePreference,
  ) =
    SoundThemes.ThemeSettings(
      on.isChecked,
      audio3d.value ?: ControlSoundsSettings.VALUE_3D_WITH_HEADPHONES,
      speakRoles.isChecked,
    )

  private fun askVersion(theme: SoundTheme) {
    val context = requireContext()
    val form = ThemeForm(context)
    val input =
      form.field(R.string.sound_theme_version, SoundThemeManifest.MAX_VERSION_LENGTH).apply {
        setText(theme.manifest.version)
      }
    AlertDialog.Builder(context)
      .setTitle(R.string.sound_theme_set_version)
      .setView(form.view)
      .setPositiveButton(android.R.string.ok) { _, _ ->
        try {
          SoundThemes.setVersion(context, theme.id, input.text.toString())
        } catch (e: IOException) {
          showMessage(this, getString(R.string.theme_create_save_failed))
        }
        if (isAdded) rebuild()
      }
      .setNegativeButton(android.R.string.cancel, null)
      .show()
    input.requestFocus()
  }

  private fun showAbout(theme: SoundTheme) {
    showMessage(
      this,
      SoundThemesFragment.describe(requireContext(), theme.manifest, SoundThemes.soundFiles(theme).size),
    )
  }

  private fun export(uri: Uri) {
    val context = requireContext().applicationContext
    val activity = requireActivity()
    val id = themeId
    executor.execute {
      val message = SoundThemeExport.message(context, prefs, id, uri)
      activity.runOnUiThread { if (isAdded) showMessage(this, message) }
    }
  }

  private fun action(context: Context, title: CharSequence, onClick: () -> Unit): Preference =
    AccessibilitySuitePreference(context).apply {
      this.title = title
      isPersistent = false
      isIconSpaceReserved = false
      setOnPreferenceClickListener {
        onClick()
        true
      }
    }

  companion object {
    /** The id of the installed theme to show. */
    const val ARG_THEME = "theme_id"

    internal const val MIME_ZIP = "application/zip"

    private val SETTING_KEYS =
      setOf(
        ControlSoundsSettings.PREF_ON,
        ControlSoundsSettings.PREF_3D,
        ControlSoundsSettings.PREF_SPEAK_ROLES,
      )
  }
}

/** Opens the file picker to save a theme file named [name], or says that there is none. */
internal fun launchExport(fragment: Fragment, launcher: ActivityResultLauncher<String>, name: String) {
  try {
    launcher.launch("$name.zip")
  } catch (e: ActivityNotFoundException) {
    // Watches have no document picker.
    showMessage(fragment, fragment.getString(R.string.sound_theme_no_picker))
  }
}

/** Asks whether to remove [theme], and removes it, then calls [onRemoved]. */
internal fun confirmRemove(
  fragment: Fragment,
  prefs: SharedPreferences,
  theme: SoundTheme,
  onRemoved: () -> Unit,
) {
  val context = fragment.requireContext()
  AlertDialog.Builder(context)
    .setMessage(
      fragment.getString(R.string.sound_theme_remove_confirm, SoundThemesFragment.nameOf(context, theme))
    )
    .setPositiveButton(R.string.sound_theme_remove_button) { _, _ ->
      SoundThemes.delete(context, prefs, theme.id)
      if (fragment.isAdded) onRemoved()
    }
    .setNegativeButton(android.R.string.cancel, null)
    .show()
}

/** Shows [message] with an OK button. */
internal fun showMessage(fragment: Fragment, message: CharSequence) {
  AlertDialog.Builder(fragment.requireContext())
    .setMessage(message)
    .setPositiveButton(android.R.string.ok, null)
    .show()
}
