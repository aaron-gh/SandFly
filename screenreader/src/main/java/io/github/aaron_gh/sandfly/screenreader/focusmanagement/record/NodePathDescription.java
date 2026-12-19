/*
 * Copyright (C) 2018 The Android Open Source Project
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

package io.github.aaron_gh.sandfly.screenreader.focusmanagement.record;

import static io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.NodeDescription.OUT_OF_RANGE;
import static io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.NodeDescription.UNDEFINED_INDEX;
import static io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy.SEARCH_FOCUS_FORWARD;
import static java.util.Comparator.comparingInt;

import android.graphics.Rect;
import android.os.Build;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.accessibility.AccessibilityNodeInfo;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.CollectionItemInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.WebTreeOrder.ParentHint;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.WindowNodePrefetcher;
import io.github.aaron_gh.sandfly.utils.AccessibilityNode;
import io.github.aaron_gh.sandfly.utils.ConcurrentNodeQueries;
import io.github.aaron_gh.sandfly.utils.WebInterfaceUtils;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.DiagnosticOverlayUtils;
import io.github.aaron_gh.sandfly.utils.Filter;
import io.github.aaron_gh.sandfly.utils.FocusFinder;
import io.github.aaron_gh.sandfly.utils.LogDepth;
import io.github.aaron_gh.sandfly.utils.PackageManagerUtils;
import io.github.aaron_gh.sandfly.utils.Role;
import io.github.aaron_gh.sandfly.utils.StringBuilderUtils;
import io.github.aaron_gh.sandfly.utils.compat.CompatUtils;
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy;
import io.github.aaron_gh.sandfly.utils.traversal.OrderedTraversalStrategy;
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategyUtils;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import com.google.auto.value.AutoValue;
import com.google.errorprone.annotations.FormatMethod;
import com.google.errorprone.annotations.FormatString;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.CancellationException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.Future;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

/** Describes the path from root node to a given node. */
public final class NodePathDescription {

  private static final String LOG_TAG = "NodePath";
  private static final boolean DO_LOG = false;

  private static final double MAX_DIST = Float.MAX_VALUE;

  /**
   * The most time, in milliseconds, that finding the node to refocus after a content change takes,
   * including reading the positions of the path's ancestors among their siblings.
   * Each step asks the app for a node and waits for the answer on the main thread. A page nested in
   * several web views, rebuilt by its app, answers slowly enough for an unbounded search to hold up
   * input for seconds.
   */
  static final long SEARCH_TIME_LIMIT_MS = 300;

  /** The time at which a search for the node to refocus stops asking the app for nodes. */
  static final class Deadline {
    private final long endTimeMs;
    private volatile boolean stopped = false;

    Deadline(long endTimeMs) {
      this.endTimeMs = endTimeMs;
    }

    /** Returns a deadline {@link #SEARCH_TIME_LIMIT_MS} from now. */
    static @NonNull Deadline afterSearchTimeLimit() {
      return new Deadline(SystemClock.uptimeMillis() + SEARCH_TIME_LIMIT_MS);
    }

    /** Returns a deadline that never passes. */
    static @NonNull Deadline none() {
      return new Deadline(Long.MAX_VALUE);
    }

    /** Returns whether the deadline has passed. Once it has, keeps returning true. */
    boolean shouldStop() {
      if (Thread.currentThread().isInterrupted()) stopped = true;
      if (!stopped && SystemClock.uptimeMillis() >= endTimeMs) {
        stopped = true;
        LogUtils.w(LOG_TAG, "Stopped the focus path search at its time limit");
      }
      return stopped;
    }

    /** Remaining time is also the maximum wait for any independent read. */
    long remainingMs() {
      if (Thread.currentThread().isInterrupted()) stopped = true;
      return stopped || shouldStop() ? 0 : Math.max(0, endTimeMs - SystemClock.uptimeMillis());
    }

    /** Returns whether {@link #shouldStop} has found the deadline passed. */
    boolean stopped() {
      return stopped;
    }
  }

  /** Refresh answers belong to one restoration, shared by its sibling and path phases. */
  static final class Recovery {
    final Map<AccessibilityNodeInfoCompat, AccessibilityNodeInfoCompat> confirmed = new HashMap<>();
    final Map<AccessibilityNodeInfoCompat, AccessibilityNode> refreshed = new HashMap<>();
    private final HashSet<AccessibilityNodeInfoCompat> attempted = new HashSet<>();

    void prepare(List<AccessibilityNodeInfoCompat> nodes, Deadline deadline) {
      if (nodes.isEmpty() || deadline.shouldStop()) return;
      boolean parallel = ConcurrentNodeQueries.canRead(nodes.get(0));
      List<AccessibilityNodeInfoCompat> missing = new ArrayList<>();
      for (AccessibilityNodeInfoCompat node : nodes) {
        // Without independent IPC, refresh only document/provider boundaries here. Other
        // ancestors keep their original lazy refresh in the upward search.
        boolean boundary = "rootWebArea".contentEquals(
            String.valueOf(AccessibilityNodeInfoUtils.getChromeRole(node)))
            || (Role.getRole(node) == Role.ROLE_WEB_VIEW && !WebInterfaceUtils.supportsWebActions(node));
        if (!parallel && !boundary) continue;
        if (!refreshed.containsKey(node) && attempted.add(node)) missing.add(node);
      }
      if (!parallel) {
        for (AccessibilityNodeInfoCompat node : missing) {
          if (deadline.shouldStop()) break;
          AccessibilityNodeInfoCompat copy = node.getWindowId() < 0
              ? node : AccessibilityNodeInfoCompat.obtain(node);
          AccessibilityNodeInfoCompat value = copy.refresh() ? copy : null;
          confirmed.put(node, value);
          refreshed.put(node, AccessibilityNode.takeOwnership(value));
        }
        return;
      }
      Map<AccessibilityNodeInfoCompat, AccessibilityNodeInfoCompat> answers =
          ConcurrentNodeQueries.refreshForRecovery(missing, deadline.remainingMs());
      confirmed.putAll(answers);
      // A timed-out read is unknown, not evidence that a node was removed. Nodes without an
      // answer keep the lazy refresh in the upward search, bounded by the deadline.
      for (AccessibilityNodeInfoCompat node : missing) {
        if (answers.containsKey(node)) {
          refreshed.put(node, AccessibilityNode.takeOwnership(answers.get(node)));
        }
      }
    }
  }

