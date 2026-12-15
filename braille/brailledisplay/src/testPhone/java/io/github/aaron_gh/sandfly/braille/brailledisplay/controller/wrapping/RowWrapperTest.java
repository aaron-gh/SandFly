package io.github.aaron_gh.sandfly.braille.brailledisplay.controller.wrapping;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import io.github.aaron_gh.sandfly.braille.interfaces.BrailleWord;
import java.util.HashSet;
import java.util.Set;
import org.junit.Test;

public class RowWrapperTest {

  /** Braille where each letter is a raised cell and each space an empty cell. */
  private static BrailleWord cells(String pattern) {
    byte[] bytes = new byte[pattern.length()];
    for (int i = 0; i < pattern.length(); i++) {
      bytes[i] = pattern.charAt(i) == ' ' ? 0 : (byte) 1;
    }
    return new BrailleWord(bytes);
  }

  @Test
  public void breaksAtSpaces() {
    RowWrapper.Result result =
        RowWrapper.wrap(cells("aaa bbb ccc"), new HashSet<>(), 0, 7, 5);
    assertEquals(2, result.rows.size());
    assertArrayEquals(new int[] {0, 7}, result.rows.get(0));
    assertArrayEquals(new int[] {8, 11}, result.rows.get(1));
    assertFalse(result.continues);
  }

  @Test
  public void leavesOutSpacesAtRowStart() {
    RowWrapper.Result result = RowWrapper.wrap(cells("   aaa"), new HashSet<>(), 0, 10, 5);
    assertEquals(1, result.rows.size());
    assertArrayEquals(new int[] {3, 6}, result.rows.get(0));
  }

  @Test
  public void cutsWordsLongerThanARow() {
    RowWrapper.Result result = RowWrapper.wrap(cells("aaaaaaaaaa"), new HashSet<>(), 0, 4, 5);
    assertEquals(3, result.rows.size());
    assertArrayEquals(new int[] {0, 4}, result.rows.get(0));
    assertArrayEquals(new int[] {4, 8}, result.rows.get(1));
    assertArrayEquals(new int[] {8, 10}, result.rows.get(2));
  }

  @Test
  public void startsANewRowAtForcedBreaks() {
    Set<Integer> breaks = new HashSet<>();
    breaks.add(2);
    RowWrapper.Result result = RowWrapper.wrap(cells("aabbbb"), breaks, 0, 10, 5);
    assertEquals(2, result.rows.size());
    assertArrayEquals(new int[] {0, 2}, result.rows.get(0));
    assertArrayEquals(new int[] {2, 6}, result.rows.get(1));
  }

  @Test
  public void reportsBrailleLeftAfterTheLastRow() {
    RowWrapper.Result result =
        RowWrapper.wrap(cells("aaa bbb ccc ddd"), new HashSet<>(), 0, 4, 2);
    assertEquals(2, result.rows.size());
    assertTrue(result.continues);
  }

  @Test
  public void startsFromTheGivenCell() {
    RowWrapper.Result result =
        RowWrapper.wrap(cells("aaa bbb ccc"), new HashSet<>(), 4, 20, 5);
    assertEquals(1, result.rows.size());
    assertArrayEquals(new int[] {4, 11}, result.rows.get(0));
  }

  @Test
  public void returnsNoRowsAfterTheEnd() {
    RowWrapper.Result result = RowWrapper.wrap(cells("aaa  "), new HashSet<>(), 3, 4, 5);
    assertTrue(result.rows.isEmpty());
    assertFalse(result.continues);
  }
}
