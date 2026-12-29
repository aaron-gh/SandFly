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

/** Cursor positions for moving by word and by line in text. Each returns -1 when there is none. */
final class TextMoves {
  private TextMoves() {}

  /** The start of the next word after {@code position}. */
  static int nextWord(CharSequence text, int position) {
    int i = position;
    while (i < text.length() && !Character.isWhitespace(text.charAt(i))) {
      i++;
    }
    while (i < text.length() && Character.isWhitespace(text.charAt(i))) {
      i++;
    }
    return i < text.length() ? i : -1;
  }

  /** The start of the word before {@code position}, or of the word it is in. */
  static int previousWord(CharSequence text, int position) {
    int i = Math.min(position, text.length());
    while (i > 0 && Character.isWhitespace(text.charAt(i - 1))) {
      i--;
    }
    if (i == 0) {
      return -1;
    }
    while (i > 0 && !Character.isWhitespace(text.charAt(i - 1))) {
      i--;
    }
    return i == position ? -1 : i;
  }

  static int lineStart(CharSequence text, int position) {
    int i = Math.min(position, text.length());
    while (i > 0 && text.charAt(i - 1) != '\n') {
      i--;
    }
    return i;
  }

  static int lineEnd(CharSequence text, int position) {
    int i = Math.max(0, position);
    while (i < text.length() && text.charAt(i) != '\n') {
      i++;
    }
    return i;
  }

  /** The start of the next line. */
  static int nextLine(CharSequence text, int position) {
    int end = lineEnd(text, position);
    return end < text.length() ? end + 1 : -1;
  }

  /** The start of the previous line. */
  static int previousLine(CharSequence text, int position) {
    int start = lineStart(text, position);
    return start == 0 ? -1 : lineStart(text, start - 1);
  }
}