  static NodePathDescription empty() { return new NodePathDescription(); }

  // Node and ancestors, ordered from leaf to root
  private final ArrayList<NodeDescription> nodeDescriptions;

  ////////////////////////////////////////////////////////////////////////////////////////////////
  // Construction methods

  private NodePathDescription() {
    nodeDescriptions = new ArrayList<>();
  }

  public NodePathDescription(@NonNull NodePathDescription original) {
    this.nodeDescriptions = new ArrayList<>();
    for (@NonNull NodeDescription n : original.nodeDescriptions) {
      this.nodeDescriptions.add(new NodeDescription(n));
    }
  }

  /** Copies the recorded identities without reading the app or adding sibling context. */
  public List<AccessibilityNodeInfoCompat> getSavedAncestorNodes() {
    List<AccessibilityNodeInfoCompat> nodes = new ArrayList<>();
    for (NodeDescription description : nodeDescriptions) {
      if (description.savedNode != null) {
        nodes.add(description.savedNode.obtainCopyCompat());
      }
    }
    return nodes;
  }

  private List<AccessibilityNodeInfoCompat> getRecoveryAncestorNodes() {
    List<AccessibilityNodeInfoCompat> nodes = new ArrayList<>();
    for (NodeDescription description : nodeDescriptions) {
      if (description.savedNode != null) nodes.add(description.savedNode.getCompat());
    }
    return nodes;
  }

  /** The saved outermost Chromium document, identified without reading its current tree. */
  public @Nullable AccessibilityNodeInfoCompat getSavedChromiumDocument() {
    AccessibilityNodeInfoCompat document = null;
    for (NodeDescription description : nodeDescriptions) {
      if (description.savedNode != null) {
        AccessibilityNodeInfoCompat node = description.savedNode.obtainCopyCompat();
        if ("rootWebArea".contentEquals(
                String.valueOf(AccessibilityNodeInfoUtils.getChromeRole(node)))
            && node.getUniqueId() != null) {
          document = node;
        }
      }
    }
    return document;
  }

  public static @NonNull NodePathDescription obtain(AccessibilityNodeInfoCompat node) {
    final NodePathDescription nodePath = new NodePathDescription();
    // Each node's position is found among the children of the parent read for the path, rather
    // than reading the parent again.
    boolean readAhead = canReadAhead(node);
    List<AccessibilityNodeInfoCompat> nodes = new ArrayList<>();
    List<AccessibilityNodeInfoCompat> parents = new ArrayList<>();
    HashSet<AccessibilityNodeInfoCompat> visited = new HashSet<>();
    AccessibilityNodeInfoCompat current = node;
    while (current != null && visited.add(current)) {
      // On Android 13 and later, one request reads all the ancestors.
      AccessibilityNodeInfoCompat parent =
          readAhead && nodes.isEmpty() ? parentWithAncestors(current) : current.getParent();
      nodes.add(current);
      parents.add(parent);
      current = parent;
    }
    if (readAhead) {
      // Finding a node's position asks the app for its parent's children one at a time, unless they
      // are in Android's node cache, which a list that reports subtree changes keeps clearing. The
      // children of all the parents are read at once instead, one request per parent.
      WindowNodePrefetcher.prefetchChildren(parents);
    }
    for (int i = 0; i < nodes.size(); i++) {
      nodePath.nodeDescriptions.add(
          new NodeDescription(
              nodes.get(i), /* isPathEnd= */ i == 0, AccessibilityNode.takeOwnership(parents.get(i))));
    }
    return nodePath;
  }

  /**
   * The parent of {@code node}, read with all its ancestors in one request. A node that Android
   * didn't seal, such as one SandFly made itself, can't be asked with prefetch flags, so its parent
   * is read alone.
   */
  private static @Nullable AccessibilityNodeInfoCompat parentWithAncestors(
      AccessibilityNodeInfoCompat node) {
    try {
      return node.getParent(
          AccessibilityNodeInfoCompat.FLAG_PREFETCH_ANCESTORS
              | AccessibilityNodeInfoCompat.FLAG_PREFETCH_UNINTERRUPTIBLE);
    } catch (IllegalStateException e) {
      return node.getParent();
    }
  }

  /**
   * Whether the nodes around {@code node} can be read on other threads: on Android 13 and later,
   * and not in SandFly's own windows, whose requests are answered on the main thread.
   */
  private static boolean canReadAhead(AccessibilityNodeInfoCompat node) {
    return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
        && node.getWindowId() >= 0
        && !PackageManagerUtils.isSandFlyPackage(node.getPackageName());
  }

  /**
   * The most children of the focused node's parent that {@link #obtainWithoutSiblingContext} reads
   * to find the node's position. The siblings beside the focused node have usually been read with
   * it, so reading them asks the app for nothing.
   */
  static final int MAX_END_SIBLINGS_READ = 50;

  /**
   * Describes the path from {@code node} up to the root, like {@link #obtain}, but without the
   * ancestors' positions among their siblings and the siblings' text. Reading those asks the app
   * for every sibling of every node in the path, which in a page nested in several web views takes
   * long enough to hold up the next swipe. {@link #addSiblingContext} adds them when they are
   * needed. The position of {@code node} itself is read now, from at most {@link
   * #MAX_END_SIBLINGS_READ} children of its parent: when the path is needed, {@code node} is mostly
   * gone from the page, and could no longer be found among the children.
   */
  static @NonNull NodePathDescription obtainWithoutSiblingContext(
      AccessibilityNodeInfoCompat node) {
    return obtainWithoutSiblingContext(node, null);
  }

