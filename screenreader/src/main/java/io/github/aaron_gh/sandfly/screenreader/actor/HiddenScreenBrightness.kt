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

package io.github.aaron_gh.sandfly.screenreader.actor

import android.content.Context
import android.provider.Settings
import androidx.annotation.VisibleForTesting
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils

/** Restores brightness settings saved by the old curtain for the transition release. */
object HiddenScreenBrightness {
  private const val TAG = "HiddenScreenBrightness"
  private const val PREFS_NAME = "hidden_screen_brightness"
  private const val KEY_BRIGHTNESS = "saved_brightness"
  private const val KEY_MODE = "saved_mode"

  @VisibleForTesting
  internal var writePermission: (Context) -> Boolean = { Settings.System.canWrite(it) }

  @JvmStatic
  fun restore(context: Context) {
    val prefs = SharedPreferencesUtils.getSharedPreferences(context, PREFS_NAME)
    val brightness = prefs.getInt(KEY_BRIGHTNESS, -1)
    if (brightness < 0) {
      return
    }
    if (!writePermission(context)) {
      LogUtils.w(TAG, "Cannot restore the screen brightness without permission")
      return
    }
    val mode = prefs.getInt(KEY_MODE, Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL)
    val resolver = context.contentResolver
    try {
      // Restore brightness before turning adaptive brightness back on.
      if (!Settings.System.putInt(resolver, Settings.System.SCREEN_BRIGHTNESS, brightness) ||
        !Settings.System.putInt(resolver, Settings.System.SCREEN_BRIGHTNESS_MODE, mode)
      ) {
        LogUtils.w(TAG, "Cannot restore the screen brightness")
        return
      }
    } catch (e: RuntimeException) {
      LogUtils.w(TAG, "Cannot restore the screen brightness: %s", e)
      return
    }
    prefs.edit().remove(KEY_BRIGHTNESS).remove(KEY_MODE).commit()
  }
}
