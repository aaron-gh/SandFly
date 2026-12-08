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

package io.github.aaron_gh.sandfly.screenreader.textrecognition

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.StatFs
import android.os.SystemClock
import androidx.annotation.VisibleForTesting
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.DownloadProgress
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.ModelDownloader
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.ModelFiles
import io.github.aaron_gh.sandfly.utils.ocr.TesseractOcr
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.util.Locale
import java.util.concurrent.CopyOnWriteArraySet
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Tesseract's tessdata_fast models for text recognition in the scripts ML Kit doesn't read, such as
 * Cyrillic, Arabic, Hebrew, Greek and Thai (Apache 2.0, from github.com/tesseract-ocr/tessdata_fast
 * at [COMMIT]): which are downloaded, and the download in progress. With the first one, the model
 * of Latin letters ([LATIN]) is downloaded too, so text in both is read; it is deleted with the
 * last one. One instance lives for the whole process, so a
 * download carries on while settings are closed.
 */
class TextRecognitionModels
@VisibleForTesting
internal constructor(context: Context, private val downloader: ModelDownloader = ModelDownloader()) {
  /** A model file: its Tesseract code, size and SHA-256. */
  class ModelFile(val code: String, val sizeBytes: Long, val sha256: String) {
    val url: String
      get() = "$BASE_URL$code${TesseractOcr.MODEL_SUFFIX}"
  }

  /** A language's model, which [TesseractOcr.modelFor] gives for [languageTag]. */
  enum class Model(val languageTag: String, val file: ModelFile) {
    RUSSIAN(
      "ru",
      ModelFile("rus", 3_861_738, "e16e5e036cce1d9ec2b00063cf8b54472625b9e14d893a169e2b0dedeb4df225"),
    ),
    UKRAINIAN(
      "uk",
      ModelFile("ukr", 3_825_102, "d59e53e2bded32f4445f124b4b00240fcac7e8044c003ab822ccb94f0b3db59b"),
    ),
    BELARUSIAN(
      "be",
      ModelFile("bel", 3_692_098, "9c6668a0b202f3dcfe074b64620d108e1902ca7498a40b5a11b4a3da6112d58f"),
    ),
    BULGARIAN(
      "bg",
      ModelFile("bul", 1_675_212, "aebc9b0fcc8cfaf8a9f38a02bb7b85052bd850744696a2c11cf0081820e5b21e"),
    ),
    SERBIAN(
      "sr",
      ModelFile("srp", 2_149_931, "aa41ae3d9cc705e60d398ab38a5c3cc8b772c0d420c7d4f0859beb13d0e321b6"),
    ),
    MACEDONIAN(
      "mk",
      ModelFile("mkd", 1_600_188, "58622bf154830fa62103359938564aeb8112b929759e22a48224f3ecfaac34c6"),
    ),
    KAZAKH(
      "kk",
      ModelFile("kaz", 4_734_644, "fcc01eed3815a42b9c6321c4c9d3606f39b166cbf95ade98b7d8d12063eae53d"),
    ),
    KYRGYZ(
      "ky",
      ModelFile("kir", 9_928_497, "9777956300900b528d26932cf80693f95e75143433fb851d567194bcc38a31ae"),
    ),
    TAJIK(
      "tg",
      ModelFile("tgk", 2_602_685, "7b32ed1374649b9b44b9a20ed07f1e86c1e1004c3bd11ce182496a47a18cb321"),
    ),
    MONGOLIAN(
      "mn",
      ModelFile("mon", 2_137_042, "a151a3806d61ac43619cd383896d551ba5c3b07388ffec6fc83c8c604d677570"),
    ),
    TATAR(
      "tt",
      ModelFile("tat", 1_072_896, "7ad946d753f4b9688e4e4bcf525a931f486da4aaa9020e32b6a7262718bdf093"),
    ),
    UZBEK_CYRILLIC(
      "uz-Cyrl",
      ModelFile("uzb_cyrl", 1_563_501, "a2fe0b3f0eb4a5e46252470160ad51cc5f3c4c0f390ba67d1911beb0dbe80cc8"),
    ),
    AZERBAIJANI_CYRILLIC(
      "az-Cyrl",
      ModelFile("aze_cyrl", 1_943_672, "2e96ab67817819e14a3a2d6250261130457c8e78dde3077841ab391fe003551c"),
    ),
    ARABIC(
      "ar",
      ModelFile("ara", 1_432_056, "e3206d3dc87fd50c24a0fb9f01838615911d25168f4e64415244b67d2bb3e729"),
    ),
    PERSIAN(
      "fa",
      ModelFile("fas", 431_500, "db1c0a91208aff00d3cf1ed2c1d23f76419afd5f024688b4f71adc3f2ce4a505"),
    ),
    URDU(
      "ur",
      ModelFile("urd", 1_398_718, "62e8250ce2a994106e313a82e26a516a39e2cf159d0ce3c5b5008387fd0d555f"),
    ),
    PASHTO(
      "ps",
      ModelFile("pus", 1_772_087, "f15550bfe3a20ca781cf5afb7b2af6ee769c6521cf4bb990848e72856b484600"),
    ),
    SINDHI(
      "sd",
      ModelFile("snd", 1_694_035, "f25cae3b325b0a6dc4dd5d8aeb3ac40b129a18bdd92666317022ee198f7878a7"),
    ),
    UYGHUR(
      "ug",
      ModelFile("uig", 2_794_272, "163b360268c39fc69e0c0dc9299c06dfe7a6c51ef8f33766da75022217b69b22"),
    ),
    HEBREW(
      "he",
      ModelFile("heb", 961_404, "11f9e43ab227f786352a50f75c94c2e9906f1baba86d93276da19da7ce0904db"),
    ),
    YIDDISH(
      "yi",
      ModelFile("yid", 545_606, "f9a3d74076460a505dc0c6b59a0f5bd1108c6436d570954223b3695988d1666d"),
    ),
    BANGLA(
      "bn",
      ModelFile("ben", 855_841, "31163084c279aaebd376216f0c3d5c17ad4b5fee8db49dae79c20000b5de5964"),
    ),
    ASSAMESE(
      "as",
      ModelFile("asm", 2_045_427, "299c7f6135ac72ca4820d4c39e3cf65b32b24127fc78c4938d11153adbb9fa77"),
    ),
    PUNJABI(
      "pa",
      ModelFile("pan", 497_721, "1ec0907fc3534065ea9ae190c6bb7ec9e5c74fd9d2fa996aaec7407f11ad8131"),
    ),
    GUJARATI(
      "gu",
      ModelFile("guj", 1_418_394, "fa69658614b4946a9afae8853d67e0689838803dfa3d12c2e35ec53ee6f8df34"),
    ),
    ODIA(
      "or",
      ModelFile("ori", 1_480_066, "36f3135e61d501a3acfad41f5fe60b8e791274fff4c5375c969fdcca980cdbac"),
    ),
    TAMIL(
      "ta",
      ModelFile("tam", 3_237_963, "d02fbec24be4b07e32e80d0ccfc3b6b67a3c5d61c9d0a7c8532677990912c6ec"),
    ),
    TELUGU(
      "te",
      ModelFile("tel", 2_769_654, "d10691fddd5b67802e1c12800ebb321d3b8bcd8d24a2ac3ff206f93188c04ab5"),
    ),
    KANNADA(
      "kn",
      ModelFile("kan", 3_608_331, "bd31e6b6ae93271e3bcf5383d306d8eefbb91542937cd6d735a5930c970e61d8"),
    ),
    MALAYALAM(
      "ml",
      ModelFile("mal", 5_275_996, "bd05cbf1b197e7810d2903419aedb06f9ef77bfedf50b358673c1d18d707cdb4"),
    ),
    SINHALA(
      "si",
      ModelFile("sin", 1_727_413, "bc75c6df2375a30c9f7e759fa7d4b58ae3ecf9ce72668a702d01acb13e551422"),
    ),
    THAI(
      "th",
      ModelFile("tha", 1_072_600, "294227cc2d1292b0acb28d61d4115c88252b96d466ca90b417cf4cf0c67bf07c"),
    ),
    LAO(
      "lo",
      ModelFile("lao", 6_386_744, "20124962e93e68121e02c49a949d1f9df5db87dd62e5e4aa578362ca532444f8"),
    ),
    KHMER(
      "km",
      ModelFile("khm", 1_446_926, "47f110575341b322052f3becbefee61a3ecf1ef549352b5d4d33d28afe30d099"),
    ),
    BURMESE(
      "my",
      ModelFile("mya", 4_640_561, "02aa6c25cfe9e583fa7b5d4131eac948f962308983f0f397df077dea58212b03"),
    ),
    TIBETAN(
      "bo",
      ModelFile("bod", 1_966_440, "1aab1db8dae337dfc8fa0f94a1c137c47e4c7857c3e6b30093ec726cef912a0b"),
    ),
    DZONGKHA(
      "dz",
      ModelFile("dzo", 449_596, "364d244fad3f8d4438c9f7ee7642b9b876a4620cf76c0115619b979d6bfef1fa"),
    ),
    DHIVEHI(
      "dv",
      ModelFile("div", 1_774_535, "06051412588963b34b663cc59a468dbf10753329f015ccd574ee711e8c6b84c3"),
    ),
    GREEK(
      "el",
      ModelFile("ell", 1_419_514, "4fba8a0b461038d51f1c20d043d4f2ac38c4e778f1b90830847f7bd8fa3ba726"),
    ),
    ARMENIAN(
      "hy",
      ModelFile("hye", 3_463_717, "b701d0d95799a716143dedb0197504e56f27a1bb133d6607ff5778c6988cb67c"),
    ),
    GEORGIAN(
      "ka",
      ModelFile("kat", 2_524_769, "557abb6f1c68bc1b286f1bdd00bb6b82f85a427a91899807dab6c2f6c7986731"),
    ),
    AMHARIC(
      "am",
      ModelFile("amh", 5_470_094, "3ec3311833a108e07d58a1152b00c0cf1848752e4f85769d46e8ca2b718a2ccc"),
    ),
    TIGRINYA(
      "ti",
      ModelFile("tir", 378_822, "73d7430c22a062b061f603a2c1d70c4ea4aa092f7a932a97921926e15b4fdb3d"),
    ),
    SYRIAC(
      "syr",
      ModelFile("syr", 2_207_208, "7435b43466da8343619bdc43c4da8dc8581f21aab3337fa1bd22ed8a8c10af04"),
    ),
    CHEROKEE(
      "chr",
      ModelFile("chr", 374_944, "a4da60d844ebb9dbaeb8843a92290083c1fd275b167fc9c9686d790ccd311fab"),
    ),
    INUKTITUT(
      "iu",
      ModelFile("iku", 2_802_266, "81ef16ee0fa0a3548c8a2d1ff10786e3278b6720e51cefd9a81a506f52660223"),
    );

    val locale: Locale
      get() = Locale.forLanguageTag(languageTag)
  }

  sealed interface State {
    data object Idle : State

    data class Downloading(val model: Model, val bytes: Long, val total: Long) : State

    data class Failed(val model: Model, val failure: ModelFiles.Failure) : State
  }

  private val appContext = context.applicationContext ?: context
  private val main = Handler(Looper.getMainLooper())
  // Its thread ends when idle.
  private val worker =
    ThreadPoolExecutor(1, 1, IDLE_THREAD_SECONDS, TimeUnit.SECONDS, LinkedBlockingQueue<Runnable>()) {
        Thread(it, "text-recognition-model").apply { isDaemon = true }
      }
      .apply { allowCoreThreadTimeOut(true) }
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

  private fun target(file: ModelFile): java.io.File = TesseractOcr.modelFile(appContext, file.code)

  fun isInstalled(model: Model): Boolean = target(model.file).isFile

  private fun latinInstalled(): Boolean = target(LATIN).isFile

  /** The files a download of [model] fetches: its own, and the Latin one while it is missing. */
  @VisibleForTesting
  internal fun filesFor(model: Model): List<ModelFile> =
    if (latinInstalled()) listOf(model.file) else listOf(model.file, LATIN)

  /** How many bytes a download of [model] fetches. */
  fun downloadBytes(model: Model): Long = filesFor(model).sumOf { it.sizeBytes }

  /** How much storage [model] frees when deleted, with the Latin model when it is the last one. */
  fun deleteBytes(model: Model): Long =
    model.file.sizeBytes + if (isLastInstalled(model) && latinInstalled()) LATIN.sizeBytes else 0L

  private fun isLastInstalled(model: Model): Boolean =
    Model.entries.none { it != model && isInstalled(it) }

  fun startDownload(model: Model) {
    if (state is State.Downloading) return
    val files = filesFor(model)
    val dir = TesseractOcr.tessdataDir(appContext)
    dir.mkdirs()
    val total = files.sumOf { it.sizeBytes }
    val have = files.sumOf { ModelFiles.partFile(target(it)).length() }
    val needed = total - have
    val available =
      try {
        StatFs(dir.path).availableBytes
      } catch (e: IllegalArgumentException) {
        0L
      }
    if (available < needed + needed / 10) {
      setState(State.Failed(model, ModelFiles.Failure.LOW_SPACE))
      return
    }
    cancelled.set(false)
    setState(State.Downloading(model, have, total))
    worker.execute {
      val result =
        try {
          download(model, files, total)
        } catch (e: Throwable) {
          // Such as a SecurityException without network access. The worker must stay usable.
          LogUtils.w(TAG, "Download failed: %s", e)
          ModelDownloader.Result.Failed(ModelFiles.Failure.STORAGE)
        }
      if (result == ModelDownloader.Result.Cancelled) {
        files.forEach { ModelFiles.partFile(target(it)).delete() }
      }
      setState(
        when (result) {
          is ModelDownloader.Result.Failed -> State.Failed(model, result.failure)
          else -> State.Idle
        }
      )
    }
  }

  /** Downloads [files] one after another, with the progress of all of them. */
  private fun download(model: Model, files: List<ModelFile>, total: Long): ModelDownloader.Result {
    var done = 0L
    var lastReport = SystemClock.elapsedRealtime()
    for (file in files) {
      if (target(file).isFile) {
        done += file.sizeBytes
        continue
      }
      val before = done
      val result =
        downloader.download(
          file.url,
          target(file),
          file.sizeBytes,
          file.sha256,
          onProgress = { bytes ->
            val now = SystemClock.elapsedRealtime()
            if (now - lastReport >= PROGRESS_INTERVAL_MS) {
              lastReport = now
              setState(State.Downloading(model, before + bytes, total))
            }
          },
          isCancelled = { cancelled.get() },
        )
      if (result != ModelDownloader.Result.Done) return result
      done += file.sizeBytes
    }
    return ModelDownloader.Result.Done
  }

  fun cancelDownload() {
    cancelled.set(true)
  }

  /** Deletes [model], and the Latin model with the last one. */
  fun delete(model: Model) {
    worker.execute {
      val last = isLastInstalled(model)
      deleteFiles(model.file)
      if (last) deleteFiles(LATIN)
      setState(State.Idle)
    }
  }

  private fun deleteFiles(file: ModelFile) {
    target(file).delete()
    ModelFiles.partFile(target(file)).delete()
  }

  /** How far the download has got, in percent. */
  fun percent(state: State.Downloading): Int = DownloadProgress.percent(state.bytes, state.total)

  private fun setState(newState: State) {
    state = newState
    main.post { listeners.forEach { it() } }
  }

  companion object {
    private const val TAG = "TextRecognitionModels"
    private const val PROGRESS_INTERVAL_MS = 500L
    private const val IDLE_THREAD_SECONDS = 30L

    /** The tessdata_fast commit the sizes and hashes are of. */
    const val COMMIT = "87416418657359cb625c412a48b6e1d6d41c29bd"
    private const val BASE_URL = "https://raw.githubusercontent.com/tesseract-ocr/tessdata_fast/$COMMIT/"

    /** The model of Latin letters, read with each of the others. */
    @JvmField
    val LATIN =
      ModelFile(
        TesseractOcr.LATIN_MODEL,
        4_113_088,
        "7d4322bd2a7749724879683fc3912cb542f19906c83bcc1a52132556427170b2",
      )

    @Volatile private var instance: TextRecognitionModels? = null

    @JvmStatic
    fun get(context: Context): TextRecognitionModels =
      instance
        ?: synchronized(this) { instance ?: TextRecognitionModels(context).also { instance = it } }
  }
}
