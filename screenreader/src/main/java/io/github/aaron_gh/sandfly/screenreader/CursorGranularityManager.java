/*
 * Copyright (C) 2011 Google Inc.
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

package io.github.aaron_gh.sandfly.screenreader;

import static android.view.accessibility.AccessibilityNodeInfo.ACTION_SET_SELECTION;
import static io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils.FILTER_NON_FOCUSABLE_VISIBLE_NODE;
import static io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy.SEARCH_FOCUS_BACKWARD;
import static io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy.SEARCH_FOCUS_FORWARD;

import android.content.Context;
import android.os.Bundle;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.accessibility.AccessibilityEvent;
import androidx.annotation.VisibleForTesting;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat;
import io.github.aaron_gh.sandfly.screenreader.backup.SettingsProfiles;
import io.github.aaron_gh.sandfly.screenreader.compositor.CompositorUtils;
import io.github.aaron_gh.sandfly.screenreader.soundthemes.EventSounds;
import io.github.aaron_gh.sandfly.screenreader.compositor.GlobalVariables;
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.ProcessorPhoneticLetters;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.AccessibilityFocusMonitor;
import io.github.aaron_gh.sandfly.screenreader.gesture.TextCursor;
import io.github.aaron_gh.sandfly.screenreader.scripting.Scripts;
import io.github.aaron_gh.sandfly.screenreader.report.TextMoveNotes;
import io.github.aaron_gh.sandfly.utils.AccessibilityEventUtils;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.Filter;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.utils.Role;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import io.github.aaron_gh.sandfly.utils.WebInterfaceUtils;
import io.github.aaron_gh.sandfly.utils.input.CursorGranularity;
import io.github.aaron_gh.sandfly.utils.output.CopySelection;
import io.github.aaron_gh.sandfly.utils.traversal.ReorderedChildrenIterator;
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy.SearchDirection;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

/** Class to manage the navigation granularity for a given {@link AccessibilityNodeInfoCompat}. */
public class CursorGranularityManager {

  private static final String TAG = "CursorGranularityManager";

  /** Unsupported movement within a granularity */
  private static final int NOT_SUPPORTED = -1;

  /** Movement within a granularity reached the edge of possible movement */
  public static final int HIT_EDGE = 0;

  /** Movement within a granularity was successful */
  public static final int SUCCESS = 1;

  /** Movement within a granularity reached the edge of possible movement for earcon */
  public static final int PRE_HIT_EDGE = 2;

  /** Represents an increase in granularity */
  public static final int CHANGE_GRANULARITY_HIGHER = 1;

  /** Represents a decrease in granularity */
  public static final int CHANGE_GRANULARITY_LOWER = -1;

  /** The list of navigable nodes. Computed by {@link #extractNavigableNodes}. */
  private final List<AccessibilityNodeInfoCompat> navigableNodes = new ArrayList<>();

  /**
   * The list of granularities supported by the navigable nodes. Computed by {@link
   * #extractNavigableNodes}.
   */
  private final ArrayList<CursorGranularity> supportedGranularities = new ArrayList<>();

  /**
   * The top-level node within which the user is navigating. This node's navigable children are
   * represented in {@link #navigableNodes}.
   */
  private @Nullable AccessibilityNodeInfoCompat lockedNode;

  /** Web text last shown on screen before a move through it, so that it is shown once. */
  private @Nullable AccessibilityNodeInfoCompat webTextShown;

  /** The index of the current node within {@link #navigableNodes}. */
  private int currentNodeIndex;

  /** When navigation was locked to {@link #lockedNode} or last moved through it. */
  private long lockedNodeTime;

  /** Whether a move by a micro granularity succeeded in {@link #lockedNode} since it was locked. */
  private boolean movedInLockedNode;

  /** The granularity that was chosen by user (e.g. in Reading Controls). */
  private CursorGranularity savedGranularity = CursorGranularity.DEFAULT;

  /**
   * The granularity that is currently used for granularity-based navigation. In most cases, it
   * equals to {@link #savedGranularity}, but it can be different when users move focus between
   * nodes, and some nodes do not contain a previously chosen granularity (i.e. stored in {@link
   * #savedGranularity}). In that case, the default granularity is used for that node, and when
   * users move to next node that support the previously chosen granularity, it switches back to
   * that. Moreover, it can be different from {@link #savedGranularity} when users perform specified
   * granularity navigation (e.g. {@code NAVIGATE_NEXT_LINE}) that is different from what they set
   * in Reading Controls (e.g. if they set "Characters" set in Reading Controls).
   */
  private CursorGranularity currentGranularity = CursorGranularity.DEFAULT;

  /** Used on API 18+ to track when text selection mode is active. */
  private boolean selectionModeActive;

  /** Selection in text that the app keeps no selection in, while selection mode is active. */
  private final CopySelection copySelection = new CopySelection();

  private final GlobalVariables globalVariables;
  private final AccessibilityFocusMonitor accessibilityFocusMonitor;
  private final Context context;

  // Cursor cache associated with GranularityTraversal object must be cleared regularly using
  // GranularityTraversal#clearAllCursors().
  private final GranularityTraversal granularityTraversal;

  /** Speaks moves through text that the app moves through before the app makes them. */
  private final FrameworkTextMoves frameworkTextMoves;

  private Pipeline.FeedbackReturner pipeline;
  private UserInterface userInterface;

  public CursorGranularityManager(
      GlobalVariables globalVariables,
      AccessibilityFocusMonitor accessibilityFocusMonitor,
      ProcessorPhoneticLetters processorPhoneticLetters,
      Context context) {
    this.globalVariables = globalVariables;
    this.accessibilityFocusMonitor = accessibilityFocusMonitor;
    this.context = context;
    granularityTraversal =
        new GranularityTraversal(processorPhoneticLetters, copySelection, context);
    frameworkTextMoves = new FrameworkTextMoves(context);
  }

  /** Sets what speaks moves through text that the app moves through, before the app makes them. */
  public void setTextMoveSpeaker(FrameworkTextMoves.@Nullable Speaker speaker) {
    frameworkTextMoves.setSpeaker(speaker);
  }

