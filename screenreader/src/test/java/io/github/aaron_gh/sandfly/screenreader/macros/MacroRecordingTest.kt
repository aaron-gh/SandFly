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

import io.github.aaron_gh.sandfly.screenreader.macros.MacroRecording.AppOpened
import io.github.aaron_gh.sandfly.screenreader.macros.MacroRecording.Command
import io.github.aaron_gh.sandfly.screenreader.macros.MacroRecording.Press
import io.github.aaron_gh.sandfly.screenreader.macros.MacroRecording.Scroll
import io.github.aaron_gh.sandfly.screenreader.macros.MacroRecording.Type
import io.github.aaron_gh.sandfly.screenreader.macros.Macros.ActOnItem
import io.github.aaron_gh.sandfly.screenreader.macros.Macros.AppInFront
import io.github.aaron_gh.sandfly.screenreader.macros.Macros.Clause
import io.github.aaron_gh.sandfly.screenreader.macros.Macros.Condition
import io.github.aaron_gh.sandfly.screenreader.macros.Macros.EndIf
import io.github.aaron_gh.sandfly.screenreader.macros.Macros.EndRepeat
import io.github.aaron_gh.sandfly.screenreader.macros.Macros.If
import io.github.aaron_gh.sandfly.screenreader.macros.Macros.ItemAct
import io.github.aaron_gh.sandfly.screenreader.macros.Macros.ItemOnScreen
import io.github.aaron_gh.sandfly.screenreader.macros.Macros.Kind
import io.github.aaron_gh.sandfly.screenreader.macros.Macros.OpenApp
import io.github.aaron_gh.sandfly.screenreader.macros.Macros.RepeatTimes
import io.github.aaron_gh.sandfly.screenreader.macros.Macros.RepeatWhile
import io.github.aaron_gh.sandfly.screenreader.macros.Macros.RunCommand
import io.github.aaron_gh.sandfly.screenreader.macros.Macros.Tap
import io.github.aaron_gh.sandfly.screenreader.macros.Macros.TapPosition
import io.github.aaron_gh.sandfly.screenreader.macros.Macros.TouchHold
import io.github.aaron_gh.sandfly.screenreader.macros.Macros.TypeText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MacroRecordingTest {
  private val app = "com.example.app"
  private val default = Macros.DEFAULT_TAP_TIMEOUT_MS

  private fun press(time: Long, label: String, shown: Set<String>? = null, inScrolled: Boolean = false) =
    Press(time, app, label, inScrolled = inScrolled, shownAfter = shown)

  private fun key(label: String) = MacroRecording.labelKey(label, null)

  private fun not(test: Macros.Test) = Condition(listOf(Clause(test, not = true)))

  private fun cond(test: Macros.Test) = Condition(listOf(Clause(test)))

  @Test
  fun scrollsThenPressInList_scrollUntilItemShown() {
    val steps =
      MacroRecording.steps(
        listOf(
          Scroll(100, app, "list", Macros.Field.RESOURCE_ID, forward = true, count = 4),
          Scroll(200, app, "list", Macros.Field.RESOURCE_ID, forward = false),
          press(300, "About phone", inScrolled = true),
        ),
        startTime = 0,
      )
    assertEquals(
      listOf(
        RepeatWhile(not(ItemOnScreen("About phone"))),
        ActOnItem("list", ItemAct.SCROLL_FORWARD, 1, field = Macros.Field.RESOURCE_ID),
        EndRepeat,
        Tap("About phone", default),
      ),
      steps,
    )
    assertNull(Macros.analyze(steps).problem)
  }

  @Test
  fun scrollThenPressOutsideList_plainScroll() {
    val steps =
      MacroRecording.steps(
        listOf(Scroll(100, app, "", null, forward = true, count = 2), press(300, "Menu")),
        startTime = 0,
      )
    assertEquals(listOf(ActOnItem("", ItemAct.SCROLL_FORWARD, 2), Tap("Menu", default)), steps)
  }

  @Test
  fun samePressThreeTimes_repeatTimes() {
    val steps =
      MacroRecording.steps(
        listOf(press(100, "Add"), press(200, "Add"), press(300, "Add"), press(400, "Done")),
        startTime = 0,
      )
    assertEquals(listOf(RepeatTimes(3), Tap("Add", default), EndRepeat, Tap("Done", default)), steps)
  }

  @Test
  fun runRepeatedUntilItemGone_repeatWhileShown() {
    val shown = setOf(key("Remove"), key("OK"))
    val gone = setOf(key("OK"))
    val steps =
      MacroRecording.steps(
        listOf(
          press(100, "Remove"),
          press(200, "OK", shown),
          press(300, "Remove"),
          press(400, "OK", shown),
          press(500, "Remove"),
          press(600, "OK", gone),
        ),
        startTime = 0,
      )
    assertEquals(
      listOf(RepeatWhile(cond(ItemOnScreen("Remove"))), Tap("Remove", default), Tap("OK", default), EndRepeat),
      steps,
    )
  }

  @Test
  fun switchTurnedOn_pressedOnlyWhenOff() {
    val steps =
      MacroRecording.steps(listOf(Press(100, app, "Wi-Fi", checkedBefore = false)), startTime = 0)
    assertEquals(
      listOf(If(not(ItemOnScreen("Wi-Fi", Kind.CHECKED))), Tap("Wi-Fi", default), EndIf),
      steps,
    )
  }

  @Test
  fun switchTurnedOff_pressedOnlyWhenOn() {
    val steps =
      MacroRecording.steps(listOf(Press(100, app, "Wi-Fi", checkedBefore = true)), startTime = 0)
    assertEquals(listOf(If(cond(ItemOnScreen("Wi-Fi", Kind.CHECKED))), Tap("Wi-Fi", default), EndIf), steps)
  }

  @Test
  fun startApp_openedFirstWhenNotInFront_endingPressesLeftOut() {
    val steps =
      MacroRecording.steps(
        listOf(
          press(100, "Compose"),
          Command(200, app, "NOTIFICATIONS"),
          Press(300, MacroRecording.SYSTEM_UI, "SandFly"),
        ),
        startTime = 0,
        startPkg = app,
        startApp = "OPEN_APP:$app/.Main",
        trailing = setOf("NOTIFICATIONS"),
      )
    assertEquals(
      listOf(If(not(AppInFront(app))), OpenApp("OPEN_APP:$app/.Main"), EndIf, Tap("Compose", default)),
      steps,
    )
  }

  @Test
  fun appOpenedAndCommands() {
    val steps =
      MacroRecording.steps(
        listOf(AppOpened(100, "launcher", "OPEN_APP:$app/.Main"), press(200, "Search"), Command(300, app, "BACK")),
        startTime = 0,
        startPkg = "other",
        startApp = "OPEN_APP:other/.Main",
      )
    assertEquals(listOf(OpenApp("OPEN_APP:$app/.Main"), Tap("Search", default), RunCommand("BACK")), steps)
  }

  @Test
  fun typingWithoutPress_tapsFieldFirst() {
    val steps =
      MacroRecording.steps(
        listOf(
          Type(100, app, "Search", Macros.Field.HINT, "weather", afterPress = false),
          press(200, "Go"),
          Press(300, app, "Search", Macros.Field.HINT, editable = true),
          Type(400, app, "Search", Macros.Field.HINT, "news", afterPress = true),
        ),
        startTime = 0,
      )
    assertEquals(
      listOf(
        Tap("Search", default, field = Macros.Field.HINT),
        TypeText("weather", replace = true),
        Tap("Go", default),
        Tap("Search", default, field = Macros.Field.HINT),
        TypeText("news", replace = true),
      ),
      steps,
    )
  }

  @Test
  fun longWait_longerTimeout() {
    val steps = MacroRecording.steps(listOf(press(10_000, "Send")), startTime = 0)
    assertEquals(listOf(Tap("Send", 15_000)), steps)
  }

  @Test
  fun pressesWithoutLabel_positionOrLeftOut_heldTouchKept() {
    val steps =
      MacroRecording.steps(
        listOf(
          Press(100, app, "", x = 10, y = 20),
          Press(200, app, "", long = true),
          Press(300, app, "Record", long = true, held = true),
          Press(400, app, "Message", long = true),
        ),
        startTime = 0,
      )
    assertEquals(
      listOf(
        TapPosition(10, 20),
        TouchHold("Record", timeoutMillis = default),
        ActOnItem("Message", ItemAct.LONG_PRESS, 1, default),
      ),
      steps,
    )
  }

  @Test
  fun maxSteps_wholeBlocksOnly() {
    val steps =
      MacroRecording.steps(
        listOf(press(100, "A"), Press(200, app, "Wi-Fi", checkedBefore = false)),
        startTime = 0,
        maxSteps = 3,
      )
    assertEquals(listOf(Tap("A", default)), steps)
  }

  @Test
  fun scrollWithoutLabel_savedAndRead() {
    val macro = Macros.Macro("id", "Scroll", listOf(ActOnItem("", ItemAct.SCROLL_FORWARD, 2)))
    assertEquals(macro, Macros.macroFromJson(Macros.macroToJson(macro)))
    val longPress = Macros.Macro("id", "Long", listOf(ActOnItem("", ItemAct.LONG_PRESS)))
    assertEquals(emptyList<Macros.Step>(), Macros.macroFromJson(Macros.macroToJson(longPress))?.steps)
  }

  @Test
  fun wholeText_escapedAndAnchored() {
    assertEquals("^System$", MacroRecording.wholeText("System"))
    assertEquals("^Sound & vibration \\(on\\)$", MacroRecording.wholeText("Sound & vibration (on)"))
    assertEquals("^Long start", MacroRecording.wholeText("Long start", prefix = true))
    val pattern = Macros.compilePattern(MacroRecording.wholeText("System"))!!
    assertEquals(false, pattern.matcher("Android System notification:").find())
    assertEquals(true, pattern.matcher("system").find())
    assertEquals(true, Macros.compilePattern(MacroRecording.wholeText("a+b (1) [x] {2} \\ $ ^ | ? * ."))!!.matcher("a+b (1) [x] {2} \\ $ ^ | ? * .").find())
  }

  @Test
  fun anyNumber_matchesOtherSizesCountsAndTimes() {
    val size = MacroRecording.anyNumber(MacroRecording.wholeText("Clear chat (1.8 MB)"))!!
    val pattern = Macros.compilePattern(size)!!
    for (text in listOf("Clear chat (1.8 MB)", "Clear chat (980 KB)", "Clear chat (0 B)", "Clear chat (1,2 Mo)", "Clear chat (12 MB)")) {
      assertEquals(text, true, pattern.matcher(text).find())
    }
    assertEquals(false, pattern.matcher("Clear chat").find())
    assertEquals(false, pattern.matcher("Clear all chats (1.8 MB)").find())

    val count = Macros.compilePattern(MacroRecording.anyNumber(MacroRecording.wholeText("Unread messages, 12"))!!)!!
    assertEquals(true, count.matcher("Unread messages, 3").find())
    val time = Macros.compilePattern(MacroRecording.anyNumber(MacroRecording.wholeText("Alarm 7:30"))!!)!!
    assertEquals(true, time.matcher("Alarm 10:05").find())
    val prefix = Macros.compilePattern(MacroRecording.anyNumber(MacroRecording.wholeText("3 new messages from", prefix = true))!!)!!
    assertEquals(true, prefix.matcher("25 new messages from Anna").find())
  }

  @Test
  fun anyNumber_keepsLabelsWithoutNumbersOrWithNumbersOnly() {
    assertNull(MacroRecording.anyNumber(MacroRecording.wholeText("Clear chat")))
    assertNull(MacroRecording.anyNumber(MacroRecording.wholeText("12")))
    assertNull(MacroRecording.anyNumber(MacroRecording.wholeText("1.8 MB")))
    // Digits in a word are part of the word.
    assertNull(MacroRecording.anyNumber(MacroRecording.wholeText("Play mp3")))
    assertEquals("^Track \\d[\\d.,]*$", MacroRecording.anyNumber(MacroRecording.wholeText("Track 07")))
  }

  @Test
  fun regexLabels_keptInSteps() {
    val steps =
      MacroRecording.steps(
        listOf(
          Scroll(100, app, "^list$", Macros.Field.RESOURCE_ID, forward = true, regex = true),
          Press(200, app, "^System$", regex = true, inScrolled = true),
          Press(300, app, "^Wi-Fi$", regex = true, checkedBefore = false),
        ),
        startTime = 0,
      )
    assertEquals(
      listOf(
        RepeatWhile(not(ItemOnScreen("^System$", regex = true))),
        ActOnItem("^list$", ItemAct.SCROLL_FORWARD, 1, regex = true, field = Macros.Field.RESOURCE_ID),
        EndRepeat,
        Tap("^System$", default, regex = true),
        If(not(ItemOnScreen("^Wi-Fi$", Kind.CHECKED, regex = true))),
        Tap("^Wi-Fi$", default, regex = true),
        EndIf,
      ),
      steps,
    )
  }
}
