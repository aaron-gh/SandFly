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
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** GH590: Stop on each mark in Indic scripts, moving by character. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class IndicMarkStopsTest {

  @After
  public void tearDown() {
    IndicMarkStops.setOn(false);
  }

  private static TextSegmentIterator characters(String text) {
    return GranularityIterator.getIteratorForGranularity(
        text, AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_CHARACTER);
  }

  private static List<String> forward(String text) {
    List<String> found = new ArrayList<>();
    int[] range;
    for (int offset = 0; (range = characters(text).following(offset)) != null; offset = range[1]) {
      found.add(text.substring(range[0], range[1]));
    }
    return found;
  }

  private static List<String> backward(String text) {
    List<String> found = new ArrayList<>();
    int[] range;
    for (int offset = text.length(); (range = characters(text).preceding(offset)) != null; ) {
      found.add(0, text.substring(range[0], range[1]));
      offset = range[0];
    }
    return found;
  }

  /** The characters of {@code text} as the break rules find them, as SandFly moved before. */
  private static List<String> clusters(String text) {
    BreakIterator iterator = BreakIterator.getCharacterInstance(Locale.getDefault());
    iterator.setText(text);
    List<String> found = new ArrayList<>();
    int start = iterator.first();
    for (int end = iterator.next(); end != BreakIterator.DONE; start = end, end = iterator.next()) {
      found.add(text.substring(start, end));
    }
    return found;
  }

  private static void assertStops(String text, String... stops) {
    IndicMarkStops.setOn(true);
    assertEquals(text + " forward", Arrays.asList(stops), forward(text));
    assertEquals(text + " backward", Arrays.asList(stops), backward(text));
    assertEquals(String.join("", stops), text);
  }

  @Test
  public void devanagari() {
    // Ka, vowel sign I.
    assertStops("\u0915\u093F", "\u0915", "\u093F");
    // Namaste: na, ma, sa, virama, ta, vowel sign E.
    assertStops(
        "\u0928\u092E\u0938\u094D\u0924\u0947",
        "\u0928", "\u092E", "\u0938", "\u094D", "\u0924", "\u0947");
    // Ka with nukta stays one; vowel sign I after it.
    assertStops("\u0915\u093C\u093F", "\u0915\u093C", "\u093F");
    // Kssa conjunct: ka, virama, ssa, vowel sign I.
    assertStops("\u0915\u094D\u0937\u093F", "\u0915", "\u094D", "\u0937", "\u093F");
    // Maa with candrabindu.
    assertStops("\u092E\u093E\u0901", "\u092E", "\u093E", "\u0901");
    // Duhkha: da, vowel sign U, visarga, kha.
    assertStops("\u0926\u0941\u0903\u0916", "\u0926", "\u0941", "\u0903", "\u0916");
    // A Vedic stress sign after a letter.
    assertStops("\u0915\u0951", "\u0915", "\u0951");
  }

  @Test
  public void bengali() {
    assertStops("\u0995\u09BF", "\u0995", "\u09BF");
    // Dda with nukta.
    assertStops("\u09A1\u09BC\u09BE", "\u09A1\u09BC", "\u09BE");
    assertStops("\u0995\u09CD\u09B7", "\u0995", "\u09CD", "\u09B7");
    // Chandrabindu.
    assertStops("\u099A\u09BE\u0981\u09A6", "\u099A", "\u09BE", "\u0981", "\u09A6");
  }

  @Test
  public void gurmukhi() {
    assertStops("\u0A15\u0A3F", "\u0A15", "\u0A3F");
    // Khha written with nukta.
    assertStops("\u0A16\u0A3C", "\u0A16\u0A3C");
    // Main: ma, vowel sign AI, bindi.
    assertStops("\u0A2E\u0A48\u0A02", "\u0A2E", "\u0A48", "\u0A02");
  }

  @Test
  public void gujarati() {
    assertStops("\u0A95\u0ABF", "\u0A95", "\u0ABF");
    // Hun: ha, vowel sign U, anusvara.
    assertStops("\u0AB9\u0AC1\u0A82", "\u0AB9", "\u0AC1", "\u0A82");
    assertStops("\u0A95\u0ABC\u0ABE", "\u0A95\u0ABC", "\u0ABE");
  }

  @Test
  public void odia() {
    assertStops("\u0B15\u0B3F", "\u0B15", "\u0B3F");
    // Mun: ma, vowel sign U, candrabindu.
    assertStops("\u0B2E\u0B41\u0B01", "\u0B2E", "\u0B41", "\u0B01");
    assertStops("\u0B21\u0B3C", "\u0B21\u0B3C");
  }

  @Test
  public void tamil() {
    assertStops("\u0B95\u0BBF", "\u0B95", "\u0BBF");
    // Naan: na, vowel sign AA, nna, pulli.
    assertStops("\u0BA8\u0BBE\u0BA9\u0BCD", "\u0BA8", "\u0BBE", "\u0BA9", "\u0BCD");
    // Ko, one two-part vowel sign.
    assertStops("\u0B95\u0BCA", "\u0B95", "\u0BCA");
  }

  @Test
  public void telugu() {
    assertStops("\u0C15\u0C3F", "\u0C15", "\u0C3F");
    assertStops("\u0C15\u0C4D\u0C37", "\u0C15", "\u0C4D", "\u0C37");
    // Nenu: na, vowel sign EE, na, vowel sign U.
    assertStops("\u0C28\u0C47\u0C28\u0C41", "\u0C28", "\u0C47", "\u0C28", "\u0C41");
  }

  @Test
  public void kannada() {
    assertStops("\u0C95\u0CBF", "\u0C95", "\u0CBF");
    assertStops("\u0C95\u0CCD\u0CB7", "\u0C95", "\u0CCD", "\u0CB7");
    // Fa, pha with nukta.
    assertStops("\u0CAB\u0CBC", "\u0CAB\u0CBC");
  }

  @Test
  public void malayalam() {
    assertStops("\u0D15\u0D3F", "\u0D15", "\u0D3F");
    // Kaar: ka, vowel sign AA, ra, virama.
    assertStops("\u0D15\u0D3E\u0D30\u0D4D", "\u0D15", "\u0D3E", "\u0D30", "\u0D4D");
    // Kka conjunct.
    assertStops("\u0D15\u0D4D\u0D15", "\u0D15", "\u0D4D", "\u0D15");
    // Chillu n written with virama and zero width joiner: the joiner stays with the virama.
    assertStops("\u0D28\u0D4D\u200D", "\u0D28", "\u0D4D\u200D");
    // An atomic chillu is one letter.
    assertStops("\u0D05\u0D35\u0D7B", "\u0D05", "\u0D35", "\u0D7B");
    // Malayalam: ma, la, ya, vowel sign AA, lla, anusvara.
    assertStops(
        "\u0D2E\u0D32\u0D2F\u0D3E\u0D33\u0D02",
        "\u0D2E", "\u0D32", "\u0D2F", "\u0D3E", "\u0D33", "\u0D02");
    // Duhkham: da, vowel sign U, visarga, kha, anusvara.
    assertStops(
        "\u0D26\u0D41\u0D03\u0D16\u0D02", "\u0D26", "\u0D41", "\u0D03", "\u0D16", "\u0D02");
  }

  @Test
  public void sinhala() {
    assertStops("\u0D9A\u0DD2", "\u0D9A", "\u0DD2");
    // Shri: sha, al-lakuna with zero width joiner, ra, vowel sign II.
    assertStops(
        "\u0DC1\u0DCA\u200D\u0DBB\u0DD3", "\u0DC1", "\u0DCA\u200D", "\u0DBB", "\u0DD3");
    // Anusvara.
    assertStops("\u0DC3\u0DD2\u0D82", "\u0DC3", "\u0DD2", "\u0D82");
  }

  @Test
  public void textAroundIndicCharactersMovesAsBefore() {
    assertStops("a \u0D15\u0D3F.", "a", " ", "\u0D15", "\u0D3F", ".");
  }

  /** Texts whose characters are stops as they are without the setting. */
  private static final String[] OTHER_TEXTS = {
    "Hello, world!",
    // Latin with a combining accent, and a letter with two.
    "cafe\u0301 a\u0301\u0323",
    // Emoji with a skin tone, a family, a flag and a keycap.
    "\uD83D\uDC4D\uD83C\uDFFD \uD83D\uDC68\u200D\uD83D\uDC69\u200D\uD83D\uDC67 \uD83C\uDDEE\uD83C\uDDF3 1\uFE0F\u20E3",
    "中文字符 日本語のテキスト 한국어",
    // Arabic with diacritics.
    "\u0645\u064E\u0631\u0652\u062D\u064E\u0628\u064B\u0627",
    // Hebrew with points.
    "\u05E9\u05B8\u05C1\u05DC\u05D5\u05B9\u05DD",
    // Thai with vowel and tone marks.
    "\u0E44\u0E21\u0E48\u0E21\u0E35",
    // Soft hyphen, zero width space, direction marks, byte order mark and word joiner.
    "a\u00ADb a\u200Bb a\u200Eb\u200F \uFEFFa\u2060b",
    // Indic marks after something outside those scripts, such as a dotted circle, stay together.
    "\u25CC\u093F a\u0D3E \u0915\u00AD\u093F",
  };

  @Test
  public void otherTextMovesExactlyAsWithTheSettingOff() {
    for (String text : OTHER_TEXTS) {
      for (int offset = -1; offset <= text.length() + 1; offset++) {
        IndicMarkStops.setOn(false);
        int[] nextOff = characters(text).following(offset);
        int[] previousOff = characters(text).preceding(offset);
        IndicMarkStops.setOn(true);
        assertArrayEquals(text + " next " + offset, nextOff, characters(text).following(offset));
        assertArrayEquals(
            text + " previous " + offset, previousOff, characters(text).preceding(offset));
      }
    }
  }

  @Test
  public void withTheSettingOffIndicCharactersAreWholeAsBefore() {
    IndicMarkStops.setOn(false);
    for (String text :
        new String[] {
          "\u0D15\u0D3E\u0D30\u0D4D", "\u0915\u094D\u0937\u093F", "\u0DC1\u0DCA\u200D\u0DBB\u0DD3"
        }) {
      assertEquals(text, clusters(text), forward(text));
      assertEquals(text, clusters(text), backward(text));
    }
  }

  @Test
  public void fromInsideAStopMovesGoOnAsFromInsideACharacter() {
    IndicMarkStops.setOn(true);
    // a, ka with nukta, vowel sign I. From between ka and the nukta, moves go on as Android's
    // iterators go on from inside a character: forward to the next stop, back to the one before.
    String text = "a\u0915\u093C\u093F";
    assertArrayEquals(new int[] {3, 4}, characters(text).following(2));
    assertArrayEquals(new int[] {0, 1}, characters(text).preceding(2));
  }

  @Test
  public void aMoveBackAfterAMoveForwardReadsTheSameStop() {
    IndicMarkStops.setOn(true);
    String text = "\u0D2E\u0D32\u0D2F\u0D3E\u0D33\u0D02 \u0DC1\u0DCA\u200D\u0DBB\u0DD3";
    int[] range;
    for (int offset = 0; (range = characters(text).following(offset)) != null; offset = range[1]) {
      assertArrayEquals(text + " " + offset, range, characters(text).preceding(range[1]));
    }
  }

  @Test
  public void theScriptsAreFound() {
    assertTrue(IndicMarkStops.hasScripts("abc \u0D15"));
    assertTrue(IndicMarkStops.hasScripts("\u0DC1"));
    assertFalse(IndicMarkStops.hasScripts("Hello \u0E44\u0E21\u0E48"));
    assertFalse(IndicMarkStops.hasScripts(""));
    assertTrue(IndicMarkStops.hasScripts("abc \u0D15"));
  }

  @Test
  public void offByDefault() {
    assertFalse(IndicMarkStops.isOn());
  }
}
