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

package io.github.aaron_gh.sandfly.screenreader.gesture

import android.accessibilityservice.AccessibilityService.GESTURE_SWIPE_UP
import io.github.aaron_gh.sandfly.screenreader.macros.Macros
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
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

/** Checks which rule of Gestures on items gives a gesture its command, and how rules are made. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ItemGesturesTest {

  private val context = RuntimeEnvironment.getApplication()
  private val prefs = SharedPreferencesUtils.getSharedPreferences(context)

  private val send = Macros.FocusedItem("^send$", regex = true, field = Macros.Field.RESOURCE_ID)
  private val inList = Macros.FocusInside("^results$", regex = true, field = Macros.Field.RESOURCE_ID)
  private val mail = Macros.AppInFront("com.example.mail")

  private fun rule(id: String, gestures: Map<String, String>, vararg tests: Macros.Test) =
    ItemGestures.Rule(id, id, Macros.Condition(tests.map { Macros.Clause(it) }), gestures)

  @Before
  fun setUp() {
    FormFactorUtils.initialize(context)
  }

  @After
  fun forget() {
    prefs.edit().clear().commit()
    ItemGestures.load(prefs)
    ItemGestures.setCheck(null)
    AppGestures.load(prefs)
    AppGestures.onWindowShown(null)
    GestureProfiles.load(prefs)
  }

  @Test
  fun firstRuleWithTheGestureWhoseConditionIsMetDecides() {
    val rules =
      listOf(
        rule("other gesture", mapOf("down" to "HOME"), send),
        rule("not met", mapOf("up" to "BACK"), inList),
        rule("met", mapOf("up" to "NEXT"), send, mail),
        rule("also met", mapOf("up" to "PREVIOUS"), send),
      )
    val met = setOf<Macros.Test>(send, mail)
    assertEquals("NEXT", ItemGestures.actionFor(rules, "up") { it in met })
    assertNull(ItemGestures.actionFor(rules, "left") { it in met })
    assertNull(ItemGestures.actionFor(rules, "up") { false })
  }

  @Test
  fun eachTestIsCheckedOnceAndOnlyForRulesWithTheGesture() {
    val rules =
      listOf(
        rule("a", mapOf("down" to "HOME"), mail),
        rule("b", mapOf("up" to "BACK"), send, inList),
        rule("c", mapOf("up" to "NEXT"), send),
      )
    val checked = ArrayList<Macros.Test>()
    val action = ItemGestures.actionFor(rules, "up") { checked += it; it == send }
    assertEquals("NEXT", action)
    assertEquals(listOf<Macros.Test>(send, inList), checked)
  }

  @Test
  fun ruleWithoutTestsAppliesNowhere() {
    val rules = listOf(rule("empty", mapOf("up" to "BACK")))
    assertNull(ItemGestures.actionFor(rules, "up") { true })
  }

  @Test
  fun reversedAndOrTestsFollowTheMacroCondition() {
    val condition =
      Macros.Condition(listOf(Macros.Clause(send), Macros.Clause(mail, not = true), Macros.Clause(inList, or = true)))
    val rules = listOf(ItemGestures.Rule("r", "r", condition, mapOf("up" to "BACK")))
    assertNull(ItemGestures.actionFor(rules, "up") { it == send || it == mail })
    assertEquals("BACK", ItemGestures.actionFor(rules, "up") { it == send })
    assertEquals("BACK", ItemGestures.actionFor(rules, "up") { it == inList })
  }

  @Test
  fun gestureRunsTheRuleCommandBeforeAppAndAfterProfile() {
    val mapping = GestureShortcutMapping(context)
    val up = mapping.getGestureKey(GESTURE_SWIPE_UP)!!
    val global = mapping.getActionKeyFromGestureId(GESTURE_SWIPE_UP)

    AppGestures.write(prefs, mapOf("com.example.mail" to AppGestures.App("Mail", mapOf(up to "APP_COMMAND"))))
    AppGestures.load(prefs)
    AppGestures.onWindowShown("com.example.mail")
    assertEquals("APP_COMMAND", mapping.getActionKeyFromGestureId(GESTURE_SWIPE_UP))

    ItemGestures.write(prefs, listOf(rule("r", mapOf(up to "ITEM_COMMAND"), send)))
    ItemGestures.load(prefs)
    var focusedSend = true
    ItemGestures.setCheck { it == send && focusedSend }
    assertEquals("ITEM_COMMAND", mapping.getActionKeyFromGestureId(GESTURE_SWIPE_UP))
    assertEquals("ITEM_COMMAND", mapping.getActionKeyFromPrefKey(up, "UNASSIGNED"))
    assertTrue(ItemGestures.usesGesture(up))

    // Another item: the app's gesture, then the global one outside the app.
    focusedSend = false
    assertEquals("APP_COMMAND", mapping.getActionKeyFromGestureId(GESTURE_SWIPE_UP))
    AppGestures.onWindowShown("com.example.other")
    assertEquals(global, mapping.getActionKeyFromGestureId(GESTURE_SWIPE_UP))

    // A gesture profile comes first.
    focusedSend = true
    GestureProfiles.write(prefs, listOf(GestureProfiles.Profile("p", "P", mapOf(up to "PROFILE_COMMAND"))))
    GestureProfiles.select(context, prefs, "p")
    assertEquals("PROFILE_COMMAND", mapping.getActionKeyFromGestureId(GESTURE_SWIPE_UP))
  }

  @Test
  fun testThatFailsCountsAsNotMet() {
    ItemGestures.write(prefs, listOf(rule("r", mapOf("up" to "BACK"), send)))
    ItemGestures.load(prefs)
    ItemGestures.setCheck { throw IllegalStateException("window gone") }
    assertNull(ItemGestures.action("up"))
    ItemGestures.setCheck(null)
    assertNull(ItemGestures.action("up"))
    ItemGestures.setCheck { true }
    assertEquals("BACK", ItemGestures.action("up"))
    assertFalse(ItemGestures.usesGesture("down"))
  }

  @Test
  fun savedRulesReadBackWithoutTestsTheyCantHave() {
    val rules =
      listOf(
        rule("a", mapOf("up" to "BACK", "down" to "UNASSIGNED"), send, inList, mail),
        rule("b", emptyMap(), Macros.KeyboardShown, Macros.ScreenLocked),
      )
    assertEquals(rules, ItemGestures.fromJson(ItemGestures.toJson(rules)))

    val withScreenTest = rule("c", mapOf("up" to "BACK"), Macros.ItemOnScreen("Play"), send)
    assertEquals(listOf(rule("c", mapOf("up" to "BACK"), send)), ItemGestures.fromJson(ItemGestures.toJson(listOf(withScreenTest))))
    assertEquals(emptyList<ItemGestures.Rule>(), ItemGestures.fromJson("{"))
  }

  @Test
  fun conditionForItemUsesAppIdAndList() {
    val item =
      ItemGestures.Item(
        appPackage = "com.example.mail",
        viewId = "com.example.mail:id/send.button",
        description = "Send",
        text = null,
        listId = "com.example.mail:id/results",
      )
    val condition = ItemGestures.conditionFor(item)
    val tests = condition.clauses.map { it.test }
    assertEquals(
      listOf(
        mail,
        Macros.FocusedItem("^send\\.button$", regex = true, field = Macros.Field.RESOURCE_ID),
        inList,
      ),
      tests,
    )
    // The ID matches only itself.
    val pattern = Macros.compilePattern((tests[1] as Macros.FocusedItem).label)!!
    assertTrue(pattern.matcher("send.button").find())
    assertFalse(pattern.matcher("sendxbutton").find())
    assertFalse(pattern.matcher("send.button2").find())
    assertEquals("Send", ItemGestures.nameFor(item, "Rule 1"))
  }

  @Test
  fun conditionForItemWithoutIdUsesDescriptionThenText() {
    val shadeItem = ItemGestures.Item(null, null, "Wi-Fi", "On", null)
    assertEquals(
      listOf<Macros.Test>(Macros.FocusedItem("Wi-Fi", field = Macros.Field.DESCRIPTION)),
      ItemGestures.conditionFor(shadeItem).clauses.map { it.test },
    )
    val textItem = ItemGestures.Item(null, null, " ", "Inbox", null)
    assertEquals(
      listOf<Macros.Test>(Macros.FocusedItem("Inbox", field = Macros.Field.TEXT)),
      ItemGestures.conditionFor(textItem).clauses.map { it.test },
    )
    assertEquals("Inbox", ItemGestures.nameFor(textItem, "Rule 1"))
    val nothing = ItemGestures.Item(null, null, null, null, null)
    assertTrue(ItemGestures.conditionFor(nothing).clauses.isEmpty())
    assertEquals("Rule 1", ItemGestures.nameFor(nothing, "Rule 1"))
  }
}
