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

package io.github.aaron_gh.sandfly.utils.input;

import android.annotation.SuppressLint;
import android.content.Context;
import android.text.TextUtils;
import android.view.accessibility.AccessibilityEvent;
import androidx.annotation.IntDef;
import androidx.annotation.VisibleForTesting;
import androidx.core.view.accessibility.AccessibilityEventCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import androidx.core.view.accessibility.AccessibilityRecordCompat;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.PerformActionUtils;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.utils.R;
import io.github.aaron_gh.sandfly.utils.input.TextEventInterpreter.InterpretationConsumer;
import io.github.aaron_gh.sandfly.utils.monitor.RecentUserInput;
import io.github.aaron_gh.sandfly.utils.monitor.VoiceActionDelegate;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.function.BooleanSupplier;
import java.util.function.LongPredicate;
import java.util.function.Predicate;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Determines whether events should be passed on to the compositor. Interprets text events into more
 * specific event types, and extracts data from events.
 */
public class TextEventFilter {

  private static final String TAG = "TextEventFilter";

  ///////////////////////////////////////////////////////////////////////////////////
  // Constants

  /** Minimum delay between change and selection events. */
  private static final long TEXT_SELECTION_DELAY = 150;

  /** Minimum delay between change events without an intervening selection. */
  private static final long TEXT_CHANGED_DELAY = 150;

  /**
   * Minimum delay between selection and movement at granularity events that could reflect the same
   * cursor movement information.
   */
  private static final long CURSOR_MOVEMENT_EVENTS_DELAY = 150;

  /**
   * Keyboard echo preferences. These must be synchronized with @array/pref_keyboard_echo_values and
   *
   * @array/pref_keyboard_echo_entries in values/donottranslate.xml.
   */
  public static final int PREF_ECHO_NONE = 2;

  public static final int PREF_ECHO_CHARACTERS = 1;
  public static final int PREF_ECHO_WORDS = 3;
  public static final int PREF_ECHO_CHARACTERS_AND_WORDS = 0;

  /** The options of keyboard echo type. */
  @IntDef({PREF_ECHO_NONE, PREF_ECHO_CHARACTERS, PREF_ECHO_WORDS, PREF_ECHO_CHARACTERS_AND_WORDS})
  @Retention(RetentionPolicy.SOURCE)
  public @interface KeyboardEchoType {}

  /** The ways of typing that each have their own keyboard echo. */
  public enum TypingInput {
    ON_SCREEN_KEYBOARD,
    PHYSICAL_KEYBOARD,
    BRAILLE_KEYBOARD,
    BRAILLE_DISPLAY,
    HANDWRITING_KEYBOARD
  }

  /** Tells whether the user is typing in braille. */
  public interface BrailleInputReader {
    /**
     * Returns {@link TypingInput#BRAILLE_KEYBOARD}, {@link TypingInput#BRAILLE_DISPLAY} or {@link
     * TypingInput#HANDWRITING_KEYBOARD} while the user types with it, or null.
     */
    @Nullable TypingInput readBrailleInput();
  }

  private static final int PHYSICAL_KEY_TIMEOUT = 100;
  private static final long SANDFLY_ACTION_MS = 1000;

  /**
   * Tells, for a text change at an event time, whether a keyboard that speaks for itself typed it,
   * so that it isn't echoed again.
   */
  private @Nullable LongPredicate echoSuppressor;

  /** Tells whether the current on-screen keyboard says what is typed with it. */
  private @Nullable BooleanSupplier onScreenKeyboardEchoSuppressor;

  /**
   * Tells, for a text change at an event time, whether SandFly typed and spoke the text itself, so
   * that the change isn't spoken.
   */
  private @Nullable LongPredicate textChangeSuppressor;

  /**
   * Tells whether the SandFly keyboard says the characters of the password field being edited, so
   * that a character typed, deleted or moved over there isn't spoken again as a bullet.
   */
  private @Nullable BooleanSupplier passwordCharacterSuppressor;

  /**
   * Tells whether a text change is the SandFly keyboard's own edit, a correction or a word
   * suggestion it typed, which it says itself.
   */
  private @Nullable Predicate<AccessibilityEvent> keyboardEditSuppressor;

