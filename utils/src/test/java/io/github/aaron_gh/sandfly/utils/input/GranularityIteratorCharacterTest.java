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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.utils.input.GranularityIterator.TextSegmentIterator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** Moving by character over Malayalam, where a letter and its marks are a character each. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class GranularityIteratorCharacterTest {
  private static List<String> characters(String text, boolean forward) {
    TextSegmentIterator characters =
        GranularityIterator.getIteratorForGranularity(
            text, AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_CHARACTER);
    List<String> found = new ArrayList<>();
    int[] range;
    if (forward) {
      for (int offset = 0; (range = characters.following(offset)) != null; offset = range[1]) {
        found.add(text.substring(range[0], range[1]));
      }
    } else {
      for (int offset = text.length(); (range = characters.preceding(offset)) != null; ) {
        found.add(0, text.substring(range[0], range[1]));
        offset = range[0];
      }
    }
    return found;
  }

  private static void assertCharacters(String text, List<String> expected) {
    assertEquals(text, expected, characters(text, true));
    assertEquals(text, expected, characters(text, false));
  }

  @Test
  public void aLetterAndItsMarksAreACharacterEach() {
    // സ, the vowel sign ു, ഖ and the anusvara ം: two clusters, four characters.
    assertCharacters("സുഖം", Arrays.asList("സ", "ു", "ഖ", "ം"));
  }

  @Test
  public void aNuktaIsPartOfTheLetterBeforeIt() {
    // Devanagari क and the nukta ़ make क़, one character, and Bengali য and the nukta ় make য়,
    // one character. Neither composes, so each is kept together by the combining class of the
    // nukta rather than by composition.
    assertCharacters("\u0915\u093C", Arrays.asList("\u0915\u093C"));
    assertCharacters("\u09AF\u09BC", Arrays.asList("\u09AF\u09BC"));
    // In a word, the letter with its nukta is one character and the vowel sign after it another.
    assertCharacters("\u0915\u093C\u093F", Arrays.asList("\u0915\u093C", "\u093F"));
  }

  @Test
  public void aVowelSignIsACharacterOfItsOwn() {
    // ആ, വ, the vowel sign ി, ട and the vowel sign െ.
    assertCharacters("ആവിടെ", Arrays.asList("ആ", "വ", "ി", "ട", "െ"));
  }

  @Test
  public void aChilluIsACharacterOfItsOwn() {
    // ഞ, the vowel sign ാ and the chillu ൻ.
    assertCharacters("ഞാൻ", Arrays.asList("ഞ", "ാ", "ൻ"));
  }

  @Test
  public void everyElementOfALongerWordIsACharacter() {
    // പ, ോ, യ, ി, ര, ു, ന, the virama ്, ന and ോ again.
    assertCharacters(
        "പോയിരുന്നോ",
        Arrays.asList("പ", "ോ", "യ", "ി", "ര", "ു", "ന", "്", "ന", "ോ"));
  }

  @Test
  public void aViramaIsACharacterOfItsOwn() {
    // ക, the virama ്, and the ക it joins: three characters.
    assertCharacters("ക്ക", Arrays.asList("ക", "്", "ക"));
  }

  @Test
  public void aTwoPartVowelIsOneCharacter() {
    // ോ is one code point, and the same sign written as േ and ാ is one character too.
    assertCharacters("പോ", Arrays.asList("പ", "ോ"));
    assertCharacters("പോ", Arrays.asList("പ", "ോ"));
  }

  @Test
  public void aLetterOfAnotherScriptKeepsItsWholeCluster() {
    // A Latin letter and the accent after it are one character, as they are for the app: the change
    // is for the Brahmic scripts, whose words end in marks.
    assertCharacters("e\u0301", Arrays.asList("e\u0301"));
  }

  @Test
  public void aJoinerIsNotAStopOfItsOwn() {
    // A zero width non-joiner and a variation selector belong to the character before them, and are
    // never a silent stop.
    for (String character : characters("a\u200Cb", true)) {
      assertFalse(character, character.equals("\u200C"));
    }
    for (String character : characters("1\uFE0F", true)) {
      assertFalse(character, character.equals("\uFE0F"));
    }
  }

  @Test
  public void latinLettersAreACharacterEach() {
    assertCharacters("ab", Arrays.asList("a", "b"));
  }

  @Test
  public void anEmojiIsNotSplitIntoItsSurrogateHalves() {
    // The thumb and its skin tone are one cluster on some platforms and two on others, and neither
    // is a letter, so neither is split further. What must never happen is half a surrogate pair.
    List<String> found = characters("a\uD83D\uDC4D\uD83C\uDFFBb", true);
    assertEquals("a", found.get(0));
    assertEquals("b", found.get(found.size() - 1));
    for (String character : found) {
      assertFalse(
          character, character.length() == 1 && Character.isSurrogate(character.charAt(0)));
    }
  }
}
