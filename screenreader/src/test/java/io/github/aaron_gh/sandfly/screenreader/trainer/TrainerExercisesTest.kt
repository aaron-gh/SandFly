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

package io.github.aaron_gh.sandfly.screenreader.trainer

import android.content.Context
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureLayout
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TrainerExercisesTest {
  private val context: Context = RuntimeEnvironment.getApplication()

  @Before
  fun setUp() {
    FormFactorUtils.initialize(context)
    SharedPreferencesUtils.getSharedPreferences(context).edit().clear().commit()
  }

  private fun foundKey(gestureKey: String): String? {
    val (group, index) = TrainerExercises.find(context, gestureKey) ?: return null
    return TrainerExercises.gestureKey(context, TrainerExercises.of(context, group).exercises[index])
  }

  @Test
  fun findsTheExerciseOfAGesture() {
    assertEquals(TrainerGroup.ONE_FINGER, TrainerExercises.find(context, "pref_shortcut_up")?.first)
    assertEquals("pref_shortcut_up", foundKey("pref_shortcut_up"))
    assertEquals("pref_shortcut_three_finger_single_tap", foundKey("pref_shortcut_three_finger_single_tap"))
  }

  @Test
  fun findsBackTapsAndShake() {
    assertEquals(TrainerGroup.BACK_TAP, TrainerExercises.find(context, "pref_shortcut_back_tap_triple")?.first)
    assertEquals("pref_shortcut_back_tap_triple", foundKey("pref_shortcut_back_tap_triple"))
    assertNotNull(TrainerExercises.find(context, "pref_shortcut_shake"))
  }

  @Test
  fun findsTwoFingerTapSwipesWhileTwoFingerSwipesScrollTheApp() {
    SharedPreferencesUtils.getSharedPreferences(context)
      .edit()
      .putBoolean(GestureLayout.TWO_FINGER_SWIPES_KEY, false)
      .commit()
    assertEquals(
      TrainerGroup.TAP_SWIPE,
      TrainerExercises.find(context, "pref_shortcut_two_finger_double_tap_swipe_up")?.first,
    )
    assertEquals("pref_shortcut_two_finger_double_tap_swipe_up", foundKey("pref_shortcut_two_finger_double_tap_swipe_up"))
  }

  @Test
  fun findsNothingForAGestureWithoutAnExercise() {
    assertNull(TrainerExercises.find(context, "pref_no_such_gesture"))
  }
}
