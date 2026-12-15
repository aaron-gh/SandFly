package io.github.aaron_gh.sandfly.braille.brailledisplay.controller;

import io.github.aaron_gh.sandfly.braille.brltty.BrailleDisplayProperties;

/**
 * Where the braille line and the other rows go on a display.
 *
 * <ul>
 *   <li>One row: the braille line uses all cells.
 *   <li>Several rows of text cells (Canute, multi-row HID displays): the braille line is the top
 *       row, the other rows follow it, and panning moves by a page.
 *   <li>A Dot Pad: the braille line is its braille text line; the pin graphic area shows text rows
 *       or a picture.
 * </ul>
 */
public final class DisplayLayout {
  /** Cells in the braille line. */
  public final int lineCells;

  /** Rows of text after the braille line. */
  public final int rowsAfterLine;

  /** Cells in each of those rows. */
  public final int rowWidth;

  /** Whether the braille line goes to the status cells, the braille text line of a Dot Pad. */
  public final boolean lineOnStatusCells;

  /** Whether the rows share one text area with the line, so that panning moves by a page. */
  public final boolean pageMode;

  /** Pin graphic area size, or 0. */
  public final int graphicWidth;

  public final int graphicHeight;

  /** Whether the cursor stays steady, for displays that refresh slowly. */
  public final boolean steadyCursor;

  private DisplayLayout(
      int lineCells,
      int rowsAfterLine,
      int rowWidth,
      boolean lineOnStatusCells,
      boolean pageMode,
      int graphicWidth,
      int graphicHeight,
      boolean steadyCursor) {
    this.lineCells = lineCells;
    this.rowsAfterLine = rowsAfterLine;
    this.rowWidth = rowWidth;
    this.lineOnStatusCells = lineOnStatusCells;
    this.pageMode = pageMode;
    this.graphicWidth = graphicWidth;
    this.graphicHeight = graphicHeight;
    this.steadyCursor = steadyCursor;
  }

  /** The layout for a display with these properties. */
  public static DisplayLayout of(BrailleDisplayProperties properties) {
    String driver = properties.getDriverCode();
    boolean steady = "cn".equals(driver);
    int rows = properties.getTextRows();
    int columns = properties.getTextColumns();
    if ("dp".equals(driver) && properties.getNumStatusCells() > 0) {
      return new DisplayLayout(
          properties.getNumStatusCells(),
          rows,
          columns,
          /* lineOnStatusCells= */ true,
          /* pageMode= */ false,
          properties.getGraphicWidth(),
          properties.getGraphicHeight(),
          steady);
    }
    if (rows > 1 && columns > 0) {
      return new DisplayLayout(
          columns,
          rows - 1,
          columns,
          /* lineOnStatusCells= */ false,
          /* pageMode= */ true,
          0,
          0,
          steady);
    }
    return new DisplayLayout(properties.getNumTextCells(), 0, 0, false, false, 0, 0, steady);
  }

  /** Whether the display has a pin graphic area that can show a picture instead of text rows. */
  public boolean hasGraphicArea() {
    return lineOnStatusCells && graphicWidth > 0 && graphicHeight > 0;
  }

  /**
   * Converts a routing key position on a page-mode display to the row after the braille line it is
   * on, counted from 0, or -1 if it is on the braille line.
   */
  public int rowAfterLine(int routingPosition) {
    if (!pageMode || routingPosition < lineCells) {
      return -1;
    }
    return (routingPosition - lineCells) / rowWidth;
  }
}