  /** Told after each text change is handled, spoken or dropped. */
  private @Nullable Runnable textChangeHandledListener;

  /**
   * Tells whether SandFly said the cursor move or traversal that a text selection or traversal
   * event reports before the app made it.
   */
  public interface SpokenMoveFilter {
    boolean isSpokenFirst(AccessibilityEvent event);
  }

  private @Nullable SpokenMoveFilter spokenMoveFilter;

  ///////////////////////////////////////////////////////////////////////////////////
  // Member variables

  private final Context context;
  private @Nullable VoiceActionDelegate voiceActionDelegate;
  private @Nullable VoiceDictationDelegate voiceDictationDelegate;
  private @Nullable BrailleInputReader brailleInputReader;

  /** Text the braille keyboard said as it typed it. */
  private @Nullable SpokenTyping brailleKeyboardSpokenTyping;
  private final EnumMap<TypingInput, Integer> keyboardEcho = new EnumMap<>(TypingInput.class);

  private final TextEventHistory textEventHistory;
  private long lastKeyEventTime = -1;
  private boolean lastTextChangeEndedWord;

  @Nullable TextCursorTracker textCursorTracker;

  private final Collection<InterpretationConsumer> listeners = new ArrayList<>();

  // /////////////////////////////////////////////////////////////////////////////////
  // Construction

  public TextEventFilter(
      Context context,
      @Nullable TextCursorTracker textCursorTracker,
      TextEventHistory textEventHistory) {
    this.context = context;
    this.textCursorTracker = textCursorTracker;
    this.textEventHistory = textEventHistory;
  }

  ///////////////////////////////////////////////////////////////////////////////////
  // Methods

  public void setVoiceActionDelegate(@Nullable VoiceActionDelegate delegate) {
    voiceActionDelegate = delegate;
  }

  public void setVoiceDictationDelegate(@Nullable VoiceDictationDelegate delegate) {
    voiceDictationDelegate = delegate;
  }

  public void setKeyboardEcho(TypingInput input, @KeyboardEchoType int value) {
    keyboardEcho.put(input, value);
  }

  public void setBrailleInputReader(@Nullable BrailleInputReader reader) {
    brailleInputReader = reader;
  }

  /** Leaves out the echo of characters that the braille keyboard said as it typed them. */
  public void setBrailleKeyboardSpokenTyping(@Nullable SpokenTyping spokenTyping) {
    brailleKeyboardSpokenTyping = spokenTyping;
  }

  /**
   * Whether [addedText], added by a text change at [eventTime], was typed with the braille keyboard,
   * which said it already. The record of it is used up.
   */
  public boolean isAddedTextSpokenByBrailleKeyboard(
      @Nullable CharSequence addedText, long eventTime) {
    return brailleKeyboardSpokenTyping != null
        && !TextUtils.isEmpty(addedText)
        && getTypingInput(eventTime) == TypingInput.BRAILLE_KEYBOARD
        && brailleKeyboardSpokenTyping.consume(addedText, eventTime);
  }

  /**
   * Whether a text change at [eventTime] that replaced [removedText] with [addedText] was made by
   * the braille keyboard's translation of what was typed with it, whose echo the keyboard said
   * itself. Replacements by the app or by other keyboards are not. The record of it is used up.
   */
  public boolean isReplacementMadeByBrailleKeyboard(
      @Nullable CharSequence removedText, @Nullable CharSequence addedText, long eventTime) {
    return brailleKeyboardSpokenTyping != null
        && !TextUtils.isEmpty(removedText)
        && getTypingInput(eventTime) == TypingInput.BRAILLE_KEYBOARD
        && brailleKeyboardSpokenTyping.consumeReplacement(removedText, addedText, eventTime);
  }

  public void setLastKeyEventTime(long time) {
    lastKeyEventTime = time;
  }

  public void addListener(InterpretationConsumer listener) {
    listeners.add(listener);
  }

