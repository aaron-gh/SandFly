/*
 * Copyright 2023 Google Inc.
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

package io.github.aaron_gh.sandfly.brailleime;

import android.content.Context;
import androidx.annotation.Nullable;
import io.github.aaron_gh.sandfly.braille.common.BrailleCommonSandFlySpeaker;
import io.github.aaron_gh.sandfly.braille.common.BrailleImeAction;
import io.github.aaron_gh.sandfly.braille.common.BrailleUserPreferences;
import io.github.aaron_gh.sandfly.braille.common.SandFlySpeaker;
import io.github.aaron_gh.sandfly.braille.common.translate.BrailleTranslateUtils;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleCharacter;
import io.github.aaron_gh.sandfly.brailleime.BrailleImeVibrator.VibrationType;
import io.github.aaron_gh.sandfly.brailleime.analytics.BrailleImeAnalytics;
import io.github.aaron_gh.sandfly.brailleime.input.DotHoldSwipe;
import io.github.aaron_gh.sandfly.brailleime.input.DotStartSwipe;
import io.github.aaron_gh.sandfly.brailleime.input.Gesture;
import io.github.aaron_gh.sandfly.brailleime.input.Swipe;
import com.google.common.annotations.VisibleForTesting;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.util.List;
import java.util.Optional;

/** Controller to handle incoming gestures to BrailleIme. */
public class BrailleImeGestureController {
  private static final String TAG = "BrailleImeGestureController";
  private final Context context;
  private final BrailleImeActor brailleImeActor;
  private BrailleImeAnalytics brailleImeAnalytics;

  /**
   * The cell being built with Build cells one dot at a time on: each tap adds its dots, or takes
   * away dots already in it; the space gesture types it, the delete gesture clears it, and other
   * gestures type it before they act.
   */
  private BrailleCharacter pendingCell = BrailleCharacter.EMPTY_CELL;

  /** Runs the SandFly command given to a gesture. */
  public interface CommandRunner {
    /** Runs the command saved as {@code value}; returns whether it ran. */
    boolean runCommand(String value);
  }

  @Nullable private CommandRunner commandRunner;

  public BrailleImeGestureController(Context context, BrailleImeActor brailleImeActor) {
    this.context = context;
    this.brailleImeActor = brailleImeActor;
    brailleImeAnalytics = BrailleImeAnalytics.getInstance(context);
  }

  /** Sets what runs the SandFly commands given to gestures; without one, they run nothing. */
  public void setCommandRunner(@Nullable CommandRunner commandRunner) {
    this.commandRunner = commandRunner;
  }

  /** Receives gesture swipe to perform action. */
  @CanIgnoreReturnValue
  public boolean performSwipeAction(Swipe swipe) {
    return performAction(swipe);
  }

  /** Receives gesture dot hold and swipe to perform action. */
  @CanIgnoreReturnValue
  public boolean performDotHoldAndSwipeAction(DotHoldSwipe dotHoldSwipe) {
    return performAction(dotHoldSwipe);
  }

  /** Receives a one-finger swipe that started on a dot to perform its action. */
  @CanIgnoreReturnValue
  public boolean performDotStartSwipeAction(DotStartSwipe dotStartSwipe) {
    return performAction(dotStartSwipe);
  }

  /**
   * Whether {@code gesture} has a braille keyboard action, or a SandFly command that can run here,
   * among the gestures in use.
   */
  public boolean hasAction(Gesture gesture) {
    boolean oneHanded = BrailleUserPreferences.readOneHandedGestures(context);
    if (commandRunner == null
        && BrailleImeGestureAction.getCommand(context, gesture, oneHanded) != null) {
      // A gesture given a command has no keyboard action, and the command can't run.
      return false;
    }
    return BrailleImeGestureAction.hasAction(context, gesture, oneHanded);
  }

  /** Receives gesture hold to perform action. */
  @CanIgnoreReturnValue
  public boolean performDotHoldAction(int pointersHeldCount) {
    if (pointersHeldCount == 1 || pointersHeldCount == 2 || pointersHeldCount == 3) {
      BrailleImeVibrator.getInstance(context).vibrate(VibrationType.HOLD);
      return true;
    }
    return false;
  }

  public String performTyping(BrailleCharacter brailleChar) {
    if (BrailleUserPreferences.readBuildsCells(context)) {
      pendingCell = new BrailleCharacter((byte) (pendingCell.toByte() ^ brailleChar.toByte()));
      BrailleImeVibrator.getInstance(context).vibrate(VibrationType.BRAILLE_COMMISSION);
      String dots =
          pendingCell.isEmpty()
              ? context.getString(R.string.braille_cell_no_dots)
              : BrailleTranslateUtils.getDotsText(context.getResources(), pendingCell);
      BrailleCommonSandFlySpeaker.getInstance().speak(dots, SandFlySpeaker.AnnounceType.INTERRUPT);
      return null;
    }
    return typeCell(brailleChar);
  }

  /** Forgets the cell being built, as the keyboard closes or the field changes. */
  public void resetCell() {
    pendingCell = BrailleCharacter.EMPTY_CELL;
  }

