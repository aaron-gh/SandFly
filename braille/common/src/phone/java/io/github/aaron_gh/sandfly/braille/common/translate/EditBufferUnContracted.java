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

package io.github.aaron_gh.sandfly.braille.common.translate;

import static io.github.aaron_gh.sandfly.braille.common.translate.BrailleTranslateUtils.DOT6;
import static io.github.aaron_gh.sandfly.braille.common.translate.BrailleTranslateUtils.DOTS3456;
import static io.github.aaron_gh.sandfly.braille.common.translate.EditBufferUtils.NO_CURSOR;

import android.content.Context;
import android.content.res.Resources;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.inputmethod.InputConnection;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import io.github.aaron_gh.sandfly.braille.common.BrailleCommonUtils;
import io.github.aaron_gh.sandfly.braille.common.ImeConnection;
import io.github.aaron_gh.sandfly.braille.common.R;
import io.github.aaron_gh.sandfly.braille.common.SandFlySpeaker;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleCharacter;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleDisplayForBrailleIme.ResultForDisplay.HoldingsInfo;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleWord;
import io.github.aaron_gh.sandfly.braille.translate.BrailleTranslator;
import io.github.aaron_gh.sandfly.utils.input.HiddenFieldEcho;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.nio.ByteBuffer;
import java.util.Locale;
import java.util.Optional;

/**
 * A common {@link EditBuffer}.
 *
 * <p>A list of 'holdings' characters is kept, which corresponds closely to the Editor's 'composing
 * text', but holds {@link BrailleCharacter} instead of print, and can hold non-printable braille
 * such as UEB's capitalization prefix, depending on what input the user has provided.
 *
 * <p>Here is an example sequence of the holdings list and operations that modify it:
 *
 * <ul>
 *   <li>[]
 *   <li>appendBraille(6)
 *   <li>[6]
 *   <li>appendBraille(1245)
 *   <li>[6, 1245]
 *   <li>appendBraille(136)
 *   <li>[6, 1245, 136]
 *   <li>deleteCharacter
 *   <li>[6, 1245]
 *   <li>appendBraille(135)
 *   <li>[6, 1245, 135]
 *   <li>appendSpace()
 *   <li>[]
 *   <li>Send "Go " to Editor via InputConnection.
 * </ul>
 */
public class EditBufferUnContracted implements EditBuffer {

  private static final String TAG = "EditBufferCommon";
  private static final int DELETE_WORD_MAX = 50;
  private static final int TYPED_INTO_FIELD_THAT_HIDES_TEXT_MAX = 100;
  private final SandFlySpeaker sandFly;
  private final BrailleTranslator translator;
  private final Context context;
  protected final BrailleWord holdings = new BrailleWord();
  protected int lastCommitIndexOfHoldings = NO_CURSOR;
  /** Whether the word in holdings starts a sentence and so gets a capital first letter. */
  /** The language to capitalize the holdings in, at the start of a sentence; null for none. */
  @Nullable private Locale capitalizeHoldings;
  private boolean numberSignAddedAutomatically;
  private final StringBuilder typedIntoFieldThatHidesText = new StringBuilder();

  protected EditBufferUnContracted(
      Context context, BrailleTranslator ueb1Translator, SandFlySpeaker sandFly) {
    this.context = context;
    this.translator = ueb1Translator;
    this.sandFly = sandFly;
  }