  /**
   * Leaves out the speech of the cursor moves and traversals that {@code filter} says SandFly
   * already said. Listeners still get them, marked {@link
   * TextEventInterpreter.Interpretation#spokenFirst}.
   */
  public void setSpokenMoveFilter(@Nullable SpokenMoveFilter filter) {
    spokenMoveFilter = filter;
  }

  /** Whether voice recognition is active, during which cursor moves are not spoken. */
  public boolean isVoiceRecognitionActive() {
    return voiceActionDelegate != null && voiceActionDelegate.isVoiceRecognitionActive();
  }

  /**
   * Whether a text change comes from voice input that records with a source other than voice
   * recognition, such as the Yandex keyboard's dictation, which records with the microphone source:
   * an app records the microphone other than for a call, and the user pressed no key and touched
   * nothing in the last couple of seconds. Speaking such text would be recorded and typed too.
   */
  private boolean isTextFromMicrophoneInput() {
    return voiceActionDelegate != null
        && voiceActionDelegate.isMicrophoneActiveOutsideCall()
        && !RecentUserInput.isRecent();
  }

  public void updateTextCursorTracker(AccessibilityEvent event, @Nullable EventId eventId) {
    // TODO: Has to move TextCursorTracker, together with TextEventInterpreter, to
    // pipeline. Also need to prepare a copy of TextEventInterpreter for switch-access.
    if (textCursorTracker != null) {
      // Prevent null check failure:
      // go/nullness-faq#i-checked-that-a-nullable-field-is-non-null-but-the-checker-is-still-complaining-that-it-could-be-null
      TextCursorTracker textCursorTrackerLocal = textCursorTracker;
      if ((textCursorTrackerLocal.getEventTypes() & event.getEventType()) != 0) {
        textCursorTrackerLocal.onAccessibilityEvent(event, eventId);
      }
    }
  }

