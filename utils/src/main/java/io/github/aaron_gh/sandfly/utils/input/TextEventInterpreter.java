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

import static io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED;
import static io.github.aaron_gh.sandfly.utils.input.TextEventHistory.NO_INDEX;
import static io.github.aaron_gh.sandfly.utils.monitor.InputModeTracker.INPUT_MODE_BRAILLE_KEYBOARD;
import static io.github.aaron_gh.sandfly.utils.monitor.InputModeTracker.INPUT_MODE_KEYBOARD;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Build;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.SuggestionSpan;
import android.text.style.TtsSpan;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import androidx.annotation.VisibleForTesting;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.utils.AccessibilityEventUtils;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.BuildVersionUtils;
import io.github.aaron_gh.sandfly.utils.FormFactorUtils;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.utils.R;
import io.github.aaron_gh.sandfly.utils.WebInterfaceUtils;
import io.github.aaron_gh.sandfly.utils.input.GranularityIterator.TextSegmentIterator;
import io.github.aaron_gh.sandfly.utils.input.TextEventFilter.KeyboardEchoType;
import io.github.aaron_gh.sandfly.utils.input.TextEventFilter.TypingInput;
import io.github.aaron_gh.sandfly.utils.monitor.InputModeTracker;
import io.github.aaron_gh.sandfly.utils.monitor.VoiceActionDelegate;
import io.github.aaron_gh.sandfly.utils.output.ActorStateProvider;
import io.github.aaron_gh.sandfly.utils.output.EditTextActionHistory;
import io.github.aaron_gh.sandfly.utils.output.EmojiSpeech;
import io.github.aaron_gh.sandfly.utils.output.CopySelection;
import io.github.aaron_gh.sandfly.utils.output.SelectionStateReader;
import io.github.aaron_gh.sandfly.utils.output.SpeechCleanupUtils;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Looks at current event & event history, to more specifically determine current event type, and to
 * extract important pieces of event data.
 */
public class TextEventInterpreter {

  private static final String TAG = "TextEventInterpreter";
  // Pre compiled pattern of character which is a punctuation symbol.
  private static final Pattern PUNCTUATION_PATTERN = Pattern.compile("\\p{Punct}");
  // TalkBack treats the ' ' as the general space character. In some situation, when the content is
  // hyper formatted such as Gmail composer, the Non-Break Space (NBSP) '\u00A0' is used instead.
  private static final char NBSP = '\u00A0';

  // A web address's scheme as it is typed, before anything follows it, such as "https:/".
  private static final Pattern ADDRESS_SCHEME_PATTERN =
      Pattern.compile("(https?|ftps?|sftp|file|wss?):/{0,2}");
  // A domain followed by a path, such as "github.com/author".
  private static final Pattern DOMAIN_WITH_PATH_PATTERN =
      Pattern.compile("[\\p{L}\\p{N}-]+(\\.[\\p{L}\\p{N}-]+)+/.*");
  // An email address as it is typed, from the "@" on, such as "me@example.".
  private static final Pattern EMAIL_PATTERN =
      Pattern.compile("[^@\\s]+@[\\p{L}\\p{N}-]*(\\.[\\p{L}\\p{N}-]*)*");

  private static final char[] COMMON_ENDING_SYMBOLS = new char[] {',', '.', '!', '?', ';', ':'};

  private static final Duration EVENT_CACHING_THRESHOLD = Duration.ofMillis(10);

  ///////////////////////////////////////////////////////////////////////////////////
  // Inner classes

  /** Data-structure containing raw-event and interpretation, sent to listeners. */
  public static class Interpretation {
    public final AccessibilityEvent event;
    public final @Nullable EventId eventId;
    public final @Nullable TextEventInterpretation interpretation;

    /**
     * Whether SandFly said the move this event reports before the app made it, so that only its
     * speech is left out.
     */
    public final boolean spokenFirst;

    public Interpretation(
        AccessibilityEvent event,
        @Nullable EventId eventId,
        @Nullable TextEventInterpretation interpretation) {
      this(event, eventId, interpretation, /* spokenFirst= */ false);
    }

    public Interpretation(
        AccessibilityEvent event,
        @Nullable EventId eventId,
        @Nullable TextEventInterpretation interpretation,
        boolean spokenFirst) {
      this.event = event;
      this.eventId = eventId;
      this.interpretation = interpretation;
      this.spokenFirst = spokenFirst;
    }
  }

  /** An interface for listening to generated TextEventInterpretations */
  public interface InterpretationConsumer {
    /** Receives an interpreted text-change event. */
    void accept(Interpretation interpretation);
  }

  @VisibleForTesting
  interface LineTextSegmentIteratorProvider {
    @Nullable TextSegmentIterator getIterator(
        GranularityIterator.LineIteratorMode mode,
        @Nullable AccessibilityNodeInfoCompat node,
        @Nullable CharSequence text);
  }

  private static class LineTextSegmentIteratorProviderImpl
      implements LineTextSegmentIteratorProvider {
    @Override
    public @Nullable TextSegmentIterator getIterator(
        GranularityIterator.LineIteratorMode mode,
        @Nullable AccessibilityNodeInfoCompat node,
        @Nullable CharSequence text) {
      if (node == null || text == null) {
        return null;
      }
      return GranularityIterator.getLineIterator(mode, node, text);
    }
  }

  // /////////////////////////////////////////////////////////////////////////////////
  // Member variables

  private final Context mContext;
  private final @Nullable TextCursorTracker textCursorTracker;
  private final @Nullable SelectionStateReader selectionStateReader;
  private final InputModeTracker inputModeTracker;
  private final ActorStateProvider actorStateProvider;
  private final TextEventFilter filter;
  private final boolean cacheAndDropFrequentEvents;
  private EventDelayEmitter eventDelayEmitter;

  // Event history
  private TextEventHistory mHistory;
  private final EditTextActionHistory.Provider actionHistory;

  // States
  private boolean readLineWhenMoveToAdjacentLineByUpDownKey = false;
  private int lastKeyCode = KeyEvent.KEYCODE_UNKNOWN;
  private int lastKeyModifiers = 0;
  private @Nullable LineTextSegmentIteratorProvider lineTextSegmentIteratorProvider;

  // /////////////////////////////////////////////////////////////////////////////////
  // Construction

  public TextEventInterpreter(
      Context context,
      @Nullable TextCursorTracker textCursorTracker,
      InputModeTracker inputModeTracker,
      TextEventHistory history,
      ActorStateProvider actorStateProvider,
      @Nullable VoiceActionDelegate voiceActionDelegate,
      @Nullable VoiceDictationDelegate voiceDictationDelegate,
      TextEventFilter textEventFilter,
      boolean cacheAndDropFrequentEvents,
      boolean readLineWhenMoveToAdjacentLineByUpDownKey) {
    mContext = context;
    this.textCursorTracker = textCursorTracker;
    this.selectionStateReader = actorStateProvider.selectionState();
    this.inputModeTracker = inputModeTracker;
    mHistory = history;
    this.actionHistory = actorStateProvider.editHistory();
    this.actorStateProvider = actorStateProvider;
    this.filter = textEventFilter;
    this.filter.setVoiceActionDelegate(voiceActionDelegate);
    this.filter.setVoiceDictationDelegate(voiceDictationDelegate);
    this.cacheAndDropFrequentEvents = cacheAndDropFrequentEvents;
    this.readLineWhenMoveToAdjacentLineByUpDownKey = readLineWhenMoveToAdjacentLineByUpDownKey;
  }

