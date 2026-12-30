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

package io.github.aaron_gh.sandfly.screenreader.macros

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Rect
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.audio.AudioDeviceChanges
import io.github.aaron_gh.sandfly.screenreader.commands.CommandMenus
import io.github.aaron_gh.sandfly.screenreader.commands.Commands
import io.github.aaron_gh.sandfly.screenreader.gesture.AppGestures
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureProfiles
import io.github.aaron_gh.sandfly.screenreader.gesture.ItemPosition
import io.github.aaron_gh.sandfly.screenreader.macros.Macros.FocusItem
import io.github.aaron_gh.sandfly.screenreader.macros.Macros.Macro
import io.github.aaron_gh.sandfly.screenreader.macros.Macros.OpenApp
import io.github.aaron_gh.sandfly.screenreader.macros.Macros.RunCommand
import io.github.aaron_gh.sandfly.screenreader.macros.Macros.SpeakItem
import io.github.aaron_gh.sandfly.screenreader.macros.Macros.SpeakText
import io.github.aaron_gh.sandfly.screenreader.macros.Macros.Tap
import io.github.aaron_gh.sandfly.screenreader.macros.Macros.TapPosition
import io.github.aaron_gh.sandfly.screenreader.macros.Macros.TouchHold
import io.github.aaron_gh.sandfly.screenreader.macros.Macros.TypeText
import io.github.aaron_gh.sandfly.screenreader.macros.Macros.Wait
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import org.json.JSONArray
import org.json.JSONObject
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
class MacrosTest {
  private lateinit var context: Context
  private lateinit var prefs: SharedPreferences

  private val gmail = "OPEN_APP:com.google.android.gm/.ConversationListActivityGmail"

  @Before
  fun setUp() {
    context = RuntimeEnvironment.getApplication()
    FormFactorUtils.initialize(context)
    prefs = context.getSharedPreferences("macros_test", Context.MODE_PRIVATE)
    prefs.edit().clear().commit()
  }

  private fun back() = context.getString(R.string.shortcut_value_back)

  private fun unassigned() = context.getString(R.string.shortcut_value_unassigned)

  @Test
  fun everyStepSurvivesJson() {
    val macro =
      Macro(
        "a",
        "Send message",
        listOf(
          RunCommand(back()),
          Wait(1_500),
          Tap("Send", 5_000),
          Tap("Reply.*Anna", 5_000, regex = true),
          Tap("send", 5_000, field = Macros.Field.RESOURCE_ID),
          Tap("^Reply", 5_000, regex = true, field = Macros.Field.DESCRIPTION),
          TapPosition(540, 1200),
          TapPosition(0, 0),
          TouchHold("Voice message"),
          TouchHold("Record", 2_500, Macros.Direction.UP, 120, 5_000),
          TouchHold("mic.*", 600, Macros.Direction.LEFT, 80, 4_000, regex = true, field = Macros.Field.DESCRIPTION),
          FocusItem("Send", 5_000),
          FocusItem("^Reply", 5_000, regex = true, field = Macros.Field.DESCRIPTION),
          SpeakItem("Unread", 5_000),
          SpeakItem("status", 5_000, regex = true, field = Macros.Field.RESOURCE_ID),
          SpeakText("Message sent"),
          OpenApp(gmail),
          TypeText("On my way", replace = true),
          TypeText("Thanks"),
        ),
      )
    assertEquals(listOf(macro), Macros.fromJson(Macros.toJson(listOf(macro))))
  }

  @Test
  fun silentStopSurvivesJsonAndFiles() {
    val silent = Macro("a", "Quiet", listOf(Tap("Send")), silentStop = true)
    val spoken = Macro("b", "Spoken", listOf(Tap("Send")))
    assertEquals(listOf(silent, spoken), Macros.fromJson(Macros.toJson(listOf(silent, spoken))))
    assertEquals(silent, Macros.macroFromJson(Macros.macroToJson(silent)))
    assertFalse(Macros.toJson(listOf(spoken)).contains("silentStop"))
  }

  @Test
  fun audioDeviceTriggersSurviveJson_andUnknownOrNamelessOnesAreDropped() {
    val named = Macro("a", "Buds", emptyList(), onConnect = Macros.AudioDevices(Macros.AudioDevices.Kind.NAMED, "Galaxy Buds2"))
    val both =
      Macro(
        "b",
        "Any",
        emptyList(),
        onConnect = Macros.AudioDevices(Macros.AudioDevices.Kind.BLUETOOTH),
        onDisconnect = Macros.AudioDevices(Macros.AudioDevices.Kind.WIRED),
      )
    val none = Macro("c", "None", emptyList())
    assertEquals(listOf(named, both, none), Macros.fromJson(Macros.toJson(listOf(named, both, none))))
    assertEquals(named, Macros.macroFromJson(Macros.macroToJson(named)))
    assertFalse(Macros.toJson(listOf(none)).contains("onConnect"))

    val saved =
      JSONArray()
        .put(JSONObject().put("id", "d").put("name", "D").put("onConnect", JSONObject().put("kind", "radio")))
        .put(JSONObject().put("id", "e").put("name", "E").put("onConnect", JSONObject().put("kind", "named").put("name", "  ")))
    assertEquals(listOf(null, null), Macros.fromJson(saved.toString()).map { it.onConnect })
  }

