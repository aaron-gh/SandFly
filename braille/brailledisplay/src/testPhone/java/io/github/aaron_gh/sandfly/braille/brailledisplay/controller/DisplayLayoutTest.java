package io.github.aaron_gh.sandfly.braille.brailledisplay.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import io.github.aaron_gh.sandfly.braille.brltty.BrailleDisplayProperties;
import io.github.aaron_gh.sandfly.braille.brltty.BrailleKeyBinding;
import java.util.HashMap;
import org.junit.Test;

public class DisplayLayoutTest {

  private static BrailleDisplayProperties properties(
      String driver, int status, int rows, int columns, int graphicWidth, int graphicHeight) {
    return new BrailleDisplayProperties(
        driver,
        rows * columns,
        status,
        new BrailleKeyBinding[0],
        new HashMap<>(),
        rows,
        columns,
        graphicWidth,
        graphicHeight,
        /* brailleKeyboard= */ true);
  }

  @Test
  public void oneRowUsesAllCellsForTheLine() {
    DisplayLayout layout = DisplayLayout.of(properties("hw", 0, 1, 40, 0, 0));
    assertEquals(40, layout.lineCells);
    assertEquals(0, layout.rowsAfterLine);
    assertFalse(layout.pageMode);
    assertFalse(layout.hasGraphicArea());
  }

  @Test
  public void canuteShowsTheLineOnTheTopRowAndPagesTheRest() {
    DisplayLayout layout = DisplayLayout.of(properties("cn", 0, 9, 40, 0, 0));
    assertEquals(40, layout.lineCells);
    assertEquals(8, layout.rowsAfterLine);
    assertEquals(40, layout.rowWidth);
    assertTrue(layout.pageMode);
    assertTrue(layout.steadyCursor);
    assertEquals(-1, layout.rowAfterLine(39));
    assertEquals(0, layout.rowAfterLine(40));
    assertEquals(2, layout.rowAfterLine(125));
  }

  @Test
  public void multiRowHidDisplayPages() {
    DisplayLayout layout = DisplayLayout.of(properties("hid", 0, 10, 32, 0, 0));
    assertEquals(32, layout.lineCells);
    assertEquals(9, layout.rowsAfterLine);
    assertTrue(layout.pageMode);
    assertFalse(layout.steadyCursor);
  }

  @Test
  public void dotPadShowsTheLineOnItsTextLineAndRowsInTheGraphicArea() {
    DisplayLayout layout = DisplayLayout.of(properties("dp", 20, 7, 20, 60, 40));
    assertEquals(20, layout.lineCells);
    assertEquals(7, layout.rowsAfterLine);
    assertEquals(20, layout.rowWidth);
    assertTrue(layout.lineOnStatusCells);
    assertFalse(layout.pageMode);
    assertTrue(layout.hasGraphicArea());
    assertEquals(-1, layout.rowAfterLine(30));
  }

  @Test
  public void dotPadWithoutATextLinePagesItsGraphicArea() {
    DisplayLayout layout = DisplayLayout.of(properties("dp", 0, 7, 20, 60, 40));
    assertEquals(20, layout.lineCells);
    assertEquals(6, layout.rowsAfterLine);
    assertTrue(layout.pageMode);
    assertFalse(layout.hasGraphicArea());
  }
}
