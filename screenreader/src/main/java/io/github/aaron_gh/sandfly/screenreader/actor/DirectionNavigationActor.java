/*
 * Copyright (C) 2017 Google Inc.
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

package io.github.aaron_gh.sandfly.screenreader.actor;

import static io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED;
import static io.github.aaron_gh.sandfly.utils.input.CursorGranularity.CONTAINER;
import static io.github.aaron_gh.sandfly.utils.input.CursorGranularity.DEFAULT;
import static io.github.aaron_gh.sandfly.utils.input.CursorGranularity.WINDOWS;
import static io.github.aaron_gh.sandfly.utils.monitor.InputModeTracker.INPUT_MODE_UNKNOWN;
import static io.github.aaron_gh.sandfly.utils.output.SpeechController.QUEUE_MODE_INTERRUPT;

import android.accessibilityservice.AccessibilityService;
import android.os.Handler;
import android.text.TextUtils;
import android.os.Looper;
import android.view.accessibility.AccessibilityEvent;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.ActorState;
import io.github.aaron_gh.sandfly.screenreader.CursorGranularityManager;
import io.github.aaron_gh.sandfly.screenreader.Feedback;
import io.github.aaron_gh.sandfly.screenreader.FrameworkTextMoves;
import io.github.aaron_gh.sandfly.screenreader.Pipeline;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.UserInterface;
import io.github.aaron_gh.sandfly.screenreader.UserInterface.UserInputEventListener;
import io.github.aaron_gh.sandfly.screenreader.actor.search.UniversalSearchActor;
import io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics;
import io.github.aaron_gh.sandfly.screenreader.compositor.Compositor;
import io.github.aaron_gh.sandfly.screenreader.compositor.GlobalVariables;
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.ProcessorPhoneticLetters;
import io.github.aaron_gh.sandfly.screenreader.flags.FeatureFlagReader;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.AccessibilityFocusMonitor;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.FocusProcessorForLogicalNavigation;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.NavigationTarget;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionInfo;
import io.github.aaron_gh.sandfly.screenreader.web.BrowseBuffer;
import io.github.aaron_gh.sandfly.screenreader.web.BrowseBuffers;
import io.github.aaron_gh.sandfly.screenreader.web.BrowseRoles;
import io.github.aaron_gh.sandfly.screenreader.web.BrowseTextCursor;
import io.github.aaron_gh.sandfly.screenreader.web.GeckoScroll;
import io.github.aaron_gh.sandfly.utils.output.SpeechCleanupUtils;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.NavigationTarget.TargetType;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.SheetsGrid;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.action.NavigationAction;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.action.NavigationAction.ActionType;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.interpreter.ScreenStateMonitor;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionRecord;
import io.github.aaron_gh.sandfly.screenreader.gesture.TextCursor;
import io.github.aaron_gh.sandfly.screenreader.selector.SelectorController;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.Filter;
import io.github.aaron_gh.sandfly.utils.FocusFinder;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.utils.WebInterfaceUtils;
import io.github.aaron_gh.sandfly.utils.WindowUtils;
import io.github.aaron_gh.sandfly.utils.input.CursorGranularity;
import io.github.aaron_gh.sandfly.utils.monitor.InputModeTracker;
import io.github.aaron_gh.sandfly.utils.monitor.InputModeTracker.InputMode;
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem;
import io.github.aaron_gh.sandfly.utils.output.CopySelection;
import io.github.aaron_gh.sandfly.utils.output.SelectionStateReader;
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions;
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy;
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy.SearchDirection;
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy.SearchDirectionOrUnknown;
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategyUtils;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Executes directional navigation actions, such as moving accessibility-focus up/down/left/right,
 * forward/backward, top/bottom.
 */
public class DirectionNavigationActor implements UserInputEventListener {

  //////////////////////////////////////////////////////////////////////////////////////////////////
  // State reader interface

  /** Limited read-only interface returning navigation-action state. */
  public class StateReader implements SelectionStateReader {

    @Override
    public boolean isSelectionModeActive() {
      return DirectionNavigationActor.this.isSelectionModeActive();
    }

    @Override
    public CopySelection copySelection() {
      return cursorGranularityManager.getCopySelection();
    }

    public CharSequence selectAllForCopy(AccessibilityNodeInfoCompat node) {
      return cursorGranularityManager.selectAllForCopy(node);
    }

    public CursorGranularity getGranularityAt(AccessibilityNodeInfoCompat node) {
      return DirectionNavigationActor.this.getGranularityAt(node);
    }

    public CursorGranularity getCurrentGranularity() {
      return DirectionNavigationActor.this.getCurrentGranularity();
    }

    public boolean hasNavigableWebContent() {
      return DirectionNavigationActor.this.hasNavigableWebContent();
    }

    public boolean hasNavigableTableContent() {
      return DirectionNavigationActor.this.hasNavigableTableContent();
    }

    public boolean hasNavigableTableContent(@Nullable AccessibilityNodeInfoCompat node) {
      return DirectionNavigationActor.this.hasNavigableTableContent(node);
    }

    /** See {@link CursorGranularityManager#ownTextCursor}. */
    public @Nullable TextCursor ownTextCursor(@Nullable AccessibilityNodeInfoCompat node) {
      return cursorGranularityManager.ownTextCursor(node);
    }
  }

  public final StateReader state = new StateReader();

  //////////////////////////////////////////////////////////////////////////////////////////////////

  private static final String TAG = "DirectionNavigationActor";

