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

/** Checks which switch decides whether SandFly handles the two-finger swipes of a touch. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TwoFingerSwipesTest {

  private val context = RuntimeEnvironment.getApplication()
  private val prefs = SharedPreferencesUtils.getSharedPreferences(context)
  private val app = "com.example.reader"

  @Before
  fun setUp() {
    FormFactorUtils.initialize(context)
  }

  @After
  fun forget() {
    prefs.edit().clear().commit()
    GestureOrder.load(prefs)
    GestureProfiles.load(prefs)
    AppGestures.load(prefs)
    AppGestures.onWindowShown(null)
    ItemGestures.load(prefs)
    ItemGestures.setCheck(null)
  }

  private fun setDefault(on: Boolean) =
    prefs.edit().putBoolean(GestureLayout.TWO_FINGER_SWIPES_KEY, on).commit()

  private fun useProfile(on: Boolean?) {
    GestureProfiles.write(prefs, listOf(GestureProfiles.Profile("p", "Profile", emptyMap(), twoFingerSwipes = on)))
    prefs.edit().putString(GestureProfiles.ACTIVE_KEY, "p").commit()
    GestureProfiles.load(prefs)
  }

  private fun showApp(on: Boolean?) {
    AppGestures.write(prefs, mapOf(app to AppGestures.App("Reader", emptyMap(), twoFingerSwipes = on)))
    AppGestures.load(prefs)
    AppGestures.onWindowShown(app)
  }

  private fun rule(on: Boolean?, clauses: List<Macros.Clause> = listOf(Macros.Clause(Macros.AppInFront(app)))) =
    ItemGestures.Rule("r", "List", Macros.Condition(clauses), twoFingerSwipes = on)

  private fun useRules(vararg rules: ItemGestures.Rule) {
    ItemGestures.write(prefs, rules.toList())
    ItemGestures.load(prefs)
  }

  @Test
  fun defaultIsTheGesturesScreenSwitch() {
    assertFalse(TwoFingerSwipes.isHandled(false))
    assertTrue(TwoFingerSwipes.isHandled(true))
    setDefault(true)
    assertTrue(TwoFingerSwipes.isOnByDefault(context))
    assertTrue(TwoFingerSwipes.isOnIn(context, null))
    assertFalse(TwoFingerSwipes.isOnIn(context, false))
  }

  @Test
  fun profileInUseDecides() {
    useProfile(on = true)
    assertTrue(TwoFingerSwipes.isHandled(false))
    useProfile(on = null)
    assertFalse(TwoFingerSwipes.isHandled(false))
  }

  @Test
  fun appShownDecides() {
    showApp(on = false)
    assertFalse(TwoFingerSwipes.isHandled(true))
    AppGestures.onWindowShown("com.example.other")
    assertTrue(TwoFingerSwipes.isHandled(true))
  }

  @Test
  fun appFollowingDefaultFallsBackToTheProfile() {
    useProfile(on = true)
    showApp(on = null)
    assertTrue(TwoFingerSwipes.isHandled(false))
  }

  @Test
  fun ruleDecidesWhileItsConditionIsMet() {
    useRules(rule(on = false))
    ItemGestures.setCheck { true }
    assertFalse(TwoFingerSwipes.isHandled(true))
    ItemGestures.setCheck { false }
    assertTrue(TwoFingerSwipes.isHandled(true))
  }

  @Test
  fun ruleWithoutTestsOrSwitchDecidesNothing() {
    val checked = ArrayList<Macros.Test>()
    assertNull(
      ItemGestures.twoFingerSwipesFor(listOf(rule(on = true, clauses = emptyList()), rule(on = null))) {
        checked += it
        true
      }
    )
    // A rule that follows Default checks no condition.
    assertTrue(checked.isEmpty())
    assertEquals(
      false,
      ItemGestures.twoFingerSwipesFor(listOf(rule(on = null), rule(on = false), rule(on = true))) { true },
    )
  }

  @Test
  fun firstSourceInGestureOrderDecides() {
    val order = GestureOrder.parse("app,items,profile")
    assertEquals(false, TwoFingerSwipes.own(order, { true }, { null }, { false }))
    assertEquals(true, TwoFingerSwipes.own(GestureOrder.DEFAULT, { true }, { null }, { false }))
    assertEquals(true, TwoFingerSwipes.own(order, { true }, { null }, { null }))
    assertNull(TwoFingerSwipes.own(order, { null }, { null }, { null }))
  }

  @Test
  fun laterSourcesAreNotAskedOnceOneDecides() {
    var asked = false
    TwoFingerSwipes.own(GestureOrder.DEFAULT, { true }, { asked = true; null }, { asked = true; null })
    assertFalse(asked)
  }

  @Test
  fun valueSameAsDefaultIsNotKept() {
    assertNull(TwoFingerSwipes.ownValue(context, false))
    assertEquals(true, TwoFingerSwipes.ownValue(context, true))
    setDefault(true)
    assertNull(TwoFingerSwipes.ownValue(context, true))
    assertEquals(false, TwoFingerSwipes.ownValue(context, false))
  }

  @Test
  fun onAnywhereCountsProfilesAppsAndRules() {
    assertFalse(TwoFingerSwipes.isOnAnywhere(prefs))
    useRules(rule(on = true))
    assertTrue(TwoFingerSwipes.isOnAnywhere(prefs))
    useRules()
    showApp(on = false)
    assertFalse(TwoFingerSwipes.isOnAnywhere(prefs))
    showApp(on = true)
    assertTrue(TwoFingerSwipes.isOnAnywhere(prefs))
  }

  @Test
  fun storesKeepTheSwitchAndLeaveItOutWhenItFollowsDefault() {
    val profiles = listOf(GestureProfiles.Profile("p", "P", emptyMap(), twoFingerSwipes = true))
    assertEquals(true, GestureProfiles.fromJson(GestureProfiles.toJson(profiles)).single().twoFingerSwipes)
    val apps = mapOf(app to AppGestures.App("Reader", emptyMap(), twoFingerSwipes = false))
    assertEquals(false, AppGestures.fromJson(AppGestures.toJson(apps))[app]?.twoFingerSwipes)
    val rules = listOf(rule(on = true))
    assertEquals(true, ItemGestures.fromJson(ItemGestures.toJson(rules)).single().twoFingerSwipes)
    val plain = AppGestures.App("Reader", emptyMap())
    assertFalse(AppGestures.toJson(mapOf(app to plain)).contains("twoFingerSwipes"))
    assertNull(AppGestures.fromJson(AppGestures.toJson(mapOf(app to plain)))[app]?.twoFingerSwipes)
  }
}