  @Test
  fun audioDeviceChangesRunTheMacrosTheyMatch() {
    val any = Macro("any", "Any", emptyList(), onConnect = Macros.AudioDevices(Macros.AudioDevices.Kind.ANY))
    val bluetooth = Macro("bt", "BT", emptyList(), onConnect = Macros.AudioDevices(Macros.AudioDevices.Kind.BLUETOOTH))
    val wiredOff = Macro("wired", "Wired", emptyList(), onDisconnect = Macros.AudioDevices(Macros.AudioDevices.Kind.WIRED))
    val buds = Macro("buds", "Buds", emptyList(), onConnect = Macros.AudioDevices(Macros.AudioDevices.Kind.NAMED, "galaxy buds2"))
    val plain = Macro("plain", "Plain", emptyList())
    val macros = listOf(any, bluetooth, wiredOff, buds, plain)
    val budsOn = AudioDeviceChanges.Change("Galaxy Buds2", AudioDeviceChanges.Kind.BLUETOOTH, connected = true)
    val jackOn = AudioDeviceChanges.Change("Headphones", AudioDeviceChanges.Kind.WIRED, connected = true)
    val jackOff = jackOn.copy(connected = false)

    assertEquals(listOf(any, bluetooth, buds), Macros.runBy(macros, budsOn))
    assertEquals(listOf(any), Macros.runBy(macros, jackOn))
    assertEquals(listOf(wiredOff), Macros.runBy(macros, jackOff))
    assertTrue(Macros.useAudioDevices(macros))
    assertFalse(Macros.useAudioDevices(listOf(plain)))
    assertEquals(
      mapOf("audio.device" to "Headphones", "audio.type" to "wired", "audio.connected" to "off"),
      Macros.audioValues(jackOff),
    )
  }

  @Test
  fun touchHoldValuesAreKeptWithinLimits() {
    val steps =
      JSONArray()
        .put(JSONObject().put("type", "touch_hold").put("label", "Mic"))
        .put(JSONObject().put("type", "touch_hold").put("label", "Mic").put("hold", 1))
        .put(JSONObject().put("type", "touch_hold").put("label", "Mic").put("hold", 99_999_999L))
        .put(JSONObject().put("type", "touch_hold").put("label", "Mic").put("slide", "up").put("distance", 0))
        .put(JSONObject().put("type", "touch_hold").put("label", "Mic").put("slide", "down").put("distance", 99_999))
        .put(JSONObject().put("type", "touch_hold").put("label", "Mic").put("slide", "sideways"))
        .put(JSONObject().put("type", "touch_hold").put("label", "Mic").put("timeout", 1))
        .put(JSONObject().put("type", "touch_hold").put("label", " "))
        .put(JSONObject().put("type", "touch_hold"))
    val json =
      JSONArray().put(JSONObject().put("id", "a").put("name", "A").put("steps", steps)).toString()
    assertEquals(
      listOf(
        TouchHold("Mic"),
        TouchHold("Mic", Macros.MIN_HOLD_MS),
        TouchHold("Mic", Macros.MAX_HOLD_MS),
        TouchHold("Mic", slide = Macros.Direction.UP, slideDp = Macros.MIN_SLIDE_DP),
        TouchHold("Mic", slide = Macros.Direction.DOWN, slideDp = Macros.MAX_SLIDE_DP),
        TouchHold("Mic"),
        TouchHold("Mic", timeoutMillis = Macros.MIN_TAP_TIMEOUT_MS),
      ),
      Macros.fromJson(json).single().steps,
    )
  }

  @Test
  fun touchHoldIsHeldInPartsThenSlid() {
    val held = TouchSegment.plan(10f, 20f, 10f, 20f, 2_500)
    assertEquals(
      listOf(
        TouchSegment(10f, 20f, 10f, 20f, 1_000, true),
        TouchSegment(10f, 20f, 10f, 20f, 1_000, true),
        TouchSegment(10f, 20f, 10f, 20f, 500, false),
      ),
      held,
    )
    val slid = TouchSegment.plan(10f, 300f, 10f, 0f, 600)
    assertEquals(
      listOf(
        TouchSegment(10f, 300f, 10f, 300f, 600, true),
        TouchSegment(10f, 300f, 10f, 0f, TouchSegment.SLIDE_MS, false),
      ),
      slid,
    )
    assertTrue(slid.last().moves)
    assertFalse(held.first().moves)
    // Each part starts where the one before ends, as a continued stroke has to.
    for (plan in listOf(held, slid)) {
      plan.zipWithNext { a, b -> assertEquals(a.toX to a.toY, b.fromX to b.fromY) }
    }
    assertEquals(TouchSegment(10f, 0f, 10f, 0f, TouchSegment.LIFT_MS, false), slid.last().lift())
  }

  @Test
  fun unreadableJsonGivesNoMacros() {
    assertEquals(emptyList<Macro>(), Macros.fromJson(null))
    assertEquals(emptyList<Macro>(), Macros.fromJson(""))
    assertEquals(emptyList<Macro>(), Macros.fromJson("{not json"))
    assertEquals(emptyList<Macro>(), Macros.fromJson("{}"))
  }

  @Test
  fun stepsOutOfRangeAreKeptWithinLimitsOrLeftOut() {
    val steps =
      JSONArray()
        .put(JSONObject().put("type", "wait").put("ms", 99_999_999L))
        .put(JSONObject().put("type", "wait").put("ms", -5))
        .put(JSONObject().put("type", "tap").put("label", "OK").put("timeout", 1))
        .put(JSONObject().put("type", "tap").put("label", "  "))
        .put(JSONObject().put("type", "focus_item").put("label", "OK").put("timeout", 99_999_999L))
        .put(JSONObject().put("type", "focus_item").put("label", ""))
        .put(JSONObject().put("type", "speak_item").put("label", "OK").put("timeout", 1))
        .put(JSONObject().put("type", "speak_item").put("label", " "))
        .put(JSONObject().put("type", "speak_text").put("text", "x".repeat(Macros.MAX_TEXT + 5)))
        .put(JSONObject().put("type", "speak_text").put("text", "  "))
        .put(JSONObject().put("type", "speak_text"))
        .put(JSONObject().put("type", "open_app").put("app", "com.example"))
        .put(JSONObject().put("type", "type_text").put("text", ""))
        .put(JSONObject().put("type", "swipe"))
        .put(JSONObject().put("type", "command").put("command", ""))
        .put("not an object")
    val json =
      JSONArray().put(JSONObject().put("id", "a").put("name", "A").put("steps", steps)).toString()
    assertEquals(
      listOf(
        Wait(Macros.MAX_WAIT_MS),
        Wait(0),
        Tap("OK", Macros.MIN_TAP_TIMEOUT_MS),
        FocusItem("OK", Macros.MAX_TAP_TIMEOUT_MS),
        SpeakItem("OK", Macros.MIN_TAP_TIMEOUT_MS),
        SpeakText("x".repeat(Macros.MAX_TEXT)),
      ),
      Macros.fromJson(json).single().steps,
    )
  }

