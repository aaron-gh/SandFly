/*
 * Copyright (C) 2012 The Android Open Source Project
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

import static io.github.aaron_gh.sandfly.screenreader.Feedback.EditText.Action.END_SELECT;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.EditText.Action.START_SELECT;
import static io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED;
import static io.github.aaron_gh.sandfly.utils.input.CursorGranularity.DEFAULT;
import static io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy.SEARCH_FOCUS_FORWARD;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.os.Looper;
import android.os.Message;
import android.os.PowerManager;
import androidx.annotation.IntDef;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.Feedback;
import io.github.aaron_gh.sandfly.screenreader.Pipeline;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.SandFlyService;
import io.github.aaron_gh.sandfly.screenreader.backup.SettingsProfiles;
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.EventState;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.AccessibilityFocusMonitor;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.interpreter.ScreenStateMonitor;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionInfo;
import io.github.aaron_gh.sandfly.screenreader.screenelements.ScreenElements;
import io.github.aaron_gh.sandfly.screenreader.selector.SelectorController;
import io.github.aaron_gh.sandfly.screenreader.tutorial.TutorialHooks;
import io.github.aaron_gh.sandfly.screenreader.web.BrowseBuffers;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.AccessibilityServiceCompatUtils;
import io.github.aaron_gh.sandfly.utils.KeepScreenOn;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.utils.WeakReferenceHandler;
import io.github.aaron_gh.sandfly.utils.input.CursorGranularity;
import io.github.aaron_gh.sandfly.utils.output.SpeechController;
import io.github.aaron_gh.sandfly.utils.traversal.OrderedTraversalStrategy;
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy;
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategyUtils;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Manages state related to reading the screen from top or next. Per b/202892443, the original
 * read-from-next feature is modified to read-form-cursor.
 */
public class FullScreenReadActor {

  ////////////////////////////////////////////////////////////////////////////////////////////////
  // Constants

  /** Tag used for log output and wake lock */
  private static final String TAG = "FullScreenReadActor";

  public static final int STATE_STOPPED = 0;
  public static final int STATE_READING_FROM_BEGINNING = 1;
  public static final int STATE_READING_FROM_NEXT = 2;

  /** The possible states of the controller. */
  @IntDef({STATE_STOPPED, STATE_READING_FROM_BEGINNING, STATE_READING_FROM_NEXT})
  @Retention(RetentionPolicy.SOURCE)
  public @interface ReadState {}

  ////////////////////////////////////////////////////////////////////////////////////////////////
  // Member variables

  /**
   * The current state of the controller. Should only be updated through {@link
   * FullScreenReadActor#setReadingState(int)}
   */
  @ReadState private int currentState = STATE_STOPPED;

  @ReadState private int previousState = STATE_STOPPED;

  @ReadState private int stateWaitingForContentFocus = STATE_STOPPED;

  /** The parent service */
  private final AccessibilityService service;

  private final SpeechController speechController;

  /** Feedback Returner of Pipeline for audio feedback */
  private Pipeline.FeedbackReturner pipeline;

  private final AccessibilityFocusMonitor accessibilityFocusMonitor;

  /** Wake lock for keeping the device unlocked while reading */
  private PowerManager.WakeLock wakeLock;

  /** Dialog for continuous reading mode */
  FullScreenReadDialog fullScreenReadDialog;

  private final RetryReadingHandler retryReadingHandler = new RetryReadingHandler(this);

  private final ScreenStateMonitor.State screenState;

  @Nullable AccessibilityNodeInfoCompat pausedNode;

  /**
   * What reading moves by: {@link CursorGranularity#DEFAULT} for every item, or the granularity of
   * a reading control, such as headings, for Read from focused item by reading control.
   */
  private CursorGranularity readingGranularity = DEFAULT;

  ////////////////////////////////////////////////////////////////////////////////////////////////
  // State-reading interface

  /** Read-only interface, for event-interpreters to read this actor's state. */
  public class State {

    public boolean isActive() {
      return FullScreenReadActor.this.isActive();
    }

    public boolean isPreviousActive() {
      return FullScreenReadActor.this.isPreviousActive();
    }

    public boolean isWaitingForContentFocus() {
      return fullScreenReadDialog.isWaitingForContentFocus();
    }
  }

  public final State state = new State();

  ////////////////////////////////////////////////////////////////////////////////////////////////
  // Construction

