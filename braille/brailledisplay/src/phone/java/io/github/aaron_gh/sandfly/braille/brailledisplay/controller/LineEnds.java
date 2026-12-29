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
 * The cells at the ends of the braille line that don't show text: the status cell, a time pinned
 * to one end, such as the timer's, with a blank cell between it and the text, and the split braille
 * region on the right, after a separator cell.
 */
final class LineEnds {
  /** Routing position of the status cell, from {@link #toTextPosition}. */
  static final int STATUS = -2;

  /** Routing position of the pinned time, from {@link #toTextPosition}. */
  static final int PINNED = -3;

  /** Routing position of the split braille region and its separator, from {@link #toTextPosition}. */
  static final int REGION = -4;

  /** The separator before the split braille region: dots 4 5 6 8, a line down its left side. */
  static final byte SEPARATOR = (byte) 0xB8;

  final int lineCells;
  final StatusCell.Position status;
  final boolean pinLeft;

  /** Cells for the pinned time, or 0 with nothing pinned. */
  final int pinCells;

  /** Cells of the split braille region with its separator, or 0 without one. */
  final int regionCells;

  LineEnds(int lineCells, StatusCell.Position status, boolean pinLeft, int pinCells) {
    this(lineCells, status, pinLeft, pinCells, 0);
  }

  LineEnds(
      int lineCells, StatusCell.Position status, boolean pinLeft, int pinCells, int regionCells) {
    this.lineCells = lineCells;
    this.status = status;
    this.pinLeft = pinLeft;
    // The text keeps at least a cell.
    int statusCells = (status == StatusCell.Position.LEFT || status == StatusCell.Position.RIGHT) ? 1 : 0;
    this.pinCells = pinCells > 0 && lineCells - statusCells - pinCells - 1 >= 1 ? pinCells : 0;
    int pinWithBlank = this.pinCells > 0 ? this.pinCells + 1 : 0;
    // A region needs its separator and a cell.
    this.regionCells =
        regionCells >= 2 && lineCells - statusCells - pinWithBlank - regionCells >= 1
            ? regionCells
            : 0;
  }

  /** Cells of the split braille region's text. */
  int regionTextCells() {
    return regionCells > 0 ? regionCells - 1 : 0;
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
    return (statusRight() ? 1 : 0) + (pinLeft ? 0 : pinWithBlank()) + regionCells;
  }

  int textCells() {
    return lineCells - leftCells() - rightCells();
  }

  boolean isEmpty() {
    return leftCells() == 0 && rightCells() == 0;
  }

  /** The braille line: the text cells with the status cell and the pinned time at their ends. */
  byte[] compose(byte[] text, byte statusDots, byte[] pinned) {
    return compose(text, statusDots, pinned, new byte[0]);
  }

  /** The braille line, with the split braille region's cells after the text. */
  byte[] compose(byte[] text, byte statusDots, byte[] pinned, byte[] region) {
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
      end -= pinWithBlank();
    }
    if (regionCells > 0) {
      int regionStart = end - regionCells;
      line[regionStart] = SEPARATOR;
      System.arraycopy(
          region, 0, line, regionStart + 1, Math.min(region.length, regionTextCells()));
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
    if (!pinLeft && pinCells > 0) {
      if (routing >= right - pinWithBlank()) {
        return PINNED;
      }
      right -= pinWithBlank();
    }
    if (regionCells > 0 && routing >= right - regionCells) {
      return REGION;
    }
    return routing - leftCells();
  }
}
