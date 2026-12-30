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
package io.github.aaron_gh.sandfly.screenreader.keyboard

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.widget.Toast
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.ModelDownloader
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.ModelFiles
import io.github.aaron_gh.sandfly.screenreader.keyboard.words.WordLanguage
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.io.File
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit

/**
 * The Hunspell dictionaries of the SandFly keyboard's spell checker, one for each word list
 * language. A dictionary is downloaded only when the user chooses **Download dictionary**, into the
 * app's files, `spelling/<language>`, from a fixed revision of its source, checked against its size
 * and SHA-256. Not bundled, as they take 0.5 to 9 MB each and are under their own licenses.
 *
 * English, German, Spanish, French, Portuguese, Hungarian, Turkish, Russian and Ukrainian come from
 * wooorm/dictionaries (https://github.com/wooorm/dictionaries), Arabic (Ayaspell) from
 * LibreOffice's dictionaries (https://github.com/LibreOffice/dictionaries).
 *
 * With each dictionary comes the language's context model (a [ContextModel], gzipped), made by
 * tools/context_model.py from the Leipzig Corpora Collection and published at data.sandfly.dev.
 */
object SpellDictionaries {
  private const val TAG = "SandFlyKeyboardSpelling"
  private const val DIRECTORY = "spelling"

  /**
   * The dictionaries, each in a directory of its language code with its LICENSE: SandFly's R2
   * bucket sandfly-language-data, on Cloudflare's CDN. They are the files of wooorm/dictionaries
   * at 8cfea406b505e4d7df52d5a19bce525df98c54ab and of LibreOffice's dictionaries at
   * 79195b017e6d70151337856c59e7d13d311d6630 (ar/ar.aff and ar/ar.dic), unchanged.
   */
  private const val DICTIONARIES = "https://data.sandfly.dev/dictionaries/1"

  private class Part(val url: String, val size: Long, val sha256: String)

  private class Dictionary(val aff: Part, val dic: Part)

  /**
   * The context models, in the same bucket. A new version of a dictionary or model goes under a
   * new directory, so that files once published never change.
   */
  private const val LANGUAGE_DATA = "https://data.sandfly.dev/context"

  /** The context model of each language: its size and SHA-256, gzipped. */
  private val contextModels: Map<WordLanguage, Part> =
    CONTEXT_MODELS.associate { (code, size, sha256) ->
      val version = CONTEXT_MODEL_VERSIONS[code] ?: 1
      WordLanguage.fromCode(code)!! to Part("$LANGUAGE_DATA/$version/$code.sfcm.gz", size, sha256)
    }

  private fun dictionary(
    code: String,
    affSize: Long,
    affSha256: String,
    dicSize: Long,
    dicSha256: String,
  ) =
    Dictionary(
      Part("$DICTIONARIES/$code/index.aff", affSize, affSha256),
      Part("$DICTIONARIES/$code/index.dic", dicSize, dicSha256),
    )

