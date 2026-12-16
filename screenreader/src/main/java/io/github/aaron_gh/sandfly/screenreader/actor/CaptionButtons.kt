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

package io.github.aaron_gh.sandfly.screenreader.actor

import android.graphics.Rect
import android.text.TextUtils
import androidx.annotation.VisibleForTesting
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils
import kotlin.math.abs

/**
 * Buttons named only by a caption under them, such as the round buttons of WhatsApp's call screen
 * with "End" under them (issue #456). The button has no text, description or state of its own, so
 * swipes reach the caption, a text that can't be clicked, and not the button. Activating such a
 * caption activates its button.
 *
 * A caption is a visible text without children that can't be clicked and has no clickable
 * ancestor. Its button is the node it is the label for, when that can be clicked; otherwise the
 * nearest visible clickable sibling under the same parent, or the only child of a sibling, with no
 * text, description or hint of its own, that sits directly above the caption, centred over it.
 */
object CaptionButtons {
  /** Most children of the caption's parent looked at. */
  @VisibleForTesting const val MAX_SIBLINGS = 32

  /** Most ancestors of the caption checked for a click action. */
  private const val MAX_ANCESTORS = 16

  /** The button that [caption] names, or null when it is not such a caption. */
  @JvmStatic
  fun buttonOf(caption: AccessibilityNodeInfoCompat?): AccessibilityNodeInfoCompat? {
    if (caption == null || !isCaption(caption) || hasClickableAncestor(caption)) return null
    caption.labelFor?.let { labelled ->
      if (AccessibilityNodeInfoUtils.isVisible(labelled)
        && AccessibilityNodeInfoUtils.isClickable(labelled)
      ) {
        return labelled
      }
    }
    val parent = caption.parent ?: return null
    val captionBounds = Rect()
    caption.getBoundsInScreen(captionBounds)
    if (captionBounds.isEmpty) return null
    var nearest: AccessibilityNodeInfoCompat? = null
    var nearestGap = Int.MAX_VALUE
    val bounds = Rect()
    for (i in 0 until minOf(parent.childCount, MAX_SIBLINGS)) {
      val sibling = parent.getChild(i) ?: continue
      if (sibling == caption) continue
      val button = clickableOf(sibling) ?: continue
      if (!isUnlabelledButton(button)) continue
      button.getBoundsInScreen(bounds)
      val gap = gapAbove(bounds, captionBounds) ?: continue
      if (gap < nearestGap) {
        nearest = button
        nearestGap = gap
      }
    }
    return nearest
  }

  private fun isCaption(node: AccessibilityNodeInfoCompat): Boolean =
    node.childCount == 0 &&
      (hasWords(node.text) || hasWords(node.contentDescription)) &&
      !AccessibilityNodeInfoUtils.isClickable(node) &&
      !node.isEditable &&
      AccessibilityNodeInfoUtils.isVisible(node)

  private fun hasClickableAncestor(node: AccessibilityNodeInfoCompat): Boolean {
    var ancestor = node.parent
    var depth = 0
    while (ancestor != null && depth++ < MAX_ANCESTORS) {
      if (AccessibilityNodeInfoUtils.isClickable(ancestor)) return true
      ancestor = ancestor.parent
    }
    return false
  }

  /** [sibling] when it can be clicked, or its only child when that can, or null. */
  private fun clickableOf(sibling: AccessibilityNodeInfoCompat): AccessibilityNodeInfoCompat? {
    if (AccessibilityNodeInfoUtils.isClickable(sibling)) return sibling
    if (sibling.childCount != 1 || hasOwnWords(sibling)) return null
    return sibling.getChild(0)?.takeIf { AccessibilityNodeInfoUtils.isClickable(it) }
  }

  private fun isUnlabelledButton(node: AccessibilityNodeInfoCompat): Boolean =
    AccessibilityNodeInfoUtils.isVisible(node) &&
      !hasOwnWords(node) &&
      !node.isEditable &&
      !node.isScrollable

  private fun hasOwnWords(node: AccessibilityNodeInfoCompat): Boolean =
    hasWords(node.text) || hasWords(node.contentDescription) || hasWords(node.hintText)

  private fun hasWords(text: CharSequence?): Boolean =
    text != null && TextUtils.getTrimmedLength(text) > 0

  /**
   * The distance from the bottom of [button] down to the top of [caption] when the button sits
   * directly above the caption: their centres in line within a quarter of the wider one's width,
   * the button ending no lower than half the caption's height into it, and no further above it
   * than the caption's height. Null otherwise.
   */
  @VisibleForTesting
  @JvmStatic
  fun gapAbove(button: Rect, caption: Rect): Int? {
    if (button.isEmpty || caption.isEmpty) return null
    val height = caption.height()
    val gap = caption.top - button.bottom
    if (gap < -height / 2 || gap > height) return null
    if (button.top >= caption.top) return null
    val centresApart = abs(button.centerX() - caption.centerX())
    if (centresApart * 4 > maxOf(button.width(), caption.width())) return null
    return maxOf(gap, 0)
  }
}
