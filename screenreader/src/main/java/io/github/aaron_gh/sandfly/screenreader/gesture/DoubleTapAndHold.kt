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

import android.content.SharedPreferences
import android.content.res.Resources
import io.github.aaron_gh.sandfly.screenreader.R

/**
 * Gestures > Double-tap and hold: Android's long press and drag at the focus, or the command
 * assigned to the gesture (Long press by default), as SandFly's gesture detection runs it.
 */
object DoubleTapAndHold {
  const val LONG_PRESS_AND_DRAG = "long_press_and_drag"
  const val COMMAND = "command"

  /** Whether the setting is Assigned command. Any other value is Long press and drag. */
  @JvmStatic
  fun runsCommand(prefs: SharedPreferences, res: Resources): Boolean =
    prefs.getString(res.getString(R.string.pref_double_tap_and_hold_key), null) == COMMAND

  /**
   * Whether a double-tap and hold runs its gesture's command rather than Android's long press and
   * drag: with Assigned command, or while gestures act on another phone, where a long press on this
   * screen reaches neither the other phone nor the mirrored item.
   */
  @JvmStatic
  fun runsCommand(commandSetting: Boolean, gesturesActElsewhere: Boolean): Boolean =
    commandSetting || gesturesActElsewhere
}
