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

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.os.StatFs
import android.os.SystemClock
import androidx.core.content.edit
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.DownloadProgress
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.ModelDownloader
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.ModelFiles
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.ModelServer
import io.github.aaron_gh.sandfly.screenreader.utils.FileReplace
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import java.io.File
import java.util.concurrent.CopyOnWriteArraySet
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

private const val HUGGING_FACE = "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/"
private const val FUTO = "https://voiceinput.futo.org/VoiceInput/"
/** CrispASR's GGUF files of GigaAM v3, at a fixed revision so that the hashes stay valid. */
private const val GIGAAM =
  "https://huggingface.co/cstr/gigaam-v3-GGUF/resolve/5df03d88f87f66ab6afc17c615370d20cda93669/"
/** CrispASR's GGUF files of GigaAM v4, at a fixed revision so that the hashes stay valid. */
private const val GIGAAM_V4 =
  "https://huggingface.co/cstr/gigaam-v4-GGUF/resolve/e871032515f71694ac45ee2cc9e1790ec58a718f/"
/** The sherpa-onnx files of Parakeet TDT 0.6B v3, at a fixed revision so the hashes stay valid. */
private const val PARAKEET =
  "https://huggingface.co/csukuangfj/sherpa-onnx-nemo-parakeet-tdt-0.6b-v3-int8/resolve/" +
    "ed5d745623472f97cfc2e6c2916ee248798fc5a8/"

/**
 * The speech recognition models that Dictate can use on the phone, Whisper's, GigaAM's and
 * Parakeet's: which are downloaded, the one of each in use, and the download in progress. One
 * instance lives for the whole process, so a download carries on while Dictation settings are
 * closed.
 */
class WhisperModels private constructor(context: Context) {
  /** What runs a model. */
  enum class Engine(val directory: String) {
    /** whisper.cpp. */
    WHISPER("whisper"),
    /** GigaAM v3 or v4 on ggml, used for Russian only. */
    GIGAAM("gigaam"),
    /** Parakeet TDT v3 on sherpa-onnx, for 25 European languages, which it tells apart itself. */
    PARAKEET("parakeet"),
  }

  /** A file of a model that has more than one. */
  data class Part(val fileName: String, val sizeBytes: Long, val sha256: String)

