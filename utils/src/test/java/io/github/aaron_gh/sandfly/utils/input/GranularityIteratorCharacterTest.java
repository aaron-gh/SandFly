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

  @Test
  public void aLetterAndItsMarksAreACharacterEach() {
    // സ, the vowel sign ു, ഖ and the anusvara ം: two clusters, four characters.
    List<String> expected = Arrays.asList("സ", "ു", "ഖ", "ം");
    assertEquals(expected, characters("സുഖം", true));
    assertEquals(expected, characters("സുഖം", false));
  }

  @Test
  public void aViramaIsACharacterOfItsOwn() {
    // ക, the virama ്, and the ക it joins: three characters.
    List<String> expected = Arrays.asList("ക", "്", "ക");
    assertEquals(expected, characters("ക്ക", true));
    assertEquals(expected, characters("ക്ക", false));
  }

  @Test
  public void latinLettersAreACharacterEach() {
    assertEquals(Arrays.asList("a", "b"), characters("ab", true));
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
