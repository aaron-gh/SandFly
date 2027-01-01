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
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.util.concurrent.CopyOnWriteArraySet
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.zip.GZIPInputStream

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
/** Telegram's TinyASR quantized INT4 models and Silero VAD on Hugging Face. */
private const val TINYASR = "https://huggingface.co/TelegramMessenger/TinyASR/resolve/a0af25f631486ab93cc7dcc692123e968d31830d/models/"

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
    /** Telegram's TinyASR INT4 models with Silero VAD. */
    TINYASR("tinyasr"),
  }

  /** A file of a model that has more than one. */
  data class Part(
    val fileName: String,
    val sizeBytes: Long,
    val sha256: String,
    val uncompressedBytes: Long = sizeBytes,
  )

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
    val uncompressedBytes: Long = sizeBytes,
    val languages: List<String> = emptyList(),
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
    ),
    TINYASR_AM(
      "tinyasr-am",
      "TinyASR (am)",
      "am.tzf.gz",
      36_730_123,
      "51a75b6df8bdc1b1d220015c5a9849499dfe63b8e1c59b7e9d4fa5777f6bb827",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 41_182_851,
      languages = listOf("am"),
    ),
    TINYASR_AR(
      "tinyasr-ar",
      "TinyASR (ar)",
      "ar.tzf.gz",
      31_288_180,
      "ab77dcb6a17fd2b4b0d0ecf1534f6b1147ab28dbabcd6e5a4c4340bdd5eeb4e3",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 47_732_701,
      languages = listOf("ar"),
    ),
    TINYASR_BE(
      "tinyasr-be",
      "TinyASR (be)",
      "be.tzf.gz",
      36_771_925,
      "550c75a2e67f7d9a8f9a294a30d174ea3d4e6823035ce7905581f034c406f744",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 41_182_431,
      languages = listOf("be"),
    ),
    TINYASR_BG_SR_HR_BS_SL_MK(
      "tinyasr-bg-sr-hr-bs-sl-mk",
      "TinyASR (bg-sr-hr-bs-sl-mk)",
      "bg-sr-hr-bs-sl-mk.tzf.gz",
      36_792_910,
      "5a0818f88129b4ca15a6e5684901329a056661d9b8b8025d69ac8bb242d9d189",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 41_178_617,
      languages = listOf("bg", "sr", "hr", "bs", "sl", "mk"),
    ),
    TINYASR_BN(
      "tinyasr-bn",
      "TinyASR (bn)",
      "bn.tzf.gz",
      35_834_382,
      "acf676cdf33b97072f83224a5af7af105f1a4d86d7e448b6a4afc5d387cba791",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 40_115_488,
      languages = listOf("bn"),
    ),
    TINYASR_EL(
      "tinyasr-el",
      "TinyASR (el)",
      "el.tzf.gz",
      35_845_004,
      "d3f8672c1908d2bcc34c92ee33b32ea89deea0c0e94559b923d5b4a7f3cc2361",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 40_113_843,
      languages = listOf("el"),
    ),
    TINYASR_EN_ES_IT_PT(
      "tinyasr-en-es-it-pt",
      "TinyASR (en-es-it-pt)",
      "en-es-it-pt.tzf.gz",
      32_201_841,
      "7f2dcfcf16abd076769291aff538afa48ae08697c1ec69b90c7b9896f28b2e20",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 36_923_569,
      languages = listOf("en", "es", "it", "pt"),
    ),
    TINYASR_EN_FA(
      "tinyasr-en-fa",
      "TinyASR (en-fa)",
      "en-fa.tzf.gz",
      30_111_631,
      "026ec5da9f9eede7619f2c18e1fe2766a389dd6368f998572d2edc7cb9e36411",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 34_619_127,
      languages = listOf("en", "fa"),
    ),
    TINYASR_EN_KM(
      "tinyasr-en-km",
      "TinyASR (en-km)",
      "en-km.tzf.gz",
      30_127_841,
      "3c967ecf85208ef859f8610084df306b844f01a82f072aeda1413f960774d590",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 34_618_350,
      languages = listOf("en", "km"),
    ),
    TINYASR_EN_RU_UK(
      "tinyasr-en-ru-uk",
      "TinyASR (en-ru-uk)",
      "en-ru-uk.tzf.gz",
      33_400_935,
      "5215d4e6c90b9c119f1267862d83833ba5b6ea9c28c5df4ebefe4265e26f2f53",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 38_257_705,
      languages = listOf("en", "ru", "uk"),
    ),
    TINYASR_FA(
      "tinyasr-fa",
      "TinyASR (fa)",
      "fa.tzf.gz",
      35_815_690,
      "88dce8f9af55e337f325834222808017fe5764a35e5a8ac52375b4779808e71f",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 40_114_515,
      languages = listOf("fa"),
    ),
    TINYASR_FR_DE(
      "tinyasr-fr-de",
      "TinyASR (fr-de)",
      "fr-de.tzf.gz",
      32_274_593,
      "bad824503ae2250abab9004e36e863746e540209e01200a2294314e185a6b226",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 37_013_290,
      languages = listOf("fr", "de"),
    ),
    TINYASR_GU_BN_PA_SI_OR_AS(
      "tinyasr-gu-bn-pa-si-or-as",
      "TinyASR (gu-bn-pa-si-or-as)",
      "gu-bn-pa-si-or-as.tzf.gz",
      38_290_793,
      "5199fb8981ed019731d7baa1b078043607814b9c10ee76f0ef741a4583d9c83d",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 42_788_832,
      languages = listOf("gu", "bn", "pa", "si", "or", "as"),
    ),
    TINYASR_HE(
      "tinyasr-he",
      "TinyASR (he)",
      "he.tzf.gz",
      37_799_563,
      "dcda824d137c690816796803af6dfccaab82beb3a1d9387e446803b12aa2d365",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 42_249_722,
      languages = listOf("he"),
    ),
    TINYASR_HI_MR_UR(
      "tinyasr-hi-mr-ur",
      "TinyASR (hi-mr-ur)",
      "hi-mr-ur.tzf.gz",
      31_845_582,
      "e3e961db0dfb0fc7508b70015280a1e7aae97d5a458840ca08b7d475e59a94ed",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 42_916_681,
      languages = listOf("hi", "mr", "ur"),
    ),
    TINYASR_HU_FI_ET(
      "tinyasr-hu-fi-et",
      "TinyASR (hu-fi-et)",
      "hu-fi-et.tzf.gz",
      37_774_766,
      "1a9748a89206e1dd0d34111d36e9c26e6ce81118da9258287601adcaaebca353",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 42_240_304,
      languages = listOf("hu", "fi", "et"),
    ),
    TINYASR_ID_MS(
      "tinyasr-id-ms",
      "TinyASR (id-ms)",
      "id-ms.tzf.gz",
      31_307_736,
      "5f4dc3a9a59b4ffbac3dfcef3cbd487c1859cb3967f38c1400e7a85230ae7eac",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 37_020_915,
      languages = listOf("id", "ms"),
    ),
    TINYASR_JA(
      "tinyasr-ja",
      "TinyASR (ja)",
      "ja.tzf.gz",
      38_764_152,
      "a45ae9ceefd835f445129186d305162ee40a2c7603b2c8bd762e4a51cbb303d7",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 43_302_166,
      languages = listOf("ja"),
    ),
    TINYASR_KA_HY(
      "tinyasr-ka-hy",
      "TinyASR (ka-hy)",
      "ka-hy.tzf.gz",
      36_813_389,
      "28977ea8f4dae34968e1bc8f717dc8c34773fdbad97e5991c4fa369e22e5d73b",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 41_183_471,
      languages = listOf("ka", "hy"),
    ),
    TINYASR_KK_KY(
      "tinyasr-kk-ky",
      "TinyASR (kk-ky)",
      "kk-ky.tzf.gz",
      37_766_858,
      "9af0bc3bb49824d7c5e02a9f81118b19d5d8984af75479a8ab18e8e0ccc7bd12",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 42_249_763,
      languages = listOf("kk", "ky"),
    ),
    TINYASR_KO(
      "tinyasr-ko",
      "TinyASR (ko)",
      "ko.tzf.gz",
      37_771_646,
      "90628502ceb88b0d06f7d47a0d01f2a2c5be7ff5df940050c8a58837396a24f0",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 42_241_406,
      languages = listOf("ko"),
    ),
    TINYASR_KU(
      "tinyasr-ku",
      "TinyASR (ku)",
      "ku.tzf.gz",
      36_787_158,
      "142e1985f19571e75761fecd7d40d27d67f6c21090e4245cdebbb28205b08ae8",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 41_178_347,
      languages = listOf("ku"),
    ),
    TINYASR_LT_LV(
      "tinyasr-lt-lv",
      "TinyASR (lt-lv)",
      "lt-lv.tzf.gz",
      36_807_639,
      "908d833e27a77289c20ff114b9567e45836d33eb7b79af037df649906b7d6991",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 41_175_992,
      languages = listOf("lt", "lv"),
    ),
    TINYASR_MN(
      "tinyasr-mn",
      "TinyASR (mn)",
      "mn.tzf.gz",
      36_715_471,
      "4ad0c074a4996f2e7de27a96504b5967fb53dc218b1c701c7c7b34d87f50f295",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 41_184_009,
      languages = listOf("mn"),
    ),
    TINYASR_MY(
      "tinyasr-my",
      "TinyASR (my)",
      "my.tzf.gz",
      35_838_550,
      "d0deec7b8c745e5f66424c3b98e745d300b0c5f881372a040216dfcbdffda7ce",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 40_117_529,
      languages = listOf("my"),
    ),
    TINYASR_NL_SV_NO_DA_IS_AF(
      "tinyasr-nl-sv-no-da-is-af",
      "TinyASR (nl-sv-no-da-is-af)",
      "nl-sv-no-da-is-af.tzf.gz",
      38_278_216,
      "f3953e13b986071c11fc333ae6d9ca973fc0a67e9364fb5203e4ac7082e8d234",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 42_774_575,
      languages = listOf("nl", "sv", "no", "da", "is", "af"),
    ),
    TINYASR_PL_CS_SK(
      "tinyasr-pl-cs-sk",
      "TinyASR (pl-cs-sk)",
      "pl-cs-sk.tzf.gz",
      31_813_763,
      "66ecf9a7b787e9dc77e8b1eb56357e38f309101ea8c531825b34961f8da891fd",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 39_697_123,
      languages = listOf("pl", "cs", "sk"),
    ),
    TINYASR_RO_SQ(
      "tinyasr-ro-sq",
      "TinyASR (ro-sq)",
      "ro-sq.tzf.gz",
      36_809_390,
      "3ded1e7a2330cf38ebabbf1521d90f91ab6f3c32fbf01be009910fc190546d91",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 41_175_750,
      languages = listOf("ro", "sq"),
    ),
    TINYASR_TA_TE_KN_ML(
      "tinyasr-ta-te-kn-ml",
      "TinyASR (ta-te-kn-ml)",
      "ta-te-kn-ml.tzf.gz",
      38_749_394,
      "650a602c38c3472f0edc7aed79419fa059dc1b8887dc2e49e2333503add04853",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 43_324_246,
      languages = listOf("ta", "te", "kn", "ml"),
    ),
    TINYASR_TG(
      "tinyasr-tg",
      "TinyASR (tg)",
      "tg.tzf.gz",
      36_742_394,
      "362f72d70df36b7c7dfeb78b440165d2c3035468dcb39eed0997aa371ebe2f69",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 41_182_427,
      languages = listOf("tg"),
    ),
    TINYASR_TH_LO(
      "tinyasr-th-lo",
      "TinyASR (th-lo)",
      "th-lo.tzf.gz",
      36_804_870,
      "0293cfe94a3a344c308365e348570427d6436f7bcc737da961d69eedc4c2b7d8",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 41_183_271,
      languages = listOf("th", "lo"),
    ),
    TINYASR_TK(
      "tinyasr-tk",
      "TinyASR (tk)",
      "tk.tzf.gz",
      36_778_359,
      "17c8a03f92f6a80f3d20536fea81b685b8fe801f7b2226c767cf0f27fb27c967",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 41_178_490,
      languages = listOf("tk"),
    ),
    TINYASR_TR_AZ(
      "tinyasr-tr-az",
      "TinyASR (tr-az)",
      "tr-az.tzf.gz",
      31_313_496,
      "8c24de3262e4615cb0734a32be7ebf9e48eaddf60d9a9bfd4f95d16bb0691a78",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 37_020_527,
      languages = listOf("tr", "az"),
    ),
    TINYASR_TT_BA(
      "tinyasr-tt-ba",
      "TinyASR (tt-ba)",
      "tt-ba.tzf.gz",
      37_754_681,
      "3417ec872ce7cd9fff0935534a01d788d05b66d5c3e1b6c84f2b46d020442052",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 42_248_672,
      languages = listOf("tt", "ba"),
    ),
    TINYASR_UZ(
      "tinyasr-uz",
      "TinyASR (uz)",
      "uz.tzf.gz",
      34_192_838,
      "28593eb4d94907077162a508c3953913e25ee1ae7e1c49888812e86e4a955546",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 39_151_265,
      languages = listOf("uz"),
    ),
    TINYASR_VI(
      "tinyasr-vi",
      "TinyASR (vi)",
      "vi.tzf.gz",
      36_794_068,
      "57435cb0ccc03aabd571b15fe550dcb5474f7abc75d4e7f541aaa7d5cf6d25fe",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 41_179_177,
      languages = listOf("vi"),
    ),
    TINYASR_YUE(
      "tinyasr-yue",
      "TinyASR (yue)",
      "yue.tzf.gz",
      39_728_127,
      "8e7cce5aed5c546930259bb7f0eb5073b72194c2a403775b5b30e00c32fec29e",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 44_359_429,
      languages = listOf("yue"),
    ),
    TINYASR_ZH(
      "tinyasr-zh",
      "TinyASR (zh)",
      "zh.tzf.gz",
      37_248_428,
      "533cd1ccf30fc6f4e0308dfa81f80f0323bacc51a927c1850a24e7a8e176bb59",
      TINYASR,
      engine = Engine.TINYASR,
      extraFiles = listOf(Part(SILERO_VAD_GZ, SILERO_VAD_SIZE, SILERO_VAD_SHA256, SILERO_VAD_UNCOMPRESSED_SIZE)),
      uncompressedBytes = 49_852_403,
      languages = listOf("zh"),
    );

    val url: String
      get() = source + fileName

    /** The URL of [part] of this model. */
    fun url(part: Part): String = source + part.fileName

    /** All of the model's files, its main file last, in the order they are downloaded. */
    val parts: List<Part>
      get() = extraFiles + Part(fileName, sizeBytes, sha256, uncompressedBytes)

    /** Display name for this model in [locale], localized for TinyASR language packs. */
    fun displayLabel(locale: java.util.Locale = java.util.Locale.getDefault()): String =
      if (engine == Engine.TINYASR && languages.isNotEmpty()) {
        val names = languages.joinToString(" + ") { code ->
          java.util.Locale.forLanguageTag(code).getDisplayLanguage(locale).ifBlank { code }
        }
        "TinyASR ($names)"
      } else {
        label
      }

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

  fun file(model: Model) = File(folder(model), model.fileName.removeSuffix(".gz"))

  /** The file of [part] of [model], uncompressed on disk. */
  fun file(model: Model, part: Part) = File(folder(model), part.fileName.removeSuffix(".gz"))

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

  /** The TinyASR model Dictate uses: the chosen one if downloaded, else the first. */
  fun activeTinyAsr(): Model? {
    val model = active(Engine.TINYASR, prefs.getString(DictationSettings.PREF_TINYASR_MODEL, null))
      ?: return null
    return model.takeIf { TinyAsrSupport.isSupported() }
  }

  /** The files of a TinyASR model. */
  data class TinyAsrFiles(val asr: File, val vad: File)

  fun tinyAsrFiles(model: Model): TinyAsrFiles {
    val folder = folder(model)
    return TinyAsrFiles(file(model), File(folder, SILERO_VAD))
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
        Engine.TINYASR -> activeTinyAsr()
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
      Engine.TINYASR -> DictationSettings.PREF_TINYASR_MODEL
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
    val space = spaceNeeded(model)
    if (StatFs(folder.path).availableBytes < space + space / 10) {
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
          val compressed = part.fileName.endsWith(".gz")
          val downloadTarget = if (compressed) File(target.parentFile, part.fileName) else target
          val done = before
          result =
            ModelDownloader()
              .download(
                ModelServer.url(prefs, model.url(part)),
                downloadTarget,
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
          if (compressed && !gunzip(downloadTarget, target)) {
            result = ModelDownloader.Result.Failed(ModelFiles.Failure.STORAGE)
            break
          }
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

  /** Deletes [model]'s files, any compressed/partial/temp files too, and its own folder. */
  @androidx.annotation.VisibleForTesting
  internal fun deleteFiles(model: Model) {
    for (part in model.parts) {
      val target = file(model, part)
      target.delete()
      ModelFiles.partFile(target).delete()
      File(target.parentFile, "${target.name}.tmp").delete()
      if (part.fileName.endsWith(".gz")) {
        val gz = File(target.parentFile, part.fileName)
        gz.delete()
        ModelFiles.partFile(gz).delete()
      }
    }
    if (model.extraFiles.isNotEmpty()) folder(model).delete()
  }

  /**
   * Bytes needed on disk to finish installing [model]: remaining download bytes plus the
   * uncompressed size of any `.gz` parts not yet extracted (since `gunzip` keeps both on disk).
   */
  @androidx.annotation.VisibleForTesting
  internal fun spaceNeeded(model: Model): Long =
    bytesToDownload(model) +
      model.parts.sumOf { part ->
        if (part.fileName.endsWith(".gz") && !file(model, part).isFile) part.uncompressedBytes
        else 0L
      }

  private fun gunzip(source: File, target: File): Boolean {
    val tmp = File(target.parentFile, "${target.name}.tmp")
    return try {
      GZIPInputStream(FileInputStream(source)).use { input ->
        FileOutputStream(tmp).use { output -> input.copyTo(output) }
      }
      source.delete()
      tmp.renameTo(target)
    } catch (_: IOException) {
      tmp.delete()
      source.delete()
      false
    }
  }

  /** The bytes of [model] still to download, less the files and parts of files already there. */
  @androidx.annotation.VisibleForTesting
  internal fun bytesToDownload(model: Model): Long =
    model.parts.sumOf { part ->
      val target = file(model, part)
      val downloadTarget =
        if (part.fileName.endsWith(".gz")) File(target.parentFile, part.fileName) else target
      val have = ModelFiles.partFile(downloadTarget).length()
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
    private const val SILERO_VAD_GZ = "silero_vad.onnx.gz"
    private const val SILERO_VAD = "silero_vad.onnx"
    private const val SILERO_VAD_SIZE = 1936861L
    private const val SILERO_VAD_UNCOMPRESSED_SIZE = 2204103L
    private const val SILERO_VAD_SHA256 =
      "4f4fd094f7d05a852d037c5c190c91fd2c0b87047f4f788da63ad7322e7fbc13"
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