  /** Filters out some text-events, and sends remaining text-event-interpretations to listeners. */
  @SuppressLint("SwitchIntDef") // Switch includes both text-event and accessibility-event types.
  public void filterAndSendInterpretation(
      AccessibilityEvent event,
      @Nullable EventId eventId,
      @Nullable TextEventInterpretation textEventInterpreted) {

    int eventType =
        (textEventInterpreted == null) ? event.getEventType() : textEventInterpreted.getEvent();
    // Asked of every such event, kept or dropped, so that the filter sees each move the app made.
    boolean spokenFirst =
        spokenMoveFilter != null
            && (event.getEventType() == AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED
                || event.getEventType()
                    == AccessibilityEvent.TYPE_VIEW_TEXT_TRAVERSED_AT_MOVEMENT_GRANULARITY)
            && spokenMoveFilter.isSpokenFirst(event);

    switch (eventType) {
      case AccessibilityEvent.TYPE_VIEW_FOCUSED -> {
        // For focus fallback events, drop events with a source node.
        {
          // Update cursor position when an empty edit text is focused. TalkBack will not receive
          // the initial {@link AccessibilityEvent#TYPE_VIEW_TEXT_SELECTION_CHANGED} event when an
          // empty edit text is focused, in which case we need to manually update the index.
          AccessibilityNodeInfoCompat source =
              AccessibilityNodeInfoUtils.toCompat(event.getSource());
          if (source != null) {
            if (AccessibilityNodeInfoUtils.isEmptyEditTextRegardlessOfHint(source)) {
              textEventHistory.setLastFromIndex(0);
              textEventHistory.setLastToIndex(0);
              textEventHistory.setLastNode(source.unwrap());
              textEventHistory.setLastText(
                  source.unwrap(), source.isShowingHintText() ? "" : source.getText());
            }
          }
        }
        return;
        // Text input change
      }
      case AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED,
          TextEventInterpretation.TEXT_CLEAR,
          TextEventInterpretation.TEXT_REMOVE,
          TextEventInterpretation.TEXT_ADD,
          TextEventInterpretation.TEXT_REPLACE,
          TextEventInterpretation.TEXT_PASSWORD_ADD,
          TextEventInterpretation.TEXT_PASSWORD_REMOVE,
          TextEventInterpretation.TEXT_PASSWORD_REPLACE -> {
        {
          boolean voiceRecognitionActive =
              voiceActionDelegate != null && voiceActionDelegate.isVoiceRecognitionActive();
          if (voiceDictationDelegate != null
              && textEventInterpreted != null
              && voiceRecognitionActive) {
            voiceDictationDelegate.onTextEventAndInterpretation(event, textEventInterpreted);
          }
          // A change that ends a word is kept even straight after another change, so that the
          // word is read when a keyboard corrects it and then adds the space. It is dropped when
          // the change before it ended a word too, as when an app sets the text again after it
          // changes, so that the word isn't read twice.
          boolean endsWord = endsWordToEcho(textEventInterpreted);
          boolean tooSoon = dropTextChangeEvent(event);
          if (tooSoon && (!endsWord || lastTextChangeEndedWord)) {
            return;
          }
          lastTextChangeEndedWord = endsWord;
          // Update text change history. A change kept although it came too soon is already
          // counted among the changes awaiting their selection events.
          if (!tooSoon) {
            // Compose text fields send the selection event before the text change event, and it
            // is already dropped.
            textEventHistory.setTextChangesAwaitingSelection(
                textEventHistory.takeSelectionBeforeTextChange(event, TEXT_SELECTION_DELAY)
                    ? 0
                    : 1);
          }
          textEventHistory.setLastTextChangeTime(event.getEventTime());
          textEventHistory.setLastTextChangePackageName(event.getPackageName());
          if (voiceRecognitionActive) {
            LogUtils.d(TAG, "Drop TYPE_VIEW_TEXT_CHANGED event: Voice recognition is active.");
            return;
          }
          if (isTextFromMicrophoneInput()) {
            LogUtils.d(TAG, "Drop text change: the microphone records and the user did nothing.");
            return;
          }
          // Removing and replacing text is spoken even with echo off, so a keyboard that speaks
          // its own typing would be heard twice when it replaces a word or punctuation.
          if (isTypingSpokenByKeyboard(event.getEventTime())
              || isEditSpokenBySandFlyKeyboard(event.getEventTime())) {
            LogUtils.d(TAG, "Drop text change: the keyboard says what is typed with it.");
            return;
          }
          if (textChangeSuppressor != null && textChangeSuppressor.test(event.getEventTime())) {
            LogUtils.d(TAG, "Drop text change: SandFly spoke the text it typed.");
            return;
          }
          if (isOneCharacterChange(event) && isPasswordSpokenByKeyboard(event)) {
            LogUtils.d(TAG, "Drop text change: the SandFly keyboard says the password character.");
            return;
          }
          if (keyboardEditSuppressor != null && keyboardEditSuppressor.test(event)) {
            LogUtils.d(TAG, "Drop text change: the SandFly keyboard says the word it typed.");
            return;
          }
        }
        // Text input selection change
      }
      case AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED,
          AccessibilityEvent.TYPE_VIEW_TEXT_TRAVERSED_AT_MOVEMENT_GRANULARITY,
          TextEventInterpretation.SELECTION_FOCUS_EDIT_TEXT,
          TextEventInterpretation.SELECTION_MOVE_CURSOR_TO_BEGINNING,
          TextEventInterpretation.SELECTION_MOVE_CURSOR_TO_END,
          TextEventInterpretation.SELECTION_MOVE_CURSOR_NO_SELECTION,
          TextEventInterpretation.SELECTION_MOVE_CURSOR_WITH_SELECTION,
          TextEventInterpretation.SELECTION_MOVE_CURSOR_SELECTION_CLEARED,
          TextEventInterpretation.SELECTION_CUT,
          TextEventInterpretation.SELECTION_PASTE,
          TextEventInterpretation.SELECTION_TEXT_TRAVERSAL,
          TextEventInterpretation.SELECTION_SELECT_ALL,
          TextEventInterpretation.SELECTION_SELECT_ALL_WITH_KEYBOARD,
          TextEventInterpretation.SELECTION_RESET_SELECTION -> {
        {
          if (shouldSkipCursorMovementEvent(event) || shouldDropTextSelectionEvent(event)) {
            return;
          }
          // Update text selection history.
          textEventHistory.setLastKeptTextSelection(event);
          if (event.getEventType() == AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED) {
            textEventHistory.setLastFromIndex(event.getFromIndex());
            textEventHistory.setLastToIndex(event.getToIndex());
          }
          if ((event.getEventType() == AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED)
              && (voiceActionDelegate != null)
              && voiceActionDelegate.isVoiceRecognitionActive()) {
            LogUtils.d(
                TAG, "Drop TYPE_VIEW_TEXT_SELECTION_CHANGED event: Voice recognition is active.");
            return;
          }
          // A keyboard that speaks its own typing also says where it moved the cursor.
          if (event.getEventType() == AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED
              && textEventInterpreted != null
              && isCursorMove(textEventInterpreted.getEvent())
              && (isTypingSpokenByKeyboard(event.getEventTime())
                  || isEditSpokenBySandFlyKeyboard(event.getEventTime()))) {
            LogUtils.d(TAG, "Drop cursor move: the keyboard says what it does.");
            return;
          }
          if (textEventInterpreted != null
              && isOneCharacterMove(textEventInterpreted)
              && isPasswordSpokenByKeyboard(event)) {
            LogUtils.d(TAG, "Drop cursor move: the SandFly keyboard says the password character.");
            return;
          }
        }
      }
      default -> {
        return;
        // Send only text-events to listeners / compositor.
      }
    }

    if (spokenFirst) {
      LogUtils.d(TAG, "Text event already spoken: SandFly said the move before the app made it.");
    }
    TextEventInterpreter.Interpretation interpretation =
        new TextEventInterpreter.Interpretation(event, eventId, textEventInterpreted, spokenFirst);
    // Send interpretation to listeners.
    for (InterpretationConsumer listener : listeners) {
      listener.accept(interpretation);
    }
  }

