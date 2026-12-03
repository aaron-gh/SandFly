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

import androidx.annotation.NonNull;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.LongItem;
import io.github.aaron_gh.sandfly.utils.NodeOverrides;
import io.github.aaron_gh.sandfly.utils.Role;
import io.github.aaron_gh.sandfly.utils.WebInterfaceUtils;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;
import kotlin.ranges.IntRange;
import org.checkerframework.checker.nullness.qual.Nullable;

public class OrderedTraversalController {

  private static final String TAG = "OrderedTraversalCont";

  private Map<AccessibilityNodeInfoCompat, Boolean> speakingNodesCache;
  private @Nullable WorkingTree tree;
  private final Map<AccessibilityNodeInfoCompat, WorkingTree> nodeTreeMap;
  private @Nullable AccessibilityNodeInfoCompat initialFocusNode;
  private final boolean makeFabFirst;
  private boolean missesChildren;
  private Runnable beforeNodeRead = () -> {};
  private static final class ReadStopped extends RuntimeException {
    ReadStopped() { super(null, null, false, false); }
  }
  private boolean movesOnlyAmongSiblings = true;
  private final Set<WorkingTree> movedNodes = new HashSet<>();

  /**
   * The long item that each node of one belongs to, the item itself included; see {@link LongItem}.
   * Compose sets the order of only the nodes that take focus, which would put the headings of the
   * item after all of its paragraphs. Inside the item the tree's order holds instead, and the item
   * is moved as one.
   */
  private final Map<WorkingTree, WorkingTree> longItems = new HashMap<>();

  /** What each long item comes before, where the order set by the app leaves the item. */
  private final Map<WorkingTree, WorkingTree> afterLongItem = new HashMap<>();

  /** Most nodes followed, and most ancestors looked at, to find where the order leaves an item. */
  private static final int MAX_ORDER_LINKS = 200;

  private static final int MAX_ITEM_DEPTH = 16;

  public OrderedTraversalController() {
    this(false);
  }

  public OrderedTraversalController(boolean makeFabFirst) {
    nodeTreeMap = new LinkedHashMap<>();
    this.makeFabFirst = makeFabFirst;
  }

  public void setSpeakingNodesCache(Map<AccessibilityNodeInfoCompat, Boolean> speakingNodesCache) {
    this.speakingNodesCache = speakingNodesCache;
  }

  /**
   * before start next traversal node search the controller must be initialized. The initialisation
   * step includes traversal through all accessibility nodes hierarchy to collect information about
   * traversal order of separate subtrees and moving subtries that has custom before/after traverse
   * view order
   *
   * @param compatRoot - accessibility node that serves as root node for tree hierarchy the
   *     controller works with
   * @param includeChildrenOfNodesWithWebActions whether to calculator order for nodes that support
   *     web actions. Although TalkBack uses the naviagation order specified by the nodes, Switch
   *     Access needs to know about all nodes at the time the tree is being created.
   */
  public void initOrder(
      @Nullable AccessibilityNodeInfoCompat compatRoot,
      boolean includeChildrenOfNodesWithWebActions) {
    initOrder(compatRoot, includeChildrenOfNodesWithWebActions, () -> false);
  }

  void initOrder(@Nullable AccessibilityNodeInfoCompat compatRoot,
      boolean includeChildrenOfNodesWithWebActions, BooleanSupplier shouldStop) {
    if (compatRoot == null) {
      return;
    }

    beforeNodeRead = () -> { if (shouldStop.getAsBoolean()) throw new ReadStopped(); };
    NodeCachedBoundsCalculator boundsCalculator = new NodeCachedBoundsCalculator();
    boundsCalculator.setSpeakingNodesCache(speakingNodesCache);
    boundsCalculator.setBeforeNodeRead(beforeNodeRead);
    try {
      tree =
          createWorkingTree(
              compatRoot, null, null, boundsCalculator, includeChildrenOfNodesWithWebActions);
      reorderTree(compatRoot);
    } catch (ReadStopped stopped) {
      // Never expose a partial reading order as the complete order of the window.
      tree = null;
      nodeTreeMap.clear();
      if (speakingNodesCache != null) speakingNodesCache.clear();
      movedNodes.clear();
      longItems.clear();
      afterLongItem.clear();
      initialFocusNode = null;
      missesChildren = true;
    } finally {
      beforeNodeRead = () -> {};
    }
  }

