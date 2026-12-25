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

package io.github.aaron_gh.sandfly.screenreader.preference

import android.annotation.SuppressLint
import android.view.ContextThemeWrapper
import androidx.preference.Preference
import androidx.preference.PreferenceManager
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureLayout
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Checks the watch's own Gestures screen, which watches load in place of the phone's. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "watch")
class WatchGesturesScreenTest {

  @SuppressLint("RestrictedApi")
  @Test
  fun watchScreen_hasTheSwitchesOfItsTwoFingerRows() {
    val context = ContextThemeWrapper(RuntimeEnvironment.getApplication(), R.style.SandFlySettings)
    val screen =
      PreferenceManager(context).inflateFromResource(context, R.xml.gesture_preferences, null)
    // The watch's screen, without the phone's Gesture layout list.
    assertNull(screen.findPreference<Preference>(GestureLayout.KEY))
    assertNotNull(
      screen.findPreference<Preference>(context.getString(R.string.pref_shortcut_2finger_swipe_up_key))
    )
    // The two-finger swipe rows can be assigned only with this switch on.
    assertNotNull(screen.findPreference<Preference>(GestureLayout.TWO_FINGER_SWIPES_KEY))
    // The two-finger tap rows, reserved with this switch.
    assertNotNull(
      screen.findPreference<Preference>(
        context.getString(R.string.pref_reserve_vibration_watch_gestures_key)
      )
    )
  }
}
