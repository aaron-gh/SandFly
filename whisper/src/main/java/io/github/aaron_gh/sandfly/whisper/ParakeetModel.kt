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

package io.github.aaron_gh.sandfly.whisper

import com.k2fsa.sherpa.onnx.OfflineModelConfig
import com.k2fsa.sherpa.onnx.OfflineRecognizer
import com.k2fsa.sherpa.onnx.OfflineRecognizerConfig
import com.k2fsa.sherpa.onnx.OfflineTransducerModelConfig
import java.io.Closeable
import java.io.File
import java.io.IOException

/**
 * NVIDIA's Parakeet TDT v3, in the ONNX format of sherpa-onnx, loaded from its encoder, decoder,
 * joiner and tokens files and run on the CPU by sherpa-onnx. It finds the language itself, among
 * the 25 it knows. Loading and [transcribe] block, so call them off the main thread; [cancel] can
 * be called from any thread.
 */
class ParakeetModel private constructor(private var recognizer: OfflineRecognizer?) : Closeable {
  // [transcribe] holds this, and [close] waits for it.
  private val lock = Any()
  @Volatile private var cancelled = false

  /**
   * The text spoken in [samples], 16 kHz mono audio from -1 to 1, transcribed in the parts given by
   * [parts] and joined with spaces. Returns null when cancelled, which takes effect between parts.
   */
  fun transcribe(samples: FloatArray, parts: List<IntRange>): String? =
    synchronized(lock) {
      val current = checkNotNull(recognizer) { "Closed" }
      cancelled = false
      val texts = mutableListOf<String>()
      for (part in parts) {
        if (cancelled) return null
        if (part.isEmpty()) continue
        val stream = current.createStream()
        try {
          stream.acceptWaveform(samples.copyOfRange(part.first, part.last + 1), SAMPLE_RATE)
          current.decode(stream)
          current.getResult(stream).text.trim().takeIf { it.isNotEmpty() }?.let { texts.add(it) }
        } finally {
          stream.release()
        }
      }
      if (cancelled) null else texts.joinToString(" ")
    }

  /** Stops [transcribe] before its next part, and it returns null. */
  fun cancel() {
    cancelled = true
  }

  override fun close() {
    cancel()
    synchronized(lock) {
      recognizer?.release()
      recognizer = null
    }
  }

  companion object {
    private const val SAMPLE_RATE = 16_000

    /** Loads the model from its files, to run on [threads] threads. */
    @Throws(IOException::class)
    fun load(
      encoder: File,
      decoder: File,
      joiner: File,
      tokens: File,
      threads: Int,
    ): ParakeetModel {
      for (file in listOf(encoder, decoder, joiner, tokens)) {
        if (!file.isFile) throw IOException("No ${file.name}")
      }
      val config =
        OfflineRecognizerConfig(
          modelConfig =
            OfflineModelConfig(
              transducer =
                OfflineTransducerModelConfig(
                  encoder = encoder.absolutePath,
                  decoder = decoder.absolutePath,
                  joiner = joiner.absolutePath,
                ),
              tokens = tokens.absolutePath,
              modelType = "nemo_transducer",
              numThreads = threads,
            ),
        )
      return try {
        ParakeetModel(OfflineRecognizer(assetManager = null, config = config))
      } catch (e: IllegalArgumentException) {
        // sherpa-onnx couldn't create its recognizer from the files.
        throw IOException("Could not load ${encoder.parentFile?.name}", e)
      }
    }
  }
}
