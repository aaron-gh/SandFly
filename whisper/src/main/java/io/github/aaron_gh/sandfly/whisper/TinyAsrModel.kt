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

import java.io.Closeable
import java.io.File
import java.io.IOException
import org.json.JSONArray
import org.json.JSONException

/** The TinyASR calls in libsandfly_whisper.so. */
internal object TinyAsrNative {
  init {
    System.loadLibrary("sandfly_whisper")
  }

  external fun nativeIsSupported(): Boolean

  external fun nativeLoad(asrPath: String, vadPath: String): Long

  external fun nativeFree(handle: Long)

  external fun nativeCancel(handle: Long)

  external fun nativeResetCancel(handle: Long)

  external fun nativeTranscribe(
    handle: Long,
    samples: FloatArray,
    lang: String,
    threads: Int,
  ): ByteArray?
}

/**
 * A TinyASR speech recognition model (.tzf) paired with Silero VAD (.onnx), run on the CPU.
 * Loading and [transcribe] block, so call them off the main thread; [cancel] can be called from
 * any thread.
 */
class TinyAsrModel private constructor(private var handle: Long) : Closeable {
  private val transcribeLock = Any()
  private val handleLock = Any()

  /**
   * The text spoken in [samples], 16 kHz mono audio from -1 to 1, in [language], using [threads]
   * threads, or null when transcription failed or was cancelled.
   */
  fun transcribe(samples: FloatArray, language: String, threads: Int): String? =
    synchronized(transcribeLock) {
      val current = synchronized(handleLock) { check(handle != 0L) { "Closed" }; handle }
      TinyAsrNative.nativeResetCancel(current)
      val bytes = TinyAsrNative.nativeTranscribe(current, samples, language, threads)
        ?: return null
      val raw = String(bytes, Charsets.UTF_8).trim()
      if (raw.isEmpty()) return ""
      parseJsonPieces(raw)
    }

  /** Stops [transcribe] between chunks, and it returns null. */
  fun cancel() {
    synchronized(handleLock) {
      if (handle != 0L) TinyAsrNative.nativeCancel(handle)
    }
  }

  override fun close() {
    cancel()
    synchronized(transcribeLock) {
      synchronized(handleLock) {
        if (handle != 0L) {
          TinyAsrNative.nativeFree(handle)
          handle = 0L
        }
      }
    }
  }

  companion object {
    /** Whether TinyASR native library is compiled for this device's ABI. */
    fun isNativeSupported(): Boolean =
      try {
        TinyAsrNative.nativeIsSupported()
      } catch (_: LinkageError) {
        false
      }

    /** Loads the model from [asr] (.tzf) and [vad] (.onnx). */
    @Throws(IOException::class)
    fun load(asr: File, vad: File): TinyAsrModel {
      if (!asr.isFile) throw IOException("No ${asr.name}")
      if (!vad.isFile) throw IOException("No ${vad.name}")
      val handle = TinyAsrNative.nativeLoad(asr.absolutePath, vad.absolutePath)
      if (handle == 0L) throw IOException("Could not load ${asr.name}")
      return TinyAsrModel(handle)
    }

    /** Joins JSON lines emitted by TinyASR; visible for tests. */
    fun parseJsonPieces(raw: String): String {
      val sb = StringBuilder()
      for (line in raw.lineSequence()) {
        val trimmed = line.trim()
        if (trimmed.isEmpty()) continue
        try {
          val words = JSONArray(trimmed)
          for (i in 0 until words.length()) {
            val word = words.optJSONObject(i) ?: continue
            val text = word.optString("text", "")
            if (text.isEmpty()) continue
            val join = word.optBoolean("join", false)
            if (sb.isNotEmpty() && !join && !sb.endsWith("\n")) {
              sb.append(' ')
            }
            sb.append(text)
          }
        } catch (_: JSONException) {
          // Ignore malformed piece and continue with remaining pieces.
        }
      }
      return sb.toString().trim()
    }
  }
}
