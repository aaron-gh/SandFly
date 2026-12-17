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
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils

/**
 * Run swipe and hold after lifting: a swipe and hold gesture runs its command when the finger lifts
 * after resting for the hold time, instead of when the hold time ends with the finger still down.
 *
 * The switch on the Gestures screen is Default's. A gesture profile, an app in Gestures in apps and
 * a rule of Gestures on items each have their own switch, which follows Default unless it is
 * switched the other way. A swipe and hold follows the switch of the source that gives it its
 * command; when that source follows Default, the gesture profile in use decides, then Default.
 */
object SwipeHoldOnLift {

  /**
   * Returns whether a swipe and hold whose command comes from [source], or from the Gestures screen
   * when null, runs after the finger lifts, with [gestureKey] the gesture's preference key.
   */
  @JvmStatic
  fun isOn(context: Context, source: GestureOrder.Source?, gestureKey: String?): Boolean {
    val own =
      when (source) {
        GestureOrder.Source.APP -> AppGestures.swipeHoldOnLift()
        GestureOrder.Source.ITEMS -> ItemGestures.swipeHoldOnLift(gestureKey)
        else -> null
      }
    return own ?: GestureProfiles.activeSwipeHoldOnLift() ?: isOnByDefault(context)
  }

  /** Returns whether swipe and hold gestures run after the finger lifts in Default. */
  @JvmStatic
  fun isOnByDefault(context: Context): Boolean =
    SharedPreferencesUtils.getSharedPreferences(context)
      .getBoolean(
        context.getString(R.string.pref_swipe_hold_on_lift_key),
        context.resources.getBoolean(R.bool.pref_swipe_hold_on_lift_default),
      )

  /**
   * The value to save for a profile, app or rule when its switch is set to [on]: null, to follow
   * Default, when it is the same as Default's.
   */
  @JvmStatic
  fun ownValue(context: Context, on: Boolean): Boolean? = if (on == isOnByDefault(context)) null else on
}
