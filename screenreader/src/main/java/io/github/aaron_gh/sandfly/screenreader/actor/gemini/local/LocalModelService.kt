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

import android.app.ActivityManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.Process
import android.os.RemoteException
import android.os.SystemClock
import android.util.Log
import io.github.aaron_gh.sandfly.screenreader.acceleration.Accelerators
import io.github.aaron_gh.sandfly.screenreader.report.ProblemReportSender
import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

/**
 * Runs the on-device model in its own process, `:ondeviceai`. A model takes gigabytes of memory,
 * and when the phone runs out, Android stops the process that holds it. In Backtalk's process that
 * stopped the screen reader. Here it only stops the model, and Backtalk says what happened.
 *
 * Backtalk talks to it through [RemoteLocalLlm], with the messages in the companion object. Before
 * loading a model, it checks that the phone has enough free memory for it.
 */
class LocalModelService : Service() {
  private data class Config(
    val path: String,
    val lastModified: Long,
    val processor: OnDeviceAiSettings.Processor,
    val maxTokens: Int?,
    val noThinking: Boolean,
    val textOnly: Boolean,
    val sampler: LocalModel.Sampler?,
  )

  private lateinit var ipcThread: HandlerThread
  private lateinit var messenger: Messenger
  // The requests that came through this instance. The model and its thread are in the companion.
  private val requests = RequestCancellation()

  override fun onCreate() {
    super.onCreate()
    instances.incrementAndGet()
    // So that a problem report includes this process's log, where the model's errors are.
    ProblemReportSender.rememberProcess(this, "ondeviceai")
    ipcThread = HandlerThread("on-device-ai-ipc").apply { start() }
    messenger =
      Messenger(
        Handler(ipcThread.looper) {
          handle(it)
          true
        }
      )
  }

  override fun onBind(intent: Intent): IBinder = messenger.binder

  override fun onDestroy() {
    val id = requests.runningId
    if (id != 0 && requests.cancel(id)) {
      llm?.cancel()
      watchStop(id)
    }
    instances.decrementAndGet()
    worker.execute {
      // A new instance may already be using the model. Then it unloads when idle.
      if (instances.get() == 0) {
        llm?.close()
        llm = null
        llmConfig = null
      }
    }
    ipcThread.quitSafely()
    super.onDestroy()
  }

  private fun handle(message: Message) {
    when (message.what) {
      MSG_GENERATE -> {
        val id = message.arg1
        val data = Bundle(message.data)
        val replyTo = message.replyTo
        // A model that doesn't stop a cancelled answer keeps the worker. The request would wait
        // behind it, and a second copy of the model would not fit beside it.
        if (isStillStopping()) {
          Log.w(TAG, "Request $id refused: the model is still stopping a cancelled answer")
          send(replyTo, Message.obtain(null, MSG_BUSY).apply { arg1 = id })
          return
        }
        // Said at once, so that a request that waits for a load, even behind another request or a
        // preload, is heard as loading.
        if (llm?.isLoaded != true) sendStage(replyTo, id, ModelStage.LOADING)
        worker.execute { generate(id, data, replyTo) }
      }
      MSG_CANCEL -> {
        if (requests.cancel(message.arg1)) {
          llm?.cancel()
          watchStop(message.arg1)
        }
      }
      MSG_LOAD -> {
        val data = Bundle(message.data)
        worker.execute { preload(data) }
      }
    }
  }

  /** Loads the model for [data]'s settings ahead of the first request. */
  private fun preload(data: Bundle) {
    // Anything that escapes would stop the worker thread and this process.
    try {
      checkMemory = data.getBoolean(KEY_CHECK_MEMORY, true)
      llmFor(data).preload()
      Log.i(TAG, "Loaded the model ahead of the first request")
    } catch (e: Throwable) {
      Log.w(TAG, "Could not load the model ahead: $e")
    }
  }

  private fun generate(id: Int, data: Bundle, replyTo: Messenger) {
    val current = Run(id)
    val reply =
      try {
        if (!requests.start(id)) throw LocalLlmCancelledException()
        run = current
        checkMemory = data.getBoolean(KEY_CHECK_MEMORY, true)
        val jpeg = data.getString(KEY_IMAGE_PATH)?.let { File(it).readBytes() }
        if (requests.isCancelled(id)) throw LocalLlmCancelledException()
        // Replacing the model can take a while, and a cancel meanwhile reaches no model.
        val model = llmFor(data)
        if (requests.isCancelled(id)) throw LocalLlmCancelledException()
        val answer =
          model.generate(
            data.getString(KEY_PROMPT).orEmpty(),
            jpeg,
            isCancelled = { requests.isCancelled(id) },
            onLoading = { sendStage(replyTo, id, ModelStage.LOADING) },
            onLoaded = {
              current.processing = true
              sendStage(replyTo, id, ModelStage.PROCESSING)
            },
          )
        if (requests.isCancelled(id)) throw LocalLlmCancelledException()
        Message.obtain(null, MSG_ANSWER).apply { this.data.putString(KEY_TEXT, answer) }
      } catch (_: LocalLlmCancelledException) {
        Message.obtain(null, MSG_CANCELLED)
      } catch (_: LocalLlmMemoryException) {
        Message.obtain(null, MSG_LOW_MEMORY)
      } catch (e: Exception) {
        Message.obtain(null, MSG_FAILED).apply {
          this.data.putString(KEY_TEXT, e.message ?: e.toString())
        }
      } finally {
        if (run === current) run = null
        requests.finish()
      }
    reply.arg1 = id
    send(replyTo, reply)
  }