  @CanIgnoreReturnValue
  @Override
  public String appendBraille(ImeConnection imeConnection, BrailleCharacter brailleCharacter) {
    String result = "";
    if (holdings.isEmpty()) {
      capitalizeHoldings = SentenceCapitalization.capitalizationLocale(context, imeConnection);
      startWordInNumbersInNumberField(imeConnection, brailleCharacter);
    }
    String previousTranslation =
        SentenceCapitalization.apply(capitalizeHoldings, translator.translateToPrint(holdings));
    holdings.append(brailleCharacter);
    String currentTranslation =
        SentenceCapitalization.apply(capitalizeHoldings, translator.translateToPrint(holdings));
    // The cell can also change the text of the cells before it, such as a custom character whose
    // first cell is a character on its own: that text is replaced.
    int unchanged = commonPrefixLength(previousTranslation, currentTranslation);
    result = currentTranslation.substring(unchanged);

    // Use setComposingText() to send user input braille character in text but not password fields;
    // Otherwise use commitText().
    if (!currentTranslation.equals(previousTranslation)) {
      if (BrailleCommonUtils.isTextField(imeConnection.editorInfo)
          && !BrailleCommonUtils.isPasswordField(imeConnection.editorInfo)) {
        // Said before the field gets it, sooner than the echo of the app's report of the change.
        boolean sayResult =
            imeConnection.announceType != ImeConnection.AnnounceType.SILENCE
                && BrailleTranslateUtils.isPronounceable(result);
        if (unchanged == previousTranslation.length()) {
          if (sayResult) {
            sandFly.speakTyped(result);
          }
        } else {
          // The translation changed text typed before, such as a halant that moves after the
          // consonant typed after it: the text from the change on is said as typed, and the app's
          // report of the replacement isn't said as a replacement.
          sandFly.speakTypedReplacement(
              previousTranslation, currentTranslation, sayResult ? result : "");
        }
        imeConnection.inputConnection.setComposingText(currentTranslation, 1);
      } else {
        int replaced = previousTranslation.length() - unchanged;
        if (replaced > 0) {
          imeConnection.inputConnection.deleteSurroundingText(replaced, 0);
        }
        if (!result.isEmpty()) {
          imeConnection.inputConnection.commitText(result, 1);
          speakIfFieldHidesTypedText(imeConnection, result);
        }
      }
      lastCommitIndexOfHoldings = holdings.size();
    }

    if (TextUtils.isEmpty(result) || !BrailleTranslateUtils.isPronounceable(result)) {
      String textToSpeak =
          getAppendBrailleTextToSpeak(context.getResources(), brailleCharacter).orElse(null);
      if (TextUtils.isEmpty(textToSpeak)) {
        textToSpeak = BrailleTranslateUtils.getDotsText(context.getResources(), brailleCharacter);
      }
      if (EditBufferUtils.shouldEmitPerCharacterFeedback(imeConnection)) {
        sandFly.speak(textToSpeak, SandFlySpeaker.AnnounceType.INTERRUPT);
      }
      result = textToSpeak;
    }
    return result;
  }

  /** The length of the text that [a] and [b] start with, not splitting a surrogate pair. */
  @VisibleForTesting
  static int commonPrefixLength(String a, String b) {
    int length = 0;
    int max = Math.min(a.length(), b.length());
    while (length < max && a.charAt(length) == b.charAt(length)) {
      length++;
    }
    if (length > 0 && length < max && Character.isHighSurrogate(a.charAt(length - 1))) {
      length--;
    }
    return length;
  }

  private void startWordInNumbersInNumberField(
      ImeConnection imeConnection, BrailleCharacter firstCharacter) {
    BrailleCharacter numberSign = getNumeric();
    numberSignAddedAutomatically =
        numberSign != null
            && isNumberField(imeConnection)
            && numberSignMakesDigit(translator, numberSign, firstCharacter);
    if (numberSignAddedAutomatically) {
      holdings.append(numberSign);
    }
  }

  /**
   * Whether {@code numberSign} before {@code cell} makes it a digit that the cell alone is not.
   * False for the number sign itself, for cells that are no digit after it, such as a minus sign or
   * a decimal point, and for tables whose digits need no number sign.
   */
  @VisibleForTesting
  static boolean numberSignMakesDigit(
      BrailleTranslator translator, BrailleCharacter numberSign, BrailleCharacter cell) {
    if (cell.equals(numberSign)) {
      return false;
    }
    String sign = translator.translateToPrint(new BrailleWord(numberSign));
    String signAndCell = translator.translateToPrint(new BrailleWord(numberSign, cell));
    if (sign == null || signAndCell == null || !signAndCell.startsWith(sign)) {
      return false;
    }
    String digit = signAndCell.substring(sign.length());
    return digit.length() == 1
        && Character.isDigit(digit.charAt(0))
        && !digit.equals(translator.translateToPrint(new BrailleWord(cell)));
  }

  private static boolean isNumberField(ImeConnection imeConnection) {
    return imeConnection.editorInfo != null
        && !BrailleCommonUtils.isTextField(imeConnection.editorInfo);
  }

  private static boolean isSpokenNumberField(ImeConnection imeConnection) {
    return isNumberField(imeConnection)
        && !BrailleCommonUtils.isPasswordField(imeConnection.editorInfo);
  }

  private void speakIfFieldHidesTypedText(ImeConnection imeConnection, String committed) {
    if (!fieldHidesText(imeConnection)) {
      typedIntoFieldThatHidesText.setLength(0);
      return;
    }
    typedIntoFieldThatHidesText.append(committed);
    int excess = typedIntoFieldThatHidesText.length() - TYPED_INTO_FIELD_THAT_HIDES_TEXT_MAX;
    if (excess > 0) {
      typedIntoFieldThatHidesText.delete(0, excess);
    }
    // SILENCE when character echo is off in the keyboard echo settings.
    if (imeConnection.announceType != ImeConnection.AnnounceType.SILENCE) {
      sandFly.speak(committed, SandFlySpeaker.AnnounceType.INTERRUPT);
    }
  }

