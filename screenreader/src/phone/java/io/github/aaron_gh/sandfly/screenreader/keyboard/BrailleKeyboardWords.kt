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
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.ExtractedTextRequest
import android.view.inputmethod.InputConnection
import io.github.aaron_gh.sandfly.screenreader.keyboard.words.WordLanguage
import io.github.aaron_gh.sandfly.screenreader.keyboard.words.WordSuggester
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import java.util.Locale

/**
 * Word suggestions for the on-screen braille keyboard from the word lists of the SandFly keyboard
 * ([WordData]): corrections and longer words for the word typed, as the SandFly keyboard's Word
 * suggestions. The language is the braille typing language where a word list has it, the Word
 * list language where that is of the same language. The braille keyboard's own Word suggestions
 * setting decides whether it asks.
 */
internal object BrailleKeyboardWords : BrailleWordSource {

  override fun prepare(context: Context, info: EditorInfo, locale: Locale?) {
    if (!WordInput.takesWords(info.inputType)) return
    val language = language(context, locale) ?: return
    WordData.suggester(context, language, spellChoice(context, language))
  }

  override fun suggestions(
    context: Context,
    connection: InputConnection,
    pending: String,
    info: EditorInfo,
    locale: Locale?,
    nextWords: Boolean,
  ): List<String> {
    if (!WordInput.takesWords(info.inputType)) return emptyList()
    val language = language(context, locale) ?: return emptyList()
    val before =
      connection.getTextBeforeCursor(WordInput.MAX_BEFORE, 0)?.toString() ?: return emptyList()
    val after = connection.getTextAfterCursor(1, 0)?.firstOrNull()
    val fieldStart = before.length < WordInput.MAX_BEFORE
    val word = WordInput.wordBefore(before + pending, after, fieldStart)
    if (word == null && !(nextWords && pending.isEmpty())) return emptyList()
    val place = word ?: WordInput.nextWordContext(before, after, fieldStart) ?: return emptyList()
    val suggester =
      WordData.suggester(context, language, spellChoice(context, language)) ?: return emptyList()
    if (word == null) {
      return suggester.nextWords(place.previous, place.sentenceStart, WordSuggester.MAX_SUGGESTIONS)
    }
    return suggester.suggestions(
      word.text,
      WordSuggester.MAX_SUGGESTIONS,
      word.previous,
      word.sentenceStart,
    )
  }

  override fun type(connection: InputConnection, word: String): Boolean {
    if (word.isEmpty()) return false
    val before =
      connection.getTextBeforeCursor(WordInput.MAX_BEFORE, 0)?.toString() ?: return false
    val after = connection.getTextAfterCursor(1, 0)?.firstOrNull()
    val fieldStart = before.length < WordInput.MAX_BEFORE
    val typed =
      WordInput.wordBefore(before, after, fieldStart)
        ?: WordInput.nextWordContext(before, after, fieldStart)
        ?: return false
    // The braille keyboard can give the word a capital as it goes into the field, at the start of a
    // sentence.
    val text =
      if (typed.text.firstOrNull()?.isUpperCase() == true && word[0].isLowerCase()) {
        word.replaceFirstChar { it.titlecase(Locale.getDefault()) }
      } else {
        word
      } + " "
    SandFlyKeyboardHost.expectEdit(removed = typed.text.length, added = text.length)
    connection.beginBatchEdit()
    // A next word is typed at the cursor; a word typed is replaced.
    if (typed.text.isNotEmpty()) {
      val cursor = cursorPosition(connection)
      if (cursor != null) {
        // One change of the text, as the SandFly keyboard makes it.
        connection.setComposingRegion(cursor - typed.text.length, cursor)
      } else {
        connection.deleteSurroundingText(typed.text.length, 0)
      }
    }
    connection.commitText(text, 1)
    connection.endBatchEdit()
    return true
  }

  override fun expandAbbreviation(
    context: Context,
    connection: InputConnection,
    info: EditorInfo,
    ending: Char,
  ): String? = BrailleKeyboardAbbreviations.expand(context, connection, info, ending)

  override fun undoAbbreviationExpansion(context: Context, connection: InputConnection): String? =
    BrailleKeyboardAbbreviations.undo(context, connection)

  /**
   * The word list language for [locale]: the Word list language where it is of the same language
   * or no locale is given, else the word list of [locale], or null without one.
   */
  fun language(context: Context, locale: Locale?): WordLanguage? {
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    val setting = SpellingSettings.wordListLanguage(context, prefs)
    if (locale == null || locale.language.isEmpty()) return setting
    if (setting != null && setting.locale.language == locale.language) return setting
    return WordLanguage.forLocale(locale)
  }

  /**
   * The spell checker the settings choose, for [language]: the Spell checker language where it is
   * of the same language, else [language].
   */
  private fun spellChoice(context: Context, language: WordLanguage): SpellChoice {
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    val chosen = SpellingSettings.language(context, prefs)
    val spellLanguage =
      chosen?.takeIf { it.locale.language == language.locale.language } ?: language
    return SpellChoice.of(context, SpellingSettings.checker(context, prefs), spellLanguage)
  }

  /** Where the cursor of [connection] is, or null where there is a selection or no answer. */
  private fun cursorPosition(connection: InputConnection): Int? {
    val extracted = connection.getExtractedText(ExtractedTextRequest(), 0) ?: return null
    if (extracted.selectionStart < 0 || extracted.selectionStart != extracted.selectionEnd) {
      return null
    }
    return extracted.startOffset + extracted.selectionStart
  }
}
