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

package io.github.aaron_gh.sandfly.screenreader.actor

import io.github.aaron_gh.sandfly.utils.ocr.TesseractOcr
import java.util.Locale

/**
 * What Read text in image and Read text on screen do with an image: speak the text recognized on
 * the device, or have the AI service for descriptions transcribe it, or say that there is no text.
 */
object TextReading {
  /** The step after text recognition on the device. */
  enum class Next {
    SPEAK,
    ASK_AI,
    NO_TEXT,
  }

  /** Lines recognized with less confidence are left out, as for automatic text recognition. */
  const val MIN_CONFIDENCE = 0.3f

  /** Letters and digits, counting each ideograph as two, that make recognized text usable. */
  private const val MIN_USABLE = 2

  /** Scripts ML Kit reads. Tesseract reads others with the model of the language. */
  private val READ_SCRIPTS =
    setOf("Latn", "Hans", "Hant", "Hani", "Jpan", "Hira", "Kana", "Hrkt", "Kore", "Hang", "Deva")

  /**
   * Languages written in a script that ML Kit doesn't read and that have no Tesseract model, such
   * as Central Kurdish and Kashmiri.
   */
  private val UNREAD_LANGUAGES = setOf("ckb", "ks")

  /**
   * Whether the AI service is asked before text recognition on the device: it can be used, and a
   * language in use is written in a script the device can't read. [tesseractRead] tells whether
   * Tesseract reads a language that has a model ([TesseractOcr.modelFor]): the model is there.
   */
  @JvmStatic
  fun asksAiFirst(
    languages: List<Locale>,
    tesseractRead: (Locale) -> Boolean,
    aiAvailable: Boolean,
  ): Boolean = aiAvailable && languages.any { !readOnDevice(it, tesseractRead) }

  /** What to do with [text], recognized on the device. */
  @JvmStatic
  fun next(text: String?, aiAvailable: Boolean): Next =
    when {
      isUsable(text) -> Next.SPEAK
      aiAvailable -> Next.ASK_AI
      else -> Next.NO_TEXT
    }

  /**
   * Whether [language] is written in a script the recognizers on the device read: one ML Kit
   * reads, or one Tesseract reads when [tesseractRead] says so.
   */
  @JvmStatic
  fun readOnDevice(language: Locale, tesseractRead: (Locale) -> Boolean): Boolean {
    if (TesseractOcr.modelFor(language) != null) return tesseractRead(language)
    val script = language.script
    if (script.isNotEmpty()) return script in READ_SCRIPTS
    return language.language !in UNREAD_LANGUAGES
  }

  /**
   * Whether [text] has enough letters or digits to be read, rather than marks recognized in an
   * image without text or in a script the recognizer doesn't read.
   */
  @JvmStatic
  fun isUsable(text: String?): Boolean {
    if (text.isNullOrBlank()) return false
    var count = 0
    var i = 0
    while (i < text.length) {
      val codePoint = text.codePointAt(i)
      if (Character.isLetterOrDigit(codePoint)) {
        count += if (Character.isIdeographic(codePoint)) 2 else 1
        if (count >= MIN_USABLE) return true
      }
      i += Character.charCount(codePoint)
    }
    return false
  }
}
