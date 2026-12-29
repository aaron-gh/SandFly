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

import java.util.ArrayList;
import java.util.List;

/**
 * Pages of a long text, so that the braille display shows and translates one page at a time.
 * Pages break at the end of a line; a line longer than a page breaks at a space.
 */
final class TextPages {
  /** Characters in a page, about a page of braille. */
  static final int PAGE_CHARS = 1000;

  private TextPages() {}

  /** The start of each page, the first at 0. */
  static List<Integer> starts(CharSequence text, int pageChars) {
    List<Integer> starts = new ArrayList<>();
    starts.add(0);
    int pageStart = 0;
    int lineStart = 0;
    int length = text.length();
    while (lineStart < length) {
      int lineEnd = lineStart;
      while (lineEnd < length && text.charAt(lineEnd) != '\n') {
        lineEnd++;
      }
      int next = Math.min(lineEnd + 1, length);
      if (next - pageStart > pageChars && lineStart > pageStart) {
        // The line goes on the next page.
        pageStart = lineStart;
        starts.add(pageStart);
      }
      while (next - pageStart > pageChars) {
        // A line longer than a page: break it at the last space that fits.
        int limit = pageStart + pageChars;
        int cut = limit;
        while (cut > pageStart + 1 && text.charAt(cut - 1) != ' ') {
          cut--;
        }
        pageStart = cut > pageStart + 1 ? cut : limit;
        starts.add(pageStart);
      }
      lineStart = next;
    }
    return starts;
  }

  /** The page that {@code position} is on, counted from 0. */
  static int pageOf(List<Integer> starts, int position) {
    int page = 0;
    while (page + 1 < starts.size() && starts.get(page + 1) <= position) {
      page++;
    }
    return page;
  }

  /** Where page {@code page} ends: the start of the next, or the end of the text. */
  static int endOf(List<Integer> starts, int page, int length) {
    return page + 1 < starts.size() ? starts.get(page + 1) : length;
  }
}
