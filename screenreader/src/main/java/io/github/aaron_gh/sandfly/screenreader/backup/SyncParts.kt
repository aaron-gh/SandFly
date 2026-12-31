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

import android.content.Context
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import androidx.annotation.VisibleForTesting
import androidx.annotation.WorkerThread
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.commands.RemovedCommands
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.RepeatedSymbols
import io.github.aaron_gh.sandfly.screenreader.feedbackpolicy.SoundOrSpeech
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.TextInsideItemsSetting
import io.github.aaron_gh.sandfly.screenreader.gesture.AppGestures
import io.github.aaron_gh.sandfly.screenreader.gesture.ItemGestures
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureProfiles
import io.github.aaron_gh.sandfly.screenreader.labeling.LabelBackup
import io.github.aaron_gh.sandfly.screenreader.nvdaremote.NvdaRemotePrefs
import io.github.aaron_gh.sandfly.screenreader.selector.ReadingControlLists
import io.github.aaron_gh.sandfly.screenreader.selector.ReadingControlLetters
import io.github.aaron_gh.sandfly.screenreader.preference.ItemOrder
import io.github.aaron_gh.sandfly.screenreader.gesture.DefaultGestureProfiles
import io.github.aaron_gh.sandfly.screenreader.gesture.EdgeMenus
import io.github.aaron_gh.sandfly.screenreader.keyboard.KeymapBehaviors
import io.github.aaron_gh.sandfly.screenreader.commands.CommandMenus
import io.github.aaron_gh.sandfly.screenreader.commands.ListGrid
import io.github.aaron_gh.sandfly.screenreader.macros.Macros
import io.github.aaron_gh.sandfly.screenreader.monitor.ScreenAnnouncementSettings
import io.github.aaron_gh.sandfly.screenreader.scripting.ScriptHostFactory
import io.github.aaron_gh.sandfly.screenreader.soundthemes.SoundThemes
import io.github.aaron_gh.sandfly.screenreader.wallpaper.SandFlyWallpaperService
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.output.VoiceProfiles
import java.io.File
import java.io.IOException
import java.io.OutputStream
import java.security.MessageDigest
import org.json.JSONException
import org.json.JSONObject

/**
 * What Settings sync in SandFly Pro sends to the person's other devices and takes from them, in
 * parts that are synced or not each. Settings sync itself, which decides what changed where, is in
 * the SandFly Pro module.
 *
 * A values part is one JSON file of values by key, such as a setting by its storage, file and key,
 * which sync merges key by key: [values], [content], [parse] and [applyValues]. A files part has a
 * file for each item, such as a sound theme, which sync replaces whole: [files], [writeFile] and
 * [applyFile].
 *
 * Settings leave out what [SettingsBackup] leaves out of settings profiles (the state of this
 * phone, API keys, the updater's state), the parts that are settings of their own (profiles,
 * gestures and keyboard shortcuts in apps, macros, reading controls, reading control lists, the
 * SandFly menu, edge menus and keymaps' shortcuts), which profiles and reading control list are in
 * use, and preference files that hold content or state rather than settings.
 */
object SyncParts {
  enum class Part(val id: String, val files: Boolean = false) {
    SETTINGS("settings"),
    GESTURE_PROFILES("gesture_profiles"),
    APP_GESTURES("app_gestures"),
    MACROS("macros"),
    READING_CONTROLS("reading_controls"),
    READING_CONTROL_LISTS("reading_control_lists"),
    SANDFLY_MENU("sandfly_menu"),
    EDGE_MENUS("edge_menus"),
    KEYMAPS("keymaps"),
    VOICE_PROFILES("voice_profiles"),
    SETTINGS_PROFILES("settings_profiles"),
    LABELS("labels"),
    SCRIPTS("scripts"),
    SOUND_THEMES("sound_themes", files = true),
    WALLPAPER("wallpaper", files = true),
  }

  /** The item of a values part. */
  const val VALUES_ITEM = "values"

  /** The item of the wallpaper part. */
  const val WALLPAPER_ITEM = "image"

  private const val FORMAT = "sandfly-sync"
  private const val VERSION = 1

