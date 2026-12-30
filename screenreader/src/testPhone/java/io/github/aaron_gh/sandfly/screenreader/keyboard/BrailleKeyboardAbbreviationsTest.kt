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

package io.github.aaron_gh.sandfly.screenreader.keyboard

import android.content.Context
import android.text.Editable
import android.text.InputType
import android.text.Selection
import android.text.SpannableStringBuilder
import android.view.View
import android.view.inputmethod.BaseInputConnection
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.ExtractedText
import android.view.inputmethod.ExtractedTextRequest
import androidx.core.content.edit
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** The Abbreviations list on the on-screen braille keyboard, after the space or new line it types. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BrailleKeyboardAbbreviationsTest {
  private lateinit var context: Context
  private lateinit var field: Field
  private val text = EditorInfo().apply { inputType = InputType.TYPE_CLASS_TEXT }

  /** A text field; with [extracts], it tells where the cursor is, as most fields do. */
  private class Field(context: Context, private val extracts: Boolean = true) :
    BaseInputConnection(View(context), true) {
    val text: Editable = SpannableStringBuilder().also { Selection.setSelection(it, 0) }

    override fun getEditable(): Editable = text

    override fun getExtractedText(request: ExtractedTextRequest?, flags: Int): ExtractedText? {
      if (!extracts) return null
      return ExtractedText().also {
        it.text = text.toString()
        it.startOffset = 0
        it.selectionStart = Selection.getSelectionStart(text)
        it.selectionEnd = Selection.getSelectionEnd(text)
      }
    }

    fun type(typed: String) {
      commitText(typed, 1)
    }

    val cursor: Int
      get() = Selection.getSelectionStart(text)
  }

  @Before
  fun setUp() {
    context = RuntimeEnvironment.getApplication()
    SharedPreferencesUtils.getSharedPreferences(context).edit {
      putString(Abbreviations.KEY, "almt\t12 Main Street\nomw\ton my way")
      // The UEB contractions of the SandFly keyboard don't apply to the braille keyboard.
      putBoolean(context.getString(R.string.pref_sandfly_keyboard_ueb_contractions_key), true)
    }
    BrailleKeyboardAbbreviations.reset()
    field = Field(context)
  }

  private fun expand(ending: Char = ' ', info: EditorInfo = text, into: Field = field) =
    BrailleKeyboardAbbreviations.expand(context, into, info, ending)

  @Test
  fun spaceAfterAnAbbreviation_putsItsTextInItsPlace() {
    field.type("my almt ")
    assertEquals("12 Main Street", expand())
    assertEquals("my 12 Main Street ", field.text.toString())
    assertEquals(field.text.length, field.cursor)
  }

  @Test
  fun newLineAfterAnAbbreviation_putsItsTextInItsPlace() {
    field.type("almt\n")
    assertEquals("12 Main Street", expand('\n'))
    assertEquals("12 Main Street\n", field.text.toString())
  }

  @Test
  fun punctuationAfterTheAbbreviation_staysAfterItsText() {
    field.type("see omw. ")
    assertEquals("on my way", expand())
    assertEquals("see on my way. ", field.text.toString())
  }

  @Test
  fun capitalAtTheStartOfASentence_isKept() {
    field.type("Done. Omw ")
    assertEquals("On my way", expand())
    assertEquals("Done. On my way ", field.text.toString())
  }

  @Test
  fun otherWordsAndUebContractions_stayAsTyped() {
    field.type("almost td ")
    assertNull(expand())
    assertEquals("almost td ", field.text.toString())
  }

  @Test
  fun withoutTheEndingBeforeTheCursor_nothingIsExpanded() {
    field.type("almt")
    assertNull(expand())
    field.type("\n")
    // A space wasn't typed: the new line is the last character.
    assertNull(expand(' '))
    assertEquals("almt\n", field.text.toString())
  }

  @Test
  fun fieldsWithoutSuggestions_areLeftAlone() {
    for (inputType in
      listOf(
        InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD,
        InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
        InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI,
        InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS,
        InputType.TYPE_CLASS_NUMBER,
      )) {
      val other = Field(context)
      other.type("almt ")
      assertNull(expand(info = EditorInfo().apply { this.inputType = inputType }, into = other))
      assertEquals("almt ", other.text.toString())
    }
  }

  @Test
  fun deleteRightAfter_putsBackTheAbbreviation() {
    field.type("my almt ")
    expand()
    assertEquals(
      context.getString(R.string.sandfly_keyboard_expansion_undone, "almt"),
      BrailleKeyboardAbbreviations.undo(context, field),
    )
    assertEquals("my almt ", field.text.toString())
    assertEquals(field.text.length, field.cursor)
    // Only once.
    assertNull(BrailleKeyboardAbbreviations.undo(context, field))
    assertEquals("my almt ", field.text.toString())
  }

  @Test
  fun afterTheAbbreviationIsPutBack_theNextSpaceDoesNotExpandIt() {
    field.type("almt ")
    expand()
    BrailleKeyboardAbbreviations.undo(context, field)
    field.type(" ")
    assertNull(expand())
    assertEquals("almt  ", field.text.toString())
  }

  @Test
  fun afterMoreTyping_deleteDoesNotPutBackTheAbbreviation() {
    field.type("almt ")
    expand()
    field.type("x")
    assertNull(BrailleKeyboardAbbreviations.undo(context, field))
    assertEquals("12 Main Street x", field.text.toString())
  }

  @Test
  fun fieldThatDoesNotTellTheCursor_stillExpandsAndPutsBack() {
    val plain = Field(context, extracts = false)
    plain.type("say omw ")
    assertEquals("on my way", expand(into = plain))
    assertEquals("say on my way ", plain.text.toString())
    assertEquals(
      context.getString(R.string.sandfly_keyboard_expansion_undone, "omw"),
      BrailleKeyboardAbbreviations.undo(context, plain),
    )
    assertEquals("say omw ", plain.text.toString())
  }

  @Test
  fun listChanges_areReadAgain() {
    field.type("almt ")
    assertEquals("12 Main Street", expand())
    SharedPreferencesUtils.getSharedPreferences(context).edit {
      putString(Abbreviations.KEY, "almt\t5 High Street")
    }
    field.type("almt ")
    assertEquals("5 High Street", expand())
    assertEquals("12 Main Street 5 High Street ", field.text.toString())
  }
}