  /**
   * A model: Whisper's in whisper.cpp's format, OpenAI's from Hugging Face, which know 99
   * languages, and FUTO's, fine-tuned to encode only the spoken audio rather than 30 seconds
   * ([shortContext]), which is much faster for short dictation, where the English ones know only
   * English; and GigaAM v4 and v3 for Russian, the end-to-end RNN-T versions, which add punctuation
   * and capital letters, where v4 also knows English words; and Parakeet TDT 0.6B v3, 8-bit, for 25 European languages with punctuation
   * and capital letters, whose main file is its encoder, with [extraFiles] beside it.
   */
  enum class Model(
    val id: String,
    val label: String,
    val fileName: String,
    val sizeBytes: Long,
    val sha256: String,
    private val source: String = HUGGING_FACE,
    val shortContext: Boolean = false,
    val engine: Engine = Engine.WHISPER,
    val extraFiles: List<Part> = emptyList(),
  ) {
    TINY(
      "tiny",
      "Whisper Tiny",
      "ggml-tiny-q5_1.bin",
      32_152_673,
      "818710568da3ca15689e31a743197b520007872ff9576237bda97bd1b469c3d7",
    ),
    BASE(
      "base",
      "Whisper Base",
      "ggml-base-q5_1.bin",
      59_707_625,
      "422f1ae452ade6f30a004d7e5c6a43195e4433bc370bf23fac9cc591f01a8898",
    ),
    SMALL(
      "small",
      "Whisper Small",
      "ggml-small-q5_1.bin",
      190_085_487,
      "ae85e4a935d7a567bd102fe55afc16bb595bdb618e11b2fc7591bc08120411bb",
    ),
    LARGE_TURBO(
      "large-v3-turbo",
      "Whisper Large v3 Turbo",
      "ggml-large-v3-turbo-q5_0.bin",
      574_041_195,
      "394221709cd5ad1f40c46e6031ca61bce88931e6e088c188294c6d5a55ffa7e2",
    ),
    FUTO_TINY_EN(
      "futo-tiny-en",
      "FUTO Tiny (English)",
      "tiny_en_acft_q8_0.bin",
      43_550_795,
      "4b5480aa1b14a7efc5b578ef176510970a898049671c3cd237285b3e3f6bfbfc",
      FUTO,
      shortContext = true,
    ),
    FUTO_BASE_EN(
      "futo-base-en",
      "FUTO Base (English)",
      "base_en_acft_q8_0.bin",
      81_781_811,
      "e9b4b7b81b8a28769e8aa9962aa39bb9f21b622cf6a63982e93f065ed5caf1c8",
      FUTO,
      shortContext = true,
    ),
    FUTO_SMALL_EN(
      "futo-small-en",
      "FUTO Small (English)",
      "small_en_acft_q8_0.bin",
      264_477_561,
      "58fbe949992dafed917590d58bc12ca577b08b9957f0b3e0d7ee71b64bed3aa8",
      FUTO,
      shortContext = true,
    ),
    FUTO_TINY(
      "futo-tiny",
      "FUTO Tiny",
      "tiny_acft_q8_0.bin",
      43_537_450,
      "07aa4d514144deacf5ffec5cacb36c93dee272fda9e64ac33a801f8cd5cbd953",
      FUTO,
      shortContext = true,
    ),
    FUTO_BASE(
      "futo-base",
      "FUTO Base",
      "base_acft_q8_0.bin",
      81_768_602,
      "e44f352c9aa2c3609dece20c733c4ad4a75c28cd9ab07d005383df55fa96efc4",
      FUTO,
      shortContext = true,
    ),
    FUTO_SMALL(
      "futo-small",
      "FUTO Small",
      "small_acft_q8_0.bin",
      264_464_624,
      "15ef255465a6dc582ecf1ec651a4618c7ee2c18c05570bbe46493d248d465ac4",
      FUTO,
      shortContext = true,
    ),
    GIGAAM_V4_Q8(
      "gigaam-v4-e2e-rnnt-q8",
      "GigaAM v4 (8-bit)",
      "gigaam-v4-e2e-rnnt-q8_0.gguf",
      263_234_720,
      "9347ba5afa046e1080f8bed334ac11a5bc1283bfcba81fe4b3cfe79cff59623a",
      GIGAAM_V4,
      engine = Engine.GIGAAM,
    ),
    GIGAAM_Q8(
      "gigaam-v3-e2e-rnnt-q8",
      "GigaAM v3 (8-bit)",
      "gigaam-v3-e2e-rnnt-q8_0.gguf",
      248_765_312,
      "3aa25ce8a3e8ea9ebc66fc1f1a650a8d515f85c1846c76aaba1af84c1ded56b0",
      GIGAAM,
      engine = Engine.GIGAAM,
    ),
    GIGAAM_Q4(
      "gigaam-v3-e2e-rnnt-q4",
      "GigaAM v3 (4-bit)",
      "gigaam-v3-e2e-rnnt-q4_k.gguf",
      154_393_472,
      "d7ce1f45afa7b6abf3462310c06d1ace1b017cb0c26e99a9cc9099c9b8e45d6d",
      GIGAAM,
      engine = Engine.GIGAAM,
    ),
    PARAKEET_V3(
      "parakeet-tdt-0.6b-v3-int8",
      "Parakeet TDT 0.6B v3 (8-bit)",
      PARAKEET_ENCODER,
      652_282_294,
      "1afbe69c1ffdabee94755f42e4daf1d93549131a3da11356bda84fcef0f2c479",
      PARAKEET,
      engine = Engine.PARAKEET,
      extraFiles =
        listOf(
          Part(
            PARAKEET_TOKENS,
            93_939,
            "d58544679ea4bc6ac563d1f545eb7d474bd6cfa467f0a6e2c1dc1c7d37e3c35d",
          ),
          Part(
            PARAKEET_DECODER,
            11_845_274,
            "0222a86147299d4dee90edf95b6d13827edb42ad8b7c9cf0b2582f030937c0b5",
          ),
          Part(
            PARAKEET_JOINER,
            6_355_277,
            "cbd02f3696e9944970111fb439d9c3fd365a80374565f13f2b9c7007d253fc98",
          ),
        ),
    );

    val url: String
      get() = source + fileName

    /** The URL of [part] of this model. */
    fun url(part: Part): String = source + part.fileName

    /** All of the model's files, its main file last, in the order they are downloaded. */
    val parts: List<Part>
      get() = extraFiles + Part(fileName, sizeBytes, sha256)

    /** The size of all of the model's files. */
    val totalBytes: Long
      get() = sizeBytes + extraFiles.sumOf { it.sizeBytes }

    companion object {
      fun of(id: String?): Model? = entries.firstOrNull { it.id == id }
    }
  }

