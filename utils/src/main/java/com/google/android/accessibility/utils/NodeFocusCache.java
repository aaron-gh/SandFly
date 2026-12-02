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

package com.google.android.accessibility.utils;

import android.graphics.Rect;
import android.view.accessibility.AccessibilityWindowInfo;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import java.util.HashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * The cache of which nodes speak that a reading order keeps for {@link
 * AccessibilityNodeInfoUtils#shouldFocusNode}, which also keeps, for the nodes of the order's
 * window, the answers of {@link AccessibilityNodeInfoUtils#shouldFocusNode} itself, whether a node
 * has an ancestor that takes focus, and whether the window is picture-in-picture and its bounds.
 * Building an order asks these for every node, each answer reading the node's ancestors and a copy
 * of its window again, and each search of the order asks them again for the nodes it passes.
 *
 * <p>The answers hold as long as the order does, as the order is thrown away when its window
 * changes. They are forgotten when a setting or script rule that they depend on changes ({@link
 * #invalidateAll}), and when a text or state in the window changes ({@link #clearFocusResults}).
 * Used on one thread at a time, as the order is.
 */
public final class NodeFocusCache extends HashMap<AccessibilityNodeInfoCompat, Boolean> {
  private static final long serialVersionUID = 1L;

  private static final int NO_WINDOW_ID = -1;

  /** Changed whenever an input of the answers kept here other than the nodes changes. */
  private static final AtomicInteger generation = new AtomicInteger();

  private final int windowId;
  private int resultsGeneration = generation.get();
  private final HashMap<AccessibilityNodeInfoCompat, Boolean> shouldFocus = new HashMap<>();

  /** The answers of {@link AccessibilityNodeInfoUtils#shouldFocusNode} without its children. */
  private final HashMap<AccessibilityNodeInfoCompat, Boolean> shouldFocusAlone = new HashMap<>();

  private final HashMap<AccessibilityNodeInfoCompat, Boolean> focusableAncestor = new HashMap<>();
  private boolean windowRead;
  private boolean pictureInPicture;
  private final Rect windowBounds = new Rect();

  /** A cache for an order of the window {@code windowId}, or of no window when it is -1. */
  public NodeFocusCache(int windowId) {
    this.windowId = windowId;
  }

  /**
   * Has every cache forget its answers, after a setting or script rule that they depend on, such as
   * focusing text inside items, has changed.
   */
  public static void invalidateAll() {
    generation.incrementAndGet();
  }

  /** Whether no setting or script rule that the answers depend on has changed since they began. */
  public boolean isCurrent() {
    return resultsGeneration == generation.get();
  }

  /** Forgets which nodes take focus and the window, after a text or state in the window changed. */
  public void clearFocusResults() {
    shouldFocus.clear();
    shouldFocusAlone.clear();
    focusableAncestor.clear();
    windowRead = false;
  }

  @Override
  public void clear() {
    super.clear();
    clearFocusResults();
  }

  /** Whether answers about {@code node} are kept here: it is in the order's window. */
  boolean covers(AccessibilityNodeInfoCompat node) {
    if (windowId == NO_WINDOW_ID || node.getWindowId() != windowId) {
      return false;
    }
    int current = generation.get();
    if (resultsGeneration != current) {
      clearFocusResults();
      resultsGeneration = current;
    }
    return true;
  }

  @Nullable Boolean shouldFocus(AccessibilityNodeInfoCompat node, boolean checkChildren) {
    return (checkChildren ? shouldFocus : shouldFocusAlone).get(node);
  }

  void putShouldFocus(AccessibilityNodeInfoCompat node, boolean checkChildren, boolean result) {
    (checkChildren ? shouldFocus : shouldFocusAlone).put(node, result);
  }

  @Nullable Boolean hasFocusableAncestor(AccessibilityNodeInfoCompat node) {
    return focusableAncestor.get(node);
  }

  void putHasFocusableAncestor(AccessibilityNodeInfoCompat node, boolean result) {
    focusableAncestor.put(node, result);
  }

  /** Whether the window of {@code node} is picture-in-picture, or null if it can't be read. */
  @Nullable Boolean isPictureInPicture(AccessibilityNodeInfoCompat node) {
    return readWindow(node) ? pictureInPicture : null;
  }

  /** The bounds of the window of {@code node}, or null if it can't be read. Not to be changed. */
  @Nullable Rect windowBounds(AccessibilityNodeInfoCompat node) {
    return readWindow(node) ? windowBounds : null;
  }

  private boolean readWindow(AccessibilityNodeInfoCompat node) {
    if (windowRead) {
      return true;
    }
    @Nullable AccessibilityWindowInfo window = AccessibilityNodeInfoUtils.getWindow(node.unwrap());
    if (window == null) {
      return false;
    }
    pictureInPicture = AccessibilityWindowInfoUtils.isPictureInPicture(window);
    window.getBoundsInScreen(windowBounds);
    windowRead = true;
    return true;
  }
}
