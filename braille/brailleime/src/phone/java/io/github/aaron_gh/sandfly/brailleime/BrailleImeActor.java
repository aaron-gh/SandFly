package io.github.aaron_gh.sandfly.brailleime;

import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.ADD_NEWLINE;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.ADD_SPACE_OR_NEXT_ITEM;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.BEGINNING_OF_PAGE;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.COPY;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.CUT;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.DELETE_CHARACTER_OR_PREVIOUS_ITEM;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.DELETE_WORD;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.END_OF_PAGE;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.HELP_AND_OTHER_ACTIONS;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.HIDE_KEYBOARD;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.MOVE_CURSOR_BACKWARD;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.MOVE_CURSOR_FORWARD;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.NEXT_CHARACTER;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.NEXT_GRANULARITY;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.NEXT_LINE;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.NEXT_WORD;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.PASTE;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.PREVIOUS_CHARACTER;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.PREVIOUS_GRANULARITY;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.PREVIOUS_LINE;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.PREVIOUS_WORD;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.SELECT_ALL;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.SELECT_CURRENT_TO_END;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.SELECT_CURRENT_TO_START;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.SELECT_NEXT_CHARACTER;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.SELECT_NEXT_LINE;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.SELECT_NEXT_WORD;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.SELECT_PREVIOUS_CHARACTER;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.SELECT_PREVIOUS_LINE;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.SELECT_PREVIOUS_WORD;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.SUBMIT_TEXT;
import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.SWITCH_KEYBOARD;

import android.content.Context;
import android.os.Handler;
import android.text.TextUtils;
import android.view.inputmethod.InputConnection;
import androidx.annotation.Nullable;
import io.github.aaron_gh.sandfly.braille.common.BrailleCommonSandFlySpeaker;
import io.github.aaron_gh.sandfly.braille.common.BrailleImeAction;
import io.github.aaron_gh.sandfly.braille.common.BrailleUserPreferences;
import io.github.aaron_gh.sandfly.braille.common.FeedbackManager;
import io.github.aaron_gh.sandfly.braille.common.SandFlySpeaker.AnnounceType;
import io.github.aaron_gh.sandfly.braille.common.ImeConnection;
import io.github.aaron_gh.sandfly.braille.common.translate.EditBuffer;
import io.github.aaron_gh.sandfly.braille.common.translate.EditBufferUtils;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleCharacter;
import io.github.aaron_gh.sandfly.braille.interfaces.ScreenReaderActionPerformer.ScreenReaderAction;
import io.github.aaron_gh.sandfly.braille.interfaces.SandFlyForBrailleIme;
import io.github.aaron_gh.sandfly.utils.FocusFinder;
import com.google.common.annotations.VisibleForTesting;
import java.util.List;

/**
 * Handles user input and provides feedback within the Braille IME. This class utilizes {@link
 * SupportedCommand} to perform its functions.
 */
public class BrailleImeActor {
  /** The most text read before the cursor for the word that word suggestions are for. */
  private static final int WORD_SUGGESTIONS_CONTEXT = 64;

  private final Context context;
  private final SandFlyForBrailleIme sandFlyForBrailleIme;
  private final TypoHandler typoHandler;
  private final FeedbackManager feedbackManager;
  private final Callback callback;
  private final Handler handler;
  private final FieldSuggestionCursor fieldSuggestionCursor = new FieldSuggestionCursor();

  /** Which of {@link #wordSuggestions} the gestures are on. */
  private final FieldSuggestionCursor wordSuggestionCursor = new FieldSuggestionCursor();

  /** The word suggestions for the text before the cursor, {@link #wordSuggestionsKey}. */
  private List<String> wordSuggestions = List.of();

  @Nullable private String wordSuggestionsKey;

  /**
   * Whether the last action expanded an abbreviation, which a delete right after it puts back. Any
   * other typing or action forgets it.
   */
  private boolean abbreviationExpandedLast;

  /** Callback for actions which request InputMethodService. */
  public interface Callback {
    void hideBrailleKeyboard();

    void switchToNextInputMethod();

    void showContextMenu();

    void performEditorAction();

    /** Submits the text, as the Submit text gesture does. */
    void submitText();