  /** Add a listener for text-event-interpretations, which may be produced asynchronously. */
  public void addListener(InterpretationConsumer listener) {
    filter.addListener(listener);
  }

  public void setKeyboardEcho(TypingInput input, @KeyboardEchoType int value) {
    filter.setKeyboardEcho(input, value);
  }

  public void setLastKeyEventTime(long time) {
    filter.setLastKeyEventTime(time);
  }

  public void setReadLineWhenMoveToAdjacentLineByUpDownKey(boolean enable) {
    readLineWhenMoveToAdjacentLineByUpDownKey = enable;
  }

  public void setLastKeyDown(int keyCode, int modifiers) {
    lastKeyCode = keyCode;
    lastKeyModifiers = modifiers;
  }

  /**
   * Told of each text selection and traversal event the interpreter gets, with its interpretation,
   * or why it was dropped before it was interpreted, so that problem reports can show it.
   */
  public interface MoveEventObserver {
    void onMoveEvent(
        AccessibilityEvent event,
        @Nullable TextEventInterpretation interpretation,
        @Nullable String dropReason);
  }

  private @Nullable MoveEventObserver moveEventObserver;

  public void setMoveEventObserver(@Nullable MoveEventObserver observer) {
    moveEventObserver = observer;
  }

  /** Told of each text change event the interpreter gets, as {@link MoveEventObserver} is. */
  private @Nullable MoveEventObserver textChangeObserver;

  public void setTextChangeObserver(@Nullable MoveEventObserver observer) {
    textChangeObserver = observer;
  }

  private static boolean isMoveEvent(AccessibilityEvent event) {
    return event.getEventType() == AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED
        || event.getEventType()
            == AccessibilityEvent.TYPE_VIEW_TEXT_TRAVERSED_AT_MOVEMENT_GRANULARITY;
  }

  public void resetLastKeyDown() {
    lastKeyCode = KeyEvent.KEYCODE_UNKNOWN;
    lastKeyModifiers = 0;
  }

  ///////////////////////////////////////////////////////////////////////////////////
  // Methods to interpret event based on event content and event history

  /** Extract text event interpretation data from event, and send to listeners. */
  /** The event types that the interpreter, its filter and the cursor tracker use. */
  @VisibleForTesting
  static final int EVENT_TYPES_USED =
      AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED
          | AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED
          | AccessibilityEvent.TYPE_VIEW_TEXT_TRAVERSED_AT_MOVEMENT_GRANULARITY
          | AccessibilityEvent.TYPE_VIEW_FOCUSED
          | AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED;

  public void interpret(@NonNull AccessibilityEvent event, @Nullable EventId eventId) {
    if ((event.getEventType() & EVENT_TYPES_USED) == 0) {
      // Reading the source of the other events, such as a key's hover exit as it is typed, would
      // wait for an app that is often busy then.
      return;
    }
    AccessibilityNodeInfo nodeInfo = event.getSource();
    if (nodeInfo != null && !nodeInfo.isVisibleToUser()) {
      // For wearOS, we will receive 2 same text events from the real invisible EditText and the
      // gBoard visible EditText. We should skip the invisible one.
      if (Build.VERSION.SDK_INT != Build.VERSION_CODES.P && !isCoveredFocusedField(nodeInfo)) {
        // In Android P, when typing with braille keyboard, nodeInfo.isVisibleToUser is false.
        // Therefore add an exception here.
        LogUtils.d(TAG, "Drop text event: its source is not visible.");
        if (moveEventObserver != null && isMoveEvent(event)) {
          moveEventObserver.onMoveEvent(event, null, "its item is not visible");
        }
        if (textChangeObserver != null
            && event.getEventType() == AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED) {
          textChangeObserver.onMoveEvent(event, null, "its item is not visible");
        }
        return;
      }
    }
    if (cacheAndDropFrequentEvents) {
      if (eventDelayEmitter == null) {
        eventDelayEmitter =
            new EventDelayEmitter(
                AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED,
                EVENT_CACHING_THRESHOLD,
                accessibilityEvent -> {
                  if (accessibilityEvent == null) {
                    return false;
                  }
                  // See b/387182896#comment22 for more detail.
                  CharSequence beforeText = accessibilityEvent.getBeforeText();
                  return accessibilityEvent.getAddedCount() == 0
                      && !TextUtils.isEmpty(beforeText)
                      && accessibilityEvent.getRemovedCount() == beforeText.length();
                },
                (accessibilityEvent, eventIdOptional) ->
                    interpretInternal(
                        accessibilityEvent, eventIdOptional.orElse(EVENT_ID_UNTRACKED)));
      }
      eventDelayEmitter.handle(event, eventId);
    } else {
      interpretInternal(event, eventId);
    }
  }

  /**
   * Whether {@code node} is the field being typed in, reported not visible because a window over
   * it takes touches, such as Gboard's popup of alternative characters as it types one. (#609)
   */
  @VisibleForTesting
  static boolean isCoveredFocusedField(AccessibilityNodeInfo node) {
    return node.isFocused() && node.isEditable() && !FormFactorUtils.isAndroidWear();
  }

