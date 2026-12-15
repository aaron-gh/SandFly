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
import android.content.Context
import android.graphics.Path
import android.graphics.Rect
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.annotation.VisibleForTesting
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.screenreader.TouchInteractionMonitor
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.HomeScreenPages
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils

/**
 * The one-finger fling that Scroll left and Scroll right send to the pages of the home screen
 * instead of the page action (report 1068). Launcher3-based launchers, such as Nova Launcher and
 * crDroid Home, animate a page action for about 650 ms, and a fling in about 250 ms. The fling goes
 * to the app as it is; see [SyntheticTouches]. Other lists and pagers keep the page action, so
 * navigation sends no touches to them.
 */
object LauncherFling {
  private const val TAG = "LauncherFling"

  private val handler = Handler(Looper.getMainLooper())
  private var pending: Runnable? = null
  private var pendingFallback: Runnable? = null

  /**
   * Whether [node] holds the pages of the home screen: a view of the home app in use with the
   * view ID `workspace` or a Launcher3 workspace class, that pages left or right.
   */
  @JvmStatic
  fun isWorkspace(context: Context, node: AccessibilityNodeInfoCompat): Boolean =
    isWorkspace(
      node.viewIdResourceName,
      node.className,
      pagesSideways(node),
    ) && HomeScreenPages.isLauncherPackage(context, node.packageName)

  /**
   * Whether a home app's view with [viewId] and [className], which pages sideways when
   * [pagesSideways], holds the pages of the home screen. Folders, the app list and recent apps
   * have other IDs.
   */
  @VisibleForTesting
  @JvmStatic
  fun isWorkspace(viewId: String?, className: CharSequence?, pagesSideways: Boolean): Boolean {
    if (!pagesSideways) return false
    if (viewId != null && viewId.substringAfter(":id/", missingDelimiterValue = "") == WORKSPACE_ID) {
      return true
    }
    val simpleName = className?.toString()?.substringAfterLast('.') ?: return false
    return simpleName == WORKSPACE_CLASS
  }

  private fun pagesSideways(node: AccessibilityNodeInfoCompat): Boolean =
    SIDEWAYS_ACTIONS.any { AccessibilityNodeInfoUtils.supportsAction(node, it) }

  /**
   * The fling over [workspace] on [screen]: its y, then the x it starts and ends at, or null when
   * too little of the workspace is on the screen. It goes from 80% to 20% of the part of the
   * workspace away from the screen edges, where the back gesture is, and at the middle of its
   * height. Scroll left moves the content left to show the page on the right, as the page action
   * does, so the finger moves left; that is the same on screens laid out right to left.
   */
  @JvmStatic
  fun flingLine(workspace: Rect, screen: Rect, left: Boolean): FloatArray? {
    val area = Rect(screen)
    area.inset((screen.width() * EDGE_FRACTION).toInt(), (screen.height() * EDGE_FRACTION).toInt())
    if (area.isEmpty || !area.intersect(workspace)) return null
    if (area.width() < screen.width() * MIN_WIDTH_FRACTION) return null
    val y = area.exactCenterY()
    val nearX = area.left + area.width() * NEAR_FRACTION
    val farX = area.left + area.width() * FAR_FRACTION
    return if (left) floatArrayOf(y, farX, nearX) else floatArrayOf(y, nearX, farX)
  }

  /**
   * Sends [line], from [flingLine], at once, or once the fingers of the gesture that asked for it
   * have lifted. [fallback] runs the page action instead if the fling is cancelled, such as by a
   * touch, or can't be sent. Returns false when SandFly can't send touches, and [fallback] isn't
   * run.
   */
  @JvmStatic
  fun send(service: AccessibilityService, line: FloatArray, fallback: Runnable): Boolean {
    if (!SyntheticTouches.isAvailable()) return false
    cancel(/* runFallback= */ true)
    val path =
      Path().apply {
        moveTo(line[1], line[0])
        lineTo(line[2], line[0])
      }
    val gesture =
      GestureDescription.Builder()
        .addStroke(GestureDescription.StrokeDescription(path, 0, FLING_DURATION_MS))
        .build()
    val send = Runnable {
      pending = null
      pendingFallback = null
      val sent =
        SyntheticTouches.dispatch(service, gesture, FLING_DURATION_MS, onCancelled = {
          LogUtils.i(TAG, "Fling cancelled; page action instead.")
          fallback.run()
        })
      if (!sent) {
        LogUtils.w(TAG, "Fling not sent; page action instead.")
        fallback.run()
      }
    }
    // Before Android 13 the system recognises gestures after the fingers lift.
    val fingerDown =
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        TouchInteractionMonitor.isFingerDown()
    if (!fingerDown) {
      send.run()
      return true
    }
    // A finger still down would cancel the fling.
    pending = send
    pendingFallback = fallback
    handler.postDelayed(send, GESTURE_END_WAIT_MS)
    return true
  }

  /**
   * Stops a fling still waiting for the fingers to lift, such as when a key is pressed, and with
   * [runFallback] runs its page action instead.
   */
  @JvmStatic
  fun cancel(runFallback: Boolean) {
    val send = pending ?: return
    val fallback = pendingFallback
    handler.removeCallbacks(send)
    pending = null
    pendingFallback = null
    if (runFallback) fallback?.run()
  }

  private const val WORKSPACE_ID = "workspace"
  private const val WORKSPACE_CLASS = "Workspace"

  private val SIDEWAYS_ACTIONS =
    intArrayOf(
      AccessibilityActionCompat.ACTION_PAGE_LEFT.id,
      AccessibilityActionCompat.ACTION_PAGE_RIGHT.id,
      AccessibilityActionCompat.ACTION_SCROLL_LEFT.id,
      AccessibilityActionCompat.ACTION_SCROLL_RIGHT.id,
    )

  /** The part of the screen on each side the fling stays out of, for system gestures and bars. */
  private const val EDGE_FRACTION = 0.08f

  /** The narrowest part of the workspace the fling goes over, as a share of the screen width. */
  private const val MIN_WIDTH_FRACTION = 0.3f

  /** Where the fling starts and ends, as shares of the width it goes over. */
  private const val NEAR_FRACTION = 0.2f
  private const val FAR_FRACTION = 0.8f

  /** Fast enough for Launcher3's fling snap; long enough for the touch to be handed to the app. */
  private const val FLING_DURATION_MS = 70L

  /** How long a finger of the gesture that asked for the fling has to lift. */
  private const val GESTURE_END_WAIT_MS = 150L
}
