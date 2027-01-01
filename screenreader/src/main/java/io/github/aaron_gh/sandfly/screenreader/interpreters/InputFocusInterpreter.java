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

package io.github.aaron_gh.sandfly.screenreader.interpreters;

import static android.view.accessibility.AccessibilityNodeInfo.FOCUS_INPUT;
import static io.github.aaron_gh.sandfly.utils.monitor.InputModeTracker.INPUT_MODE_TOUCH;

import android.os.SystemClock;
import android.view.accessibility.AccessibilityEvent;
import androidx.annotation.VisibleForTesting;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.ActorState;
import io.github.aaron_gh.sandfly.screenreader.actor.AutoScrollActor;
import io.github.aaron_gh.sandfly.screenreader.compositor.GlobalVariables;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.FocusProcessorForScreenStateChange;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.LiftToActivate;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.action.NavigationAction;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.interpreter.ScreenState;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.interpreter.ScreenStateMonitor.ScreenStateChangeListener;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionInfo;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionRecord;
import io.github.aaron_gh.sandfly.screenreader.overview.SplitScreen;
import io.github.aaron_gh.sandfly.utils.AccessibilityEventListener;
import io.github.aaron_gh.sandfly.utils.AccessibilityEventUtils;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.AccessibilityWindowInfoUtils;
import io.github.aaron_gh.sandfly.utils.FocusFinder;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.utils.Role;
import io.github.aaron_gh.sandfly.utils.Role.RoleName;
import io.github.aaron_gh.sandfly.utils.output.ScrollActionRecord;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import org.checkerframework.checker.nullness.qual.Nullable;
import android.os.Handler;
import android.os.Looper;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Monitors system targets which we might need to sync accessibility focus onto.
 *
 * <p>A view can be targeted in two ways:
 *
 * <ul>
 *   <li>An item in {@link android.widget.AdapterView} being selected, which files {@link
 *       AccessibilityEvent#TYPE_VIEW_SELECTED} events.
 *   <li>An item obtaining input focus, which files {@link AccessibilityEvent#TYPE_VIEW_FOCUSED}
 *       events.
 * </ul>
 *
 * <p>This class parses input focused events and view selected events, and sends target-focus-change
 * event-interpretations to the {@code InputFocusChangeListener} to process.
 */
public class InputFocusInterpreter
    implements AccessibilityEventListener, ScreenStateChangeListener {
  private static final String TAG = "InputFocusInterpreter";
  private static final int EVENT_MASK =
      AccessibilityEvent.TYPE_VIEW_FOCUSED
          | AccessibilityEvent.TYPE_VIEW_SELECTED
          // Only to learn which windows are SandFly's.
          | AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED;

  /**
   * Timeout to determine whether an input focus event could be resulted from the last input focus
   * action.
   */
  private static final int INPUT_FOCUS_ACTION_TIMEOUT = 1000;

  /** Event time of the last key press, in uptime milliseconds. */
  private static volatile long lastKeyDownTime = 0;

  public static void setLastKeyDownTime(long eventTime) {
    lastKeyDownTime = eventTime;
  }

  /** List in which SandFly selected a row to scroll it, and when, in uptime milliseconds. */
  private static volatile @Nullable AccessibilityNodeInfoCompat ownSelectionList;

  private static volatile long ownSelectionTime = 0;

  /**
   * Records that SandFly selects a row of {@code list} to scroll it. Selection events from that
   * list for {@link #INPUT_FOCUS_ACTION_TIMEOUT} ms don't move accessibility focus.
   */
  public static void noteOwnSelection(AccessibilityNodeInfoCompat list) {
    ownSelectionList = list;
    ownSelectionTime = SystemClock.uptimeMillis();
  }

  private static boolean isOwnSelection(
      AccessibilityEvent event, AccessibilityNodeInfoCompat selected) {
    AccessibilityNodeInfoCompat list = ownSelectionList;
    long timeDiff = event.getEventTime() - ownSelectionTime;
    return list != null
        && timeDiff >= 0L
        && timeDiff < INPUT_FOCUS_ACTION_TIMEOUT
        && (selected.equals(list) || AccessibilityNodeInfoUtils.hasAncestor(selected, list));
  }

  /** Listens to target view changes. */
  public interface TargetViewChangeListener {

    /** Callback when the target view is changed. */
    void onViewTargeted(
        @Nullable EventId eventId,
        AccessibilityEvent event,
        AccessibilityNodeInfoCompat targetedNode);
  }

  ////////////////////////////////////////////////////////////////////////////////////////////////
  // Member variables

  private final FocusFinder focusFinder;
  private final GlobalVariables globalVariables;
  private ActorState actorState;
  private TargetViewChangeListener targetViewChangeListener;

  /**
   * Time of last handled focus-action. Allows interpreter to handle focus-action 1 time only,
   * without writing to actor-state.
   */
  private long lastFocusActionHandleUptimeMs = 0;

  /** Whether the node with input focus, as last seen, is an edit field. */
  private boolean inputFocusIsEditable = false;

  ////////////////////////////////////////////////////////////////////////////////////////////////
  // Methods for construction

  public InputFocusInterpreter(
      TargetViewChangeListener targetViewChangeListener,
      FocusFinder focusFinder,
      GlobalVariables globalVariables) {
    this.focusFinder = focusFinder;
    this.globalVariables = globalVariables;
    this.targetViewChangeListener = targetViewChangeListener;
  }

  public void setActorState(ActorState actorState) {
    this.actorState = actorState;
  }

  ////////////////////////////////////////////////////////////////////////////////////////////////
  // Methods

  @Override
  public int getEventTypes() {
    return EVENT_MASK;
  }

  @Override
  public void onAccessibilityEvent(AccessibilityEvent event, EventId eventId) {
    CharSequence eventPackage = event.getPackageName();
    boolean fromSandFly =
        eventPackage != null && focusFinder.packageName().contentEquals(eventPackage);
    if (fromSandFly) {
      rememberOwnWindow(event.getWindowId());
    }
    if (event.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
      return;
    }
    lastEventFromSandFly = fromSandFly;
    switch (event.getEventType()) {
      case AccessibilityEvent.TYPE_VIEW_FOCUSED -> handleViewInputFocusedEvent(event, eventId);
      case AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED ->
          // Update focused editable immediately, in case screen-change event comes too late.
          initLastEditableFocusForGlobalVariables();
      case AccessibilityEvent.TYPE_VIEW_SELECTED -> handleViewSelectedEvent(event, eventId);
      default -> {}
    }
  }

  /**
   * Updates input focused node in {@link GlobalVariables} when {@link ScreenState} changes.
   *
   * <p>It happens sometimes after screen state changes, the input focus changes but we don't
   * receive {@link AccessibilityEvent#TYPE_VIEW_FOCUSED} event. e.g. Edit an edit field, lock and
   * unlock the phone. In that case we should manually grab the input focused node from the node
   * tree and notify {@link GlobalVariables}.
   */
  @Override
  public boolean onScreenStateChanged(ScreenState screenState, EventId eventId) {
    initLastEditableFocusForGlobalVariables();
    return false;
  }

  /**
   * Finds input focused edit text for {@link GlobalVariables}.
   *
   * <p>This method handles the case when input focus changes but TalkBack doesn't receive
   * TYPE_VIEW_FOCUSED events. It's is used in the following two use cases:
   *
   * <ul>
   *   <li>When TalkBack is turned on with an edit text already input focused.
   *   <li>When a window with input focused edit text is brought to foreground.
   * </ul>
   */
  public void initLastEditableFocusForGlobalVariables() {
    // Asking for the input focus waits for the app, up to 5 seconds when it is busy, such as a
    // large web page building its nodes. The lookup runs on its own thread; a quick answer is
    // used at once, as before, and a late one when it comes, unless newer focus came first.
    int generation = ++inputFocusGeneration;
    if (lastEventFromSandFly || ownWindowIds.contains(focusFinder.inputFocusWindowId())) {
      // SandFly's own windows answer on this thread, so a lookup on another would wait for it,
      // such as when SandFly's menu or settings have input focus after an app's focus event.
      applyInputFocus(focusFinder.findFocusCompat(FOCUS_INPUT));
      return;
    }
    InputFocusLookup lookup = new InputFocusLookup();
    inputFocusLookups.execute(
        () -> {
          lookup.node = focusFinder.findFocusCompat(FOCUS_INPUT);
          lookup.done.countDown();
          mainHandler.post(
              () -> {
                if (!lookup.applied && generation == inputFocusGeneration) {
                  applyInputFocus(lookup.node);
                }
              });
        });
    try {
      if (lookup.done.await(INPUT_FOCUS_WAIT_MS, TimeUnit.MILLISECONDS)) {
        lookup.applied = true;
        applyInputFocus(lookup.node);
      } else {
        LogUtils.w(TAG, "Input focus lookup slower than %d ms; applied when it ends", INPUT_FOCUS_WAIT_MS);
      }
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  private void applyInputFocus(@Nullable AccessibilityNodeInfoCompat currentInputFocus) {
    LogUtils.v(
        TAG,
        "initLastEditableFocusForGlobalVariables() : currentInputFocus: %s",
        currentInputFocus);
    inputFocusIsEditable = isEditField(currentInputFocus);
    updateInputFocusedNodeInGlobalVariables(currentInputFocus);
  }

  /** One lookup of the input focus, shared by its thread and the main thread. */
  private static final class InputFocusLookup {
    final CountDownLatch done = new CountDownLatch(1);
    volatile @Nullable AccessibilityNodeInfoCompat node;
    // Main thread only.
    boolean applied;
  }

  /** How long the main thread waits for the input focus before going on without it. */
  private static final long INPUT_FOCUS_WAIT_MS = 300;

  private final ExecutorService inputFocusLookups =
      Executors.newSingleThreadExecutor(
          runnable -> {
            Thread thread = new Thread(runnable, "InputFocusLookup");
            thread.setDaemon(true);
            return thread;
          });

  private final Handler mainHandler = new Handler(Looper.getMainLooper());

  /** Counts focus updates, so that a late lookup doesn't replace newer focus. Main thread only. */
  private int inputFocusGeneration;

  /** Whether the last event came from SandFly's own windows. */
  private boolean lastEventFromSandFly;

  /** Windows that SandFly's events came from, newest last. Main thread only. */
  private final LinkedHashSet<Integer> ownWindowIds = new LinkedHashSet<>();

  /** SandFly's windows remembered at once; window ids aren't reused. */
  private static final int MAX_OWN_WINDOWS = 16;

  private void rememberOwnWindow(int windowId) {
    if (windowId == AccessibilityWindowInfoUtils.WINDOW_ID_NONE || !ownWindowIds.add(windowId)) {
      return;
    }
    Iterator<Integer> oldest = ownWindowIds.iterator();
    while (ownWindowIds.size() > MAX_OWN_WINDOWS && oldest.hasNext()) {
      oldest.next();
      oldest.remove();
    }
  }

  /** Returns whether the node with input focus, as last seen, is an edit field. */
  public boolean isInputFocusEditable() {
    return inputFocusIsEditable;
  }

  private static boolean isEditField(@Nullable AccessibilityNodeInfoCompat node) {
    return (node != null)
        && (node.isEditable() || (Role.getRole(node) == Role.ROLE_EDIT_TEXT));
  }

  private void handleViewInputFocusedEvent(AccessibilityEvent event, EventId eventId) {
    // Newer than any lookup still running.
    inputFocusGeneration++;
    AccessibilityNodeInfoCompat sourceNode = AccessibilityNodeInfoUtils.toCompat(AccessibilityEventUtils.getSource(event));
    if (sourceNode == null) {
      // Invalid TYPE_VIEW_FOCUSED event.
      return;
    }

    // A navigation bar button can take input focus while text is edited, such as after a paste.
    // Accessibility focus must stay in the edit field.
    if (LiftToActivate.isNavigationBarButton(
        sourceNode.getPackageName(), sourceNode.getViewIdResourceName())) {
      LogUtils.d(TAG, "Ignore TYPE_VIEW_FOCUSED event from a navigation bar button.");
      return;
    }

    // Some on-screen keyboard keys take input focus when tapped, while text still goes to the edit
    // field.
    if (!AccessibilityWindowInfoUtils.isImeWindow(
        AccessibilityNodeInfoUtils.getWindow(sourceNode))) {
      inputFocusIsEditable = isEditField(sourceNode);
    }
    updateInputFocusedNodeInGlobalVariables(sourceNode);

    if (isFromSavedFocusAction(event)) {
      clearFocusActionRecord();
    } else if (isInSwipeScrolledList(event, sourceNode)) {
      // Backtalk focuses the next item before a swipe's scroll ends. Some lists move input focus
      // when their scroll ends, such as Recents, which focuses the centered task. Following it
      // would undo the swipe.
      LogUtils.d(TAG, "Ignore TYPE_VIEW_FOCUSED event from a list a swipe has just scrolled.");
    } else if (!conflictWithFocusActionRecord(event)) {
      // In case when the user navigate very fast on android TV devices for multiple times, the
      // result TYPE_VIEW_FOCUSED events might come delayed. At the meantime,
      // inputFocusActionRecord will be overridden with the last navigation action. If performing
      // all the navigation actions, we receive the events result from first navigation action, we
      // might incorrectly sync accessibility focus to it, which leads to focus jumping back
      // around. Thus we don't try to sync focus if the event might have conflicts with cached
      // inputFocusActionRecord.

      AccessibilityNodeInfoCompat a11yFocusableNode =
          getA11yFocusableNodeFromInputFocusedNode(sourceNode);
      if (a11yFocusableNode != null
          && followsInputFocus(event)
          && !SplitScreen.isInUnfocusedApp(sourceNode)) {
        targetViewChangeListener.onViewTargeted(eventId, event, a11yFocusableNode);
      }
    }
  }

  /**
   * Returns whether accessibility focus should follow this input focus change. With "Move focus
   * to new windows" off, it follows only input focus moved by a key, such as with a D-pad or Tab,
   * and not input focus that an app moves by itself.
   */
  private static boolean followsInputFocus(AccessibilityEvent event) {
    return FocusProcessorForScreenStateChange.focusesNewWindows()
        || (event.getEventTime() - lastKeyDownTime < INPUT_FOCUS_ACTION_TIMEOUT);
  }

  /**
   * Returns {@code true} if the inputFocusActionRecord is valid, and we're still trying to match it
   * with TYPE_VIEW_FOCUSED event.
   */
  private boolean conflictWithFocusActionRecord(AccessibilityEvent event) {
    return !isLastFocusActionHandled()
        && (event.getEventTime() - actorState.getInputFocusActionRecord().actionTime
            < INPUT_FOCUS_ACTION_TIMEOUT);
  }

  /**
   * Returns {@code true} if {@code sourceNode} is inside a list that a swipe is scrolling, or
   * scrolled less than {@link #INPUT_FOCUS_ACTION_TIMEOUT} ms before the event.
   */
  private boolean isInSwipeScrolledList(
      AccessibilityEvent event, AccessibilityNodeInfoCompat sourceNode) {
    AutoScrollActor.StateReader scrollerState = actorState.getScrollerState();
    return isInSwipeScrolledList(event, sourceNode, scrollerState.get())
        || isInSwipeScrolledList(event, sourceNode, scrollerState.getFinishedScrollActionRecord());
  }

  private static boolean isInSwipeScrolledList(
      AccessibilityEvent event,
      AccessibilityNodeInfoCompat sourceNode,
      @Nullable ScrollActionRecord record) {
    if (record == null || record.userAction != ScrollActionRecord.ACTION_AUTO_SCROLL) {
      return false;
    }
    long timeDiff = event.getEventTime() - record.autoScrolledTime;
    return (timeDiff >= 0L)
        && (timeDiff < INPUT_FOCUS_ACTION_TIMEOUT)
        && AccessibilityNodeInfoUtils.hasAncestor(sourceNode, record.getScrolledNode());
  }

  // TODO: This method is majorly from ProcessorFocusAndSingleTap.setFocusOnView().
  // Some logic is deleted/changed. We need to keep an eye on TalkBack behavior, especially for
  // REFERTO and REFERTO. We need to test this feature on TV because TV is
  // very sensitive to input focus.
  // TODO: Move the logic below into FocusProcessorForSynchronization.
  private static @Nullable AccessibilityNodeInfoCompat getA11yFocusableNodeFromInputFocusedNode(
      AccessibilityNodeInfoCompat eventSourceNode) {
    /* Ignore it when the event is sent from a collection container.
     *
     * There are three common TYPE_VIEW_FOCUSED events that are not under TalkBack's control:
     *   1. Input focus changes when navigating with D-pad on bluetooth keyboard.
     *   2. When opening a new window or fragment, the collection(list/grid) gains input focus.
     *   3. Developers manually set input focus onto some node.
     *
     * The 2nd case is very annoying because it disrupts the "initial focus" feature.
     * We should prevent FocusManager from syncing focus when the event is sent from a collection.
     * Logically this won't affect use case 1 and 3 too much: In use case 1, TalkBack usually
     * receives TYPE_VIEW_SELECTED event from collection, or directly receive TYPE_VIEW_FOCUSED
     * event from collection  item. In use case 3, developer should sent TYPE_VIEW_FOCUSED event
     * from collection item to indicate which item to be focused.
     */
    @RoleName int role = Role.getRole(eventSourceNode);
    if (role == Role.ROLE_LIST || role == Role.ROLE_GRID) {
      LogUtils.d(TAG, "Ignore TYPE_VIEW_FOCUSED event from a collection.");
      return null;
    }

    if (!AccessibilityNodeInfoUtils.shouldFocusNode(eventSourceNode)) {
      return null;
    }
    return eventSourceNode;
  }

  /**
   * Handles the case when a view in selected.
   *
   * <p>Only items in {@link android.widget.AdapterView} to be selected. When an item is selected,
   * we received multiple events from the AdapterView, item container layout view, and some control
   * widgets. We only care about the event from the selected child node, and ignore other events.
   */
  private void handleViewSelectedEvent(AccessibilityEvent event, EventId eventId) {
    AccessibilityNodeInfoCompat selectedNode = getSelectedItemFromAdapterView(event);
    if (selectedNode != null
        && AccessibilityNodeInfoUtils.shouldFocusNode(selectedNode)
        && followsInputFocus(event)) {
      // Selected items can report a scroll-induced selection late, just like input focus.
      // Keep navigation that already placed focus after this event was generated.
      if (isOwnSelection(event, selectedNode)) {
        LogUtils.d(TAG, "Ignore TYPE_VIEW_SELECTED event from a row SandFly selected to scroll.");
        return;
      }
      if (selectionSuperseded(event, selectedNode)) {
        LogUtils.d(TAG, "Ignore TYPE_VIEW_SELECTED event superseded by a swipe in the same list.");
        return;
      }
      targetViewChangeListener.onViewTargeted(eventId, event, selectedNode);
    }
  }

  private boolean selectionSuperseded(
      AccessibilityEvent event, AccessibilityNodeInfoCompat selected) {
    if (actorState == null
        || actorState.getFocusHistory() == null || actorState.getScrollerState() == null) {
      return false;
    }
    FocusActionRecord move = actorState.getFocusHistory().getLastFocusActionRecord();
    if (move == null) {
      return false;
    }
    AutoScrollActor.StateReader scrolls = actorState.getScrollerState();
    return selectionSuperseded(event.getEventTime(), selected, lastKeyDownTime, move, scrolls.get())
        || selectionSuperseded(event.getEventTime(), selected, lastKeyDownTime, move,
            scrolls.getFinishedScrollActionRecord());
  }

  @VisibleForTesting
  static boolean selectionSuperseded(
      long eventTime,
      AccessibilityNodeInfoCompat selected,
      long keyTime,
      FocusActionRecord move,
      @Nullable ScrollActionRecord scroll) {
    if (scroll == null || scroll.userAction != ScrollActionRecord.ACTION_AUTO_SCROLL
        || selected.isFocused() || selected.isEditable()
        || eventTime < scroll.autoScrolledTime
        || eventTime - scroll.autoScrolledTime >= INPUT_FOCUS_ACTION_TIMEOUT
        || keyTime >= scroll.autoScrolledTime || move.getActionTime() <= eventTime) {
      return false;
    }
    FocusActionInfo info = move.getExtraInfo();
    if (info.sourceAction != FocusActionInfo.LOGICAL_NAVIGATION
        || info.navigationAction == null
        || info.navigationAction.actionType != NavigationAction.DIRECTIONAL_NAVIGATION
        || info.navigationAction.inputMode != INPUT_MODE_TOUCH) {
      return false;
    }
    AccessibilityNodeInfoCompat focused = move.getFocusedNode();
    AccessibilityNodeInfoCompat list = scroll.getScrolledNode();
    return list != null && !focused.equals(selected)
        && focused.getWindowId() == selected.getWindowId()
        && AccessibilityNodeInfoUtils.hasAncestor(selected, list)
        && AccessibilityNodeInfoUtils.hasAncestor(focused, list);
  }

  /** Gets the source selected item from the AdapterView. */
  private static @Nullable AccessibilityNodeInfoCompat getSelectedItemFromAdapterView(
      AccessibilityEvent event) {
    AccessibilityNodeInfoCompat sourceNode = AccessibilityNodeInfoUtils.toCompat(AccessibilityEventUtils.getSource(event));
    if (sourceNode == null) {
      return null;
    }

    if (!sourceNode.isSelected() || !AccessibilityNodeInfoUtils.isTopLevelScrollItem(sourceNode)) {
      return null;
    }
    return sourceNode;
  }

  private boolean isFromSavedFocusAction(AccessibilityEvent event) {
    if (isLastFocusActionHandled()) {
      return false;
    }
    AccessibilityNodeInfoCompat node = AccessibilityNodeInfoUtils.toCompat(AccessibilityEventUtils.getSource(event));
    if (node == null) {
      return false;
    }
    long timeDiff = event.getEventTime() - actorState.getInputFocusActionRecord().actionTime;
    boolean isFromFocusAction =
        ((timeDiff >= 0L) && (timeDiff < INPUT_FOCUS_ACTION_TIMEOUT))
            && node.equals(actorState.getInputFocusActionRecord().inputFocusedNode);

    return isFromFocusAction;
  }

  private boolean isLastFocusActionHandled() {
    return (actorState.getInputFocusActionRecord() == null)
        || (actorState.getInputFocusActionRecord().actionTime <= lastFocusActionHandleUptimeMs);
  }

  /** Marks focus-action as handled, without writing to actor-state. */
  private void clearFocusActionRecord() {
    if (actorState.getInputFocusActionRecord() != null) {
      lastFocusActionHandleUptimeMs = actorState.getInputFocusActionRecord().actionTime;
    }
  }

  /**
   * Updates {@code lastTextEditIsPassword} in {@link GlobalVariables}.
   *
   * @param inputFocusedNode Current input focused node. Set to {@code null} if there is no input
   *     focus on screen.
   */
  private void updateInputFocusedNodeInGlobalVariables(
      @Nullable AccessibilityNodeInfoCompat inputFocusedNode) {
    if (isEditField(inputFocusedNode)) {
      globalVariables.setLastTextEditIsPassword(inputFocusedNode.isPassword());
    }
    // Don't update the field if non-edittext node is grabbing the input focus.
    // Some on-screen keyboard keys take input focus when tapped, but we still want the last
    // text-edit to remain the same.
  }
}
