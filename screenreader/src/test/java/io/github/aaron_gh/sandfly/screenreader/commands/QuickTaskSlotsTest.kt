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

package io.github.aaron_gh.sandfly.screenreader.commands

import android.annotation.SuppressLint
import android.content.Context
import android.view.ContextThemeWrapper
import androidx.preference.PreferenceManager
import androidx.preference.PreferenceScreen
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureLayout
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureShortcutMapping
import io.github.aaron_gh.sandfly.screenreader.gesture.QuickTasks
import io.github.aaron_gh.sandfly.utils.FeatureSupport
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Checks the gestures of Gestures > Quick Tasks and of the Quick Tasks section of a command. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class QuickTaskSlotsTest {
  private lateinit var context: Context

  @Before
  fun setUp() {
    val app = RuntimeEnvironment.getApplication()
    FormFactorUtils.initialize(app)
    context = ContextThemeWrapper(app, R.style.SandFlySettings)
    SharedPreferencesUtils.getSharedPreferences(context).edit().clear().commit()
  }

  @After
  fun forget() {
    SharedPreferencesUtils.getSharedPreferences(context).edit().clear().commit()
  }

  @SuppressLint("RestrictedApi")
  private fun gesturesScreen(): PreferenceScreen =
    PreferenceManager(context).inflateFromResource(context, R.xml.gesture_preferences, null)

  private fun s(id: Int): String = context.getString(id)

  private fun setHandlesTwoFingerSwipes(on: Boolean) {
    SharedPreferencesUtils.getSharedPreferences(context)
      .edit()
      .putBoolean(GestureLayout.TWO_FINGER_SWIPES_KEY, on)
      .commit()
  }

  @Test
  fun quickTasksListTwoFingerSwipesWhileTheyScrollInTheApp() {
    assumeTrue(FeatureSupport.isMultiFingerGestureSupported())
    setHandlesTwoFingerSwipes(false)
    val swipeUp = s(R.string.pref_shortcut_2finger_swipe_up_key)

    val gestures =
      CommandBindings.gesturesOf(CommandBindings.gestureCategories(context, gesturesScreen(), false))
    assertFalse(gestures.any { it.baseKey == swipeUp })

    val quickTasks =
      CommandBindings.gesturesOf(
        CommandBindings.quickTaskCategories(context, gesturesScreen(), false)
      )
    assertTrue(quickTasks.any { it.baseKey == swipeUp })
  }

  @Test
  fun profilesAppsAndRulesListTwoFingerSwipesOnlyWhileTheyHandleThem() {
    assumeTrue(FeatureSupport.isMultiFingerGestureSupported())
    setHandlesTwoFingerSwipes(false)
    val swipeUp = s(R.string.pref_shortcut_2finger_swipe_up_key)
    val angles = s(R.string.pref_category_2finger_angle_shortcuts_key)
    val all =
      CommandBindings.gestureCategories(context, gesturesScreen(), false, twoFingerSwipes = true)
    assertTrue(CommandBindings.gesturesOf(all).any { it.baseKey == swipeUp })

    val without = CommandBindings.withoutTwoFingerSwipes(context, all)
    val left = CommandBindings.gesturesOf(without)
    assertFalse(left.any { it.baseKey == swipeUp })
    assertFalse(without.any { it.key == angles })
    // Every other gesture stays.
    val twoFinger = GestureShortcutMapping.twoFingerSwipeKeys(context)
    assertEquals(
      CommandBindings.gesturesOf(all).map { it.baseKey }.filter { it !in twoFinger },
      left.map { it.baseKey },
    )
  }

  @Test
  fun quickTasksListTwoFingerAngleGesturesWhereTheGesturesScreenCanShowThem() {
    val angles = s(R.string.pref_category_2finger_angle_shortcuts_key)
    setHandlesTwoFingerSwipes(true)
    val shown =
      CommandBindings.gestureCategories(context, gesturesScreen(), false).any { it.key == angles }

    setHandlesTwoFingerSwipes(false)
    assertFalse(
      CommandBindings.gestureCategories(context, gesturesScreen(), false).any { it.key == angles }
    )
    assertEquals(
      shown,
      CommandBindings.quickTaskCategories(context, gesturesScreen(), false).any { it.key == angles },
    )
    // Not while swipes run before the finger lifts, which turns them off.
    assertFalse(
      CommandBindings.quickTaskCategories(context, gesturesScreen(), true).any { it.key == angles }
    )
  }

  @Test
  fun quickTasksLeaveOutBackTapsAndShake() {
    val keys = CommandBindings.quickTaskCategories(context, gesturesScreen(), false).map { it.key }
    assertFalse(s(R.string.pref_category_back_tap_key) in keys)
    assertFalse(s(R.string.pref_category_shake_key) in keys)
    assertFalse(s(R.string.pref_category_fingerprint_touch_shortcuts_key) in keys)
  }

  @Test
  fun quickTaskSlotReadsAndSavesTheCommandInQuickTasks() {
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    val unassigned = s(R.string.shortcut_value_unassigned)
    val upKey = s(R.string.pref_shortcut_up_key)
    val tripleTapKey = s(R.string.pref_shortcut_1finger_3tap_key)
    val up = CommandBindings.QuickTaskSlot(upKey, "Swipe up")
    val tripleTap = CommandBindings.QuickTaskSlot(tripleTapKey, "Triple-tap")

    // Swipe up is one of the default Quick Tasks; triple-tap isn't.
    assertEquals(s(R.string.shortcut_value_increase_volume), up.value(context, prefs))
    assertEquals(unassigned, tripleTap.value(context, prefs))

    tripleTap.save(context, prefs, s(R.string.shortcut_value_read_from_top))
    assertEquals(s(R.string.shortcut_value_read_from_top), tripleTap.value(context, prefs))
    assertEquals(s(R.string.shortcut_value_read_from_top), QuickTasks.read(context, prefs)[tripleTapKey])
    // The gesture keeps its own command outside Quick Tasks.
    assertNull(prefs.getString(tripleTapKey, null))

    // Unassigned takes the gesture out of Quick Tasks.
    up.save(context, prefs, unassigned)
    assertFalse(upKey in QuickTasks.read(context, prefs))
    assertEquals(unassigned, up.value(context, prefs))
  }
}
