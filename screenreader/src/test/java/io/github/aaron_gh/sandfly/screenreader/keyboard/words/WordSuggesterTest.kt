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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Corrections and suggestions from the real English (US), German and Arabic word lists. */
class WordSuggesterTest {

  private fun suggester(learned: LearnedWords = LearnedWords()) =
    WordSuggester(WordLanguage.EN_US, englishList(), learned)

  @Test
  fun correctsCommonTypos() {
    val suggester = suggester()
    val typos =
      mapOf(
        "teh" to "the",
        "hte" to "the",
        "recieve" to "receive",
        "thier" to "their",
        "wierd" to "weird",
        "becuase" to "because",
        "occured" to "occurred",
        "definately" to "definitely",
        "seperate" to "separate",
        "untill" to "until",
        "tommorow" to "tomorrow",
        "beleive" to "believe",
        "freind" to "friend",
        "wiht" to "with",
        "jsut" to "just",
        "abotu" to "about",
        "thw" to "the",
        "yhe" to "the",
        "helllo" to "hello",
        "probaly" to "probably",
        "dont" to "don't",
        "doesnt" to "doesn't",
        "im" to "I'm",
        "ive" to "I've",
        "i" to "I",
      )
    val wrong =
      typos.mapNotNull { (typo, expected) ->
        val got = suggester.correction(typo, sentenceStart = false)
        if (got == expected) null else "$typo -> $got (expected $expected)"
      }
    assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
  }

  @Test
  fun leavesWordsAsTyped() {
    val suggester = suggester()
    val words =
      listOf(
        "form", "from", "its", "it's", "were", "well", "hell", "the", "then", "than", "though",
        "through", "quiet", "quite", "lose", "loose", "affect", "effect", "trail", "trial",
        "angel", "angle", "dessert", "desert", "casual", "causal", "united", "keyboard", "lets", "wed",
        "Zinwa", "sandfly", "talkback", "cafe", "lol",
      )
    val changed =
      words.mapNotNull { word ->
        suggester.correction(word, sentenceStart = false)?.let { "$word -> $it" }
      }
    assertTrue(changed.joinToString("\n"), changed.isEmpty())
  }

  /** A spelling check that accepts [right] and rejects [wrong], and doesn't know other words. */
  private class FakeSpellCheck(val right: Set<String>, val wrong: Set<String> = emptySet()) :
    SpellCheck {
    val typedChecks = ArrayList<String>()

    override fun isCorrect(word: String, typed: Boolean): Boolean? {
      if (typed) typedChecks += word
      return when (word) {
        in right -> true
        in wrong -> false
        else -> null
      }
    }
  }

  @Test
  fun leavesWordsSpelledRightAsTyped() {
    val words = listOf("swipes", "swiped", "swiping", "gestures", "corrected", "door's", "happily")
    val withoutCheck = suggester()
    // Without a spelling check, the list decides, and these are corrected.
    assertTrue(words.any { withoutCheck.correction(it, sentenceStart = false) != null })
    val check = FakeSpellCheck(words.toSet())
    val suggester = suggester().apply { spellCheck = check }
    val changed =
      words.mapNotNull { word ->
        suggester.correction(word, sentenceStart = false)?.let { "$word -> $it" }
      }
    assertTrue(changed.joinToString("\n"), changed.isEmpty())
    assertTrue(check.typedChecks.toString(), "swipes" in check.typedChecks)
  }

  @Test
  fun leavesOutWordsSpelledWrong() {
    val check = FakeSpellCheck(right = setOf("receive"), wrong = setOf("recieve", "recieved"))
    val suggester = suggester().apply { spellCheck = check }
    assertEquals("receive", suggester.correction("recieve", sentenceStart = false))
    val forReciev = suggester.suggestions("reciev")
    assertFalse(forReciev.toString(), "recieve" in forReciev)
    // A word spelled right gains an apostrophe where the word with it is far more common, and loses
    // none.
    val apostrophes = suggester().apply { spellCheck = FakeSpellCheck(setOf("cant", "door's")) }
    assertEquals("can't", apostrophes.correction("cant", sentenceStart = false))
    assertNull(apostrophes.correction("door's", sentenceStart = false))
  }

  /** A list of a few words, without a spelling check. */
  private fun unmarkedSuggester(learned: LearnedWords, vararg counts: Pair<String, Long>) =
    WordSuggester(
      WordLanguage.EN_US,
      WordList.empty().apply { counts.forEach { (word, count) -> put(word, count) } },
      learned,
    )

  @Test
  fun correctsListWordsForOneMistakeOnly() {
    val suggester =
      unmarkedSuggester(LearnedWords(), "gestures" to 1_332_261L, "features" to 160_961_088L)
    // Two neighbouring keys are two mistakes.
    assertNull(suggester.correction("gestures", sentenceStart = false))
    val oneMistake =
      unmarkedSuggester(LearnedWords(), "recieve" to 1_398_473L, "receive" to 88_000_000L)
    assertEquals("receive", oneMistake.correction("recieve", sentenceStart = false))
    assertEquals(2f, WordSuggester.mistakes("gestures", "features"))
    assertEquals(1f, WordSuggester.mistakes("tommorow", "tomorrow"))
    assertEquals(1f, WordSuggester.mistakes("recieve", "receive"))
    assertEquals(0.5f, WordSuggester.mistakes("helllo", "hello"))
  }

  @Test
  fun usesDontMakeCorrections() {
    val learned = LearnedWords()
    val suggester =
      unmarkedSuggester(learned, "corrected" to 6_122_004L, "correct" to 44_467_948L)
    assertNull(suggester.correction("corrected", sentenceStart = false))
    repeat(20) { suggester.recordUse("correct") }
    assertNull(suggester.correction("corrected", sentenceStart = false))
  }

