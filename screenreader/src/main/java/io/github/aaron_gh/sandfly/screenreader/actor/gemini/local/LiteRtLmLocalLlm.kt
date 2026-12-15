/*
 * Copyright 2026 Backtalk contributors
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

package io.github.aaron_gh.sandfly.screenreader.actor.gemini.local

import android.content.Context
import android.os.SystemClock
import android.util.Log
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Content
import com.google.ai.edge.litertlm.Contents
import com.google.ai.edge.litertlm.Conversation
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import com.google.ai.edge.litertlm.ExperimentalApi
import com.google.ai.edge.litertlm.ExperimentalFlags
import com.google.ai.edge.litertlm.SamplerConfig
import io.github.aaron_gh.sandfly.screenreader.dictation.ModelRetention
import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.TimeUnit

/**
 * Runs a Gemma 4 `.litertlm` file with LiteRT-LM. The engine takes seconds to load and holds about
 * a gigabyte or more of memory, so it loads on the first request or [preload], and unloads after
 * [idleUnloadMs] without one, or only when closed for [ModelRetention.UNTIL_STOPPED].
 */
class LiteRtLmLocalLlm(
  context: Context,
  private val modelFile: File,
  private val processor: OnDeviceAiSettings.Processor,
  /** The folder of the NPU's library, for [OnDeviceAiSettings.Processor.NPU]. */
  private val npuLibraryDir: String? = null,
  /** The most tokens for a prompt plus its answer, or null to use what the model file says. */
  private val maxTokens: Int? = null,
  /** Whether to turn off the thinking of a model whose template thinks by default. */
  private val noThinking: Boolean = false,
  /** Whether the model reads only text, so that it loads with no image encoder. */
  private val textOnly: Boolean = false,
  /** The sampling for its answers, or null for LiteRT-LM's default. */
  private val sampler: LocalModel.Sampler? = null,
  @Volatile var idleUnloadMs: Long = DEFAULT_IDLE_UNLOAD_MS,
  /** Runs before each load, and throws [LocalLlmMemoryException] to stop it. */
  private val beforeLoad: () -> Unit = {},
) : LocalLlm {
  private val cacheDir = context.cacheDir.path
  private val generateLock = Any()
  private val unloader =
    Executors.newSingleThreadScheduledExecutor { runnable ->
      Thread(runnable, "on-device-ai-unload").apply { isDaemon = true }
    }
  @Volatile private var engine: Engine? = null
  private var unloadTask: ScheduledFuture<*>? = null
  @Volatile private var conversation: Conversation? = null
  @Volatile private var cancelRequested = false

  override fun generate(prompt: String, jpeg: ByteArray?): String =
    synchronized(generateLock) {
      cancelRequested = false
      generate(prompt, jpeg, isCancelled = { cancelRequested })
    }

  /**
   * Like [generate], but stops when [isCancelled] returns true, instead of using the flag that
   * [cancel] sets and [generate] clears. A cancel that comes before this starts, while the engine
   * waits for an earlier answer or loads, is then not lost. [cancel] still stops an answer that has
   * started. [onLoading] runs before the model loads, and [onLoaded] once it is loaded, before it
   * starts on the prompt.
   */
  fun generate(
    prompt: String,
    jpeg: ByteArray?,
    isCancelled: () -> Boolean,
    onLoading: () -> Unit = {},
    onLoaded: () -> Unit = {},
  ): String =
    synchronized(generateLock) {
      unloadTask?.cancel(false)
      try {
        if (isCancelled()) throw LocalLlmCancelledException()
        if (textOnly && jpeg != null) throw LocalLlmException("The model reads no images")
        val started = SystemClock.elapsedRealtime()
        if (engine == null) onLoading()
        val loaded = loadEngine()
        val loadMs = SystemClock.elapsedRealtime() - started
        onLoaded()
        val contents =
          if (jpeg != null) Contents.of(Content.ImageBytes(jpeg), Content.Text(prompt))
          else Contents.of(prompt)
        val answer =
          loaded.createConversation(conversationConfig()).use { current ->
            conversation = current
            if (isCancelled()) throw LocalLlmCancelledException()
            current.sendMessage(contents).toString()
          }
        Log.i(TAG, "Answered in ${SystemClock.elapsedRealtime() - started} ms (load $loadMs ms)")
        answer
      } catch (e: LocalLlmCancelledException) {
        throw e
      } catch (e: LocalLlmMemoryException) {
        throw e
      } catch (e: Throwable) {
        if (isCancelled()) throw LocalLlmCancelledException()
        // A failed engine may be half loaded, so drop it and load afresh next time.
        unload()
        throw LocalLlmException(e.message ?: e.javaClass.simpleName, e)
      } finally {
        conversation = null
        scheduleUnload()
      }
    }

  override fun cancel() {
    cancelRequested = true
    try {
      conversation?.cancelProcess()
    } catch (e: Exception) {
      Log.w(TAG, "Could not cancel", e)
    }
  }

  /** Whether the engine is loaded. */
  override val isLoaded: Boolean
    get() = engine != null

  /** Loads the engine now, unless it is loaded, so that the next answer starts at once. */
  fun preload() {
    synchronized(generateLock) {
      unloadTask?.cancel(false)
      try {
        loadEngine()
      } catch (e: LocalLlmMemoryException) {
        throw e
      } catch (e: Throwable) {
        // A failed engine may be half loaded, so drop it and load afresh next time.
        unload()
        throw LocalLlmException(e.message ?: e.javaClass.simpleName, e)
      } finally {
        scheduleUnload()
      }
    }
  }

  /** Frees the model's memory now. */
  fun close() {
    synchronized(generateLock) {
      unloadTask?.cancel(false)
      unload()
    }
    unloader.shutdown()
  }

  private fun conversationConfig(): ConversationConfig =
    ConversationConfig(
      samplerConfig =
        sampler?.let { SamplerConfig(topK = it.topK, topP = it.topP, temperature = it.temperature) },
      extraContext = if (noThinking) mapOf("enable_thinking" to false) else emptyMap(),
    )

  private fun loadEngine(): Engine {
    engine?.let {
      return it
    }
    beforeLoad()
    val backend =
      when (processor) {
        OnDeviceAiSettings.Processor.CPU -> Backend.CPU()
        OnDeviceAiSettings.Processor.GPU -> Backend.GPU()
        OnDeviceAiSettings.Processor.NPU -> Backend.NPU(nativeLibraryDir = npuLibraryDir.orEmpty())
      }
    val config =
      EngineConfig(
        modelPath = modelFile.path,
        backend = backend,
        visionBackend = if (textOnly) null else backend,
        maxNumTokens = maxTokens,
        maxNumImages = if (textOnly) null else 1,
        cacheDir = cacheDir,
      )
    setNpuFlags(processor == OnDeviceAiSettings.Processor.NPU)
    return Engine(config).also {
      it.initialize()
      engine = it
    }
  }

  /**
   * LiteRT-LM 0.20 turns the NPU's handwritten mask, KV-cache and per-layer embedding updates and
   * NEON greedy sampling off for models without `LlmNpuExecutorMetadata`, such as the FastVLM
   * Snapdragon files; 0.19 had them on for every model. They are set on for the NPU, as in 0.19,
   * and back to the model's own settings otherwise. The flags are global and read when an engine
   * is initialized.
   */
  @OptIn(ExperimentalApi::class)
  private fun setNpuFlags(npu: Boolean) {
    val value = if (npu) true else null
    ExperimentalFlags.useHwMaskingForNpu = value
    ExperimentalFlags.useHwCacheUpdateForNpu = value
    ExperimentalFlags.useHwPleForNpu = value
    ExperimentalFlags.enableNeonForNpuGreedySampling = value
  }

  private fun unload() {
    try {
      engine?.close()
    } catch (e: Exception) {
      Log.w(TAG, "Could not close the engine", e)
    }
    engine = null
  }

  private fun scheduleUnload() {
    if (engine == null || unloader.isShutdown || idleUnloadMs == ModelRetention.UNTIL_STOPPED) {
      return
    }
    unloadTask =
      unloader.schedule(
        {
          synchronized(generateLock) {
            Log.i(TAG, "Unloading the idle model")
            unload()
          }
        },
        idleUnloadMs,
        TimeUnit.MILLISECONDS,
      )
  }

  companion object {
    private const val TAG = "LiteRtLmLocalLlm"
    const val DEFAULT_IDLE_UNLOAD_MS = 2 * 60 * 1000L
  }
}
