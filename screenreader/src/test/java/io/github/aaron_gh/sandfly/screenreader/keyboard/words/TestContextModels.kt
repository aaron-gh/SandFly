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
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** Context models made for tests. */
object TestContextModels {
  /**
   * A model of [unigrams] word probabilities and [pairs] of previous word, next word and
   * probability, in the format of tools/context_model.py.
   */
  fun bytes(unigrams: List<Double>, pairs: List<Triple<Int, Int, Double>>): ByteArray {
    val v = unigrams.size
    val sorted = pairs.sortedWith(compareBy({ it.first }, { it.second }))
    val buffer = ByteBuffer.allocate(16 + 32 + v + (v + 2) * 4 + sorted.size * 4)
    buffer.order(ByteOrder.LITTLE_ENDIAN)
    buffer.putInt(0x4D434653).putInt(1).putInt(v).putInt(sorted.size)
    buffer.put(ByteArray(32))
    fun q(p: Double) = Math.round(-Math.log10(p) * 16).toInt().coerceIn(0, 255).toByte()
    unigrams.forEach { buffer.put(q(it)) }
    var offset = 0
    val counts = IntArray(v + 2)
    sorted.forEach { counts[it.first]++ }
    for (previous in 0..v + 1) {
      buffer.putInt(offset)
      if (previous <= v) offset += counts[previous]
    }
    sorted.forEach {
      buffer.put((it.second and 0xFF).toByte())
      buffer.put((it.second shr 8 and 0xFF).toByte())
      buffer.put((it.second shr 16 and 0xFF).toByte())
    }
    sorted.forEach { buffer.put(q(it.third)) }
    return buffer.array()
  }

  fun model(unigrams: List<Double>, pairs: List<Triple<Int, Int, Double>>): ContextModel =
    ContextModel.read(ByteArrayInputStream(bytes(unigrams, pairs)))

  /**
   * A model over the [lines] of a word list, each as likely alone, with [pairs] of previous and
   * next line and probability.
   */
  fun model(lines: Int, pairs: List<Triple<Int, Int, Double>>): ContextModel =
    model(List(lines) { 0.0001 }, pairs)
}
