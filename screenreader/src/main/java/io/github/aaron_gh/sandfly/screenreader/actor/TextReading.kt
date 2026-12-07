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

import io.github.aaron_gh.sandfly.utils.ocr.LanguageTextRecognizer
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

  /** Scripts the recognizers on the device read, apart from Cyrillic, which needs its model. */
  private val READ_SCRIPTS =
    setOf("Latn", "Hans", "Hant", "Hani", "Jpan", "Hira", "Kana", "Hrkt", "Kore", "Hang", "Deva")

  /** Languages written in a script that no recognizer on the device reads, such as Arabic. */
  private val UNREAD_LANGUAGES =
    setOf(
      // Arabic script.
      "ar", "fa", "ur", "ps", "sd", "ug", "ckb", "ks",
      // Hebrew script.
      "he", "iw", "yi",
      // Scripts of South and Southeast Asia other than Devanagari.
      "th", "lo", "km", "my", "bn", "as", "ta", "te", "kn", "ml", "gu", "pa", "or", "si",
      // Other scripts.
      "el", "hy", "ka", "am", "ti", "bo", "dz", "dv",
    )

  /**
   * Whether the AI service is asked before text recognition on the device: it can be used, and a
   * language in use is written in a script the device can't read. [cyrillicRead] tells whether the
   * model of a language written in Cyrillic is there.
   */
  @JvmStatic
  fun asksAiFirst(
    languages: List<Locale>,
    cyrillicRead: (Locale) -> Boolean,
    aiAvailable: Boolean,
  ): Boolean = aiAvailable && languages.any { !readOnDevice(it, cyrillicRead) }

  /** What to do with [text], recognized on the device. */
  @JvmStatic
  fun next(text: String?, aiAvailable: Boolean): Next =
    when {
      isUsable(text) -> Next.SPEAK
      aiAvailable -> Next.ASK_AI
      else -> Next.NO_TEXT
    }

  /** Whether [language] is written in a script the recognizers on the device read. */
  @JvmStatic
  fun readOnDevice(language: Locale, cyrillicRead: (Locale) -> Boolean): Boolean {
    val script = language.script
    if (script == "Cyrl") return cyrillicRead(language)
    if (script.isNotEmpty()) return script in READ_SCRIPTS
    if (language.language in UNREAD_LANGUAGES) return false
    if (LanguageTextRecognizer.scriptOf(language) == LanguageTextRecognizer.Script.CYRILLIC) {
      return cyrillicRead(language)
    }
    return true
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