  /** Extract a text event interpretation data from event. May return null. */
  @SuppressLint("SwitchIntDef") // Event-types mix enums, and only a subset of values are handled.
  @VisibleForTesting
  @Nullable TextEventInterpretation interpret(
      AccessibilityEvent event, boolean shouldEchoAddedText, boolean shouldEchoInitialWords) {
    // Interpret more specific event type.
    int eventType = event.getEventType();
    TextEventInterpretation interpretation;
    switch (eventType) {
      case AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED -> interpretation = interpretTextChange(event);
      case AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED,
          AccessibilityEvent.TYPE_VIEW_TEXT_TRAVERSED_AT_MOVEMENT_GRANULARITY ->
          interpretation = interpretSelectionChange(event);
      case AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED -> {
        // To get initial cursor position of EditText
        @Nullable AccessibilityNodeInfoCompat source = AccessibilityEventUtils.sourceCompat(event);
        if (source != null && source.isFocused() && source.isEditable()) {
          if (!sourceEqualsLastNode(event)) {
            mHistory.setLastFromIndex(source.getTextSelectionStart());
            mHistory.setLastToIndex(source.getTextSelectionEnd());
            mHistory.setLastText(
                event.getSource(), source.isShowingHintText() ? "" : source.getText());
            setHistoryLastNode(event);
          }
        }
        return null;
      }
      default -> {
        return null;
      }
    }
    if (eventType != AccessibilityEvent.TYPE_VIEW_TEXT_TRAVERSED_AT_MOVEMENT_GRANULARITY) {
      mHistory.setLastText(event.getSource(), getFieldText(event));
    }

    // The braille keyboard's translation can replace text typed with it, as when a halant moves
    // after the consonant typed after it. The keyboard says the text typed, so the replacement isn't
    // said as one. A removed part that speech cleanup leaves empty makes the replacement an addition.
    if ((interpretation.getEvent() == TextEventInterpretation.TEXT_REPLACE
            || interpretation.getEvent() == TextEventInterpretation.TEXT_ADD)
        && !interpretation.getIsPasteAction()
        && !TextUtils.isEmpty(interpretation.getRemovedText())
        && filter != null
        && filter.isReplacementMadeByBrailleKeyboard(
            interpretation.getRemovedText(), interpretation.getAddedText(), event.getEventTime())) {
      interpretation.setEvent(TextEventInterpretation.TEXT_ADD);
      interpretation.setReason("The braille keyboard's translation replaced text it typed.");
      interpretation.setRemovedText("");
      interpretation.setAddedText("");
    }

    // The braille keyboard says the characters it types itself, before the app reports them.
    if (interpretation.getEvent() == TextEventInterpretation.TEXT_ADD
        && !interpretation.getIsPasteAction()
        && filter != null
        && filter.isAddedTextSpokenByBrailleKeyboard(
            interpretation.getAddedText(), event.getEventTime())) {
      interpretation.setAddedText("");
    }

    switch (interpretation.getEvent()) {
      case AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED:
      case TextEventInterpretation.TEXT_CLEAR:
      case TextEventInterpretation.TEXT_ADD:
      case TextEventInterpretation.TEXT_REPLACE:
      case TextEventInterpretation.TEXT_PASSWORD_ADD:
      case TextEventInterpretation.TEXT_PASSWORD_REMOVE:
      case TextEventInterpretation.TEXT_PASSWORD_REPLACE:
        if (!shouldEchoAddedText) {
          interpretation.setAddedText("");
        }
        if (!shouldEchoInitialWords) {
          interpretation.setInitialWord("");
        }
        break;
      case TextEventInterpretation.TEXT_REMOVE:
      // Always echo the Text Remove event
      default:
        break;
    }

    // Display interpretation, seal interpretation.
    interpretation.setReadOnly();
    LogUtils.i(TAG, "interpretation: %s", interpretation);
    return interpretation;
  }

  private void interpretInternal(@NonNull AccessibilityEvent event, @Nullable EventId eventId) {
    filter.updateTextCursorTracker(event, eventId);
    boolean shouldEchoAddedText = filter.shouldEchoAddedText(event.getEventTime());
    boolean shouldEchoInitialWords = filter.shouldEchoInitialWords(event.getEventTime());

    @Nullable TextEventInterpretation interpretation =
        interpret(event, shouldEchoAddedText, shouldEchoInitialWords);
    if (moveEventObserver != null && isMoveEvent(event)) {
      moveEventObserver.onMoveEvent(event, interpretation, null);
    }
    if (textChangeObserver != null
        && event.getEventType() == AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED) {
      textChangeObserver.onMoveEvent(event, interpretation, null);
    }

    filter.filterAndSendInterpretation(event, eventId, interpretation);
    filter.onTextEventHandled(event);
  }

  // dereference of possibly-null reference event.getBeforeText()
  @SuppressWarnings("nullness:dereference.of.nullable")
  private TextEventInterpretation interpretTextChange(AccessibilityEvent event) {
    // Default to original event type.
    int eventType = event.getEventType();
    TextEventInterpretation interpretation = new TextEventInterpretation(eventType);

    // Case for handling password.
    boolean isPassword = event.isPassword();
    interpretation.setIsPassword(isPassword);

    // Validity check
    if (!isValid(event)) {
      return interpretation.setInvalid("isValid() is false.");
    }
    if (isWebTextNotBeingEdited(event)) {
      return interpretation.setInvalid("Text of a web page that isn't being edited.");
    }

    // Check for ongoing cut/paste.
    if (actionHistory.hasCutActionAtTime(event.getEventTime())) {
      interpretation.setIsCutAction(true);
    } else if (actionHistory.hasPasteActionAtTime(event.getEventTime())) {
      interpretation.setIsPasteAction(true);
    }

    // If no text was added but all the previous text was removed, text was cleared.
    if (event.getRemovedCount() > 1
        && event.getAddedCount() == 0
        && event.getBeforeText().length() == event.getRemovedCount()) {
      interpretation.setEvent(TextEventInterpretation.TEXT_CLEAR);
      interpretation.setReason("Cleared number of characters equal to field content length.");
      interpretation.setIsClearTextAction(
          actionHistory.hasClearTextActionAtTime(event.getEventTime()));
      return interpretation;
    }

    // Extract added/removed text from event.
    CharSequence removedText = getRemovedText(event);
    CharSequence addedText = getAddedText(event);
    if (removedText == null) {
      return interpretation.setInvalid("removedText is null.");
    }
    if (addedText == null) {
      return interpretation.setInvalid("addedText is null.");
    }
    if (TextUtils.equals(addedText, removedText)) {
      SpannableString spannableString = new SpannableString(addedText);
      SuggestionSpan[] suggestionSpans =
          TextUtils.isEmpty(spannableString)
              ? new SuggestionSpan[0]
              : spannableString.getSpans(0, spannableString.length(), SuggestionSpan.class);
      if (suggestionSpans.length > 0) {
        return interpretation.setInvalid("Proofread, text unchanged.");
      }
    }

    // Gecko marks each element inside a web page's text with U+FFFC, and reports a change of the
    // text when one is shown or hidden there, as when a tree item opens.
    if (isOnlyEmbeddedObjects(addedText) && isOnlyEmbeddedObjects(removedText)) {
      return interpretation.setInvalid("Only embedded objects changed.");
    }

    // Translate partial replacement into net addition / deletion.
    final int removedLength = removedText.length();
    final int addedLength = addedText.length();
    if (removedLength > addedLength) {
      if (TextUtils.regionMatches(removedText, 0, addedText, 0, addedLength)) {
        removedText = getSubsequenceWithSpans(removedText, addedLength, removedLength);
        // Prevent TapPresubmit alert for Nullable annotation conflict
        removedText = (removedText == null) ? "" : removedText;
        addedText = "";
      }
    } else if (addedLength > removedLength) {
      if (TextUtils.regionMatches(removedText, 0, addedText, 0, removedLength)) {
        removedText = "";
        addedText = getSubsequenceWithSpans(addedText, removedLength, addedLength);
        // Prevent TapPresubmit alert for Nullable annotation conflict
        addedText = (addedText == null) ? "" : addedText;
      }
    }
    interpretation.setRemovedText(removedText);
    interpretation.setAddedText(addedText);

    // Apply speech clean up rules. Example: changing "A" to "capital A".
    final CharSequence cleanRemovedText = SpeechCleanupUtils.cleanUp(mContext, removedText);
    final CharSequence cleanAddedText = SpeechCleanupUtils.cleanUp(mContext, addedText);
    if (isJunkyCharacterReplacedByBulletInUnlockPinEntry(event)) {
      return interpretation.setInvalid(
          "Junky text change event when the number typed in pin entry is replaced by bullet.");
    }

    // Text added
    if (!TextUtils.isEmpty(cleanAddedText)) {
      boolean replacementSupported =
          mContext.getResources().getBoolean(R.bool.supports_text_replacement);
      if (appendLastWordIfNeeded(event, interpretation)
          || TextUtils.isEmpty(cleanRemovedText)
          || (!replacementSupported)) {
        interpretation.setEvent(TextEventInterpretation.TEXT_ADD);
      } else {
        interpretation.setEvent(TextEventInterpretation.TEXT_REPLACE);
      }
      interpretation.setReason("cleanAddedText is not empty.");
      return interpretation;
    }

    // Text removed
    if (!TextUtils.isEmpty(cleanRemovedText)) {
      interpretation.setEvent(TextEventInterpretation.TEXT_REMOVE);
      interpretation.setReason("cleanRemovedText is not empty.");
      return interpretation;
    }

    return interpretation.setInvalid("addedText and removedText are both empty.");
  }

