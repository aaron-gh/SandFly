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

package io.github.aaron_gh.sandfly.screenreader.nvdaremote

import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.LocaleSpan
import android.text.style.TtsSpan
import java.util.Locale
import org.json.JSONArray

/**
 * Text of an NVDA speech sequence: [text] in the [language] NVDA set for it, or the default
 * language when null, spelled a character at a time when [spell].
 */
data class SpeechRun(val text: String, val language: String?, val spell: Boolean)

/**
 * NVDA's speech sequences, as NVDA Remote sends them: strings, and commands as [name, fields].
 * LangChangeCommand sets the language of the text after it, CharacterModeCommand spells it; other
 * commands, such as pitch changes, breaks, beeps and indexes, are left out.
 */
object SpeechSequence {
  private const val LANGUAGE_COMMAND = "LangChangeCommand"
  private const val CHARACTER_MODE_COMMAND = "CharacterModeCommand"

  fun parse(sequence: JSONArray): List<SpeechRun> {
    val runs = ArrayList<SpeechRun>()
    var language: String? = null
    var spell = false
    var length = 0
    for (i in 0 until minOf(sequence.length(), NvdaProtocol.MAX_SEQUENCE_ITEMS)) {
      when (val item = sequence.opt(i)) {
        is String -> {
          val text = item.trim().take(NvdaProtocol.MAX_SPEECH_CHARS - length)
          if (text.isEmpty()) continue
          length += text.length
          val last = runs.lastOrNull()
          if (last != null && last.language == language && last.spell == spell) {
            runs[runs.size - 1] = last.copy(text = last.text + " " + text)
          } else {
            runs += SpeechRun(text, language, spell)
          }
        }
        is JSONArray -> {
          val fields = item.optJSONObject(1)
          when (item.optString(0)) {
            // A null or missing language is the default language of the synthesizer.
            LANGUAGE_COMMAND ->
              language =
                fields?.opt("lang")?.let { it as? String }?.takeIf { isLanguage(it) }
            CHARACTER_MODE_COMMAND -> spell = fields?.optBoolean("state", false) == true
          }
        }
      }
    }
    return runs
  }

  /** Text for SandFly's speech: each language in a [LocaleSpan], spelled text character by character. */
  fun toSpeech(runs: List<SpeechRun>): CharSequence {
    val speech = SpannableStringBuilder()
    for (run in runs) {
      if (speech.isNotEmpty()) speech.append(' ')
      val start = speech.length
      if (run.spell) {
        val characters = spelled(run.text)
        speech.append(characters)
        speech.setSpan(
          TtsSpan.VerbatimBuilder(run.text.replace(" ", "")).build(),
          start,
          speech.length,
          Spanned.SPAN_EXCLUSIVE_EXCLUSIVE,
        )
      } else {
        speech.append(run.text)
      }
      localeOf(run.language)?.let {
        speech.setSpan(LocaleSpan(it), start, speech.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
      }
    }
    return speech
  }

  /** The characters of [text] with a space between each, so that each is spoken by itself. */
  fun spelled(text: String): String {
    val out = StringBuilder()
    var i = 0
    while (i < text.length) {
      val codePoint = text.codePointAt(i)
      i += Character.charCount(codePoint)
      if (Character.isWhitespace(codePoint)) continue
      if (out.isNotEmpty()) out.append(' ')
      out.appendCodePoint(codePoint)
    }
    return out.toString()
  }

  /** NVDA's language names, such as "en", "en_US" or "pt_BR", as a [Locale]. */
  fun localeOf(language: String?): Locale? {
    if (language == null || !isLanguage(language)) return null
    val locale = Locale.forLanguageTag(language.replace('_', '-'))
    return locale.takeIf { it.language.isNotEmpty() }
  }

  private fun isLanguage(value: String): Boolean =
    value.length in 2..16 && value.all { it.isLetterOrDigit() || it == '_' || it == '-' }
}