  @Test
  fun tapPositionWithoutCoordinatesOrOutOfRangeIsLeftOut() {
    val steps =
      JSONArray()
        .put(JSONObject().put("type", "tap_position").put("x", 540).put("y", 1200))
        .put(JSONObject().put("type", "tap_position").put("x", "10").put("y", "20"))
        .put(JSONObject().put("type", "tap_position").put("x", 540))
        .put(JSONObject().put("type", "tap_position").put("y", 1200))
        .put(JSONObject().put("type", "tap_position").put("x", -1).put("y", 1200))
        .put(JSONObject().put("type", "tap_position").put("x", 540).put("y", Macros.MAX_COORDINATE + 1))
        .put(JSONObject().put("type", "tap_position").put("x", "left").put("y", 1200))
        .put(JSONObject().put("type", "tap_position"))
    val json =
      JSONArray().put(JSONObject().put("id", "a").put("name", "A").put("steps", steps)).toString()
    assertEquals(listOf(TapPosition(540, 1200), TapPosition(10, 20)), Macros.fromJson(json).single().steps)
  }

  @Test
  fun parseCoordinate() {
    assertEquals(540, Macros.parseCoordinate(" 540 "))
    assertEquals(0, Macros.parseCoordinate("0"))
    assertEquals(Macros.MAX_COORDINATE, Macros.parseCoordinate(Macros.MAX_COORDINATE.toString()))
    assertNull(Macros.parseCoordinate(""))
    assertNull(Macros.parseCoordinate("-1"))
    assertNull(Macros.parseCoordinate("1.5"))
    assertNull(Macros.parseCoordinate((Macros.MAX_COORDINATE + 1).toString()))
  }

  @Test
  fun speakCoordinatesGivesTheCentreThatTapAtPositionTakes() {
    assertEquals("X 540, Y 1200", ItemPosition.coordinatesText(context, Rect(440, 1150, 640, 1250)))
  }

  @Test
  fun macrosWithoutIdOrNameOrWithRepeatedIdAreLeftOut() {
    val json =
      JSONArray()
        .put(JSONObject().put("id", "a").put("name", "First"))
        .put(JSONObject().put("id", "a").put("name", "Second"))
        .put(JSONObject().put("name", "No ID"))
        .put(JSONObject().put("id", "b"))
        .put(JSONObject().put("id", "").put("name", "Empty ID"))
        .toString()
    assertEquals(listOf(Macro("a", "First", emptyList())), Macros.fromJson(json))
  }

  @Test
  fun stepsBeyondTheLimitAreLeftOut() {
    val steps = JSONArray()
    repeat(Macros.MAX_STEPS + 10) { steps.put(JSONObject().put("type", "wait").put("ms", it)) }
    val json =
      JSONArray().put(JSONObject().put("id", "a").put("name", "A").put("steps", steps)).toString()
    assertEquals(Macros.MAX_STEPS, Macros.fromJson(json).single().steps.size)
  }

  @Test
  fun commandValues() {
    val value = Macros.commandOf("abc")
    assertTrue(Macros.isCommand(value))
    assertEquals("abc", Macros.idOf(value))
    assertTrue(Macros.isCommand(Macros.STOP_COMMAND))
    assertNull(Macros.idOf(Macros.STOP_COMMAND))
    assertTrue(Macros.isCommand(Macros.RECORD_COMMAND))
    assertNull(Macros.idOf(Macros.RECORD_COMMAND))
    assertFalse(Macros.isCommand(back()))
    assertFalse(Macros.isCommand(null))
    assertNull(Macros.idOf(back()))
  }

  @Test
  fun addUpdateAndLabel() {
    val macro = Macros.add(prefs, "Reply")
    assertEquals(listOf(macro), Macros.read(prefs))
    assertEquals("Reply", Macros.label(context, prefs, Macros.commandOf(macro.id)))
    Macros.update(prefs, macro.copy(name = "Answer", steps = listOf(Wait(100))))
    assertEquals(listOf(macro.copy(name = "Answer", steps = listOf(Wait(100)))), Macros.read(prefs))
    assertEquals("Answer", Macros.label(context, prefs, Macros.commandOf(macro.id)))
    assertNull(Macros.label(context, prefs, Macros.commandOf("gone")))
    assertNull(Macros.label(context, prefs, back()))
    assertEquals(
      context.getString(R.string.shortcut_stop_macro),
      Macros.label(context, prefs, Macros.STOP_COMMAND),
    )
    assertEquals(
      context.getString(R.string.macro_record_new),
      Macros.label(context, prefs, Macros.RECORD_COMMAND),
    )
  }

  @Test
  fun movedStep() {
    val steps = listOf(Wait(1), Wait(2), Wait(3))
    assertEquals(listOf(Wait(2), Wait(1), Wait(3)), Macros.moved(steps, 1, -1))
    assertEquals(listOf(Wait(1), Wait(3), Wait(2)), Macros.moved(steps, 1, 1))
    assertNull(Macros.moved(steps, 0, -1))
    assertNull(Macros.moved(steps, 2, 1))
    assertNull(Macros.moved(steps, 5, -1))
  }

  @Test
  fun parseSeconds() {
    assertEquals(1_000L, Macros.parseSeconds("1"))
    assertEquals(2_000L, Macros.parseSeconds(" 2 "))
    assertEquals(500L, Macros.parseSeconds("0.5"))
    assertEquals(250L, Macros.parseSeconds("0,25"))
    assertEquals(0L, Macros.parseSeconds("0"))
    assertEquals(Macros.MAX_WAIT_MS, Macros.parseSeconds("600"))
    assertNull(Macros.parseSeconds("601"))
    assertNull(Macros.parseSeconds("-1"))
    assertNull(Macros.parseSeconds(""))
    assertNull(Macros.parseSeconds("soon"))
    assertNull(Macros.parseSeconds("NaN"))
  }

