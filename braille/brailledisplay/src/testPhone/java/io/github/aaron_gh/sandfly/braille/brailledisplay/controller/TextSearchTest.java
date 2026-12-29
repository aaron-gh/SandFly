package io.github.aaron_gh.sandfly.braille.brailledisplay.controller;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class TextSearchTest {
  private static final String TEXT = "Milk, eggs\nmore milk";

  @Test
  public void findsForwardWithoutCaseAndWrapsAround() {
    assertEquals(16, TextSearch.find(TEXT, "milk", 0, true));
    assertEquals(0, TextSearch.find(TEXT, "MILK", 16, true));
    assertEquals(-1, TextSearch.find(TEXT, "bread", 0, true));
  }

  @Test
  public void findsBackward() {
    assertEquals(0, TextSearch.find(TEXT, "milk", 16, false));
    assertEquals(16, TextSearch.find(TEXT, "milk", 0, false));
  }
}
