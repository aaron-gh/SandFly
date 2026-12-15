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
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.StatFs
import android.os.SystemClock
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.AiUse
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.io.File
import java.io.IOException
import java.util.concurrent.CopyOnWriteArraySet
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicReference

/**
 * Owns the on-device model: its files, the download and import, and the running model. One
 * instance lives for the whole process, so a download carries on while the settings screen is
 * closed.
 */
class LocalModelManager private constructor(context: Context) {
  /** What the manager is doing now. */
  sealed interface State {
    data object Idle : State

    data class Downloading(val model: LocalModel, val bytes: Long, val bytesPerSecond: Long = 0) :
      State

    data object Importing : State

    data class Failed(val failure: ModelFiles.Failure) : State
  }

  private val appContext = context.applicationContext
  private val prefs = SharedPreferencesUtils.getSharedPreferences(appContext)
  private val main = Handler(Looper.getMainLooper())
  private val worker =
    Executors.newSingleThreadExecutor { Thread(it, "on-device-ai-model").apply { isDaemon = true } }
  private val listeners = CopyOnWriteArraySet<() -> Unit>()
  // How the download ends once the worker sees it: Idle when the user stopped it, Failed when
  // Android did. Null while it carries on.
  private val stopDownload = AtomicReference<State?>(null)
  // Closing a model waits for any answer in progress, so it happens on its own thread. Nothing that
  // runs on the main thread may take llmLock or wait for a model.
  private val closer =
    Executors.newSingleThreadExecutor { Thread(it, "on-device-ai-close").apply { isDaemon = true } }
  private val llmLock = Any()
  @Volatile private var llm: RemoteLocalLlm? = null
  private var llmKey: LlmKey? = null
  // The model chosen in On-device model for translation, while it is another one than the model
  // that answers other requests. It binds to the same process as [llm], which holds one model at a
  // time: a request for the other model unloads the loaded one first, so the two are never in
  // memory together. Guarded by llmLock.
  @Volatile private var translationLlm: RemoteLocalLlm? = null
  private var translationKey: LlmKey? = null
  // Whether the last model asked for was translation's own, so that [llm]'s model is most likely
  // unloaded.
  @Volatile private var translationLast = false

  val store = LocalModelStore(File(appContext.filesDir, "models"))

  init {
    OnDeviceAiSettings.keepLfm3WhereLfm25450mWasDeleted(prefs) { store.isInstalled(it) }
  }

  @Volatile
  var state: State = State.Idle
    private set

  fun addListener(listener: () -> Unit) {
    listeners.add(listener)
  }

  fun removeListener(listener: () -> Unit) {
    listeners.remove(listener)
  }

  /** The installed model that will answer, or null when none is installed. */
  fun activeModel(): LocalModel? = store.installed(preferredModel())

  /**
   * The installed model that answers requests for [use]: for translation, the model chosen in
   * On-device model for translation while it is installed. Null when [activeModel] is, except for
   * a model that only translates, which needs no model of On-device AI.
   */
  fun activeModel(use: AiUse): LocalModel? {
    if (use == AiUse.TRANSLATION) translationOnlyModel()?.let { return it }
    val active = activeModel() ?: return null
    return if (use == AiUse.TRANSLATION) translationModel() ?: active else active
  }

  /** The installed model chosen in On-device model for translation when it only translates. */
  fun translationOnlyModel(): LocalModel? = translationModel()?.takeIf { it.translationOnly }

  /**
   * The installed model chosen in On-device model for translation, or null for Same as On-device
   * AI.
   */
  fun translationModel(): LocalModel? =
    OnDeviceAiSettings.translationModel(prefs, totalRamBytes()) { store.isInstalled(it) }

  /**
   * The models that On-device model for translation offers: the downloaded models of On-device AI
   * while it answers requests, and the models that only translate, downloaded or not.
   */
  fun translationChoices(): List<LocalModel> =
    (if (answersRequests()) availableModels().filter { store.isInstalled(it) } else emptyList()) +
      if (OnDeviceAiSettings.ignoreMemoryLimits(prefs)) {
        LocalModel.translationOnlyChoices
      } else {
        OnDeviceAiSettings.translationOnlyModelsFor(totalRamBytes()) { store.isInstalled(it) }
      }

