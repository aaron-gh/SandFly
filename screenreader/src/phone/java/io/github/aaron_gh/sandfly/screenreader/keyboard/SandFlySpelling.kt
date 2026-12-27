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
import android.content.SharedPreferences
import android.os.SystemClock
import androidx.annotation.VisibleForTesting
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.screenreader.keyboard.words.WordLanguage
import io.github.aaron_gh.sandfly.screenreader.keyboard.words.WordList
import io.github.aaron_gh.sandfly.screenreader.keyboard.words.WordSuggester
import io.github.aaron_gh.sandfly.screenreader.report.ReportNotes
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.SpellChecker
import java.util.Locale

/**
 * The SandFly keyboard's spell checking for other ways of typing and reading text: proofreading
 * (the Proofread reading control, typo hints and the suggestions menu, also in the braille
 * keyboard) and the handwriting keyboard. It applies while Spell checker is Downloaded dictionary
 * and the dictionary is open; otherwise they work as before.
 */
internal object SandFlySpelling {

  /**
   * The keyboard's suggester with its downloaded dictionary open, or null where Spell checker
   * isn't Downloaded dictionary or the dictionary or word list isn't ready. Starts reading them.
   * [keyboard] is the language of the keyboard in use where the check follows it
   * ([languages]). Main thread.
   */
  fun suggester(context: Context, keyboard: Locale? = null): WordSuggester? {
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    if (SpellingSettings.checker(context, prefs) != SpellingSettings.Checker.DICTIONARY) return null
    val (listLanguage, language) = languages(context, prefs, keyboard) ?: return null
    if (!SpellDictionaries.isDownloaded(context, language)) return null
    val choice = SpellChoice(SpellingSettings.Checker.DICTIONARY, language, downloaded = true)
    val suggester = WordData.suggester(context, listLanguage, choice) ?: return null
    val check = suggester.spellCheck as? KeyboardSpellCheck ?: return null
    return if (check.hasDictionary) suggester else null
  }

  /**
   * The word list and dictionary languages of a check: with [keyboard], the language of the
   * keyboard in use, such as the braille keyboard's table language, the word list of its language
   * ([BrailleKeyboardWords.language]) and the Spell checker language where it is of that language,
   * else the list's; without, the Word list language and the Spell checker language. Null where
   * there is no such word list.
   */
  @VisibleForTesting
  internal fun languages(
    context: Context,
    prefs: SharedPreferences,
    keyboard: Locale?,
  ): Pair<WordLanguage, WordLanguage>? {
    if (keyboard == null || keyboard.language.isEmpty()) {
      val language = SpellingSettings.language(context, prefs) ?: return null
      val list = SpellingSettings.wordListLanguage(context, prefs) ?: return null
      return list to language
    }
    val list = BrailleKeyboardWords.language(context, keyboard) ?: return null
    val spell =
      SpellingSettings.language(context, prefs)?.takeIf {
        it.locale.language == list.locale.language
      } ?: list
    return list to spell
  }

  /** Whether the dictionary of [suggester] accepts [word] as written or in lowercase. */
  fun isSpelledRight(suggester: WordSuggester, word: String): Boolean {
    val check = suggester.spellCheck ?: return true
    val normal = WordSuggester.normalized(word)
    if (check.isCorrect(normal, typed = false) == true) return true
    val lower = suggester.language.lowercase(normal)
    return lower != normal && check.isCorrect(lower, typed = false) == true ||
      suggester.learned.isAdded(lower)
  }

  /**
   * The handwriting keyboard's [candidates], most likely first, with a word the dictionary accepts
   * first where the most likely one isn't, and else the correction of the most likely one after it.
   * [before] is the text before the cursor. Letters and writings of several words stay as they are.
   */
  fun rankHandwriting(context: Context, candidates: List<String>, before: String): List<String> {
    val top = candidates.firstOrNull() ?: return candidates
    if (top.length < 2 || !WordSuggester.isTypedWord(top)) return candidates
    val suggester = suggester(context) ?: return candidates
    if (isSpelledRight(suggester, top)) return candidates
    val right =
      candidates.firstOrNull { WordSuggester.isTypedWord(it) && isSpelledRight(suggester, it) }
    if (right != null) return listOf(right) + (candidates - right)
    val (previous, sentenceStart) = contextOf(before)
    val correction =
      suggester.correction(top, sentenceStart, previous) ?: return candidates
    if (correction in candidates) return candidates
    return listOf(top, correction) + candidates.drop(1)
  }