  /** The most values a synced file may hold. */
  private const val MAX_VALUES = 100_000

  /**
   * Preference files that hold content or state rather than settings: clipboard history, hidden
   * screen brightness, which settings categories are collapsed, scripts (their own part), script
   * updates and sound theme drafts; and the NVDA Remote channel key and trusted certificates.
   */
  private val SKIPPED_FILES =
    setOf("clipboard_history", "hidden_screen_brightness", "collapsible_categories", NvdaRemotePrefs.SECRETS)
  private val SKIPPED_FILE_PREFIXES = listOf("backtalk_script", "theme_editor_")

  /**
   * Settings that change with use or describe this phone, besides those settings profiles leave
   * out: timestamps and counters, what was last used, first-run and tutorial state, downloaded
   * models, braille keyboard calibration and braille display connections.
   */
  private val SKIPPED_KEYS =
    setOf(
      // Written each time the sound theme or its sounds change, which sync itself does.
      SoundThemes.PREF_CHANGED,
      GestureProfiles.ACTIVE_KEY,
      VoiceProfiles.PREF_ACTIVE,
      ReadingControlLists.IN_USE_KEY,
      "pref_a11y_volume_control_hint_times",
      "pref_gemini_repeat_opt_in_pop_key",
      "phone_permission_cancelled_version",
      "play_installer_reinstalled_build",
      "real_installer",
      "pref_current_selector_setting_key",
      "pref_audio_route_forced",
      // Set for 10 seconds each time the screen is hidden: see DimScreenActor.
      "hide_screen_unconfirmed",
      "pref_talkback_prefer_locale",
      "item_inspector_last_query",
      "item_inspector_last_app",
      "item_inspector_last_text",
      "item_inspector_last_sample",
      "pref_granular_editing_granularity",
      "pref_live_recognition_question",
      "pref_macro_values",
      "script_ai_review",
      "sandfly_tutorial_opened",
      "pref_sandfly_tutorial_lesson",
      "pref_sandfly_keyboard_tutorial_lesson",
      "has_training_page_switched",
      "pref_gesture_layout_chosen",
      "pref_gesture_layout_ask_pending",
      "shizuku_asked_at_start",
      "shizuku_addon_asked_at_start",
      "status_location_permission_requested",
      "pref_voice_commands_call_permission_asked",
      "pref_brailleime_auto_launch_tutorial",
      "pref_on_device_ai_model",
      "pref_on_device_ai_translation_model",
      "pref_translation_service_list_migrated",
      "pref_on_device_ai_processor",
      "pref_dictation_whisper_model",
      "pref_dictation_gigaam_model",
      "pref_dictation_parakeet_model",
      "pref_dictation_tinyasr_model",
      "pref_dictation_whisper_gpu",
      "pref_whisper_custom_model_name",
      "pref_gigaam_custom_model_name",
      "pref_external_displays_allowed",
      "pref_external_displays_denied",
      "pref_external_displays_signers",
      "connection_enabled_by_user",
      "auto_connect",
    )

  private val SKIPPED_KEY_PREFIXES =
    listOf("pref_sandfly_keyboard_recent_", "pref_brailleime_calibration_points_")

