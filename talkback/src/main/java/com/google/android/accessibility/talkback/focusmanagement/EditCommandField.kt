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

package com.google.android.accessibility.talkback.focusmanagement

import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import com.google.android.accessibility.utils.AccessibilityNodeInfoUtils
import com.google.android.accessibility.utils.Filter
import com.google.android.accessibility.utils.traversal.OrderedTraversalStrategy
import com.google.android.accessibility.utils.traversal.TraversalStrategy
import com.google.android.accessibility.utils.traversal.TraversalStrategyUtils

/**
 * The text field that editing commands such as Paste and Clear text act on when focus isn't on a
 * text field.
 */
object EditCommandField {

  /**
   * [inputFocus] when it is a text field on screen, or else the first text field on screen under
   * the root from [root], in reading order; null when there is none. [root] is read only when
   * [inputFocus] isn't a text field.
   */
  @JvmStatic
  fun find(
    inputFocus: AccessibilityNodeInfoCompat?,
    root: () -> AccessibilityNodeInfoCompat?,
  ): AccessibilityNodeInfoCompat? {
    if (isField(inputFocus)) {
      return inputFocus
    }
    val top = root() ?: return null
    if (isField(top)) {
      return top
    }
    return TraversalStrategyUtils.findFirstFocusInNodeTree(
      OrderedTraversalStrategy(top),
      top,
      TraversalStrategy.SEARCH_FOCUS_FORWARD,
      FIELD,
    )
  }

  /** Whether [node] is an enabled text field shown on screen. */
  @JvmStatic
  fun isField(node: AccessibilityNodeInfoCompat?): Boolean =
    node != null &&
      node.isVisibleToUser &&
      node.isEnabled &&
      AccessibilityNodeInfoUtils.isEditField(node)

  private val FIELD: Filter<AccessibilityNodeInfoCompat> =
    object : Filter<AccessibilityNodeInfoCompat>() {
      override fun accept(obj: AccessibilityNodeInfoCompat?): Boolean = isField(obj)
    }
}
