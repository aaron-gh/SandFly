/*
 * Copyright (C) 2017 The Android Open Source Project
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

import static android.view.accessibility.AccessibilityNodeInfo.FOCUS_ACCESSIBILITY;
import static android.view.accessibility.AccessibilityNodeInfo.FOCUS_INPUT;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Focus.Action.INITIAL_FOCUS_FIRST_CONTENT;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Focus.Action.INITIAL_FOCUS_FOLLOW_INPUT;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Focus.Action.INITIAL_FOCUS_RESTORE;

import android.accessibilityservice.AccessibilityService;
import android.graphics.Rect;
import android.os.Build;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import androidx.annotation.VisibleForTesting;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.ActorStateWritable;
import io.github.aaron_gh.sandfly.screenreader.CursorGranularityManager;
import io.github.aaron_gh.sandfly.screenreader.Feedback;
import io.github.aaron_gh.sandfly.screenreader.Feedback.Focus;
import io.github.aaron_gh.sandfly.screenreader.Pipeline;
import io.github.aaron_gh.sandfly.screenreader.SandFlyService;
import io.github.aaron_gh.sandfly.screenreader.TouchInteractionMonitor;
import io.github.aaron_gh.sandfly.screenreader.actor.helper.FocusActorHelper;
import io.github.aaron_gh.sandfly.screenreader.gesture.HoverlessWindows;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.AccessibilityFocusMonitor;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.FocusFeedbackMapper;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.FocusProcessorForScreenStateChange;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.SheetsGrid;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.FocusProcessorForLogicalNavigation;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.TraversalTreeCache;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.interpreter.ScreenState;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.interpreter.ScreenStateMonitor;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.AccessibilityFocusActionHistory;
import io.github.aaron_gh.sandfly.screenreader.interpreters.AccessibilityFocusInterpreter;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.AccessibilityFocusActionHistory.ActivatedItem;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.AccessibilityFocusActionHistory.WindowIdentifier;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionInfo;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionRecord;
import io.github.aaron_gh.sandfly.screenreader.report.ReportNotes;
import io.github.aaron_gh.sandfly.screenreader.web.BrowseBuffers;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.AccessibilityServiceCompatUtils;
import io.github.aaron_gh.sandfly.utils.AccessibilityWindowInfoUtils;
import io.github.aaron_gh.sandfly.utils.ConcurrentNodeQueries;
import io.github.aaron_gh.sandfly.utils.Filter;
import io.github.aaron_gh.sandfly.utils.FocusFinder;
import io.github.aaron_gh.sandfly.utils.FormFactorUtils;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.utils.WebInterfaceUtils;
import io.github.aaron_gh.sandfly.utils.input.CursorGranularity;
import io.github.aaron_gh.sandfly.utils.input.WindowEventInterpreter;
import io.github.aaron_gh.sandfly.utils.monitor.InputModeTracker;
import io.github.aaron_gh.sandfly.utils.output.LowLatencyAudio;
import io.github.aaron_gh.sandfly.utils.traversal.OrderedTraversalStrategy;
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy;
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategyUtils;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

/** Helps FocusActor execute focus actions. */
// TODO: Merge FocusActor with FocusManagerInternal.
public class FocusManagerInternal {

  private static final String TAG = "FocusManagerInternal";

  // How long after an app starts recording focus is left alone when the app changes its controls.
  private static final long RECORDING_START_MS = 5000;

  ////////////////////////////////////////////////////////////////////////////////////////////////
  // Member variables

  private final AccessibilityService service;
  private final FocusFinder focusFinder;
  private final ScreenStateMonitor.State screenState;

  @VisibleForTesting protected boolean muteNextFocus = false;

  /** Whether every focus set is silent, as while Continuous copy collects the items' text. */
  private boolean muteFocus = false;

  /** Writable focus-history. */
  private final AccessibilityFocusActionHistory history;

  /** Actor-state passed in from pipeline, which encapsulates {@code history}. */
  private ActorStateWritable actorState;

  private final AccessibilityFocusMonitor accessibilityFocusMonitor;

  private Pipeline.FeedbackReturner pipeline;

  // To avoid the endless repeat of Ensure A11y focus-on-screen, the [sourceAction] is recorded and
  // validate before doing so. In case the focused node disappears by user's operation but framework
  // does not report the a11y focus clear, the ensure focus procedure will escape unexpectedly. Here
  // the new flag to determine the validity of source action; suppose when user touch the screen,
  // the ensure focus would need perform again.
  private boolean skipRefocus = false;

  // An app that draws an item again and again, as Facebook does while images load, takes focus off
  // it each time. Focus returns to the same item this many times between touches.
  private static final int MAX_SAME_ITEM_RESTORES = 3;
  private int sameItemRestores = 0;

  // One UI Home answers each read 0.3 to 0.9 seconds late while it draws its Apps screen or Home
  // screen, and the search for the item to focus read its pages on the main thread, holding up the
  // touch that followed. Focus is then placed once the app answers again, which is checked on a
  // worker thread for at most LATE_ANSWER_WAIT_MS.
  private static final long LATE_ANSWER_WAIT_MS = 50;

  // Late answers waited for in a row before the search reads on the main thread anyway.
  private static final int MAX_LATE_ANSWER_WAITS = 3;

  // A late answer is no longer waited for after this long. Android stops waiting after 5 seconds.
  private static final long LATE_ANSWER_EXPIRY_MS = 6_000;

  private int lateAnswerWaits = 0;
  private long lateAnswerSinceMs = -1;

  ////////////////////////////////////////////////////////////////////////////////////////////////
  // Construction methods

  public FocusManagerInternal(
      AccessibilityService service,
      FocusFinder focusFinder,
      ScreenStateMonitor.State screenState,
      AccessibilityFocusActionHistory history,
      AccessibilityFocusMonitor accessibilityFocusMonitor) {
    this.service = service;
    this.focusFinder = focusFinder;
    this.screenState = screenState;
    this.history = history;
    this.accessibilityFocusMonitor = accessibilityFocusMonitor;
  }

  public void setActorState(ActorStateWritable actorState) {
    this.actorState = actorState;
  }

  public void setPipeline(Pipeline.FeedbackReturner pipeline) {
    this.pipeline = pipeline;
  }

  /** Told when accessibility focus has been set, before the app's focus event for it arrives. */
  public interface FocusSetListener {
    /**
     * Told just before the focus action on {@code node}, which waits for the app. Returns whether
     * the focus was spoken now. If it was, {@link #onAccessibilityFocusNotSet} follows when the
     * action fails.
     *
     * @param actionTime when the focus action started, as for {@link #onAccessibilityFocusSet}
     */
    default boolean beforeAccessibilityFocusSet(
        AccessibilityNodeInfoCompat node,
        FocusActionInfo info,
        @Nullable EventId eventId,
        long actionTime) {
      return false;
    }

    /**
     * @param actionTime when the focus action started, in {@link SystemClock#uptimeMillis()} time,
     *     before the app could send its focus event for it
     */
    void onAccessibilityFocusSet(
        AccessibilityNodeInfoCompat node,
        FocusActionInfo info,
        @Nullable EventId eventId,
        long actionTime);

    /** Told when the focus action on {@code node}, spoken before it, failed. */
    default void onAccessibilityFocusNotSet(AccessibilityNodeInfoCompat node) {}
  }

  private @Nullable FocusSetListener focusSetListener;

  public void setFocusSetListener(@Nullable FocusSetListener listener) {
    focusSetListener = listener;
  }

  ////////////////////////////////////////////////////////////////////////////////////////////////
  // Methods

  public void setMuteNextFocus() {
    muteNextFocus = true;
  }

  /** Makes every focus set silent until called with false. */
  public void setMuteFocus(boolean mute) {
    muteFocus = mute;
  }

  public void renewEnsureFocus() {
    skipRefocus = false;
    sameItemRestores = 0;
    lateAnswerWaits = 0;
  }

