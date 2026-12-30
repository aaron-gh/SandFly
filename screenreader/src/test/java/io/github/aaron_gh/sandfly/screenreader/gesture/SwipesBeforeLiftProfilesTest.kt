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
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.gestures.GestureConfiguration
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold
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

/** Checks that a gesture profile follows Default's Recognize swipes before lifting unless set. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SwipesBeforeLiftProfilesTest {

  private val context = RuntimeEnvironment.getApplication()
  private val prefs = SharedPreferencesUtils.getSharedPreferences(context)

  @Before
  fun setUp() {
    FormFactorUtils.initialize(context)
    prefs.edit().clear().commit()
  }

  @After
  fun forget() {
    prefs.edit().clear().commit()
    GestureProfiles.load(prefs)
    GestureConfiguration.setSwipesBeforeLift(false)
  }

  private fun setDefault(on: Boolean) {
    prefs.edit().putBoolean(context.getString(R.string.pref_swipes_before_lift_key), on).commit()
  }

  private fun useProfile(swipesBeforeLift: Boolean?): GestureProfiles.Profile {
    val profile = GestureProfiles.Profile("p", "Walking", emptyMap(), swipesBeforeLift)
    GestureProfiles.write(prefs, listOf(profile))
    GestureProfiles.select(context, prefs, "p")
    return profile
  }

  @Test
  fun profileFollowsDefaultWhenOn() {
    setDefault(true)
    val profile = useProfile(null)
    assertTrue(SwipesBeforeLift.isOnInProfile(context, profile))
    assertTrue(SwipesBeforeLift.isOn(context))
    assertTrue(GestureConfiguration.swipesBeforeLift())
  }

  @Test
  fun profileFollowsDefaultWhenOff() {
    setDefault(false)
    val profile = useProfile(null)
    assertFalse(SwipesBeforeLift.isOnInProfile(context, profile))
    assertFalse(SwipesBeforeLift.isOn(context))
  }

  @Test
  fun profileTurnedOffWhileDefaultIsOn() {
    setDefault(true)
    useProfile(false)
    assertFalse(SwipesBeforeLift.isOn(context))
    assertFalse(GestureConfiguration.swipesBeforeLift())
    assertTrue(SwipesBeforeLift.isOnByDefault(context))
    GestureProfiles.select(context, prefs, "")
    assertTrue(SwipesBeforeLift.isOn(context))
    assertTrue(GestureConfiguration.swipesBeforeLift())
  }

  @Test
  fun profileTurnedOnWhileDefaultIsOff() {
    setDefault(false)
    useProfile(true)
    assertTrue(SwipesBeforeLift.isOn(context))
    assertFalse(SwipesBeforeLift.isOnByDefault(context))
  }

  @Test
  fun valueSameAsDefaultIsSavedAsFollowingDefault() {
    setDefault(true)
    assertNull(SwipesBeforeLift.profileValue(context, true))
    assertEquals(false, SwipesBeforeLift.profileValue(context, false))
    setDefault(false)
    assertNull(SwipesBeforeLift.profileValue(context, false))
    assertEquals(true, SwipesBeforeLift.profileValue(context, true))
  }

  private val twoFingerAngles: String
    get() = context.getString(R.string.pref_category_2finger_angle_shortcuts_key)

  private fun setHandlesTwoFingerSwipes(on: Boolean) {
    prefs.edit().putBoolean(GestureLayout.TWO_FINGER_SWIPES_KEY, on).commit()
  }

  @Test
  fun twoFingerAngleGesturesAreHiddenWhileSwipesRunBeforeTheLift() {
    setHandlesTwoFingerSwipes(true)
    setDefault(false)
    assertFalse(SwipesBeforeLift.hidesCategory(context, twoFingerAngles))
    setDefault(true)
    assertTrue(SwipesBeforeLift.hidesCategory(context, twoFingerAngles))
    assertFalse(SwipesBeforeLift.hidesCategory(context, twoFingerAngles, false))
  }

  @Test
  fun twoStrokeSwipeCategoriesAreHiddenWhileTheirTimeIsOff() {
    val oneDirection = context.getString(R.string.pref_category_1finger_two_stroke_shortcuts_key)
    val angleFirst =
      context.getString(R.string.pref_category_1finger_two_stroke_up_and_left_shortcuts_key)
    setDefault(false)
    assertTrue(SwipesBeforeLift.hidesCategory(context, oneDirection))
    assertTrue(SwipesBeforeLift.hidesCategory(context, angleFirst))
    prefs
      .edit()
      .putString(context.getString(R.string.pref_two_stroke_swipe_time_key), "1000")
      .commit()
    assertFalse(SwipesBeforeLift.hidesCategory(context, oneDirection))
    assertFalse(SwipesBeforeLift.hidesCategory(context, angleFirst))
    // Swipes before the lift hide only those with a back-and-forth or angle swipe.
    setDefault(true)
    assertFalse(SwipesBeforeLift.hidesCategory(context, oneDirection))
    assertTrue(SwipesBeforeLift.hidesCategory(context, angleFirst))
  }

  @Test
  fun twoFingerAngleGesturesAreHiddenWhileTwoFingerSwipesScroll() {
    setDefault(false)
    setHandlesTwoFingerSwipes(false)
    assertTrue(SwipesBeforeLift.hidesCategory(context, twoFingerAngles))
    assertFalse(
      SwipesBeforeLift.hidesCategory(
        context,
        context.getString(R.string.pref_category_1finger_angle_shortcuts_key),
      )
    )
  }

  @Test
  fun twoFingerAngleGesturesFollowTheSwitchOfAProfile() {
    setDefault(false)
    setHandlesTwoFingerSwipes(false)
    assertFalse(SwipesBeforeLift.hidesCategory(context, twoFingerAngles, false, true))
    assertTrue(SwipesBeforeLift.hidesCategory(context, twoFingerAngles, true, true))
    setHandlesTwoFingerSwipes(true)
    assertTrue(SwipesBeforeLift.hidesCategory(context, twoFingerAngles, false, false))
  }

  @Test
  fun twoFingerAngleGestureHasNoCommandWhileSwipesRunBeforeTheLift() {
    setHandlesTwoFingerSwipes(true)
    prefs
      .edit()
      .putString(
        context.getString(R.string.pref_shortcut_2finger_up_and_right_key),
        context.getString(R.string.shortcut_value_home),
      )
      .commit()
    setDefault(false)
    assertTrue(
      GestureShortcutMapping(context).isAssigned(GestureManifold.GESTURE_2_FINGER_SWIPE_UP_AND_RIGHT)
    )
    setDefault(true)
    assertFalse(
      GestureShortcutMapping(context).isAssigned(GestureManifold.GESTURE_2_FINGER_SWIPE_UP_AND_RIGHT)
    )
  }

  @Test
  fun twoFingerAngleGesturesHaveNoCommandByDefault() {
    val mapping = GestureShortcutMapping(context)
    for (gestureId in -129..-122) {
      assertTrue(GestureConfiguration.isTwoFingerAngle(gestureId))
      assertFalse(mapping.isAssigned(gestureId))
    }
    assertFalse(GestureConfiguration.isTwoFingerAngle(GestureManifold.GESTURE_2_FINGER_SCRUB))
  }

  @Test
  fun valueIsKeptInTheSavedProfiles() {
    val profiles =
      listOf(
        GestureProfiles.Profile("a", "On", emptyMap(), true),
        GestureProfiles.Profile("b", "Off", emptyMap(), false),
        GestureProfiles.Profile("c", "Default", emptyMap(), null),
      )
    val json = GestureProfiles.toJson(profiles)
    assertEquals(profiles, GestureProfiles.fromJson(json))
    assertFalse(json.substringAfter("\"c\"").contains("swipesBeforeLift"))
  }
}
