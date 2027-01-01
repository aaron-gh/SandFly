/*
 * Copyright (C) 2023 Google Inc.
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

import static io.github.aaron_gh.sandfly.screenreader.SandFlyExitController.SandFlyMistriggeringRecoveryType.TYPE_AUTOMATIC_TURNOFF_LOCKSCREEN;
import static io.github.aaron_gh.sandfly.screenreader.SandFlyExitController.SandFlyMistriggeringRecoveryType.TYPE_AUTOMATIC_TURNOFF_SHUTDOWN;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageId.PAGE_ID_WELCOME_TO_SANDFLY;
import static io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED;
import static io.github.aaron_gh.sandfly.utils.output.SpeechController.QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH_CAN_IGNORE_INTERRUPTS;

import android.accessibilityservice.AccessibilityService;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.PixelFormat;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup.LayoutParams;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.TextView;
import io.github.aaron_gh.sandfly.screenreader.flags.FeatureFlagReader;
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureHints;
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureShortcutMapping;
import io.github.aaron_gh.sandfly.screenreader.monitor.RingerModeAndScreenMonitor.ScreenChangedListener;
import io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageId;
import io.github.aaron_gh.sandfly.utils.AccessibilityEventListener;
import io.github.aaron_gh.sandfly.utils.AccessibilityEventUtils;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import io.github.aaron_gh.sandfly.utils.monitor.ScreenMonitor;
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem;
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Controller for TalkBack mis-triggering recovery.
 *
 * <ul>
 *   Turns off TalkBack settings
 *   <li>1. When TalkBack-exit button is single-tapped by the user,
 * </ul>
 *
 * <ul>
 *   TalkBack automatically turns off TalkBack settings
 *   <li>When it is device shutdown, the training is active and the current training page is the
 *       welcome-to-TalkBack,
 *   <li>When it enters lockscreen mode, the training is active and the current training page is the
 *       welcome-to-TalkBack,
 * </ul>
 */
public class SandFlyExitController implements AccessibilityEventListener, ScreenChangedListener {

  /** Interfaces to get training state for talkback automatic turn-off. */
  public interface TrainingState {
    /** Returns the current training page ID. */
    PageId getCurrentPageId();

    /** Returns {@code true} if training is active recently. */
    boolean isTrainingRecentActive();
  }

  /**
   * TalkBack mis-triggering recovery type and event. See SandFlyMistriggeringRecoveryEnums. And
   * the enum ordinal should match the proto enums.
   */
  public enum SandFlyMistriggeringRecoveryType {
    TYPE_UNSPECIFIED(0),
    TYPE_SANDFLY_EXIT_BANNER(1),
    TYPE_AUTOMATIC_TURNOFF_LOCKSCREEN(2),
    TYPE_AUTOMATIC_TURNOFF_SHUTDOWN(3),
    TYPE_ACCESSIBILITY_SHORTCUT(4),
    TYPE_SANDFLY_EXIT_WATERMARK(5),
    EVENT_SHOW_SANDFLY_EXIT_WATERMARK(6),
    ;

    private final int index;

    SandFlyMistriggeringRecoveryType(int index) {
      this.index = index;
    }

    int getIndex() {
      return index;
    }
  }

  private TrainingState trainingState;

  private static final String TAG = "SandFlyExitController";
  private static final long TAP_TIMEOUT_MS = ViewConfiguration.getJumpTapTimeout();

  private final SandFlyService service;
  private final Pipeline.FeedbackReturner pipeline;
  private final String exitButtonResName;
  private ActorState actorState;

  private long touchInteractionStartTime;

  /** The button in Tutorial talkback-exit banner. */
  private AccessibilityNodeInfo targetNode = null;

  /** TalkBack-exit watermark on screen. */
  private @Nullable View sandflyExitWatermark;

  public SandFlyExitController(SandFlyService service, Pipeline.FeedbackReturner pipeline) {
    this.service = service;
    this.pipeline = pipeline;
    exitButtonResName = service.getResources().getResourceName(R.id.training_exit_sandfly_button);
  }

  @Override
  public int getEventTypes() {
    return AccessibilityEvent.TYPE_TOUCH_INTERACTION_START
        | AccessibilityEvent.TYPE_TOUCH_INTERACTION_END
        | AccessibilityEvent.TYPE_VIEW_HOVER_ENTER;
  }

  @Override
  public void onAccessibilityEvent(AccessibilityEvent event, EventId eventId) {
    AccessibilityNodeInfo node = AccessibilityEventUtils.getSource(event);
    switch (event.getEventType()) {
      case AccessibilityEvent.TYPE_TOUCH_INTERACTION_START -> {
        touchInteractionStartTime = SystemClock.uptimeMillis();
        targetNode = null;
      }
      case AccessibilityEvent.TYPE_TOUCH_INTERACTION_END -> {
        // ExitBanner handles the click event action.
        if (targetNode != null
            && ((SystemClock.uptimeMillis() - touchInteractionStartTime) < TAP_TIMEOUT_MS)) {
          targetNode.performAction(AccessibilityNodeInfo.ACTION_CLICK);
          targetNode = null;
        }
      }
      case AccessibilityEvent.TYPE_VIEW_HOVER_ENTER -> {
        String viewResIdName = node == null ? "" : node.getViewIdResourceName();
        targetNode = TextUtils.equals(viewResIdName, exitButtonResName) ? node : null;
      }
      default -> {}
    }
  }

