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

import android.accessibilityservice.GestureDescription
import android.graphics.Path
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import com.google.android.accessibility.talkback.TalkBackService
import com.google.android.accessibility.talkback.macros.PassThroughTouch
import com.google.android.accessibility.utils.AccessibilityNodeInfoUtils
import com.google.android.accessibility.utils.gestures.GestureUtils
import com.google.android.libraries.accessibility.utils.device.ScreenUtils
import com.google.android.libraries.accessibility.utils.log.LogUtils
import kotlin.math.max
import kotlin.math.min

/**
 * The Zoom in and Zoom out commands: a two-finger spread or pinch sent to the app, centred on the
 * item with SandFly focus, or on the middle of the screen without focus, as on maps, photos and
 * home screens. Only the touch is sent; zoom actions of the item aren't used.
 */
object Zoom {
  private const val TAG = "Zoom"

  /** How long the fingers take to move, slow enough that apps take it as a pinch, not a fling. */
  const val DURATION_MS = 500L

  /**
   * The closest the two fingers come, in millimetres: Android's ScaleGestureDetector ignores
   * fingers closer than 27 mm.
   */
  const val MIN_SPAN_MM = 30f

  /** How far the fingers stay from the edges of the screen, in millimetres. */
  const val EDGE_MARGIN_MM = 5f

  /** How far apart the fingers are when furthest apart, as a share of the item's longer side. */
  const val FAR_SHARE = 0.8f

  /** How far apart the fingers are when closest, as a share of their furthest. */
  const val NEAR_SHARE = 0.4f

  /** The most the closest span can be, as a share of the furthest, so the zoom is noticeable. */
  const val MAX_NEAR_SHARE = 0.6f

  /** A rectangle in screen pixels. */
  data class Box(val left: Int, val top: Int, val right: Int, val bottom: Int) {
    val width: Int
      get() = right - left

    val height: Int
      get() = bottom - top
  }

  /**
   * Where the two fingers go: along a horizontal line through ([centreX], [centreY]) when
   * [horizontal], else a vertical one, from [fromSpan] apart to [toSpan] apart.
   */
  data class Pinch(
    val centreX: Float,
    val centreY: Float,
    val horizontal: Boolean,
    val fromSpan: Float,
    val toSpan: Float,
  ) {
    /** The start and end of finger [index], 0 or 1, as from x, from y, to x, to y. */
    fun finger(index: Int): FloatArray {
      val sign = if (index == 0) -1f else 1f
      val from = sign * fromSpan / 2
      val to = sign * toSpan / 2
      return if (horizontal) {
        floatArrayOf(centreX + from, centreY, centreX + to, centreY)
      } else {
        floatArrayOf(centreX, centreY + from, centreX, centreY + to)
      }
    }
  }

  /**
   * The pinch for [item], the bounds of the focused item or null without one, on a screen of
   * [screenWidth] by [screenHeight] with [pxPerMm] pixels per millimetre. The fingers move along
   * the longer side of the part of the item on the screen, spreading apart for [zoomIn] and coming
   * together otherwise. Their spans follow the item's size, at least [MIN_SPAN_MM] apart and
   * within [EDGE_MARGIN_MM] of the screen's edges; the centre moves inward when the fingers would
   * leave the screen. Returns null when the screen is too small for a pinch.
   */
  fun plan(
    item: Box?,
    screenWidth: Int,
    screenHeight: Int,
    pxPerMm: Float,
    zoomIn: Boolean,
  ): Pinch? {
    if (screenWidth <= 0 || screenHeight <= 0 || pxPerMm <= 0f) return null
    val screen = Box(0, 0, screenWidth, screenHeight)
    val area = item?.let { intersect(it, screen) } ?: screen
    val horizontal = area.width >= area.height
    val length = (if (horizontal) area.width else area.height).toFloat()
    val screenLength = (if (horizontal) screenWidth else screenHeight).toFloat()
    val margin = min(EDGE_MARGIN_MM * pxPerMm, screenLength / 10)
    val maxSpan = screenLength - 2 * margin
    val minSpan = MIN_SPAN_MM * pxPerMm
    if (maxSpan <= 0f) return null
    val far = (length * FAR_SHARE).coerceIn(min(2 * minSpan, maxSpan), maxSpan)
    val near = min(max(far * NEAR_SHARE, minSpan), far * MAX_NEAR_SHARE)
    var centreX = (area.left + area.right) / 2f
    var centreY = (area.top + area.bottom) / 2f
    if (horizontal) {
      centreX = centreX.coerceIn(margin + far / 2, screenWidth - margin - far / 2)
      centreY = centreY.coerceIn(0f, screenHeight - 1f)
    } else {
      centreY = centreY.coerceIn(margin + far / 2, screenHeight - margin - far / 2)
      centreX = centreX.coerceIn(0f, screenWidth - 1f)
    }
    return if (zoomIn) {
      Pinch(centreX, centreY, horizontal, near, far)
    } else {
      Pinch(centreX, centreY, horizontal, far, near)
    }
  }

  private fun intersect(a: Box, b: Box): Box? {
    val result =
      Box(max(a.left, b.left), max(a.top, b.top), min(a.right, b.right), min(a.bottom, b.bottom))
    return if (result.width > 0 && result.height > 0) result else null
  }

  /** Whether the commands can run here: touches need Android 11 or later. */
  @JvmStatic fun isSupported(): Boolean = PassThroughTouch.isSupported()

  /**
   * Sends a spread for [zoomIn], or else a pinch, centred on [focus], the item with SandFly focus,
   * or on the middle of the screen when null. Returns false when it can't be sent.
   */
  @JvmStatic
  fun zoom(
    service: TalkBackService,
    focus: AccessibilityNodeInfoCompat?,
    zoomIn: Boolean,
  ): Boolean {
    if (!isSupported()) return false
    val item =
      focus?.let {
        val bounds = AccessibilityNodeInfoUtils.getNodeBoundsInScreen(it)
        Box(bounds.left, bounds.top, bounds.right, bounds.bottom)
      }
    val size = ScreenUtils.getRealScreenSize(service)
    val pxPerMm = service.resources.displayMetrics.ydpi / GestureUtils.CM_PER_INCH / 10f
    val pinch = plan(item, size.x, size.y, pxPerMm, zoomIn) ?: return false
    val gesture = GestureDescription.Builder()
    for (index in 0..1) {
      val (fromX, fromY, toX, toY) = pinch.finger(index)
      val path =
        Path().apply {
          moveTo(fromX, fromY)
          lineTo(toX, toY)
        }
      gesture.addStroke(GestureDescription.StrokeDescription(path, 0, DURATION_MS))
    }
    LogUtils.d(TAG, "Zoom %s: %s", if (zoomIn) "in" else "out", pinch)
    return PassThroughTouch.performGesture(service, gesture.build()) {}
  }
}
