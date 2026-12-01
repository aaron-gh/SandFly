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
package com.google.android.accessibility.talkback.keyboard

import android.content.Context
import android.os.SystemClock
import com.google.android.accessibility.hunspell.Hunspell
import com.google.android.accessibility.talkback.actor.gemini.local.ModelDownloader
import com.google.android.accessibility.talkback.actor.gemini.local.ModelFiles
import com.google.android.accessibility.talkback.keyboard.words.WordLanguage
import com.google.android.libraries.accessibility.utils.log.LogUtils
import java.io.File

/**
 * The Hunspell dictionaries of the SandFly keyboard's auto-correct, one for each word list
 * language. [WordData] downloads a dictionary when its language is used on a network without data
 * limits, into the app's files, `spelling/<language>`, from a fixed revision of its source, checked
 * against its size and SHA-256. Not bundled, as they take 0.5 to 9 MB each and are under their own
 * licenses.
 *
 * English, German, Spanish, French, Portuguese, Hungarian, Turkish, Russian and Ukrainian come from
 * wooorm/dictionaries (https://github.com/wooorm/dictionaries), Arabic (Ayaspell) from
 * LibreOffice's dictionaries (https://github.com/LibreOffice/dictionaries).
 */
internal object SpellDictionaries {
  private const val TAG = "SandFlyKeyboardSpelling"
  private const val DIRECTORY = "spelling"

  private const val WOOORM =
    "https://raw.githubusercontent.com/wooorm/dictionaries/" +
      "8cfea406b505e4d7df52d5a19bce525df98c54ab/dictionaries"
  private const val LIBREOFFICE =
    "https://raw.githubusercontent.com/LibreOffice/dictionaries/" +
      "79195b017e6d70151337856c59e7d13d311d6630"

  /** No new download for this long after one fails. */
  private const val RETRY_MS = 30 * 60 * 1000L

  private class Part(val url: String, val size: Long, val sha256: String)

  private class Dictionary(val aff: Part, val dic: Part)

  private fun wooorm(
    name: String,
    affSize: Long,
    affSha256: String,
    dicSize: Long,
    dicSha256: String,
  ) =
    Dictionary(
      Part("$WOOORM/$name/index.aff", affSize, affSha256),
      Part("$WOOORM/$name/index.dic", dicSize, dicSha256),
    )

  private val dictionaries: Map<WordLanguage, Dictionary> =
    mapOf(
      WordLanguage.EN_US to
        wooorm(
          "en",
          3086,
          "8ae1f19d4840d957728ad90555d5a8dff6cc5c046279c95ff0c00fc0a0136c7b",
          551762,
          "f0b1a234bd178bdd01875b2a392a9647f888b8fe879f79c52aae62c2759b3647",
        ),
      WordLanguage.EN_GB to
        wooorm(
          "en-GB",
          3086,
          "8ae1f19d4840d957728ad90555d5a8dff6cc5c046279c95ff0c00fc0a0136c7b",
          552106,
          "869fe17ba4ee4b5401c60a666ee2d6a3dcc237f460b7294435df1cc6a799aa57",
        ),
      WordLanguage.DE to
        wooorm(
          "de",
          19199,
          "57fdd1b16aac2131003c91e0cf2a488becb970382a402a9ce089307301cb3ef0",
          1118194,
          "b5c781a0cf6f285fb6b9b8ab02fbea104b987104a1efdda8a835837e89e3ec77",
        ),
      WordLanguage.ES to
        wooorm(
          "es",
          167135,
          "892039d59db11d747061b81c3a92a52d48ba0e055b5835af1943cbd3c2fba85b",
          706202,
          "907f786a8ceb3456722b20ad91dd4dbe99c5c16e45015ea63155e36f26b06d2c",
        ),
      WordLanguage.FR to
        wooorm(
          "fr",
          199870,
          "05a735d34c912e4e381ff08ee7c747923ccf5cf9dca81d8467982fa1ca51c2b7",
          1229133,
          "984e933237bc1224a48f42828233be9b03228260ef67aa8e2bdddcd03a26230d",
        ),
      WordLanguage.PT_BR to
        wooorm(
          "pt",
          979789,
          "a9f3621b94eb4d6838474bf9982027758e77dcb248815f49409b1a4a477dbd27",
          4477692,
          "32e2edd83541d58613bcc83ef731a79aadf85ed57e977a16c6b5f711a7a36cee",
        ),
      WordLanguage.PT_PT to
        wooorm(
          "pt-PT",
          95089,
          "975a209fcc892cb382fa5f34a28c391a39668661ce373ae071287809c5fcae24",
          1475328,
          "fcac21564163586df74ba88cde362bb75560548b35bcaa780558c8f97f43de04",
        ),
      WordLanguage.HU to
        wooorm(
          "hu",
          807888,
          "da5cecde3c1afb67990030f1ffe8fb9859983c9305fc207abeb5475f8f002237",
          3153800,
          "3ac7aa0a100cabadddb4ace6c72ea3dcd6a5535aef63c8bf94f14073a71decd5",
        ),
      WordLanguage.TR to
        wooorm(
          "tr",
          240814,
          "6a390c79b054ad427cf9a6bf6de43463953cc1918e7f727e9dd4ebd4f9702f42",
          9117192,
          "dc1d8f7724f4aefd117274678de431e4ea1765f2e02e6983b6ca48cbf5a7fc7c",
        ),
      WordLanguage.RU to
        wooorm(
          "ru",
          71236,
          "38ce7d4af78e211e9bafe4bf7e3d6a2c420591136cb738ec6648f8fdf6524cd7",
          3473191,
          "f6047416a0204adbecf3a451b874ec8a97ee37e2cbc714466ef04d8dbcc0d6fc",
        ),
      WordLanguage.UK to
        wooorm(
          "uk",
          203292,
          "4243327a3aa19c6db5a4fb2e0c4e3eba6ad26e7ccb8a3f4e634c28d9a2d18956",
          8493094,
          "48cbe32567a2c3c98f83d437bcd84ad3c11310e9df4d6c15d888b1e67654be31",
        ),
      WordLanguage.AR to
        Dictionary(
          Part(
            "$LIBREOFFICE/ar/ar.aff",
            86949,
            "cec30b8621001e49618feb05aec1984c5fcfbf7d2ec309901d5cbf66585217a3",
          ),
          Part(
            "$LIBREOFFICE/ar/ar.dic",
            7217161,
            "2a3e5367f61c1583734db9d66734f5603e6be5c2d227cf5c5cd7e4ca586e34fe",
          ),
        ),
    )