  /**
   * Uses [model] for translation, or the model of On-device AI when it is null, and lets the
   * previous model of translation go.
   */
  fun setTranslationModel(model: LocalModel?) {
    OnDeviceAiSettings.setTranslationModel(prefs, model)
    worker.execute { synchronized(llmLock) { releaseTranslationLlm() } }
  }

  /** The model the user chose, or the best one for this phone when they have not chosen. */
  fun preferredModel(): LocalModel =
    OnDeviceAiSettings.preferredModel(prefs, totalRamBytes()) { store.isInstalled(it) }

  /** The models to offer on this phone, or all of them when memory limits are ignored. */
  fun availableModels(): List<LocalModel> =
    if (OnDeviceAiSettings.ignoreMemoryLimits(prefs)) {
      LocalModel.choices + OnDeviceAiSettings.replacedInUse(totalRamBytes()) { store.isInstalled(it) }
    } else {
      OnDeviceAiSettings.modelsFor(totalRamBytes()) { store.isInstalled(it) }
    }

  fun isReady(): Boolean = activeModel() != null

  /**
   * Whether requests go to the model on the phone: on-device AI is chosen and its model is
   * installed. Otherwise they go to the cloud, also when the model was deleted after on-device AI
   * was turned on.
   */
  fun answersRequests(): Boolean = OnDeviceAiSettings.isOnDevice(prefs) && isReady()

  /**
   * Whether requests for [use] go to a model on the phone: as [answersRequests], and for
   * translation also whenever a model that only translates is chosen for it and installed, with or
   * without on-device AI.
   */
  fun answersRequests(use: AiUse): Boolean =
    (use == AiUse.TRANSLATION && translationOnlyModel() != null) || answersRequests()

  fun support(model: LocalModel): OnDeviceAiSettings.Support =
    OnDeviceAiSettings.support(model, totalRamBytes(), Build.SUPPORTED_ABIS.toList())

  private fun totalRamBytes(): Long {
    val memory = ActivityManager.MemoryInfo()
    (appContext.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager).getMemoryInfo(memory)
    return memory.totalMem
  }

  /**
   * The model that answers requests, created on first use. Call this from the worker thread, not
   * the main thread. A model that no longer matches the settings is retired in the background.
   */
  fun llm(): LocalLlm? = llm(AiUse.GENERAL)

  /**
   * The model that answers requests for [use], as [llm]: for translation, the model chosen for it.
   * Call this from the worker thread, not the main thread.
   */
  fun llm(use: AiUse): LocalLlm? {
    val model = activeModel(use) ?: return null
    // Null when only a model that only translates is installed.
    val active = activeModel()
    val key = keyOf(model)
    synchronized(llmLock) {
      if (model != active) {
        translationLast = true
        val current = translationLlm
        if (current == null || translationKey != key) {
          current?.let { retire(it) }
          translationLlm = RemoteLocalLlm(appContext, model, key.file, key.processor)
          translationKey = key
        }
        return translationLlm
      }
      translationLast = false
      // Translation uses the model of On-device AI again.
      if (use == AiUse.TRANSLATION) releaseTranslationLlm()
      val current = llm
      if (current == null || llmKey != key) {
        current?.let { retire(it) }
        llm = RemoteLocalLlm(appContext, model, key.file, key.processor)
        llmKey = key
      }
      return llm
    }
  }

  /** What a running model is made from; another key needs another model. */
  private data class LlmKey(
    val model: LocalModel,
    val processor: OnDeviceAiSettings.Processor,
    val file: File,
    val lastModified: Long,
  )

  private fun keyOf(model: LocalModel): LlmKey {
    // A model built for the NPU runs there; the others on the GPU when it is chosen.
    val processor =
      when {
        model.npuChip != null -> OnDeviceAiSettings.Processor.NPU
        OnDeviceAiSettings.processor(prefs) == OnDeviceAiSettings.Processor.GPU ->
          OnDeviceAiSettings.Processor.GPU
        else -> OnDeviceAiSettings.Processor.CPU
      }
    val file = store.file(model)
    return LlmKey(model, processor, file, file.lastModified())
  }

