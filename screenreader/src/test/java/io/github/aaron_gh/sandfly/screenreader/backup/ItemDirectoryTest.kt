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
import io.github.aaron_gh.sandfly.screenreader.gesture.AppGestures
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureProfiles
import io.github.aaron_gh.sandfly.screenreader.macros.Macros
import io.github.aaron_gh.sandfly.screenreader.scripting.DirectoryKind
import io.github.aaron_gh.sandfly.screenreader.scripting.SandflyDirectory
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ItemDirectoryTest {
  private val context: Context = RuntimeEnvironment.getApplication()
  private val prefs = SharedPreferencesUtils.getSharedPreferences(context)

  @Before
  fun setUp() {
    FormFactorUtils.initialize(context)
    SettingsProfiles.reset()
    prefs.edit().clear().commit()
  }

  @After
  fun tearDown() {
    SettingsProfiles.reset()
  }

  private fun macro(name: String, vararg steps: Macros.Step) = Macros.Macro(Macros.newId(), name, steps.toList())

  @Test
  fun appUploadHasTheMacrosItsGesturesAndKeysRun() {
    val wait = macro("Wait", Macros.Wait(500))
    val chat = macro("Open chat", Macros.RunCommand(Macros.commandOf(wait.id)))
    val other = macro("Other", Macros.Wait(1))
    Macros.write(prefs, listOf(other, chat, wait))
    AppGestures.write(
      prefs,
      mapOf("com.whatsapp" to AppGestures.App("WhatsApp", mapOf("pref_shortcut_up" to Macros.commandOf(chat.id)))),
    )
    val text = ItemDirectory.uploadText(ItemFiles.exportApps(context, setOf("com.whatsapp")), " Chat gestures ", null)
    val root = JSONObject(text)
    assertEquals("Chat gestures", root.getString("description"))
    assertEquals("com.whatsapp", ItemDirectory.mainName(text, DirectoryKind.APP))
    val macros = root.getJSONArray("macros")
    assertEquals(setOf(chat.id, wait.id), (0 until macros.length()).map { macros.getJSONObject(it).getString("id") }.toSet())
  }

  @Test
  fun macroUploadPutsTheMacroFirst() {
    val wait = macro("Wait", Macros.Wait(500))
    val chat = macro("Open chat", Macros.RunCommand(Macros.commandOf(wait.id)))
    Macros.write(prefs, listOf(wait, chat))
    val text = ItemDirectory.uploadText(ItemFiles.exportMacros(context, setOf(chat.id)), "", chat.id)
    assertFalse(JSONObject(text).has("description"))
    assertEquals("Open chat", ItemDirectory.mainName(text, DirectoryKind.MACRO))
    assertEquals(2, JSONObject(text).getJSONArray("macros").length())
  }

  @Test
  fun uploadsLeaveOutTheFoldersOfMacros() {
    val chat = macro("Open chat", Macros.Wait(500)).copy(folder = "Chats")
    Macros.write(prefs, listOf(chat))
    val text = ItemDirectory.uploadText(ItemFiles.exportMacros(context, setOf(chat.id)), "", chat.id)
    assertFalse(JSONObject(text).getJSONArray("macros").getJSONObject(0).has("folder"))
  }

  @Test
  fun replacedListsItemsWithTheSameNamesOrPackage() {
    Macros.write(prefs, listOf(macro("Open Chat", Macros.Wait(1))))
    GestureProfiles.write(prefs, listOf(GestureProfiles.Profile("p", "Reading", emptyMap())))
    AppGestures.write(prefs, mapOf("com.whatsapp" to AppGestures.App("WhatsApp", emptyMap())))
    val file =
      """{"format":"sandfly-items","macros":[{"name":"open chat","steps":[]},{"name":"New","steps":[]}],
        "gestureProfiles":[{"name":"Reading","gestures":{}}],"apps":[{"package":"com.whatsapp","gestures":{}}]}"""
    assertEquals(listOf("Open Chat", "Reading", "WhatsApp"), ItemFiles.replaced(context, file))
    assertEquals(emptyList<String>(), ItemFiles.replaced(context, "not a file"))
  }

  @Test
  fun originsReplaceTheSameItemOrDirectoryItem() {
    ItemDirectory.remember(prefs, ItemDirectory.Origin(DirectoryKind.MACRO, "Open chat", "a", "1", null))
    ItemDirectory.remember(prefs, ItemDirectory.Origin(DirectoryKind.APP, "com.whatsapp", "b", "2", "Keys"))
    ItemDirectory.remember(prefs, ItemDirectory.Origin(DirectoryKind.MACRO, "open CHAT", "c", "4", null))
    assertNull(ItemDirectory.installedVersion(prefs, "a"))
    assertEquals("4", ItemDirectory.originOf(prefs, DirectoryKind.MACRO, "Open chat")?.version)
    assertEquals("Keys", ItemDirectory.originOf(prefs, DirectoryKind.APP, "com.whatsapp")?.description)
    // Installed again under another name: one origin for the directory item.
    ItemDirectory.remember(prefs, ItemDirectory.Origin(DirectoryKind.MACRO, "Chat", "c", "5", null))
    assertEquals(listOf("com.whatsapp", "Chat"), ItemDirectory.origins(prefs).map { it.name })
  }

  @Test
  fun versionsCompareNumberByNumber() {
    assertTrue(SandflyDirectory.compareVersions("10", "9") > 0)
    assertTrue(SandflyDirectory.compareVersions("1.2", "1.10") < 0)
    assertEquals(0, SandflyDirectory.compareVersions("2", "2.0"))
  }
}
