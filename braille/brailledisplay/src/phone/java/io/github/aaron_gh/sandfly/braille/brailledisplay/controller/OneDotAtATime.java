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

import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.CMD_BRAILLE_KEY;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.DOTS_WITH_BACKSPACE;
import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.DOTS_WITH_SPACE;

import androidx.annotation.Nullable;
import io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent;

/**
 * Building cells one dot at a time on a braille display: the dots of each press add to the cell,
 * or come off it when pressed again, and Space types it. Dot 7 clears a cell being built; with none, dot 7 and dot 8 keep their
 * commands. Space with dots isn't changed.
 */
final class OneDotAtATime {
  private static final int DOT_7 = 0x40;
  private static final int DOT_8 = 0x80;

  /** What happened to a key press. */
  enum Result {
    /** The press goes on as it is. */
    PASS,
    /** The dots were added to the cell. */
    ADDED,
    /** The cell being built was cleared. */
    CLEARED,
    /** The cell is entered: {@link #take} gives it. */
    ENTER
  }

  private int pending;

  /** Handles a key press. */
  Result onKey(BrailleInputEvent raw) {
    if (raw.getCommand() != CMD_BRAILLE_KEY
        || (raw.getArgument() & (DOTS_WITH_SPACE | DOTS_WITH_BACKSPACE)) != 0) {
      return Result.PASS;
    }
    int dots = raw.getArgument() & 0xFF;
    if (dots == 0) {
      // Space alone.
      return pending == 0 ? Result.PASS : Result.ENTER;
    }
    if (pending == 0 && (dots == DOT_7 || dots == DOT_8)) {
      return Result.PASS;
    }
    if (dots == DOT_7) {
      pending = 0;
      return Result.CLEARED;
    }
    // Pressing a dot again takes it away, as on the braille keyboard.
    pending ^= dots;
    return Result.ADDED;
  }

  /** The dots of the cell being built. */
  int pending() {
    return pending;
  }

  /** The cell to enter, as the key press of its dots, and starts a new cell. */
  @Nullable
  BrailleInputEvent take(long eventTime) {
    if (pending == 0) {
      return null;
    }
    BrailleInputEvent event = new BrailleInputEvent(CMD_BRAILLE_KEY, pending, eventTime);
    pending = 0;
    return event;
  }

  void clear() {
    pending = 0;
  }
}
