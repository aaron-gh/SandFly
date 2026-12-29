/*
 * Copyright 2026 SandFly contributors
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

package io.github.aaron_gh.sandfly.braille.translate;

import androidx.annotation.Nullable;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleWord;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Translates text with a contracted translator, except the word at the cursor, which is translated
 * with an uncontracted translator, so that the letters of the word being edited show one by one.
 * Braille is translated to print with the contracted translator.
 */
public class UncontractedWordAtCursorTranslator implements BrailleTranslator {
  private final BrailleTranslator contracted;
  private final BrailleTranslator uncontracted;

  public UncontractedWordAtCursorTranslator(
      BrailleTranslator contracted, BrailleTranslator uncontracted) {
    this.contracted = contracted;
    this.uncontracted = uncontracted;
  }

  @Override
  public String translateToPrint(BrailleWord brailleWord) {
    return contracted.translateToPrint(brailleWord);
  }

  @Override
  public String translateToPrint(BrailleWord brailleWord, String before, String after) {
    return contracted.translateToPrint(brailleWord, before, after);
  }

  @Override
  public String translateToPrintPartial(BrailleWord brailleWord) {
    return contracted.translateToPrintPartial(brailleWord);
  }

  @Override
  public TranslationResult translate(CharSequence text, int cursorPosition) {
    if (text == null || cursorPosition < 0 || cursorPosition > text.length()) {
      return contracted.translate(text, cursorPosition);
    }
    int start = cursorPosition;
    while (start > 0 && !Character.isWhitespace(text.charAt(start - 1))) {
      start--;
    }
    int end = cursorPosition;
    while (end < text.length() && !Character.isWhitespace(text.charAt(end))) {
      end++;
    }
    if (start == end) {
      return contracted.translate(text, cursorPosition);
    }
    Joined joined = new Joined();
    if (!joined.append(contracted, text, 0, start)
        || !joined.append(uncontracted, text, start, end)
        || !joined.append(contracted, text, end, text.length())) {
      return contracted.translate(text, cursorPosition);
    }
    int cursorCell =
        cursorPosition == text.length()
            ? joined.cells.size()
            : joined.textToBraille.get(cursorPosition);
    return TranslationResult.builder()
        .setText(text)
        .setCells(joined.cells)
        .setTextToBraillePositions(joined.textToBraille)
        .setBrailleToTextPositions(joined.brailleToText)
        .setCursorBytePosition(cursorCell)
        .build();
  }

  /** Translations of consecutive parts of a text, joined. */
  private static final class Joined {
    final BrailleWord cells = new BrailleWord();
    final List<Integer> textToBraille = new ArrayList<>();
    final List<Integer> brailleToText = new ArrayList<>();

    /** Appends the translation of {@code text} from {@code start} to {@code end}. */
    boolean append(BrailleTranslator translator, CharSequence text, int start, int end) {
      if (start == end) {
        return true;
      }
      TranslationResult result =
          translator.translate(text.subSequence(start, end), /* cursorPosition= */ -1);
      if (result == null
          || result.textToBraillePositions().size() != end - start
          || result.brailleToTextPositions().size() != result.cells().size()) {
        return false;
      }
      int cellBase = cells.size();
      for (int position : result.textToBraillePositions()) {
        textToBraille.add(cellBase + position);
      }
      for (int position : result.brailleToTextPositions()) {
        brailleToText.add(start + position);
      }
      cells.append(result.cells());
      return true;
    }
  }

  @Override
  public boolean equals(@Nullable Object o) {
    if (this == o) {
      return true;
    }
    return o instanceof UncontractedWordAtCursorTranslator other
        && contracted.equals(other.contracted)
        && uncontracted.equals(other.uncontracted);
  }

  @Override
  public int hashCode() {
    return Objects.hash(contracted, uncontracted);
  }
}
