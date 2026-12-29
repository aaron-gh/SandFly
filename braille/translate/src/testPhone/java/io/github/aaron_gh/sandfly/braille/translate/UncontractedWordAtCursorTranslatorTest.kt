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

import io.github.aaron_gh.sandfly.braille.interfaces.BrailleCharacter
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleWord
import org.junit.Assert.assertEquals
import org.junit.Test

class UncontractedWordAtCursorTranslatorTest {
  private val calls = mutableListOf<String>()

  /** "Contracted": each word becomes one cell of dot 1. */
  private val contracted =
    object : BrailleTranslator {
      override fun translateToPrint(brailleWord: BrailleWord): String = "contracted"

      override fun translateToPrintPartial(brailleWord: BrailleWord): String = ""

      override fun translate(text: CharSequence, cursorPosition: Int): TranslationResult {
        calls += "c:$text"
        val cells = BrailleWord()
        val textToBraille = mutableListOf<Int>()
        val brailleToText = mutableListOf<Int>()
        var i = 0
        while (i < text.length) {
          if (text[i] == ' ') {
            textToBraille += cells.size()
            brailleToText += i
            cells.append(BrailleCharacter.EMPTY_CELL)
            i++
          } else {
            var j = i
            while (j < text.length && text[j] != ' ') j++
            repeat(j - i) { textToBraille += cells.size() }
            brailleToText += i
            cells.append(BrailleCharacter("1"))
            i = j
          }
        }
        return TranslationResult.builder()
          .setText(text)
          .setCells(cells)
          .setTextToBraillePositions(textToBraille)
          .setBrailleToTextPositions(brailleToText)
          .setCursorBytePosition(-1)
          .build()
      }
    }

  /** "Uncontracted": one cell per character. */
  private val uncontracted =
    object : BrailleTranslator {
      override fun translateToPrint(brailleWord: BrailleWord): String = "uncontracted"

      override fun translateToPrintPartial(brailleWord: BrailleWord): String = ""

      override fun translate(text: CharSequence, cursorPosition: Int): TranslationResult {
        calls += "u:$text"
        return TranslationResult.createUnknown(text, cursorPosition)
      }
    }

  private val translator = UncontractedWordAtCursorTranslator(contracted, uncontracted)

  @Test
  fun wordAtCursorIsUncontracted() {
    // "ab cde fg" with the cursor in "cde".
    val result = translator.translate("ab cde fg", 4)
    assertEquals(listOf("c:ab ", "u:cde", "c: fg"), calls)
    // ab -> 1 cell, space, cde -> 3 cells, space, fg -> 1 cell.
    assertEquals(7, result.cells().size())
    assertEquals(listOf(0, 0, 1, 2, 3, 4, 5, 6, 6), result.textToBraillePositions())
    assertEquals(listOf(0, 2, 3, 4, 5, 6, 7), result.brailleToTextPositions())
    assertEquals(3, result.cursorBytePosition())
  }

  @Test
  fun wordEndingAtTheCursorIsUncontracted() {
    val result = translator.translate("ab cd", 5)
    assertEquals(listOf("c:ab ", "u:cd"), calls)
    assertEquals(4, result.cursorBytePosition())
  }

  @Test
  fun cursorBetweenSpacesTranslatesAllContracted() {
    translator.translate("ab  cd", 3)
    assertEquals(listOf("c:ab  cd"), calls)
  }

  @Test
  fun noCursorTranslatesAllContracted() {
    translator.translate("ab cd", -1)
    assertEquals(listOf("c:ab cd"), calls)
  }

  @Test
  fun cellsAreTranslatedWithTheContractedTable() {
    assertEquals("contracted", translator.translateToPrint(BrailleWord()))
  }
}