  private final AccessibilityService service;
  private final InputModeTracker inputModeTracker;
  private final ProcessorPhoneticLetters processorPhoneticLetters;
  private final SandFlyAnalytics analytics;
  private final CursorGranularityManager cursorGranularityManager;
  private final AccessibilityFocusMonitor accessibilityFocusMonitor;
  private Pipeline.FeedbackReturner pipeline;

  /** Converts direction-actions to focus-actions. */
  private final FocusProcessorForLogicalNavigation focusProcessorForLogicalNavigation;

  /**
   * The focus read from the app by {@link #focusForMove}, kept until the main thread finishes the
   * message it was read in.
   */
  private @Nullable AccessibilityNodeInfoCompat moveFocus;

  private boolean moveFocusRead;

  /** The last focus action when {@link #moveFocus} was read. */
  private @Nullable FocusActionRecord moveFocusAction;

  private final Handler mainHandler = new Handler(Looper.getMainLooper());
  private final Runnable forgetMoveFocus =
      () -> {
        moveFocusRead = false;
        moveFocus = null;
        moveFocusAction = null;
      };

  public DirectionNavigationActor(
      InputModeTracker inputModeTracker,
      GlobalVariables globalVariables,
      SandFlyAnalytics analytics,
      AccessibilityService service,
      FocusFinder focusFinder,
      ProcessorPhoneticLetters processorPhoneticLetters,
      AccessibilityFocusMonitor accessibilityFocusMonitor,
      ScreenStateMonitor.State screenState,
      UniversalSearchActor.State searchState,
      Compositor.TextComposer compositor) {
    this.service = service;
    this.inputModeTracker = inputModeTracker;
    this.analytics = analytics;
    this.processorPhoneticLetters = processorPhoneticLetters;
    this.accessibilityFocusMonitor = accessibilityFocusMonitor;

    this.cursorGranularityManager =
        new CursorGranularityManager(
            globalVariables, accessibilityFocusMonitor, processorPhoneticLetters, service);

    focusProcessorForLogicalNavigation =
        new FocusProcessorForLogicalNavigation(
            service,
            focusFinder,
            accessibilityFocusMonitor,
            screenState,
            searchState,
            compositor,
            globalVariables);
  }

  /**
   * Returns the node that a plain swipe in {@code searchDirection} from {@code pivot} would most
   * likely focus, without changing anything. See {@link
   * FocusProcessorForLogicalNavigation#predictTarget}.
   */
  /** The direction of the last move to the next or previous item: forward or backward. */
  public @SearchDirection int lastLogicalDirection() {
    return focusProcessorForLogicalNavigation.lastLogicalDirection();
  }

  public @Nullable AccessibilityNodeInfoCompat predictTarget(
      AccessibilityNodeInfoCompat pivot, @SearchDirection int searchDirection) {
    return focusProcessorForLogicalNavigation.predictTarget(pivot, searchDirection);
  }

  public void setPipeline(Pipeline.FeedbackReturner pipeline) {
    this.pipeline = pipeline;
    focusProcessorForLogicalNavigation.setPipeline(pipeline);
    cursorGranularityManager.setPipelineFeedbackReturner(pipeline);
  }

  public void setPipelineEventReceiver(Pipeline.EventReceiver pipeline) {
    cursorGranularityManager.setPipelineEventReceiver(pipeline);
  }

  public void setUserInterface(UserInterface userInterface) {
    this.cursorGranularityManager.setUserInterface(userInterface);
  }

  /** Sets what speaks moves through text that the app moves through, before the app makes them. */
  public void setTextMoveSpeaker(FrameworkTextMoves.@Nullable Speaker speaker) {
    cursorGranularityManager.setTextMoveSpeaker(speaker);
  }

  /** Tells whether an app's text selection or traversal event reports a move already spoken. */
  public boolean isTextMoveSpokenFirst(AccessibilityEvent event) {
    return cursorGranularityManager.isSpokenFirst(event);
  }

  public void setActorState(ActorState actorState) {
    focusProcessorForLogicalNavigation.setActorState(actorState);
  }

  //////////////////////////////////////////////////////////////////////////////////////////////////
  // Other navigation actions.

  public boolean jumpToTop(int inputMode, EventId eventId) {
    NavigationAction action =
        new NavigationAction.Builder()
            .setAction(NavigationAction.JUMP_TO_TOP)
            .setInputMode(inputMode)
            .build();
    return sendNavigationAction(action, eventId);
  }

  public boolean jumpToBottom(int inputMode, EventId eventId) {
    NavigationAction action =
        new NavigationAction.Builder()
            .setAction(NavigationAction.JUMP_TO_BOTTOM)
            .setInputMode(inputMode)
            .build();
    return sendNavigationAction(action, eventId);
  }

  public boolean more(EventId eventId) {
    NavigationAction action =
        new NavigationAction.Builder().setAction(NavigationAction.SCROLL_FORWARD).build();
    return sendNavigationAction(action, eventId);
  }

  public boolean less(EventId eventId) {
    NavigationAction action =
        new NavigationAction.Builder().setAction(NavigationAction.SCROLL_BACKWARD).build();
    return sendNavigationAction(action, eventId);
  }

  public boolean scrollDirection(EventId eventId, @ActionType int actionType) {
    NavigationAction action = new NavigationAction.Builder().setAction(actionType).build();
    return sendNavigationAction(action, eventId);
  }

  public boolean tableNavigation(EventId eventId, int direction, int tableTargetType) {
    if (!NavigationTarget.supportsTableNavigation(tableTargetType)) {
      LogUtils.w(TAG, "tableNavigation is not supported for target type: %d", tableTargetType);
      return false;
    }
    NavigationAction navigationAction =
        new NavigationAction.Builder()
            .setAction(NavigationAction.DIRECTIONAL_NAVIGATION)
            .setDirection(direction)
            .setTarget(tableTargetType)
            .setShouldScroll(true)
            .build();
    return sendNavigationAction(navigationAction, eventId);
  }

