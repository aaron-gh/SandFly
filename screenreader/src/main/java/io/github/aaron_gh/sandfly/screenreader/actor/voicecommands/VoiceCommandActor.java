/*
 * Copyright (C) 2018 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.github.aaron_gh.sandfly.screenreader.actor.voicecommands;

import static android.speech.SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS;
import static android.speech.SpeechRecognizer.ERROR_NO_MATCH;
import static android.speech.SpeechRecognizer.ERROR_RECOGNIZER_BUSY;
import static android.speech.SpeechRecognizer.ERROR_SPEECH_TIMEOUT;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Speech.Action.SAVE_LAST;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Speech.Action.SILENCE;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Speech.Action.UNSILENCE;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.VoiceRecognition.Action.START_LISTENING;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_ATTEMPT;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_ENGINE_ERROR;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TIMEOUT;
import static io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED;

import android.content.Context;
import android.text.TextUtils;
import androidx.annotation.VisibleForTesting;
import io.github.aaron_gh.sandfly.screenreader.Feedback;
import io.github.aaron_gh.sandfly.screenreader.Feedback.ShowToast;
import io.github.aaron_gh.sandfly.screenreader.Pipeline;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.SandFlyService;
import io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics;
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureHints;
import io.github.aaron_gh.sandfly.screenreader.training.VoiceCommandHelpInitiator;
import io.github.aaron_gh.sandfly.screenreader.utils.SpeechRecognizerPerformer;
import io.github.aaron_gh.sandfly.screenreader.utils.SpeechRecognizerPerformer.SpeechRecognizerRequester;
import io.github.aaron_gh.sandfly.utils.monitor.ScreenMonitor;
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem;
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Starts and ends the voice recognition for Talkback. For more information on implementation check
 * REFERTO
 */
public class VoiceCommandActor implements SpeechRecognizerRequester {

  private static final String TAG = "VoiceCommandActor";
  static final int RECOGNITION_SPEECH_DELAY_MS = 100;
  public static final int TURN_OFF_RECOGNITION_DELAY_MS = 10000;
  private VoiceCommandDialog voiceCommandDialog;
  private final Context sandflyContext;
  private final SandFlyAnalytics analytics;
  private Pipeline.FeedbackReturner pipeline;

  private final VoiceCommandProcessor voiceCommandProcessor;
  private final SpeechRecognizerPerformer speechRecognizerPerformer;

  // Null when the context isn't the running service, as in tests.
  private final @Nullable VoiceCommandEngine engine;
  private final @Nullable VoiceEditing voiceEditing;

  @Override
  public boolean onResult(String command, boolean isPartialResult) {
    LogUtils.v(
        TAG, "handleSpeechCommand with command: \"%s\", isPartial:%b", command, isPartialResult);
    if (!isPartialResult && engine != null) {
      engine.handle(command);
      return true;
    }
    return voiceCommandProcessor.handleSpeechCommand(commandText(command), isPartialResult);
  }

  /** Stops the voice command running, if one is, and voice editing. */
  public void stopCommand() {
    if (engine != null) {
      engine.stop();
    }
    if (voiceEditing != null) {
      voiceEditing.stop(/* announce= */ false);
    }
  }

  /**
   * [speech] in lower case without the punctuation around it, which Google on-device recognition,
   * Whisper, Rambler and AI correction add: "Next heading." is the command "next heading".
   */
  @VisibleForTesting
  static String commandText(String speech) {
    return speech.toLowerCase().replaceAll("^[\\p{P}\\s]+|[\\p{P}\\s]+$", "");
  }