  private val dictionaries: Map<WordLanguage, Dictionary> =
    mapOf(
      WordLanguage.EN_US to
        dictionary(
          "en_us",
          3086,
          "8ae1f19d4840d957728ad90555d5a8dff6cc5c046279c95ff0c00fc0a0136c7b",
          551762,
          "f0b1a234bd178bdd01875b2a392a9647f888b8fe879f79c52aae62c2759b3647",
        ),
      WordLanguage.EN_GB to
        dictionary(
          "en_gb",
          3086,
          "8ae1f19d4840d957728ad90555d5a8dff6cc5c046279c95ff0c00fc0a0136c7b",
          552106,
          "869fe17ba4ee4b5401c60a666ee2d6a3dcc237f460b7294435df1cc6a799aa57",
        ),
      WordLanguage.DE to
        dictionary(
          "de",
          19199,
          "57fdd1b16aac2131003c91e0cf2a488becb970382a402a9ce089307301cb3ef0",
          1118194,
          "b5c781a0cf6f285fb6b9b8ab02fbea104b987104a1efdda8a835837e89e3ec77",
        ),
      WordLanguage.ES to
        dictionary(
          "es",
          167135,
          "892039d59db11d747061b81c3a92a52d48ba0e055b5835af1943cbd3c2fba85b",
          706202,
          "907f786a8ceb3456722b20ad91dd4dbe99c5c16e45015ea63155e36f26b06d2c",
        ),
      WordLanguage.FR to
        dictionary(
          "fr",
          199870,
          "05a735d34c912e4e381ff08ee7c747923ccf5cf9dca81d8467982fa1ca51c2b7",
          1229133,
          "984e933237bc1224a48f42828233be9b03228260ef67aa8e2bdddcd03a26230d",
        ),
      WordLanguage.PT_BR to
        dictionary(
          "pt_br",
          979789,
          "a9f3621b94eb4d6838474bf9982027758e77dcb248815f49409b1a4a477dbd27",
          4477692,
          "32e2edd83541d58613bcc83ef731a79aadf85ed57e977a16c6b5f711a7a36cee",
        ),
      WordLanguage.PT_PT to
        dictionary(
          "pt_pt",
          95089,
          "975a209fcc892cb382fa5f34a28c391a39668661ce373ae071287809c5fcae24",
          1475328,
          "fcac21564163586df74ba88cde362bb75560548b35bcaa780558c8f97f43de04",
        ),
      WordLanguage.HU to
        dictionary(
          "hu",
          807888,
          "da5cecde3c1afb67990030f1ffe8fb9859983c9305fc207abeb5475f8f002237",
          3153800,
          "3ac7aa0a100cabadddb4ace6c72ea3dcd6a5535aef63c8bf94f14073a71decd5",
        ),
      WordLanguage.TR to
        dictionary(
          "tr",
          240814,
          "6a390c79b054ad427cf9a6bf6de43463953cc1918e7f727e9dd4ebd4f9702f42",
          9117192,
          "dc1d8f7724f4aefd117274678de431e4ea1765f2e02e6983b6ca48cbf5a7fc7c",
        ),
      WordLanguage.RU to
        dictionary(
          "ru",
          71236,
          "38ce7d4af78e211e9bafe4bf7e3d6a2c420591136cb738ec6648f8fdf6524cd7",
          3473191,
          "f6047416a0204adbecf3a451b874ec8a97ee37e2cbc714466ef04d8dbcc0d6fc",
        ),
      WordLanguage.UK to
        dictionary(
          "uk",
          203292,
          "4243327a3aa19c6db5a4fb2e0c4e3eba6ad26e7ccb8a3f4e634c28d9a2d18956",
          8493094,
          "48cbe32567a2c3c98f83d437bcd84ad3c11310e9df4d6c15d888b1e67654be31",
        ),
      WordLanguage.AR to
        dictionary(
          "ar",
          86949,
          "cec30b8621001e49618feb05aec1984c5fcfbf7d2ec309901d5cbf66585217a3",
          7217161,
          "2a3e5367f61c1583734db9d66734f5603e6be5c2d227cf5c5cd7e4ca586e34fe",
        ),
    )

  private val downloader = ModelDownloader()

  private val main = Handler(Looper.getMainLooper())

  private val downloads =
    ThreadPoolExecutor(1, 1, 30, TimeUnit.SECONDS, LinkedBlockingQueue()) {
        Thread(it, "SandFlyKeyboardDictionary").apply { isDaemon = true }
      }
      .apply { allowCoreThreadTimeOut(true) }

  /** The languages whose dictionaries are downloading. Main thread. */
  private val downloading = HashSet<WordLanguage>()

  /** Called on the main thread when a download ends, with whether it succeeded. Main thread. */
  private val listeners = ArrayList<(WordLanguage, Boolean) -> Unit>()

  private fun directory(context: Context, language: WordLanguage) =
    File(context.filesDir, "$DIRECTORY/${language.code}")

  /** The affix file of the dictionary of [language]. */
  @JvmStatic
  fun affFile(context: Context, language: WordLanguage) =
    File(directory(context, language), "index.aff")

  /** The word file of the dictionary of [language]. */
  @JvmStatic
  fun dicFile(context: Context, language: WordLanguage) =
    File(directory(context, language), "index.dic")

  /** The context model ([ContextModel]) of [language]. */
  @JvmStatic
  fun contextFile(context: Context, language: WordLanguage) =
    File(directory(context, language), "context.sfcm.gz")

  /**
   * Whether all the language data of [language] is in the app's files: the dictionary and, where
   * there is one, the context model, which older downloads lack.
   */
  @JvmStatic
  fun isComplete(context: Context, language: WordLanguage): Boolean =
    isDownloaded(context, language) &&
      (language !in contextModels || contextFile(context, language).isFile)

  /** Whether the dictionary of [language] is in the app's files. */
  @JvmStatic
  fun isDownloaded(context: Context, language: WordLanguage): Boolean =
    affFile(context, language).isFile && dicFile(context, language).isFile

  /** Whether the dictionary of [language] is downloading. Main thread. */
  @JvmStatic fun isDownloading(language: WordLanguage): Boolean = language in downloading

  /** The download size of the dictionary of [language] in bytes, or 0 without one. */
  @JvmStatic
  fun sizeBytes(language: WordLanguage): Long =
    (dictionaries[language]?.let { it.aff.size + it.dic.size } ?: 0L) +
      (contextModels[language]?.size ?: 0L)

