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

package io.github.aaron_gh.sandfly.screenreader.actor.gemini.local

import android.content.Context
import android.os.SystemClock
import androidx.annotation.VisibleForTesting
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.AiAnswerLanguage
import io.github.aaron_gh.sandfly.screenreader.translation.OnDeviceTranslation
import io.github.aaron_gh.sandfly.screenreader.translation.OnDeviceTranslations
import io.github.aaron_gh.sandfly.screenreader.translation.TranslationLanguages
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import java.util.Locale

/**
 * Translates for an on-device model that doesn't support the device language, or the language
 * chosen in Language of AI answers: the question goes to the model in English, and the answer comes
 * back in that language, both translated on the phone. Used only while the on-device model answers,
 * its [LocalModel.languages] are known and don't include one of the two languages, and on-device
 * translation of both is downloaded. Otherwise requests go as they are.
 */
object ModelTranslation {
  private const val TAG = "ModelTranslation"
  const val ENGLISH = "en"

  /**
   * Translates questions from [language] into English, and answers from English into
   * [answerLanguage], for requests to the on-device model.
   */
  class Bridge
  internal constructor(
    val language: String,
    private val translation: OnDeviceTranslation,
    val answerLanguage: String = language,
  ) {
    /** Gives [done] [text] in English, or [text] itself when it can't be translated. */
    fun toEnglish(text: String, done: (String) -> Unit) = translate(text, language, ENGLISH, done)

    /** Gives [done] [text] in [answerLanguage], or [text] itself when it can't be translated. */
    fun fromEnglish(text: String, done: (String) -> Unit) = translate(text, ENGLISH, answerLanguage, done)

    /** Gives [done] each of [texts] in English, in order. */
    fun toEnglish(texts: List<String>, done: (List<String>) -> Unit) {
      val results = ArrayList<String>(texts.size)
      fun next() {
        if (results.size == texts.size) return done(results)
        toEnglish(texts[results.size]) {
          results += it
          next()
        }
      }
      next()
    }

    private fun translate(text: String, from: String, to: String, done: (String) -> Unit) {
      if (text.isBlank() || from == to) return done(text)
      val start = SystemClock.elapsedRealtime()
      translation.translate(text, from, to) { result ->
        LogUtils.d(
          TAG,
          "%s to %s, %d characters, %d ms%s",
          from,
          to,
          text.length,
          SystemClock.elapsedRealtime() - start,
          if (result.isNullOrBlank()) ", not translated" else "",
        )
        done(if (result.isNullOrBlank()) text else result)
      }
    }
  }

  /**
   * Whether [model] needs translation for [language], a code from [TranslationLanguages]: its
   * languages are known and don't include it. English always goes as it is.
   */
  @JvmStatic
  @VisibleForTesting
  fun needsTranslation(model: LocalModel?, language: String): Boolean {
    val languages = model?.languages ?: return false
    val base = language.substringBefore('-')
    return base != ENGLISH && base !in languages
  }

  /** The device language, as a code from [TranslationLanguages]. */
  @JvmStatic
  fun deviceLanguage(): String = TranslationLanguages.of(Locale.getDefault())

  /**
   * Gives [done] a [Bridge] when the on-device model answers requests and needs one for the device
   * language or the language of its answers, or null. Main thread only; [done] runs on the main
   * thread, at once when no translation is needed.
   */
  @JvmStatic
  fun prepare(context: Context, done: (Bridge?) -> Unit) {
    val models = LocalModelManager.get(context)
    val language = deviceLanguage()
    val answer = AiAnswerLanguage.translationCode(SharedPreferencesUtils.getSharedPreferences(context))
    val model = models.activeModel()
    if (!models.answersRequests() || (!needsTranslation(model, language) && !needsTranslation(model, answer))) {
      return done(null)
    }
    val translation = OnDeviceTranslations.get()
    val missing = listOf(language, answer).firstOrNull { it != ENGLISH && (translation == null || it !in translation.languages) }
    if (translation == null || missing != null) {
      LogUtils.i(TAG, "%s has no %s, and no on-device translation for it", model?.id, missing)
      return done(null)
    }
    prepare(translation, language, model?.id, answer, done)
  }

  @VisibleForTesting
  internal fun prepare(
    translation: OnDeviceTranslation,
    language: String,
    modelId: String?,
    answerLanguage: String = language,
    done: (Bridge?) -> Unit,
  ) {
    translation.downloaded { downloaded ->
      val missing = listOf(language, answerLanguage).firstOrNull { it != ENGLISH && it !in downloaded }
      if (missing == null) {
        done(Bridge(language, translation, answerLanguage))
      } else {
        LogUtils.i(TAG, "%s has no %s, and its translation isn't downloaded", modelId, missing)
        done(null)
      }
    }
  }
}
