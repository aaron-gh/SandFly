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
import androidx.annotation.VisibleForTesting;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleWord;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Translates styled letters and digits, such as mathematical bold, italic, script and double-struck
 * letters, fullwidth letters, circled letters and ligatures, as the plain letters they are styled
 * from. Braille tables have no cells for them. The positions of the result refer to the original
 * text.
 */
public class PlainLettersTranslator implements BrailleTranslator {
  private final BrailleTranslator translator;

  public PlainLettersTranslator(BrailleTranslator translator) {
    this.translator = translator;
  }

  @Override
  public String translateToPrint(BrailleWord brailleWord) {
    return translator.translateToPrint(brailleWord);
  }

  @Override
  public String translateToPrint(BrailleWord brailleWord, String before, String after) {
    return translator.translateToPrint(brailleWord, before, after);
  }

  @Override
  public String translateToPrintPartial(BrailleWord brailleWord) {
    return translator.translateToPrintPartial(brailleWord);
  }

  @Override
  public TranslationResult translate(CharSequence text, int cursorPosition) {
    if (text == null) {
      return translator.translate(text, cursorPosition);
    }
    PlainText plain = PlainText.of(text);
    if (plain == null) {
      return translator.translate(text, cursorPosition);
    }
    int plainCursor =
        cursorPosition >= 0 && cursorPosition <= text.length()
            ? plain.toPlain[cursorPosition]
            : cursorPosition;
    TranslationResult result = translator.translate(plain.text, plainCursor);
    if (result == null) {
      return null;
    }
    List<Integer> plainTextToBraille = result.textToBraillePositions();
    List<Integer> textToBraille = new ArrayList<>(text.length());
    for (int i = 0; i < text.length(); i++) {
      int p = Math.min(plain.toPlain[i], plainTextToBraille.size() - 1);
      textToBraille.add(p < 0 ? 0 : plainTextToBraille.get(p));
    }
    List<Integer> brailleToText = new ArrayList<>(result.brailleToTextPositions().size());
    for (int position : result.brailleToTextPositions()) {
      brailleToText.add(
          position >= 0 && position < plain.toOriginal.length
              ? plain.toOriginal[position]
              : position);
    }
    return TranslationResult.builder()
        .setText(text)
        .setCells(result.cells())
        .setTextToBraillePositions(textToBraille)
        .setBrailleToTextPositions(brailleToText)
        .setCursorBytePosition(result.cursorBytePosition())
        .build();
  }

  /** Returns the plain letters of a styled code point, or null if it isn't one. */
  @VisibleForTesting
  @Nullable
  static String plainOf(int codePoint) {
    if (!isStyledRange(codePoint)) {
      return null;
    }
    String plain =
        Normalizer.normalize(new String(Character.toChars(codePoint)), Normalizer.Form.NFKC);
    // Only ligatures become more than one letter; ™ or ℡ keep the cells of their table.
    boolean ligature = codePoint >= 0xFB00 && codePoint <= 0xFB06;
    if (plain.isEmpty() || (plain.length() > 1 && !ligature) || plain.codePointAt(0) == codePoint) {
      return null;
    }
    for (int i = 0; i < plain.length(); i++) {
      char c = plain.charAt(i);
      boolean ascii = c >= 0x21 && c <= 0x7E;
      if (!ascii && !Character.isLetterOrDigit(c)) {
        return null;
      }
    }
    return plain;
  }

  private static boolean isStyledRange(int codePoint) {
    return (codePoint >= 0x1D400 && codePoint <= 0x1D7FF) // Mathematical alphanumeric symbols
        || (codePoint >= 0xFF01 && codePoint <= 0xFF5E) // Fullwidth ASCII
        || (codePoint >= 0xFB00 && codePoint <= 0xFB06) // Latin ligatures
        || (codePoint >= 0x2100 && codePoint <= 0x214F) // Letterlike symbols, such as ℝ and ℎ
        || (codePoint >= 0x24B6 && codePoint <= 0x24E9) // Circled letters
        || (codePoint >= 0x1F130 && codePoint <= 0x1F149); // Squared capital letters
  }

  /** Text with styled letters replaced, and the positions between it and the original text. */
  private static final class PlainText {
    final String text;

    /** For each position of the original text and its end, the position in {@link #text}. */
    final int[] toPlain;

    /** For each position of {@link #text}, the position in the original text. */
    final int[] toOriginal;

    private PlainText(String text, int[] toPlain, int[] toOriginal) {
      this.text = text;
      this.toPlain = toPlain;
      this.toOriginal = toOriginal;
    }

    /** Returns the plain text, or null if the text has no styled letters. */
    @Nullable
    static PlainText of(CharSequence original) {
      StringBuilder sb = null;
      int length = original.length();
      for (int i = 0; i < length; ) {
        int codePoint = Character.codePointAt(original, i);
        int count = Character.charCount(codePoint);
        String plain = plainOf(codePoint);
        if (plain != null) {
          sb = new StringBuilder(length);
          break;
        }
        i += count;
      }
      if (sb == null) {
        return null;
      }
      int[] toPlain = new int[length + 1];
      List<Integer> toOriginal = new ArrayList<>(length);
      for (int i = 0; i < length; ) {
        int codePoint = Character.codePointAt(original, i);
        int count = Character.charCount(codePoint);
        String plain = plainOf(codePoint);
        String replacement = plain != null ? plain : original.subSequence(i, i + count).toString();
        for (int k = 0; k < count; k++) {
          toPlain[i + k] = sb.length();
        }
        for (int k = 0; k < replacement.length(); k++) {
          toOriginal.add(i);
        }
        sb.append(replacement);
        i += count;
      }
      toPlain[length] = sb.length();
      int[] toOriginalArray = new int[toOriginal.size()];
      for (int i = 0; i < toOriginalArray.length; i++) {
        toOriginalArray[i] = toOriginal.get(i);
      }
      return new PlainText(sb.toString(), toPlain, toOriginalArray);
    }
  }

  @Override
  public boolean equals(@Nullable Object o) {
    if (this == o) {
      return true;
    }
    return o instanceof PlainLettersTranslator other && translator.equals(other.translator);
  }

  @Override
  public int hashCode() {
    return Objects.hash(PlainLettersTranslator.class, translator);
  }
}
