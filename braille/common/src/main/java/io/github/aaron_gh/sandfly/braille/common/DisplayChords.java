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

package io.github.aaron_gh.sandfly.braille.common;

import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import java.util.ArrayList;
import java.util.List;

/**
 * SandFly's default braille display chords: the dots, pressed with or without Space, of each display
 * command. Commands run from Space with dots, which can include dots 7 and 8. Dots without Space
 * type, apart from dot 7 (Delete), dot 8 (Enter) and the letters of browse mode, which with dot 7
 * move to the previous element. BRLTTY doesn't bind these keys, so every display uses this table.
 *
 * <p>The commands are BrailleInputEvent command codes, in a module that depends on this one;
 * DisplayKeysTest checks them by name.
 */
public final class DisplayChords {
  /** Returned when no command has the keys. */
  public static final int NO_COMMAND = -1;

  /** {space (1) or not (0), dots with dot 1 as bit 0, command}. */
  private static final int[][] CHORDS = {
    {1, 0x02, 11}, // Space with dot 2: NAV_WORD_PREVIOUS
    {1, 0x10, 12}, // Space with dot 5: NAV_WORD_NEXT
    {1, 0x04, 9}, // Space with dot 3: NAV_CHARACTER_PREVIOUS
    {1, 0x20, 10}, // Space with dot 6: NAV_CHARACTER_NEXT
    {1, 0x03, 90}, // Space with dots 1 2: GLOBAL_BACK
    {1, 0xC0, 216}, // Space with dots 7 8: BRAILLE_WORKSPACE
    {1, 0x41, 217}, // Space with dots 1 7: OBJECT_PREVIOUS
    {1, 0x48, 218}, // Space with dots 4 7: OBJECT_NEXT
    {1, 0x44, 219}, // Space with dots 3 7: OBJECT_PARENT
    {1, 0x60, 220}, // Space with dots 6 7: OBJECT_FIRST_CHILD
    {1, 0x0C, 116}, // Space with dots 3 4: TOGGLE_SCREEN_SEARCH
    {1, 0x07, 7}, // Space with dots 1 2 3: NAV_TOP
    {1, 0x38, 8}, // Space with dots 4 5 6: NAV_BOTTOM
    {1, 0x13, 91}, // Space with dots 1 2 5: GLOBAL_HOME
    {1, 0x0D, 118}, // Space with dots 1 3 4: OPEN_SANDFLY_MENU
    {1, 0x0F, 95}, // Space with dots 1 2 3 4: ALL_APPS
    {1, 0x17, 92}, // Space with dots 1 2 3 5: GLOBAL_RECENTS
    {1, 0x1B, 127}, // Space with dots 1 2 4 5: TOGGLE_BRAILLE_GRADE
    {1, 0x1D, 93}, // Space with dots 1 3 4 5: GLOBAL_NOTIFICATIONS
    {1, 0x2D, 140}, // Space with dots 1 3 4 6: TOGGLE_BROWSE_MODE
    {1, 0x1F, 94}, // Space with dots 1 2 3 4 5: QUICK_SETTINGS
    {1, 0x3B, 131}, // Space with dots 1 2 4 5 6: TOGGLE_AUTO_SCROLL
    {1, 0x01, 3}, // Space with dot 1: NAV_ITEM_PREVIOUS
    {1, 0x08, 4}, // Space with dot 4: NAV_ITEM_NEXT
    {1, 0x05, 1}, // Space with dots 1 3: NAV_LINE_PREVIOUS
    {1, 0x28, 2}, // Space with dots 4 6: NAV_LINE_NEXT
    {1, 0x06, 125}, // Space with dots 2 3: PREVIOUS_READING_CONTROL
    {1, 0x30, 126}, // Space with dots 5 6: NEXT_READING_CONTROL
    {1, 0x14, 15}, // Space with dots 3 5: NAVIGATE_BY_READING_GRANULARITY_OR_ADJUST_READING_CONTROL_BACKWARD
    {1, 0x22, 16}, // Space with dots 2 6: NAVIGATE_BY_READING_GRANULARITY_OR_ADJUST_READING_CONTROL_FORWARD
    {1, 0x15, 31}, // Space with dots 1 3 5: SCROLL_FORWARD
    {1, 0x2A, 30}, // Space with dots 2 4 6: SCROLL_BACKWARD
    {1, 0x39, 100}, // Space with dots 1 4 5 6: HELP
    {1, 0x1E, 14}, // Space with dots 2 3 4 5: NAV_WINDOW_NEXT
    {1, 0x33, 13}, // Space with dots 1 2 5 6: NAV_WINDOW_PREVIOUS
    {1, 0x0A, 119}, // Space with dots 2 4: SWITCH_TO_NEXT_INPUT_LANGUAGE
    {1, 0x35, 120}, // Space with dots 1 3 5 6: SWITCH_TO_NEXT_OUTPUT_LANGUAGE
    {1, 0x2B, 121}, // Space with dots 1 2 4 6: BRAILLE_DISPLAY_SETTINGS
    {1, 0x2E, 122}, // Space with dots 2 3 4 6: SANDFLY_SETTINGS
    {1, 0x3F, 123}, // Space with dots 1 2 3 4 5 6: TURN_OFF_BRAILLE_DISPLAY
    {1, 0x11, 130}, // Space with dots 1 5: STOP_READING
    {1, 0x0E, 124}, // Space with dots 2 3 4: TOGGLE_VOICE_FEEDBACK
    {1, 0x34, 21}, // Space with dots 3 5 6: LONG_PRESS_CURRENT
    {1, 0x09, 44}, // Space with dots 1 4: SELECTION_COPY
    {1, 0x27, 45}, // Space with dots 1 2 3 6: SELECTION_PASTE
    {1, 0x25, 43}, // Space with dots 1 3 6: SELECTION_CUT
    {1, 0x36, 42}, // Space with dots 2 3 5 6: SELECTION_SELECT_ALL
    {1, 0x16, 77}, // Space with dots 2 3 5: SELECT_PREVIOUS_CHARACTER
    {1, 0x32, 78}, // Space with dots 2 5 6: SELECT_NEXT_CHARACTER
    {1, 0x37, 79}, // Space with dots 1 2 3 5 6: SELECT_PREVIOUS_WORD
    {1, 0x3E, 80}, // Space with dots 2 3 4 5 6: SELECT_NEXT_WORD
    {1, 0x3C, 46}, // Space with dots 3 4 5 6: SELECTION_SELECT_CURRENT_TO_START
    {1, 0x3A, 47}, // Space with dots 2 4 5 6: SELECTION_SELECT_CURRENT_TO_END
    {1, 0x19, 72}, // Space with dots 1 4 5: DEL_WORD
    {1, 0x31, 134}, // Space with dots 1 5 6: PLAY_PAUSE_MEDIA
    {1, 0x29, 83}, // Space with dots 1 4 6: NEXT_INPUT_METHOD
    {1, 0x2F, 117}, // Space with dots 1 2 3 4 6: EDIT_CUSTOM_LABEL
    {1, 0x3D, 135}, // Space with dots 1 3 4 5 6: SHOW_POPUP_MESSAGE_HISTORY
    {1, 0x23, 22}, // Space with dots 1 2 6: TABLE_ROW_PREVIOUS
    {1, 0x1C, 23}, // Space with dots 3 4 5: TABLE_ROW_NEXT
    {1, 0x26, 24}, // Space with dots 2 3 6: TABLE_COL_PREVIOUS
    {1, 0x2C, 25}, // Space with dots 3 4 6: TABLE_COL_NEXT
    {0, 0x25, 202}, // dots 1 3 6: UNVISITED_LINK_NEXT_IN_BROWSE
    {0, 0x65, 203}, // dots 1 3 6 7: UNVISITED_LINK_PREVIOUS
    {0, 0x40, 71}, // dot 7: KEY_DEL
    {0, 0x80, 70}, // dot 8: KEY_ENTER
    {0, 0x19, 142}, // dots 1 4 5: ARIA_LANDMARK_NEXT_IN_BROWSE
    {0, 0x59, 143}, // dots 1 4 5 7: ARIA_LANDMARK_PREVIOUS
    {0, 0x1B, 145}, // dots 1 2 4 5: GRAPHIC_NEXT_IN_BROWSE
    {0, 0x5B, 146}, // dots 1 2 4 5 7: GRAPHIC_PREVIOUS
    {0, 0x07, 148}, // dots 1 2 3: LIST_NEXT_IN_BROWSE
    {0, 0x47, 149}, // dots 1 2 3 7: LIST_PREVIOUS
    {0, 0x0A, 151}, // dots 2 4: LIST_ITEM_NEXT_IN_BROWSE
    {0, 0x4A, 152}, // dots 2 4 7: LIST_ITEM_PREVIOUS
    {0, 0x1E, 154}, // dots 2 3 4 5: TABLE_NEXT_IN_BROWSE
    {0, 0x5E, 155}, // dots 2 3 4 5 7: TABLE_PREVIOUS
    {0, 0x13, 157}, // dots 1 2 5: HEADING_NEXT_IN_BROWSE
    {0, 0x53, 158}, // dots 1 2 5 7: HEADING_PREVIOUS
    {0, 0x02, 160}, // dot 2: HEADING_1_NEXT_IN_BROWSE
    {0, 0x42, 161}, // dots 2 7: HEADING_1_PREVIOUS
    {0, 0x06, 163}, // dots 2 3: HEADING_2_NEXT_IN_BROWSE
    {0, 0x46, 164}, // dots 2 3 7: HEADING_2_PREVIOUS
    {0, 0x12, 166}, // dots 2 5: HEADING_3_NEXT_IN_BROWSE
    {0, 0x52, 167}, // dots 2 5 7: HEADING_3_PREVIOUS
    {0, 0x32, 169}, // dots 2 5 6: HEADING_4_NEXT_IN_BROWSE
    {0, 0x72, 170}, // dots 2 5 6 7: HEADING_4_PREVIOUS
    {0, 0x22, 172}, // dots 2 6: HEADING_5_NEXT_IN_BROWSE
    {0, 0x62, 173}, // dots 2 6 7: HEADING_5_PREVIOUS
    {0, 0x16, 175}, // dots 2 3 5: HEADING_6_NEXT_IN_BROWSE
    {0, 0x56, 176}, // dots 2 3 5 7: HEADING_6_PREVIOUS
    {0, 0x0B, 190}, // dots 1 2 4: CONTROL_NEXT_IN_BROWSE
    {0, 0x4B, 191}, // dots 1 2 4 7: CONTROL_PREVIOUS
    {0, 0x03, 178}, // dots 1 2: BUTTON_NEXT_IN_BROWSE
    {0, 0x43, 179}, // dots 1 2 7: BUTTON_PREVIOUS
    {0, 0x2D, 181}, // dots 1 3 4 6: CHECKBOX_NEXT_IN_BROWSE
    {0, 0x6D, 182}, // dots 1 3 4 6 7: CHECKBOX_PREVIOUS
    {0, 0x17, 184}, // dots 1 2 3 5: RADIO_BUTTON_NEXT_IN_BROWSE
    {0, 0x57, 185}, // dots 1 2 3 5 7: RADIO_BUTTON_PREVIOUS
    {0, 0x09, 187}, // dots 1 4: COMBO_BOX_NEXT_IN_BROWSE
    {0, 0x49, 188}, // dots 1 4 7: COMBO_BOX_PREVIOUS
    {0, 0x11, 193}, // dots 1 5: EDIT_FIELD_NEXT_IN_BROWSE
    {0, 0x51, 194}, // dots 1 5 7: EDIT_FIELD_PREVIOUS
    {0, 0x05, 196}, // dots 1 3: LINK_NEXT_IN_BROWSE
    {0, 0x45, 197}, // dots 1 3 7: LINK_PREVIOUS
    {0, 0x27, 199}, // dots 1 2 3 6: VISITED_LINK_NEXT_IN_BROWSE
    {0, 0x67, 200}, // dots 1 2 3 6 7: VISITED_LINK_PREVIOUS
  };