    /** Keeps the dots facing the way they are now, or lets them follow the device again. */
    void toggleOrientationLock();

    void switchToNextBrailleTable();

    /** Starts searching for an emoji to insert by words of its name. */
    void startEmojiSearch();

    boolean isConnectionValid();

    ImeConnection getImeConnection();

    EditBuffer getEditBuffer();
  }

  public BrailleImeActor(
      Context context,
      Callback callback,
      SandFlyForBrailleIme sandFlyForBrailleIme,
      FeedbackManager feedbackManager) {
    this.context = context;
    // Do not recreate the TypoHandler every time keyboard is up because TalkBack performs typo
    // correction makes IME restart views but user won't aware. If we recreate, the data will all
    // lost. So making the TypoHandler keep as-it but only renew its InputConnection.
    this.typoHandler =
        new TypoHandler(
            context,
            new TypoHandler.Callback() {
              @Override
              public InputConnection getInputConnection() {
                return callback.getImeConnection().inputConnection;
              }

              @Override
              public FocusFinder getFocusFinder() {
                return sandFlyForBrailleIme.createFocusFinder();
              }

              @Override
              public boolean performAction(ScreenReaderAction action, Object... arg) {
                return sandFlyForBrailleIme.performAction(action, arg);
              }
            },
            BrailleCommonSandFlySpeaker.getInstance());
    this.callback = callback;
    this.feedbackManager = feedbackManager;
    this.sandFlyForBrailleIme = sandFlyForBrailleIme;
    this.handler = new Handler();
  }

  /**
   * Types [brailleChar]. [feedback], the typing sound and vibration, runs once earlier speech is
   * stopped and before the cell is translated and sent to the field.
   */
  @Nullable
  public String performTyping(BrailleCharacter brailleChar, Runnable feedback) {
    abbreviationExpandedLast = false;
    if (!callback.isConnectionValid()) {
      return null;
    }
    sandFlyForBrailleIme.interruptSpeak();
    feedback.run();
    if (sandFlyForBrailleIme.isCurrentGranularityTypoCorrection()) {
      sandFlyForBrailleIme.resetGranularity();
    }
    return callback.getEditBuffer().appendBraille(callback.getImeConnection(), brailleChar);
  }

  public boolean performAction(BrailleImeAction action) {
    return performAction(action, /* fromKeyboard= */ false);
  }

  /**
   * Performs {@code action} of a gesture on the on-screen keyboard, where a space or new line also
   * expands the abbreviation before it, with Expand abbreviations on.
   */
  public boolean performKeyboardAction(BrailleImeAction action) {
    return performAction(action, /* fromKeyboard= */ true);
  }