  public void onShutDown() {
    if (trainingState == null || !FeatureFlagReader.allowAutomaticTurnOff(service)) {
      return;
    }
    LogUtils.d(TAG, "onShutDown: ");
    turnOffSandFlyIfTutorialActive(TYPE_AUTOMATIC_TURNOFF_SHUTDOWN.getIndex());
  }

  @Override
  public void onScreenChanged(boolean isInteractive, EventId eventId) {
    // TODO optimize the conditions gradually
    if (actorState == null || trainingState == null) {
      return;
    }
    int lastPerformedSystemAction = actorState.getLastSystemAction();
    boolean isDeviceLocked = ScreenMonitor.isDeviceLocked(service);
    LogUtils.d(
        TAG,
        "onScreenChanged: isDeviceLocked=%b , lastPerformedSystemAction=%d",
        isDeviceLocked,
        lastPerformedSystemAction);
    // The device is locked and no system action performed since TalkBack is on.
    if (isDeviceLocked && lastPerformedSystemAction == 0) {
      turnOffSandFlyIfTutorialActive(TYPE_AUTOMATIC_TURNOFF_LOCKSCREEN.getIndex());
    }
  }

  public void setActorState(ActorState actorState) {
    this.actorState = actorState;
  }

  public void setTrainingState(TrainingState state) {
    trainingState = state;
  }

  /**
   * Show TalkBack-exit watermark on screen if Training is not finished properly. When the watermark
   * shows, it speaks a usage hint for TalkBack user and the watermark background fade out after
   * showing 1 min.
   */
  @SuppressLint("InflateParams")
  public void showSandFlyExitWatermark() {
    if (sandflyExitWatermark != null) {
      return;
    }

    LayoutInflater inflater = LayoutInflater.from(service);
    sandflyExitWatermark = inflater.inflate(R.layout.sandfly_exit_watermark, /* root= */ null);
    // The banner says to tap with 3 fingers for the Backtalk menu. If that gesture does something
    // else, it names the setting that hides the banner instead.
    GestureShortcutMapping mapping = service.getGestureShortcutMapping();
    if (mapping != null
        && !GestureHints.isAssigned(
            service,
            mapping,
            AccessibilityService.GESTURE_3_FINGER_SINGLE_TAP,
            service.getString(R.string.shortcut_value_sandfly_breakout))) {
      TextView text = sandflyExitWatermark.findViewById(R.id.sandfly_exit_watermark_text);
      text.setText(R.string.sandfly_exit_watermark_text_no_menu_gesture);
    }

    WindowManager wm = (WindowManager) service.getSystemService(Context.WINDOW_SERVICE);
    final WindowManager.LayoutParams parameters = new WindowManager.LayoutParams();
    parameters.type = WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY;
    parameters.flags =
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
            | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
    parameters.format = PixelFormat.TRANSPARENT;
    parameters.width = LayoutParams.MATCH_PARENT;
    parameters.height = LayoutParams.WRAP_CONTENT;
    parameters.gravity = Gravity.TOP;

    // Prevent crash when IpcClient disconnected.
    try {
      wm.addView(sandflyExitWatermark, parameters);
    } catch (WindowManager.BadTokenException e) {
      LogUtils.e(TAG, "showTalkBackExitWatermark: " + e);
      sandflyExitWatermark = null;
      return;
    }

    announceUsageHint();
  }

  private void announceUsageHint() {
    pipeline.returnFeedback(
        EVENT_ID_UNTRACKED,
        Feedback.speech(
            service.getString(R.string.sandfly_exit_watermark_hint_text),
            SpeakOptions.create()
                .setQueueMode(QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH_CAN_IGNORE_INTERRUPTS)
                .setFlags(
                    FeedbackItem.FLAG_NO_HISTORY
                        | FeedbackItem.FLAG_FORCE_FEEDBACK_ALL)));
  }

  /** Hides TalkBack-exit watermark. */
  public void hideSandFlyExitWatermark() {
    if (sandflyExitWatermark == null) {
      return;
    }
    WindowManager wm = (WindowManager) service.getSystemService(Context.WINDOW_SERVICE);
    wm.removeView(sandflyExitWatermark);
    sandflyExitWatermark = null;
  }

  /** Returns {@code true} if TalkBack-exit watermark is shown. */
  public boolean isSandFlyExitWatermarkShown() {
    return sandflyExitWatermark != null;
  }

  /**
   * Disable TalkBack-exit watermark settings and hide the UI, unless the user has set the switch
   * in Pause and turn off.
   */
  public void disableSandFlyExitWatermark(Context context) {
    SharedPreferences prefs = SharedPreferencesUtils.getSharedPreferences(context);
    if (prefs.getBoolean(context.getString(R.string.pref_show_exit_watermark_user_set_key), false)) {
      return;
    }
    SharedPreferencesUtils.putBooleanPref(
        prefs,
        context.getResources(),
        R.string.pref_show_exit_watermark_key,
        false);
  }

  private void turnOffSandFlyIfTutorialActive(int recoveryType) {
    boolean trainingRecentActive = trainingState.isTrainingRecentActive();
    PageId currentPageId = trainingState.getCurrentPageId();
    LogUtils.w(
        TAG,
        "turnOffTalkBackIfTutorialActive:  trainingActive=%b, current pageId=%d",
        trainingRecentActive,
        currentPageId.ordinal());
    if (!service.hasTrainingFinishedByUser()
        && trainingRecentActive
        && currentPageId == PAGE_ID_WELCOME_TO_SANDFLY) {
      service.requestDisableSandFly(recoveryType);
    }
  }
}