  private fun send(replyTo: Messenger, reply: Message) {
    try {
      replyTo.send(reply)
    } catch (e: RemoteException) {
      Log.w(TAG, "Backtalk is gone", e)
    }
  }

  /** Tells Backtalk what the model does for request [id]. */
  private fun sendStage(replyTo: Messenger, id: Int, stage: ModelStage) {
    val message =
      Message.obtain(null, MSG_STAGE).apply {
        arg1 = id
        arg2 = stage.ordinal
      }
    try {
      replyTo.send(message)
    } catch (e: RemoteException) {
      Log.w(TAG, "Backtalk is gone", e)
    }
  }

  /** The model for [data]'s settings, replacing the loaded one when they changed. */
  private fun llmFor(data: Bundle): LiteRtLmLocalLlm {
    val file = File(data.getString(KEY_MODEL_PATH).orEmpty())
    val maxTokens = data.getInt(KEY_MAX_TOKENS, NO_MAX_TOKENS).takeIf { it != NO_MAX_TOKENS }
    val processor =
      OnDeviceAiSettings.Processor.entries.firstOrNull { it.id == data.getString(KEY_PROCESSOR) }
        ?: OnDeviceAiSettings.Processor.CPU
    val noThinking = data.getBoolean(KEY_NO_THINKING, false)
    val textOnly = data.getBoolean(KEY_TEXT_ONLY, false)
    val sampler =
      if (data.containsKey(KEY_TOP_K)) {
        LocalModel.Sampler(
          data.getInt(KEY_TOP_K),
          data.getDouble(KEY_TOP_P),
          data.getDouble(KEY_TEMPERATURE),
        )
      } else {
        null
      }
    val config =
      Config(file.path, file.lastModified(), processor, maxTokens, noThinking, textOnly, sampler)
    val idleUnloadMs = data.getLong(KEY_IDLE_UNLOAD_MS, LiteRtLmLocalLlm.DEFAULT_IDLE_UNLOAD_MS)
    llm?.let {
      if (config == llmConfig) {
        it.idleUnloadMs = idleUnloadMs
        return it
      }
      // Forget it before closing it, so that a cancel meanwhile does not go to it.
      llm = null
      llmConfig = null
      it.close()
    }
    val appContext = applicationContext
    return LiteRtLmLocalLlm(
        appContext,
        file,
        config.processor,
        // Downloaded the first time the NPU is used.
        if (processor == OnDeviceAiSettings.Processor.NPU) {
          val chip = Accelerators.npuChip ?: throw LocalLlmException("No NPU on this phone")
          NpuRuntime.ensure(appContext, chip).also { NpuRuntime.load(it, chip) }.path
        } else {
          null
        },
        maxTokens,
        noThinking,
        textOnly,
        sampler,
        idleUnloadMs,
        beforeLoad = { if (checkMemory) checkFreeMemory(appContext, file.length()) },
      )
      .also {
        llm = it
        llmConfig = config
      }
  }