  private boolean performAction(BrailleImeAction action, boolean fromKeyboard) {
    boolean expandedLast = abbreviationExpandedLast;
    abbreviationExpandedLast = false;
    if (action == null || !callback.isConnectionValid()) {
      return false;
    }
    if (SupportedCommand.getSupportedCommands(context).stream()
        .noneMatch(supportedCommand -> supportedCommand.getBrailleImeAction().equals(action))) {
      return false;
    }
    sandFlyForBrailleIme.interruptSpeak();
    // Before the granularity checks below, which also depend on the focused node.
    sandFlyForBrailleIme.focusInputField();
    ImeConnection imeConnection = callback.getImeConnection();
    boolean result = true;
    switch (action) {
      case HIDE_KEYBOARD -> performTextAction(imeConnection, callback::hideBrailleKeyboard);
      case SWITCH_KEYBOARD -> performTextAction(imeConnection, callback::switchToNextInputMethod);
      case HELP_AND_OTHER_ACTIONS -> performTextAction(imeConnection, callback::showContextMenu);
      case TOGGLE_ORIENTATION_LOCK -> callback.toggleOrientationLock();
      case NEXT_BRAILLE_TABLE -> callback.switchToNextBrailleTable();
      case EMOJI_SEARCH -> callback.startEmojiSearch();
      case NEXT_BRAILLE_MODE -> result = sandFlyForBrailleIme.showBrailleCommands();
      // The braille being typed goes into the field first, so that dictated text comes after it.
      case DICTATE -> performTextAction(imeConnection, sandFlyForBrailleIme::toggleDictation);
      case PREVIOUS_FIELD_SUGGESTION -> result = moveFieldSuggestion(/* forward= */ false);
      case NEXT_FIELD_SUGGESTION -> result = moveFieldSuggestion(/* forward= */ true);
      case CHOOSE_FIELD_SUGGESTION -> result = chooseFieldSuggestion(imeConnection);
      case NEXT_GRANULARITY ->
          performTextAction(imeConnection, ScreenReaderAction.NEXT_READING_CONTROL);
      case PREVIOUS_GRANULARITY ->
          performTextAction(imeConnection, ScreenReaderAction.PREVIOUS_READING_CONTROL);
      case PASTE -> performTextAction(imeConnection, ScreenReaderAction.PASTE);
      case CUT -> performTextAction(imeConnection, ScreenReaderAction.CUT);
      case COPY -> performTextAction(imeConnection, ScreenReaderAction.COPY);
      case SUBMIT_TEXT -> performTextAction(imeConnection, callback::submitText);
      case ADD_SPACE_OR_NEXT_ITEM -> {
        if (sandFlyForBrailleIme.isCurrentGranularityTypoCorrection()) {
          if (!typoHandler.nextSuggestion()) {
            BrailleCommonSandFlySpeaker.getInstance()
                .speak(
                    context.getString(
                        typoHandler.isGrammarMistake()
                            ? R.string.no_grammar_suggestion_available_announcement
                            : R.string.no_spelling_suggestion_available_announcement));
          }
        } else {
          callback.getEditBuffer().appendSpace(imeConnection);
          if (fromKeyboard) {
            expandAbbreviation(imeConnection, ' ');
          }
        }
      }
      case ADD_NEWLINE -> {
        if (sandFlyForBrailleIme.isCurrentGranularityTypoCorrection()) {
          result = typoHandler.confirmSuggestion();
          if (!result) {
            feedbackManager.emitFeedback(FeedbackManager.Type.NAVIGATE_OUT_OF_BOUNDS);
          }
        } else {
          callback.getEditBuffer().appendNewline(imeConnection);
          if (fromKeyboard) {
            expandAbbreviation(imeConnection, '\n');
          }
        }
      }
      case DELETE_CHARACTER_OR_PREVIOUS_ITEM -> {
        if (sandFlyForBrailleIme.isCurrentGranularityTypoCorrection()) {
          if (!typoHandler.previousSuggestion()) {
            BrailleCommonSandFlySpeaker.getInstance()
                .speak(
                    context.getString(
                        typoHandler.isGrammarMistake()
                            ? R.string.no_grammar_suggestion_available_announcement
                            : R.string.no_spelling_suggestion_available_announcement));
          }
        } else if (!(expandedLast && undoAbbreviationExpansion(imeConnection))) {
          callback.getEditBuffer().deleteCharacterBackward(imeConnection);
        }
      }
      case DELETE_WORD -> {
        if (sandFlyForBrailleIme.isCurrentGranularityTypoCorrection()) {
          result = typoHandler.undoConfirmSuggestion();
          if (!result) {
            feedbackManager.emitFeedback(FeedbackManager.Type.NAVIGATE_OUT_OF_BOUNDS);
          }
        } else {
          callback.getEditBuffer().deleteWord(imeConnection);
        }
      }
      case MOVE_CURSOR_FORWARD -> {
        if (sandFlyForBrailleIme.shouldUseCharacterGranularity()) {
          moveCursorForward(imeConnection);
        } else {
          performTextAction(
              imeConnection,
              ScreenReaderAction.NAVIGATE_BY_READING_GRANULARITY_OR_ADJUST_READING_CONTROL_FORWARD);
          handler.post(
              () -> {
                if (sandFlyForBrailleIme.isCurrentGranularityTypoCorrection()) {
                  typoHandler.updateTypoTarget();
                }
              });
        }
      }
      case MOVE_CURSOR_BACKWARD -> {
        if (sandFlyForBrailleIme.shouldUseCharacterGranularity()) {
          moveCursorBackward(imeConnection);
        } else {
          performTextAction(
              imeConnection,
              ScreenReaderAction
                  .NAVIGATE_BY_READING_GRANULARITY_OR_ADJUST_READING_CONTROL_BACKWARD);
          handler.post(
              () -> {
                if (sandFlyForBrailleIme.isCurrentGranularityTypoCorrection()) {
                  typoHandler.updateTypoTarget();
                }
              });
        }
      }
      case NEXT_CHARACTER -> {
        moveCursorForward(imeConnection);
      }
      case PREVIOUS_CHARACTER -> {
        moveCursorBackward(imeConnection);
      }
      case NEXT_WORD -> performTextAction(imeConnection, ScreenReaderAction.FOCUS_NEXT_WORD);
      case PREVIOUS_WORD ->
          performTextAction(imeConnection, ScreenReaderAction.FOCUS_PREVIOUS_WORD);
      case NEXT_LINE -> {
        if (!EditBufferUtils.isMultiLineField(imeConnection.editorInfo.inputType)) {
          return false;
        }
        performTextAction(imeConnection, ScreenReaderAction.FOCUS_NEXT_LINE);
      }
      case PREVIOUS_LINE -> {
        if (!EditBufferUtils.isMultiLineField(imeConnection.editorInfo.inputType)) {
          return false;
        }
        performTextAction(imeConnection, ScreenReaderAction.FOCUS_PREVIOUS_LINE);
      }
      case BEGINNING_OF_PAGE ->
          performTextAction(imeConnection, ScreenReaderAction.CURSOR_TO_BEGINNING);
      case END_OF_PAGE -> performTextAction(imeConnection, ScreenReaderAction.CURSOR_TO_END);
      case SELECT_NEXT_CHARACTER ->
          performTextAction(imeConnection, ScreenReaderAction.SELECT_NEXT_CHARACTER);
      case SELECT_PREVIOUS_CHARACTER ->
          performTextAction(imeConnection, ScreenReaderAction.SELECT_PREVIOUS_CHARACTER);
      case SELECT_NEXT_WORD ->
          performTextAction(imeConnection, ScreenReaderAction.SELECT_NEXT_WORD);
      case SELECT_PREVIOUS_WORD ->
          performTextAction(imeConnection, ScreenReaderAction.SELECT_PREVIOUS_WORD);
      case SELECT_NEXT_LINE -> {
        // TODO: As the text selection for line granularity movement does not work, we
        // mask off the action of selecting text by line.
        // performTextAction(imeConnection, ScreenReaderAction.SELECT_NEXT_LINE);
        return false;
      }
      case SELECT_PREVIOUS_LINE -> {
        // TODO: As the text selection for line granularity movement does not work, we
        // mask off the action of selecting text by line.
        // performTextAction(imeConnection, ScreenReaderAction.SELECT_PREVIOUS_LINE);
        return false;
      }
      case SELECT_ALL -> performTextAction(imeConnection, ScreenReaderAction.SELECT_ALL);
      case SELECT_CURRENT_TO_START ->
          performTextAction(imeConnection, ScreenReaderAction.SELECT_CURRENT_TO_START);
      case SELECT_CURRENT_TO_END ->
          performTextAction(imeConnection, ScreenReaderAction.SELECT_CURRENT_TO_END);
      default -> {
        return false;
      }
    }
    return result;
  }