  /**
   * Tries to set accessibility focus on the given node. It's used by {@link FocusActor} to set
   * accessibility focus.
   *
   * <p>This method attempts to focus the node only when the node is not accessibility focus or when
   * {@code forceRefocusIfAlreadyFocused} is {@code true}.
   *
   * @param node Node to be focused.
   * @param forceRefocusIfAlreadyFocused Whether we should perform ACTION_ACCESSIBILITY_FOCUS if the
   *     node is already accessibility focused.
   * @param eventId The EventId for performance tracking.
   * @return Whether the node is already accessibility focused or we successfully put accessibility
   *     focus on the node.
   */
  boolean setAccessibilityFocus(
      @NonNull AccessibilityNodeInfoCompat node,
      boolean forceRefocusIfAlreadyFocused,
      @NonNull FocusActionInfo focusActionInfo,
      @Nullable EventId eventId) {
    history.cancelPendingWebBoundaryNavigation();
    SheetsGrid.onFocusAction(focusActionInfo.sourceAction);
    if (focusActionInfo.sourceAction == FocusActionInfo.LOGICAL_NAVIGATION) {
      // Keyboard and braille display users never touch the screen between such restores.
      sameItemRestores = 0;
    }
    if (isAccessibilityFocused(node)) {
      // The isAccessibilityFocused() method for a node inside a WebView sometimes does not work
      // correctly, so always clearing a11y focus then performing an a11y focused action on the node
      // to ensure the Talkback focus indicator can move to the expected node.
      if (forceRefocusIfAlreadyFocused || WebInterfaceUtils.isWebContainer(node)) {
        pipeline.returnFeedback(
            eventId,
            Feedback.nodeAction(
                node, AccessibilityNodeInfoCompat.ACTION_CLEAR_ACCESSIBILITY_FOCUS));
      } else {
        return true;
      }
    }

    // Setting input focus first to decrease lag between a11y focus moving and input focus moving.
    boolean shouldSyncInputFocus =
        FocusActorHelper.shouldSyncInputFocusToAccessibilityFocus(service, node, focusActionInfo);
    if (shouldSyncInputFocus) {
      setFocus(eventId, node);
    }

    boolean isAccessibilityFocusActionPerformedSuccessfully =
        performAccessibilityFocusActionInternal(
            node, focusActionInfo, eventId, /* maySpeakFirst= */ !shouldSyncInputFocus);
    if (isAccessibilityFocusActionPerformedSuccessfully) {
      silentPageTurnFocus = continuesSilentPageTurn(focusActionInfo) ? node : null;
    }
    if (isAccessibilityFocusActionPerformedSuccessfully
        && !shouldSyncInputFocus
        && FocusActorHelper.shouldClearFocusAfterSetAccessibilityFocus(service, focusActionInfo)) {
      clearFocus(eventId, /* includeEditable= */ false);
    }
    return isAccessibilityFocusActionPerformedSuccessfully;
  }

  void completePendingWebFocus(@NonNull AccessibilityNodeInfoCompat pivot) {
    if (pivot.isAccessibilityFocused() && WebInterfaceUtils.supportsWebActions(pivot)) {
      history.completePendingWebFocusFromPivot(pivot);
    }
  }

  void updateFocusHistory(
      @NonNull AccessibilityNodeInfoCompat pivot, @NonNull FocusActionInfo focusActionInfo,
      long actionTime) {
    if (WebInterfaceUtils.supportsWebActions(pivot)
        && focusActionInfo.navigationAction != null
        && (focusActionInfo.navigationAction.shouldContinueOutsideWeb
            || focusActionInfo.navigationAction.originalNavigationGranularity
                == CursorGranularity.DEFAULT)) {
      // The browser sends the actual target in its focus event. Looking it up immediately
      // reads the old cached focus, refreshes it, and builds a path before that event clears
      // the cache again. Wait for the event for default navigation and moves through focusable items.
      history.onPendingWebNavigationAction(
          updateFocusActionInfoIfNecessary(focusActionInfo, null), actionTime,
          screenState.getStableScreenState(), pivot);
      return;
    }
    // Cache the accessibility focus action history.
    long currentTime = SystemClock.uptimeMillis();
    AccessibilityNodeInfoCompat newFocus = focusFinder.findFocusCompat(FOCUS_ACCESSIBILITY);

    LogUtils.d(
        TAG,
        "Navigate in web:result=%s\nNode:%s\nFocusActionInfo:%s",
        newFocus,
        pivot,
        focusActionInfo);

    FocusActionInfo updatedFocusActionInfo =
        updateFocusActionInfoIfNecessary(focusActionInfo, newFocus);

    if (newFocus == null || pivot.equals(newFocus)) {
      // The focus should have been changed, otherwise we have to wait for the next
      // TYPE_VIEW_ACCESSIBILITY_FOCUSED event to get the correct focused node.
      // Usually this logic will not be invoked. A known case for this is navigating in Firefox.
      history.onPendingAccessibilityFocusActionOnWebElement(
          updatedFocusActionInfo, currentTime, screenState.getStableScreenState());
    } else {
      history.onAccessibilityFocusAction(
          newFocus, updatedFocusActionInfo, currentTime, screenState.getStableScreenState());
    }
  }

  /**
   * Checks the accessibility focus on the current screen. If no focused is found, requests the
   * initial focus by the following order:
   *
   * <ol>
   *   <li>Restore focus from the last focus record
   *   <li>Restore focus on the active window
   *   <li>Input focus on editable view (or any view on TV).
   *   <li>The first non-title content on the active window.
   * </ol>
   */
  boolean ensureAccessibilityFocusOnScreen(EventId eventId) {
    // Restoring the last focus and its failover to INITIAL_FOCUS_RESTORE both seek the node of the
    // last focus record. The search is not repeated while the change is handled.
    history.startRefocus();
    try {
      return ensureFocusOnScreen(eventId);
    } finally {
      history.endRefocus();
    }
  }

  private boolean ensureFocusOnScreen(EventId eventId) {
    final String subTag = "EnsureOnScreen";
    if (pipeline == null
        || !screenState.areMainWindowsStable()
        || screenState.getStableScreenState() == null) {
      LogUtils.d(TAG, String.format("%s: Return, windows are not stable yet.", subTag));
      return false;
    }

    // Before the window change settles: placed now, the item is kept by the window change.
    if (restoreActivatedItemAfterBack(eventId)) {
      return true;
    }

    ScreenState state = screenState.getStableScreenState();
    long windowEventInterpreterDelayTimeMs =
        SystemClock.uptimeMillis() - state.getScreenTransitionStartTime();
    if (windowEventInterpreterDelayTimeMs <= WindowEventInterpreter.getWindowChangeDelayMs()) {
      LogUtils.d(TAG, String.format("%s: Return, the initial focus is not stable yet.", subTag));
      return false;
    }

    if (focusFinder.findFocusCompat(FOCUS_ACCESSIBILITY) != null) {
      // Has focus on screen.
      LogUtils.d(TAG, String.format("%s: Return, accessibility focus is already there.", subTag));
      return true;
    }

    if (AccessibilityFocusInterpreter.isPageTurnSettling()) {
      // The page turn moves focus onto the new page, without speaking, once its scroll settles.
      LogUtils.d(TAG, String.format("%s: Return, a page turn is still to focus an item.", subTag));
      return false;
    }

    if (FocusProcessorForLogicalNavigation.swipeScrollPending()) {
      LogUtils.d(TAG, String.format("%s: Return, a swipe's scroll is still to focus an item.", subTag));
      return false;
    }
    // Scrolling ahead moved the focused item off screen; the next swipe goes on from it.
    AccessibilityWindowInfo activeWindow = state.getActiveWindow();
    if (activeWindow != null
        && TraversalTreeCache.continuesAfterScrolledAway(activeWindow.getId())) {
      LogUtils.d(TAG, String.format("%s: Return, the focused item was scrolled ahead.", subTag));
      return false;
    }

    // An app changing its controls as it starts recording, such as a voice message's record button
    // giving way to the recording's controls, would otherwise get focus placed elsewhere and
    // spoken, into the recording. Only then: a call or a recording in the background goes on for
    // long, while focus lost in another app should come back.
    if (LowLatencyAudio.startedRecordingWithin(RECORDING_START_MS)
        || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
            && TouchInteractionMonitor.isTouchPassedToApp())) {
      LogUtils.d(TAG, String.format("%s: Return, an app records or has the touch.", subTag));
      return false;
    }

    // Typing can take focus off the text field, such as when a new line makes the field taller.
    if (refocusEditField(eventId)) {
      return true;
    }