  @SuppressWarnings("deprecation")
  public FullScreenReadActor(
      AccessibilityFocusMonitor accessibilityFocusMonitor,
      SandFlyService service,
      SpeechController speechController,
      ScreenStateMonitor.State screenState) {
    if (accessibilityFocusMonitor == null) {
      throw new IllegalStateException();
    }
    this.accessibilityFocusMonitor = accessibilityFocusMonitor;
    this.service = service;
    this.speechController = speechController;
    fullScreenReadDialog = new FullScreenReadDialog(service);
    wakeLock =
        ((PowerManager) service.getSystemService(Context.POWER_SERVICE))
            .newWakeLock(PowerManager.SCREEN_DIM_WAKE_LOCK | PowerManager.ON_AFTER_RELEASE, TAG);
    this.screenState = screenState;
  }

  public void setPipeline(Pipeline.FeedbackReturner pipeline) {
    this.pipeline = pipeline;
    fullScreenReadDialog.setPipeline(pipeline);
  }

  /** Releases all resources held by this controller and save any persistent preferences. */
  public void shutdown() {
    interrupt();
  }

  ////////////////////////////////////////////////////////////////////////////////////////////////
  // Methods

  /** Starts linearly reading from the node with accessibility focus. */
  public void startReadingFromFocusedNode(EventId eventId) {
    startReadingFromFocusedNode(eventId, DEFAULT);
  }

  /**
   * Starts reading from the node with accessibility focus, and then moves only to items of the
   * selected reading control, such as headings, links or controls. A reading control that doesn't
   * move between items of one kind reads every item.
   */
  public void startReadingFromFocusedNodeByReadingControl(EventId eventId) {
    CursorGranularity granularity = SelectorController.readingGranularity(service);
    LogUtils.d(TAG, "Reading by reading control, granularity %s", granularity);
    startReadingFromFocusedNode(eventId, granularity);
  }

  private void startReadingFromFocusedNode(EventId eventId, CursorGranularity granularity) {
    if (!isActive()) {
      readingGranularity = granularity;
    }
    if (fullScreenReadDialog.getShouldShowDialogPref()) {
      stateWaitingForContentFocus = STATE_READING_FROM_NEXT;
      fullScreenReadDialog.showDialogBeforeReading(eventId);
    } else {
      startReadingFromFocusedNodeInternal(eventId);
    }
  }

  private void startReadingFromFocusedNodeInternal(EventId eventId) {
    if (isActive()) {
      return;
    }

    @Nullable AccessibilityNodeInfoCompat currentNode =
        accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false);
    if (currentNode == null) {
      LogUtils.w(TAG, "Fail to read from next: Current node is null.");
      return;
    }

    setReadingState(STATE_READING_FROM_NEXT);

