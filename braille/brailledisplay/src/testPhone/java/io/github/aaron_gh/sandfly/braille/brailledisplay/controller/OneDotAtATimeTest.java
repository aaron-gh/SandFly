package io.github.aaron_gh.sandfly.braille.brailledisplay.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.OneDotAtATime.Result;
import io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent;
import org.junit.Test;

public class OneDotAtATimeTest {
  private static BrailleInputEvent key(int argument) {
    return new BrailleInputEvent(BrailleInputEvent.CMD_BRAILLE_KEY, argument, 0);
  }

  @Test
  public void dotsBuildACellThatSpaceEnters() {
    OneDotAtATime typing = new OneDotAtATime();
    assertEquals(Result.ADDED, typing.onKey(key(0x01)));
    assertEquals(Result.ADDED, typing.onKey(key(0x02)));
    assertEquals(Result.ADDED, typing.onKey(key(0x10)));
    assertEquals(Result.ENTER, typing.onKey(key(0)));
    BrailleInputEvent cell = typing.take(5);
    assertEquals(0x13, cell.getArgument());
    assertNull(typing.take(6));
  }

  @Test
  public void spaceAloneAndDots7And8PassWithoutACell() {
    OneDotAtATime typing = new OneDotAtATime();
    assertEquals(Result.PASS, typing.onKey(key(0)));
    assertEquals(Result.PASS, typing.onKey(key(0x40)));
    assertEquals(Result.PASS, typing.onKey(key(0x80)));
    assertEquals(Result.PASS, typing.onKey(key(BrailleInputEvent.DOTS_WITH_SPACE | 0x08)));
  }

  @Test
  public void dot7ClearsTheCell() {
    OneDotAtATime typing = new OneDotAtATime();
    typing.onKey(key(0x01));
    assertEquals(Result.CLEARED, typing.onKey(key(0x40)));
    assertEquals(0, typing.pending());
    assertEquals(Result.PASS, typing.onKey(key(0)));
  }

  @Test
  public void aDotPressedAgainComesOff() {
    OneDotAtATime typing = new OneDotAtATime();
    typing.onKey(key(0x01));
    typing.onKey(key(0x02));
    typing.onKey(key(0x01));
    assertEquals(0x02, typing.pending());
  }

  @Test
  public void dot8JoinsACellBeingBuilt() {
    OneDotAtATime typing = new OneDotAtATime();
    typing.onKey(key(0x01));
    typing.onKey(key(0x80));
    typing.onKey(key(0));
    assertEquals(0x81, typing.take(0).getArgument());
  }
}
