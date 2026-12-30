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

import android.content.Context
import android.content.SharedPreferences
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.FeatureSupport
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils

/**
 * Recognize swipes before lifting: a one-finger swipe runs once it has moved the gesture confirm
 * distance, with the finger still down. Back-and-forth and angle gestures and three-part swipes
 * start the same way, so they are off and hidden while it is on, and so are the two-stroke swipes
 * with a back-and-forth or angle stroke and the two-finger angle gestures. Only SandFly's own
 * gesture detection does this.
 *
 * With it off, a swipe still runs before the lift while no back-and-forth or angle gesture that
 * starts in its direction, and no swipe and hold of either, has a command (see
 * [io.github.aaron_gh.sandfly.utils.gestures.GestureConfiguration.runsBeforeLift]).
 *
 * The switch on the Gestures screen is Default's. A gesture profile follows it unless the profile
 * is switched the other way.
 */
object SwipesBeforeLift {

  /** Returns whether this device can recognize swipes before the finger lifts. */
  @JvmStatic
  fun isSupported(): Boolean =
    FeatureSupport.supportGestureDetection() && !FormFactorUtils.isAndroidWear()

  /** Returns whether swipes run before the finger lifts in the gesture profile in use. */
  @JvmStatic
  fun isOn(context: Context): Boolean {
    if (!isSupported()) return false
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    return GestureProfiles.activeSwipesBeforeLift(prefs) ?: defaultValue(context)
  }

  /** Returns whether swipes run before the finger lifts in Default, the Gestures screen's switch. */
  @JvmStatic
  fun isOnByDefault(context: Context): Boolean = isSupported() && defaultValue(context)

  /** Returns whether swipes run before the finger lifts in [profile]. */
  @JvmStatic
  fun isOnInProfile(context: Context, profile: GestureProfiles.Profile): Boolean =
    isSupported() && (profile.swipesBeforeLift ?: defaultValue(context))

  /**
   * The value to save for [profile] when its switch is set to [on]: null, to follow Default, when
   * it is the same as Default's.
   */
  @JvmStatic
  fun profileValue(context: Context, on: Boolean): Boolean? =
    if (on == defaultValue(context)) null else on

  private fun defaultValue(context: Context): Boolean =
    SharedPreferencesUtils.getSharedPreferences(context)
      .getBoolean(
        context.getString(R.string.pref_swipes_before_lift_key),
        context.resources.getBoolean(R.bool.pref_swipes_before_lift_default),
      )

  /** Returns whether the Gestures screen category with [key] is hidden, as Default has it. */
  @JvmStatic
  fun hidesCategory(context: Context, key: String?): Boolean =
    hidesCategory(context, key, isOnByDefault(context))

  /**
   * Returns whether the Gestures screen category with [key] is hidden while swipes run before the
   * finger lifts is [swipesBeforeLift]. The two-stroke swipe categories are also hidden while Time
   * between two-stroke swipes is Off, and the two-finger angle gestures while two-finger swipes
   * scroll in the app, as SandFly recognizes them only while it handles two-finger swipes.
   */
  @JvmStatic
  fun hidesCategory(context: Context, key: String?, swipesBeforeLift: Boolean): Boolean =
    hidesCategory(
      context,
      key,
      swipesBeforeLift,
      GestureLayout.handlesTwoFingerSwipes(SharedPreferencesUtils.getSharedPreferences(context)),
    )

  /**
   * Returns whether the Gestures screen category with [key] is hidden, as [hidesCategory] does,
   * with [twoFingerSwipes] whether SandFly handles two-finger swipes, such as in a gesture profile.
   */
  @JvmStatic
  fun hidesCategory(
    context: Context,
    key: String?,
    swipesBeforeLift: Boolean,
    twoFingerSwipes: Boolean,
  ): Boolean {
    if (key == null || key !in categoryKeys(context)) return false
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    if (key in twoStrokeCategoryKeys(context) && !twoStrokeSwipesOn(context, prefs)) return true
    if (key == context.getString(R.string.pref_category_1finger_two_stroke_shortcuts_key)) {
      // One-direction swipes only, which stay with swipes before the lift.
      return false
    }
    if (swipesBeforeLift) return true
    return key == context.getString(R.string.pref_category_2finger_angle_shortcuts_key) &&
      !twoFingerSwipes
  }

  /**
   * Keys of the Gestures screen categories that can be hidden: back-and-forth, angle, three-part
   * and two-stroke swipes, and two-finger angle gestures.
   */
  @JvmStatic
  fun categoryKeys(context: Context): Set<String> =
    setOf(
      context.getString(R.string.pref_category_1finger_back_forth_shortcuts_key),
      context.getString(R.string.pref_category_1finger_angle_shortcuts_key),
      context.getString(R.string.pref_category_1finger_three_part_shortcuts_key),
      context.getString(R.string.pref_category_2finger_angle_shortcuts_key),
    ) + twoStrokeCategoryKeys(context)

  /** Keys of the two-stroke swipe categories of the Gestures screen. */
  private fun twoStrokeCategoryKeys(context: Context): Set<String> =
    setOf(
      context.getString(R.string.pref_category_1finger_two_stroke_shortcuts_key),
      context.getString(R.string.pref_category_1finger_two_stroke_turn_second_shortcuts_key),
      context.getString(R.string.pref_category_1finger_two_stroke_up_and_down_shortcuts_key),
      context.getString(R.string.pref_category_1finger_two_stroke_down_and_up_shortcuts_key),
      context.getString(R.string.pref_category_1finger_two_stroke_left_and_right_shortcuts_key),
      context.getString(R.string.pref_category_1finger_two_stroke_right_and_left_shortcuts_key),
      context.getString(R.string.pref_category_1finger_two_stroke_up_and_left_shortcuts_key),
      context.getString(R.string.pref_category_1finger_two_stroke_up_and_right_shortcuts_key),
      context.getString(R.string.pref_category_1finger_two_stroke_down_and_left_shortcuts_key),
      context.getString(R.string.pref_category_1finger_two_stroke_down_and_right_shortcuts_key),
      context.getString(R.string.pref_category_1finger_two_stroke_left_and_up_shortcuts_key),
      context.getString(R.string.pref_category_1finger_two_stroke_left_and_down_shortcuts_key),
      context.getString(R.string.pref_category_1finger_two_stroke_right_and_up_shortcuts_key),
      context.getString(R.string.pref_category_1finger_two_stroke_right_and_down_shortcuts_key),
    )

  /** Returns whether Time between two-stroke swipes is set. */
  private fun twoStrokeSwipesOn(context: Context, prefs: SharedPreferences): Boolean =
    SharedPreferencesUtils.getIntFromStringPref(
      prefs,
      context.resources,
      R.string.pref_two_stroke_swipe_time_key,
      R.string.pref_two_stroke_swipe_time_default,
    ) > 0
}
