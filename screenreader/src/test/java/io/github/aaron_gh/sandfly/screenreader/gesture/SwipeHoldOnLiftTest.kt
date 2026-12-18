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

import io.github.aaron_gh.sandfly.screenreader.R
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

/** Checks which switch decides whether a swipe and hold runs after the finger lifts. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SwipeHoldOnLiftTest {

  private val context = RuntimeEnvironment.getApplication()
  private val prefs = SharedPreferencesUtils.getSharedPreferences(context)
  private val key = "pref_shortcut_right_and_hold"
  private val app = "com.example.mail"

  @Before
  fun setUp() {
    FormFactorUtils.initialize(context)
  }

  @After
  fun forget() {
    prefs.edit().clear().commit()
    GestureProfiles.load(prefs)
    AppGestures.load(prefs)
    AppGestures.onWindowShown(null)
    ItemGestures.load(prefs)
    ItemGestures.setCheck(null)
  }

  private fun setDefault(on: Boolean) =
    prefs.edit().putBoolean(context.getString(R.string.pref_swipe_hold_on_lift_key), on).commit()

  private fun useProfile(onLift: Boolean?) {
    GestureProfiles.write(prefs, listOf(GestureProfiles.Profile("p", "Profile", emptyMap(), swipeHoldOnLift = onLift)))
    prefs.edit().putString(GestureProfiles.ACTIVE_KEY, "p").commit()
    GestureProfiles.load(prefs)
  }

  private fun showApp(onLift: Boolean?) {
    AppGestures.write(prefs, mapOf(app to AppGestures.App("Mail", mapOf(key to "HOME"), swipeHoldOnLift = onLift)))
    AppGestures.load(prefs)
    AppGestures.onWindowShown(app)
  }

  @Test
  fun defaultIsTheGesturesScreenSwitch() {
    assertFalse(SwipeHoldOnLift.isOn(context, null, key))
    setDefault(true)
    assertTrue(SwipeHoldOnLift.isOn(context, null, key))
  }

  @Test
  fun profileInUseDecidesForTheGesturesScreenAndItsOwnGestures() {
    useProfile(onLift = true)
    assertTrue(SwipeHoldOnLift.isOn(context, null, key))
    assertTrue(SwipeHoldOnLift.isOn(context, GestureOrder.Source.PROFILE, key))
  }

  @Test
  fun appDecidesForItsOwnGestures() {
    useProfile(onLift = true)
    showApp(onLift = false)
    assertFalse(SwipeHoldOnLift.isOn(context, GestureOrder.Source.APP, key))
    // A gesture the app doesn't set keeps the profile's switch.
    assertTrue(SwipeHoldOnLift.isOn(context, null, key))
  }

  @Test
  fun appFollowingDefaultFallsBackToTheProfile() {
    useProfile(onLift = true)
    showApp(onLift = null)
    assertTrue(SwipeHoldOnLift.isOn(context, GestureOrder.Source.APP, key))
  }

  @Test
  fun ruleOfGesturesOnItemsDecidesForItsGestures() {
    setDefault(true)
    val rule =
      ItemGestures.Rule(
        "r",
        "Send",
        Macros.Condition(listOf(Macros.Clause(Macros.AppInFront(app)))),
        mapOf(key to "HOME"),
        swipeHoldOnLift = false,
      )
    ItemGestures.write(prefs, listOf(rule))
    ItemGestures.load(prefs)
    ItemGestures.setCheck { true }
    assertFalse(SwipeHoldOnLift.isOn(context, GestureOrder.Source.ITEMS, key))
  }

  @Test
  fun valueSameAsDefaultIsNotKept() {
    assertNull(SwipeHoldOnLift.ownValue(context, false))
    assertEquals(true, SwipeHoldOnLift.ownValue(context, true))
    setDefault(true)
    assertNull(SwipeHoldOnLift.ownValue(context, true))
    assertEquals(false, SwipeHoldOnLift.ownValue(context, false))
  }

  @Test
  fun storesKeepTheSwitchAndLeaveItOutWhenItFollowsDefault() {
    val profiles = listOf(GestureProfiles.Profile("p", "P", emptyMap(), swipeHoldOnLift = true))
    assertEquals(true, GestureProfiles.fromJson(GestureProfiles.toJson(profiles)).single().swipeHoldOnLift)
    val apps = mapOf(app to AppGestures.App("Mail", emptyMap(), swipeHoldOnLift = false))
    assertEquals(false, AppGestures.fromJson(AppGestures.toJson(apps))[app]?.swipeHoldOnLift)
    val rules = listOf(ItemGestures.Rule("r", "R", Macros.Condition(emptyList()), swipeHoldOnLift = true))
    assertEquals(true, ItemGestures.fromJson(ItemGestures.toJson(rules)).single().swipeHoldOnLift)
    val plain = AppGestures.App("Mail", emptyMap())
    assertFalse(AppGestures.toJson(mapOf(app to plain)).contains("swipeHoldOnLift"))
    assertNull(AppGestures.fromJson(AppGestures.toJson(mapOf(app to plain)))[app]?.swipeHoldOnLift)
  }
}
