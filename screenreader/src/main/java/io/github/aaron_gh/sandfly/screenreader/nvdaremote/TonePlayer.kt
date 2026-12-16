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

package io.github.aaron_gh.sandfly.screenreader.nvdaremote

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.PI
import kotlin.math.sin

/**
 * Plays NVDA's beeps, such as those of progress bars, on the accessibility volume. One beep plays
 * at a time: a new one stops the one before, and beeps that come faster than they can start are
 * dropped but for the last, so a flood of tones holds one audio track and one waiting beep.
 */
internal class TonePlayer {
  private data class Tone(val hz: Int, val lengthMs: Int, val left: Int, val right: Int)

  private val executor: ExecutorService =
    Executors.newSingleThreadExecutor { Thread(it, "NvdaRemoteTone").apply { isDaemon = true } }
  private val pending = AtomicReference<Tone?>()
  @Volatile private var released = false

  /** The track of the last beep; on the executor's thread only. */
  private var track: AudioTrack? = null

  fun play(hz: Int, lengthMs: Int, left: Int, right: Int) {
    if (released) return
    val tone =
      Tone(hz.coerceIn(MIN_HZ, MAX_HZ), lengthMs.coerceIn(1, MAX_MS), left.coerceIn(0, 100), right.coerceIn(0, 100))
    if (tone.left == 0 && tone.right == 0) return
    if (pending.getAndSet(tone) == null) submit { playPending() }
  }

  fun release() {
    released = true
    pending.set(null)
    submit { stopTrack() }
    executor.shutdown()
  }

  private fun submit(task: () -> Unit) {
    try {
      executor.execute {
        try {
          task()
        } catch (e: Throwable) {
          LogUtils.w(TAG, "Tone failed: %s", e)
        }
      }
    } catch (e: RejectedExecutionException) {
      // Released.
    }
  }

  private fun playPending() {
    val tone = pending.getAndSet(null) ?: return
    if (released) return
    stopTrack()
    val frames = SAMPLE_RATE * tone.lengthMs / 1000
    if (frames <= 0) return
    val samples = ShortArray(frames * 2)
    val fade = minOf(frames / 8, SAMPLE_RATE / 200)
    val leftAmplitude = Short.MAX_VALUE * AMPLITUDE * tone.left / 100
    val rightAmplitude = Short.MAX_VALUE * AMPLITUDE * tone.right / 100
    for (i in 0 until frames) {
      val envelope =
        when {
          fade > 0 && i < fade -> i.toFloat() / fade
          fade > 0 && i >= frames - fade -> (frames - i).toFloat() / fade
          else -> 1f
        }
      val value = sin(2.0 * PI * tone.hz * i / SAMPLE_RATE).toFloat() * envelope
      samples[2 * i] = (value * leftAmplitude).toInt().toShort()
      samples[2 * i + 1] = (value * rightAmplitude).toInt().toShort()
    }
    val created =
      AudioTrack.Builder()
        .setAudioAttributes(
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        )
        .setAudioFormat(
          AudioFormat.Builder()
            .setSampleRate(SAMPLE_RATE)
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
            .build()
        )
        .setBufferSizeInBytes(samples.size * 2)
        .setTransferMode(AudioTrack.MODE_STATIC)
        .build()
    track = created
    created.write(samples, 0, samples.size)
    created.play()
  }

  private fun stopTrack() {
    val old = track ?: return
    track = null
    try {
      old.stop()
    } catch (e: IllegalStateException) {
      // Not playing.
    }
    old.release()
  }

  private companion object {
    const val TAG = "NvdaRemoteTone"
    const val SAMPLE_RATE = 22_050
    const val MIN_HZ = 20
    const val MAX_HZ = 10_000
    const val MAX_MS = 500
    const val AMPLITUDE = 0.4f
  }
}
