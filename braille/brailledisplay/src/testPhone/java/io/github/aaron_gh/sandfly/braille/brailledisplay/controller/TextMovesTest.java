package io.github.aaron_gh.sandfly.braille.brailledisplay.controller;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class TextMovesTest {
  private static final String TEXT = "one two\nthree\n\nfour";

  @Test
  public void words() {
    assertEquals(4, TextMoves.nextWord(TEXT, 0));
    assertEquals(8, TextMoves.nextWord(TEXT, 4));
    assertEquals(-1, TextMoves.nextWord(TEXT, 16));
    assertEquals(4, TextMoves.previousWord(TEXT, 8));
    assertEquals(0, TextMoves.previousWord(TEXT, 2));
    assertEquals(-1, TextMoves.previousWord(TEXT, 0));
  }

  @Test
  public void lines() {
    assertEquals(8, TextMoves.nextLine(TEXT, 2));
    assertEquals(14, TextMoves.nextLine(TEXT, 9));
    assertEquals(15, TextMoves.nextLine(TEXT, 14));
    assertEquals(-1, TextMoves.nextLine(TEXT, 16));
    assertEquals(8, TextMoves.previousLine(TEXT, 14));
    assertEquals(-1, TextMoves.previousLine(TEXT, 3));
    assertEquals(7, TextMoves.lineEnd(TEXT, 0));
    assertEquals(8, TextMoves.lineStart(TEXT, 12));
  }
}