  /** When a download of each language last failed, on the elapsed realtime clock. */
  private val failedAt = HashMap<WordLanguage, Long>()

  private val downloader = ModelDownloader()

  /** Whether the dictionary of [language] is in the app's files. */
  fun isDownloaded(context: Context, language: WordLanguage): Boolean {
    val directory = File(context.filesDir, "$DIRECTORY/${language.code}")
    return File(directory, "index.aff").isFile && File(directory, "index.dic").isFile
  }

  /**
   * The dictionary of [language], downloaded first if it isn't in the app's files, or null without
   * one. Blocks for the download: call it on a thread of its own, one call at a time.
   */
  fun open(context: Context, language: WordLanguage): Hunspell? {
    val dictionary = dictionaries[language] ?: return null
    val directory = File(context.filesDir, "$DIRECTORY/${language.code}")
    val aff = File(directory, "index.aff")
    val dic = File(directory, "index.dic")
    if (!aff.isFile || !dic.isFile) {
      val failed = failedAt[language]
      if (failed != null && SystemClock.elapsedRealtime() - failed < RETRY_MS) return null
      val start = SystemClock.elapsedRealtime()
      for ((part, target) in listOf(dictionary.aff to aff, dictionary.dic to dic)) {
        if (target.isFile) continue
        val result =
          try {
            downloader.download(
              part.url,
              target,
              part.size,
              part.sha256,
              onProgress = {},
              isCancelled = { false },
            )
          } catch (e: Throwable) {
            ModelDownloader.Result.Failed(ModelFiles.Failure.NETWORK)
          }
        if (result != ModelDownloader.Result.Done) {
          failedAt[language] = SystemClock.elapsedRealtime()
          LogUtils.w(TAG, "Can't download the %s dictionary: %s", language.code, result)
          return null
        }
      }
      LogUtils.i(
        TAG,
        "Dictionary %s downloaded in %d ms",
        language.code,
        SystemClock.elapsedRealtime() - start,
      )
    }
    val start = SystemClock.elapsedRealtime()
    val hunspell =
      try {
        Hunspell.open(aff, dic)
      } catch (e: Throwable) {
        // An out of memory leaves auto-correct to the system spell checker.
        LogUtils.e(TAG, "Can't open the %s dictionary: %s", language.code, e)
        null
      }
    LogUtils.i(
      TAG,
      "Dictionary %s opened: %b in %d ms",
      language.code,
      hunspell != null,
      SystemClock.elapsedRealtime() - start,
    )
    return hunspell
  }
}
