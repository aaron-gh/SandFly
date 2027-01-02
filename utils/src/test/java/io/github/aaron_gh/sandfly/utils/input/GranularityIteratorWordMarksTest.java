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

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.utils.input.GranularityIterator.TextSegmentIterator;
import java.text.BreakIterator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** GH590: moving by word over words that end in a vowel sign, virama or other mark. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class GranularityIteratorWordMarksTest {

  /** Sentences whose words end in marks, in each script of GH590, words split by spaces. */
  private static final String[] SENTENCES = {
    // Malayalam: anusvara, vowel sign U, virama.
    "മലയാളം പറയുന്നു കാര്",
    // Malayalam: a conjunct, and a chillu written with virama and zero width joiner.
    "ശ്രീ അവന്\u200D പോയി",
    // Devanagari (Hindi): vowel sign E, vowel sign AA, anusvara.
    "नमस्ते दुनिया में",
    // Bengali.
    "আমি ভালো আছি",
    // Gurmukhi (Punjabi): bindi, vowel sign II, vowel sign AA.
    "ਮੈਂ ਪੰਜਾਬੀ ਬੋਲਦਾ",
    // Gujarati.
    "હું ગુજરાતી છું",
    // Odia: candrabindu, vowel sign I.
    "ମୁଁ ଭଲ ଅଛି",
    // Tamil: pulli.
    "நான் தமிழ் பேசுகிறேன்",
    // Telugu.
    "నేను తెలుగు మాట్లాడతాను",
    // Kannada.
    "ನಾನು ಕನ್ನಡ ಮಾತಾಡುತ್ತೇನೆ",
    // Sinhala, with al-lakuna and zero width joiner in ශ්‍රී.
    "මම සිංහල කතා කරමි ශ්\u200Dරී ලංකා",
  };

  private static TextSegmentIterator words(String text) {
    return GranularityIterator.getIteratorForGranularity(
        text, AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_WORD);
  }

  private static List<String> wordsForward(String text) {
    TextSegmentIterator words = words(text);
    List<String> found = new ArrayList<>();
    int[] range;
    for (int offset = 0; (range = words.following(offset)) != null; offset = range[1]) {
      found.add(text.substring(range[0], range[1]));
    }
    return found;
  }

  private static List<String> wordsBackward(String text) {
    TextSegmentIterator words = words(text);
    List<String> found = new ArrayList<>();
    int[] range;
    for (int offset = text.length(); (range = words.preceding(offset)) != null; ) {
      found.add(0, text.substring(range[0], range[1]));
      offset = range[0];
    }
    return found;
  }

  @Test
  public void everyWordIsAStopForwardAndBack() {
    for (String sentence : SENTENCES) {
      List<String> expected = Arrays.asList(sentence.split(" "));
      assertEquals(sentence, expected, wordsForward(sentence));
      assertEquals(sentence, expected, wordsBackward(sentence));
    }
  }

  @Test
  public void aMoveBackAfterAMoveForwardReadsTheSameWord() {
    for (String sentence : SENTENCES) {
      TextSegmentIterator words = words(sentence);
      int[] range;
      for (int offset = 0; (range = words.following(offset)) != null; offset = range[1]) {
        assertArrayEquals(sentence + " " + offset, range, words(sentence).preceding(range[1]));
      }
    }
  }

  @Test
  public void aMoveBackFromInsideTheSpaceAfterAWordReadsThatWord() {
    String text = "മലയാളം  പറയുന്നു";
    // From the second space, the word before it ends in an anusvara.
    assertArrayEquals(new int[] {0, 6}, words(text).preceding(7));
  }

  @Test
  public void aMarkAfterASpaceIsNotAWord() {
    // A combining acute accent and a vowel sign with no letter before them.
    String text = "a \u0301 \u0D3E b";
    assertEquals(Arrays.asList("a", "b"), wordsForward(text));
    assertEquals(Arrays.asList("a", "b"), wordsBackward(text));
  }

  @Test
  public void aLatinWordWithACombiningAccentIsOneStopBothWays() {
    // "café" written with e and U+0301, as some keyboards type it.
    String text = "cafe\u0301 ok";
    assertEquals(Arrays.asList("cafe\u0301", "ok"), wordsForward(text));
    assertEquals(Arrays.asList("cafe\u0301", "ok"), wordsBackward(text));
  }

  /**
   * The rule before GH590: a word ends only at a letter or digit. Text without marks, as Latin,
   * Cyrillic, Chinese and Japanese text is, moves exactly as it did.
   */
  private static int[] oldPreceding(String text, int offset) {
    BreakIterator iterator = BreakIterator.getWordInstance(Locale.getDefault());
    iterator.setText(text);
    if (offset <= 0) {
      return null;
    }
    int end = Math.min(offset, text.length());
    while (end > 0 && !Character.isLetterOrDigit(text.codePointAt(end - 1))) {
      end = iterator.preceding(end);
      if (end == BreakIterator.DONE) {
        return null;
      }
    }
    int start = iterator.preceding(end);
    return (start == BreakIterator.DONE || start == end) ? null : new int[] {start, end};
  }

  private static int[] oldFollowing(String text, int offset) {
    BreakIterator iterator = BreakIterator.getWordInstance(Locale.getDefault());
    iterator.setText(text);
    if (offset >= text.length()) {
      return null;
    }
    int start = Math.max(offset, 0);
    while (start >= text.length() || !Character.isLetterOrDigit(text.codePointAt(start))) {
      start = iterator.following(start);
      if (start == BreakIterator.DONE) {
        return null;
      }
    }
    int end = iterator.following(start);
    return (end == BreakIterator.DONE || start == end) ? null : new int[] {start, end};
  }

  @Test
  public void textWithoutMarksMovesAsBefore() {
    String[] texts = {
      "Hello, world! It's 3 o'clock.",
      "don't   stop -- e.g. 1,000.5 km",
      "Привет, мир!",
      "中文字符 日本語のテキスト",
      "שלום עולם",
      "مرحبا بالعالم",
      "  leading and trailing  ",
    };
    for (String text : texts) {
      assertFalse(text, WordMarks.hasMarks(text));
      for (int offset = 0; offset <= text.length(); offset++) {
        assertArrayEquals(
            text + " next " + offset, oldFollowing(text, offset), words(text).following(offset));
        assertArrayEquals(
            text + " previous " + offset,
            oldPreceding(text, offset),
            words(text).preceding(offset));
      }
    }
  }

  @Test
  public void marksAfterALetterOrDigitArePartsOfTheWord() {
    String text = "കാര് a\u0301 \u0301 ❤\uFE0F 1\uFE0F\u20E3";
    assertTrue(WordMarks.isWordPart(text, 0));
    assertTrue(WordMarks.isWordPart(text, 1)); // Vowel sign AA.
    assertTrue(WordMarks.isWordPart(text, 3)); // Virama.
    assertFalse(WordMarks.isWordPart(text, 4)); // Space.
    assertTrue(WordMarks.isWordPart(text, 6)); // Combining acute after a.
    assertFalse(WordMarks.isWordPart(text, 8)); // Combining acute after a space.
    assertFalse(WordMarks.isWordPart(text, 11)); // Variation selector after a heart, a symbol.
    assertTrue(WordMarks.isWordPart(text, 14)); // Variation selector after a digit.
    assertTrue(WordMarks.isWordPart(text, 15)); // Keycap after it.
    assertFalse(WordMarks.isWordPart(text, -1));
    assertFalse(WordMarks.isWordPart(text, text.length()));
  }

  @Test
  public void marksAreFound() {
    assertTrue(WordMarks.hasMarks("മലയാളം"));
    assertTrue(WordMarks.hasMarks("नमस्ते"));
    assertTrue(WordMarks.hasMarks("cafe\u0301"));
    assertTrue(WordMarks.hasMarks("a\u200Db"));
    assertFalse(WordMarks.hasMarks("café"));
    assertFalse(WordMarks.hasMarks("Hello, world! 😀"));
    assertFalse(WordMarks.hasMarks(""));
    // The answer for the same text again comes from the one kept.
    assertTrue(WordMarks.hasMarks("മലയാളം"));
    assertFalse(WordMarks.hasMarks("Hello"));
  }
}
