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
import java.text.BreakIterator;

/**
 * Character stops on each mark in Indic scripts, with Stop on each mark in Indic scripts on. A
 * character, as Android's break rules find it, is a letter and the marks after it, such as കി or
 * क्षि. In Devanagari, Bengali, Gurmukhi, Gujarati, Odia, Tamil, Telugu, Kannada, Malayalam and
 * Sinhala, each letter and each mark after it, such as a vowel sign, virama, anusvara, visarga or
 * candrabindu, is a stop of its own here. A nukta stays with its letter, and a zero width joiner or
 * non-joiner with the letter or mark before it.
 *
 * <p>Only a character whose every part is in those scripts, or is a joiner, is split. Every other
 * character, in any script, and format characters such as a soft hyphen, zero width space,
 * direction mark, byte order mark or word joiner, are stops as they are without the setting.
 */
public final class IndicMarkStops {

  private IndicMarkStops() {}

  private static volatile boolean on;

  /** Turns the stops on each mark on or off. Off by default. */
  public static void setOn(boolean stopOnEachMark) {
    on = stopOnEachMark;
  }

  public static boolean isOn() {
    return on;
  }

  private static final char ZERO_WIDTH_NON_JOINER = '\u200C';
  private static final char ZERO_WIDTH_JOINER = '\u200D';

  /**
   * Whether {@code c} is in one of the scripts split here: the blocks from Devanagari to Sinhala,
   * the Vedic extensions and Devanagari extended. All are in the Basic Multilingual Plane.
   */
  static boolean inScripts(int c) {
    return (c >= 0x0900 && c <= 0x0DFF)
        || (c >= 0x1CD0 && c <= 0x1CFF)
        || (c >= 0xA8E0 && c <= 0xA8FF);
  }

  /** Whether {@code c} stays with what is before it: a nukta, or a joiner. */
  public static boolean staysWithPrevious(char c) {
    switch (c) {
      case '\u093C': // Devanagari nukta
      case '\u09BC': // Bengali nukta
      case '\u0A3C': // Gurmukhi nukta
      case '\u0ABC': // Gujarati nukta
      case '\u0B3C': // Odia nukta
      case '\u0C3C': // Telugu nukta
      case '\u0CBC': // Kannada nukta
      case ZERO_WIDTH_NON_JOINER:
      case ZERO_WIDTH_JOINER:
        return true;
      default:
        return false;
    }
  }

  /**
   * Whether the character from {@code start} to {@code end} of {@code text}, one character as
   * Android's break rules find it, is split into stops: it starts in one of the scripts and has
   * nothing outside them but joiners.
   */
  public static boolean splits(CharSequence text, int start, int end) {
    if (end - start < 2 || !inScripts(text.charAt(start))) {
      return false;
    }
    for (int i = start + 1; i < end; i++) {
      char c = text.charAt(i);
      if (!inScripts(c) && c != ZERO_WIDTH_JOINER && c != ZERO_WIDTH_NON_JOINER) {
        return false;
      }
    }
    return true;
  }

  /**
   * The last boundary of {@code characters} before {@code index}, or {@link BreakIterator#DONE} at
   * the start. The character iterators of Java 20 and later answer DONE for the end of the text
   * once they stand there, so the iterator is moved to the start and asked again.
   */
  private static int precedingBoundary(BreakIterator characters, int index) {
    int boundary = characters.preceding(index);
    if (boundary == BreakIterator.DONE && index > 0) {
      characters.first();
      boundary = characters.preceding(index);
    }
    return boundary;
  }

  /** Most joiners and nuktas looked back over to find the character they follow. */
  private static final int MAX_JOINED = 16;

  /**
   * Whether the character at {@code index} is a joiner or nukta that follows a character of these
   * scripts, after any other joiners and nuktas. No stop starts there, also where the break rules
   * start a character there, as those of Java 17 do before a zero width joiner.
   */
  private static boolean joinsPrevious(CharSequence text, int index) {
    if (index <= 0 || index >= text.length() || !staysWithPrevious(text.charAt(index))) {
      return false;
    }
    int i = index - 1;
    for (int joined = 0; joined < MAX_JOINED && i >= 0; joined++, i--) {
      char c = text.charAt(i);
      if (!staysWithPrevious(c)) {
        return inScripts(c);
      }
    }
    return false;
  }

