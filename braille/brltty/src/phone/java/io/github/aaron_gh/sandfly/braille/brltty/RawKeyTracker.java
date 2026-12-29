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
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Gives the keys of a display commands in SandFly instead of BRLTTY's key tables. A combination is
 * every key pressed from the first press until all keys are released.
 *
 * <ul>
 *   <li>Braille keyboard keys with dots, with or without Space or Backspace, are dots: {@link
 *       BrailleInputEvent#CMD_BRAILLE_KEY}, which SandFly gives its commands.
 *   <li>A key of a group alone, such as a routing key, runs the command the display's key map gives
 *       the group, with the key's number as argument; held, its long-press command.
 *   <li>Other keys are a {@link BrailleInputEvent#CMD_KEY_COMBINATION}, for SandFly to run what the
 *       user assigned to them, or the command of the display's key map.
 *   <li>Space alone types a space unless the key map gives it a command.
 * </ul>
 *
 * <p>Results are encoded as {@code (argument << 16) | command}, as BRLTTY's commands are.
 */
final class RawKeyTracker {
  /** How long a group key is held for its long-press command, and keys for their first repeat. */
  static final long LONG_PRESS_MS = 500;

  /** How often held keys repeat after the first repeat. */
  static final long REPEAT_INTERVAL_MS = 100;

  /** Keyboard keys that repeat while the display keys that press them are held. */
  private static final Set<String> REPEATED_KEYS =
      new java.util.HashSet<>(
          java.util.Arrays.asList(
              "PRESS_KEY:DPAD_UP",
              "PRESS_KEY:DPAD_DOWN",
              "PRESS_KEY:DPAD_LEFT",
              "PRESS_KEY:DPAD_RIGHT",
              "PRESS_KEY:PAGE_UP",
              "PRESS_KEY:PAGE_DOWN"));

  /** Key map commands that repeat while their keys are held, as BRLTTY's autorepeat did. */
  private static final Set<Integer> REPEATED_COMMANDS =
      new java.util.HashSet<>(
          java.util.Arrays.asList(
              BrailleInputEvent.CMD_NAV_LINE_PREVIOUS,
              BrailleInputEvent.CMD_NAV_LINE_NEXT,
              BrailleInputEvent.CMD_NAV_ITEM_PREVIOUS,
              BrailleInputEvent.CMD_NAV_ITEM_NEXT,
              BrailleInputEvent.CMD_NAV_CHARACTER_PREVIOUS,
              BrailleInputEvent.CMD_NAV_CHARACTER_NEXT,
              BrailleInputEvent.CMD_NAV_WORD_PREVIOUS,
              BrailleInputEvent.CMD_NAV_WORD_NEXT,
              BrailleInputEvent.CMD_KEY_DEL,
              BrailleInputEvent.CMD_KEY_DEL_SEPARATE_KEY));

  private static final int GROUP = 0xFF;
  private static final int DOTS = 0xFF;
  private static final int SPACE = BrailleInputEvent.DOTS_WITH_SPACE;
  private static final int BACKSPACE = BrailleInputEvent.DOTS_WITH_BACKSPACE;
  /** Enter, which doesn't repeat. */
  private static final int DOT8 = 0x80;

  /** Names of single keys, by key value (group << 8 | number). */
  private final Map<Integer, String> keyNames = new HashMap<>();
  /** Names of groups of keys, such as the routing keys, by group. */
  private final Map<Integer, String> groupNames = new HashMap<>();
  /** Dots, Space and Backspace bits of braille keyboard keys, by key value. */
  private final Map<Integer, Integer> keyboardBits = new HashMap<>();
  /** Commands of the key map, by combination text; long-press commands apart. */
  private final Map<String, Integer> commands = new HashMap<>();
  private final Map<String, Integer> longPressCommands = new HashMap<>();
  private final int textCells;

  private final Set<Integer> pressed = new LinkedHashSet<>();
  /** Papenmeier switches away from the centre, by name: a mode, not keys of a combination. */
  private final Set<String> switches = new TreeSet<>();
  private final Set<Integer> combination = new TreeSet<>();
  private long firstPressMs;
  private boolean longPressDone;
  /** When the held keys repeat next; 0 before the first repeat. */
  private long nextRepeatMs;
  private final ArrayDeque<Integer> results = new ArrayDeque<>();

  /**
   * @param names lines "group number keyboardBits name"; number 255 names a group
   * @param bindings the display's key map
   */
  RawKeyTracker(String[] names, BrailleKeyBinding[] bindings, int textCells) {
    this.textCells = textCells;
    for (String line : names) {
      String[] parts = line.split(" ", 4);
      if (parts.length < 4) {
        continue;
      }
      try {
        int group = Integer.parseInt(parts[0]);
        int number = Integer.parseInt(parts[1]);
        int bits = Integer.parseInt(parts[2]);
        if (number == GROUP) {
          groupNames.put(group, parts[3]);
        } else {
          int value = group << 8 | number;
          keyNames.put(value, parts[3]);
          if (bits != 0) {
            keyboardBits.put(value, bits);
          }
        }
      } catch (NumberFormatException e) {
        // Skipped.
      }
    }
    for (BrailleKeyBinding binding : bindings) {
      String keys = KeyCombinations.join(java.util.Arrays.asList(binding.getKeyNames()));
      Map<String, Integer> map = binding.isLongPress() ? longPressCommands : commands;
      if (!map.containsKey(keys)) {
        map.put(keys, binding.getCommand());
      }
    }
  }

  /** Takes a key press or release of key value {@code value} at {@code now}. */
  void onKey(int value, boolean press, long now) {
    String name = keyNames.get(value);
    if (name != null && SwitchModes.SWITCHES.contains(name)) {
      if (press) {
        switches.add(name);
      } else {
        switches.remove(name);
      }
      return;
    }
    if (press) {
      if (pressed.isEmpty()) {
        combination.clear();
        longPressDone = false;
        nextRepeatMs = 0;
        firstPressMs = now;
      }
      pressed.add(value);
      combination.add(value);
      return;
    }
    pressed.remove(value);
    if (pressed.isEmpty() && !combination.isEmpty()) {
      if (!longPressDone) {
        finish(/* longPress= */ false);
      }
      combination.clear();
    }
  }

  /**
   * Returns how long after {@code now} the held keys run their long-press command or repeat, or -1
   * when they do neither.
   */
  long longPressDelay(long now) {
    if (pressed.isEmpty() || pressed.size() != combination.size()) {
      return -1;
    }
    if (!longPressDone && longPressCommandOfHeld() >= 0) {
      return Math.max(0, firstPressMs + LONG_PRESS_MS - now);
    }
    if (repeats()) {
      long due = nextRepeatMs == 0 ? firstPressMs + LONG_PRESS_MS : nextRepeatMs;
      return Math.max(0, due - now);
    }
    return -1;
  }

  /** Runs the long-press command of the held keys, or repeats them, once it is time. */
  void checkLongPress(long now) {
    if (longPressDelay(now) != 0) {
      return;
    }
    if (!longPressDone && longPressCommandOfHeld() >= 0) {
      finish(/* longPress= */ true);
    } else {
      finish(/* longPress= */ false);
      nextRepeatMs = now + REPEAT_INTERVAL_MS;
    }
    longPressDone = true;
  }

  /** Returns whether the held keys repeat: dots that type, and keys whose command repeats. */
  private boolean repeats() {
    int result = resultOf(/* longPress= */ false);
    if (result < 0) {
      return false;
    }
    int command = result & 0xFFFF;
    int argument = result >>> 16;
    if (command == BrailleInputEvent.CMD_BRAILLE_KEY) {
      return (argument & DOTS) != 0 && (argument & (SPACE | BACKSPACE | DOT8)) == 0;
    }
    if (command == BrailleInputEvent.CMD_KEY_COMBINATION) {
      String value = KeyCombinations.defaultValueOf(argument);
      return REPEATED_COMMANDS.contains(KeyCombinations.defaultCommandOf(argument))
          || (value != null && REPEATED_KEYS.contains(value));
    }
    return false;
  }

  /** Returns the next result, or -1. */
  int poll() {
    Integer result = results.poll();
    return result == null ? -1 : result;
  }

  boolean hasResults() {
    return !results.isEmpty();
  }

  private int longPressCommandOfHeld() {
    if (combination.size() != 1) {
      return -1;
    }
    int value = combination.iterator().next();
    if (keyNames.containsKey(value)) {
      return -1;
    }
    String group = groupNames.get(value >> 8);
    Integer command = group == null ? null : longPressCommands.get(group);
    return command == null ? -1 : command;
  }

  private void finish(boolean longPress) {
    int result = resultOf(longPress);
    if (result >= 0) {
      results.add(result);
    }
  }

  /** Returns what the combination runs, encoded as results are, or -1 for nothing. */
  private int resultOf(boolean longPress) {
    int bits = 0;
    boolean allKeyboard = true;
    List<String> names = new ArrayList<>();
    int groupNumber = -1;
    for (int value : combination) {
      Integer keyBits = keyboardBits.get(value);
      if (keyBits == null) {
        allKeyboard = false;
      } else {
        bits |= keyBits;
      }
      String name = keyNames.get(value);
      if (name == null) {
        name = groupNames.get(value >> 8);
        if (groupNumber < 0) {
          groupNumber = value & 0xFF;
        }
      }
      if (name == null) {
        return -1;
      }
      names.add(name);
    }
    if (allKeyboard && (bits & DOTS) != 0) {
      return encode(BrailleInputEvent.CMD_BRAILLE_KEY, bits & (DOTS | SPACE | BACKSPACE));
    }
    String keys = KeyCombinations.join(names);
    if (combination.size() == 1 && groupNumber >= 0) {
      Integer command = (longPress ? longPressCommands : commands).get(keys);
      return command == null ? -1 : groupCommand(command, groupNumber);
    }
    if (!commands.containsKey(keys) && allKeyboard) {
      return bits == SPACE ? encode(BrailleInputEvent.CMD_BRAILLE_KEY, 0) : -1;
    }
    Integer command = commands.get(keys);
    if (!switches.isEmpty()) {
      // A switch away from the centre is a mode: the keys run its command, or else their own.
      SwitchModes.Default modeDefault =
          switches.size() == 1 ? SwitchModes.defaultOf(switches.iterator().next(), keys) : null;
      List<String> withSwitches = new ArrayList<>(names);
      withSwitches.addAll(switches);
      String modeKeys = KeyCombinations.join(withSwitches);
      if (modeDefault != null) {
        return encode(
            BrailleInputEvent.CMD_KEY_COMBINATION,
            KeyCombinations.indexOf(modeKeys, groupNumber, modeDefault.command, modeDefault.value));
      }
      return encode(
          BrailleInputEvent.CMD_KEY_COMBINATION,
          KeyCombinations.indexOf(modeKeys, groupNumber, command == null ? -1 : command));
    }
    return encode(
        BrailleInputEvent.CMD_KEY_COMBINATION,
        KeyCombinations.indexOf(keys, groupNumber, command == null ? -1 : command));
  }

  /** Returns the command of a group key: past the text cells, a routing key acts on the current item. */
  private static int groupCommand(int command, int number, int textCells) {
    if (number >= textCells) {
      if (command == BrailleInputEvent.CMD_ROUTE) {
        return encode(BrailleInputEvent.CMD_ACTIVATE_CURRENT, 0);
      }
      if (command == BrailleInputEvent.CMD_LONG_PRESS_ROUTE) {
        return encode(BrailleInputEvent.CMD_LONG_PRESS_ROUTE_CURRENT, 0);
      }
    }
    return encode(
        command,
        BrailleInputEvent.argumentType(command) == BrailleInputEvent.ARGUMENT_POSITION ? number : 0);
  }

  private int groupCommand(int command, int number) {
    return groupCommand(command, number, textCells);
  }

  private static int encode(int command, int argument) {
    return (argument & 0xFFFF) << 16 | command;
  }

  @Nullable
  String nameOf(int value) {
    String name = keyNames.get(value);
    return name != null ? name : groupNames.get(value >> 8);
  }
}
