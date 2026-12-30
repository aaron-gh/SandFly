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

package io.github.aaron_gh.sandfly.screenreader;

import static android.media.AudioAttributes.USAGE_GAME;
import static android.media.AudioAttributes.USAGE_MEDIA;

import android.content.Context;
import android.content.Intent;
import android.media.AudioPlaybackConfiguration;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.telephony.TelephonyManager;
import androidx.annotation.IntDef;
import androidx.annotation.VisibleForTesting;
import io.github.aaron_gh.sandfly.screenreader.monitor.CallStateMonitor;
import io.github.aaron_gh.sandfly.screenreader.notifications.NotificationReader;
import io.github.aaron_gh.sandfly.screenreader.report.ReportNotes;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import io.github.aaron_gh.sandfly.utils.monitor.AudioPlaybackMonitor;
import io.github.aaron_gh.sandfly.utils.monitor.HeadphoneStateMonitor;
import io.github.aaron_gh.sandfly.utils.monitor.MediaRecorderMonitor;
import io.github.aaron_gh.sandfly.utils.monitor.MediaRecorderMonitor.MicrophoneStateChangedListener;
import io.github.aaron_gh.sandfly.utils.monitor.SpeechStateMonitor;
import io.github.aaron_gh.sandfly.utils.monitor.RecentUserInput;
import io.github.aaron_gh.sandfly.utils.monitor.VoiceActionDelegate;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Monitors voice actions from other applications. Prevents TalkBack's audio feedback from
 * interfering with voice assist applications.
 */
public class VoiceActionMonitor implements VoiceActionDelegate {

  private static final String TAG = "VoiceActionMonitor";

  private static final int SSB = 0;
  private static final int MEDIA_RECORDER = 1;
  private static final int AUDIO_PLAYBACK = 2;
  private static final int CALL_STATE = 3;

  @VisibleForTesting
  // The waiting time to ensure "Talkback on" is read out.
  protected static final int WAITING_INITIAL_ANNOUNCEMENT_FINISHED_MS = 2000;

  private final SandFlyService service;
  private final MediaRecorderMonitor mediaRecorderMonitor;
  private final AudioPlaybackMonitor audioPlaybackMonitor;
  private final CallStateMonitor callStateMonitor;
  private final SpeechStateMonitor speechStateMonitor;

  private boolean skipInterruption = true;

  /**
   * How long another app's voice recognition must go on before SandFly's speech stops for it. Some
   * phones run a recognition of under 200 ms after each touch or utterance, which cut speech off
   * after its first words (report 738). Dictation and voice assistants record far longer.
   */
  private static final long VOICE_INPUT_SETTLE_MS = 500;

  private final Handler mainHandler = new Handler(Looper.getMainLooper());

  private final Runnable interruptForVoiceInput = this::interruptForVoiceInput;

  private final HeldRecording heldRecording = new HeldRecording();

  /** Defines voice action sources that would interrupt TalkBack audio. */
  @IntDef({
    SSB,
    MEDIA_RECORDER,
    AUDIO_PLAYBACK,
    CALL_STATE,
  })
  @Retention(RetentionPolicy.SOURCE)
  @interface VoiceActionSource {}

  private final MediaRecorderMonitor.MicrophoneStateChangedListener microphoneStateChangedListener =
      new MicrophoneStateChangedListener() {
        @Override
        public void onMicrophoneActivated() {
          boolean touchPassedToApp =
              Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                  && TouchInteractionMonitor.isTouchPassedToApp();
          heldRecording.onRecordingStarted(touchPassedToApp);
          if (touchPassedToApp) {
            ReportNotes.audio.add(
                "Recording started during a held touch: quiet until the next input");
          }
          if (isHeadphoneOn()) {
            return;
          }
          // A recording usually starts because the user pressed record, so what Backtalk says about
          // that is left to finish, except while the record button is held down, as for a voice
          // message, which would record it.
          if (speechStateMonitor.isListening()) {
            interruptForVoiceInput();
          } else if (mediaRecorderMonitor.isVoiceRecognitionActive()) {
            mainHandler.removeCallbacks(interruptForVoiceInput);
            mainHandler.postDelayed(interruptForVoiceInput, VOICE_INPUT_SETTLE_MS);
          } else if (heldRecording.isQuiet()) {
            interruptSandFlyAudio(MEDIA_RECORDER);
          }
        }

        @Override
        public void onMicrophoneDeactivated() {
          mainHandler.removeCallbacks(interruptForVoiceInput);
          heldRecording.onRecordingStopped();
        }
      };