  private boolean sendNavigationAction(NavigationAction action, EventId eventId) {
    boolean result = focusProcessorForLogicalNavigation.onNavigationAction(action, eventId);
    if (result && (action.inputMode != INPUT_MODE_UNKNOWN)) {
      inputModeTracker.setInputMode(action.inputMode);
    }
    return result;
  }

  /** Determines actions after directional-navigation auto-scrolls. */
  public void onAutoScrolled(
      @NonNull AccessibilityNodeInfoCompat scrolledNodeCompat,
      EventId eventId,
      int scrollDeltaX,
      int scrollDeltaY) {
    focusProcessorForLogicalNavigation.onAutoScrolled(
        scrolledNodeCompat, eventId, scrollDeltaX, scrollDeltaY);
  }

  /** Determines actions after directional-navigation fails to auto-scroll. */
  public void onAutoScrollFailed(@NonNull AccessibilityNodeInfoCompat scrolledNodeCompat) {
    focusProcessorForLogicalNavigation.onAutoScrollFailed(scrolledNodeCompat);
  }

  /**
   * Pass-through to {@link FocusProcessorForLogicalNavigation#searchAndFocus(boolean,
   * Filter<AccessibilityNodeInfoCompat>)}.
   */
  public boolean searchAndFocus(boolean startAtRoot, Filter<AccessibilityNodeInfoCompat> filter) {
    return focusProcessorForLogicalNavigation.searchAndFocus(startAtRoot, filter);
  }

  /**
   * Pass-through to {@link FocusProcessorForLogicalNavigation#searchAndFocus(boolean, boolean,
   * Runnable, Filter)}.
   */
  public boolean searchAndFocus(
      boolean startAtRoot,
      boolean forward,
      @Nullable Runnable beforeFocus,
      Filter<AccessibilityNodeInfoCompat> filter) {
    return focusProcessorForLogicalNavigation.searchAndFocus(
        startAtRoot, forward, beforeFocus, filter);
  }

  //////////////////////////////////////////////////////////////////////////////////////////////////
  // Navigation methods used internally.

  /**
   * Performs directional navigation with the saved granularity set by users.
   *
   * @param direction The navigation direction.
   * @param shouldWrap Whether navigating past the last item on the screen should wrap around to the
   *     first item on the screen.
   * @param shouldScroll Whether navigating past the last visible item in a scrollable container
   *     should automatically scroll to the next visible item.
   * @param useInputFocusAsPivotIfEmpty Whether navigation should start from node that has input
   *     focused editable node if there is no node with accessibility focus.
   * @param inputMode Identifies source action.
   * @param skipEdgeCheck Whether to skip the edge check and trigger the default navigation on the
   *     end of a node for the micro granularity navigation.
   * @param eventId EventId for performance tracking.
   * @return true on success, false on failure.
   */
  public boolean navigate(
      @TraversalStrategy.SearchDirection final int direction,
      final boolean shouldWrap,
      final boolean shouldScroll,
      final boolean useInputFocusAsPivotIfEmpty,
      @InputMode final int inputMode,
      final boolean skipEdgeCheck,
      final EventId eventId) {
    CursorGranularity granularity = cursorGranularityManager.getSavedGranularity();
    return navigateInternal(
        direction,
        granularity,
        shouldWrap,
        shouldScroll,
        useInputFocusAsPivotIfEmpty,
        inputMode,
        skipEdgeCheck,
        /* stopAtTextEdge= */ false,
        eventId);
  }

  /**
   * Performs directional navigation with the requested granularity.
   *
   * @param direction The navigation direction.
   * @param granularity The navigation granularity.
   * @param shouldWrap Whether navigating past the last item on the screen should wrap around to the
   *     first item on the screen.
   * @param shouldScroll Whether navigating past the last visible item in a scrollable container
   *     should automatically scroll to the next visible item.
   * @param useInputFocusAsPivotIfEmpty Whether navigation should start from node that has input
   *     focused editable node if there is no node with accessibility focus.
   * @param inputMode Identifies source action.
   * @param skipEdgeCheck Whether to skip the edge check and trigger the default navigation on the
   *     end of a node for the micro granularity navigation.
   * @param stopAtTextEdge Whether micro granularity navigation stops at the start or end of the
   *     text of the node, rather than going on to the next or previous node.
   * @param eventId EventId for performance tracking.
   * @return true on success, false on failure.
   */
  private boolean navigateInternal(
      @TraversalStrategy.SearchDirection final int direction,
      CursorGranularity granularity,
      final boolean shouldWrap,
      final boolean shouldScroll,
      final boolean useInputFocusAsPivotIfEmpty,
      @InputMode final int inputMode,
      final boolean skipEdgeCheck,
      final boolean stopAtTextEdge,
      final EventId eventId) {
    // If granularity is not specified, set the granularity to default.
    if (granularity == null) {
      cursorGranularityManager.setGranularityToDefault();
      granularity = cursorGranularityManager.getSavedGranularity();
    }
    // Set the requested granularity to the current granularity to the current node if the current
    // node is not null; otherwise, it will fall back to default granularity navigation.
    setCurrentGranularityToCurrentNode(granularity, eventId);

    AccessibilityNodeInfoCompat currentFocus = focusForMove();
    if (moveInBrowseBufferText(
        currentFocus,
        granularity,
        direction,
        shouldWrap,
        shouldScroll,
        useInputFocusAsPivotIfEmpty,
        inputMode,
        eventId)) {
      return true;
    }
    if (isNavigatingWithMicroGranularity(currentFocus)) {
      // The focused item's hint would be spoken after the text moved to, or over it.
      pipeline.returnFeedback(eventId, Feedback.interrupt(Feedback.HINT, /* level= */ 2));
      // Navigate with character, word, line, or paragraph granularity.
      final int result =
          navigateWithMicroGranularity(direction, currentFocus, stopAtTextEdge, eventId);
      if (result == CursorGranularityManager.SUCCESS) {
        inputModeTracker.setInputMode(inputMode);
        analytics.onMoveWithGranularity(granularity);
        return true;
      } else if (result == CursorGranularityManager.HIT_EDGE) {
        return false;
      } else if (result == CursorGranularityManager.PRE_HIT_EDGE) {
        // If `skipEdgeCheck` is true, perform navigation with macro or default granularity to skip
        // the edge check.
        if (!skipEdgeCheck) {
          return false;
        }
      }
    }

    // Update input mode in sendNavigationAction() when it returns true.
    boolean success =
        navigateWithMacroOrDefaultGranularity(
            direction,
            granularity,
            shouldWrap,
            shouldScroll,
            useInputFocusAsPivotIfEmpty,
            inputMode,
            eventId);
    if (success) {
      analytics.onMoveWithGranularity(granularity);
    }
    return success;
  }