  /** Tells whether an app's text selection or traversal event reports a move already spoken. */
  public boolean isSpokenFirst(AccessibilityEvent event) {
    if (event.getEventType() == AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED) {
      AccessibilityNodeInfoCompat source = AccessibilityEventUtils.sourceCompat(event);
      if (source != null) {
        // The app says the selection itself, so what was kept to be said here is dropped.
        granularityTraversal.cancelSelectionAnnouncement(source);
      }
    }
    return frameworkTextMoves.isSpokenFirst(event);
  }

  public void setPipelineFeedbackReturner(Pipeline.FeedbackReturner pipeline) {
    granularityTraversal.setPipelineFeedbackReturner(pipeline);
    this.pipeline = pipeline;
  }

  public void setPipelineEventReceiver(Pipeline.EventReceiver pipeline) {
    granularityTraversal.setPipelineEventReceiver(pipeline);
  }

  public void setUserInterface(UserInterface userInterface) {
    this.userInterface = userInterface;
  }

  /** Releases resources associated with this object. */
  public void shutdown() {
    copySelection.clear();
    clear();
  }

  /**
   * Whether granular navigation is locked to {@code node}, or is locked to the editing node if
   * {@code node} is on IME. If the currently requested granularity is {@link
   * CursorGranularity#DEFAULT} or is native macro granularity this will always return {@code
   * false}.
   *
   * @param node The node to check.
   * @return Whether navigation is locked to {@code node}.
   */
  public boolean isLockedToNodeOrEditingNode(AccessibilityNodeInfoCompat node) {
    if (lockedNode == null) {
      LogUtils.e(TAG, "isLockedToNodeOrEditingNode- lockedNode is null ");
      return false;
    }
    AccessibilityNodeInfoCompat editingNode =
        accessibilityFocusMonitor.getEditingNodeFromFocusedKeyboard(node);
    if (editingNode != null) {
      node = editingNode;
    }
    if (node == null) {
      LogUtils.d(TAG, "isLockedToNodeOrEditingNode- node to check  is null ");
      return false;
    }

    // If the requested granularity is default or native macro, don't report as locked.
    return currentGranularity != CursorGranularity.DEFAULT
        && lockedNode.equals(node)
        && !currentGranularity.isNativeMacroGranularity();
  }

  /**
   * @return The current navigation granularity, or {@link CursorGranularity#DEFAULT} if the
   *     currently requested granularity is invalid.
   */
  public CursorGranularity getCurrentGranularity() {
    return currentGranularity;
  }

  public CursorGranularity getSavedGranularity() {
    return savedGranularity;
  }

  /** Returns true, if the focused node supports the given granularity. */
  public boolean supportedGranularity(
      @Nullable AccessibilityNodeInfoCompat node, CursorGranularity granularity, EventId eventId) {
    // TODO Sometimes the lockedNode is null even if there is a focus. So pass a node
    // as an argument to handle this problem.

    // No supported granularity if no locked node.
    if (node == null) {
      return false;
    }
    if (supportedGranularities.isEmpty()) {
      return getSupportedGranularities(node).contains(granularity);
    }

    return supportedGranularities.contains(granularity);
  }

  /**
   * Locks navigation within the specified node, if not already locked, and sets the requested
   * granularity to both {@link #savedGranularity} and {@link #currentGranularity}. This method
   * should be used when users explicitly choose a granularity (e.g. in Reading Controls). See the
   * comments of {@link #savedGranularity} and {@link #currentGranularity} for more details.
   *
   * <p>The requested granularity is saved even when the node doesn't support it, so that moves
   * from this node go from item to item and continue at that granularity in the next item that
   * supports it, rather than at the granularity chosen before it.
   *
   * @param granularity The requested granularity.
   * @return {@code true} if successful, {@code false} otherwise.
   */
  public boolean setGranularityAt(
      AccessibilityNodeInfoCompat node, CursorGranularity granularity, EventId eventId) {
    boolean result = setCurrentGranularityAt(node, granularity, eventId);
    savedGranularity = granularity;
    return result;
  }

  /**
   * Locks navigation within the specified node, if not already locked, and sets the requested
   * granularity to only {@link #currentGranularity}. This method should not be used when users
   * explicitly choose a granularity (e.g. in Reading Controls), which is the case that requires
   * updating {@link #savedGranularity}. See their comments for more details.
   *
   * @param granularity The requested granularity.
   * @return {@code true} if successful, {@code false} otherwise.
   */
  @CanIgnoreReturnValue
  public boolean setCurrentGranularityAt(
      @Nullable AccessibilityNodeInfoCompat node, CursorGranularity granularity, EventId eventId) {
    setLockedNode(node, granularity.isMicroGranularity(), eventId);

    // If node is null, setLocked node does not populate supportedGranularities,
    // so we do it here.
    if (node == null) {
      populateMacroGranularities();
    }

    if (!supportedGranularities.contains(granularity)) {
      currentGranularity = CursorGranularity.DEFAULT;
      return false;
    }

    CursorGranularity previous = currentGranularity;
    currentGranularity = granularity;
    carryPosition(previous, eventId);
    return true;
  }

  /** Sets granularity to default, clears locked node. */
  public void setGranularityToDefault() {
    currentGranularity = CursorGranularity.DEFAULT;
    savedGranularity = CursorGranularity.DEFAULT;
    clear();
  }

  /** Populates macro granularities in {@link #supportedGranularities}. */
  private void populateMacroGranularities() {
    this.supportedGranularities.clear();
    final List<CursorGranularity> supportedGranularities = this.supportedGranularities;
    CursorGranularity.extractFromMask(0, false, null, supportedGranularities);
  }

  /**
   * Sets the current state of selection mode for navigation within text content. When enabled, the
   * manager will attempt to extend selection during navigation within a locked node.
   *
   * @param active {@code true} to activate selection mode, {@code false} to deactivate.
   */
  public void setSelectionModeActive(boolean active) {
    if (!active) {
      // Selection mode ended other than by the user ending the part, so it is not kept.
      copySelection.abandon();
    }
    if (isSelectionModeActive() != active) {
      selectionModeActive = active;
      globalVariables.setSelectionModeActive(active);
      userInterface.setSelectionMode(active);
      SettingsProfiles.onSelectionMode(active);
      if (!active) {
        // The selection that copying mode grew ends with it, so the next one starts afresh.
        granularityTraversal.clearSelectionAnchors();
      }
    }
  }

  public CopySelection getCopySelection() {
    return copySelection;
  }

