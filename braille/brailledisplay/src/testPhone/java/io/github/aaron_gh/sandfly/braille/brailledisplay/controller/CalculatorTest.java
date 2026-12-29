package io.github.aaron_gh.sandfly.braille.brailledisplay.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class CalculatorTest {

  @Test
  public void calculates() {
    assertEquals("7", Calculator.evaluate("1+2*3"));
    assertEquals("9", Calculator.evaluate("(1+2)x3"));
    assertEquals("2.5", Calculator.evaluate("5/2"));
    assertEquals("2.5", Calculator.evaluate("5 ÷ 2"));
    assertEquals("1024", Calculator.evaluate("2^10"));
    assertEquals("-4", Calculator.evaluate("-2*2"));
    assertEquals("15", Calculator.evaluate("10%*150"));
    assertEquals("0.3", Calculator.evaluate("0.1+0.2"));
    assertEquals("3.5", Calculator.evaluate("1,5+2"));
    assertEquals("512", Calculator.evaluate("2^3^2"));
  }

  @Test
  public void refusesWhatIsNotACalculation() {
    assertNull(Calculator.evaluate("hello"));
    assertNull(Calculator.evaluate("1/0"));
    assertNull(Calculator.evaluate("(1+2"));
    assertNull(Calculator.evaluate(""));
    assertNull(Calculator.evaluate("1+"));
  }
}