  /** Provides (optionally) an audial announcement for a just-appended {@code brailleCharacter}. */
  protected Optional<String> getAppendBrailleTextToSpeak(
      Resources resources, BrailleCharacter brailleCharacter) {
    if (brailleCharacter.equals(getNumeric())) {
      return Optional.of(resources.getString(R.string.number_announcement));
    } else if (brailleCharacter.equals(getCapitalize())) {
      return Optional.of(resources.getString(R.string.capitalize_announcement));
    }
    return Optional.empty();
  }

  @Override
  public void appendSpace(ImeConnection imeConnection) {
    commit(imeConnection);
    imeConnection.inputConnection.commitText(" ", 1);
  }

  @Override
  public void appendNewline(ImeConnection imeConnection) {
    if (EditBufferUtils.isMultiLineField(imeConnection.editorInfo.inputType)) {
      commit(imeConnection);
      imeConnection.inputConnection.commitText("\n", 1);
    } else {
      EditBufferUtils.speak(context, sandFly, context.getString(R.string.new_line_not_supported));
    }
  }

  @Override
  public void deleteCharacterBackward(ImeConnection imeConnection) {
    if (typedIntoFieldThatHidesText.length() == 0
        && deletionReachesField()
        && fieldHidesText(imeConnection)) {
      speakDeletedCharacterFromFieldDescription(imeConnection.editorInfo.packageName);
    }
    deleteCharacter(imeConnection.inputConnection, KeyEvent.KEYCODE_DEL);
  }

  private boolean deletionReachesField() {
    return holdings.isEmpty() || (numberSignAddedAutomatically && holdings.size() == 1);
  }

  private static boolean fieldHidesText(ImeConnection imeConnection) {
    if (!isSpokenNumberField(imeConnection)) {
      return false;
    }
    InputConnection field = imeConnection.inputConnection;
    return TextUtils.isEmpty(field.getTextBeforeCursor(1, 0))
        && TextUtils.isEmpty(field.getTextAfterCursor(1, 0));
  }

  private void speakDeletedCharacterFromFieldDescription(String fieldPackage) {
    HiddenFieldEcho.expect(
        fieldPackage,
        new HiddenFieldEcho.Listener() {
          @Override
          public void onDeleted(String deleted) {
            EditBufferUtils.speakDelete(context, sandFly, deleted);
          }

          @Override
          public void onChanged(CharSequence now) {
            sandFly.speak(now, SandFlySpeaker.AnnounceType.INTERRUPT);
          }
        });
  }

  @Override
  public void deleteCharacterForward(ImeConnection imeConnection) {
    deleteCharacter(imeConnection.inputConnection, KeyEvent.KEYCODE_FORWARD_DEL);
  }

  @Override
  public void deleteWord(ImeConnection imeConnection) {
    // Delete all terminal prefixes from holdings, if any.
    while (holdingsEndsWithPrefix()) {
      holdings.remove(holdings.size() - 1);
    }
    // If there is any holdings left, clear it out; otherwise delete at the Editor level.
    if (holdings.size() > 0) {
      holdings.clear();
      numberSignAddedAutomatically = false;
      lastCommitIndexOfHoldings = NO_CURSOR;
      imeConnection.inputConnection.setComposingText("", 0);
    } else {
      CharSequence hunkBeforeCursor =
          imeConnection.inputConnection.getTextBeforeCursor(DELETE_WORD_MAX, 0);
      int charactersToDeleteCount =
          BrailleCommonUtils.getLastWordLengthForDeletion(hunkBeforeCursor);
      if (charactersToDeleteCount > 0) {
        imeConnection.inputConnection.deleteSurroundingText(charactersToDeleteCount, 0);
      }
    }
  }

  @CanIgnoreReturnValue
  @Override
  public boolean moveCursorForward(ImeConnection imeConnection) {
    commit(imeConnection);
    return false;
  }

  @CanIgnoreReturnValue
  @Override
  public boolean moveCursorBackward(ImeConnection imeConnection) {
    commit(imeConnection);
    return false;
  }

  @CanIgnoreReturnValue
  @Override
  public boolean moveTextFieldCursor(ImeConnection imeConnection, int index) {
    commit(imeConnection);
    if (0 <= index
        && index <= EditBufferUtils.getTextFieldText(imeConnection.inputConnection).length()) {
      return imeConnection.inputConnection.setSelection(index, index);
    }
    return false;
  }