  sealed interface State {
    data object Idle : State

    data class Downloading(val model: Model, val bytes: Long) : State

    data class Failed(val model: Model, val failure: ModelFiles.Failure) : State
  }

  private val appContext = context.applicationContext
  private val prefs = SharedPreferencesUtils.getSharedPreferences(context.applicationContext)
  private val filesDir = context.applicationContext.filesDir
  private val directory = File(filesDir, Engine.WHISPER.directory)
  private val main = Handler(Looper.getMainLooper())
  private val worker =
    Executors.newSingleThreadExecutor { Thread(it, "whisper-model").apply { isDaemon = true } }
  private val listeners = CopyOnWriteArraySet<() -> Unit>()
  private val cancelled = AtomicBoolean(false)

  @Volatile
  var state: State = State.Idle
    private set

  fun addListener(listener: () -> Unit) {
    listeners.add(listener)
  }

  fun removeListener(listener: () -> Unit) {
    listeners.remove(listener)
  }

  /**
   * The folder of [model]'s files: its engine's, or a folder of its own in it for a model of more
   * than one file, whose names are not its own.
   */
  private fun folder(model: Model): File {
    val engine = File(filesDir, model.engine.directory)
    return if (model.extraFiles.isEmpty()) engine else File(engine, model.id)
  }

  fun file(model: Model) = File(folder(model), model.fileName)

  /** The file of [part] of [model]. */
  fun file(model: Model, part: Part) = File(folder(model), part.fileName)

  /** All of [model]'s files. */
  fun files(model: Model): List<File> = model.parts.map { file(model, it) }

  fun isInstalled(model: Model) = files(model).all { it.isFile }

  /**
   * The listed Whisper model Dictate uses: the chosen one if it is downloaded, else the first
   * downloaded one. Null while the user's own model file is in use; see [activeWhisper].
   */
  fun activeModel(): Model? {
    if (!WhisperEngines.isAvailable()) return null
    val chosenId = chosenId()
    if (chosenId == CUSTOM_ID && hasCustom()) return null
    return active(Engine.WHISPER, chosenId)
  }

  /**
   * The listed GigaAM model Dictate uses for Russian: the chosen one if downloaded, else the first.
   * Null while the user's own GigaAM model file is in use; see [activeGigaamFile].
   */
  fun activeGigaam(): Model? {
    if (!WhisperEngines.isAvailable()) return null
    val chosenId = prefs.getString(DictationSettings.PREF_GIGAAM_MODEL, null)
    if (chosenId == CUSTOM_ID && hasCustom(Engine.GIGAAM)) return null
    return active(Engine.GIGAAM, chosenId)
  }

  /**
   * The GigaAM model file Dictate uses for Russian: a listed model, or the user's own file, or null
   * for none.
   */
  fun activeGigaamFile(): File? {
    if (!WhisperEngines.isAvailable()) return null
    activeGigaam()?.let {
      return file(it)
    }
    return if (hasCustom(Engine.GIGAAM)) customFile(Engine.GIGAAM) else null
  }

  /**
   * The Parakeet model Dictate uses: the chosen one if downloaded, else the first. None on a phone
   * that can't run Parakeet; see [ParakeetSupport].
   */
  fun activeParakeet(): Model? {
    if (!ParakeetSupport.isSupported(appContext)) return null
    return active(Engine.PARAKEET, prefs.getString(DictationSettings.PREF_PARAKEET_MODEL, null))
  }

  /** The files of a Parakeet model. */
  data class ParakeetFiles(val encoder: File, val decoder: File, val joiner: File, val tokens: File)

