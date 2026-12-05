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

import android.graphics.Rect;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** Checks the lines of text that moves by line go through. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public final class TextLinesTest {

  private static final String TEXT = "one two three\n\nfour";

  /** "one two " and "three" are lines, and the app gives line breaks no location. */
  private static List<Rect> locations() {
    List<Rect> locations = new ArrayList<>();
    for (int i = 0; i < TEXT.length(); i++) {
      int line = i < 8 ? 0 : i < 14 ? 1 : 3;
      locations.add(
          TEXT.charAt(i) == '\n' ? null : new Rect(i * 10, line * 40, i * 10 + 10, line * 40 + 40));
    }
    return locations;
  }

  private static List<String> read(TextLines lines, String text, boolean forward) {
    List<String> read = new ArrayList<>();
    int cursor = forward ? 0 : text.length();
    while (true) {
      int[] range = forward ? lines.following(cursor) : lines.preceding(cursor);
      if (range == null) {
        return read;
      }
      read.add(text.substring(range[0], range[1]));
      cursor = forward ? range[1] : range[0];
    }
  }

  @Test
  public void linesAreTheSameInBothDirections() {
    TextLines lines = new TextLines(TEXT, TextLines.tops(TEXT, locations(), 200, 160, 1));
    assertEquals(List.of("one two ", "three", "\n", "four"), read(lines, TEXT, true));
    assertEquals(List.of("four", "\n", "three", "one two "), read(lines, TEXT, false));
  }

  @Test
  public void fromTheMiddleOfALineTheRestIsRead() {
    TextLines lines = new TextLines(TEXT, TextLines.tops(TEXT, locations(), 200, 160, 1));
    assertEquals("two ", TEXT.substring(lines.following(4)[0], lines.following(4)[1]));
    assertEquals("one ", TEXT.substring(lines.preceding(4)[0], lines.preceding(4)[1]));
  }

  @Test
  public void withoutLocationsLinesEndAtLineBreaks() {
    TextLines lines = new TextLines(TEXT, TextLines.tops(TEXT, new ArrayList<>(), 200, 160, 2));
    assertEquals(List.of("one two three", "\n", "four"), read(lines, TEXT, true));
  }

  private static List<String> unscaled(int width, int height) {
    String text = "one two three four";
    List<Rect> locations = new ArrayList<>();
    for (int i = 0; i < text.length(); i++) {
      locations.add(new Rect(i * 5, 0, i * 5 + 5, 10));
    }
    return read(new TextLines(text, TextLines.tops(text, locations, width, height, 2)), text, true);
  }

  @Test
  public void textLaidOutWithoutTheDisplaysScaleIsWrapped() {
    assertEquals(List.of("one two ", "three four"), unscaled(/* width= */ 100, /* height= */ 40));
  }

  @Test
  public void textOnOneLineIsNotWrapped() {
    assertEquals(List.of("one two three four"), unscaled(/* width= */ 100, /* height= */ 20));
    assertEquals(List.of("one two three four"), unscaled(/* width= */ 400, /* height= */ 44));
  }
}
