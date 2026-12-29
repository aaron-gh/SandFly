package io.github.aaron_gh.sandfly.braille.brailledisplay.notes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.Arrays;
import java.util.Collections;
import org.junit.Test;

public class BrailleNotesTest {

  @Test
  public void brfLettersBecomeTheirCells() {
    // A = dot 1, B = dots 1 2, lower case is the same cell.
    assertEquals("⠁⠃ ⠁", BrailleNotes.brfToUnicode("Ab a"));
  }

  @Test
  public void brfPageBreakStartsANewLine() {
    assertEquals("⠁\n⠃", BrailleNotes.brfToUnicode("A\r\n\fB").replace("\n\n", "\n"));
  }

  @Test
  public void brfFullCell() {
    // = is all six dots.
    assertEquals("⠿", BrailleNotes.brfToUnicode("="));
  }

  @Test
  public void titleIsTheFirstLineWithText() {
    assertEquals("Shopping", BrailleNotes.titleOf("\n  \n  Shopping  \nmilk"));
    assertNull(BrailleNotes.titleOf(" \n "));
  }

  @Test
  public void brfLinesBreakAfterABlankCell() {
    // a b blank c d e: in four cells a line, "AB" then "CDE".
    byte[] cells = {1, 3, 0, 9, 25, 17};
    assertEquals("AB\r\nCDE\r\n", BrailleNotes.brfOf(Collections.singletonList(cells), 4, 25));
  }

  @Test
  public void brfPagesEndWithAFormFeed() {
    byte[] a = {1};
    assertEquals(
        "A\r\nA\r\n\fA\r\n", BrailleNotes.brfOf(Arrays.asList(a, a, a), 40, 2));
  }

  @Test
  public void brfEmptyParagraphIsAnEmptyLine() {
    assertEquals("\r\n", BrailleNotes.brfOf(Collections.singletonList(new byte[0]), 40, 25));
  }
}
