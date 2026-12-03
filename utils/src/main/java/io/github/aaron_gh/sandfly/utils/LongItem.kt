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

package io.github.aaron_gh.sandfly.utils

import android.content.res.Resources
import android.graphics.Rect
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat

/**
 * Items that hold a document: taller than the screen, with headings that take focus inside them and
 * nothing of their own to read.
 *
 * ChatGPT shows an answer written as a document as one clickable item, 53,000 pixels tall for a long
 * one. Its headings take focus and its paragraphs don't, and Compose puts the headings after the
 * whole item in the reading order. Read as one item, only the paragraphs on screen were spoken, out
 * of order with the headings, and a swipe that scrolled to a page without a heading found nothing.
 * The paragraphs of such an item take focus, in the order they are in the item. No other item is
 * affected.
 */
object LongItem {
  /** Most nodes read inside an item to find a heading. */
  private const val MAX_HEADING_NODES = 40

  /** Most ancestors looked at to find the item around a node. */
  private const val MAX_DEPTH = 16

  /** Parents with more children than this have only the children in view read. */
  const val MANY_CHILDREN = 50

  private fun screenHeight(): Int = Resources.getSystem().displayMetrics.heightPixels

  /** Whether [node] is an item that holds a document. Reads its children only if it is tall. */
  @JvmStatic
  fun isLongItem(node: AccessibilityNodeInfoCompat?): Boolean {
    if (
      node == null ||
        node.childCount == 0 ||
        !(node.isClickable || node.isFocusable || node.isScreenReaderFocusable) ||
        node.isScrollable
    ) {
      return false
    }
    val bounds = Rect().also(node::getBoundsInScreen)
    return bounds.height() > screenHeight() &&
      !NodeOverrides.grouped(node) &&
      !WebInterfaceUtils.supportsWebActions(node) &&
      !AccessibilityNodeInfoUtils.hasOwnContentOrActions(node) &&
      holdsHeading(node)
  }

  /** Whether the nearest item around [node] that takes focus holds a document. */
  @JvmStatic
  fun isInLongItem(node: AccessibilityNodeInfoCompat): Boolean {
    var ancestor = node.parent
    var depth = 0
    while (ancestor != null && depth < MAX_DEPTH) {
      if (AccessibilityNodeInfoUtils.takesFocusWhenVisible(ancestor)) {
        return isLongItem(ancestor)
      }
      ancestor = ancestor.parent
      depth++
    }
    return false
  }

  private fun holdsHeading(item: AccessibilityNodeInfoCompat): Boolean {
    val queue = ArrayDeque<AccessibilityNodeInfoCompat>()
    queue.add(item)
    var read = 0
    while (queue.isNotEmpty()) {
      val node = queue.removeFirst()
      for (i in 0 until node.childCount) {
        if (++read > MAX_HEADING_NODES) {
          return false
        }
        val child = node.getChild(i) ?: continue
        // Headings off screen count too, so that the answer stays the same while the list scrolls.
        if (child.isHeading && AccessibilityNodeInfoUtils.takesFocusWhenVisible(child)) {
          return true
        }
        queue.add(child)
      }
    }
    return false
  }

  /**
   * Returns the indexes of the children of [parent], a node of a long item, that are on screen, with
   * one more on each side, or null to read all of them: there are at most [MANY_CHILDREN], or they
   * don't follow each other down the screen. Reads a few children rather than hundreds, each of
   * which can be a request to the app.
   */
  @JvmStatic
  fun childrenInView(parent: AccessibilityNodeInfoCompat): IntRange? {
    val count = parent.childCount
    if (count <= MANY_CHILDREN) {
      return null
    }
    val bounds = Rect()
    val tops = java.util.TreeMap<Int, Int>()
    fun read(index: Int): Boolean {
      val child = parent.getChild(index) ?: return false
      child.getBoundsInScreen(bounds)
      if (bounds.isEmpty) {
        return false
      }
      tops[index] = bounds.top
      return true
    }
    var low = 0
    var high = count - 1
    while (low < high) {
      val middle = (low + high) / 2
      if (!read(middle)) {
        return null
      }
      if (bounds.bottom <= 0) low = middle + 1 else high = middle
    }
    var last = low
    val bottom = screenHeight()
    while (last < count - 1) {
      if (!read(last)) {
        return null
      }
      if (bounds.top >= bottom) {
        break
      }
      last++
    }
    val inOrder = tops.values.zipWithNext().all { (above, below) -> above <= below }
    return if (inOrder) maxOf(0, low - 1)..last else null
  }
}