  private String typeCell(BrailleCharacter brailleChar) {
    String result =
        brailleImeActor.performTyping(
            brailleChar,
            () -> {
              BrailleImeVibrator.getInstance(context).vibrate(VibrationType.BRAILLE_COMMISSION);
              BrailleImeTypingSounds.play(context, BrailleImeTypingSounds.Key.CHARACTER);
            });
    brailleImeAnalytics.logTotalBrailleCharCount(1);
    return result;
  }

  private boolean performAction(Gesture gesture) {
    // With a slate layout or cells built one dot at a time, one hand is on the screen.
    boolean oneHanded = BrailleUserPreferences.readOneHandedGestures(context);
    String command = BrailleImeGestureAction.getCommand(context, gesture, oneHanded);
    if (command != null && commandRunner != null) {
      // The cell being built is typed first, as before other actions.
      if (!pendingCell.isEmpty()) {
        BrailleCharacter cell = pendingCell;
        pendingCell = BrailleCharacter.EMPTY_CELL;
        typeCell(cell);
      }
      BrailleImeVibrator.getInstance(context).vibrate(VibrationType.OTHER_GESTURES);
      return commandRunner.runCommand(command);
    }
    List<BrailleImeAction> currentActions =
        BrailleImeGestureAction.getAction(context, gesture, oneHanded);
    List<BrailleImeAction> defaultActions =
        BrailleImeGestureAction.getDefaultAction(gesture, oneHanded);
    // Use the root one.
    Optional<BrailleImeAction> optionalBrailleImeAction =
        currentActions.stream().filter(action -> action.equals(action.getRootAction())).findFirst();
    if (optionalBrailleImeAction.isEmpty()) {
      BrailleImeLog.d(TAG, "No BrailleImeAction");
      return false;
    }
    BrailleImeAction action = optionalBrailleImeAction.get();
    if (!pendingCell.isEmpty()) {
      BrailleCharacter cell = pendingCell;
      pendingCell = BrailleCharacter.EMPTY_CELL;
      if (action == BrailleImeAction.DELETE_CHARACTER_OR_PREVIOUS_ITEM) {
        BrailleImeVibrator.getInstance(context).vibrate(VibrationType.DELETE);
        BrailleCommonSandFlySpeaker.getInstance()
            .speak(
                context.getString(R.string.braille_cell_no_dots),
                SandFlySpeaker.AnnounceType.INTERRUPT);
        return true;
      }
      typeCell(cell);
      if (action == BrailleImeAction.ADD_SPACE_OR_NEXT_ITEM) {
        return true;
      }
    }
    // Checked before the action runs, because the action changes the text.
    boolean nothingToDelete =
        (action == BrailleImeAction.DELETE_CHARACTER_OR_PREVIOUS_ITEM
                || action == BrailleImeAction.DELETE_WORD)
            && brailleImeActor.isNothingToDelete();
    boolean result = brailleImeActor.performKeyboardAction(action);
    performFeedback(action, nothingToDelete);
    performLogging(action, currentActions.equals(defaultActions));
    return result;
  }

  private void performFeedback(BrailleImeAction action, boolean nothingToDelete) {
    playTypingSound(action, nothingToDelete);
    if (nothingToDelete) {
      BrailleImeVibrator.getInstance(context).vibrate(VibrationType.NOTHING_TO_DELETE);
      return;
    }
    switch (action) {
      case HIDE_KEYBOARD,
          SWITCH_KEYBOARD,
          HELP_AND_OTHER_ACTIONS,
          SUBMIT_TEXT,
          TOGGLE_ORIENTATION_LOCK,
          NEXT_BRAILLE_TABLE,
          EMOJI_SEARCH,
          NEXT_BRAILLE_MODE,
          DICTATE,
          CHOOSE_FIELD_SUGGESTION ->
          BrailleImeVibrator.getInstance(context).vibrate(VibrationType.OTHER_GESTURES);
      case NEXT_GRANULARITY,
          PREVIOUS_GRANULARITY,
          ADD_SPACE_OR_NEXT_ITEM,
          MOVE_CURSOR_FORWARD,
          MOVE_CURSOR_BACKWARD,
          PREVIOUS_FIELD_SUGGESTION,
          NEXT_FIELD_SUGGESTION ->
          BrailleImeVibrator.getInstance(context)
              .vibrate(VibrationType.SPACE_OR_MOVE_CURSOR_OR_GRANULARITY);
      case DELETE_CHARACTER_OR_PREVIOUS_ITEM ->
          BrailleImeVibrator.getInstance(context).vibrate(VibrationType.DELETE);
      case ADD_NEWLINE, DELETE_WORD ->
          BrailleImeVibrator.getInstance(context).vibrate(VibrationType.NEWLINE_OR_DELETE_WORD);
      default -> {
        // do nothing.
      }
    }
  }