  @Test
  fun secondsText() {
    assertEquals("1", Macros.secondsText(1_000))
    assertEquals("1.5", Macros.secondsText(1_500))
    assertEquals("0.25", Macros.secondsText(250))
    assertEquals("0", Macros.secondsText(0))
  }

  @Test
  fun describeSteps() {
    assertEquals("Wait 1 second", Macros.describe(context, Wait(1_000)))
    assertEquals("Wait 2 seconds", Macros.describe(context, Wait(2_000)))
    assertEquals("Wait 500 milliseconds", Macros.describe(context, Wait(500)))
    assertEquals("Tap Send", Macros.describe(context, Tap("Send")))
    assertEquals("Tap ^Re (regular expression)", Macros.describe(context, Tap("^Re", regex = true)))
    assertEquals("Tap at 540, 1200", Macros.describe(context, TapPosition(540, 1200)))
    assertEquals("Touch and hold Mic for 1.5 s", Macros.describe(context, TouchHold("Mic", 1_500)))
    assertEquals(
      "Touch and hold Mic for 1 s. Slide up 100 dp",
      Macros.describe(context, TouchHold("Mic", 1_000, Macros.Direction.UP, 100)),
    )
    assertEquals("Focus Send", Macros.describe(context, FocusItem("Send")))
    assertEquals("Focus ^Re (regular expression)", Macros.describe(context, FocusItem("^Re", regex = true)))
    assertEquals("Speak Send", Macros.describe(context, SpeakItem("Send")))
    assertEquals("Speak ^Re (regular expression)", Macros.describe(context, SpeakItem("^Re", regex = true)))
    assertEquals("Speak Done", Macros.describe(context, SpeakText("Done")))
    assertEquals("Type Hello", Macros.describe(context, TypeText("Hello")))
    assertEquals("Replace text with Hello", Macros.describe(context, TypeText("Hello", replace = true)))
  }

  @Test
  fun macrosAreCommandsWithStopMacro() {
    val shared = SharedPreferencesUtils.getSharedPreferences(context)
    val macro = Macros.add(shared, "Reply")
    try {
      val category = Commands.categories(context).single { it.titleRes == R.string.title_pref_macros }
      assertEquals(
        listOf(Macros.commandOf(macro.id), Macros.STOP_COMMAND, Macros.RECORD_COMMAND),
        category.commands.map { it.value },
      )
      assertEquals("Reply", Commands.label(context, Macros.commandOf(macro.id)))
      assertEquals(
        listOf("Reply", context.getString(R.string.shortcut_stop_macro)),
        Commands.labels(context, listOf(Macros.commandOf(macro.id), Macros.STOP_COMMAND)),
      )
    } finally {
      shared.edit().remove(Macros.KEY).commit()
    }
    // Record a macro stays, so that the first macro can be recorded from any screen.
    assertEquals(
      listOf(Macros.RECORD_COMMAND),
      Commands.categories(context).single { it.titleRes == R.string.title_pref_macros }.commands.map { it.value },
    )
  }

  @Test
  fun commandLeavesSubmenusToo() {
    val value = Macros.commandOf("a")
    val nodes =
      listOf(
        CommandMenus.Command(value),
        CommandMenus.Submenu("s", "Sub", listOf(CommandMenus.Command(back()), CommandMenus.Command(value))),
      )
    assertEquals(
      listOf(CommandMenus.Submenu("s", "Sub", listOf(CommandMenus.Command(back())))),
      CommandMenus.withoutCommand(nodes, value),
    )
  }

  @Test
  fun deleteUnassignsTheMacro() {
    val macro = Macros.add(prefs, "Reply")
    val other = Macros.add(prefs, "Other")
    val value = Macros.commandOf(macro.id)
    val otherValue = Macros.commandOf(other.id)
    val shortcutCode = "classic|" + Commands.shortcutKey(value) + "|key_combo_code"
    val otherShortcutCode = "classic|" + Commands.shortcutKey(otherValue) + "|key_combo_code"
    prefs
      .edit()
      .putString("pref_shortcut_down_and_right_key", value)
      .putString("pref_shortcut_up_and_left_key", otherValue)
      .putLong(shortcutCode, 123L)
      .putBoolean("classic|" + Commands.shortcutKey(value) + "|trigger_modifier_used", true)
      .putLong(otherShortcutCode, 456L)
      .commit()
    AppGestures.write(
      prefs,
      mapOf("com.example" to AppGestures.App("Example", mapOf("g1" to value, "g2" to back()), mapOf("k" to value))),
    )
    GestureProfiles.write(prefs, listOf(GestureProfiles.Profile("p", "Profile", mapOf("g1" to value, "g2" to otherValue))))
    val menu = CommandMenus.Menu("m", "Menu", listOf(CommandMenus.Command(value), CommandMenus.Command(back())))
    CommandMenus.writeCustom(prefs, listOf(menu))

    Macros.delete(context, prefs, macro.id)

    assertEquals(listOf(other), Macros.read(prefs))
    assertEquals(unassigned(), prefs.getString("pref_shortcut_down_and_right_key", null))
    assertEquals(otherValue, prefs.getString("pref_shortcut_up_and_left_key", null))
    assertFalse(prefs.contains(shortcutCode))
    assertFalse(prefs.contains("classic|" + Commands.shortcutKey(value) + "|trigger_modifier_used"))
    assertEquals(456L, prefs.getLong(otherShortcutCode, 0L))
    assertEquals(
      AppGestures.App("Example", mapOf("g2" to back()), emptyMap()),
      AppGestures.read(prefs)["com.example"],
    )
    assertEquals(mapOf("g2" to otherValue), GestureProfiles.read(prefs).single().gestures)
    assertEquals(listOf(CommandMenus.Command(back())), CommandMenus.custom(prefs).single().items)
  }