  /** The model that is loaded now, if any, without creating one. Never blocks. */
  fun currentLlm(): LocalLlm? = llm

  /** The model for [use] that is loaded now, if any, without creating one. Never blocks. */
  fun currentLlm(use: AiUse): LocalLlm? =
    if (use == AiUse.TRANSLATION) translationLlm ?: llm else llm

  /**
   * Whether the model that answers requests is most likely loaded: not after a request for the
   * model of translation, which loads in its place. Never blocks.
   */
  fun isModelLoaded(): Boolean = !translationLast && llm?.isLoaded == true

  /**
   * Loads the model that answers requests, when on-device AI answers them, so that the first
   * request does not wait for the load. Blocks until its process is bound, so call it off the main
   * thread.
   */
  fun preload() {
    if (!answersRequests()) return
    (llm() as? RemoteLocalLlm)?.preload()
  }

  /** Closes the running models and lets their process go. Call it off the main thread. */
  fun release() {
    releaseLlm()
  }

  /** Closes both running models: the one that answers requests and translation's own. */
  private fun releaseLlm() {
    synchronized(llmLock) {
      llm?.let { retire(it) }
      llm = null
      llmKey = null
      releaseTranslationLlm()
    }
  }

  // Call with llmLock held. The process keeps the model it loaded last, so translationLast stays.
  private fun releaseTranslationLlm() {
    translationLlm?.let { retire(it) }
    translationLlm = null
    translationKey = null
  }

  private fun retire(old: RemoteLocalLlm) {
    old.cancel()
    closer.execute { old.close() }
  }

  fun startDownload(model: LocalModel) {
    if (state is State.Downloading || state == State.Importing) return
    val needed = model.sizeBytes - store.partialBytes(model)
    store.file(model).parentFile?.mkdirs()
    val free = StatFs(store.file(model).parentFile!!.path).availableBytes
    if (free < needed + needed / 10) {
      setState(State.Failed(ModelFiles.Failure.LOW_SPACE))
      return
    }
    stopDownload.set(null)
    val resumedFrom = store.partialBytes(model)
    setState(State.Downloading(model, resumedFrom))
    ModelDownloadService.start(appContext)
    worker.execute { downloadNow(model, resumedFrom) }
  }

  private fun downloadNow(model: LocalModel, resumedFrom: Long) {
    // Anything that escapes would stop SandFly and leave the model downloading for good.
    try {
      var lastReportTime = SystemClock.elapsedRealtime()
      var lastReportBytes = resumedFrom
      var speed = 0L
      val result =
        ModelDownloader()
          .download(
            ModelServer.url(prefs, model.url),
            store.file(model),
            model.sizeBytes,
            model.sha256,
            onProgress = { bytes ->
              val now = SystemClock.elapsedRealtime()
              if (now - lastReportTime >= PROGRESS_INTERVAL_MS) {
                speed =
                  DownloadProgress.smoothedSpeed(
                    speed,
                    bytes - lastReportBytes,
                    now - lastReportTime,
                  )
                lastReportTime = now
                lastReportBytes = bytes
                setState(State.Downloading(model, bytes, speed))
              }
            },
            isCancelled = { stopDownload.get() != null },
          )
      // A model for the NPU also needs the NPU's library, fetched now so that it works offline.
      val runtimeFailed =
        result == ModelDownloader.Result.Done &&
          model.npuChip != null &&
          runCatching { NpuRuntime.ensure(appContext, model.npuChip) }.isFailure
      if (result == ModelDownloader.Result.Done) deleteReplaced(model)
      setState(if (runtimeFailed) State.Failed(ModelFiles.Failure.NETWORK) else stateAfter(result))
    } catch (e: Throwable) {
      LogUtils.e(TAG, "Downloading %s failed: %s", model, e)
      setState(State.Failed(ModelFiles.Failure.STORAGE))
    }
  }

