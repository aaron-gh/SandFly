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

package com.google.android.accessibility.braille.interfaces;

import com.google.android.accessibility.utils.input.CursorGranularity;

/** Allows TalkBack to signal to BrailleIme. */
public interface BrailleImeForTalkBack {
  /** Callbacks when TalkBack state changes from active to suspended or to inactive. */
  void onTalkBackSuspended();

  /** Callbacks when TalkBack state changes from inactive or suspended to active. */
  void onTalkBackResumed();

  /** Returns whether braille keyboard is in full screen and touch interacting. */
  boolean isTouchInteracting();

  /** Returns the callback of BrailleIme to BrailleDisplay. */
  BrailleImeForBrailleDisplay getBrailleImeForBrailleDisplay();

  /** Callbacks when screen dimmed. */
  void onScreenDim();

  /** Callback when screen undimmed. */
  void onScreenBright();

  /** Returns whether the granularity is valid for editing. */
  boolean isGranularityValid(CursorGranularity cursorGranularity);

  /** Returns whether braille keyboard is activated. */
  boolean isBrailleKeyboardActivated();

  /** What the user types with through the braille keyboard. */
  enum BrailleTyping {
    /** The braille keyboard is not the input method in use. */
    NONE,
    ON_SCREEN,
    BRAILLE_DISPLAY
  }

  /** Returns what the user types with through the braille keyboard. */
  BrailleTyping getBrailleTyping();

  /**
   * Types {@code text} at the cursor of the field that the braille keyboard types into, after the
   * braille being typed, and returns whether it did.
   */
  default boolean commitText(CharSequence text) {
    return false;
  }

  /**
   * Returns whether the screen reader looks for autocomplete suggestions that appear while the user
   * types, to call {@link #onFieldSuggestionsChanged}.
   */
  default boolean announcesFieldSuggestions() {
    return false;
  }

  /**
   * Called when the number of autocomplete suggestions that the app shows for the field changed
   * after the text or the windows changed, with the new number, which is above zero.
   */
  default void onFieldSuggestionsChanged(int count) {}
}
