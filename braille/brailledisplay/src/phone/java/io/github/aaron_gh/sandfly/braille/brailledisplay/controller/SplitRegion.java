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
package io.github.aaron_gh.sandfly.braille.brailledisplay.controller;

import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.wrapping.RowWrapper;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleWord;
import java.util.Collections;

/**
 * The text of split braille: the part of the display that shows speech or captions while the rest
 * shows the screen. It shows a window of its cells, broken at words: the start of the text, or for
 * captions the end that fits, and a routing key on it moves on to the next window.
 */
final class SplitRegion {
  private BrailleWord cells = new BrailleWord();

  /** The first cell shown, when not following the end. */
  private int start;

  /** Whether the end of the text shows, as for captions that grow at their end. */
  private boolean followEnd;

  /** Shows new text from its start, or with {@code followEnd} its end. */
  void setText(BrailleWord newCells, boolean followEnd) {
    cells = newCells;
    start = 0;
    this.followEnd = followEnd;
  }

  /** The cells to show in {@code width} cells, blank after the text. */
  byte[] cells(int width) {
    byte[] shown = new byte[Math.max(0, width)];
    if (width <= 0 || cells.isEmpty()) {
      return shown;
    }
    int first = followEnd ? endStart(cells, width) : Math.min(start, cells.size());
    int[] range = window(cells, first, width);
    if (range != null) {
      byte[] part = cells.subword(range[0], range[1]).toByteArray();
      System.arraycopy(part, 0, shown, 0, Math.min(part.length, width));
    }
    return shown;
  }

  /** Moves on to the next window of the text, or back to its start after the end. */
  void advance(int width) {
    if (width <= 0 || cells.isEmpty()) {
      return;
    }
    int first = followEnd ? endStart(cells, width) : start;
    followEnd = false;
    int[] range = window(cells, first, width);
    int next = range == null ? cells.size() : range[1];
    while (next < cells.size() && cells.get(next).isEmpty()) {
      next++;
    }
    start = next >= cells.size() ? 0 : next;
  }

  /** The range of cells from {@code first} that fits {@code width}, broken at a word, or null. */
  private static int[] window(BrailleWord cells, int first, int width) {
    RowWrapper.Result result =
        RowWrapper.wrap(cells, Collections.emptySet(), first, width, /* maxRows= */ 1);
    return result.rows.isEmpty() ? null : result.rows.get(0);
  }

  /** The first cell of the end of {@code cells} that fits {@code width}, at the start of a word. */
  static int endStart(BrailleWord cells, int width) {
    int size = cells.size();
    if (size <= width) {
      return 0;
    }
    for (int i = size - width; i < size; i++) {
      boolean wordStart = !cells.get(i).isEmpty() && (i == 0 || cells.get(i - 1).isEmpty());
      if (wordStart) {
        return i;
      }
    }
    // One word longer than the width: its end.
    return size - width;
  }
}
