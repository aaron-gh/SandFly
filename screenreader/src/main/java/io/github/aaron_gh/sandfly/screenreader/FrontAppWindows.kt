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

package io.github.aaron_gh.sandfly.screenreader

import android.view.accessibility.AccessibilityWindowInfo
import io.github.aaron_gh.sandfly.utils.AccessibilityWindowInfoUtils
import java.util.function.BooleanSupplier

/**
 * Which windows decide the app in front, whose gestures, keys and dictionary entries apply.
 *
 * System UI shows windows over the app that take no input, such as for magnification after a
 * triple tap, as application windows or accessibility overlays. These leave the app under them in
 * front. Its notification shade, quick settings and volume panel are system windows, which don't
 * count either; app gestures for System UI apply to them through the active window.
 */
object FrontAppWindows {

  const val SYSTEM_UI = "com.android.systemui"

  /**
   * Whether a window of [windowType] from [packageName] counts as an app's window: an application
   * window, System UI's only while [focused] says it has input focus; an accessibility overlay
   * other than System UI's; or, when the window can't be told, any window but System UI's.
   * [focused] is asked only for System UI's application windows.
   */
  @JvmStatic
  fun countsAsApp(windowType: Int, packageName: CharSequence?, focused: BooleanSupplier): Boolean {
    val systemUi = SYSTEM_UI.contentEquals(packageName ?: "")
    return when (windowType) {
      AccessibilityWindowInfo.TYPE_APPLICATION -> !systemUi || focused.asBoolean
      AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY,
      AccessibilityWindowInfoUtils.WINDOW_TYPE_NONE -> !systemUi
      else -> false
    }
  }
}
