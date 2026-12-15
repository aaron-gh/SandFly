/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils.math

import android.content.Context
import org.robolectric.RuntimeEnvironment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class MathSpeechTest {
  private val context: Context = RuntimeEnvironment.getApplication()
  private val speech = MathSpeech(context)

  private fun say(latex: String) = speech.speak(LatexParser.parse(latex))

  @Test
  fun speaksCommonForms() {
    assertEquals("x squared plus 2 x plus 1 equals 0", say("x^2+2x+1=0"))
    assertEquals("a over b", say("\\frac{a}{b}"))
    assertEquals("fraction x plus 1 over 2, end fraction", say("\\frac{x+1}{2}"))
    assertEquals("square root of x", say("\\sqrt{x}"))
    assertEquals("square root of x plus 1, end root", say("\\sqrt{x+1}"))
    assertEquals("cube root of 8", say("\\sqrt[3]{8}"))
    assertEquals("x to the power of n", say("x^n"))
    assertEquals("e to the power of i pi, end power", say("e^{i\\pi}"))
    assertEquals("x sub 1", say("x_1"))
    assertEquals("negative 3 plus x", say("-3+x"))
    assertEquals("f of x equals x cubed", say("f(x)=x^3"))
    assertEquals("f prime of x", say("f'(x)"))
    assertEquals("sine x", say("\\sin x"))
    assertEquals("sum from i equals 1 to n i", say("\\sum_{i=1}^{n} i"))
    assertEquals("integral from 0 to 1 x d x", say("\\int_0^1 x\\,dx"))
    assertEquals("limit as x approaches 0 1 over x", say("\\lim_{x\\to 0}\\frac{1}{x}"))
    assertEquals("absolute value of x", say("|x|"))
    assertEquals("x bar", say("\\bar{x}"))
    assertEquals("vector v", say("\\vec{v}"))
    assertEquals("capital delta x", say("\\Delta x"))
    assertEquals("2 by 2 matrix, row 1: a, b; row 2: c, d", say("\\begin{pmatrix}a&b\\\\c&d\\end{pmatrix}"))
    assertEquals("open paren x plus 1 close paren squared", say("(x+1)^2"))
    assertEquals("x less than or equal to 3", say("x \\le 3"))
  }

  @Test
  fun replacesLatexInText() {
    val text = MathText.replaceLatex("The area is \$\\pi r^2\$.") { speech.speak(it) }
    assertEquals("The area is pi r squared.", text.toString())
  }

  @Test
  fun navigatesParts() {
    val nav = MathNavigator(context, LatexParser.parse("\\frac{x+1}{2}=y"))
    assertEquals("fraction x plus 1 over 2, end fraction", nav.speakCurrent())
    assertTrue(nav.down())
    assertEquals("numerator, x plus 1", nav.speakCurrent())
    assertTrue(nav.down())
    assertEquals("x", nav.speakCurrent())
    assertTrue(nav.next())
    assertEquals("plus", nav.speakCurrent())
    assertTrue(nav.up())
    assertTrue(nav.next())
    assertEquals("denominator, 2", nav.speakCurrent())
    assertFalse(nav.next())
    assertFalse(nav.down())
    assertTrue(nav.up())
    assertTrue(nav.next())
    assertEquals("equals", nav.speakCurrent())
    assertFalse(nav.up())
  }

  @Test
  fun navigatesTables() {
    val nav = MathNavigator(context, LatexParser.parse("\\begin{bmatrix}1&2\\\\3&4\\end{bmatrix}"))
    assertEquals("row 1, 1, 2", nav.speakCurrent())
    assertTrue(nav.down())
    assertTrue(nav.next())
    assertEquals("column 2, 2", nav.speakCurrent())
  }
}
