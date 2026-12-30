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

package io.github.aaron_gh.sandfly.screenreader;

import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.utils.input.CharacterSegments;
import java.text.BreakIterator;
import java.util.Locale;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * The segments that Android's views move over by character, word and paragraph for {@code
 * ACTION_NEXT_AT_MOVEMENT_GRANULARITY} and {@code ACTION_PREVIOUS_AT_MOVEMENT_GRANULARITY}, by the
 * rules of {@code android.view.AccessibilityIterators}, which View, TextView and Jetpack Compose
 * use. Unlike {@link io.github.aaron_gh.sandfly.utils.input.GranularityIterator}, a word is
 * letters and digits only, as in Android, so emoji are not words.
 *
 * <p>One rule differs from {@code android.view.AccessibilityIterators} on purpose: a word is a
 * segment with a letter or a digit in it, where Android asks for one at the segment's edge. In
 * Malayalam and the other Indic scripts a word ends in a vowel sign, a virama or an anusvara, which
 * is neither, so Android's edge test skips every word that ends in one. Character and paragraph
 * movement follow Android's rules.
 */
final class FrameworkTextSegments {

  private FrameworkTextSegments() {}

  /** Whether the segments of {@code granularity} are worked out here. Lines need the layout. */
  static boolean supports(int granularity) {
    return granularity == AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_CHARACTER
        || granularity == AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_WORD
        || granularity == AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_PARAGRAPH;
  }

  /**
   * Returns the start and end of the segment that a move at {@code granularity} from {@code
   * cursor} goes over, or null if there is none, as at the end of the text. A {@code cursor} of -1
   * is no position: a view then starts at the start of the text going forward, and at its end going
   * back.
   */
  static int @Nullable [] move(
      String text, int granularity, boolean forward, int cursor, Locale locale) {
    if (text.isEmpty() || cursor < -1 || cursor > text.length()) {
      return null;
    }
    int current = (cursor == -1) ? (forward ? 0 : text.length()) : cursor;
    return switch (granularity) {
      case AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_CHARACTER -> {
        BreakIterator characters = BreakIterator.getCharacterInstance(locale);
        characters.setText(text);
        yield forward
            ? followingCharacter(characters, text, current)
            : precedingCharacter(characters, text, current);
      }
      case AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_WORD -> {
        BreakIterator words = BreakIterator.getWordInstance(locale);
        words.setText(text);
        yield forward ? followingWord(words, text, current) : precedingWord(words, text, current);
      }
      case AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_PARAGRAPH ->
          forward ? followingParagraph(text, current) : precedingParagraph(text, current);
      default -> null;
    };
  }

  private static int @Nullable [] range(int start, int end) {
    if (start < 0 || end < 0 || start == end) {
      return null;
    }
    return new int[] {start, end};
  }

  private static int @Nullable [] followingCharacter(
      BreakIterator characters, String text, int offset) {
    if (offset >= text.length()) {
      return null;
    }
    int start = Math.max(offset, 0);
    start = CharacterSegments.followingStart(text, characters, start);
    if (start == BreakIterator.DONE) {
      return null;
    }
    int end = CharacterSegments.end(text, characters, start);
    return (end == BreakIterator.DONE) ? null : range(start, end);
  }

  private static int @Nullable [] precedingCharacter(
      BreakIterator characters, String text, int offset) {
    if (offset <= 0) {
      return null;
    }
    int end = CharacterSegments.precedingEnd(text, characters, Math.min(offset, text.length()));
    if (end == BreakIterator.DONE) {
      return null;
    }
    int start = CharacterSegments.start(text, characters, end);
    return (start == BreakIterator.DONE) ? null : range(start, end);
  }

  private static int @Nullable [] followingWord(BreakIterator words, String text, int offset) {
    if (offset >= text.length()) {
      return null;
    }
    int start = Math.max(offset, 0);
    int end = words.following(start);
    // A word is a segment with a letter or a digit in it, not one that starts or ends with either.
    // In Malayalam and the other Indic scripts a word ends with a vowel sign, a virama or an
    // anusvara, which is neither.
    while (end != BreakIterator.DONE && !hasLetterOrDigit(text, start, end)) {
      start = end;
      end = words.following(start);
    }
    return (end == BreakIterator.DONE) ? null : range(start, end);
  }

  private static int @Nullable [] precedingWord(BreakIterator words, String text, int offset) {
    if (offset <= 0) {
      return null;
    }
    int end = Math.min(offset, text.length());
    int start = words.preceding(end);
    while (start != BreakIterator.DONE && !hasLetterOrDigit(text, start, end)) {
      end = start;
      start = words.preceding(end);
    }
    return (start == BreakIterator.DONE) ? null : range(start, end);
  }

  /** Whether the segment from {@code start} to {@code end} has a letter or a digit in it. */
  private static boolean hasLetterOrDigit(String text, int start, int end) {
    for (int i = Math.max(start, 0); i < end && i < text.length(); ) {
      int codePoint = text.codePointAt(i);
      if (Character.isLetterOrDigit(codePoint)) {
        return true;
      }
      i += Character.charCount(codePoint);
    }
    return false;
  }

  private static int @Nullable [] followingParagraph(String text, int offset) {
    int length = text.length();
    if (offset >= length) {
      return null;
    }
    int start = Math.max(offset, 0);
    while (start < length && text.charAt(start) == '\n' && !isParagraphStart(text, start)) {
      start++;
    }
    if (start >= length) {
      return null;
    }
    int end = start + 1;
    while (end < length && !isParagraphEnd(text, end)) {
      end++;
    }
    return range(start, end);
  }

  private static int @Nullable [] precedingParagraph(String text, int offset) {
    if (offset <= 0) {
      return null;
    }
    int end = Math.min(offset, text.length());
    while (end > 0 && text.charAt(end - 1) == '\n' && !isParagraphEnd(text, end)) {
      end--;
    }
    if (end <= 0) {
      return null;
    }
    int start = end - 1;
    while (start > 0 && !isParagraphStart(text, start)) {
      start--;
    }
    return range(start, end);
  }

  private static boolean isParagraphStart(String text, int index) {
    return text.charAt(index) != '\n' && (index == 0 || text.charAt(index - 1) == '\n');
  }

  private static boolean isParagraphEnd(String text, int index) {
    return index > 0
        && text.charAt(index - 1) != '\n'
        && (index == text.length() || text.charAt(index) == '\n');
  }

  /**
   * Whether words in {@code text} are found by dictionary in some locales, as in Chinese, Japanese
   * and Thai, so that the app's locale can split them differently from SandFly's.
   */
  static boolean hasDictionaryWords(String text) {
    for (int i = 0; i < text.length(); ) {
      int codePoint = text.codePointAt(i);
      Character.UnicodeScript script = Character.UnicodeScript.of(codePoint);
      switch (script) {
        case HAN, HIRAGANA, KATAKANA, THAI, LAO, KHMER, MYANMAR, TIBETAN -> {
          return true;
        }
        default -> {}
      }
      i += Character.charCount(codePoint);
    }
    return false;
  }
}