  /**
   * Creates tree that reproduces AccessibilityNodeInfoCompat tree hierarchy
   *
   * @param rootNode root node that is starting point for tree reproduction
   * @param parent parent WorkingTree node for subtree that would be returned in this method
   * @param longItem the long item that {@code rootNode} is in, if any
   * @param includeChildrenOfNodesWithWebActions whether to calculator order for nodes that support
   *     web actions. Although TalkBack uses the naviagation order specified by the nodes, Switch
   *     Access needs to know about all nodes at the time the tree is being created.
   * @return subtree that reproduces accessibility node hierarchy
   */
  private @Nullable WorkingTree createWorkingTree(
      @NonNull AccessibilityNodeInfoCompat rootNode,
      @Nullable WorkingTree parent,
      @Nullable WorkingTree longItem,
      @NonNull NodeCachedBoundsCalculator boundsCalculator,
      boolean includeChildrenOfNodesWithWebActions) {
    beforeNodeRead.run();
    if (nodeTreeMap.containsKey(rootNode)) {
      LogUtils.w(TAG, "creating node tree with looped nodes - break the loop edge");
      return null;
    }

    WorkingTree tree = new WorkingTree(rootNode, parent);
    nodeTreeMap.put(rootNode, tree);

    // When we reach a node that supports web navigation, we traverse using the web navigation
    // actions, so we should not try to determine the ordering of its descendants.
    if (!includeChildrenOfNodesWithWebActions && WebInterfaceUtils.supportsWebActions(rootNode)) {
      return tree;
    }

    if (longItem == null && LongItem.isLongItem(rootNode)) {
      longItem = tree;
    }
    if (longItem != null) {
      longItems.put(tree, longItem);
      @Nullable IntRange inView = LongItem.childrenInView(rootNode);
      if (inView != null) {
        for (int i = inView.getFirst(); i <= inView.getLast(); i++) {
          beforeNodeRead.run();
          AccessibilityNodeInfoCompat child = rootNode.getChild(i);
          if (child == null) {
            continue;
          }
          WorkingTree childSubTree =
              createWorkingTree(
                  child, tree, longItem, boundsCalculator, includeChildrenOfNodesWithWebActions);
          if (childSubTree != null) {
            tree.addChild(childSubTree);
          }
        }
        return tree;
      }
    }

    ReorderedChildrenIterator iterator =
        ReorderedChildrenIterator.createAscendingIterator(rootNode, boundsCalculator, beforeNodeRead);
    if (iterator.missedAllChildren()) {
      missesChildren = true;
    }
    while (iterator.hasNext()) {
      AccessibilityNodeInfoCompat child = iterator.next();
      WorkingTree childSubTree =
          createWorkingTree(
              child, tree, longItem, boundsCalculator, includeChildrenOfNodesWithWebActions);
      if (childSubTree != null) {
        tree.addChild(childSubTree);
      }
    }
    return tree;
  }

  /**
   * Whether a node in the order lists children of which none could be read from the app, so that
   * the order is incomplete.
   */
  public boolean missesChildren() {
    return missesChildren;
  }

  /**
   * Whether every node that sets its place in the order with traversal before or after moves next
   * to a sibling, such as an action bar before the content beside it, with no node in two such
   * moves, and no node is moved by a script or as a floating action button. True when no node sets
   * its place. Only then does the order of a node's children follow from those children alone.
   */
  public boolean movesOnlyAmongSiblings() {
    return movesOnlyAmongSiblings;
  }

  /** Notes a move of {@code movingTree} next to {@code targetTree}, before it is made. */
  private void noteMove(WorkingTree movingTree, @Nullable WorkingTree targetTree) {
    WorkingTree parent = movingTree.getParent();
    if (targetTree == null
        || targetTree == movingTree
        || parent == null
        || parent != targetTree.getParent()
        || getParentsThatAreMovedBeforeOrSameNode(movingTree) != movingTree
        || !movedNodes.add(movingTree)
        || !movedNodes.add(targetTree)) {
      movesOnlyAmongSiblings = false;
    }
  }

