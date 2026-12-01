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

package com.google.android.accessibility.whisper

import java.io.Closeable
import java.io.File
import java.io.IOException

/** The GigaAM calls in libsandfly_whisper.so. */
internal object GigaamNative {
  init {
    System.loadLibrary("sandfly_whisper")
  }

  external fun nativeLoad(path: String): Long

  external fun nativeFree(handle: Long)

  external fun nativeCancel(handle: Long)

  external fun nativeResetCancel(handle: Long)

  external fun nativeTranscribe(
    handle: Long,
    samples: FloatArray,
    offset: Int,
    count: Int,
    threads: Int,
  ): ByteArray?
}

/**
 * A GigaAM v3 speech recognition model for Russian, in the GGUF format of CrispASR, loaded from a
 * file. Loading and [transcribe] block, so call them off the main thread; [cancel] can be called
 * from any thread.
 */
class GigaamModel private constructor(private var handle: Long) : Closeable {
  // [transcribe] holds this; [close] waits for it. [handle] itself is guarded by [handleLock], so
  // that [cancel] doesn't wait for the transcription it stops.
  private val transcribeLock = Any()
  private val handleLock = Any()
  @Volatile private var cancelled = false

  /**
   * The text spoken in [samples], 16 kHz mono audio from -1 to 1, transcribed in the parts given by
   * [parts], each at most 30 seconds long, and joined with spaces. Returns null when cancelled or
   * when a part fails.
   */
  fun transcribe(samples: FloatArray, parts: List<IntRange>, threads: Int): String? =
    synchronized(transcribeLock) {
      val current = synchronized(handleLock) { handle }
      check(current != 0L) { "Closed" }
      cancelled = false
      GigaamNative.nativeResetCancel(current)
      val texts = mutableListOf<String>()
      for (part in parts) {
        if (cancelled) return null
        val count = part.last - part.first + 1
        if (count <= 0) continue
        val bytes =
          GigaamNative.nativeTranscribe(current, samples, part.first, count, threads)
            ?: return null
        String(bytes, Charsets.UTF_8).trim().takeIf { it.isNotEmpty() }?.let { texts.add(it) }
      }
      if (cancelled) null else texts.joinToString(" ")
    }

  /** Stops [transcribe], which then returns null. */
  fun cancel() {
    cancelled = true
    synchronized(handleLock) { if (handle != 0L) GigaamNative.nativeCancel(handle) }
  }

  override fun close() {
    cancel()
    synchronized(transcribeLock) {
      synchronized(handleLock) {
        if (handle != 0L) GigaamNative.nativeFree(handle)
        handle = 0L
      }
    }
  }

  companion object {
    /** Loads the model in [file]. */
    @Throws(IOException::class)
    fun load(file: File): GigaamModel {
      val handle = GigaamNative.nativeLoad(file.absolutePath)
      if (handle == 0L) throw IOException("Could not load ${file.name}")
      return GigaamModel(handle)
    }
  }
}
