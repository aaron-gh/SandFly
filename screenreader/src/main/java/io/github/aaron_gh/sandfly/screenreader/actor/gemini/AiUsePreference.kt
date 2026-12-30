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
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.widget.FrameLayout
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import io.github.aaron_gh.sandfly.screenreader.BuildConfig
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.widget.KeyboardSafeEditText
import java.io.IOException
import java.util.concurrent.Executors

/**
 * A setting that chooses the AI service and model of one [AiUse], such as AI service for
 * descriptions: Same as AI services, or a service that is set up, then its model from the service's
 * list, typed, or the one in the service's settings.
 */
object AiUsePreference {
  private val executor = Executors.newSingleThreadExecutor()
  private val main = Handler(Looper.getMainLooper())

  /** Sets up [preference], titled [title], to choose the service of [use]. */
  @JvmStatic
  fun setUp(
    fragment: PreferenceFragmentCompat,
    preference: Preference,
    use: AiUse,
    @StringRes title: Int,
  ) {
    preference.setOnPreferenceClickListener {
      chooseService(fragment, preference, use, title)
      true
    }
    refresh(preference, use)
  }

  /** Shows the choice of [use] in the summary of [preference]. */
  @JvmStatic
  fun refresh(preference: Preference, use: AiUse) {
    val context = preference.context
    preference.summary = summary(context, SharedPreferencesUtils.getSharedPreferences(context), use)
  }

  fun summary(context: Context, prefs: SharedPreferences, use: AiUse): String {
    val chosen = use.chosenService(prefs) ?: return context.getString(R.string.dictation_ai_same)
    val label = context.getString(chosen.label)
    val model = use.chosenModel(prefs)
    val text =
      if (model.isEmpty()) label else context.getString(R.string.ai_use_service_model, label, model)
    return if (use.isChosenNotReady(prefs)) {
      context.getString(R.string.ai_provider_chosen_not_ready, text)
    } else {
      text
    }
  }

  private fun chooseService(
    fragment: PreferenceFragmentCompat,
    preference: Preference,
    use: AiUse,
    @StringRes title: Int,
  ) {
    val context = fragment.requireContext()
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    val chosen = use.chosenService(prefs)
    val services: List<AiProvider?> =
      listOf<AiProvider?>(null) +
        AiProvider.entries.filter { it != AiProvider.NONE && it.isOffered && it.isReady(prefs) }
    val labels =
      services.map { service ->
        if (service == null) context.getString(R.string.dictation_ai_same)
        else context.getString(service.label)
      }
    AlertDialog.Builder(context)
      .setTitle(title)
      .setSingleChoiceItems(labels.toTypedArray(), services.indexOf(chosen)) { dialog, which ->
        dialog.dismiss()
        val service = services[which]
        if (service == null || service == AiProvider.SANDFLY_PRO) {
          use.setChoice(prefs, service)
          refresh(preference, use)
        } else {
          chooseModel(fragment, use, service) { refresh(preference, use) }
        }
      }
      .setNegativeButton(android.R.string.cancel, null)
      .show()
  }

  /**
   * Lists the models of [service] once fetched; the service is used for [use] once a model is
   * chosen, and then [onChosen] runs.
   */
  fun chooseModel(
    fragment: PreferenceFragmentCompat,
    use: AiUse,
    service: AiProvider,
    onChosen: () -> Unit,
  ) {
    val context = fragment.requireContext().applicationContext
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    val address = service.addressOf(prefs)
    val keys =
      if (service == AiProvider.GEMINI) {
        GeminiApiKey.effectiveKeys(prefs, BuildConfig.GEMINI_API_KEY)
      } else {
        service.apiKeys(prefs)
      }
    Toast.makeText(context, R.string.gemini_model_loading, Toast.LENGTH_SHORT).show()
    executor.execute {
      val result = runCatching {
        ApiKeyPool.runWithKeys(
          service.id,
          keys,
          "",
          GeminiFailure::rateLimitBody,
        ) { k ->
          if (service == AiProvider.GEMINI) GeminiModel.list(k)
          else AiModels.list(service, address, k, images = use != AiUse.TRANSLATION)
        }
      }
      main.post {
        if (!fragment.isAdded) return@post
        result.exceptionOrNull()?.let { error ->
          val reason = (error as? IOException)?.message ?: error.javaClass.simpleName
          Toast.makeText(
              context,
              context.getString(R.string.gemini_model_list_failed, reason),
              Toast.LENGTH_LONG,
            )
            .show()
        }
        showModels(fragment, use, service, result.getOrNull().orEmpty(), onChosen)
      }
    }
  }

  private fun showModels(
    fragment: PreferenceFragmentCompat,
    use: AiUse,
    service: AiProvider,
    models: List<GeminiModel.Choice>,
    onChosen: () -> Unit,
  ) {
    val context = fragment.requireContext()
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    val chosen = if (use.chosenService(prefs) == service) use.chosenModel(prefs) else null
    val label = context.getString(service.label)
    val labels =
      listOf(
        context.getString(R.string.ai_use_settings_model, label),
        context.getString(R.string.ai_provider_enter_model),
      ) + models.map { if (it.name == it.id) it.id else "${it.name}, ${it.id}" }
    val checked =
      when (chosen) {
        null -> -1
        "" -> 0
        else -> models.indexOfFirst { it.id == chosen }.let { if (it < 0) 1 else it + 2 }
      }
    AlertDialog.Builder(context)
      .setTitle(context.getString(R.string.title_pref_gemini_model_of, label))
      .setSingleChoiceItems(labels.toTypedArray(), checked) { dialog, which ->
        dialog.dismiss()
        when (which) {
          0 -> {
            use.setChoice(prefs, service)
            onChosen()
          }
          1 -> askModel(fragment, use, service, chosen.orEmpty(), onChosen)
          else -> {
            use.setChoice(prefs, service, models[which - 2].id)
            onChosen()
          }
        }
      }
      .setNegativeButton(android.R.string.cancel, null)
      .show()
  }

  private fun askModel(
    fragment: PreferenceFragmentCompat,
    use: AiUse,
    service: AiProvider,
    value: String,
    onChosen: () -> Unit,
  ) {
    val context = fragment.requireContext()
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    val field =
      KeyboardSafeEditText(context).apply {
        inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
        isSingleLine = true
        setHint(R.string.ai_service_model_hint)
        setText(value)
        post { requestFocus() }
      }
    val padding = (24 * context.resources.displayMetrics.density).toInt()
    val frame =
      FrameLayout(context).apply {
        setPadding(padding, 0, padding, 0)
        addView(field)
      }
    val label = context.getString(service.label)
    AlertDialog.Builder(context)
      .setTitle(context.getString(R.string.title_pref_gemini_model_of, label))
      .setView(frame)
      .setPositiveButton(R.string.gemini_api_key_save) { _, _ ->
        use.setChoice(prefs, service, field.text.toString())
        onChosen()
      }
      .setNegativeButton(android.R.string.cancel, null)
      .show()
  }
}
