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
import io.github.aaron_gh.sandfly.utils.FeatureSupport
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils

/**
 * Handle two-finger swipes in SandFly: two-finger swipes and 2 finger angle gestures run commands
 * instead of passing to the app, where they scroll.
 *
 * The switch on the Gestures screen is Default's ([GestureLayout.handlesTwoFingerSwipes]). A
 * gesture profile, an app in Gestures in apps and a rule of Gestures on items each have their own
 * switch, which follows Default unless it is switched the other way. The decision is made as each
 * touch starts, before the gesture is known: the first of the gesture profile in use, the first
 * rule whose condition the focused item meets and the app shown, in Gesture order, that sets the
 * switch decides, then Default. Only SandFly's own gesture detection decides at each touch; with
 * Android's, Default's switch applies.
 */
object TwoFingerSwipes {

  /** Returns whether profiles, apps and rules can have their own switch on this device. */
  @JvmStatic
  fun isSupported(): Boolean =
    SwipesBeforeLift.isSupported() && FeatureSupport.isMultiFingerGestureSupported()

  /**
   * Returns whether SandFly handles the two-finger swipes of a touch that starts now, with
   * [handledByDefault] the Gestures screen's switch.
   */
  @JvmStatic
  fun isHandled(handledByDefault: Boolean): Boolean {
    if (!FeatureSupport.isMultiFingerGestureSupported()) return false
    return own(
      GestureOrder.order(),
      { GestureProfiles.activeTwoFingerSwipes() },
      { ItemGestures.twoFingerSwipes() },
      { AppGestures.twoFingerSwipes() },
    ) ?: handledByDefault
  }

  /**
   * The switch of the first of [order] that sets it, asking each source only when the ones before
   * it don't, or null when none does.
   */
  internal fun own(
    order: List<GestureOrder.Source>,
    profile: () -> Boolean?,
    items: () -> Boolean?,
    app: () -> Boolean?,
  ): Boolean? =
    order.firstNotNullOfOrNull { source ->
      when (source) {
        GestureOrder.Source.PROFILE -> profile()
        GestureOrder.Source.ITEMS -> items()
        GestureOrder.Source.APP -> app()
        GestureOrder.Source.SCRIPTS -> null
      }
    }

  /** Returns whether SandFly handles two-finger swipes in Default, the Gestures screen's switch. */
  @JvmStatic
  fun isOnByDefault(context: Context): Boolean =
    GestureLayout.handlesTwoFingerSwipes(SharedPreferencesUtils.getSharedPreferences(context))

  /**
   * Returns whether SandFly handles two-finger swipes with a profile, app or rule whose own switch
   * is [own], or that follows Default when null.
   */
  @JvmStatic
  fun isOnIn(context: Context, own: Boolean?): Boolean =
    FeatureSupport.isMultiFingerGestureSupported() && (own ?: isOnByDefault(context))

  /**
   * The value to save for a profile, app or rule when its switch is set to [on]: null, to follow
   * Default, when it is the same as Default's.
   */
  @JvmStatic
  fun ownValue(context: Context, on: Boolean): Boolean? = if (on == isOnByDefault(context)) null else on

  /**
   * Returns whether SandFly handles two-finger swipes anywhere: in Default, or in a gesture profile,
   * an app or a rule that switches it on.
   */
  @JvmStatic
  fun isOnAnywhere(prefs: SharedPreferences): Boolean =
    GestureLayout.handlesTwoFingerSwipes(prefs) ||
      (FeatureSupport.isMultiFingerGestureSupported() &&
        (GestureProfiles.read(prefs).any { it.twoFingerSwipes == true } ||
          AppGestures.read(prefs).values.any { it.twoFingerSwipes == true } ||
          ItemGestures.read(prefs).any { it.twoFingerSwipes == true }))
}
