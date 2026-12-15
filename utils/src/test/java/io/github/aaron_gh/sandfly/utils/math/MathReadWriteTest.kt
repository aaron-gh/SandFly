/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils.math

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Reading LaTeX, typed math and Nemeth, and writing LaTeX, Nemeth, UEB and Unicode. */
class MathReadWriteTest {
  private fun latex(text: String) = LatexWriter.write(LatexParser.parse(text))

  private fun typed(text: String) = LatexWriter.write(LinearMathParser.parse(text))

  @Test
  fun latex_roundTrips() {
    assertEquals("x^2 + 1", latex("x^{2}+1"))
    assertEquals("\\frac{a + b}{2}", latex("\\frac{a+b}{2}"))
    assertEquals("\\sqrt[3]{x}", latex("\\sqrt[3]{x}"))
    assertEquals("\\sum_{i = 1}^n i", latex("\\sum_{i=1}^{n} i"))
    assertEquals("\\sin x", latex("\\sin x"))
    assertEquals("\\alpha + \\beta", latex("\\alpha+\\beta"))
    assertEquals("x_{n + 1}", latex("x_{n+1}"))
    assertEquals("f'(x)", latex("f'(x)"))
    assertEquals("\\bar{x}", latex("\\bar{x}"))
    assertEquals("\\left(\\frac{1}{2}\\right)", latex("\\left(\\frac12\\right)"))
    assertEquals("\\begin{pmatrix} a & b \\\\ c & d \\end{pmatrix}",
      latex("\\begin{pmatrix}a&b\\\\c&d\\end{pmatrix}"))
    assertEquals("x \\le 3", latex("x \\leq 3"))
    assertEquals("\\text{if} x", latex("\\text{if } x"))
  }

  @Test
  fun latex_groupsBrackets() {
    val node = LatexParser.parse("2(x+1)")
    assertEquals(
      MathNode.Row(listOf(MathNode.Num("2"), MathNode.Fenced("(", ")",
        MathNode.Row(listOf(MathNode.Ident("x"), MathNode.Op("+"), MathNode.Num("1")))))),
      node,
    )
  }

  @Test
  fun latex_toleratesBrokenInput() {
    // Unbalanced braces and unknown commands read as far as they go.
    LatexParser.parse("\\frac{1}{")
    LatexParser.parse("}}}^_")
    LatexParser.parse("\\begin{matrix} a & b")
    LatexParser.parse("{".repeat(500) + "x" + "}".repeat(500))
    assertEquals("\\mathrm{foo} x", latex("\\foo x"))
  }

  @Test
  fun typed_symbols() {
    assertEquals("x^2 + 1", typed("x^2 + 1"))
    assertEquals("\\frac{x + 1}{2}", typed("(x+1)/2"))
    assertEquals("\\frac{1}{2} x", typed("1/2 x"))
    assertEquals("\\sqrt{x + 1}", typed("sqrt(x+1)"))
    assertEquals("\\sqrt{x + 1}", typed("\u221a(x+1)"))
    assertEquals("x^2 + y^2", typed("x\u00b2 + y\u00b2"))
    assertEquals("x \\le 2", typed("x <= 2"))
    assertEquals("e^{-x}", typed("e^-x"))
    assertEquals("x_1", typed("x_1"))
    assertEquals("\\frac{1}{2}", typed("\u00bd"))
    assertEquals("2xy", typed("2xy"))
  }

