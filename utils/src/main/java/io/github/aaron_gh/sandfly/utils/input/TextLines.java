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

import android.graphics.Rect;
import io.github.aaron_gh.sandfly.utils.input.GranularityIterator.TextSegmentIterator;
import java.util.Arrays;
import java.util.List;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Moves through the lines of text as they are on the screen. A line ends at a line break, which
 * isn't part of it, or where the next character is lower. An empty line is its line break.
 *
 * <p>From the middle of a line, the next segment is the rest of the line and the previous segment
 * is the line up to the cursor.
 */
final class TextLines implements TextSegmentIterator {

  /** The position of a character that isn't on the screen. */
  static final int UNKNOWN = Integer.MIN_VALUE;

  /** How much the scale of text can differ from that of the display, as its size is rounded. */
  private static final float MIN_SCALE = 0.85f;

  private static final float MAX_SCALE = 1.5f;

  private final String text;

  /** Whether a line starts at each character. */
  private final boolean[] starts;

  /** {@code tops} has the position of each character from the top, or {@link #UNKNOWN}. */
  TextLines(String text, int[] tops) {
    this.text = text;
    starts = new boolean[text.length()];
    int first = -1;
    int last = -1;
    for (int i = 0; i < text.length(); i++) {
      if (tops[i] != UNKNOWN) {
        first = first < 0 ? i : first;
        last = i;
      }
    }
    int top = UNKNOWN;
    for (int i = 0; i < text.length(); i++) {
      boolean afterBreak = i == 0 || text.charAt(i - 1) == '\n';
      // The app gives no position to some characters within a line, such as parts of an emoji.
      boolean lower = top != UNKNOWN && tops[i] != UNKNOWN && tops[i] > top;
      boolean edgeOfScreen = last >= 0 && (i == first || i == last + 1);
      starts[i] = afterBreak || ((lower || edgeOfScreen) && text.charAt(i) != '\n');
      if (tops[i] != UNKNOWN) {
        top = tops[i];
      }
    }
  }

  /**
   * The position of each character of {@code text} from the top, from the {@code locations} that
   * the app gives for them, null or missing for characters that aren't on the screen.
   *
   * <p>Jetpack Compose 1.10 lays out plain text again to answer, without the {@code scale} of the
   * display and font, in which it is too small to wrap as it does on the screen. Where the item has
   * the size of the text wrapped at about that scale, the text is wrapped here.
   */
  static int[] tops(
      String text, List<@Nullable Rect> locations, int width, int height, float scale) {
    int[] tops = new int[text.length()];
    Arrays.fill(tops, UNKNOWN);
    for (int i = 0; i < Math.min(tops.length, locations.size()); i++) {
      @Nullable Rect location = locations.get(i);
      if (location != null) {
        tops[i] = location.top;
      }
    }
    int @Nullable [] wrapped =
        scale > 1 && locations.size() >= tops.length
            ? wrapToSize(text, locations, width, height, scale)
            : null;
    return wrapped != null ? wrapped : tops;
  }

  /**
   * The line of each character of {@code text} when it is enlarged until its lines fill {@code
   * width} and {@code height}, or null when that takes a scale unlike that of the display.
   */
  private static int @Nullable [] wrapToSize(
      String text, List<@Nullable Rect> locations, int width, int height, float scale) {
    int lineHeight = 0;
    for (@Nullable Rect location : locations) {
      lineHeight = Math.max(lineHeight, location == null ? 0 : location.height());
    }
    if (lineHeight == 0) {
      return null;
    }
    int most = (int) (height / (lineHeight * scale * MIN_SCALE));
    for (int count = (int) Math.ceil(height / (lineHeight * scale * MAX_SCALE));
        count <= most;
        count++) {
      int[] lines = wrap(text, locations, width * count * lineHeight / (float) height);
      if (lines.length > 0 && lines[lines.length - 1] == count - 1) {
        return lines;
      }
    }
    return null;
  }

  /** The line of each character of {@code text} in a {@code width}. */
  private static int[] wrap(String text, List<@Nullable Rect> locations, float width) {
    int[] lines = new int[text.length()];
    int line = 0;
    int lineStart = 0;
    int wordStart = 0;
    for (int i = 0; i < text.length(); i++) {
      char c = text.charAt(i);
      @Nullable Rect location = locations.get(i);
      @Nullable Rect first = locations.get(lineStart);
      if (location != null
          && first != null
          && !Character.isWhitespace(c)
          && wordStart > lineStart
          && location.right - first.left > width) {
        line++;
        lineStart = wordStart;
        Arrays.fill(lines, wordStart, i, line);
      }
      lines[i] = line;
      if (Character.isWhitespace(c)) {
        wordStart = i + 1;
      }
      if (c == '\n' && i + 1 < text.length()) {
        line++;
        lineStart = i + 1;
      }
    }
    return lines;
  }

  @Override
  public int @Nullable [] following(int current) {
    int start = Math.max(current, 0);
    // At the end of a line, its line break is passed over.
    if (start < text.length() && text.charAt(start) == '\n' && !starts[start]) {
      start++;
    }
    if (start >= text.length()) {
      return null;
    }
    int end = start + 1;
    if (text.charAt(start) != '\n') {
      while (end < text.length() && text.charAt(end) != '\n' && !starts[end]) {
        end++;
      }
    }
    return new int[] {start, end};
  }

  @Override
  public int @Nullable [] preceding(int current) {
    int end = Math.min(current, text.length());
    if (end <= 0) {
      return null;
    }
    if (text.charAt(end - 1) == '\n') {
      if (starts[end - 1]) {
        // An empty line.
        return new int[] {end - 1, end};
      }
      end--;
    }
    int start = end - 1;
    while (start > 0 && !starts[start]) {
      start--;
    }
    return new int[] {start, end};
  }
}
