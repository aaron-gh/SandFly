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

/**
 * The characters that moving by character stops on.
 *
 * <p>A letter and the marks after it, as Malayalam and the other Indic scripts write a word, are a
 * character each: a vowel sign, a virama and an anusvara are stops of their own, so that editing
 * lands on each of them. A grapheme cluster that is not a letter with marks, such as an emoji, a
 * digit with its marks or a surrogate pair, stays one character, as it is for the app.
 */
public final class CharacterSegments {

  private CharacterSegments() {}

  /** The start of the character at or after {@code index}, or {@link BreakIterator#DONE}. */
  public static int followingStart(CharSequence text, BreakIterator clusters, int index) {
    int clusterStart = clusters.isBoundary(index) ? index : clusters.preceding(index);
    if (clusterStart == BreakIterator.DONE) {
      return BreakIterator.DONE;
    }
    if (index <= clusterStart) {
      return clusterStart;
    }
    int clusterEnd = clusters.following(clusterStart);
    if (clusterEnd == BreakIterator.DONE || !splits(text, clusterStart, clusterEnd)) {
      return clusterEnd;
    }
    // Inside a letter and its marks: the code point boundary at or after the index.
    int start = clusterStart;
    while (start < index) {
      int next = Character.offsetByCodePoints(text, start, 1);
      if (next > index) {
        return next;
      }
      start = next;
    }
    return start;
  }

  /** The end of the character at or before {@code index}, or {@link BreakIterator#DONE}. */
  public static int precedingEnd(CharSequence text, BreakIterator clusters, int index) {
    int clusterStart = clusters.isBoundary(index) ? index : clusters.preceding(index);
    if (clusterStart == BreakIterator.DONE) {
      return BreakIterator.DONE;
    }
    if (index == clusterStart) {
      return index;
    }
    int clusterEnd = clusters.following(clusterStart);
    if (clusterEnd == BreakIterator.DONE || !splits(text, clusterStart, clusterEnd)) {
      return clusterStart;
    }
    // Inside a letter and its marks: the code point boundary at or before the index.
    int end = clusterStart;
    while (end < index) {
      int next = Character.offsetByCodePoints(text, end, 1);
      if (next > index) {
        return end;
      }
      end = next;
    }
    return end;
  }

  /** The end of the character that starts at {@code start}, or {@link BreakIterator#DONE}. */
  public static int end(CharSequence text, BreakIterator clusters, int start) {
    int clusterStart = clusters.isBoundary(start) ? start : clusters.preceding(start);
    int clusterEnd = clusters.following(clusterStart);
    if (clusterEnd == BreakIterator.DONE) {
      return BreakIterator.DONE;
    }
    if (!splits(text, clusterStart, clusterEnd)) {
      return clusterEnd;
    }
    return Character.offsetByCodePoints(text, start, 1);
  }

  /** The start of the character that ends at {@code end}, or {@link BreakIterator#DONE}. */
  public static int start(CharSequence text, BreakIterator clusters, int end) {
    int clusterStart = clusters.preceding(end);
    if (clusterStart == BreakIterator.DONE) {
      return BreakIterator.DONE;
    }
    int clusterEnd = clusters.following(clusterStart);
    if (clusterEnd == BreakIterator.DONE || !splits(text, clusterStart, clusterEnd)) {
      return clusterStart;
    }
    return Character.offsetByCodePoints(text, end, -1);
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
}
