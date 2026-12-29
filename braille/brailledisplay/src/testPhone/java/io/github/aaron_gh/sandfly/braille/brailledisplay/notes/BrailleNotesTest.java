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

  @Test
  public void reflowJoinsLinesBrokenToFit() {
    // Ten cells a line: "IS" would have fitted after "BB CC", so that break stays.
    String brf = "AAAA BBBB\r\nCCCC DDDD\r\nEE\r\n  FFF GG\r\nHH\r\n\r\nII";
    assertEquals("AAAA BBBB CCCC DDDD EE\n  FFF GG HH\n\nII", BrailleNotes.reflowBrf(brf));
  }

  @Test
  public void reflowKeepsShortLinesApart() {
    // Ten cells a line: "CD" would have fitted after "AB".
    assertEquals("AB\nCD\nEFGHIJKLMN", BrailleNotes.reflowBrf("AB\r\nCD\r\nEFGHIJKLMN"));
  }

  @Test
  public void reflowGoesOnAcrossPageBreaks() {
    assertEquals("AAAA BBBB CCCC", BrailleNotes.reflowBrf("AAAA BBBB\r\n\fCCCC"));
  }

  @Test
  public void bookmarksAndPositionAreSavedBesideTheNote() throws Exception {
    java.io.File dir = java.nio.file.Files.createTempDirectory("notes").toFile();
    java.io.File note = new java.io.File(dir, "1.txt");
    BrailleNotes.write(note, "text");
    BrailleNotes.writeBookmarks(note, Arrays.asList(3, 10), 7);
    assertEquals(Arrays.asList(3, 10), BrailleNotes.readBookmarks(note));
    assertEquals(7, BrailleNotes.readPosition(note));
    BrailleNotes.writeBookmarks(note, Collections.emptyList(), -1);
    assertEquals(-1, BrailleNotes.readPosition(note));
    assertEquals(Collections.emptyList(), BrailleNotes.readBookmarks(note));
  }
}
