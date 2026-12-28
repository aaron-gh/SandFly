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

package io.github.aaron_gh.sandfly.braille.brailledisplay.controller.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent;
import io.github.aaron_gh.sandfly.braille.common.DisplayChords;
import io.github.aaron_gh.sandfly.braille.common.DisplayKeyOverrides;
import java.util.HashSet;
import java.util.Set;
import org.junit.Test;

public class DisplayKeysTest {

  @Test
  public void routingKeysPassCaptureAndCantBeAssigned() {
    int[] routing = {
      BrailleInputEvent.CMD_ROUTE,
      BrailleInputEvent.CMD_LONG_PRESS_ROUTE,
      BrailleInputEvent.CMD_ACTIVATE_CURRENT,
      BrailleInputEvent.CMD_LONG_PRESS_ROUTE_CURRENT,
    };
    for (int command : routing) {
      assertTrue(DisplayKeys.passesCapture(command));
      assertFalse(DisplayKeys.isAssignable(command));
      assertNull(DisplayKeys.keyOf(command, /* argument= */ 0));
    }
  }

  @Test
  public void touchAndHoldCurrentCanBeAssigned() {
    int command = BrailleInputEvent.CMD_LONG_PRESS_CURRENT;
    assertFalse(DisplayKeys.passesCapture(command));
    assertTrue(DisplayKeys.isAssignable(command));
    assertEquals(DisplayKeyOverrides.commandKey(command), DisplayKeys.keyOf(command, 0));
  }

  @Test
  public void spaceChordsAreKeysOnlyWithDots() {
    int withSpace = BrailleInputEvent.DOTS_WITH_SPACE;
    assertEquals(
        DisplayKeyOverrides.chordKey(0b101),
        DisplayKeys.keyOf(BrailleInputEvent.CMD_BRAILLE_KEY, withSpace | 0b101));
    assertNull(DisplayKeys.keyOf(BrailleInputEvent.CMD_BRAILLE_KEY, withSpace));
    assertNull(DisplayKeys.keyOf(BrailleInputEvent.CMD_BRAILLE_KEY, 0b101));
  }

  @Test
  public void backspaceChordsAreKeysOnlyWithDots() {
    int withBackspace = BrailleInputEvent.DOTS_WITH_BACKSPACE;
    assertEquals(
        DisplayKeyOverrides.backspaceChordKey(0b101),
        DisplayKeys.keyOf(BrailleInputEvent.CMD_BRAILLE_KEY, withBackspace | 0b101));
    assertNull(DisplayKeys.keyOf(BrailleInputEvent.CMD_BRAILLE_KEY, withBackspace));
    assertTrue(DisplayKeys.isUnboundChord(BrailleInputEvent.CMD_BRAILLE_KEY, withBackspace | 1));
    assertFalse(DisplayKeys.isUnboundChord(BrailleInputEvent.CMD_BRAILLE_KEY, 1));
  }

  @Test
  public void spaceWithBackspaceAndDotsIsNoKeyAndRunsNothing() {
    int argument =
        BrailleInputEvent.DOTS_WITH_SPACE | BrailleInputEvent.DOTS_WITH_BACKSPACE | 0b11;
    assertNull(DisplayKeys.keyOf(BrailleInputEvent.CMD_BRAILLE_KEY, argument));
    assertTrue(DisplayKeys.isUnboundChord(BrailleInputEvent.CMD_BRAILLE_KEY, argument));
  }

  @Test
  public void separateKeysRunTheirCommandUntilAssigned() {
    int[][] separateKeys = {
      {BrailleInputEvent.CMD_NAV_PAN_UP_SEPARATE_KEY, BrailleInputEvent.CMD_NAV_PAN_UP},
      {BrailleInputEvent.CMD_NAV_PAN_DOWN_SEPARATE_KEY, BrailleInputEvent.CMD_NAV_PAN_DOWN},
      {BrailleInputEvent.CMD_KEY_DEL_SEPARATE_KEY, BrailleInputEvent.CMD_KEY_DEL},
      {BrailleInputEvent.CMD_KEY_ENTER_SEPARATE_KEY, BrailleInputEvent.CMD_KEY_ENTER},
    };
    DisplayKeyOverrides overrides = DisplayKeyOverrides.parse(null);
    for (int[] entry : separateKeys) {
      int command = entry[0];
      int standsInFor = entry[1];
      assertEquals(standsInFor, DisplayKeyOverrides.defaultCommandOf(command));
      assertFalse(DisplayKeys.passesCapture(command));
      String key = DisplayKeys.keyOf(command, /* argument= */ 0);
      assertEquals(DisplayKeyOverrides.commandKey(command), key);
      assertEquals(DisplayKeyOverrides.commandTarget(standsInFor), overrides.resolve(key));
    }
    assertEquals(
        BrailleInputEvent.CMD_NAV_PAN_UP,
        DisplayKeyOverrides.defaultCommandOf(BrailleInputEvent.CMD_NAV_PAN_UP));
  }