  fun parakeetFiles(model: Model): ParakeetFiles {
    val folder = folder(model)
    return ParakeetFiles(
      File(folder, PARAKEET_ENCODER),
      File(folder, PARAKEET_DECODER),
      File(folder, PARAKEET_JOINER),
      File(folder, PARAKEET_TOKENS),
    )
  }

  private fun active(engine: Engine, chosenId: String?): Model? {
    val chosen = Model.of(chosenId)?.takeIf { it.engine == engine && isInstalled(it) }
    return chosen ?: Model.entries.firstOrNull { it.engine == engine && isInstalled(it) }
  }

  /** Whether Dictate uses [model]. */
  fun isActive(model: Model): Boolean =
    model ==
      when (model.engine) {
        Engine.WHISPER -> activeModel()
        Engine.GIGAAM -> activeGigaam()
        Engine.PARAKEET -> activeParakeet()
      }

  /** The ID of the chosen Whisper model, or of the user's own model file. */
  @androidx.annotation.VisibleForTesting
  internal fun chosenId(): String? = prefs.getString(DictationSettings.PREF_WHISPER_MODEL, null)

  /** The setting that holds the chosen model of [engine]. */
  private fun choiceKey(engine: Engine) =
    when (engine) {
      Engine.WHISPER -> DictationSettings.PREF_WHISPER_MODEL
      Engine.GIGAAM -> DictationSettings.PREF_GIGAAM_MODEL
      Engine.PARAKEET -> DictationSettings.PREF_PARAKEET_MODEL
    }

  /** A model file that Dictate can use, and whether it encodes only the spoken audio. */
  data class Active(val file: File, val shortContext: Boolean)

  /** The model file Dictate uses: a listed model, or the user's own file, or null for none. */
  fun activeWhisper(): Active? {
    if (!WhisperEngines.isAvailable()) return null
    activeModel()?.let {
      return Active(file(it), it.shortContext)
    }
    return if (hasCustom()) Active(customFile(), shortContext = false) else null
  }

  /**
   * The user's own model file of [engine]: Whisper's in whisper.cpp's format, or GigaAM's in the
   * GGUF format of CrispASR. Parakeet has none.
   */
  fun customFile(engine: Engine = Engine.WHISPER) =
    if (engine == Engine.GIGAAM) File(File(filesDir, Engine.GIGAAM.directory), CUSTOM_GIGAAM_FILE)
    else File(directory, CUSTOM_FILE)

  fun hasCustom(engine: Engine = Engine.WHISPER) = customFile(engine).isFile

  /** The setting that holds the name of the user's own model file of [engine]. */
  private fun customNameKey(engine: Engine) =
    if (engine == Engine.GIGAAM) PREF_CUSTOM_GIGAAM_NAME else PREF_CUSTOM_NAME

  /** The name of the user's own model file of [engine] as they chose it, or null for none. */
  fun customName(engine: Engine = Engine.WHISPER): String? =
    if (hasCustom(engine)) prefs.getString(customNameKey(engine), null) ?: customFile(engine).name
    else null

  fun isCustomActive(engine: Engine = Engine.WHISPER) =
    hasCustom(engine) && (if (engine == Engine.GIGAAM) activeGigaam() else activeModel()) == null

  fun useCustom(engine: Engine = Engine.WHISPER) {
    prefs.edit { putString(choiceKey(engine), CUSTOM_ID) }
    notifyListeners()
  }

  /** Why the user's model file couldn't be added. */
  enum class ImportFailure {
    NOT_A_MODEL,
    LOW_SPACE,
    STORAGE,
  }

  /**
   * Copies the model file of [engine] at [uri], named [name], into SandFly and uses it, and calls
   * [onDone] on the main thread with null, or why it failed. A file that doesn't start as the
   * models of [engine] do is refused, and so is one larger than [MAX_CUSTOM_BYTES]. A GigaAM file
   * is also refused when GigaAM can't load it.
   */
  fun importCustom(
    context: Context,
    uri: Uri,
    name: String,
    size: Long,
    engine: Engine = Engine.WHISPER,
    onDone: (ImportFailure?) -> Unit,
  ) {
    val resolver = context.applicationContext.contentResolver
    worker.execute {
      val failure = copyCustom(resolver, uri, size, engine)
      if (failure == null) {
        prefs.edit {
          putString(customNameKey(engine), name)
          putString(choiceKey(engine), CUSTOM_ID)
        }
      }
      main.post { onDone(failure) }
      notifyListeners()
    }
  }