  ////////////////////////////////////////////////////////////////////////////////////////////
  // Methods for filtering text input events

  private boolean dropTextChangeEvent(AccessibilityEvent event) {
    // Drop text change event if we're still waiting for a select event and
    // the change occurred too soon after the previous change.
    final long eventTime = event.getEventTime();
    if (textEventHistory.getTextChangesAwaitingSelection() > 0) {

      // If the state is still consistent, update the count and drop
      // the event, except when running on locales that don't support
      // text replacement due to character combination complexity.
      final boolean hasDelayElapsed =
          ((eventTime - textEventHistory.getLastTextChangeTime()) >= TEXT_CHANGED_DELAY);
      final boolean hasPackageChanged =
          !TextUtils.equals(
              event.getPackageName(), textEventHistory.getLastTextChangePackageName());
      boolean canReplace = context.getResources().getBoolean(R.bool.supports_text_replacement);
      if (!hasDelayElapsed && !hasPackageChanged && canReplace) {
        textEventHistory.incrementTextChangesAwaitingSelection(1);
        textEventHistory.setLastTextChangeTime(eventTime);
        return true;
      }

      // The state became inconsistent, so reset the counter.
      textEventHistory.setTextChangesAwaitingSelection(0);
    }

    return false;
  }

  private static boolean endsWordToEcho(@Nullable TextEventInterpretation interpretation) {
    return interpretation != null && !TextUtils.isEmpty(interpretation.getInitialWord());
  }

  @VisibleForTesting
  TypingInput getTypingInput(long textEventTime) {
    if (textEventTime - lastKeyEventTime < PHYSICAL_KEY_TIMEOUT) {
      return TypingInput.PHYSICAL_KEYBOARD;
    }
    if (brailleInputReader != null) {
      @Nullable TypingInput brailleInput = brailleInputReader.readBrailleInput();
      if (brailleInput != null) {
        return brailleInput;
      }
    }
    return TypingInput.ON_SCREEN_KEYBOARD;
  }

  @KeyboardEchoType
  private int readKeyboardEcho(long textEventTime) {
    if (echoSuppressor != null && echoSuppressor.test(textEventTime)) {
      return PREF_ECHO_NONE;
    }
    if (isTypingSpokenByKeyboard(textEventTime)) {
      return PREF_ECHO_NONE;
    }
    Integer echo = keyboardEcho.get(getTypingInput(textEventTime));
    return echo == null ? PREF_ECHO_CHARACTERS_AND_WORDS : echo;
  }