  @Test
  fun regexTestsSurviveJson() {
    val condition =
      Macros.Condition(
        listOf(
          Macros.Clause(Macros.ItemOnScreen("^Anna", regex = true)),
          Macros.Clause(Macros.FocusedItem("\\d+ new", Macros.Kind.CLICKABLE, regex = true), or = true),
          Macros.Clause(Macros.ItemOnScreen("Send")),
          Macros.Clause(Macros.ItemOnScreen("send", field = Macros.Field.RESOURCE_ID)),
          Macros.Clause(Macros.FocusedItem("Unread", field = Macros.Field.STATE)),
        )
      )
    val macro = Macro("a", "Reply", listOf(Macros.If(condition), Macros.EndIf))
    assertEquals(listOf(macro), Macros.fromJson(Macros.toJson(listOf(macro))))
  }

  @Test
  fun describeRegexTest() {
    assertEquals(
      "Item on screen: ^Anna (regular expression)",
      Macros.describe(context, Macros.Clause(Macros.ItemOnScreen("^Anna", regex = true))),
    )
  }

  @Test
  fun describeFieldSteps() {
    assertEquals("Tap send (Resource ID)", Macros.describe(context, Tap("send", field = Macros.Field.RESOURCE_ID)))
    assertEquals(
      "Tap ^Re (Description, regular expression)",
      Macros.describe(context, Tap("^Re", regex = true, field = Macros.Field.DESCRIPTION)),
    )
    assertEquals(
      "Focus send (Resource ID)",
      Macros.describe(context, FocusItem("send", field = Macros.Field.RESOURCE_ID)),
    )
    assertEquals(
      "Speak status (Hint)",
      Macros.describe(context, SpeakItem("status", field = Macros.Field.HINT)),
    )
  }

  @Test
  fun unknownFieldIsAnyText() {
    val steps = JSONArray().put(JSONObject().put("type", "tap").put("label", "OK").put("field", "colour"))
    val json = JSONArray().put(JSONObject().put("id", "a").put("name", "A").put("steps", steps)).toString()
    assertEquals(Tap("OK"), Macros.fromJson(json).single().steps.single())
  }

  @Test
  fun compilePatternFindsIgnoringCase() {
    val pattern = Macros.compilePattern("reply.*anna")!!
    assertTrue(pattern.matcher("Reply to Anna Smith").find())
    assertFalse(pattern.matcher("Reply to Bob").find())
    assertTrue(Macros.compilePattern("^\\d+ new\\b")!!.matcher("12 new messages").find())
  }

  @Test
  fun compilePatternRefusesInvalidAndSlowPatterns() {
    for (pattern in listOf("", "(", "[a", "(a+)+", "(a|aa)*", "(x*){2,}", "((ab)*c)+", "(?:a|b)+", "([a-z]+\\s?)*", "(\\d{1,2})+")) {
      assertNull(pattern, Macros.compilePattern(pattern))
    }
  }

  @Test
  fun compilePatternAcceptsGroupsThatAreNotRepeatedOrHaveNoRepetition() {
    for (
      pattern in
        listOf(
          "(Mon|Tue)day",
          "(ab)+",
          "(a+)?",
          "(a{1})*",
          "[(+*]+",
          "\\(a+\\)+",
          "\\Q(a+)+\\E",
          "(?i:abc)+",
          "(?<name>a)b+",
        )
    ) {
      assertTrue(pattern, Macros.compilePattern(pattern) != null)
    }
  }

  @Test
  fun appAndActionsSurviveJson() {
    val macros =
      listOf(
        Macro("a", "Reply", listOf(Wait(100)), app = "com.whatsapp", inActions = true),
        Macro("b", "Everywhere", emptyList(), inActions = true),
        Macro("c", "Plain", emptyList()),
      )
    val json = Macros.toJson(macros)
    assertEquals(macros, Macros.fromJson(json))
    assertEquals(macros, Macros.fromJson(json, moveAppTests = true))
    val plain = JSONArray(json).getJSONObject(2)
    assertFalse(plain.has("app"))
    assertFalse(plain.has("actions"))
  }

  @Test
  fun actionsConditionSurvivesJson() {
    val condition =
      Macros.Condition(
        listOf(Macros.Clause(Macros.FocusedItem("Send", Macros.Kind.CLICKABLE), not = true))
      )
    val macros =
      listOf(
        Macro("a", "Reply", listOf(Wait(100)), inActions = true, actionsCondition = condition),
        Macro("b", "Plain", emptyList(), inActions = true),
      )
    val json = Macros.toJson(macros)
    assertEquals(macros, Macros.fromJson(json))
    assertFalse(JSONArray(json).getJSONObject(1).has("actionsCondition"))
  }

  @Test
  fun appThatIsNotAPackageNameIsLeftOut() {
    val json =
      JSONArray()
        .put(JSONObject().put("id", "a").put("name", "A").put("app", "not a package"))
        .put(JSONObject().put("id", "b").put("name", "B").put("app", "com.example." + "x".repeat(300)))
        .toString()
    assertEquals(listOf(null, null), Macros.fromJson(json).map { it.app })
  }

  @Test
  fun savedAppTestBecomesTheApp() {
    val app = Macros.Clause(Macros.AppInFront("com.whatsapp"))
    val keyboard = Macros.Clause(Macros.KeyboardShown)
    // Saved before macros had an app: the App in front test is the app, and the other tests stay.
    val old = Macros.toJson(listOf(Macro("a", "Reply", emptyList(), Macros.Condition(listOf(keyboard, app)))))
    val read = Macros.fromJson(old, moveAppTests = true).single()
    assertEquals("com.whatsapp", read.app)
    assertEquals(Macros.Condition(listOf(keyboard)), read.condition)
    // Not without moveAppTests, as for a script's macros.
    assertNull(Macros.fromJson(old).single().app)
  }