  /**
   * Whether {@code event} is about text on a web page that isn't being edited: Gecko reports a
   * change of any of a page's text, such as a tree item's as it opens, as if it was typed, and pages
   * fill in fields that the user isn't in.
   */
  private static boolean isWebTextNotBeingEdited(AccessibilityEvent event) {
    AccessibilityNodeInfo source = event.getSource();
    if (source == null || (source.isEditable() && source.isFocused())) {
      return false;
    }
    return WebInterfaceUtils.supportsWebActions(AccessibilityNodeInfoCompat.wrap(source));
  }

  private static boolean isOnlyEmbeddedObjects(CharSequence text) {
    for (int i = 0; i < text.length(); i++) {
      if (text.charAt(i) != '\uFFFC') {
        return false;
      }
    }
    return true;
  }

  /**
   * Returns {@code true} if it's a junky {@link AccessibilityEvent#TYPE_VIEW_TEXT_CHANGED} when
   * typing pin code in unlock screen.
   *
   * <p>Starting from P, pin entry at lock screen files text changed event when the digit typed in
   * is visually replaced by bullet. We don't want to announce this change.
   *
   * <p>Fortunately, password field at lock screen doesn't have this issue.
   */
  // incompatible argument for parameter node of isPinEntry.
  @SuppressWarnings("nullness:argument")
  private static boolean isJunkyCharacterReplacedByBulletInUnlockPinEntry(
      AccessibilityEvent event) {
    if (!BuildVersionUtils.isAtLeastP()
        || (event.getAddedCount() != 1)
        || (event.getRemovedCount() != 1)) {
      return false;
    }
    return AccessibilityNodeInfoUtils.isPinEntry(event.getSource());
  }