  @androidx.annotation.VisibleForTesting
  internal fun copyCustom(
    resolver: android.content.ContentResolver,
    uri: Uri,
    size: Long,
    engine: Engine = Engine.WHISPER,
  ): ImportFailure? {
    val target = customFile(engine)
    val folder = target.parentFile!!
    folder.mkdirs()
    if (size > MAX_CUSTOM_BYTES) return ImportFailure.NOT_A_MODEL
    if (size > 0 && StatFs(folder.path).availableBytes < size + size / 10) {
      return ImportFailure.LOW_SPACE
    }
    val expected = if (engine == Engine.GIGAAM) GGUF_MAGIC else GGML_MAGIC
    val part = File(folder, "${target.name}.part")
    try {
      val input = resolver.openInputStream(uri) ?: return ImportFailure.STORAGE
      input.use { stream ->
        val magic = ByteArray(expected.size)
        if (stream.readNBytesCompat(magic) != magic.size || !magic.contentEquals(expected)) {
          return ImportFailure.NOT_A_MODEL
        }
        part.outputStream().use { out ->
          out.write(magic)
          val buffer = ByteArray(1 shl 16)
          var total = magic.size.toLong()
          while (true) {
            val read = stream.read(buffer)
            if (read < 0) break
            total += read
            if (total > MAX_CUSTOM_BYTES) return ImportFailure.NOT_A_MODEL
            out.write(buffer, 0, read)
          }
        }
      }
      // Loaded once here, so that a file of another GigaAM version is refused now rather than when
      // dictating. Unknown, such as without the native library, counts as loadable.
      if (engine == Engine.GIGAAM && WhisperEngines.loadsGigaam(part) == false) {
        return ImportFailure.NOT_A_MODEL
      }
      // A GigaAM model kept loaded maps the file it replaces.
      WhisperEngines.releaseKept(target)
      if (!FileReplace.replace(part, target)) return ImportFailure.STORAGE
      return null
    } catch (e: java.io.IOException) {
      return ImportFailure.STORAGE
    } catch (e: SecurityException) {
      return ImportFailure.STORAGE
    } finally {
      part.delete()
    }
  }

  private fun java.io.InputStream.readNBytesCompat(buffer: ByteArray): Int {
    var read = 0
    while (read < buffer.size) {
      val count = read(buffer, read, buffer.size - read)
      if (count < 0) break
      read += count
    }
    return read
  }

  fun deleteCustom(engine: Engine = Engine.WHISPER) {
    worker.execute {
      // A GigaAM model kept loaded maps its file, whose space is freed only once it is closed.
      WhisperEngines.releaseKept(customFile(engine))
      customFile(engine).delete()
      prefs.edit { remove(customNameKey(engine)) }
      setState(State.Idle)
    }
  }

  fun setActive(model: Model) {
    prefs.edit { putString(choiceKey(model.engine), model.id) }
    notifyListeners()
  }

  fun startDownload(model: Model) {
    if (state is State.Downloading) return
    val folder = file(model).parentFile!!
    folder.mkdirs()
    val needed = bytesToDownload(model)
    if (StatFs(folder.path).availableBytes < needed + needed / 10) {
      setState(State.Failed(model, ModelFiles.Failure.LOW_SPACE))
      return
    }
    cancelled.set(false)
    setState(State.Downloading(model, model.totalBytes - needed))
    worker.execute {
      var lastReport = SystemClock.elapsedRealtime()
      var result: ModelDownloader.Result = ModelDownloader.Result.Done
      // The files downloaded before the one in progress.
      var before = 0L
      for (part in model.parts) {
        val target = file(model, part)
        if (!target.isFile) {
          val done = before
          result =
            ModelDownloader()
              .download(
                ModelServer.url(prefs, model.url(part)),
                target,
                part.sizeBytes,
                part.sha256,
                onProgress = { bytes ->
                  val now = SystemClock.elapsedRealtime()
                  if (now - lastReport >= PROGRESS_INTERVAL_MS) {
                    lastReport = now
                    setState(State.Downloading(model, done + bytes))
                  }
                },
                isCancelled = { cancelled.get() },
              )
          if (result != ModelDownloader.Result.Done) break
        }
        before += part.sizeBytes
      }
      if (result == ModelDownloader.Result.Done) chooseDownloaded(model)
      // A cancelled model leaves none of its files, as when it is deleted.
      if (result == ModelDownloader.Result.Cancelled) deleteFiles(model)
      setState(
        when (result) {
          is ModelDownloader.Result.Failed -> State.Failed(model, result.failure)
          else -> State.Idle
        }
      )
    }
  }

