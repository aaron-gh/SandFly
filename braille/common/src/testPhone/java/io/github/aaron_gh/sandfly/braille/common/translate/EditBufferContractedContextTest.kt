/*
 * Copyright 2026 SandFly contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.aaron_gh.sandfly.braille.common.translate

import android.text.InputType
import android.text.Selection
import android.text.SpannableStringBuilder
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.BaseInputConnection
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.ExtractedText
import android.view.inputmethod.ExtractedTextRequest
import android.view.inputmethod.InputConnectionWrapper
import io.github.aaron_gh.sandfly.braille.common.ImeConnection
import io.github.aaron_gh.sandfly.braille.common.SandFlySpeaker
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleCharacter
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleWord
import io.github.aaron_gh.sandfly.braille.translate.BrailleTranslator
import io.github.aaron_gh.sandfly.braille.translate.GoogleBrailleTranslator
import io.github.aaron_gh.sandfly.braille.translate.TranslationResult
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class EditBufferContractedContextTest {
  private val context = RuntimeEnvironment.getApplication()
  private val commitContexts = mutableListOf<Pair<String, String>>()
  private val cells = mapOf(
    'a' to BrailleCharacter("1"),
    'b' to BrailleCharacter("12"),
    'c' to BrailleCharacter("14"),
    'e' to BrailleCharacter("15"),
    'k' to BrailleCharacter("13"),
    'l' to BrailleCharacter("123"),
    'n' to BrailleCharacter("1345"),
    'o' to BrailleCharacter("135"),
    'p' to BrailleCharacter("1234"),
    'r' to BrailleCharacter("1235"),
    'w' to BrailleCharacter("2456"),
    '?' to BrailleCharacter("236"),
    '.' to BrailleCharacter("256"),
    '#' to BrailleCharacter("3456"),
    ' ' to BrailleCharacter.EMPTY_CELL,
  )
  private val translator = object : BrailleTranslator {
    override fun translateToPrint(word: BrailleWord): String =
      translateToPrint(word, "", "")

    override fun translateToPrint(word: BrailleWord, before: String, after: String): String {
      if (word.isEmpty) return ""
      commitContexts.add(before to after)
      val input = before + translateToPrintPartial(word) + after
      val translated = input.split(' ').joinToString(" ") {
        when (it) {
          "c" -> "can"
          "c?" -> "can?"
          "k" -> "knowledge"
          else -> it
        }
      }
      return translated.substring(before.length, translated.length - after.length)
    }

    override fun translateToPrintPartial(word: BrailleWord): String =
      (0 until word.size()).joinToString("") { index ->
        cells.entries.first { it.value == word.get(index) }.key.toString()
      }.replace("#a", "1").replace("#b", "2").replace("#", "")

    override fun translate(text: CharSequence, cursorPosition: Int): TranslationResult? = null
  }
  private val buffer =
    EditBufferUeb2(
      context,
      GoogleBrailleTranslator(translator, null),
      SandFlySpeaker { _, _, _ -> },
    )

  @Test
  fun correctsTheLastLetterOfACommittedWord() {
    val field = Field("bacl")
    buffer.deleteCharacterBackward(field.connection)
    type("k", field)
    buffer.appendSpace(field.connection)

    assertEquals("back ", field.contents.toString())
  }

  @Test
  fun readsACellTypedAfterAWordInTheEditorAsInsideTheWord() {
    val field = Field("back ")
    buffer.deleteCharacterBackward(field.connection)
    val afterWord = buffer.appendBraille(field.connection, cells.getValue('.'))

    assertEquals(announcementInsideWord("back."), afterWord)
  }

  @Test
  fun readsPunctuationAfterAWordInTheEditorAsInsideTheWord() {
    val field = Field("no")
    val afterWord = buffer.appendBraille(field.connection, cells.getValue('?'))

    assertEquals(announcementInsideWord("no?"), afterWord)
    assertEquals("?", afterWord)
  }

  @Test
  fun readsTheFirstCellAfterASpaceAsTheStartOfAWord() {
    val field = Field("back ")
    val afterSpace = buffer.appendBraille(field.connection, cells.getValue('.'))

    assertEquals(announcementInsideWord("."), afterSpace)
  }

  @Test
  fun correctsTheLastCellOfAWordStillInTheBuffer() {
    val field = Field("")
    type("bacl", field)
    buffer.deleteCharacterBackward(field.connection)
    type("k", field)
    buffer.commit(field.connection)

    assertEquals("back", field.contents.toString())
  }

  @Test
  fun newlineCommitsTheWholeWordAsTextWithoutSendingAnEnterKey() {
    val field = Field("a ")
    val fieldConnection = field.connection
    fieldConnection.editorInfo.inputType =
      InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
    val keysSent = mutableListOf<Int>()
    val input = object : InputConnectionWrapper(fieldConnection.inputConnection, false) {
      override fun sendKeyEvent(event: KeyEvent): Boolean {
        keysSent.add(event.keyCode)
        return super.sendKeyEvent(event)
      }
    }
    val multiline = ImeConnection(input, fieldConnection.editorInfo, fieldConnection.announceType)

    type("back", field)
    buffer.appendNewline(multiline)

    assertEquals("a back\n", field.contents.toString())
    assertEquals(emptyList<Int>(), keysSent)
  }

  @Test
  fun usesTextToTheRightAndKeepsTheCursorAfterTheInsertion() {
    val field = Field("now", cursor = 0)
    type("k", field)
    buffer.commit(field.connection)

    assertEquals("know", field.contents.toString())
    assertEquals(1, Selection.getSelectionStart(field.contents))
  }

  @Test
  fun expandsAStandaloneCellBetweenSpaces() {
    val field = Field("bac now", cursor = 4)
    type("k", field)
    buffer.appendSpace(field.connection)

    assertEquals("bac knowledge now", field.contents.toString())
  }

  @Test
  fun aSpaceSplitsTheBufferedTextAtItsCursor() {
    val field = Field("bac")
    type("kk", field)
    buffer.moveHoldingsCursor(field.connection, 1)
    buffer.appendSpace(field.connection)

    assertEquals("back knowledge", field.contents.toString())
    assertEquals(5, Selection.getSelectionStart(field.contents))
  }

  @Test
  fun usesBothSidesWhenInsertingInsideAWord() {
    val field = Field("bacnow", cursor = 3)
    type("k", field)
    buffer.commit(field.connection)

    assertEquals("backnow", field.contents.toString())
  }

  @Test
  fun keepsAnIncompleteWordOutOfTheEditorAndOnlyExpandsWordsignsAtCommit() {
    val field = Field("")
    type("c", field)
    assertEquals("", field.contents.toString())
    assertEquals(emptyList<Pair<String, String>>(), commitContexts)

    type("rapple", field)
    assertEquals("", field.contents.toString())
    assertEquals(emptyList<Pair<String, String>>(), commitContexts)

    type(" ", field)
    assertEquals("crapple ", field.contents.toString())
    assertEquals(listOf("" to ""), commitContexts)

    // Punctuation waits for the space too, so keyboard echo reads every word at the space.
    type("c?", field)
    assertEquals("crapple ", field.contents.toString())
    type(" ", field)
    assertEquals("crapple can? ", field.contents.toString())
  }

  @Test
  fun replacesADigitWithALetterAndInsertsANewDigitBeforeTheSameSuffix() {
    val field = Field("ab32e", cursor = 2)
    buffer.deleteCharacterForward(field.connection)
    type("k", field)
    buffer.commit(field.connection)
    assertEquals("abk2e", field.contents.toString())
    assertEquals("ab" to "2e", commitContexts.last())
    assertEquals(3, Selection.getSelectionStart(field.contents))

    type("#a", field)
    buffer.commit(field.connection)
    assertEquals("abk12e", field.contents.toString())
    assertEquals("abk" to "2e", commitContexts.last())
    assertEquals(4, Selection.getSelectionStart(field.contents))
  }

  @Test
  fun replacesSelectionWithPunctuationAndKeepsSurroundingDigits() {
    val field = Field("ab3x2e", cursor = 3)
    Selection.setSelection(field.contents, 3, 4)
    type("?", field)
    buffer.commit(field.connection)
    assertEquals("ab3?2e", field.contents.toString())
    assertEquals("ab3" to "2e", commitContexts.last())
    assertEquals(4, Selection.getSelectionStart(field.contents))
  }

  @Test
  fun leavesAPeriodPendingWhileTypingANumber() {
    val field = Field("")
    type("#a.", field)
    assertEquals("", field.contents.toString())
    type("#b", field)
    buffer.appendSpace(field.connection)
    assertEquals("1.2 ", field.contents.toString())
  }

  @Test
  fun usesAnExistingDecimalPointAndDigitsAsContext() {
    val field = Field("a1.2b", cursor = 3)
    type("#a", field)
    buffer.commit(field.connection)

    assertEquals("a1.12b", field.contents.toString())
    assertEquals("a1." to "2b", commitContexts.last())
  }

  @Test
  fun splitCommitAccountsForTheOffsetOfPartialEditorText() {
    val field = Field("a bac", extractionOffset = 2)
    type("kk", field)
    buffer.moveHoldingsCursor(field.connection, 1)
    buffer.appendSpace(field.connection)

    assertEquals("a back knowledge", field.contents.toString())
    assertEquals(7, Selection.getSelectionStart(field.contents))
  }

  /** What typing the last of [letters] says, with the others typed before it in the same word. */
  private fun announcementInsideWord(letters: String): String {
    val field = Field("")
    val fresh =
      EditBufferUeb2(context, GoogleBrailleTranslator(translator, null), SandFlySpeaker { _, _, _ -> })
    var result = ""
    for (letter in letters) {
      result = fresh.appendBraille(field.connection, cells.getValue(letter))
    }
    return result
  }

  private fun type(letters: String, field: Field) {
    for (letter in letters) {
      buffer.appendBraille(field.connection, cells.getValue(letter))
    }
  }

  private inner class Field(text: String, cursor: Int = text.length, extractionOffset: Int = 0) {
    val contents = SpannableStringBuilder(text).also { Selection.setSelection(it, cursor) }
    private val input = object : BaseInputConnection(View(context), true) {
      override fun getEditable() = contents

      override fun sendKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
          when (event.keyCode) {
            KeyEvent.KEYCODE_DEL -> deleteSurroundingText(1, 0)
            KeyEvent.KEYCODE_FORWARD_DEL -> deleteSurroundingText(0, 1)
          }
        }
        return true
      }

      override fun getExtractedText(request: ExtractedTextRequest, flags: Int) =
        ExtractedText().apply {
          this.text = contents.subSequence(extractionOffset, contents.length)
          startOffset = extractionOffset
          selectionStart = Selection.getSelectionStart(contents) - extractionOffset
          selectionEnd = Selection.getSelectionEnd(contents) - extractionOffset
        }
    }
    val connection =
      ImeConnection(
        input,
        EditorInfo().apply { inputType = InputType.TYPE_CLASS_TEXT },
        ImeConnection.AnnounceType.SILENCE,
      )
  }
}
