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

package io.github.aaron_gh.sandfly.screenreader.focusmanagement;


import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.accessibility.AccessibilityWindowInfo;
import androidx.annotation.VisibleForTesting;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.ActorState;
import io.github.aaron_gh.sandfly.screenreader.Interpretation;
import io.github.aaron_gh.sandfly.screenreader.Pipeline;
import io.github.aaron_gh.sandfly.screenreader.TouchInteractionMonitor;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.interpreter.ScreenState;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.AccessibilityFocusActionHistory;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.AccessibilityFocusActionHistory.WindowIdentifier;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionInfo;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionRecord;
import io.github.aaron_gh.sandfly.screenreader.interpreters.AccessibilityFocusInterpreter;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.utils.input.WindowEventInterpreter;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;

/** The event-interpreter for window-events affecting focus. */
public class FocusProcessorForScreenStateChange {
  protected static final String TAG = "FocusProcessor-ScreenStateChange";

  /** Focus result for {@code onScreenStateChanged}. */
  public enum FocusResult {
    FAIL_NO_ACTIVE_WINDOW(-3),
    FAIL_HAS_INTERACTION(-2),
    FAIL_HAS_VALID_FOCUS(-1),
    FAIL_DEFAULT(0),
    SUCCESS(1);
    final int value;

    FocusResult(int result) {
      this.value = result;
    }
  }

  private Pipeline.InterpretationReceiver pipeline;
  private ActorState actorState;
  private final AccessibilityFocusMonitor accessibilityFocusMonitor;
  private final Handler screenStateDelayer;

  @VisibleForTesting long handledOverrideFocusRestoreUptimeMs = 0;

  /**
   * Set from the "Move focus to new windows" setting. When off, a window change places no focus,
   * including when a Backtalk menu or dialog opens or closes. Focus left in a window that is no
   * longer active is cleared, so that the next swipe starts in the new window.
   */
  private static volatile boolean focusNewWindows = true;

  public static void setFocusNewWindows(boolean focus) {
    focusNewWindows = focus;
  }

  public static boolean focusesNewWindows() {
    return focusNewWindows;
  }

  public FocusProcessorForScreenStateChange(AccessibilityFocusMonitor accessibilityFocusMonitor) {
    this.accessibilityFocusMonitor = accessibilityFocusMonitor;
    screenStateDelayer = new Handler(Looper.getMainLooper());
  }

  public void setPipeline(Pipeline.InterpretationReceiver pipeline) {
    this.pipeline = pipeline;
  }

  public void setActorState(ActorState actorState) {
    this.actorState = actorState;
  }

  /**
   * Called by {@link AccessibilityFocusInterpreter} to process focus and return the result of focus
   * status. The focus action may be delayed if the window transition waiting time doesn't reach out
   * to {@link WindowEventInterpreter#getWindowChangeDelayMs()}.
   *
   * @param screenState current screen state
   * @param eventId event id
   * @return return {@code true} if event is interpreted as a valid focus-event
   */
  public boolean onScreenStateChanged(ScreenState screenState, EventId eventId) {
    long windowEventInterpreterDelayTimeMs =
        SystemClock.uptimeMillis() - screenState.getScreenTransitionStartTime();
    LogUtils.d(
        TAG,
        "Screen state changed : Duration=%s, From: %s",
        windowEventInterpreterDelayTimeMs,
        screenState);
    long windowChangeDelayMs = WindowEventInterpreter.getWindowChangeDelayMs();
    if (windowEventInterpreterDelayTimeMs <= 0
        || windowEventInterpreterDelayTimeMs >= windowChangeDelayMs) {
      FocusResult result = onScreenStateChangedInternal(screenState, eventId);
      LogUtils.d(TAG, "Screen state changed with result=%s", result);
      return (result == FocusResult.SUCCESS);
    }

    // Delay the action of assigning the initial focus for screen state changed. Since TalkBack will
    // announce the window title first, users shouldn't feel this delay and it allows us to steal
    // some time waiting for the window transition.
    long delayTime = windowChangeDelayMs - windowEventInterpreterDelayTimeMs;
    screenStateDelayer.removeCallbacksAndMessages(/* token= */ null);
    screenStateDelayer.postDelayed(
        () -> {
          FocusResult result = onScreenStateChangedInternal(screenState, eventId);
          LogUtils.d(
              TAG, "Delayed screen state changed with result=%s, delayTime=%s", result, delayTime);
        },
        delayTime);

    return true;
  }

