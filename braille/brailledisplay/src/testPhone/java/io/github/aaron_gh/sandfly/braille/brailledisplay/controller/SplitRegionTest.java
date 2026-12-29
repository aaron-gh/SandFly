package io.github.aaron_gh.sandfly.braille.brailledisplay.controller;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import io.github.aaron_gh.sandfly.braille.interfaces.BrailleWord;
import org.junit.Test;

public final class SplitRegionTest {
  /** Words of cells 1, 2, 3... with a blank cell between words. */
  private static BrailleWord words(int... lengths) {
    int size = 0;
    for (int length : lengths) {
      size += length + 1;
    }
    byte[] cells = new byte[size - 1];
    int position = 0;
    byte dots = 1;
    for (int length : lengths) {
      for (int i = 0; i < length; i++) {
        cells[position++] = dots;
      }
      dots++;
      position++;
    }
    return new BrailleWord(cells);
  }

  @Test
  public void showsTheStartBrokenAtAWord() {
    SplitRegion region = new SplitRegion();
    region.setText(words(3, 3, 3), /* followEnd= */ false);
    assertArrayEquals(new byte[] {1, 1, 1, 0, 2, 2, 2, 0, 0}, region.cells(9));
  }

  @Test
  public void advancesAndWrapsToTheStart() {
    SplitRegion region = new SplitRegion();
    region.setText(words(3, 3, 3), /* followEnd= */ false);
    region.advance(9);
    assertArrayEquals(new byte[] {3, 3, 3, 0, 0, 0, 0, 0, 0}, region.cells(9));
    region.advance(9);
    assertArrayEquals(new byte[] {1, 1, 1, 0, 2, 2, 2, 0, 0}, region.cells(9));
  }

  @Test
  public void followsTheEnd() {
    SplitRegion region = new SplitRegion();
    region.setText(words(3, 3, 3), /* followEnd= */ true);
    assertArrayEquals(new byte[] {2, 2, 2, 0, 3, 3, 3, 0}, region.cells(8));
    assertEquals(4, SplitRegion.endStart(words(3, 3, 3), 8));
    assertEquals(0, SplitRegion.endStart(words(3, 3, 3), 11));
  }

  @Test
  public void emptyTextIsBlank() {
    SplitRegion region = new SplitRegion();
    assertArrayEquals(new byte[4], region.cells(4));
  }
}