  static @NonNull NodePathDescription obtainWithoutSiblingContext(
      AccessibilityNodeInfoCompat node, @Nullable ParentHint hint) {
    Deadline captureDeadline = Deadline.afterSearchTimeLimit();
    AccessibilityNodeInfoCompat textNode = AccessibilityNodeInfoCompat.obtain(node);
    // Text below the focused item is independent of its parents and neighbours. Read it while
    // those are recorded, but finish both before the history entry becomes visible to consumers.
    Future<CharSequence> textRead =
        node.getChildCount() > 0 && TextUtils.isEmpty(node.getContentDescription())
            ? ConcurrentNodeQueries.readAlongsidePath(node,
                () -> NodeDescription.getText(AccessibilityNode.takeOwnership(
                    textNode), /* isPathEnd= */ true, captureDeadline))
            : null;
    final NodePathDescription nodePath = new NodePathDescription();
    HashSet<AccessibilityNodeInfoCompat> visited = new HashSet<>();
    AccessibilityNodeInfoCompat current = node;
    while (current != null && visited.size() < 64 && !captureDeadline.shouldStop() && visited.add(current)) {
      boolean isPathEnd = nodePath.nodeDescriptions.isEmpty();
      NodeDescription description =
          NodeDescription.withoutSiblingContext(current, isPathEnd && textRead == null, captureDeadline);
      // On Android 13 and later, one request reads all the ancestors, and nothing else: an ordinary
      // request also reads siblings and descendants, and can be cut short by the next request.
      AccessibilityNodeInfoCompat parent =
          captureDeadline.shouldStop() ? null : current.getParent(
              AccessibilityNodeInfoCompat.FLAG_PREFETCH_ANCESTORS
                  | AccessibilityNodeInfoCompat.FLAG_PREFETCH_UNINTERRUPTIBLE);
      if (isPathEnd && parent != null) {
        try {
          description =
              description.withSiblingContext(
                  AccessibilityNode.takeOwnership(parent),
                  /* isPathEnd= */ true,
                  MAX_END_SIBLINGS_READ, captureDeadline);
        } catch (RuntimeException e) {
          LogUtils.w(LOG_TAG, "Cannot read the siblings of the focused node: %s", e);
        }
      }
      nodePath.nodeDescriptions.add(description);
      if (hint != null && hint.needsPath(current, nodePath.nodeDescriptions.size() - 1)) {
        hint.remember(nodePath.getSavedAncestorNodes());
      }
      current = parent;
    }
    if (textRead != null) {
      CharSequence focusedText = node.getText();
      try {
        focusedText = textRead.get(captureDeadline.remainingMs(), TimeUnit.MILLISECONDS);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      } catch (ExecutionException | CancellationException | TimeoutException e) {
        LogUtils.w(LOG_TAG, "Focused-item text was not ready within the capture budget: %s", e);
      } finally {
        ConcurrentNodeQueries.cancel(textRead);
      }
      if (!nodePath.nodeDescriptions.isEmpty()) {
        nodePath.nodeDescriptions.set(0, nodePath.nodeDescriptions.get(0).withText(focusedText));
      }
    }
    return nodePath;
  }

  /**
   * Adds to this path, made by {@link #obtainWithoutSiblingContext}, each ancestor's position among
   * its siblings, found among the children that its parent in the path had when the path was made,
   * starting with the ancestor at {@code from}. The path end keeps the position read with the path.
   * The ancestors not reached by {@code deadline}, which are the ones nearest the root, are left
   * without their positions.
   *
   * @return the index of the first ancestor not read, or the path's size when all have been read
   */
  int addSiblingContext(int from, @NonNull Deadline deadline) {
    return addSiblingContext(from, deadline, new Recovery());
  }

  int addSiblingContext(int from, Deadline deadline, Recovery recovery) {
    if (deadline.shouldStop()) return from;
    recovery.prepare(getRecoveryAncestorNodes(), deadline);
    return addSiblingContext(from, deadline, recovery.confirmed);
  }

  int addSiblingContext(int from, @NonNull Deadline deadline,
      Map<AccessibilityNodeInfoCompat, AccessibilityNodeInfoCompat> refreshed) {
    int size = nodeDescriptions.size();
    int unavailable = unavailableWebPrefix(refreshed);
    for (int i = Math.max(from, 1); i < size; i++) {
      if (i < unavailable) {
        // Neither a removed host nor its virtual nodes can occur among the current children.
        // Their old child IDs cannot be read from that host, so sibling data stays undefined.
        continue;
      }
      if (deadline.shouldStop()) {
        return i;
      }
      @Nullable AccessibilityNode parent =
          (i + 1 < size) ? nodeDescriptions.get(i + 1).savedNode : null;
      AccessibilityNode saved = nodeDescriptions.get(i).savedNode;
      if ((saved != null && refreshed.containsKey(saved.getCompat())
              && refreshed.get(saved.getCompat()) == null)
          || (parent != null && refreshed.containsKey(parent.getCompat())
              && refreshed.get(parent.getCompat()) == null)) {
        // A removed ancestor cannot occur in its parent's current child list. Keep the original
        // metadata for fallback scoring without asking for every child of that obsolete path.
        continue;
      }
      NodeDescription withPosition =
          nodeDescriptions.get(i).withSiblingContext(parent, /* isPathEnd= */ false, deadline);
      if (deadline.stopped()) {
        // Text can time out after the position was found. Keep that progress instead of
        // asking for the same position again in the next slice.
        if (withPosition.rawIndexInParent != UNDEFINED_INDEX) {
          nodeDescriptions.set(i, withPosition);
          return i + 1;
        }
        return i;
      }
      nodeDescriptions.set(i, withPosition);
    }
    return size;
  }

