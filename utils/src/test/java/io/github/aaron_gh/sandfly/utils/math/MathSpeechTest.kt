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
    assertEquals("the 2 by 2 matrix; row 1; a, b; row 2; c, d", say("\\begin{pmatrix}a&b\\\\c&d\\end{pmatrix}"))
    assertEquals("the 2 by 2 determinant; row 1; 2, 1; row 2; 7, 5", say("\\begin{vmatrix}2&1\\\\7&5\\end{vmatrix}"))
    assertEquals("the 3 by 1 column matrix; 1; 2; 3", say("\\begin{pmatrix}1\\\\2\\\\3\\end{pmatrix}"))
    assertEquals("the 1 by 2 row matrix; 3, 5", say("\\begin{bmatrix}3&5\\end{bmatrix}"))
    assertEquals(
      "the 2 by 2 matrix; row 1; column 1; x plus 1, column 2; 0; row 2; column 1; 0, column 2; 1",
      say("\\begin{pmatrix}x+1&0\\\\0&1\\end{pmatrix}"),
    )
    assertEquals(
      "f of x equals 2 cases; case 1; x if x greater than or equal to 0; case 2; negative x if x less than 0",
      say("f(x)=\\begin{cases}x & x\\ge 0\\\\-x & x<0\\end{cases}"),
    )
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
    assertEquals("start of math", nav.previous())
    assertEquals("in numerator, x plus 1", nav.zoomIn())
    assertEquals("x", nav.zoomIn())
    assertEquals("zoomed in all the way", nav.zoomIn())
    assertEquals("plus", nav.next())
    assertEquals("1", nav.next())
    // Past the end of the numerator: out of it, into the denominator.
    assertEquals("out of numerator, in denominator, 2", nav.next())
    assertEquals("equals", nav.next())
    assertEquals("y", nav.next())
    assertEquals("end of math", nav.next())
    assertEquals("zoomed out all the way, fraction x plus 1 over 2, end fraction equals y", nav.zoomOut())
  }

  @Test
  fun navigatesTables() {
    val nav = MathNavigator(context, LatexParser.parse("\\begin{bmatrix}1&2\\\\3&4\\end{bmatrix}"))
    assertEquals("in row 1, 1, 2", nav.zoomIn())
    assertEquals("in column 1, 1", nav.zoomIn())
    assertEquals("in column 2, 2", nav.next())
    assertEquals("out of row 1, in row 2, 3, 4", nav.next())
  }

  @Test
  fun navigatesDigits() {
    val nav = MathNavigator(context, LatexParser.parse("123"))
    assertEquals("1", nav.zoomIn())
    assertEquals("2", nav.next())
  }

  private fun typed(text: String) = speech.speak(LinearMathParser.parse(text))

  @Test
  fun speaksScience() {
    assertEquals("9.8 meters per second squared", say("9.8\\,\\mathrm{m/s^2}"))
    assertEquals("9.8 meters per second squared", say("\\SI{9.8}{\\meter\\per\\second\\squared}"))
    assertEquals("1 kilogram", say("\\qty{1}{kg}"))
    assertEquals("5 kilogram meters per second squared", say("\\SI{5}{kg.m/s^2}"))
    assertEquals("3 newtons per meter", say("\\qty{3}{N m^{-1}}"))
    assertEquals("9.8 meters per second squared", typed("9.8 m/s^2"))
    assertEquals("9.8 meters per second squared", typed("9.8 meters per second squared"))
    assertEquals("25 degrees Celsius", typed("25 °C"))
    // Without a space, 2m is 2 times m.
    assertEquals("2 m", typed("2m"))
    assertEquals("2 H 2 plus O 2 yields 2 H 2 O", say("\\ce{2H2 + O2 -> 2H2O}"))
    assertEquals("S O 4 2 minus", say("\\ce{SO4^{2-}}"))
    assertEquals("N a plus", say("\\ce{Na+}"))
    assertEquals("N a C l aqueous", say("\\ce{NaCl(aq)}"))
    assertEquals("C a open paren O H close paren 2", say("\\ce{Ca(OH)2}"))
    assertEquals("bold u dot bold v", say("\\mathbf{u}\\cdot\\mathbf{v}"))
    assertEquals("vector a cross vector b", say("\\vec{a}\\times\\vec{b}"))
    assertEquals("magnitude of vector v", say("|\\vec{v}|"))
    assertEquals("bold u cross bold v", typed("bold u cross bold v"))
    assertEquals("i hat plus j hat", typed("i hat plus j hat"))
  }

  @Test
  fun speaksPhysics() {
    assertEquals("the derivative of y with respect to x", say("\\frac{dy}{dx}"))
    assertEquals("the second derivative of y with respect to x", say("\\frac{d^2y}{dx^2}"))
    assertEquals("the partial derivative of f with respect to x", say("\\pdv{f}{x}"))
    assertEquals("the derivative of f with respect to t", say("\\dv{f}{t}"))
    assertEquals("the derivative with respect to x of x squared", say("\\dv{x}x^2"))
    assertEquals("bra psi", say("\\bra{\\psi}"))
    assertEquals("ket psi", say("\\ket{\\psi}"))
    assertEquals("bra phi ket psi", say("\\braket{\\phi}{\\psi}"))
    assertEquals("C 14, atomic number 6", say("{}^{14}_{6}\\mathrm{C}"))
    assertEquals("C 14, atomic number 6", say("\\ce{^{14}_{6}C}"))
  }

  @Test
  fun exploresSequences() {
    val found = BioSequences.find("The gene starts ATGGCCAAGTAA and ends.")
    assertEquals(1, found.size)
    assertEquals(BioSequences.Kind.DNA, found[0].kind)
    val nav = SequenceNavigator(context, found[0])
    assertEquals("codon 1, A T G, methionine", nav.speakCurrent())
    assertEquals("codon 2, G C C, alanine", nav.next())
    assertEquals("base 4, G", nav.zoomIn())
    assertEquals("base 5, C", nav.next())
    assertEquals("codon 2, G C C, alanine", nav.zoomOut())
    assertEquals("codon 3, A A G, lysine", nav.next())
    assertEquals("codon 4, T A A, stop", nav.next())
    assertEquals("end of sequence", nav.next())
    assertEquals("DNA sequence, 12 bases, 4 codons, GC content 42 percent", nav.speakAll())
    // Words are not sequences, nor numbered lines of prose.
    assertTrue(BioSequences.find("A cat sat on a mat today.").isEmpty())
    assertEquals("ACGUACGUACGUACGU", BioSequences.find("1 acgu acgu 9 acgu acgu").first().residues)
  }

  @Test
  fun routesAndMovesByKeys() {
    val math = LatexParser.parse("\\frac{x+1}{2}=y")
    val nav = MathNavigator(context, math)
    // ⠹⠭⠬⠂⠌⠆⠼⠀⠨⠅⠀⠽: cell 1 is the x of the numerator.
    val part = MathBrailleParts.partAt(math, 1) { root, mark -> NemethWriter.write(root, mark) }
    assertEquals(MathNode.Ident("x"), part)
    assertEquals("x", nav.moveTo(part!!))
    assertEquals("in numerator, x", nav.whereAmI())
    assertEquals("1", nav.last())
    assertEquals("x", nav.first())
    val y = MathBrailleParts.partAt(math, 11) { root, mark -> NemethWriter.write(root, mark) }
    assertEquals("y", nav.moveTo(y!!))
  }
}