  @Test
  fun typed_words() {
    assertEquals("x^2 + 2x + 1 = 0", typed("x squared plus 2 x plus 1 equals 0"))
    assertEquals("\\frac{a}{b}", typed("a over b"))
    assertEquals("\\frac{x + 1}{x - 1}", typed("fraction x plus 1 over x minus 1 end fraction"))
    assertEquals("\\sqrt{x + 1}", typed("square root of x plus 1 end root"))
    assertEquals("\\sqrt{x} + 1", typed("square root of x plus 1"))
    assertEquals("e^{i\\pi} + 1 = 0", typed("e to the power of i pi end power plus 1 equals 0"))
    assertEquals("x^3", typed("x to the 3rd"))
    assertEquals("|x - 2|", typed("absolute value of x minus 2 end absolute value"))
    assertEquals("\\sin x", typed("sine of x"))
    assertEquals("f(x) = x^2", typed("f of x equals x squared"))
    assertEquals("\\alpha + \\beta", typed("alpha plus beta"))
    assertEquals("\\Delta x", typed("capital delta x"))
    assertEquals("x \\ge 0", typed("x is greater than or equal to 0"))
    assertEquals("\\frac{1}{2}", typed("one half"))
    assertEquals("\\frac{3}{4}", typed("3 quarters"))
    assertEquals("\\sum_{i = 1}^n i^2", typed("sum from i equals 1 to n of i squared"))
    assertEquals("\\int_0^1 xdx", typed("integral from 0 to 1 of x d x"))
    assertEquals("\\lim_{x \\to 0} \\frac{\\sin x}{x}", typed("limit as x approaches 0 of fraction sine x over x end fraction"))
    assertEquals("x \\pm 1", typed("x plus or minus 1"))
    assertEquals("1000 + 1", typed("1,000 + 1"))
    assertEquals("f(1, 2)", typed("f(1, 2)"))
  }

  @Test
  fun typed_toleratesBrokenInput() {
    LinearMathParser.parse("))) end root end fraction over")
    LinearMathParser.parse("fraction over")
    LinearMathParser.parse("x^")
    LinearMathParser.parse("(".repeat(300))
    LinearMathParser.parse("square root of ".repeat(200))
  }

  @Test
  fun nemeth_writes() {
    assertEquals("\u282d\u2818\u2806\u2810\u282c\u2802", NemethWriter.write(LatexParser.parse("x^2+1")))
    assertEquals("\u282d\u2800\u2828\u2805\u2800\u283c\u2822", NemethWriter.write(LatexParser.parse("x=5")))
    assertEquals("\u2839\u2802\u280c\u2806\u283c", NemethWriter.write(LatexParser.parse("\\frac{1}{2}")))
    assertEquals("\u281c\u282d\u283b", NemethWriter.write(LatexParser.parse("\\sqrt{x}")))
    assertEquals("\u282d\u2802", NemethWriter.write(LatexParser.parse("x_1")))
    assertEquals("\u2824\u283c\u2812", NemethWriter.write(LatexParser.parse("-3")))
    assertEquals("\u280e\u280a\u281d\u2800\u282d", NemethWriter.write(LatexParser.parse("\\sin x")))
    assertEquals("\u2830\u282d", NemethWriter.write(LatexParser.parse("x")))
    // A complex fraction: a fraction in the numerator.
    assertEquals(
      "\u2820\u2839\u2839\u2801\u280c\u2803\u283c\u2820\u280c\u2809\u2820\u283c",
      NemethWriter.write(LatexParser.parse("\\frac{\\frac{a}{b}}{c}")),
    )
    // The baseline indicator before a fraction line after a superscript.
    assertEquals(
      "\u2839\u282d\u2818\u2806\u2810\u280c\u2806\u283c",
      NemethWriter.write(LatexParser.parse("\\frac{x^2}{2}")),
    )
  }

  @Test
  fun nemeth_readsWhatItWrites() {
    for (latex in listOf("x^2+1", "x=5", "\\frac{1}{2}", "\\sqrt{x+1}", "x_1+y_2", "-3+x",
      "\\frac{x^2}{2}", "\\sin x", "\\alpha+\\beta", "2(x+1)=10", "\\frac{\\frac{a}{b}}{c}",
      "x^{2}y", "e^{x_1}", "3.5x", "\\sqrt[3]{x}", "a \\le b", "x \\ne 0", "\\bar{x}")) {
      val node = LatexParser.parse(latex)
      val braille = NemethWriter.write(node)
      assertEquals(latex + " " + braille, LatexWriter.write(node), LatexWriter.write(NemethReader.parse(braille)))
    }
  }

