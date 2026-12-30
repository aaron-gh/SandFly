/*
 * Copyright (C) 2021 The Android Open Source Project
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

/** Gets status of microphone. */
public interface VoiceActionDelegate {
  default boolean isVoiceRecognitionActive() {
    return false;
  }

  default boolean isMicrophoneActive() {
    return false;
  }

  /** Whether an app records the microphone other than for a call. */
  default boolean isMicrophoneActiveOutsideCall() {
    return false;
  }

  /**
   * Whether an app records a recording that started while a touch was passed to it, such as a
   * voice message held down with a double tap and hold, and that touch is still down.
   */
  default boolean isRecordingHeldDown() {
    return false;
  }
}
