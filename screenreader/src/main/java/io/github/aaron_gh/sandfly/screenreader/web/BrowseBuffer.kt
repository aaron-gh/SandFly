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
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.gesture.SingleTapZone

/**
 * One item of a web page in the browse buffer: a node that browse mode stops at, such as a run of
 * text, a link or a button, with where it was on the screen when the buffer was built and the
 * nodes that hold it, from the page down.
 */
class BrowseItem(
  val node: AccessibilityNodeInfoCompat,
  val bounds: Rect,
  val ancestors: List<AccessibilityNodeInfoCompat>,
  /** Whether the page showed the item on the screen when the buffer was built. */
  val shown: Boolean,
  /** What the item says as text, for moving through it by character or word. */
  val text: String = "",
  /**
   * The other runs of text read as part of the item, after [node]: the text around bold words in
   * a paragraph that also holds a link, which is an item of its own. Empty for most items.
   */
  val runs: List<AccessibilityNodeInfoCompat> = emptyList(),
  /**
   * The child indexes from the page down to [node], with which the node that the page draws in its
   * place is found again.
   */
  val path: IntArray = IntArray(0),
) {
  /** The heading inside the item, as in a link that holds a heading, which heading moves stop at. */
  var headingInside: AccessibilityNodeInfoCompat? = null
}

/**
 * The items of one web page, in the order of the page, as browse mode reads them. Built from the
 * page's node tree by [BrowseBuffers]; navigation, touch and activation on the page go by it rather
 * than by the page's own focus and hover handling.
 */
class BrowseBuffer(
  val root: AccessibilityNodeInfoCompat,
  val items: List<BrowseItem>,
  /** Whether the whole page was read, rather than only its start, as a first quick read does. */
  val complete: Boolean = true,
) {
  private val indexes = HashMap<AccessibilityNodeInfoCompat, Int>()

  init {
    items.forEachIndexed { i, item ->
      indexes.putIfAbsent(item.node, i)
      item.runs.forEach { indexes.putIfAbsent(it, i) }
    }
  }

  /**
   * The items that moves and touches reach: those of the dialog shown last, if the page shows one,
   * as the page beneath a dialog takes no input; otherwise all of them.
   */
  val scope: IntRange = dialogScope()

  /** A backward entry counts as the first step, with any further steps kept inside the dialog. */
  fun fromEnd(steps: Int): AccessibilityNodeInfoCompat =
    items[(scope.last - (steps - 1)).coerceAtLeast(scope.first)].node

  private fun dialogScope(): IntRange {
    for (i in items.indices.reversed()) {
      if (!items[i].shown) continue
      val dialog =
        items[i].ancestors.lastOrNull {
          BrowseRoles.of(it) in DIALOG_ROLES
        } ?: continue
      val first = items.indexOfFirst { it.node == dialog || it.ancestors.contains(dialog) }
      val last = items.indexOfLast { it.node == dialog || it.ancestors.contains(dialog) }
      return first..last
    }
    return items.indices
  }

  val size: Int
    get() = items.size

  /**
   * The index of the item for [node]: the item itself, the item that holds it, such as the link
   * around a text, or the first item inside it, such as the first item of a list. -1 if [node] is
   * not on the page.
   */
  /** Whether [node] is one of the items itself, not only inside one. */
  fun isItem(node: AccessibilityNodeInfoCompat): Boolean = indexes.containsKey(node)

  /** The index of the item that is [node] itself, or -1, without reading any node. */
  fun itemIndex(node: AccessibilityNodeInfoCompat): Int = indexes[node] ?: -1

  /** The nodes that hold items, below and including [root]. */
  private val holders: Set<AccessibilityNodeInfoCompat> by lazy {
    HashSet<AccessibilityNodeInfoCompat>().apply {
      add(root)
      items.forEach { addAll(it.ancestors) }
    }
  }

  /** Whether [node] is known to be on this page: an item, or a node that holds items. */
  fun holds(node: AccessibilityNodeInfoCompat): Boolean =
    indexes.containsKey(node) || holders.contains(node)

  fun indexOf(node: AccessibilityNodeInfoCompat): Int {
    indexes[node]?.let { return it }
    var parent = BrowseBuffers.parentOf(node)
    var depth = 0
    while (parent != null && depth < MAX_PARENTS && parent != root) {
      indexes[parent]?.let { return it }
      parent = BrowseBuffers.parentOf(parent)
      depth++
    }
    return items.indexOfFirst { item -> item.ancestors.contains(node) }
  }

  /**
   * Whether [node] is the item at [index] or inside it, rather than a node that holds it, such as
   * the page or a list whose first item is at [index].
   */
  fun isAtOrInside(node: AccessibilityNodeInfoCompat, index: Int): Boolean =
    index >= 0 && !items[index].ancestors.contains(node) && node != root

  /**
   * The index of the first item after [from], going [forward] or back, that [accept] accepts, or
   * -1. From -1 the search starts at the first item, or going back at the last.
   */
  fun next(from: Int, forward: Boolean, accept: (Int) -> Boolean): Int {
    if (forward) {
      for (i in maxOf(from + 1, scope.first)..scope.last) if (accept(i)) return i
    } else {
      val start = if (from < 0 || from > scope.last + 1) scope.last else from - 1
      for (i in start downTo scope.first) if (accept(i)) return i
    }
    return -1
  }

  /**
   * The index of the shown item at [x], [y]: the smallest item there, or, with none, the nearest
   * item within [distancePx] as [SingleTapZone] counts it on a [screenWidth] by [screenHeight]
   * screen. -1 if there is none.
   */
  fun itemAt(x: Float, y: Float, distancePx: Float, screenWidth: Int, screenHeight: Int): Int {
    var best = -1
    var bestArea = Long.MAX_VALUE
    for (i in scope) {
      val item = items[i]
      if (!item.shown || !item.bounds.contains(x.toInt(), y.toInt())) continue
      val area = item.bounds.width().toLong() * item.bounds.height()
      if (area < bestArea) {
        best = i
        bestArea = area
      }
    }
    if (best >= 0 || distancePx <= 0f) return best
    var bestDistance = Float.MAX_VALUE
    for (i in scope) {
      val item = items[i]
      if (!item.shown ||
          !SingleTapZone.contains(item.bounds, x, y, distancePx, screenWidth, screenHeight)) {
        continue
      }
      val dx = maxOf(item.bounds.left - x, 0f, x - item.bounds.right)
      val dy = maxOf(item.bounds.top - y, 0f, y - item.bounds.bottom)
      val distance = dx * dx + dy * dy
      if (distance < bestDistance) {
        best = i
        bestDistance = distance
      }
    }
    return best
  }

  /** Whether [x], [y] is on the page, as shown when the buffer was built. */
  fun contains(x: Float, y: Float): Boolean {
    val bounds = Rect()
    root.getBoundsInScreen(bounds)
    return bounds.contains(x.toInt(), y.toInt())
  }

  private companion object {
    const val MAX_PARENTS = 40
    val DIALOG_ROLES = setOf("dialog", "alertDialog")
  }
}