  @Override
  public HoldingsInfo getHoldingsInfo(ImeConnection imeConnection) {
    BrailleWord unCommit = new BrailleWord();
    if (!holdings.isEmpty()) {
      // If user enter 4-4-4-4-1 then 6, unCommit is 6.
      unCommit =
          holdings.subword(
              lastCommitIndexOfHoldings == NO_CURSOR ? 0 : lastCommitIndexOfHoldings,
              holdings.size());
    }
    return HoldingsInfo.create(
        ByteBuffer.wrap(unCommit.toByteArray()), unCommit.isEmpty() ? NO_CURSOR : unCommit.size());
  }

  @Override
  public void commit(ImeConnection imeConnection) {
    clearHoldingsAndFinishComposing(imeConnection.inputConnection);
  }

  @Override
  public boolean hasHoldings(ImeConnection imeConnection) {
    return !holdings.isEmpty();
  }

  /**
   * Finishes the word being typed when the cursor leaves its composing text, such as after a
   * cursor movement by a gesture, so that the next cells start a word at the cursor and the word's
   * text stays where it is.
   */
  @Override
  public void onSelectionUpdated(
      ImeConnection imeConnection,
      int newSelStart,
      int newSelEnd,
      int candidatesStart,
      int candidatesEnd) {
    if (holdings.isEmpty() || candidatesStart < 0 || candidatesEnd < candidatesStart) {
      return;
    }
    if (newSelStart != newSelEnd
        || !isCursorOfComposingText(newSelEnd, candidatesStart, candidatesEnd)) {
      commit(imeConnection);
    }
  }

  /**
   * Whether [cursor] is where this buffer leaves the cursor after setting the composing text from
   * [candidatesStart] to [candidatesEnd]: at its end.
   */
  protected boolean isCursorOfComposingText(int cursor, int candidatesStart, int candidatesEnd) {
    return cursor == candidatesEnd;
  }

  @Override
  public String toString() {
    return holdings.toString();
  }

  /** Gets capitalize indicator braille character. */
  protected BrailleCharacter getCapitalize() {
    return DOT6;
  }

  /** Gets numeric indicator braille character. */
  protected BrailleCharacter getNumeric() {
    return DOTS3456;
  }

  private void clearHoldingsAndFinishComposing(InputConnection inputConnection) {
    holdings.clear();
    numberSignAddedAutomatically = false;
    lastCommitIndexOfHoldings = NO_CURSOR;
    inputConnection.finishComposingText();
  }

  private boolean holdingsEndsWithPrefix() {
    return !holdings.isEmpty()
        && translator
            .translateToPrint(holdings)
            .equals(translator.translateToPrint(holdings.subword(0, holdings.size() - 1)));
  }

  private void deleteCharacter(InputConnection inputConnection, int keyCode) {
    dropAutomaticNumberSignWithLastDigit();
    // Delete a single terminal prefix from holdings, if any. In that case, stop.
    if (holdingsEndsWithPrefix()) {
      BrailleCharacter brailleCharacter = holdings.remove(holdings.size() - 1);
      String textToSpeak =
          getAppendBrailleTextToSpeak(context.getResources(), brailleCharacter).orElse(null);
      if (TextUtils.isEmpty(textToSpeak)) {
        textToSpeak = BrailleTranslateUtils.getDotsText(context.getResources(), brailleCharacter);
      }
      EditBufferUtils.speakDelete(context, sandFly, textToSpeak);
    } else {
      // Otherwise, remove the terminal root, and forward a deletion press to the Editor.
      if (!holdings.isEmpty()) {
        holdings.remove(holdings.size() - 1);
      }
      BrailleCommonUtils.performKeyAction(inputConnection, keyCode);
      if (keyCode == KeyEvent.KEYCODE_DEL) {
        speakLastCharacterTypedIntoFieldThatHidesText();
      }
    }
    lastCommitIndexOfHoldings = holdings.size();
  }

  private void dropAutomaticNumberSignWithLastDigit() {
    if (numberSignAddedAutomatically && holdings.size() <= 1) {
      holdings.clear();
      numberSignAddedAutomatically = false;
    }
  }

  private void speakLastCharacterTypedIntoFieldThatHidesText() {
    int length = typedIntoFieldThatHidesText.length();
    if (length == 0) {
      return;
    }
    String deleted = typedIntoFieldThatHidesText.substring(length - 1);
    typedIntoFieldThatHidesText.setLength(length - 1);
    EditBufferUtils.speakDelete(context, sandFly, deleted);
  }

  /**
   * For testing, returns true if the holdings matches the given list of {@link BrailleCharacter}.
   */
  @VisibleForTesting
  boolean testing_holdingsMatches(BrailleWord expectedHoldings) {
    return holdings.equals(expectedHoldings);
  }
}