  @Test
  fun marksExploredPart() {
    val math = LatexParser.parse("x^2+10")
    val ten = (math as MathNode.Row).children.last()
    // ⠭⠘⠆⠐⠬⠂⠴ with dots 7 and 8 on the first and last cells of 10.
    assertEquals("⠭⠘⠆⠐⠬⣂⣴", NemethWriter.write(math, ten))
    assertEquals("⠰⠰⠭⠔⠼⠃⠐⠖⣼⠁⣚", UebMathWriter.write(math, ten))
  }

  @Test
  fun science() {
    assertEquals("\\ce{2H2 + O2 -> 2H2O}", latex("\\ce{2H2 + O2 -> 2H2O}"))
    assertEquals("\\ce{SO4^{2-}}", latex("\\ce{SO4^{2-}}"))
    assertEquals("H\u2082O", UnicodeMathWriter.write(LatexParser.parse("\\ce{H2O}")))
    assertEquals("⠠⠓⠆⠠⠕", NemethWriter.write(LatexParser.parse("\\ce{H2O}")))
    assertEquals("9.8\\,\\mathrm{m}/\\mathrm{s}^2", latex("\\SI{9.8}{m/s^2}"))
    assertEquals("9.8 m/s\u00b2", UnicodeMathWriter.write(LatexParser.parse("\\SI{9.8}{m/s^2}")))
    assertEquals("\\mathbf{v}", latex("\\mathbf{v}"))
    assertEquals("\\uD835\\uDC2F".let { "\uD835\uDC2F" }, UnicodeMathWriter.write(LatexParser.parse("\\mathbf{v}")))
    // Boldface type indicator.
    assertEquals("⠸⠧", NemethWriter.write(LatexParser.parse("\\mathbf{v}")))
  }

  @Test
  fun matrices() {
    val matrix = LatexParser.parse("\\begin{pmatrix}1&0\\\\0&1\\end{pmatrix}")
    // Each row between enlarged parentheses; a numeral at the start of a row takes the indicator.
    assertEquals("⠠⠷⠼⠂⠀⠼⠴⠠⠾⠀⠠⠷⠼⠴⠀⠼⠂⠠⠾", NemethWriter.write(matrix))
    assertEquals(LatexWriter.write(matrix), LatexWriter.write(NemethReader.parse(NemethWriter.write(matrix))))
    // As MathCAT writes UEB (ICEB example): I = (1 0; 0 1).
    assertEquals(
      "⠠⠊⠀⠐⠶⠀⠠⠐⠣⠼⠁⠀⠼⠚⠠⠐⠜⠸⠀⠠⠐⠣⠼⠚⠀⠼⠁⠠⠐⠜",
      UebMathWriter.write(LatexParser.parse("I = \\begin{pmatrix}1&0\\\\0&1\\end{pmatrix}")).removePrefix("⠰⠰⠰").removeSuffix("⠀⠰⠄"),
    )
    val determinant = LatexParser.parse("\\begin{vmatrix}a&b\\\\c&d\\end{vmatrix}")
    assertEquals("⠠⠳⠁⠀⠃⠠⠳⠀⠠⠳⠉⠀⠙⠠⠳", NemethWriter.write(determinant))
    val cases = LatexParser.parse("\\begin{cases}x & x>0\\\\0 & x=0\\end{cases}")
    assertEquals(LatexWriter.write(cases), LatexWriter.write(NemethReader.parse(NemethWriter.write(cases))))
  }

  @Test
  fun nemeth_detectsBraille() {
    assertTrue(NemethReader.isBraille("\u282d\u2800\u2828\u2805\u2800\u283c\u2822"))
    assertFalse(NemethReader.isBraille("x = 5"))
    assertFalse(NemethReader.isBraille("\u2800 "))
    NemethReader.parse("\u283b\u283c\u280c\u2818\u2818\u2818\u2830\u2810\u2823\u2829")
    NemethReader.parse("\u281c".repeat(300))
    NemethReader.parse("\u2839".repeat(300))
  }

