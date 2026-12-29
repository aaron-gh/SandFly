package io.github.aaron_gh.sandfly.braille.brailledisplay.notes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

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
}