  /** Says what a copying mode move selected and deselected, for a move made outside the traversal. */
  public void announceCopyChange(CharSequence selected, CharSequence deselected) {
    granularityTraversal.announceCopyChange(selected, deselected);
  }

  private List<CharSequence> navigableTexts() {
    List<CharSequence> texts = new ArrayList<>();
    for (AccessibilityNodeInfoCompat navigable : navigableNodes) {
      texts.add(GranularityTraversal.getTraversedText(navigable));
    }
    return texts;
  }

  /**
   * Selects all the text of the locked node and the nodes in it, in copying mode.
   *
   * @return the text selected, which is empty if the node is not locked or has no text.
   */
  public CharSequence selectAllForCopy(AccessibilityNodeInfoCompat node) {
    if (lockedNode == null || !lockedNode.equals(node)) {
      return "";
    }
    return copySelection.selectAll(navigableNodes, navigableTexts());
  }

  /**
   * Returns the cursor that SandFly keeps in the text of the item within {@code node} last moved
   * through by character, word, sentence or paragraph, or null when navigation was not locked to
   * {@code node}, nothing was moved through, or the app keeps the cursor of that text.
   */
  public @Nullable TextCursor ownTextCursor(@Nullable AccessibilityNodeInfoCompat node) {
    if (node == null
        || lockedNode == null
        || !lockedNode.equals(node)
        || navigableNodes.isEmpty()) {
      return null;
    }
    AccessibilityNodeInfoCompat current =
        navigableNodes.get(Math.max(0, Math.min(currentNodeIndex, navigableNodes.size() - 1)));
    if (currentGranularity != CursorGranularity.SENTENCE
        && !granularityTraversal.handles(current)) {
      return null;
    }
    int cursor = granularityTraversal.getCursorPosition(current);
    CharSequence text = GranularityTraversal.getTraversedText(current);
    if (cursor < 0 || TextUtils.isEmpty(text) || cursor > text.length()) {
      return null;
    }
    return new TextCursor(text, cursor);
  }

  /**
   * @return {@code true} if selection mode is active.
   */
  public boolean isSelectionModeActive() {
    return selectionModeActive;
  }

  /**
   * Locks navigation within the specified node, if not already locked, and adjusts the current
   * granularity in the specified direction.
   *
   * @param direction The direction to adjust granularity. One of {@link
   *     CursorGranularityManager#CHANGE_GRANULARITY_HIGHER} or {@link
   *     CursorGranularityManager#CHANGE_GRANULARITY_LOWER}
   * @return {@code true} if the granularity changed.
   */
  public boolean adjustGranularityAt(
      AccessibilityNodeInfoCompat node, int direction, EventId eventId) {
    // The Next/Previous granularity is unclear before populating the granularity support list, so
    // consider it a micro granularity at first to avoid skipping the necessary step(clear the
    // selection).
    setLockedNode(node, true, eventId);

    // If node is null, setLocked node does not populate supportedGranularities,
    // so we do it here.
    if (node == null) {
      populateMacroGranularities();
    }

    int currentIndex = supportedGranularities.indexOf(currentGranularity);
    int nextIndex =
        nextGranularityIndex(supportedGranularities, currentIndex, direction, sentencesOffered());

    CursorGranularity previous = currentGranularity;
    currentGranularity = supportedGranularities.get(nextIndex);
    savedGranularity = currentGranularity;
    carryPosition(previous, eventId);
    return nextIndex != currentIndex;
  }

