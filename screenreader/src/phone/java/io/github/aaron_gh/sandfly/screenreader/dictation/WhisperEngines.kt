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

import android.content.ComponentCallbacks2
import android.content.Context
import android.content.res.Configuration
import android.os.SystemClock
import android.system.ErrnoException
import android.system.Os
import io.github.aaron_gh.sandfly.screenreader.acceleration.Accelerators
import io.github.aaron_gh.sandfly.whisper.GigaamModel
import io.github.aaron_gh.sandfly.whisper.ParakeetModel
import io.github.aaron_gh.sandfly.whisper.TinyAsrModel
import io.github.aaron_gh.sandfly.whisper.WhisperModel
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.io.Closeable
import java.io.File
import java.io.IOException
import java.util.Locale
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.ScheduledThreadPoolExecutor
import java.util.concurrent.TimeUnit

/** Whisper through whisper.cpp, GigaAM on the same ggml, and Parakeet through sherpa-onnx. */
object WhisperEngines {
  private const val TAG = "WhisperEngines"
  private const val MAX_THREADS = 4
  private const val SAMPLE_RATE = 16_000
  private const val KERNEL_CACHE_VARIABLE = "GGML_OPENCL_KERNEL_CACHE_DIR"

  @JvmStatic fun isAvailable(): Boolean = true

  /** Whether TinyASR native library is compiled for this device's ABI. */
  @JvmStatic fun tinyAsrAvailable(): Boolean = TinyAsrModel.isNativeSupported()

  /** Whether Whisper can run on this phone's GPU: an Adreno GPU with an OpenCL driver. */
  fun gpuAvailable(): Boolean = Accelerators.hasAdrenoOpenCl

  /**
   * Transcribes with the model in [file], on the GPU when [gpu] is true and it can. The model stays
   * loaded for [keepLoadedMs] after a transcription, until [releaseKept] for
   * [ModelRetention.UNTIL_STOPPED], or is closed at once for 0. [build] tells this install of
   * SandFly from others, as [load] says. With [shortContext], for models fine-tuned for it, only
   * the spoken audio is encoded.
   */
  fun transcriber(
    context: Context,
    file: File,
    gpu: Boolean,
    build: String,
    shortContext: Boolean,
    keepLoadedMs: Long,
  ): SpeechTranscriber? =
    object : SpeechTranscriber {
      @Volatile private var model: WhisperModel? = null
      @Volatile private var cancelled = false

      override fun transcribe(
        samples: FloatArray,
        language: String,
        candidates: List<String>,
      ): String? {
        if (cancelled) return null
        val loadStart = SystemClock.elapsedRealtime()
        val onGpu = gpu && gpuAvailable()
        val loaded =
          try {
            LoadedModel.take<WhisperModel>(file, onGpu) ?: load(file, onGpu, build)
          } catch (e: IOException) {
            LogUtils.e(TAG, "Could not load %s: %s", file.name, e)
            return null
          }
        model = loaded
        val loadEnd = SystemClock.elapsedRealtime()
        try {
          if (cancelled) return null
          val threads = Runtime.getRuntime().availableProcessors().coerceIn(1, MAX_THREADS)
          // Among two or more languages it knows, an English-only model detects none.
          val known = candidates.filter(WhisperModel::isLanguage)
          val detected = known.size >= 2 && loaded.multilingual
          if (known.size >= 2 && !detected) {
            LogUtils.i(TAG, "%s knows only English, so no language is detected", file.name)
          }
          val code =
            (if (detected) detect(loaded, samples, known, threads) else null)
              ?: if (WhisperModel.isLanguage(language)) language else "auto"
          if (cancelled) return null
          val transcribeStart = SystemClock.elapsedRealtime()
          val text = loaded.transcribe(samples, code, threads, shortContext, detected)
          LogUtils.i(
            TAG,
            "%s on the %s: loaded in %d ms, %d ms of audio transcribed in %d ms",
            file.name,
            if (loaded.onGpu) "GPU" else "CPU",
            loadEnd - loadStart,
            samples.size * 1000L / SAMPLE_RATE,
            SystemClock.elapsedRealtime() - transcribeStart,
          )
          return text
        } finally {
          model = null
          LoadedModel.keep(context, file, onGpu, loaded, keepLoadedMs)
        }
      }