  @Test
  fun ueb_writes() {
    assertEquals("\u2830\u2830\u282d\u2814\u283c\u2803", UebMathWriter.write(LatexParser.parse("x^2")))
    assertEquals("\u283c\u2801\u280c\u2803", UebMathWriter.write(LatexParser.parse("\\frac{1}{2}")))
    assertEquals("\u283c\u2803\u2810\u2816\u283c\u2809", UebMathWriter.write(LatexParser.parse("2+3")))
    // A letter a to j after digits takes the grade 1 indicator.
    assertEquals("\u2830\u2830\u283c\u2803\u2830\u2801", UebMathWriter.write(LatexParser.parse("2a")))
    assertEquals(
      "\u2830\u2830\u2837\u282d\u2810\u2816\u283c\u2801\u2828\u280c\u283c\u2803\u283e",
      UebMathWriter.write(LatexParser.parse("\\frac{x+1}{2}")),
    )
    assertEquals(
      "\u2830\u2830\u282d\u2814\u2823\u283c\u2803\u281d\u281c",
      UebMathWriter.write(LatexParser.parse("x^{2n}")),
    )
  }

  @Test
  fun unicode_writes() {
    assertEquals("x\u00b2 + 1", UnicodeMathWriter.write(LatexParser.parse("x^2+1")))
    assertEquals("\u221a(x + 1)", UnicodeMathWriter.write(LatexParser.parse("\\sqrt{x+1}")))
    assertEquals("\u00bd", UnicodeMathWriter.write(LatexParser.parse("\\frac12")))
    assertEquals("(x + 1)/2", UnicodeMathWriter.write(LatexParser.parse("\\frac{x+1}{2}")))
    assertEquals("e^(i\u03c0)", UnicodeMathWriter.write(LatexParser.parse("e^{i\\pi}")))
    assertEquals("x\u2081", UnicodeMathWriter.write(LatexParser.parse("x_1")))
  }

  @Test
  fun text_findsLatex() {
    val text = "The roots of \$x^2 - 1\$ are \\(x = \\pm 1\$\\)."
    val spans = MathText.latexSpans(text)
    assertEquals(listOf("x^2 - 1", "x = \\pm 1\$"), spans.map { it.latex })
    assertTrue(MathText.latexSpans("It costs \$5 and \$10 today.").isEmpty())
    assertEquals(listOf("x"), MathText.latexSpans("Let \$x\$ be real.").map { it.latex })
    assertEquals(listOf("E = mc^2"), MathText.latexSpans("\$\$E = mc^2\$\$").map { it.latex })
    assertEquals(
      listOf("a + b"),
      MathText.latexSpans("\\begin{equation}a + b\\end{equation}").map { it.latex },
    )
  }

  @Test
  fun text_findsMath() {
    assertTrue(MathText.hasMath("x\u00b2 + 1 = 0"))
    assertTrue(MathText.hasMath("Solve x^2 = 4"))
    assertTrue(MathText.hasMath("If 2x + 3 = 7, what is x?"))
    assertFalse(MathText.hasMath("Meet me at 5 pm."))
    assertFalse(MathText.hasMath("It costs \$5 and \$10."))
    assertFalse(MathText.hasMath("A well-known fact = trivia"))
  }

  @Test
  fun text_parsesAnyForm() {
    assertEquals("\\frac{1}{2}", LatexWriter.write(MathText.parse("\\frac{1}{2}")))
    assertEquals("\\frac{1}{2}", LatexWriter.write(MathText.parse("\$\\frac{1}{2}\$")))
    assertEquals("\\frac{1}{2}", LatexWriter.write(MathText.parse("1/2")))
    assertEquals("\\frac{1}{2}", LatexWriter.write(MathText.parse("\u2839\u2802\u280c\u2806\u283c")))
  }

  @Test
  fun text_findsMathSegments() {
    assertEquals(listOf("x\u00b2 + 2x + 1 = 0"),
      AccessibilityMath.mathSegments("Solve x\u00b2 + 2x + 1 = 0 for x."))
  }
}
