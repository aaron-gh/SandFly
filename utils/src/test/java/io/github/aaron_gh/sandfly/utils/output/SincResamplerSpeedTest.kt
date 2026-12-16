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

package io.github.aaron_gh.sandfly.utils.output

import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import org.junit.Assert.assertArrayEquals
import org.junit.Ignore
import org.junit.Test

/**
 * Compares [SincResampler] with the version before it kept its filter in one array and sized its
 * output before rendering: the output has to be the same, and the timing harness, run by hand,
 * prints how long each takes and how much it allocates.
 */
class SincResamplerSpeedTest {
  private val rates = listOf(24000 to 48000, 22050 to 48000, 16000 to 48000, 48000 to 44100)

  /** About 4 s of speech-like audio: a vowel-like mix of tones with a moving pitch. */
  private fun speech(rate: Int, channels: Int): FloatArray {
    val frames = rate * 4
    return FloatArray(frames * channels) {
      val t = (it / channels).toDouble() / rate
      val f0 = 120 + 40 * sin(2 * PI * 0.5 * t)
      (0.4 * sin(2 * PI * f0 * t) + 0.2 * sin(2 * PI * 3.1 * f0 * t) +
          0.1 * sin(2 * PI * 7.3 * f0 * t))
        .toFloat()
    }
  }

  /** Converts [input] in pieces of [piece] frames, as speech arrives from an engine. */
  private fun inPieces(
    input: FloatArray,
    channels: Int,
    piece: Int,
    process: (FloatArray) -> FloatArray,
    flush: () -> FloatArray,
  ): FloatArray {
    val out = AudioDecoder.FloatList()
    var start = 0
    while (start < input.size) {
      val end = minOf(input.size, start + piece * channels)
      for (value in process(input.copyOfRange(start, end))) out.add(value)
      start = end
    }
    for (value in flush()) out.add(value)
    return out.toArray()
  }

  @Test
  fun givesTheSameOutputAsBefore() {
    for ((from, to) in rates) {
      for (channels in 1..2) {
        val input = speech(from, channels)
        for (piece in listOf(1, 37, 2048, input.size)) {
          val new = SincResampler(from, to, channels)
          val old = OldSincResampler(from, to, channels)
          assertArrayEquals(
            "$from to $to, $channels channels, pieces of $piece",
            inPieces(input, channels, piece, old::process, old::flush),
            inPieces(input, channels, piece, new::process, new::flush),
            0f,
          )
        }
      }
    }
  }

  @Ignore("Timing harness, run by hand")
  @Test
  fun timing() {
    // By reflection, since unit tests compile against Android's classes, which lack these.
    val threads =
      Class.forName("java.lang.management.ManagementFactory").getMethod("getThreadMXBean").invoke(null)
    val allocated =
      Class.forName("com.sun.management.ThreadMXBean")
        .getMethod("getThreadAllocatedBytes", Long::class.javaPrimitiveType)
    val id = Thread.currentThread().id
    fun allocatedBytes(): Long = allocated.invoke(threads, id) as Long
    for ((from, to) in rates) {
      val input = speech(from, 1)
      val pieces = (0 until input.size step 2048).map {
        input.copyOfRange(it, minOf(input.size, it + 2048))
      }
      fun runOld() {
        val r = OldSincResampler(from, to, 1)
        for (p in pieces) r.process(p)
        r.flush()
      }
      fun runNew() {
        val r = SincResampler(from, to, 1)
        for (p in pieces) r.process(p)
        r.flush()
      }
      repeat(30) {
        runOld()
        runNew()
      }
      val rounds = 60
      var oldNanos = 0L
      var newNanos = 0L
      var oldBytes = 0L
      var newBytes = 0L
      // Alternate so that both see the same machine state.
      repeat(rounds) {
        var bytes = allocatedBytes()
        var start = System.nanoTime()
        runOld()
        oldNanos += System.nanoTime() - start
        oldBytes += allocatedBytes() - bytes
        bytes = allocatedBytes()
        start = System.nanoTime()
        runNew()
        newNanos += System.nanoTime() - start
        newBytes += allocatedBytes() - bytes
      }
      println(
        "SincResampler $from to $to, 4 s mono in 2048-frame pieces: " +
          "old %.2f ms %d KB, new %.2f ms %d KB, time %.1f%%"
            .format(
              oldNanos / rounds / 1e6,
              oldBytes / rounds / 1024,
              newNanos / rounds / 1e6,
              newBytes / rounds / 1024,
              100.0 * newNanos / oldNanos,
            )
      )
    }
  }