  private TextEventInterpretation interpretSelectionChange(AccessibilityEvent event) {
    // Default to original event type.
    int eventType = event.getEventType();
    TextEventInterpretation interpretation = new TextEventInterpretation(eventType);
    if (eventType == AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED
        && isWebTextNotBeingEdited(event)) {
      // Gecko moves its caret through a page's text as it is clicked.
      return interpretation.setInvalid("Selection in a web page's text that isn't being edited.");
    }

    // Extract text from input field.
    final boolean isGranularTraversal =
        (event.getEventType()
            == AccessibilityEvent.TYPE_VIEW_TEXT_TRAVERSED_AT_MOVEMENT_GRANULARITY);
    final @Nullable CharSequence text;
    if (isGranularTraversal) {
      // Gets text from node instead of event to prevent missing locale spans.
      text = getTraversedNodeText(AccessibilityEventUtils.sourceCompat(event));
    } else {
      // Only use the first item from getText().
      text = getEventText(event);
    }
    interpretation.setTextOrDescription(text);

    // Don't provide selection feedback when there's no text. We have to
    // check the item count separately to avoid speaking hint text,
    // which always has an item count of zero even though the event text
    // is not empty. Note that, on <= M, password text is empty but the count is nonzero.
    final int count = event.getItemCount();
    boolean isPassword = event.isPassword();
    interpretation.setIsPassword(isPassword);
    if ((TextUtils.isEmpty(text) && !isPassword) || (count == 0)) {
      // In Android O, we rely on TEXT_SELECTION_CHANGED events to announce text changes in password
      // field. Thus even though we don't announce anything in this case, we need to carefully
      // update the index.
      @Nullable AccessibilityNodeInfoCompat source = AccessibilityEventUtils.sourceCompat(event);
      if (AccessibilityNodeInfoUtils.isEmptyEditTextRegardlessOfHint(source)) {
        mHistory.setLastFromIndex(0);
        mHistory.setLastToIndex(0);
      }
      return interpretation.setInvalid("Text is empty.");
    }

    // Check whether event state requires resetting selection.
    if (event.getEventType() == AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED
        && actorStateProvider.resettingNodeCursor()) {
      interpretation.setEvent(TextEventInterpretation.SELECTION_RESET_SELECTION);
      interpretation.setReason("Event state is EVENT_SKIP_SELECTION_CHANGED...");
      return interpretation;
    }

    if (textCursorTracker == null) {
      interpretation.setInvalid("textCursorTracker is null.");
      return interpretation;
    }

    int toIndex = event.getToIndex();
    int fromIndex = event.getFromIndex();
    int previousCursorPos = textCursorTracker.getPreviousCursorPosition();
    int currentCursorPos = textCursorTracker.getCurrentCursorPosition();
    int textLength = TextUtils.isEmpty(text) ? 0 : text.length();
    boolean isSelectionModeActive =
        (selectionStateReader != null) && selectionStateReader.isSelectionModeActive();

    int eventTypeInt = eventType;
    long eventTime = event.getEventTime();
    boolean hasKeyboardAction = (inputModeTracker.getInputMode() == INPUT_MODE_KEYBOARD);
    boolean hasBrailleKeyboardAction =
        (inputModeTracker.getInputMode() == INPUT_MODE_BRAILLE_KEYBOARD);
    if (eventTypeInt == AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED) {
      if (!sourceEqualsLastNode(event)) {
        interpretation.setEvent(TextEventInterpretation.SELECTION_FOCUS_EDIT_TEXT);
        interpretation.setReason("source != mLastNode");
        // Update history.
        mHistory.setLastFromIndex(NO_INDEX);
        mHistory.setLastToIndex(NO_INDEX);
        setHistoryLastNode(event);
        return interpretation;
      } else if (isSelectionBeforeTextChange(event, text)) {
        mHistory.setLastFromIndex(fromIndex);
        mHistory.setLastToIndex(toIndex);
        mHistory.setSelectionBeforeTextChange(event);
        return interpretation.setInvalid("Selection event came before its text change event.");
      } else if (actionHistory.hasCutActionAtTime(eventTime) && fromIndex == toIndex) {
        interpretation.setEvent(TextEventInterpretation.SELECTION_CUT);
        interpretation.setReason("Cut action ongoing and from==to");
        return interpretation;
      } else if (actionHistory.hasPasteActionAtTime(eventTime)) {
        interpretation.setEvent(TextEventInterpretation.SELECTION_PASTE);
        interpretation.setReason("Paste action ongoing.");
        return interpretation;
      } else if (actionHistory.hasSetTextActionAtTime(eventTime)) {
        interpretation.setEvent(TextEventInterpretation.SET_TEXT_BY_ACTION);
        interpretation.setReason("Set text action ongoing.");
        // The cursor is where setting the text left it, so the next move is read from there.
        mHistory.setLastFromIndex(fromIndex);
        mHistory.setLastToIndex(toIndex);
        return interpretation;
      } else if (count > 0 && count < textLength) {
        // The event counts fewer characters than its text has, so the indices are of other text.
        // Google Calculator counts "7+8" and sends the text "Formula: 7+8".
        mHistory.setLastFromIndex(fromIndex);
        mHistory.setLastToIndex(toIndex);
        return interpretation.setInvalid("The indices are not of the event's text.");
      } else if (fromIndex == 0
          && toIndex == 0
          && previousCursorPos == 0
          && currentCursorPos == 0) {
        interpretation.setEvent(TextEventInterpretation.SELECTION_MOVE_CURSOR_TO_BEGINNING);
        interpretation.setReason("All cursor positions == 0");
        return interpretation;
      } else if (fromIndex == textLength
          && toIndex == textLength
          && previousCursorPos == textLength
          && currentCursorPos == textLength) {
        interpretation.setEvent(TextEventInterpretation.SELECTION_MOVE_CURSOR_TO_END);
        interpretation.setReason("All cursor positions == textLength");
        return interpretation;
      } else if (fromIndex == 0
          && toIndex == textLength
          && actionHistory.hasSelectAllActionAtTime(eventTime)) {
        interpretation.setEvent(TextEventInterpretation.SELECTION_SELECT_ALL);
        interpretation.setReason("Select-all ongoing and from==0 and to==textLength");
        return interpretation;
      } else if (fromIndex == toIndex // Selection is empty.
          && mHistory.getLastFromIndex() == mHistory.getLastToIndex() // Prev select empty
          && toIndex == currentCursorPos // Cursor location is valid.
          && mHistory.getLastToIndex() == previousCursorPos) { // Prev cursor is valid.
        interpretation.setEvent(TextEventInterpretation.SELECTION_MOVE_CURSOR_NO_SELECTION);
        interpretation.setReason("Cursor moved to end of selection.");
        // Extract traversed text.
        int startIndex = Math.min(mHistory.getLastToIndex(), toIndex);
        int endIndex = Math.max(mHistory.getLastToIndex(), toIndex);

        // Handle cursor movement to adjacent line by arrow keys.
        // TODO: b/406048789 - Handle vertical text direction.
        if (readLineWhenMoveToAdjacentLineByUpDownKey && hasKeyboardAction && isUpDownKey()) {
          int[] range =
              getCurrentLineRangeForLineMovement(event, text, previousCursorPos, currentCursorPos);
          if (range != null) {
            // These are adjacent lines.
            interpretation.setReason("Cursor moved to adjacent line.");
            startIndex = range[0];
            endIndex = range[1];
          }
        }

        if (startIndex >= 0 && endIndex <= textLength) {
          CharSequence traversedText = getSubsequence(isPassword, text, startIndex, endIndex);
          interpretation.setTraversedText(traversedText);
        }
        // Update history.
        mHistory.setLastProcessedEvent(event);
        return interpretation;
        /**
         * TODO refactor the following three cases when we get more information for the text
         * selection action on physical keyboard. REFERTO
         *
         * <p>Sometimes TalkBack cannot distinguish between "select all" action and "move cursor
         * within selection mode" action. In this case, we currently classify the ambiguous action
         * with some preferences.
         *
         * <p>Suppose we use "|...|" to represent selection range. Example 1: "||hello" -->
         * "|hello|" It can be achieved by Ctrl+A or Shift+Ctrl+right. Since there is no selection
         * before the action, we prefer to classify it as a "select all" action, which lands on the
         * first case beneath. Example 2: "|hello| world" --> "|hello world|" It can be achieved by
         * Ctrl+A or Shift+Ctrl+right. Since there is already a selection before the action, we
         * prefer to classify it as a "move cursor within selection mode" action, which lands on the
         * second case. Example 3: "say |hello| to the world" --> "|say hello to the world|" It can
         * only be achieved by Ctrl+A. Thus it lands on the third case, which is for general select
         * all actions.
         *
         * <p>That's why we need to have the first case: "duplicated" SELECT_ALL_WITH_KEYBOARD.
         */
      } else if (mHistory.getLastFromIndex() == mHistory.getLastToIndex()
          && fromIndex == 0
          && toIndex == textLength
          && hasKeyboardAction) {
        interpretation.setEvent(TextEventInterpretation.SELECTION_SELECT_ALL_WITH_KEYBOARD);
        interpretation.setReason("from==0 to==textLength and hasKeyboardAction");
        return interpretation;
      } else if ((isSelectionModeActive || hasKeyboardAction || hasBrailleKeyboardAction)
          && mHistory.getLastFromIndex() == fromIndex
          && mHistory.getLastToIndex() == previousCursorPos
          && toIndex == currentCursorPos) {
        interpretation.setEvent(TextEventInterpretation.SELECTION_MOVE_CURSOR_WITH_SELECTION);
        interpretation.setReason("Selecting and toIndex == cursorPosition");
        // Extract de/selected text.
        CharSequence deselectedText =
            getUnselectedText(isPassword, text, fromIndex, toIndex, mHistory.getLastToIndex());
        CharSequence selectedText =
            getSelectedText(isPassword, text, fromIndex, toIndex, mHistory.getLastToIndex());
        interpretation.setDeselectedText(deselectedText);
        interpretation.setSelectedText(selectedText);
        // Update history.
        mHistory.setLastProcessedEvent(event);
        return interpretation;
      } else if (fromIndex == 0 && toIndex == textLength && hasKeyboardAction) {
        interpretation.setEvent(TextEventInterpretation.SELECTION_SELECT_ALL_WITH_KEYBOARD);
        interpretation.setReason("from==0 to==textLength and hasKeyboardAction");
        return interpretation;
      } else if (mHistory.getLastFromIndex() != mHistory.getLastToIndex() && fromIndex == toIndex) {
        interpretation.setEvent(TextEventInterpretation.SELECTION_MOVE_CURSOR_SELECTION_CLEARED);
        interpretation.setReason("mLastFromIndex != mLastToIndex && fromIndex == toIndex");
        return interpretation;
      }
    } else if (eventTypeInt
        == AccessibilityEvent.TYPE_VIEW_TEXT_TRAVERSED_AT_MOVEMENT_GRANULARITY) {

      // Copying mode: the selection is kept by Backtalk, so the move is described by what it
      // selected and deselected.
      @Nullable CopySelection copySelection =
          isSelectionModeActive ? selectionStateReader.copySelection() : null;
      if (copySelection != null && copySelection.isActive()) {
        @Nullable AccessibilityNodeInfoCompat copySource =
            AccessibilityEventUtils.sourceCompat(event);
        if (interpretCopyingModeMove(
            interpretation,
            copySelection,
            copySource,
            AccessibilityNodeInfoUtils.getText(copySource),
            text,
            fromIndex,
            toIndex,
            event.getAction()
                != AccessibilityNodeInfoCompat.ACTION_PREVIOUS_AT_MOVEMENT_GRANULARITY,
            isPassword)) {
          return interpretation;
        }
      }

      if (fromIndex >= 0 && fromIndex <= textLength && toIndex >= 0 && toIndex <= textLength) {
        interpretation.setEvent(TextEventInterpretation.SELECTION_TEXT_TRAVERSAL);
        interpretation.setReason("fromIndex and toIndex both within text range");

        // Extract traversed text.
        CharSequence traversedText = null;
        if (event.getMovementGranularity()
            == AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_CHARACTER) {
          int charIndex = Math.min(fromIndex, toIndex);
          if (0 <= charIndex && charIndex < textLength) {
            int[] range =
                characterRange(
                    mContext,
                    text,
                    charIndex,
                    Math.max(fromIndex, toIndex),
                    event.getAction()
                        != AccessibilityNodeInfoCompat.ACTION_PREVIOUS_AT_MOVEMENT_GRANULARITY);
            traversedText =
                range == null ? "" : getSubsequenceWithSpans(text, range[0], range[1]);
          }
        } else {
          traversedText =
              getSubsequenceWithSpans(
                  text, Math.min(fromIndex, toIndex), Math.max(fromIndex, toIndex));
        }
        interpretation.setTraversedText(traversedText);
        return interpretation;
      }
    }

    // Update history for events which could not be interpreted in the above mentioned categories.
    // The indices of a traversal event are the text moved over, not a selection.
    if (eventTypeInt == AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED) {
      mHistory.setLastFromIndex(event.getFromIndex());
      mHistory.setLastToIndex(event.getToIndex());
    }

    return interpretation.setInvalid("Unhandled selection event.");
  }

