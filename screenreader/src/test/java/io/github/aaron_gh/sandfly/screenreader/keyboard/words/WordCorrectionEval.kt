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

import java.io.File
import org.junit.Assume.assumeTrue
import org.junit.Test

/**
 * Measures auto-correct on a test set, run only where the environment variable SANDFLY_WORD_EVAL
 * names a directory with:
 * - en_us.tsv: sentences and the same sentences with typing mistakes (tools/word_eval.py);
 * - en_us_spell.txt: the words, lowercase and capitalized, that Hunspell's en_US dictionary
 *   accepts, of the word list and the test set;
 * - en_us.sfcm: a context model (tools/context_model.py) not made from the test sentences;
 * - wikipedia_misspellings.txt, optional: Wikipedia's list of common misspellings for machines.
 *
 * Prints, for each set-up, how many mistakes were fixed, how many became another wrong word, and
 * how many words typed right were changed.
 */
class WordCorrectionEval {

  private class Result(val name: String) {
    var clean = 0
    var cleanChanged = 0
    var typos = 0
    var fixed = 0
    var wrong = 0
    var realTypos = 0
    var realFixed = 0
    var realWrong = 0
    val changedExamples = ArrayList<String>()

    override fun toString(): String {
      fun pct(a: Int, b: Int) = if (b == 0) "-" else "%.1f%%".format(100.0 * a / b)
      return ("%-34s typos fixed %s, to wrong word %s; " +
          "real-word typos fixed %s, wrong %s; clean changed %s (%d)")
        .format(
          name,
          pct(fixed, typos),
          pct(wrong, typos),
          pct(realFixed, realTypos),
          pct(realWrong, realTypos),
          pct(cleanChanged, clean),
          cleanChanged,
        )
    }
  }

  private class SetSpellCheck(private val accepted: Set<String>) : SpellCheck {
    override fun isCorrect(word: String, typed: Boolean): Boolean = word in accepted
  }

  @Test
  fun evaluate() {
    val dir = System.getenv("SANDFLY_WORD_EVAL")?.let(::File)
    assumeTrue(dir != null && File(dir, "en_us.tsv").isFile)
    dir!!
    val accepted = File(dir, "en_us_spell.txt").readLines().toHashSet()
    val spell = SetSpellCheck(accepted)
    val models =
      dir
        .listFiles { _, name -> name.startsWith("en_us") && name.endsWith(".sfcm") }
        .orEmpty()
        .sortedBy { it.name }
        .map { file -> file.name to file.inputStream().use { ContextModel.read(it) } }
    val sentences =
      File(dir, "en_us.tsv").readLines().map { line ->
        val (original, typed) = line.split('\t')
        original.split(' ') to typed.split(' ')
      }
    println("${sentences.size} sentences")

    fun setUp(name: String, check: SpellCheck?, context: ContextModel?): Result {
      val suggester = WordSuggester(WordLanguage.EN_US, englishList(), LearnedWords())
      suggester.spellCheck = check
      suggester.context = context
      val result = Result(name)
      for ((original, typed) in sentences) {
        if (original.size != typed.size) continue
        val out = ArrayList<String>()
        for (i in typed.indices) {
          val word = typed[i]
          val corrected =
            suggester.correction(word, sentenceStart = i == 0, previous = out.lastOrNull())
          val result1 = corrected ?: word
          out += result1
          if (word == original[i]) {
            result.clean++
            if (!result1.equals(word, ignoreCase = true)) {
              result.cleanChanged++
              if (result.changedExamples.size < 12) {
                result.changedExamples += "${out.getOrNull(i - 1) ?: "^"} $word -> $result1"
              }
            }
          } else {
            val real = word in accepted
            result.typos++
            if (real) result.realTypos++
            when (result1.lowercase()) {
              original[i].lowercase() -> {
                result.fixed++
                if (real) result.realFixed++
              }
              word.lowercase() -> {}
              else -> {
                result.wrong++
                if (real) result.realWrong++
              }
            }
          }
        }
      }
      return result
    }

    val results =
      listOf(setUp("word list only", null, null), setUp("word list + Hunspell", spell, null)) +
        models.map { (name, model) ->
          setUp("+ context ${name.removeSuffix(".sfcm")} (${model.pairCount})", spell, model)
        }
    for (result in results) {
      println(result)
      result.changedExamples.take(6).forEach { println("      $it") }
    }

    val misspellings = File(dir, "wikipedia_misspellings.txt")
    if (misspellings.isFile) {
      val pairs =
        misspellings.readLines().mapNotNull { line ->
          val arrow = line.indexOf("->")
          if (arrow <= 0) return@mapNotNull null
          val wrong = line.substring(0, arrow).trim().lowercase()
          val rights = line.substring(arrow + 2).split(',').map { it.trim().lowercase() }
          if (wrong.any { !it.isLetter() && it != '\'' }) null else wrong to rights
        }
      for ((name, check) in listOf("word list only" to null, "word list + Hunspell" to spell)) {
        val suggester = WordSuggester(WordLanguage.EN_US, englishList(), LearnedWords())
        suggester.spellCheck = check
        var fixed = 0
        var wrong = 0
        for ((typed, rights) in pairs) {
          val out = suggester.correction(typed, sentenceStart = false)?.lowercase() ?: continue
          if (out in rights) fixed++ else wrong++
        }
        println(
          "Wikipedia misspellings, %-22s fixed %.1f%%, to wrong word %.1f%% of %d"
            .format(name, 100.0 * fixed / pairs.size, 100.0 * wrong / pairs.size, pairs.size)
        )
      }
    }
  }

  private fun englishList(): WordList {
    val file =
      listOf(
          "src/phone/assets/word_lists/en_us.txt",
          "screenreader/src/phone/assets/word_lists/en_us.txt",
        )
        .map(::File)
        .first { it.exists() }
    return file.bufferedReader().use { WordList.read(it, WordLanguage.EN_US) }
  }
}