  /**
   * reorder previously created tree according to after/before view traversal order on separate
   * nodes
   */
  private void reorderTree(AccessibilityNodeInfoCompat compatRoot) {
    Map<WorkingTree, ScriptedMove> scriptedMoves = findScriptedMoves();
    for (WorkingTree item : new HashSet<>(longItems.values())) {
      WorkingTree next = findAfterLongItem(item);
      if (next != null) {
        afterLongItem.put(item, next);
      }
    }
    for (WorkingTree subtree : nodeTreeMap.values()) {
      beforeNodeRead.run();
      AccessibilityNodeInfoCompat node = subtree.getNode();
      if (makeFabFirst && isFab(node)) {
        movesOnlyAmongSiblings = false;
        WorkingTree targetTree = nodeTreeMap.get(compatRoot).getNext();
        moveNodeBefore(subtree, targetTree);
      }
      if (AccessibilityNodeInfoUtils.hasRequestInitialAccessibilityFocus(node)) {
        // TODO: Add test case after Roboletric in Google3 supports API 34.
        initialFocusNode = node;
      }
      ScriptedMove scriptedMove = scriptedMoves.get(subtree);
      if (scriptedMove != null) {
        movesOnlyAmongSiblings = false;
        if (scriptedMove.before) {
          moveNodeBefore(subtree, scriptedMove.target);
        } else {
          moveNodeAfter(subtree, scriptedMove.target);
        }
        continue;
      }
      if (NodeOverrides.order(node) != null) {
        movesOnlyAmongSiblings = false;
      }
      if (longItems.containsKey(subtree)) {
        WorkingTree next = afterLongItem.get(subtree);
        if (next != null) {
          noteMove(subtree, next);
          moveNodeBefore(subtree, next);
        }
        continue;
      }
      AccessibilityNodeInfoCompat beforeNode = node.getTraversalBefore();
      if (beforeNode != null) {
        WorkingTree targetTree = treeOrLongItem(beforeNode);
        noteMove(subtree, targetTree);
        moveNodeBefore(subtree, targetTree);
      } else {
        beforeNodeRead.run();
        AccessibilityNodeInfoCompat afterNode = node.getTraversalAfter();
        if (afterNode != null) {
          WorkingTree targetTree = treeOrLongItem(afterNode);
          noteMove(subtree, targetTree);
          moveNodeAfter(subtree, targetTree);
        }
      }
    }
  }

  /**
   * Returns the tree of {@code node}, or of the long item it is in. Most of a long item's nodes off
   * screen are not in the tree.
   */
  private @Nullable WorkingTree treeOrLongItem(AccessibilityNodeInfoCompat node) {
    WorkingTree found = nodeTreeMap.get(node);
    if (longItems.isEmpty()) {
      return found;
    }
    if (found == null) {
      AccessibilityNodeInfoCompat ancestor = node.getParent();
      for (int depth = 0; ancestor != null && depth < MAX_ITEM_DEPTH; depth++) {
        WorkingTree ancestorTree = nodeTreeMap.get(ancestor);
        if (ancestorTree != null) {
          return longItems.get(ancestorTree);
        }
        ancestor = ancestor.getParent();
      }
      return null;
    }
    WorkingTree item = longItems.get(found);
    return item == null ? found : item;
  }

  /** Returns what the order set by the app puts after the last node of {@code item}, if anything. */
  private @Nullable WorkingTree findAfterLongItem(WorkingTree item) {
    AccessibilityNodeInfoCompat node = item.getNode().getTraversalBefore();
    for (int links = 0; node != null && links < MAX_ORDER_LINKS; links++) {
      beforeNodeRead.run();
      if (node.equals(item.getNode())) {
        return null;
      }
      WorkingTree target = treeOrLongItem(node);
      if (target != item) {
        return target;
      }
      node = node.getTraversalBefore();
    }
    return null;
  }

