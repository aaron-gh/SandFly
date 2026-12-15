/*
 * Copyright (C) 2015 The Android Open Source Project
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

package io.github.aaron_gh.sandfly.utils.traversal;

import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.utils.NodeFocusCache;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Window could have its content views hierarchy. Views in that hierarchy could be traversed one
 * after another. Every view inside that hierarchy could change its natural traverse order by
 * setting traversal before/after view. See {@link android.view.View.getTraversalBefore()}, {@link
 * android.view.View.getTraversalAfter()}.
 *
 * <p>This strategy considers changes in the traverse order according to after/before view movements
 */
@SuppressWarnings("JavadocReference")
public class OrderedTraversalStrategy implements TraversalStrategy {

  private final OrderedTraversalController controller;
  private final Map<AccessibilityNodeInfoCompat, Boolean> speakingNodesCache;

  public OrderedTraversalStrategy(@Nullable AccessibilityNodeInfoCompat rootNode) {
    this(rootNode, false, false);
  }

  /** A restoration can stop construction without publishing an incomplete order. */
  public OrderedTraversalStrategy(@Nullable AccessibilityNodeInfoCompat rootNode, BooleanSupplier shouldStop) {
    speakingNodesCache = newCache(rootNode);
    controller = new OrderedTraversalController(false);
    controller.setSpeakingNodesCache(speakingNodesCache);
    controller.initOrder(rootNode, false, shouldStop);
  }

  /** TODO: Experimental code. Remove {@code makeFabFirst} when experiment is done. */
  public OrderedTraversalStrategy(
      @Nullable AccessibilityNodeInfoCompat rootNode,
      boolean includeChildrenOfNodesWithWebActions,
      boolean makeFabFirst) {
    speakingNodesCache = newCache(rootNode);
    controller = new OrderedTraversalController(makeFabFirst);
    controller.setSpeakingNodesCache(speakingNodesCache);
    controller.initOrder(rootNode, includeChildrenOfNodesWithWebActions);
  }

  /**
   * For subclasses that work out the order in another way. Builds no order: the methods of this
   * class find nothing until a subclass overrides them.
   */
  protected OrderedTraversalStrategy() {
    speakingNodesCache = new HashMap<>();
    controller = new OrderedTraversalController(false);
    controller.setSpeakingNodesCache(speakingNodesCache);
  }

  /**
   * The cache of which nodes speak, which also keeps which nodes of the window of {@code rootNode}
   * take focus, for the order's lifetime, for the build and every search of the order.
   */
  private static Map<AccessibilityNodeInfoCompat, Boolean> newCache(
      @Nullable AccessibilityNodeInfoCompat rootNode) {
    return new NodeFocusCache(rootNode == null ? -1 : rootNode.getWindowId());
  }

  @Override
  public Map<AccessibilityNodeInfoCompat, Boolean> getSpeakingNodesCache() {
    return speakingNodesCache;
  }

  @Override
  public @Nullable AccessibilityNodeInfoCompat findFocus(
      AccessibilityNodeInfoCompat startNode, @SearchDirection int direction) {
    switch (direction) {
      case TraversalStrategy.SEARCH_FOCUS_FORWARD -> {
        return focusNext(startNode);
      }
      case TraversalStrategy.SEARCH_FOCUS_BACKWARD -> {
        return focusPrevious(startNode);
      }
      default -> {}
    }

    return null;
  }

  private @Nullable AccessibilityNodeInfoCompat focusNext(AccessibilityNodeInfoCompat node) {
    return controller.findNext(node);
  }

  private @Nullable AccessibilityNodeInfoCompat focusPrevious(AccessibilityNodeInfoCompat node) {
    return controller.findPrevious(node);
  }

  @Override
  public @Nullable AccessibilityNodeInfoCompat focusFirst(
      AccessibilityNodeInfoCompat root, @SearchDirection int direction) {
    if (direction == SEARCH_FOCUS_FORWARD) {
      return controller.findFirst(root);
    } else if (direction == SEARCH_FOCUS_BACKWARD) {
      return controller.findLast(root);
    } else {
      return null;
    }
  }

  @Override
  public @Nullable AccessibilityNodeInfoCompat focusInitial(AccessibilityNodeInfoCompat root) {
    return controller.findInitial(root);
  }

  /** Returns whether {@code node} is part of the traversal order. */
  public boolean containsNode(AccessibilityNodeInfoCompat node) {
    return controller.containsNode(node);
  }

  /**
   * Returns whether the whole order is built and {@code node} is not in it. Unlike {@link
   * #containsNode}, never builds an order that is not built yet.
   */
  public boolean isBuiltWithout(AccessibilityNodeInfoCompat node) {
    return !containsNode(node);
  }

  /**
   * Whether a node in the order lists children of which none could be read from the app, so that
   * the order is incomplete.
   */
  public boolean missesChildren() {
    return controller.missesChildren();
  }

  /**
   * Whether every node that sets its place in the order moves next to a sibling, so that the order
   * of a node's children follows from those children alone. True when no node sets its place.
   */
  public boolean movesOnlyAmongSiblings() {
    return controller.movesOnlyAmongSiblings();
  }

  /** Dumps the traversal order tree. */
  public List<AccessibilityNodeInfoCompat> dumpTree() {
    return controller.dumpTree();
  }
}
