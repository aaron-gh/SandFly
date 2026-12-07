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

package io.github.aaron_gh.sandfly.screenreader.soundthemes

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.accessibility.AccessibilityEvent
import android.webkit.MimeTypeMap
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.view.ViewCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat
import androidx.core.view.accessibility.AccessibilityViewCommand
import androidx.preference.Preference
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceScreen
import androidx.preference.PreferenceViewHolder
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySuiteListPreference
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySuitePreference
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySuiteSwitchPreference
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.controlsounds.ControlSounds
import io.github.aaron_gh.sandfly.screenreader.controlsounds.ControlSoundsSettings
import io.github.aaron_gh.sandfly.screenreader.individualfeedback.FeedbackItem
import io.github.aaron_gh.sandfly.screenreader.individualfeedback.IndividualFeedbackSettings
import io.github.aaron_gh.sandfly.screenreader.individualfeedback.SoundPreview
import io.github.aaron_gh.sandfly.screenreader.preference.base.SandFlyBaseFragment
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import java.io.IOException
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * A row for each of Backtalk's sounds in a theme, where the user can choose a sound file to play in
 * its place. The theme is a draft ([ARG_DRAFT]), an installed theme ([ARG_THEME]), which stays out
 * of use while it is changed, or else the theme in use. Files are copied in on a background thread.
 */
class ThemeSoundsFragment : SandFlyBaseFragment() {
  private var draftId: String? = null
  private var themeId: String? = null
  private var closing = false
  private var discardDialog: AlertDialog? = null
  private lateinit var prefs: SharedPreferences
  private val soundPreview = SoundPreview()
  internal val executor: ExecutorService = Executors.newSingleThreadExecutor()
  private val rows = ArrayList<SoundRow>()
  private var resetPreference: Preference? = null

  // The item a sound file is being chosen for, kept in case the screen is recreated meanwhile.
  private var choosingFor: String? = null

