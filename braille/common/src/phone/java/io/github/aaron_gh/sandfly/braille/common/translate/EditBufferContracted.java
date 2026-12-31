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

package io.github.aaron_gh.sandfly.braille.common.translate;

import static io.github.aaron_gh.sandfly.braille.common.ImeConnection.AnnounceType.NORMAL;
import static io.github.aaron_gh.sandfly.braille.common.translate.BrailleTranslateUtils.PASSWORD_BULLET;
import static io.github.aaron_gh.sandfly.braille.common.translate.EditBufferUtils.NO_CURSOR;
import static com.google.common.base.Strings.nullToEmpty;

import android.content.Context;
import android.content.res.Resources;
import android.text.TextUtils;
import android.view.KeyEvent;
import androidx.annotation.Nullable;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;
import io.github.aaron_gh.sandfly.braille.common.BrailleCommonUtils;
import io.github.aaron_gh.sandfly.braille.common.ImeConnection;
import io.github.aaron_gh.sandfly.braille.common.R;
import io.github.aaron_gh.sandfly.braille.common.SandFlySpeaker;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleCharacter;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleDisplayForBrailleIme.ResultForDisplay.HoldingsInfo;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleWord;
import io.github.aaron_gh.sandfly.braille.translate.BrailleTranslator;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableList;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Basement abstraction class for contracted braille languages. */
public abstract class EditBufferContracted implements EditBuffer {
  private static final String TAG = "EditBufferCommonContracted";
  private static final String DELIMITER = ",";
  private static final String NEW_LINE = "\n";
  private static final int DELETE_WORD_MAX = 50;
  private static final int WORD_CONTEXT_MAX = 50;
  private final Context context;
  protected final BrailleTranslator translator;
  private final BrailleWord holdings = new BrailleWord();
  private final SandFlySpeaker sandFly;
  /**
   * Mapping for initial braille characters. Defines the single braille character translation
   * without any context or relationship with other braille characters.
   */
  private final Map<String, String> initialCharacterTranslationMap = new HashMap<>();
  /**
   * Mapping for non-initial braille characters. Defines the single braille character translation
   * that place not at the word's beginning.
   */
  private final Map<String, String> nonInitialCharacterTranslationMap = new HashMap<>();

  private int holdingPosition = NO_CURSOR;

  /**
   * The letters and digits right before the cursor when the first cell of the holdings was typed.
   * When not empty, the holdings continue that word, so their first cell isn't read as the start
   * of a word.
   */
  private String wordBeforeHoldings = "";

  public EditBufferContracted(
      Context context, BrailleTranslator translator, SandFlySpeaker sandFly) {
    this.context = context;
    this.translator = translator;
    this.sandFly = sandFly;
    fillTranslatorMaps(initialCharacterTranslationMap, nonInitialCharacterTranslationMap);
  }

  @Override
  public String appendBraille(ImeConnection imeConnection, BrailleCharacter brailleCharacter) {
    if (brailleCharacter.equals(BrailleCharacter.EMPTY_CELL)) {
      appendSpace(imeConnection);
      return " ";
    }
    if (holdings.isEmpty()) {
      wordBeforeHoldings =
          adjoiningWordContext(
              imeConnection.inputConnection.getTextBeforeCursor(WORD_CONTEXT_MAX, 0), true);
    }
    updateHoldingsPosition(brailleCharacter);
    int previousTranslationIndex = holdingPosition - 1;
    String result =
        getAnnouncement(context.getResources(), translator, holdings, previousTranslationIndex);
    if (EditBufferUtils.shouldEmitPerCharacterFeedback(imeConnection)) {
      result =
          hideTextForPasswordIfNecessary(imeConnection, result, /* brailleCharacterLength= */ 1);
      EditBufferUtils.speak(context, sandFly, result);
    }
    return result;
  }

  @Override
  public void appendSpace(ImeConnection imeConnection) {
    clearHoldingsAndSendToEditor(imeConnection, /* ignoreHoldingsPosition= */ false, " ");
  }