  companion object {
    private const val TAG = "LocalModelService"
    private const val MIB = 1024L * 1024L

    // One thread and one model for the whole process, not for each instance of the service. When
    // Backtalk unbinds while a model loads, the load goes on, and the next bind makes a new
    // instance. Its requests then wait for that load, instead of loading a second model beside it.
    private val worker =
      Executors.newSingleThreadExecutor { Thread(it, "on-device-ai").apply { isDaemon = true } }
    // Only the worker thread changes these.
    @Volatile private var llm: LiteRtLmLocalLlm? = null
    private var llmConfig: Config? = null
    @Volatile private var checkMemory = true
    // How many instances of the service exist, so that the model closes only when none is left.
    private val instances = AtomicInteger(0)

    /** How long a cancelled answer may take to stop before requests are refused. */
    private const val STILL_STOPPING_MS = 2_000L

    /**
     * How long a cancelled answer may take to stop before this process ends, to free the model's
     * memory and the worker. The model can't always stop while it reads the image and prompt.
     */
    private const val STOP_LIMIT_MS = 20_000L

    /** A request the worker is on. Requests of every instance of the service count. */
    private class Run(val id: Int) {
      // Whether the model is loaded and working on the prompt.
      @Volatile var processing = false
      // When it was cancelled while the model worked on it, or 0.
      @Volatile var cancelledAt = 0L
    }

    @Volatile private var run: Run? = null
    private val watchdog = Handler(Looper.getMainLooper())

    /** Whether the worker is on an answer that was cancelled a while ago and hasn't stopped. */
    private fun isStillStopping(): Boolean {
      val cancelledAt = run?.cancelledAt ?: 0L
      return cancelledAt != 0L && SystemClock.elapsedRealtime() - cancelledAt >= STILL_STOPPING_MS
    }

    /**
     * Ends this process when the answer to [cancelledId], or one before it, is still running
     * [STOP_LIMIT_MS] after this cancel. A model that is loading stops when the load ends, so only
     * an answer in progress is watched.
     */
    private fun watchStop(cancelledId: Int) {
      val current = run ?: return
      if (current.id > cancelledId || !current.processing || current.cancelledAt != 0L) return
      current.cancelledAt = SystemClock.elapsedRealtime()
      watchdog.postDelayed(
        {
          if (run === current) {
            Log.e(TAG, "The model did not stop a cancelled answer; ending the process")
            Process.killProcess(Process.myPid())
          }
        },
        STOP_LIMIT_MS,
      )
    }

    private fun checkFreeMemory(context: Context, modelBytes: Long) {
      val memory = ActivityManager.MemoryInfo()
      context.getSystemService(ActivityManager::class.java).getMemoryInfo(memory)
      Log.i(TAG, "${memory.availMem / MIB} MB free for a ${modelBytes / MIB} MB model")
      if (!OnDeviceAiSettings.hasFreeMemoryFor(modelBytes, memory.availMem, memory.lowMemory)) {
        throw LocalLlmMemoryException("Not enough free memory")
      }
    }

    /** Backtalk asks for an answer. arg1 is the request ID, replyTo gets the answer. */
    const val MSG_GENERATE = 1

    /** Backtalk cancels the request whose ID is in arg1, and any before it. */
    const val MSG_CANCEL = 2

    /** Backtalk asks to load the model now, with the same data as [MSG_GENERATE] but no prompt. */
    const val MSG_LOAD = 7

    /** The answer, in [KEY_TEXT]. */
    const val MSG_ANSWER = 3

    const val MSG_CANCELLED = 4

    /** There was not enough free memory to load the model. */
    const val MSG_LOW_MEMORY = 5

    /** Any other failure, described in [KEY_TEXT]. */
    const val MSG_FAILED = 6

    /**
     * What the model does for the request in arg1, before the answer: the ordinal of a [ModelStage]
     * in arg2.
     */
    const val MSG_STAGE = 8

    /** The model is still stopping a cancelled answer, so the request in arg1 was refused. */
    const val MSG_BUSY = 9

    const val KEY_MODEL_PATH = "model_path"
    const val KEY_IDLE_UNLOAD_MS = "idle_unload_ms"
    const val KEY_PROCESSOR = "processor"
    const val KEY_MAX_TOKENS = "max_tokens"

    /** True to turn off the thinking of a model that thinks before it answers by default. */
    const val KEY_NO_THINKING = "no_thinking"

    /** True for a model that reads only text, which loads with no image encoder. */
    const val KEY_TEXT_ONLY = "text_only"

    /** The sampling of [LocalModel.sampler], absent for LiteRT-LM's default. */
    const val KEY_TOP_K = "top_k"
    const val KEY_TOP_P = "top_p"
    const val KEY_TEMPERATURE = "temperature"
    const val KEY_PROMPT = "prompt"

    /** False to load without checking for free memory, to test running out. */
    const val KEY_CHECK_MEMORY = "check_memory"

    /** A JPEG file to look at. Images go through a file because a message can only hold 1 MB. */
    const val KEY_IMAGE_PATH = "image_path"
    const val KEY_TEXT = "text"
    const val NO_MAX_TOKENS = -1
  }
}

/**
 * Which requests are cancelled, and which one is running, for one instance of
 * [LocalModelService]. Request IDs only grow, and a cancel covers its request and any before it.
 * Safe to use from any thread.
 */
internal class RequestCancellation {
  private val cancelledUpTo = AtomicInteger(0)

  /** The request the model is working on, or 0. */
  @Volatile
  var runningId = 0
    private set

  /**
   * Cancels [id] and any request before it. Returns true when one of them is running, so the model
   * should stop. Otherwise the request stops when it checks [isCancelled].
   */
  fun cancel(id: Int): Boolean {
    cancelledUpTo.accumulateAndGet(id, ::maxOf)
    val running = runningId
    return running != 0 && running <= id
  }

  fun isCancelled(id: Int): Boolean = id <= cancelledUpTo.get()

  /**
   * Marks [id] as running, and returns false when it is already cancelled. Checks after marking it,
   * so a cancel at the same time either sees it running or is seen here.
   */
  fun start(id: Int): Boolean {
    runningId = id
    if (isCancelled(id)) {
      runningId = 0
      return false
    }
    return true
  }

  fun finish() {
    runningId = 0
  }
}