  /** The parts that are settings of the main file, by their keys, which Settings leaves out. */
  private val KEYS_OF: Map<Part, (String) -> Boolean> =
    mapOf(
      Part.GESTURE_PROFILES to { key ->
        key == GestureProfiles.KEY ||
          key == DefaultGestureProfiles.ADDED_KEY ||
          key == DefaultGestureProfiles.READING_CONTROLS_ADDED_KEY
      },
      // Gestures in apps, Keyboard shortcuts in apps and Gestures on items.
      Part.APP_GESTURES to { key -> key == AppGestures.KEY || key == ItemGestures.KEY },
      Part.MACROS to { key ->
        key == Macros.KEY ||
          key == Macros.FOLDERS_KEY ||
          key == ListGrid.MACROS_KEY ||
          key == ListGrid.MACRO_FOLDERS_KEY ||
          key == ListGrid.MACROS_COLUMNS_KEY ||
          key == ListGrid.MACRO_FOLDER_COLUMNS_KEY
      },
      // Which reading controls are on and their settings, their order, letters and custom ones.
      Part.READING_CONTROLS to { key ->
        key.startsWith("pref_selector_") ||
          key == ItemOrder.READING_CONTROLS_KEY ||
          key == CommandMenus.CONTROLS_KEY ||
          key.startsWith(ReadingControlLetters.PREF_PREFIX)
      },
      Part.READING_CONTROL_LISTS to { key -> key == ReadingControlLists.KEY },
      // The SandFly menu's items and order, and custom menus.
      Part.SANDFLY_MENU to { key ->
        key == CommandMenus.TREE_KEY ||
          key == CommandMenus.CUSTOM_KEY ||
          key == ListGrid.MENUS_KEY ||
          key == ListGrid.MENU_COLUMNS_KEY ||
          key == ItemOrder.SANDFLY_MENU_KEY ||
          key.startsWith("pref_show_context_menu_") ||
          key.endsWith("_menu_setting_key")
      },
      Part.EDGE_MENUS to { key -> key.startsWith(EdgeMenus.PREFIX) },
      // Each keymap's shortcuts, SandFly key and Keymap behavior, and custom keymaps. Which keymap
      // is in use is a setting.
      Part.KEYMAPS to { key ->
        key.contains("key_combo_model") ||
          key.startsWith(KeymapBehaviors.PREF_PREFIX) ||
          key.contains("key_combo_code") ||
          key.startsWith("pref_custom_keymap_") ||
          (key.startsWith("pref_") && key.endsWith("_keymap_trigger_modifier"))
      },
    )

  // ---------------------------------------------------------------------------------------------
  // Values parts

  /** The values of the values part [part] on this phone, by key. */
  @WorkerThread
  @Throws(IOException::class)
  fun values(context: Context, part: Part): Map<String, JSONObject> =
    when (part) {
      Part.SETTINGS, Part.VOICE_PROFILES, in KEYS_OF -> settingValues(context, part)
      Part.SETTINGS_PROFILES -> ItemFiles.syncSettingsProfiles(context)
      Part.LABELS -> LabelBackup.syncValues(context)
      Part.SCRIPTS -> ScriptHostFactory.syncValues(context)
      else -> throw IllegalArgumentException("${part.id} has files")
    }

  /** The synced file of [values]: the same values always give the same bytes. */
  @JvmStatic
  fun content(values: Map<String, JSONObject>): ByteArray {
    val sorted = JSONObject()
    for (key in values.keys.sorted()) sorted.put(key, values[key])
    return JSONObject()
      .put("format", FORMAT)
      .put("version", VERSION)
      .put("values", sorted)
      .toString()
      .toByteArray(Charsets.UTF_8)
  }

  /** The values of the synced file [bytes], or null when it isn't one this version reads. */
  @JvmStatic
  fun parse(bytes: ByteArray): Map<String, JSONObject>? =
    try {
      val root = JSONObject(bytes.decodeToString())
      if (root.optString("format") != FORMAT || root.optInt("version", 0) !in 1..VERSION) {
        null
      } else {
        val values = root.getJSONObject("values")
        if (values.length() > MAX_VALUES) {
          null
        } else {
          val map = LinkedHashMap<String, JSONObject>()
          for (key in values.keys()) map[key] = values.optJSONObject(key) ?: return null
          map
        }
      }
    } catch (e: JSONException) {
      null
    }

  /**
   * Sets each of [changes] in the values part [part], and removes those that are null. Values that
   * this phone can't take, such as a setting of another type, are left as they are.
   */
  @WorkerThread
  @Throws(IOException::class)
  fun applyValues(context: Context, part: Part, changes: Map<String, JSONObject?>) {
    if (changes.isEmpty()) return
    when (part) {
      Part.SETTINGS, Part.VOICE_PROFILES, in KEYS_OF -> writeSettingValues(context, part, changes)
      Part.SETTINGS_PROFILES -> ItemFiles.applySyncSettingsProfiles(context, changes)
      Part.LABELS -> LabelBackup.applySync(context, changes)
      Part.SCRIPTS -> ScriptHostFactory.applySync(context, changes)
      else -> throw IllegalArgumentException("${part.id} has files")
    }
  }