  @Override
  public void appendNewline(ImeConnection imeConnection) {
    if (EditBufferUtils.isMultiLineField(imeConnection.editorInfo.inputType)) {
      clearHoldingsAndSendToEditor(imeConnection, /* ignoreHoldingsPosition= */ false, NEW_LINE);
    } else {
      EditBufferUtils.speak(context, sandFly, context.getString(R.string.new_line_not_supported));
    }
  }

  @Override
  public void deleteCharacterBackward(ImeConnection imeConnection) {
    if (holdings.isEmpty()) {
      BrailleCommonUtils.performKeyAction(imeConnection.inputConnection, KeyEvent.KEYCODE_DEL);
      return;
    }
    if (holdingPosition <= 0) {
      return;
    }
    holdingPosition--;
    String result = getAnnouncement(context.getResources(), translator, holdings, holdingPosition);
    holdings.remove(holdingPosition);
    if (holdings.isEmpty()) {
      holdingPosition = NO_CURSOR;
    }
    result = hideTextForPasswordIfNecessary(imeConnection, result, /* brailleCharacterLength= */ 1);
    EditBufferUtils.speakDelete(context, sandFly, result);
  }

  @Override
  public void deleteCharacterForward(ImeConnection imeConnection) {
    if (holdings.isEmpty()) {
      BrailleCommonUtils.performKeyAction(
          imeConnection.inputConnection, KeyEvent.KEYCODE_FORWARD_DEL);
      return;
    }
    if (holdingPosition >= holdings.size()) {
      return;
    }
    String result = getAnnouncement(context.getResources(), translator, holdings, holdingPosition);
    holdings.remove(holdingPosition);
    if (holdings.isEmpty()) {
      holdingPosition = NO_CURSOR;
    }
    result = hideTextForPasswordIfNecessary(imeConnection, result, /* brailleCharacterLength= */ 1);
    EditBufferUtils.speakDelete(context, sandFly, result);
  }

