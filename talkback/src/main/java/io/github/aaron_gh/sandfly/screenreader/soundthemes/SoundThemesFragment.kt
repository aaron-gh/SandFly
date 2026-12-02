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

package com.google.android.accessibility.talkback.soundthemes

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.text.InputFilter
import com.google.android.accessibility.utils.preference.BasePreferencesActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.preference.Preference
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceScreen
import androidx.preference.PreferenceViewHolder
import androidx.core.view.ViewCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat
import com.google.android.accessibility.material.preference.AccessibilitySuitePreference
import com.google.android.accessibility.material.preference.AccessibilitySuiteSwitchPreference
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.talkback.preference.base.TalkbackBaseFragment
import com.google.android.accessibility.utils.SharedPreferencesUtils
import java.io.IOException
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import com.google.android.accessibility.utils.widget.KeyboardSafeEditText

/**
 * The installed sound themes, each with a screen of its own ([SoundThemeFragment]) and actions, and
 * ways to install more. Themes are installed by [SoundThemeInstallActivity], which also opens theme
 * files shared with SandFly from other apps.
 */
class SoundThemesFragment : TalkbackBaseFragment() {
  private lateinit var prefs: SharedPreferences
  private val executor: ExecutorService = Executors.newSingleThreadExecutor()

  // The theme being saved as a file, kept in case the screen is recreated meanwhile.
  private var exporting: String? = null