  @Test
  fun appTestStaysWhenTheConditionDoesNotNeedIt() {
    val app = Macros.Clause(Macros.AppInFront("com.whatsapp"))
    val keyboard = Macros.Clause(Macros.KeyboardShown)
    val conditions =
      listOf(
        Macros.Condition(listOf(keyboard, app.copy(or = true))),
        Macros.Condition(listOf(app.copy(not = true))),
      )
    for (condition in conditions) {
      val macro = Macro("a", "Reply", emptyList(), condition)
      assertEquals(macro, Macros.fromJson(Macros.toJson(listOf(macro)), moveAppTests = true).single())
    }
    // A macro saved with an app, even all apps, keeps its condition as it is.
    val saved = JSONArray(Macros.toJson(listOf(Macro("a", "Reply", emptyList(), Macros.Condition(listOf(app))))))
    saved.getJSONObject(0).put("app", "")
    val read = Macros.fromJson(saved.toString(), moveAppTests = true).single()
    assertNull(read.app)
    assertEquals(Macros.Condition(listOf(app)), read.condition)
  }

  @Test
  fun readMovesTheAppTestOfSavedMacros() {
    val app = Macros.Clause(Macros.AppInFront("com.whatsapp"))
    prefs.edit().putString(Macros.KEY, Macros.toJson(listOf(Macro("a", "Reply", emptyList(), Macros.Condition(listOf(app)))))).commit()
    val macro = Macros.read(prefs).single()
    assertEquals("com.whatsapp", macro.app)
    assertTrue(macro.condition.clauses.isEmpty())
  }

  @Test
  fun actionsListTheMacrosOfTheAppAndOfAllApps() {
    Macros.write(
      prefs,
      listOf(
        Macro("a", "WhatsApp reply", emptyList(), app = "com.whatsapp", inActions = true),
        Macro("b", "Everywhere", emptyList(), inActions = true),
        Macro("c", "Not shown", emptyList(), app = "com.whatsapp"),
        Macro("d", "YouTube", emptyList(), app = "com.google.android.youtube", inActions = true),
      ),
    )
    assertEquals(listOf("a", "b"), Macros.inActionsOf(prefs, "com.whatsapp").map { it.id })
    assertEquals(listOf("b"), Macros.inActionsOf(prefs, "com.example").map { it.id })
    assertEquals(listOf("b"), Macros.inActionsOf(prefs, null).map { it.id })
    Macros.write(prefs, listOf(Macro("c", "Not shown", emptyList(), app = "com.whatsapp")))
    assertTrue(Macros.inActionsOf(prefs, "com.whatsapp").isEmpty())
  }

  @Test
  fun addedMacroHasTheApp() {
    assertEquals("com.whatsapp", Macros.add(prefs, "Reply", "com.whatsapp").app)
    assertNull(Macros.add(prefs, "Other").app)
    assertEquals(listOf("com.whatsapp", null), Macros.read(prefs).map { it.app })
  }

  @Test
  fun folderSurvivesJsonAndOlderMacrosHaveNone() {
    val filed = Macro("a", "Reply", emptyList(), folder = "Messages")
    assertEquals(listOf(filed), Macros.fromJson(Macros.toJson(listOf(filed))))
    assertNull(Macros.fromJson("""[{"id":"b","name":"Old","steps":[]}]""").single().folder)
    assertNull(Macros.fromJson("""[{"id":"b","name":"Old","steps":[],"folder":null}]""").single().folder)
    assertNull(Macros.fromJson("""[{"id":"b","name":"Old","steps":[],"folder":"  "}]""").single().folder)
    assertEquals(
      Macros.MAX_FOLDER_NAME,
      Macros.fromJson("""[{"id":"b","name":"Long","steps":[],"folder":"${"x".repeat(500)}"}]""").single().folder!!.length,
    )
  }

  @Test
  fun foldersAreThoseMadeAndThoseOfMacrosOfEachList() {
    Macros.write(
      prefs,
      listOf(
        Macro("a", "Reply", emptyList(), folder = "messages"),
        Macro("b", "Call", emptyList(), app = "com.whatsapp", folder = "Calls"),
        Macro("c", "Read", emptyList()),
      ),
    )
    // A folder with the name, ignoring case, keeps its name.
    assertEquals("messages", Macros.addFolder(prefs, "Messages", null))
    assertEquals("messages", Macros.addFolder(prefs, "MESSAGES", null))
    Macros.addFolder(prefs, "Alarms", null)
    assertEquals(listOf("Alarms", "messages"), Macros.folders(prefs, null))
    assertEquals(2, Macros.storedFolders(prefs).size)
    assertEquals(listOf("Calls"), Macros.folders(prefs, "com.whatsapp"))
    assertEquals(emptyList<String>(), Macros.folders(prefs, "com.example"))
    assertTrue(Macros.isIn(Macros.read(prefs)[0], "Messages"))
    assertTrue(Macros.isIn(Macros.read(prefs)[2], null))
  }

  @Test
  fun aFolderMadeStaysWithoutMacros() {
    Macros.addFolder(prefs, "Empty", "com.whatsapp")
    assertEquals(listOf("Empty"), Macros.folders(prefs, "com.whatsapp"))
    assertEquals(emptyList<String>(), Macros.folders(prefs, null))
  }

  @Test
  fun anAppWithAFolderAndNoMacrosIsListed() {
    Macros.addFolder(prefs, "Empty", "com.whatsapp")
    Macros.addFolder(prefs, "General", null)
    assertEquals(setOf("com.whatsapp"), Macros.appsWithFolders(prefs))
  }

  @Test
  fun noFolderIsAddedPastTheLimit() {
    Macros.write(prefs, listOf(Macro("a", "Reply", emptyList(), folder = "Messages")))
    repeat(Macros.MAX_FOLDERS) { Macros.addFolder(prefs, "Folder $it", null) }
    assertEquals(Macros.MAX_FOLDERS, Macros.storedFolders(prefs).size)
    assertNull(Macros.addFolder(prefs, "One more", null))
    assertFalse("One more" in Macros.folders(prefs, null))
    // A folder already there is still given.
    assertEquals("Folder 3", Macros.addFolder(prefs, "folder 3", null))
    assertEquals("Messages", Macros.addFolder(prefs, "messages", null))
  }