  /** Whether a stop starts at {@code index}, which is inside the text or at its end. */
  private static boolean isBoundary(BreakIterator characters, CharSequence text, int index) {
    if (joinsPrevious(text, index)) {
      return false;
    }
    if (characters.isBoundary(index)) {
      return true;
    }
    int start = precedingBoundary(characters, index);
    int end = characters.following(index);
    return start != BreakIterator.DONE
        && end != BreakIterator.DONE
        && splits(text, start, end)
        && !staysWithPrevious(text.charAt(index));
  }

  /** The first stop after {@code index}, or {@link BreakIterator#DONE} at the end of the text. */
  private static int next(BreakIterator characters, CharSequence text, int index) {
    int stop = nextCandidate(characters, text, index);
    while (stop != BreakIterator.DONE && joinsPrevious(text, stop)) {
      stop = nextCandidate(characters, text, stop);
    }
    return stop;
  }

  /** The first boundary of a character, or of a part of one that splits, after {@code index}. */
  private static int nextCandidate(BreakIterator characters, CharSequence text, int index) {
    int end = characters.following(index);
    if (end == BreakIterator.DONE) {
      return BreakIterator.DONE;
    }
    int start = precedingBoundary(characters, end);
    if (start != BreakIterator.DONE && splits(text, start, end)) {
      for (int i = index + 1; i < end; i++) {
        if (!staysWithPrevious(text.charAt(i))) {
          return i;
        }
      }
    }
    return end;
  }

  /** The last stop before {@code index}, or {@link BreakIterator#DONE} at the start of the text. */
  private static int previous(BreakIterator characters, CharSequence text, int index) {
    int stop = previousCandidate(characters, text, index);
    while (stop != BreakIterator.DONE && joinsPrevious(text, stop)) {
      stop = previousCandidate(characters, text, stop);
    }
    return stop;
  }

  /** The last boundary of a character, or of a part of one that splits, before {@code index}. */
  private static int previousCandidate(BreakIterator characters, CharSequence text, int index) {
    int start = precedingBoundary(characters, index);
    if (start == BreakIterator.DONE) {
      return BreakIterator.DONE;
    }
    int end = characters.following(start);
    if (end != BreakIterator.DONE && splits(text, start, end)) {
      for (int i = index - 1; i > start; i--) {
        if (!staysWithPrevious(text.charAt(i))) {
          return i;
        }
      }
    }
    return start;
  }

  /**
   * The stop after {@code offset} in {@code text}, which {@code characters} is set to, as {@link
   * GranularityIterator}'s character iterator finds the character after it: from inside a stop,
   * the next one.
   */
  @Nullable
  static int[] following(BreakIterator characters, String text, int offset) {
    int length = text.length();
    if (length <= 0 || offset >= length) {
      return null;
    }
    int start = Math.max(offset, 0);
    if (!isBoundary(characters, text, start)) {
      start = next(characters, text, start);
      if (start == BreakIterator.DONE) {
        return null;
      }
    }
    int end = next(characters, text, start);
    if (end == BreakIterator.DONE || start == end) {
      return null;
    }
    return new int[] {start, end};
  }

  /** The stop before {@code offset}, as {@link #following} finds the stop after it. */
  @Nullable
  static int[] preceding(BreakIterator characters, String text, int offset) {
    int length = text.length();
    if (length <= 0 || offset <= 0) {
      return null;
    }
    int end = Math.min(offset, length);
    if (!isBoundary(characters, text, end)) {
      end = previous(characters, text, end);
      if (end == BreakIterator.DONE) {
        return null;
      }
    }
    int start = previous(characters, text, end);
    if (start == BreakIterator.DONE || start == end) {
      return null;
    }
    return new int[] {start, end};
  }

  /** The text last looked through by {@link #hasScripts}, and whether it has those scripts. */
  private static final class Checked {
    final String text;
    final boolean scripts;

    Checked(String text, boolean scripts) {
      this.text = text;
      this.scripts = scripts;
    }
  }

  @Nullable private static volatile Checked lastChecked;

  /**
   * Whether {@code text} has characters of the scripts split here. The last text is kept with its
   * answer, since each move through the same text asks again.
   */
  public static boolean hasScripts(String text) {
    @Nullable Checked checked = lastChecked;
    if (checked != null && checked.text.equals(text)) {
      return checked.scripts;
    }
    boolean scripts = false;
    for (int i = 0; i < text.length(); i++) {
      if (inScripts(text.charAt(i))) {
        scripts = true;
        break;
      }
    }
    lastChecked = new Checked(text, scripts);
    return scripts;
  }
}
