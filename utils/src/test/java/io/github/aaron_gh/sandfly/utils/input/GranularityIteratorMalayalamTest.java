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

import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.utils.input.GranularityIterator.TextSegmentIterator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** Moving by word over Malayalam, whose words end in a vowel sign, a virama or an anusvara. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class GranularityIteratorMalayalamTest {
  private static final String TEXT = "ഇത് ഒരു വാക്യമാണ്. അടുത്തത്!";

  private static List<String> wordsForward() {
    TextSegmentIterator words =
        GranularityIterator.getIteratorForGranularity(
            TEXT, AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_WORD);
    List<String> found = new ArrayList<>();
    int[] range;
    for (int offset = 0; (range = words.following(offset)) != null; offset = range[1]) {
      found.add(TEXT.substring(range[0], range[1]));
    }
    return found;
  }

  private static List<String> wordsBackward() {
    TextSegmentIterator words =
        GranularityIterator.getIteratorForGranularity(
            TEXT, AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_WORD);
    List<String> found = new ArrayList<>();
    int[] range;
    for (int offset = TEXT.length(); (range = words.preceding(offset)) != null; ) {
      found.add(0, TEXT.substring(range[0], range[1]));
      offset = range[0];
    }
    return found;
  }

  @Test
  public void wordsEndInCombiningMarks() {
    List<String> expected = Arrays.asList("ഇത്", "ഒരു", "വാക്യമാണ്", "അടുത്തത്");
    assertEquals(expected, wordsForward());
    assertEquals(expected, wordsBackward());
  }
}
