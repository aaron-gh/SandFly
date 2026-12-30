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
import android.view.ContextThemeWrapper
import android.view.KeyEvent
import io.github.aaron_gh.sandfly.braille.interfaces.CustomBrailleCharacters
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.actor.voicecommands.CustomVoiceCommands
import io.github.aaron_gh.sandfly.screenreader.gesture.AppGestures
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureLayout
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureProfiles
import io.github.aaron_gh.sandfly.screenreader.keyboard.CustomKeymaps
import io.github.aaron_gh.sandfly.screenreader.keyboard.KeyCombo
import io.github.aaron_gh.sandfly.screenreader.keyboard.KeyComboPersister
import io.github.aaron_gh.sandfly.screenreader.macros.Macros
import io.github.aaron_gh.sandfly.screenreader.speechdictionary.BrailleDictionary
import io.github.aaron_gh.sandfly.screenreader.speechdictionary.SpeechDictionary
import io.github.aaron_gh.sandfly.screenreader.speechdictionary.SymbolDictionary
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ItemFilesTest {
  private val context: Context = RuntimeEnvironment.getApplication()
  private val prefs = SharedPreferencesUtils.getSharedPreferences(context)

  @Before
  fun setUp() {
    FormFactorUtils.initialize(context)
    SettingsProfiles.reset()
    prefs.edit().clear().commit()
    CustomBrailleCharacters.prefs(context).edit().clear().commit()
  }

  @After
  fun tearDown() {
    SettingsProfiles.reset()
  }

  private fun imported(text: String): ItemFiles.Result.Imported =
    ItemFiles.import(context, text) as ItemFiles.Result.Imported

  @Test
  fun importsMacrosAndProfilesThatNameThemByName() {
    val result =
      imported(
        """
        Here is your file:
        ```json
        {
          "format": "sandfly-items",
          "version": 1,
          // A gesture profile that runs a macro of the file.
          "gestureProfiles": [
            { "name": "Reading", "gestures": {
              "pref_shortcut_up": "MACRO:Read all",
              "pref_shortcut_down": "NO_SUCH_COMMAND",
              "pref_no_such_gesture": "NEXT"
            } }
          ],
          "macros": [
            { "name": "Read all", "steps": [ { "type": "command", "command": "READ_FROM_TOP" } ] }
          ]
        }
        ```
        """
      )
    assertEquals(1, result.counts[ItemFiles.Kind.MACROS])
    assertEquals(1, result.counts[ItemFiles.Kind.GESTURE_PROFILES])
    assertEquals(2, result.problems.size)
    assertTrue(result.problems.any { "NO_SUCH_COMMAND" in it })
    assertTrue(result.problems.any { "pref_no_such_gesture" in it })

    val macro = Macros.read(prefs).single()
    val profile = GestureProfiles.read(prefs).single()
    assertEquals("Reading", profile.name)
    assertEquals(mapOf("pref_shortcut_up" to Macros.commandOf(macro.id)), profile.gestures)
    assertEquals(listOf(Macros.RunCommand("READ_FROM_TOP")), macro.steps)
  }

  @Test
  fun importReplacesItemsOfTheSameNameAndKeepsTheirIds() {
    imported("""{"macros":[{"name":"Mail","steps":[{"type":"wait","ms":100}]}]}""")
    val id = Macros.read(prefs).single().id
    imported("""{"macros":[{"name":"mail","steps":[{"type":"wait","ms":200}]},{"name":"Other","steps":[]}]}""")
    val macros = Macros.read(prefs)
    assertEquals(2, macros.size)
    assertEquals(id, macros[0].id)
    assertEquals("mail", macros[0].name)
    assertEquals(listOf(Macros.Wait(200)), macros[0].steps)
  }

  @Test
  fun exportedProfileBringsItsMacrosAndImportsAsItWas() {
    imported(
      """{"macros":[{"id":"m","name":"Read all","steps":[{"type":"command","command":"READ_FROM_TOP"}]}],
         "gestureProfiles":[{"name":"Reading","swipesBeforeLift":true,"gestures":{"pref_shortcut_up":"MACRO:m"}}]}"""
    )
    val profile = GestureProfiles.read(prefs).single()
    val file = ItemFiles.exportGestureProfiles(context, setOf(profile.id))
    assertTrue(JSONObject(file).has("macros"))

    prefs.edit().clear().commit()
    val result = imported(file)
    assertTrue(result.problems.isEmpty())
    val macro = Macros.read(prefs).single()
    val again = GestureProfiles.read(prefs).single()
    assertEquals(mapOf("pref_shortcut_up" to Macros.commandOf(macro.id)), again.gestures)
    assertEquals(true, again.swipesBeforeLift)
  }

  @Test
  fun profilesAndAppsKeepExploreAfterGesturesThatRunBeforeLifting() {
    imported(
      """{"gestureProfiles":[{"name":"Reading","heldTouchExplores":false,"gestures":{}}],
         "apps":[{"package":"org.telegram.messenger","name":"Telegram","heldTouchExplores":true,"gestures":{}}]}"""
    )
    val profileFile = ItemFiles.exportGestureProfiles(context)
    val appFile = ItemFiles.exportApps(context)
    prefs.edit().clear().commit()
    imported(profileFile)
    imported(appFile)
    assertEquals(false, GestureProfiles.read(prefs).single().heldTouchExplores)
    val app = AppGestures.read(prefs).getValue("org.telegram.messenger")
    assertEquals(true, app.heldTouchExplores)
    assertEquals(null, app.swipeHoldOnLift)
  }

  @Test
  fun profilesAndAppsKeepHandleTwoFingerSwipesInSandFly() {
    imported(
      """{"gestureProfiles":[{"name":"Reading","twoFingerSwipes":true,"gestures":{}}],
         "apps":[{"package":"org.telegram.messenger","name":"Telegram","twoFingerSwipes":false,"gestures":{}}]}"""
    )
    val profileFile = ItemFiles.exportGestureProfiles(context)
    val appFile = ItemFiles.exportApps(context)
    prefs.edit().clear().commit()
    imported(profileFile)
    imported(appFile)
    assertEquals(true, GestureProfiles.read(prefs).single().twoFingerSwipes)
    val app = AppGestures.read(prefs).getValue("org.telegram.messenger")
    assertEquals(false, app.twoFingerSwipes)
    assertEquals(null, app.heldTouchExplores)
  }

  @Test
  fun importsAppsWithKeys() {
    val result =
      imported(
        """{"apps":[{"package":"org.telegram.messenger","name":"Telegram",
            "gestures":{"pref_shortcut_up":"READ_FROM_TOP"},
            "keys":{"Ctrl+Enter":"UNASSIGNED","SandFly+M":"NEXT","SandFly+Nope":"NEXT"}},
           {"package":"not a package"}]}"""
      )
    assertEquals(1, result.counts[ItemFiles.Kind.APPS])
    assertEquals(2, result.problems.size)
    val app = AppGestures.read(prefs).getValue("org.telegram.messenger")
    assertEquals(mapOf("pref_shortcut_up" to "READ_FROM_TOP"), app.gestures)
    assertEquals(
      mapOf(
        AppGestures.keyName(KeyCombo(KeyEvent.META_CTRL_ON, KeyEvent.KEYCODE_ENTER, false)) to "UNASSIGNED",
        AppGestures.keyName(KeyCombo(0, KeyEvent.KEYCODE_M, true)) to "NEXT",
      ),
      app.keys,
    )
    // And back.
    val exported = JSONObject(ItemFiles.exportApps(context)).getJSONArray("apps").getJSONObject(0)
    assertEquals("NEXT", exported.getJSONObject("keys").getString("SandFly+M"))
  }

  @Test
  fun importsKeymapAsCustomKeymapAndReplacesIt() {
    val file =
      """{"keymaps":[{"name":"Mine","sandFlyKey":"insert","shortcuts":{"NEXT":"SandFly+Right","PREVIOUS":"SandFly+Right"}}]}"""
    val result = imported(file)
    assertEquals(1, result.counts[ItemFiles.Kind.KEYMAPS])
    assertEquals(1, result.problems.size)
    val keymap = CustomKeymaps.all(context).single()
    assertEquals("Mine", keymap.name)
    val saved = KeyComboPersister(context, keymap.persisterPrefix)
    assertEquals(1, saved.keysStartingWith("").size)

    imported("""{"keymaps":[{"name":"mine","shortcuts":{"PREVIOUS":"SandFly+Left"}}]}""")
    assertEquals(1, CustomKeymaps.all(context).size)
    val replaced = KeyComboPersister(context, keymap.persisterPrefix)
    val keys = replaced.keysStartingWith("")
    assertEquals(1, keys.size)
    assertEquals(KeyCombo(0, KeyEvent.KEYCODE_DPAD_LEFT, true), replaced.getKeyCombo(keys.single()))
  }

  @Test
  fun dictionaryEntriesReplaceTheSameFindAndRefuseSlowExpressions() {
    SpeechDictionary.write(prefs, SpeechDictionary.fromJson("""[{"find":"btw","replace":"by the way"}]"""))
    val result =
      imported(
        """{"speechDictionary":[{"find":"btw","replace":"BTW"},{"find":"(a+)+","replace":"","regex":true},
            {"find":"colou?r","replace":"color","regex":true}],
           "symbolDictionary":[{"find":"→","replace":"arrow","regex":true}]}"""
      )
    assertEquals(2, result.counts[ItemFiles.Kind.SPEECH_DICTIONARY])
    assertEquals(1, result.problems.size)
    val entries = SpeechDictionary.read(prefs)
    assertEquals(listOf("BTW", "color"), entries.map { it.replacement.replace })
    assertTrue(entries[1].replacement.regex)
    // The symbol dictionary has no regular expressions.
    assertFalse(SymbolDictionary.read(prefs).single().replacement.regex)
  }

  @Test
  fun speechDictionaryEntriesKeepTheirEngine() {
    SpeechDictionary.write(prefs, SpeechDictionary.fromJson("""[{"find":"gif","replace":"jif"}]"""))
    val result =
      imported(
        """{"speechDictionary":[{"find":"gif","replace":"gift","engine":"com.reecedunn.espeak"},
            {"find":"gif","replace":"jiff"},{"find":"tomato","replace":"x","engine":"not a package"}],
           "brailleDictionary":[{"find":"gif","replace":"g","engine":"com.reecedunn.espeak"}]}"""
      )
    assertEquals(2, result.counts[ItemFiles.Kind.SPEECH_DICTIONARY])
    assertEquals(1, result.problems.size)
    // An entry for one engine is added beside the entry for all engines, which the second replaces.
    val entries = SpeechDictionary.read(prefs)
    assertEquals(listOf("jiff", "gift"), entries.map { it.replacement.replace })
    assertEquals(listOf("", "com.reecedunn.espeak"), entries.map { it.engine })
    // Only the speech dictionary has engines.
    assertEquals("", BrailleDictionary.read(prefs).single().engine)

    val exported =
      JSONObject(ItemFiles.exportDictionary(context, ItemFiles.Kind.SPEECH_DICTIONARY))
        .getJSONArray("speechDictionary")
    assertFalse(exported.getJSONObject(0).has("engine"))
    assertEquals("com.reecedunn.espeak", exported.getJSONObject(1).getString("engine"))
  }

  @Test
  fun dictionaryEntriesForOneAppExportAndImportWithTheirApp() {
    SpeechDictionary.write(
      prefs,
      SpeechDictionary.fromJson(
        """[{"find":"ok","replace":"okay"},{"find":"ok","replace":"fine","app":"org.telegram.messenger","appName":"Telegram"}]"""
      ),
    )
    val file = ItemFiles.exportDictionary(context, ItemFiles.Kind.SPEECH_DICTIONARY)
    SpeechDictionary.write(prefs, emptyList())

    assertEquals(2, imported(file).counts[ItemFiles.Kind.SPEECH_DICTIONARY])
    val entries = SpeechDictionary.read(prefs)
    assertEquals(listOf("", "org.telegram.messenger"), entries.map { it.app })
    assertEquals(listOf("", "Telegram"), entries.map { it.appName })
  }

  @Test
  fun theDictionaryOfOneAppExportsAlone() {
    SpeechDictionary.write(
      prefs,
      SpeechDictionary.fromJson(
        """[{"find":"ok","replace":"okay"},{"find":"ok","replace":"fine","app":"org.telegram.messenger","appName":"Telegram"},
            {"find":"مرحبا","replace":"أهلاً"}]"""
      ),
    )
    fun exported(app: String) =
      JSONObject(ItemFiles.exportDictionary(context, ItemFiles.Kind.SPEECH_DICTIONARY, app)).getJSONArray("speechDictionary")

    val telegram = exported("org.telegram.messenger")
    assertEquals(1, telegram.length())
    assertEquals("fine", telegram.getJSONObject(0).getString("replace"))
    val allApps = exported("")
    assertEquals(2, allApps.length())
    assertEquals("أهلاً", allApps.getJSONObject(1).getString("replace"))
  }

  @Test
  fun dictionaryEntriesWithAnotherReplacementAreConflictsAndCanBeKept() {
    SpeechDictionary.write(
      prefs,
      SpeechDictionary.fromJson("""[{"find":"btw","replace":"by the way"},{"find":"afk","replace":"away"}]"""),
    )
    val file =
      """{"speechDictionary":[{"find":"btw","replace":"BTW"},{"find":"afk","replace":"away"},
          {"find":"brb","replace":"be right back"}],
         "brailleDictionary":[{"find":"btw","replace":"b"}]}"""

    // The same entry again isn't a conflict, and the braille dictionary has no btw yet.
    assertEquals(1, ItemFiles.dictionaryConflicts(context, file))
    val result = ItemFiles.import(context, file, keepDictionaryEntries = true) as ItemFiles.Result.Imported
    assertEquals(1, result.counts[ItemFiles.Kind.SPEECH_DICTIONARY])
    assertEquals(
      listOf("by the way", "away", "be right back"),
      SpeechDictionary.read(prefs).map { it.replacement.replace },
    )
    assertEquals(0, ItemFiles.dictionaryConflicts(context, "not json"))
  }

  @Test
  fun brailleCharactersReplaceTheSameTextInTheSameTableAndExport() {
    val braillePrefs = CustomBrailleCharacters.prefs(context)
    CustomBrailleCharacters.write(
      braillePrefs,
      listOf(CustomBrailleCharacters.Entry(")", "2356", "POLISH"), CustomBrailleCharacters.Entry(")", "5-345", "UEB")),
    )
    val result =
      imported(
        """{"brailleCharacters":[{"text":")","cells":"56-2356","table":"POLISH"},
            {"text":"itd.","cells":"1256 1256","table":"POLISH"},{"text":"x","cells":"9","table":"POLISH"},
            {"text":"y","cells":"1","table":"../x"}]}"""
      )
    assertEquals(2, result.counts[ItemFiles.Kind.BRAILLE_CHARACTERS])
    assertEquals(2, result.problems.size)
    val entries = CustomBrailleCharacters.read(braillePrefs)
    assertEquals(
      listOf(")" to "56-2356", ")" to "5-345", "itd." to "1256-1256"),
      entries.map { it.text to it.cells },
    )
    // An exported file imports as it was.
    val file = ItemFiles.exportBrailleCharacters(context)
    CustomBrailleCharacters.write(braillePrefs, emptyList())
    assertEquals(3, imported(file).counts[ItemFiles.Kind.BRAILLE_CHARACTERS])
    assertEquals(entries, CustomBrailleCharacters.read(braillePrefs))
  }

  @Test
  fun importsVoiceCommands() {
    val result =
      imported("""{"voiceCommands":[{"phrase":"read it all","command":"READ_FROM_TOP"},{"phrase":"x","command":"NOPE"}]}""")
    assertEquals(1, result.counts[ItemFiles.Kind.VOICE_COMMANDS])
    assertEquals(listOf("read it all" to "READ_FROM_TOP"), CustomVoiceCommands.read(prefs).map { it.phrase to it.value })
  }

  @Test
  fun importsSettingsProfilesWithValuesOfTheSettingsTypes() {
    prefs.edit().putString("a_choice", "1.0").putInt("a_number", 3).putBoolean("a_switch", true).commit()
    val result =
      imported(
        """{"settingsProfiles":[{"name":"Reading","apps":["com.amazon.kindle"],"reading":true,
            "settings":{"a_choice":1.5,"a_number":7,"a_switch":false,"pref_vibration":"no",
                        "pref_gemini_api_key":"x","a_new_one":true}}]}"""
      )
    assertEquals(1, result.counts[ItemFiles.Kind.SETTINGS_PROFILES])
    // A text for a switch, and an API key, are left out.
    assertEquals(2, result.problems.size)
    val store = SettingsProfiles.ready(context)
    val profile = store.profiles().single()
    assertEquals(setOf("com.amazon.kindle"), profile.triggers.apps)
    assertTrue(profile.triggers.reading)
    assertEquals(
      mapOf("default/a_choice" to "1.5", "default/a_number" to 7, "default/a_switch" to false, "default/a_new_one" to true),
      store.settings(profile.id),
    )
    val exported = JSONObject(ItemFiles.exportSettingsProfiles(context)).getJSONArray("settingsProfiles").getJSONObject(0)
    assertEquals("1.5", exported.getJSONObject("settings").getString("a_choice"))
  }

  @Test
  fun settingsProfileKeyboardsAreImportedAndExported() {
    imported(
      """{"settingsProfiles":[{"name":"Braille",
          "keyboards":["com.example.braille/com.example.braille.Ime","not an id"],"settings":{}}]}"""
    )
    val profile = SettingsProfiles.ready(context).profiles().single()
    assertEquals(setOf("com.example.braille/.Ime"), profile.triggers.keyboards)
    val exported = JSONObject(ItemFiles.exportSettingsProfiles(context)).getJSONArray("settingsProfiles").getJSONObject(0)
    assertEquals("com.example.braille/.Ime", exported.getJSONArray("keyboards").getString(0))
  }

  @Test
  fun settingsProfileSelectionModeIsImportedAndExported() {
    imported("""{"settingsProfiles":[{"name":"Selecting","selection":true,"settings":{}},
          {"name":"Older","settings":{}}]}""")
    val profiles = SettingsProfiles.ready(context).profiles().associateBy { it.name }
    assertTrue(profiles.getValue("Selecting").triggers.selection)
    assertFalse(profiles.getValue("Older").triggers.selection)
    val exported = JSONObject(ItemFiles.exportSettingsProfiles(context)).getJSONArray("settingsProfiles")
    val byName = (0 until exported.length()).map { exported.getJSONObject(it) }.associateBy { it.getString("name") }
    assertTrue(byName.getValue("Selecting").getBoolean("selection"))
    assertFalse(byName.getValue("Older").getBoolean("selection"))
  }

  @Test
  fun settingsProfileBrailleCommandsAreImportedAndExported() {
    imported("""{"settingsProfiles":[{"name":"Braille","brailleCommands":true,"settings":{}},
          {"name":"Older","settings":{}}]}""")
    val profiles = SettingsProfiles.ready(context).profiles().associateBy { it.name }
    assertTrue(profiles.getValue("Braille").triggers.brailleCommands)
    assertFalse(profiles.getValue("Older").triggers.brailleCommands)
    val exported = JSONObject(ItemFiles.exportSettingsProfiles(context)).getJSONArray("settingsProfiles")
    val byName = (0 until exported.length()).map { exported.getJSONObject(it) }.associateBy { it.getString("name") }
    assertTrue(byName.getValue("Braille").getBoolean("brailleCommands"))
    assertFalse(byName.getValue("Older").getBoolean("brailleCommands"))
  }

  @Test
  fun recognizesOtherFiles() {
    assertEquals(ItemFiles.Result.NotRead, ItemFiles.import(context, "not json"))
    assertEquals(ItemFiles.Result.NotRead, ItemFiles.import(context, """{"format":"other","macros":[]}"""))
    assertEquals(ItemFiles.Result.NotRead, ItemFiles.import(context, """{"something":1}"""))
    assertEquals(ItemFiles.Result.SettingsFile, ItemFiles.import(context, """{"format":"sandfly-settings","version":1}"""))
    assertEquals(ItemFiles.Result.Newer, ItemFiles.import(context, """{"format":"sandfly-items","version":9,"macros":[]}"""))
  }

  @Test
  fun macroIdsInTheFileAreNotKept() {
    imported("""{"macros":[{"id":"fixed","name":"A","steps":[]}]}""")
    assertNotEquals("fixed", Macros.read(prefs).single().id)
  }

  @Test
  fun referenceStartsWithTheFormatAndListsThisPhone() {
    prefs.edit().putBoolean("pref_vibration", false).commit()
    val reference = ItemFileReference.build(ContextThemeWrapper(context, R.style.SandFlySettings))
    assertTrue(reference.startsWith("# SandFly item files"))
    assertTrue("| `pref_shortcut_up` |" in reference)
    assertTrue("| `READ_FROM_TOP` |" in reference)
    assertTrue("| `pref_vibration` |" in reference)
  }

  @Test
  fun exportedGestureLayoutSetsEveryGestureAndImportsAsAProfile() {
    prefs.edit().putString("pref_shortcut_up", "READ_FROM_TOP").commit()
    val file = JSONObject(ItemFiles.exportGestureLayout(context))
    val item = file.getJSONArray("gestureProfiles").getJSONObject(0)
    assertEquals(context.getString(R.string.gesture_layout_sandfly), item.getString("name"))
    val gestures = item.getJSONObject("gestures")
    assertEquals(ItemFiles.gestures(context).size, gestures.length())
    assertEquals("READ_FROM_TOP", gestures.getString("pref_shortcut_up"))
    assertEquals(context.getString(R.string.pref_shortcut_down_default), gestures.getString("pref_shortcut_down"))

    prefs.edit().clear().commit()
    imported(file.toString())
    val profile = GestureProfiles.read(prefs).single()
    assertEquals("READ_FROM_TOP", profile.gestures["pref_shortcut_up"])
    assertEquals(context.getString(R.string.pref_shortcut_down_default), profile.gestures["pref_shortcut_down"])
  }

  @Test
  fun importIntoGestureLayoutChangesTheLayoutInUse() {
    GestureLayout.select(prefs, GestureLayout.VOICEOVER)
    prefs.edit().putString("pref_shortcut_left_voiceover", "READ_FROM_TOP").putString("pref_shortcut_right_voiceover", "READ_FROM_TOP").commit()
    val next = context.getString(R.string.shortcut_value_next)
    val result =
      ItemFiles.import(
        context,
        """{"gestureProfiles":[
             {"name":"Mine","gestures":{"pref_shortcut_up":"READ_FROM_TOP","pref_shortcut_right":"$next"}},
             {"name":"Other","gestures":{}}]}""",
        intoGestureLayout = true,
      ) as ItemFiles.Result.Imported
    assertEquals(2, result.gestures)
    assertTrue(context.getString(R.string.item_file_problem_other_profiles) in result.problems)
    assertTrue(GestureProfiles.read(prefs).isEmpty())
    assertEquals("READ_FROM_TOP", prefs.getString("pref_shortcut_up_voiceover", null))
    // Back to the layout's own command, which is the default.
    assertFalse(prefs.contains("pref_shortcut_right_voiceover"))
    // Left out of the file.
    assertEquals("READ_FROM_TOP", prefs.getString("pref_shortcut_left_voiceover", null))
    assertFalse(prefs.contains("pref_shortcut_up"))
    assertTrue(ItemFiles.describe(context, result).startsWith(context.getString(R.string.item_file_imported, "2 gestures")))
  }

  @Test
  fun gesturesAreReadFromTheGesturesScreen() {
    val gestures = ItemFiles.gestures(context)
    assertTrue(gestures.size > 50)
    assertTrue("pref_shortcut_up" in gestures)
  }

  @Test
  fun macroAppAndActionsSurviveExportAndImport() {
    Macros.write(
      prefs,
      listOf(
        Macros.Macro("m", "Reply", listOf(Macros.Wait(100)), app = "com.whatsapp", inActions = true),
        Macros.Macro("n", "Other", emptyList()),
      ),
    )
    val file = ItemFiles.exportMacros(context)
    prefs.edit().clear().commit()
    assertTrue(imported(file).problems.isEmpty())
    val macros = Macros.read(prefs)
    assertEquals(listOf("com.whatsapp", null), macros.map { it.app })
    assertEquals(listOf(true, false), macros.map { it.inActions })
  }

  @Test
  fun macroFoldersAreExportedAndImported() {
    Macros.write(prefs, listOf(Macros.Macro("a", "Reply", emptyList(), folder = "Messages")))
    val exported = JSONObject(ItemFiles.exportMacros(context)).getJSONArray("macros").getJSONObject(0)
    assertEquals("Messages", exported.getString("folder"))

    // Without a folder in the file, the macro it replaces keeps its folder.
    imported("""{"macros":[{"name":"reply","steps":[{"type":"wait","ms":100}]}]}""")
    assertEquals("Messages", Macros.read(prefs).single().folder)
    imported("""{"macros":[{"name":"Reply","steps":[],"folder":"Chats"},{"name":"Call","steps":[],"folder":"Calls"}]}""")
    assertEquals(listOf("Chats", "Calls"), Macros.read(prefs).map { it.folder })
    // Folders of imported macros stay when the macros move out of them.
    Macros.update(prefs, Macros.read(prefs)[1].copy(folder = null))
    assertEquals(listOf("Calls", "Chats", "Messages"), Macros.folders(prefs, null))
  }

  @Test
  fun importedAppTestBecomesTheApp() {
    imported(
      """{"macros":[{"name":"Reply","condition":[{"test":"app","package":"com.whatsapp"}],"steps":[]}]}"""
    )
    val macro = Macros.read(prefs).single()
    assertEquals("com.whatsapp", macro.app)
    assertTrue(macro.condition.clauses.isEmpty())
  }
}
