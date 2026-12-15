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

import android.content.Context
import android.content.SharedPreferences
import android.os.UserManager
import androidx.core.content.edit
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.AiProvider
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.AiUse
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.LocalModel
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.LocalModelManager
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.OnDeviceAiSettings
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils

/**
 * One entry of Translation service: what translates. It is kept in three settings, which a choice
 * always writes together: [TranslationSettings.PREF_SERVICE], the model in
 * [OnDeviceAiSettings.PREF_TRANSLATION_MODEL] and the service of [AiUse.TRANSLATION]. The last two
 * are set only for the AI choices, and at most one of them.
 */
sealed interface TranslationChoice {
  /** ML Kit on the phone. */
  data object MlKit : TranslationChoice

  /** A model of on-device AI, with or without Use on-device AI. */
  data class Model(val model: LocalModel) : TranslationChoice

  /** What AI services use, which is the model of On-device AI while it answers requests. */
  data object SameAsAiServices : TranslationChoice

  /** An AI service that is set up, with [model], or the model in its settings when empty. */
  data class Provider(val provider: AiProvider, val model: String = "") : TranslationChoice

  /** Google Cloud Translation, DeepL, Microsoft Translator or LibreTranslate. */
  data class Web(val service: TranslationService) : TranslationChoice

  companion object {
    /** Set once [migrate] has run. */
    const val PREF_MIGRATED = "pref_translation_service_list_migrated"

    /** The choice that the settings hold. */
    fun current(prefs: SharedPreferences, onDeviceAvailable: Boolean): TranslationChoice =
      when (val service = TranslationSettings.service(prefs, onDeviceAvailable)) {
        TranslationService.ON_DEVICE -> MlKit
        TranslationService.AI -> {
          val model =
            LocalModel.fromId(prefs.getString(OnDeviceAiSettings.PREF_TRANSLATION_MODEL, null))
              ?.takeIf { it.npuChip == null }
              // The model that replaced it, which translation uses.
              ?.let { OnDeviceAiSettings.current(it, null) { false } ?: it }
          val provider = AiUse.TRANSLATION.chosenService(prefs)
          when {
            model != null -> Model(model)
            provider != null -> Provider(provider, AiUse.TRANSLATION.chosenModel(prefs))
            else -> SameAsAiServices
          }
        }
        else -> Web(service)
      }

    /** Makes [choice] the one in use. */
    fun set(prefs: SharedPreferences, choice: TranslationChoice) {
      val service =
        when (choice) {
          MlKit -> TranslationService.ON_DEVICE
          is Web -> choice.service
          else -> TranslationService.AI
        }
      TranslationSettings.setService(prefs, service)
      OnDeviceAiSettings.setTranslationModel(prefs, (choice as? Model)?.model)
      if (choice is Provider) {
        AiUse.TRANSLATION.setChoice(prefs, choice.provider, choice.model)
      } else {
        AiUse.TRANSLATION.setChoice(prefs, null)
      }
    }

    /**
     * Runs [migrate] with what this phone's on-device AI does now. Not before the phone is first
     * unlocked, when the model files can't be seen.
     */
    fun migrate(context: Context) {
      val prefs = SharedPreferencesUtils.getSharedPreferences(context)
      if (prefs.getBoolean(PREF_MIGRATED, false)) return
      if (context.getSystemService(UserManager::class.java)?.isUserUnlocked != true) return
      migrate(prefs, onDeviceAiAnswered = LocalModelManager.get(context).answersRequests())
    }

    /**
     * Turns the three translation settings of earlier versions into the one choice that was in
     * use, once. Translation service AI service used: a model that only translates when one was
     * chosen; otherwise, while on-device AI answered requests ([onDeviceAiAnswered]), the model
     * chosen for translation or else the model of On-device AI; otherwise AI service for
     * translation. A model chosen for translation that wasn't used is forgotten, and so is AI
     * service for translation while on-device AI answered.
     */
    fun migrate(prefs: SharedPreferences, onDeviceAiAnswered: Boolean) {
      if (prefs.getBoolean(PREF_MIGRATED, false)) return
      val model = LocalModel.fromId(prefs.getString(OnDeviceAiSettings.PREF_TRANSLATION_MODEL, null))
      val modelUsed = model != null && (model.translationOnly || onDeviceAiAnswered)
      if (!modelUsed) OnDeviceAiSettings.setTranslationModel(prefs, null)
      if (modelUsed || onDeviceAiAnswered) AiUse.TRANSLATION.setChoice(prefs, null)
      prefs.edit { putBoolean(PREF_MIGRATED, true) }
    }
  }
}