  /** The number of nodes in the old prefix whose Chromium document or native host is gone. */
  private int unavailableWebPrefix(Map<AccessibilityNodeInfoCompat, AccessibilityNodeInfoCompat> refreshed) {
    int unavailable = 0;
    for (int i = 0; i < nodeDescriptions.size(); i++) {
      AccessibilityNode saved = nodeDescriptions.get(i).savedNode;
      if (saved != null && "rootWebArea".contentEquals(
          String.valueOf(AccessibilityNodeInfoUtils.getChromeRole(saved.getCompat())))
          && isUnavailable(saved, refreshed)) {
        // A native WebView can survive while its previous document is replaced. Virtual IDs
        // from that document cannot be found in its new children either.
        unavailable = i + 1;
      }
      if (saved != null && saved.getRole() == Role.ROLE_WEB_VIEW
          && !WebInterfaceUtils.supportsWebActions(saved.getCompat())) {
        return isUnavailable(saved, refreshed) ? i + 1 : unavailable;
      }
    }
    return unavailable;
  }

  private static boolean isUnavailable(AccessibilityNode saved,
      Map<AccessibilityNodeInfoCompat, AccessibilityNodeInfoCompat> refreshed) {
    return refreshed.containsKey(saved.getCompat()) && refreshed.get(saved.getCompat()) == null;
  }

  /** Returns the number of nodes in the path. */
  int size() {
    return nodeDescriptions.size();
  }

  /** Returns the text of the path's end node, with its descendants' text, as it was recorded. */
  @Nullable CharSequence getEndText() {
    return nodeDescriptions.isEmpty() ? null : nodeDescriptions.get(0).text;
  }

  ////////////////////////////////////////////////////////////////////////////////////////////////
  // Methods for finding a node matching an old tree-path

  /**
   * Finds node matching identity-path, or next node after, in traversal order. Returns null if the
   * search reaches {@code deadline}.
   */
  @Nullable AccessibilityNodeInfoCompat findNodeToRefocus(
      @Nullable AccessibilityNodeInfoCompat rootCompat,
      @NonNull FocusFinder focusFinder,
      @NonNull Deadline deadline) {
    return findNodeToRefocus(rootCompat, focusFinder, deadline, new Recovery());
  }

  @Nullable AccessibilityNodeInfoCompat findNodeToRefocus(
      @Nullable AccessibilityNodeInfoCompat rootCompat, @NonNull FocusFinder focusFinder,
      @NonNull Deadline deadline, @NonNull Recovery recovery) {
    if (deadline.shouldStop()) return null;
    @Nullable AccessibilityNodeInfoCompat lastFocusedNode = null;
    if (!nodeDescriptions.isEmpty() && nodeDescriptions.get(0).savedNode != null) {
      lastFocusedNode = nodeDescriptions.get(0).savedNode.obtainCopyCompat();
    }

    @Nullable AccessibilityNode root = AccessibilityNode.takeOwnership(rootCompat);
    log("findNodeToRefocus() this=%s", this);
    log("findNodeToRefocus() root=%s", root);
    if (root == null) {
      return null;
    }

    Map<AccessibilityNodeInfoCompat, AccessibilityNode> refreshed = recovery.refreshed;
    if (lastFocusedNode != null && WebInterfaceUtils.supportsWebActions(lastFocusedNode)) {
      List<AccessibilityNodeInfoCompat> saved = getRecoveryAncestorNodes();
      recovery.prepare(saved, deadline);
      int unavailable = unavailableWebPrefix(recovery.confirmed);
      int firstAvailable = unavailable;
      for (int i = 0; i < firstAvailable; i++) {
        AccessibilityNode node = nodeDescriptions.get(i).savedNode;
        if (node != null) refreshed.put(node.obtainCopyCompat(), null);
      }
    }
    @Nullable AccessibilityNode targetUp = matchAncestorUniqueId(deadline, refreshed);
    if (targetUp != null && lastFocusedNode != null) {
      AccessibilityNode current = refreshOnce(nodeDescriptions.get(0).savedNode, refreshed, deadline);
      if (current != null && AccessibilityNodeInfoUtils.shouldFocusNode(current.getCompat())) {
        return current.obtainCopyCompat();
      }
    }

    // If old node-tree still partially exists, find an existing path-ancestor, searching upward
    // from the last-focused-node.  This limits the scope of the downward tree-search needed to find
    // a node that matches the full node-path.
    if (targetUp == null) {
      targetUp = findUpward(deadline, refreshed);
    }
    if (deadline.stopped()) {
      return null;
    }

    log("findNodeToRefocus() targetUp=%s", targetUp);
    // Ensure targetUp is not null.
    if (targetUp == null) {
      targetUp = root;
    }
    // Search down from root or old-ancestor-node, finding lowest new-node that matches the
    // old-focused-node.
    @Nullable
    AccessibilityNode targetDown = findDownward(rootCompat, focusFinder, targetUp, deadline);
    log("findNodeToRefocus() targetDown=%s", targetDown);
    if (deadline.stopped()) {
      return null;
    }

    return (targetDown == null) ? targetUp.obtainCopyCompat() : targetDown.obtainCopyCompat();
  }

  private @Nullable AccessibilityNode matchAncestorUniqueId(
      @NonNull Deadline deadline,
      Map<AccessibilityNodeInfoCompat, AccessibilityNode> refreshed) {
    for (int p = 1; p < nodeDescriptions.size() - 1; ++p) {
      NodeDescription pathParent = nodeDescriptions.get(p); // Parent of pathNode
      // Only an ancestor that had a unique id can match. Few apps set one, and refreshing the other
      // ancestors would ask the app for each of them.
      @Nullable String lastUniqueId =
          (pathParent.savedNode == null) ? null : pathParent.savedNode.getUniqueId();
      if (lastUniqueId == null) {
        continue;
      }
      if (deadline.shouldStop()) {
        return null;
      }
      @Nullable AccessibilityNode parentNode = refreshOnce(pathParent.savedNode, refreshed, deadline);
      if (parentNode != null && lastUniqueId.equals(parentNode.getUniqueId())) {
        return parentNode;
      }
    }
    return null;
  }

