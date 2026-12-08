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
import androidx.core.content.edit
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.keyboard.words.TestContextModels
import io.github.aaron_gh.sandfly.screenreader.keyboard.words.WordLanguage
import io.github.aaron_gh.sandfly.screenreader.keyboard.words.WordList
import java.io.File
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

/** Word suggestions of the on-screen braille keyboard, in a text field. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BrailleKeyboardWordsTest {
  private lateinit var context: Context
  private lateinit var field: Field
  private val text = EditorInfo().apply { inputType = InputType.TYPE_CLASS_TEXT }

  private class Field(context: Context) : BaseInputConnection(View(context), true) {
    val text: Editable = SpannableStringBuilder().also { Selection.setSelection(it, 0) }

    override fun getEditable(): Editable = text

    fun type(typed: String) {
      commitText(typed, 1)
    }
  }

  @Before
  fun setUp() {
    context = RuntimeEnvironment.getApplication()
    SharedPreferencesUtils.getSharedPreferences(context).edit {
      putString(
        context.getString(R.string.pref_sandfly_keyboard_word_language_key),
        WordLanguage.EN_US.code,
      )
      putString(
        context.getString(R.string.pref_sandfly_keyboard_spell_checker_key),
        SpellingSettings.Checker.OFF.value,
      )
    }
    field = Field(context)
    BrailleKeyboardWords.prepare(context, text, Locale.ENGLISH)
    val deadline = System.currentTimeMillis() + 20_000
    while (WordData.loaded(WordLanguage.EN_US) == null) {
      if (System.currentTimeMillis() > deadline) throw AssertionError("Word list not read")
      ShadowLooper.idleMainLooper()
      Thread.sleep(20)
    }
  }

  private fun suggestions(
    pending: String = "",
    info: EditorInfo = text,
    nextWords: Boolean = false,
  ) = BrailleKeyboardWords.suggestions(context, field, pending, info, Locale.ENGLISH, nextWords)

  @Test
  fun suggestsForTheWordInTheField() {
    field.type("my keyb")
    val words = suggestions()
    assertTrue(words.toString(), "keyboard" in words.take(3))
  }

  @Test
  fun suggestsForTheBrailleHeldForTheWord() {
    // Contracted braille keeps the word out of the field until it ends.
    field.type("my ")
    val words = suggestions(pending = "keyb")
    assertTrue(words.toString(), "keyboard" in words.take(3))
  }

  @Test
  fun noSuggestionsWithoutAWordOrInPasswordFields() {
    field.type("my ")
    assertTrue(suggestions().isEmpty())
    field.type("keyb")
    val password =
      EditorInfo().apply {
        inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
      }
    assertTrue(suggestions(info = password).isEmpty())
  }

  @Test
  fun typesTheSuggestionInPlaceOfTheWord() {
    field.type("my keyb")
    assertTrue(BrailleKeyboardWords.type(field, "keyboard"))
    assertEquals("my keyboard ", field.text.toString())
    assertEquals(field.text.length, Selection.getSelectionStart(field.text))
  }

  @Test
  fun typedSuggestionKeepsTheCapitalOfTheWord() {
    field.type("Keyb")
    assertTrue(BrailleKeyboardWords.type(field, "keyboard"))
    assertEquals("Keyboard ", field.text.toString())
  }

  @Test
  fun nothingTypedWithoutAWordOrAPlaceForTheNext() {
    field.type("my,")
    assertFalse(BrailleKeyboardWords.type(field, "keyboard"))
    assertEquals("my,", field.text.toString())
  }

  @Test
  fun nextWordsAfterAWordAndASpace() {
    val list =
      listOf(
          "src/phone/assets/word_lists/en_us.txt",
          "screenreader/src/phone/assets/word_lists/en_us.txt",
        )
        .map(::File)
        .first { it.exists() }
        .bufferedReader()
        .use { WordList.read(it, WordLanguage.EN_US) }
    val thank = list.idOf("thank")
    val you = list.idOf("you")
    val suggester = WordData.loaded(WordLanguage.EN_US)!!
    suggester.context =
      TestContextModels.model(maxOf(thank, you) + 1, listOf(Triple(thank, you, 0.6)))
    try {
      field.type("thank ")
      assertTrue(suggestions().isEmpty())
      assertEquals(listOf("you"), suggestions(nextWords = true))
      // Braille held for a word: suggestions for it.
      assertFalse("you" in suggestions(pending = "keyb", nextWords = true))
      assertTrue(BrailleKeyboardWords.type(field, "you"))
      assertEquals("thank you ", field.text.toString())
    } finally {
      suggester.context = null
    }
  }

  @Test
  fun brailleLanguageWithoutAWordListHasNoSuggestions() {
    field.type("keyb")
    val words =
      BrailleKeyboardWords.suggestions(context, field, "", text, Locale.forLanguageTag("ja"), true)
    assertTrue(words.toString(), words.isEmpty())
  }
}