  /** Stops SandFly's speech for voice input that is still under way. */
  private void interruptForVoiceInput() {
    if (isHeadphoneOn() || !isListeningForVoice()) {
      return;
    }
    interruptSandFlyAudio(MEDIA_RECORDER);
    // A voice profile's engine reading a notification isn't SandFly's speech.
    NotificationReader.onVoiceInputStarted();
  }

  private final AudioPlaybackMonitor.AudioPlaybackStateChangedListener
      audioPlaybackStateChangedListener =
          (configs) -> {
            if (skipInterruption) {
              return;
            }
            // No need to interrupt if only media and game playback are activated.
            for (AudioPlaybackConfiguration config : configs) {
              int usage = config.getAudioAttributes().getUsage();
              if (usage == USAGE_MEDIA || usage == USAGE_GAME) {
                continue;
              }

              LogUtils.v(
                  TAG,
                  "AudioPlaybackStateChangedListener: interruptTalkBackAudio (config=%s)",
                  config);
              interruptSandFlyAudio(AUDIO_PLAYBACK);
              break;
            }
          };

  private final CallStateMonitor.CallStateChangedListener callStateChangedListener =
      (oldState, newState) -> {
        if (newState == TelephonyManager.CALL_STATE_OFFHOOK) {
          interruptSandFlyAudio(CALL_STATE);
        }
      };

  public VoiceActionMonitor(
      SandFlyService service,
      CallStateMonitor callStateMonitor,
      SpeechStateMonitor speechStateMonitor) {
    this.service = service;

    this.speechStateMonitor = speechStateMonitor;

    mediaRecorderMonitor = new MediaRecorderMonitor(service);
    mediaRecorderMonitor.setMicrophoneStateChangedListener(microphoneStateChangedListener);

    audioPlaybackMonitor = new AudioPlaybackMonitor(service);
    audioPlaybackMonitor.setAudioPlaybackStateChangedListener(audioPlaybackStateChangedListener);

    this.callStateMonitor = callStateMonitor;
    callStateMonitor.addCallStateChangedListener(callStateChangedListener);
  }

  /** Used for test only. Updates phone call state in instrumentation test. */
  // TODO: Revisit this method when instrumentation test is settled down.
  public void onReceivePhoneStateChangedIntent(Context context, Intent intent) {
    if (callStateMonitor != null
        && CallStateMonitor.STATE_CHANGED_FILTER.hasAction(intent.getAction())) {
      callStateMonitor.onReceive(context, intent);
    } else {
      throw new RuntimeException("Unable to send intent.");
    }
  }

  public void onSpeakingForcedFeedback() {
    interruptOtherAudio();
  }

  /** Returns {@code true} if audio play back is active. */
  public boolean isAudioPlaybackActive() {
    return audioPlaybackMonitor.isAudioPlaybackActive() || speechStateMonitor.isSpeaking();
  }

  /**
   * Returns {@code true} if speech that doesn't answer the user would be picked up by the
   * microphone without a headset: during voice input, such as dictation or voice commands, and
   * during a recording if the user chose to keep it quiet. Speech within a moment of something the
   * user did still counts as answering them, such as the home screen after the gesture that goes
   * home, or a deletion on the braille keyboard, which the app reports rather than Backtalk.
   * During a recording started while a touch was passed to the app, such as a voice message held
   * down, it is quiet whatever the setting; see {@link #isHeldRecordingQuiet}.
   */
  public boolean isMicrophoneActiveAndHeadphoneOff() {
    if (isHeadphoneOn()) {
      return false;
    }
    if (isListeningForVoice()) {
      return true;
    }
    if (!mediaRecorderMonitor.isMicrophoneActive()) {
      return false;
    }
    if (heldRecording.isQuiet()) {
      return true;
    }
    return quietsSpeechWhileRecording() && !RecentUserInput.isRecent();
  }

  /**
   * Returns {@code true} if an app records a recording that was started while a touch was passed
   * to it, such as a WhatsApp voice message held down with a double tap and hold, without
   * headphones, and the user has done nothing since the hold. All speech is quiet then, including
   * speech that is otherwise spoken during recordings, such as window names and the number of list
   * items, which the app's own changes for the recording cause.
   */
  public boolean isHeldRecordingQuiet() {
    return heldRecording.isQuiet() && mediaRecorderMonitor.isMicrophoneActive() && !isHeadphoneOn();
  }

