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

package io.github.aaron_gh.sandfly.braille.interfaces;

import android.app.Activity;
import java.util.function.Consumer;
import android.graphics.Region;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import androidx.annotation.Nullable;
import io.github.aaron_gh.sandfly.braille.interfaces.ScreenReaderActionPerformer.ScreenReaderAction;
import io.github.aaron_gh.sandfly.utils.FocusFinder;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.util.List;
import java.util.Locale;

/** Exposes some TalkBack behavior to BrailleIme. */
public interface SandFlyForBrailleIme {

  /** Returns the callback of BrailleIme to TalkBack. */
  interface BrailleImeForSandFlyProvider {
    /** A reference to the active Braille IME if any. */
    BrailleImeForSandFly getBrailleImeForSandFly();
  }

  /** TalkBack service status. */
  enum ServiceStatus {
    ON,
    OFF,
    SUSPEND,
  }

  /** Performs specific actions for screen reader. */
  @CanIgnoreReturnValue
  boolean performAction(ScreenReaderAction action, Object... arg);

  /**
   * Moves accessibility focus to the input focused edit field if it is on another node, so that
   * text navigation acts on the field being typed in.
   */
  void focusInputField();

  /**
   * Clicks the button next to the input focused edit field that sends what was typed, such as the
   * send button of a chat app, and returns whether it found one. {@code sendWords} are the words
   * such a button can be labeled with, like "Send" in the user's language.
   */
  boolean clickSendButton(List<String> sendWords);

  /**
   * BrailleIme invokes this when it becomes active. When TalkBack gets this signal, it should enter
   * an IME-friendly mode (by disabling Explore-by-Touch, for example).
   */
  void onBrailleImeActivated(
      boolean disableEbt,
      boolean usePassThrough,
      Region passThroughRegion);

  /**
   * BrailleIme invokes this when it becomes inactive. When TalkBack gets this signal, it should
   * restore its typical (non-IME-friendly) mode.
   */
  void onBrailleImeInactivated(boolean usePassThrough);

  /** Whether the active window is an app window of {@code packageName}. */
  default boolean isActiveWindowOf(String packageName) {
    return true;
  }

  /** TalkBack provides the ability to enable BrailleIme. */
  boolean setInputMethodEnabled();

  /** TalkBack provides its privileged WindowManager to BrailleIme. */
  WindowManager getWindowManager();

  /** TalkBack provides its active/suspended/inactive status to BrailleIme. */
  ServiceStatus getServiceStatus();

  /** TalkBack provides the ability to interrupt all of the queuing announcement. */
  void interruptSpeak();

  /** Disables proximity sensor to silence speech. */
  void disableSilenceOnProximity();

  /** Restores the state of silence on proximity. */
  void restoreSilenceOnProximity();

  /** Checks a user is using TalkBack context menu or not. */
  boolean isContextMenuExist();

  /** Checks vibration feedback is enabled. */
  boolean isVibrationFeedbackEnabled();

  /** Checks whether usage hints, which explain how to do things, are spoken. */
  boolean isUsageHintEnabled();

  /**
   * Returns whether keyboard echo speaks each character typed on the on-screen braille keyboard, or
   * on a braille display.
   */
  boolean shouldEchoBrailleCharacters(boolean fromBrailleDisplay);

  /** Whether use character granularity to be the moving granularity. */
  boolean shouldUseCharacterGranularity();

  boolean isCurrentGranularityTypoCorrection();

  /** Checks the status of the screen. */
  boolean isHideScreenMode();

  /** Resets the granularity to CHARACTER. */
  void resetGranularity();

  /** Provides BrailleIme callback provider to TalkBack. */
  BrailleImeForSandFlyProvider getBrailleImeForSandFlyProvider();

  /** Sets BrailleIme callback provider. */
  void setBrailleImeForSandFly(BrailleImeForSandFly brailleImeForSandFly);

  /** Creates {@link FocusFinder} instance. */
  FocusFinder createFocusFinder();

  /**
   * Shows the screen reader's braille commands over the keyboard, the braille mode after typing.
   * Returns false when they can't be shown.
   */
  boolean showBrailleCommands();

  /**
   * Starts dictation into the field being typed in, as the screen reader's Dictate command does, or
   * stops it while it records.
   */
  void toggleDictation();

  /**
   * Runs the screen reader command saved as {@code value}, as a gesture given that command would.
   * Returns whether it ran.
   */
  default boolean runCommand(String value) {
    return false;
  }

  /**
   * Asks for a screen reader command in lists shown over {@code activity}, its group first, and
   * gives the value of the one chosen to {@code then}.
   */
  default void chooseCommand(Activity activity, Consumer<String> then) {}

  /** The name of the screen reader command saved as {@code value}, or {@code value}. */
  default String commandLabel(String value) {
    return value;
  }

  /**
   * Returns the labels of the autocomplete suggestions that the app shows for the field being
   * edited, such as a dropdown list or a list of contacts filtered by the text, in order. Empty
   * when it shows none.
   */
  List<String> getFieldSuggestions();

  /**
   * Clicks the autocomplete suggestion at {@code index} of {@link #getFieldSuggestions}, or the
   * first one with {@code label} if the list changed. Returns whether a suggestion took the click.
   */
  boolean chooseFieldSuggestion(int index, String label);

  /**
   * Starts reading the word list of word suggestions for {@code locale}, the braille typing
   * language, so that it is there for the first word typed in the field of {@code editorInfo}.
   */
  default void prepareWordSuggestions(EditorInfo editorInfo, @Nullable Locale locale) {}

  /**
   * Returns word suggestions for the word before the cursor of {@code connection} followed by
   * {@code pendingText}, the print of the braille typed and not yet in the field: corrections and
   * longer words from the word list of {@code locale}, best first; with {@code nextWords}, where no
   * word is typed, the words most likely to come next. Empty when there are none, as in password
   * fields.
   */
  default List<String> getWordSuggestions(
      InputConnection connection,
      String pendingText,
      EditorInfo editorInfo,
      @Nullable Locale locale,
      boolean nextWords) {
    return List.of();
  }

  /**
   * Replaces the word before the cursor of {@code connection} with {@code word} and a space, or
   * types them where the next word goes, an edit that the screen reader doesn't speak. Returns
   * false when there is neither.
   */
  default boolean typeWordSuggestion(InputConnection connection, String word) {
    return false;
  }

  /**
   * Where the text before the cursor of {@code connection} ends with an abbreviation of the
   * Abbreviations list and {@code ending}, the space or new line just typed, puts the text of the
   * abbreviation in its place, followed by {@code ending}, an edit that the screen reader doesn't
   * speak. Not in the fields of {@code editorInfo} that take no word suggestions. Returns the text
   * put in place of the abbreviation, to be spoken, or null where nothing was expanded.
   */
  @Nullable
  default String expandAbbreviation(
      InputConnection connection, EditorInfo editorInfo, char ending) {
    return null;
  }

  /**
   * Puts back the abbreviation last expanded by {@link #expandAbbreviation}, with the character
   * that expanded it, where the cursor of {@code connection} is still at the end of its expansion.
   * Returns what to speak, such as "td, expansion undone", or null where nothing was put back.
   */
  @Nullable
  default String undoAbbreviationExpansion(InputConnection connection) {
    return null;
  }
}
