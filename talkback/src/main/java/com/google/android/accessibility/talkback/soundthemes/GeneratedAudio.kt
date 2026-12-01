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

package com.google.android.accessibility.talkback.soundthemes

import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Reads, trims and writes the audio of generated theme sounds: 16-bit PCM WAV files, mixed down to
 * mono.
 */
object GeneratedAudio {
  /** Mono samples from -1 to 1 at [rate] samples a second. */
  class Pcm(val samples: FloatArray, val rate: Int) {
    val seconds: Double
      get() = samples.size.toDouble() / rate
  }

  // Generated clips are at most 30 seconds; this leaves room for any header.
  private const val MAX_SECONDS = 40
  private const val MIN_RATE = 8_000
  private const val MAX_RATE = 192_000

  /**
   * The audio of a 16-bit PCM WAV file, mixed down to mono, or null if [bytes] isn't one or claims
   * a format outside the limits.
   */
  fun readWav(bytes: ByteArray): Pcm? {
    val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
    if (bytes.size < 12 || tag(bytes, 0) != "RIFF" || tag(bytes, 8) != "WAVE") return null
    var channels = 0
    var rate = 0
    var bits = 0
    var position = 12
    while (position + 8 <= bytes.size) {
      val id = tag(bytes, position)
      val size = buffer.getInt(position + 4).toLong() and 0xffffffffL
      val start = position + 8
      when (id) {
        "fmt " -> {
          if (size < 16 || start + 16 > bytes.size) return null
          val format = buffer.getShort(start).toInt() and 0xffff
          channels = buffer.getShort(start + 2).toInt() and 0xffff
          rate = buffer.getInt(start + 4)
          bits = buffer.getShort(start + 14).toInt() and 0xffff
          // 1 is PCM; 0xfffe is WAVE_FORMAT_EXTENSIBLE, which holds PCM here.
          if (format != 1 && format != 0xfffe) return null
        }
        "data" -> {
          if (channels !in 1..8 || rate !in MIN_RATE..MAX_RATE || bits != 16) return null
          // Some encoders write 0 or more than is there for a streamed data size.
          val available = bytes.size - start
          val length = if (size == 0L || size > available) available.toLong() else size
          val frames = (length / (2 * channels)).toInt()
          if (frames <= 0 || frames > MAX_SECONDS * rate) return null
          val samples = FloatArray(frames)
          for (frame in 0 until frames) {
            var sum = 0f
            for (channel in 0 until channels) {
              sum += buffer.getShort(start + 2 * (frame * channels + channel)) / 32768f
            }
            samples[frame] = sum / channels
          }
          return Pcm(samples, rate)
        }
      }
      if (size > bytes.size) return null
      // Chunks are padded to an even size.
      position = start + size.toInt() + (size.toInt() and 1)
    }
    return null
  }

  /**
   * [pcm] cut to the sound in it: from just before it first reaches [onsetDb] below its peak to
   * where it last reaches [tailDb] below it, at most [maxSeconds] long, faded in and out, with its
   * DC offset removed and its peak at [peakDb]. Null if it is silent.
   */
  fun trim(
    pcm: Pcm,
    maxSeconds: Double,
    peakDb: Double,
    onsetDb: Double = -30.0,
    tailDb: Double = -45.0,
  ): Pcm? {
    val window = max(1, pcm.rate / 1000)
    val windows = (pcm.samples.size + window - 1) / window
    val envelope = FloatArray(windows)
    for (i in pcm.samples.indices) {
      val w = i / window
      envelope[w] = max(envelope[w], abs(pcm.samples[i]))
    }
    val peak = envelope.maxOrNull() ?: 0f
    if (peak < 1e-4f) return null
    val onset = peak * 10.0.pow(onsetDb / 20).toFloat()
    val first = envelope.indexOfFirst { it >= onset }
    val start = max(0, first * window - 2 * window)
    val limit = min(pcm.samples.size, start + (maxSeconds * pcm.rate).toInt())
    val tail = peak * 10.0.pow(tailDb / 20).toFloat()
    var last = first
    for (w in first until min(windows, (limit + window - 1) / window)) {
      if (envelope[w] >= tail) last = w
    }
    val end = min(limit, (last + 1) * window + 5 * window)
    if (end <= start) return null
    val clip = pcm.samples.copyOfRange(start, end)
    val mean = clip.average().toFloat()
    for (i in clip.indices) clip[i] -= mean
    val fadeIn = min(clip.size, (0.0015 * pcm.rate).toInt())
    for (i in 0 until fadeIn) clip[i] *= raisedCosine(i, fadeIn)
    val fadeOut = min((0.03 * pcm.rate).toInt(), (0.35 * clip.size).toInt())
    for (i in 0 until fadeOut) clip[clip.size - 1 - i] *= raisedCosine(i, fadeOut)
    val clipPeak = clip.maxOf { abs(it) }
    if (clipPeak < 1e-6f) return null
    val scale = 10.0.pow(peakDb / 20).toFloat() / clipPeak
    for (i in clip.indices) clip[i] *= scale
    return Pcm(clip, pcm.rate)
  }

  /** The peak of [pcm] in dBFS. */
  fun peakDb(pcm: Pcm): Double {
    val peak = pcm.samples.maxOfOrNull { abs(it) } ?: 0f
    return if (peak <= 0f) -96.0 else 20 * kotlin.math.log10(peak.toDouble())
  }

  /** [pcm] as a 16-bit mono WAV file, with triangular dither. */
  fun writeWav(pcm: Pcm): ByteArray {
    val data = pcm.samples.size * 2
    val out = ByteBuffer.allocate(44 + data).order(ByteOrder.LITTLE_ENDIAN)
    out.put("RIFF".toByteArray(Charsets.US_ASCII)).putInt(36 + data)
    out.put("WAVE".toByteArray(Charsets.US_ASCII))
    out.put("fmt ".toByteArray(Charsets.US_ASCII)).putInt(16)
    out.putShort(1).putShort(1).putInt(pcm.rate).putInt(pcm.rate * 2).putShort(2).putShort(16)
    out.put("data".toByteArray(Charsets.US_ASCII)).putInt(data)
    val random = Random(0)
    for (sample in pcm.samples) {
      val dithered = sample * 32767f + random.nextFloat() - random.nextFloat()
      out.putShort(dithered.roundToInt().coerceIn(-32768, 32767).toShort())
    }
    return out.array()
  }

  /** Reads all of [input], or null if it is longer than [limit] bytes. */
  fun readLimited(input: java.io.InputStream, limit: Int): ByteArray? {
    val out = ByteArrayOutputStream()
    val buffer = ByteArray(64 * 1024)
    while (true) {
      val read = input.read(buffer)
      if (read < 0) return out.toByteArray()
      if (out.size() + read > limit) return null
      out.write(buffer, 0, read)
    }
  }

  private fun raisedCosine(i: Int, length: Int): Float = (0.5 - 0.5 * cos(PI * i / length)).toFloat()

  private fun tag(bytes: ByteArray, at: Int): String =
    if (at + 4 > bytes.size) "" else String(bytes, at, 4, Charsets.US_ASCII)
}