  @VisibleForTesting
  FocusResult onScreenStateChangedInternal(ScreenState screenState, EventId eventId) {
    try {
      AccessibilityWindowInfo currentActiveWindow = screenState.getActiveWindow();
      if (currentActiveWindow == null) {
        return FocusResult.FAIL_NO_ACTIVE_WINDOW;
      }

      WindowIdentifier windowIdentifier =
          WindowIdentifier.create(currentActiveWindow.getId(), screenState);

      AccessibilityFocusActionHistory.Reader history = actorState.getFocusHistory();
      // REFERTO. Initial focus will be skipped if user interacts on old window. So we
      // only skip initial focus if the interaction is happened on active window to ensure it can
      // grant focus.
      FocusActionRecord lastRecordOnActiveWindow =
          history.getLastFocusActionRecordInWindow(windowIdentifier);
      if ((lastRecordOnActiveWindow != null)
          && (lastRecordOnActiveWindow.getActionTime()
              > screenState.getScreenTransitionStartTime())) {
        int sourceAction = lastRecordOnActiveWindow.getExtraInfo().sourceAction;
        if ((sourceAction == FocusActionInfo.TOUCH_EXPLORATION)
            || (sourceAction == FocusActionInfo.LOGICAL_NAVIGATION)) {
          // User changes accessibility focus on active window during window transition, don't set
          // initial focus here.
          return FocusResult.FAIL_HAS_INTERACTION;
        }
      }

      if (hasValidAccessibilityFocusInWindow(currentActiveWindow)) {
        returnFocusAfterBack(screenState, currentActiveWindow, history, eventId);
        return FocusResult.FAIL_HAS_VALID_FOCUS;
      }

      // A finger that went down on the new screen is about to explore it or make a gesture there.
      // Focus placed now would be spoken as the finger reaches an item, and touching that item
      // would stop it and say it again.
      long transitionStart = screenState.getScreenTransitionStartTime();
      if (transitionStart > 0
          && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
          && TouchInteractionMonitor.isOwnTouchSince(transitionStart)) {
        LogUtils.d(TAG, "Initial focus left out: a touch started after the window change");
        return FocusResult.FAIL_HAS_INTERACTION;
      }

      boolean forceRestoreFocus =
          (actorState.getOverrideFocusRestoreUptimeMs() > handledOverrideFocusRestoreUptimeMs);

      pipeline.input(
          eventId,
          /* event= */ null,
          Interpretation.WindowChange.create(forceRestoreFocus, screenState));

      return FocusResult.SUCCESS;

    } finally {
      /**
       * Refresh the update-time whenever window transition finished. Sometimes focus won't restore
       * in special cases, like dismiss dialog when screen off. If we don't refresh the flag, it
       * won't restore focus at screen off stage but restore focus at next visible window transition
       * instead.
       */
      handledOverrideFocusRestoreUptimeMs = actorState.getOverrideFocusRestoreUptimeMs();
    }
  }

  /**
   * A Back that shows the screen before in the same window, as SandFly's settings do, can leave
   * focus on a control that both screens show, such as Navigate up. Focus then still goes to the
   * list item activated before, or else to the item focused last on that screen, as when the Back
   * takes focus away.
   */
  private void returnFocusAfterBack(
      ScreenState screenState,
      AccessibilityWindowInfo window,
      AccessibilityFocusActionHistory.Reader history,
      EventId eventId) {
    long now = SystemClock.uptimeMillis();
    // Checked first so that focus is read again only while a Back waits.
    if (!focusNewWindows || !history.isBackPendingInWindow(now, window.getId())) {
      return;
    }
    AccessibilityNodeInfoCompat focus =
        accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false);
    if (focus != null && history.isBackPendingAtFocus(now, window.getId(), focus)) {
      pipeline.input(eventId, Interpretation.WindowChange.focusKeptAfterBack(screenState));
    }
  }

  /**
   * Whether accessibility focus is in {@code window} now. The window is the copy taken when the
   * windows settled, up to the window-change delay before, so its own accessibility focus state
   * misses focus that the app or the user moved there since, such as an app focusing its first
   * item. Placing initial focus then moves focus again, or says the same item twice.
   */
  private boolean hasValidAccessibilityFocusInWindow(AccessibilityWindowInfo window) {
    AccessibilityNodeInfoCompat currentFocus =
        accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false);
    boolean valid =
        (currentFocus != null)
            && AccessibilityNodeInfoUtils.isVisible(currentFocus)
            && (currentFocus.getWindowId() == window.getId());
    if (!valid) {
      LogUtils.d(TAG, "hasValidAccessibilityFocusInWindow: no focus in window %d", window.getId());
    }
    return valid;
  }
}
