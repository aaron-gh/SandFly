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

import java.io.IOException
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * How likely a word is after the word before it, for [WordSuggester]: a bigram model with backoff
 * to single words, over the words of a [WordList] by their line ([WordList.idOf]). Made by
 * tools/context_model.py, whose description has the file format.
 */
class ContextModel
private constructor(
  /** The number of lines of the word list; also the id of the start of a sentence. */
  val vocabularySize: Int,
  /** The SHA-256 of the word list file the model was made for. */
  val listSha256: ByteArray,
  private val unigrams: ByteArray,
  private val offsets: IntArray,
  private val nexts: ByteArray,
  private val probabilities: ByteArray,
) {
  /** The id that stands for the start of a sentence, as a previous word. */
  val sentenceStart: Int
    get() = vocabularySize

  /** The number of word pairs, for logs and tests. */
  val pairCount: Int
    get() = probabilities.size

  /** log10 of the probability of [word], in no context, or null for an id the model lacks. */
  fun logProbability(word: Int): Double? {
    if (word !in 0 until vocabularySize) return null
    return -(unigrams[word].toInt() and 0xFF) / SCALE
  }

  /**
   * log10 of the probability of [word] after [previous] ([sentenceStart] at the start of a
   * sentence), backing off to [word] alone where the pair wasn't seen; null for an id the model
   * lacks.
   */
  fun logProbability(previous: Int, word: Int): Double? {
    val alone = logProbability(word) ?: return null
    if (previous !in 0..vocabularySize) return alone + LOG_BACKOFF
    val pair = findPair(previous, word)
    return if (pair < 0) alone + LOG_BACKOFF else -(probabilities[pair].toInt() and 0xFF) / SCALE
  }

  /** Whether the pair of [previous] and [word] was seen often enough to be in the model. */
  fun hasPair(previous: Int, word: Int): Boolean =
    previous in 0..vocabularySize && findPair(previous, word) >= 0

  /**
   * The ids of up to [max] words most likely after [previous] ([sentenceStart] at the start of a
   * sentence), most likely first, from the pairs the model has. Of words as likely, the one more
   * likely alone comes first. Empty for an id the model lacks.
   */
  fun likelyNext(previous: Int, max: Int): IntArray {
    if (previous !in 0..vocabularySize || max <= 0) return IntArray(0)
    val start = offsets[previous]
    val end = offsets[previous + 1]
    // Lower keys are likelier: the pair's quantized -log10, then the word's alone, then its id.
    val keys = LongArray(minOf(max, end - start))
    var size = 0
    for (pair in start until end) {
      val word = nextAt(pair)
      val key =
        ((probabilities[pair].toLong() and 0xFF) shl 40) or
          ((unigrams[word].toLong() and 0xFF) shl 32) or
          word.toLong()
      if (size == keys.size && key >= keys[size - 1]) continue
      var i = if (size < keys.size) size++ else size - 1
      while (i > 0 && keys[i - 1] > key) {
        keys[i] = keys[i - 1]
        i--
      }
      keys[i] = key
    }
    return IntArray(size) { (keys[it] and 0xFFFFFFFFL).toInt() }
  }

  private fun findPair(previous: Int, word: Int): Int {
    var low = offsets[previous]
    var high = offsets[previous + 1] - 1
    while (low <= high) {
      val middle = (low + high) ushr 1
      val next = nextAt(middle)
      when {
        next < word -> low = middle + 1
        next > word -> high = middle - 1
        else -> return middle
      }
    }
    return -1
  }

  private fun nextAt(pair: Int): Int {
    val i = pair * 3
    return (nexts[i].toInt() and 0xFF) or
      ((nexts[i + 1].toInt() and 0xFF) shl 8) or
      ((nexts[i + 2].toInt() and 0xFF) shl 16)
  }

  companion object {
    private const val MAGIC = 0x4D434653
    private const val VERSION = 1
    private const val SCALE = 16.0
    private val LOG_BACKOFF = Math.log10(0.4)

    /** Models are far smaller; a bigger file isn't read. */
    const val MAX_BYTES = 64 shl 20
    private const val MAX_VOCABULARY = 1 shl 20

    /** Reads a model, checking that its parts fit together. */
    @Throws(IOException::class)
    fun read(input: InputStream): ContextModel {
      val bytes = readAtMost(input, MAX_BYTES)
      val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
      fun need(count: Long) {
        if (count < 0 || buffer.remaining() < count) throw IOException("Context model too short")
      }
      need(16 + 32)
      if (buffer.int != MAGIC) throw IOException("Not a context model")
      if (buffer.int != VERSION) throw IOException("Context model version not supported")
      val vocabulary = buffer.int
      val pairs = buffer.int
      if (vocabulary !in 1..MAX_VOCABULARY || pairs < 0) throw IOException("Bad context model")
      val sha256 = ByteArray(32).also { buffer.get(it) }
      need(vocabulary.toLong())
      val unigrams = ByteArray(vocabulary).also { buffer.get(it) }
      need((vocabulary + 2) * 4L)
      val offsets = IntArray(vocabulary + 2) { buffer.int }
      need(pairs * 4L)
      val nexts = ByteArray(pairs * 3).also { buffer.get(it) }
      val probabilities = ByteArray(pairs).also { buffer.get(it) }
      if (offsets[0] != 0 || offsets[vocabulary + 1] != pairs) throw IOException("Bad offsets")
      for (i in 1 until offsets.size) {
        if (offsets[i] < offsets[i - 1]) throw IOException("Bad offsets")
      }
      val model = ContextModel(vocabulary, sha256, unigrams, offsets, nexts, probabilities)
      for (pair in 0 until pairs) {
        if (model.nextAt(pair) >= vocabulary) throw IOException("Bad word id")
      }
      return model
    }

    private fun readAtMost(input: InputStream, max: Int): ByteArray {
      val out = java.io.ByteArrayOutputStream()
      val buffer = ByteArray(64 * 1024)
      while (true) {
        val read = input.read(buffer)
        if (read < 0) break
        if (out.size() + read > max) throw IOException("Context model too big")
        out.write(buffer, 0, read)
      }
      return out.toByteArray()
    }
  }
}