      override fun cancel() {
        cancelled = true
        model?.cancel()
      }

      /**
       * The most probable of [languages] for [samples], or null when detection failed or was
       * cancelled.
       */
      private fun detect(
        loaded: WhisperModel,
        samples: FloatArray,
        languages: List<String>,
        threads: Int,
      ): String? {
        val start = SystemClock.elapsedRealtime()
        val probabilities = loaded.detectLanguage(samples, languages, threads, shortContext)
        if (probabilities == null) {
          if (!cancelled) LogUtils.w(TAG, "Language detection failed")
          return null
        }
        val chosen = WhisperLanguages.mostProbable(languages, probabilities)
        LogUtils.i(
          TAG,
          "Detected %s in %d ms among %s",
          chosen ?: "none",
          SystemClock.elapsedRealtime() - start,
          languages.indices.joinToString {
            String.format(Locale.ROOT, "%s %.3f", languages[it], probabilities[it])
          },
        )
        return chosen
      }
    }

  /**
   * Transcribes Russian with the GigaAM model in [file], on the CPU, in parts of at most 20
   * seconds. The model stays loaded as [transcriber] says.
   */
  fun gigaamTranscriber(context: Context, file: File, keepLoadedMs: Long): SpeechTranscriber? =
    object : SpeechTranscriber {
      @Volatile private var model: GigaamModel? = null
      @Volatile private var cancelled = false

      override fun transcribe(
        samples: FloatArray,
        language: String,
        candidates: List<String>,
      ): String? {
        if (cancelled) return null
        val loadStart = SystemClock.elapsedRealtime()
        val loaded =
          try {
            LoadedModel.take<GigaamModel>(file, gpu = false) ?: GigaamModel.load(file)
          } catch (e: IOException) {
            LogUtils.e(TAG, "Could not load %s: %s", file.name, e)
            return null
          } catch (e: LinkageError) {
            LogUtils.e(TAG, "No GigaAM in the native library: %s", e)
            return null
          }
        model = loaded
        try {
          if (cancelled) return null
          val threads = Runtime.getRuntime().availableProcessors().coerceIn(1, MAX_THREADS)
          val parts = SpeechParts.split(samples)
          val transcribeStart = SystemClock.elapsedRealtime()
          val text = loaded.transcribe(samples, parts, threads)
          LogUtils.i(
            TAG,
            "%s: loaded in %d ms, %d ms of audio in %d parts transcribed in %d ms",
            file.name,
            transcribeStart - loadStart,
            samples.size * 1000L / SAMPLE_RATE,
            parts.size,
            SystemClock.elapsedRealtime() - transcribeStart,
          )
          return text
        } finally {
          model = null
          LoadedModel.keep(context, file, gpu = false, loaded, keepLoadedMs)
        }
      }

      override fun cancel() {
        cancelled = true
        model?.cancel()
      }
    }

  /**
   * Transcribes with the Parakeet model in [files], on the CPU, in parts of at most 20 seconds.
   * Parakeet finds the language itself. The model stays loaded as [transcriber] says.
   */
  fun parakeetTranscriber(
    context: Context,
    files: WhisperModels.ParakeetFiles,
    keepLoadedMs: Long,
  ): SpeechTranscriber? =
    object : SpeechTranscriber {
      @Volatile private var model: ParakeetModel? = null
      @Volatile private var cancelled = false

