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

package io.github.aaron_gh.sandfly.screenreader.scripting

import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** The answers of the rule checks that skip walks and keep answers, against merged rules. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ScriptRulesFastPathTest {
  @Test
  fun aRuleOnTheItemGroupsItWithoutTheWalkingRule() {
    val row = node(id = "app:id/row")
    val rules =
      ScriptRules.ofRules(
        listOf(
          ScriptRule(match = query("""{"has":{"text":"x"}}"""), group = true),
          ScriptRule(id = "row", group = true),
        )
      )

    assertTrue(rules.isGrouped(wrap(row)))
  }

  @Test
  fun aWalkingRuleStillGroupsWhenNoOtherRuleDecides() {
    val row = node(id = "app:id/row")
    add(row, node(text = "Like"))
    val other = node(id = "app:id/other")
    add(other, node(text = "Share"))
    val rules =
      ScriptRules.ofRules(listOf(ScriptRule(match = query("""{"has":{"text":"Like"}}"""), group = true)))

    assertTrue(rules.isGrouped(wrap(row)))
    assertFalse(rules.isGrouped(wrap(other)))
  }

  @Test
  fun rulesForOtherAppsAndSandFlyChangeNothing() {
    val there = node(id = "app:id/ad", packageName = "com.example")
    val elsewhere = node(id = "app:id/ad", packageName = "com.other")
    val own = node(id = "app:id/ad", packageName = "sandfly")
    val forOneApp = ScriptRules.ofRules(listOf(ScriptRule(id = "ad", hide = Hide.SELF)), setOf("com.example"), "sandfly")
    val forAll = ScriptRules.ofRules(listOf(ScriptRule(id = "ad", hide = Hide.SELF)), null, "sandfly")

    assertTrue(forOneApp.isHidden(wrap(there)))
    assertFalse(forOneApp.isHidden(wrap(elsewhere)))
    assertTrue(forAll.isHidden(wrap(elsewhere)))
    assertFalse(forAll.isHidden(wrap(own)))
    assertNull(forAll.resolve(wrap(own)))
  }

  @Test
  fun hidingAllIsTheFirstHidingRulesSay() {
    val row = node(id = "app:id/row")
    val label = node(text = "Label")
    add(row, label)
    val rules =
      ScriptRules.ofRules(
        listOf(ScriptRule(id = "row", hide = Hide.SELF), ScriptRule(id = "row", hide = Hide.ALL))
      )

    assertTrue(rules.isHidden(wrap(row)))
    assertFalse(rules.isHidden(wrap(label)))
  }

  @Test
  fun hidingAllHidesItemsInItAtAnyDepth() {
    val list = node(id = "app:id/list")
    val row = node()
    val label = node(text = "One")
    val other = node(text = "Two")
    add(list, row)
    add(row, label)
    add(row, other)
    val rules = ScriptRules.ofRules(listOf(ScriptRule(id = "list", hide = Hide.ALL)))

    assertTrue(rules.isHidden(wrap(label)))
    // Answered from what the walk for the first label kept for the row.
    assertTrue(rules.isHidden(wrap(other)))
    assertTrue(rules.isHidden(wrap(row)))
  }

  @Test
  fun anItemOutsideAHidingItemStaysShown() {
    val screen = node()
    val list = node(id = "app:id/list")
    val header = node(text = "Header")
    add(screen, list)
    add(screen, header)
    add(list, node(text = "Row"))
    val rules = ScriptRules.ofRules(listOf(ScriptRule(id = "list", hide = Hide.ALL)))

    assertFalse(rules.isHidden(wrap(header)))
    assertFalse(rules.isHidden(wrap(screen)))
  }

  @Test
  fun silencingAllIsTheFirstSilencingRulesSay() {
    val row = node(id = "app:id/row")
    val label = node(text = "Label")
    add(row, label)
    val selfFirst =
      ScriptRules.ofRules(
        listOf(ScriptRule(id = "row", silence = Hide.SELF), ScriptRule(id = "row", silence = Hide.ALL))
      )
    val allFirst =
      ScriptRules.ofRules(
        listOf(ScriptRule(id = "row", silence = Hide.ALL), ScriptRule(id = "row", silence = Hide.SELF))
      )

    assertTrue(selfFirst.isSilenced(wrap(row)))
    assertFalse(selfFirst.isSilenced(wrap(label)))
    assertTrue(allFirst.isSilenced(wrap(label)))
  }

  @Test
  fun aRuleOnTextSeesTheTextChange() {
    val button = node(id = "app:id/button", text = "Play")
    val rules = ScriptRules.ofRules(listOf(ScriptRule(match = query("""{"text":"Play"}"""), hide = Hide.SELF)))

    assertTrue(rules.isHidden(wrap(button)))
    button.text = "Pause"
    assertFalse(rules.isHidden(wrap(button)))
  }

  @Test
  fun readPartsComeFromTheFirstRuleThatHasThem() {
    val row = node(id = "app:id/row")
    val first = listOf(ReadPart(path = listOf(1)))
    val second = listOf(ReadPart(path = listOf(2)))
    val rules =
      ScriptRules.ofRules(
        listOf(
          ScriptRule(id = "row", label = "Row"),
          ScriptRule(id = "row", read = first),
          ScriptRule(id = "row", read = second),
        )
      )

    assertEquals(first, rules.readParts(wrap(row)))
    // Kept with the merged rule.
    assertEquals(first, rules.readParts(wrap(row)))
    assertEquals("Row", rules.resolve(wrap(row))?.label)
    assertNull(rules.readParts(wrap(node(id = "app:id/other"))))
  }

  @Test
  fun onlyQueriesOnTextsUseTexts() {
    assertTrue(query("""{"text":"a"}""").usesTextOrDescription)
    assertTrue(query("""{"contains":"a"}""").usesTextOrDescription)
    assertTrue(query("""{"has":{"contentDescription":"a"}}""").usesTextOrDescription)
    assertTrue(query("""{"inside":{"textContains":"a"}}""").usesTextOrDescription)
    assertFalse(query("""{"contains":"row","field":"id"}""").usesTextOrDescription)
    assertFalse(query("""{"className":"Button","checked":true,"has":{"id":"icon"}}""").usesTextOrDescription)
    // The role the app named is read from the node itself, like role and className.
    assertFalse(query("""{"roleDescription":"main"}""").usesTextOrDescription)
  }

  private fun query(json: String): NodeQuery = NodeQuery.of(JSONObject(json))

  private fun wrap(node: AccessibilityNodeInfo) = AccessibilityNodeInfoCompat.wrap(node)

  private fun node(
    id: String? = null,
    text: String? = null,
    packageName: String = "com.example",
  ): AccessibilityNodeInfo =
    AccessibilityNodeInfo.obtain().apply {
      viewIdResourceName = id
      this.text = text
      this.packageName = packageName
      isVisibleToUser = true
    }

  private fun add(parent: AccessibilityNodeInfo, child: AccessibilityNodeInfo) {
    shadowOf(parent).addChild(child)
  }
}
