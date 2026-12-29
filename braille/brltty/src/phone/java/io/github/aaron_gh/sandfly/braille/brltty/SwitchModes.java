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

package io.github.aaron_gh.sandfly.braille.brltty;

import androidx.annotation.Nullable;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * The switches of Papenmeier BRAILLEX displays, which stay where they are pushed: rear, centre or
 * front. A switch away from the centre is a mode that the keys pressed with it belong to, such as
 * "BarUp1+LeftSwitchRear". The modes give the bars SandFly commands; keys without one run what
 * they run with the switches centred.
 */
public final class SwitchModes {
  static final String LEFT_REAR = "LeftSwitchRear";
  static final String LEFT_FRONT = "LeftSwitchFront";
  static final String RIGHT_REAR = "RightSwitchRear";
  static final String RIGHT_FRONT = "RightSwitchFront";

  /** The BRLTTY driver code of Papenmeier displays. */
  public static final String DRIVER_CODE = "pm";

  /** Keys that stay pressed while their switch is away from the centre. */
  static final Set<String> SWITCHES =
      new HashSet<>(Arrays.asList(LEFT_REAR, LEFT_FRONT, RIGHT_REAR, RIGHT_FRONT));

  /** A default: a display command, or a screen reader command value. */
  static final class Default {
    final int command;
    @Nullable final String value;

    private Default(int command, @Nullable String value) {
      this.command = command;
      this.value = value;
    }
  }

  private static final Map<String, Default> DEFAULTS = new HashMap<>();

  private static void command(String mode, String key, int command) {
    DEFAULTS.put(mode + " " + key, new Default(command, null));
  }

  private static void value(String mode, String key, String value) {
    DEFAULTS.put(mode + " " + key, new Default(-1, value));
  }

  static {
    // Left switch rear: reading controls, headings and controls.
    command(
        LEFT_REAR,
        "BarUp1",
        BrailleInputEvent.CMD_NAVIGATE_BY_READING_GRANULARITY_OR_ADJUST_READING_CONTROL_BACKWARD);
    command(
        LEFT_REAR,
        "BarDown1",
        BrailleInputEvent.CMD_NAVIGATE_BY_READING_GRANULARITY_OR_ADJUST_READING_CONTROL_FORWARD);
    command(LEFT_REAR, "BarUp2", BrailleInputEvent.CMD_PREVIOUS_READING_CONTROL);
    command(LEFT_REAR, "BarDown2", BrailleInputEvent.CMD_NEXT_READING_CONTROL);
    command(LEFT_REAR, "BarLeft1", BrailleInputEvent.CMD_HEADING_PREVIOUS);
    command(LEFT_REAR, "BarRight1", BrailleInputEvent.CMD_HEADING_NEXT);
    command(LEFT_REAR, "BarLeft2", BrailleInputEvent.CMD_CONTROL_PREVIOUS);
    command(LEFT_REAR, "BarRight2", BrailleInputEvent.CMD_CONTROL_NEXT);
    // Left switch front: search, messages, help and text.
    command(LEFT_FRONT, "BarUp1", BrailleInputEvent.CMD_TOGGLE_SCREEN_SEARCH);
    command(LEFT_FRONT, "BarDown1", BrailleInputEvent.CMD_SHOW_POPUP_MESSAGE_HISTORY);
    command(LEFT_FRONT, "BarUp2", BrailleInputEvent.CMD_HELP);
    command(LEFT_FRONT, "BarDown2", BrailleInputEvent.CMD_BRAILLE_DISPLAY_SETTINGS);
    command(LEFT_FRONT, "BarLeft1", BrailleInputEvent.CMD_NAV_CHARACTER_PREVIOUS);
    command(LEFT_FRONT, "BarRight1", BrailleInputEvent.CMD_NAV_CHARACTER_NEXT);
    command(LEFT_FRONT, "BarLeft2", BrailleInputEvent.CMD_NAV_WORD_PREVIOUS);
    command(LEFT_FRONT, "BarRight2", BrailleInputEvent.CMD_NAV_WORD_NEXT);
    // Right switch rear: lines, scrolling, windows and the first and last item.
    command(RIGHT_REAR, "BarUp1", BrailleInputEvent.CMD_NAV_LINE_PREVIOUS);
    command(RIGHT_REAR, "BarDown1", BrailleInputEvent.CMD_NAV_LINE_NEXT);
    command(RIGHT_REAR, "BarUp2", BrailleInputEvent.CMD_SCROLL_BACKWARD);
    command(RIGHT_REAR, "BarDown2", BrailleInputEvent.CMD_SCROLL_FORWARD);
    command(RIGHT_REAR, "BarLeft1", BrailleInputEvent.CMD_NAV_WINDOW_PREVIOUS);
    command(RIGHT_REAR, "BarRight1", BrailleInputEvent.CMD_NAV_WINDOW_NEXT);
    command(RIGHT_REAR, "BarLeft2", BrailleInputEvent.CMD_NAV_TOP);
    command(RIGHT_REAR, "BarRight2", BrailleInputEvent.CMD_NAV_BOTTOM);
    // Right switch front: keyboard keys.
    value(RIGHT_FRONT, "BarUp1", "PRESS_KEY:DPAD_UP");
    value(RIGHT_FRONT, "BarDown1", "PRESS_KEY:DPAD_DOWN");
    value(RIGHT_FRONT, "BarUp2", "PRESS_KEY:PAGE_UP");
    value(RIGHT_FRONT, "BarDown2", "PRESS_KEY:PAGE_DOWN");
    value(RIGHT_FRONT, "BarLeft1", "PRESS_KEY:DPAD_LEFT");
    value(RIGHT_FRONT, "BarRight1", "PRESS_KEY:DPAD_RIGHT");
    value(RIGHT_FRONT, "BarLeft2", "PRESS_KEY:MOVE_HOME");
    value(RIGHT_FRONT, "BarRight2", "PRESS_KEY:MOVE_END");
  }

  private SwitchModes() {}

  /**
   * Returns the default of {@code keys}, the names of keys pressed together, with switch {@code
   * mode} away from the centre, or null when the mode gives them none.
   */
  @Nullable
  static Default defaultOf(String mode, String keys) {
    return DEFAULTS.get(mode + " " + keys);
  }

  /** Returns the keys, with their switch, that run display command {@code command} by default. */
  public static List<String> keysFor(int command) {
    List<String> keys = new ArrayList<>();
    for (Map.Entry<String, Default> entry : DEFAULTS.entrySet()) {
      if (entry.getValue().value == null && entry.getValue().command == command) {
        keys.add(combination(entry.getKey()));
      }
    }
    return keys;
  }

  /** Returns the keys, with their switch, that run screen reader command {@code value} by default. */
  public static List<String> keysFor(String value) {
    List<String> keys = new ArrayList<>();
    for (Map.Entry<String, Default> entry : DEFAULTS.entrySet()) {
      if (value.equals(entry.getValue().value)) {
        keys.add(combination(entry.getKey()));
      }
    }
    return keys;
  }

  /** Turns "mode keys" into the combination text, as {@link KeyCombinations#join} makes it. */
  private static String combination(String modeAndKeys) {
    String[] parts = modeAndKeys.split(" ", 2);
    return KeyCombinations.join(Arrays.asList(parts[1], parts[0]));
  }
}
