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

import android.accessibilityservice.AccessibilityService.GESTURE_SWIPE_LEFT
import android.accessibilityservice.AccessibilityService.GESTURE_SWIPE_LEFT_AND_RIGHT
import android.accessibilityservice.AccessibilityService.GESTURE_SWIPE_RIGHT
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.selector.SwipeValueDirection
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Checks Mirror gestures in right-to-left languages, in a right-to-left layout. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "ar-ldrtl")
class GestureMirroringTest {

  private val context = RuntimeEnvironment.getApplication()
  private val prefs = SharedPreferencesUtils.getSharedPreferences(context)
  private val mirrorKey = context.getString(R.string.pref_mirror_gestures_rtl_key)
  private val next = context.getString(R.string.shortcut_value_next)
  private val previous = context.getString(R.string.shortcut_value_previous)

  @Before
  fun setUp() {
    FormFactorUtils.initialize(context)
  }

  @After
  fun forget() {
    prefs.edit().clear().commit()
  }

  private fun switchOff() {
    prefs.edit().putBoolean(mirrorKey, false).commit()
  }

  @Test
  fun onByDefault_swipesSwapCommands() {
    assertTrue(GestureMirroring.isOn(context))
    val mapping = GestureShortcutMapping(context)
    assertEquals(previous, mapping.getActionKeyFromGestureId(GESTURE_SWIPE_RIGHT))
    assertEquals(next, mapping.getActionKeyFromGestureId(GESTURE_SWIPE_LEFT))
    assertEquals(
      context.getString(R.string.pref_shortcut_right_key),
      GestureShortcutMapping.getGestureBaseKey(context, GESTURE_SWIPE_LEFT, false),
    )
    assertEquals(GESTURE_SWIPE_LEFT, GestureHints.asLaidOut(GESTURE_SWIPE_RIGHT, true))
    mapping.onUnbind()
  }

  @Test
  fun off_swipesRunTheirOwnCommands() {
    switchOff()
    assertFalse(GestureMirroring.isOn(context))
    val mapping = GestureShortcutMapping(context)
    assertEquals(next, mapping.getActionKeyFromGestureId(GESTURE_SWIPE_RIGHT))
    assertEquals(previous, mapping.getActionKeyFromGestureId(GESTURE_SWIPE_LEFT))
    assertEquals(
      context.getString(R.string.pref_shortcut_left_key),
      GestureShortcutMapping.getGestureBaseKey(context, GESTURE_SWIPE_LEFT, false),
    )
    assertEquals(
      context.getString(R.string.pref_shortcut_left_and_right_key),
      mapping.getGestureKey(GESTURE_SWIPE_LEFT_AND_RIGHT),
    )
    mapping.onUnbind()
  }

  @Test
  fun switchingOffReloadsAMappingInUse() {
    val mapping = GestureShortcutMapping(context)
    assertEquals(
      context.getString(R.string.pref_shortcut_right_key),
      mapping.getGestureKey(GESTURE_SWIPE_LEFT),
    )
    switchOff()
    assertEquals(next, mapping.getActionKeyFromGestureId(GESTURE_SWIPE_RIGHT))
    assertEquals(
      context.getString(R.string.pref_shortcut_left_key),
      mapping.getGestureKey(GESTURE_SWIPE_LEFT),
    )
    mapping.onUnbind()
  }

  @Test
  fun off_swipeRightIncreasesAValue() {
    switchOff()
    assertEquals(true, SwipeValueDirection.increases(GESTURE_SWIPE_RIGHT, GestureMirroring.isOn(context)))
  }
}

/** Checks that the switch changes nothing in a left-to-right layout. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class GestureMirroringLtrTest {

  private val context = RuntimeEnvironment.getApplication()

  @Test
  fun neverOnInALeftToRightLayout() {
    assertTrue(GestureMirroring.isSwitchedOn(context))
    assertFalse(GestureMirroring.isOn(context))
  }
}
