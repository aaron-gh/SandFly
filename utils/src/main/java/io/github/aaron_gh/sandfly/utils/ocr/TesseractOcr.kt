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

package io.github.aaron_gh.sandfly.utils.ocr

import android.content.Context
import java.io.File
import java.util.Locale

/**
 * Where the Tesseract models for text recognition are kept, and which one a language uses. ML Kit
 * reads Latin letters, Chinese, Devanagari, Japanese and Korean; [LanguageTextRecognizer] reads
 * the other scripts that a model here covers, such as Cyrillic, Arabic, Hebrew, Greek and Thai,
 * with Tesseract ([LanguageTextRecognizer.Script.TESSERACT]) once the model of the language is
 * downloaded.
 *
 * Models are Tesseract's `tessdata_fast` files, `<code>.traineddata`, in the app's no-backup files,
 * which the `:mlkit` process, where Tesseract runs, shares.
 */
object TesseractOcr {
  /** The model of Latin letters, which is used with the model of the language when it is there. */
  const val LATIN_MODEL = "eng"

  /** The model of languages written in Cyrillic that have none of their own. */
  const val CYRILLIC_MODEL = "rus"

  const val MODEL_SUFFIX = ".traineddata"

  /** The directory that Tesseract is given; it reads the models from [tessdataDir]. */
  @JvmStatic fun dataDir(context: Context): File = File(context.noBackupFilesDir, "tesseract")

  @JvmStatic fun tessdataDir(context: Context): File = File(dataDir(context), "tessdata")

  @JvmStatic
  fun modelFile(context: Context, model: String): File = File(tessdataDir(context), model + MODEL_SUFFIX)

  /** Whether [model] is downloaded. Partial downloads have another name, so they aren't counted. */
  @JvmStatic fun isInstalled(context: Context, model: String): Boolean = modelFile(context, model).isFile

  /**
   * The Tesseract model of [language], [CYRILLIC_MODEL] for another language written in Cyrillic,
   * or null for a language that has no model, such as one ML Kit reads.
   */
  @JvmStatic
  fun modelFor(language: Locale): String? {
    val code = language.language
    val script = language.script
    MODELS[code]?.let { entry ->
      val matches = if (script.isEmpty()) !entry.scriptRequired else script == entry.script
      if (matches) return entry.model
    }
    if (script == CYRILLIC || (script.isEmpty() && code in OTHER_CYRILLIC)) return CYRILLIC_MODEL
    return null
  }

  /** The models Tesseract loads for [model]: with Latin letters too, when that model is there. */
  @JvmStatic
  fun languages(model: String, latinInstalled: Boolean): String =
    if (latinInstalled && model != LATIN_MODEL) "$model+$LATIN_MODEL" else model

  /** Whether [languages], as Tesseract takes them, names only models SandFly downloads. */
  @JvmStatic
  fun isValidLanguages(languages: String): Boolean {
    val models = languages.split('+')
    return models.size in 1..2 && models.all { it == LATIN_MODEL || it in KNOWN_MODELS }
  }

  /** The BCP 47 tag of the language of [model], as ML Kit gives recognized languages. */
  @JvmStatic
  fun languageOf(model: String): String =
    MODELS.entries.firstOrNull { it.value.model == model }?.key ?: "und"

  private const val CYRILLIC = "Cyrl"

  /**
   * A language's model and the ISO 15924 code of the script it reads. With [scriptRequired], the
   * language is written in another script unless its locale names this one.
   */
  private class Entry(val model: String, val script: String, val scriptRequired: Boolean = false)

  /**
   * ISO 639 codes of the languages that have a model, to the model. Hebrew and Yiddish have their
   * old codes too, which Locale gives on some Android versions.
   */
  private val MODELS: Map<String, Entry> =
    linkedMapOf(
      // Cyrillic.
      "ru" to Entry("rus", CYRILLIC),
      "uk" to Entry("ukr", CYRILLIC),
      "be" to Entry("bel", CYRILLIC),
      "bg" to Entry("bul", CYRILLIC),
      "sr" to Entry("srp", CYRILLIC),
      "mk" to Entry("mkd", CYRILLIC),
      "kk" to Entry("kaz", CYRILLIC),
      "ky" to Entry("kir", CYRILLIC),
      "tg" to Entry("tgk", CYRILLIC),
      "mn" to Entry("mon", CYRILLIC),
      "tt" to Entry("tat", CYRILLIC),
      // Written in Latin letters unless the locale says Cyrl.
      "uz" to Entry("uzb_cyrl", CYRILLIC, scriptRequired = true),
      "az" to Entry("aze_cyrl", CYRILLIC, scriptRequired = true),
      // Arabic script.
      "ar" to Entry("ara", "Arab"),
      "fa" to Entry("fas", "Arab"),
      "ur" to Entry("urd", "Arab"),
      "ps" to Entry("pus", "Arab"),
      "sd" to Entry("snd", "Arab"),
      "ug" to Entry("uig", "Arab"),
      // Hebrew script.
      "he" to Entry("heb", "Hebr"),
      "iw" to Entry("heb", "Hebr"),
      "yi" to Entry("yid", "Hebr"),
      "ji" to Entry("yid", "Hebr"),
      // Scripts of South and Southeast Asia other than Devanagari.
      "bn" to Entry("ben", "Beng"),
      "as" to Entry("asm", "Beng"),
      "pa" to Entry("pan", "Guru"),
      "gu" to Entry("guj", "Gujr"),
      "or" to Entry("ori", "Orya"),
      "ta" to Entry("tam", "Taml"),
      "te" to Entry("tel", "Telu"),
      "kn" to Entry("kan", "Knda"),
      "ml" to Entry("mal", "Mlym"),
      "si" to Entry("sin", "Sinh"),
      "th" to Entry("tha", "Thai"),
      "lo" to Entry("lao", "Laoo"),
      "km" to Entry("khm", "Khmr"),
      "my" to Entry("mya", "Mymr"),
      "bo" to Entry("bod", "Tibt"),
      "dz" to Entry("dzo", "Tibt"),
      "dv" to Entry("div", "Thaa"),
      // Other scripts.
      "el" to Entry("ell", "Grek"),
      "hy" to Entry("hye", "Armn"),
      "ka" to Entry("kat", "Geor"),
      "am" to Entry("amh", "Ethi"),
      "ti" to Entry("tir", "Ethi"),
      "syr" to Entry("syr", "Syrc"),
      "chr" to Entry("chr", "Cher"),
      "iu" to Entry("iku", "Cans"),
    )

  /** Languages written in Cyrillic that have no model of their own, so use [CYRILLIC_MODEL]. */
  private val OTHER_CYRILLIC = setOf("ba", "cv", "ce", "os", "sah")

  private val KNOWN_MODELS: Set<String> = MODELS.values.mapTo(HashSet()) { it.model }
}