  /** DisplayChords, with each command by name. */
  private static final int[][] CHORDS = {
      {1, 0x02, BrailleInputEvent.CMD_NAV_WORD_PREVIOUS},
      {1, 0x10, BrailleInputEvent.CMD_NAV_WORD_NEXT},
      {1, 0x04, BrailleInputEvent.CMD_NAV_CHARACTER_PREVIOUS},
      {1, 0x20, BrailleInputEvent.CMD_NAV_CHARACTER_NEXT},
      {1, 0x03, BrailleInputEvent.CMD_GLOBAL_BACK},
      {1, 0x0C, BrailleInputEvent.CMD_TOGGLE_SCREEN_SEARCH},
      {1, 0x07, BrailleInputEvent.CMD_NAV_TOP},
      {1, 0x38, BrailleInputEvent.CMD_NAV_BOTTOM},
      {1, 0x13, BrailleInputEvent.CMD_GLOBAL_HOME},
      {1, 0x0D, BrailleInputEvent.CMD_OPEN_SANDFLY_MENU},
      {1, 0x0F, BrailleInputEvent.CMD_ALL_APPS},
      {1, 0x17, BrailleInputEvent.CMD_GLOBAL_RECENTS},
      {1, 0x1B, BrailleInputEvent.CMD_TOGGLE_BRAILLE_GRADE},
      {1, 0x1D, BrailleInputEvent.CMD_GLOBAL_NOTIFICATIONS},
      {1, 0x2D, BrailleInputEvent.CMD_TOGGLE_BROWSE_MODE},
      {1, 0x1F, BrailleInputEvent.CMD_QUICK_SETTINGS},
      {1, 0x3B, BrailleInputEvent.CMD_TOGGLE_AUTO_SCROLL},
      {1, 0x01, BrailleInputEvent.CMD_NAV_ITEM_PREVIOUS},
      {1, 0x08, BrailleInputEvent.CMD_NAV_ITEM_NEXT},
      {1, 0x05, BrailleInputEvent.CMD_NAV_LINE_PREVIOUS},
      {1, 0x28, BrailleInputEvent.CMD_NAV_LINE_NEXT},
      {1, 0x06, BrailleInputEvent.CMD_PREVIOUS_READING_CONTROL},
      {1, 0x30, BrailleInputEvent.CMD_NEXT_READING_CONTROL},
      {1, 0x14, BrailleInputEvent.CMD_NAVIGATE_BY_READING_GRANULARITY_OR_ADJUST_READING_CONTROL_BACKWARD},
      {1, 0x22, BrailleInputEvent.CMD_NAVIGATE_BY_READING_GRANULARITY_OR_ADJUST_READING_CONTROL_FORWARD},
      {1, 0x15, BrailleInputEvent.CMD_SCROLL_FORWARD},
      {1, 0x2A, BrailleInputEvent.CMD_SCROLL_BACKWARD},
      {1, 0x39, BrailleInputEvent.CMD_HELP},
      {1, 0x1E, BrailleInputEvent.CMD_NAV_WINDOW_NEXT},
      {1, 0x33, BrailleInputEvent.CMD_NAV_WINDOW_PREVIOUS},
      {1, 0x0A, BrailleInputEvent.CMD_SWITCH_TO_NEXT_INPUT_LANGUAGE},
      {1, 0x35, BrailleInputEvent.CMD_SWITCH_TO_NEXT_OUTPUT_LANGUAGE},
      {1, 0x2B, BrailleInputEvent.CMD_BRAILLE_DISPLAY_SETTINGS},
      {1, 0x2E, BrailleInputEvent.CMD_SANDFLY_SETTINGS},
      {1, 0x3F, BrailleInputEvent.CMD_TURN_OFF_BRAILLE_DISPLAY},
      {1, 0x11, BrailleInputEvent.CMD_STOP_READING},
      {1, 0x0E, BrailleInputEvent.CMD_TOGGLE_VOICE_FEEDBACK},
      {1, 0x34, BrailleInputEvent.CMD_LONG_PRESS_CURRENT},
      {1, 0x09, BrailleInputEvent.CMD_SELECTION_COPY},
      {1, 0x27, BrailleInputEvent.CMD_SELECTION_PASTE},
      {1, 0x25, BrailleInputEvent.CMD_SELECTION_CUT},
      {1, 0x36, BrailleInputEvent.CMD_SELECTION_SELECT_ALL},
      {1, 0x16, BrailleInputEvent.CMD_SELECT_PREVIOUS_CHARACTER},
      {1, 0x32, BrailleInputEvent.CMD_SELECT_NEXT_CHARACTER},
      {1, 0x37, BrailleInputEvent.CMD_SELECT_PREVIOUS_WORD},
      {1, 0x3E, BrailleInputEvent.CMD_SELECT_NEXT_WORD},
      {1, 0x3C, BrailleInputEvent.CMD_SELECTION_SELECT_CURRENT_TO_START},
      {1, 0x3A, BrailleInputEvent.CMD_SELECTION_SELECT_CURRENT_TO_END},
      {1, 0x19, BrailleInputEvent.CMD_DEL_WORD},
      {1, 0x31, BrailleInputEvent.CMD_PLAY_PAUSE_MEDIA},
      {1, 0x29, BrailleInputEvent.CMD_NEXT_INPUT_METHOD},
      {1, 0x2F, BrailleInputEvent.CMD_EDIT_CUSTOM_LABEL},
      {1, 0x3D, BrailleInputEvent.CMD_SHOW_POPUP_MESSAGE_HISTORY},
      {1, 0x23, BrailleInputEvent.CMD_TABLE_ROW_PREVIOUS},
      {1, 0x1C, BrailleInputEvent.CMD_TABLE_ROW_NEXT},
      {1, 0x26, BrailleInputEvent.CMD_TABLE_COL_PREVIOUS},
      {1, 0x2C, BrailleInputEvent.CMD_TABLE_COL_NEXT},
      {0, 0x25, BrailleInputEvent.CMD_UNVISITED_LINK_NEXT_IN_BROWSE},
      {0, 0xA5, BrailleInputEvent.CMD_UNVISITED_LINK_NEXT},
      {0, 0x65, BrailleInputEvent.CMD_UNVISITED_LINK_PREVIOUS},
      {0, 0x40, BrailleInputEvent.CMD_KEY_DEL},
      {0, 0x80, BrailleInputEvent.CMD_KEY_ENTER},
      {0, 0x19, BrailleInputEvent.CMD_ARIA_LANDMARK_NEXT_IN_BROWSE},
      {0, 0x99, BrailleInputEvent.CMD_ARIA_LANDMARK_NEXT},
      {0, 0x59, BrailleInputEvent.CMD_ARIA_LANDMARK_PREVIOUS},
      {0, 0x1B, BrailleInputEvent.CMD_GRAPHIC_NEXT_IN_BROWSE},
      {0, 0x9B, BrailleInputEvent.CMD_GRAPHIC_NEXT},
      {0, 0x5B, BrailleInputEvent.CMD_GRAPHIC_PREVIOUS},
      {0, 0x07, BrailleInputEvent.CMD_LIST_NEXT_IN_BROWSE},
      {0, 0x87, BrailleInputEvent.CMD_LIST_NEXT},
      {0, 0x47, BrailleInputEvent.CMD_LIST_PREVIOUS},
      {0, 0x0A, BrailleInputEvent.CMD_LIST_ITEM_NEXT_IN_BROWSE},
      {0, 0x8A, BrailleInputEvent.CMD_LIST_ITEM_NEXT},
      {0, 0x4A, BrailleInputEvent.CMD_LIST_ITEM_PREVIOUS},
      {0, 0x1E, BrailleInputEvent.CMD_TABLE_NEXT_IN_BROWSE},
      {0, 0x9E, BrailleInputEvent.CMD_TABLE_NEXT},
      {0, 0x5E, BrailleInputEvent.CMD_TABLE_PREVIOUS},
      {0, 0x13, BrailleInputEvent.CMD_HEADING_NEXT_IN_BROWSE},
      {0, 0x93, BrailleInputEvent.CMD_HEADING_NEXT},
      {0, 0x53, BrailleInputEvent.CMD_HEADING_PREVIOUS},
      {0, 0x02, BrailleInputEvent.CMD_HEADING_1_NEXT_IN_BROWSE},
      {0, 0x82, BrailleInputEvent.CMD_HEADING_1_NEXT},
      {0, 0x42, BrailleInputEvent.CMD_HEADING_1_PREVIOUS},
      {0, 0x06, BrailleInputEvent.CMD_HEADING_2_NEXT_IN_BROWSE},
      {0, 0x86, BrailleInputEvent.CMD_HEADING_2_NEXT},
      {0, 0x46, BrailleInputEvent.CMD_HEADING_2_PREVIOUS},
      {0, 0x12, BrailleInputEvent.CMD_HEADING_3_NEXT_IN_BROWSE},
      {0, 0x92, BrailleInputEvent.CMD_HEADING_3_NEXT},
      {0, 0x52, BrailleInputEvent.CMD_HEADING_3_PREVIOUS},
      {0, 0x32, BrailleInputEvent.CMD_HEADING_4_NEXT_IN_BROWSE},
      {0, 0xB2, BrailleInputEvent.CMD_HEADING_4_NEXT},
      {0, 0x72, BrailleInputEvent.CMD_HEADING_4_PREVIOUS},
      {0, 0x22, BrailleInputEvent.CMD_HEADING_5_NEXT_IN_BROWSE},
      {0, 0xA2, BrailleInputEvent.CMD_HEADING_5_NEXT},
      {0, 0x62, BrailleInputEvent.CMD_HEADING_5_PREVIOUS},
      {0, 0x16, BrailleInputEvent.CMD_HEADING_6_NEXT_IN_BROWSE},
      {0, 0x96, BrailleInputEvent.CMD_HEADING_6_NEXT},
      {0, 0x56, BrailleInputEvent.CMD_HEADING_6_PREVIOUS},
      {0, 0x0B, BrailleInputEvent.CMD_CONTROL_NEXT_IN_BROWSE},
      {0, 0x8B, BrailleInputEvent.CMD_CONTROL_NEXT},
      {0, 0x4B, BrailleInputEvent.CMD_CONTROL_PREVIOUS},
      {0, 0x03, BrailleInputEvent.CMD_BUTTON_NEXT_IN_BROWSE},
      {0, 0x83, BrailleInputEvent.CMD_BUTTON_NEXT},
      {0, 0x43, BrailleInputEvent.CMD_BUTTON_PREVIOUS},
      {0, 0x2D, BrailleInputEvent.CMD_CHECKBOX_NEXT_IN_BROWSE},
      {0, 0xAD, BrailleInputEvent.CMD_CHECKBOX_NEXT},
      {0, 0x6D, BrailleInputEvent.CMD_CHECKBOX_PREVIOUS},
      {0, 0x17, BrailleInputEvent.CMD_RADIO_BUTTON_NEXT_IN_BROWSE},
      {0, 0x97, BrailleInputEvent.CMD_RADIO_BUTTON_NEXT},
      {0, 0x57, BrailleInputEvent.CMD_RADIO_BUTTON_PREVIOUS},
      {0, 0x09, BrailleInputEvent.CMD_COMBO_BOX_NEXT_IN_BROWSE},
      {0, 0x89, BrailleInputEvent.CMD_COMBO_BOX_NEXT},
      {0, 0x49, BrailleInputEvent.CMD_COMBO_BOX_PREVIOUS},
      {0, 0x11, BrailleInputEvent.CMD_EDIT_FIELD_NEXT_IN_BROWSE},
      {0, 0x91, BrailleInputEvent.CMD_EDIT_FIELD_NEXT},
      {0, 0x51, BrailleInputEvent.CMD_EDIT_FIELD_PREVIOUS},
      {0, 0x05, BrailleInputEvent.CMD_LINK_NEXT_IN_BROWSE},
      {0, 0x85, BrailleInputEvent.CMD_LINK_NEXT},
      {0, 0x45, BrailleInputEvent.CMD_LINK_PREVIOUS},
      {0, 0x27, BrailleInputEvent.CMD_VISITED_LINK_NEXT_IN_BROWSE},
      {0, 0xA7, BrailleInputEvent.CMD_VISITED_LINK_NEXT},
      {0, 0x67, BrailleInputEvent.CMD_VISITED_LINK_PREVIOUS},
  };