  private Map<WorkingTree, ScriptedMove> findScriptedMoves() {
    Map<WorkingTree, ScriptedMove> moves = new HashMap<>();
    for (WorkingTree subtree : nodeTreeMap.values()) {
      beforeNodeRead.run();
      NodeOverrides.Order order = NodeOverrides.order(subtree.getNode());
      if (order == null) {
        continue;
      }
      WorkingTree searched = subtree;
      for (WorkingTree scope = subtree.getParent(); scope != null; scope = scope.getParent()) {
        WorkingTree target = scope.findDescendant(order, searched);
        if (target != null) {
          moves.put(subtree, new ScriptedMove(target, order.isBefore()));
          break;
        }
        searched = scope;
      }
    }
    return moves;
  }

  private static final class ScriptedMove {
    final WorkingTree target;
    final boolean before;

    ScriptedMove(WorkingTree target, boolean before) {
      this.target = target;
      this.before = before;
    }
  }

  /** Moves movingTree before targetTree. */
  private void moveNodeBefore(@Nullable WorkingTree movingTree, @Nullable WorkingTree targetTree) {
    if (movingTree == null || targetTree == null) {
      return;
    }

    if (movingTree.hasDescendant(targetTree)) {
      // no operation if move child before parent
      return;
    }

    // Find subtree to move.
    WorkingTree movingTreeRoot = getParentsThatAreMovedBeforeOrSameNode(movingTree);

    // Find destination for movingTreeRoot.
    WorkingTree parent = targetTree.getParent();
    if (movingTreeRoot.hasDescendant(targetTree)) {
      return; // Moving movingTreeRoot under itself or its own descendant would create a loop.
    }

    // Unlink moving subtree from tree.
    detachSubtreeFromItsParent(movingTreeRoot);

    // swap target node with moving node on targets node parent children list
    if (parent != null) {
      parent.swapChild(targetTree, movingTreeRoot);
    }

    movingTreeRoot.setParent(parent);

    // add target node as last child of moving node
    movingTree.addChild(targetTree);
    targetTree.setParent(movingTree);
  }

  /**
   * This method is called before moving subtree. It checks if parent of that node was moved on its
   * place because it has before property to that node. In that case parent node should be moved
   * with movingTree node.
   *
   * @return top node that should be moved with movingTree node.
   */
  private WorkingTree getParentsThatAreMovedBeforeOrSameNode(WorkingTree movingTree) {
    WorkingTree parent = movingTree.getParent();
    if (parent == null) {
      return movingTree;
    }

    if (longItems.containsKey(parent)) {
      return afterLongItem.get(parent) == movingTree
          ? getParentsThatAreMovedBeforeOrSameNode(parent)
          : movingTree;
    }

    AccessibilityNodeInfoCompat parentNode = parent.getNode();
    AccessibilityNodeInfoCompat parentNodeBefore = parentNode.getTraversalBefore();
    if (parentNodeBefore == null) {
      return movingTree;
    }

    if (parentNodeBefore.equals(movingTree.getNode())
        || (longItems.get(movingTree) == movingTree
            && treeOrLongItem(parentNodeBefore) == movingTree)) {
      return getParentsThatAreMovedBeforeOrSameNode(parent);
    }

    return movingTree;
  }

  private void detachSubtreeFromItsParent(WorkingTree subtree) {
    WorkingTree movingTreeParent = subtree.getParent();
    if (movingTreeParent != null) {
      movingTreeParent.removeChild(subtree);
    }
    subtree.setParent(null);
  }

  private void moveNodeAfter(@Nullable WorkingTree movingTree, @Nullable WorkingTree targetTree) {
    if (movingTree == null || targetTree == null) {
      return;
    }

    if (movingTree.hasDescendant(targetTree)) {
      return; // Moving movingTree under its own descendant would create a loop.
    }
    movingTree = getParentsThatAreMovedBeforeOrSameNode(movingTree);
    if (movingTree.hasDescendant(targetTree)) {
      return; // Moving movingTree under its own descendant would create a loop.
    }
    detachSubtreeFromItsParent(movingTree);
    targetTree.addChild(movingTree);
    movingTree.setParent(targetTree);
  }