  private fun stateAfter(result: ModelDownloader.Result): State =
    when (result) {
      ModelDownloader.Result.Done -> State.Idle
      ModelDownloader.Result.Cancelled -> stopDownload.get() ?: State.Idle
      is ModelDownloader.Result.Failed -> State.Failed(result.failure)
    }

  fun cancelDownload() {
    stopDownload.set(State.Idle)
  }

  /**
   * Stops the download because Android ended its time, unless the user already stopped it. The
   * part on the phone stays, so the next start carries on from there.
   */
  fun pauseDownload() {
    stopDownload.compareAndSet(null, State.Failed(ModelFiles.Failure.TIME_LIMIT))
  }

  fun delete(model: LocalModel) {
    worker.execute {
      if (activeModel() == model || translationModel() == model) releaseLlm()
      // Translation goes back to the model of On-device AI.
      if (OnDeviceAiSettings.isTranslationModel(prefs, model)) {
        OnDeviceAiSettings.setTranslationModel(prefs, null)
      }
      store.delete(model)
      // After the model closes, so that it doesn't write its caches again.
      closer.execute { LiteRtCaches.deleteUnused(appContext.cacheDir, store.installedModels()) }
      // With no model left there is nothing to answer, so go back to the cloud.
      if (!isReady()) OnDeviceAiSettings.setOnDevice(prefs, false)
      setState(State.Idle)
    }
  }

  /**
   * Deletes the downloaded models that [model] replaced, now that it is installed. Runs on the
   * worker thread.
   */
  private fun deleteReplaced(model: LocalModel) {
    val replaced =
      LocalModel.replacedModels(model).filter {
        store.isInstalled(it) || store.partialBytes(it) > 0
      }
    if (replaced.isEmpty()) return
    synchronized(llmLock) {
      if (llmKey?.model in replaced || translationKey?.model in replaced) releaseLlm()
    }
    replaced.forEach { store.delete(it) }
    closer.execute { LiteRtCaches.deleteUnused(appContext.cacheDir, store.installedModels()) }
  }

  /**
   * Sets the processor that models run on, and deletes the caches made for the previous one once the
   * running model closes.
   */
  fun setProcessor(processor: OnDeviceAiSettings.Processor) {
    val previous = OnDeviceAiSettings.processor(prefs)
    OnDeviceAiSettings.setProcessor(prefs, processor)
    if (processor == previous) return
    worker.execute {
      releaseLlm()
      closer.execute { LiteRtCaches.deleteAll(appContext.cacheDir) }
    }
  }

  /** Installs a model file the user picked, and tells [onDone] which model it was, or null. */
  fun importFrom(uri: Uri, onDone: (LocalModel?) -> Unit) {
    if (state is State.Downloading || state == State.Importing) {
      main.post { onDone(null) }
      return
    }
    setState(State.Importing)
    worker.execute {
      var model: LocalModel? = null
      try {
        model =
          try {
            store.importUnknown {
              appContext.contentResolver.openInputStream(uri) ?: throw IOException("Cannot open")
            }
          } catch (_: IOException) {
            null
          } catch (e: Exception) {
            // Another app's provider can throw anything, such as SecurityException.
            LogUtils.e(TAG, "Importing a model failed: %s", e)
            null
          }
        // The model is installed whether or not the models it replaced can be deleted.
        model?.let {
          try {
            deleteReplaced(it)
          } catch (e: Exception) {
            LogUtils.e(TAG, "Deleting replaced models failed: %s", e)
          }
        }
      } finally {
        // Also after an Error, so that the state doesn't stay at Importing.
        val imported = model
        setState(if (imported == null) State.Failed(ModelFiles.Failure.HASH_MISMATCH) else State.Idle)
        main.post { onDone(imported) }
      }
    }
  }

  private fun setState(newState: State) {
    state = newState
    main.post { listeners.forEach { it() } }
  }

  companion object {
    private const val TAG = "LocalModelManager"
    private const val PROGRESS_INTERVAL_MS = 500L

    @Volatile private var instance: LocalModelManager? = null

    fun get(context: Context): LocalModelManager =
      instance
        ?: synchronized(this) {
          instance ?: LocalModelManager(context).also { instance = it }
        }
  }
}
