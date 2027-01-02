/*
 * Copyright 2027 SandFly contributors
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

import androidx.annotation.Nullable;

/**
 * Combining marks in words. A word in Malayalam, Hindi and the other Indic scripts often ends in a
 * vowel sign, a virama or an anusvara, which are marks, not letters. Android's word rule ends a
 * word only at a letter or digit, so such a word is skipped moving back and stops a move forward.
 * Here a mark, or a zero width joiner or non-joiner, that follows a letter or digit is part of the
 * word, as it is in the break rules that find the words.
 */
public final class WordMarks {

  private WordMarks() {}

  /** Most marks and joiners looked back over to find the letter they follow. */
  private static final int MAX_MARKS = 32;

  private static final int ZERO_WIDTH_NON_JOINER = 0x200C;
  private static final int ZERO_WIDTH_JOINER = 0x200D;

  /** Whether {@code codePoint} is a combining mark, a zero width joiner or a non-joiner. */
  static boolean isMarkOrJoiner(int codePoint) {
    if (codePoint == ZERO_WIDTH_JOINER || codePoint == ZERO_WIDTH_NON_JOINER) {
      return true;
    }
    int type = Character.getType(codePoint);
    return type == Character.NON_SPACING_MARK
        || type == Character.COMBINING_SPACING_MARK
        || type == Character.ENCLOSING_MARK;
  }

  /**
   * Whether the character at {@code index} of {@code text} is part of a word: a letter or a digit,
   * or a mark or joiner that follows one.
   */
  public static boolean isWordPart(CharSequence text, int index) {
    if (index < 0 || index >= text.length()) {
      return false;
    }
    int codePoint = Character.codePointAt(text, index);
    if (Character.isLetterOrDigit(codePoint)) {
      return true;
    }
    if (!isMarkOrJoiner(codePoint)) {
      return false;
    }
    int i = index;
    for (int marks = 0; marks < MAX_MARKS && i > 0; marks++) {
      int before = Character.codePointBefore(text, i);
      if (Character.isLetterOrDigit(before)) {
        return true;
      }
      if (!isMarkOrJoiner(before)) {
        return false;
      }
      i -= Character.charCount(before);
    }
    return false;
  }

  /** The text last looked through by {@link #hasMarks}, and whether it has marks. */
  private static final class Checked {
    final String text;
    final boolean marks;

    Checked(String text, boolean marks) {
      this.text = text;
      this.marks = marks;
    }
  }

  @Nullable private static volatile Checked lastChecked;

  /**
   * Whether {@code text} has a combining mark, a zero width joiner or a non-joiner, where a word
   * may end that Android's word rule doesn't end. The last text is kept with its answer, since
   * each move through the same text asks again.
   */
  public static boolean hasMarks(String text) {
    @Nullable Checked checked = lastChecked;
    if (checked != null && checked.text.equals(text)) {
      return checked.marks;
    }
    boolean marks = false;
    for (int i = 0; i < text.length(); i++) {
      // Marks of scripts outside the Basic Multilingual Plane are in surrogate pairs.
      char c = text.charAt(i);
      if (Character.isSurrogate(c)
          ? Character.isHighSurrogate(c) && isMarkOrJoiner(text.codePointAt(i))
          : isMarkOrJoiner(c)) {
        marks = true;
        break;
      }
    }
    lastChecked = new Checked(text, marks);
    return marks;
  }
}
