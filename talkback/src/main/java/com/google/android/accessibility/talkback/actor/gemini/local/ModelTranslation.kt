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

package com.google.android.accessibility.talkback.actor.gemini.local

import android.content.Context
import android.os.SystemClock
import androidx.annotation.VisibleForTesting
import com.google.android.accessibility.talkback.translation.OnDeviceTranslation
import com.google.android.accessibility.talkback.translation.OnDeviceTranslations
import com.google.android.accessibility.talkback.translation.TranslationLanguages
import com.google.android.libraries.accessibility.utils.log.LogUtils
import java.util.Locale

/**
 * Translates for an on-device model that doesn't support the device language: the question goes
 * to the model in English, and the answer comes back in the device language, both translated on
 * the phone. Used only while the on-device model answers, its [LocalModel.languages] are known and
 * don't include the device language, and on-device translation of that language is downloaded.
 * Otherwise requests go as they are.
 */
object ModelTranslation {
  private const val TAG = "ModelTranslation"
  const val ENGLISH = "en"

  /** Translates between [language] and English for requests to the on-device model. */
  class Bridge
  internal constructor(val language: String, private val translation: OnDeviceTranslation) {
    /** Gives [done] [text] in English, or [text] itself when it can't be translated. */
    fun toEnglish(text: String, done: (String) -> Unit) = translate(text, language, ENGLISH, done)

    /** Gives [done] [text] in [language], or [text] itself when it can't be translated. */
    fun fromEnglish(text: String, done: (String) -> Unit) = translate(text, ENGLISH, language, done)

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
      if (text.isBlank()) return done(text)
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
   * language, or null. Main thread only; [done] runs on the main thread, at once when no
   * translation is needed.
   */
  @JvmStatic
  fun prepare(context: Context, done: (Bridge?) -> Unit) {
    val models = LocalModelManager.get(context)
    val language = deviceLanguage()
    val model = models.activeModel()
    if (!models.answersRequests() || !needsTranslation(model, language)) return done(null)
    val translation = OnDeviceTranslations.get()
    if (translation == null || language !in translation.languages) {
      LogUtils.i(TAG, "%s has no %s, and no on-device translation for it", model?.id, language)
      return done(null)
    }
    prepare(translation, language, model?.id, done)
  }

  @VisibleForTesting
  internal fun prepare(
    translation: OnDeviceTranslation,
    language: String,
    modelId: String?,
    done: (Bridge?) -> Unit,
  ) {
    translation.downloaded { downloaded ->
      if (language in downloaded) {
        done(Bridge(language, translation))
      } else {
        LogUtils.i(TAG, "%s has no %s, and its translation isn't downloaded", modelId, language)
        done(null)
      }
    }
  }
}
