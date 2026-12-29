package io.github.aaron_gh.sandfly.braille.brailledisplay.controller;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.List;
import org.junit.Test;

public class TextPagesTest {

  @Test
  public void pagesBreakAtLineEnds() {
    // Lines of 5 characters with their newlines; 12 characters a page take two lines.
    String text = "aaaa\nbbbb\ncccc\ndddd\n";
    List<Integer> starts = TextPages.starts(text, 12);
    assertEquals(Arrays.asList(0, 10), starts);
    assertEquals(0, TextPages.pageOf(starts, 9));
    assertEquals(1, TextPages.pageOf(starts, 10));
    assertEquals(10, TextPages.endOf(starts, 0, text.length()));
    assertEquals(20, TextPages.endOf(starts, 1, text.length()));
  }

  @Test
  public void aLongLineBreaksAtASpace() {
    String text = "one two three four five";
    List<Integer> starts = TextPages.starts(text, 10);
    assertEquals(Arrays.asList(0, 8, 14), starts);
  }

  @Test
  public void shortTextIsOnePage() {
    assertEquals(Arrays.asList(0), TextPages.starts("short", 1000));
    assertEquals(Arrays.asList(0), TextPages.starts("", 1000));
  }
}