  @Override
  public void onFeedbackEvent(@FeedbackEvent int eventId) {
    LogUtils.v(TAG, "eventToFeedback id = %d", eventId);
    switch (eventId) {
      case EVENT_PLATFORM_NOT_SUPPORT ->
          speak(sandflyContext.getString(R.string.voice_commands_no_action));
      case EVENT_OPERATION_FORBIDDEN_DURING_SUW ->
          speak(sandflyContext.getString(R.string.voice_commands_during_setup_hint));
      case EVENT_DIALOG_CONFIRM ->
          pipeline.returnFeedback(
              EVENT_ID_UNTRACKED,
              Feedback.voiceRecognition(START_LISTENING, /* checkDialog= */ false));
      case EVENT_MIC_PERMISSION_NOT_GRANTED ->
          // If not accepted, show a toast for the user.
          pipeline.returnFeedback(
              EVENT_ID_UNTRACKED,
              Feedback.showToast(
                  ShowToast.Action.SHOW,
                  sandflyContext.getString(R.string.voice_commands_no_mic_permissions),
                  true));
      case EVENT_START_LISTENING -> {
        pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.speech(SILENCE));
        analytics.onVoiceCommandEvent(VOICE_COMMAND_ATTEMPT);
      }
      case EVENT_STOP_LISTENING ->
          pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.speech(UNSILENCE));
      case EVENT_FEATURE_UNAVAILABLE ->
          pipeline.returnFeedback(
              EVENT_ID_UNTRACKED,
              Feedback.showToast(
                  ShowToast.Action.SHOW,
                  sandflyContext.getString(R.string.voice_commands_no_voice_recognition_ability),
                  false));
      default -> LogUtils.e(TAG, "Unrecognized event caught.");
    }
  }

  @Override
  public void onError(int error) {
    LogUtils.d(TAG, "errorCallback with error: %d", error);
    switch (error) {
      case ERROR_INSUFFICIENT_PERMISSIONS ->
          speakDelayed(sandflyContext, R.string.voice_commands_no_mic_permissions);
      case ERROR_RECOGNIZER_BUSY ->
          speakDelayed(sandflyContext, R.string.voice_commands_many_requests);
      case ERROR_NO_MATCH ->
          speakDelayed(
              sandflyContext.getString(
                  R.string.voice_commands_partial_result,
                  sandflyContext.getString(R.string.title_pref_help)));
      case ERROR_SPEECH_TIMEOUT ->
          speakDelayed(
              sandflyContext.getString(
                  R.string.voice_commands_timeout,
                  sandflyContext.getString(R.string.title_pref_help)));
      default -> speakDelayed(sandflyContext, R.string.voice_commands_error);
    }
    analytics.onVoiceCommandEvent(
        error == ERROR_SPEECH_TIMEOUT ? VOICE_COMMAND_TIMEOUT : VOICE_COMMAND_ENGINE_ERROR);
    analytics.onVoiceCommandError(error);
  }

  /** Constructor to initialize variables needed from GestureController. */
  public VoiceCommandActor(
      Context context,
      VoiceCommandProcessor voiceCommandProcessor,
      SandFlyAnalytics analytics,
      SpeechRecognizerPerformer speechRecognizerPerformer) {
    sandflyContext = context;
    this.voiceCommandProcessor = voiceCommandProcessor;
    this.analytics = analytics;
    this.speechRecognizerPerformer = speechRecognizerPerformer;
    engine =
        context instanceof SandFlyService sandFlyService
            ? new VoiceCommandEngine(sandFlyService, voiceCommandProcessor)
            : null;
    voiceEditing =
        context instanceof SandFlyService service
            ? new VoiceEditing(service, voiceCommandProcessor)
            : null;
    speechRecognizerPerformer.setListener(this);
    speechRecognizerPerformer.setCorrectsDictation(false);
  }

  public void setPipeline(Pipeline.FeedbackReturner pipeline) {
    this.pipeline = pipeline;
    voiceCommandDialog = new VoiceCommandDialog(sandflyContext, pipeline);
  }

  /**
   * Looks to see if the appropriate mic permissions are given for voice commands and start to
   * listen if has mic permission.
   *
   * @param checkDialog If the dialog is dismissed and call startListening() again, it needs to
   *     ignore checking dialog display preference, or the dialog would show again.
   */
  public void getSpeechPermissionAndListen(boolean checkDialog) {
    if (checkDialog && voiceCommandDialog.getShouldShowDialogPref()) {
      voiceCommandDialog.showDialog();
      return;
    }
    LogUtils.v(TAG, "getSpeechPermissionAndListen with checkDialog: %b", checkDialog);
    speechRecognizerPerformer.doListening();
  }

  public void startListeningIfScreenNotLocked(boolean checkDialog, String nodeMenuShortcut) {
    if (!sayIfScreenLocked(nodeMenuShortcut)) {
      pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.speech(SAVE_LAST));
      getSpeechPermissionAndListen(checkDialog);
    }
  }

  /**
   * Says that voice commands aren't available while the screen is locked, with the gesture of the
   * SandFly menu, [nodeMenuShortcut], when it is locked, and returns whether it is.
   */
  public boolean sayIfScreenLocked(String nodeMenuShortcut) {
    if (!ScreenMonitor.isDeviceLocked(sandflyContext)) {
      return false;
    }
    // Names where to assign a gesture when none opens the Backtalk menu.
    String menuGesture =
        TextUtils.isEmpty(nodeMenuShortcut)
            ? GestureHints.gestureSettingsPath(sandflyContext)
            : GestureHints.lowerCaseFirst(sandflyContext, nodeMenuShortcut);
    speak(sandflyContext.getString(R.string.voice_command_screen_locked_hint, menuGesture));
    return true;
  }

  /**
   * Runs [text], typed in braille or on a physical keyboard, as the same text said as a voice
   * command runs, with the same spoken feedback.
   */
  public void runTypedCommand(String text) {
    LogUtils.d(TAG, "Typed voice command");
    onResult(text, /* isPartialResult= */ false);
  }

  /** Stops speech recognition. */
  public void stopListening() {
    speechRecognizerPerformer.stopListening();
  }

  /** Returns first run tutorial dialog for voice commands */
  @VisibleForTesting
  public VoiceCommandDialog getVoiceCommandDialog() {
    return voiceCommandDialog;
  }

  /** Starts the activity of voice command help pages. */
  public void showCommandsHelpPage() {
    sandflyContext.startActivity(
        VoiceCommandHelpInitiator.createVoiceCommandHelpIntent(sandflyContext));
  }

  // TODO: Remove this once the bug is resolved.
  /** Speak into the voice-commands speech queue. Used internally and by GestureController. */
  public void speakDelayed(Context context, int stringResourceId) {
    speakDelayed(context.getString(stringResourceId));
  }

  public void speakDelayed(String text) {
    SpeakOptions speakOptions =
        SpeakOptions.create()
            .setFlags(
                FeedbackItem.FLAG_NO_HISTORY
                    | FeedbackItem.FLAG_FORCE_FEEDBACK_ALL);
    pipeline.returnFeedback(
        // TODO: Add performance EventId support for speech commands.
        EVENT_ID_UNTRACKED,
        Feedback.speech(text, speakOptions).setDelayMs(RECOGNITION_SPEECH_DELAY_MS));
  }

  private void speak(String text) {
    SpeakOptions speakOptions =
        SpeakOptions.create()
            .setFlags(
                FeedbackItem.FLAG_NO_HISTORY
                    | FeedbackItem.FLAG_FORCE_FEEDBACK_ALL);
    pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.speech(text, speakOptions));
  }
}
