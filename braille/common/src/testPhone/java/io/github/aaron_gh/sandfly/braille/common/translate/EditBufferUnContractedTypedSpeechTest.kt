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

package io.github.aaron_gh.sandfly.braille.common.translate

import android.text.InputType
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import io.github.aaron_gh.sandfly.braille.common.ImeConnection
import io.github.aaron_gh.sandfly.braille.common.ImeConnection.AnnounceType
import io.github.aaron_gh.sandfly.braille.common.SandFlySpeaker
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleCharacter
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleWord
import io.github.aaron_gh.sandfly.braille.translate.BrailleTranslator
import io.github.aaron_gh.sandfly.braille.translate.TranslationResult
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions
import java.lang.reflect.Proxy
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Characters typed into a text field are said by the keyboard before the field gets them. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class EditBufferUnContractedTypedSpeechTest {
  /** What was typed when each character was said, and the character. */
  private val typed = mutableListOf<Pair<String, String>>()
  /** Each replacement made by the translation: the text before, after, and what was said. */
  private val replacements = mutableListOf<Triple<String, String, String>>()
  /** What was typed in the field when each replacement was said. */
  private val replacedComposing = mutableListOf<String>()
  private var composing = ""
  private val speaker =
    object : SandFlySpeaker {
      override fun speak(text: CharSequence, delayMs: Int, speakOptions: SpeakOptions) {}

      override fun speakTyped(text: CharSequence) {
        typed += composing to text.toString()
      }

      override fun speakTypedReplacement(
        before: CharSequence,
        after: CharSequence,
        typedText: CharSequence,
      ) {
        replacements += Triple(before.toString(), after.toString(), typedText.toString())
        // Said before the field gets the replacement.
        replacedComposing += composing
      }
    }
  private val buffer =
    object : EditBufferUnContracted(RuntimeEnvironment.getApplication(), TRANSLATOR, speaker) {}

  @Test
  fun charactersAreSaidBeforeTheFieldGetsThem() {
    buffer.appendBraille(connection(TEXT), cell("1"))
    buffer.appendBraille(connection(TEXT), cell("12"))
    assertEquals(listOf("" to "a", "a" to "b"), typed)
    assertEquals("ab", composing)
  }

  @Test
  fun textThatReplacesEarlierTextIsSaidAsTyped_andMarkedAsAReplacement() {
    buffer.appendBraille(connection(TEXT), cell("1"))
    buffer.appendBraille(connection(TEXT), cell("6"))
    buffer.appendBraille(connection(TEXT), cell("2356"))
    assertEquals(listOf("" to "a", "a" to "_"), typed)
    assertEquals(listOf(Triple("a_", "a)", ")")), replacements)
    assertEquals(listOf("a_"), replacedComposing)
    assertEquals("a)", composing)
  }

  @Test
  fun replacementIsMarkedWithCharacterEchoOff() {
    buffer.appendBraille(connection(TEXT, AnnounceType.SILENCE), cell("6"))
    buffer.appendBraille(connection(TEXT, AnnounceType.SILENCE), cell("2356"))
    assertEquals(emptyList<Pair<String, String>>(), typed)
    assertEquals(listOf(Triple("_", ")", "")), replacements)
  }

  @Test
  fun charactersAreNotSaidWithCharacterEchoOff() {
    buffer.appendBraille(connection(TEXT, AnnounceType.SILENCE), cell("1"))
    assertEquals(emptyList<Pair<String, String>>(), typed)
  }

  @Test
  fun passwordCharactersAreNotSaidThisWay() {
    buffer.appendBraille(connection(PASSWORD), cell("1"))
    assertEquals(emptyList<Pair<String, String>>(), typed)
  }

  private fun cell(dots: String) = BrailleCharacter(dots)

  private fun connection(
    inputType: Int,
    announceType: AnnounceType = AnnounceType.NORMAL,
  ): ImeConnection {
    val editorInfo = EditorInfo()
    editorInfo.inputType = inputType
    val inputConnection =
      Proxy.newProxyInstance(javaClass.classLoader, arrayOf(InputConnection::class.java)) {
        _,
        method,
        args ->
        when (method.name) {
          "setComposingText" -> {
            composing = args[0].toString()
            true
          }
          "getTextBeforeCursor" -> ""
          "getTextAfterCursor" -> ""
          else -> if (method.returnType == Boolean::class.javaPrimitiveType) true else null
        }
      } as InputConnection
    return ImeConnection(inputConnection, editorInfo, announceType)
  }

  private companion object {
    const val TEXT = InputType.TYPE_CLASS_TEXT
    const val PASSWORD = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD

    /** Letters a and b, dot 6 as a low line, and dots 6-2356 as one right parenthesis. */
    val TRANSLATOR: BrailleTranslator =
      object : BrailleTranslator {
        override fun translateToPrint(brailleWord: BrailleWord): String {
          val cells = brailleWord.toList().map { it.toString() }
          val out = StringBuilder()
          var i = 0
          while (i < cells.size) {
            when {
              cells[i] == "6" && cells.getOrNull(i + 1) == "2356" -> {
                out.append(')')
                i++
              }
              cells[i] == "6" -> out.append('_')
              cells[i] == "1" -> out.append('a')
              cells[i] == "12" -> out.append('b')
            }
            i++
          }
          return out.toString()
        }

        override fun translateToPrintPartial(brailleWord: BrailleWord): String =
          translateToPrint(brailleWord)

        override fun translate(text: CharSequence, cursorPosition: Int): TranslationResult? = null
      }
  }
}
