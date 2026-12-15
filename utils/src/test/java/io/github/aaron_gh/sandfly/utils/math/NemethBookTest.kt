/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils.math

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Examples from the BANA Nemeth Code book (2022), by rule number, as math-bridge
 * (github.com/accessware/math-bridge) tests them, and a few of its own ("golden"). Each is
 * written from its LaTeX and read back.
 */
class NemethBookTest {
  private val examples =
    listOf(
      "14-64" to ("x^2+1" to "⠭⠘⠆⠐⠬⠂"),
      "14-9" to ("n^{x^y}" to "⠝⠘⠭⠘⠘⠽"),
      "14-13" to ("n^{x^{y^z}}" to "⠝⠘⠭⠘⠘⠽⠘⠘⠘⠵"),
      "14-11" to ("x_{n^a}" to "⠭⠰⠝⠰⠘⠁"),
      "14-66" to ("\\frac{e^{x^2}}{2}" to "⠹⠑⠘⠭⠘⠘⠆⠐⠌⠆⠼"),
      "14-96" to ("e^{\\sqrt{x^2+y^2}}" to "⠑⠘⠜⠭⠘⠘⠆⠘⠬⠽⠘⠘⠆⠘⠻"),
      "14-65" to ("x_a+y^2" to "⠭⠰⠁⠐⠬⠽⠘⠆"),
      "14-92" to ("2^x<3^x" to "⠼⠆⠘⠭⠀⠐⠅⠀⠼⠒⠘⠭"),
      "14-36" to ("x_1" to "⠭⠂"),
      "14-40" to ("x_{i_1}" to "⠭⠰⠊⠰⠰⠂"),
      "14-46" to ("x_{2^n}" to "⠭⠰⠆⠰⠘⠝"),
      "14-123" to ("x_1^2" to "⠭⠂⠘⠆"),
      "14-121" to ("x_a^n" to "⠭⠰⠁⠘⠝"),
      "14-58" to ("x_{i,j,k}" to "⠭⠰⠊⠪⠚⠪⠅"),
      "24-1" to ("x5" to "⠭⠐⠢"),
      "13-1" to ("\\frac{1}{3}" to "⠹⠂⠌⠒⠼"),
      "13-3" to ("\\frac{a+b}{c}" to "⠹⠁⠬⠃⠌⠉⠼"),
      "13-8" to ("4\\frac{3}{8}" to "⠼⠲⠸⠹⠒⠌⠦⠸⠼"),
      "13-10" to ("1/3" to "⠼⠂⠸⠌⠒"),
      "13-23" to ("\\frac{\\frac{3}{8}}{5}" to "⠠⠹⠹⠒⠌⠦⠼⠠⠌⠢⠠⠼"),
      "golden" to ("\\frac{1}{1+\\frac{1}{x}}" to "⠠⠹⠂⠠⠌⠂⠬⠹⠂⠌⠭⠼⠠⠼"),
      "16-10" to ("\\sqrt[3]{2}" to "⠣⠒⠜⠆⠻"),
      "16-13" to ("\\sqrt[m+n]{p+q}" to "⠣⠍⠬⠝⠜⠏⠬⠟⠻"),
      "16-14" to ("\\sqrt{x+\\sqrt{x+y}+z}" to "⠜⠭⠬⠨⠜⠭⠬⠽⠨⠻⠬⠵⠻"),
      "16-16" to
        ("\\sqrt{\\sqrt[3]{x}}=\\sqrt[3]{\\sqrt{x}}" to "⠜⠨⠣⠒⠜⠭⠨⠻⠻⠀⠨⠅⠀⠣⠒⠜⠨⠜⠭⠨⠻⠻"),
      "6-6" to ("\\alpha\\beta" to "⠨⠁⠨⠃"),
      "6-1" to ("\\Sigma" to "⠨⠠⠎"),
      "golden" to ("\\alpha+\\beta\\le\\gamma" to "⠨⠁⠬⠨⠃⠀⠐⠅⠱⠀⠨⠛"),
      "21-26" to ("x=y" to "⠭⠀⠨⠅⠀⠽"),
      "21-29" to ("x>y" to "⠭⠀⠨⠂⠀⠽"),
      "golden" to ("a<b" to "⠁⠀⠐⠅⠀⠃"),
      "golden" to ("x\\ne y" to "⠭⠀⠌⠨⠅⠀⠽"),
      "golden" to ("a\\ge b" to "⠁⠀⠨⠂⠱⠀⠃"),
      "3-14" to ("1+x+y=0" to "⠼⠂⠬⠭⠬⠽⠀⠨⠅⠀⠼⠴"),
      "20-40" to ("x\\pm y" to "⠭⠬⠤⠽"),
      "20-38" to ("-3+-5" to "⠤⠼⠒⠬⠐⠤⠢"),
      "3-17" to ("y=\\frac{\\sin^2 x}{\\cos 2x}" to "⠽⠀⠨⠅⠀⠹⠎⠊⠝⠘⠆⠀⠭⠌⠉⠕⠎⠀⠼⠆⠭⠼"),
      "3-22" to ("\\log_{10} 2" to "⠇⠕⠛⠂⠴⠀⠼⠆"),
      "14-80" to ("e^{\\cos^2 x}" to "⠑⠘⠉⠕⠎⠘⠘⠆⠀⠭"),
      "18-17" to ("2\\sin x+3\\cos y" to "⠼⠆⠎⠊⠝⠀⠭⠬⠒⠉⠕⠎⠀⠽"),
      "19-10" to ("4-3[4-2(6-3)]\\div 3" to "⠼⠲⠤⠒⠈⠷⠲⠤⠆⠷⠖⠤⠒⠾⠈⠾⠨⠌⠒"),
      "19-26" to ("|x|" to "⠳⠭⠳"),
      "23-16" to ("\\int_a^bf(x)dx" to "⠮⠰⠁⠘⠃⠐⠋⠷⠭⠾⠙⠭"),
      "23-17" to ("\\int\\limits_0^\\infty f(x)dx" to "⠐⠮⠩⠴⠣⠠⠿⠻⠋⠷⠭⠾⠙⠭"),
      "15-37" to
        ("\\sum_{n=1}^\\infty\\frac{1}{2^n}=1" to "⠐⠨⠠⠎⠩⠝⠀⠨⠅⠀⠼⠂⠣⠠⠿⠻⠹⠂⠌⠆⠘⠝⠐⠼⠀⠨⠅⠀⠼⠂"),
      "15-3" to ("\\lim_{x\\to0} f(x)" to "⠐⠇⠊⠍⠩⠭⠀⠫⠕⠀⠼⠴⠻⠀⠋⠷⠭⠾"),
      "15-9" to ("\\bar{x}" to "⠭⠱"),
      "15-2" to ("\\overline{x+y}" to "⠐⠭⠬⠽⠣⠱⠻"),
      "15-57" to ("\\overrightarrow{AB}" to "⠐⠠⠁⠠⠃⠣⠫⠕⠻"),
      "3-6" to ("3.14" to "⠼⠒⠨⠂⠲"),
      "3-5" to (".35" to "⠼⠨⠒⠢"),
      "3-11" to ("-1" to "⠤⠼⠂"),
      "3-12" to ("-.3" to "⠤⠼⠨⠒"),
      "3-48" to ("123{,}456{,}789" to "⠼⠂⠆⠒⠠⠲⠢⠖⠠⠶⠦⠔"),
      "8-52" to ("(-3,2)" to "⠷⠤⠒⠠⠀⠆⠾"),
      "3-84" to ("(a=1, b=2, c=-4)" to "⠷⠁⠀⠨⠅⠀⠼⠂⠠⠀⠃⠀⠨⠅⠀⠼⠆⠠⠀⠉⠀⠨⠅⠀⠤⠼⠲⠾"),
      "6-8" to ("n, n_1, n_2, s, s_1, s_2" to "⠰⠝⠠⠀⠝⠂⠠⠀⠝⠆⠠⠀⠰⠎⠠⠀⠎⠂⠠⠀⠎⠆"),
      "6-30" to ("(a, 2x, y=z)" to "⠷⠰⠁⠠⠀⠼⠆⠭⠠⠀⠽⠀⠨⠅⠀⠵⠾"),
      "6-15" to ("\\cos A" to "⠉⠕⠎⠀⠠⠁"),
      "golden" to ("x=\\frac{-b\\pm\\sqrt{b^2-4ac}}{2a}" to "⠭⠀⠨⠅⠀⠹⠤⠃⠬⠤⠜⠃⠘⠆⠐⠤⠲⠁⠉⠻⠌⠆⠁⠼"),
    )

  @Test
  fun writesBookExamples() {
    val wrong =
      examples.mapNotNull { (rule, pair) ->
        val (latex, braille) = pair
        val written = NemethWriter.write(LatexParser.parse(latex))
        if (written == braille) null else "$rule $latex: expected $braille, wrote $written"
      }
    assertEquals(wrong.joinToString("\n"), 0, wrong.size)
  }

  @Test
  fun readsBookExamples() {
    val wrong =
      examples.mapNotNull { (rule, pair) ->
        val (latex, braille) = pair
        val expected = LatexWriter.write(LatexParser.parse(latex))
        val read = LatexWriter.write(NemethReader.parse(braille))
        if (read == expected) null else "$rule $braille: expected $expected, read $read"
      }
    assertEquals(wrong.joinToString("\n"), 0, wrong.size)
  }
}
