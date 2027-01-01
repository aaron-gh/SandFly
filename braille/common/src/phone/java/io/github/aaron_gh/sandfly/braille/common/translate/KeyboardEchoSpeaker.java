/*
 * Copyright 2026 SandFly contributors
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

package io.github.aaron_gh.sandfly.braille.common.translate;

import io.github.aaron_gh.sandfly.braille.common.SandFlySpeaker;
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem;
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions;

/** Marks what an {@link EditBuffer} says as keyboard echo, which can have a voice of its own. */
final class KeyboardEchoSpeaker implements SandFlySpeaker {
  private final SandFlySpeaker speaker;

  KeyboardEchoSpeaker(SandFlySpeaker speaker) {
    this.speaker = speaker;
  }

  @Override
  public void speak(CharSequence text, int delayMs, SpeakOptions speakOptions) {
    speaker.speak(
        text, delayMs, speakOptions.setFlags(speakOptions.mFlags | FeedbackItem.FLAG_KEYBOARD_ECHO));
  }

  @Override
  public void speakTyped(CharSequence text) {
    speaker.speakTyped(text);
  }

  @Override
  public void speakTypedReplacement(CharSequence before, CharSequence after, CharSequence typed) {
    speaker.speakTypedReplacement(before, after, typed);
  }
}