  /** Forgets the autocomplete suggestion moved to, as when another field is edited. */
  public void resetFieldSuggestion() {
    fieldSuggestionCursor.reset();
    forgetWordSuggestions();
    abbreviationExpandedLast = false;
  }

  /**
   * With Expand abbreviations on, puts the text of the abbreviation before {@code ending}, the
   * space or new line just typed, in its place, and says it.
   */
  private void expandAbbreviation(ImeConnection imeConnection, char ending) {
    if (!BrailleUserPreferences.readExpandAbbreviations(context)
        || !callback.isConnectionValid()) {
      return;
    }
    String text =
        sandFlyForBrailleIme.expandAbbreviation(
            imeConnection.inputConnection, imeConnection.editorInfo, ending);
    if (text != null) {
      abbreviationExpandedLast = true;
      BrailleCommonSandFlySpeaker.getInstance().speak(text, AnnounceType.INTERRUPT);
    }
  }

  /**
   * Puts back the abbreviation expanded by the last action, and says so. Returns false where it
   * can't, and the delete goes on as usual.
   */
  private boolean undoAbbreviationExpansion(ImeConnection imeConnection) {
    EditBuffer editBuffer = callback.getEditBuffer();
    if (editBuffer != null && editBuffer.hasHoldings(imeConnection)) {
      return false;
    }
    String said = sandFlyForBrailleIme.undoAbbreviationExpansion(imeConnection.inputConnection);
    if (said == null) {
      return false;
    }
    BrailleCommonSandFlySpeaker.getInstance().speak(said, AnnounceType.INTERRUPT);
    return true;
  }

