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

package io.github.aaron_gh.sandfly.screenreader.translation

import java.util.Locale
import org.json.JSONException
import org.json.JSONObject

/** The prompt that asks an AI model for a translation, and the reading of its answer. */
object AiTranslationPrompt {
  /**
   * Asks for [text] in [to], from [from] or a language the model detects. With [second], text that
   * is already in [to] is translated into [second] instead, in the same request.
   */
  fun prompt(text: String, from: String?, to: String, second: String?): String = buildString {
    append("Translate the text below into ").append(english(to)).append(". ")
    if (from != null) append("The text is in ").append(english(from)).append(". ")
    if (second != null) {
      append("If the text is already in ").append(english(to)).append(", translate it into ")
      append(english(second)).append(" instead. ")
    }
    append("Keep names, numbers and the meaning; add no notes or explanations. ")
    append("Answer with JSON only: {\"from\": \"<ISO 639-1 code of the language of the text>\", ")
    append("\"to\": \"<ISO 639-1 code of the language you translated into>\", ")
    append("\"translation\": \"<the translation>\"}\n\nText:\n")
    append(text)
  }

  /**
   * The translation in [answer]. A model that answers without JSON, as small on-device models can,
   * gives its whole answer as the translation, into [to].
   */
  fun parse(answer: String, to: String): Translation {
    val start = answer.indexOf('{')
    val end = answer.lastIndexOf('}')
    if (start in 0 until end) {
      try {
        val json = JSONObject(answer.substring(start, end + 1))
        val translation = json.optString("translation").trim()
        if (translation.isNotEmpty()) {
          return Translation(
            translation,
            TranslationLanguages.normalize(json.optString("from")),
            TranslationLanguages.normalize(json.optString("to")) ?: to,
          )
        }
      } catch (e: JSONException) {
        // Read as plain text below.
      }
    }
    return Translation(answer.trim(), null, to)
  }

  /**
   * The longest text for a model that only translates. Its 4,096 tokens hold the prompt and the
   * answer, which is about as long as the text.
   */
  const val TRANSLATION_MODEL_MAX_TEXT = 1_500

  /**
   * Asks a model that only translates, such as Hy-MT3, for [text] in [to], with its publisher's
   * prompt: in English with the language's English name, or in Chinese for Chinese.
   */
  fun translationModelPrompt(text: String, to: String): String =
    when (to) {
      TranslationLanguages.CHINESE_SIMPLIFIED -> chinesePrompt("中文", text)
      TranslationLanguages.CHINESE_TRADITIONAL -> chinesePrompt("繁体中文", text)
      else ->
        "Translate the following text into ${english(to)}. Note that you should only output the " +
          "translated result without any additional explanation:\n\n$text"
    }

  private fun chinesePrompt(language: String, text: String): String =
    "将以下文本翻译为$language，注意只需要输出翻译后的结果，不要额外解释：\n\n$text"

  /** The translation in the answer of a model that only translates: the whole answer. */
  fun parseTranslationModel(answer: String, from: String?, to: String): Translation =
    Translation(answer.trim(), from, to)

  private fun english(code: String): String = TranslationLanguages.name(code, Locale.ENGLISH)
}