  /** The key of a setting: its storage, the exported name of its file, and its key. */
  @VisibleForTesting
  fun settingKey(storage: String, file: String, key: String): String = "$storage/$file/$key"

  /** The storage, file and key of [settingKey], or null when it isn't one. */
  @VisibleForTesting
  fun splitSettingKey(settingKey: String): Triple<String, String, String>? {
    val first = settingKey.indexOf('/')
    val second = if (first < 0) -1 else settingKey.indexOf('/', first + 1)
    if (first <= 0 || second <= first + 1 || second == settingKey.length - 1) return null
    return Triple(
      settingKey.substring(0, first),
      settingKey.substring(first + 1, second),
      settingKey.substring(second + 1),
    )
  }

  private fun settingValues(context: Context, part: Part): Map<String, JSONObject> =
    // Settings that profiles replace are synced as they are without the profiles.
    SettingsProfiles.readingBase(context) { base -> settingValues(context, part, base) }

  private fun settingValues(
    context: Context,
    part: Part,
    base: Map<String, Any?>,
  ): Map<String, JSONObject> {
    val values = LinkedHashMap<String, JSONObject>()
    for ((storage, storageContext) in SettingsBackup.storages(context)) {
      if (part != Part.SETTINGS && storage != SettingsBackup.DEVICE) continue
      for (name in SettingsBackup.prefsNames(context, storageContext)) {
        if (!isSyncedFile(context, part, name)) continue
        val exported = SettingsBackup.exportedName(context, name)
        val all = storageContext.getSharedPreferences(name, Context.MODE_PRIVATE).all
        val replaced = if (storage == SettingsBackup.DEVICE) base else emptyMap()
        val keys = LinkedHashSet(all.keys)
        for (profileKey in replaced.keys) {
          val (file, key) = SettingsBackup.splitProfileKey(profileKey) ?: continue
          if (file == exported) keys += key
        }
        for (key in keys) {
          if (!isSyncedSetting(context, part, name, key)) continue
          val profileKey = SettingsBackup.profileKey(exported, key)
          val value = if (profileKey in replaced) replaced[profileKey] else all[key]
          SettingsBackup.encode(value)?.let { values[settingKey(storage, exported, key)] = it }
        }
      }
    }
    return values
  }

  private fun isSyncedFile(context: Context, part: Part, name: String): Boolean =
    if (part == Part.SETTINGS) {
      name !in SKIPPED_FILES && SKIPPED_FILE_PREFIXES.none { name.startsWith(it) }
    } else {
      name == SettingsBackup.defaultName(context)
    }

  private fun isVoiceProfileKey(key: String) =
    key != VoiceProfiles.PREF_ACTIVE &&
      (VoiceProfiles.isProfileKey(key) || key == VoiceProfiles.PREF_NEXT_ID)

  /**
   * Whether a change to the setting [key] of the main preference file is synced in one of [parts].
   * A null [key], as when the file is cleared, counts as synced.
   */
  @JvmStatic
  fun isSyncedChange(context: Context, key: String?, parts: Collection<Part>): Boolean {
    if (key == null) return true
    val name = SettingsBackup.defaultName(context)
    return parts.any {
      (it == Part.SETTINGS || it == Part.VOICE_PROFILES || it in KEYS_OF) &&
        isSyncedSetting(context, it, name, key)
    }
  }

  /** Whether the setting [key] of the preference file [name] is in [part]. */
  private fun isSyncedSetting(context: Context, part: Part, name: String, key: String): Boolean {
    if (!isSyncedFile(context, part, name)) return false
    if (SettingsBackup.isLeftOut(context, name, key, forProfile = true)) return false
    val isDefault = name == SettingsBackup.defaultName(context)
    return when (part) {
      in KEYS_OF -> isDefault && KEYS_OF.getValue(part)(key)
      Part.VOICE_PROFILES -> isVoiceProfileKey(key)
      else ->
        key !in SKIPPED_KEYS &&
          SKIPPED_KEY_PREFIXES.none { key.startsWith(it) } &&
          (!isDefault || (KEYS_OF.values.none { it(key) } && !isVoiceProfileKey(key)))
    }
  }