  /**
   * Returns the text the indices of a {@link
   * AccessibilityEvent#TYPE_VIEW_TEXT_TRAVERSED_AT_MOVEMENT_GRANULARITY} event refer to. The
   * framework moves through the text of an edit text, also when the field has a content
   * description, as the message fields of Signal and Messenger have.
   */
  public static @Nullable CharSequence getTraversedNodeText(
      @Nullable AccessibilityNodeInfoCompat node) {
    if (node != null && node.isEditable()) {
      @Nullable CharSequence fieldText = AccessibilityNodeInfoUtils.getText(node);
      if (!TextUtils.isEmpty(fieldText)) {
        return fieldText;
      }
    }
    return AccessibilityNodeInfoUtils.getNodeText(node);
  }

  /**
   * Describes a move of the text cursor in copying mode by the text it selected and deselected, and
   * keeps the selection.
   *
   * @param viewText the text of the view, which the framework moves through, before its
   *     description
   * @param eventText the text to use if the view has none
   * @return whether the move was in copying mode, and so is described.
   */
  @VisibleForTesting
  static boolean interpretCopyingModeMove(
      TextEventInterpretation interpretation,
      @Nullable CopySelection copySelection,
      @Nullable AccessibilityNodeInfoCompat source,
      @Nullable CharSequence viewText,
      @Nullable CharSequence eventText,
      int fromIndex,
      int toIndex,
      boolean forward,
      boolean isPassword) {
    if (copySelection == null || !copySelection.isActive() || isPassword) {
      return false;
    }
    CopySelection.@Nullable Change change =
        copySelection.move(
            source, TextUtils.isEmpty(viewText) ? eventText : viewText, fromIndex, toIndex, forward);
    if (change == null) {
      return false;
    }
    interpretation.setEvent(TextEventInterpretation.SELECTION_MOVE_CURSOR_WITH_SELECTION);
    interpretation.setReason("Copying mode move");
    interpretation.setSelectedText(change.selected);
    interpretation.setDeselectedText(change.deselected);
    return true;
  }

  /**
   * Returns the text to speak for a move by character over {@code start} to {@code end}, or null
   * to say nothing. An emoji, which may be several characters such as one with a skin tone, is
   * taken whole when Backtalk speaks emoji, so that it can be named. Apps that move through its
   * parts one at a time get it named once, as the move enters it, and nothing for the other parts,
   * which ProcessorEmojiTraversal moves over.
   */
  public static int @Nullable [] characterRange(
      Context context, CharSequence text, int start, int end, boolean forward) {
    int[] emoji = EmojiSpeech.emojiAround(context, text, start);
    if (emoji == null) {
      return new int[] {start, start + 1};
    }
    boolean entering = forward ? start == emoji[0] : end >= emoji[1];
    return entering ? emoji : null;
  }

  private boolean isUpDownKey() {
    return lastKeyModifiers == 0
        && (lastKeyCode == KeyEvent.KEYCODE_DPAD_UP || lastKeyCode == KeyEvent.KEYCODE_DPAD_DOWN);
  }

  /**
   * Gets the range of the current line for adjacent line movement.
   *
   * @return An inclusive-exclusive range of the current line, or {@code null} if movement is not
   *     from an adjacent line.
   */
  private int @Nullable [] getCurrentLineRangeForLineMovement(
      AccessibilityEvent event,
      @Nullable CharSequence text,
      int previousCursorPos,
      int currentCursorPos) {
    if (text == null) {
      return null;
    }

    @Nullable AccessibilityNodeInfoCompat node = AccessibilityEventUtils.sourceCompat(event);
    @Nullable TextSegmentIterator lineIter =
        getLineTextSegmentIterator(
            GranularityIterator.LineIteratorMode.INCLUDE_NEWLINE, node, text);
    if (lineIter == null) {
      return null;
    }

    // Determine the entire current line to emit.
    // Bounds of range are inclusive-exclusive.
    int[] range =
        (currentCursorPos > previousCursorPos)
            ? lineIter.following(previousCursorPos)
            : lineIter.preceding(previousCursorPos);
    if (range == null) {
      return null;
    }

    if (currentCursorPos > previousCursorPos) {
      // Determine if we moved to the next line.
      int textLength = text.length();
      if (range[1] == currentCursorPos
          && currentCursorPos == textLength
          && text != null
          && text.charAt(textLength - 1) == '\n') {
        // Handle moving to the trailing newline at the end of the text.
        range = new int[] {textLength - 1, textLength};
      } else {
        range = lineIter.following(range[1]);
      }
    } else {
      // Determine if we moved to the previous line.
      int[] prevRange = lineIter.following(currentCursorPos);
      if (prevRange == null || prevRange[1] != previousCursorPos) {
        // Previous cursor position was not at a line boundary, so get the preceding line.
        range = lineIter.preceding(range[0]);
      }
    }

    if (range != null && range[0] <= currentCursorPos && range[1] >= currentCursorPos) {
      return range;
    }
    return null;
  }

  // Visible for testing only.
  protected void setHistoryLastNode(AccessibilityEvent event) {
    mHistory.setLastNode(event.getSource());
  }

  @VisibleForTesting
  void setLineTextSegmentIteratorProvider(@Nullable LineTextSegmentIteratorProvider provider) {
    lineTextSegmentIteratorProvider = provider;
  }

  private @Nullable TextSegmentIterator getLineTextSegmentIterator(
      GranularityIterator.LineIteratorMode mode,
      @Nullable AccessibilityNodeInfoCompat node,
      @Nullable CharSequence text) {
    if (lineTextSegmentIteratorProvider == null) {
      lineTextSegmentIteratorProvider = new LineTextSegmentIteratorProviderImpl();
    }
    return lineTextSegmentIteratorProvider.getIterator(mode, node, text);
  }

  ////////////////////////////////////////////////////////////////////////////////////////
  // Helper functions for text-change events.