  /**
   * Moves by character, word or line on a web page by its browse buffer: characters and words by
   * the buffer's text cursor, from item to item, and lines by the lines of the screen in an item
   * that wraps onto several, or else by item. Returns false for other moves, off pages, and in
   * text fields being edited, whose own cursor moves.
   */
  private boolean moveInBrowseBufferText(
      @Nullable AccessibilityNodeInfoCompat currentFocus,
      CursorGranularity granularity,
      @TraversalStrategy.SearchDirection int direction,
      boolean shouldWrap,
      boolean shouldScroll,
      boolean useInputFocusAsPivotIfEmpty,
      @InputMode int inputMode,
      EventId eventId) {
    if (currentFocus == null
        // A field being edited: its own cursor moves. One that browse mode only reached is an
        // item like any other.
        || (currentFocus.isEditable() && currentFocus.isFocused())
        || (granularity != CursorGranularity.CHARACTER
            && granularity != CursorGranularity.WORD
            && granularity != CursorGranularity.LINE)) {
      return false;
    }
    @Nullable BrowseBuffer buffer = BrowseBuffers.bufferFor(currentFocus);
    if (buffer == null || buffer.getSize() == 0) {
      return false;
    }
    boolean forward =
        TraversalStrategyUtils.getLogicalDirection(direction, WindowUtils.isScreenLayoutRTL(service))
            == TraversalStrategy.SEARCH_FOCUS_FORWARD;
    AccessibilityNodeInfoCompat pivot = BrowseBuffers.pivotFor(currentFocus, buffer);
    boolean byLine = granularity == CursorGranularity.LINE;
    BrowseTextCursor.@Nullable Move move =
        byLine
            ? BrowseTextCursor.moveByLine(buffer, pivot, forward)
            : BrowseTextCursor.move(
                buffer, pivot, granularity == CursorGranularity.CHARACTER, forward);
    if (move == null && byLine) {
      // A line of the page is one of its items where the item is on one line of the screen, or
      // the page doesn't say where its characters are: the item is read whole.
      BrowseTextCursor.reset();
      return navigateWithMacroOrDefaultGranularity(
          direction,
          CursorGranularity.DEFAULT,
          shouldWrap,
          shouldScroll,
          useInputFocusAsPivotIfEmpty,
          inputMode,
          eventId);
    }
    if (move == null) {
      return false;
    }
    if (move.getItem() != null) {
      // The cursor went on into another item: focus follows without reading the item.
      BrowseBuffers.noteFocused(move.getItem());
      AccessibilityNodeInfoCompat page = BrowseBuffers.pageOf(move.getItem());
      if (page != null && BrowseRoles.isGecko(page)) {
        GeckoScroll.show(move.getItem(), page);
      }
      pipeline.returnFeedback(
          eventId,
          Feedback.focus(
                  move.getItem(),
                  FocusActionInfo.builder()
                      .setSourceAction(FocusActionInfo.LOGICAL_NAVIGATION)
                      .setForceMuteFeedback(true)
                      .build())
              .setForceRefocus(true));
    }
    boolean character = granularity == CursorGranularity.CHARACTER;
    // In selection mode, SandFly keeps the selection of the page's text, as in other text that
    // the app keeps no selection in, and says what the move selected or unselected.
    // Lines select nothing, as moves by line through items never did.
    @Nullable CharSequence selection =
        byLine
            ? null
            : cursorGranularityManager.selectMovedOver(
                move.getNode(),
                move.getItemText(),
                move.getStart(),
                move.getEnd(),
                forward,
                /* enteredItem= */ move.getItem() != null,
                character);
    // The user can choose to hear the phonetic word with or in place of the letter, as when moving
    // by character in a text field.
    CharSequence spoken =
        character
            ? processorPhoneticLetters
                .getPhoneticInPlaceOfLetter(
                    /* isSandFlyPackage= */ false, move.getText(), /* typing= */ false)
                .orElse(move.getText())
            : move.getText();
    CharSequence text =
        selection != null ? selection : SpeechCleanupUtils.cleanUp(service, spoken);
    if (!TextUtils.isEmpty(text)) {
      pipeline.returnFeedback(
          eventId,
          Feedback.speech(
              text,
              SpeakOptions.create()
                  .setQueueMode(QUEUE_MODE_INTERRUPT)
                  .setFlags(FeedbackItem.FLAG_FORCE_FEEDBACK_ALL)));
    }
    if (character && !TextUtils.isEmpty(move.getText())) {
      processorPhoneticLetters.speakPhoneticLetterForTraversedText(
          /* isSandFlyPackage= */ false, move.getText().toString(), eventId);
    }
    inputModeTracker.setInputMode(inputMode);
    return true;
  }

