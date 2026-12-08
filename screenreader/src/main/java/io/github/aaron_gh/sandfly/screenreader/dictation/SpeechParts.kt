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

package io.github.aaron_gh.sandfly.screenreader.dictation

/**
 * Splits a recording into parts for GigaAM, whose encoder takes at most 30 seconds at once and
 * slows down with the square of the length, and for Parakeet, whose transcription can only be
 * cancelled between parts: each part is at most [MAX_SAMPLES] long, and is cut at the quietest
 * [WINDOW_SAMPLES] after [MIN_SAMPLES], so that words are rarely split.
 */
object SpeechParts {
  private const val SAMPLE_RATE = 16_000
  const val MAX_SAMPLES = 20 * SAMPLE_RATE
  const val MIN_SAMPLES = 10 * SAMPLE_RATE
  const val WINDOW_SAMPLES = SAMPLE_RATE / 10
  private const val STEP_SAMPLES = WINDOW_SAMPLES / 2

  /** The parts of [samples], in order and covering all of it; none when it is empty. */
  fun split(
    samples: FloatArray,
    maxSamples: Int = MAX_SAMPLES,
    minSamples: Int = MIN_SAMPLES,
    window: Int = WINDOW_SAMPLES,
    step: Int = STEP_SAMPLES,
  ): List<IntRange> {
    require(window in 1..minSamples && minSamples < maxSamples && step >= 1)
    val parts = mutableListOf<IntRange>()
    var start = 0
    while (samples.size - start > maxSamples) {
      val cut = quietest(samples, start + minSamples, start + maxSamples - window, window, step)
      parts.add(start until cut)
      start = cut
    }
    if (start < samples.size) parts.add(start until samples.size)
    return parts
  }

  /** The middle of the quietest [window] that starts from [from] to [to]. */
  private fun quietest(samples: FloatArray, from: Int, to: Int, window: Int, step: Int): Int {
    var best = from
    var bestEnergy = Double.MAX_VALUE
    var at = from
    while (at <= to) {
      var energy = 0.0
      for (i in at until at + window) energy += samples[i] * samples[i]
      if (energy < bestEnergy) {
        bestEnergy = energy
        best = at
      }
      at += step
    }
    return best + window / 2
  }
}
