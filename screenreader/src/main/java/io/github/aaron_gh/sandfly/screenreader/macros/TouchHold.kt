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

package io.github.aaron_gh.sandfly.screenreader.macros

import android.graphics.Rect
import android.view.Display
import android.view.ViewConfiguration
import androidx.annotation.VisibleForTesting
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.HomeScreenPages
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils
import io.github.aaron_gh.sandfly.utils.AccessibilityWindowInfoUtils

/**
 * A touch held on an item, passed through to the app as a double-tap and hold is: for buttons that
 * act on a touch held down, such as a Like button that shows reactions, which the accessibility
 * long click doesn't open.
 */
object TouchHold {
  private const val TAG = "TouchHold"
  const val DEFAULT_HOLD_MS = 1000L
  private const val MAX_HOLD_MS = 10_000L

  /** How much longer than the long-press time the Touch and hold command holds a touch. */
  const val LONG_PRESS_MARGIN_MS = 300L

  /**
   * Touches the middle of the part of [bounds] on screen for [holdMs], then calls [done] on the
   * main thread with whether the touch was performed. Needs Android 11. Called on the main thread.
   */
  @JvmStatic
  fun perform(service: SandFlyService, bounds: Rect, holdMs: Long, done: (Boolean) -> Unit) {
    val centre = PassThroughTouch.visibleCentre(service, bounds) ?: return done(false)
    val hold =
      TouchSegment(centre.x, centre.y, centre.x, centre.y, holdMs.coerceIn(1L, MAX_HOLD_MS), false)
    if (!PassThroughTouch.perform(service, listOf(hold), stopped = { false }, done)) done(false)
  }

  /**
   * For the Touch and hold command on [node], an item of the home app: touches the middle of the
   * part of it on the screen and holds the touch for the long-press time and [LONG_PRESS_MARGIN_MS],
   * as a double tap and hold does. One UI's home app closes the quick actions that the accessibility
   * long click opens on the next swipe, and keeps those a held touch opens. Returns whether the
   * touch was sent; false for an item of another app or on another display, off the screen, before
   * Android 11 or while another feature passes touch through, when the long click is used instead.
   */
  @JvmStatic
  fun longPressInHomeApp(service: SandFlyService, node: AccessibilityNodeInfoCompat): Boolean {
    val displayId = AccessibilityWindowInfoUtils.getDisplayId(node.window)
    if (!touchesFor(node.packageName, displayId) { HomeScreenPages.isHomeAppPackage(service, it) }) {
      return false
    }
    if (!PassThroughTouch.isSupported() || PassThroughTouch.isLockedElsewhere(service)) return false
    val bounds = AccessibilityNodeInfoUtils.getNodeBoundsInScreen(node)
    val centre = PassThroughTouch.visibleCentre(service, bounds) ?: return false
    val holdMs = longPressHoldMs(ViewConfiguration.getLongPressTimeout().toLong())
    val hold = TouchSegment(centre.x, centre.y, centre.x, centre.y, holdMs, false)
    return PassThroughTouch.perform(service, listOf(hold), stopped = { false }) { performed ->
      if (!performed) LogUtils.w(TAG, "Touch and hold in the home app not performed at %s", centre)
    }
  }

  /**
   * Whether Touch and hold touches an item of [packageName] on [displayId] instead of long clicking
   * it: for the home app, [isHomeApp], on the default display.
   */
  @VisibleForTesting
  fun touchesFor(
    packageName: CharSequence?,
    displayId: Int,
    isHomeApp: (CharSequence?) -> Boolean,
  ): Boolean = displayId == Display.DEFAULT_DISPLAY && packageName != null && isHomeApp(packageName)

  /** How long Touch and hold holds a touch, for a long-press time of [longPressTimeoutMs]. */
  @VisibleForTesting
  fun longPressHoldMs(longPressTimeoutMs: Long): Long =
    (longPressTimeoutMs + LONG_PRESS_MARGIN_MS).coerceIn(1L, MAX_HOLD_MS)
}
