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

package com.google.android.accessibility.talkback.gesture

import android.accessibilityservice.AccessibilityService.GESTURE_SWIPE_UP
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.utils.FormFactorUtils
import com.google.android.accessibility.utils.SharedPreferencesUtils
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Checks the gestures loaded again after settings profiles wrote settings. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class GestureMapSettingsProfilesTest {
  private val context = RuntimeEnvironment.getApplication()
  private val prefs = SharedPreferencesUtils.getSharedPreferences(context)

  @Before
  fun setUp() {
    FormFactorUtils.initialize(context)
  }

  @After
  fun forget() {
    prefs.edit().clear().commit()
  }

  @Test
  fun secondGestureSetIsNotUsedWhileGestureSetsAreOff() {
    // Saved while gesture sets were on, as after importing settings from another phone.
    val swipeUp = context.getString(R.string.pref_shortcut_up_key)
    val secondSet = context.getString(R.string.shortcut_value_next_window)
    prefs
      .edit()
      .putBoolean(context.getString(R.string.pref_multiple_gesture_set_key), false)
      .putString(context.getString(R.string.pref_gesture_set_key), "1")
      .putString(GestureShortcutMapping.getPrefKeyWithGestureSet(swipeUp, 1), secondSet)
      .commit()
    val mapping = GestureShortcutMapping(context)
    val firstSet = mapping.getActionKeyFromGestureId(GESTURE_SWIPE_UP)

    mapping.onSettingsProfilesApplied()

    assertEquals(firstSet, mapping.getActionKeyFromGestureId(GESTURE_SWIPE_UP))
  }

  @Test
  fun nothingIsLoadedAfterTheServiceStops() {
    val swipeUp = context.getString(R.string.pref_shortcut_up_key)
    val mapping = GestureShortcutMapping(context)
    val before = mapping.getActionKeyFromGestureId(GESTURE_SWIPE_UP)
    mapping.onUnbind()
    prefs.edit().putString(swipeUp, context.getString(R.string.shortcut_value_next_window)).commit()

    mapping.onSettingsProfilesApplied()

    assertEquals(before, mapping.getActionKeyFromGestureId(GESTURE_SWIPE_UP))
  }
}