  /**
   * The word that [text] up to [limit] ends with after spaces, and whether a sentence starts after
   * it.
   */
  fun contextOf(text: CharSequence, limit: Int = text.length): Pair<String?, Boolean> {
    val before = text
    var end = limit
    while (end > 0 && before[end - 1] == ' ') end--
    if (end == 0) return null to true
    val last = before[end - 1]
    if (last in WordInput.SENTENCE_ENDS) return null to true
    if (end == limit || !WordList.isWordCharacter(last)) return null to false
    var start = end
    while (start > 0 && WordList.isWordCharacter(before[start - 1])) start--
    while (start < end && !before[start].isLetter()) start++
    return (if (start < end) before.subSequence(start, end).toString() else null) to false
  }

  /**
   * Proofreading with the dictionary, in place of Android's spell checker, and with Android's spell
   * checker in the chosen language.
   */
  class Proofreading(context: Context) : SpellChecker.LocalChecker {
    private val context = context.applicationContext
    private var lastText: String? = null
    private var lastSuggester: WordSuggester? = null
    private var lastResult: List<SpellChecker.Misspelling> = emptyList()

    override fun language(): Locale? =
      SpellingSettings.chosenLanguage(context, SharedPreferencesUtils.getSharedPreferences(context))
        ?.locale

    override fun check(text: CharSequence): List<SpellChecker.Misspelling>? = check(text, null)

    /**
     * With [keyboardLanguage], the dictionary and word list are of the keyboard's language, as
     * Android's spell checker is asked in it: the braille keyboard's table language rather than
     * the Word list language.
     */
    override fun check(
      text: CharSequence,
      keyboardLanguage: Locale?,
    ): List<SpellChecker.Misspelling>? {
      if (text.length > MAX_TEXT) return null
      val suggester = suggester(context, keyboardLanguage) ?: return null
      val string = text.toString()
      if (string == lastText && suggester === lastSuggester) return lastResult
      val start = SystemClock.elapsedRealtime()
      val found = ArrayList<SpellChecker.Misspelling>()
      var i = 0
      var words = 0
      var previous: String? = null
      while (i < string.length && words < MAX_WORDS && found.size < MAX_MISSPELLINGS) {
        if (!string[i].isLetter()) {
          i++
          continue
        }
        var end = i
        while (end < string.length && WordList.isWordCharacter(string[end])) end++
        // Apostrophes after a word, as in a closing quote, aren't part of it.
        while (end > i + 1 && string[end - 1] in "'’") end--
        val word = string.substring(i, end)
        words++
        val (before, sentenceStart) = contextOf(string, i)
        if (isChecked(string, i, end, word) && !isSpelledRight(suggester, word)) {
          // Finding corrections searches the word list, which can take tens of milliseconds a word:
          // only for the words whose corrections are read, such as the one at the cursor.
          val previousWord = before ?: previous
          found +=
            SpellChecker.Misspelling(i, end) {
              suggester
                .suggestions(word, MAX_SUGGESTIONS, previousWord, sentenceStart)
                .toTypedArray()
            }
        }
        previous = word
        i = end
      }
      val took = SystemClock.elapsedRealtime() - start
      if (took >= SLOW_CHECK_MS) {
        val note =
          "Took $took ms: ${string.length} characters, $words words, ${found.size} misspelled"
        LogUtils.w(TAG, "Proofreading %s", note)
        ReportNotes.proofreading.add(note)
      }
      lastText = string
      lastSuggester = suggester
      lastResult = found
      return found
    }

    /**
     * Whether [word], at [start] to [end] of [text], is checked: not part of an address or number,
     * and not an acronym or a word with capitals inside, such as McDonald.
     */
    private fun isChecked(text: String, start: Int, end: Int, word: String): Boolean {
      if (!WordSuggester.isTypedWord(word) || word.length < 2) return false
      if (word.drop(1).any { it.isUpperCase() }) return false
      val before = text.getOrNull(start - 1)
      val after = text.getOrNull(end)
      if (before != null && (before.isDigit() || before in WordInput.ADDRESS_CHARACTERS)) {
        return false
      }
      if (after != null && (after.isDigit() || after in "@/\\_")) return false
      // A dot between letters is a web or email address.
      if (after == '.' && text.getOrNull(end + 1)?.isLetter() == true) return false
      return true
    }

    private companion object {
      const val MAX_TEXT = 20_000
      const val MAX_WORDS = 4_000
      const val MAX_MISSPELLINGS = 200
      const val MAX_SUGGESTIONS = 5
      const val TAG = "SandFlyProofreading"

      /** A check that takes this long on the main thread is logged. */
      const val SLOW_CHECK_MS = 100L
    }
  }
}
