/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils.math

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MathEvaluatorTest {
  private fun typed(text: String) = MathEvaluator.evaluate(LinearMathParser.parse(text))

  /** Typed math written as Nemeth and read back, as the braille workspace's calculator does. */
  private fun nemeth(text: String) =
    MathEvaluator.evaluate(NemethReader.parse(NemethWriter.write(LinearMathParser.parse(text))))

  @Test
  fun arithmetic() {
    assertEquals(51.0, typed("12×4+3")!!, 1e-9)
    assertEquals(51.0, typed("12*4+3")!!, 1e-9)
    assertEquals(2.5, typed("5 ÷ 2")!!, 1e-9)
    assertEquals(-1.0, typed("2 − 3")!!, 1e-9)
    assertEquals(14.0, typed("2(3+4)")!!, 1e-9)
    assertEquals(9.0, typed("3^2")!!, 1e-9)
    assertEquals(-4.0, typed("-2^2")!!, 1e-9)
  }

  @Test
  fun fractionsRootsAndConstants() {
    assertEquals(0.75, typed("3/4")!!, 1e-9)
    assertEquals(3.0, typed("√9")!!, 1e-9)
    assertEquals(Math.PI * 2, typed("2π")!!, 1e-9)
    assertEquals(120.0, typed("5!")!!, 1e-9)
    assertEquals(0.5, typed("50%")!!, 1e-9)
  }

  @Test
  fun nemethReadBack() {
    assertEquals(51.0, nemeth("12×4+3")!!, 1e-9)
    assertEquals(0.75, nemeth("3/4")!!, 1e-9)
    assertEquals(3.0, nemeth("√9")!!, 1e-9)
    assertEquals(9.0, nemeth("3^2")!!, 1e-9)
    assertEquals(-1.5, nemeth("1/2 − 2")!!, 1e-9)
  }

  @Test
  fun notCalculations() {
    assertNull(typed("x+1"))
    assertNull(typed("1/0"))
    assertNull(typed("x = 2"))
    assertNull(typed("√(-1)"))
  }
}
