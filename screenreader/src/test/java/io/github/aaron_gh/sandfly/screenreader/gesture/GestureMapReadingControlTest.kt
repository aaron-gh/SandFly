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
import android.content.SharedPreferences.OnSharedPreferenceChangeListener
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.selector.SelectorController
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
import org.robolectric.util.ReflectionHelpers

/**
 * Checks that a switch of the reading control in use, which focus moves make, doesn't load the
 * gestures again.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class GestureMapReadingControlTest {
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
  fun readingControlSwitchDoesNotLoadGestures() {
    val swipeUp = context.getString(R.string.pref_shortcut_up_key)
    val nextWindow = context.getString(R.string.shortcut_value_next_window)
    val mapping = GestureShortcutMapping(context)
    val before = mapping.getActionKeyFromGestureId(GESTURE_SWIPE_UP)
    val listener =
      ReflectionHelpers.getField<OnSharedPreferenceChangeListener>(
        mapping,
        "sharedPreferenceChangeListener",
      )
    // Written without the listener, so that only the calls below can load it.
    prefs.unregisterOnSharedPreferenceChangeListener(listener)
    prefs.edit().putString(swipeUp, nextWindow).commit()
    val currentSettingKey = context.getString(R.string.pref_current_selector_setting_key)

    listener.onSharedPreferenceChanged(prefs, currentSettingKey)
    assertEquals(before, mapping.getActionKeyFromGestureId(GESTURE_SWIPE_UP))

    listener.onSharedPreferenceChanged(prefs, swipeUp)
    assertEquals(nextWindow, mapping.getActionKeyFromGestureId(GESTURE_SWIPE_UP))
  }

  @Test
  fun onlyTheCurrentReadingControlIsLeftOut() {
    assertTrue(
      SelectorController.isCurrentSettingKey(
        context,
        context.getString(R.string.pref_current_selector_setting_key),
      )
    )
    assertFalse(
      SelectorController.isCurrentSettingKey(
        context,
        context.getString(R.string.pref_selector_auto_switch_key),
      )
    )
    assertFalse(SelectorController.isCurrentSettingKey(context, null))
  }
}