  /**
   * Space chords that run screen reader commands by default: {dots, command value}. The values are
   * SandFly command values from the screen reader's donottranslate.xml.
   */
  private static final Object[][] SPACE_CHORD_SCREEN_READER_COMMANDS = {
    {0x18, "PRESS_KEY:TAB"}, // Space with dots 4 5
    {0x1A, "PRESS_KEY:SHIFT+TAB"}, // Space with dots 2 4 5
  };

  private DisplayChords() {}

  /** Returns the screen reader command value that Space with {@code dots} runs, or null. */
  @Nullable
  public static String screenReaderCommandOf(int dots) {
    for (Object[] chord : SPACE_CHORD_SCREEN_READER_COMMANDS) {
      if ((Integer) chord[0] == dots) {
        return (String) chord[1];
      }
    }
    return null;
  }

  /** Returns the dots of the Space chords that run screen reader command {@code value}. */
  public static List<Integer> spaceChordsOfScreenReaderCommand(String value) {
    List<Integer> result = new ArrayList<>();
    for (Object[] chord : SPACE_CHORD_SCREEN_READER_COMMANDS) {
      if (chord[1].equals(value)) {
        result.add((Integer) chord[0]);
      }
    }
    return result;
  }

  /** Returns the command of {@code dots}, pressed with Space or without, or {@link #NO_COMMAND}. */
  public static int commandOf(boolean space, int dots) {
    for (int[] chord : CHORDS) {
      if (chord[0] == (space ? 1 : 0) && chord[1] == dots) {
        return chord[2];
      }
    }
    return NO_COMMAND;
  }

