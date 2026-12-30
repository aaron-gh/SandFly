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
import io.github.aaron_gh.sandfly.utils.WindowUtils

/**
 * Mirror gestures in right-to-left languages, on the Gestures screen: with a right-to-left screen
 * layout, swipe left runs the command of swipe right and the other gestures that go left and right
 * swap the same way, as the screen is mirrored, and a swipe left increases a value. With it off,
 * gestures do what they do in left-to-right languages.
 */
object GestureMirroring {

  /** Returns whether left and right gestures swap their commands now. */
  @JvmStatic
  fun isOn(context: Context): Boolean =
    WindowUtils.isScreenLayoutRTL(context) && isSwitchedOn(context)

  /** Returns whether the switch is on, whatever the screen layout. */
  @JvmStatic
  fun isSwitchedOn(context: Context): Boolean =
    SharedPreferencesUtils.getSharedPreferences(context)
      .getBoolean(
        context.getString(R.string.pref_mirror_gestures_rtl_key),
        context.resources.getBoolean(R.bool.pref_mirror_gestures_rtl_default),
      )
}