  private class Edit(val prefs: SharedPreferences, val key: String, val value: Any?)

  private fun writeSettingValues(context: Context, part: Part, changes: Map<String, JSONObject?>) {
    val storages = SettingsBackup.storages(context).toMap()
    // Settings that profiles can hold, by profile key, and the others.
    val profileValues = LinkedHashMap<String, Any?>()
    val edits = mutableListOf<Edit>()
    for ((settingKey, json) in changes) {
      val (storage, file, key) = splitSettingKey(settingKey) ?: continue
      if (part != Part.SETTINGS && storage != SettingsBackup.DEVICE) continue
      val storageContext = storages[storage] ?: continue
      val name = SettingsBackup.importedName(context, file) ?: continue
      if (!isSyncedSetting(context, part, name, key)) continue
      val prefs = storageContext.getSharedPreferences(name, Context.MODE_PRIVATE)
      val value =
        if (json == null) null
        else SettingsBackup.decode(json)?.takeIf { SettingsBackup.fits(context, prefs, key, it) }
      if (json != null && value == null) continue
      val profileKey = SettingsBackup.profileKey(file, key)
      if (storage == SettingsBackup.DEVICE && SettingsBackup.isProfileKey(context, profileKey)) {
        profileValues[profileKey] = value
      } else {
        edits += Edit(prefs, key, value)
      }
    }
    if (profileValues.isEmpty() && edits.isEmpty()) return
    // Synced values are the settings without profiles: profiles in use and a profile being changed
    // keep their values.
    SettingsProfiles.writeBase(context, profileValues) {
      for ((prefs, group) in edits.groupBy { it.prefs }) {
        val editor = prefs.edit()
        for (edit in group) {
          @Suppress("UNCHECKED_CAST")
          when (val value = edit.value) {
            null -> editor.remove(edit.key)
            is Boolean -> editor.putBoolean(edit.key, value)
            is Int -> editor.putInt(edit.key, value)
            is Long -> editor.putLong(edit.key, value)
            is Float -> editor.putFloat(edit.key, value)
            is String -> editor.putString(edit.key, value)
            is Set<*> -> editor.putStringSet(edit.key, value as Set<String>)
          }
        }
        editor.commit()
      }
    }
    if (part != Part.VOICE_PROFILES) {
      // Settings from an earlier version can hold bindings of removed commands, in the settings
      // and in the parts split off from them, such as gestures in apps and keymaps.
      val prefs = SharedPreferencesUtils.getSharedPreferences(context)
      RemovedCommands.migrate(prefs, force = true)
      if (part == Part.SETTINGS) {
        ScreenAnnouncementSettings.migrateBattery(prefs)
        RepeatedSymbols.migrate(prefs)
        TextInsideItemsSetting.migrate(prefs)
        SoundOrSpeech.migrateAll(prefs)
      }
    }
  }

  // ---------------------------------------------------------------------------------------------
  // Files parts

  /** The items of the files part [part] on this phone, each with the SHA-256 of its files. */
  @WorkerThread
  @Throws(IOException::class)
  fun files(context: Context, part: Part): Map<String, String> =
    when (part) {
      Part.SOUND_THEMES -> {
        val prefs = SharedPreferencesUtils.getSharedPreferences(context)
        val themes = SoundThemes.backedUp(context)
        val active = SoundThemes.activeId(prefs)
        // The settings of the theme in use are in the preferences until they are saved to it, as
        // when it is written to a file: saved here, a change to them is a change to the theme.
        if (!SoundThemes.isDraft(active) && themes.any { it.id == active }) {
          SoundThemes.saveSettings(context, prefs)
        }
        themes.associate { it.id to fingerprint(it.directory) }
      }
      Part.WALLPAPER ->
        SandFlyWallpaperService.imageFile(context)
          .takeIf { it.isFile }
          ?.let { mapOf(WALLPAPER_ITEM to fingerprint(it)) }
          .orEmpty()
      else -> throw IllegalArgumentException("${part.id} has values")
    }