  private val chooseSound: ActivityResultLauncher<Array<String>> =
    registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      val item = SoundThemes.SOUNDS.firstOrNull { it.key == choosingFor }
      choosingFor = null
      if (uri != null && item != null) setSound(item, uri)
    }

  private val chooseFolder: ActivityResultLauncher<Uri?> =
    registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { tree ->
      val item = SoundThemes.SOUNDS.firstOrNull { it.key == choosingFor }
      choosingFor = null
      if (tree == null || item == null || closing || !available()) return@registerForActivityResult
      if (SoundFolder.remember(requireContext(), settings(), tree)) {
        showFolder(item, tree, FolderLevel(SoundFolder.rootId(tree), null))
      } else {
        showMessage(getString(R.string.theme_sound_folder_failed))
      }
    }

  // Plays the file in accessibility focus in the list of a sound folder.
  private var folderPlayer: FolderSoundPlayer? = null
  private var folderDialog: AlertDialog? = null

  private val exportTheme = registerForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
    if (uri != null) {
      val context = requireContext().applicationContext
      val activity = requireActivity()
      val id = SoundThemes.activeId(prefs)
      if (!closing && available()) executor.execute {
        val message = SoundThemeExport.message(context, prefs, id, uri)
        activity.runOnUiThread { if (isAdded && !closing) showMessage(message) }
      }
    }
  }

  public override fun getTitle(): CharSequence {
    val context = requireContext()
    val id = arguments?.getString(ARG_DRAFT) ?: arguments?.getString(ARG_THEME)
    val theme = if (id != null) SoundThemes.theme(context, id) else
      SoundThemes.active(context, SharedPreferencesUtils.getSharedPreferences(context))
    // A draft that is gone closes the editor on resume.
    if (theme == null) return getString(R.string.theme_create)
    return getString(R.string.title_pref_theme_sounds_of, SoundThemesFragment.nameOf(context, theme))
  }

  override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
    val context = requireContext()
    draftId = arguments?.getString(ARG_DRAFT)
    themeId = arguments?.getString(ARG_THEME)
    val settings = SharedPreferencesUtils.getSharedPreferences(context)
    prefs = draftId?.let { id ->
      context.createDeviceProtectedStorageContext().getSharedPreferences(SoundThemes.draftPreferencesName(id), Context.MODE_PRIVATE).apply {
        edit().putString(SoundThemes.PREF_ACTIVE, id).apply()
      }
    } ?: themeId?.let { id ->
      // The theme in use is changed through SandFly's settings, so that its changes are heard.
      if (SoundThemes.activeId(settings) == id) settings
      else SoundThemes.editorPreferences(context, id)
    } ?: settings
    choosingFor = savedInstanceState?.getString(STATE_CHOOSING_FOR)
    // Like every settings screen, so that nothing is ever saved outside Backtalk's settings.
    preferenceManager.setStorageDeviceProtected()
    draftId?.let { preferenceManager.sharedPreferencesName = SoundThemes.draftPreferencesName(it) }
    val screen = preferenceManager.createPreferenceScreen(context)
    preferenceScreen = screen

    if (draftId != null) {
      fun action(title: Int, click: () -> Unit) {
        screen.addPreference(AccessibilitySuitePreference(context).apply {
          setTitle(title)
          isPersistent = false
          isIconSpaceReserved = false
          setOnPreferenceClickListener { click(); true }
        })
      }
      requireActivity().onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() { confirmDiscard() }
      })
      action(R.string.theme_create_save) { saveDraft() }
      action(R.string.sound_theme_export) {
        try {
          val theme = resolveTheme() ?: return@action
          if (!closing) exportTheme.launch("${theme.manifest.name}.zip")
        } catch (e: ActivityNotFoundException) {
          showMessage(getString(R.string.sound_theme_no_picker))
        }
      }
    }

    if (draftId != null) {
      screen.addPreference(AccessibilitySuiteSwitchPreference(context).apply {
        key = ControlSoundsSettings.PREF_ON
        isPersistent = false
        isChecked = prefs.getBoolean(key, false)
        setOnPreferenceChangeListener { _, value ->
          if (closing || !available()) return@setOnPreferenceChangeListener false
          prefs.edit().putBoolean(key, value as Boolean).apply()
          true
        }
        setTitle(R.string.title_pref_control_sounds)
        isIconSpaceReserved = false
      })
      screen.addPreference(AccessibilitySuiteListPreference(context).apply {
        key = ControlSoundsSettings.PREF_3D
        isPersistent = false
        value = prefs.getString(key, ControlSoundsSettings.VALUE_3D_WITH_HEADPHONES)
        setOnPreferenceChangeListener { _, value ->
          if (closing || !available()) return@setOnPreferenceChangeListener false
          prefs.edit().putString(key, value as String).apply()
          true
        }
        setTitle(R.string.title_pref_control_sounds_3d)
        setDialogTitle(R.string.title_pref_control_sounds_3d)
        setEntries(R.array.pref_control_sounds_3d_entries)
        setEntryValues(R.array.pref_control_sounds_3d_values)
        summary = "%s"
        isIconSpaceReserved = false
      })
      screen.addPreference(AccessibilitySuiteSwitchPreference(context).apply {
        key = ControlSoundsSettings.PREF_SPEAK_ROLES
        isPersistent = false
        isChecked = prefs.getBoolean(key, false)
        setOnPreferenceChangeListener { _, value ->
          if (closing || !available()) return@setOnPreferenceChangeListener false
          prefs.edit().putBoolean(key, value as Boolean).apply()
          true
        }
        setTitle(R.string.title_pref_control_sounds_speak_roles)
        isIconSpaceReserved = false
      })
      // Placed sounds and the kind of control only matter with control sounds on.
      for (key in listOf(ControlSoundsSettings.PREF_3D, ControlSoundsSettings.PREF_SPEAK_ROLES)) {
        findPreference<Preference>(key)?.dependency = ControlSoundsSettings.PREF_ON
      }
    }

    val reset =
      AccessibilitySuitePreference(context).apply {
        setTitle(R.string.title_pref_theme_sounds_reset)
        isPersistent = false
        isIconSpaceReserved = false
        setOnPreferenceClickListener {
          confirmReset()
          true
        }
      }
    screen.addPreference(reset)
    resetPreference = reset

    rows.clear()
    // SandFly's own sounds, and then the events that play only a sound the theme gives them, by
    // topic.
    addSounds(
      screen,
      getString(R.string.theme_sounds_category),
      SoundThemes.SOUNDS.filterNot { EventSounds.isEventSound(it) },
    )
    for (group in EventSounds.GROUPS) {
      addSounds(screen, getString(group.title), group.items)
    }
    refresh()
  }

  /** Adds a category titled [title] with a row for each of [items]. */
  private fun addSounds(screen: PreferenceScreen, title: CharSequence, items: List<FeedbackItem>) {
    val context = requireContext()
    val sounds =
      PreferenceCategory(context).apply {
        this.title = title
        isIconSpaceReserved = false
      }
    screen.addPreference(sounds)
    for (item in items) {
      // An event without a sound of SandFly's own has nothing to go back to: removing its sound
      // is setting it to no sound.
      val eventSound = hasNoBuiltInSound(item)
      val row =
        SoundRow(
          context,
          item,
          preview = { preview(item) },
          setNone = {
            if (!closing && available()) {
              if (eventSound) SoundThemes.removeSound(context, prefs, item)
              else SoundThemes.setNone(context, prefs, item)
              refresh()
            }
          },
          resetDefault = {
            if (!closing && available()) {
              SoundThemes.removeSound(context, prefs, item)
              refresh()
            }
          },
          chooseFile = { if (!closing && available()) launchChooser(item) },
          canPreview = {
            val theme = currentTheme()
            theme != null &&
              !SoundThemes.isNone(theme, item) &&
              (!eventSound || SoundThemes.soundFiles(theme)[item.key] != null)
          },
          isNone = { currentTheme()?.let { isSilent(it, item) } ?: false },
          canReset = {
            val theme = currentTheme()
            !eventSound &&
              theme != null &&
              (SoundThemes.soundFiles(theme)[item.key] != null || SoundThemes.isNone(theme, item))
          },
        )
      row.setOnPreferenceClickListener {
        showChoices(item)
        true
      }
      sounds.addPreference(row)
      rows += row
    }
  }

  /**
   * Whether [item] plays no sound in [theme]: set to no sound, or, for an event without a sound of
   * SandFly's own, without a sound file.
   */
  private fun isSilent(
    theme: SoundTheme,
    item: FeedbackItem,
    files: Map<String, java.io.File>? = null,
  ): Boolean =
    SoundThemes.isNone(theme, item) ||
      (hasNoBuiltInSound(item) && (files ?: SoundThemes.soundFiles(theme))[item.key] == null)

  /** Whether [item] has no sound of SandFly's own, so it plays only a file of the theme. */
  private fun hasNoBuiltInSound(item: FeedbackItem): Boolean =
    EventSounds.isEventSound(item) || item.key in IndividualFeedbackSettings.NO_BUILT_IN_SOUND

  override fun onSaveInstanceState(outState: Bundle) {
    super.onSaveInstanceState(outState)
    outState.putString(STATE_CHOOSING_FOR, choosingFor)
  }

  override fun onPause() {
    super.onPause()
    soundPreview.stop()
    folderPlayer?.stop()
  }

  override fun onDestroy() {
    super.onDestroy()
    discardDialog?.dismiss()
    folderDialog?.dismiss()
    folderPlayer?.shutdown()
    folderPlayer = null
    executor.shutdown()
  }

  override fun onResume() {
    super.onResume()
    if (::prefs.isInitialized) available()
  }

  /**
   * Whether the draft or installed theme being edited, if any, is still there, and marks a draft as
   * in use so that it is kept. If it is gone, closes the editor.
   */
  private fun available(): Boolean {
    val context = context ?: return false
    themeId?.let { id ->
      if (SoundThemes.theme(context, id) != null) return true
      if (!closing) {
        // Removed meanwhile; its changes must not go to another theme.
        closing = true
        activity?.onBackPressedDispatcher?.onBackPressed()
      }
      return false
    }
    val id = draftId ?: return true
    if (SoundThemes.touchDraft(context, id)) return true
    if (!closing) {
      closing = true
      Toast.makeText(context, R.string.theme_create_draft_missing, Toast.LENGTH_LONG).show()
      requireActivity().finish()
    }
    return false
  }

  /** The theme being edited, or null if it is gone, without closing the editor. */
  private fun currentTheme(): SoundTheme? {
    val context = context ?: return null
    val id = draftId ?: themeId ?: return SoundThemes.active(context, prefs)
    return SoundThemes.theme(context, id)
  }

  /** The theme being edited, or null if it is gone. */
  private fun resolveTheme(): SoundTheme? {
    if (!available()) return null
    val context = requireContext()
    val id = draftId ?: themeId ?: return SoundThemes.active(context, prefs)
    return SoundThemes.theme(context, id)
  }

  private fun preview(item: FeedbackItem) {
    if (!closing && available()) soundPreview.play(requireContext(), prefs, item)
  }

  private fun saveDraft() {
    if (closing || !available()) return
    closing = true
    val activity = requireActivity()
    val app = requireContext().applicationContext
    val id = draftId!!
    executor.execute {
      var published = false
      try {
        SoundThemes.saveSettings(app, prefs)
        val saved = SoundThemes.saveDraft(app, id)
        published = true
        SoundThemes.activate(app, SharedPreferencesUtils.getSharedPreferences(app), saved.id)
      } catch (error: IOException) {
        if (!published) activity.runOnUiThread {
          closing = false
          if (isAdded && available()) {
            if (error is SoundThemes.DuplicateThemeException) askForNewName()
            else showMessage(getString(R.string.theme_create_save_failed))
          }
        }
      } catch (error: RuntimeException) {
        if (!published) activity.runOnUiThread {
          closing = false
          if (isAdded) showMessage(getString(R.string.theme_create_save_failed))
        }
      } finally {
        // The draft no longer exists after publishing, even if activation failed.
        if (published) activity.runOnUiThread { activity.finish() }
      }
    }
  }

  private fun askForNewName() {
    val context = requireContext()
    val form = ThemeForm(context)
    val input = form.field(R.string.theme_create_name, SoundThemeManifest.MAX_NAME_LENGTH).apply {
      setText(resolveTheme()?.manifest?.name)
    }
    val dialog = AlertDialog.Builder(context)
      .setTitle(R.string.theme_create_duplicate).setView(form.view)
      .setNegativeButton(android.R.string.cancel, null)
      .setPositiveButton(android.R.string.ok, null).create()
    var renaming = false
    dialog.setOnShowListener {
      dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
        if (renaming || closing || !available()) return@setOnClickListener
        val name = input.text.toString().trim()
        if (name.isEmpty()) {
          input.error = getString(R.string.theme_create_name_required)
          input.requestFocus()
          return@setOnClickListener
        }
        val app = context.applicationContext
        val activity = requireActivity()
        val id = draftId!!
        renaming = true
        executor.execute {
          val renamed =
            try {
              SoundThemes.renameDraft(app, id, name)
              true
            } catch (error: IOException) {
              false
            }
          activity.runOnUiThread {
            if (!isAdded || closing) return@runOnUiThread
            renaming = false
            if (renamed) {
              dialog.dismiss()
              saveDraft()
            } else if (available()) {
              showMessage(getString(R.string.theme_create_save_failed))
            }
          }
        }
      }
    }
    dialog.show()
    input.requestFocus()
  }

  private fun confirmDiscard() {
    if (closing || discardDialog?.isShowing == true) return
    discardDialog = AlertDialog.Builder(requireContext())
      .setTitle(R.string.theme_create_discard_title)
      .setPositiveButton(R.string.theme_create_discard) { _, _ ->
        closing = true
        val app = requireContext().applicationContext
        val activity = requireActivity()
        val id = draftId!!
        // Finish copying any chosen sounds before deleting the draft.
        executor.execute {
          SoundThemes.discardDraft(app, id)
          activity.runOnUiThread { activity.finish() }
        }
      }
      .setNegativeButton(R.string.theme_create_keep_editing, null)
      .show()
  }

  /** Shows which sounds the theme replaces, and offers resetting only when it replaces some. */
  private fun refresh() {
    val context = context ?: return
    val theme = resolveTheme() ?: return
    val custom = SoundThemes.soundFiles(theme)
    if (draftId != null && !prefs.contains(ControlSoundsSettings.PREF_ON)) {
      findPreference<AccessibilitySuiteSwitchPreference>(ControlSoundsSettings.PREF_ON)?.isChecked =
        custom.keys.any { it in ControlSounds.SOUNDS }
    }
    for (row in rows) {
      row.summary =
        context.getString(
          when {
            isSilent(theme, row.item, custom) -> R.string.theme_sound_summary_no_sound
            row.item.key in custom -> R.string.theme_sound_summary_custom
            else -> R.string.theme_sound_summary_default
          }
        )
    }
    val hasCustomModifications = custom.isNotEmpty() || theme.manifest.sounds.isNotEmpty()
    resetPreference?.isEnabled = hasCustomModifications
  }

  private fun showChoices(item: FeedbackItem) {
    val context = requireContext()
    if (closing || !available()) return
    val theme = resolveTheme() ?: return
    val eventSound = hasNoBuiltInSound(item)
    val isNone = isSilent(theme, item)
    val silent = isNone
    val hasCustom = SoundThemes.soundFiles(theme)[item.key] != null
    val choices = ArrayList<Pair<Int, () -> Unit>>()
    choices +=
      R.string.theme_sound_choose to
        {
          launchChooser(item)
        }
    choices += R.string.theme_sound_choose_from_folder to { chooseFromFolder(item) }
    val folder = SoundFolder.folder(settings())
    if (folder != null) {
      choices += R.string.theme_sound_change_folder to { pickFolder(item, folder) }
    }
    if (!silent) {
      choices += R.string.theme_sound_preview to { preview(item) }
    }
    if (!silent) {
      choices +=
        R.string.theme_sound_none to
          {
            if (!closing && available()) {
              if (eventSound) SoundThemes.removeSound(context, prefs, item)
              else SoundThemes.setNone(context, prefs, item)
              refresh()
            }
          }
    }
    if (!eventSound && (hasCustom || isNone)) {
      choices +=
        R.string.theme_sound_use_default to
          {
            if (!closing && available()) {
              SoundThemes.removeSound(context, prefs, item)
              refresh()
            }
          }
    }
    AlertDialog.Builder(context)
      .setTitle(getString(R.string.theme_sound_dialog_title, getString(item.title), item.key))
      .setItems(choices.map { getString(it.first) }.toTypedArray()) { _, which ->
        choices[which].second()
      }
      .setNegativeButton(android.R.string.cancel, null)
      .show()
  }

  private fun launchChooser(item: FeedbackItem) {
    choosingFor = item.key
    try {
      chooseSound.launch(SOUND_TYPES)
    } catch (e: ActivityNotFoundException) {
      // Watches have no document picker.
      choosingFor = null
      showMessage(getString(R.string.sound_theme_no_picker))
    }
  }

  /** SandFly's settings, where the sound folder is kept for every theme and draft. */
  private fun settings(): SharedPreferences =
    SharedPreferencesUtils.getSharedPreferences(requireContext())

  /** Lists the sound folder, or picks one first if there is none or it can't be read any more. */
  private fun chooseFromFolder(item: FeedbackItem) {
    if (closing || !available()) return
    val context = requireContext()
    val tree = SoundFolder.folder(settings())
    val root =
      try {
        tree?.takeIf { SoundFolder.hasAccess(context, it) }?.let(SoundFolder::rootId)
      } catch (e: IllegalArgumentException) {
        // Not a folder URI.
        null
      }
    if (tree == null || root == null) {
      if (tree != null) SoundFolder.forget(context, settings())
      pickFolder(item, null)
    } else {
      showFolder(item, tree, FolderLevel(root, null))
    }
  }

  private fun pickFolder(item: FeedbackItem, initial: Uri?) {
    if (closing || !available()) return
    choosingFor = item.key
    try {
      chooseFolder.launch(initial)
    } catch (e: ActivityNotFoundException) {
      choosingFor = null
      showMessage(getString(R.string.sound_theme_no_picker))
    }
  }

  /** Reads a folder on a background thread, then lists it. */
  private fun showFolder(item: FeedbackItem, tree: Uri, level: FolderLevel) {
    if (closing || !available()) return
    val app = requireContext().applicationContext
    val activity = requireActivity()
    executor.execute {
      val listing = SoundFolder.list(app, tree, level.documentId)
      activity.runOnUiThread {
        if (!isAdded || closing) return@runOnUiThread
        when {
          listing != null -> showListing(item, tree, level, listing)
          level.parent == null -> {
            // Revoked, or removed: the folder is picked again.
            SoundFolder.forget(app, settings())
            pickFolder(item, null)
          }
          else -> showMessage(getString(R.string.theme_sound_folder_failed))
        }
      }
    }
  }

  /**
   * Lists the sound files and subfolders of a folder. The file in accessibility focus plays, and
   * choosing a file uses it for [item].
   */
  private fun showListing(item: FeedbackItem, tree: Uri, level: FolderLevel, listing: SoundFolder.Listing) {
    if (!available()) return
    val builder = AlertDialog.Builder(requireContext())
    val title = listing.name ?: getString(R.string.theme_sound_choose_from_folder)
    if (listing.entries.isEmpty() && level.parent == null) {
      builder
        .setTitle(title)
        .setMessage(R.string.theme_sound_folder_empty)
        .setPositiveButton(android.R.string.ok, null)
        .setNeutralButton(R.string.theme_sound_change_folder) { _, _ -> pickFolder(item, tree) }
        .show()
      return
    }
    val player = folderPlayer ?: FolderSoundPlayer(requireContext()).also { folderPlayer = it }
    // Null for the row that goes to the parent folder.
    val entries = ArrayList<SoundFolder.Entry?>()
    val labels = ArrayList<String>()
    if (level.parent != null) {
      entries += null
      labels += getString(R.string.theme_sound_parent_folder)
    }
    for (entry in listing.entries) {
      entries += entry
      labels += if (entry.isFolder) getString(R.string.theme_sound_folder_entry, entry.name) else entry.name
    }
    fun fileAt(position: Int): Uri? =
      entries.getOrNull(position)?.takeUnless { it.isFolder }?.let { SoundFolder.documentUri(tree, it.documentId) }
    val playOnFocus =
      object : View.AccessibilityDelegate() {
        override fun sendAccessibilityEvent(host: View, eventType: Int) {
          super.sendAccessibilityEvent(host, eventType)
          val file = (host.tag as? Int)?.let(::fileAt)
          when (eventType) {
            AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED ->
              if (file != null) player.play(file) else player.stop()
            AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUS_CLEARED ->
              if (file != null && player.playing == file) player.stop()
          }
        }
      }
    val adapter =
      object : ArrayAdapter<String>(builder.context, android.R.layout.simple_list_item_1, labels) {
        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View =
          super.getView(position, convertView, parent).apply {
            // Rows are reused for other positions as the list scrolls.
            tag = position
            setAccessibilityDelegate(playOnFocus)
          }
      }
    val dialog =
      builder
        .setTitle(title)
        .setAdapter(adapter) { _, which ->
          player.stop()
          if (closing || !available()) return@setAdapter
          val entry = entries.getOrNull(which)
          when {
            entry == null -> level.parent?.let { showFolder(item, tree, it) }
            entry.isFolder -> showFolder(item, tree, FolderLevel(entry.documentId, level))
            else -> setSound(item, SoundFolder.documentUri(tree, entry.documentId))
          }
        }
        .setNegativeButton(android.R.string.cancel, null)
        .create()
    // Back goes up to the parent folder.
    dialog.setOnKeyListener { _, keyCode, event ->
      val parent = level.parent
      if (keyCode != KeyEvent.KEYCODE_BACK || parent == null) return@setOnKeyListener false
      if (event.action == KeyEvent.ACTION_UP && !event.isCanceled) {
        dialog.dismiss()
        showFolder(item, tree, parent)
      }
      true
    }
    dialog.setOnDismissListener {
      player.stop()
      if (folderDialog === dialog) folderDialog = null
    }
    folderDialog?.dismiss()
    folderDialog = dialog
    dialog.show()
  }

  private fun confirmReset() {
    val context = requireContext()
    AlertDialog.Builder(context)
      .setMessage(R.string.theme_sounds_reset_confirm)
      .setPositiveButton(R.string.theme_sounds_reset_button) { _, _ ->
        if (!closing && available()) {
          SoundThemes.removeAllSounds(context, prefs)
          refresh()
        }
      }
      .setNegativeButton(android.R.string.cancel, null)
      .show()
  }

  private fun setSound(item: FeedbackItem, uri: Uri) {
    if (closing || !available()) return
    val context = requireContext().applicationContext
    val extension = extensionOf(context, uri)
    val activity = requireActivity()
    executor.execute {
      val result =
        try {
          context.contentResolver.openInputStream(uri)?.use {
            SoundThemes.setSound(context, prefs, item, it, extension)
          } ?: SoundThemes.Result.FAILED
        } catch (e: IOException) {
          SoundThemes.Result.FAILED
        } catch (e: RuntimeException) {
          // Another app's provider can throw anything, such as SecurityException.
          SoundThemes.Result.FAILED
        }
      activity.runOnUiThread {
        if (!isAdded || closing) return@runOnUiThread
        refresh()
        when (result) {
          SoundThemes.Result.OK -> preview(item)
          SoundThemes.Result.TOO_LARGE -> showMessage(getString(R.string.theme_sound_too_large))
          SoundThemes.Result.NOT_AUDIO -> showMessage(getString(R.string.theme_sound_not_audio))
          SoundThemes.Result.FAILED -> showMessage(getString(R.string.theme_sound_failed))
        }
      }
    }
  }

  private fun showMessage(message: CharSequence) {
    AlertDialog.Builder(requireContext())
      .setMessage(message)
      .setPositiveButton(android.R.string.ok, null)
      .show()
  }

  /** Returns the extension of a chosen file, from its name, or else from its type. */
  private fun extensionOf(context: Context, uri: Uri): String {
    val name =
      try {
        context.contentResolver
          .query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
          ?.use { if (it.moveToFirst()) it.getString(0) else null }
      } catch (e: RuntimeException) {
        null
      }
    SoundThemes.extensionOf(name)?.let {
      return it
    }
    val type = context.contentResolver.getType(uri)
    val fromType = type?.let { MimeTypeMap.getSingleton().getExtensionFromMimeType(it) }
    return SoundThemes.extensionOf("sound.$fromType") ?: DEFAULT_EXTENSION
  }

  /** A folder in the sound folder, with the folders above it up to the one that was picked. */
  private class FolderLevel(val documentId: String, val parent: FolderLevel?)

  /** A row for one sound, with accessibility actions. */
  private class SoundRow(
    context: Context,
    val item: FeedbackItem,
    private val preview: () -> Unit,
    private val setNone: () -> Unit,
    private val resetDefault: () -> Unit,
    private val chooseFile: () -> Unit,
    private val canPreview: () -> Boolean,
    private val isNone: () -> Boolean,
    private val canReset: () -> Boolean,
  ) : AccessibilitySuitePreference(context) {
    init {
      key = "pref_theme_sound_${item.key}"
      isPersistent = false
      isIconSpaceReserved = false
      setTitle(item.title)
    }

    override fun onBindViewHolder(holder: PreferenceViewHolder) {
      super.onBindViewHolder(holder)
      // Rows are reused for other sounds, so every bind replaces the action.
      if (canPreview()) {
        val previewLabel = context.getString(R.string.theme_sound_preview)
        ViewCompat.replaceAccessibilityAction(
          holder.itemView,
          AccessibilityActionCompat(ACTION_PREVIEW, previewLabel),
          previewLabel,
          AccessibilityViewCommand { _, _ ->
            preview()
            true
          },
        )
      } else {
        ViewCompat.removeAccessibilityAction(holder.itemView, ACTION_PREVIEW)
      }

      if (!isNone()) {
        val noneLabel = context.getString(R.string.theme_sound_action_set_none)
        ViewCompat.replaceAccessibilityAction(
          holder.itemView,
          AccessibilityActionCompat(ACTION_NONE, noneLabel),
          noneLabel,
          AccessibilityViewCommand { _, _ ->
            setNone()
            true
          },
        )
      } else {
        ViewCompat.removeAccessibilityAction(holder.itemView, ACTION_NONE)
      }

      if (canReset()) {
        val resetLabel = context.getString(R.string.theme_sound_use_default)
        ViewCompat.replaceAccessibilityAction(
          holder.itemView,
          AccessibilityActionCompat(ACTION_RESET, resetLabel),
          resetLabel,
          AccessibilityViewCommand { _, _ ->
            resetDefault()
            true
          },
        )
      } else {
        ViewCompat.removeAccessibilityAction(holder.itemView, ACTION_RESET)
      }

      val chooseLabel = context.getString(R.string.theme_sound_choose)
      ViewCompat.replaceAccessibilityAction(
        holder.itemView,
        AccessibilityActionCompat(ACTION_CHOOSE, chooseLabel),
        chooseLabel,
        AccessibilityViewCommand { _, _ ->
          chooseFile()
          true
        },
      )
    }
  }

  companion object {
    const val ARG_DRAFT = "theme_draft"
    /** The installed theme to change, in use or not. */
    const val ARG_THEME = "theme_id"
    val ACTION_PREVIEW = R.id.accessibility_custom_action_0
    val ACTION_NONE = R.id.accessibility_custom_action_1
    val ACTION_RESET = R.id.accessibility_custom_action_2
    val ACTION_CHOOSE = R.id.accessibility_custom_action_3
    const val STATE_CHOOSING_FOR = "choosing_for"
    const val DEFAULT_EXTENSION = "wav"
    val SOUND_TYPES = arrayOf("audio/*", "application/ogg")

    fun isControlSound(item: FeedbackItem): Boolean = item.key in ControlSounds.SOUNDS
  }
}