  /** Searches ancestors for a path-node that still exists, mostly unchanged. */
  private @Nullable AccessibilityNode findUpward(
      @NonNull Deadline deadline,
      Map<AccessibilityNodeInfoCompat, AccessibilityNode> refreshed) {
    // The parent refreshed for one path-node is the next path-node up, so it is not refreshed again.
    @Nullable AccessibilityNode parentUpdatedBelow = null;
    // For each path-node, from leaf to root...
    for (int p = 0; p < nodeDescriptions.size() - 1; ++p) {
      if (deadline.shouldStop()) {
        return null;
      }
      NodeDescription pathNode = nodeDescriptions.get(p);
      NodeDescription pathParent = nodeDescriptions.get(p + 1); // Parent of pathNode
      boolean isPathEnd = (p == 0);
      log("findUpward() p=%s pathNode=%s", p, pathNode);

      // If node exists, with same content & identity... matched.
      @Nullable
      AccessibilityNode pathNodeUpdated =
          (p == 0) ? refreshOnce(pathNode.savedNode, refreshed, deadline) : parentUpdatedBelow;
      log("findUpward() p=%s pathNodeUpdated=%s", p, pathNodeUpdated);
      @Nullable AccessibilityNode parentUpdated = refreshOnce(pathParent.savedNode, refreshed, deadline);
      parentUpdatedBelow = parentUpdated;
      log("findUpward() p=%s parentUpdated=%s", p, parentUpdated);

      // Match if only 1 changed among {identity, index, content, adjacent-content}
      boolean identityMatch = identityMatches(pathNode, pathNodeUpdated);
      boolean contentMatch = contentMatches(pathNode, pathNodeUpdated, isPathEnd, deadline);
      boolean indexMatch = indexMatches(pathNode, pathNodeUpdated, parentUpdated, deadline);

      // Only run adjacentContentMatches() if necessary, for efficiency.
      @Nullable AccessibilityNode adjacentMatch = null;
      int numMatches = (identityMatch ? 1 : 0) + (indexMatch ? 1 : 0) + (contentMatch ? 1 : 0);
      if (numMatches < 3) {
        adjacentMatch =
            adjacentContentMatches(pathNode, pathParent, parentUpdated, isPathEnd, deadline);
        numMatches += (adjacentMatch == null ? 0 : 1);
      }
      log(
          "findUpward() p=%s identityMatch=%s contentMatch=%s indexMatch=%s adjacentMatch=%s",
          p, identityMatch, contentMatch, indexMatch, adjacentMatch);

      // If more than 1 changed match-type... keep looking upward for lowest matching ancestor.
      if (numMatches < 3) {
        continue;
      }

      // If ancestor matched... return ancestor.
      if (identityMatch && contentMatch && indexMatch) {
        return pathNodeUpdated;
      } else if (adjacentMatch != null) {
        return adjacentMatch;
      }
    }
    return null;
  }

  /**
   * The comparator of {@link Match}.
   *
   * <p>Priority:
   *
   * <ul>
   *   <li>Node-match data that closes to the end of the node-path.
   *   <li>Node-match data with a higher score that matches path-nodes.
   *   <li>Node-match data with a lower physical distance with path-nodes.
   * </ul>
   */
  private static final Comparator<Match> NODE_MATCH_COMPARATOR =
      comparingInt(Match::depth)
          .thenComparingDouble(Match::score)
          .thenComparing(Match::distance, Comparator.reverseOrder());

  /** Node-match data for downward pruned-tree-search for current-node that matches path-nodes. */
  @AutoValue
  abstract static class Match {
    /** Whether the node-match data should be pruned. Default is false. */
    abstract boolean prune();

    /** Whether the node-match data is at the end of path-nodes. Default is false. */
    abstract boolean isPathEnd();

    /**
     * The score of the node-match data matches path-nodes. It is the sum of adjacent-match,
     * index-match and content-match. Desfault is 0.
     */
    abstract double score();

    /** The depth that the node-match data matches the node path. Default is 0. */
    abstract int depth();

    /**
     * The distance between current-node and the path-node, using their bounds in screen
     * coordinates. Default is {@link #MAX_DIST}.
     */
    abstract double distance();

    abstract @Nullable AccessibilityNode node();

    static Builder builder() {
      return new AutoValue_NodePathDescription_Match.Builder()
          .setPrune(false)
          .setIsPathEnd(false)
          .setScore(0)
          .setDepth(0)
          .setDistance(MAX_DIST);
    }

    public boolean hasNode() {
      return (node() != null);
    }

    @Override
    public String toString() {
      return StringBuilderUtils.joinFields(
          StringBuilderUtils.optionalTag("prune", prune()),
          StringBuilderUtils.optionalTag("isPathEnd", isPathEnd()),
          StringBuilderUtils.optionalDouble("score", score(), 0),
          StringBuilderUtils.optionalInt("depth", depth(), 0),
          StringBuilderUtils.optionalDouble("distance", distance(), MAX_DIST),
          StringBuilderUtils.optionalSubObj("node", node()));
    }

    @AutoValue.Builder
    abstract static class Builder {
      abstract Builder setPrune(boolean value);

      abstract Builder setIsPathEnd(boolean value);

      abstract Builder setScore(double value);

      abstract Builder setDepth(int value);

      abstract Builder setDistance(double value);

      abstract Builder setNode(AccessibilityNode value);

      abstract Match build();
    }
  }