  /** Cursor moves and selection changes the app reports, not SandFly's own edit actions. */
  private static boolean isCursorMove(int interpretedEvent) {
    return switch (interpretedEvent) {
      case TextEventInterpretation.SELECTION_MOVE_CURSOR_NO_SELECTION,
          TextEventInterpretation.SELECTION_MOVE_CURSOR_WITH_SELECTION,
          TextEventInterpretation.SELECTION_MOVE_CURSOR_SELECTION_CLEARED,
          TextEventInterpretation.SELECTION_MOVE_CURSOR_TO_BEGINNING,
          TextEventInterpretation.SELECTION_MOVE_CURSOR_TO_END ->
          true;
      default -> false;
    };
  }

  /** Whether a text change adds, removes or replaces one character, as one key does. */
  private static boolean isOneCharacterChange(AccessibilityEvent event) {
    int added = event.getAddedCount();
    int removed = event.getRemovedCount();
    return added <= 1 && removed <= 1 && added + removed > 0;
  }

  /** Whether a cursor move, with no selection, passed over one character. */
  private static boolean isOneCharacterMove(TextEventInterpretation interpretation) {
    if (interpretation.getEvent() != TextEventInterpretation.SELECTION_MOVE_CURSOR_NO_SELECTION) {
      return false;
    }
    @Nullable CharSequence traversed = interpretation.getTraversedText();
    return traversed != null && traversed.length() == 1;
  }

  /** Whether [event] is from a password field whose characters the SandFly keyboard says. */
  private boolean isPasswordSpokenByKeyboard(AccessibilityEvent event) {
    return event.isPassword()
        && passwordCharacterSuppressor != null
        && passwordCharacterSuppressor.getAsBoolean();
  }

  /** Whether a text change at this time was typed on an on-screen keyboard that speaks it. */
  private boolean isTypingSpokenByKeyboard(long textEventTime) {
    return onScreenKeyboardEchoSuppressor != null
        && getTypingInput(textEventTime) == TypingInput.ON_SCREEN_KEYBOARD
        // A cursor placed or text cleared by SandFly's own click is SandFly's to say.
        && textEventTime - PerformActionUtils.lastActionOutsideKeyboard() > SANDFLY_ACTION_MS
        && onScreenKeyboardEchoSuppressor.getAsBoolean();
  }

  /**
   * Whether a change at this time comes from SandFly's handwriting keyboard, which says what it
   * types, deletes and replaces and where it moves the cursor. Physical keyboard typing is still
   * spoken, and so is a cursor moved or text changed by SandFly's own action on the field, such as
   * a move by the reading control that a gesture of the handwriting keyboard runs.
   */
  private boolean isEditSpokenBySandFlyKeyboard(long textEventTime) {
    return echoSuppressor != null
        && getTypingInput(textEventTime) != TypingInput.PHYSICAL_KEYBOARD
        && textEventTime - PerformActionUtils.lastActionOutsideKeyboard() > SANDFLY_ACTION_MS
        && echoSuppressor.test(textEventTime);
  }

  public void setEchoSuppressor(@Nullable LongPredicate echoSuppressor) {
    this.echoSuppressor = echoSuppressor;
  }

  /** Leaves out text changes, removals and replacements included, at times [suppressor] accepts. */
  public void setTextChangeSuppressor(@Nullable LongPredicate suppressor) {
    this.textChangeSuppressor = suppressor;
  }

  /**
   * Leaves out the text changes that [suppressor] accepts, the SandFly keyboard's own edits, which
   * it says itself.
   */
  public void setTextChangeHandledListener(@Nullable Runnable listener) {
    this.textChangeHandledListener = listener;
  }

  /**
   * Tells the listener that a text change of [event] was handled: its speech, if any, is queued.
   */
  public void onTextEventHandled(AccessibilityEvent event) {
    if (textChangeHandledListener != null
        && event.getEventType() == AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED) {
      textChangeHandledListener.run();
    }
  }

