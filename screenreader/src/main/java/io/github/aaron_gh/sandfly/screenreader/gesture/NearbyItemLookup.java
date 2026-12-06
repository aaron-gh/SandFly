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

package io.github.aaron_gh.sandfly.screenreader.gesture;

import android.graphics.Rect;
import androidx.annotation.Nullable;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;

/**
 * Finds an item, other than the focused one, that touch exploration would focus at a point near
 * the focused item: a control inside it, or an item beside it. Looks inside the focused item, then
 * among the children of its ancestors, a few levels up, which hold the items next to it, rather
 * than from the window's root down, which in a long list runs out of reads first.
 *
 * <p>A clickable focused item takes the hover events of touch exploration at the points it covers,
 * so items drawn under it there, such as list rows scrolled under a toolbar, don't count.
 */
public final class NearbyItemLookup {

  // Ancestors whose other children are looked through.
  private static final int MAX_LEVELS = 4;
  private static final int MAX_DEPTH = 12;

  // Nodes read at most, as each may be a request to the app.
  private static final int MAX_NODES = 96;

  private int nodesLeft;
  private final Rect bounds = new Rect();

  /**
   * Returns the deepest item that takes focus at ({@code x}, {@code y}) other than {@code
   * focused} and the items holding it, or null if there is none within the read limit.
   */
  public @Nullable AccessibilityNodeInfoCompat otherItemAt(
      AccessibilityNodeInfoCompat focused, int x, int y) {
    nodesLeft = MAX_NODES;
    AccessibilityNodeInfoCompat inside = deepestFocusableAt(focused, null, 0, x, y, 0);
    if (inside != null && !inside.equals(focused)) {
      return inside;
    }
    focused.getBoundsInScreen(bounds);
    boolean coversPoint =
        (focused.isClickable() || focused.isLongClickable()) && bounds.contains(x, y);
    AccessibilityNodeInfoCompat searched = focused;
    AccessibilityNodeInfoCompat parent = focused.getParent();
    for (int level = 0; parent != null && level < MAX_LEVELS && nodesLeft > 0; level++) {
      // Siblings drawn before the part holding the focused item are under it at the point.
      int drawnAbove = coversPoint ? searched.getDrawingOrder() : 0;
      AccessibilityNodeInfoCompat found = deepestFocusableAt(parent, searched, drawnAbove, x, y, 0);
      if (found != null && !found.equals(parent)) {
        return found;
      }
      searched = parent;
      parent = parent.getParent();
    }
    return null;
  }

  /**
   * Returns the deepest node under {@code node} that contains the point and takes focus, skipping
   * the subtree {@code skip}, already looked through, and children of {@code node} drawn before
   * the drawing order {@code drawnAbove}, or {@code node} itself if it takes focus and none under it
   * does.
   */
  private @Nullable AccessibilityNodeInfoCompat deepestFocusableAt(
      AccessibilityNodeInfoCompat node,
      @Nullable AccessibilityNodeInfoCompat skip,
      int drawnAbove,
      int x,
      int y,
      int depth) {
    if (depth > MAX_DEPTH || !node.isVisibleToUser()) {
      return null;
    }
    node.getBoundsInScreen(bounds);
    if (!bounds.contains(x, y)) {
      return null;
    }
    for (int i = node.getChildCount() - 1; i >= 0; i--) {
      if (nodesLeft-- <= 0) {
        return null;
      }
      AccessibilityNodeInfoCompat child = node.getChild(i);
      if (child == null || child.equals(skip) || child.getDrawingOrder() < drawnAbove) {
        continue;
      }
      AccessibilityNodeInfoCompat found = deepestFocusableAt(child, null, 0, x, y, depth + 1);
      if (found != null) {
        return found;
      }
    }
    return AccessibilityNodeInfoUtils.FILTER_SHOULD_FOCUS_EXCEPT_WEB_VIEW.accept(node)
        ? node
        : null;
  }
}
