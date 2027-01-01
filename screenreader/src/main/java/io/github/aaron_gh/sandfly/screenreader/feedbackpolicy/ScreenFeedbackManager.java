/*
 * Copyright (C) 2016 The Android Open Source Project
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

package io.github.aaron_gh.sandfly.screenreader.feedbackpolicy;

import static android.view.accessibility.AccessibilityEvent.CONTENT_CHANGE_TYPE_PANE_APPEARED;
import static android.view.accessibility.AccessibilityEvent.CONTENT_CHANGE_TYPE_PANE_DISAPPEARED;
import static android.view.accessibility.AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.HINT;
import static io.github.aaron_gh.sandfly.utils.AccessibilityWindowInfoUtils.WINDOW_ID_NONE;

import android.accessibilityservice.AccessibilityService;
import android.app.Notification;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.SystemClock;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.text.style.LocaleSpan;
import android.util.SparseArray;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import androidx.annotation.VisibleForTesting;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.Pipeline;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.compositor.Compositor;
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.EventState;
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.ProcessorAccessibilityHints;
import io.github.aaron_gh.sandfly.screenreader.flags.FeatureFlagReader;
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureHints;
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureShortcutMapping;
import io.github.aaron_gh.sandfly.screenreader.report.ReportNotes;
import io.github.aaron_gh.sandfly.screenreader.soundthemes.EventSounds;
import io.github.aaron_gh.sandfly.utils.AccessibilityEventListener;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.AccessibilityServiceCompatUtils;
import io.github.aaron_gh.sandfly.utils.AccessibilityWindowInfoUtils;
import io.github.aaron_gh.sandfly.utils.FeatureSupport;
import io.github.aaron_gh.sandfly.utils.Filter;
import io.github.aaron_gh.sandfly.utils.FocusFinder;
import io.github.aaron_gh.sandfly.utils.FormFactorUtils;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.utils.PureFunction;
import io.github.aaron_gh.sandfly.utils.ReadOnly;
import io.github.aaron_gh.sandfly.utils.Role;
import io.github.aaron_gh.sandfly.utils.Role.RoleName;
import io.github.aaron_gh.sandfly.utils.StringBuilderUtils;
import io.github.aaron_gh.sandfly.utils.WindowUtils;
import io.github.aaron_gh.sandfly.utils.input.WindowEventInterpreter;
import io.github.aaron_gh.sandfly.utils.input.WindowEventInterpreter.Announcement;
import io.github.aaron_gh.sandfly.utils.monitor.RecentUserInput;
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem;
import io.github.aaron_gh.sandfly.utils.output.SpeechController;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import com.google.errorprone.annotations.FormatMethod;
import com.google.errorprone.annotations.FormatString;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Generates speech for window events, functioning as both feedback-policy-mapper & speech-actor.
 *
 * <p>The overall design is to have 3 stages, similar to Compositor:
 *
 * <ol>
 *   <li>Event interpretation, which outputs a complete description of the event that can be logged
 *       to tell us all we need to know about what happened.
 *   <li>Feedback rules, which are stateless (aka static) and independent of the android operating
 *       system version. The feedback can be logged to tell us all we need to know about what
 *       talkback is trying to do in response to the event. This happens in composeFeedback().
 *   <li>Feedback methods, which provide a simple interface for speaking and acting on the
 *       user-interface.
 * </ol>
 */
