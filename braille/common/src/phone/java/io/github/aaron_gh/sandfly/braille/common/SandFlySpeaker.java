/*
 * Copyright 2019 Google Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.aaron_gh.sandfly.braille.common;

import io.github.aaron_gh.sandfly.utils.output.FeedbackItem;
import io.github.aaron_gh.sandfly.utils.output.SpeechController;
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions;
import io.github.aaron_gh.sandfly.utils.output.SpeechController.UtteranceCompleteRunnable;

/** Exposes TalkBack readout behavior to Braille classes. */
public interface SandFlySpeaker {

  /** Declares the announcement type from Braille keyboard. */
  enum AnnounceType {
    INTERRUPT,
    INTERRUPT_AND_UNINTERRUPTIBLE_BY_NEW_SPEECH,
    ENQUEUE;

    public static int getQueueMode(AnnounceType announceType) {
      return switch (announceType) {
        case ENQUEUE -> SpeechController.QUEUE_MODE_QUEUE;
        case INTERRUPT -> SpeechController.QUEUE_MODE_INTERRUPT;
        case INTERRUPT_AND_UNINTERRUPTIBLE_BY_NEW_SPEECH ->
            SpeechController.QUEUE_MODE_INTERRUPT_AND_UNINTERRUPTIBLE_BY_NEW_SPEECH;
      };
    }
  }

  void speak(CharSequence text, int delayMs, SpeakOptions speakOptions);

  /**
   * Says text the braille keyboard typed into a field, as typing is echoed, before the app reports
   * the change.
   */
  default void speakTyped(CharSequence text) {
    SpeakOptions options = buildSpeakOptions(AnnounceType.INTERRUPT, null);
    speak(text, /* delayMs= */ 0, options.setFlags(options.mFlags | FeedbackItem.FLAG_KEYBOARD_ECHO));
  }

  /**
   * Says {@code typed}, unless it is empty, as {@link #speakTyped} does, after the braille
   * keyboard's translation replaced {@code before}, text it typed, with {@code after}. The app's
   * report of the replacement isn't echoed. Without an override, nothing is said and the app's
   * report is echoed.
   */
  default void speakTypedReplacement(CharSequence before, CharSequence after, CharSequence typed) {}

  default void speak(CharSequence text) {
    speak(text, /* delayMs= */ 0, buildSpeakOptions(AnnounceType.ENQUEUE, null));
  }

  default void speak(CharSequence text, AnnounceType announceType) {
    speak(text, /* delayMs= */ 0, buildSpeakOptions(announceType, null));
  }

  default void speak(CharSequence text, int delayMs) {
    speak(text, delayMs, buildSpeakOptions(AnnounceType.ENQUEUE, null));
  }

  default void speak(CharSequence text, int delayMs, AnnounceType announceType) {
    speak(text, delayMs, buildSpeakOptions(announceType, null));
  }

  default void speak(CharSequence text, UtteranceCompleteRunnable utteranceCompleteRunnable) {
    speak(
        text, /* delayMs= */ 0, buildSpeakOptions(AnnounceType.ENQUEUE, utteranceCompleteRunnable));
  }

  default void speak(
      CharSequence text, int delayMs, UtteranceCompleteRunnable utteranceCompleteRunnable) {
    speak(text, delayMs, buildSpeakOptions(AnnounceType.ENQUEUE, utteranceCompleteRunnable));
  }

  default void speak(
      CharSequence text,
      AnnounceType announceType,
      UtteranceCompleteRunnable utteranceCompleteRunnable) {
    speak(text, /* delayMs= */ 0, buildSpeakOptions(announceType, utteranceCompleteRunnable));
  }

  default void speak(
      CharSequence text,
      int delayMs,
      AnnounceType announceType,
      UtteranceCompleteRunnable utteranceCompleteRunnable) {
    speak(text, delayMs, buildSpeakOptions(announceType, utteranceCompleteRunnable));
  }

  default SpeakOptions buildSpeakOptions(
      AnnounceType announceType, UtteranceCompleteRunnable utteranceCompleteRunnable) {
    return SpeakOptions.create()
        .setQueueMode(SandFlySpeaker.AnnounceType.getQueueMode(announceType))
        .setFlags(
            FeedbackItem.FLAG_FORCE_FEEDBACK_ALL)
        .setCompletedAction(utteranceCompleteRunnable);
  }
}
