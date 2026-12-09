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

package io.github.aaron_gh.sandfly.screenreader.scripting

import android.view.KeyEvent
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ManifestParserTest {
  private fun manifest(extra: String = ""): String =
    """{"id":"my-script","name":"My script","author":"Me","minApiVersion":1,"testedApiVersion":1$extra}"""

  private fun parse(extra: String = "", strict: Boolean = true): ScriptManifest =
    ScriptManifest.parse(manifest(extra), strict)

  private fun rejects(extra: String): String =
    assertThrows(ManifestException::class.java) { parse(extra) }.message.orEmpty()

  private fun rule(json: String): ScriptRule = ManifestParser(strict = true).rule(JSONObject(json))

  private fun rejectsRule(json: String): String =
    assertThrows(ManifestException::class.java) { rule(json) }.message.orEmpty()

  @Test
  fun aScriptTestedWithVersionOneNeedsNoWarning() {
    assertEquals(ApiCompatibility.COMPATIBLE, parse().compatibility)
  }

  @Test
  fun aScriptForALaterVersionIsTooNew() {
    val later =
      """{"id":"s","name":"n","author":"a","minApiVersion":${ScriptManifest.API_VERSION + 1},""" +
        """"testedApiVersion":${ScriptManifest.API_VERSION + 1}}"""
    assertEquals(ApiCompatibility.SANDFLY_TOO_OLD, ScriptManifest.parse(later).compatibility)
  }

  @Test
  fun aRuleCanMatchStates() {
    val parsed = rule("""{"match":{"className":"CheckBox","checked":false},"label":"Off"}""")
    assertEquals(mapOf("checked" to false), parsed.match!!.states)
  }

  @Test
  fun theSmallestManifestIsAScriptForAllApps() {
    val parsed = parse()

    assertEquals("my-script", parsed.id)
    assertEquals("My script", parsed.name)
    assertEquals("1", parsed.version)
    assertEquals(1, parsed.testedApiVersion)
    assertTrue(parsed.isGlobal)
    assertTrue(parsed.permissions.isEmpty())
  }

  @Test
  fun anIdIsLowercaseWithoutSpaces() {
    val bad = manifest().replace("my-script", "My Script")

    val error = assertThrows(ManifestException::class.java) { ScriptManifest.parse(bad) }

    assertTrue("The id must be" in error.message.orEmpty())
  }

  @Test
  fun anImportedManifestNeedsAnAuthorAndTheApiVersions() {
    for (needed in listOf("author", "minApiVersion", "testedApiVersion")) {
      val without = JSONObject(manifest()).apply { remove(needed) }.toString()

      val error = assertThrows(ManifestException::class.java) { ScriptManifest.parse(without) }

      assertTrue(needed in error.message.orEmpty())
    }
  }

  @Test
  fun aStoredManifestIsReadEvenWithoutAnAuthorOrAnApiVersion() {
    val stored = ScriptManifest.parse("""{"id":"my-script","name":"My script"}""", strict = false)

    assertEquals("?", stored.author)
    assertEquals(1, stored.minApiVersion)
  }

  @Test
  fun testedApiVersionCannotBeLowerThanMinApiVersion() {
    val bad = """{"id":"s","name":"n","author":"a","minApiVersion":2,"testedApiVersion":1}"""

    val error = assertThrows(ManifestException::class.java) { ScriptManifest.parse(bad) }

    assertTrue("testedApiVersion cannot be lower" in error.message.orEmpty())
  }

  @Test
  fun permissionsAreReadByKey() {
    val parsed = parse(""","permissions":["screen","dialogs"]""")

    assertEquals(setOf(ScriptPermission.SCREEN, ScriptPermission.DIALOGS), parsed.permissions)
  }

  @Test
  fun anUnknownPermissionIsRejected() {
    assertTrue("camera" in rejects(""","permissions":["camera"]"""))
  }

  @Test
  fun appsAreAPackageNameOrAnObjectNamingAScreen() {
    val parsed =
      parse(""","apps":["com.example.one",{"package":"com.example.two","activity":".Main"}]""")

    assertFalse(parsed.isGlobal)
    assertEquals(listOf("com.example.one", "com.example.two"), parsed.apps.map { it.packageName })
    assertEquals(".Main", parsed.apps[1].activity)
    assertTrue(parsed.runsIn("com.example.two"))
    assertFalse(parsed.runsIn("com.example.three"))
  }

  @Test
  fun aHomepageIsAWebAddress() {
    assertEquals("https://example.com/s", parse(""","homepage":"https://example.com/s"""").homepage)
    assertTrue("homepage" in rejects(""","homepage":"file:///sdcard/s""""))
  }

  @Test
  fun aRuleNamesItsItemByIdOrMatch() {
    assertEquals("more", rule("""{"id":"more","hide":true}""").target)
    assertEquals(
      NodeQuery(className = "ImageView", clickable = true),
      rule("""{"match":{"className":"ImageView","clickable":true},"label":"More"}""").match,
    )
    assertTrue("id or match" in rejectsRule("""{"label":"More"}"""))
  }

  @Test
  fun aMatchCanNameAnItemTheItemIsInside() {
    assertEquals(
      NodeQuery(className = "Button", inside = listOf(NodeQuery(textContains = "play video"))),
      rule("""{"match":{"className":"Button","inside":{"textContains":"play video"}},"hide":true}""")
        .match,
    )
    assertTrue(
      "inside is an object" in rejectsRule("""{"match":{"inside":"row"},"hide":true}""")
    )
    assertTrue("colour" in rejectsRule("""{"match":{"inside":{"colour":"red"}},"hide":true}"""))
    assertTrue(
      "another inside" in
        rejectsRule("""{"match":{"inside":{"id":"a","inside":{"id":"b"}}},"hide":true}""")
    )

    assertTrue(
      "another inside" in
        rejectsRule("""{"match":{"inside":[{"id":"a","inside":{"id":"b"}}]},"hide":true}""")
    )
  }

  @Test
  fun aMatchCanNameSeveralItemsTheItemIsInside() {
    assertEquals(
      NodeQuery(clickable = true, inside = listOf(NodeQuery(clickable = true), NodeQuery(id = "results"))),
      rule("""{"match":{"clickable":true,"inside":[{"clickable":true},{"id":"results"}]},"hide":true}""")
        .match,
    )
    assertTrue("a list of up to" in rejectsRule("""{"match":{"inside":[]},"hide":true}"""))
    assertTrue("a list of up to" in rejectsRule("""{"match":{"inside":["row"]},"hide":true}"""))
    assertTrue(
      "a list of up to" in
        rejectsRule("""{"match":{"inside":[{"id":"a"},{"id":"b"},{"id":"c"},{"id":"d"},{"id":"e"}]},"hide":true}""")
    )
    assertTrue("colour" in rejectsRule("""{"match":{"inside":[{"id":"a"},{"colour":"red"}]},"hide":true}"""))
  }

  @Test
  fun aRuleHasToChangeSomething() {
    assertTrue("needs label" in rejectsRule("""{"id":"more"}"""))
  }

  @Test
  fun hideIsTrueFalseOrAll() {
    assertEquals(Hide.SELF, rule("""{"id":"a","hide":true}""").hide)
    assertEquals(Hide.ALL, rule("""{"id":"a","hide":"all"}""").hide)
    assertEquals(Hide.NONE, rule("""{"id":"a","hide":false,"label":"A"}""").hide)
    assertTrue("hide is" in rejectsRule("""{"id":"a","hide":"some"}"""))
  }

  @Test
  fun silenceIsTrueFalseOrAll() {
    assertEquals(Hide.SELF, rule("""{"id":"a","silence":true}""").silence)
    assertEquals(Hide.ALL, rule("""{"id":"a","silence":"all"}""").silence)
    assertEquals(Hide.NONE, rule("""{"id":"a","silence":false,"label":"A"}""").silence)
    assertTrue("needs label" in rejectsRule("""{"id":"a","silence":false}"""))
    assertTrue("silence is" in rejectsRule("""{"id":"a","silence":"some"}"""))
  }

  @Test
  fun touchToActivateIsARuleOfItsOwn() {
    assertTrue(rule("""{"id":"a","touchToActivate":true}""").touchToActivate)
    assertTrue("needs label" in rejectsRule("""{"id":"a","touchToActivate":false}"""))
  }

  @Test
  fun liftToActivateTakesALongPressTime() {
    val parsed = rule("""{"id":"a","liftToActivate":true,"longPressAfter":800}""")
    assertTrue(parsed.liftToActivate)
    assertEquals(800, parsed.longPressAfter)
    assertEquals(null, rule("""{"id":"a","liftToActivate":true}""").longPressAfter)
    assertTrue("needs label" in rejectsRule("""{"id":"a","liftToActivate":false}"""))
    assertTrue("longPressAfter is" in rejectsRule("""{"id":"a","longPressAfter":50}"""))
    assertTrue("longPressAfter is" in rejectsRule("""{"id":"a","longPressAfter":20000}"""))
    assertTrue("longPressAfter is" in rejectsRule("""{"id":"a","longPressAfter":"1s"}"""))
  }

  @Test
  fun unknownRuleFieldsAreRejected() {
    assertTrue("colour" in rejectsRule("""{"id":"a","label":"A","colour":"red"}"""))
  }

  @Test
  fun aRuleCannotBeReadBothBeforeAndAfter() {
    assertTrue("both" in rejectsRule("""{"id":"a","readBefore":"b","readAfter":"c"}"""))
  }

  @Test
  fun anUnknownRoleIsRejected() {
    assertEquals("button", rule("""{"id":"a","role":"button"}""").role)
    assertTrue("Unknown role gizmo" in rejectsRule("""{"id":"a","role":"gizmo"}"""))
  }

  @Test
  fun aRuleActionClicksAnItemNamedByIdOrMatch() {
    val actions =
      rule(
          """{"id":"title","actions":[
            {"title":"More","click":"menu"},
            {"title":"Share","longClick":{"contentDescription":"Share"}}]}"""
        )
        .actions

    assertEquals(RuleItemAction.Verb.CLICK, actions[0].verb)
    assertEquals(NodeQuery(id = "menu"), actions[0].target)
    assertEquals(ScriptPermission.ACTIONS, actions[0].permission)
    assertEquals(NodeQuery(contentDescription = "Share"), actions[1].target)
  }

  @Test
  fun aSpeakActionSaysTextOrAnItemsText() {
    val actions =
      rule(
          """{"id":"row","actions":[
            {"title":"Say hello","speak":"Hello"},
            {"title":"Say price","speak":{"textOf":"price"}}]}"""
        )
        .actions

    assertEquals("Hello", actions[0].text)
    assertNull(actions[0].permission)
    assertEquals(NodeQuery(id = "price"), actions[1].target)
    assertEquals(ScriptPermission.SCREEN, actions[1].permission)
  }

  @Test
  fun anActionGoesBeforeTheAppsActionsOnlyWithFirst() {
    val actions =
      rule(
          """{"id":"row","actions":[
            {"title":"Archive","click":"archive","first":true},
            {"title":"Say hello","speak":"Hello"}]}"""
        )
        .actions

    assertTrue(actions[0].first)
    assertFalse(actions[1].first)
    assertTrue(
      "true or false" in
        rejectsRule("""{"id":"a","actions":[{"title":"T","click":"b","first":"yes"}]}""")
    )
  }

  @Test
  fun anActionNeedsATitleAndOneVerb() {
    assertTrue("needs a title" in rejectsRule("""{"id":"a","actions":[{"click":"b"}]}"""))
    assertTrue("needs one of" in rejectsRule("""{"id":"a","actions":[{"title":"T"}]}"""))
    assertTrue(
      "needs one of" in
        rejectsRule("""{"id":"a","actions":[{"title":"T","click":"b","focus":"c"}]}""")
    )
  }

  @Test
  fun commandsNeedTheInputPermission() {
    val command = """"commands":[{"id":"go","title":"Go","gesture":"swipeUp"}]"""

    assertTrue("input" in rejects(""",$command"""))
    assertEquals(listOf("swipeUp"), parse(""","permissions":["input"],$command""").commands[0].gestures)
  }

  @Test
  fun aCommandNeedsNoDefaultWayToRunIt() {
    val command =
      parse(""","permissions":["input"],"commands":[{"id":"go","title":"Go"}]""").commands[0]
    assertEquals("Go", command.title)
    assertTrue(command.bindings.isEmpty())
  }

  @Test
  fun anOnDemandScriptHasOnlyPlainCommands() {
    val input = ""","permissions":["input"]"""
    val plain = """"commands":[{"id":"go","title":"Go"}]"""
    assertTrue(parse("""$input,"onDemand":true,$plain""").onDemand)
    assertTrue("needs commands" in rejects("""$input,"onDemand":true"""))
    assertTrue(
      "only id and title" in
        rejects("""$input,"onDemand":true,"commands":[{"id":"go","title":"Go","menu":true}]""")
    )
    assertTrue(
      "apps, rules, navigation or readingControls" in
        rejects("""$input,"onDemand":true,"apps":"com.example",$plain""")
    )
  }

  @Test
  fun readingControlsHaveAnIdAndATitle() {
    val parsed =
      parse(""","permissions":["input"],"readingControls":[{"id":"audio","title":"Audio controls"}]""")
    assertEquals(listOf(ScriptActionControl("audio", "Audio controls")), parsed.readingControls)
    assertEquals("my-script/control/audio", ScriptActionControl.keyOf(parsed.id, "audio"))
    assertTrue(parse().readingControls.isEmpty())
  }

  @Test
  fun readingControlsNeedInputAndUniqueIds() {
    assertTrue(
      "readingControls needs the input permission" in
        rejects(""","readingControls":[{"id":"audio","title":"Audio"}]""")
    )
    assertTrue(
      "Reading control ids must be unique" in
        rejects(
          ""","permissions":["input"],"readingControls":[{"id":"a","title":"A"},{"id":"a","title":"B"}]"""
        )
    )
    assertTrue(
      "Unknown reading control fields: match" in
        rejects(""","permissions":["input"],"readingControls":[{"id":"a","title":"A","match":{}}]""")
    )
    assertTrue(
      "needs title" in rejects(""","permissions":["input"],"readingControls":[{"id":"a"}]""")
    )
  }

  @Test
  fun keepLoadedIsOffUnlessTheManifestAsks() {
    assertFalse(parse().keepLoaded)
    assertTrue(parse(""","keepLoaded":true""").keepLoaded)
    assertFalse(parse(""","keepLoaded":false""").keepLoaded)
  }

  @Test
  fun keepLoadedIsOnlyForScriptsWithoutAppsOrOnDemand() {
    assertTrue(
      "can't have apps or onDemand" in rejects(""","keepLoaded":true,"apps":"com.example"""")
    )
    assertTrue(
      "can't have apps or onDemand" in
        rejects(
          ""","keepLoaded":true,"onDemand":true,"permissions":["input"],""" +
            """"commands":[{"id":"go","title":"Go"}]"""
        )
    )
  }

  @Test
  fun aCommandsGestureAndKeysAreChecked() {
    val permission = """"permissions":["input"]"""
    assertTrue(
      "Unknown gesture wiggle" in
        rejects(""",$permission,"commands":[{"id":"go","title":"Go","gesture":"wiggle"}]""")
    )
    assertTrue(
      "Unknown key shift" in
        rejects(""",$permission,"commands":[{"id":"go","title":"Go","keys":"shift"}]""")
    )

    val keys =
      parse(""",$permission,"commands":[{"id":"go","title":"Go","keys":["sf+shift+n","shift+n"]}]""")
        .commands[0]
        .keys

    assertEquals(
      listOf(
        ScriptInput.Keys(KeyEvent.META_SHIFT_ON, KeyEvent.KEYCODE_N),
        ScriptInput.Keys(KeyEvent.META_SHIFT_ON, KeyEvent.KEYCODE_N, plain = true),
      ),
      keys,
    )
  }

  @Test
  fun aCommandRunsOverTheKeyboardOnlyWhenItAsks() {
    val commands =
      parse(
          ""","commands":[{"id":"plain","title":"Plain"},""" +
            """{"id":"dictate","title":"Dictate","overKeyboard":true}]"""
        )
        .commands

    assertFalse(commands[0].overKeyboard)
    assertTrue(commands[1].overKeyboard)
  }

  @Test
  fun commandIdsAreUnique() {
    val twice =
      """"commands":[{"id":"go","title":"Go","menu":true},{"id":"go","title":"Again","menu":true}]"""

    assertTrue("must be unique" in rejects(""","permissions":["input"],$twice"""))
  }

  @Test
  fun aListSettingNeedsOptionsAndDefaultsToTheFirst() {
    assertTrue(
      "needs options" in rejects(""","settings":[{"key":"voice","type":"list","title":"Voice"}]""")
    )

    val setting =
      parse(""","settings":[{"key":"voice","type":"list","title":"Voice","options":["a","b"]}]""")
        .settings[0]

    assertEquals("\"a\"", setting.defaultJson)
  }

  @Test
  fun aCommandSettingDefaultsToNoCommandAndTakesItsOwnOptions() {
    val none = parse(""","settings":[{"key":"go","type":"command","title":"Go"}]""").settings[0]
    assertEquals(ScriptSetting.Type.COMMAND, none.type)
    assertEquals("\"\"", none.defaultJson)
    assertTrue(none.options.isEmpty())

    val chosen =
      parse(
          ""","settings":[{"key":"go","type":"command","title":"Go","default":"TOGGLE_TOUCH_LOCK",""" +
            """"options":[{"value":"vibrate","label":"Vibrate the time"}]}]"""
        )
        .settings[0]
    assertEquals("\"TOGGLE_TOUCH_LOCK\"", chosen.defaultJson)
    assertEquals(listOf("vibrate" to "Vibrate the time"), chosen.options)

    assertTrue(
      "command id" in rejects(""","settings":[{"key":"go","type":"command","title":"Go","default":3}]""")
    )
    val nullDefault =
      parse(""","settings":[{"key":"go","type":"command","title":"Go","default":null}]""")
        .settings[0]
    assertEquals("\"\"", nullDefault.defaultJson)
    assertTrue(
      "Unassigned" in
        rejects(""","settings":[{"key":"go","type":"command","title":"Go","options":[""]}]""")
    )
  }

  @Test
  fun aSwitchSettingDefaultsToOff() {
    val setting = parse(""","settings":[{"key":"loud","title":"Loud"}]""").settings[0]

    assertEquals(ScriptSetting.Type.SWITCH, setting.type)
    assertEquals("false", setting.defaultJson)
  }

  @Test
  fun commandsTheUserAssigns_needNoInputPermission() {
    val plain = parse(""","commands":[{"id":"torch","title":"Torch"}]""")
    assertEquals(listOf("torch"), plain.commands.map { it.id })
    assertTrue(rejects(""","commands":[{"id":"torch","title":"Torch","gesture":"swipeUpThenRight"}]""").contains("input"))
    assertTrue(rejects(""","commands":[{"id":"torch","title":"Torch","menu":true}]""").contains("input"))
  }

  @Test
  fun anOnDemandScriptNeedsNoInputPermission() {
    val torch =
      parse(""","onDemand":true,"permissions":["system"],"commands":[{"id":"torch","title":"Torch"}]""")
    assertTrue(torch.onDemand)
    assertEquals(listOf("torch"), torch.commands.map { it.id })
  }

  @Test
  fun translatingAManifestTranslatesTheTextBeforeEachReadPart() {
    val manifest =
      parse(
        ""","permissions":["speech"],"rules":[{"id":"row","label":"Chat","read":""" +
          """[{"from":"name"},{"from":"time","before":"at"}]}]"""
      )
    val words = mapOf("Chat" to "Obrolan", "at" to "pada")

    val rule = manifest.translated { words[it] ?: it }.rules.single()

    assertEquals("Obrolan", rule.label)
    assertEquals(listOf(null, "pada"), rule.read.map { it.before })
  }
}
