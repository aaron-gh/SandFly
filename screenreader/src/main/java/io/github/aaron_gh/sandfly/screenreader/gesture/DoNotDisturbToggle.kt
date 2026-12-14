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

import android.app.NotificationManager
import android.content.Context
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.quicksettings.QuickControl
import io.github.aaron_gh.sandfly.screenreader.quicksettings.QuickControls
import io.github.aaron_gh.sandfly.screenreader.selector.SoundModeControl

/**
 * Turns Do Not Disturb on or off for the Turn Do Not Disturb on or off command, as the Do Not
 * Disturb switch of SandFly's quick settings panel does. Without Do Not Disturb access, the system
 * setting for it opens, as for the Sound mode reading control.
 */
object DoNotDisturbToggle {
  private const val TAG = "DoNotDisturbToggle"

  /** The result of [toggle]: what to say, and whether Do Not Disturb could be changed. */
  class Result(@JvmField val text: String, @JvmField val changed: Boolean)

  @JvmStatic
  fun toggle(context: Context): Result {
    val notifications = context.getSystemService(NotificationManager::class.java)
    if (!notifications.isNotificationPolicyAccessGranted) {
      return Result(
        SoundModeControl.needsAccess(context, R.string.do_not_disturb_needs_access),
        changed = false,
      )
    }
    val controls = QuickControls(context)
    val on = controls.isOn(QuickControl.DO_NOT_DISTURB) != true
    try {
      controls.setSwitch(QuickControl.DO_NOT_DISTURB, on, onFailed = {})
    } catch (e: RuntimeException) {
      LogUtils.w(TAG, "Cannot turn Do Not Disturb on or off: %s", e)
    }
    // Read back: Do Not Disturb that a schedule or another app turned on can stay on.
    val nowOn = controls.isOn(QuickControl.DO_NOT_DISTURB) == true
    return Result(
      context.getString(
        if (nowOn) R.string.do_not_disturb_turned_on else R.string.do_not_disturb_turned_off
      ),
      changed = nowOn == on,
    )
  }
}
