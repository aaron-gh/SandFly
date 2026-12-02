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
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityNodeInfo
import androidx.annotation.VisibleForTesting
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import com.google.android.accessibility.talkback.focusmanagement.HomeScreenPages
import com.google.android.accessibility.utils.AccessibilityNodeInfoUtils
import com.google.android.accessibility.utils.AccessibilityServiceCompatUtils
import com.google.android.accessibility.utils.Filter
import com.google.android.accessibility.utils.monitor.ScreenMonitor

/**
 * SandFly's own one-finger swipe, sent to what is in front as it is; see [SyntheticTouches]. A
 * two-finger swipe passed to the app reaches it as one finger, so the lock screen and the launcher
 * take only one: the lock screen drops a swipe once a second finger goes down. On the lock screen,
 * a swipe up unlocks it or shows the PIN, pattern or password, for the Home gesture of the VoiceOver
 * layout, as Home does on an iPhone. On the home screen, a swipe up opens the apps list for the
 * gesture of a scroll up; a swipe down there opens the notification shade where the launcher does
 * that.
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
  fun activeWindowPackage(): CharSequence? = activeRoot()?.packageName

  /** The root of the active window, read from the window list if the service has none. */
  private fun activeRoot(): AccessibilityNodeInfo? {
    service.rootInActiveWindow?.let {
      return it
    }
    for (window in AccessibilityServiceCompatUtils.getWindows(service)) {
      if (window.isActive) return window.root
    }
    return null
  }

  /**
   * Where a scroll command whose content moves [up], or down, sends a swipe instead of scrolling:
   * [LOCK_SCREEN] for a scroll up while the lock screen is in front and nothing on it can scroll
   * up, such as its notification list; [HOME_SCREEN] while a home app is in front and shows no
   * list, such as its apps list, widget list or settings; otherwise [NO_SWIPE]. The package of the
   * active window comes first, so other apps cost one lookup of the active window.
   */
  fun verticalScrollSwipe(up: Boolean): Int {
    val root = activeRoot() ?: return NO_SWIPE
    val packageName = root.packageName ?: return NO_SWIPE
    val node = AccessibilityNodeInfoCompat.wrap(root)
    return when {
      packageName.toString() == SYSTEM_UI -> {
        val locked = up && ScreenMonitor.isDeviceLocked(service)
        if (locked && !hasNode(node, ScrollSwipeDirection::scrollsTowardEnd)) {
          LOCK_SCREEN
        } else {
          NO_SWIPE
        }
      }
      HomeScreenPages.isHomeAppPackage(service, packageName) -> {
        val window = Rect()
        node.getBoundsInScreen(window)
        val windowArea = window.width().toLong() * window.height()
        if (hasNode(node) { ScrollSwipeDirection.isHomeAppList(it, windowArea) }) {
          NO_SWIPE
        } else {
          HOME_SCREEN
        }
      }
      else -> NO_SWIPE
    }
  }

  /** Whether [root] or a node under it, leaving out what isn't shown, matches [accept]. */
  private fun hasNode(
    root: AccessibilityNodeInfoCompat,
    accept: (AccessibilityNodeInfoCompat) -> Boolean,
  ): Boolean =
    AccessibilityNodeInfoUtils.searchFromBfs(
      root,
      Filter.node(accept),
      Filter.node { !it.isVisibleToUser },
    ) != null

  /** Swipes up with one finger in the middle of the screen. Returns whether it was sent. */
  fun swipeUp(): Boolean = swipe(up = true)

  /** Swipes down with one finger in the middle of the screen. Returns whether it was sent. */
  fun swipeDown(): Boolean = swipe(up = false)

  private fun swipe(up: Boolean): Boolean {
    if (!SyntheticTouches.isAvailable() || pending != null) return false
    val metrics = service.resources.displayMetrics
    val width = metrics.widthPixels.toFloat()
    val height = metrics.heightPixels.toFloat()
    if (width <= 0f || height <= 0f) return false
    val (startY, endY) = verticalLine(height, up)
    val x = width / 2
    val path =
      Path().apply {
        moveTo(x, startY)
        lineTo(x, endY)
      }
    val gesture =
      GestureDescription.Builder()
        .addStroke(GestureDescription.StrokeDescription(path, 0, SWIPE_DURATION_MS))
        .build()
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

    /** [verticalScrollSwipe]: scroll as usual. */
    const val NO_SWIPE = 0
    /** [verticalScrollSwipe]: one finger up, which unlocks the phone or shows the PIN. */
    const val LOCK_SCREEN = 1
    /** [verticalScrollSwipe]: one finger up or down on the home screen. */
    const val HOME_SCREEN = 2

    private const val SYSTEM_UI = "com.android.systemui"
    private const val START_FRACTION = 0.75f
    private const val END_FRACTION = 0.3f
    private const val SWIPE_DURATION_MS = 300L
    private const val GESTURE_END_WAIT_MS = 150L
  }
}