  public void setKeyboardEditSuppressor(@Nullable Predicate<AccessibilityEvent> suppressor) {
    this.keyboardEditSuppressor = suppressor;
  }

  /**
   * Leaves out one-character text changes and cursor moves in password fields while [suppressor]
   * is true, as the SandFly keyboard then says those characters itself.
   */
  public void setPasswordCharacterSuppressor(@Nullable BooleanSupplier suppressor) {
    this.passwordCharacterSuppressor = suppressor;
  }

  /**
   * Leaves out all speech of on-screen keyboard text changes, removals and replacements included,
   * while [suppressor] is true. Physical keyboard and braille typing are still echoed.
   */
  public void setOnScreenKeyboardEchoSuppressor(@Nullable BooleanSupplier suppressor) {
    this.onScreenKeyboardEchoSuppressor = suppressor;
  }

  public boolean shouldEchoAddedText(long eventTime) {
    int echo = readKeyboardEcho(eventTime);
    return echo == PREF_ECHO_CHARACTERS || echo == PREF_ECHO_CHARACTERS_AND_WORDS;
  }

  public boolean shouldEchoInitialWords(long eventTime) {
    int echo = readKeyboardEcho(eventTime);
    return echo == PREF_ECHO_WORDS || echo == PREF_ECHO_CHARACTERS_AND_WORDS;
  }

  private boolean shouldSkipCursorMovementEvent(AccessibilityEvent event) {
    AccessibilityEvent lastKeptTextSelection = textEventHistory.getLastKeptTextSelection();
    if (lastKeptTextSelection == null) {
      return false;
    }

    // If event is at least X later than previous event, then keep it.
    if (event.getEventTime() - lastKeptTextSelection.getEventTime()
        > CURSOR_MOVEMENT_EVENTS_DELAY) {
      textEventHistory.setLastKeptTextSelection(null);
      return false;
    }

    // If event has the same type as previous, it is from a different action, so keep it.
    if (event.getEventType() == lastKeptTextSelection.getEventType()) {
      return false;
    }

    // If text-selection-change is followed by text-move-with-granularity, skip movement.
    if (lastKeptTextSelection.getEventType() == AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED
        && event.getEventType()
            == AccessibilityEvent.TYPE_VIEW_TEXT_TRAVERSED_AT_MOVEMENT_GRANULARITY) {
      return true;
    }

    return false;
  }

  private boolean shouldDropTextSelectionEvent(AccessibilityEvent event) {
    // Keep all events other than text-selection.
    final int eventType = event.getEventType();
    if (eventType != AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED) {
      return false;
    }

    // Drop selected events until we've matched the number of changed
    // events. This prevents TalkBack from speaking automatic cursor
    // movement events that result from typing.
    if (textEventHistory.getTextChangesAwaitingSelection() > 0) {
      final boolean hasDelayElapsed =
          ((event.getEventTime() - textEventHistory.getLastTextChangeTime())
              >= TEXT_SELECTION_DELAY);
      final boolean hasPackageChanged =
          !TextUtils.equals(
              event.getPackageName(), textEventHistory.getLastTextChangePackageName());

      // If the state is still consistent, update the count and drop the event.
      if (!hasDelayElapsed && !hasPackageChanged) {
        textEventHistory.incrementTextChangesAwaitingSelection(-1);
        textEventHistory.setLastFromIndex(event.getFromIndex());
        textEventHistory.setLastToIndex(event.getToIndex());
        textEventHistory.setLastNode(event.getSource());
        return true;
      }

      // The state became inconsistent, so reset the counter.
      textEventHistory.setTextChangesAwaitingSelection(0);
    }

    // Drop selection events from views that don't have input focus.
    final AccessibilityRecordCompat record = AccessibilityEventCompat.asRecord(event);
    final AccessibilityNodeInfoCompat source = record.getSource();
    boolean isFocused = source != null && source.isFocused();
    if (!isFocused) {
      LogUtils.d(TAG, "Dropped text-selection event from non-focused field");
      return true;
    }

    return false;
  }
}