  @Test
  fun keepsCapitals() {
    val suggester = suggester()
    assertEquals("The", suggester.correction("Teh", sentenceStart = true))
    // Words typed in capitals are as meant, as acronyms are.
    assertNull(suggester.correction("TEH", sentenceStart = false))
    assertEquals("THE", suggester.suggestions("TEH").first())
    // A capital within a sentence is a name.
    assertNull(suggester.correction("Teh", sentenceStart = false))
  }

  @Test
  fun suggestsCompletionsAndCorrections() {
    val suggester = suggester()
    val forRec = suggester.suggestions("recieve")
    assertEquals("receive", forRec.first())
    val forTh = suggester.suggestions("th")
    assertTrue(forTh.toString(), "the" in forTh.take(3))
    val forKeyb = suggester.suggestions("keyb")
    assertTrue(forKeyb.toString(), "keyboard" in forKeyb.take(3))
    assertFalse("the" in suggester.suggestions("the"))
    assertTrue(suggester.suggestions("Keyb").first().startsWith("K"))
  }

  @Test
  fun addedWordIsNeverCorrected() {
    val learned = LearnedWords()
    val suggester = suggester(learned)
    assertEquals("the", suggester.correction("teh", sentenceStart = false))
    suggester.addWord("teh")
    assertNull(suggester.correction("teh", sentenceStart = false))
    val again = WordSuggester(WordLanguage.EN_US, englishList(), LearnedWords.parse(learned.text()))
    assertNull(again.correction("teh", sentenceStart = false))
  }

  @Test
  fun usesRankWordsHigher() {
    val learned = LearnedWords()
    val suggester = suggester(learned)
    val before = suggester.completions("keyb", 8).map { it.word }
    val third = before[2]
    repeat(5) { suggester.recordUse(third) }
    val after = suggester.completions("keyb", 8).map { it.word }
    assertTrue("$before $after", after.indexOf(third) < 2)
  }

  @Test
  fun correctsGermanWithoutUmlauts() {
    val list = javaClass.listFile("de.txt")
    val suggester = WordSuggester(WordLanguage.DE, list, LearnedWords())
    assertEquals("für", suggester.correction("fur", sentenceStart = false))
    assertTrue(suggester.suggestions("mochte").contains("möchte"))
  }

  /** GitHub #556: the Arabic list has no misspelled letter forms, so auto-correct fixes them. */
  @Test
  fun correctsArabicLetterForms() {
    val list = javaClass.listFile("ar.txt")
    val suggester = WordSuggester(WordLanguage.AR, list, LearnedWords())
    val forms =
      mapOf(
        "انا" to "أنا",
        "الذى" to "الذي",
        "السياره" to "السيارة",
        "الليله" to "الليلة",
        "هذة" to "هذه",
        "إسم" to "اسم",
      )
    val wrong =
      forms.mapNotNull { (typed, expected) ->
        val got = suggester.correction(typed, sentenceStart = false)
        if (got == expected) null else "$typed -> $got (expected $expected)"
      }
    assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    // Spoken Arabic is left as typed.
    for (word in listOf("ايه", "باي", "ابي")) {
      assertNull(word, suggester.correction(word, sentenceStart = false))
    }
  }

  @Test
  fun neighbouringKeys() {
    assertTrue(KeyLayout.QWERTY.areNeighbours('e', 'r'))
    assertTrue(KeyLayout.QWERTY.areNeighbours('a', 'q'))
    assertTrue(KeyLayout.QWERTY.areNeighbours('a', 'w'))
    assertTrue(KeyLayout.QWERTY.areNeighbours('n', 'h'))
    assertTrue(KeyLayout.QWERTY.areNeighbours('n', 'j'))
    assertFalse(KeyLayout.QWERTY.areNeighbours('a', 'e'))
    assertFalse(KeyLayout.QWERTY.areNeighbours('q', 'p'))
  }

  @Test
  fun learnedWordsParseLeavesOutBadLines() {
    val learned = LearnedWords.parse("good\t3\t0\nbad line\n1234\t2\t0\nadded\t0\t1\n")
    assertEquals(3, learned.uses("good"))
    assertTrue(learned.isAdded("added"))
    assertEquals(0, learned.uses("1234"))
  }

  @Test
  fun wordsOfLinesOfTheWholeList() {
    val list = englishList()
    val words = listOf("the", "you", "keyboard", "receive", "zebra", "zucchini")
    val ids = words.map { list.idOf(it) }.toIntArray()
    assertTrue(ids.all { it >= 0 })
    // Next words are looked up once per list of suggestions; a walk through the whole list.
    val start = System.nanoTime()
    repeat(20) { list.wordsOf(ids) }
    println("wordsOf: ${(System.nanoTime() - start) / 20_000} µs a lookup")
    assertEquals(words, list.wordsOf(ids).toList())
  }

  @Test
  fun listIsCompact() {
    val list = englishList()
    // About 20 bytes a node.
    assertTrue("${list.nodeCount} nodes", list.nodeCount < 400_000)
  }

  companion object {
    /** A new list each time, as suggesters add words to theirs. */
    private fun englishList(): WordList = WordSuggesterTest::class.java.listFile("en_us.txt")

    private fun Class<*>.listFile(name: String): WordList {
      val language = WordLanguage.entries.first { it.fileName == name }
      val file =
        listOf("src/phone/assets/word_lists/$name", "screenreader/src/phone/assets/word_lists/$name")
          .map(::File)
          .first { it.exists() }
      return file.bufferedReader().use { WordList.read(it, language) }
    }
  }
}