public class ScreenFeedbackManager
    implements AccessibilityEventListener, WindowEventInterpreter.WindowEventHandler {

  // TODO: Move this to Mappers, using talkback.Feedback

  private static final String TAG = "ScreenFeedbackManager";

  /** Event types that are handled by ScreenFeedbackManager. */
  private static final int MASK_EVENTS_HANDLED_BY_SCREEN_FEEDBACK_MANAGER =
      AccessibilityEvent.TYPE_WINDOWS_CHANGED
          | TYPE_WINDOW_STATE_CHANGED
          | AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED;

  /**
   * How long after a notification arrives a pane that appears in a system window is taken to be
   * shown for that notification, in milliseconds.
   */
  @VisibleForTesting static final long NOTIFICATION_PANE_MS = 3000;

  private final WindowEventInterpreter interpreter;
  private boolean listeningToInterpreter = false;
  protected FeedbackComposer feedbackComposer;

  // Context used by this class.
  protected final AccessibilityService service;
  private final Compositor.@NonNull TextComposer compositor;

  private final Pipeline.FeedbackReturner pipeline;

  /** Event time of the last key press that stopped speech, in uptime milliseconds. */
  private long speechStoppedByKeyTime = 0;

  /** When the last notification arrived, in uptime milliseconds, or -1. */
  private long notificationTime = -1;

  /**
   * Set from the Window names setting's "cut off by the first item" choice. When on, the window
   * name interrupts speech that started before the window changed, and the first item focused in
   * the new window interrupts the window name. Other window speech, such as volume and keyboard
   * announcements, is not affected.
   */
  private static volatile boolean firstItemInterruptsWindowName;

  /**
   * Cleared by the Window names setting's "Never" choice, which drops window names. The window
   * sound and vibration still play.
   */
  private static volatile boolean windowNamesSpoken = true;

  /**
   * Set from the Window names only when the app changes switch: a window name from the app of the
   * last window name is not spoken.
   */
  private static volatile boolean windowNamesOnAppChange;

  private final RepeatedWindowNames repeatedWindowNames = new RepeatedWindowNames();

  private final RepeatedWebDialogs repeatedWebDialogs = new RepeatedWebDialogs();
  private final @Nullable FocusFinder focusFinder;

  private static volatile String keyboardShownOrHidden = SoundOrSpeech.SPEECH;

  /**
   * Sets Announce keyboard shown or hidden, a {@link SoundOrSpeech} value. Speech reports an
   * on-screen keyboard being shown or hidden with {@link SoundOrSpeech#SPEECH} and {@link
   * SoundOrSpeech#SOUND_AND_SPEECH}, and with {@link SoundOrSpeech#SOUND} when the sound doesn't
   * play.
   */
  public static void setKeyboardShownOrHidden(String mode) {
    keyboardShownOrHidden = mode;
  }

  private static boolean keyboardShownOrHiddenSpoken(boolean shown) {
    return SoundOrSpeech.modeSpeaks(
        keyboardShownOrHidden, shown ? R.raw.keyboard_opened : R.raw.keyboard_closed);
  }

  private static volatile boolean keyboardShownInterrupts;

  /** Sets whether "Showing <keyboard>" interrupts speech in progress rather than waiting for it. */
  public static void setKeyboardShownInterrupts(boolean interrupts) {
    keyboardShownInterrupts = interrupts;
  }

  /** Returns whether the input method window appeared or disappeared, not just changed title. */
  static boolean isKeyboardShownOrHidden(WindowEventInterpreter.EventInterpretation interpretation) {
    return (interpretation.getInputMethod().getId() == WINDOW_ID_NONE)
        != (interpretation.getInputMethod().getOldId() == WINDOW_ID_NONE);
  }

  /** Sets the Window names setting, one of {@link WindowNamesSetting}'s constants. */
  public static void setWindowNames(String windowNames) {
    firstItemInterruptsWindowName = windowNames.equals(WindowNamesSetting.UNTIL_FIRST_ITEM);
    windowNamesSpoken = !windowNames.equals(WindowNamesSetting.NEVER);
  }

  /** Sets the Window names only when the app changes switch. */
  public static void setWindowNamesOnAppChange(boolean onAppChange) {
    windowNamesOnAppChange = onAppChange;
  }

  public static boolean firstItemInterruptsWindowName() {
    return firstItemInterruptsWindowName;
  }

  public static boolean windowNamesSpoken() {
    return windowNamesSpoken;
  }

  public ScreenFeedbackManager(
      AccessibilityService service,
      @NonNull WindowEventInterpreter windowEventInterpreter,
      Compositor.@NonNull TextComposer compositor,
      FocusFinder focusFinder,
      GestureShortcutMapping gestureShortcutMapping,
      Pipeline.FeedbackReturner pipeline) {
    this.interpreter = windowEventInterpreter;
    this.focusFinder = focusFinder;
    feedbackComposer = new FeedbackComposer(service, focusFinder, gestureShortcutMapping);

    this.service = service;
    this.compositor = compositor;
    this.pipeline = pipeline;
  }

  @Override
  public int getEventTypes() {
    return MASK_EVENTS_HANDLED_BY_SCREEN_FEEDBACK_MANAGER;
  }

  @Override
  public void onAccessibilityEvent(AccessibilityEvent event, EventId eventId) {
    switch (event.getEventType()) {
      case AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED -> {
        // Toasts come as this event type too, without a notification.
        if ((event.getParcelableData() instanceof Notification)
            || Notification.class.getName().contentEquals(String.valueOf(event.getClassName()))) {
          // The time it is received, as RecentUserInput records the user's input.
          notificationTime = SystemClock.uptimeMillis();
        }
        return;
      }
      default -> {}
    }
    // Skip the delayed interpret if doesn't allow the announcement.
    getInterpreter().interpret(event, eventId, allowAnnounce(event));
  }

  /**
   * Returns whether a pane appeared in a system window for a notification that arrived, not for
   * something the user did: a notification arrived {@link #NOTIFICATION_PANE_MS} or less before
   * {@code now}, and the user's last input, {@code userInputTime}, came before it: a touch, gesture,
   * key, braille input or voice command, see {@link RecentUserInput}. Some phones, such as Vivo's, show the
   * notification shade's pane for a heads-up notification without the shade being opened.
   */
  @VisibleForTesting
  static boolean followsNotification(long notificationTime, long userInputTime, long now) {
    return notificationTime >= 0
        && now - notificationTime <= NOTIFICATION_PANE_MS
        && userInputTime < notificationTime;
  }

  /** Whether the pane that appeared in {@code interpretation} was shown for a notification. */
  /**
   * Returns whether the interpretation is a web dialog's pane-appeared event that repeats the last
   * one spoken, as {@link RepeatedWebDialogs} finds.
   */
  private boolean isRepeatedWebDialog(WindowEventInterpreter.EventInterpretation interpretation) {
    if (!FeatureFlagReader.enableSpeakDialogContent(service)
        || !interpretation.isWebDialogOpenedEvent()) {
      return false;
    }
    @Nullable AccessibilityNodeInfoCompat dialog =
        AccessibilityNodeInfoUtils.toCompat(interpretation.getSourceNode());
    if (dialog == null) {
      return false;
    }
    return repeatedWebDialogs.isRepeated(
        dialog, SystemClock.uptimeMillis(), () -> isFocusInside(dialog));
  }

  private boolean isFocusInside(AccessibilityNodeInfoCompat dialog) {
    if (focusFinder == null) {
      return false;
    }
    @Nullable AccessibilityNodeInfoCompat focus =
        focusFinder.findFocusCompat(AccessibilityNodeInfo.FOCUS_ACCESSIBILITY);
    return focus != null
        && (focus.equals(dialog) || AccessibilityNodeInfoUtils.hasAncestor(focus, dialog));
  }

  private boolean isNotificationPane(WindowEventInterpreter.EventInterpretation interpretation) {
    if (interpretation.getEventType() != TYPE_WINDOW_STATE_CHANGED
        || interpretation.getContentChangeTypes() != CONTENT_CHANGE_TYPE_PANE_APPEARED
        || !followsNotification(
            notificationTime,
            RecentUserInput.lastInputUptimeMs(),
            SystemClock.uptimeMillis())) {
      return false;
    }
    int windowId = interpretation.getEventSourceWindow().getId();
    SparseArray<List<AccessibilityWindowInfo>> windowsOnAllDisplays =
        AccessibilityServiceCompatUtils.getWindowsOnAllDisplays(service);
    for (int i = 0; i < windowsOnAllDisplays.size(); i++) {
      List<AccessibilityWindowInfo> windows = windowsOnAllDisplays.valueAt(i);
      if (windows == null) {
        continue;
      }
      for (AccessibilityWindowInfo window : windows) {
        if (window.getId() == windowId) {
          return window.getType() == AccessibilityWindowInfo.TYPE_SYSTEM;
        }
      }
    }
    return false;
  }

  /**
   * Records a key press that stopped speech. A window change that started before it isn't
   * announced, so that its title isn't spoken after the speech the key caused.
   */
  public void onSpeechStoppedByKey(KeyEvent keyEvent) {
    speechStoppedByKeyTime = keyEvent.getEventTime();
  }

  /** Returns whether a key stopped speech after this window change started. */
  private boolean speechStoppedByKeySince(
      WindowEventInterpreter.EventInterpretation interpretation) {
    long windowChangeTime = interpretation.getEventStartTime();
    return windowChangeTime != 0 && speechStoppedByKeyTime >= windowChangeTime;
  }

  public WindowEventInterpreter getInterpreter() {
    // Interpreter requires an initialized listener, so add listener on-demand.
    if (!listeningToInterpreter) {
      interpreter.addPriorityListener(this);
      listeningToInterpreter = true;
    }
    return interpreter;
  }

  private void checkSpeaker() {
    if (pipeline == null) {
      throw new IllegalStateException();
    }
  }

  protected void speak(
      CharSequence utterance,
      @Nullable CharSequence hint,
      EventId eventId,
      boolean forceFeedbackEvenIfAudioPlaybackActive,
      boolean forceFeedbackEvenIfMicrophoneActive,
      boolean forceFeedbackEvenIfSsbActive,
      boolean sourceIsVolumeControl,
      boolean windowName,
      int queueMode,
      boolean windowSound) {
    if ((hint != null)) {
      pipeline.returnFeedback(
          eventId, ProcessorAccessibilityHints.screenEventToHint(hint, service, compositor));
    }

    int flags =
        (forceFeedbackEvenIfAudioPlaybackActive
                ? FeedbackItem.FLAG_FORCE_FEEDBACK_EVEN_IF_AUDIO_PLAYBACK_ACTIVE
                : 0)
            | FeedbackItem.FLAG_FORCE_FEEDBACK_EVEN_IF_PHONE_CALL_ACTIVE
            | (forceFeedbackEvenIfMicrophoneActive
                ? FeedbackItem.FLAG_FORCE_FEEDBACK_EVEN_IF_MICROPHONE_ACTIVE
                : 0)
            | (forceFeedbackEvenIfSsbActive
                ? FeedbackItem.FLAG_FORCE_FEEDBACK_EVEN_IF_SSB_ACTIVE
                : 0)
            | (sourceIsVolumeControl ? FeedbackItem.FLAG_SOURCE_IS_VOLUME_CONTROL : 0);

    SpeechController.SpeakOptions speakOptions = speakOptions(queueMode, flags, windowName);

    io.github.aaron_gh.sandfly.screenreader.Feedback.Part.Builder part =
        io.github.aaron_gh.sandfly.screenreader.Feedback.speech(utterance, speakOptions)
            .vibration(io.github.aaron_gh.sandfly.utils.R.array.window_state_pattern);
    if (windowSound) {
      part = part.sound(io.github.aaron_gh.sandfly.utils.R.raw.window_state);
    }
    pipeline.returnFeedback(eventId, part);
  }

  /**
   * Returns the options to speak window speech with. A window name replaces the name of an earlier
   * window that waits to be spoken, which resists new speech with "Always" and would otherwise be
   * said after the new window's name. A name being spoken is left to end.
   */
  @VisibleForTesting
  static SpeechController.SpeakOptions speakOptions(int queueMode, int flags, boolean windowName) {
    SpeechController.SpeakOptions options =
        SpeechController.SpeakOptions.create().setQueueMode(queueMode).setFlags(flags);
    if (windowName) {
      options
          .setUtteranceGroup(SpeechController.UTTERANCE_GROUP_WINDOW_NAMES)
          .setFlags(flags | FeedbackItem.FLAG_CLEAR_QUEUED_UTTERANCES_WITH_SAME_UTTERANCE_GROUP);
    }
    return options;
  }

  /**
   * Returns the queue mode of a part of window speech. With {@code interruptFirstPart}, set when
   * the speech says a keyboard is shown and Keyboard shown interrupts speech is on, the first part
   * spoken interrupts earlier speech and the rest of the window speech follows it.
   */
  @VisibleForTesting
  static int queueMode(
      boolean firstItemInterruptsWindowName,
      boolean windowName,
      boolean firstPart,
      boolean interruptFirstPart) {
    if (interruptFirstPart && firstPart) {
      return SpeechController.QUEUE_MODE_INTERRUPT;
    }
    if (!(firstItemInterruptsWindowName && windowName)) {
      return SpeechController.QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH;
    }
    return firstPart ? SpeechController.QUEUE_MODE_INTERRUPT : SpeechController.QUEUE_MODE_QUEUE;
  }

  private static boolean hasKeyboardShown(Feedback feedback) {
    for (FeedbackPart part : feedback.getParts()) {
      if (part.isKeyboardShown()) {
        return true;
      }
    }
    return false;
  }

  @Override
  public void handle(
      WindowEventInterpreter.EventInterpretation interpretation, @Nullable EventId eventId) {
    if (interpretation == null) {
      return;
    }

    if ((interpretation.getContentChangeTypes() & CONTENT_CHANGE_TYPE_PANE_DISAPPEARED) != 0
        || interpretation.getMainWindowsChanged()) {
      repeatedWebDialogs.clear();
    }

    boolean doFeedback = customHandle(interpretation, eventId);
    if (!doFeedback) {
      return;
    }

    if (isRepeatedWebDialog(interpretation)) {
      LogUtils.d(TAG, "Web dialog not spoken: it repeats the one just spoken");
      return;
    }

    // Generate feedback from interpreted event.
    boolean notificationPane = isNotificationPane(interpretation);
    if (notificationPane) {
      LogUtils.d(TAG, "Pane title not spoken: the pane appeared for a notification");
    }
    Feedback feedback =
        feedbackComposer.composeFeedback(
            interpretation, /* speakPaneTitle= */ !notificationPane, /* logDepth= */ 0);
    LogUtils.v(TAG, "feedback=%s", feedback);

    if (!feedback.isEmpty()) {
      pipeline.returnFeedback(
          eventId,
          io.github.aaron_gh.sandfly.screenreader.Feedback.interrupt(HINT, /* level= */ 2));
    }

    // This will throw exception if has no any speaker.
    checkSpeaker();

    // Speak each feedback part.
    @Nullable Announcement announcement = interpretation.getAnnouncement();
    boolean sourceIsVolumeControl =
        (announcement != null) && announcement.isFromVolumeControlPanel();
    boolean firstPart = true;
    boolean droppedWindowName = false;
    boolean interruptFirstPart = keyboardShownInterrupts && hasKeyboardShown(feedback);
    // Worked out at the first part it applies to, as finding the windows' apps can ask the apps.
    @Nullable Boolean appSpeechLeftUnsaid = null;
    // The theme's Dialog opened or Pop-up sound for this change can stand in for the window sound.
    boolean windowSound =
        !EventSounds.replacesWindowSound(
            service, interpretation.getEventStartTime(), SystemClock.uptimeMillis());
    if (!windowSound) {
      LogUtils.d(TAG, "Window change sound left out: a dialog or pop-up sound played for it");
    }
    for (FeedbackPart feedbackPart : feedback.getParts()) {
      if (!windowNamesSpoken && feedbackPart.isWindowName()) {
        droppedWindowName = true;
        continue;
      }
      if (feedbackPart.isWindowName() || feedbackPart.isAppAnnouncement()) {
        if (appSpeechLeftUnsaid == null) {
          appSpeechLeftUnsaid = leavesAppSpeechUnsaid(interpretation);
        }
        boolean repeated =
            !appSpeechLeftUnsaid
                && feedbackPart.isWindowName()
                && repeatedWindowNames.isRepeated(
                    windowSpeechPackage(interpretation, feedbackPart),
                    feedbackPart.getSpeech(),
                    SystemClock.uptimeMillis(),
                    windowNamesOnAppChange);
        noteWindowSpeech(interpretation, feedbackPart, appSpeechLeftUnsaid || repeated);
        if (appSpeechLeftUnsaid || repeated) {
          LogUtils.d(
              TAG,
              repeated
                  ? (windowNamesOnAppChange
                      ? "Window name not spoken, same app as the last name"
                      : "Window name not spoken, repeated by its app")
                  : "Window speech not spoken, from an app with its own speech");
          droppedWindowName = true;
          continue;
        }
      }
      int queueMode =
          queueMode(
              firstItemInterruptsWindowName,
              feedbackPart.isWindowName(),
              firstPart,
              interruptFirstPart);
      speak(
          feedbackPart.getSpeech(),
          feedbackPart.getHint(),
          eventId,
          feedbackPart.getForceFeedbackEvenIfAudioPlaybackActive(),
          feedbackPart.getForceFeedbackEvenIfMicrophoneActive(),
          feedbackPart.getForceFeedbackEvenIfSsbActive(),
          sourceIsVolumeControl,
          feedbackPart.isWindowName(),
          queueMode,
          windowSound);
      if (feedbackPart.isWindowName()) {
        SpokenWindowName.spoken(
            windowSpeechWindowId(interpretation),
            windowSpeechPackage(interpretation, feedbackPart),
            feedbackPart.getSpeech(),
            SystemClock.uptimeMillis());
      }
      firstPart = false;
    }
    // The window name was the only speech: still play the window sound and vibration.
    if (droppedWindowName && firstPart) {
      pipeline.returnFeedback(
          eventId,
          windowSound
              ? io.github.aaron_gh.sandfly.screenreader.Feedback.sound(
                      io.github.aaron_gh.sandfly.utils.R.raw.window_state)
                  .vibration(io.github.aaron_gh.sandfly.utils.R.array.window_state_pattern)
              : io.github.aaron_gh.sandfly.screenreader.Feedback.vibration(
                  io.github.aaron_gh.sandfly.utils.R.array.window_state_pattern));
    }
  }

  /**
   * Adds a window name or app announcement of {@code interpretation} to {@link
   * ReportNotes#appSpeech}, with the package of the announcement or of the event that titled the
   * window. Asks the apps nothing.
   */
  private void noteWindowSpeech(
      WindowEventInterpreter.EventInterpretation interpretation,
      FeedbackPart feedbackPart,
      boolean leftUnsaid) {
    int windowId = windowSpeechWindowId(interpretation);
    @Nullable CharSequence packageName = windowSpeechPackage(interpretation, feedbackPart);
    ReportNotes.appSpeech.add(
        ReportNotes.appSpeechNote(
            feedbackPart.isAppAnnouncement() ? "Window announcement" : "Window name",
            packageName,
            /* className= */ null,
            (windowId == WINDOW_ID_NONE) ? -1 : windowId,
            /* sourcePackage= */ null,
            leftUnsaid,
            feedbackPart.getSpeech()));
  }

  /** The window whose name or announcement {@code interpretation} is, or WINDOW_ID_NONE. */
  private static int windowSpeechWindowId(WindowEventInterpreter.EventInterpretation interpretation) {
    int windowId = interpretation.getEventSourceWindow().getId();
    return (windowId == WINDOW_ID_NONE) ? interpretation.getWindowA().getId() : windowId;
  }

  /**
   * The package of the announcement, or of the event that titled the window, or null when it isn't
   * known. Asks the apps nothing.
   */
  private @Nullable CharSequence windowSpeechPackage(
      WindowEventInterpreter.EventInterpretation interpretation, FeedbackPart feedbackPart) {
    @Nullable Announcement announcement = interpretation.getAnnouncement();
    if (feedbackPart.isAppAnnouncement() && announcement != null) {
      return announcement.packageName();
    }
    int windowId = windowSpeechWindowId(interpretation);
    return (windowId == WINDOW_ID_NONE) ? null : interpreter.getWindowEventPackageName(windowId);
  }

  /**
   * Whether {@link AppSpeechFilter} leaves the window names and app announcements of {@code
   * interpretation} unsaid: whether they come from a package it always leaves unsaid, or whether it
   * does for the app of one of the windows that changed, or for any app when their apps aren't
   * known.
   */
  private boolean leavesAppSpeechUnsaid(WindowEventInterpreter.EventInterpretation interpretation) {
    @Nullable Announcement announcement = interpretation.getAnnouncement();
    if (announcement != null
        && AppSpeechFilter.alwaysMutes(
            AppSpeechFilter.Source.APP_SPEECH, announcement.packageName())) {
      return true;
    }
    // Only the packages of the events that titled the windows, as asking the apps takes time.
    int[] titledWindowIds = {
      interpretation.getEventSourceWindow().getId(),
      interpretation.getWindowA().getId(),
      interpretation.getWindowB().getId(),
    };
    for (int windowId : titledWindowIds) {
      if (windowId != WINDOW_ID_NONE
          && AppSpeechFilter.alwaysMutes(
              AppSpeechFilter.Source.APP_SPEECH, interpreter.getWindowEventPackageName(windowId))) {
        return true;
      }
    }
    if (!AppSpeechFilter.isActive()) {
      return false;
    }
    boolean anyPackage = false;
    if (announcement != null && announcement.packageName() != null) {
      anyPackage = true;
      if (AppSpeechFilter.mutes(AppSpeechFilter.Source.APP_SPEECH, announcement.packageName())) {
        return true;
      }
    }
    int[] windowIds = {
      interpretation.getEventSourceWindow().getId(),
      interpretation.getWindowA().getId(),
      interpretation.getWindowB().getId(),
      interpretation.getOtherActiveWindow().getId(),
    };
    for (int windowId : windowIds) {
      if (windowId == WINDOW_ID_NONE) {
        continue;
      }
      @Nullable CharSequence packageName = interpreter.getWindowPackageName(windowId);
      if (packageName == null) {
        continue;
      }
      anyPackage = true;
      if (AppSpeechFilter.mutes(AppSpeechFilter.Source.APP_SPEECH, packageName)) {
        return true;
      }
    }
    return !anyPackage && AppSpeechFilter.mutes(AppSpeechFilter.Source.APP_SPEECH, null);
  }

  private boolean allowAnnounce(AccessibilityEvent event) {
    // If the user performs a cursor control(copy, paste, start selection mode, etc) in the
    // talkback context menu and lands back to the edit text, a TYPE_WINDOWS_CHANGED and a
    // TYPE_WINDOW_STATE_CHANGED events will be fired. We should skip these two events to
    // avoid announcing the window title.
    boolean allowAnnounce = true;
    if (event.getEventType() == AccessibilityEvent.TYPE_WINDOWS_CHANGED
        && EventState.getInstance()
            .checkAndClearRecentFlag(
                EventState.EVENT_SKIP_WINDOWS_CHANGED_PROCESSING_AFTER_CURSOR_CONTROL)) {
      allowAnnounce = false;
    }
    if (event.getEventType() == TYPE_WINDOW_STATE_CHANGED
        && EventState.getInstance()
            .checkAndClearRecentFlag(
                EventState.EVENT_SKIP_WINDOW_STATE_CHANGED_PROCESSING_AFTER_CURSOR_CONTROL)) {
      allowAnnounce = false;
    }

    return allowAnnounce;
  }

  /** Handle of interpreted event, and return whether to compose speech. */
  protected boolean customHandle(
      WindowEventInterpreter.EventInterpretation interpretation, @Nullable EventId eventId) {
    if (interpretation == null) {
      return false;
    }

    // Dialog opened events should be read regardless of whether the windows are stable.
    if (FeatureFlagReader.enableSpeakDialogContent(service)
        && interpretation.isWebDialogOpenedEvent()) {
      return interpretation.isAllowAnnounce()
          && !speechStoppedByKeySince(interpretation);
    }

    // For original event, perform some state & UI actions, even if windows are unstable.
    if (interpretation.isOriginalEvent()) {
      if (!interpretation.isAllowAnnounce()) {
        interpretation.setMainWindowsChanged(false);
      }
    }

    // Only speak if windows are stable and the event allows announcement.
    return interpretation.areWindowsStable()
        && interpretation.isAllowAnnounce()
        && !speechStoppedByKeySince(interpretation);
  }

  private static Resources getLocalizedResources(Context context, Locale desiredLocale) {
    Configuration conf = context.getResources().getConfiguration();
    conf = new Configuration(conf);
    conf.setLocale(desiredLocale);
    Context localizedContext = context.createConfigurationContext(conf);
    return localizedContext.getResources();
  }

  /** Inner class used for speech feedback generation. */
  @PureFunction
  @VisibleForTesting
  static class FeedbackComposer {

    private final AccessibilityService service;
    private final @Nullable FocusFinder focusFinder;
    private final @Nullable GestureShortcutMapping gestureShortcutMapping;

    public FeedbackComposer(
        AccessibilityService service,
        @Nullable FocusFinder focusFinder,
        @Nullable GestureShortcutMapping gestureShortcutMapping) {
      this.service = service;
      this.focusFinder = focusFinder;
      this.gestureShortcutMapping = gestureShortcutMapping;
    }

    /**
     * Compose speech feedback for fully interpreted window event, statelessly.
     *
     * @param speakPaneTitle whether a pane that appeared in the event's window has its title spoken
     */
    public Feedback composeFeedback(
        WindowEventInterpreter.EventInterpretation interpretation,
        boolean speakPaneTitle,
        final int logDepth) {

      logCompose(logDepth, "composeFeedback", "interpretation=%s", interpretation);

      Feedback feedback = new Feedback();

      if (isWakeUpForWear(interpretation)) {
        // Only announce unread notification feedback on wake up experience for wear and have early
        // return to avoid unwanted window title announcement.
        FeedbackPart part = getFeedbackPartUnreadNotificationOnWakeUpIfNecessary();
        if (part != null) {
          feedback.addPart(part);
        }
        return feedback;
      }

      // Compose feedback for announcement.
      Announcement announcement = interpretation.getAnnouncement();
      boolean keyboardChangeSilent =
          isKeyboardShownOrHidden(interpretation)
              && !keyboardShownOrHiddenSpoken(
                  interpretation.getInputMethod().getId() != WINDOW_ID_NONE);
      if (announcement != null && !(keyboardChangeSilent && announcement.isFromInputMethodEditor())) {
        logCompose(logDepth, "composeFeedback", "announcement");
        feedback.addPart(
            new FeedbackPart(announcement.text())
                .appAnnouncement(
                    !announcement.isFromVolumeControlPanel()
                        && !announcement.isFromInputMethodEditor())
                .forceFeedbackEvenIfAudioPlaybackActive(!announcement.isFromVolumeControlPanel())
                .forceFeedbackEvenIfMicrophoneActive(!announcement.isFromVolumeControlPanel())
                .forceFeedbackEvenIfSsbActive(announcement.isFromInputMethodEditor()));
      }

      // Compose feedback for IME window
      if (interpretation.getShouldAnnounceInputMethodChange() && !keyboardChangeSilent) {
        logCompose(logDepth, "composeFeedback", "input method");
        CharSequence inputMethodFeedback;
        boolean keyboardShown = interpretation.getInputMethod().getId() != WINDOW_ID_NONE;
        if (!keyboardShown) {
          inputMethodFeedback = service.getString(R.string.hide_keyboard_window);
        } else {
          // Keyboard title may contain LocaleSpan. Try to get the whole string in the same language
          // and set the LocaleSpan back to the whole string, so TTS can speak the whole string
          // without chunking by the specified language.
          CharSequence title = interpretation.getInputMethod().getTitleForFeedback();
          SpannableString titleSpannable = new SpannableString(title);
          LocaleSpan[] localeSpans =
              titleSpannable.getSpans(0, titleSpannable.length(), LocaleSpan.class);
          if (localeSpans.length > 0) {
            Resources resources = getLocalizedResources(service, localeSpans[0].getLocale());
            inputMethodFeedback = resources.getString(R.string.show_keyboard_window, title);
            SpannableString feedbackSpannable = new SpannableString(inputMethodFeedback);
            feedbackSpannable.setSpan(localeSpans[0], 0, feedbackSpannable.length(), 0);
            inputMethodFeedback = feedbackSpannable;
          } else {
            inputMethodFeedback = service.getString(R.string.show_keyboard_window, title);
          }
        }
        feedback.addPart(
            new FeedbackPart(inputMethodFeedback)
                .keyboardShown(keyboardShown)
                .forceFeedbackEvenIfAudioPlaybackActive(true)
                .forceFeedbackEvenIfMicrophoneActive(true));
      }

      // Generate spoken feedback for main window changes.
      CharSequence utterance = "";
      CharSequence hint = null;

      if (FeatureFlagReader.enableSpeakDialogContent(service)
          && interpretation.isWebDialogOpenedEvent()) {
        logCompose(logDepth, "composeFeedback", "dialog opened");
        // Generate spoken feedback for dialog window appearance. Note that this logic is in a
        // separate if-statement block to ensure that the dialog title is not announced again if the
        // dialog content is already being announced.
        utterance = getPaneDialogUtterance(interpretation);
      } else if (interpretation.getMainWindowsChanged()) {
        if (interpretation.getOtherActiveWindow().getId() != WINDOW_ID_NONE) {
          logCompose(logDepth, "composeFeedback", "other active window");
          utterance = interpretation.getOtherActiveWindow().getTitleForFeedback();
        } else if (interpretation.getWindowA().getId() != WINDOW_ID_NONE) {
          if (interpretation.getWindowB().getId() == WINDOW_ID_NONE) {
            // Single window mode.
            logCompose(logDepth, "composeFeedback", "single window mode");
            utterance = interpretation.getWindowA().getTitleForFeedback();
          } else {
            // Either Split screen mode or multi-panel.
            logCompose(logDepth, "composeFeedback", "split-screen/multi-panel mode");
            int feedbackTemplate;
            if (interpretation.getHorizontalPlacement()) {
              if (WindowUtils.isScreenLayoutRTL(service)) {
                feedbackTemplate = R.string.template_split_screen_mode_landscape_rtl;
              } else {
                feedbackTemplate = R.string.template_split_screen_mode_landscape_ltr;
              }
            } else {
              feedbackTemplate = R.string.template_split_screen_mode_portrait;
            }

            utterance =
                service.getString(
                    feedbackTemplate,
                    interpretation.getWindowA().getTitleForFeedback(),
                    interpretation.getWindowB().getTitleForFeedback());
          }
        }
      }

      // Append picture-in-picture window description.
      if ((interpretation.getMainWindowsChanged() || interpretation.getPicInPicChanged())
          && interpretation.getPicInPic().getId() != WINDOW_ID_NONE
          && interpretation.getOtherActiveWindow().getId() == WINDOW_ID_NONE) {
        logCompose(logDepth, "composeFeedback", "picture-in-picture");
        CharSequence picInPicWindowTitle = interpretation.getPicInPic().getTitleForFeedback();
        if (picInPicWindowTitle == null) {
          picInPicWindowTitle = ""; // Notify that pic-in-pic exists, even if title unavailable.
        }
        utterance =
            appendTemplate(
                service,
                utterance,
                R.string.template_overlay_window,
                picInPicWindowTitle,
                logDepth + 1);
      }

      // In case no announcement is generated, checks the source window of the received event.
      if (TextUtils.isEmpty(utterance)) {
        logCompose(logDepth, "composeFeedback", "Event source window");
        int fromWindowId = interpretation.getEventSourceWindow().getId();

        // For TYPE_WINDOW_STATE_CHANGED events, only announce the accessibility pane title.
        if (interpretation.getEventType() == TYPE_WINDOW_STATE_CHANGED) {
          if (interpretation.getContentChangeTypes() == CONTENT_CHANGE_TYPE_PANE_APPEARED
              && speakPaneTitle) {
            logCompose(logDepth, "composeFeedback", "Pane appeared");
            utterance = interpretation.getEventSourceWindow().getTitleForFeedback();
          }
        } else {
          if (interpretation.getWindowChangeTypes() != AccessibilityEvent.WINDOWS_CHANGE_REMOVED
              && fromWindowId != WINDOW_ID_NONE
              && interpretation.getEventSourceWindow().idOrTitleChanged()) {
            logCompose(logDepth, "composeFeedback", "Window changed");
            // TODO: For window changed events, announce the title from the new window.
            // utterance = interpretation.getEventSourceWindow().getTitleForFeedback();
          }
        }
      }

      // Custom the feedback if the composer needs.
      feedback = customizeFeedback(service, feedback, interpretation, logDepth);

      // Return feedback.
      if (!TextUtils.isEmpty(utterance)) {
        feedback.addPart(
            new FeedbackPart(utterance)
                .windowName(true)
                .hint(hint)
                .forceFeedbackEvenIfAudioPlaybackActive(true)
                .forceFeedbackEvenIfMicrophoneActive(true));
      }
      feedback.setReadOnly();
      return feedback;
    }

    private boolean isWakeUpForWear(WindowEventInterpreter.EventInterpretation interpretation) {
      return FormFactorUtils.isAndroidWear() && interpretation.isInterpretFirstTimeWhenWakeUp();
    }

    private @Nullable FeedbackPart getFeedbackPartUnreadNotificationOnWakeUpIfNecessary() {
      for (AccessibilityWindowInfo window : AccessibilityServiceCompatUtils.getWindows(service)) {
        AccessibilityNodeInfoCompat root = AccessibilityNodeInfoUtils.toCompat(AccessibilityWindowInfoUtils.getRoot(window));
        AccessibilityNodeInfoCompat unreadNode =
            AccessibilityNodeInfoUtils.getSelfOrMatchingDescendant(
                root,
                new Filter<AccessibilityNodeInfoCompat>() {
                  @Override
                  public boolean accept(AccessibilityNodeInfoCompat node) {
                    return AccessibilityNodeInfoUtils.isWearUnreadNotificationDot(node);
                  }
                });

        if (unreadNode != null) {
          return new FeedbackPart(unreadNode.getContentDescription())
              .forceFeedbackEvenIfAudioPlaybackActive(true)
              .forceFeedbackEvenIfMicrophoneActive(true);
        }
      }
      return null;
    }

    private CharSequence appendTemplate(
        Context context,
        @Nullable CharSequence text,
        int templateResId,
        CharSequence templateArg,
        final int logDepth) {
      logCompose(logDepth, "appendTemplate", "templateArg=%s", templateArg);
      CharSequence templatedText = context.getString(templateResId, templateArg);
      SpannableStringBuilder builder = new SpannableStringBuilder((text == null) ? "" : text);
      StringBuilderUtils.appendWithSeparator(builder, templatedText);
      return builder;
    }

    private Feedback customizeFeedback(
        Context context,
        Feedback feedback,
        WindowEventInterpreter.EventInterpretation interpretation,
        final int logDepth) {
      // Compose feedback for the popup window, such as auto-complete suggestions window.
      // To navigate to access the suggestions window when the suggestions window popups,
      // the user can
      // 1. perform a previous-window gesture when a11y focus is on IME window.
      // 2. perform a next-item gesture when a11y focus is on the auto-complete textView.
      if (focusFinder == null || gestureShortcutMapping == null) {
        return feedback;
      }
      if (interpretation.getAnchorNodeRole() == Role.ROLE_EDIT_TEXT) {
        logCompose(logDepth, "customComposeFeedback", "auto-complete suggestions");
        AccessibilityNodeInfoCompat focus =
            focusFinder.findFocusCompat(AccessibilityNodeInfo.FOCUS_ACCESSIBILITY);
        if (focus == null) {
          return feedback;
        }
        final String gesture;
        if ((Role.getRole(focus) == Role.ROLE_EDIT_TEXT
            && AccessibilityWindowInfoUtils.getAnchoredWindow(focus) != null)) {
          gesture =
              gestureShortcutMapping.getGestureFromActionKey(
                  context.getString(R.string.shortcut_value_next));
        } else if (focus.getWindow().getType() == AccessibilityWindowInfo.TYPE_INPUT_METHOD) {
          gesture =
              gestureShortcutMapping.getGestureFromActionKey(
                  context.getString(R.string.shortcut_value_previous_window));
        } else {
          return feedback;
        }
        String utterance =
            (FeatureSupport.isMultiFingerGestureSupported() && gesture != null)
                ? context.getString(
                    R.string.suggestions_window_available_with_gesture,
                    GestureHints.lowerCaseFirst(context, gesture))
                : context.getString(R.string.suggestions_window_available);
        feedback.addPart(
            new FeedbackPart(utterance)
                .forceFeedbackEvenIfAudioPlaybackActive(true)
                .forceFeedbackEvenIfMicrophoneActive(true));
      }
      return feedback;
    }

    /**
     * Returns the utterance for pane dialog window appearance, reading some or all of the dialog's
     * content.
     *
     * @param interpretation The event interpretation.
     * @return The utterance for dialog window appearance. If the dialog is an alert dialog, the
     *     utterance will include all nodes with text in the dialog. Otherwise, the utterance will
     *     include nodes with text up until the focused node. Returns an empty string if the dialog
     *     does not have any nodes with text, or if the dialog is not an alert dialog and there is
     *     no focused node.
     */
    private String getPaneDialogUtterance(
        WindowEventInterpreter.EventInterpretation interpretation) {
      if (!FeatureFlagReader.enableSpeakDialogContent(service)
          || !interpretation.isWebDialogOpenedEvent()) {
        return "";
      }

      @Nullable AccessibilityNodeInfo eventSourceNode = interpretation.getSourceNode();
      if (eventSourceNode == null) {
        return "";
      }

      Filter<AccessibilityNodeInfoCompat> hasTextFilter =
          new Filter<AccessibilityNodeInfoCompat>() {
            @Override
            public boolean accept(AccessibilityNodeInfoCompat info) {
              // Skip the dialog node itself to avoid duplicate announcements.
              @RoleName int role = Role.getRole(info);
              if (role == Role.ROLE_DIALOG || role == Role.ROLE_ALERT_DIALOG) {
                return false;
              }
              // Return only nodes with text.
              return !TextUtils.isEmpty(info.getText());
            }
          };

      AccessibilityNodeInfoCompat dialogNode = AccessibilityNodeInfoUtils.toCompat(eventSourceNode);
      @RoleName int dialogRole = Role.getRole(dialogNode);
      List<AccessibilityNodeInfoCompat> childrenWithText = new ArrayList<>();
      switch (dialogRole) {
        case Role.ROLE_DIALOG -> {
          // For non-alert dialogs, announce content up until the focused node.
          if (focusFinder == null) {
            return "";
          }
          @Nullable AccessibilityNodeInfoCompat focusedNode =
              focusFinder.findFocusCompat(AccessibilityNodeInfo.FOCUS_ACCESSIBILITY);
          childrenWithText =
              AccessibilityNodeInfoUtils.getMatchingDescendantsOrRootUntilNode(
                  dialogNode, hasTextFilter, /* stopNode= */ focusedNode);
        }
        case Role.ROLE_ALERT_DIALOG ->
            // For alert dialogs, announce all content in the dialog.
            childrenWithText =
                AccessibilityNodeInfoUtils.getMatchingDescendantsOrRoot(dialogNode, hasTextFilter);
        default ->
            // Checking for isDialogOpenedEvent() should prevent this from happening.
            throw new IllegalStateException("Unexpected dialog role: " + dialogRole);
      }

      if (childrenWithText == null) {
        return "";
      }

      SpannableStringBuilder dialogContent = new SpannableStringBuilder();
      for (AccessibilityNodeInfoCompat child : childrenWithText) {
        StringBuilderUtils.appendWithSeparator(dialogContent, child.getText());
      }

      if (dialogContent.length() > 0) {
        return dialogContent.toString();
      }

      return "";
    }
  }

  // /////////////////////////////////////////////////////////////////////////////////////
  // Inner class: speech output

  /** Data container specifying speech, feedback timing, etc. */
  protected static class Feedback extends ReadOnly {
    private final List<FeedbackPart> parts = new ArrayList<>();

    public void addPart(FeedbackPart part) {
      checkIsWritable();
      parts.add(part);
    }

    public List<FeedbackPart> getParts() {
      return isWritable() ? parts : Collections.unmodifiableList(parts);
    }

    public boolean isEmpty() {
      return parts.isEmpty();
    }

    @Override
    public String toString() {
      StringBuilder strings = new StringBuilder();
      for (FeedbackPart part : parts) {
        strings.append("[").append(part).append("] ");
      }
      return strings.toString();
    }
  }

  /** Data container used by Feedback, with a builder-style interface. */
  protected static class FeedbackPart {
    private final CharSequence speech;
    private @Nullable CharSequence hint;

    // Follows REFERTO.
    private boolean forceFeedbackEvenIfAudioPlaybackActive = false;
    private boolean forceFeedbackEvenIfMicrophoneActive = false;
    private boolean forceFeedbackEvenIfSsbActive = false;
    private boolean windowName = false;
    private boolean appAnnouncement = false;
    private boolean keyboardShown = false;

    public FeedbackPart(CharSequence speech) {
      this.speech = speech;
    }

    /**
     * Marks an announcement of the window change that an app made, as opposed to one from the
     * volume panel or the keyboard.
     */
    @CanIgnoreReturnValue
    public FeedbackPart appAnnouncement(boolean appAnnouncement) {
      this.appAnnouncement = appAnnouncement;
      return this;
    }

    public boolean isAppAnnouncement() {
      return appAnnouncement;
    }

    /** Marks the part that names the window, as opposed to an announcement. */
    @CanIgnoreReturnValue
    public FeedbackPart windowName(boolean windowName) {
      this.windowName = windowName;
      return this;
    }

    public boolean isWindowName() {
      return windowName;
    }

    /** Marks the "Showing <keyboard>" part. */
    @CanIgnoreReturnValue
    public FeedbackPart keyboardShown(boolean keyboardShown) {
      this.keyboardShown = keyboardShown;
      return this;
    }

    public boolean isKeyboardShown() {
      return keyboardShown;
    }

    @CanIgnoreReturnValue
    public FeedbackPart hint(@Nullable CharSequence hint) {
      this.hint = hint;
      return this;
    }

    @CanIgnoreReturnValue
    public FeedbackPart forceFeedbackEvenIfAudioPlaybackActive(boolean force) {
      forceFeedbackEvenIfAudioPlaybackActive = force;
      return this;
    }

    @CanIgnoreReturnValue
    public FeedbackPart forceFeedbackEvenIfMicrophoneActive(boolean force) {
      forceFeedbackEvenIfMicrophoneActive = force;
      return this;
    }

    @CanIgnoreReturnValue
    public FeedbackPart forceFeedbackEvenIfSsbActive(boolean force) {
      forceFeedbackEvenIfSsbActive = force;
      return this;
    }

    public CharSequence getSpeech() {
      return speech;
    }

    public @Nullable CharSequence getHint() {
      return hint;
    }

    public boolean getForceFeedbackEvenIfAudioPlaybackActive() {
      return forceFeedbackEvenIfAudioPlaybackActive;
    }

    public boolean getForceFeedbackEvenIfMicrophoneActive() {
      return forceFeedbackEvenIfMicrophoneActive;
    }

    public boolean getForceFeedbackEvenIfSsbActive() {
      return forceFeedbackEvenIfSsbActive;
    }

    @Override
    public String toString() {
      return StringBuilderUtils.joinFields(
          formatString(speech).toString(),
          (hint == null ? "" : " hint:" + formatString(hint)),
          StringBuilderUtils.optionalTag(
              "forceFeedbackEvenIfAudioPlaybackActive", forceFeedbackEvenIfAudioPlaybackActive),
          StringBuilderUtils.optionalTag(
              " forceFeedbackEvenIfMicrophoneActive", forceFeedbackEvenIfMicrophoneActive),
          StringBuilderUtils.optionalTag(
              " forceFeedbackEvenIfSsbActive", forceFeedbackEvenIfSsbActive));
    }
  }

  // /////////////////////////////////////////////////////////////////////////////////////
  // Logging functions

  private static CharSequence formatString(CharSequence text) {
    return (text == null) ? "null" : String.format("\"%s\"", text);
  }

  @FormatMethod
  protected static void logCompose(
      final int depth, String methodName, @FormatString String format, Object... args) {

    // Compute indentation.
    char[] indentChars = new char[depth * 2];
    Arrays.fill(indentChars, ' ');
    String indent = new String(indentChars);

    // Log message.
    LogUtils.v(TAG, "%s%s() %s", indent, methodName, String.format(format, args));
  }
}