  private static boolean isValid(AccessibilityEvent event) {
    final List<CharSequence> afterTexts = event.getText();
    final CharSequence afterText =
        (afterTexts == null || afterTexts.isEmpty()) ? null : afterTexts.get(0);

    final CharSequence beforeText = event.getBeforeText();

    // Special case for deleting all the text in an EditText with a
    // hint, since the event text will contain the hint rather than an
    // empty string.
    int beforeTextLength = (beforeText == null) ? 0 : beforeText.length();
    if ((event.getAddedCount() == 0) && (event.getRemovedCount() == beforeTextLength)) {
      return true;
    }

    if (afterText == null || beforeText == null) {
      return false;
    }

    final int diff = (event.getAddedCount() - event.getRemovedCount());

    return ((beforeText.length() + diff) == afterText.length());
  }

  private static @Nullable CharSequence getRemovedText(AccessibilityEvent event) {
    final CharSequence beforeText = event.getBeforeText();
    if (beforeText == null) {
      return null;
    }

    final int beforeBegIndex = event.getFromIndex();
    final int beforeEndIndex = beforeBegIndex + event.getRemovedCount();
    if (areInvalidIndices(beforeText, beforeBegIndex, beforeEndIndex)) {
      return "";
    }

    return getSubsequenceWithSpans(beforeText, beforeBegIndex, beforeEndIndex);
  }

  /**
   * Returns {@code null}, empty string or the added text depending on the event.
   *
   * <p>For cases where event.getText() is null or bad size, text interpretation is expected to be
   * set invalid with "addedText is null" in interpretTextChange(). Hence where event.getText() is
   * null or bad size, we return null as returning an empty string here would bypass this condition
   * and the text interpretation would be incorrect.
   *
   * @param event
   * @return the added text.
   */
  private static @Nullable CharSequence getAddedText(AccessibilityEvent event) {
    final List<CharSequence> textList = event.getText();
    // noinspection ConstantConditions
    if (textList == null || textList.size() > 1) {
      LogUtils.w(TAG, "getAddedText: Text list was null or bad size");
      return null;
    }

    // If the text was empty, the list will be empty. See the
    // implementation for TextView.onPopulateAccessibilityEvent().
    if (textList.isEmpty()) {
      return "";
    }

    final CharSequence text = textList.get(0);
    if (text == null) {
      LogUtils.w(TAG, "getAddedText: First text entry was null");
      return null;
    }

    final int addedBegIndex = event.getFromIndex();
    final int addedEndIndex = addedBegIndex + event.getAddedCount();
    if (areInvalidIndices(text, addedBegIndex, addedEndIndex)) {
      LogUtils.w(
          TAG,
          "getAddedText: Invalid indices (%d,%d) for \"%s\"",
          addedBegIndex,
          addedEndIndex,
          text);
      return "";
    }

    return getSubsequenceWithSpans(text, addedBegIndex, addedEndIndex);
  }

  private static boolean areInvalidIndices(CharSequence text, int begin, int end) {
    return (begin < 0) || (end > text.length()) || (begin >= end);
  }

  private static boolean isWhiteSpace(char ch) {
    return Character.isWhitespace(ch) || ch == NBSP;
  }

  private static boolean isCommonEndingSymbols(char ch) {
    if (isWhiteSpace(ch)) {
      return true;
    }
    for (char symbol : COMMON_ENDING_SYMBOLS) {
      if (ch == symbol) {
        return true;
      }
    }
    return false;
  }

  private static boolean isPunctuation(char ch) {
    return PUNCTUATION_PATTERN.matcher(Character.toString(ch)).matches();
  }

  /**
   * Returns whether typing {@code ch} can make keyboard echo speak the word before it. A hyphen or
   * apostrophe does not, since it is often inside a word, as in "non-normal" or "don't".
   */
  public static boolean endsWordForEcho(char ch) {
    return isWhiteSpace(ch) || (isPunctuation(ch) && !isWordJoiner(ch));
  }

  private static boolean isWordJoiner(char ch) {
    return ch == '-' || ch == '\'';
  }

  private boolean appendLastWordIfNeeded(
      AccessibilityEvent event, TextEventInterpretation interpretation) {
    // Do not handle word's keyboard echo for password field.
    if (event.isPassword()) {
      return false;
    }
    final CharSequence text = getEventText(event);
    final CharSequence addedText = getAddedText(event);
    if (addedText == null) {
      return false;
    }
    int[] range = getEchoWordRange(text, event.getFromIndex(), addedText);
    if (range == null) {
      return false;
    }
    int wordStart = range[0];
    int wordEnd = range[1];
    char lastChar = text.charAt(wordEnd);
    String charName = SpeechCleanupUtils.characterToName(mContext, lastChar);
    if (charName == null) {
      interpretation.setInitialWord(text.subSequence(wordStart, wordEnd + 1));
    } else {
      // Announce character name(punctuation and symbol) for the last character.
      String echoWord = text.subSequence(wordStart, wordEnd) + " " + charName;
      interpretation.setInitialWord(echoWord);
    }
    return true;
  }

  /**
   * Returns the word that a text change ends, as the index of its first character and the index of
   * the space or punctuation mark that ends it, or null if the change ends no word.
   *
   * <p>The word runs back to the space before it, so punctuation inside it, as in "non-normal" or
   * "don't", is part of it; opening brackets and double quotes before it are left out. It is taken
   * from the text after the change, not from the added text, so the whole word is read when a
   * keyboard adds it all at once, or corrects it as the space is typed by replacing only the
   * letters that changed.
   *
   * <p>No word is read for a space that follows punctuation typed earlier, since the word was read
   * when the punctuation was typed, or when the change adds more than one word. A hyphen or
   * apostrophe ends no word, so the whole word is read when the space after it is typed.
   */
  @VisibleForTesting
  static int @Nullable [] getEchoWordRange(
      CharSequence text, int fromIndex, CharSequence addedText) {
    if (addedText.length() == 0 || fromIndex < 0) {
      return null;
    }
    int wordEnd = fromIndex + getWordEchoEnd(addedText);
    if (wordEnd >= text.length()) {
      return null;
    }
    char lastChar = text.charAt(wordEnd);
    // Echo word only occurs when the added character is either a space or a punctuation symbol.
    if (!endsWordForEcho(lastChar)) {
      return null;
    }

    int firstChar = wordEnd;
    while (firstChar > 0 && !isWhiteSpace(text.charAt(firstChar - 1))) {
      firstChar--;
    }
    for (int i = fromIndex; i < firstChar; i++) {
      if (!isWhiteSpace(text.charAt(i))) {
        // Added text contains more than 1 word.
        return null;
      }
    }
    int wordStart = firstChar;
    while (wordStart < wordEnd && isOpeningPunctuation(text.charAt(wordStart))) {
      wordStart++;
    }

    // Punctuation inside a web or email address doesn't end it. When the address was added
    // together with the space after it, the space ends it.
    if (!isWhiteSpace(lastChar) && isAddress(text.subSequence(wordStart, wordEnd + 1))) {
      int next = wordEnd + 1;
      if (next < fromIndex + addedText.length()
          && next < text.length()
          && isWhiteSpace(text.charAt(next))) {
        wordEnd = next;
        lastChar = text.charAt(next);
      } else {
        return null;
      }
    }
    // A space after punctuation typed earlier: the word was read when the punctuation was typed,
    // unless it was inside an address.
    if (isWhiteSpace(lastChar)
        && wordEnd > 0
        && wordEnd - 1 < fromIndex
        && endsWordForEcho(text.charAt(wordEnd - 1))
        && !isAddress(text.subSequence(wordStart, wordEnd))) {
      return null;
    }

    int wordLength = wordEnd - wordStart;
    if (wordLength == 0 && isWhiteSpace(lastChar)) {
      return null;
    }
    // Prevent one-character-word-echo feedback verbosity.
    // For example, input ' ', 'a', '@', it doesn't need any echo like 'a@'. A word in brackets or
    // quotes, such as "(a)", is still read.
    if (wordLength == 1
        && wordStart == firstChar
        && wordEnd == text.length() - 1
        && !isCommonEndingSymbols(lastChar)) {
      return null;
    }
    return new int[] {wordStart, wordEnd};
  }

