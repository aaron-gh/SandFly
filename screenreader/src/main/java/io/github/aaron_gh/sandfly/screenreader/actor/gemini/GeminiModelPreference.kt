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

import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import io.github.aaron_gh.sandfly.screenreader.BuildConfig
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import java.io.IOException
import java.util.concurrent.Executors

/**
 * The "Gemini model" preference in Automatic descriptions settings: Automatic, or one of the models
 * the user's key can use, listed by Google when the setting is opened.
 */
object GeminiModelPreference {
  private val executor = Executors.newSingleThreadExecutor()
  private val main = Handler(Looper.getMainLooper())

  /** Sets up the primary and fallback model preferences, if the [fragment] has them. */
  @JvmStatic
  fun setUp(fragment: PreferenceFragmentCompat) {
    val primary = fragment.findPreference<Preference>(GeminiModel.PREF_KEY)
    val fallback = fragment.findPreference<Preference>(GeminiModel.FALLBACK_PREF_KEY)
    if (primary == null && fallback == null) return
    updateSummaries(primary, fallback)
    primary?.setOnPreferenceClickListener {
      choose(fragment, primary, fallback, isFallback = false)
      true
    }
    fallback?.setOnPreferenceClickListener {
      choose(fragment, primary, fallback, isFallback = true)
      true
    }
  }

  private fun updateSummaries(primary: Preference?, fallback: Preference?) {
    val context = (primary ?: fallback)?.context ?: return
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    primary?.summary = primarySummary(context, prefs)
    fallback?.summary = fallbackSummary(context, prefs)
  }

  internal fun primarySummary(context: android.content.Context, prefs: android.content.SharedPreferences): String {
    val chosen = GeminiModel.chosen(prefs)
    val fallbackAutomatic = GeminiModel.fallback(prefs).isEmpty()
    return when {
      chosen.isEmpty() && fallbackAutomatic ->
        context.getString(R.string.summary_pref_gemini_model_automatic)
      chosen.isEmpty() ->
        context.getString(R.string.summary_pref_gemini_model_no_fallback)
      fallbackAutomatic ->
        context.getString(R.string.summary_pref_gemini_model_chosen, chosen)
      else -> chosen
    }
  }

  internal fun fallbackSummary(context: android.content.Context, prefs: android.content.SharedPreferences): String {
    val fb = GeminiModel.fallback(prefs)
    return when (fb) {
      "" -> context.getString(R.string.summary_pref_gemini_fallback_model_automatic)
      GeminiModel.FALLBACK_NONE -> context.getString(R.string.ai_provider_none)
      else -> fb
    }
  }

  private fun choose(
    fragment: PreferenceFragmentCompat,
    primary: Preference?,
    fallback: Preference?,
    isFallback: Boolean,
  ) {
    val context = fragment.requireContext().applicationContext
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    val keys = GeminiApiKey.effectiveKeys(prefs, BuildConfig.GEMINI_API_KEY)
    if (keys.isEmpty()) {
      if (isFallback) {
        showChoices(fragment, primary, fallback, emptyList(), isFallback = true)
      } else {
        Toast.makeText(context, R.string.gemini_model_needs_key, Toast.LENGTH_LONG).show()
      }
      return
    }
    Toast.makeText(context, R.string.gemini_model_loading, Toast.LENGTH_SHORT).show()
    executor.execute {
      val result = runCatching {
        ApiKeyPool.runWithKeys(
          AiProvider.GEMINI.id,
          keys,
          "",
          GeminiFailure::rateLimitBody,
        ) { k -> GeminiModel.list(k) }
      }
      main.post {
        if (!fragment.isAdded) return@post
        result.fold(
          { models -> showChoices(fragment, primary, fallback, models, isFallback) },
          { error ->
            val reason = (error as? IOException)?.message ?: error.javaClass.simpleName
            Toast.makeText(context, context.getString(R.string.gemini_model_list_failed, reason), Toast.LENGTH_LONG)
              .show()
            if (isFallback) {
              showChoices(fragment, primary, fallback, emptyList(), isFallback = true)
            }
          },
        )
      }
    }
  }

  private fun showChoices(
    fragment: PreferenceFragmentCompat,
    primary: Preference?,
    fallback: Preference?,
    listed: List<GeminiModel.Choice>,
    isFallback: Boolean,
  ) {
    val context = fragment.requireContext()
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    val current = if (isFallback) GeminiModel.fallback(prefs) else GeminiModel.chosen(prefs)
    val chosenForList = if (current == GeminiModel.FALLBACK_NONE) "" else current
    val models = AiModels.withChosen(listed, chosenForList)
    val fixed =
      listOf(AiModelPickerDialog.Option("", context.getString(R.string.gemini_model_automatic), fixed = true)) +
        if (isFallback) {
          listOf(
            AiModelPickerDialog.Option(
              GeminiModel.FALLBACK_NONE,
              context.getString(R.string.ai_provider_none),
              fixed = true,
            )
          )
        } else {
          emptyList()
        }
    AiModelPickerDialog.show(
      context,
      context.getString(
        if (isFallback) R.string.title_pref_gemini_fallback_model else R.string.title_pref_gemini_model
      ),
      fixed + models.map(AiModelPickerDialog::option),
      current,
    ) { option ->
      if (isFallback) GeminiModel.setFallback(prefs, option.id) else GeminiModel.setChosen(prefs, option.id)
      updateSummaries(primary, fallback)
    }
  }
}