  /** [SincResampler] as it was, with a table per phase and output gathered in a growing list. */
  private class OldSincResampler(
    private val inRate: Int,
    private val outRate: Int,
    private val channels: Int,
  ) {
    private val table = kernelFor(min(1.0, outRate.toDouble() / inRate) * CUTOFF)
    private var buffer = FloatArray(HALF_TAPS * channels)
    private var bufferFrames = HALF_TAPS
    private var dropped = 0L
    private var outIndex = 0L

    fun process(input: FloatArray): FloatArray {
      if (inRate == outRate) return input
      append(input)
      return render()
    }

    fun flush(): FloatArray {
      if (inRate == outRate) return FloatArray(0)
      append(FloatArray(HALF_TAPS * channels))
      return render()
    }

    private fun append(input: FloatArray) {
      val frames = input.size / channels
      if ((bufferFrames + frames) * channels > buffer.size) {
        buffer = buffer.copyOf(maxOf(buffer.size * 2, (bufferFrames + frames) * channels))
      }
      System.arraycopy(input, 0, buffer, bufferFrames * channels, frames * channels)
      bufferFrames += frames
    }

    private fun center(index: Long): Int =
      (HALF_TAPS + index * inRate / outRate - dropped).toInt()

    private fun render(): FloatArray {
      val out = AudioDecoder.FloatList()
      while (center(outIndex) + HALF_TAPS < bufferFrames) {
        val center = center(outIndex)
        val phase = ((outIndex * inRate % outRate) * PHASES / outRate).toInt()
        val taps = table[phase]
        val first = center - HALF_TAPS + 1
        for (c in 0 until channels) {
          var sum = 0f
          var index = first * channels + c
          for (tap in taps) {
            sum += tap * buffer[index]
            index += channels
          }
          out.add(sum)
        }
        outIndex++
      }
      val keepFrom = center(outIndex) - HALF_TAPS + 1
      if (keepFrom > 0) {
        System.arraycopy(
          buffer,
          keepFrom * channels,
          buffer,
          0,
          (bufferFrames - keepFrom) * channels,
        )
        bufferFrames -= keepFrom
        dropped += keepFrom
      }
      return out.toArray()
    }

    companion object {
      private const val HALF_TAPS = 16
      private const val PHASES = 256
      private const val CUTOFF = 0.95
      private const val KAISER_BETA = 8.0

      private val kernels = ConcurrentHashMap<Double, Array<FloatArray>>()

      private fun kernelFor(cutoff: Double): Array<FloatArray> =
        kernels.getOrPut(cutoff) { kernel(cutoff) }

      private fun kernel(cutoff: Double): Array<FloatArray> =
        Array(PHASES) { phase ->
          val fraction = phase.toDouble() / PHASES
          val taps = FloatArray(HALF_TAPS * 2)
          var sum = 0.0
          val values =
            DoubleArray(HALF_TAPS * 2) { i ->
              val x = (i - HALF_TAPS + 1) - fraction
              val value = cutoff * sinc(cutoff * x) * kaiser(x / HALF_TAPS)
              sum += value
              value
            }
          for (i in taps.indices) taps[i] = (values[i] / sum).toFloat()
          taps
        }

      private fun sinc(x: Double): Double = if (abs(x) < 1e-9) 1.0 else sin(PI * x) / (PI * x)

      private fun kaiser(x: Double): Double {
        if (abs(x) > 1) return 0.0
        return besselI0(KAISER_BETA * sqrt(1 - x * x)) / besselI0(KAISER_BETA)
      }

      private fun besselI0(x: Double): Double {
        var sum = 1.0
        var term = 1.0
        var k = 1
        while (term > 1e-10 * sum) {
          term *= (x / (2 * k)) * (x / (2 * k))
          sum += term
          k++
        }
        return sum
      }
    }
  }
}
