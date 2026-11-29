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

package com.google.android.accessibility.talkback.gesture

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import androidx.annotation.VisibleForTesting
import com.google.android.accessibility.talkback.focusmanagement.HomeScreenPages
import com.google.android.accessibility.utils.AccessibilityServiceCompatUtils
import com.google.android.accessibility.utils.monitor.ScreenMonitor

/**
 * SandFly's own swipe up, sent to what is in front as it is; see [SyntheticTouches]. On the lock
 * screen, two fingers unlock it or show the PIN, pattern or password, for the Home gesture of the
 * VoiceOver layout, as Home does on an iPhone. On the home screen, one finger opens the apps list,
 * as a two-finger swipe passed to the launcher does, for when SandFly takes two-finger swipes; a
 * swipe down there opens the notification shade where the launcher does that.
 */
class SwipeUp(private val service: AccessibilityService) {
  private val handler = Handler(Looper.getMainLooper())
  private var pending: Runnable? = null

  /** Returns whether the lock screen is in front: the device is locked and the system UI shows. */
  fun isLockScreenShown(): Boolean {
    if (!ScreenMonitor.isDeviceLocked(service)) return false
    val root = service.rootInActiveWindow ?: return false
    return root.packageName?.toString() == SYSTEM_UI
  }

  /**
   * Returns whether the home screen is in front: the active window is a home app's, not the lock
   * screen, the notification shade, quick settings or a SandFly window. The active window alone
   * decides, not also the app last noted in front, and any home app counts, whatever priority its
   * home activity has (report 747).
   */
  fun isHomeScreenShown(): Boolean =
    HomeScreenPages.isHomeAppPackage(service, activeWindowPackage())

  /** The package of the active window, from its root or else from the window list. */
  fun activeWindowPackage(): CharSequence? {
    service.rootInActiveWindow?.packageName?.let {
      return it
    }
    for (window in AccessibilityServiceCompatUtils.getWindows(service)) {
      if (window.isActive) return window.root?.packageName
    }
    return null
  }

  /**
   * Swipes up with [fingers] fingers, one or two, in the middle of the screen. Returns whether it
   * was sent.
   */
  fun swipeUp(fingers: Int): Boolean = swipe(fingers, up = true)

  /** Swipes down with one finger in the middle of the screen. Returns whether it was sent. */
  fun swipeDown(): Boolean = swipe(fingers = 1, up = false)

  private fun swipe(fingers: Int, up: Boolean): Boolean {
    if (!SyntheticTouches.isAvailable() || pending != null) return false
    val metrics = service.resources.displayMetrics
    val width = metrics.widthPixels.toFloat()
    val height = metrics.heightPixels.toFloat()
    if (width <= 0f || height <= 0f) return false
    val (startY, endY) = verticalLine(height, up)
    val builder = GestureDescription.Builder()
    val xs =
      if (fingers >= 2) listOf(width * LEFT_FINGER_FRACTION, width * RIGHT_FINGER_FRACTION)
      else listOf(width / 2)
    for (x in xs) {
      val path =
        Path().apply {
          moveTo(x, startY)
          lineTo(x, endY)
        }
      builder.addStroke(GestureDescription.StrokeDescription(path, 0, SWIPE_DURATION_MS))
    }
    val gesture = builder.build()
    // The gesture that asked for the swipe may still be ending.
    val send = Runnable {
      pending = null
      SyntheticTouches.dispatch(service, gesture, SWIPE_DURATION_MS)
    }
    pending = send
    handler.postDelayed(send, GESTURE_END_WAIT_MS)
    return true
  }

  fun cancel() {
    pending?.let {
      handler.removeCallbacks(it)
      pending = null
    }
  }

  companion object {
    /**
     * The y the swipe starts and ends at on a screen [height] high: from three quarters down to
     * under a third for a swipe [up], the other way for a swipe down.
     */
    @VisibleForTesting
    @JvmStatic
    fun verticalLine(height: Float, up: Boolean): Pair<Float, Float> {
      val low = height * START_FRACTION
      val high = height * END_FRACTION
      return if (up) low to high else high to low
    }

    private const val SYSTEM_UI = "com.android.systemui"
    private const val START_FRACTION = 0.75f
    private const val END_FRACTION = 0.3f
    private const val LEFT_FINGER_FRACTION = 0.4f
    private const val RIGHT_FINGER_FRACTION = 0.6f
    private const val SWIPE_DURATION_MS = 300L
    private const val GESTURE_END_WAIT_MS = 150L
  }
}