      override fun transcribe(
        samples: FloatArray,
        language: String,
        candidates: List<String>,
      ): String? {
        if (cancelled) return null
        val file = files.encoder
        val loadStart = SystemClock.elapsedRealtime()
        val threads = Runtime.getRuntime().availableProcessors().coerceIn(1, MAX_THREADS)
        val loaded =
          try {
            LoadedModel.take<ParakeetModel>(file, gpu = false)
              ?: ParakeetModel.load(
                files.encoder,
                files.decoder,
                files.joiner,
                files.tokens,
                threads,
              )
          } catch (e: IOException) {
            LogUtils.e(TAG, "Could not load %s: %s", file.parentFile?.name, e)
            return null
          } catch (e: LinkageError) {
            LogUtils.e(TAG, "No sherpa-onnx library: %s", e)
            return null
          }
        model = loaded
        try {
          if (cancelled) return null
          val parts = SpeechParts.split(samples)
          val transcribeStart = SystemClock.elapsedRealtime()
          val text = loaded.transcribe(samples, parts)
          LogUtils.i(
            TAG,
            "%s: loaded in %d ms, %d ms of audio in %d parts transcribed in %d ms",
            file.parentFile?.name,
            transcribeStart - loadStart,
            samples.size * 1000L / SAMPLE_RATE,
            parts.size,
            SystemClock.elapsedRealtime() - transcribeStart,
          )
          return text
        } finally {
          model = null
          LoadedModel.keep(context, file, gpu = false, loaded, keepLoadedMs)
        }
      }

      override fun cancel() {
        cancelled = true
        model?.cancel()
      }
    }

  /**
   * Whether GigaAM loads the model in [file], which is then closed again; null when it can't be
   * told, such as without the native library.
   */
  fun loadsGigaam(file: File): Boolean? =
    try {
      GigaamModel.load(file).close()
      true
    } catch (e: IOException) {
      LogUtils.w(TAG, "Not a GigaAM model: %s", e)
      false
    } catch (e: LinkageError) {
      LogUtils.e(TAG, "No GigaAM in the native library: %s", e)
      null
    }

  /**
   * Transcribes with the TinyASR model in [files] and Silero VAD on the CPU. The model stays
   * loaded as [transcriber] says.
   */
  fun tinyAsrTranscriber(
    context: Context,
    files: WhisperModels.TinyAsrFiles,
    keepLoadedMs: Long,
  ): SpeechTranscriber? =
    object : SpeechTranscriber {
      @Volatile private var model: TinyAsrModel? = null
      @Volatile private var cancelled = false

      override fun transcribe(
        samples: FloatArray,
        language: String,
        candidates: List<String>,
      ): String? {
        if (cancelled) return null
        val file = files.asr
        val loadStart = SystemClock.elapsedRealtime()
        val threads = Runtime.getRuntime().availableProcessors().coerceIn(1, MAX_THREADS)
        val loaded =
          try {
            LoadedModel.take<TinyAsrModel>(file, gpu = false)
              ?: TinyAsrModel.load(files.asr, files.vad)
          } catch (e: IOException) {
            LogUtils.e(TAG, "Could not load %s: %s", file.name, e)
            return null
          } catch (e: LinkageError) {
            LogUtils.e(TAG, "No TinyASR in the native library: %s", e)
            return null
          }
        model = loaded
        try {
          if (cancelled) return null
          val transcribeStart = SystemClock.elapsedRealtime()
          val text = loaded.transcribe(samples, language, threads)
          LogUtils.i(
            TAG,
            "%s (TinyASR): loaded in %d ms, %d ms of audio transcribed in %d ms",
            file.name,
            transcribeStart - loadStart,
            samples.size * 1000L / SAMPLE_RATE,
            SystemClock.elapsedRealtime() - transcribeStart,
          )
          return text
        } finally {
          model = null
          LoadedModel.keep(context, file, gpu = false, loaded, keepLoadedMs)
        }
      }

      override fun cancel() {
        cancelled = true
        model?.cancel()
      }
    }

  /** Closes the model kept loaded after a transcription, if any, or only the one of [file]. */
  fun releaseKept(file: File? = null) {
    LoadedModel.closeNow(file)
  }

  // Whether SandFly runs. A model kept until SandFly stops is closed instead when a transcription
  // ends after it stopped.
  @Volatile private var serviceRunning = false

  /** Call with true when SandFly starts and false when it stops. */
  fun setServiceRunning(running: Boolean) {
    serviceRunning = running
  }

