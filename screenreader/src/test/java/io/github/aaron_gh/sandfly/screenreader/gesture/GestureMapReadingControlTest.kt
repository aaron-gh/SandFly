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
 * Checks that only a change of the settings that gestures are loaded from loads them again, and not
 * a switch of the reading control in use, which focus moves make, or a step of the speech rate.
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
  fun settingsThatGesturesAreNotLoadedFromDoNotLoadGestures() {
    for (key in
      listOf(
        R.string.pref_current_selector_setting_key,
        R.string.pref_speech_rate_key,
        R.string.pref_selector_auto_switch_key,
      )) {
      assertFalse(context.getString(key), loadsGestures(context.getString(key)))
    }
  }

  @Test
  fun settingsThatGesturesAreLoadedFromLoadGestures() {
    val swipeUp = context.getString(R.string.pref_shortcut_up_key)
    for (key in
      listOf(
        swipeUp,
        GestureShortcutMapping.getPrefKeyWithGestureSet(swipeUp, 1),
        GestureLayout.KEY,
        GestureLayout.TWO_FINGER_SWIPES_KEY,
        GestureProfiles.KEY,
        GestureProfiles.ACTIVE_KEY,
        context.getString(R.string.pref_swipes_before_lift_key),
        context.getString(R.string.pref_android_gesture_navigation_key),
        context.getString(R.string.pref_diagnosis_mode_key),
        // All settings were cleared.
        null,
      )) {
      assertTrue(key, loadsGestures(key))
    }
  }

  /** Whether the gestures are loaded again when the setting [key] changes. */
  private fun loadsGestures(key: String?): Boolean {
    prefs.edit().clear().commit()
    val nextWindow = context.getString(R.string.shortcut_value_next_window)
    val mapping = GestureShortcutMapping(context)
    val listener =
      ReflectionHelpers.getField<OnSharedPreferenceChangeListener>(
        mapping,
        "sharedPreferenceChangeListener",
      )
    // Written without the listener, so that only the call below can load it.
    prefs.unregisterOnSharedPreferenceChangeListener(listener)
    prefs.edit().putString(context.getString(R.string.pref_shortcut_up_key), nextWindow).commit()
    listener.onSharedPreferenceChanged(prefs, key)
    return mapping.getActionKeyFromGestureId(GESTURE_SWIPE_UP) == nextWindow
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