    if (keepFocusOnSheetsCell(eventId)) {
      return true;
    }

    if (!FocusProcessorForScreenStateChange.focusesNewWindows()) {
      // Only replace focus that was lost on this screen, such as when the focused item is removed.
      return focusedSinceScreenChange(state)
          && !waitsForLateAnswer(eventId)
          && requestA11yFocusFromLastFocusRecord(eventId);
    }

    // On TV, we only try to follow input focus.
    if (FormFactorUtils.isAndroidTv()) {
      return pipeline.returnFeedback(
          Feedback.create(eventId, toFeedbackPart(INITIAL_FOCUS_FOLLOW_INPUT, state)));
    }

    if (waitsForLateAnswer(eventId)) {
      return false;
    }

    // TODO: Consider to use the information of subtree change event to find the
    // initial focus.

    // Try to generate the focus on the same window with the last focused node. It avoids the focus
    // jumping to another window after a node tree changed. (Especially on IME windows.)
    if (requestA11yFocusFromLastFocusRecord(eventId)) {
      return true;
    }

    ArrayList<Feedback.Part> feedbackFailovers = new ArrayList<>();
    // If couldn't get the last focus record, find the initial focus in the same way with handling
    // window changes.
    feedbackFailovers.add(
        toFeedbackPart(INITIAL_FOCUS_RESTORE, screenState.getStableScreenState()));
    feedbackFailovers.add(
        toFeedbackPart(INITIAL_FOCUS_FOLLOW_INPUT, screenState.getStableScreenState()));
    feedbackFailovers.add(
        toFeedbackPart(INITIAL_FOCUS_FIRST_CONTENT, screenState.getStableScreenState()));

