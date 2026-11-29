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

package com.google.android.accessibility.talkback.backup

import android.content.Context
import com.google.android.accessibility.talkback.backup.SyncParts.Part
import com.google.android.accessibility.talkback.gesture.AppGestures
import com.google.android.accessibility.talkback.gesture.GestureProfiles
import com.google.android.accessibility.talkback.macros.Macros
import com.google.android.accessibility.talkback.soundthemes.SoundThemes
import com.google.android.accessibility.utils.SharedPreferencesUtils
import com.google.android.accessibility.utils.output.VoiceProfiles
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
    prefs.edit().putString("a_string", "x").putString(Macros.KEY, "[]").putString(AppGestures.KEY, "{}").commit()
    val settings = keys(Part.SETTINGS)
    assertTrue("a_string" in settings)
    assertFalse(Macros.KEY in settings)
    assertFalse(AppGestures.KEY in settings)
    assertEquals(setOf(Macros.KEY), keys(Part.MACROS))
    assertEquals(setOf(AppGestures.KEY), keys(Part.APP_GESTURES))
  }

  @Test
  fun menusReadingControlsAndKeymapsAreTheirOwnParts() {
    val parts =
      mapOf(
        Part.READING_CONTROLS to listOf("pref_selector_granularity_key", "pref_reading_controls_order", "pref_custom_reading_controls", "pref_reading_control_letter_GRANULARITY"),
        Part.READING_CONTROL_LISTS to listOf("pref_reading_control_lists"),
        Part.SANDFLY_MENU to listOf("pref_sandfly_menu_tree", "pref_custom_menus", "pref_sandfly_menu_order", "pref_show_context_menu_navigation_category"),
        Part.EDGE_MENUS to listOf("pref_edge_menu_left"),
        Part.KEYMAPS to listOf("nvda_key_combo_model|x|key_combo_code", "pref_custom_keymap_ids", "pref_nvda_keymap_trigger_modifier"),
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
      .commit()
    context.getSharedPreferences("clipboard_history", Context.MODE_PRIVATE).edit().putString("entries", "copied").commit()
    SharedPreferencesUtils.getSharedPreferences(context, "theme_editor_x").edit().putString("a", "b").commit()
    val content = String(SyncParts.content(SyncParts.values(context, Part.SETTINGS)))
    assertFalse(content.contains("secret"))
    assertFalse(content.contains(SoundThemes.PREF_CHANGED))
    assertFalse(content.contains("pref_sandfly_keyboard_recent_emoji"))
    assertFalse(content.contains("pref_direct_touch_seen"))
    assertFalse(content.contains("copied"))
    assertFalse(content.contains("theme_editor_x"))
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

  @Test
  fun settingKeysSplitAtTheFirstTwoSlashes() {
    assertEquals(Triple("device", "default", "a/b"), SyncParts.splitSettingKey("device/default/a/b"))
    assertNull(SyncParts.splitSettingKey("device/default/"))
    assertNull(SyncParts.splitSettingKey("device"))
  }
}