  @Test
  public void displayChordsHaveTheCommandsOfTheirNames() {
    int[][] table = DisplayChords.table();
    assertEquals(CHORDS.length, table.length);
    for (int i = 0; i < CHORDS.length; i++) {
      assertEquals("row " + i, CHORDS[i][0], table[i][0]);
      assertEquals("row " + i, CHORDS[i][1], table[i][1]);
      assertEquals("row " + i, CHORDS[i][2], table[i][2]);
    }
  }

  @Test
  public void spaceChordsUseDotsOneToSixAndEachKeysRunOneCommand() {
    Set<Integer> keys = new HashSet<>();
    for (int[] chord : DisplayChords.table()) {
      assertTrue(chord[1] > 0 && chord[1] <= 0xFF);
      if (chord[0] == 1) {
        assertEquals("dots 7 and 8 type", 0, chord[1] & 0xC0);
      }
      assertTrue("keys used twice", keys.add(chord[0] << 8 | chord[1]));
    }
  }

  @Test
  public void dotsWithoutSpaceRunTheirDefaultCommand() {
    BrailleInputEvent dot7 = new BrailleInputEvent(BrailleInputEvent.CMD_BRAILLE_KEY, 0x40, 1);
    assertEquals(BrailleInputEvent.CMD_KEY_DEL, DisplayKeys.withDefaultCommand(dot7).getCommand());
    BrailleInputEvent letter = new BrailleInputEvent(BrailleInputEvent.CMD_BRAILLE_KEY, 0b1, 1);
    assertEquals(letter, DisplayKeys.withDefaultCommand(letter));
    BrailleInputEvent chord =
        new BrailleInputEvent(
            BrailleInputEvent.CMD_BRAILLE_KEY, BrailleInputEvent.DOTS_WITH_SPACE | 0b1000, 1);
    assertEquals(chord, DisplayKeys.withDefaultCommand(chord));
  }