  private val installFile: ActivityResultLauncher<Array<String>> =
    registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) startActivity(SoundThemeInstallActivity.fileIntent(requireContext(), uri))
    }

  private val exportFile: ActivityResultLauncher<String> =
    registerForActivityResult(ActivityResultContracts.CreateDocument(MIME_ZIP)) { uri ->
      val id = exporting
      exporting = null
      if (uri != null && id != null) export(id, uri)
    }

  public override fun getTitle(): CharSequence = getText(R.string.title_pref_sound_themes)

  override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
    val context = requireContext()
    prefs = SharedPreferencesUtils.getSharedPreferences(context)
    exporting = savedInstanceState?.getString(STATE_EXPORTING)
    // Like every settings screen, so that nothing is ever saved outside SandFly's settings.
    preferenceManager.setStorageDeviceProtected()
    preferenceScreen = preferenceManager.createPreferenceScreen(context)
  }

  override fun onResume() {
    super.onResume()
    // A theme may have been installed from another app meanwhile.
    rebuild()
  }

  override fun onSaveInstanceState(outState: Bundle) {
    super.onSaveInstanceState(outState)
    outState.putString(STATE_EXPORTING, exporting)
  }

  override fun onDestroy() {
    super.onDestroy()
    executor.shutdown()
  }

  private fun rebuild() {
    val context = requireContext()
    val screen = preferenceScreen
    screen.removeAll()
    val active = SoundThemes.active(context, prefs)

    screen.addPreference(action(context, getString(R.string.theme_create), null) { createTheme() })

    val installed = category(context, getString(R.string.sound_themes_installed_category))
    screen.addPreference(installed)
    for (theme in SoundThemes.installed(context)) {
      installed.addPreference(themeRow(context, theme, theme.id == active.id))
    }

    val install = category(context, getString(R.string.sound_themes_install_category))
    screen.addPreference(install)
    install.addPreference(
      action(
        context,
        getString(R.string.title_pref_sound_theme_install_file),
        getString(R.string.summary_pref_sound_theme_install_file),
      ) {
        launch { installFile.launch(PACK_TYPES) }
      }
    )
    install.addPreference(
      action(
        context,
        getString(R.string.title_pref_sound_theme_install_link),
        getString(R.string.summary_pref_sound_theme_install_link),
      ) {
        askForLink()
      }
    )
    SoundThemeSourcesScreen.directory?.let { directory ->
      install.addPreference(
        AccessibilitySuitePreference(context).apply {
          title = getString(R.string.sandfly_directory)
          fragment = directory.name
          isPersistent = false
          isIconSpaceReserved = false
        }
      )
    }
    SoundThemeSourcesScreen.screen?.let { sources ->
      install.addPreference(
        AccessibilitySuitePreference(context).apply {
          title = getString(R.string.title_pref_sound_theme_install_source)
          summary = getString(R.string.summary_pref_sound_theme_install_source)
          fragment = sources.name
          isPersistent = false
          isIconSpaceReserved = false
        }
      )
    }
    if (SoundThemeSourcesScreen.UPDATES) addUpdates(context, screen)
  }

  private var checking = false

  /** Automatic updates, Check for updates, and the updates that wait for the user. */
  private fun addUpdates(context: Context, screen: PreferenceScreen) {
    val updates = category(context, getString(R.string.sound_themes_updates_category))
    screen.addPreference(updates)
    updates.addPreference(
      AccessibilitySuiteSwitchPreference(context).apply {
        title = getString(R.string.sound_themes_auto_update)
        isPersistent = false
        isIconSpaceReserved = false
        isChecked = SoundThemeOrigins.isAutomatic(context)
        setOnPreferenceChangeListener { _, value ->
          SoundThemeOrigins.setAutomatic(context, value as Boolean)
          true
        }
      }
    )
    updates.addPreference(
      action(
        context,
        getString(if (checking) R.string.scripts_checking_updates else R.string.scripts_check_updates),
        null,
      ) {
        checkForUpdates()
      }
    )
    for (update in SoundThemeSourcesScreen.available(context)) {
      updates.addPreference(
        action(context, getString(R.string.script_update_available, update.name, update.version), null) {
          startActivity(SoundThemeInstallActivity.linkIntent(context, update.url, update.origin, update.tag))
        }
      )
    }
  }

  private fun checkForUpdates() {
    if (checking) return
    val context = requireContext()
    checking = true
    val started =
      SoundThemeSourcesScreen.check(context) { message ->
        checking = false
        if (!isAdded) return@check
        rebuild()
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
      }
    if (!started) {
      checking = false
      Toast.makeText(context, R.string.scripts_checking_updates, Toast.LENGTH_LONG).show()
    }
    rebuild()
  }

  private fun createTheme() {
    val context = requireContext()
    val form = ThemeForm(context)
    val name = form.field(R.string.theme_create_name, SoundThemeManifest.MAX_NAME_LENGTH)
    val description =
      form.field(R.string.theme_create_description, SoundThemeManifest.MAX_TEXT_LENGTH, true)
    val author = form.field(R.string.theme_create_author, SoundThemeManifest.MAX_NAME_LENGTH)
    val version = form.field(R.string.sound_theme_version, SoundThemeManifest.MAX_VERSION_LENGTH)
    val website = form.field(R.string.theme_create_website, SoundThemeManifest.MAX_TEXT_LENGTH).apply {
      inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
    }
    val dialog = AlertDialog.Builder(context)
      .setTitle(R.string.theme_create)
      .setView(ScrollView(context).apply { addView(form.view) })
      .setNegativeButton(android.R.string.cancel, null)
      .setPositiveButton(android.R.string.ok, null)
      .create()
    var creating = false
    dialog.setOnShowListener {
      dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
        if (creating) return@setOnClickListener
        val title = name.text.toString().trim()
        if (title.isEmpty()) {
          name.error = getString(R.string.theme_create_name_required)
          name.requestFocus()
          return@setOnClickListener
        }
        val manifest = SoundThemeManifest(
          name = title,
          description = description.text.toString().trim().ifEmpty { null },
          author = author.text.toString().trim().ifEmpty { null },
          version = version.text.toString().trim().ifEmpty { null },
          website = website.text.toString().trim().ifEmpty { null },
        )
        val app = context.applicationContext
        val activity = requireActivity()
        creating = true
        executor.execute {
          val duplicate = SoundThemes.theme(app, SoundThemes.idFor(title)) != null
          val draft =
            try {
              if (duplicate) null else SoundThemes.createDraft(app, manifest)
            } catch (e: IOException) {
              null
            } catch (e: RuntimeException) {
              null
            }
          activity.runOnUiThread {
            if (!isAdded || !dialog.isShowing) {
              draft?.let { executor.execute { SoundThemes.discardDraft(app, it.id) } }
              return@runOnUiThread
            }
            creating = false
            if (draft == null) {
              name.error = getString(
                if (duplicate) R.string.theme_create_duplicate else R.string.theme_create_save_failed
              )
              name.requestFocus()
              return@runOnUiThread
            }
            startActivity(Intent(context, ThemeDraftActivity::class.java)
              .putExtra(BasePreferencesActivity.FRAGMENT_NAME, ThemeSoundsFragment::class.java.name)
              .putExtra(BasePreferencesActivity.FRAGMENT_ARGS, Bundle().apply {
                putString(ThemeSoundsFragment.ARG_DRAFT, draft.id)
              }))
            dialog.dismiss()
          }
        }
      }
    }
    dialog.show()
    name.requestFocus()
  }

  /**
   * The row of [theme], which opens its screen. Its actions use the theme, open its sounds, save it
   * as a file, and remove it.
   */
  private fun themeRow(context: Context, theme: SoundTheme, inUse: Boolean): Preference {
    val actions = ArrayList<Pair<String, () -> Unit>>()
    if (!inUse) {
      actions +=
        getString(R.string.sound_theme_use) to
          {
            SoundThemes.activate(context, prefs, theme.id)
            rebuild()
          }
    }
    actions +=
      getString(R.string.title_pref_theme_sounds) to
        {
          open(ThemeSoundsFragment::class.java.name, ThemeSoundsFragment.ARG_THEME, theme.id)
        }
    actions +=
      getString(R.string.sound_theme_export) to
        {
          exporting = theme.id
          launch { exportFile.launch("${nameOf(context, theme)}.zip") }
        }
    if (!theme.isBuiltIn) {
      actions += getString(R.string.sound_theme_remove) to { confirmRemove(this, prefs, theme) { rebuild() } }
    }
    return ThemeRow(context, actions).apply {
      title = nameOf(context, theme)
      summary = summaryOf(context, theme, inUse)
      fragment = SoundThemeFragment::class.java.name
      extras.putString(SoundThemeFragment.ARG_THEME, theme.id)
      isPersistent = false
      isIconSpaceReserved = false
    }
  }

  private fun open(fragment: String, argument: String, value: String) {
    onPreferenceTreeClick(
      Preference(requireContext()).apply {
        this.fragment = fragment
        extras.putString(argument, value)
      }
    )
  }

  /** A theme's row, with [actions] in its actions menu. */
  private class ThemeRow(context: Context, private val actions: List<Pair<String, () -> Unit>>) :
    AccessibilitySuitePreference(context) {
    override fun onBindViewHolder(holder: PreferenceViewHolder) {
      super.onBindViewHolder(holder)
      // Rows are reused for other themes, so every bind replaces all the actions.
      for ((index, id) in ACTION_IDS.withIndex()) {
        val action = actions.getOrNull(index)
        if (action == null) {
          ViewCompat.removeAccessibilityAction(holder.itemView, id)
        } else {
          ViewCompat.replaceAccessibilityAction(
            holder.itemView,
            AccessibilityActionCompat(id, action.first),
            action.first,
          ) { _, _ ->
            action.second()
            true
          }
        }
      }
    }
  }

  private fun askForLink() {
    val context = requireContext()
    val field =
      KeyboardSafeEditText(context).apply {
        inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
        setHint(R.string.sound_theme_link_hint)
        isSingleLine = true
      }
    // Lines the field up with the dialog's message.
    val padding = (24 * context.resources.displayMetrics.density).toInt()
    val container =
      FrameLayout(context).apply {
        setPadding(padding, 0, padding, 0)
        addView(field)
      }
    AlertDialog.Builder(context)
      .setTitle(R.string.title_pref_sound_theme_install_link)
      .setMessage(R.string.sound_theme_link_message)
      .setView(container)
      .setPositiveButton(R.string.sound_theme_install) { _, _ ->
        val link = field.text.toString().trim()
        if (link.isNotEmpty()) {
          startActivity(SoundThemeInstallActivity.linkIntent(context, link))
        }
      }
      .setNegativeButton(android.R.string.cancel, null)
      .show()
    field.requestFocus()
  }

  private fun export(id: String, uri: Uri) {
    val context = requireContext().applicationContext
    val activity = requireActivity()
    executor.execute {
      val message = SoundThemeExport.message(context, prefs, id, uri)
      activity.runOnUiThread { if (isAdded) showMessage(message) }
    }
  }

  private fun launch(start: () -> Unit) {
    try {
      start()
    } catch (e: ActivityNotFoundException) {
      // Watches have no document picker.
      exporting = null
      showMessage(getString(R.string.sound_theme_no_picker))
    }
  }

  private fun showMessage(message: CharSequence) {
    AlertDialog.Builder(requireContext())
      .setMessage(message)
      .setPositiveButton(android.R.string.ok, null)
      .show()
  }

  private fun category(context: Context, title: CharSequence) =
    PreferenceCategory(context).apply {
      this.title = title
      isIconSpaceReserved = false
    }

  private fun action(
    context: Context,
    title: CharSequence,
    summary: CharSequence?,
    onClick: () -> Unit,
  ): Preference =
    AccessibilitySuitePreference(context).apply {
      this.title = title
      this.summary = summary
      isPersistent = false
      isIconSpaceReserved = false
      setOnPreferenceClickListener {
        onClick()
        true
      }
    }

  companion object {
    private const val STATE_EXPORTING = "exporting"
    private val ACTION_IDS =
      listOf(
        R.id.accessibility_custom_action_0,
        R.id.accessibility_custom_action_1,
        R.id.accessibility_custom_action_2,
        R.id.accessibility_custom_action_3,
      )
    private const val MIME_ZIP = "application/zip"

    // File managers do not all call ZIP files by the same type.
    @JvmField
    val PACK_TYPES = arrayOf(MIME_ZIP, "application/x-zip-compressed", "application/octet-stream")

    /** The name to show for [theme]: Backtalk's own is translated. */
    @JvmStatic
    fun nameOf(context: Context, theme: SoundTheme): String =
      if (theme.isBuiltIn) context.getString(R.string.sound_theme_backtalk)
      else theme.manifest.name

    private fun summaryOf(context: Context, theme: SoundTheme, inUse: Boolean): String {
      val parts = ArrayList<String>()
      if (inUse) parts += context.getString(R.string.sound_theme_in_use)
      if (theme.isBuiltIn) {
        parts += context.getString(R.string.sound_theme_backtalk_description)
      } else {
        theme.manifest.author?.let { parts += context.getString(R.string.sound_theme_by, it) }
        theme.manifest.description?.let { parts += it }
      }
      return parts.joinToString("\n")
    }

    /** Describes a theme for the person choosing or installing it. */
    @JvmStatic
    fun describe(context: Context, manifest: SoundThemeManifest, soundCount: Int): String {
      val lines = ArrayList<String>()
      manifest.author?.let { lines += context.getString(R.string.sound_theme_by, it) }
      manifest.version?.let { lines += context.getString(R.string.sound_theme_version_value, it) }
      manifest.description?.let { lines += it }
      val vibrations = manifest.vibrations.size
      lines +=
        context.resources.getQuantityString(R.plurals.sound_theme_sounds, soundCount, soundCount) +
          " " +
          context.resources.getQuantityString(R.plurals.sound_theme_vibrations, vibrations, vibrations)
      manifest.controlSounds?.let {
        lines +=
          context.getString(
            if (it) R.string.sound_theme_control_sounds_on else R.string.sound_theme_control_sounds_off
          )
      }
      manifest.license?.let { lines += context.getString(R.string.sound_theme_license, it) }
      manifest.website?.let { lines += it }
      return lines.joinToString("\n\n")
    }
  }
}

/** Text fields with a label above each, lined up with a dialog's message. */
internal class ThemeForm(private val context: Context) {
  val view =
    LinearLayout(context).apply {
      orientation = LinearLayout.VERTICAL
      val padding = (24 * context.resources.displayMetrics.density).toInt()
      setPadding(padding, 0, padding, 0)
    }

  fun field(label: Int, limit: Int, multiline: Boolean = false): EditText {
    val input =
      KeyboardSafeEditText(context).apply {
        id = View.generateViewId()
        inputType =
          InputType.TYPE_CLASS_TEXT or
            if (multiline) InputType.TYPE_TEXT_FLAG_MULTI_LINE
            else InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        isSingleLine = !multiline
        filters = arrayOf(InputFilter.LengthFilter(limit))
      }
    view.addView(TextView(context).apply { setText(label); labelFor = input.id })
    view.addView(input)
    return input
  }
}