    return pipeline.returnFeedback(Feedback.create(eventId, feedbackFailovers));
  }

  /** Indexes of the search results of {@link #findActivatedItem}, for problem reports. */
  private static final int SEARCH_STOPPED = 0;

  private static final int SEARCH_SAME_KIND = 1;

  private static final int SEARCH_SAME_LABEL = 2;

  private static final int SEARCH_READ = 3;

  private static final int SEARCH_STATS = 4;

  /**
   * Logs {@code format} with {@code args} at Debug level and notes it for problem reports, which
   * get it whatever the log level is. Notes name no texts of items, only their kinds.
   */
  private static void noteBack(String format, Object... args) {
    String text = String.format(Locale.ROOT, format, args);
    LogUtils.d(TAG, "%s", text);
    ReportNotes.focusAfterBack.add(text);
  }

  private static int lineCount(String text) {
    int lines = 1;
    for (int i = 0; i < text.length(); i++) {
      if (text.charAt(i) == '\n') {
        lines++;
      }
    }
    return lines;
  }

  /** Most nodes read to find an activated list item again after Back. */
  private static final int MAX_ACTIVATED_ITEM_NODES = 2000;

  /**
   * Finding an activated list item again stops after this long in total for one Back. Right after a
   * Back, each item is a request to the app, and a file list can take over 100 ms to read.
   */
  private static final long MAX_ACTIVATED_ITEM_SEARCH_MS = 250;

  /** Each search after a Back may take this long, however long the searches before it took. */
  private static final long MIN_ACTIVATED_ITEM_SEARCH_MS = 60;

  /** The Back that {@link #activatedItemSearchMs} is for. */
  private long activatedItemSearchBackTime = -1;

  /** How long the searches for an activated item have taken since the Back. */
  private long activatedItemSearchMs;

  /** Descendants read for an item label, and how deep. */
  private static final int MAX_LABEL_NODES = 16;

  private static final int MAX_LABEL_DEPTH = 3;

  /**
   * Returns {@code item} described to be found again after Back, or null when it is not in a list
   * or has no text.
   */
  @Nullable ActivatedItem describeActivatedItem(
      @Nullable AccessibilityNodeInfoCompat item) {
    if (item == null
        || item.getClassName() == null
        || !AccessibilityNodeInfoUtils.isInCollection(item)) {
      noteBack(
          "Activated item not kept for Back: not in a list, class %s",
          (item == null) ? null : item.getClassName());
      return null;
    }
    String label = itemLabel(item);
    if (label == null) {
      noteBack("Activated item not kept for Back: no text, class %s", item.getClassName());
      return null;
    }
    Rect bounds = new Rect();
    item.getBoundsInScreen(bounds);
    return new ActivatedItem(
        item.getWindowId(),
        item.getClassName().toString(),
        item.getViewIdResourceName(),
        label,
        bounds.centerY());
  }

  /** Keeps {@code item}, a list item just activated, to focus it again after Back. */
  void onItemActivated(@NonNull ActivatedItem item) {
    noteBack(
        "Activated list item kept for Back: window %d, class %s, view ID %s, text of %d lines",
        item.windowId, item.className, item.viewId, lineCount(item.label));
    history.onItemActivated(item);
  }

  /** Notes a Back, before it runs. */
  void onBack() {
    AccessibilityNodeInfoCompat focus = focusFinder.findFocusCompat(FOCUS_ACCESSIBILITY);
    int windowId = -1;
    if (focus != null) {
      windowId = focus.getWindowId();
    } else {
      ScreenState state = screenState.getStableScreenState();
      AccessibilityWindowInfo active = (state == null) ? null : state.getActiveWindow();
      if (active != null) {
        windowId = active.getId();
      }
    }
    List<Integer> windowIds = new ArrayList<>();
    for (AccessibilityWindowInfo window : AccessibilityServiceCompatUtils.getWindows(service)) {
      windowIds.add(window.getId());
    }
    history.onBack(
        SystemClock.uptimeMillis(),
        windowId,
        focus,
        (focus == null) ? null : itemLabel(focus),
        windowIds.isEmpty() ? null : windowIds);
  }

  /**
   * Notes a Back that an app runs itself, such as SandFly's settings showing the screen before,
   * unless a Back that SandFly ran or saw still waits for its list and the app hasn't run it yet:
   * that Back is the same one. Backs from the navigation bar or the system Back gesture don't
   * reach SandFly otherwise. Each Back the app runs after that is a new one, such as Navigate up
   * used twice in a row.
   */
  void onBackInApp() {
    if (history.takePendingBackForApp(SystemClock.uptimeMillis())) {
      return;
    }
    noteBack("Back run by the app");
    onBack();
    history.onBackRunByApp();
  }

  /** Ends the pending Back, given up before it ran, without dropping an activated item. */
  void onBackCancelled() {
    history.cancelBack();
  }

  /**
   * Within {@link AccessibilityFocusActionHistory#RESTORE_AFTER_BACK_MS} of a Back, focuses the
   * list item activated before in the same window, as when an app shows a folder's list again in
   * place of the subfolder's. Focus is left alone when it was moved by the user after the Back,
   * when it is in another window, or when it is still on a list item that shows what it showed at
   * the Back, as the list has not changed yet.
   *
   * @return true if focus was placed on the item
   */
  boolean restoreActivatedItemAfterBack(EventId eventId) {
    long now = SystemClock.uptimeMillis();
    if (pipeline == null
        || !history.isBackPending(now)
        || !FocusProcessorForScreenStateChange.focusesNewWindows()) {
      return false;
    }
    @Nullable FocusActionRecord last = history.getLastFocusActionRecord();
    boolean placedSinceBack = last != null && last.getActionTime() >= history.getBackTime();
    if (placedSinceBack && !isPlacedAutomatically(last.getExtraInfo().sourceAction)) {
      noteBack(
          "After Back: focus moved by the user (source %d), activated item not focused",
          last.getExtraInfo().sourceAction);
      history.endBack();
      return false;
    }
    int backWindowId = history.getBackWindowId();
    int windowId = backWindowId;
    AccessibilityNodeInfoCompat focus = focusFinder.findFocusCompat(FOCUS_ACCESSIBILITY);
    AccessibilityWindowInfo window = findWindow(windowId);
    if (window == null) {
      // The Back closed the window it was in, such as a Settings page opened as a screen of its
      // own: the item is looked for in the window shown again, where it was activated.
      windowId = (focus != null) ? focus.getWindowId() : activeWindowId();
      window = (windowId == backWindowId) ? null : findWindow(windowId);
      if (window == null) {
        noteBack("After Back: window %d not on screen", backWindowId);
        return false;
      }
    } else if (focus != null && focus.getWindowId() != windowId) {
      noteBack("After Back: focus in window %d, Back in window %d", focus.getWindowId(), windowId);
      return false;
    }
    if (focus != null
        && !placedSinceBack
        && focus.equals(history.getFocusAtBack())
        && AccessibilityNodeInfoUtils.isInCollection(focus)
        && TextUtils.equals(itemLabel(focus), history.getFocusLabelAtBack())) {
      noteBack("After Back: list not changed yet");
      return false;
    }
    List<ActivatedItem> items = history.getActivatedItemsAfterBack(now, windowId);
    if (items.isEmpty()) {
      noteBack("After Back: no activated items in window %d", windowId);
      return false;
    }
    if (windowId != backWindowId) {
      noteBack("After Back: window %d closed, items of window %d sought", backWindowId, windowId);
      history.onBackWindowClosed(windowId);
    }
    AccessibilityNodeInfoCompat root = AccessibilityWindowInfoUtils.getRootCompat(window);
    if (root == null) {
      noteBack("After Back: window %d not on screen", windowId);
      return false;
    }
    ActivatedItem[] found = new ActivatedItem[1];
    int[] search = new int[SEARCH_STATS];
    if (activatedItemSearchBackTime != history.getBackTime()) {
      activatedItemSearchBackTime = history.getBackTime();
      activatedItemSearchMs = 0;
    }
    long searchStart = SystemClock.uptimeMillis();
    AccessibilityNodeInfoCompat node =
        findActivatedItem(
            root, items, found, search, searchStart + activatedItemSearchTime(activatedItemSearchMs));
    long searchMs = SystemClock.uptimeMillis() - searchStart;
    activatedItemSearchMs += searchMs;
    if (node == null) {
      noteBack(
          "After Back: none of %d activated items found in window %d; newest item: %d of its class"
              + " and view ID, %d with its text%s",
          items.size(),
          windowId,
          search[SEARCH_SAME_KIND],
          search[SEARCH_SAME_LABEL],
          (search[SEARCH_STOPPED] != 0)
              ? String.format(
                  Locale.ROOT,
                  ", search stopped at its limit: %d nodes in %d ms",
                  search[SEARCH_READ],
                  searchMs)
              : "");
      return false;
    }
    history.onActivatedItemRestored(found[0]);
    if (node.isAccessibilityFocused()) {
      noteBack("After Back: activated item already focused");
      return true;
    }
    noteBack("Focus returns after Back to the list item activated before");
    FocusActionInfo focusActionInfo =
        FocusActionInfo.builder()
            .setSourceAction(FocusActionInfo.SCREEN_STATE_CHANGE)
            .setInitialFocusType(FocusActionInfo.RESTORED_LAST_FOCUS)
            .build();
    return pipeline.returnFeedback(
        eventId,
        Focus.builder()
            .setAction(Focus.Action.FOCUS)
            .setFocusActionInfo(focusActionInfo)
            .setTarget(node));
  }

  /** Whether focus from {@code sourceAction} was placed by SandFly, not moved by the user. */
  private static boolean isPlacedAutomatically(int sourceAction) {
    return sourceAction == FocusActionInfo.SCREEN_STATE_CHANGE
        || sourceAction == FocusActionInfo.ENSURE_ON_SCREEN
        || sourceAction == FocusActionInfo.FOCUS_SYNCHRONIZATION;
  }

  private @Nullable AccessibilityWindowInfo findWindow(int windowId) {
    if (windowId < 0) {
      return null;
    }
    for (AccessibilityWindowInfo window : AccessibilityServiceCompatUtils.getWindows(service)) {
      if (window.getId() == windowId) {
        return window;
      }
    }
    return null;
  }

  /** Returns the ID of the active window of the stable screen state, or -1. */
  private int activeWindowId() {
    ScreenState state = screenState.getStableScreenState();
    AccessibilityWindowInfo active = (state == null) ? null : state.getActiveWindow();
    return (active == null) ? -1 : active.getId();
  }

  /**
   * Returns the text of {@code node}, or else of its descendants, one per line, or null if there is
   * none.
   */
  @VisibleForTesting
  static @Nullable String itemLabel(@Nullable AccessibilityNodeInfoCompat node) {
    if (node == null) {
      return null;
    }
    CharSequence own = AccessibilityNodeInfoUtils.getNodeText(node);
    if (own != null) {
      return own.toString();
    }
    StringBuilder label = new StringBuilder();
    int[] read = {0};
    appendDescendantText(node, 1, label, read);
    return (label.length() == 0) ? null : label.toString();
  }

  private static void appendDescendantText(
      AccessibilityNodeInfoCompat node, int depth, StringBuilder label, int[] read) {
    int count = node.getChildCount();
    for (int i = 0; i < count && read[0] < MAX_LABEL_NODES; i++) {
      AccessibilityNodeInfoCompat child = node.getChild(i);
      read[0]++;
      if (child == null || !child.isVisibleToUser()) {
        continue;
      }
      CharSequence text = AccessibilityNodeInfoUtils.getNodeText(child);
      if (text != null) {
        if (label.length() > 0) {
          label.append('\n');
        }
        label.append(text);
      }
      if (depth < MAX_LABEL_DEPTH) {
        appendDescendantText(child, depth + 1, label, read);
      }
    }
  }

  /** How long the next search may take, after searches that took {@code usedMs} since the Back. */
  @VisibleForTesting
  static long activatedItemSearchTime(long usedMs) {
    return Math.max(MIN_ACTIVATED_ITEM_SEARCH_MS, MAX_ACTIVATED_ITEM_SEARCH_MS - usedMs);
  }

  /**
   * Returns the node under {@code root} that is the newest of {@code items}, newest first, found
   * with its class, view ID and label, the one nearest where it was when several are, and sets
   * {@code found[0]} to that item. The search ends early when the newest item is where it was. When
   * it stops at its limits, the node limit or {@code deadline}, only the newest item counts. {@code
   * search} gets, for problem reports, whether the search stopped at its limits and after how many
   * nodes, and how many nodes had the class and view ID of the newest item, and also its label.
   */
  @VisibleForTesting
  static @Nullable AccessibilityNodeInfoCompat findActivatedItem(
      AccessibilityNodeInfoCompat root,
      List<ActivatedItem> items,
      ActivatedItem[] found,
      int[] search,
      long deadline) {
    AccessibilityNodeInfoCompat[] best = new AccessibilityNodeInfoCompat[items.size()];
    int[] bestDistance = new int[items.size()];
    Rect bounds = new Rect();
    ArrayDeque<AccessibilityNodeInfoCompat> queue = new ArrayDeque<>();
    queue.add(root);
    int read = 0;
    boolean stopped = false;
    while (!queue.isEmpty()) {
      if (read >= MAX_ACTIVATED_ITEM_NODES || SystemClock.uptimeMillis() > deadline) {
        stopped = true;
        search[SEARCH_STOPPED] = 1;
        search[SEARCH_READ] = read;
        break;
      }
      AccessibilityNodeInfoCompat node = queue.poll();
      int count = node.getChildCount();
      for (int i = 0; i < count; i++) {
        AccessibilityNodeInfoCompat child = node.getChild(i);
        read++;
        if (child == null || !child.isVisibleToUser()) {
          continue;
        }
        queue.add(child);
        CharSequence className = child.getClassName();
        if (className == null) {
          continue;
        }
        String label = null;
        for (int k = 0; k < items.size(); k++) {
          ActivatedItem item = items.get(k);
          if (!item.className.contentEquals(className)
              || (item.viewId != null && !item.viewId.equals(child.getViewIdResourceName()))) {
            continue;
          }
          if (k == 0) {
            search[SEARCH_SAME_KIND]++;
          }
          if (label == null) {
            label = itemLabel(child);
            if (label == null) {
              break;
            }
          }
          if (!item.label.equals(label)) {
            continue;
          }
          if (k == 0) {
            search[SEARCH_SAME_LABEL]++;
          }
          if (!AccessibilityNodeInfoUtils.shouldFocusNode(child)) {
            continue;
          }
          child.getBoundsInScreen(bounds);
          int distance = Math.abs(bounds.centerY() - item.centerY);
          if (k == 0 && distance == 0) {
            found[0] = item;
            return child;
          }
          if (best[k] == null || distance < bestDistance[k]) {
            best[k] = child;
            bestDistance[k] = distance;
          }
        }
      }
    }
    for (int k = 0; k < items.size(); k++) {
      if (stopped && k > 0) {
        break;
      }
      if (best[k] != null) {
        found[0] = items.get(k);
        return best[k];
      }
    }
    return null;
  }

  /**
   * Keeps focus on a Google Sheets cell Sheets stopped listing for a moment, instead of letting
   * focus fall back to the grid's range label. While a Sheets move is in progress, focus is left to
   * the move.
   *
   * @return true if focus was left alone or placed on the cell, without speaking
   */
  private boolean keepFocusOnSheetsCell(EventId eventId) {
    @Nullable FocusActionRecord record = history.getLastFocusActionRecord();
    if (record == null) {
      return false;
    }
    AccessibilityNodeInfoCompat lastFocus = record.getFocusedNode();
    if (!SheetsGrid.isCell(lastFocus)) {
      return false;
    }
    if (SheetsGrid.isMoving()) {
      LogUtils.d(TAG, "EnsureOnScreen: Return, a Sheets move is in progress.");
      return true;
    }
    AccessibilityNodeInfoCompat cell = SheetsGrid.sameCellListedAgain(lastFocus);
    if (cell == null) {
      return false;
    }
    LogUtils.d(TAG, "EnsureOnScreen: Focus returns to the Sheets cell.");
    FocusActionInfo focusActionInfo =
        FocusActionInfo.builder()
            .setForceMuteFeedback(true)
            .setSourceAction(FocusActionInfo.ENSURE_ON_SCREEN)
            .build();
    return pipeline.returnFeedback(
        eventId,
        Focus.builder()
            .setAction(Focus.Action.FOCUS)
            .setFocusActionInfo(focusActionInfo)
            .setTarget(cell));
  }

  /**
   * Puts focus back on the text field with input focus when focus was last on that text field,
   * without speaking it again.
   *
   * @return true if accessibility focus was placed on the text field
   */
  private boolean refocusEditField(EventId eventId) {
    @Nullable FocusActionRecord record = history.getLastFocusActionRecord();
    if (record == null) {
      return false;
    }
    AccessibilityNodeInfoCompat lastFocus = record.getFocusedNode();
    if (lastFocus == null) {
      return false;
    }
    AccessibilityNodeInfoCompat editField = focusFinder.findFocusCompat(FOCUS_INPUT);
    if (editField == null || !editField.isEditable() || !editField.isVisibleToUser()) {
      return false;
    }
    // The same field can be a new node after a layout change, and then has the same view ID.
    boolean wasOnEditField =
        lastFocus.isEditable()
            && editField.getWindowId() == lastFocus.getWindowId()
            && (editField.equals(lastFocus)
                || (editField.getViewIdResourceName() != null
                    && editField.getViewIdResourceName().equals(lastFocus.getViewIdResourceName())));
    // Gboard moves focus to its suggestions during physical typing, and Enter removes them.
    boolean wasOnKeyboardWhileTyping =
        isKeyboardInput()
            && AccessibilityWindowInfoUtils.isImeWindow(
                AccessibilityNodeInfoUtils.getWindow(lastFocus));
    if (!wasOnEditField && !wasOnKeyboardWhileTyping) {
      return false;
    }
    LogUtils.d(TAG, "EnsureOnScreen: Focus returns to the text field.");
    FocusActionInfo focusActionInfo =
        FocusActionInfo.builder()
            .setForceMuteFeedback(true)
            .setSourceAction(FocusActionInfo.ENSURE_ON_SCREEN)
            .build();
    return pipeline.returnFeedback(
        eventId,
        Focus.builder()
            .setAction(Focus.Action.FOCUS)
            .setFocusActionInfo(focusActionInfo)
            .setTarget(editField));
  }

  /** Returns whether the last input was from a physical keyboard. */
  private boolean isKeyboardInput() {
    return service instanceof SandFlyService sandFly
        && sandFly.getInputModeTracker().getInputMode() == InputModeTracker.INPUT_MODE_KEYBOARD;
  }

  /**
   * Returns whether placing focus on the screen waits for the app of the last focused item, which
   * answers late, instead of searching its nodes on the main thread now. Focus is then ensured
   * again once the app answers. The wait is checked on a worker thread for at most {@link
   * #LATE_ANSWER_WAIT_MS}.
   */
  private boolean waitsForLateAnswer(EventId eventId) {
    long now = SystemClock.uptimeMillis();
    if (lateAnswerSinceMs >= 0 && now - lateAnswerSinceMs < LATE_ANSWER_EXPIRY_MS) {
      LogUtils.d(TAG, "EnsureOnScreen: Return, still waiting for the app to answer.");
      return true;
    }
    lateAnswerSinceMs = -1;
    @Nullable FocusActionRecord record = history.getLastFocusActionRecord();
    @Nullable AccessibilityNodeInfoCompat lastFocus = record == null ? null : record.getFocusedNode();
    if (lastFocus == null || lateAnswerWaits >= MAX_LATE_ANSWER_WAITS) {
      lateAnswerWaits = 0;
      return false;
    }
    boolean answered =
        ConcurrentNodeQueries.answersWithin(
            lastFocus,
            LATE_ANSWER_WAIT_MS,
            () -> {
              lateAnswerSinceMs = -1;
              if (pipeline != null && SandFlyService.isServiceActive()) {
                pipeline.returnFeedback(
                    eventId,
                    Focus.builder().setAction(Focus.Action.ENSURE_ACCESSIBILITY_FOCUS_ON_SCREEN));
              }
            });
    if (answered) {
      lateAnswerWaits = 0;
      return false;
    }
    lateAnswerWaits++;
    lateAnswerSinceMs = now;
    LogUtils.d(
        TAG,
        "EnsureOnScreen: Return, %s answers late; focus is placed once it answers.",
        lastFocus.getPackageName());
    return true;
  }

  /** Returns whether focus was last placed after the windows changed. */
  private boolean focusedSinceScreenChange(ScreenState state) {
    @Nullable FocusActionRecord record = history.getLastFocusActionRecord();
    return record != null && record.getActionTime() > state.getScreenTransitionStartTime();
  }

  /**
   * Finds a focusable node from the last {@link FocusActionRecord} for accessibility focus. At
   * first it will try to restore the accessibility focus from the record. If restoring fail, then
   * try to report the input focus node. Finally, reports the node with {@link
   * AccessibilityNodeInfoCompat#hasRequestInitialAccessibilityFocus()} or the first non-title node
   * under the same root.
   *
   * @return true if accessibility focus is successfully found and assigned
   */
  private boolean requestA11yFocusFromLastFocusRecord(EventId eventId) {
    @Nullable FocusActionRecord record = history.getLastFocusActionRecord();
    if (record == null) {
      return false;
    }

    AccessibilityNodeInfoCompat lastFocus = record.getFocusedNode();
    if (lastFocus == null) {
      return false;
    }

    final String subTag = "EnsureOnScreen";
    if (skipRefocus
        && record.getExtraInfo().isSourceEnsureOnScreen()
        && sameItemRestores < MAX_SAME_ITEM_RESTORES) {
      AccessibilityNodeInfoCompat sameRoot = AccessibilityNodeInfoUtils.getRoot(lastFocus);
      boolean rootPresent = sameRoot != null && sameRoot.refresh();
      AccessibilityNodeInfoCompat sameItem =
          rootPresent ? findSameItemNearby(sameRoot, lastFocus) : null;
      if (sameItem == null
          && rootPresent
          && record.getExtraInfo().initialFocusType == FocusActionInfo.RESTORED_LAST_FOCUS) {
        // A list row has no text of its own, only its children's: it is found at its place.
        sameItem = sameItemAtRecordedPlace(sameRoot, record);
      }
      if (sameItem != null) {
        sameItemRestores++;
        LogUtils.d(TAG, "%s: Focus returns again to the item drawn again as a new node.", subTag);
        return focusSameItem(sameItem, eventId);
      }
    }
    if (skipRefocus && record.getExtraInfo().isSourceEnsureOnScreen()) {
      // If the last focus record is also from the source ENSURE_ON_SCREEN, doesn't request to
      // ensure the focus repeatedly.
      LogUtils.w(
          TAG,
          String.format(
              "%s: App UI (%s) is not stable so stop searching focus on it.",
              subTag, lastFocus.getPackageName()));
      return false;
    }
    skipRefocus = true;

    AccessibilityNodeInfoCompat root = AccessibilityNodeInfoUtils.getRoot(lastFocus);
    if (root == null || !root.refresh()) {
      return false;
    }

    // Try to restore focus by the focus record.
    ScreenState stableScreenState = screenState.getStableScreenState();
    AtomicInteger type = new AtomicInteger(FocusActionInfo.UNDEFINED);
    AccessibilityNodeInfoCompat nodeToFocus =
        findInitialFocusFromTargetWindowRoot(
            service, root, stableScreenState, actorState.focusHistory, focusFinder, type);
    if (type.get() != FocusActionInfo.RESTORED_LAST_FOCUS) {
      // An app that draws its views again, as Facebook does while its lists scroll, takes focus off
      // a node and shows the same item as a new node, which the record's path doesn't find. The
      // window's first item would send the user back to the top of the screen.
      AccessibilityNodeInfoCompat sameItem = findSameItemNearby(root, lastFocus);
      if (sameItem != null) {
        LogUtils.d(TAG, "%s: Focus returns to the item drawn again as a new node.", subTag);
        sameItemRestores++;
        return focusSameItem(sameItem, eventId);
      }
      if (sameItemUnclear && wasNavigatedTo(record)) {
        // Several items like it are near, as the Add Friend buttons of a list of people. The next
        // swipe goes on from its place; the window's first item would lose the place.
        LogUtils.d(TAG, "%s: Focus left off for the next swipe to go on from its place.", subTag);
        return true;
      }
    }
    if (nodeToFocus == null) {
      return false;
    }

    // The remembered item is gone. Prefer the list that moved it to the first window control.
    if (type.get() == FocusActionInfo.FIRST_FOCUSABLE_NODE
        && service instanceof SandFlyService sandFly) {
      AccessibilityNodeInfoCompat item =
          sandFly.itemInRecentlyScrolledList(TraversalStrategy.SEARCH_FOCUS_UNKNOWN);
      if (item != null
          && setAccessibilityFocus(
              item,
              /* forceRefocusIfAlreadyFocused= */ false,
              FocusActionInfo.builder().setSourceAction(FocusActionInfo.MANUAL_SCROLL).build(),
              eventId)) {
        return true;
      }
    }

    if (type.get() == FocusActionInfo.FIRST_FOCUSABLE_NODE
        && FocusProcessorForLogicalNavigation.lostInSwipeScroll(record)) {
      // The window's first item would take the user from their place in the list to the top.
      LogUtils.d(TAG, "%s: Focus left off after a scroll that found nothing.", subTag);
      return true;
    }

    boolean firstTime =
        stableScreenState != null && stableScreenState.isInterpretFirstTimeWhenWakeUp();
    // Cell broadcast is an emergent announcement, so we don't mute it.
    boolean forceMuteFeedback =
        FocusActorHelper.shouldMuteFeedbackForFocusedNode(nodeToFocus, stableScreenState);
    // A key that leaves the keyboard, such as the alternative character just typed from Gboard's
    // popup, would otherwise have the keyboard's first item focused and spoken after the typing.
    if (AccessibilityWindowInfoUtils.isImeWindow(AccessibilityNodeInfoUtils.getWindow(root))) {
      forceMuteFeedback = true;
    }
    // Focus moved without speaking, as after a page turned with the fingers, is put back without
    // speaking too. TikTok draws its next video again after the page turns, which loses the focus
    // placed on it, and the window's first item, "LIVE" or "Page", would be read on every video.
    if (continuesSilentPageTurn(record.getExtraInfo())) {
      forceMuteFeedback = true;
      // The window's first item can be the feed's pager, which holds every item of the page:
      // focused, it would read the video's progress and each button's state as they change.
      if (nodeToFocus.isScrollable()) {
        TraversalStrategy strategy =
            TraversalStrategyUtils.getTraversalStrategy(
                nodeToFocus, focusFinder, TraversalStrategy.SEARCH_FOCUS_FORWARD);
        Map<AccessibilityNodeInfoCompat, Boolean> cache = strategy.getSpeakingNodesCache();
        AccessibilityNodeInfoCompat item =
            FocusFeedbackMapper.firstSpokenItemOfPage(
                nodeToFocus,
                strategy,
                Filter.node((node) -> AccessibilityNodeInfoUtils.shouldFocusNode(node, cache)),
                cache);
        if (item != null) {
          nodeToFocus = item;
        }
      }
    }
    // A list that binds its rows again, as Cricbuzz does while its pages update, takes focus off
    // the item and shows it at its place, as a new node or as the same node bound once more. Spoken
    // again, the item would be read from the beginning in place of the speech still reading it.
    if (!forceMuteFeedback
        && !firstTime
        && type.get() == FocusActionInfo.RESTORED_LAST_FOCUS
        && record.isSameItemDrawnAgain(nodeToFocus)) {
      LogUtils.d(TAG, "%s: Focus returns to the item drawn again at its place.", subTag);
      forceMuteFeedback = true;
      sameItemRestores++;
    }

    FocusActionInfo focusActionInfo =
        FocusActionInfo.builder()
            .setForceMuteFeedback(forceMuteFeedback)
            .setSourceAction(FocusActionInfo.ENSURE_ON_SCREEN)
            .setInitialFocusType(type.get())
            .build();

    boolean success =
        pipeline.returnFeedback(
            eventId,
            Focus.builder()
                .setAction(Focus.Action.FOCUS)
                .setFocusActionInfo(focusActionInfo)
                .setTarget(nodeToFocus));

    if (firstTime && success) {
      stableScreenState.consumeInterpretFirstTimeWhenWakeUp();
    }
    return success;
  }

  /**
   * Whether focus with {@code info} was moved without speaking by a scroll made with the fingers,
   * so that focus lost from it is put back silently too. Other silent focus, such as a text field
   * focused again, is left out: losing focus from there can be a change the user needs to hear.
   */
  @VisibleForTesting
  static boolean isSilentFromPageTurn(FocusActionInfo info) {
    return info.forceMuteFeedback && info.sourceAction == FocusActionInfo.MANUAL_SCROLL;
  }

  /**
   * The item a feed's page turn focused without speaking, or put back silently after the feed drew
   * the page again, while focus stays there; otherwise null. The next swipe forward reads it rather
   * than moving past it, so that it is heard.
   */
  private static volatile @Nullable AccessibilityNodeInfoCompat silentPageTurnFocus;

  /**
   * Whether focus with {@code info} was placed without speaking by a feed's page turn, or put back
   * silently after focus from one was lost.
   */
  private static boolean continuesSilentPageTurn(FocusActionInfo info) {
    return isSilentFromPageTurn(info)
        || (info.isSourceEnsureOnScreen()
            && info.forceMuteFeedback
            && silentPageTurnFocus != null);
  }

  /**
   * Whether {@code node} was focused without speaking by a feed's page turn and has not been read
   * since. See {@link #silentPageTurnFocus}.
   */
  public static boolean isUnreadPageTurnFocus(@Nullable AccessibilityNodeInfoCompat node) {
    AccessibilityNodeInfoCompat silent = silentPageTurnFocus;
    return node != null && silent != null && silent.equals(node);
  }

  /** Forgets the item a feed's page turn focused without speaking, when the service stops. */
  public static void clearPageTurnFocus() {
    silentPageTurnFocus = null;
  }

  /**
   * Returns the node at the place of {@code record}'s item when it is that item drawn again, or
   * null.
   */
  private @Nullable AccessibilityNodeInfoCompat sameItemAtRecordedPlace(
      AccessibilityNodeInfoCompat root, FocusActionRecord record) {
    AccessibilityNodeInfoCompat node =
        actorState.focusHistory.getFocusableNodeFromFocusRecord(root, focusFinder, record);
    return record.isSameItemDrawnAgain(node) ? node : null;
  }

  /** Focuses {@code item}, the focused item drawn again, without speaking it again. */
  private boolean focusSameItem(AccessibilityNodeInfoCompat item, EventId eventId) {
    FocusActionInfo focusActionInfo =
        FocusActionInfo.builder()
            .setForceMuteFeedback(true)
            .setSourceAction(FocusActionInfo.ENSURE_ON_SCREEN)
            .setInitialFocusType(FocusActionInfo.RESTORED_LAST_FOCUS)
            .build();
    return pipeline.returnFeedback(
        eventId,
        Focus.builder()
            .setAction(Focus.Action.FOCUS)
            .setFocusActionInfo(focusActionInfo)
            .setTarget(item));
  }

  /** Whether the last {@link #findSameItemNearby} found several matches or ran out of time. */
  private static boolean sameItemUnclear;

  /** How recent a navigation must be for its place to stand in for focus that was lost. */
  private static final long NAVIGATED_RECENTLY_MS = 10_000;

  /** Whether {@code record} is of a move to the next or previous item made shortly before. */
  private static boolean wasNavigatedTo(FocusActionRecord record) {
    return record.getExtraInfo().sourceAction == FocusActionInfo.LOGICAL_NAVIGATION
        && SystemClock.uptimeMillis() - record.getActionTime() < NAVIGATED_RECENTLY_MS;
  }

  /** Most nodes read to find the item that lost focus drawn again. */
  private static final int MAX_SAME_ITEM_NODES = 1500;

  /** Finding the item that lost focus drawn again stops after this long. */
  private static final long MAX_SAME_ITEM_SEARCH_MS = 40;

  /**
   * Returns the only node under {@code root} other than {@code lastFocus} with its class and its
   * content description, or text, on screen within a quarter of the window's height of where {@code
   * lastFocus} was when it was focused, or null if there is none or more than one.
   */
  private static @Nullable AccessibilityNodeInfoCompat findSameItemNearby(
      AccessibilityNodeInfoCompat root, AccessibilityNodeInfoCompat lastFocus) {
    CharSequence label = lastFocus.getContentDescription();
    if (TextUtils.isEmpty(label)) {
      label = lastFocus.getText();
    }
    CharSequence className = lastFocus.getClassName();
    if (TextUtils.isEmpty(label) || className == null) {
      return null;
    }
    Rect last = new Rect();
    lastFocus.getBoundsInScreen(last);
    Rect window = new Rect();
    root.getBoundsInScreen(window);
    if (last.isEmpty() || window.isEmpty()) {
      return null;
    }
    int maxDistance = window.height() / 4;
    String wanted = label.toString();
    AccessibilityNodeInfoCompat best = null;
    int bestDistance = Integer.MAX_VALUE;
    int matches = 0;
    Rect bounds = new Rect();
    ArrayDeque<AccessibilityNodeInfoCompat> queue = new ArrayDeque<>();
    queue.add(root);
    int read = 0;
    long deadline = SystemClock.uptimeMillis() + MAX_SAME_ITEM_SEARCH_MS;
    sameItemUnclear = false;
    while (!queue.isEmpty() && read < MAX_SAME_ITEM_NODES) {
      if (SystemClock.uptimeMillis() > deadline) {
        sameItemUnclear = true;
        return null;
      }
      AccessibilityNodeInfoCompat node = queue.poll();
      int count = node.getChildCount();
      for (int i = 0; i < count && read < MAX_SAME_ITEM_NODES; i++) {
        AccessibilityNodeInfoCompat child = node.getChild(i);
        read++;
        if (child == null || !child.isVisibleToUser()) {
          continue;
        }
        queue.add(child);
        if (child.equals(lastFocus) || !className.equals(child.getClassName())) {
          continue;
        }
        CharSequence childLabel = child.getContentDescription();
        if (TextUtils.isEmpty(childLabel)) {
          childLabel = child.getText();
        }
        if (childLabel == null
            || !wanted.equals(childLabel.toString())
            || !child.isVisibleToUser()
            || !AccessibilityNodeInfoUtils.shouldFocusNode(child)) {
          continue;
        }
        child.getBoundsInScreen(bounds);
        int distance = Math.abs(bounds.centerY() - last.centerY());
        if (distance > maxDistance) {
          continue;
        }
        matches++;
        if (distance < bestDistance) {
          best = child;
          bestDistance = distance;
        }
      }
    }
    // Several items with the label nearby, such as the Add Friend buttons of a list of people:
    // which one is the focused item can't be told.
    sameItemUnclear = matches > 1;
    return matches == 1 ? best : null;
  }

  /**
   * Finds the initial focus from the specified window root for accessibility focus. At first it
   * will try to restore the accessibility focus from the record. If restoring fail, then try to
   * report the input focus node. Finally, reports the node with {@link
   * AccessibilityNodeInfoCompat#hasRequestInitialAccessibilityFocus()} or the first focusable node
   * under the same root. It also updates {@code initialFocusType} with the type.
   *
   * @return the node to focus
   */
  public static @Nullable AccessibilityNodeInfoCompat findInitialFocusFromTargetWindowRoot(
      AccessibilityService service,
      AccessibilityNodeInfoCompat windowRoot,
      ScreenState screenState,
      AccessibilityFocusActionHistory.Reader history,
      FocusFinder focusFinder,
      AtomicInteger initialFocusType) {
    AccessibilityNodeInfoCompat nodeToFocus = null;
    if (service == null || windowRoot == null || focusFinder == null || initialFocusType == null) {
      return null;
    }
    if (history != null) {
      final WindowIdentifier windowIdentifier =
          WindowIdentifier.create(windowRoot.getWindowId(), screenState);
      // The previous focus record may come from a different pane in the same window, it needs to
      // get the right record from the WindowIdentifier to restore.
      FocusActionRecord windowIdentifierRecord =
          history.getLastFocusActionRecordInWindow(windowIdentifier);
      if (windowIdentifierRecord != null) {
        initialFocusType.set(FocusActionInfo.RESTORED_LAST_FOCUS);
        nodeToFocus =
            history.getFocusableNodeFromFocusRecord(
                windowRoot, focusFinder, windowIdentifierRecord);
      }
    }

    // If couldn't restore the focus from the record directly, then try to find focus node
    // on the same root. The priority: input focus > requested initial focus > the first non-title
    // node.
    if (nodeToFocus == null) {
      Filter<AccessibilityNodeInfoCompat> nodeFilter =
          Filter.node((node) -> AccessibilityNodeInfoUtils.shouldFocusNode(node));
      if (FormFactorUtils.isAndroidWear()) {
        nodeFilter =
            AccessibilityNodeInfoUtils.getFilterExcludingSmallTopAndBottomBorderNode(service)
                .and(nodeFilter);
      }

      AccessibilityNodeInfoCompat inputFocusNode =
          focusFinder.findFocusCompat(AccessibilityNodeInfo.FOCUS_INPUT);
      if (AccessibilityNodeInfoUtils.hasAncestor(inputFocusNode, windowRoot)
          && nodeFilter.accept(inputFocusNode)) {
        nodeToFocus = inputFocusNode;
        initialFocusType.set(FocusActionInfo.SYNCED_INPUT_FOCUS);
      } else {
        OrderedTraversalStrategy strategy = new OrderedTraversalStrategy(windowRoot);
        nodeToFocus = strategy.focusInitial(windowRoot);
        initialFocusType.set(FocusActionInfo.REQUESTED_INITIAL_NODE);

        if (nodeToFocus == null || !nodeFilter.accept(nodeToFocus)) {
          nodeToFocus =
              HoverlessWindows.firstSpokenItemAfterSilentCover(
                  TraversalStrategyUtils.findFirstFocusInNodeTree(
                      strategy, windowRoot, TraversalStrategy.SEARCH_FOCUS_FORWARD, nodeFilter),
                  strategy,
                  nodeFilter);
          initialFocusType.set(FocusActionInfo.FIRST_FOCUSABLE_NODE);
        }
      }
    }
    return nodeToFocus;
  }

  /**
   * Creates {@link Feedback.Part} for focus actions.
   *
   * @param action The focus action
   * @param state Current screen state, it can't be null
   * @return Feedback.Part for the pipeline
   */
  private Feedback.Part toFeedbackPart(Focus.Action action, ScreenState state) {
    return Feedback.part().setFocus(Feedback.focus(action).setScreenState(state).build()).build();
  }

  /**
   * Returns whether the node is accessibility focused.
   *
   * <p><strong>Note:</strong> {@link #setAccessibilityFocus(AccessibilityNodeInfoCompat, boolean,
   * FocusActionInfo, EventId)} should use this method instead of directly invoking {@link
   * AccessibilityNodeInfoCompat#isAccessibilityFocused()}. This is in case that if we want to
   * bypass framework's touch exploration and maintain our own accessibility focus, we can easily
   * override this method.
   */
  private boolean isAccessibilityFocused(@Nullable AccessibilityNodeInfoCompat node) {
    return node != null && node.isAccessibilityFocused();
  }

  /**
   * Performs {@link AccessibilityNodeInfoCompat#ACTION_ACCESSIBILITY_FOCUS} on the node. Saves the
   * record if the action is successfully performed.
   *
   * <p>The focus can be spoken before the action, which waits for the app's main thread, when
   * {@code maySpeakFirst}: the item is spoken while the app sets the focus. If the action then
   * fails, the speech is stopped, unless the node has the focus after all.
   *
   * <p>The node that the last focus action focused is not spoken first. A copy of a node read
   * before the app's focus event for it arrives still says the node has no focus, so a second
   * hover over the item a touch has just focused comes here, and its action fails because the
   * item has the focus already. Speaking first would start the item again and then stop it.
   *
   * @return {@code true} if the action is successfully performed.
   */
  @VisibleForTesting
  protected boolean performAccessibilityFocusActionInternal(
      @NonNull AccessibilityNodeInfoCompat node,
      @NonNull FocusActionInfo focusActionInfo,
      @Nullable EventId eventId,
      boolean maySpeakFirst) {
    long currentTime = SystemClock.uptimeMillis();
    // Focus that the action is about to mute is never spoken first.
    boolean spokenFirst =
        maySpeakFirst
            && focusSetListener != null
            && !muteNextFocus
            && !muteFocus
            && !shouldMuteFeedbackForMicroGranularityNavigation(focusActionInfo, node)
            && !lastFocusActionWasOn(node)
            && focusSetListener.beforeAccessibilityFocusSet(
                node, focusActionInfo, eventId, currentTime);
    boolean result =
        pipeline.returnFeedback(
            eventId,
            Feedback.nodeAction(node, AccessibilityNodeInfoCompat.ACTION_ACCESSIBILITY_FOCUS));
    if (!result && spokenFirst) {
      if (hasAccessibilityFocusNow(node)) {
        // The action failed because the node has the focus already, so what was said is right.
        LogUtils.d(TAG, "Focus action failed on the focused node; speech kept");
      } else {
        pipeline.returnFeedback(eventId, Feedback.part().setInterruptAllFeedback(true));
      }
      focusSetListener.onAccessibilityFocusNotSet(node);
    }
    if (result) {
      focusActionInfo = updateFocusActionInfoIfNecessary(focusActionInfo, node);
      // Told first, so that speech can start before the history walks the node's ancestors. The
      // history only has to be ready by the time the app's focus event arrives.
      if (focusSetListener != null) {
        focusSetListener.onAccessibilityFocusSet(node, focusActionInfo, eventId, currentTime);
      }
      // AccessibilityFocusActionHistory makes copy of the node, no need to obtain() here.
      history.onAccessibilityFocusAction(
          node, focusActionInfo, currentTime, screenState.getStableScreenState());
      BrowseBuffers.onFocusSet(
          node, focusActionInfo.sourceAction == FocusActionInfo.TOUCH_EXPLORATION);
    }
    LogUtils.d(
        TAG,
        "Set accessibility focus:result=%s\nNode:%s\nFocusActionInfo:%s",
        result,
        node,
        focusActionInfo);
    return result;
  }

  /** Whether the last successful focus action focused {@code node}. */
  @VisibleForTesting
  protected boolean lastFocusActionWasOn(@NonNull AccessibilityNodeInfoCompat node) {
    return history != null && history.lastAccessibilityFocusedNodeEquals(node);
  }

  /** Whether {@code node}, read again from the app, has accessibility focus. */
  @VisibleForTesting
  protected boolean hasAccessibilityFocusNow(@NonNull AccessibilityNodeInfoCompat node) {
    @SuppressWarnings("deprecation") // obtain(): copy, so that the caller's node is left as it was.
    AccessibilityNodeInfoCompat copy = AccessibilityNodeInfoCompat.obtain(node);
    return copy.refresh() && copy.isAccessibilityFocused();
  }

  private FocusActionInfo updateFocusActionInfoIfNecessary(
      @NonNull FocusActionInfo focusActionInfo, @Nullable AccessibilityNodeInfoCompat node) {
    if (shouldMuteFeedbackForMicroGranularityNavigation(focusActionInfo, node)) {
      LogUtils.d(TAG, "Mute node feedback for micro granularity navigation.");
      focusActionInfo =
          new FocusActionInfo.Builder(focusActionInfo).setForceMuteFeedback(true).build();
    }
    if (muteNextFocus) {
      // Reset mute option regardless of sourceAction. Sometimes it doesn't mute because the
      // source action does not come from SCREEN_STATE_CHANGE, so mute focus from next screen
      // state change.
      muteNextFocus = false;

      LogUtils.d(TAG, "FocusActionInfo modified.");
      focusActionInfo =
          new FocusActionInfo.Builder(focusActionInfo).setForceMuteFeedback(true).build();
    } else if (muteFocus) {
      focusActionInfo =
          new FocusActionInfo.Builder(focusActionInfo).setForceMuteFeedback(true).build();
    }

    return focusActionInfo;
  }

  /**
   * Checks whether we should mute node feedback for micro granularity navigation.
   *
   * <p>When navigating with micro granularity(character, word, line, etc) across nodes, we don't
   * announce the entire node description from accessibility focus event. There is an exception: If
   * the next node doesn't support target granularity.
   */
  private boolean shouldMuteFeedbackForMicroGranularityNavigation(
      @NonNull FocusActionInfo info, @Nullable AccessibilityNodeInfoCompat node) {
    if (info.navigationAction == null) {
      return false;
    }
    CursorGranularity originalNavigationGranularity =
        info.navigationAction.originalNavigationGranularity;

    if ((originalNavigationGranularity == null)
        || !originalNavigationGranularity.isMicroGranularity()) {
      return false;
    }

    return CursorGranularityManager.getSupportedGranularities(node)
        .contains(originalNavigationGranularity);
  }

  /**
   * Clears accessibility focus on the given node.
   *
   * @return {@code true} if successfully perform {@link
   *     AccessibilityNodeInfo#ACTION_CLEAR_ACCESSIBILITY_FOCUS} on the given node.
   */
  boolean clearAccessibilityFocus(AccessibilityNodeInfoCompat currentNode, EventId eventId) {
    return pipeline.returnFeedback(
        eventId,
        Feedback.nodeAction(currentNode, AccessibilityNodeInfo.ACTION_CLEAR_ACCESSIBILITY_FOCUS));
  }

  void clearAccessibilityFocus(EventId eventId) {
    AccessibilityNodeInfoCompat currentFocus =
        accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false);
    if (currentFocus != null) {
      clearAccessibilityFocus(currentFocus, eventId);
    }
  }

  void clearFocus(EventId eventId, boolean includeEditable) {
    AccessibilityNodeInfoCompat currentFocus = accessibilityFocusMonitor.getInputFocus();
    if (currentFocus != null && (includeEditable || !currentFocus.isEditable())) {
      pipeline.returnFeedback(
          eventId, Feedback.nodeAction(currentFocus, AccessibilityNodeInfo.ACTION_CLEAR_FOCUS));
    }
  }

  void setFocus(@NonNull EventId eventId, @NonNull AccessibilityNodeInfoCompat node) {
    long currentTime = SystemClock.uptimeMillis();
    boolean result =
        pipeline.returnFeedback(
            eventId, Feedback.nodeAction(node, AccessibilityNodeInfo.ACTION_FOCUS));
    if (result) {
      actorState.setInputFocus(node, currentTime);
    }
    LogUtils.d(
        TAG,
        "Perform input focus action:result=%s\n" + " eventId=%s," + " Node=%s",
        result,
        eventId,
        node);
  }
}
