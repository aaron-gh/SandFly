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

import java.util.Locale;

/** Finds text in a note, without regard to case. */
final class TextSearch {
  private TextSearch() {}

  /**
   * The position of the next place of {@code wanted} after {@code from}, or of the previous one
   * before it, or -1. The search goes on from the other end of the text.
   */
  static int find(String text, String wanted, int from, boolean forward) {
    if (wanted.isEmpty() || wanted.length() > text.length()) {
      return -1;
    }
    String haystack = text.toLowerCase(Locale.ROOT);
    String needle = wanted.toLowerCase(Locale.ROOT);
    if (haystack.length() != text.length() || needle.length() != wanted.length()) {
      // Lower case changed the length; search as typed.
      haystack = text;
      needle = wanted;
    }
    if (forward) {
      int found = haystack.indexOf(needle, Math.min(from + 1, haystack.length()));
      return found >= 0 ? found : haystack.indexOf(needle);
    }
    int found = from > 0 ? haystack.lastIndexOf(needle, from - 1) : -1;
    return found >= 0 ? found : haystack.lastIndexOf(needle);
  }
}