  /**
   * The model, Whisper's, GigaAM's or Parakeet's, kept in memory after a transcription, until it is used,
   * replaced, times out or is released, or memory runs low.
   */
  private object LoadedModel {
    private val closer =
      ScheduledThreadPoolExecutor(1) { Thread(it, "WhisperModel closer").apply { isDaemon = true } }
        .apply {
          setKeepAliveTime(30, TimeUnit.SECONDS)
          allowCoreThreadTimeOut(true)
          removeOnCancelPolicy = true
        }
    private var model: Closeable? = null
    private var path: String? = null
    private var modified = 0L
    private var onGpu = false
    private var closing: ScheduledFuture<*>? = null
    private var listening = false

    /** The model of type [T] loaded for [file], which then belongs to the caller, or null. */
    inline fun <reified T : Closeable> take(file: File, gpu: Boolean): T? =
      synchronized(this) {
        val kept = model
        if (
          kept !is T || path != file.path || modified != file.lastModified() || onGpu != gpu
        ) {
          return null
        }
        closing?.cancel(false)
        closing = null
        model = null
        kept
      }

    /**
     * Keeps [loaded] for [keepMs], until released for [ModelRetention.UNTIL_STOPPED], or closes it
     * for 0.
     */
    fun keep(context: Context, file: File, gpu: Boolean, loaded: Closeable, keepMs: Long) {
      // A deleted file is never taken again, and a GigaAM model holds its space while mapped.
      if (
        keepMs <= 0 ||
          (keepMs == ModelRetention.UNTIL_STOPPED && !serviceRunning) ||
          !file.isFile
      ) {
        loaded.close()
        return
      }
      val previous: Closeable?
      synchronized(this) {
        previous = model
        closing?.cancel(false)
        model = loaded
        path = file.path
        modified = file.lastModified()
        onGpu = gpu
        closing =
          if (keepMs == ModelRetention.UNTIL_STOPPED) {
            null
          } else {
            closer.schedule({ closeNow() }, keepMs, TimeUnit.MILLISECONDS)
          }
        if (!listening) {
          listening = true
          context.applicationContext.registerComponentCallbacks(
            object : ComponentCallbacks2 {
              override fun onTrimMemory(level: Int) {
                // UI_HIDDEN only means that SandFly's screens were left, not that memory is low.
                if (
                  level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW &&
                    level != ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN
                ) {
                  closeNow()
                }
              }

              override fun onConfigurationChanged(newConfig: Configuration) {}

              @Suppress("OVERRIDE_DEPRECATION")
              override fun onLowMemory() = closeNow()
            }
          )
        }
      }
      previous?.close()
    }

    /** Closes the kept model, or only the one of [file] when given. */
    fun closeNow(file: File? = null) {
      val kept: Closeable?
      synchronized(this) {
        if (file != null && path != file.path) return
        kept = model
        model = null
        closing?.cancel(false)
        closing = null
      }
      kept?.close()
    }
  }

  /**
   * Loads the model in [file], on the GPU if [gpu]. A crash in the GPU driver or the GPU build
   * stops SandFly while it loads, so a marker is kept during the load. If it is still there,
   * SandFly stopped during the last load, and this install, [build], loads on the CPU from then on.
   */
  private fun load(file: File, gpu: Boolean, build: String): WhisperModel {
    if (!gpu) return WhisperModel.load(file, gpu = false)
    // The GPU build compiles its kernels when it loads a model, which takes many seconds. Its cache
    // of compiled kernels is turned off unless it is given a folder it can write to.
    File(file.parentFile, "opencl-cache").let { cache ->
      try {
        Os.setenv(KERNEL_CACHE_VARIABLE, cache.absolutePath, /* overwrite= */ true)
      } catch (e: ErrnoException) {
        LogUtils.w(TAG, "Cannot set the kernel cache: %s", e)
      }
    }
    val marker = File(file.parentFile, ".${file.name}.gpu-loading")
    if (runCatching { marker.readText() }.getOrNull() == build) {
      LogUtils.w(
        TAG, "SandFly stopped while loading %s on the GPU, so it runs on the CPU", file.name)
      return WhisperModel.load(file, gpu = false)
    }
    try {
      marker.writeText(build)
    } catch (e: IOException) {
      LogUtils.w(TAG, "Cannot mark the GPU load: %s", e)
    }
    try {
      return WhisperModel.load(file, gpu = true)
    } finally {
      marker.delete()
    }
  }
}