  /** Whether [item] can be an item of the files part [part]. */
  @JvmStatic
  fun isFileItem(part: Part, item: String): Boolean =
    when (part) {
      Part.SOUND_THEMES -> SoundThemes.isThemeId(item)
      Part.WALLPAPER -> item == WALLPAPER_ITEM
      else -> false
    }

  /** Writes the item [item] of [part] to [output]. */
  @WorkerThread
  @Throws(IOException::class)
  fun writeFile(context: Context, part: Part, item: String, output: OutputStream) {
    when (part) {
      Part.SOUND_THEMES -> {
        val prefs = SharedPreferencesUtils.getSharedPreferences(context)
        SoundThemes.export(context, prefs, item, output)
      }
      Part.WALLPAPER ->
        SandFlyWallpaperService.imageFile(context).inputStream().use { it.copyTo(output) }
      else -> throw IllegalArgumentException("${part.id} has values")
    }
  }

  /**
   * Makes [file] the item [item] of [part], replacing the item on this phone, or deletes the item
   * when [file] is null. A file that isn't an item of the part changes nothing.
   */
  @WorkerThread
  @Throws(IOException::class)
  fun applyFile(context: Context, part: Part, item: String, file: File?) {
    if (!isFileItem(part, item)) throw IOException("Bad item $item")
    when (part) {
      Part.SOUND_THEMES -> {
        val prefs = SharedPreferencesUtils.getSharedPreferences(context)
        if (file == null) {
          SoundThemes.deleteSynced(context, prefs, item)
          return
        }
        val staged =
          try {
            SoundThemes.stage(context, file, item)
          } catch (e: SoundThemes.NotAThemeException) {
            throw IOException("Not a sound theme", e)
          }
        try {
          SoundThemes.restore(context, staged, item)
        } finally {
          SoundThemes.discard(staged)
        }
        // The settings of the theme in use are in the preferences.
        if (SoundThemes.activeId(prefs) == item) {
          SoundThemes.activate(context, prefs, item, saveCurrent = false)
        }
      }
      Part.WALLPAPER -> {
        if (file == null) {
          SandFlyWallpaperService.imageFile(context).delete()
          Handler(Looper.getMainLooper()).post { SandFlyWallpaperService.redraw() }
        } else {
          SettingsBackup.restoreWallpaper(context, file)
        }
      }
      else -> throw IllegalArgumentException("${part.id} has values")
    }
  }

  /** Has SandFly read again what [parts] changed: themes, scripts and keyboard shortcuts. */
  @WorkerThread
  fun afterChanges(context: Context, parts: Set<Part>) {
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    if (Part.SOUND_THEMES in parts || Part.SETTINGS in parts) SoundThemes.reload(prefs)
    if (Part.SETTINGS in parts || Part.KEYMAPS in parts) {
      // The keymap in use and its keyboard shortcuts are read once, when the key combo model is
      // built.
      Handler(Looper.getMainLooper()).post {
        SandFlyService.getInstance()?.keyComboManager?.refreshKeyComboModel()
      }
    }
  }

  /** SHA-256 of the paths, sizes and contents of the files in [root], or of [root] itself. */
  @Throws(IOException::class)
  private fun fingerprint(root: File): String {
    val digest = MessageDigest.getInstance("SHA-256")
    val files =
      if (root.isFile) {
        listOf(root)
      } else {
        root
          .walkTopDown()
          .filter { it.isFile }
          .sortedBy { it.relativeTo(root).invariantSeparatorsPath }
          .toList()
      }
    val buffer = ByteArray(64 * 1024)
    for (file in files) {
      val path = if (file == root) "" else file.relativeTo(root).invariantSeparatorsPath
      digest.update(path.toByteArray(Charsets.UTF_8))
      digest.update(0)
      digest.update(file.length().toString().toByteArray(Charsets.US_ASCII))
      digest.update(0)
      file.inputStream().use { input ->
        while (true) {
          val count = input.read(buffer)
          if (count < 0) break
          digest.update(buffer, 0, count)
        }
      }
    }
    return digest.digest().joinToString("") { "%02x".format(it) }
  }
}