  /** Returns whether {@code node} is part of the traversal order. */
  public boolean containsNode(AccessibilityNodeInfoCompat node) {
    return nodeTreeMap.containsKey(node);
  }

  public @Nullable AccessibilityNodeInfoCompat findNext(AccessibilityNodeInfoCompat node) {
    WorkingTree tree = nodeTreeMap.get(node);
    if (tree == null) {
      LogUtils.w(TAG, "findNext(), can't find WorkingTree for AccessibilityNodeInfo");
      return null;
    }

    WorkingTree nextTree = tree.getNext();
    if (nextTree != null) {
      return nextTree.getNode();
    }

    return null;
  }

  public @Nullable AccessibilityNodeInfoCompat findPrevious(AccessibilityNodeInfoCompat node) {
    WorkingTree tree = nodeTreeMap.get(node);
    if (tree == null) {
      LogUtils.w(TAG, "findPrevious(), can't find WorkingTree for AccessibilityNodeInfo");
      return null;
    }

    WorkingTree prevTree = tree.getPrevious();
    if (prevTree != null) {
      return prevTree.getNode();
    }

    return null;
  }

  /** Searches first node to be focused */
  public @Nullable AccessibilityNodeInfoCompat findFirst() {
    if (tree == null) {
      return null;
    }

    return tree.getRoot().getNode();
  }

  public @Nullable AccessibilityNodeInfoCompat findFirst(AccessibilityNodeInfoCompat rootNode) {
    if (rootNode == null) {
      return null;
    }

    WorkingTree tree = nodeTreeMap.get(rootNode);
    if (tree == null) {
      return null;
    }

    return tree.getNode();
  }

  public @Nullable AccessibilityNodeInfoCompat findInitial(AccessibilityNodeInfoCompat rootNode) {
    if (rootNode == null) {
      return null;
    }

    WorkingTree tree = nodeTreeMap.get(rootNode);
    if (tree == null) {
      return null;
    }

    if (tree.hasDescendant(nodeTreeMap.get(initialFocusNode))) {
      return initialFocusNode;
    }

    return null;
  }

  /** Searches last node to be focused */
  public @Nullable AccessibilityNodeInfoCompat findLast() {
    if (tree == null) {
      return null;
    }

    return tree.getRoot().getLastNode().getNode();
  }

  public @Nullable AccessibilityNodeInfoCompat findLast(AccessibilityNodeInfoCompat rootNode) {
    if (rootNode == null) {
      return null;
    }

    WorkingTree tree = nodeTreeMap.get(rootNode);
    if (tree == null) {
      return null;
    }

    return tree.getLastNode().getNode();
  }

  /**
   * Checks for the resource id and package name of specific apps. We do not check for calendar or
   * dialer since they both force accessibility focus and disrupt reordering for FABs.
   */
  private boolean isFab(AccessibilityNodeInfoCompat node) {
    if (Role.getRole(node) == Role.ROLE_FLOATING_ACTION_BUTTON) {
      return true;
    }
    if (node.getViewIdResourceName() == null || node.getPackageName() == null) {
      return false;
    }

    String resourceName = node.getViewIdResourceName();
    CharSequence packageName = node.getPackageName();
    // Clock and Drive
    if (resourceName.contains("fab")
        && (packageName.toString().equals("com.google.android.deskclock")
            || packageName.toString().equals("com.google.android.apps.docs"))) {
      return true;
    }
    // Calendar and Contacts
    if (resourceName.contains("floating_action_button")
        && (packageName.toString().equals("com.google.android.calendar")
            || packageName.toString().equals("com.google.android.contacts"))) {
      return true;
    }

    // Gmail
    if (resourceName.contains("compose_button")
        && packageName.toString().equals("com.google.android.gm")) {
      return true;
    }

    return false;
  }

  /** Dumps the traversal order tree. */
  protected List<AccessibilityNodeInfoCompat> dumpTree() {
    List<AccessibilityNodeInfoCompat> result = new ArrayList<>();
    AccessibilityNodeInfoCompat node = findFirst();
    while (node != null) {
      result.add(node);
      node = findNext(node);
    }
    return result;
  }
}