  @Test
  fun renamingAFolderMovesItsMacros() {
    Macros.write(
      prefs,
      listOf(
        Macro("a", "Reply", emptyList(), folder = "Messages"),
        Macro("b", "Call", emptyList(), app = "com.whatsapp", folder = "Messages"),
      ),
    )
    Macros.addFolder(prefs, "Messages", null)
    assertEquals("Chats", Macros.renameFolder(prefs, null, "Messages", "Chats"))
    assertEquals(listOf("Chats"), Macros.folders(prefs, null))
    assertEquals(listOf("Chats", "Messages"), Macros.read(prefs).map { it.folder })

    // Into another folder of the list, whose name it keeps.
    Macros.addFolder(prefs, "Calls", null)
    assertEquals("Calls", Macros.renameFolder(prefs, null, "Chats", "calls"))
    assertEquals(listOf("Calls"), Macros.folders(prefs, null))
    assertEquals("Calls", Macros.read(prefs)[0].folder)
  }

  @Test
  fun deletingAFolderKeepsItsMacros() {
    Macros.write(
      prefs,
      listOf(
        Macro("a", "Reply", emptyList(), folder = "Messages"),
        Macro("b", "Call", emptyList(), app = "com.whatsapp", folder = "Messages"),
      ),
    )
    Macros.addFolder(prefs, "Messages", null)
    Macros.deleteFolder(prefs, null, "messages")
    assertEquals(emptyList<String>(), Macros.folders(prefs, null))
    assertEquals(listOf("Reply", "Call"), Macros.read(prefs).map { it.name })
    assertEquals(listOf(null, "Messages"), Macros.read(prefs).map { it.folder })
    assertEquals(listOf("Messages"), Macros.folders(prefs, "com.whatsapp"))
  }

  @Test
  fun addedMacroHasTheFolder() {
    assertEquals("Messages", Macros.add(prefs, "Reply", null, "Messages").folder)
    assertEquals(listOf("Messages"), Macros.folders(prefs, null))
  }

  @Test
  fun unreadableFoldersAreLeftOut() {
    prefs.edit().putString(Macros.FOLDERS_KEY, "not json").commit()
    assertTrue(Macros.storedFolders(prefs).isEmpty())
    prefs.edit()
      .putString(Macros.FOLDERS_KEY, """[{"name":"A"},{"name":""},{"name":"a"},{"name":"B","app":"not a package"},5,{"name":null}]""")
      .commit()
    assertEquals(listOf(Macros.Folder("A", null)), Macros.storedFolders(prefs))
  }

  @Test
  fun folderCommandsAreNotMacroCommands() {
    val value = Macros.folderCommandOf("f")
    assertTrue(Macros.isFolderCommand(value))
    assertEquals("f", Macros.folderIdOf(value))
    assertFalse(Macros.isCommand(value))
    assertNull(Macros.idOf(value))
    assertFalse(Macros.isFolderCommand(Macros.commandOf("f")))
    assertNull(Macros.folderIdOf(Macros.commandOf("f")))
    assertFalse(Macros.isFolderCommand(null))
  }

  @Test
  fun aFolderIdIsTheSameForItsNameOnEveryDevice() {
    Macros.write(prefs, listOf(Macro("a", "Call", emptyList(), app = "com.whatsapp", folder = "Calls")))
    Macros.addFolder(prefs, "Messages", null)
    assertEquals(Macros.derivedFolderId(null, "messages"), Macros.findFolder(prefs, null, "MESSAGES")!!.id)
    assertEquals(Macros.derivedFolderId("com.whatsapp", "Calls"), Macros.findFolder(prefs, "com.whatsapp", "Calls")!!.id)
    // The same name in another list is another folder.
    assertFalse(Macros.derivedFolderId(null, "Calls") == Macros.derivedFolderId("com.whatsapp", "Calls"))
    assertNull(Macros.findFolder(prefs, null, "Calls"))
  }

  @Test
  fun aRenamedFolderKeepsItsId() {
    Macros.write(prefs, listOf(Macro("a", "Reply", emptyList(), folder = "Messages")))
    val id = Macros.findFolder(prefs, null, "Messages")!!.id!!
    Macros.renameFolder(prefs, null, "Messages", "Chats")
    assertEquals("Chats", Macros.findFolder(prefs, id)!!.name)
    assertEquals(id, Macros.findFolder(prefs, null, "Chats")!!.id)
    // A new folder with the old name gets an ID of its own.
    Macros.addFolder(prefs, "Messages", null)
    val other = Macros.findFolder(prefs, null, "Messages")!!.id!!
    assertFalse(other == id)
    assertEquals("Chats", Macros.findFolder(prefs, id)!!.name)
    // Renamed back over its own ID, it is found by name and ID.
    Macros.deleteFolder(prefs, null, "Messages")
    Macros.renameFolder(prefs, null, "Chats", "messages")
    assertEquals("messages", Macros.findFolder(prefs, id)!!.name)
  }

  @Test
  fun aFolderMergedIntoAnotherTakesItsIdAndLosesItsCommand() {
    Macros.write(
      prefs,
      listOf(Macro("a", "Reply", emptyList(), folder = "Messages"), Macro("b", "Call", emptyList(), folder = "Calls")),
    )
    val messages = Macros.findFolder(prefs, null, "Messages")!!.id!!
    val calls = Macros.findFolder(prefs, null, "Calls")!!.id!!
    prefs
      .edit()
      .putString("pref_shortcut_up", Macros.folderCommandOf(messages))
      .putString("pref_shortcut_down", Macros.folderCommandOf(calls))
      .commit()
    Macros.renameFolder(prefs, null, "Messages", "calls")
    Macros.unassignFolderIfGone(context, prefs, messages)
    Macros.unassignFolderIfGone(context, prefs, calls)
    assertNull(Macros.findFolder(prefs, messages))
    assertEquals(listOf("a", "b"), Macros.macrosIn(prefs, Macros.findFolder(prefs, calls)!!).map { it.id })
    assertEquals(unassigned(), prefs.getString("pref_shortcut_up", null))
    assertEquals(Macros.folderCommandOf(calls), prefs.getString("pref_shortcut_down", null))
  }