  /** Searches tree for current-node that matches path-nodes. */
  private @Nullable AccessibilityNode findDownward(
      @NonNull AccessibilityNodeInfoCompat root,
      @NonNull FocusFinder focusFinder,
      @NonNull AccessibilityNode startNode,
      @NonNull Deadline deadline) {

    // No identity-match is likely in downward search, because matching identity would have matched
    // upward.
    // That leaves only content/adjacent/index-matches for downward match.
    // Inner-nodes like FrameLayout may trivially match the node-path, with null-values.
    // So search down multiple tree-branches, pruning any branches that do not match at all.

    if (startNode == null) {
      return null;
    }
    int startNodeDepth = findDepth(startNode, deadline);
    if (startNodeDepth < 0 || deadline.shouldStop()) return null;
    int startNodeIndexInParent =
        NodeDescription.getRawIndexInParent(startNode, startNode.getParent(), deadline);
    log(
        "findDownward() startNodeDepth=%s startNodeIndexInParent=%s",
        startNodeDepth, startNodeIndexInParent);
    log("findDownward() startNode=%s", startNode);

    HashSet<AccessibilityNode> visited = new HashSet<>();
    @Nullable Match bestMatch =
        findDownwardMatch(
            startNode,
            startNodeIndexInParent,
            startNodeDepth,
            /* previousSiblingText= */ null,
            /* nextSiblingText= */ null,
            visited,
            deadline);
    log("findDownward() visited.size()=%d bestMatch=%s", visited.size(), bestMatch);
    if (deadline.stopped()) {
      return null;
    }
    // TODO: Refactor focus scoring system for easier maintainability.
    // If no complete-path match exists, traverse forward from matching internal-node.
    if ((bestMatch == null) || !bestMatch.hasNode() || bestMatch.node().equalTo(root)) {
      return null;
    }
    if (!bestMatch.isPathEnd()) {
      // Allow to restore focus on ViewGroup only when the node is perfectly matched.
      if (bestMatch.score() >= 3.3) { // adjacent(1.0) + identity(1.1) + content-match(1.2)
        return nextInTraversalOrder(root, focusFinder, bestMatch.node(), deadline);
      } else {
        return null;
      }
    }
    return bestMatch.node();
  }

  /**
   * Returns matching node or null. Does recursive pruned depth-first-search on node-tree. Adds
   * nodes to visited.
   */
  private @Nullable Match findDownwardMatch(
      @NonNull AccessibilityNode node,
      int childIndex,
      int depth,
      @Nullable CharSequence previousSiblingText,
      @Nullable CharSequence nextSiblingText,
      HashSet<AccessibilityNode> visited,
      @NonNull Deadline deadline) {

    log(depth, "");
    log(depth, "findDownward() depth=%d childIndex=%d node=%s", depth, childIndex, node);
    if (node == null || deadline.shouldStop()) {
      return null;
    }
    DiagnosticOverlayUtils.appendLog(DiagnosticOverlayUtils.REFOCUS_PATH, node);

    // If node already checked... quit.
    if (visited.contains(node)) {
      return null;
    } else {
      visited.add(node);
    }

    // If node does not match... prune tree-branch.
    @NonNull
    Match match = scoreMatch(node, childIndex, depth, previousSiblingText, nextSiblingText, deadline);
    log(depth, "findDownward() match=%s", match);
    if (!match.hasNode() || match.prune()) {
      return null;
    }
    // If current node is path-end... do not recurse on children.
    boolean isPathEnd = (nodeDescriptions.size() - 1 <= depth);
    if (isPathEnd) {
      return match;
    }

    // Recurse on each child.
    @Nullable CharSequence previousChildText = null;
    @Nullable CharSequence childText = OUT_OF_RANGE;
    @Nullable AccessibilityNode child = null;
    boolean isChildPathEnd = (nodeDescriptions.size() - 1 <= depth + 1);
    boolean nodeIsViewPager = false;
    if (node.getRole() == Role.ROLE_PAGER) {
      log(depth, "findDownward() node is a view pager");
      nodeIsViewPager = true;
    }
    // For each child...
    for (int nextChildIndex = 0; nextChildIndex <= node.getChildCount(); ++nextChildIndex) {
      if (deadline.shouldStop()) {
        break;
      }
      @Nullable AccessibilityNode nextChild =
          (nextChildIndex < node.getChildCount()) ? node.getChild(nextChildIndex) : null;
      @Nullable CharSequence nextChildText =
          (nextChild == null) ? OUT_OF_RANGE : NodeDescription.getText(nextChild, isChildPathEnd, deadline);

      CollectionItemInfoCompat itemInfoCompat =
          (nextChild == null) ? null : nextChild.getCollectionItemInfo();
      // When the parent node is a view pager, the child index should be replaced with item info's
      // column index.
      int realIndex =
          nodeIsViewPager
              ? (itemInfoCompat != null) ? itemInfoCompat.getColumnIndex() : nextChildIndex
              : nextChildIndex;
      if (child != null) {
        // Recursively search within child-subtree.
        @Nullable Match descendantMatch =
            findDownwardMatch(
                child,
                realIndex - 1,
                depth + 1,
                previousChildText,
                nextChildText,
                visited,
                deadline);
        // Any lower/descendant-match is better than current higher inner-node-match.
        if ((descendantMatch != null)
            && descendantMatch.hasNode()
            && (NODE_MATCH_COMPARATOR.compare(descendantMatch, match) > 0)
            && (descendantMatch.node().isVisibleToUser())) {
          match = descendantMatch;
        }
      }

      // Shift nextChild -> child -> previousChild.
      previousChildText = childText;
      childText = nextChildText;
      child = nextChild;
    }

    // Return best match found among current node and descendants.
    return match;
  }