  private void playTypingSound(BrailleImeAction action, boolean nothingToDelete) {
    if (nothingToDelete) {
      return;
    }
    switch (action) {
      case ADD_SPACE_OR_NEXT_ITEM ->
          BrailleImeTypingSounds.play(context, BrailleImeTypingSounds.Key.SPACE);
      case DELETE_CHARACTER_OR_PREVIOUS_ITEM, DELETE_WORD ->
          BrailleImeTypingSounds.play(context, BrailleImeTypingSounds.Key.DELETE);
      case ADD_NEWLINE -> BrailleImeTypingSounds.play(context, BrailleImeTypingSounds.Key.NEW_LINE);
      default -> {
        // Other actions have no typing sound.
      }
    }
  }

  /**
   * Logs the gesture action.
   *
   * @param action the gesture action.
   * @param customized whether the gesture action is customized.
   */
  private void performLogging(BrailleImeAction action, boolean customized) {
    switch (action) {
      case HIDE_KEYBOARD -> {
        brailleImeAnalytics.logGestureActionCloseKeyboard();
        brailleImeAnalytics.sendAllLogs();
      }
      case SWITCH_KEYBOARD -> brailleImeAnalytics.logGestureActionSwitchKeyboard();
      case NEXT_GRANULARITY ->
          brailleImeAnalytics.logGestureActionSwitchToNextEditingGranularity(customized);
      case PREVIOUS_GRANULARITY ->
          brailleImeAnalytics.logGestureActionSwitchToPreviousEditingGranularity(customized);
      case PASTE -> brailleImeAnalytics.logGestureActionPaste(customized);
      case CUT -> brailleImeAnalytics.logGestureActionCut(customized);
      case COPY -> brailleImeAnalytics.logGestureActionCopy(customized);
      case SUBMIT_TEXT -> {
        brailleImeAnalytics.logGestureActionSubmitText(customized);
        brailleImeAnalytics.collectSessionEvents();
      }
      case ADD_SPACE_OR_NEXT_ITEM -> brailleImeAnalytics.logGestureActionKeySpace(customized);
      case ADD_NEWLINE -> brailleImeAnalytics.logGestureActionKeyNewline(customized);
      case DELETE_CHARACTER_OR_PREVIOUS_ITEM ->
          brailleImeAnalytics.logGestureActionKeyDeleteCharacter(customized);
      case DELETE_WORD -> brailleImeAnalytics.logGestureActionKeyDeleteWord(customized);
      case MOVE_CURSOR_FORWARD -> brailleImeAnalytics.logGestureActionMoveCursorForward(customized);
      case MOVE_CURSOR_BACKWARD ->
          brailleImeAnalytics.logGestureActionMoveCursorBackward(customized);
      case NEXT_CHARACTER ->
          brailleImeAnalytics.logGestureActionMoveCursorForwardByCharacter(customized);
      case PREVIOUS_CHARACTER ->
          brailleImeAnalytics.logGestureActionMoveCursorBackwardByCharacter(customized);
      case NEXT_WORD -> brailleImeAnalytics.logGestureActionMoveCursorForwardByWord(customized);
      case PREVIOUS_WORD ->
          brailleImeAnalytics.logGestureActionMoveCursorBackwardByWord(customized);
      case NEXT_LINE -> brailleImeAnalytics.logGestureActionMoveCursorForwardByLine(customized);
      case PREVIOUS_LINE ->
          brailleImeAnalytics.logGestureActionMoveCursorBackwardByLine(customized);
      case BEGINNING_OF_PAGE ->
          brailleImeAnalytics.logGestureActionMoveCursorToBeginning(customized);
      case END_OF_PAGE -> brailleImeAnalytics.logGestureActionMoveCursorToEnd(customized);
      case SELECT_NEXT_CHARACTER ->
          brailleImeAnalytics.logGestureActionSelectNextCharacter(customized);
      case SELECT_PREVIOUS_CHARACTER ->
          brailleImeAnalytics.logGestureActionSelectPreviousCharacter(customized);
      case SELECT_NEXT_WORD -> brailleImeAnalytics.logGestureActionSelectNextWord(customized);
      case SELECT_PREVIOUS_WORD ->
          brailleImeAnalytics.logGestureActionSelectPreviousWord(customized);
      case SELECT_NEXT_LINE -> {
        // TODO: As the text selection for line granularity movement does not work, we
        // mask off the action of selecting text by line.
        // brailleImeAnalytics.logGestureActionSelectNextLine();
      }
      case SELECT_PREVIOUS_LINE -> {
        // TODO: As the text selection for line granularity movement does not work, we
        // mask off the action of selecting text by line.
        // brailleImeAnalytics.logGestureActionSelectPreviousLine();
      }
      case SELECT_ALL -> brailleImeAnalytics.logGestureActionSelectAllText(customized);
      case SELECT_CURRENT_TO_START ->
          brailleImeAnalytics.logGestureActionSelectCursorToStart(customized);
      case SELECT_CURRENT_TO_END ->
          brailleImeAnalytics.logGestureActionSelectCursorToEnd(customized);
      default -> {
        // do nothing.
      }
    }
  }

  @VisibleForTesting
  public void testing_setBrailleImeAnalytics(BrailleImeAnalytics brailleImeAnalytics) {
    this.brailleImeAnalytics = brailleImeAnalytics;
  }
}
