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

package io.github.aaron_gh.sandfly.braille.common

import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BrailleUserPreferencesSwipeTest {
  private val context: Context = RuntimeEnvironment.getApplication()

  private fun store(key: Int, value: String) {
    BrailleUserPreferences.getSharedPreferences(
        context,
        BrailleUserPreferences.BRAILLE_SHARED_PREFS_FILENAME,
      )
      .edit()
      .putString(context.getString(key), value)
      .commit()
  }

  @Test
  fun defaults_areTheKeyboardsFixedThresholds() {
    assertEquals(5, BrailleUserPreferences.readSwipeMinDistanceMm(context))
    assertEquals(5, BrailleUserPreferences.readSwipeSensitivity(context))
  }

  @Test
  fun readsTheStoredValues() {
    store(R.string.pref_brailleime_swipe_min_distance, "8")
    store(R.string.pref_brailleime_swipe_sensitivity, "7")
    assertEquals(8, BrailleUserPreferences.readSwipeMinDistanceMm(context))
    assertEquals(7, BrailleUserPreferences.readSwipeSensitivity(context))
  }

  @Test
  fun storedValuesOutsideTheRange_areLimited() {
    assertEquals(5, BrailleUserPreferences.swipeMinDistanceMm(null))
    assertEquals(5, BrailleUserPreferences.swipeMinDistanceMm("x"))
    assertEquals(
      BrailleUserPreferences.SWIPE_MIN_DISTANCE_MIN_MM,
      BrailleUserPreferences.swipeMinDistanceMm("0"),
    )
    assertEquals(
      BrailleUserPreferences.SWIPE_MIN_DISTANCE_MAX_MM,
      BrailleUserPreferences.swipeMinDistanceMm("500"),
    )
    assertEquals(5, BrailleUserPreferences.swipeSensitivity(null))
    assertEquals(5, BrailleUserPreferences.swipeSensitivity(""))
    assertEquals(
      BrailleUserPreferences.SWIPE_SENSITIVITY_MIN,
      BrailleUserPreferences.swipeSensitivity("-3"),
    )
    assertEquals(
      BrailleUserPreferences.SWIPE_SENSITIVITY_MAX,
      BrailleUserPreferences.swipeSensitivity("12"),
    )
  }

  @Test
  fun offeredDistances_areWithinTheRangeAndIncludeTheDefault() {
    for (mm in BrailleUserPreferences.SWIPE_MIN_DISTANCE_CHOICES_MM) {
      assertEquals(mm, BrailleUserPreferences.swipeMinDistanceMm(mm.toString()))
    }
    assertTrue(
      BrailleUserPreferences.SWIPE_MIN_DISTANCE_DEFAULT_MM in
        BrailleUserPreferences.SWIPE_MIN_DISTANCE_CHOICES_MM
    )
  }
}
