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

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Build
import android.view.Display
import android.view.ViewConfiguration
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils

/**
 * The tap of the Tap to type typing method, sent to the keyboard where the finger went down and
 * lifted, as with SandFly off. The keyboard gets the position of the touch, which its typing
 * corrections use, where the click action would type the middle of the key.
 */
object KeyTap {
  private const val TAG = "KeyTap"

  /** The shortest tap sent. */
  const val MIN_TAP_MS = 40L

  /**
   * Sends a tap from ([downX], [downY]) to ([upX], [upY]) on [displayId], lasting as long as the
   * finger was down, [touchMs], within [MIN_TAP_MS] and the tap timeout. Returns false when it
   * can't be sent, and the key is then to be typed with the click action.
   */
  @JvmStatic
  fun send(
    service: AccessibilityService,
    displayId: Int,
    downX: Float,
    downY: Float,
    upX: Float,
    upY: Float,
    touchMs: Long,
  ): Boolean {
    if (!SyntheticTouches.isAvailable() || downX < 0 || downY < 0 || upX < 0 || upY < 0) {
      return false
    }
    val durationMs = duration(touchMs, ViewConfiguration.getTapTimeout().toLong())
    val path =
      Path().apply {
        moveTo(downX, downY)
        if (upX != downX || upY != downY) lineTo(upX, upY)
      }
    val builder =
      GestureDescription.Builder()
        .addStroke(GestureDescription.StrokeDescription(path, 0, durationMs))
    if (displayId != Display.DEFAULT_DISPLAY && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      builder.setDisplayId(displayId)
    }
    val sent =
      try {
        SyntheticTouches.dispatch(service, builder.build(), durationMs)
      } catch (e: IllegalArgumentException) {
        LogUtils.w(TAG, "Tap not built: %s", e)
        false
      }
    if (!sent) LogUtils.w(TAG, "Tap not sent; the key is clicked instead.")
    return sent
  }

  /** The length of the tap sent for a touch of [touchMs]. */
  @JvmStatic
  fun duration(touchMs: Long, tapTimeoutMs: Long): Long =
    touchMs.coerceIn(MIN_TAP_MS, maxOf(MIN_TAP_MS, tapTimeoutMs))
}