  @Override
  public void deleteWord(ImeConnection imeConnection) {
    // If there is any holdings left, clear it out; otherwise delete at the Editor level.
    if (!holdings.isEmpty()) {
      ImmutableList.Builder<String> holdingsStringBuilder = ImmutableList.builder();
      for (int i = 0; i < holdings.size(); i++) {
        holdingsStringBuilder.add(getAnnouncement(context.getResources(), translator, holdings, i));
      }
      String deletedWord = TextUtils.join(DELIMITER, holdingsStringBuilder.build());
      deletedWord = hideTextForPasswordIfNecessary(imeConnection, deletedWord, holdings.size());
      EditBufferUtils.speakDelete(context, sandFly, deletedWord);
      holdingPosition = NO_CURSOR;
      holdings.clear();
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

  @Override
  public void commit(ImeConnection imeConnection) {
    clearHoldingsAndSendToEditor(imeConnection, /* ignoreHoldingsPosition= */ true);
  }

  @Override
  public boolean moveCursorForward(ImeConnection imeConnection) {
    if (holdings.isEmpty()) {
      return false;
    }
    return moveHoldingsCursor(imeConnection, holdingPosition + 1);
  }

  @Override
  public boolean moveCursorBackward(ImeConnection imeConnection) {
    if (holdings.isEmpty()) {
      return false;
    }
    return moveHoldingsCursor(imeConnection, holdingPosition - 1);
  }

  @Override
  public boolean moveHoldingsCursor(ImeConnection imeConnection, int index) {
    if (0 <= index && index <= holdings.size()) {
      int start = holdingPosition;
      int end = index;
      if (holdingPosition > index) {
        start = index;
        end = holdingPosition;
      }
      holdingPosition = index;
      String announcement =
          getAnnouncement(context.getResources(), translator, holdings, start, end);
      announcement =
          hideTextForPasswordIfNecessary(
              imeConnection, announcement, /* brailleCharacterLength= */ end - start);
      EditBufferUtils.speak(context, sandFly, announcement);
    } else {
      int oldPosition = EditBufferUtils.getCursorPosition(imeConnection.inputConnection);
      commit(imeConnection);
      if (index < 0) {
        return imeConnection.inputConnection.setSelection(oldPosition, oldPosition);
      }
    }
    return true;
  }

  @Override
  public boolean moveTextFieldCursor(ImeConnection imeConnection, int index) {
    if (0 <= index
        && index <= EditBufferUtils.getTextFieldText(imeConnection.inputConnection).length()) {
      return imeConnection.inputConnection.setSelection(index, index);
    }
    return false;
  }

  @Override
  @Nullable
  public String getPendingText(ImeConnection imeConnection) {
    if (holdings.isEmpty()) {
      return "";
    }
    if (holdingPosition != NO_CURSOR && holdingPosition != holdings.size()) {
      return null;
    }
    return Strings.nullToEmpty(translator.translateToPrintPartial(holdings));
  }

  @Override
  public HoldingsInfo getHoldingsInfo(ImeConnection imeConnection) {
    return HoldingsInfo.create(ByteBuffer.wrap(holdings.toByteArray()), holdingPosition);
  }

  // TODO: Improve the design.
  /**
   * Fills {@link EditBufferContracted#initialCharacterTranslationMap} and {@link
   * EditBufferContracted#nonInitialCharacterTranslationMap}.
   */
  protected abstract void fillTranslatorMaps(
      Map<String, String> initialCharacterTranslationMap,
      Map<String, String> nonInitialCharacterTranslationMap);

  /** Whether the character is a letter. */
  protected abstract boolean isLetter(char character);

  /** Gets capitalize indicator braille character. */
  protected abstract BrailleCharacter getCapitalize();

  /** Gets numeric indicator braille character. */
  protected abstract BrailleCharacter getNumeric();

  /** Whether the initial braille character should be forced to announce the dots. */
  protected abstract boolean forceInitialDefaultTranslation(String dotsNumber);

  /** Whether the non-initial braille character should be forced to announce the dots. */
  protected abstract boolean forceNonInitialDefaultTranslation(String dotsNumber);

  private void updateHoldingsPosition(BrailleCharacter brailleCharacter) {
    if (holdingPosition == NO_CURSOR || holdingPosition == holdings.size()) {
      holdings.append(brailleCharacter);
      holdingPosition = holdings.size();
    } else {
      holdings.insert(holdingPosition, brailleCharacter);
      holdingPosition++;
    }
  }

  private void clearHoldingsAndSendToEditor(
      ImeConnection imeConnection, boolean ignoreHoldingsPosition) {
    clearHoldingsAndSendToEditor(imeConnection, ignoreHoldingsPosition, "");
  }

  private void clearHoldingsAndSendToEditor(
      ImeConnection imeConnection, boolean ignoreHoldingsPosition, String appendix) {
    if (holdings.isEmpty()) {
      if (!TextUtils.isEmpty(appendix)) {
        imeConnection.inputConnection.commitText(appendix, /* newCursorPosition= */ 1);
      }
      return;
    }
    if (ignoreHoldingsPosition) {
      holdingPosition = holdings.size();
    }
    InputConnection inputConnection = imeConnection.inputConnection;
    String wordBefore =
        adjoiningWordContext(inputConnection.getTextBeforeCursor(WORD_CONTEXT_MAX, 0), true);
    String wordAfter =
        adjoiningWordContext(inputConnection.getTextAfterCursor(WORD_CONTEXT_MAX, 0), false);
    String holdingsBeforeCursor =
        translator.translateToPrint(
            holdings.subword(0, holdingPosition),
            wordBefore,
            ignoreHoldingsPosition ? wordAfter : "");
    String holdingsAfterCursor =
        translator.translateToPrint(
            holdings.subword(holdingPosition, holdings.size()), "", wordAfter);
    Locale capitalizeIn = SentenceCapitalization.capitalizationLocale(context, imeConnection);
    if (capitalizeIn != null) {
      if (holdingsBeforeCursor.isEmpty()) {
        holdingsAfterCursor = SentenceCapitalization.apply(capitalizeIn, holdingsAfterCursor);
      } else {
        holdingsBeforeCursor = SentenceCapitalization.apply(capitalizeIn, holdingsBeforeCursor);
      }
    }

    inputConnection.beginBatchEdit();
    try {
      checkSpaceBetweenNumberAndChar(imeConnection, holdingsBeforeCursor);
      int insertionStart =
          holdingsAfterCursor.isEmpty() ? NO_CURSOR : getTextCursorStartIndex(inputConnection);
      String beforeCursor = holdingsBeforeCursor + appendix;
      if (inputConnection.commitText(beforeCursor + holdingsAfterCursor, /* newCursorPosition= */ 1)) {
        holdings.clear();
        holdingPosition = NO_CURSOR;
        if (insertionStart != NO_CURSOR) {
          int cursor = insertionStart + beforeCursor.length();
          inputConnection.setSelection(cursor, cursor);
        }
      }
    } finally {
      inputConnection.endBatchEdit();
    }
  }

  private static String adjoiningWordContext(CharSequence text, boolean beforeCursor) {
    if (TextUtils.isEmpty(text)) {
      return "";
    }
    int index = beforeCursor ? text.length() : 0;
    while (beforeCursor ? index > 0 : index < text.length()) {
      int codePoint =
          beforeCursor ? Character.codePointBefore(text, index) : Character.codePointAt(text, index);
      int type = Character.getType(codePoint);
      int length = Character.charCount(codePoint);
      int start = beforeCursor ? index - length : index;
      if (!Character.isLetterOrDigit(codePoint)
          && type != Character.NON_SPACING_MARK
          && type != Character.COMBINING_SPACING_MARK
          && type != Character.ENCLOSING_MARK
          && !isNumericSeparator(text, codePoint, start, start + length)) {
        break;
      }
      index += beforeCursor ? -length : length;
    }
    return beforeCursor
        ? text.subSequence(index, text.length()).toString()
        : text.subSequence(0, index).toString();
  }

  private static boolean isNumericSeparator(CharSequence text, int codePoint, int start, int end) {
    return (codePoint == '.' || codePoint == ',')
        && (start > 0 || end < text.length())
        && (start == 0 || Character.isDigit(Character.codePointBefore(text, start)))
        && (end == text.length() || Character.isDigit(Character.codePointAt(text, end)));
  }

  protected void checkSpaceBetweenNumberAndChar(ImeConnection imeConnection, String appendedText) {
    // This method is only for some specific brailles, such as Korean.
  }

  private int getTextCursorStartIndex(InputConnection inputConnection) {
    ExtractedText extractedText = inputConnection.getExtractedText(new ExtractedTextRequest(), 0);
    if (extractedText == null || extractedText.selectionStart < 0 || extractedText.selectionEnd < 0) {
      return NO_CURSOR;
    }
    return extractedText.startOffset
        + Math.min(extractedText.selectionStart, extractedText.selectionEnd);
  }

  private String getAnnouncement(
      Resources resources,
      BrailleTranslator translator,
      BrailleWord brailleWord,
      int startIndex,
      int endIndex) {
    StringBuilder sb = new StringBuilder();
    for (int i = startIndex; i < endIndex; i++) {
      sb.append(getAnnouncement(resources, translator, brailleWord, i));
    }
    return sb.toString();
  }

  protected String getAnnouncement(
      Resources resources, BrailleTranslator translator, BrailleWord brailleWord, int index) {
    BrailleCharacter brailleCharacter = brailleWord.get(index);
    boolean continuesWord = !wordBeforeHoldings.isEmpty();
    String result = getNonInitialCharacterTranslation(resources, brailleCharacter);
    if (index == 0 && !continuesWord) {
      result = getInitialCharacterTranslation(resources, brailleCharacter);
    }
    if (result.isEmpty()) {
      result =
          continuesWord
              ? getTranslateDifferenceAfter(translator, wordBeforeHoldings, brailleWord, index)
              : getTranslateDifference(translator, brailleWord, index, index + 1);
      if (result.isEmpty() || isLetter(result.charAt(0))) {
        result =
            getCharacterTranslation(
                resources, brailleCharacter, brailleWord.size() > 1 || continuesWord);
      }
    }
    return result;
  }

  /** The print of the cell at {@code index}, with {@code wordBefore} in the editor before it. */
  private static String getTranslateDifferenceAfter(
      BrailleTranslator translator, String wordBefore, BrailleWord brailleWord, int index) {
    String longerString =
        translator.translateToPrint(brailleWord.subword(0, index + 1), wordBefore, "");
    String shorterString =
        index == 0 ? "" : translator.translateToPrint(brailleWord.subword(0, index), wordBefore, "");
    if (longerString.startsWith(shorterString)) {
      return longerString.substring(shorterString.length());
    }
    return "";
  }

  private String getInitialCharacterTranslation(
      Resources resources, BrailleCharacter brailleCharacter) {
    String translation = getTextToSpeak(resources, brailleCharacter);
    if (forceInitialDefaultTranslation(brailleCharacter.toString())) {
      translation = BrailleTranslateUtils.getDotsText(resources, brailleCharacter);
    }
    if (TextUtils.isEmpty(translation)) {
      translation = nullToEmpty(initialCharacterTranslationMap.get(brailleCharacter.toString()));
      if (TextUtils.isEmpty(translation)) {
        translation = BrailleTranslateUtils.getDotsText(resources, brailleCharacter);
      }
    }
    return translation;
  }

  private String getNonInitialCharacterTranslation(
      Resources resources, BrailleCharacter brailleCharacter) {
    String translation = getTextToSpeak(resources, brailleCharacter);
    if (forceNonInitialDefaultTranslation(brailleCharacter.toString())) {
      translation = BrailleTranslateUtils.getDotsText(resources, brailleCharacter);
    }
    if (TextUtils.isEmpty(translation)) {
      translation = nullToEmpty(nonInitialCharacterTranslationMap.get(brailleCharacter.toString()));
    }
    return translation;
  }

  protected String getTextToSpeak(Resources resources, BrailleCharacter brailleCharacter) {
    if (brailleCharacter.equals(getCapitalize())) {
      return resources.getString(R.string.capitalize_announcement);
    } else if (brailleCharacter.equals(getNumeric())) {
      return resources.getString(R.string.number_announcement);
    }
    return "";
  }

  private String hideTextForPasswordIfNecessary(
      ImeConnection imeConnection, String text, int brailleCharacterLength) {
    if (imeConnection.announceType == NORMAL
        || !BrailleCommonUtils.isPasswordField(imeConnection.editorInfo)) {
      return text;
    }
    return Strings.repeat(PASSWORD_BULLET, brailleCharacterLength);
  }

  /**
   * Gets the proper translation for single braille character. For example, dot 16 can be "child" or
   * "ch", it's better to get "ch" in most use experience. Returns {@link
   * EditBufferContracted#initialCharacterTranslationMap} of there has other holdings; otherwise
   * {@link EditBufferContracted#nonInitialCharacterTranslationMap}.
   */
  private String getCharacterTranslation(
      Resources resources, BrailleCharacter brailleCharacter, boolean hasOtherHoldings) {
    return hasOtherHoldings
        ? getInitialCharacterTranslation(resources, brailleCharacter)
        : getNonInitialCharacterTranslation(resources, brailleCharacter);
  }

  private static String getTranslateDifference(
      BrailleTranslator translator, BrailleWord brailleWord, int firstIndex, int secondIndex) {
    String longerString = translator.translateToPrintPartial(brailleWord.subword(0, secondIndex));
    String shorterString = translator.translateToPrintPartial(brailleWord.subword(0, firstIndex));
    if (longerString.startsWith(shorterString)) {
      return longerString.substring(shorterString.length());
    }
    return "";
  }
}