  /** Returns whether {@code command} has default dots in this table. */
  public static boolean hasChord(int command) {
    return find(command) != null;
  }

  /** Returns whether the default dots of {@code command} are pressed with Space. */
  public static boolean isSpaceChord(int command) {
    int[] chord = find(command);
    return chord != null && chord[0] == 1;
  }

  /** Returns the default dots of {@code command}, or 0. */
  public static int dotsOf(int command) {
    int[] chord = find(command);
    return chord == null ? 0 : chord[1];
  }

  /** Returns the dots of the Space chords that run {@code command} by default. */
  public static List<Integer> spaceChordsOf(int command) {
    List<Integer> result = new ArrayList<>();
    for (int[] chord : CHORDS) {
      if (chord[0] == 1 && chord[2] == command) {
        result.add(chord[1]);
      }
    }
    return result;
  }

  /** Returns a copy of the table, for tests. */
  @VisibleForTesting
  public static int[][] table() {
    int[][] copy = new int[CHORDS.length][];
    for (int i = 0; i < CHORDS.length; i++) {
      copy[i] = CHORDS[i].clone();
    }
    return copy;
  }

  @Nullable
  private static int[] find(int command) {
    for (int[] chord : CHORDS) {
      if (chord[2] == command) {
        return chord;
      }
    }
    return null;
  }
}