  /**
   * A downloaded model is used unless another chosen one of its engine is downloaded, or the user's
   * own model file of its engine is chosen.
   */
  @androidx.annotation.VisibleForTesting
  internal fun chooseDownloaded(model: Model) {
    val key = choiceKey(model.engine)
    val chosenId = prefs.getString(key, null)
    if (model.engine != Engine.PARAKEET && chosenId == CUSTOM_ID && hasCustom(model.engine)) return
    val chosen = Model.of(chosenId)?.takeIf { it.engine == model.engine }
    if (chosen == null || !isInstalled(chosen)) prefs.edit { putString(key, model.id) }
  }

  fun cancelDownload() {
    cancelled.set(true)
  }

  fun delete(model: Model) {
    worker.execute {
      // A GigaAM model kept loaded maps its file, whose space is freed only once it is closed.
      WhisperEngines.releaseKept(file(model))
      deleteFiles(model)
      setState(State.Idle)
    }
  }

  /** Deletes [model]'s files, the partly downloaded ones too, and its own folder if it has one. */
  private fun deleteFiles(model: Model) {
    for (file in files(model)) {
      file.delete()
      ModelFiles.partFile(file).delete()
    }
    if (model.extraFiles.isNotEmpty()) folder(model).delete()
  }

  /** The bytes of [model] still to download, less the files and parts of files already there. */
  @androidx.annotation.VisibleForTesting
  internal fun bytesToDownload(model: Model): Long =
    model.parts.sumOf { part ->
      val target = file(model, part)
      val have = ModelFiles.partFile(target).length()
      // A part file larger than the file is downloaded again from the start.
      when {
        target.isFile -> 0L
        have > part.sizeBytes -> part.sizeBytes
        else -> part.sizeBytes - have
      }
    }

  /** How far the download of [model] has got, in percent. */
  fun percent(state: State.Downloading) =
    DownloadProgress.percent(state.bytes, state.model.totalBytes)

  private fun setState(newState: State) {
    state = newState
    notifyListeners()
  }

  private fun notifyListeners() {
    main.post { listeners.forEach { it() } }
  }

  companion object {
    private const val PROGRESS_INTERVAL_MS = 500L
    /** The file names of Parakeet's models. */
    private const val PARAKEET_ENCODER = "encoder.int8.onnx"
    private const val PARAKEET_DECODER = "decoder.int8.onnx"
    private const val PARAKEET_JOINER = "joiner.int8.onnx"
    private const val PARAKEET_TOKENS = "tokens.txt"
    /** The value of the chosen model while it is the user's own file. */
    private const val CUSTOM_ID = "custom"
    private const val CUSTOM_FILE = "custom-model.bin"
    private const val PREF_CUSTOM_NAME = "pref_whisper_custom_model_name"
    private const val CUSTOM_GIGAAM_FILE = "custom-model.gguf"
    private const val PREF_CUSTOM_GIGAAM_NAME = "pref_gigaam_custom_model_name"
    /** Larger than Whisper Large v3 unquantized, about 3.1 GB. */
    const val MAX_CUSTOM_BYTES = 4L * 1024 * 1024 * 1024
    /** How whisper.cpp's model files start: "ggml" as a little-endian number. */
    private val GGML_MAGIC = byteArrayOf(0x6c, 0x6d, 0x67, 0x67)
    /** How GGUF files, such as GigaAM's models, start: "GGUF". */
    private val GGUF_MAGIC = byteArrayOf(0x47, 0x47, 0x55, 0x46)

    @Volatile private var instance: WhisperModels? = null

    fun get(context: Context): WhisperModels =
      instance
        ?: synchronized(this) { instance ?: WhisperModels(context).also { instance = it } }
  }
}
