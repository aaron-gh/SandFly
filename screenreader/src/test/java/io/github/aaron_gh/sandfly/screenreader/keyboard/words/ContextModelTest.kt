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

import java.io.ByteArrayInputStream
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/** Reading context models, and their use in [WordSuggester]. */
class ContextModelTest {

  private fun model(unigrams: List<Double>, pairs: List<Triple<Int, Int, Double>>) =
    TestContextModels.bytes(unigrams, pairs)

  private fun read(bytes: ByteArray) = ContextModel.read(ByteArrayInputStream(bytes))

  @Test
  fun readsPairsAndBacksOff() {
    val model = read(model(listOf(0.1, 0.01, 0.001), listOf(Triple(0, 2, 0.5), Triple(3, 1, 0.1))))
    assertEquals(3, model.vocabularySize)
    assertEquals(-2.0, model.logProbability(1)!!, 0.05)
    assertEquals(Math.log10(0.5), model.logProbability(0, 2)!!, 0.05)
    // An unseen pair backs off to the word alone.
    assertEquals(-2.0 + Math.log10(0.4), model.logProbability(0, 1)!!, 0.05)
    // The start of a sentence is a previous word.
    assertTrue(model.hasPair(model.sentenceStart, 1))
    assertFalse(model.hasPair(1, 2))
    assertEquals(null, model.logProbability(0, 7))
  }

  @Test
  fun rejectsDamagedModels() {
    val good = model(listOf(0.5, 0.5), listOf(Triple(0, 1, 0.5)))
    for (bad in
      listOf(
        good.copyOf(good.size - 1),
        good.copyOf(20),
        // A next word outside the vocabulary.
        good.copyOf().also { it[it.size - 4] = 9 },
        good.copyOf().also { it[0] = 0 },
      )) {
      try {
        read(bad)
        fail("Read a damaged model")
      } catch (expected: IOException) {}
    }
  }

  @Test
  fun contextRanksCorrections() {
    // "from" and "form" are both one mistake from "frm"; after "letter", "from" is far likelier.
    val text = "letter\t1000\nform\t5000\nfrom\t4000\n"
    val words = WordList.read(text.reader().buffered(), WordLanguage.EN_US)
    val suggester = WordSuggester(WordLanguage.EN_US, words, LearnedWords())
    assertEquals("form", suggester.correction("frm", sentenceStart = false, previous = "letter"))
    suggester.context =
      read(model(listOf(0.1, 0.5, 0.4), listOf(Triple(0, 2, 0.9), Triple(0, 1, 0.01))))
    assertEquals("from", suggester.correction("frm", sentenceStart = false, previous = "letter"))
  }

  @Test
  fun likelyNextWordsComeMostLikelyFirst() {
    val model =
      read(
        model(
          listOf(0.1, 0.01, 0.001, 0.05),
          listOf(
            Triple(0, 1, 0.2),
            Triple(0, 2, 0.5),
            Triple(0, 3, 0.2),
            Triple(4, 0, 0.3),
            Triple(1, 2, 0.9),
          ),
        )
      )
    // Of two as likely after word 0, word 3 is likelier alone.
    assertEquals(listOf(2, 3, 1), model.likelyNext(0, 5).toList())
    assertEquals(listOf(2, 3), model.likelyNext(0, 2).toList())
    assertEquals(listOf(0), model.likelyNext(model.sentenceStart, 3).toList())
    assertTrue(model.likelyNext(3, 3).isEmpty())
    assertTrue(model.likelyNext(-1, 3).isEmpty())
    assertTrue(model.likelyNext(0, 0).isEmpty())
  }

  @Test
  fun wordsOfLines() {
    val text = "the\t100\nbad line\nyou\t50\nThank\t40\n"
    val words = WordList.read(text.reader().buffered(), WordLanguage.EN_US)
    assertEquals(
      listOf("thank", null, "the", "you", "the"),
      words.wordsOf(intArrayOf(3, 1, 0, 2, 0)).toList(),
    )
    assertTrue(words.wordsOf(IntArray(0)).isEmpty())
  }

  @Test
  fun nextWordsComeFromTheWordBefore() {
    val text = "the\t1000\nthank\t500\nyou\t400\nyour\t300\ni\t200\nlondon\t100\n"
    val words = WordList.read(text.reader().buffered(), WordLanguage.EN_US)
    val suggester = WordSuggester(WordLanguage.EN_US, words, LearnedWords())
    assertTrue(suggester.nextWords("thank", sentenceStart = false).isEmpty())
    suggester.context =
      read(
        model(
          listOf(0.3, 0.1, 0.1, 0.1, 0.1, 0.01),
          listOf(
            Triple(1, 2, 0.6),
            Triple(1, 3, 0.1),
            Triple(1, 4, 0.05),
            Triple(6, 4, 0.2),
            Triple(6, 0, 0.3),
          ),
        )
      )
    assertEquals(listOf("you", "your", "I"), suggester.nextWords("thank", sentenceStart = false))
    assertEquals(listOf("you", "your", "I"), suggester.nextWords("Thank", sentenceStart = false))
    assertEquals(listOf("you"), suggester.nextWords("thank", sentenceStart = false, max = 1))
    // At the start of a sentence, with a capital.
    assertEquals(listOf("The", "I"), suggester.nextWords(null, sentenceStart = true))
    // A word not in the list, or none before, has no next words.
    assertTrue(suggester.nextWords("zzz", sentenceStart = false).isEmpty())
    assertTrue(suggester.nextWords(null, sentenceStart = false).isEmpty())
  }

  @Test
  fun completionsRankByTheWordBefore() {
    val text = "letter\t1000\nform\t5000\nfrom\t4000\n"
    val words = WordList.read(text.reader().buffered(), WordLanguage.EN_US)
    val suggester = WordSuggester(WordLanguage.EN_US, words, LearnedWords())
    assertEquals("form", suggester.suggestions("f", previous = "letter").first())
    suggester.context =
      read(model(listOf(0.1, 0.5, 0.4), listOf(Triple(0, 2, 0.9), Triple(0, 1, 0.01))))
    assertEquals("from", suggester.suggestions("f", previous = "letter").first())
    assertEquals("form", suggester.suggestions("f").first())
  }
}
