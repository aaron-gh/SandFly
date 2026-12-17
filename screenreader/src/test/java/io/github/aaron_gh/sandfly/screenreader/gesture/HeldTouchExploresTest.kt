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

/** Checks which switch decides whether the rest of a touch explores after a gesture ran before lifting. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HeldTouchExploresTest {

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
    prefs.edit().putBoolean(context.getString(R.string.pref_held_touch_explores_key), on).commit()

  private fun useProfile(explores: Boolean?) {
    GestureProfiles.write(prefs, listOf(GestureProfiles.Profile("p", "Profile", emptyMap(), heldTouchExplores = explores)))
    prefs.edit().putString(GestureProfiles.ACTIVE_KEY, "p").commit()
    GestureProfiles.load(prefs)
  }

  private fun showApp(explores: Boolean?) {
    AppGestures.write(prefs, mapOf(app to AppGestures.App("Mail", mapOf(key to "HOME"), heldTouchExplores = explores)))
    AppGestures.load(prefs)
    AppGestures.onWindowShown(app)
  }

  @Test
  fun defaultIsTheGesturesScreenSwitchAndOn() {
    assertTrue(HeldTouchExplores.isOn(context, null, key))
    setDefault(false)
    assertFalse(HeldTouchExplores.isOn(context, null, key))
  }

  @Test
  fun profileInUseDecidesForTheGesturesScreenAndItsOwnGestures() {
    useProfile(explores = false)
    assertFalse(HeldTouchExplores.isOn(context, null, key))
    assertFalse(HeldTouchExplores.isOn(context, GestureOrder.Source.PROFILE, key))
  }

  @Test
  fun appDecidesForItsOwnGestures() {
    useProfile(explores = false)
    showApp(explores = true)
    assertTrue(HeldTouchExplores.isOn(context, GestureOrder.Source.APP, key))
    // A gesture the app doesn't set keeps the profile's switch.
    assertFalse(HeldTouchExplores.isOn(context, null, key))
  }

  @Test
  fun appFollowingDefaultFallsBackToTheProfile() {
    useProfile(explores = false)
    showApp(explores = null)
    assertFalse(HeldTouchExplores.isOn(context, GestureOrder.Source.APP, key))
  }

  @Test
  fun swipeHoldOnLiftIsKeptApart() {
    AppGestures.write(
      prefs,
      mapOf(app to AppGestures.App("Mail", mapOf(key to "HOME"), swipeHoldOnLift = true, heldTouchExplores = false)),
    )
    AppGestures.load(prefs)
    AppGestures.onWindowShown(app)
    assertFalse(HeldTouchExplores.isOn(context, GestureOrder.Source.APP, key))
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
        heldTouchExplores = false,
      )
    ItemGestures.write(prefs, listOf(rule))
    ItemGestures.load(prefs)
    ItemGestures.setCheck { true }
    assertFalse(HeldTouchExplores.isOn(context, GestureOrder.Source.ITEMS, key))
  }

  @Test
  fun valueSameAsDefaultIsNotKept() {
    assertNull(HeldTouchExplores.ownValue(context, true))
    assertEquals(false, HeldTouchExplores.ownValue(context, false))
    setDefault(false)
    assertNull(HeldTouchExplores.ownValue(context, false))
    assertEquals(true, HeldTouchExplores.ownValue(context, true))
  }

  @Test
  fun storesKeepTheSwitchAndLeaveItOutWhenItFollowsDefault() {
    val profiles = listOf(GestureProfiles.Profile("p", "P", emptyMap(), heldTouchExplores = true))
    assertEquals(true, GestureProfiles.fromJson(GestureProfiles.toJson(profiles)).single().heldTouchExplores)
    val apps = mapOf(app to AppGestures.App("Mail", emptyMap(), heldTouchExplores = false))
    assertEquals(false, AppGestures.fromJson(AppGestures.toJson(apps))[app]?.heldTouchExplores)
    val rules = listOf(ItemGestures.Rule("r", "R", Macros.Condition(emptyList()), heldTouchExplores = true))
    assertEquals(true, ItemGestures.fromJson(ItemGestures.toJson(rules)).single().heldTouchExplores)
    val plain = AppGestures.App("Mail", emptyMap())
    assertFalse(AppGestures.toJson(mapOf(app to plain)).contains("heldTouchExplores"))
    assertNull(AppGestures.fromJson(AppGestures.toJson(mapOf(app to plain)))[app]?.heldTouchExplores)
  }
}
