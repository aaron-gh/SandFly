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

package com.google.android.accessibility.talkback.dictation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeechPartsTest {
  private val second = 16_000

  /** [seconds] of loud audio, silent from [quietFrom] for a tenth of a second at each value. */
  private fun audio(seconds: Int, vararg quietFrom: Int): FloatArray {
    val samples = FloatArray(seconds * second) { if (it % 2 == 0) 0.5f else -0.5f }
    for (start in quietFrom) samples.fill(0f, start, start + second / 10)
    return samples
  }

  private fun assertCovers(parts: List<IntRange>, size: Int) {
    assertEquals(0, parts.first().first)
    assertEquals(size - 1, parts.last().last)
    parts.zipWithNext { a, b -> assertEquals(a.last + 1, b.first) }
    parts.forEach { assertTrue(it.count() <= SpeechParts.MAX_SAMPLES) }
  }

  @Test
  fun noAudioHasNoParts() {
    assertEquals(emptyList<IntRange>(), SpeechParts.split(FloatArray(0)))
  }

  @Test
  fun aShortRecordingIsOnePart() {
    val samples = audio(20)
    assertEquals(listOf(samples.indices), SpeechParts.split(samples))
  }

  @Test
  fun aLongRecordingIsCutInItsPauses() {
    val firstPause = 14 * second
    val secondPause = 29 * second
    val samples = audio(45, firstPause, secondPause)
    val parts = SpeechParts.split(samples)
    assertCovers(parts, samples.size)
    assertEquals(3, parts.size)
    assertTrue(parts[1].first in firstPause until firstPause + second / 10)
    assertTrue(parts[2].first in secondPause until secondPause + second / 10)
  }

  @Test
  fun aRecordingWithoutPausesIsStillCutShortEnough() {
    val samples = audio(15 * 60)
    val parts = SpeechParts.split(samples)
    assertCovers(parts, samples.size)
    parts.dropLast(1).forEach { assertTrue(it.count() >= SpeechParts.MIN_SAMPLES) }
  }

  @Test
  fun aPauseBeforeTheShortestPartIsNotUsed() {
    val samples = audio(25, 5 * second)
    val parts = SpeechParts.split(samples)
    assertCovers(parts, samples.size)
    assertTrue(parts[0].count() >= SpeechParts.MIN_SAMPLES)
  }
}