  /**
   * Returns {@code true} if speech left out for an app's recording has its sounds left out too:
   * during a held recording, see {@link #isHeldRecordingQuiet}, or while an app records without
   * headphones and Quiet while recording is on, unless the speech answers the user. Voice input
   * alone, such as dictation, leaves the sounds in.
   */
  public boolean isRecordingQuiet() {
    if (isHeadphoneOn() || !mediaRecorderMonitor.isMicrophoneActive()) {
      return false;
    }
    return heldRecording.isQuiet() || (quietsSpeechWhileRecording() && !RecentUserInput.isRecent());
  }

  /** A touch has ended, after it was marked as user input. */
  public void onTouchInteractionEnd() {
    heldRecording.onTouchInteractionEnded();
  }

  private boolean isListeningForVoice() {
    return mediaRecorderMonitor.isVoiceRecognitionActive() || speechStateMonitor.isListening();
  }

  private boolean quietsSpeechWhileRecording() {
    return SharedPreferencesUtils.getBooleanPref(
        SharedPreferencesUtils.getSharedPreferences(service),
        service.getResources(),
        R.string.pref_mute_speech_while_recording_key,
        R.bool.pref_mute_speech_while_recording_default);
  }

  /**
   * Returns {@code true} if voice recognition/dictation is active and the user is not using a
   * headset.
   */
  public boolean isSsbActive() {
    return isVoiceRecognitionActive();
  }

  /** Returns {@code true} if phone call is active. */
  public boolean isPhoneCallActive() {
    return callStateMonitor != null && callStateMonitor.isPhoneCallActive();
  }

  /**
   * Returns the current device call state. Returns {@link TelephonyManager#CALL_STATE_IDLE} if the
   * device doesn't support telephony feature.
   */
  public int getCurrentCallState() {
    if (callStateMonitor == null) {
      return TelephonyManager.CALL_STATE_IDLE;
    } else {
      return callStateMonitor.getCurrentCallState();
    }
  }

  public void onResumeInfrastructure() {
    mediaRecorderMonitor.onResumeInfrastructure();
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      audioPlaybackMonitor.onResumeInfrastructure();
    }
  }

  public void onSuspendInfrastructure() {
    mainHandler.removeCallbacks(interruptForVoiceInput);
    heldRecording.onRecordingStopped();
    mediaRecorderMonitor.onSuspendInfrastructure();
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      audioPlaybackMonitor.onSuspendInfrastructure();
    }
  }

  public boolean isHeadphoneOn() {
    return HeadphoneStateMonitor.isHeadphoneOn(service);
  }

  @Override
  public boolean isVoiceRecognitionActive() {
    return mediaRecorderMonitor.isVoiceRecognitionActive();
  }

  @Override
  public boolean isMicrophoneActive() {
    return mediaRecorderMonitor.isMicrophoneActive() || speechStateMonitor.isListening();
  }

  @Override
  public boolean isMicrophoneActiveOutsideCall() {
    return mediaRecorderMonitor.isMicrophoneActiveOutsideCall();
  }

  @Override
  public boolean isRecordingHeldDown() {
    return heldRecording.isHoldDown() && mediaRecorderMonitor.isMicrophoneActive();
  }

  private void interruptSandFlyAudio(@VoiceActionSource int source) {
    LogUtils.d(
        TAG, "Interrupt TalkBack audio. voice action source=%s", voiceActionSourceToString(source));
    service.interruptAllFeedback(false /* stopTtsSpeechCompletely */);
  }

  public void onTtsReady() {
    if (skipInterruption) {
      Handler mainHandler = new Handler(Looper.getMainLooper());
      mainHandler.postDelayed(
          () -> skipInterruption = false, WAITING_INITIAL_ANNOUNCEMENT_FINISHED_MS);
    }
  }

  private void interruptOtherAudio() {}

  @SuppressWarnings("MissingDefault") // This switch statement is exhaustive.
  private static String voiceActionSourceToString(@VoiceActionSource int source) {
    switch (source) {
      case AUDIO_PLAYBACK:
        return "AUDIO_PLAYBACK";
      case CALL_STATE:
        return "CALL_STATE";
      case MEDIA_RECORDER:
        return "MEDIA_RECORDER";
      case SSB:
        return "SSB";
    }
    return "UNKNOWN_VOICE_ACTION_SOURCE";
  }
}
