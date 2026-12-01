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
import androidx.annotation.VisibleForTesting
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import com.google.android.libraries.accessibility.utils.log.LogUtils
import kotlin.math.sign

/**
 * The swipe the scroll commands send to a PDF view that has no scroll actions, such as the PdfView
 * of androidx.pdf in Google's PDF viewers (report 670), sent to the app as it is; see
 * [SyntheticTouches]. Only a known PDF view gets it: elsewhere a swipe could act on list items.
 */
object PdfViewSwipe {
  private const val TAG = "PdfViewSwipe"

  /** The finger moves up: Scroll up and Scroll forward, toward the end of the document. */
  const val UP = 0

  /** The finger moves down: Scroll down and Scroll back. */
  const val DOWN = 1

  /** The finger moves left: Scroll left, which shows what is to the right. */
  const val LEFT = 2

  /** The finger moves right: Scroll right. */
  const val RIGHT = 3

  /**
   * Class names of PDF views. Views that don't report their own class name, as androidx.pdf's
   * PdfView doesn't, are found by [VIEW_ID_SUFFIXES].
   */
  private val CLASS_NAMES =
    setOf(
      "androidx.pdf.view.PdfView",
      "androidx.pdf.viewer.PaginatedView",
      "androidx.pdf.widget.ZoomView",
    )

  /** Ends of the view IDs of PDF views: the PdfView in the layout of androidx.pdf's fragment. */
  private val VIEW_ID_SUFFIXES = listOf(":id/pdfView")

  private val handler = Handler(Looper.getMainLooper())
  private var pending: Runnable? = null

  /** Whether a node of [className] with the view ID [viewId] is a PDF view. */
  @JvmStatic
  fun isPdfView(className: CharSequence?, viewId: String?): Boolean =
    (className != null && className.toString() in CLASS_NAMES) ||
      (viewId != null && VIEW_ID_SUFFIXES.any { viewId.endsWith(it) })

  private fun isPdfView(node: AccessibilityNodeInfoCompat): Boolean =
    isPdfView(node.className, node.viewIdResourceName)

  /**
   * The PDF view that holds [pivot] or is [pivot], else one in [pivot]'s window, looked for in
   * at most [MAX_NODES] nodes; null when there is none.
   */
  @JvmStatic
  fun pdfViewAround(pivot: AccessibilityNodeInfoCompat): AccessibilityNodeInfoCompat? {
    var node: AccessibilityNodeInfoCompat? = pivot
    var root = pivot
    var depth = 0
    while (node != null && depth < MAX_DEPTH) {
      if (isPdfView(node)) return node
      root = node
      node = node.parent
      depth++
    }
    val queue = ArrayDeque<AccessibilityNodeInfoCompat>()
    queue.addLast(root)
    var seen = 0
    while (queue.isNotEmpty() && seen < MAX_NODES) {
      val next = queue.removeFirst()
      seen++
      if (isPdfView(next)) return next
      for (i in 0 until next.childCount) {
        next.getChild(i)?.let { queue.addLast(it) }
      }
    }
    return null
  }

  /**
   * The swipe over [viewBounds] on [screen], kept away from the screen edges, where system
   * gestures are: the x and y it starts at, then the x and y it ends at; or null when too little
   * of the view is on the screen. It goes over most of the view, so that a page moves.
   */
  @JvmStatic
  fun swipeLine(viewBounds: Rect, screen: Rect, direction: Int): FloatArray? {
    val area = Rect(screen)
    area.inset(
      (screen.width() * EDGE_FRACTION).toInt(),
      (screen.height() * EDGE_FRACTION).toInt(),
    )
    if (area.isEmpty || !area.intersect(viewBounds)) return null
    val minLength = screen.width() * EDGE_FRACTION
    val vertical = direction == UP || direction == DOWN
    if ((if (vertical) area.height() else area.width()) < minLength) return null
    val x = area.exactCenterX()
    val y = area.exactCenterY()
    val top = area.top + area.height() * NEAR_FRACTION
    val bottom = area.top + area.height() * FAR_FRACTION
    val left = area.left + area.width() * NEAR_FRACTION
    val right = area.left + area.width() * FAR_FRACTION
    return when (direction) {
      UP -> floatArrayOf(x, bottom, x, top)
      DOWN -> floatArrayOf(x, top, x, bottom)
      LEFT -> floatArrayOf(right, y, left, y)
      RIGHT -> floatArrayOf(left, y, right, y)
      else -> null
    }
  }

  /**
   * Sends [line], from [swipeLine], once the gesture that asked for it has ended. The finger rests
   * at the end before lifting, so that the view stops where the swipe took it instead of flinging
   * on. Returns false when SandFly can't send touches.
   */
  @JvmStatic
  fun send(service: AccessibilityService, line: FloatArray): Boolean {
    if (!SyntheticTouches.isAvailable()) return false
    cancel()
    val drag =
      GestureDescription.StrokeDescription(
        Path().apply {
          moveTo(line[0], line[1])
          lineTo(line[2], line[3])
        },
        0,
        DRAG_MS,
        /* willContinue= */ true,
      )
    // A path can't be empty: the rest moves 1 pixel on.
    val rest =
      drag.continueStroke(
        Path().apply {
          moveTo(line[2], line[3])
          lineTo(line[2] + (line[2] - line[0]).sign, line[3] + (line[3] - line[1]).sign)
        },
        0,
        REST_MS,
        /* willContinue= */ false,
      )
    val dragGesture = GestureDescription.Builder().addStroke(drag).build()
    val restGesture = GestureDescription.Builder().addStroke(rest).build()
    val send = Runnable {
      pending = null
      // The rest continues the drag's stroke, so it starts no new touch. After a cancelled drag,
      // Android cancels it too.
      val dispatched =
        SyntheticTouches.dispatch(service, dragGesture, DRAG_MS) {
          if (!service.dispatchGesture(restGesture, null, null)) {
            LogUtils.w(TAG, "The rest after the swipe wasn't sent")
          }
        }
      if (!dispatched) LogUtils.w(TAG, "The swipe wasn't sent")
    }
    pending = send
    handler.postDelayed(send, GESTURE_END_WAIT_MS)
    return true
  }

  /** Stops a swipe that is waiting, when the user touches the screen or presses a key. */
  @JvmStatic
  fun cancel() {
    pending?.let {
      handler.removeCallbacks(it)
      pending = null
    }
  }

  /** How many levels above the pivot a PDF view is looked for. */
  private const val MAX_DEPTH = 30

  /** How many nodes of the window are looked at for a PDF view. */
  @VisibleForTesting internal const val MAX_NODES = 300

  /** The part of the screen on each side the swipe stays out of, for system gestures. */
  private const val EDGE_FRACTION = 0.08f

  /** Where the swipe starts and ends, as shares of the part of the view it goes over. */
  private const val NEAR_FRACTION = 0.15f
  private const val FAR_FRACTION = 0.85f

  private const val DRAG_MS = 400L

  /** How long the finger rests at the end of the swipe before lifting. */
  private const val REST_MS = 200L

  /** How long the gesture that asked for the swipe has to end. */
  private const val GESTURE_END_WAIT_MS = 150L
}
