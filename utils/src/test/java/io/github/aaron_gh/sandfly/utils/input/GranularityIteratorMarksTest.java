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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;

import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.utils.input.GranularityIterator.TextSegmentIterator;
import io.github.aaron_gh.sandfly.utils.output.InvisibleCharacters;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** Moving by character over direction and line break marks, which show and say nothing. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class GranularityIteratorMarksTest {
  /** A name wrapped in isolates, embeddings and direction marks, as apps put around names. */
  private static final String TEXT =
      "⁨‎‪anna‬‎⁩: hi​⁠﻿؜‏!⁦⁩";

  private static TextSegmentIterator characters(String text) {
    return GranularityIterator.getIteratorForGranularity(
        text, AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_CHARACTER);
  }

  private static List<String> forward(String text) {
    TextSegmentIterator iterator = characters(text);
    List<String> found = new ArrayList<>();
    int[] range;
    for (int offset = 0; (range = iterator.following(offset)) != null; offset = range[1]) {
      found.add(text.substring(range[0], range[1]));
    }
    return found;
  }

  private static List<String> backward(String text) {
    TextSegmentIterator iterator = characters(text);
    List<String> found = new ArrayList<>();
    int[] range;
    for (int offset = text.length(); (range = iterator.preceding(offset)) != null; ) {
      found.add(0, text.substring(range[0], range[1]));
      offset = range[0];
    }
    return found;
  }

  private static String withoutMarks(List<String> segments) {
    StringBuilder text = new StringBuilder();
    for (String segment : segments) {
      for (char c : segment.toCharArray()) {
        if (!InvisibleCharacters.isDirectionOrBreakMark(c)) {
          text.append(c);
        }
      }
    }
    return text.toString();
  }

  private static void assertNoMarksOnly(List<String> segments) {
    for (String segment : segments) {
      assertFalse(
          segment, InvisibleCharacters.hasOnlyDirectionOrBreakMarks(segment, 0, segment.length()));
    }
  }

  @Test
  public void movingForwardPassesOverMarks() {
    List<String> segments = forward(TEXT);
    assertNoMarksOnly(segments);
    assertEquals("anna: hi!", withoutMarks(segments));
  }

  @Test
  public void movingBackPassesOverMarks() {
    List<String> segments = backward(TEXT);
    assertNoMarksOnly(segments);
    assertEquals("anna: hi!", withoutMarks(segments));
  }

  @Test
  public void textOfMarksOnlyHasNoCharacters() {
    String marks = "⁨‎⁩";
    assertNull(characters(marks).following(0));
    assertNull(characters(marks).preceding(marks.length()));
  }

  @Test
  public void softHyphensAndJoinersAreStillCharacters() {
    String text = "a­b 👨‍👩 ن‌م";
    assertEquals(text, String.join("", forward(text)));
    assertEquals(text, String.join("", backward(text)));
  }
}
