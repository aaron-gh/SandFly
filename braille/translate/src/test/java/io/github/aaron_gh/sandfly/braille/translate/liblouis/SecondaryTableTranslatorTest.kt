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

package com.google.android.accessibility.braille.translate.liblouis

import com.google.android.accessibility.braille.interfaces.BrailleCharacter
import com.google.android.accessibility.braille.interfaces.BrailleWord
import com.google.android.accessibility.braille.translate.BrailleTranslator
import com.google.android.accessibility.braille.translate.TranslationResult
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SecondaryTableTranslatorTest {
  private val calls = mutableListOf<String>()

  /** Gives [cellsPerChar] cells of dots 1 for each character, or dots 2 for the cursor's. */
  private inner class Fake(private val name: String, private val cellsPerChar: Int) :
    BrailleTranslator {
    override fun translateToPrint(brailleWord: BrailleWord): String = name

    override fun translateToPrintPartial(brailleWord: BrailleWord): String = "$name partial"

    override fun translate(text: CharSequence, cursorPosition: Int): TranslationResult {
      calls += "$name [$text] $cursorPosition"
      val cells = BrailleWord()
      val textToBraille = mutableListOf<Int>()
      val brailleToText = mutableListOf<Int>()
      for (i in text.indices) {
        textToBraille += cells.size()
        repeat(cellsPerChar) {
          cells.append(BrailleCharacter(if (i == cursorPosition) "2" else "1"))
          brailleToText += i
        }
      }
      return TranslationResult.builder()
        .setText(text)
        .setCells(cells)
        .setTextToBraillePositions(textToBraille)
        .setBrailleToTextPositions(brailleToText)
        .setCursorBytePosition(
          if (cursorPosition in text.indices) cursorPosition * cellsPerChar else -1
        )
        .build()
    }
  }

  /**
   * The main table defines everything but Han characters, Cyrillic and Greek capitals, and of the
   * characters outside the BMP only the new moon, as the Slovak table does. As liblouis is asked,
   * a surrogate pair is checked whole, and a lone surrogate is undefined.
   */
  private inner class Definitions : SecondaryTableTranslator.CharacterDefinitions {
    var generation = 0
    val checked = mutableListOf<String>()

    override fun defined(text: String): BooleanArray {
      checked += text
      val defined = BooleanArray(text.length)
      var i = 0
      while (i < text.length) {
        val codePoint = text.codePointAt(i)
        val end = i + Character.charCount(codePoint)
        val script = Character.UnicodeScript.of(codePoint)
        defined.fill(
          when {
            Character.isSupplementaryCodePoint(codePoint) -> codePoint == NEW_MOON
            Character.isSurrogate(text[i]) -> false
            else ->
              script != Character.UnicodeScript.HAN &&
                script != Character.UnicodeScript.CYRILLIC &&
                !(script == Character.UnicodeScript.GREEK && Character.isUpperCase(codePoint))
          },
          i,
          end,
        )
        i = end
      }
      return defined
    }

    override fun generation(): Int = generation
  }

  private val main = Fake("main", 1)
  private val secondary = Fake("secondary", 2)
  private val definitions = Definitions()
  private var compileChecks = 0
  private var compiles = true

  private fun translator() =
    SecondaryTableTranslator(
      main,
      secondary,
      definitions,
      {
        compileChecks++
        compiles
      },
      "test",
    )

  @Test
  fun textTheMainTableDefinesIsTranslatedWhole() {
    val result = translator().translate("abc def", 2)
    assertEquals(listOf("main [abc def] 2"), calls)
    assertEquals(7, result.cells().size())
    assertEquals(0, compileChecks)
  }

  @Test
  fun undefinedCharactersAreTranslatedWithTheSecondaryTable() {
    val result = translator().translate("ab中文 cd", -1)
    assertEquals(listOf("main [ab] -1", "secondary [中文] -1", "main [ cd] -1"), calls)
    assertEquals(2 + 4 + 3, result.cells().size())
    assertEquals(listOf(0, 1, 2, 4, 6, 7, 8), result.textToBraillePositions())
    assertEquals(listOf(0, 1, 2, 2, 3, 3, 4, 5, 6), result.brailleToTextPositions())
    assertEquals(-1, result.cursorBytePosition())
  }

  @Test
  fun whitespaceBetweenUndefinedCharactersJoinsTheirRuns() {
    translator().translate("a中 文b", -1)
    assertEquals(listOf("main [a] -1", "secondary [中 文] -1", "main [b] -1"), calls)
  }

  @Test
  fun lettersOfTheSameScriptJoinTheRun() {
    // Only the capital is undefined, but the whole Greek word goes to the secondary table.
    translator().translate("x Καλη y", -1)
    assertEquals(listOf("main [x ] -1", "secondary [Καλη] -1", "main [ y] -1"), calls)
  }

  @Test
  fun lettersOfOtherScriptsStayWithTheMainTable() {
    translator().translate("Android系统", -1)
    assertEquals(listOf("main [Android] -1", "secondary [系统] -1"), calls)
  }

  @Test
  fun cursorIsMappedInItsRun() {
    val result = translator().translate("ab中c", 2)
    assertEquals(listOf("main [ab] -1", "secondary [中] 0", "main [c] -1"), calls)
    assertEquals(2, result.cursorBytePosition())
    assertEquals(BrailleCharacter("2"), result.cells().get(2))
    assertEquals(5, translator().translate("ab中c", 4).cursorBytePosition())
  }

  @Test
  fun cursorAfterTheMainTableRun() {
    assertEquals(3, translator().translate("中a", 2).cursorBytePosition())
    assertEquals(2, translator().translate("中a", 1).cursorBytePosition())
  }

  @Test
  fun emojiTheMainTableDefinesStaysWithIt() {
    translator().translate("Test $NEW_MOON_TEXT mesiac", -1)
    assertEquals(listOf("main [Test $NEW_MOON_TEXT mesiac] -1"), calls)
  }

  @Test
  fun emojiThatShareTheirFirstUnitAreCheckedApart() {
    // Both are U+D83C followed by a second unit; only the new moon is defined.
    val translator = translator()
    translator.translate("a$NEW_MOON_TEXT$GLOBE_TEXT", -1)
    assertEquals(listOf("main [a$NEW_MOON_TEXT] -1", "secondary [$GLOBE_TEXT] -1"), calls)
    assertEquals(listOf("a$NEW_MOON_TEXT$GLOBE_TEXT"), definitions.checked)
    calls.clear()
    translator.translate("$GLOBE_TEXT$NEW_MOON_TEXT", -1)
    assertEquals(listOf("secondary [$GLOBE_TEXT] -1", "main [$NEW_MOON_TEXT] -1"), calls)
    assertEquals(1, definitions.checked.size)
  }

  @Test
  fun loneSurrogatesAreCheckedApartAndKept() {
    // The halves of the new moon, each alone, as in a label cut in the middle of an emoji.
    val high = NEW_MOON_TEXT[0]
    val low = NEW_MOON_TEXT[1]
    val translator = translator()
    assertArrayEquals(
      booleanArrayOf(true, false, true),
      translator.secondaryCharacters("${high}x$low"),
    )
    assertEquals(listOf("$high x$low"), definitions.checked)
    translator.secondaryCharacters("${high}x$low")
    assertEquals(1, definitions.checked.size)
  }

  @Test
  fun brailleUnicodeStaysWithTheMainTable() {
    val translator =
      SecondaryTableTranslator(
        main,
        secondary,
        object : SecondaryTableTranslator.CharacterDefinitions {
          override fun defined(text: String) = BooleanArray(text.length)

          override fun generation() = 0
        },
        { true },
        "test",
      )
    assertNull(translator.secondaryCharacters("⠁ ⠃"))
  }

  @Test
  fun secondaryTableThatDoesNotCompileIsLeftOut() {
    compiles = false
    val translator = translator()
    translator.translate("ab中", -1)
    translator.translate("文", -1)
    assertEquals(listOf("main [ab中] -1", "main [文] -1"), calls)
    assertEquals(1, compileChecks)
  }

  @Test
  fun definitionsAreCheckedOncePerCharacter() {
    val translator = translator()
    translator.translate("abba中", -1)
    translator.translate("ab中c", -1)
    assertEquals(listOf("ab中", "c"), definitions.checked)
    definitions.generation++
    translator.translate("ab", -1)
    assertEquals(listOf("ab中", "c", "ab"), definitions.checked)
  }

  @Test
  fun unknownDefinitionsTranslateWithTheMainTable() {
    val translator =
      SecondaryTableTranslator(
        main,
        secondary,
        object : SecondaryTableTranslator.CharacterDefinitions {
          override fun defined(text: String): BooleanArray? = null

          override fun generation() = 0
        },
        { true },
        "test",
      )
    translator.translate("ab中", 1)
    assertEquals(listOf("main [ab中] 1"), calls)
  }

  @Test
  fun brailleIsReadWithTheMainTable() {
    assertEquals("main", translator().translateToPrint(BrailleWord()))
    assertEquals("main partial", translator().translateToPrintPartial(BrailleWord()))
  }

  @Test
  fun charactersCheckedAreBounded() {
    val translator = translator()
    val text = buildString {
      for (i in 0 until SecondaryTableTranslator.MAX_CACHED_CHARACTERS + 10) {
        append((0x4e00 + i).toChar())
      }
    }
    translator.translate(text, -1)
    translator.translate(text.substring(0, 10), -1)
    // The first characters were removed from the cache and are checked again.
    assertEquals(text.substring(0, 10), definitions.checked.last())
    assertArrayEquals(BooleanArray(10) { true }, translator.secondaryCharacters(text.substring(0, 10)))
  }

  private companion object {
    const val NEW_MOON = 0x1F311
    const val GLOBE = 0x1F30D
    val NEW_MOON_TEXT = String(Character.toChars(NEW_MOON))
    val GLOBE_TEXT = String(Character.toChars(GLOBE))
  }
}
