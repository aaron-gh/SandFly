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
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The key combinations that {@link BrailleInputEvent#CMD_KEY_COMBINATION} events stand for, by
 * index: the names of the keys, joined with "+" in sorted order, the number of the key of a group
 * among them, such as the cell of a routing key, and the command the display's key map gives them.
 */
public final class KeyCombinations {
  /** Most combinations kept; an index past it is reused for the newest combination. */
  private static final int MAX = 4096;

  private static final List<String> keys = new ArrayList<>();
  private static final List<Integer> numbers = new ArrayList<>();
  private static final List<Integer> defaultCommands = new ArrayList<>();
  private static final List<String> defaultValues = new ArrayList<>();
  private static final Map<String, Integer> indexes = new HashMap<>();

  private KeyCombinations() {}

  /**
   * Returns the index of {@code keys} with group key number {@code number} (-1 for none), whose
   * key map command is {@code defaultCommand} (-1 for none).
   */
  public static int indexOf(String keys, int number, int defaultCommand) {
    return indexOf(keys, number, defaultCommand, null);
  }

  /**
   * Returns the index of {@code keys} as {@link #indexOf(String, int, int)} does, whose default is
   * the screen reader command {@code defaultValue} when it isn't null.
   */
  public static synchronized int indexOf(
      String keys, int number, int defaultCommand, @Nullable String defaultValue) {
    String id = keys + "#" + number + "#" + defaultCommand + "#" + defaultValue;
    Integer index = indexes.get(id);
    if (index != null) {
      return index;
    }
    if (KeyCombinations.keys.size() >= MAX) {
      KeyCombinations.keys.clear();
      numbers.clear();
      defaultCommands.clear();
      defaultValues.clear();
      indexes.clear();
    }
    index = KeyCombinations.keys.size();
    KeyCombinations.keys.add(keys);
    numbers.add(number);
    defaultCommands.add(defaultCommand);
    defaultValues.add(defaultValue);
    indexes.put(id, index);
    return index;
  }

  /** Returns the key names of combination {@code index}, or null. */
  @Nullable
  public static synchronized String keysOf(int index) {
    return index >= 0 && index < keys.size() ? keys.get(index) : null;
  }

  /** Returns the number of the group key in combination {@code index}, or -1. */
  public static synchronized int numberOf(int index) {
    return index >= 0 && index < numbers.size() ? numbers.get(index) : -1;
  }

  /** Returns the command the display's key map gives combination {@code index}, or -1. */
  public static synchronized int defaultCommandOf(int index) {
    return index >= 0 && index < defaultCommands.size() ? defaultCommands.get(index) : -1;
  }

  /** Returns the screen reader command value that combination {@code index} runs by default, or null. */
  @Nullable
  public static synchronized String defaultValueOf(int index) {
    return index >= 0 && index < defaultValues.size() ? defaultValues.get(index) : null;
  }

  /** Joins key names into the text of a combination: sorted, joined with "+". */
  public static String join(List<String> names) {
    List<String> sorted = new ArrayList<>(names);
    Collections.sort(sorted);
    return String.join("+", sorted);
  }
}
