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

package io.github.aaron_gh.sandfly.braille.interfaces;

import io.github.aaron_gh.sandfly.utils.output.FeedbackController;
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions;

/** Exposes some TalkBack behavior to BrailleCommon. */
public interface SandFlyForBrailleCommon {
  /** TalkBack provides the ability to speak an announcement. */
  void speak(CharSequence charSequence, int delayMs, SpeakOptions speakOptions);

  /**
   * Says text the braille keyboard typed, as SandFly echoes typing, and leaves out the echo of the
   * app's report of it.
   */
  void speakTyped(CharSequence text);

  /**
   * Records that the braille keyboard's translation replaced {@code before}, text it typed, with
   * {@code after}, so that the app's report of the replacement isn't echoed, and says {@code typed}
   * as {@link #speakTyped} does, unless it is empty.
   */
  default void speakTypedReplacement(CharSequence before, CharSequence after, CharSequence typed) {}

  /** Plays the sound of the insertion point moving in a text field. */
  default void playInsertionPointMovedSound() {}

  /** Gets TalkBack's feedback controller. */
  FeedbackController getFeedBackController();
}
