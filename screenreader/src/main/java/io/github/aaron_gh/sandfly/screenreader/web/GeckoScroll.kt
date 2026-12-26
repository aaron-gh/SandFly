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

package io.github.aaron_gh.sandfly.screenreader.web

import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import androidx.annotation.MainThread
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils

/**
 * Scrolls a page of Firefox until an item is on screen. Gecko scrolls to no item that gets
 * accessibility focus, and takes no action to show one: only its page scrolls, by most of a
 * screen at a time.
 */
@MainThread
object GeckoScroll {

  private const val TAG = "GeckoScroll"

  /** Most scrolls toward one item. */
  private const val MAX_STEPS = 40

  /** Time for a scroll to end before the item's place is checked again. */
  private const val STEP_DELAY_MS = 200L

  private val handler = Handler(Looper.getMainLooper())
  private var item: AccessibilityNodeInfoCompat? = null
  private var page: AccessibilityNodeInfoCompat? = null
  private var steps = 0
  private val step = Runnable { step() }

  /** Scrolls [page] until [item], on it, is on screen. */
  @JvmStatic
  fun show(item: AccessibilityNodeInfoCompat, page: AccessibilityNodeInfoCompat) {
    this.item = item
    this.page = page
    steps = 0
    handler.removeCallbacks(step)
    step()
  }

  /** Stops scrolling, as when focus moves to something else. */
  @JvmStatic
  fun cancel() {
    handler.removeCallbacks(step)
    item = null
    page = null
  }

  private fun step() {
    val item = item ?: return
    val page = page ?: return
    if (!item.refresh() || !page.refresh()) {
      cancel()
      return
    }
    val bounds = Rect()
    item.getBoundsInScreen(bounds)
    val viewport = Rect()
    page.getBoundsInScreen(viewport)
    if (bounds.isEmpty || viewport.isEmpty) {
      cancel()
      return
    }
    // On screen: whole, or from its top when it is taller than the screen.
    val shown =
      bounds.top >= viewport.top &&
        (bounds.bottom <= viewport.bottom || bounds.top < viewport.bottom && bounds.height() > viewport.height())
    if (shown || steps >= MAX_STEPS) {
      if (!shown) LogUtils.w(TAG, "Item not on screen after %d scrolls", steps)
      cancel()
      return
    }
    steps++
    val action =
      if (bounds.top < viewport.top) AccessibilityNodeInfoCompat.ACTION_SCROLL_BACKWARD
      else AccessibilityNodeInfoCompat.ACTION_SCROLL_FORWARD
    if (!page.performAction(action)) {
      cancel()
      return
    }
    handler.postDelayed(step, STEP_DELAY_MS)
  }
}
