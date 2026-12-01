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

package com.google.android.accessibility.talkback.keyboard

import android.content.SharedPreferences
import java.util.Locale

/**
 * Abbreviations of the SandFly keyboard: Space or Enter after an abbreviation, with or without
 * punctuation between, puts the text it stands for in its place, such as "today" for td.
 *
 * The UEB contractions are the Unified English Braille wordsigns and shortforms whose cells spell
 * letters: the alphabetic wordsigns (b for but), the strong wordsigns of two-letter cells (ch for
 * child) and the shortforms (td for today), with each contraction cell inside a shortform spelled
 * out (sch for such, from s and the ch cell). Contractions with cells that aren't letters, such as
 * dots 5-6 + n for -ation, can't be typed. Shortforms spelled like a common word or name, bet for
 * between, ben for beneath and alt for altogether, are left out.
 *
 * The abbreviations the user adds come before the contractions; one added with itself as its text
 * keeps a contraction from expanding.
 */
object Abbreviations {
  const val KEY = "pref_sandfly_keyboard_abbreviations"

  const val MAX_ENTRIES = 500

  /** The longest abbreviation, and the longest text it stands for. */
  const val MAX_ABBREVIATION = 32
  const val MAX_TEXT = 500

  /** An abbreviation, in lowercase, and the text it stands for. */
  data class Entry(val abbreviation: String, val text: String)

  /** The UEB contractions, by the letters typed for them. */
  val UEB: Map<String, String> =
    linkedMapOf(
      // Alphabetic wordsigns.
      "b" to "but",
      "c" to "can",
      "d" to "do",
      "e" to "every",
      "f" to "from",
      "g" to "go",
      "h" to "have",
      "j" to "just",
      "k" to "knowledge",
      "l" to "like",
      "m" to "more",
      "n" to "not",
      "p" to "people",
      "q" to "quite",
      "r" to "rather",
      "s" to "so",
      "t" to "that",
      "u" to "us",
      "v" to "very",
      "w" to "will",
      "x" to "it",
      "y" to "you",
      "z" to "as",
      // Strong and lower wordsigns of cells that spell two letters.
      "ch" to "child",
      "sh" to "shall",
      "th" to "this",
      "wh" to "which",
      "ou" to "out",
      "st" to "still",
      "en" to "enough",
      // Shortforms.
      "ab" to "about",
      "abv" to "above",
      "ac" to "according",
      "acr" to "across",
      "af" to "after",
      "afn" to "afternoon",
      "afw" to "afterward",
      "ag" to "again",
      "agst" to "against",
      "alm" to "almost",
      "alr" to "already",
      "al" to "also",
      "alth" to "although",
      "alw" to "always",
      "bec" to "because",
      "bef" to "before",
      "beh" to "behind",
      "bel" to "below",
      "bes" to "beside",
      "bey" to "beyond",
      "bl" to "blind",
      "brl" to "braille",
      "chn" to "children",
      "concv" to "conceive",
      "concvg" to "conceiving",
      "cd" to "could",
      "dcv" to "deceive",
      "dcvg" to "deceiving",
      "dcl" to "declare",
      "dclg" to "declaring",
      "ei" to "either",
      "fst" to "first",
      "fr" to "friend",
      "gd" to "good",
      "grt" to "great",
      "herf" to "herself",
      "hm" to "him",
      "hmf" to "himself",
      "imm" to "immediate",
      "xs" to "its",
      "xf" to "itself",
      "lr" to "letter",
      "ll" to "little",
      "mch" to "much",
      "mst" to "must",
      "myf" to "myself",
      "nec" to "necessary",
      "nei" to "neither",
      "onef" to "oneself",
      "ourvs" to "ourselves",
      "pd" to "paid",
      "percv" to "perceive",
      "percvg" to "perceiving",
      "perh" to "perhaps",
      "qk" to "quick",
      "rcv" to "receive",
      "rcvg" to "receiving",
      "rjc" to "rejoice",
      "rjcg" to "rejoicing",
      "sd" to "said",
      "shd" to "should",
      "sch" to "such",
      "themvs" to "themselves",
      "thyf" to "thyself",
      "td" to "today",
      "tgr" to "together",
      "tm" to "tomorrow",
      "tn" to "tonight",
      "wd" to "would",
      "yr" to "your",
      "yrf" to "yourself",
      "yrvs" to "yourselves",
    )

  /** Endings after an apostrophe that an abbreviation takes, such as y've for you've. */
  private val APOSTROPHE_ENDINGS = setOf("s", "d", "ll", "re", "ve")

  /** Characters after an abbreviation, before the Space or Enter that expands it. */
  const val CLOSING = ".,!?;:)]}\"”’'…؟،"

  /** Characters before an abbreviation other than spaces: opening quotes and brackets. */
  const val OPENING = "\"'“‘«([{¿¡"

  fun read(prefs: SharedPreferences): List<Entry> = parse(prefs.getString(KEY, null))

  fun write(prefs: SharedPreferences, entries: List<Entry>) {
    prefs.edit().putString(KEY, format(entries)).apply()
  }