  @Test
  public void spaceChordsRunTheirDefaultCommandUntilAssigned() {
    DisplayKeyOverrides overrides = DisplayKeyOverrides.parse(null);
    String spaceDot4 = DisplayKeyOverrides.chordKey(0b1000);
    assertEquals(
        DisplayKeyOverrides.commandTarget(BrailleInputEvent.CMD_NAV_ITEM_NEXT),
        overrides.resolve(spaceDot4));
    assertTrue(
        overrides
            .keysFor(DisplayKeyOverrides.commandTarget(BrailleInputEvent.CMD_NAV_ITEM_NEXT))
            .contains(spaceDot4));
    assertEquals(
        DisplayKeyOverrides.NONE, overrides.resolve(DisplayKeyOverrides.chordKey(0b100001)));
  }

  @Test
  public void savedKeysOfACommandMoveItsSpaceChordToo() {
    String next = DisplayKeyOverrides.commandTarget(BrailleInputEvent.CMD_NAV_ITEM_NEXT);
    String home = DisplayKeyOverrides.commandTarget(BrailleInputEvent.CMD_GLOBAL_HOME);
    DisplayKeyOverrides overrides =
        DisplayKeyOverrides.parse("v1;" + DisplayKeyOverrides.commandKey(
            BrailleInputEvent.CMD_NAV_ITEM_NEXT) + "=" + home);
    assertEquals(home, overrides.resolve(DisplayKeyOverrides.chordKey(0b1000)));
    assertFalse(overrides.keysFor(next).contains(DisplayKeyOverrides.chordKey(0b1000)));
    DisplayKeyOverrides current = DisplayKeyOverrides.parse(overrides.serialize());
    assertEquals(home, current.resolve(DisplayKeyOverrides.chordKey(0b1000)));
  }
}
