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

package io.github.aaron_gh.sandfly.utils.input;

import java.text.BreakIterator;
import java.text.Normalizer;

/**
 * The characters that moving by character stops on.
 *
 * <p>A letter and the marks after it, as Malayalam and the other Indic scripts write a word, are a
 * character each: a vowel sign, a virama and an anusvara are stops of their own, so that editing
 * lands on each of them. Two code points that are one character once composed, such as the two
 * parts of a two-part vowel sign, are one character, so that a mark that is written in two parts is
 * one stop either way. A grapheme cluster that is not a letter with marks, such as an emoji, a digit
 * with its marks or a surrogate pair, stays one character, as it is for the app.
 */
public final class CharacterSegments {

  private CharacterSegments() {}

  /** The start of the character at or after {@code index}, or {@link BreakIterator#DONE}. */
  public static int followingStart(CharSequence text, BreakIterator clusters, int index) {
    int length = text.length();
    if (length <= 0) {
      return BreakIterator.DONE;
    }
    int start = Math.max(index, 0);
    while (start < length && !isBoundary(text, clusters, start)) {
      start = Character.offsetByCodePoints(text, start, 1);
    }
    return start < length ? start : BreakIterator.DONE;
  }

  /** The end of the character at or before {@code index}, or {@link BreakIterator#DONE}. */
  public static int precedingEnd(CharSequence text, BreakIterator clusters, int index) {
    int end = Math.min(index, text.length());
    while (end > 0 && !isBoundary(text, clusters, end)) {
      end = Character.offsetByCodePoints(text, end, -1);
    }
    return end > 0 ? end : BreakIterator.DONE;
  }

  /** The end of the character that starts at {@code start}, or {@link BreakIterator#DONE}. */
  public static int end(CharSequence text, BreakIterator clusters, int start) {
    if (start < 0 || start >= text.length()) {
      return BreakIterator.DONE;
    }
    int end = start;
    do {
      end = Character.offsetByCodePoints(text, end, 1);
    } while (end < text.length() && !isBoundary(text, clusters, end));
    return end;
  }

  /** The start of the character that ends at {@code end}, or {@link BreakIterator#DONE}. */
  public static int start(CharSequence text, BreakIterator clusters, int end) {
    if (end <= 0 || end > text.length()) {
      return BreakIterator.DONE;
    }
    int start = end;
    do {
      start = Character.offsetByCodePoints(text, start, -1);
    } while (start > 0 && !isBoundary(text, clusters, start));
    return start;
  }

  /**
   * Whether a character starts at {@code index}: it is not inside a surrogate pair, not inside a
   * cluster that the app moves over whole, and not where the code points either side are one
   * character once composed.
   */
  private static boolean isBoundary(CharSequence text, BreakIterator clusters, int index) {
    if (index <= 0 || index >= text.length()) {
      return true;
    }
    if (Character.isLowSurrogate(text.charAt(index))
        && Character.isHighSurrogate(text.charAt(index - 1))) {
      return false;
    }
    int clusterStart = clusters.isBoundary(index) ? index : clusters.preceding(index);
    int clusterEnd = clusters.following(clusterStart);
    if (clusterEnd != BreakIterator.DONE
        && index > clusterStart
        && index < clusterEnd
        && !splits(text, clusterStart, clusterEnd)) {
      return false;
    }
    return !composes(
        text,
        Character.offsetByCodePoints(text, index, -1),
        Character.offsetByCodePoints(text, index, 1));
  }

  /**
   * Whether the grapheme cluster from {@code start} to {@code end} is a letter and the marks after
   * it, which are a character each. A cluster of one code point, and a cluster that is not a letter
   * first, such as an emoji or a digit with its marks, is one character.
   */
  public static boolean splits(CharSequence text, int start, int end) {
    if (end <= start || end > text.length()) {
      return false;
    }
    int first = Character.codePointAt(text, start);
    return Character.isLetter(first) && start + Character.charCount(first) < end;
  }

  /**
   * Whether the code points from {@code start} to {@code end} are one code point once composed, as
   * the two parts of a two-part vowel sign are.
   */
  private static boolean composes(CharSequence text, int start, int end) {
    if (end <= start || end > text.length()) {
      return false;
    }
    String piece = text.subSequence(start, end).toString();
    String composed = Normalizer.normalize(piece, Normalizer.Form.NFC);
    return composed.codePointCount(0, composed.length()) == 1;
  }
}
