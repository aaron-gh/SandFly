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

package io.github.aaron_gh.sandfly.screenreader.keyboard

import android.content.Context
import android.provider.Settings
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.screenreader.shizuku.ShizukuGrants

/**
 * Android's secure setting `speak_password` (Settings.Secure.ACCESSIBILITY_SPEAK_PASSWORD,
 * deprecated since Android 8, still read by keyboards). Keyboards built on the AOSP keyboard
 * (LatinIME, AccessibilityUtils.shouldObscureInput) give the keys of a password field the name
 * "Dot" while no headphones are connected, unless it is not 0.
 *
 * The switch in Typing shows the value of the setting itself, so turning it off writes 0 even when
 * something other than SandFly turned it on. Writing needs WRITE_SECURE_SETTINGS.
 */
object SpeakPasswordSetting {
  private const val TAG = "SpeakPasswordSetting"

  /** The name of the secure setting. */
  const val NAME = "speak_password"

  /** Whether the setting is on. */
  @JvmStatic
  fun isOn(context: Context): Boolean =
    try {
      Settings.Secure.getInt(context.contentResolver, NAME, 0) != 0
    } catch (e: RuntimeException) {
      // Some builds refuse to read settings that they don't list.
      LogUtils.w(TAG, "Cannot read %s: %s", NAME, e)
      false
    }

  /** Whether SandFly has the permission to change the setting. */
  @JvmStatic
  fun canChange(context: Context): Boolean =
    ShizukuGrants.Grant.WRITE_SECURE_SETTINGS.isGranted(context)

  /** Sets the setting to 1 or 0. Returns whether it was written. */
  @JvmStatic
  fun set(context: Context, on: Boolean): Boolean {
    if (!canChange(context)) return false
    return try {
      Settings.Secure.putInt(context.contentResolver, NAME, if (on) 1 else 0)
    } catch (e: RuntimeException) {
      LogUtils.w(TAG, "Cannot write %s: %s", NAME, e)
      false
    }
  }

  /** The adb command that grants WRITE_SECURE_SETTINGS to this build. */
  @JvmStatic
  fun grantCommand(context: Context): String =
    "adb shell pm grant ${context.packageName} android.permission.WRITE_SECURE_SETTINGS"
}