  /**
   * Moves on from the same place in the text when the granularity changes between sentences and
   * another text granularity. Android moves through a text view's characters, words, lines and
   * paragraphs from its own cursor, and sentences are moved through from a position kept here, so
   * without this the next move starts from the beginning of the text. A browser keeps its own
   * position in web text that isn't editable, which a selection doesn't move: SandFly moves through
   * that text from the sentence's place at every granularity from then on, as after Start of text,
   * and sentences start where the browser's last move ended (report 949).
   */
  private void carryPosition(@Nullable CursorGranularity previous, EventId eventId) {
    CursorGranularity next = currentGranularity;
    if (previous == null
        || next == null
        || previous == next
        || !previous.isMicroGranularity()
        || !next.isMicroGranularity()
        || (previous != CursorGranularity.SENTENCE && next != CursorGranularity.SENTENCE)
        || currentNodeIndex < 0
        || currentNodeIndex >= navigableNodes.size()) {
      return;
    }
    AccessibilityNodeInfoCompat node = navigableNodes.get(currentNodeIndex);
    // Text SandFly moves through, web text included, keeps one position for every granularity, and
    // a focused edit text moves by sentence from the field's cursor.
    if (granularityTraversal.handles(node)
        || (Role.getRole(node) == Role.ROLE_EDIT_TEXT && node.isFocused())) {
      return;
    }
    boolean webText = WebInterfaceUtils.isWebContainer(node) && !node.isEditable();
    if (previous == CursorGranularity.SENTENCE) {
      int position = granularityTraversal.getCursorPosition(node);
      if (position < 0) {
        return;
      }
      if (webText && granularityTraversal.moveCursorTo(node, position)) {
        LogUtils.d(TAG, "Web text moved through by SandFly from the sentence's place %d", position);
        return;
      }
      Bundle arguments = new Bundle();
      arguments.putInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_START_INT, position);
      arguments.putInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_END_INT, position);
      pipeline.returnFeedback(
          eventId, Feedback.nodeAction(node, ACTION_SET_SELECTION, arguments));
      frameworkTextMoves.onCursorSet(node);
    } else {
      // Web text that isn't editable has no selection; the browser's position is where its last
      // move ended.
      int selection = node.refresh() ? node.getTextSelectionEnd() : -1;
      int moved = frameworkTextMoves.position(node);
      int position = (webText && moved >= 0) || selection < 0 ? moved : selection;
      if (position >= 0) {
        granularityTraversal.restoreSentencePosition(node, position);
      }
    }
  }

  /** Whether Sentences is turned on in Reading controls and usable in the current mode. */
  private boolean sentencesOffered() {
    return !isSelectionModeActive()
        && SharedPreferencesUtils.getBooleanPref(
            SharedPreferencesUtils.getSharedPreferences(context),
            context.getResources(),
            R.string.pref_selector_granularity_sentences_key,
            R.bool.pref_selector_granularity_sentences_default);
  }

  /**
   * Returns the index in {@code granularities} after {@code currentIndex} in {@code direction},
   * wrapping around and leaving out {@link CursorGranularity#SENTENCE} unless {@code
   * sentencesOffered}. The list always has {@link CursorGranularity#DEFAULT}, so the search ends.
   */
  @VisibleForTesting
  static int nextGranularityIndex(
      List<CursorGranularity> granularities,
      int currentIndex,
      int direction,
      boolean sentencesOffered) {
    final int count = granularities.size();
    int nextIndex = currentIndex;
    do {
      // Granularity adjustments always wrap around.
      nextIndex = (nextIndex + direction) % count;
      if (nextIndex < 0) {
        nextIndex = count - 1;
      }
    } while (granularities.get(nextIndex) == CursorGranularity.SENTENCE && !sentencesOffered);
    return nextIndex;
  }

  /**
   * Clears the currently locked node and associated state variables. Resets the requested
   * granularity. Most often called by setLockedNode().
   */
  private void clear() {
    LogUtils.v(TAG, "Clearing the currently locked node and associated state variables");
    currentNodeIndex = 0;
    movedInLockedNode = false;
    supportedGranularities.clear();
    navigableNodes.clear();
    granularityTraversal.clearAllCursors();
    frameworkTextMoves.clear();
    lockedNode = null;
    webTextShown = null;

    // Copying mode goes on from item to item.
    if (!copySelection.isActive()) {
      setSelectionModeActive(false);
    }
  }

  /** Restarts intra-node-navigation on a new node. */
  public void followTo(
      @Nullable AccessibilityNodeInfoCompat node,
      @Nullable CursorGranularity granularity,
      @SearchDirection int direction,
      EventId eventId) {
    // If focused-node is different from locked-node, lock the newly focused-node (updating the
    // available granularities and resetting the granular position to the start of the node).
    if ((node != null) && (lockedNode != null) && !lockedNode.equals(node)) {
      // If the given granularity is null, use the saved granularity, which is set by users.
      CursorGranularity requestedGranularity = granularity == null ? savedGranularity : granularity;
      clear();
      setCurrentGranularityAt(node, requestedGranularity, eventId);
    }

    int result;
    // Try to automatically perform micro-granularity movement.
    if (direction == SEARCH_FOCUS_FORWARD) {
      result =
          navigateInternal(
              AccessibilityNodeInfoCompat.ACTION_NEXT_AT_MOVEMENT_GRANULARITY,
              eventId,
              /* isEditing= */ false);
    } else if (direction == SEARCH_FOCUS_BACKWARD) {
      startFromLastNode();
      result =
          navigateInternal(
              AccessibilityNodeInfoCompat.ACTION_PREVIOUS_AT_MOVEMENT_GRANULARITY,
              eventId,
              /* isEditing= */ false);
    } else {
      return;
    }
    if (result == SUCCESS) {
      movedInLockedNode = true;
    }
  }

  public void startFromLastNode() {
    currentNodeIndex = navigableNodes.size() - 1;
  }

  /**
   * Attempt to navigate within the currently locked node at the current granularity. One of the
   * following methods should be called to set the current granularity before this method:
   *
   * <ul>
   *   <li>{@link #setGranularityAt}
   *   <li>{@link #setCurrentGranularityAt}
   *   <li>{@link #adjustGranularityAt}
   * </ul>
   *
   * @return The result of navigation, which is always {@link #NOT_SUPPORTED} if there is no locked
   *     node or if the requested granularity is {@link CursorGranularity#DEFAULT}.
   */
  public int navigate(int action, EventId eventId) {
    return navigate(action, eventId, /* focus= */ null);
  }

  /**
   * Same as {@link #navigate(int, EventId)}, with {@code focus}, the accessibility focus read from
   * the app for this move, whose text and cursor are current.
   */
  public int navigate(int action, EventId eventId, @Nullable AccessibilityNodeInfoCompat focus) {
    return navigate(action, eventId, focus, /* stopAtTextEdge= */ false);
  }

  /**
   * Same as {@link #navigate(int, EventId, AccessibilityNodeInfoCompat)}. With {@code
   * stopAtTextEdge}, a move past the start or end of the text returns {@link #HIT_EDGE} every time,
   * as in a text field being edited, once a move succeeded in the locked node. Text that no move
   * went through goes on to the next or previous node as without it.
   */
  public int navigate(
      int action,
      EventId eventId,
      @Nullable AccessibilityNodeInfoCompat focus,
      boolean stopAtTextEdge) {
    boolean isEditing =
        (lockedNode != null)
            && (lockedNode.isEditable() || (Role.getRole(lockedNode) == Role.ROLE_EDIT_TEXT))
            && lockedNode.isFocused();
    int result = navigateInternal(action, eventId, isEditing, stopAtTextEdge, focus);
    if (result == SUCCESS) {
      movedInLockedNode = true;
    }
    if (result == SUCCESS && currentGranularity != null) {
      // A sound the theme gives to moving by the unit plays in place of the insertion point sound.
      int moveSound = EventSounds.moveSound(currentGranularity);
      if (moveSound != 0) {
        pipeline.returnFeedback(eventId, Feedback.sound(moveSound));
      } else if (isEditing && !currentGranularity.supportsWebGranularity()) {
        pipeline.returnFeedback(eventId, Feedback.sound(R.raw.insertion_point_moved));
      }
    }
    return result;
  }

  private int navigateInternal(int action, EventId eventId, boolean isEditing) {
    return navigateInternal(
        action, eventId, isEditing, /* stopAtTextEdge= */ false, /* focus= */ null);
  }

  private int navigateInternal(
      int action,
      EventId eventId,
      boolean isEditing,
      boolean stopAtTextEdge,
      @Nullable AccessibilityNodeInfoCompat focus) {
    LogUtils.d(TAG, "Navigate with action: " + AccessibilityNodeInfoUtils.actionToString(action));
    if (lockedNode == null) {
      return NOT_SUPPORTED;
    }
    lockedNodeTime = SystemClock.uptimeMillis();

    final CursorGranularity requestedGranularity = currentGranularity;
    if ((requestedGranularity == null) || (requestedGranularity == CursorGranularity.DEFAULT)) {
      return NOT_SUPPORTED;
    }

    // Web granularities move by targets, through the browse buffer, never here.
    if (requestedGranularity.supportsWebGranularity()) {
      return NOT_SUPPORTED;
    }

    if (requestedGranularity == CursorGranularity.PARAGRAPH
        && isSelectionModeActive()
        && copySelection.isActive()
        && WebInterfaceUtils.isWebContainer(lockedNode)) {
      return selectWebParagraph(action);
    }

    final Bundle arguments = new Bundle();
    final int count = navigableNodes.size();
    final int increment;
    boolean forward = false;

    switch (action) {
      case AccessibilityNodeInfoCompat.ACTION_NEXT_AT_MOVEMENT_GRANULARITY -> {
        increment = 1;
        forward = true;
        if (currentNodeIndex < 0) {
          currentNodeIndex++;
        }
      }
      case AccessibilityNodeInfoCompat.ACTION_PREVIOUS_AT_MOVEMENT_GRANULARITY -> {
        increment = -1;
        if (currentNodeIndex >= count) {
          currentNodeIndex--;
        }
      }
      default -> {
        return NOT_SUPPORTED;
      }
    }

    boolean stopsAtEdge = stopAtTextEdge && movedInLockedNode;
    if (stopsAtEdge) {
      // A move that went past the edge without stopping, such as with a reading control, left the
      // index outside the text.
      currentNodeIndex = Math.max(-1, Math.min(count, currentNodeIndex));
    }

    if (count == 0) {
      TextMoveNotes.noteMove(
          requestedGranularity.name(), forward, lockedNode, -1, 0, "nobody, no text items", false);
    }

    // increase coverage to check edge and play earcon.
    while ((currentNodeIndex >= -1) && (currentNodeIndex <= count)) {
      // The range a move over text the app moves through went over, when SandFly made it.
      int[] range = null;
      if (currentNodeIndex == -1 || currentNodeIndex == count) {
        if (isEditing || stopsAtEdge) {
          // REFERTO: For editbox, to reach this point, it could be the
          // granularity movement which is not supported by the framework. We need to restore the
          // node index here, so that when user change granularity, it can operate properly.
          currentNodeIndex -= increment;
          return HIT_EDGE;
        } else {
          currentNodeIndex += increment;
          return PRE_HIT_EDGE;
        }
      }

      if (isSelectionModeActive()) {
        arguments.putBoolean(
            AccessibilityNodeInfoCompat.ACTION_ARGUMENT_EXTEND_SELECTION_BOOLEAN, true);
      }

      arguments.putInt(
          AccessibilityNodeInfoCompat.ACTION_ARGUMENT_MOVEMENT_GRANULARITY_INT,
          requestedGranularity.value);

      final AccessibilityNodeInfoCompat currentNode = navigableNodes.get(currentNodeIndex);

      if (requestedGranularity == CursorGranularity.SENTENCE) {
        boolean moved =
            granularityTraversal.traverseAtSentenceGranularity(currentNode, forward, eventId);
        noteMove(requestedGranularity, forward, currentNode, count, "SandFly", moved);
        if (moved) {
          return SUCCESS;
        }
      } else if (granularityTraversal.handles(currentNode)
          || granularityTraversal.handlesWordTheAppCannotMove(currentNode, requestedGranularity)) {
        boolean moved =
            granularityTraversal.traverseAtGranularity(
                currentNode, requestedGranularity.value, forward, eventId);
        noteMove(requestedGranularity, forward, currentNode, count, "SandFly", moved);
        if (moved) {
          return SUCCESS;
        }
      } else if (requestedGranularity.value == AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_LINE
          && GranularityTraversal.shouldHandleLineGranularityTraversalInSandFly(
              currentNode, forward)) {
        boolean moved =
            granularityTraversal.traverseAtLineGranularity(currentNode, forward, eventId);
        noteMove(requestedGranularity, forward, currentNode, count, "SandFly's cursor", moved);
        if (moved) {
          return SUCCESS;
        }
      } else if (requestedGranularity == CursorGranularity.WORD
          && !isSelectionModeActive()
          && granularityTraversal.traverseEmojiWordInFrameworkText(currentNode, forward, eventId)) {
        frameworkTextMoves.onCursorSet(currentNode);
        noteMove(requestedGranularity, forward, currentNode, count, "SandFly over an emoji", true);
        return SUCCESS;
      } else if (requestedGranularity == CursorGranularity.WORD
          && (range =
                  granularityTraversal.traverseWordInFrameworkText(
                      currentNode, forward, isSelectionModeActive(), eventId))
              != null) {
        if (!isSelectionModeActive()) {
          // In copying mode the app's event for the move is what says the selection grew, so it is
          // left to be spoken.
          frameworkTextMoves.onCursorMovedSpoken(
              currentNode, forward, CursorGranularity.WORD.value, range[0], range[1]);
        }
        noteMove(requestedGranularity, forward, currentNode, count, "SandFly over a word", true);
        return SUCCESS;
      } else if (requestedGranularity == CursorGranularity.CHARACTER
          && (range =
                  granularityTraversal.traverseCharacterInFrameworkText(
                      currentNode, forward, isSelectionModeActive(), eventId))
              != null) {
        if (!isSelectionModeActive()) {
          frameworkTextMoves.onCursorMovedSpoken(
              currentNode, forward, CursorGranularity.CHARACTER.value, range[0], range[1]);
        }
        noteMove(
            requestedGranularity, forward, currentNode, count, "SandFly inside a letter", true);
        return SUCCESS;
      } else {
        showWebTextOnScreen(currentNode, eventId);
        FrameworkTextMoves.@Nullable Move spoken =
            frameworkTextMoves.speakFirst(
                currentNode,
                focus,
                requestedGranularity.value,
                forward,
                isSelectionModeActive(),
                eventId);
        // Text the app moves through extends its own selection in copying mode, and says nothing
        // for a selection it grew towards the start, so what the move selected is read back here.
        int @Nullable [] selectionBefore =
            isSelectionModeActive() && granularityTraversal.movesThroughTextItself(currentNode)
                ? selectionIn(currentNode)
                : null;
        boolean moved =
            pipeline.returnFeedback(eventId, Feedback.nodeAction(currentNode, action, arguments));
        frameworkTextMoves.onMoveDone(currentNode, spoken, moved);
        if (moved && selectionBefore != null) {
          granularityTraversal.announceAppMove(currentNode, selectionBefore[0], selectionBefore[1]);
        }
        String declined =
            requestedGranularity == CursorGranularity.CHARACTER
                ? granularityTraversal.characterMoveDeclined()
                : "";
        noteMove(
            requestedGranularity,
            forward,
            currentNode,
            count,
            (spoken == null)
                ? (declined.isEmpty() ? "the app" : "the app, " + declined)
                : "the app, said first by SandFly",
            moved);
        if (moved) {
          LogUtils.d(TAG, "Granularity traversal handled by framework");
          return SUCCESS;
        }
        if (WebInterfaceUtils.isWebContainer(currentNode)) {
          logWebMoveFailed(currentNode, requestedGranularity);
        }
      }

      LogUtils.v(
          TAG, "Failed to move with granularity %s, trying next node", requestedGranularity.name());

      // If movement failed, advance to the next node and try again.
      currentNodeIndex += increment;
    }

    // Microgranularity traversal can't navigate out of a focused editable node. For non-editable
    // nodes, allow traversal out of the focused node.
    return isEditing ? HIT_EDGE : NOT_SUPPORTED;
  }

  /** Notes a move through {@code node}, the current navigable node, for problem reports. */
  private void noteMove(
      CursorGranularity granularity,
      boolean forward,
      AccessibilityNodeInfoCompat node,
      int count,
      String mover,
      boolean moved) {
    TextMoveNotes.noteMove(granularity.name(), forward, node, currentNodeIndex, count, mover, moved);
  }

  /**
   * Scrolls web text that the browser moves through onto the screen, before the first move through
   * it, when it is wholly or partly outside the page's viewport. Text taller than the viewport is
   * always partly outside, so later moves leave the page where it is. (#621)
   */
  private void showWebTextOnScreen(AccessibilityNodeInfoCompat node, EventId eventId) {
    if (!node.equals(webTextShown)
        && WebInterfaceUtils.isWebContainer(node)
        && WebInterfaceUtils.isOutsideWebViewport(node)) {
      webTextShown = node;
      boolean shown =
          pipeline.returnFeedback(
              eventId,
              Feedback.nodeAction(node, AccessibilityActionCompat.ACTION_SHOW_ON_SCREEN.getId()));
      LogUtils.i(TAG, "Web text outside the viewport, shown on screen: %s", shown);
    }
  }

  /**
   * Logs the state of web text the browser did not move through. The browser moves only through
   * the node it holds accessibility focus on, and only within that node's text.
   */
  private static void logWebMoveFailed(
      AccessibilityNodeInfoCompat node, CursorGranularity granularity) {
    boolean refreshed = node.refresh();
    CharSequence text = node.getText();
    LogUtils.i(
        TAG,
        "Browser did not move by %s: refreshed=%s focused=%s outsideViewport=%s"
            + " granularities=%d textLength=%d node=%s",
        granularity.name(),
        refreshed,
        node.isAccessibilityFocused(),
        WebInterfaceUtils.isOutsideWebViewport(node),
        node.getMovementGranularities(),
        (text == null) ? -1 : text.length(),
        node);
  }

  /**
   * Selects the focused paragraph of web content, or deselects it moving back. Web content moves
   * focus to the next block for a paragraph and ignores extending the selection, so copying mode
   * selects the whole item. Moving on from a selected paragraph goes to the next item.
   */
  private int selectWebParagraph(int action) {
    List<CharSequence> texts = navigableTexts();
    boolean selected = copySelection.isAllSelected(navigableNodes, texts);
    CharSequence changed;
    if (action == AccessibilityNodeInfoCompat.ACTION_NEXT_AT_MOVEMENT_GRANULARITY) {
      if (selected) {
        return NOT_SUPPORTED;
      }
      changed = copySelection.selectAll(navigableNodes, texts);
      if (changed.length() == 0) {
        return NOT_SUPPORTED;
      }
      granularityTraversal.announceCopyChange(changed, "");
      return SUCCESS;
    }
    if (!selected) {
      return NOT_SUPPORTED;
    }
    changed = copySelection.deselectAll(navigableNodes);
    if (changed.length() == 0) {
      return NOT_SUPPORTED;
    }
    granularityTraversal.announceCopyChange("", changed);
    return SUCCESS;
  }

  /**
   * Manages the currently locked node, clearing properties and loading navigable children if
   * necessary.
   *
   * @param node The node the user wishes to navigate within.
   * @param isMicroGranularity The target granularity is micro or not.
   */
  private void setLockedNode(
      AccessibilityNodeInfoCompat node, boolean isMicroGranularity, EventId eventId) {
    // If the node is on IME and there is an editing node on the active window. Instead of locking
    // the node, TalkBack will lock the editing node to ensure cursor granularities work on the
    // cursor position.
    AccessibilityNodeInfoCompat editingNode =
        accessibilityFocusMonitor.getEditingNodeFromFocusedKeyboard(node);
    if (editingNode != null) {
      node = editingNode;
    }
    if (!isSelectionModeActive()) {
      forgetPositionIfFocusLeft();
    }
    // Clear current state if text has changed even with the same node. Supported granularities
    // can be changed.
    if ((lockedNode != null)
        && (!lockedNode.equals(node)
            || !TextUtils.equals(
                AccessibilityNodeInfoUtils.getText(lockedNode),
                AccessibilityNodeInfoUtils.getText(node)))) {
      // On text the framework moves through, nothing else holds the place of a sentence move.
      int sentencePosition =
          currentGranularity == CursorGranularity.SENTENCE && lockedNode.equals(node)
              ? granularityTraversal.getCursorPosition(lockedNode)
              : -1;
      clear();
      if (sentencePosition >= 0) {
        granularityTraversal.restoreSentencePosition(node, sentencePosition);
      }
    }

    if (lockedNode == null && node != null) {
      lockedNode = node;
      lockedNodeTime = SystemClock.uptimeMillis();

      // Copying mode goes on from item to item, but not into text the app keeps the selection in.
      if (copySelection.isActive() && !selectsForCopy(node)) {
        copySelection.end();
        setSelectionModeActive(false);
      }

      boolean selectionCleared = shouldClearSelection(lockedNode, isMicroGranularity);
      if (selectionCleared) {
        // Always reset selection for the locked node, and reset selection for its non-focusable
        // child nodes before locking navigation to the locked node.
        resetNavigableNodesSelection(lockedNode, eventId, pipeline);
      }

      // Extract the navigable nodes and supported granularities.
      final int supportedMask = extractNavigableNodes(lockedNode, navigableNodes, new HashSet<>());
      if (selectionCleared) {
        frameworkTextMoves.onSelectionCleared(navigableNodes);
      }
      final boolean hasWebContent = WebInterfaceUtils.hasNavigableWebContent(lockedNode);

      String[] supportedHtmlElements = WebInterfaceUtils.getSupportedHtmlElements(lockedNode);

      CursorGranularity.extractFromMask(
          supportedMask, hasWebContent, supportedHtmlElements, supportedGranularities);
      LogUtils.d(
          TAG,
          "setLockedNode: lockedNode=%s, supportedGranularities=%s",
          lockedNode,
          supportedGranularities);
    } else {
      LogUtils.d(
          TAG, "setLockedNode - reuse lock node or the lock node is null, lockNode=%s", lockedNode);
    }
  }

  /**
   * Unlocks navigation from the locked node if SandFly focus has been on another node since the
   * last move, so that the next move starts at the beginning of the text again. A text field being
   * edited keeps its cursor.
   */
  public void forgetPositionIfFocusLeft() {
    if (lockedNode != null
        && !(AccessibilityNodeInfoUtils.isEditField(lockedNode) && lockedNode.isFocused())
        && accessibilityFocusMonitor.hasFocusedOther(lockedNode, lockedNodeTime)) {
      clear();
    }
  }

  /**
   * Whether text selected by moving through {@code node} is kept here, to copy it: the app keeps no
   * selection in it, or it is a text field that isn't being edited, where moves don't select.
   */
  public static boolean selectsForCopy(@Nullable AccessibilityNodeInfoCompat node) {
    return node != null
        && !node.isPassword()
        && (!AccessibilityNodeInfoUtils.keepsAppSelection(node)
            || GranularityTraversal.shouldHandleGranularityTraversalInSandFly(node));
  }

  /**
   * Moves to the start or end of the text of {@code node}, selecting the text passed over in
   * selection mode.
   *
   * @return {@code false} if {@code node} has no text to move through.
   */
  public boolean moveToTextEdge(AccessibilityNodeInfoCompat node, boolean end, EventId eventId) {
    if (!setCurrentGranularityAt(node, CursorGranularity.CHARACTER, eventId)
        || navigableNodes.isEmpty()) {
      return false;
    }
    int last = navigableNodes.size() - 1;
    int from = Math.max(0, Math.min(currentNodeIndex, last));
    if (isSelectionModeActive() && copySelection.isActive()) {
      selectToTextEdge(from, end);
    }
    for (int i = 0; i <= last; i++) {
      AccessibilityNodeInfoCompat item = navigableNodes.get(i);
      CharSequence text = GranularityTraversal.getTraversedText(item);
      int position = end && text != null ? text.length() : 0;
      if (granularityTraversal.moveCursorTo(item, position)) {
        continue;
      }
      int anchor = position;
      if (isSelectionModeActive() && !copySelection.isActive() && item.refresh()) {
        anchor = Math.max(0, item.getTextSelectionStart());
      }
      Bundle arguments = new Bundle();
      arguments.putInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_START_INT, anchor);
      arguments.putInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_END_INT, position);
      boolean moved =
          pipeline.returnFeedback(
              eventId, Feedback.nodeAction(item, ACTION_SET_SELECTION, arguments));
      LogUtils.d(TAG, "Move to the text's edge: position=%d moved=%s", position, moved);
      frameworkTextMoves.onCursorSet(item);
    }
    currentNodeIndex = end ? last : 0;
    lockedNodeTime = SystemClock.uptimeMillis();
    return true;
  }

  /** Selects the text between the cursor, in the item at {@code from}, and the text's edge. */
  private void selectToTextEdge(int from, boolean end) {
    CharSequence selected = "";
    CharSequence deselected = "";
    for (int i = from; i >= 0 && i < navigableNodes.size(); i += end ? 1 : -1) {
      AccessibilityNodeInfoCompat item = navigableNodes.get(i);
      CharSequence text = GranularityTraversal.getTraversedText(item);
      if (TextUtils.isEmpty(text)) {
        continue;
      }
      int cursor = i == from ? cursorIn(item) : -1;
      if (cursor < 0 || cursor > text.length()) {
        // Nothing was moved through in this item.
        cursor = i == from || end ? 0 : text.length();
      }
      int edge = end ? text.length() : 0;
      CopySelection.Change change =
          cursor == edge
              ? null
              : copySelection.move(
                  item, text, Math.min(cursor, edge), Math.max(cursor, edge), end);
      if (change != null) {
        selected = CompositorUtils.joinCharSequences(selected, change.selected);
        deselected = CompositorUtils.joinCharSequences(deselected, change.deselected);
      }
    }
    if (!TextUtils.isEmpty(selected) || !TextUtils.isEmpty(deselected)) {
      granularityTraversal.announceCopyChange(selected, deselected);
    }
  }

  /** The selection in {@code item}, as start then end, or null when it has none. */
  private static int @Nullable [] selectionIn(AccessibilityNodeInfoCompat item) {
    if (!item.refresh()) {
      return null;
    }
    int start = item.getTextSelectionStart();
    int end = item.getTextSelectionEnd();
    return start < 0 || end < 0 ? null : new int[] {start, end};
  }

  /** The position of the cursor in {@code item}, or -1 when it has none. */
  private int cursorIn(AccessibilityNodeInfoCompat item) {
    return granularityTraversal.handles(item)
        ? granularityTraversal.getCursorPosition(item)
        : item.refresh() ? item.getTextSelectionEnd() : -1;
  }

  /**
   * Return whether selection should be cleared from the specified node when locking navigation to
   * it.
   *
   * @param node The node to check.
   * @param isMicroGranularity The target granularity is micro or not.
   * @return {@code true} if selection should be cleared.
   */
  private boolean shouldClearSelection(
      AccessibilityNodeInfoCompat node, boolean isMicroGranularity) {
    // Only micro granularity needs to clear the selection.
    if (!isMicroGranularity) {
      return false;
    }

    // Edit fields have a stable cursor position, so don't clear selection. Some apps use a custom
    // class for the field, which has no EditText role but is still editable.
    if (Role.getRole(node) == Role.ROLE_EDIT_TEXT || node.isEditable()) {
      return false;
    }

    return !node.isFocused();
  }

  /**
   * Populates a list with the set of {@link CursorGranularity}s supported by the specified root
   * node and its navigable children.
   *
   * @param root The root node from which to extract granularities.
   * @return A list of supported granularities.
   */
  public static @NonNull List<CursorGranularity> getSupportedGranularities(
      @Nullable AccessibilityNodeInfoCompat root) {
    final List<CursorGranularity> supported = new ArrayList<>();
    final int supportedMask = extractNavigableNodes(root, null, new HashSet<>());
    final boolean hasWebContent = WebInterfaceUtils.hasNavigableWebContent(root);

    String[] supportedHtmlElements = WebInterfaceUtils.getSupportedHtmlElements(root);

    CursorGranularity.extractFromMask(
        supportedMask, hasWebContent, supportedHtmlElements, supported);

    return supported;
  }

  /**
   * Search for granularity-traversable nodes under <strong>node description tree</strong> of {@code
   * root}.
   *
   * @param root The root node of the node description tree.
   * @param nodes The list of granularity-traversable nodes collected.
   * @param visitedNodes The list of visited nodes during the node search, used to avoid infinite
   *     loop in the node tree.
   * @return The mask of supported all granularities supported by the root and child nodes.
   */
  private static int extractNavigableNodes(
      @Nullable AccessibilityNodeInfoCompat root,
      @Nullable List<AccessibilityNodeInfoCompat> nodes,
      @NonNull Set<AccessibilityNodeInfoCompat> visitedNodes) {
    return extractNavigableNodes(root, nodes, visitedNodes, Scripts::groupItems);
  }

  @VisibleForTesting
  static int extractNavigableNodes(
      @Nullable AccessibilityNodeInfoCompat root,
      @Nullable List<AccessibilityNodeInfoCompat> nodes,
      @NonNull Set<AccessibilityNodeInfoCompat> visitedNodes,
      @NonNull
          Function<AccessibilityNodeInfoCompat, @Nullable List<AccessibilityNodeInfoCompat>>
              groupItemsOf) {
    int supportedGranularities = 0;
    if (root == null) {
      return supportedGranularities;
    }

    if (!visitedNodes.add(root)) {
      // Root already visited. Stop searching.
      return supportedGranularities;
    }
    supportedGranularities |= addNavigableNode(root, nodes);

    if (!TextUtils.isEmpty(root.getContentDescription())) {
      // Don't pull children from nodes with content descriptions.
      return supportedGranularities;
    }
    // A script reads an item it groups from the items inside it, buttons included, in their reading
    // order. Move through those items, so that the text starts where its speech starts.
    List<AccessibilityNodeInfoCompat> groupItems = groupItemsOf.apply(root);
    if (groupItems != null && !groupItems.isEmpty()) {
      if (TextUtils.isEmpty(root.getText())) {
        for (AccessibilityNodeInfoCompat item : groupItems) {
          if (item != null && visitedNodes.add(item)) {
            supportedGranularities |= addNavigableNode(item, nodes);
          }
        }
      }
      return supportedGranularities;
    }
    ReorderedChildrenIterator iterator = ReorderedChildrenIterator.createAscendingIterator(root);
    while (iterator.hasNext()) {
      AccessibilityNodeInfoCompat child = iterator.next();
      // Use the same traversal filter logic as what we use to compose node tree description for
      // TYPE_VIEW_ACCESSIBILITY_FOCUSED events. See named node "description_for_tree_nodes" in
      // compositor.json.
      if (FILTER_NON_FOCUSABLE_VISIBLE_NODE.accept(child)) {
        supportedGranularities |= extractNavigableNodes(child, nodes, visitedNodes, groupItemsOf);
      }
    }

    return supportedGranularities;
  }

  /** Adds {@code node} to {@code nodes} if its text can be moved through, and returns its mask. */
  private static int addNavigableNode(
      AccessibilityNodeInfoCompat node, @Nullable List<AccessibilityNodeInfoCompat> nodes) {
    if (GranularityTraversal.shouldHandleGranularityTraversalInSandFly(node)) {
      LogUtils.d(TAG, "Adding granularities supported by Talkback managed granularity navigation");
      if (nodes != null) {
        nodes.add(node);
      }
      return GranularityTraversal.SANDFLY_SUPPORTED_GRANULARITIES | sentenceMask(node);
    } else if (AccessibilityNodeInfoUtils.getMovementGranularity(node) != 0) {
      if (nodes != null) {
        nodes.add(node);
      }
      return node.getMovementGranularities() | sentenceMask(node);
    }
    return 0;
  }

  private static int sentenceMask(AccessibilityNodeInfoCompat node) {
    return GranularityTraversal.supportsSentenceTraversal(node)
        ? CursorGranularity.SENTENCE.value
        : 0;
  }

  /**
   * Reset selection for root and granularity-traversable nodes under <strong>node description
   * tree</strong> of {@code root}.
   *
   * @param root The root node of the node description tree. loop in the node tree.
   */
  private static void resetNavigableNodesSelection(
      AccessibilityNodeInfoCompat root, EventId eventId, Pipeline.FeedbackReturner pipeline) {
    if (root == null) {
      return;
    }
    pipeline.returnFeedback(eventId, Feedback.nodeAction(root, ACTION_SET_SELECTION));

    // The items a script groups are moved through even when they are buttons, which the subtree
    // below leaves out. An app keeps their selection from an earlier move, so the move would start
    // where it ended.
    List<AccessibilityNodeInfoCompat> groupItems = Scripts.groupItems(root);
    if (groupItems != null && !groupItems.isEmpty()) {
      for (AccessibilityNodeInfoCompat item : groupItems) {
        if (item != null) {
          pipeline.returnFeedback(eventId, Feedback.nodeAction(item, ACTION_SET_SELECTION));
        }
      }
      return;
    }

    // Traverse whole subtree, resetting selection.
    AccessibilityNodeInfoUtils.processSubtree(
        root,
        Filter.node(
            (node) ->
                FILTER_NON_FOCUSABLE_VISIBLE_NODE.accept(node)
                    && pipeline.returnFeedback(
                        eventId, Feedback.nodeAction(node, ACTION_SET_SELECTION))));
  }
}