  /**
   * Returns whether {@code word}, as typed so far, is a web or email address, whose punctuation is
   * part of it: one with a scheme such as "https://", the scheme alone as it is typed, one that
   * starts with "www.", a domain followed by a path, such as "github.com/", or an email address.
   */
  @VisibleForTesting
  static boolean isAddress(CharSequence word) {
    String lower = word.toString().toLowerCase(Locale.ROOT);
    return lower.contains("://")
        || lower.startsWith("www.")
        || lower.startsWith("mailto:")
        || ADDRESS_SCHEME_PATTERN.matcher(lower).matches()
        || DOMAIN_WITH_PATH_PATTERN.matcher(lower).matches()
        || EMAIL_PATTERN.matcher(lower).matches();
  }

  private static boolean isOpeningPunctuation(char ch) {
    int type = Character.getType(ch);
    // Not an apostrophe, which can start a word, as in "'tis".
    return type == Character.START_PUNCTUATION
        || type == Character.INITIAL_QUOTE_PUNCTUATION
        || ch == '"';
  }

  /**
   * Returns the index in {@code addedText} of the character that ends the word to echo. That is
   * the last character, except when a space follows punctuation: a keyboard that adds a word with
   * its punctuation and the space after it at once, as the braille keyboard does in contracted
   * braille, would otherwise echo only the space, so the word ends at the punctuation instead.
   */
  @VisibleForTesting
  static int getWordEchoEnd(CharSequence addedText) {
    int last = addedText.length() - 1;
    if (last > 0
        && isWhiteSpace(addedText.charAt(last))
        && isPunctuation(addedText.charAt(last - 1))
        && !isWordJoiner(addedText.charAt(last - 1))) {
      return last - 1;
    }
    return last;
  }

  ////////////////////////////////////////////////////////////////////////////////////////
  // Helper functions for selection-change events.

  private static CharSequence getEventText(AccessibilityEvent event) {
    final List<CharSequence> eventText = event.getText();

    if (eventText.isEmpty()) {
      return "";
    }

    return eventText.get(0);
  }

  /**
   * Returns the text of the field an event is from. An empty field reports its hint as its text,
   * so its text is empty when a selection event counts no characters, or a text change leaves none.
   */
  private static CharSequence getFieldText(AccessibilityEvent event) {
    boolean empty =
        switch (event.getEventType()) {
          case AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED ->
              event.getItemCount() == 0 && !event.isPassword();
          case AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED ->
              event.getBeforeText() != null
                  && event.getBeforeText().length()
                          - event.getRemovedCount()
                          + event.getAddedCount()
                      == 0;
          default -> false;
        };
    return empty ? "" : getEventText(event);
  }

  /**
   * Returns whether a selection event is for an edit whose text change event hasn't arrived yet.
   * Compose text fields send the two in that order. The text differs from the last text event of
   * the field, and the cursor moved by the change in length.
   */
  private boolean isSelectionBeforeTextChange(AccessibilityEvent event, CharSequence text) {
    if (event.isPassword() || event.getFromIndex() != event.getToIndex()) {
      return false;
    }
    @Nullable CharSequence lastText = mHistory.getLastText(event.getSource());
    int lastToIndex = mHistory.getLastToIndex();
    return lastText != null
        && lastToIndex != NO_INDEX
        && !TextUtils.equals(lastText, text.toString())
        && event.getToIndex() - lastToIndex == text.length() - lastText.length();
  }

  // Visible for testing only.
  protected boolean sourceEqualsLastNode(AccessibilityEvent event) {
    @Nullable AccessibilityNodeInfo source = event.getSource();
    @Nullable AccessibilityNodeInfo lastNode = mHistory.getLastNode();
    return (source != null) && source.equals(lastNode);
  }

  private @Nullable CharSequence getUnselectedText(
      boolean isPassword,
      @Nullable CharSequence text,
      int fromIndex,
      int toIndex,
      int lastToIndex) {
    if (fromIndex < lastToIndex && toIndex < lastToIndex) {
      return getSubsequence(isPassword, text, Math.max(fromIndex, toIndex), lastToIndex);
    } else if (fromIndex > lastToIndex && toIndex > lastToIndex) {
      return getSubsequence(isPassword, text, lastToIndex, Math.min(fromIndex, toIndex));
    } else {
      return null;
    }
  }

  private @Nullable CharSequence getSelectedText(
      boolean isPassword,
      @Nullable CharSequence text,
      int fromIndex,
      int toIndex,
      int lastToIndex) {
    if (fromIndex < toIndex && lastToIndex < toIndex) {
      return getSubsequence(isPassword, text, Math.max(fromIndex, lastToIndex), toIndex);
    } else if (fromIndex > toIndex && lastToIndex > toIndex) {
      return getSubsequence(isPassword, text, toIndex, Math.min(fromIndex, lastToIndex));
    } else {
      return null;
    }
  }

  /**
   * Gets the subsequence {@code [from, to)} of the given text. If the text is a password and the
   * password cannot be read aloud, then returns a suitable substitute description, such as
   * "Character 3" or "Characters 3 to 4".
   *
   * @param isPassword whether the text input is a password input
   * @param text the text from which we need to extract a subsequence (or for which the password
   *     substitution needs to be provided)
   * @param from the beginning index (inclusive)
   * @param to the ending index (exclusive)
   * @return the requested subsequence or an alternate description for passwords, or null if range
   *     is invalid.
   */
  private @Nullable CharSequence getSubsequence(
      boolean isPassword, @Nullable CharSequence text, int from, int to) {
    // TODO: Has removed Speak password settings.
    return getSubsequenceWithSpans(text, from, to);
  }

  // REFERTO. Remove only TtsSpans marked up beyond the boundary of traversed text.
  public static @Nullable CharSequence getSubsequenceWithSpans(
      @Nullable CharSequence text, int from, int to) {
    if (text == null) {
      return null;
    }
    if (from < 0 || text.length() < to || to < from) {
      return null;
    }

    SpannableString textWithSpans = SpannableString.valueOf(text);
    CharSequence subsequence = text.subSequence(from, to);
    SpannableString subsequenceWithSpans = SpannableString.valueOf(subsequence);
    TtsSpan[] spans = subsequenceWithSpans.getSpans(0, subsequence.length(), TtsSpan.class);

    for (TtsSpan span : spans) {
      if (textWithSpans.getSpanStart(span) < from || to < textWithSpans.getSpanEnd(span)) {
        subsequenceWithSpans.removeSpan(span);
      }
    }
    return subsequence;
  }
}
