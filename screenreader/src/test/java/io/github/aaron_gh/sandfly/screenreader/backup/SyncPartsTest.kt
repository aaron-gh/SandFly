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
import io.github.aaron_gh.sandfly.screenreader.backup.SyncParts.Part
import io.github.aaron_gh.sandfly.screenreader.commands.ListGrid
import io.github.aaron_gh.sandfly.screenreader.commands.RemovedCommands
import io.github.aaron_gh.sandfly.screenreader.controlsounds.ControlSoundsSettings
import io.github.aaron_gh.sandfly.screenreader.gesture.AppGestures
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureProfiles
import io.github.aaron_gh.sandfly.screenreader.macros.Macros
import io.github.aaron_gh.sandfly.screenreader.placemarkers.PlaceMarkerStore
import io.github.aaron_gh.sandfly.screenreader.soundthemes.SoundThemeManifest
import io.github.aaron_gh.sandfly.screenreader.soundthemes.SoundThemes
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech
import io.github.aaron_gh.sandfly.utils.output.VoiceProfiles
import java.io.File
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SyncPartsTest {
  private val context: Context = RuntimeEnvironment.getApplication()
  private val prefs = SharedPreferencesUtils.getSharedPreferences(context)

  private companion object {
    const val APP = "org.telegram.messenger"
  }

  private fun keys(part: Part) = SyncParts.values(context, part).keys.map { SyncParts.splitSettingKey(it)!!.third }.toSet()

  @Test
  fun eachProfileListIsInItsOwnPartAndWhichIsInUseIsNotSynced() {
    prefs
      .edit()
      .putString("a_string", "x")
      .putString(GestureProfiles.KEY, "[]")
      .putString(GestureProfiles.ACTIVE_KEY, "g1")
      .putString(VoiceProfiles.PREF_IDS, "1")
      .putString(VoiceProfiles.key("1", VoiceProfiles.NAME), "Reading")
      .putString(VoiceProfiles.PREF_ACTIVE, "1")
      .commit()
    val settings = keys(Part.SETTINGS)
    assertTrue("a_string" in settings)
    assertFalse(GestureProfiles.KEY in settings)
    assertFalse(GestureProfiles.ACTIVE_KEY in settings)
    assertFalse(VoiceProfiles.PREF_IDS in settings)
    assertFalse(VoiceProfiles.PREF_ACTIVE in settings)
    assertEquals(setOf(GestureProfiles.KEY), keys(Part.GESTURE_PROFILES))
    assertEquals(setOf(VoiceProfiles.PREF_IDS, VoiceProfiles.key("1", VoiceProfiles.NAME)), keys(Part.VOICE_PROFILES))
  }

  @Test
  fun macrosAndGesturesInAppsAreTheirOwnParts() {
    prefs.edit()
      .putString("a_string", "x")
      .putString(Macros.KEY, "[]")
      .putString(Macros.FOLDERS_KEY, "[]")
      .putBoolean(ListGrid.MACROS_KEY, true)
      .putStringSet(ListGrid.MACRO_FOLDERS_KEY, setOf("f"))
      .putInt(ListGrid.MACROS_COLUMNS_KEY, 4)
      .putStringSet(ListGrid.MACRO_FOLDER_COLUMNS_KEY, setOf("f:4"))
      .putString(AppGestures.KEY, "{}")
      .commit()
    val settings = keys(Part.SETTINGS)
    assertTrue("a_string" in settings)
    assertFalse(Macros.KEY in settings)
    assertFalse(Macros.FOLDERS_KEY in settings)
    assertFalse(AppGestures.KEY in settings)
    assertFalse(ListGrid.MACROS_KEY in settings)
    assertEquals(
      setOf(
        Macros.KEY,
        Macros.FOLDERS_KEY,
        ListGrid.MACROS_KEY,
        ListGrid.MACRO_FOLDERS_KEY,
        ListGrid.MACROS_COLUMNS_KEY,
        ListGrid.MACRO_FOLDER_COLUMNS_KEY,
      ),
      keys(Part.MACROS),
    )
    assertEquals(setOf(AppGestures.KEY), keys(Part.APP_GESTURES))
  }

  @Test
  fun menusReadingControlsAndKeymapsAreTheirOwnParts() {
    val parts =
      mapOf(
        Part.READING_CONTROLS to listOf("pref_selector_granularity_key", "pref_reading_controls_order", "pref_custom_reading_controls", "pref_reading_control_letter_GRANULARITY"),
        Part.READING_CONTROL_LISTS to listOf("pref_reading_control_lists"),
        Part.SANDFLY_MENU to listOf("pref_sandfly_menu_tree", "pref_custom_menus", "pref_sandfly_menu_order", "pref_show_context_menu_navigation_category", "pref_menus_grid", "pref_menus_grid_columns"),
        Part.EDGE_MENUS to listOf("pref_edge_menu_left"),
        Part.KEYMAPS to listOf("nvda_key_combo_model|x|key_combo_code", "pref_custom_keymap_ids", "pref_nvda_keymap_trigger_modifier", "pref_keymap_behavior_text_fields_nvda_keymap"),
      )
    val edit = prefs.edit().putString("a_string", "x").putString("pref_reading_control_list_in_use", "l1").putString("pref_select_keymap", "nvda_keymap")
    for (key in parts.values.flatten()) edit.putString(key, "v")
    edit.commit()
    val settings = keys(Part.SETTINGS)
    assertTrue("a_string" in settings)
    for ((part, list) in parts) {
      assertEquals(part.id, list.toSet(), keys(part))
      for (key in list) assertFalse(key, key in settings)
    }
    // Which list is in use stays on the phone; which keymap is in use is a setting.
    assertFalse("pref_reading_control_list_in_use" in settings)
    assertTrue("pref_select_keymap" in settings)
    assertFalse("pref_select_keymap" in keys(Part.KEYMAPS))
  }

  @Test
  fun stateSecretsAndContentFilesStayOnThePhone() {
    prefs
      .edit()
      .putString("pref_gemini_api_key", "secret")
      .putLong(SoundThemes.PREF_CHANGED, 5)
      .putString("pref_sandfly_keyboard_recent_emoji", "x")
      .putBoolean("pref_direct_touch_seen", true)
      .putString("item_inspector_last_text", "inspected")
      .commit()
    context.getSharedPreferences("clipboard_history", Context.MODE_PRIVATE).edit().putString("entries", "copied").commit()
    SharedPreferencesUtils.getSharedPreferences(context, "theme_editor_x").edit().putString("a", "b").commit()
    val content = String(SyncParts.content(SyncParts.values(context, Part.SETTINGS)))
    assertFalse(content.contains("secret"))
    assertFalse(content.contains(SoundThemes.PREF_CHANGED))
    assertFalse(content.contains("pref_sandfly_keyboard_recent_emoji"))
    assertFalse(content.contains("pref_direct_touch_seen"))
    assertFalse(content.contains("copied"))
    assertFalse(content.contains("inspected"))
    assertFalse(content.contains("theme_editor_x"))
  }

  @Test
  fun placeMarkersStayOnThePhone() {
    val markers = context.getSharedPreferences(PlaceMarkerStore.FILE, Context.MODE_PRIVATE)
    markers.edit().putString("screens", "a private message").commit()
    val content = String(SyncParts.content(SyncParts.values(context, Part.SETTINGS)))
    assertFalse(content.contains("private message"))
    assertFalse(content.contains(PlaceMarkerStore.FILE))

    val theirs = SyncParts.settingKey(SettingsBackup.CREDENTIAL, PlaceMarkerStore.FILE, "screens")
    SyncParts.applyValues(context, Part.SETTINGS, mapOf(theirs to SettingsBackup.encode("from another phone")!!))
    assertEquals("a private message", markers.getString("screens", null))
  }

  @Test
  fun valuesComeBackThroughTheSyncedFile() {
    prefs.edit().putBoolean("a_switch", true).putInt("an_int", 3).putStringSet("a_set", setOf("1", "2")).commit()
    val values = SyncParts.values(context, Part.SETTINGS)
    val bytes = SyncParts.content(values)
    // The same values give the same bytes.
    assertArrayEquals(bytes, SyncParts.content(SyncParts.parse(bytes)!!))
    assertNull(SyncParts.parse("{\"format\":\"other\"}".toByteArray()))
  }

  @Test
  fun changesAreSetAndRemovedAndSecretsAreNotWritten() {
    prefs.edit().putBoolean("a_switch", true).putInt("an_int", 3).putString("pref_gemini_api_key", "mine").commit()
    val values = SyncParts.values(context, Part.SETTINGS)
    val switchKey = values.keys.first { it.endsWith("/a_switch") }
    val intKey = values.keys.first { it.endsWith("/an_int") }
    val storage = SyncParts.splitSettingKey(switchKey)!!.first
    val secretKey = SyncParts.settingKey(storage, SettingsBackup.DEFAULT_PREFS, "pref_gemini_api_key")
    SyncParts.applyValues(
      context,
      Part.SETTINGS,
      mapOf(
        switchKey to SettingsBackup.encode(false)!!,
        intKey to null,
        secretKey to SettingsBackup.encode("theirs")!!,
        // Of another type than the phone keeps: left as it is.
        SyncParts.settingKey(storage, SettingsBackup.DEFAULT_PREFS, "a_switch_too") to SettingsBackup.encode(1)!!,
      ),
    )
    assertFalse(prefs.getBoolean("a_switch", true))
    assertFalse(prefs.contains("an_int"))
    assertEquals("mine", prefs.getString("pref_gemini_api_key", null))
  }

  @Test
  fun aProfilePartWritesOnlyItsOwnKeys() {
    val storage = SettingsBackup.storages(context).first().first
    SyncParts.applyValues(
      context,
      Part.GESTURE_PROFILES,
      mapOf(
        SyncParts.settingKey(storage, SettingsBackup.DEFAULT_PREFS, GestureProfiles.KEY) to SettingsBackup.encode("[]")!!,
        SyncParts.settingKey(storage, SettingsBackup.DEFAULT_PREFS, "a_string") to SettingsBackup.encode("no")!!,
      ),
    )
    assertEquals("[]", prefs.getString(GestureProfiles.KEY, null))
    assertFalse(prefs.contains("a_string"))
  }

  private fun deviceKey(key: String) =
    SyncParts.settingKey(SettingsBackup.DEVICE, SettingsBackup.DEFAULT_PREFS, key)

  private fun profileInUse(settings: Map<String, Any?>): SettingsProfileStore.Profile {
    val store = SettingsProfiles.ready(context)
    val profile = store.add("Messaging", settings)!!
    store.setTriggers(profile.id, SettingsProfileStore.Triggers(apps = setOf(APP)))
    SettingsProfiles.setContext(APP)
    SettingsProfiles.applyNow(context)
    return store.profile(profile.id)!!
  }

  @Test
  fun syncedSettingsAreTheSettingsWithoutProfiles() {
    SettingsProfiles.reset()
    try {
      prefs.edit().clear().putInt("rate", 1).commit()
      val profile = profileInUse(mapOf("default/rate" to 80))
      assertEquals(80, prefs.getInt("rate", 0))
      assertEquals(SettingsBackup.encode(1).toString(), synced("rate"))

      SyncParts.applyValues(
        context,
        Part.SETTINGS,
        mapOf(
          deviceKey("rate") to SettingsBackup.encode(5)!!,
          deviceKey("other") to SettingsBackup.encode(true)!!,
        ),
      )
      // The profile stays in use, and its setting changed since it was applied is kept for it.
      assertEquals(80, prefs.getInt("rate", 0))
      assertTrue(prefs.getBoolean("other", false))
      assertEquals(SettingsBackup.encode(5).toString(), synced("rate"))
      prefs.edit().putInt("rate", 70).commit()
      SettingsProfiles.applyNow(context, force = true)
      assertEquals(70, SettingsProfiles.store(context).settings(profile.id)!!["default/rate"])

      SettingsProfiles.setContext(context.packageName)
      SettingsProfiles.applyNow(context)
      assertEquals(5, prefs.getInt("rate", 0))
    } finally {
      SettingsProfiles.reset()
    }
  }

  @Test
  fun syncedSettingsDontEndOrGoIntoAProfileBeingChanged() {
    SettingsProfiles.reset()
    try {
      prefs.edit().clear().putInt("rate", 1).putInt("pitch", 1).commit()
      // As when SandFly starts.
      RemovedCommands.migrate(prefs)
      val profile = profileInUse(mapOf("default/rate" to 80))
      SettingsProfiles.setContext(context.packageName)
      SettingsProfiles.startEditingNow(context, profile.id)
      prefs.edit().putInt("pitch", 3).commit()
      // Changed for the profile: synced as it was before.
      assertEquals(SettingsBackup.encode(1).toString(), synced("pitch"))

      SyncParts.applyValues(
        context,
        Part.SETTINGS,
        mapOf(
          deviceKey("pitch") to SettingsBackup.encode(2)!!,
          deviceKey("other") to SettingsBackup.encode(true)!!,
        ),
      )
      assertEquals(profile.id, SettingsProfiles.store(context).editing()?.first)
      assertEquals(3, prefs.getInt("pitch", 0))
      assertTrue(prefs.getBoolean("other", false))

      SettingsProfiles.finishEditingNow(context)
      assertEquals(
        mapOf("default/rate" to 80, "default/pitch" to 3),
        SettingsProfiles.store(context).settings(profile.id),
      )
      assertEquals(2, prefs.getInt("pitch", 0))
      assertTrue(prefs.getBoolean("other", false))
    } finally {
      SettingsProfiles.reset()
    }
  }

  @Test
  fun bindingsOfRemovedCommandsAreMovedInTheirOwnParts() {
    SyncParts.applyValues(
      context,
      Part.APP_GESTURES,
      mapOf(deviceKey(AppGestures.KEY) to SettingsBackup.encode("{\"a\":\"VOICE_INPUT\"}")!!),
    )
    assertEquals("{\"a\":\"DICTATE\"}", prefs.getString(AppGestures.KEY, null))
  }

  @Test
  fun aChangedBacktalkThemeIsResetWhenDeletedElsewhere() {
    val backtalk = SoundThemes.theme(context, SoundThemes.BACKTALK)!!.directory
    backtalk.mkdirs()
    File(backtalk, SoundThemes.fileName("focus", "wav", 1)).writeBytes(byteArrayOf(1, 2, 3))
    assertTrue(SoundThemes.BACKTALK in SyncParts.files(context, Part.SOUND_THEMES))

    SyncParts.applyFile(context, Part.SOUND_THEMES, SoundThemes.BACKTALK, null)

    assertFalse(SoundThemes.BACKTALK in SyncParts.files(context, Part.SOUND_THEMES))
  }

  @Test
  fun aChangeToTheSettingsOfTheThemeInUseChangesTheTheme() {
    val draft = SoundThemes.createDraft(context, SoundThemeManifest("Synced theme"))
    val theme = SoundThemes.saveDraft(context, draft.id)
    SoundThemes.activate(context, prefs, theme.id)
    val before = SyncParts.files(context, Part.SOUND_THEMES).getValue(theme.id)
    assertEquals(before, SyncParts.files(context, Part.SOUND_THEMES).getValue(theme.id))

    prefs.edit().putString(ControlSoundsSettings.PREF_3D, ControlSoundsSettings.VALUE_3D_NEVER)
      .commit()

    assertNotEquals(before, SyncParts.files(context, Part.SOUND_THEMES).getValue(theme.id))
    SoundThemes.activate(context, prefs, SoundThemes.BACKTALK, saveCurrent = false)
    SoundThemes.delete(context, prefs, theme.id)
  }

  private fun synced(key: String): String? =
    SyncParts.values(context, Part.SETTINGS)[deviceKey(key)]?.toString()

  @Test
  fun settingKeysSplitAtTheFirstTwoSlashes() {
    assertEquals(Triple("device", "default", "a/b"), SyncParts.splitSettingKey("device/default/a/b"))
    assertNull(SyncParts.splitSettingKey("device/default/"))
    assertNull(SyncParts.splitSettingKey("device"))
  }

  @Test
  fun onlyChangesToSyncedSettingsOfChosenPartsCount() {
    val all = Part.entries
    assertTrue(SyncParts.isSyncedChange(context, "a_string", all))
    assertTrue(SyncParts.isSyncedChange(context, null, all))
    // State that changes with use.
    assertFalse(SyncParts.isSyncedChange(context, "pref_audio_route_forced", all))
    assertFalse(SyncParts.isSyncedChange(context, "hide_screen_unconfirmed", all))
    assertFalse(SyncParts.isSyncedChange(context, GestureProfiles.ACTIVE_KEY, all))
    assertFalse(SyncParts.isSyncedChange(context, VoiceProfiles.PREF_ACTIVE, all))
    // A part's settings count only while that part is chosen.
    assertTrue(SyncParts.isSyncedChange(context, Macros.KEY, listOf(Part.MACROS)))
    assertFalse(SyncParts.isSyncedChange(context, Macros.KEY, listOf(Part.SETTINGS)))
    assertFalse(SyncParts.isSyncedChange(context, "a_string", listOf(Part.MACROS)))
    assertTrue(
      SyncParts.isSyncedChange(
        context,
        VoiceProfiles.key("1", VoiceProfiles.NAME),
        listOf(Part.VOICE_PROFILES),
      )
    )
  }

  @Test
  fun defaultVoiceLanguageAndVoiceAreSyncedWithTheEngine() {
    for (key in
      listOf(
        FailoverTextToSpeech.PREF_TTS_ENGINE_KEY,
        VoiceProfiles.PREF_DEFAULT_LANGUAGE,
        VoiceProfiles.PREF_DEFAULT_VOICE,
      )) {
      assertTrue(key, SyncParts.isSyncedChange(context, key, listOf(Part.SETTINGS)))
      assertFalse(key, SyncParts.isSyncedChange(context, key, listOf(Part.VOICE_PROFILES)))
    }
  }
}
