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
 * Explore after gestures that run before lifting: when a gesture runs its command with the finger
 * still down, such as a swipe and hold, moving the finger afterwards starts touch exploration. Off,
 * the rest of the touch does nothing, except in a circle menu the gesture opened.
 *
 * The switch on the Gestures screen is Default's. A gesture profile, an app in Gestures in apps and
 * a rule of Gestures on items each have their own switch, which follows Default unless it is
 * switched the other way. A gesture follows the switch of the source that gives it its command;
 * when that source follows Default, the gesture profile in use decides, then Default.
 */
object HeldTouchExplores {

  /**
   * Returns whether the rest of the touch explores after a gesture whose command comes from
   * [source], or from the Gestures screen when null, with [gestureKey] the gesture's preference key.
   */
  @JvmStatic
  fun isOn(context: Context, source: GestureOrder.Source?, gestureKey: String?): Boolean {
    val own =
      when (source) {
        GestureOrder.Source.APP -> AppGestures.heldTouchExplores()
        GestureOrder.Source.ITEMS -> ItemGestures.heldTouchExplores(gestureKey)
        else -> null
      }
    return own ?: GestureProfiles.activeHeldTouchExplores() ?: isOnByDefault(context)
  }

  /** Returns whether the rest of the touch explores after a gesture in Default. */
  @JvmStatic
  fun isOnByDefault(context: Context): Boolean =
    SharedPreferencesUtils.getSharedPreferences(context)
      .getBoolean(
        context.getString(R.string.pref_held_touch_explores_key),
        context.resources.getBoolean(R.bool.pref_held_touch_explores_default),
      )

  /**
   * The value to save for a profile, app or rule when its switch is set to [on]: null, to follow
   * Default, when it is the same as Default's.
   */
  @JvmStatic
  fun ownValue(context: Context, on: Boolean): Boolean? = if (on == isOnByDefault(context)) null else on
}
