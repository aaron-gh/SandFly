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

/**
 * The cells at the ends of the braille line that don't show text: the status cell, and a time
 * pinned to one end, such as the timer's, with a blank cell between it and the text.
 */
final class LineEnds {
  /** Routing position of the status cell, from {@link #toTextPosition}. */
  static final int STATUS = -2;

  /** Routing position of the pinned time, from {@link #toTextPosition}. */
  static final int PINNED = -3;

  final int lineCells;
  final StatusCell.Position status;
  final boolean pinLeft;

  /** Cells for the pinned time, or 0 with nothing pinned. */
  final int pinCells;

  LineEnds(int lineCells, StatusCell.Position status, boolean pinLeft, int pinCells) {
    this.lineCells = lineCells;
    this.status = status;
    this.pinLeft = pinLeft;
    // The text keeps at least a cell.
    int statusCells = (status == StatusCell.Position.LEFT || status == StatusCell.Position.RIGHT) ? 1 : 0;
    this.pinCells = pinCells > 0 && lineCells - statusCells - pinCells - 1 >= 1 ? pinCells : 0;
  }

  private boolean statusLeft() {
    return status == StatusCell.Position.LEFT;
  }

  private boolean statusRight() {
    return status == StatusCell.Position.RIGHT;
  }

  /** The pinned time and the blank cell after or before it. */
  private int pinWithBlank() {
    return pinCells > 0 ? pinCells + 1 : 0;
  }

  int leftCells() {
    return (statusLeft() ? 1 : 0) + (pinLeft ? pinWithBlank() : 0);
  }

  int rightCells() {
    return (statusRight() ? 1 : 0) + (pinLeft ? 0 : pinWithBlank());
  }

  int textCells() {
    return lineCells - leftCells() - rightCells();
  }

  boolean isEmpty() {
    return leftCells() == 0 && rightCells() == 0;
  }

  /** The braille line: the text cells with the status cell and the pinned time at their ends. */
  byte[] compose(byte[] text, byte statusDots, byte[] pinned) {
    if (isEmpty()) {
      return text;
    }
    byte[] line = new byte[lineCells];
    int position = 0;
    if (statusLeft()) {
      line[position++] = statusDots;
    }
    if (pinLeft && pinCells > 0) {
      System.arraycopy(pinned, 0, line, position, Math.min(pinned.length, pinCells));
      position += pinCells + 1;
    }
    System.arraycopy(text, 0, line, position, Math.min(text.length, textCells()));
    int end = lineCells;
    if (statusRight()) {
      line[--end] = statusDots;
    }
    if (!pinLeft && pinCells > 0) {
      // Right-aligned, so that the time ends at the end of the line.
      int length = Math.min(pinned.length, pinCells);
      System.arraycopy(pinned, 0, line, end - length, length);
    }
    return line;
  }

  /**
   * The text cell of a routing key on the braille line, or {@link #STATUS} or {@link #PINNED} for
   * those cells.
   */
  int toTextPosition(int routing) {
    int left = 0;
    if (statusLeft()) {
      if (routing == 0) {
        return STATUS;
      }
      left = 1;
    }
    if (pinLeft && pinCells > 0 && routing < left + pinWithBlank()) {
      return PINNED;
    }
    int right = lineCells;
    if (statusRight()) {
      if (routing == lineCells - 1) {
        return STATUS;
      }
      right--;
    }
    if (!pinLeft && pinCells > 0 && routing >= right - pinWithBlank()) {
      return PINNED;
    }
    return routing - leftCells();
  }
}