  @Test
  fun deletingAFolderUnassignsItsCommand() {
    Macros.write(prefs, listOf(Macro("a", "Reply", emptyList(), folder = "Messages")))
    Macros.addFolder(prefs, "Messages", null)
    val id = Macros.findFolder(prefs, null, "Messages")!!.id!!
    prefs.edit().putString("pref_shortcut_up", Macros.folderCommandOf(id)).commit()
    Macros.deleteFolder(prefs, null, "Messages")
    Macros.unassignFolderIfGone(context, prefs, id)
    assertEquals(unassigned(), prefs.getString("pref_shortcut_up", null))
  }

  @Test
  fun aFolderMenuListsItsMacrosInOrder() {
    Macros.write(
      prefs,
      listOf(
        Macro("a", "Reply", emptyList(), folder = "Messages"),
        Macro("b", "Read", emptyList()),
        Macro("c", "Forward", emptyList(), folder = "messages"),
        Macro("d", "Call", emptyList(), app = "com.whatsapp", folder = "Messages"),
      ),
    )
    val id = Macros.findFolder(prefs, null, "Messages")!!.id!!
    assertEquals(
      CommandMenus.Submenu(
        id,
        "Messages",
        listOf(CommandMenus.Command(Macros.commandOf("a")), CommandMenus.Command(Macros.commandOf("c"))),
      ),
      Macros.folderMenu(prefs, Macros.folderCommandOf(id)),
    )
    assertNull(Macros.folderMenu(prefs, Macros.folderCommandOf("gone")))
    assertNull(Macros.folderMenu(prefs, Macros.commandOf("a")))
  }

  @Test
  fun foldersAreCommandsOfTheMacrosCategory() {
    val shared = SharedPreferencesUtils.getSharedPreferences(context)
    val macro = Macros.add(shared, "Reply", null, "Messages")
    Macros.addFolder(shared, "Calls", "com.whatsapp")
    try {
      val messages = Macros.folderCommandOf(Macros.findFolder(shared, null, "Messages")!!.id!!)
      val calls = Macros.folderCommandOf(Macros.findFolder(shared, "com.whatsapp", "Calls")!!.id!!)
      val category = Commands.categories(context).single { it.titleRes == R.string.title_pref_macros }
      assertEquals(
        listOf(Macros.commandOf(macro.id), messages, calls, Macros.STOP_COMMAND, Macros.RECORD_COMMAND),
        category.commands.map { it.value },
      )
      assertEquals(context.getString(R.string.macro_folder_command, "Messages"), Commands.label(context, messages))
      assertEquals(
        context.getString(R.string.macro_app_folder_command, "Calls", Macros.appName(context, "com.whatsapp")),
        Commands.find(context, calls)!!.label,
      )
      assertNull(Commands.label(context, Macros.folderCommandOf("gone")))
    } finally {
      shared.edit().remove(Macros.KEY).remove(Macros.FOLDERS_KEY).commit()
    }
  }

  @Test
  fun folderIdsSurviveTheirJson() {
    prefs.edit()
      .putString(Macros.FOLDERS_KEY, """[{"name":"A","id":"abc-1"},{"name":"B","id":"bad id"},{"name":"C"}]""")
      .commit()
    assertEquals(
      listOf(Macros.Folder("A", null, "abc-1"), Macros.Folder("B", null), Macros.Folder("C", null)),
      Macros.storedFolders(prefs),
    )
    // Written again by Add folder, the ID stays.
    Macros.addFolder(prefs, "D", null)
    assertEquals("abc-1", Macros.storedFolders(prefs)[0].id)
    assertEquals("A", Macros.findFolder(prefs, "abc-1")!!.name)
  }

  @Test
  fun macrosMoveInTheirList() {
    val whatsapp = "com.whatsapp"
    Macros.write(
      prefs,
      listOf(
        Macro("a", "A", emptyList(), app = whatsapp, inActions = true),
        Macro("x", "X", emptyList()),
        Macro("b", "B", emptyList(), app = whatsapp, inActions = true, folder = "F"),
        Macro("c", "C", emptyList(), app = whatsapp, inActions = true),
        Macro("d", "D", emptyList(), app = whatsapp, inActions = true),
      ),
    )
    // The list of the app's macros outside folders: a, c, d.
    val listed = listOf("a", "c", "d")
    assertTrue(Macros.move(prefs, listed, 2, -2))
    assertEquals(listOf("d", "a", "x", "b", "c"), Macros.read(prefs).map { it.id })
    assertEquals(listOf("d", "a", "b", "c"), Macros.inActionsOf(prefs, whatsapp).map { it.id })
    // Moving down places it right after the macro it passes; the others keep their order.
    assertTrue(Macros.move(prefs, listOf("d", "a", "c"), 0, 1))
    assertEquals(listOf("a", "d", "x", "b", "c"), Macros.read(prefs).map { it.id })
    assertTrue(Macros.move(prefs, listOf("a", "d", "c"), 0, 2))
    assertEquals(listOf("d", "x", "b", "c", "a"), Macros.read(prefs).map { it.id })
    // Out of the list, or not moving.
    assertFalse(Macros.move(prefs, listOf("d", "c", "a"), 0, -1))
    assertFalse(Macros.move(prefs, listOf("d", "c", "a"), 2, 1))
    assertFalse(Macros.move(prefs, listOf("d", "c", "a"), 1, 0))
    assertFalse(Macros.move(prefs, listOf("gone", "c"), 0, 1))
    assertEquals(listOf("d", "x", "b", "c", "a"), Macros.read(prefs).map { it.id })
  }
}
