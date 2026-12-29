package io.github.aaron_gh.sandfly.braille.brailledisplay.controller;

import static io.github.aaron_gh.sandfly.braille.brailledisplay.controller.CellsContentManager.OVERVIEW_BLANK;
import static io.github.aaron_gh.sandfly.braille.brailledisplay.controller.CellsContentManager.OVERVIEW_FOCUSED;
import static org.junit.Assert.assertArrayEquals;

import io.github.aaron_gh.sandfly.braille.interfaces.BrailleWord;
import java.util.Arrays;
import org.junit.Test;

public class ItemOverviewTest {

  private static BrailleWord word(int... cells) {
    byte[] bytes = new byte[cells.length];
    for (int i = 0; i < cells.length; i++) {
      bytes[i] = (byte) cells[i];
    }
    return new BrailleWord(bytes);
  }

  @Test
  public void eachItemTakesItsCellsWithABlankBetween() {
    int[] itemAt = new int[10];
    byte[] line =
        CellsContentManager.composeOverview(
            new byte[] {1, 2, 3, 4},
            Arrays.asList(word(5, 6, 7), word(8)),
            /* perItem= */ 3,
            /* lineCells= */ 10,
            itemAt);
    assertArrayEquals(new byte[] {1, 2, 3, 0, 5, 6, 7, 0, 8}, line);
    assertArrayEquals(
        new int[] {
          OVERVIEW_FOCUSED, OVERVIEW_FOCUSED, OVERVIEW_FOCUSED, OVERVIEW_BLANK, 0, 0, 0,
          OVERVIEW_BLANK, 1
        },
        Arrays.copyOf(itemAt, line.length));
  }

  @Test
  public void lastItemIsCutAtTheEndOfTheLine() {
    int[] itemAt = new int[6];
    byte[] line =
        CellsContentManager.composeOverview(
            new byte[] {1, 2},
            Arrays.asList(word(5, 6, 7), word(8, 9)),
            /* perItem= */ 3,
            /* lineCells= */ 6,
            itemAt);
    assertArrayEquals(new byte[] {1, 2, 0, 5, 6, 7}, line);
  }
}