  /**
   * Moves to the next or previous autocomplete suggestion that the app shows for the field, and
   * reads it; where the app shows none, to the next or previous word suggestion. Returns false when
   * there is none.
   */
  private boolean moveFieldSuggestion(boolean forward) {
    List<String> labels = sandFlyForBrailleIme.getFieldSuggestions();
    if (labels.isEmpty() && BrailleUserPreferences.readWordSuggestions(context)) {
      return moveSuggestion(wordSuggestionCursor, currentWordSuggestions(), forward);
    }
    return moveSuggestion(fieldSuggestionCursor, labels, forward);
  }

  /** Moves {@code cursor} to the next or previous of {@code labels}, and reads it. */
  private boolean moveSuggestion(
      FieldSuggestionCursor cursor, List<String> labels, boolean forward) {
    int index = cursor.move(labels, forward);
    if (index == FieldSuggestionCursor.NONE) {
      speakNoSuggestions();
      return false;
    }
    if (index == FieldSuggestionCursor.END) {
      feedbackManager.emitFeedback(FeedbackManager.Type.NAVIGATE_OUT_OF_BOUNDS);
      BrailleCommonSandFlySpeaker.getInstance().speak(cursor.getCurrent(), AnnounceType.INTERRUPT);
      return false;
    }
    BrailleCommonSandFlySpeaker.getInstance().speak(labels.get(index), AnnounceType.INTERRUPT);
    return true;
  }

  private void speakNoSuggestions() {
    BrailleCommonSandFlySpeaker.getInstance()
        .speak(
            context.getString(R.string.no_field_suggestions_announcement), AnnounceType.INTERRUPT);
  }

  /**
   * The word suggestions for the word before the cursor and the braille held for it, found again
   * only when the text before the cursor changes. Empty where there are none.
   */
  private List<String> currentWordSuggestions() {
    if (!callback.isConnectionValid()) {
      return List.of();
    }
    ImeConnection imeConnection = callback.getImeConnection();
    EditBuffer editBuffer = callback.getEditBuffer();
    String pending = editBuffer == null ? "" : editBuffer.getPendingText(imeConnection);
    if (pending == null) {
      forgetWordSuggestions();
      return List.of();
    }
    CharSequence before =
        imeConnection.inputConnection.getTextBeforeCursor(WORD_SUGGESTIONS_CONTEXT, 0);
    String key = before + "\u0000" + pending;
    if (key.equals(wordSuggestionsKey)) {
      return wordSuggestions;
    }
    wordSuggestionCursor.reset();
    wordSuggestionsKey = key;
    wordSuggestions =
        sandFlyForBrailleIme.getWordSuggestions(
            imeConnection.inputConnection,
            pending,
            imeConnection.editorInfo,
            BrailleUserPreferences.readCurrentActiveInputCodeAndCorrect(context).getLocale(),
            BrailleUserPreferences.readNextWordSuggestions(context));
    return wordSuggestions;
  }

  private void forgetWordSuggestions() {
    wordSuggestionCursor.reset();
    wordSuggestions = List.of();
    wordSuggestionsKey = null;
  }

