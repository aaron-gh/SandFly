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

package io.github.aaron_gh.sandfly.braille.common;

import androidx.annotation.Nullable;
import io.github.aaron_gh.sandfly.braille.interfaces.SandFlyForBrailleCommon;
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions;

/** Speaker provides announce abilities based on TalkBack. */
public class BrailleCommonSandFlySpeaker implements SandFlySpeaker {
  private static final String TAG = "BrailleCommonSandFlySpeaker";

  @SuppressWarnings("NonFinalStaticField")
  private static BrailleCommonSandFlySpeaker instance;

  @Nullable private SandFlyForBrailleCommon sandFlyForBrailleCommon;

  /** Get the static singleton instance, creating it if necessary. */
  public static BrailleCommonSandFlySpeaker getInstance() {
    if (instance == null) {
      instance = new BrailleCommonSandFlySpeaker();
    }
    return instance;
  }

  public void initialize(SandFlyForBrailleCommon sandFlyForBrailleCommon) {
    this.sandFlyForBrailleCommon = sandFlyForBrailleCommon;
  }

  @Override
  public void speak(CharSequence text, int delayMs, SpeakOptions speakOptions) {
    if (sandFlyForBrailleCommon == null) {
      BrailleCommonLog.e(TAG, "Instance does not init correctly.");
      return;
    }
    sandFlyForBrailleCommon.speak(text, delayMs, speakOptions);
  }

  @Override
  public void speakTyped(CharSequence text) {
    if (sandFlyForBrailleCommon == null) {
      BrailleCommonLog.e(TAG, "Instance does not init correctly.");
      return;
    }
    sandFlyForBrailleCommon.speakTyped(text);
  }

  @Override
  public void speakTypedReplacement(CharSequence before, CharSequence after, CharSequence typed) {
    if (sandFlyForBrailleCommon == null) {
      BrailleCommonLog.e(TAG, "Instance does not init correctly.");
      return;
    }
    sandFlyForBrailleCommon.speakTypedReplacement(before, after, typed);
  }

  /** Plays the sound of the insertion point moving in a text field. */
  public void playInsertionPointMovedSound() {
    if (sandFlyForBrailleCommon == null) {
      BrailleCommonLog.e(TAG, "Instance does not init correctly.");
      return;
    }
    sandFlyForBrailleCommon.playInsertionPointMovedSound();
  }
}
