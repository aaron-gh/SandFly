package io.github.aaron_gh.sandfly.braille.brailledisplay.controller;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.StatusCell.Position;
import org.junit.Test;

public class LineEndsTest {
  private static final byte[] TEXT = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
  private static final byte[] PIN = {20, 21};

  @Test
  public void nothingAtTheEnds() {
    LineEnds ends = new LineEnds(10, Position.OFF, true, 0);
    assertEquals(10, ends.textCells());
    assertArrayEquals(TEXT, ends.compose(TEXT, (byte) 9, PIN));
    assertEquals(3, ends.toTextPosition(3));
  }

  @Test
  public void statusAndPinOnTheLeft() {
    LineEnds ends = new LineEnds(10, Position.LEFT, true, 2);
    assertEquals(6, ends.textCells());
    assertArrayEquals(
        new byte[] {9, 20, 21, 0, 1, 2, 3, 4, 5, 6}, ends.compose(TEXT, (byte) 9, PIN));
    assertEquals(LineEnds.STATUS, ends.toTextPosition(0));
    assertEquals(LineEnds.PINNED, ends.toTextPosition(1));
    assertEquals(LineEnds.PINNED, ends.toTextPosition(3));
    assertEquals(0, ends.toTextPosition(4));
  }

  @Test
  public void pinOnTheRightIsRightAligned() {
    LineEnds ends = new LineEnds(10, Position.RIGHT, false, 3);
    assertEquals(5, ends.textCells());
    assertArrayEquals(
        new byte[] {1, 2, 3, 4, 5, 0, 0, 20, 21, 9}, ends.compose(TEXT, (byte) 9, PIN));
    assertEquals(LineEnds.STATUS, ends.toTextPosition(9));
    assertEquals(LineEnds.PINNED, ends.toTextPosition(5));
    assertEquals(4, ends.toTextPosition(4));
  }

  @Test
  public void aPinThatLeavesNoTextIsLeftOut() {
    LineEnds ends = new LineEnds(4, Position.OFF, true, 4);
    assertEquals(0, ends.pinCells);
    assertEquals(4, ends.textCells());
  }

  @Test
  public void regionAfterTheText() {
    LineEnds ends = new LineEnds(10, Position.RIGHT, false, 2, 4);
    assertEquals(2, ends.textCells());
    assertEquals(3, ends.regionTextCells());
    assertArrayEquals(
        new byte[] {1, 2, LineEnds.SEPARATOR, 30, 31, 32, 0, 20, 21, 9},
        ends.compose(TEXT, (byte) 9, PIN, new byte[] {30, 31, 32}));
    assertEquals(1, ends.toTextPosition(1));
    assertEquals(LineEnds.REGION, ends.toTextPosition(2));
    assertEquals(LineEnds.REGION, ends.toTextPosition(5));
    assertEquals(LineEnds.PINNED, ends.toTextPosition(6));
    assertEquals(LineEnds.STATUS, ends.toTextPosition(9));
  }

  @Test
  public void noRoomForARegion() {
    LineEnds ends = new LineEnds(4, Position.OFF, true, 0, 4);
    assertEquals(0, ends.regionCells);
    assertEquals(4, ends.textCells());
  }
}