  /**
   * Returns the accessibility focus, or the input-focused field if there is none, for a move by
   * granularity. Setting the granularity, locking navigation to the focused node and moving each
   * read it from the app, which waits for the app each time. The node read is used again until the
   * main thread finishes the current message, unless focus was moved since.
   */
  private @Nullable AccessibilityNodeInfoCompat focusForMove() {
    @Nullable FocusActionRecord lastAction = accessibilityFocusMonitor.getLastFocusActionRecord();
    if (!moveFocusRead || lastAction != moveFocusAction) {
      moveFocus = accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ true);
      moveFocusAction = lastAction;
      if (!moveFocusRead) {
        moveFocusRead = true;
        mainHandler.post(forgetMoveFocus);
      }
    }
    return moveFocus;
  }

  /**
   * Returns whether the navigation is with any one of the follow granularities:
   *
   * <ul>
   *   <li>{@link CursorGranularity#CHARACTER}
   *   <li>{@link CursorGranularity#WORD}
   *   <li>{@link CursorGranularity#LINE}
   *   <li>{@link CursorGranularity#PARAGRAPH}
   * </ul>
   */
  private boolean isNavigatingWithMicroGranularity(
      @Nullable AccessibilityNodeInfoCompat currentFocus) {
    if (!cursorGranularityManager.isLockedToNodeOrEditingNode(currentFocus)) {
      return false;
    }

    CursorGranularity currentGranularity = cursorGranularityManager.getCurrentGranularity();
    return (currentGranularity != null) && currentGranularity.isMicroGranularity();
  }

  /**
   * Navigates with any of the following granularities:
   *
   * <ul>
   *   <li>{@link CursorGranularity#CHARACTER}
   *   <li>{@link CursorGranularity#WORD}
   *   <li>{@link CursorGranularity#LINE}
   *   <li>{@link CursorGranularity#PARAGRAPH}
   * </ul>
   *
   * @return the result code of granularity navigation.
   */
  private int navigateWithMicroGranularity(
      final int direction,
      @Nullable AccessibilityNodeInfoCompat currentFocus,
      boolean stopAtTextEdge,
      EventId eventId) {
    // Convert 2-D up/down/left/right direction to linear forward/backward direction.
    @SearchDirection
    int linearDirection =
        TraversalStrategyUtils.getLogicalDirection(
            direction, WindowUtils.isScreenLayoutRTL(service));

    int granularityNavigationAction = logicalDirectionToNavigationAction(linearDirection);

    return cursorGranularityManager.navigate(
        granularityNavigationAction, eventId, currentFocus, stopAtTextEdge);
  }

  private boolean navigateWithMacroOrDefaultGranularity(
      @TraversalStrategy.SearchDirection final int direction,
      CursorGranularity granularity,
      final boolean shouldWrap,
      final boolean shouldScroll,
      final boolean useInputFocusAsPivotIfEmpty,
      @InputMode final int inputMode,
      final EventId eventId) {
    int scrollDirection = TraversalStrategyUtils.convertSearchDirectionToScrollAction(direction);
    if (scrollDirection == 0) {
      // We won't be able to handle scrollable views very well on older SDK versions,
      // so don't allow d-pad navigation.
      return false;
    }

    NavigationAction navigationAction =
        new NavigationAction.Builder()
            .setAction(NavigationAction.DIRECTIONAL_NAVIGATION)
            .setDirection(direction)
            .setShouldWrap(shouldWrap)
            .setShouldScroll(shouldScroll)
            .setUseInputFocusAsPivotIfEmpty(useInputFocusAsPivotIfEmpty)
            .setInputMode(inputMode)
            .setTarget(granularityToTargetType(granularity))
            .setOriginalNavigationGranularity(granularity)
            .build();

    return sendNavigationAction(navigationAction, eventId);
  }

  /**
   * Moves focus in some direction, with some granularity step-size.
   *
   * @param direction the navigation direction
   * @param granularity the target granularity used to navigate
   * @param shouldWrap shouldWrap only applies to default-granularity to warp around the first item,
   *     otherwise it is false
   * @param inputMode Identifies source action.
   * @param skipEdgeCheck Whether to skip the edge check and trigger the default navigation on the
   *     end of a node for the micro granularity navigation.
   * @param stopAtTextEdge Whether a move by character, word, line, sentence or paragraph stops at
   *     the start or end of the text of the focused node.
   * @param eventId EventId for performance tracking.
   * @return true on success, false on failure.
   */
  public boolean navigateWithSpecifiedGranularity(
      @TraversalStrategy.SearchDirection int direction,
      CursorGranularity granularity,
      final boolean shouldWrap,
      int inputMode,
      boolean skipEdgeCheck,
      boolean stopAtTextEdge,
      EventId eventId) {
    // From talkback 9.0 the default granularity had been separated from other granularities. After
    // this change, talkback supports two granularities(default + 1) to be activated at the same
    // time. To avoid the time wasting by switching the configuration between "default" and
    // "currentGranularity", navigating with the default granularity should be handled separately
    // with others.
    if (granularity == CursorGranularity.DEFAULT) {
      return navigateWithMacroOrDefaultGranularity(
          direction,
          granularity,
          /* shouldWrap= */ shouldWrap,
          /* shouldScroll= */ true,
          /* useInputFocusAsPivotIfEmpty= */ true,
          inputMode,
          eventId);
    }

    return navigateInternal(
        direction,
        granularity,
        shouldWrap,
        /* shouldScroll= */ true,
        /* useInputFocusAsPivotIfEmpty= */ true,
        inputMode,
        skipEdgeCheck,
        stopAtTextEdge,
        eventId);
  }

  /** Moves focus in some direction, with some HTML-element-type step-size. */
  public boolean navigateToHtmlElement(
      @TargetType int targetType,
      @TraversalStrategy.SearchDirection int direction,
      int inputMode,
      EventId eventId) {

    if (!NavigationTarget.supportsWebNavigation(targetType)) {
      return false;
    }

    // Outside web content, these targets are found among the window's nodes. In web content, the
    // page's browse buffer finds them.
    boolean moved =
        sendNavigationAction(
            new NavigationAction.Builder()
                .setAction(NavigationAction.DIRECTIONAL_NAVIGATION)
                .setDirection(direction)
                .setTarget(targetType)
                .setShouldScroll(true)
                .setUseInputFocusAsPivotIfEmpty(true)
                .setInputMode(inputMode)
                .setOriginalNavigationGranularity(
                    NavigationTarget.targetTypeToGranularity(targetType))
                .build(),
            eventId);
    if (moved) {
      analytics.onMoveWithGranularity(NavigationTarget.targetTypeToGranularity(targetType));
    }
    return moved;
  }

  /** Jumps focus to next container, example: {list, grid, pager, recycler-view, scrollable...} */
  public boolean nextContainer(@SearchDirection int direction, int inputMode, EventId eventId) {
    boolean success =
        sendNavigationAction(
            new NavigationAction.Builder()
                .setAction(NavigationAction.DIRECTIONAL_NAVIGATION)
                .setDirection(direction)
                .setTarget(NavigationTarget.TARGET_CONTAINER)
                .setInputMode(inputMode)
                .build(),
            eventId);
    if (success) {
      analytics.onMoveWithGranularity(CONTAINER);
    }
    return success;
  }

  /** Used by window navigation with keyboard shortcuts. */
  public boolean navigateToNextOrPreviousWindow(
      @TraversalStrategy.SearchDirection int direction,
      boolean useInputFocusAsPivot,
      int inputMode,
      EventId eventId) {
    NavigationAction action =
        new NavigationAction.Builder()
            .setAction(NavigationAction.DIRECTIONAL_NAVIGATION)
            .setDirection(direction)
            .setUseInputFocusAsPivotIfEmpty(useInputFocusAsPivot)
            .setTarget(NavigationTarget.TARGET_WINDOW)
            .setInputMode(inputMode)
            .build();
    boolean success = sendNavigationAction(action, eventId);

    if (success) {
      analytics.onMoveWithGranularity(WINDOWS);
    }
    return success;
  }

  public boolean updateStealNextWindowNavigation(
      @Nullable AccessibilityNodeInfoCompat target, @SearchDirectionOrUnknown int searchDirection) {
    focusProcessorForLogicalNavigation.updateStealNextWindowNavigation(target, searchDirection);
    return true;
  }

  /////////////////////////////////////////////////////////////////////////////////////////////////
  // Granularity related operations.

  public void followTo(
      @Nullable AccessibilityNodeInfoCompat node,
      @Nullable CursorGranularity granularity,
      @SearchDirection int direction,
      EventId eventId) {
    cursorGranularityManager.followTo(node, granularity, direction, eventId);
  }

  // Usage: GestureController, Selector, SandFlyService.mKeyComboListener.onComboPerformed()
  public boolean nextGranularity(EventId eventId) {
    return adjustGranularity(/* direction= */ 1, eventId);
  }

  // Usage: GestureController, Selector, SandFlyService.mKeyComboListener.onComboPerformed()
  public boolean previousGranularity(EventId eventId) {
    return adjustGranularity(/* direction= */ -1, eventId);
  }

  /**
   * Set granularity to current node or specific node
   *
   * @param granularity Granularities to set to node
   * @param node The node which to set granularity.
   * @param isFromUser This value is used if this function is called by user's action. It is used to
   *     announce result of update if true.
   * @param eventId Key for looking up EventData
   * @return {@code true} if successful, {@code false} otherwise.
   */
  public boolean setGranularity(
      CursorGranularity granularity,
      @Nullable AccessibilityNodeInfoCompat node,
      boolean isFromUser,
      EventId eventId) {
    AccessibilityNodeInfoCompat current = (node == null) ? focusForMove() : node;

    if (current == null) {
      // Even if there's no focused node on screen, DEFAULT granularity should be acceptable.
      if (granularity == DEFAULT) {
        cursorGranularityManager.setGranularityToDefault();
        return true;
      }
      return false;
    }

    boolean success = cursorGranularityManager.setGranularityAt(current, granularity, eventId);
    String granularityString = service.getString(granularity.resourceId);
    granularityUpdatedAnnouncement(granularityString, isFromUser, eventId);
    if (success) {
      LogUtils.v(TAG, "setGranularity %s success on current=%s", granularityString, current);
    } else {
      LogUtils.w(
          TAG,
          "setGranularity %s failed on current=%s with supportedHtmlElements=%s",
          granularityString,
          current,
          WebInterfaceUtils.getSupportedHtmlElements(current));
    }
    return success;
  }

  /**
   * Set the requested granularity to the current granularity for the current node.
   *
   * @param granularity Granularities to set to node
   * @param eventId Key for looking up EventData
   */
  @CanIgnoreReturnValue
  public boolean setCurrentGranularityToCurrentNode(
      CursorGranularity granularity, EventId eventId) {
    AccessibilityNodeInfoCompat current = focusForMove();

    if (current == null) {
      // Even if there's no focused node on screen, DEFAULT granularity should be acceptable.
      if (granularity == DEFAULT) {
        cursorGranularityManager.setGranularityToDefault();
        return true;
      }
      return false;
    }
    return cursorGranularityManager.setCurrentGranularityAt(current, granularity, eventId);
  }

  // Usage: ProcessorVolumeStream, RuleGranularity, SandFlyService
  public CursorGranularity getGranularityAt(AccessibilityNodeInfoCompat node) {
    if (cursorGranularityManager.isLockedToNodeOrEditingNode(node)) {
      return cursorGranularityManager.getCurrentGranularity();
    }

    return CursorGranularity.DEFAULT;
  }

  // Usage: GestureController
  public CursorGranularity getCurrentGranularity() {
    return cursorGranularityManager.getCurrentGranularity();
  }

  // Usage: SelectorController
  public boolean hasNavigableWebContent() {
    AccessibilityNodeInfoCompat current =
        accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ true);
    return WebInterfaceUtils.hasNavigableWebContent(current);
  }

  /** Returns true if the current node is in a table cell or in a web table. */
  public boolean hasNavigableTableContent() {
    return hasNavigableTableContent(
        accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false));
  }

  /** Returns true if {@code current} is in a table cell or in a web table. */
  public boolean hasNavigableTableContent(@Nullable AccessibilityNodeInfoCompat current) {
    if (current == null) {
      return false;
    }
    return AccessibilityNodeInfoUtils.getTableCellUnderTable(current) != null
        || SheetsGrid.isCell(current)
        || (WebInterfaceUtils.hasNavigableWebContent(current)
            && AccessibilityNodeInfoUtils.getTableRoot(current) != null);
  }

  /**
   * Notifies if the granularity change or not. Speaks out the granularity if it's changed by user
   * action.
   */
  private void granularityUpdatedAnnouncement(
      String resultText, boolean isFromUser, EventId eventId) {
    // No need to message analytics, because now tracked in user-input handlers.

    if (isFromUser) {
      // TODO: Think about using Compositor to announce the granularity change.
      pipeline.returnFeedback(
          eventId,
          Feedback.speech(
              resultText,
              SpeakOptions.create()
                  .setQueueMode(QUEUE_MODE_INTERRUPT)
                  .setFlags(
                      FeedbackItem.FLAG_FORCE_FEEDBACK_ALL)));
    }
  }

  /**
   * Attempts to adjust granularity in the direction indicated.
   *
   * @param direction The direction to adjust granularity. One of {@link
   *     CursorGranularityManager#CHANGE_GRANULARITY_HIGHER} or {@link
   *     CursorGranularityManager#CHANGE_GRANULARITY_LOWER}
   * @return true on success, false if no nodes in the current hierarchy support a granularity other
   *     than the default.
   */
  private boolean adjustGranularity(int direction, EventId eventId) {

    AccessibilityNodeInfoCompat currentNode =
        accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ true);

    final boolean wasAdjusted =
        cursorGranularityManager.adjustGranularityAt(currentNode, direction, eventId);

    CursorGranularity currentGranularity = cursorGranularityManager.getCurrentGranularity();

    if (wasAdjusted) {
      // If the current granularity after change is default or native macro granularity
      // (Headings, controls, etc), we want to keep that change even if the currentNode is null.
      // The idea is to relax the constraint for native macro granularity to  always have
      // accessibility focus on screen to switch between them.
      if (currentGranularity.isNativeMacroGranularity()
          || currentGranularity == CursorGranularity.DEFAULT
          || currentGranularity == CursorGranularity.WINDOWS
          || currentNode != null) {
        granularityUpdatedAnnouncement(
            service.getString(currentGranularity.resourceId), /* isFromUser= */ true, eventId);
      } else {
        // TODO: Why we need to adjust granularity forth and back? If the current node is
        // null and the granularity after change is not native macro, we want to discard the
        // change as micro granularities (characters, words, etc) are always dependent on the node
        // having accessibility focus.
        cursorGranularityManager.adjustGranularityAt(currentNode, direction * -1, eventId);
        return false;
      }
    }

    return wasAdjusted;
  }

  // Usage: TextEditActor
  public void setSelectionModeActive(AccessibilityNodeInfoCompat node, EventId eventId) {
    pipeline.returnFeedback(eventId, Feedback.interrupt(Feedback.HINT, /* level= */ 2));
    cursorGranularityManager.forgetPositionIfFocusLeft();
    if (!cursorGranularityManager.isLockedToNodeOrEditingNode(node)) {
      // If we're not navigating with micro granularity at node, use the granularity of the reading
      // control when it moves through text, and CHARACTER otherwise. And pass in the node to clear
      // the lockedNode, if it is not null. This means the next action of iterating over text won't
      // turn off selection mode.
      @Nullable CursorGranularity granularity =
          SelectorController.selectionGranularityOf(SelectorController.getCurrentSetting(service));
      if (granularity == null
          || !setGranularity(granularity, /* node= */ node, /* isFromUser= */ false, eventId)) {
        setGranularity(
            CursorGranularity.CHARACTER, /* node= */ node, /* isFromUser= */ false, eventId);
      }
    }

    cursorGranularityManager.setSelectionModeActive(/* active= */ true);
    if (CursorGranularityManager.selectsForCopy(node)) {
      // Moves through this text select nothing in the app, so SandFly keeps the selection.
      cursorGranularityManager.getCopySelection().start();
    }
  }


  /**
   * Moves to the start or end of the text of the focused item, for moves by character, word, line
   * and paragraph from there, and says so.
   */
  public boolean moveToTextEdge(boolean end, EventId eventId) {
    @Nullable AccessibilityNodeInfoCompat node =
        accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false);
    if (node == null) {
      return false;
    }
    pipeline.returnFeedback(eventId, Feedback.interrupt(Feedback.HINT, /* level= */ 2));
    boolean selecting = cursorGranularityManager.getCopySelection().isActive();
    if (!cursorGranularityManager.moveToTextEdge(node, end, eventId)) {
      return false;
    }
    if (!selecting) {
      pipeline.returnFeedback(
          eventId,
          Feedback.speech(service.getString(end ? R.string.shortcut_text_end : R.string.shortcut_text_start)));
    }
    return true;
  }

  public void setSelectionModeInactive() {
    cursorGranularityManager.setSelectionModeActive(/* active= */ false);
  }

  // Usage: ProcessorVolumeStream, RuleCustomAction, TextEventInterpreter
  public boolean isSelectionModeActive() {
    return cursorGranularityManager.isSelectionModeActive();
  }

  @Override
  public void editTextOrSelectableTextSelected(boolean selectionActive) {
    if (FeatureFlagReader.enableAlwaysReadSelectionModeStatus(service)) {
      pipeline.returnFeedback(
          EVENT_ID_UNTRACKED,
          Feedback.speech(
              selectionActive
                  ? service.getString(R.string.notification_type_selection_mode_on)
                  : service.getString(R.string.notification_type_selection_mode_off)));
    }
  }

  //////////////////////////////////////////////////////////////////////////////////////////////////
  // Static util methods.
  // TODO: Consider move these static methods somewhere else.

  /** Converts linear navigation direction to the granularity navigation action. */
  private static int logicalDirectionToNavigationAction(
      @TraversalStrategy.SearchDirection int logicalDirection) {
    if (logicalDirection == TraversalStrategy.SEARCH_FOCUS_FORWARD) {
      return AccessibilityNodeInfoCompat.ACTION_NEXT_AT_MOVEMENT_GRANULARITY;
    } else if (logicalDirection == TraversalStrategy.SEARCH_FOCUS_BACKWARD) {
      return AccessibilityNodeInfoCompat.ACTION_PREVIOUS_AT_MOVEMENT_GRANULARITY;
    } else {
      throw new IllegalStateException("Unknown logical direction");
    }
  }

  @TargetType
  private static int granularityToTargetType(CursorGranularity granularity) {
    return switch (granularity) {
      case CONTROL -> NavigationTarget.TARGET_CONTROL;
      case LINK -> NavigationTarget.TARGET_LINK;
      case HEADING -> NavigationTarget.TARGET_HEADING;
      case WEB_LIST -> NavigationTarget.TARGET_HTML_ELEMENT_LIST;
      case WEB_LANDMARK -> NavigationTarget.TARGET_HTML_ELEMENT_ARIA_LANDMARK;
      case WEB_BUTTON -> NavigationTarget.TARGET_HTML_ELEMENT_BUTTON;
      case WEB_CHECKBOX -> NavigationTarget.TARGET_HTML_ELEMENT_CHECKBOX;
      case WEB_EDITFIELD -> NavigationTarget.TARGET_HTML_ELEMENT_EDIT_FIELD;
      case WEB_FOCUSABLE -> NavigationTarget.TARGET_HTML_ELEMENT_FOCUSABLE_ITEM;
      case WEB_H1 -> NavigationTarget.TARGET_HTML_ELEMENT_HEADING_1;
      case WEB_H2 -> NavigationTarget.TARGET_HTML_ELEMENT_HEADING_2;
      case WEB_H3 -> NavigationTarget.TARGET_HTML_ELEMENT_HEADING_3;
      case WEB_H4 -> NavigationTarget.TARGET_HTML_ELEMENT_HEADING_4;
      case WEB_H5 -> NavigationTarget.TARGET_HTML_ELEMENT_HEADING_5;
      case WEB_H6 -> NavigationTarget.TARGET_HTML_ELEMENT_HEADING_6;
      case WEB_GRAPHIC -> NavigationTarget.TARGET_HTML_ELEMENT_GRAPHIC;
      case WEB_LISTITEM -> NavigationTarget.TARGET_HTML_ELEMENT_LIST_ITEM;
      case WEB_TABLE -> NavigationTarget.TARGET_HTML_ELEMENT_TABLE;
      case WEB_COMBOBOX -> NavigationTarget.TARGET_HTML_ELEMENT_COMBOBOX;
      case SEARCH -> NavigationTarget.TARGET_SEARCH;
      case WEB_VISITED_LINK -> NavigationTarget.TARGET_HTML_ELEMENT_VISITED_LINK;
      case WEB_UNVISITED_LINK -> NavigationTarget.TARGET_HTML_ELEMENT_UNVISITED_LINK;
      case ROW_COLUMN, ROW -> NavigationTarget.TARGET_ROW;
      case COLUMN -> NavigationTarget.TARGET_COLUMN;
      case WEB_RADIO -> NavigationTarget.TARGET_HTML_ELEMENT_RADIO;
      default -> NavigationTarget.TARGET_DEFAULT;
    };
  }
}