  // Returns match-score, with node-field only set for non-pruned nodes.
  private @NonNull Match scoreMatch(
      @NonNull AccessibilityNode node,
      int index,
      int depth,
      @Nullable CharSequence previousSiblingText,
      @Nullable CharSequence nextSiblingText, Deadline deadline) {
    Match.Builder match = Match.builder().setDepth(depth);
    boolean isRoot = (depth == 0);

    // Always allow root-node, do not prune.
    if (isRoot) {
      log(depth, "scoreMatch() isRoot=%s", isRoot);
      return match.setNode(node).build();
    }

    // Prune if out of path.
    int pathIndex = nodeDescriptions.size() - depth - 1;
    if (pathIndex < 0) {
      log(depth, "scoreMatch() pathIndex=%d", pathIndex);
      return match.setPrune(true).build();
    }

    boolean isPathEnd = (pathIndex == 0);
    match.setIsPathEnd(isPathEnd);
    NodeDescription pathNode = nodeDescriptions.get(pathIndex);
    log(depth, "scoreMatch() isPathEnd=%s pathNode=%s", isPathEnd, pathNode);

    log(depth, "scoreMatch() previousSiblingText=%s", previousSiblingText);
    log(depth, "scoreMatch() nextSiblingText=%s", nextSiblingText);
    boolean adjacentMatch =
        isTextMatchingNonEmptyText(previousSiblingText, pathNode.previousSiblingText)
            || isTextMatchingNonEmptyText(nextSiblingText, pathNode.nextSiblingText);

    boolean contentMatch = contentMatches(pathNode, node, isPathEnd, deadline);
    boolean indexMatch = indexesMatch(pathNode, node, index);
    log(
        depth,
        "scoreMatch() adjacentMatch=%s contentMatch=%s indexMatch=%s",
        adjacentMatch,
        contentMatch,
        indexMatch);
    // Match-type priority:  adjacent < index < identity < content-match
    // Identity-match is not used findDownward(), because findUpward() would already have found an
    // identity-matching node, if it existed.
    double score = (contentMatch ? 1.2 : 0) + (indexMatch ? 1.1 : 0) + (adjacentMatch ? 1.0 : 0);
    log(depth, "scoreMatch() score=%s", score);
    match.setScore(score);
    // Prune ancestors without even weak match. (Match for index(1.1) or adjacent(1.0))
    if (score <= 1.1) {
      return match.setPrune(true).build();
    }

    match.setNode(node);
    if (pathNode.savedNode != null) {
      double distance = getDistanceBetweenNodes(pathNode.savedNode, node);
      match.setDistance(distance);
      log(depth, "scoreMatch() distance=%s", distance);
    }

    return match.build();
  }

  private static boolean isTextMatchingNonEmptyText(CharSequence text, CharSequence targetText) {
    if (TextUtils.isEmpty(text) || TextUtils.equals(text, OUT_OF_RANGE)) {
      return false;
    }

    return TextUtils.equals(text, targetText);
  }

  /**
   * Returns the distance between two {@link AccessibilityNode}, using their bounds in screen
   * coordinates.
   */
  private static double getDistanceBetweenNodes(AccessibilityNode node1, AccessibilityNode node2) {
    Rect rect1 = new Rect();
    node1.getBoundsInScreen(rect1);
    Rect rect2 = new Rect();
    node2.getBoundsInScreen(rect2);
    int xd = (int) Math.pow(rect2.centerX() - rect1.centerX(), 2);
    int yd = (int) Math.pow(rect2.centerY() - rect1.centerY(), 2);
    return Math.sqrt(xd + yd);
  }

  private @Nullable AccessibilityNode nextInTraversalOrder(
      @NonNull AccessibilityNodeInfoCompat root,
      @NonNull FocusFinder focusFinder,
      @NonNull AccessibilityNode node, Deadline deadline) {
    TraversalStrategy traversal = new OrderedTraversalStrategy(root, deadline::shouldStop);
    if (deadline.shouldStop()) return null;
    @Nullable AccessibilityNodeInfoCompat nodeCompat = node.obtainCopyCompat();
    final @Nullable Map<AccessibilityNodeInfoCompat, Boolean> speakingNodes =
        traversal.getSpeakingNodesCache();

    return AccessibilityNode.takeOwnership(
        TraversalStrategyUtils.searchFocus(
            traversal,
            nodeCompat,
            SEARCH_FOCUS_FORWARD,
            Filter.node(n -> !deadline.shouldStop() && AccessibilityNodeInfoUtils.shouldFocusNode(n, speakingNodes))));
  }

  private static int findDepth(AccessibilityNode node, Deadline deadline) {
    HashSet<AccessibilityNode> seen = new HashSet<>();
    int depth = -1;
    while (node != null) {
      if (deadline.shouldStop() || !seen.add(node)) return -1;
      depth++;
      node = node.getParent();
    }
    return depth;
  }

  ////////////////////////////////////////////////////////////////////////////////////////////////
  // Methods for searching children of a parent-node

  private static @Nullable AccessibilityNode findChildBetweenText(
      @Nullable CharSequence targetPrevChildText,
      @Nullable CharSequence targetNextChildText,
      @Nullable AccessibilityNode parent,
      boolean isPathEnd,
      @NonNull Deadline deadline) {
    if ((parent == null)
        || (TextUtils.isEmpty(targetPrevChildText) && TextUtils.isEmpty(targetNextChildText))) {
      return null;
    }
    return findChild(
        parent,
        isPathEnd,
        deadline,
        (child, index, previousChildText, nextChildText) ->
            TextUtils.equals(previousChildText, targetPrevChildText)
                && TextUtils.equals(nextChildText, targetNextChildText));
  }

  private interface ChildCheck {
    boolean accept(
        @NonNull AccessibilityNode child,
        int indexInParent,
        @Nullable CharSequence previousSiblingText,
        @Nullable CharSequence nextSiblingText);
  }

  private static @Nullable AccessibilityNode findChild(
      @Nullable AccessibilityNode parent,
      boolean isPathEnd,
      @NonNull Deadline deadline,
      ChildCheck target) {
    if (parent == null) {
      return null;
    }

    @Nullable CharSequence previousChildText = null;
    @Nullable CharSequence childText = OUT_OF_RANGE;
    @Nullable AccessibilityNode child = null;
    for (int c = 0; c <= parent.getChildCount(); ++c) {
      if (deadline.shouldStop()) {
        return null;
      }
      @Nullable AccessibilityNode nextChild =
          (c < parent.getChildCount()) ? parent.getChild(c) : null;
      @Nullable CharSequence nextChildText =
          (nextChild == null) ? OUT_OF_RANGE : NodeDescription.getText(nextChild, isPathEnd, deadline);
      // If previous/next-child-texts match... return child.
      if ((child != null) && target.accept(child, c - 1, previousChildText, nextChildText)) {
        // Return found-child.
        return child;
      }
      // Shift nextChild -> child -> previousChild
      previousChildText = childText;
      childText = nextChildText;
      child = nextChild;
      nextChild = null;
    }
    return null;
  }

  ////////////////////////////////////////////////////////////////////////////////////////////////
  // Methods for matching fields

  private static boolean identityMatches(
      NodeDescription node, @Nullable AccessibilityNode nodeUpdated) {
    return (nodeUpdated != null) && (node.nodeInfoHashCode == nodeUpdated.hashCode());
  }