    // With this refocus to trigger the continuous reading mode from cursor position.
    EventState.getInstance().setFlag(EventState.EVENT_NODE_REFOCUSED);
    moveTo(currentNode);
  }

  /** Starts linearly reading from the top of the view hierarchy. */
  public void startReadingFromBeginning(EventId eventId) {
    if (!isActive()) {
      readingGranularity = DEFAULT;
    }
    if (fullScreenReadDialog.getShouldShowDialogPref()) {
      // Show dialog before start reading.
      stateWaitingForContentFocus = STATE_READING_FROM_BEGINNING;
      fullScreenReadDialog.showDialogBeforeReading(eventId);
    } else {
      startReadingFromBeginningInternal(eventId, 0);
    }
  }

  private void startReadingFromBeginningInternal(EventId eventId, int attemptCount) {
    if (isActive()) {
      return;
    }

    AccessibilityNodeInfoCompat rootNode =
        AccessibilityServiceCompatUtils.getRootInActiveWindow(service);
    if (rootNode == null) {
      if (!retryReadingHandler.tryReadFromTopLater(eventId, attemptCount)) {
        LogUtils.w(TAG, "Fail to read from top: No active window.");
      }
      return;
    }

    AccessibilityNodeInfoCompat firstNode;
    @Nullable AccessibilityNodeInfoCompat pageStart = null;
    if (ScreenElements.replaces(rootNode.getWindowId())) {
      // Recognised screen elements replace the window's nodes.
      firstNode = ScreenElements.nodeOf(0);
    } else if ((pageStart = BrowseBuffers.firstItemIn(rootNode)) != null) {
      // A web page is read from its first item, as in browse mode, not from the browser's toolbar.
      firstNode = pageStart;
    } else {
      TraversalStrategy traversal = new OrderedTraversalStrategy(rootNode);
      firstNode =
          TraversalStrategyUtils.findFirstFocusInNodeTree(
              traversal,
              rootNode,
              SEARCH_FOCUS_FORWARD,
              AccessibilityNodeInfoUtils.FILTER_SHOULD_FOCUS);
    }

    if (firstNode == null) {
      return;
    }

    setReadingState(STATE_READING_FROM_BEGINNING);

    // This is potentially a refocus, so we should set the refocus flag just in case.
    EventState.getInstance().setFlag(EventState.EVENT_NODE_REFOCUSED);
    moveTo(firstNode);
  }

  public void readFocusedContent(EventId eventId) {
    if (!fullScreenReadDialog.isWaitingForContentFocus()) {
      return;
    }
    fullScreenReadDialog.setWaitingForContentFocus(false);

    if (stateWaitingForContentFocus == STATE_READING_FROM_BEGINNING) {
      startReadingFromBeginningInternal(eventId, 0);
    } else if (stateWaitingForContentFocus == STATE_READING_FROM_NEXT) {
      startReadingFromFocusedNodeInternal(eventId);
    }
  }

  /** Stops speech output and view traversal at the current position. */
  public void interrupt() {
    interrupt(false);
  }

  /** Stops any pending continuous reading mode. */
  public void stopContinuousReadingMode() {
    setReadingState(STATE_STOPPED);
  }

  /** Ignore the pause speech and reset the continuous reading pause node. */
  public void ignore() {
    @Nullable AccessibilityNodeInfoCompat paused = pausedNode;
    if (paused == null) {
      // Nothing to compare, so don't ask the app for the focused node on every event.
      return;
    }
    @Nullable AccessibilityNodeInfoCompat currentFocused =
        accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false);
    if (!paused.equals(currentFocused)) {
      previousState = currentState;
      speechController.ignorePause();
      pausedNode = null;
    }
  }

  private void interrupt(boolean internal) {
    if (internal) {
      LogUtils.d(TAG, "Continuous reading interrupt internal ");
    }
    setReadingState(STATE_STOPPED);
  }

  private void moveTo(AccessibilityNodeInfoCompat node) {
    EventId eventId = EVENT_ID_UNTRACKED; // First node's speech is already performance tracked.
    FocusActionInfo focusActionInfo =
        new FocusActionInfo.Builder().setSourceAction(FocusActionInfo.LOGICAL_NAVIGATION).build();
    if (!pipeline.returnFeedback(
        eventId,
        Feedback.part()
            .setFocus(Feedback.focus(node, focusActionInfo).setForceRefocus(true).build()))) {
      pipeline.returnFeedback(eventId, Feedback.sound(R.raw.complete));
      interrupt(/* internal= */ true);
    }
  }

  private void moveForward() {
    // Each item read starts the time limit again.
    KeepScreenOn.request(KeepScreenOn.READING);
    EventId eventId = EVENT_ID_UNTRACKED; // First node's speech is already performance tracked.
    // Continuous reading mode (CRM) uses default granularity, or that of the reading control it was
    // started with.
    if (!pipeline.returnFeedback(
        eventId,
        Feedback.focusDirection(SEARCH_FOCUS_FORWARD)
            .setGranularity(readingGranularity)
            .setScroll(true))) {
      pipeline.returnFeedback(eventId, Feedback.sound(R.raw.complete));
      interrupt(/* internal= */ true);
    }
  }

  public void setReadingState(@ReadState int newState) {
    LogUtils.v(TAG, "Continuous reading switching to mode: %s", newState);

    boolean wasActive = isActive();
    previousState = currentState;
    currentState = newState;

    speechController.setShouldInjectAutoReadingCallbacks(isActive(), nodeSpokenRunnable);
    updateDeviceSleep();
    if (wasActive != isActive()) {
      TutorialHooks.onContinuousReading(isActive());
      SettingsProfiles.onContinuousReading(isActive());
    }
  }

  /**
   * Keeps the screen on while reading, with the wake lock and with {@link KeepScreenOn}, which keeps
   * it on where the wake lock doesn't, until reading stops or for at most {@link
   * KeepScreenOn#LIMIT_MS} after the last item.
   */
  private void updateDeviceSleep() {
    if (isActive()) {
      if (!wakeLock.isHeld()) {
        wakeLock.acquire();
      }
      KeepScreenOn.request(KeepScreenOn.READING);
    } else {
      if (wakeLock.isHeld()) {
        wakeLock.release();
      }
      KeepScreenOn.release(KeepScreenOn.READING);
    }
  }

  /**
   * Returns whether full-screen reading is currently active. Equivalent to calling {@code
   * currentState != STATE_STOPPED}.
   *
   * @return Whether full-screen reading is currently active.
   */
  public boolean isActive() {
    return currentState != STATE_STOPPED;
  }

  /**
   * The previousState always keeps the previous state before it changed. TalkBack can determine if
   * the resume is for a continuous reading mode by checking the previousState.
   */
  public boolean isPreviousActive() {
    return previousState != STATE_STOPPED;
  }

  /**
   * As the pause/resume leverages the same gesture, TalkBack caches the last paused node and
   * compare it with the current focused node. If they are not the same, it should be pause action,
   * otherwise, it could be a resume.
   */
  public void pauseOrResumeContinuousReadingState(boolean doPause) {
    @Nullable AccessibilityNodeInfoCompat currentFocused =
        accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false);
    if (currentFocused == null) {
      return;
    }

    if (doPause) { // || !currentFocused.equals(pausedNode)) {
      pausedNode = currentFocused;
      // While paused, the screen turns off as usual.
      KeepScreenOn.release(KeepScreenOn.READING);
    } else {
      pausedNode = null;
      if (isPreviousActive() && speechController.isContinuousReadingPaused()) {
        setReadingState(STATE_READING_FROM_NEXT);
      } else if (isActive()) {
        KeepScreenOn.request(KeepScreenOn.READING);
      }
    }
  }

  public void setSelectionModeEnabled(EventId eventId) {
    AccessibilityNodeInfoCompat node = getSelectTextFocus(eventId, /* speakIfNone= */ true);
    if (node == null) {
      return;
    }

    if (!pipeline.returnFeedback(eventId, Feedback.edit(node, START_SELECT))) {
      pipeline.returnFeedback(eventId, Feedback.sound(R.raw.complete));
      interrupt(/* internal= */ true);
    }
  }

  public void setSelectionModeDisabled(EventId eventId) {
    // Copying mode can be ended with nothing focused, as it goes from window to window.
    AccessibilityNodeInfoCompat node = getSelectTextFocus(eventId, /* speakIfNone= */ false);

    if (!pipeline.returnFeedback(eventId, Feedback.edit(node, END_SELECT)) && node != null) {
      pipeline.returnFeedback(eventId, Feedback.sound(R.raw.complete));
      interrupt(/* internal= */ true);
    }
  }

  private @Nullable AccessibilityNodeInfoCompat getSelectTextFocus(
      EventId eventId, boolean speakIfNone) {
    @Nullable AccessibilityNodeInfoCompat node =
        accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ true);
    if (AccessibilityNodeInfoUtils.isTextSelectable(node)) {
      return node;
    }
    @Nullable AccessibilityNodeInfoCompat editingNode =
        accessibilityFocusMonitor.getEditingNodeFromFocusedKeyboard(node);
    if (editingNode != null) {
      return editingNode;
    }
    // Other text is selected for copying by Backtalk; it speaks if there is none.
    if (node != null) {
      return node;
    }
    if (speakIfNone) {
      pipeline.returnFeedback(eventId, Feedback.speech(service.getString(R.string.not_selectable)));
    }
    return null;
  }

  /** Runnable executed when a node has finished being spoken */
  private final SpeechController.UtteranceCompleteRunnable nodeSpokenRunnable =
      new SpeechController.UtteranceCompleteRunnable() {
        @Override
        public void run(int status) {
          if (isActive() && status != SpeechController.STATUS_INTERRUPTED) {
            moveForward();
          }
        }
      };

  /**
   * A {@link Handler} to retry ReadFromTop action. When the user performs read from top from Global
   * Context Menu, it is possible that when the GCM is closed, {@link
   * AccessibilityServiceCompatUtils#getRootInActiveWindow(AccessibilityService)} is not updated due
   * to race condition. Then read from top action fails. This class is used to retry the action if
   * the active window is not updated yet.
   */
  private static final class RetryReadingHandler extends WeakReferenceHandler<FullScreenReadActor> {
    private static final int MSG_READ_FROM_TOP = 0;
    private static final int MAX_RETRY_COUNT = 10;
    private static final int RETRY_INTERVAL = 50;

    RetryReadingHandler(FullScreenReadActor parent) {
      super(parent, Looper.myLooper());
    }

    @Override
    public void handleMessage(Message msg, FullScreenReadActor parent) {
      if (msg.what == MSG_READ_FROM_TOP) {
        parent.startReadingFromBeginningInternal((EventId) msg.obj, msg.arg1);
      }
    }

    public void clear() {
      removeMessages(MSG_READ_FROM_TOP);
    }

    public boolean tryReadFromTopLater(EventId eventId, int attemptCount) {
      clear();
      if (attemptCount > MAX_RETRY_COUNT) {
        return false;
      }
      final Message msg =
          Message.obtain(
              this,
              MSG_READ_FROM_TOP, /* what */
              attemptCount + 1, /* arg1 */
              0, /* arg2, not necessary*/
              eventId /* obj */);
      sendMessageDelayed(msg, RETRY_INTERVAL);

      return true;
    }
  }
}