  @JvmStatic
  fun addListener(listener: (WordLanguage, Boolean) -> Unit) {
    listeners += listener
  }

  @JvmStatic
  fun removeListener(listener: (WordLanguage, Boolean) -> Unit) {
    listeners -= listener
  }

  /** Starts downloading the dictionary of [language], unless it is downloading. Main thread. */
  @JvmStatic
  fun startDownload(context: Context, language: WordLanguage) {
    val dictionary = dictionaries[language] ?: return
    if (!downloading.add(language)) return
    val app = context.applicationContext
    downloads.execute {
      val succeeded =
        try {
          download(app, language, dictionary)
        } catch (e: Throwable) {
          LogUtils.e(TAG, "Can't download the %s dictionary: %s", language.code, e)
          false
        }
      main.post {
        downloading -= language
        val message =
          if (succeeded) R.string.sandfly_keyboard_dictionary_downloaded
          else R.string.sandfly_keyboard_dictionary_download_failed
        Toast.makeText(app, message, Toast.LENGTH_SHORT).show()
        listeners.toList().forEach { it(language, succeeded) }
      }
    }
  }

  private fun download(context: Context, language: WordLanguage, dictionary: Dictionary): Boolean {
    val start = SystemClock.elapsedRealtime()
    val parts =
      listOfNotNull(
        dictionary.aff to affFile(context, language),
        dictionary.dic to dicFile(context, language),
        contextModels[language]?.let { it to contextFile(context, language) },
      )
    for ((part, target) in parts) {
      if (target.isFile) continue
      val result =
        downloader.download(
          part.url,
          target,
          part.size,
          part.sha256,
          onProgress = {},
          isCancelled = { false },
        )
      if (result != ModelDownloader.Result.Done) {
        LogUtils.w(TAG, "Can't download the %s dictionary: %s", language.code, result)
        // A partial download isn't resumed: the next one starts again.
        ModelFiles.partFile(target).delete()
        return false
      }
    }
    LogUtils.i(
      TAG,
      "Dictionary %s downloaded in %d ms",
      language.code,
      SystemClock.elapsedRealtime() - start,
    )
    return true
  }

  /** Deletes the dictionary of [language]. */
  @JvmStatic
  fun delete(context: Context, language: WordLanguage) {
    directory(context, language).listFiles()?.forEach { it.delete() }
  }
}

/** The context models of SandFly's language data: language code, gzipped size and SHA-256. */
private val CONTEXT_MODELS: List<Triple<String, Long, String>> =
  listOf(
    Triple("en_us", 1998952L, "e8fbc071eb92ce3a9ee186a2d833ed0b30d2f66f3730fed1ba2250936e134515"),
    Triple("en_gb", 2000818L, "041c4976646229cd3e8cf15e4b010d3fbfa5be1baa738a3c6239a6b7425ea440"),
    Triple("de", 1292326L, "5940c13455f82f9363757ddebc327710e8c293ac23808ce9fd6bbc0f7530781f"),
    Triple("es", 1506168L, "d5918a8a3c210bed8bd9b3574a3931ecfdca3702fb30f5c0bee483a9c1c7897d"),
    Triple("fr", 1286794L, "fd386d40619ceeaff1d14227f34008409dbe3eefc23353d3d35216c66b45a8ba"),
    Triple("pt_br", 1570758L, "41b61ab1e2763fbe2366a72b276b698b5d2e294a764b2c897b31a5a58bba5b73"),
    Triple("pt_pt", 1488301L, "fdf476cd0377c14bdfd840a42e4c7df45f29248c80b5a4d500a3d72819b1dcdd"),
    Triple("hu", 1311013L, "ed061eb9c277e07137040e6f48706b2899dbb5df08af181c4edd33df1c9ae36d"),
    Triple("tr", 1362399L, "66aac5789753bc310cda92afc34fe72f44e84c2b2856989b977a8f169ef1b676"),
    Triple("ru", 1371051L, "447caad670b6f1796bd57a20a9a1df778fee8a3e54232c92fdafa78d5d18bd13"),
    Triple("uk", 1077702L, "f6d6a4a1061598ac5517835e86d81f8cec46a0851396186e2752472c0913985c"),
    Triple("ar", 1945021L, "e76743591006e25657e18d43f8f5fa82ac06a2f58629c00df0b66d3c80e7c4b2"),
  )

/**
 * The directory of each context model that isn't in context/1: a model built again for a changed
 * word list goes under a new directory.
 */
private val CONTEXT_MODEL_VERSIONS: Map<String, Int> = mapOf("ar" to 2)
