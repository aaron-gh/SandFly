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

import io.github.aaron_gh.sandfly.braille.brailledisplay.R;
import java.util.ArrayList;
import java.util.List;

/**
 * A cell of the braille display that shows the state of SandFly in its dots: a cell at one end of
 * the braille line, or the first status cell of a display that has status cells.
 */
final class StatusCell {

  /** Where the status cell is. */
  enum Position {
    OFF,
    LEFT,
    RIGHT,
    /** The first of the status cells of the display, apart from the braille line. */
    STATUS_CELLS
  }

  /** Routing position of the status cell itself, from {@link #toTextPosition}. */
  static final int STATUS_CELL = -2;

  static final int TEXT_BEFORE = 0x01; // Dot 1
  static final int BROWSE_MODE = 0x02; // Dot 2
  static final int TEXT_AFTER = 0x08; // Dot 4
  static final int CONTRACTED = 0x10; // Dot 5
  static final int SPEECH_OFF = 0x40; // Dot 7
  static final int KEY_MODIFIER = 0x80; // Dot 8

  private static final int[][] DESCRIPTIONS = {
    {TEXT_BEFORE, R.string.bd_status_text_before},
    {TEXT_AFTER, R.string.bd_status_text_after},
    {BROWSE_MODE, R.string.bd_status_browse_mode},
    {CONTRACTED, R.string.bd_status_contracted},
    {SPEECH_OFF, R.string.bd_status_speech_off},
    {KEY_MODIFIER, R.string.bd_status_key_modifier},
  };

  private StatusCell() {}

  /**
   * The position for the setting value ("off", "left" or "right"). A display with status cells
   * uses them; on a multi-line display the status cell is on the first row; a Dot Pad, whose text
   * line is its status cells, has none.
   */
  static Position positionFor(String setting, DisplayLayout layout, int numStatusCells) {
    if (setting == null || "off".equals(setting)) {
      return Position.OFF;
    }
    if (layout.lineOnStatusCells || layout.lineCells < 2) {
      return Position.OFF;
    }
    if (numStatusCells > 0) {
      return Position.STATUS_CELLS;
    }
    return "left".equals(setting) ? Position.LEFT : Position.RIGHT;
  }

  /** Cells of the braille line left for text. */
  static int textCells(Position position, int lineCells) {
    return position == Position.LEFT || position == Position.RIGHT ? lineCells - 1 : lineCells;
  }

  /** The dots of the status cell. */
  static byte dots(
      boolean textBefore,
      boolean textAfter,
      boolean browseMode,
      boolean contracted,
      boolean speechOff,
      boolean keyModifier) {
    int dots = 0;
    if (textBefore) {
      dots |= TEXT_BEFORE;
    }
    if (textAfter) {
      dots |= TEXT_AFTER;
    }
    if (browseMode) {
      dots |= BROWSE_MODE;
    }
    if (contracted) {
      dots |= CONTRACTED;
    }
    if (speechOff) {
      dots |= SPEECH_OFF;
    }
    if (keyModifier) {
      dots |= KEY_MODIFIER;
    }
    return (byte) dots;
  }

  /** The braille line with the status cell at its end: {@code lineCells} cells. */
  static byte[] lineWithStatus(byte[] textCells, byte status, Position position, int lineCells) {
    if (position != Position.LEFT && position != Position.RIGHT) {
      return textCells;
    }
    byte[] line = new byte[lineCells];
    int text = Math.min(textCells.length, lineCells - 1);
    if (position == Position.LEFT) {
      line[0] = status;
      System.arraycopy(textCells, 0, line, 1, text);
    } else {
      System.arraycopy(textCells, 0, line, 0, text);
      line[lineCells - 1] = status;
    }
    return line;
  }

  /**
   * Converts the position of a routing key on the braille line to its position in the text cells,
   * or {@link #STATUS_CELL} for the status cell.
   */
  static int toTextPosition(int routingPosition, Position position, int lineCells) {
    if (position == Position.LEFT) {
      return routingPosition == 0 ? STATUS_CELL : routingPosition - 1;
    }
    if (position == Position.RIGHT && routingPosition == lineCells - 1) {
      return STATUS_CELL;
    }
    return routingPosition;
  }

  /** The descriptions of the dots of {@code status}, in order. */
  static List<Integer> descriptionsOf(byte status) {
    List<Integer> descriptions = new ArrayList<>();
    for (int[] description : DESCRIPTIONS) {
      if ((status & description[0]) != 0) {
        descriptions.add(description[1]);
      }
    }
    return descriptions;
  }
}
