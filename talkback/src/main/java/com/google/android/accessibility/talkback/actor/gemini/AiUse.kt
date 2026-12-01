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

package com.google.android.accessibility.talkback.actor.gemini

import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * What an AI request is for. Descriptions and translation can each have an AI service and model of
 * their own; without one, and for everything else, the AI service in use in AI services answers.
 * On-device AI, while it is on, answers every use as before.
 */
enum class AiUse(private val servicePref: String?, private val modelPref: String?) {
  /** Requests without a choice of their own, such as voice commands. */
  GENERAL(null, null),
  /** Describe image, Describe screen, questions about them and Live recognition. */
  DESCRIPTIONS("pref_ai_descriptions_service", "pref_ai_descriptions_model"),
  /** Translation with the AI service option. */
  TRANSLATION("pref_ai_translation_service", "pref_ai_translation_model");

  /** The service chosen for this use, or null for the AI service in use. */
  fun chosenService(prefs: SharedPreferences): AiProvider? =
    servicePref
      ?.let { AiProvider.of(prefs.getString(it, null)) }
      ?.takeIf { it != AiProvider.NONE && it.isOffered }

  /** The model chosen with [chosenService], or empty for the model in the service's settings. */
  fun chosenModel(prefs: SharedPreferences): String =
    if (modelPref == null || chosenService(prefs) == null) ""
    else prefs.getString(modelPref, null)?.trim().orEmpty()

  /**
   * Uses [service] with [model] for this use, or the AI service in use when [service] is null. An
   * empty [model] uses the model in the service's settings.
   */
  fun setChoice(prefs: SharedPreferences, service: AiProvider?, model: String = "") {
    if (servicePref == null || modelPref == null) return
    prefs.edit {
      if (service == null || service == AiProvider.NONE) {
        remove(servicePref)
        remove(modelPref)
      } else {
        putString(servicePref, service.id)
        val trimmed = model.trim()
        if (trimmed.isEmpty() || service == AiProvider.SANDFLY_PRO) remove(modelPref)
        else putString(modelPref, trimmed)
      }
    }
  }

  /**
   * The service requests for this use go to: the chosen one while it is set up, otherwise the AI
   * service in use.
   */
  fun provider(prefs: SharedPreferences): AiProvider {
    val chosen = chosenService(prefs)
    return if (chosen != null && chosen.isReady(prefs)) chosen else AiProvider.active(prefs)
  }

  /** Whether the chosen service can't be used, so that the AI service in use answers instead. */
  fun isChosenNotReady(prefs: SharedPreferences): Boolean =
    chosenService(prefs)?.isReady(prefs) == false

  /** The model of [provider] for this use: the chosen model with the chosen service. */
  fun model(prefs: SharedPreferences): String {
    val provider = provider(prefs)
    val own = ownModel(prefs, provider)
    return own.ifEmpty { provider.model(prefs) }
  }

  /** The Gemini models to ask, in order, when [provider] is Gemini. */
  fun geminiChain(prefs: SharedPreferences): List<String> {
    val own = ownModel(prefs, AiProvider.GEMINI)
    return if (own.isEmpty()) GeminiModel.chain(prefs)
    else listOf(own, GeminiModel.FALLBACK).distinct()
  }

  // The chosen model, while [provider] is the chosen service and in use. SandFly Pro's server
  // chooses its model.
  private fun ownModel(prefs: SharedPreferences, provider: AiProvider): String {
    val used = provider == provider(prefs) && provider == chosenService(prefs)
    return if (used && provider != AiProvider.SANDFLY_PRO) chosenModel(prefs) else ""
  }
}
