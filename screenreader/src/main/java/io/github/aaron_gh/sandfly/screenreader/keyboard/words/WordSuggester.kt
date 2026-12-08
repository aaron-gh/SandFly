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
package io.github.aaron_gh.sandfly.screenreader.keyboard.words

import java.util.PriorityQueue
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * Suggestions and corrections for a word typed on a physical keyboard, from a [WordList] and the
 * words the user typed ([LearnedWords]), with a [SpellCheck] for which words are spelled right.
 *
 * Corrections come from an edit distance search through the list's trie, where the mistakes made
 * on a keyboard cost less than others: a neighbouring key ([KeyLayout]), a letter typed twice or
 * once for two, two letters swapped, a missing apostrophe, a letter without its accent. Completions
 * are the words starting with the typed letters. Both are ranked by the words' counts, less a part
 * for their cost and for the letters a completion adds.
 */
class WordSuggester(
  val language: WordLanguage,
  private val words: WordList,
  /** The words the user typed, which [WordData] saves. */
  val learned: LearnedWords,
) {
  /** The keyboard's layout, for neighbouring keys. */
  var layout: KeyLayout = language.defaultLayout

  /**
   * Which words are spelled right. Words it accepts are left as typed and words it rejects aren't
   * offered; without an answer, the list's counts decide.
   */
  var spellCheck: SpellCheck? = null

  /**
   * How likely words are after the word before them, which ranks corrections and suggestions;
   * without it, the list's counts alone do.
   */
  var context: ContextModel? = null

  /** A word found for a typed word: its edit cost, the letters it adds, and its rank. */
  class Candidate(val word: String, val cost: Float, val added: Int, val count: Long) {
    val score: Double =
      FREQUENCY_WEIGHT * ln(max(count, 1L).toDouble()) - COST_WEIGHT * cost - ADDED_WEIGHT * added

    override fun toString(): String = "$word($cost, $added, $count)"
  }

  init {
    for (word in learned.addedWords()) {
      if (word !in words) words.put(word, addedCount())
    }
  }

  /**
   * Up to [max] words for [typed], corrections and completions, best first, with the capitals
   * [typed] has, and without [typed] itself.
   */
  fun suggestions(
    typed: String,
    max: Int = MAX_SUGGESTIONS,
    previous: String? = null,
    sentenceStart: Boolean = false,
  ): List<String> {
    if (!isTypedWord(typed)) return emptyList()
    val lower = language.lowercase(normalized(typed))
    val before = contextOf(previous, sentenceStart)
    val best = HashMap<String, Candidate>()
    fun offer(found: Candidate) {
      if (found.word == lower) return
      val candidate = inContext(found, before)
      val previous = best[candidate.word]
      if (previous == null || candidate.score > previous.score) best[candidate.word] = candidate
    }
    if (lower.length >= 2) corrections(lower).forEach(::offer)
    completions(lower, max * 2).forEach(::offer)
    val fixed = language.fixedCapitalization(lower)
    val result = LinkedHashSet<String>()
    if (fixed != null && fixed != typed) result += fixed
    best.values
      .filter { isOffered(it.word) }
      .sortedByDescending { it.score }
      .map { format(it.word, typed) }
      .filterTo(result) { it != typed }
    return result.take(max)
  }

  /**
   * Up to [max] words most likely to come next after [previous], the word before the cursor, or at
   * [sentenceStart], best first, from the [context] model; empty without one or where the model has
   * no word after [previous]. They start with a capital at the start of a sentence.
   */
  fun nextWords(
    previous: String?,
    sentenceStart: Boolean,
    max: Int = MAX_SUGGESTIONS,
  ): List<String> {
    val model = context ?: return emptyList()
    val before = contextOf(previous, sentenceStart) ?: return emptyList()
    // Room for words the spelling check leaves out.
    val ids = model.likelyNext(before, max * NEXT_WORD_CANDIDATES)
    val result = LinkedHashSet<String>()
    for (word in words.wordsOf(ids)) {
      if (word == null || !isOffered(word)) continue
      val formatted = format(word, typed = "")
      result += if (sentenceStart) language.capitalize(formatted) else formatted
      if (result.size == max) break
    }
    return result.toList()
  }

  /**
   * The word [typed] should be replaced with when it ends, or null to leave it. [sentenceStart] is
   * whether it starts a sentence, where a capital doesn't make it a name; [previous] is the word
   * before it in the sentence, if any.
   */
  fun correction(typed: String, sentenceStart: Boolean, previous: String? = null): String? {
    if (!isTypedWord(typed)) return null
    val lower = language.lowercase(normalized(typed))
    // Words always written with a capital, such as English I and I'm.
    val fixed = language.fixedCapitalization(lower)
    if (fixed != null && typed == lower && fixed != typed) return fixed
    if (learned.isAdded(lower)) return null
    // Capitals after the first letter, as in acronyms, names such as McDonald and words typed in
    // capitals, are as meant.
    if (typed.drop(1).any { it.isUpperCase() }) return null
    // A capital within a sentence makes a name.
    if (typed[0].isUpperCase() && !sentenceStart) return null
    // The list's counts decide, not the user's uses, so that a word left as typed once is left
    // every time.
    val before = contextOf(previous, sentenceStart)
    val listCount = contextCount(lower, before)
    val candidates = corrections(lower).filter { it.word != lower }.map { inContext(it, before) }
    if (candidates.isEmpty()) return null
    // A missing apostrophe, as in dont and im, where the word with it is more common. A word
    // spelled right, such as cant, only gains one.
    val bare = lower.replace("'", "")
    val spelledRight = isSpelledRight(typed, lower)
    val apostrophes = lower.count { it == '\'' }
    // For a word spelled right, such as its, the counts alone decide: the context makes it's
    // likelier at the start of a sentence, where its is as meant too.
    val apostropheContext = if (spelledRight == true) null else before
    val withApostrophe =
      candidates
        .filter { it.word.replace("'", "") == bare && isOffered(it.word) }
        .filter { spelledRight != true || it.word.count { c -> c == '\'' } > apostrophes }
        .maxByOrNull { contextCount(it.word, apostropheContext) }
    if (withApostrophe != null) {
      val apostropheCount = contextCount(withApostrophe.word, apostropheContext)
      if (apostropheCount >= contextCount(lower, apostropheContext) * APOSTROPHE_RATIO) {
        return format(withApostrophe.word, typed)
      }
    }
    if (lower.length < MIN_CORRECTED_LENGTH) return null
    val offered = candidates.filter { isOffered(it.word) }
    // A word spelled right is as meant, however likely a word close to it is: replacing words
    // spelled right after the word before them, as in "a letter form John", changed more words
    // typed right than it fixed (WordCorrectionEval).
    if (spelledRight == true) return null
    if (words.count(lower) >= words.commonCount) return null
    if (offered.isEmpty()) return null
    if (listCount > 0) {
      // A word of the list, where the spelling check doesn't accept it, is corrected for one
      // mistake to a word much more common in the list.
      val best =
        offered.filter { mistakes(lower, it.word) <= 1f }.maxByOrNull { it.score } ?: return null
      if (contextCount(best.word, before) < listCount * CORRECTION_RATIO) return null
      return format(best.word, typed)
    }
    val best = offered.maxBy { it.score }
    // A word not in the list, such as a name, is corrected only for one mistake.
    if (best.cost > maxUnlistedCost(lower.length)) return null
    return format(best.word, typed)
  }

  /**
   * The context of a word for the [context] model: the id of [previous], the model's start of a
   * sentence at [sentenceStart], [WordList.NONE] for a word the list lacks, or null without a model
   * or a known previous word.
   */
  private fun contextOf(previous: String?, sentenceStart: Boolean): Int? {
    val model = context ?: return null
    if (sentenceStart) return model.sentenceStart
    if (previous == null || !isTypedWord(previous)) return null
    return words.idOf(language.lowercase(normalized(previous)))
  }

  /** How many times more likely [word] is after [before] than in general, within limits. */
  private fun contextFactor(word: String, before: Int?): Double {
    val model = context ?: return 1.0
    if (before == null) return 1.0
    val id = words.idOf(word)
    if (id < 0) return 1.0
    val inContext = model.logProbability(before, id) ?: return 1.0
    val alone = model.logProbability(id) ?: return 1.0
    return 10.0.pow((inContext - alone).coerceIn(-MAX_CONTEXT_LOG, MAX_CONTEXT_LOG))
  }

  /** The list count of [word] times its [contextFactor]. */
  private fun contextCount(word: String, before: Int?): Double =
    words.count(word) * contextFactor(word, before)

  /** [candidate] ranked by its count in the context [before]. */
  private fun inContext(candidate: Candidate, before: Int?): Candidate {
    if (before == null) return candidate
    val count = (candidate.count * contextFactor(candidate.word, before)).toLong()
    return Candidate(candidate.word, candidate.cost, candidate.added, max(count, 1L))
  }

  /**
   * Whether the spelling check accepts [typed], as typed or in [lower] case: true, false, or null
   * without an answer.
   */
  private fun isSpelledRight(typed: String, lower: String): Boolean? {
    val check = spellCheck ?: return null
    val answer = check.isCorrect(normalized(typed), typed = true)
    if (answer != false || typed == lower) return answer
    return check.isCorrect(lower, typed = false)
  }

  /**
   * Whether [candidate], a word of the list in lowercase, may be offered as a correction or
   * suggestion: unless the spelling check rejects it in lowercase and doesn't accept its listed or
   * capitalized form, as for misspellings that the list has, such as recieve. Words the user added and
   * common words are always offered.
   */
  private fun isOffered(candidate: String): Boolean {
    val check = spellCheck ?: return true
    if (learned.isAdded(candidate) || words.count(candidate) >= words.commonCount) return true
    if (check.isCorrect(candidate, typed = false) != false) return true
    val capital = words.capitalForm(candidate) ?: language.capitalize(candidate)
    return capital != candidate && check.isCorrect(capital, typed = false) == true
  }

  /** Whether [word], in any case, is a word of the list or one the user added. */
  fun isWord(word: String): Boolean = language.lowercase(normalized(word)) in words

  /** Counts a use of [word], typed or chosen, so that it ranks higher. */
  fun recordUse(word: String) {
    val lower = language.lowercase(normalized(word))
    if (lower in words) learned.recordUse(lower)
  }

  /** Adds [word], whose correction the user undid, so that it is never corrected again. */
  fun addWord(word: String) {
    val lower = language.lowercase(normalized(word))
    if (!WordList.isListWord(lower)) return
    learned.add(lower)
    if (lower !in words) words.put(lower, addedCount())
  }

  /** [candidate], a word of the list in lowercase, with the capitals of [typed]. */
  fun format(candidate: String, typed: String): String {
    val letters = typed.filter { it.isLetter() }
    return when {
      letters.length >= 2 && letters.all { it.isUpperCase() } -> language.uppercase(candidate)
      typed.firstOrNull()?.isUpperCase() == true ->
        language.capitalize(words.capitalForm(candidate) ?: candidate)
      else ->
        words.capitalForm(candidate) ?: language.fixedCapitalization(candidate) ?: candidate
    }
  }

  /** The corrections of [lower] within the cost its length allows. */
  fun corrections(lower: String): List<Candidate> {
    val typed = lower.toCharArray()
    val n = typed.size
    val maxCost = maxCost(n)
    val maxDepth = n + MAX_ADDED_BY_CORRECTION
    val rows = Array(maxDepth + 1) { FloatArray(n + 1) }
    val path = CharArray(maxDepth)
    for (j in 1..n) rows[0][j] = rows[0][j - 1] + deleteCost(typed, j - 1)
    val found = ArrayList<Candidate>()
    var visited = 0

    fun visit(node: Int, depth: Int) {
      var child = words.firstChild(node)
      while (child != WordList.NONE) {
        if (++visited > MAX_VISITED) return
        val c = words.charOf(child)
        val previous = rows[depth]
        val row = rows[depth + 1]
        val before = if (depth > 0) path[depth - 1] else NO_CHAR
        row[0] = previous[0] + insertCost(c, before)
        var rowMin = row[0]
        for (j in 1..n) {
          val t = typed[j - 1]
          var cost = previous[j - 1] + substituteCost(t, c)
          cost = min(cost, previous[j] + insertCost(c, before))
          cost = min(cost, row[j - 1] + deleteCost(typed, j - 1))
          if (depth > 0 && j > 1 && t == before && typed[j - 2] == c && t != c) {
            cost = min(cost, rows[depth - 1][j - 2] + TRANSPOSE_COST)
          }
          row[j] = cost
          if (cost < rowMin) rowMin = cost
        }
        path[depth] = c
        val count = words.countAt(child)
        if (count > 0 && row[n] <= maxCost) {
          val word = String(path, 0, depth + 1)
          found += Candidate(word, row[n], 0, effectiveCount(word, count))
        }
        if (rowMin <= maxCost && depth + 1 < maxDepth) visit(child, depth + 1)
        child = words.nextSibling(child)
      }
    }

    visit(words.root, 0)
    return found
  }

  /** Up to [max] words starting with [lower], longer than it, best first. */
  fun completions(lower: String, max: Int): List<Candidate> {
    val start = words.find(lower)
    if (start == WordList.NONE) return emptyList()
    val top = PriorityQueue<Candidate>(max + 1, compareBy { it.score })
    val path = StringBuilder(lower)
    var visited = 0

    fun visit(node: Int, added: Int) {
      var child = words.firstChild(node)
      while (child != WordList.NONE) {
        if (++visited > MAX_VISITED) return
        path.append(words.charOf(child))
        val count = words.countAt(child)
        if (count > 0) {
          val word = path.toString()
          top += Candidate(word, 0f, added + 1, effectiveCount(word, count))
          if (top.size > max) top.poll()
        }
        if (added + 1 < MAX_COMPLETION_LETTERS) visit(child, added + 1)
        path.setLength(path.length - 1)
        child = words.nextSibling(child)
      }
    }

    visit(start, 0)
    return top.sortedByDescending { it.score }
  }

  private fun substituteCost(typed: Char, word: Char): Float =
    when {
      typed == word -> 0f
      language.variants[typed]?.contains(word) == true -> VARIANT_COST
      language.variants[word]?.contains(typed) == true -> VARIANT_COST
      layout.areNeighbours(typed, word) -> NEIGHBOUR_COST
      else -> 1f
    }

  /** The cost of [c], in the word, missing from what was typed after [before]. */
  private fun insertCost(c: Char, before: Char): Float =
    when (c) {
      '\'' -> APOSTROPHE_COST
      before -> DOUBLE_COST
      else -> 1f
    }

  /** The cost of the typed character at [index] not being in the word. */
  private fun deleteCost(typed: CharArray, index: Int): Float {
    val c = typed[index]
    val before = if (index > 0) typed[index - 1] else NO_CHAR
    val after = if (index + 1 < typed.size) typed[index + 1] else NO_CHAR
    return when {
      c == '\'' -> APOSTROPHE_COST
      c == before -> DOUBLE_COST
      layout.areNeighbours(c, before) || layout.areNeighbours(c, after) -> EXTRA_NEIGHBOUR_COST
      else -> 1f
    }
  }

  private fun effectiveCount(word: String, listCount: Long = words.count(word)): Long {
    if (listCount <= 0) return 0
    return listCount + learned.uses(word).toLong() * useBoost()
  }

  /** A use adds half the count of the common words, so that a few uses rank a word high. */
  private fun useBoost(): Long = commonOrDefault() / 2

  /** Words the user added count as much as the least common of the common words. */
  private fun addedCount(): Long = commonOrDefault()

  private fun commonOrDefault(): Long =
    if (words.commonCount == Long.MAX_VALUE) DEFAULT_COMMON_COUNT else words.commonCount

  companion object {
    const val MAX_SUGGESTIONS = 8

    /** How many times [MAX_SUGGESTIONS] next words are looked up, for those left out. */
    private const val NEXT_WORD_CANDIDATES = 3

    private const val FREQUENCY_WEIGHT = 0.5
    private const val COST_WEIGHT = 3.0
    private const val ADDED_WEIGHT = 0.3

    private const val NEIGHBOUR_COST = 0.5f
    private const val EXTRA_NEIGHBOUR_COST = 0.6f
    private const val VARIANT_COST = 0.2f
    private const val DOUBLE_COST = 0.5f
    private const val APOSTROPHE_COST = 0.3f
    private const val TRANSPOSE_COST = 0.6f

    /**
     * How many more times a word with an apostrophe must be used than the same word typed without
     * it to replace it: im and dont are replaced, as 20 and 32 times rarer than I'm and don't in
     * the English list, hell and shell are not, as 4.3 and 4.7 times rarer than he'll and she'll.
     */
    private const val APOSTROPHE_RATIO = 15L

    /**
     * How many more times a correction of one mistake must be used than the typed word, where that
     * is in the list too and the spelling check doesn't accept it, as word lists have common
     * misspellings: in the English list, recieve, wierd and definately are 63, 14 and 9.2 times
     * rarer than their corrections, words such as dessert, quiet and trail at most 4.7 times rarer
     * than desert, quite and trial.
     */
    private const val CORRECTION_RATIO = 8.0

    /** Words shorter than this are corrected only for their apostrophe or capital. */
    private const val MIN_CORRECTED_LENGTH = 3

    private const val MAX_ADDED_BY_CORRECTION = 4
    private const val MAX_COMPLETION_LETTERS = 12

    /** The most trie nodes one search visits, so that a search ends quickly on any list. */
    private const val MAX_VISITED = 400_000

    /** The context changes a word's count by at most this power of 10 either way. */
    private const val MAX_CONTEXT_LOG = 2.0

    private const val DEFAULT_COMMON_COUNT = 1_000L
    private const val NO_CHAR = '\u0000'

    /** The highest edit cost of a correction of a word of [length] letters. */
    fun maxCost(length: Int): Float =
      when {
        length <= 2 -> 0.6f
        length <= 4 -> 1f
        length <= 7 -> 1.6f
        else -> 2.1f
      }

    /**
     * The mistakes that turn [b] into [a], typed: a letter added, left out, changed or swapped with
     * the next one is one, a letter typed twice or once for two half of one. Gestures and features
     * are two apart, though their two letters are neighbouring keys; tommorow and tomorrow one.
     */
    fun mistakes(a: String, b: String): Float {
      var beforePrevious = FloatArray(b.length + 1)
      var previous = FloatArray(b.length + 1)
      var row = FloatArray(b.length + 1)
      fun missing(j: Int) = if (j > 1 && b[j - 1] == b[j - 2]) 0.5f else 1f
      for (j in 1..b.length) previous[j] = previous[j - 1] + missing(j)
      for (i in 1..a.length) {
        val extra = if (i > 1 && a[i - 1] == a[i - 2]) 0.5f else 1f
        row[0] = previous[0] + extra
        for (j in 1..b.length) {
          val missing = missing(j)
          var d =
            min(
              previous[j - 1] + if (a[i - 1] == b[j - 1]) 0f else 1f,
              min(previous[j] + extra, row[j - 1] + missing),
            )
          if (i > 1 && j > 1 && a[i - 1] == b[j - 2] && a[i - 2] == b[j - 1]) {
            d = min(d, beforePrevious[j - 2] + 1f)
          }
          row[j] = d
        }
        val spare = beforePrevious
        beforePrevious = previous
        previous = row
        row = spare
      }
      return previous[b.length]
    }

    /** The highest cost of a correction of a word not in the list: one mistake, two in long words. */
    fun maxUnlistedCost(length: Int): Float = if (length >= 8) 1.6f else 1f

    /** [word] with the apostrophe of word lists, ', for the typographic one. */
    fun normalized(word: String): String = word.replace('\u2019', '\'')

    /** Whether [typed] is a word that suggestions and corrections are made for. */
    fun isTypedWord(typed: String): Boolean =
      typed.isNotEmpty() &&
        typed.length <= WordList.MAX_WORD_LENGTH &&
        WordList.isListWord(normalized(typed))
  }
}
