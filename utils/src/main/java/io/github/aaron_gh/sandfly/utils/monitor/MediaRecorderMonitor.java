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

package io.github.aaron_gh.sandfly.utils.monitor;

import static android.media.MediaRecorder.AudioSource.CAMCORDER;
import static android.media.MediaRecorder.AudioSource.DEFAULT;
import static android.media.MediaRecorder.AudioSource.MIC;
import static android.media.MediaRecorder.AudioSource.UNPROCESSED;
import static android.media.MediaRecorder.AudioSource.VOICE_COMMUNICATION;
import static android.media.MediaRecorder.AudioSource.VOICE_PERFORMANCE;
import static android.media.MediaRecorder.AudioSource.VOICE_RECOGNITION;

import android.content.Context;
import android.media.AudioManager;
import android.media.AudioManager.AudioRecordingCallback;
import android.media.AudioRecordingConfiguration;
import android.os.Build;
import androidx.annotation.VisibleForTesting;
import io.github.aaron_gh.sandfly.utils.output.LowLatencyAudio;
import java.util.List;
import org.checkerframework.checker.nullness.qual.Nullable;

/** Monitors usage of microphone. */
public class MediaRecorderMonitor {
  /** Listens the microphone state changed event and callback. */
  public interface MicrophoneStateChangedListener {
    // Callbacks when microphone just activated.
    void onMicrophoneActivated();

    // Callbacks when microphone just de-activated.
    void onMicrophoneDeactivated();
  }

  private final @Nullable AudioManager audioManager;
  private final AudioRecordingCallback audioRecordingCallback;

  private @Nullable MicrophoneStateChangedListener listener;
  private boolean isRecording = false;
  private boolean isVoiceRecognitionActive = false;
  private boolean isRecordingOutsideCall = false;

  public MediaRecorderMonitor(Context context) {
    audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
    audioRecordingCallback =
        new AudioRecordingCallback() {
          @Override
          public void onRecordingConfigChanged(List<AudioRecordingConfiguration> configs) {
            super.onRecordingConfigChanged(configs);
            isVoiceRecognitionActive = containsAudioSourceVoiceRecognition(configs);
            isRecordingOutsideCall = recordsMicrophoneOutsideCall(configs);
            final boolean isRecording = recordsMicrophone(configs);
            LowLatencyAudio.setMicrophoneInUse(isRecording);
            if (!MediaRecorderMonitor.this.isRecording && isRecording && (listener != null)) {
              listener.onMicrophoneActivated();
            } else if (MediaRecorderMonitor.this.isRecording && !isRecording && listener != null) {
              listener.onMicrophoneDeactivated();
            }
            MediaRecorderMonitor.this.isRecording = isRecording;
          }
        };
  }

  public boolean isMicrophoneActive() {
    return isRecording;
  }

  public boolean isVoiceRecognitionActive() {
    return isVoiceRecognitionActive;
  }

  /**
   * Whether an app records the microphone other than for a call, as voice input that doesn't use
   * the voice recognition source does, such as the Yandex keyboard's dictation.
   */
  public boolean isMicrophoneActiveOutsideCall() {
    return isRecordingOutsideCall;
  }

  public void onResumeInfrastructure() {
    if (audioManager != null) {
      List<AudioRecordingConfiguration> audioRecordingConfigurations =
          audioManager.getActiveRecordingConfigurations();
      isVoiceRecognitionActive = containsAudioSourceVoiceRecognition(audioRecordingConfigurations);
      isRecordingOutsideCall = recordsMicrophoneOutsideCall(audioRecordingConfigurations);
      isRecording = recordsMicrophone(audioRecordingConfigurations);
      LowLatencyAudio.setMicrophoneInUse(isRecording);
      audioManager.registerAudioRecordingCallback(audioRecordingCallback, null);
    }
  }

  public void onSuspendInfrastructure() {
    if (audioManager != null) {
      audioManager.unregisterAudioRecordingCallback(audioRecordingCallback);
    }
    LowLatencyAudio.setMicrophoneInUse(false);
  }

  public void setMicrophoneStateChangedListener(MicrophoneStateChangedListener listener) {
    this.listener = listener;
  }

  /**
   * Whether any of the recordings in {@code configs} picks up what the phone plays, as {@link
   * #recordsMicrophone(int, boolean)} decides.
   */
  public static boolean recordsMicrophone(@Nullable List<AudioRecordingConfiguration> configs) {
    if (configs == null) {
      return false;
    }
    for (AudioRecordingConfiguration config : configs) {
      boolean silenced =
          Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && config.isClientSilenced();
      if (recordsMicrophone(config.getClientAudioSource(), silenced)) {
        return true;
      }
    }
    return false;
  }

  /**
   * Whether a recording from {@code source} picks up what the phone plays: any source that records
   * the microphone, such as a voice recorder's, a camera's or a voice call's, unless Android
   * silenced the recording, as it does for an app recording in the background.
   */
  @VisibleForTesting
  static boolean recordsMicrophone(int source, boolean silenced) {
    if (silenced) {
      return false;
    }
    return switch (source) {
      case DEFAULT,
          MIC,
          CAMCORDER,
          VOICE_RECOGNITION,
          VOICE_COMMUNICATION,
          UNPROCESSED,
          VOICE_PERFORMANCE ->
          true;
      default -> false;
    };
  }

  /**
   * Whether any of the recordings in {@code configs} records the microphone, as {@link
   * #recordsMicrophone(int, boolean)} decides, other than for a call.
   */
  private static boolean recordsMicrophoneOutsideCall(
      @Nullable List<AudioRecordingConfiguration> configs) {
    if (configs == null) {
      return false;
    }
    for (AudioRecordingConfiguration config : configs) {
      boolean silenced =
          Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && config.isClientSilenced();
      if (recordsMicrophoneOutsideCall(config.getClientAudioSource(), silenced)) {
        return true;
      }
    }
    return false;
  }

  /**
   * Whether a recording from {@code source} records the microphone other than for a call, which
   * uses the voice communication source.
   */
  @VisibleForTesting
  static boolean recordsMicrophoneOutsideCall(int source, boolean silenced) {
    return source != VOICE_COMMUNICATION && recordsMicrophone(source, silenced);
  }

  private static boolean containsAudioSourceVoiceRecognition(
      List<AudioRecordingConfiguration> configs) {
    if (configs == null) {
      return false;
    }
    for (AudioRecordingConfiguration config : configs) {
      if (config.getClientAudioSource() == VOICE_RECOGNITION) {
        return true;
      }
    }
    return false;
  }
}
