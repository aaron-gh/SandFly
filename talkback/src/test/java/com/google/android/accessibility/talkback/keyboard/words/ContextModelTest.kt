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
package com.google.android.accessibility.talkback.keyboard.words

import java.io.ByteArrayInputStream
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/** Reading context models, and their use in [WordSuggester]. */
class ContextModelTest {

  /**
   * A model of [unigrams] word probabilities and [pairs] of previous word, next word and
   * probability, in the format of tools/context_model.py.
   */
  private fun model(unigrams: List<Double>, pairs: List<Triple<Int, Int, Double>>): ByteArray {
    val v = unigrams.size
    val sorted = pairs.sortedWith(compareBy({ it.first }, { it.second }))
    val buffer = ByteBuffer.allocate(16 + 32 + v + (v + 2) * 4 + sorted.size * 4)
    buffer.order(ByteOrder.LITTLE_ENDIAN)
    buffer.putInt(0x4D434653).putInt(1).putInt(v).putInt(sorted.size)
    buffer.put(ByteArray(32))
    fun q(p: Double) = Math.round(-Math.log10(p) * 16).toInt().coerceIn(0, 255).toByte()
    unigrams.forEach { buffer.put(q(it)) }
    var offset = 0
    for (previous in 0..v + 1) {
      buffer.putInt(offset)
      offset += sorted.count { it.first == previous }
    }
    sorted.forEach {
      buffer.put((it.second and 0xFF).toByte())
      buffer.put((it.second shr 8 and 0xFF).toByte())
      buffer.put((it.second shr 16 and 0xFF).toByte())
    }
    sorted.forEach { buffer.put(q(it.third)) }
    return buffer.array()
  }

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
}
