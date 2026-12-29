package io.github.aaron_gh.sandfly.braille.brailledisplay.controller;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import io.github.aaron_gh.sandfly.braille.brailledisplay.R;
import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.StatusCell.Position;
import io.github.aaron_gh.sandfly.braille.brltty.BrailleDisplayProperties;
import io.github.aaron_gh.sandfly.braille.brltty.BrailleKeyBinding;
import java.util.Arrays;
import java.util.HashMap;
import org.junit.Test;

public class StatusCellTest {

  private static DisplayLayout layout(String driver, int status, int rows, int columns) {
    return DisplayLayout.of(
        new BrailleDisplayProperties(
            driver,
            rows * columns,
            status,
            new BrailleKeyBinding[0],
            new HashMap<>(),
            rows,
            columns,
            0,
            0,
            /* brailleKeyboard= */ true));
  }

  @Test
  public void positionFollowsTheSettingAndTheDisplay() {
    DisplayLayout oneLine = layout("hw", 0, 1, 40);
    assertEquals(Position.OFF, StatusCell.positionFor("off", oneLine, 0));
    assertEquals(Position.LEFT, StatusCell.positionFor("left", oneLine, 0));
    assertEquals(Position.RIGHT, StatusCell.positionFor("right", oneLine, 0));
    assertEquals(Position.STATUS_CELLS, StatusCell.positionFor("left", oneLine, 4));
    // A multi-line display has the status cell on its first row.
    assertEquals(Position.LEFT, StatusCell.positionFor("left", layout("cn", 0, 9, 40), 0));
  }

  @Test
  public void textCellsLeaveOneForTheStatusCell() {
    assertEquals(39, StatusCell.textCells(Position.LEFT, 40));
    assertEquals(39, StatusCell.textCells(Position.RIGHT, 40));
    assertEquals(40, StatusCell.textCells(Position.STATUS_CELLS, 40));
    assertEquals(40, StatusCell.textCells(Position.OFF, 40));
  }

  @Test
  public void dotsShowEachState() {
    assertEquals(0x09, StatusCell.dots(true, true, false, false, false, false));
    assertEquals((byte) 0xD2, StatusCell.dots(false, false, true, true, true, true));
  }

  @Test
  public void lineHasTheStatusCellAtItsEnd() {
    byte[] text = {1, 2, 3};
    assertArrayEquals(
        new byte[] {9, 1, 2, 3, 0}, StatusCell.lineWithStatus(text, (byte) 9, Position.LEFT, 5));
    assertArrayEquals(
        new byte[] {1, 2, 3, 0, 9}, StatusCell.lineWithStatus(text, (byte) 9, Position.RIGHT, 5));
    assertArrayEquals(text, StatusCell.lineWithStatus(text, (byte) 9, Position.OFF, 5));
  }

  @Test
  public void routingSkipsTheStatusCell() {
    assertEquals(StatusCell.STATUS_CELL, StatusCell.toTextPosition(0, Position.LEFT, 40));
    assertEquals(0, StatusCell.toTextPosition(1, Position.LEFT, 40));
    assertEquals(StatusCell.STATUS_CELL, StatusCell.toTextPosition(39, Position.RIGHT, 40));
    assertEquals(38, StatusCell.toTextPosition(38, Position.RIGHT, 40));
  }

  @Test
  public void descriptionsFollowTheDots() {
    assertEquals(
        Arrays.asList(R.string.bd_status_text_after, R.string.bd_status_speech_off),
        StatusCell.descriptionsOf(StatusCell.dots(false, true, false, false, true, false)));
  }
}
