/*
 * Copyright 2026 SandFly contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License. You may obtain a copy of
 * the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations under
 * the License.
 */

package io.github.aaron_gh.sandfly.braille.translate

import io.github.aaron_gh.sandfly.braille.interfaces.BrailleWord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class PlainLettersTranslatorTest {
  private val translated = mutableListOf<Pair<String, Int>>()

  /** One cell per character, at the same position. */
  private val oneCellEach =
    object : BrailleTranslator {
      override fun translateToPrint(brailleWord: BrailleWord): String = ""

      override fun translateToPrintPartial(brailleWord: BrailleWord): String = ""

      override fun translate(text: CharSequence, cursorPosition: Int): TranslationResult {
        translated += text.toString() to cursorPosition
        return TranslationResult.createUnknown(text, cursorPosition)
      }
    }

  @Test
  fun mathematicalBoldLetterIsTranslatedAsPlainLetter() {
    val text = "𝐁ob" // 𝐁ob
    val result = PlainLettersTranslator(oneCellEach).translate(text, 2)
    assertEquals(listOf("Bob" to 1), translated)
    assertEquals(text, result.text())
    assertEquals(3, result.cells().size())
    assertEquals(listOf(0, 0, 1, 2), result.textToBraillePositions())
    assertEquals(listOf(0, 2, 3), result.brailleToTextPositions())
  }

  @Test
  fun ligatureIsTranslatedAsItsLetters() {
    val result = PlainLettersTranslator(oneCellEach).translate("ﬁx", -1) // ﬁx
    assertEquals(listOf("fix" to -1), translated)
    assertEquals(listOf(0, 2), result.textToBraillePositions())
    assertEquals(listOf(0, 0, 1), result.brailleToTextPositions())
  }

  @Test
  fun cursorAtTheEndStaysAtTheEnd() {
    PlainLettersTranslator(oneCellEach).translate("a𝐁", 3)
    assertEquals(listOf("aB" to 2), translated)
  }

  @Test
  fun textWithoutStyledLettersIsTranslatedAsItIs() {
    val text = "Plain text ™ ½ ²"
    val result = PlainLettersTranslator(oneCellEach).translate(text, 0)
    assertSame(text, result.text())
    assertEquals(listOf(text to 0), translated)
  }

  @Test
  fun plainLetters() {
    assertEquals("R", PlainLettersTranslator.plainOf(0x211D)) // ℝ
    assertEquals("h", PlainLettersTranslator.plainOf(0xFF48)) // fullwidth h
    assertEquals("A", PlainLettersTranslator.plainOf(0x24B6)) // circled A
    assertEquals("7", PlainLettersTranslator.plainOf(0x1D7D5)) // mathematical bold 7
    assertEquals("ffi", PlainLettersTranslator.plainOf(0xFB03))
    assertNull(PlainLettersTranslator.plainOf(0x2122)) // ™
    assertNull(PlainLettersTranslator.plainOf(0x2103)) // ℃
    assertNull(PlainLettersTranslator.plainOf('a'.code))
  }
}
