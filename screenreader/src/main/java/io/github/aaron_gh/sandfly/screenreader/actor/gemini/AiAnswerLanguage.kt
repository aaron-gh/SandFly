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

package io.github.aaron_gh.sandfly.screenreader.actor.gemini

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import io.github.aaron_gh.sandfly.screenreader.translation.TranslationLanguages
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import java.util.Locale

/**
 * The Language of AI answers setting, and the language part of every AI prompt that names the
 * language of its answer: the device language, the language of the question or of the text the
 * request is about, or a chosen language. AI translation isn't covered; it has its own target.
 */
object AiAnswerLanguage {
  const val KEY = "pref_ai_answer_language"

  /** The setting's value for the device language, the default. */
  const val DEVICE = "device"

  /** The setting's value for the language of the question, or of the text the request is about. */
  const val SOURCE = "source"

  /**
   * What a request is about, for [SOURCE]: the language of its question, or of the text on the
   * screen or in an image.
   */
  enum class Subject {
    /** A question or request the user wrote or said. */
    QUESTION,
    /** A spoken command. */
    COMMAND,
    /** The screen, without a question. */
    SCREEN,
    /** An image, without a question. */
    IMAGE,
    /** Camera frames, with or without a question. */
    CAMERA,
  }

  /** The setting: [DEVICE], [SOURCE] or a language code of [TranslationLanguages]. */
  @JvmStatic
  fun setting(prefs: SharedPreferences): String {
    val value = prefs.getString(KEY, null)
    return when (value) {
      null, DEVICE -> DEVICE
      SOURCE -> SOURCE
      else -> TranslationLanguages.normalize(value) ?: DEVICE
    }
  }

  @JvmStatic
  fun set(prefs: SharedPreferences, value: String) {
    prefs.edit { if (value == DEVICE) remove(KEY) else putString(KEY, value) }
  }

  /** The chosen language code, or null for [DEVICE] and [SOURCE]. */
  @JvmStatic
  fun chosen(prefs: SharedPreferences): String? = setting(prefs).takeUnless { it == DEVICE || it == SOURCE }

  /**
   * The language an answer translated on the phone is translated into, as a code of
   * [TranslationLanguages]: the chosen one, or the device language.
   */
  @JvmStatic
  fun translationCode(prefs: SharedPreferences): String = chosen(prefs) ?: TranslationLanguages.of(Locale.getDefault())

  /** The language of answers about [subject], in English words for a prompt, such as "German". */
  @JvmStatic
  @JvmOverloads
  fun phrase(context: Context, subject: Subject, device: Locale = Locale.getDefault()): String =
    phrase(setting(SharedPreferencesUtils.getSharedPreferences(context)), subject, device)

  /** [phrase] for the setting [setting]. */
  @JvmStatic
  @JvmOverloads
  fun phrase(setting: String, subject: Subject, device: Locale = Locale.getDefault()): String {
    val deviceName = device.getDisplayLanguage(Locale.ENGLISH).ifEmpty { "English" }
    return when (setting) {
      DEVICE -> deviceName
      SOURCE ->
        when (subject) {
          Subject.QUESTION -> "the language of the question"
          Subject.COMMAND -> "the language of the command"
          Subject.SCREEN -> "the language of the text on the screen, or $deviceName when the screen has no text"
          Subject.IMAGE -> "the language of the text in the image, or $deviceName when the image has no text"
          Subject.CAMERA ->
            "the language of the question when there is one, otherwise the language of the text in the image, " +
              "or $deviceName when the image has no text"
        }
      else -> TranslationLanguages.name(setting, Locale.ENGLISH)
    }
  }

  /**
   * The instruction for prompts that left the language to the model before this setting, such as
   * Describe image and questions about an image: null for [DEVICE], which keeps them as they were.
   */
  @JvmStatic
  fun addedInstruction(context: Context, subject: Subject): String? {
    val setting = setting(SharedPreferencesUtils.getSharedPreferences(context))
    return if (setting == DEVICE) null else "Write all text in ${phrase(setting, subject)}."
  }

  /**
   * The language the SandFly Pro agent writes to the person in, as the locale it sends: the
   * device's language tag, the chosen language, or for [SOURCE] that of the request. The server
   * keeps 35 characters of it and names it in the prompt as "(language …)".
   */
  @JvmStatic
  fun agentLocale(context: Context): String =
    when (val setting = setting(SharedPreferencesUtils.getSharedPreferences(context))) {
      DEVICE -> Locale.getDefault().toLanguageTag()
      SOURCE -> "same as the request"
      else -> setting
    }
}