  /**
   * Types the word suggestion moved to, or the first one, in place of the word typed, after the
   * braille being typed goes into the field. Returns false when there is none.
   */
  private boolean chooseWordSuggestion(ImeConnection imeConnection) {
    List<String> words = currentWordSuggestions();
    int index = wordSuggestionCursor.choice(words);
    if (index == FieldSuggestionCursor.NONE) {
      speakNoSuggestions();
      return false;
    }
    String word = words.get(index);
    forgetWordSuggestions();
    performTextAction(
        imeConnection,
        () -> {
          if (callback.isConnectionValid()
              && sandFlyForBrailleIme.typeWordSuggestion(
                  callback.getImeConnection().inputConnection, word)) {
            BrailleCommonSandFlySpeaker.getInstance().speak(word, AnnounceType.INTERRUPT);
          } else {
            feedbackManager.emitFeedback(FeedbackManager.Type.NAVIGATE_OUT_OF_BOUNDS);
          }
        });
    return true;
  }

  /**
   * Clicks the autocomplete suggestion moved to, or the first one, after the braille being typed
   * goes into the field; where the app shows none, types the word suggestion moved to. Returns
   * false when there is none.
   */
  private boolean chooseFieldSuggestion(ImeConnection imeConnection) {
    List<String> labels = sandFlyForBrailleIme.getFieldSuggestions();
    if (labels.isEmpty() && BrailleUserPreferences.readWordSuggestions(context)) {
      return chooseWordSuggestion(imeConnection);
    }
    int index = fieldSuggestionCursor.choice(labels);
    if (index == FieldSuggestionCursor.NONE) {
      speakNoSuggestions();
      return false;
    }
    String label = labels.get(index);
    fieldSuggestionCursor.reset();
    performTextAction(
        imeConnection,
        () -> {
          if (sandFlyForBrailleIme.chooseFieldSuggestion(index, label)) {
            BrailleCommonSandFlySpeaker.getInstance().speak(label, AnnounceType.INTERRUPT);
          } else {
            feedbackManager.emitFeedback(FeedbackManager.Type.NAVIGATE_OUT_OF_BOUNDS);
          }
        });
    return true;
  }

  /** Returns whether a backward delete would have no text to remove. */
  public boolean isNothingToDelete() {
    if (!callback.isConnectionValid()
        || sandFlyForBrailleIme.isCurrentGranularityTypoCorrection()) {
      return false;
    }
    ImeConnection imeConnection = callback.getImeConnection();
    EditBuffer editBuffer = callback.getEditBuffer();
    if (editBuffer != null
        && editBuffer.getHoldingsInfo(imeConnection).holdings().array().length != 0) {
      return false;
    }
    InputConnection inputConnection = imeConnection.inputConnection;
    return TextUtils.isEmpty(inputConnection.getSelectedText(0))
        && TextUtils.isEmpty(inputConnection.getTextBeforeCursor(1, 0));
  }

  /**
   * Moves the cursor one character forward inside text not yet translated, or in the field when
   * there is none.
   */
  private void moveCursorForward(ImeConnection imeConnection) {
    if (callback.getEditBuffer().moveCursorForward(imeConnection)) {
      BrailleCommonSandFlySpeaker.getInstance().playInsertionPointMovedSound();
    } else {
      performTextAction(imeConnection, ScreenReaderAction.FOCUS_NEXT_CHARACTER);
    }
  }

  /**
   * Moves the cursor one character back inside text not yet translated, or in the field when there
   * is none.
   */
  private void moveCursorBackward(ImeConnection imeConnection) {
    if (callback.getEditBuffer().moveCursorBackward(imeConnection)) {
      BrailleCommonSandFlySpeaker.getInstance().playInsertionPointMovedSound();
    } else {
      performTextAction(imeConnection, ScreenReaderAction.FOCUS_PREVIOUS_CHARACTER);
    }
  }

  private void performTextAction(
      ImeConnection imeConnection, ScreenReaderAction screenReaderAction) {
    performTextAction(imeConnection, () -> sandFlyForBrailleIme.performAction(screenReaderAction));
  }

  private void performTextAction(ImeConnection imeConnection, Runnable runnable) {
    EditBuffer editBuffer = callback.getEditBuffer();
    // Also a word whose text is shown as composing text, which is otherwise left where it is and
    // replaced there by the next cells, wherever the cursor is moved.
    if (editBuffer != null && editBuffer.hasHoldings(imeConnection)) {
      editBuffer.commit(imeConnection);
      handler.post(runnable);
    } else {
      runnable.run();
    }
  }

  @VisibleForTesting
  public TypoHandler testing_getTypoHandler() {
    return typoHandler;
  }
}