  /** Reads entries saved as lines of the abbreviation, a tab and its text. */
  fun parse(text: String?): List<Entry> {
    if (text.isNullOrEmpty()) return emptyList()
    val entries = LinkedHashMap<String, Entry>()
    for (line in text.lineSequence()) {
      if (entries.size >= MAX_ENTRIES) break
      val tab = line.indexOf('\t')
      if (tab <= 0) continue
      val abbreviation = normalizeAbbreviation(line.substring(0, tab)) ?: continue
      val expansion = line.substring(tab + 1)
      if (!isValidText(expansion)) continue
      entries[abbreviation] = Entry(abbreviation, expansion)
    }
    return entries.values.toList()
  }

  fun format(entries: List<Entry>): String =
    entries.take(MAX_ENTRIES).joinToString("\n") { it.abbreviation + "\t" + it.text }

  /**
   * [text] as an abbreviation, in lowercase: letters, with apostrophes after the first, or null.
   */
  fun normalizeAbbreviation(text: String): String? {
    val trimmed = text.trim()
    if (trimmed.isEmpty() || trimmed.length > MAX_ABBREVIATION) return null
    if (!trimmed[0].isLetter()) return null
    if (trimmed.any { !isAbbreviationCharacter(it) }) return null
    return trimmed.lowercase(Locale.ROOT).replace('’', '\'')
  }

  /** Whether [text] can stand for an abbreviation: not empty, not too long, no line breaks. */
  fun isValidText(text: String): Boolean =
    text.isNotBlank() && text.length <= MAX_TEXT && text.none { Character.isISOControl(it) }

  private fun isAbbreviationCharacter(c: Char): Boolean =
    c.isLetter() ||
      c == '\'' ||
      c == '’' ||
      Character.getType(c) == Character.NON_SPACING_MARK.toInt()

  /** The abbreviations in use: the user's, then the UEB contractions with [ueb]. */
  fun table(entries: List<Entry>, ueb: Boolean): Map<String, String> {
    val table = HashMap<String, String>()
    if (ueb) table.putAll(UEB)
    for (entry in entries) table[entry.abbreviation] = entry.text
    return table
  }

  /** What Space or Enter puts in place of the abbreviation and punctuation before the cursor. */
  data class Expansion(
    /** The abbreviation and the punctuation after it, as typed, which end at the cursor. */
    val typed: String,
    /** The text the abbreviation stands for, with the punctuation. */
    val text: String,
    /** The text the abbreviation stands for, with the case it is typed in. */
    val word: String,
  )

  /**
   * The expansion of the abbreviation that [before], the text before the cursor, ends with, after
   * up to three characters of [CLOSING]; null where it ends with none, or [after], the character
   * after the cursor, continues a word. [sentenceStartWithoutText] is whether [before] being all of
   * it would start a sentence: false where it was cut. An abbreviation typed with a capital first
   * letter expands at the start of a sentence only, to its text with a capital; one typed in other
   * capitals doesn't expand, as acronyms such as TD and CD are typed.
   */
  fun expansion(
    before: CharSequence,
    after: Char?,
    table: Map<String, String>,
    sentenceStartWithoutText: Boolean = true,
    locale: Locale = Locale.getDefault(),
  ): Expansion? {
    if (table.isEmpty() || before.isEmpty()) return null
    if (after != null && (after.isLetterOrDigit() || after == '\'' || after == '’')) return null
    var end = before.length
    var closing = 0
    while (end > 0 && before[end - 1] in CLOSING && closing < 3) {
      end--
      closing++
    }
    var start = end
    while (start > 0 && isAbbreviationCharacter(before[start - 1])) start--
    while (start < end && !before[start].isLetter()) start++
    if (start == end) return null
    if (start > 0) {
      val previous = before[start - 1]
      if (!previous.isWhitespace() && previous !in OPENING) return null
    }
    val typed = before.substring(start, end)
    val word = expand(typed, table, locale) ?: return null
    if (word.capital) {
      val sentenceStart =
        before.substring(0, start).trimEnd { it.isWhitespace() || it in OPENING }.let {
          if (it.isEmpty()) sentenceStartWithoutText else it.last() in SENTENCE_ENDS
        }
      if (!sentenceStart) return null
    }
    val punctuation = before.substring(end)
    return Expansion(typed + punctuation, word.text + punctuation, word.text)
  }

  private class Expanded(val text: String, val capital: Boolean)

  /** The text of [typed], an abbreviation with or without an apostrophe ending, or null. */
  private fun expand(typed: String, table: Map<String, String>, locale: Locale): Expanded? {
    val lower = typed.lowercase(Locale.ROOT).replace('’', '\'')
    val capital: Boolean
    when {
      lower == typed.replace('’', '\'') -> capital = false
      typed[0].isUpperCase() && typed.substring(1).lowercase(Locale.ROOT) == typed.substring(1) ->
        capital = true
      else -> return null
    }
    var base = lower
    var ending = ""
    var text = table[lower]
    if (text == null) {
      val apostrophe = lower.indexOf('\'')
      if (apostrophe <= 0) return null
      val suffix = lower.substring(apostrophe + 1)
      if (suffix !in APOSTROPHE_ENDINGS) return null
      base = lower.substring(0, apostrophe)
      text = table[base] ?: return null
      // The apostrophe as typed.
      ending = typed.substring(apostrophe)
    }
    // An abbreviation added with itself as its text never expands.
    if (text.lowercase(Locale.ROOT) == base) return null
    var result = text + ending
    if (capital) {
      result = result.substring(0, 1).uppercase(locale) + result.substring(1)
    }
    return Expanded(result, capital)
  }

  private const val SENTENCE_ENDS = ".!?…\n؟"
}
