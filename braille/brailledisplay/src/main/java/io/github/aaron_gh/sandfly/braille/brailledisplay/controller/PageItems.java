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

package io.github.aaron_gh.sandfly.braille.brailledisplay.controller;

import androidx.annotation.Nullable;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy;
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategyUtils;

/**
 * The items that a braille display's pages show one after another: a web page's items in browse
 * mode's order, as the screen reader tells them, and the screen's other items in traversal order.
 */
public final class PageItems {

  /** The screen reader's items of web pages. */
  public interface Source {
    /** Whether {@code node} is on a web page whose items the source has. */
    boolean handles(AccessibilityNodeInfoCompat node);

    /** The page's item after {@code node}, or before it if not {@code forward}; null at the end. */
    @Nullable
    AccessibilityNodeInfoCompat step(AccessibilityNodeInfoCompat node, boolean forward);
  }

  @Nullable private static Source source;

  private PageItems() {}

  /** Sets the source of web pages' items, or clears it with null, as when the service stops. */
  public static void setSource(@Nullable Source newSource) {
    source = newSource;
  }

  /** The item after {@code node} in {@code direction}, by {@code traversal} off web pages. */
  @Nullable
  static AccessibilityNodeInfoCompat step(
      TraversalStrategy traversal,
      AccessibilityNodeInfoCompat node,
      @TraversalStrategy.SearchDirection int direction) {
    Source current = source;
    if (current != null && current.handles(node)) {
      return current.step(node, direction == TraversalStrategy.SEARCH_FOCUS_FORWARD);
    }
    return TraversalStrategyUtils.searchFocus(
        traversal, node, direction, AccessibilityNodeInfoUtils.FILTER_SHOULD_FOCUS);
  }
}