  private static boolean contentMatches(
      NodeDescription node, @Nullable AccessibilityNode nodeUpdated, boolean isPathEnd, Deadline deadline) {
    if (nodeUpdated == null) {
      return false;
    }
    @Nullable CharSequence nodeText = NodeDescription.getText(nodeUpdated, isPathEnd, deadline);

    if (isPathEnd && TextUtils.isEmpty(node.text)) {
      return false;
    }

    if (!TextUtils.equals(node.className, nodeUpdated.getClassName())) {
      return false;
    }

    return TextUtils.equals(node.text, nodeText);
  }

  private static @Nullable AccessibilityNode adjacentContentMatches(
      NodeDescription node,
      NodeDescription parent,
      @Nullable AccessibilityNode parentUpdated,
      boolean isPathEnd,
      @NonNull Deadline deadline) {
    if (parentUpdated == null) {
      return null;
    }
    // Parent-text does not include descendant-text, because only leaves include descendant-text.
    if (!TextUtils.equals(parent.text, NodeDescription.getText(parentUpdated, isPathEnd, deadline))) {
      return null;
    }
    return findChildBetweenText(
        node.previousSiblingText, node.nextSiblingText, parentUpdated, isPathEnd, deadline);
  }

  /** Checks whether refreshed NodeDescription.node indices match updated node. */
  private static boolean indexMatches(
      @NonNull NodeDescription node,
      @Nullable AccessibilityNode nodeUpdated,
      @Nullable AccessibilityNode parentUpdated, Deadline deadline) {
    if (deadline.shouldStop()) return false;
    // Match row/column-index.
    if (node.hasCollectionIndex()) {
      return node.matchesCollectionIndices(nodeUpdated);
    }

    // Match raw-index.
    // If updated child-index is unknown... saved-path must match unknown-index.
    if ((parentUpdated == null) || (parentUpdated.getChildCount() <= node.rawIndexInParent)) {
      return (node.rawIndexInParent == UNDEFINED_INDEX);
    }
    if ((node.rawIndexInParent == UNDEFINED_INDEX) || (node.savedNode == null)) {
      return false;
    }
    @Nullable AccessibilityNode childAtIndexUpdated = parentUpdated.getChild(node.rawIndexInParent);
    return node.savedNode.equals(childAtIndexUpdated);
  }

  private static boolean indexesMatch(
      @NonNull NodeDescription pathNode,
      @NonNull AccessibilityNode searchNode,
      int searchNodeIndex) {
    boolean rawIndexMatches = (pathNode.rawIndexInParent == searchNodeIndex);
    return pathNode.hasCollectionIndex()
        ? pathNode.matchesCollectionIndices(searchNode)
        : rawIndexMatches;
  }

  /**
   * Returns true if we can find a node in path with the same hash code and identity information of
   * {@code target}.
   */
  public boolean containsNodeByHashAndIdentity(AccessibilityNodeInfoCompat target) {
    if (target == null) {
      return false;
    }
    int hashCode = target.hashCode();
    String targetUniqueId =
        (String)
            CompatUtils.invoke(
                target.unwrap(),
                /* defaultValue= */ null,
                CompatUtils.getMethod(AccessibilityNodeInfo.class, "getUniqueId"));

    // Compare from root to leaf, because root node is more immutable.
    for (NodeDescription description : nodeDescriptions) {
      if (description.savedNode != null && targetUniqueId != null) {
        AccessibilityNodeInfoCompat accessibilityNodeInfoCompat =
            description.savedNode.obtainCopyCompat();
        if (accessibilityNodeInfoCompat != null) {
          String uniQueueId =
              (String)
                  CompatUtils.invoke(
                      accessibilityNodeInfoCompat.unwrap(),
                      /* defaultValue= */ null,
                      CompatUtils.getMethod(AccessibilityNodeInfo.class, "getUniqueId"));
          if (uniQueueId != null && uniQueueId.equals(targetUniqueId)) {
            return true;
          }
        }
      }
      if ((description.nodeInfoHashCode == hashCode) && description.identityMatches(target)) {
        return true;
      }
    }

    return false;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    NodePathDescription that = (NodePathDescription) o;
    return nodeDescriptions.equals(that.nodeDescriptions);
  }

  @Override
  public int hashCode() {
    return nodeDescriptions.hashCode();
  }

  // Returns refreshed node, or null.
  private static @Nullable AccessibilityNode refreshOrNull(@Nullable AccessibilityNode node) {
    return (node != null) && node.refresh() ? node : null;
  }

  /** Both upward passes use the same answer, including a failed refresh, in this attempt. */
  private static @Nullable AccessibilityNode refreshOnce(
      @Nullable AccessibilityNode node,
      Map<AccessibilityNodeInfoCompat, AccessibilityNode> refreshed, Deadline deadline) {
    if (node == null || deadline.shouldStop()) {
      return null;
    }
    AccessibilityNodeInfoCompat key = node.obtainCopyCompat();
    if (!refreshed.containsKey(key)) {
      refreshed.put(key, refreshOrNull(node.getCompat().getWindowId() < 0
          ? node : AccessibilityNode.takeOwnership(key)));
    }
    return refreshed.get(key);
  }

  ////////////////////////////////////////////////////////////////////////////////////////////////
  // Methods for logging

  @FormatMethod
  private static void log(@FormatString String format, Object... arguments) {
    log(/* depth= */ 0, format, arguments);
  }

  @FormatMethod
  private static void log(int depth, @FormatString String format, Object... arguments) {
    if (DO_LOG) {
      LogDepth.log(LOG_TAG, depth, format, arguments);
    }
  }

  @Override
  public String toString() {
    StringBuilder text = new StringBuilder();
    text.append("NodePathDescription:[");
    for (int n = nodeDescriptions.size() - 1; 0 <= n; --n) {
      text.append("\n\t");
      text.append(n);
      text.append(": ");
      text.append(nodeDescriptions.get(n));
    }
    text.append("]");
    return text.toString();
  }
}
