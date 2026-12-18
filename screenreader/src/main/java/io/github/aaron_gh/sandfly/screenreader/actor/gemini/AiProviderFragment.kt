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

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.widget.FrameLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.net.toUri
import androidx.preference.Preference
import androidx.preference.PreferenceScreen
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySuitePreference
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.preference.base.SandFlyBaseFragment
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.widget.KeyboardSafeEditText
import java.io.IOException
import java.util.concurrent.Executors

/**
 * The settings of one AI service other than Gemini, such as Claude settings: its API key, its
 * model, and for [AiProvider.OTHER] its address. Once it is set up, it can be chosen as the AI
 * service.
 */
class AiProviderFragment : SandFlyBaseFragment() {
  private val provider: AiProvider by lazy {
    AiProvider.of(arguments?.getString(ARG_PROVIDER)) ?: AiProvider.OTHER
  }
  private val prefs by lazy { SharedPreferencesUtils.getSharedPreferences(requireContext()) }

  override fun getTitle(): CharSequence =
    getString(R.string.title_ai_provider_settings, getString(provider.label))

  override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
    // Built in code, so the device-protected settings are set here, as an XML screen does.
    preferenceManager.setStorageDeviceProtected()
    build()
  }

  private fun build() {
    val context = requireContext()
    val screen: PreferenceScreen = preferenceManager.createPreferenceScreen(context)
    if (provider == AiProvider.OTHER) {
      screen.addPreference(
        row(
          getString(R.string.ai_provider_address),
          provider.addressOf(prefs).ifEmpty { getString(R.string.ai_provider_not_set) },
        ) {
          askAddress()
        }
      )
    }
    val keys = provider.apiKeys(prefs)
    val keySummary =
      when {
        keys.size > 1 -> resources.getQuantityString(R.plurals.ai_provider_keys_set, keys.size, keys.size)
        keys.isNotEmpty() -> getString(R.string.ai_provider_set)
        else -> getString(R.string.ai_provider_not_set)
      }
    screen.addPreference(
      row(
        getString(R.string.title_pref_gemini_api_key_of, getString(provider.label)),
        keySummary,
      ) {
        askKey()
      }
    )
    // A model is chosen from the service's list, which needs its address and key.
    val missing = provider.missing(prefs)
    val canChooseModel = missing == null || missing == AiProvider.Missing.MODEL
    screen.addPreference(
      row(
        getString(R.string.title_pref_gemini_model_of, getString(provider.label)),
        if (canChooseModel) provider.model(prefs).ifEmpty { getString(R.string.ai_provider_choose_model) }
        else missingText(missing),
      ) {
        chooseModel()
      }.apply { isEnabled = canChooseModel }
    )
    preferenceScreen = screen
  }

  private fun missingText(missing: AiProvider.Missing): String =
    when (missing) {
      AiProvider.Missing.ADDRESS -> getString(R.string.ai_provider_needs_address)
      AiProvider.Missing.API_KEY -> getString(R.string.ai_provider_needs_key, getString(provider.label))
      AiProvider.Missing.MODEL -> getString(R.string.ai_provider_not_ready)
    }

  private fun row(title: CharSequence, summary: CharSequence, onClick: () -> Unit): Preference =
    AccessibilitySuitePreference(requireContext()).apply {
      isPersistent = false
      isIconSpaceReserved = false
      this.title = title
      this.summary = summary
      setOnPreferenceClickListener {
        onClick()
        true
      }
    }

  private fun field(hint: Int, value: String, inputType: Int): KeyboardSafeEditText =
    KeyboardSafeEditText(requireContext()).apply {
      this.inputType = inputType
      isSingleLine = true
      setHint(hint)
      setText(value)
      // Android offers Paste only for a field with input focus.
      post { requestFocus() }
    }

  /** [view] lined up with the dialog's message. */
  private fun padded(view: android.view.View): FrameLayout {
    val padding = (24 * resources.displayMetrics.density).toInt()
    return FrameLayout(requireContext()).apply {
      setPadding(padding, 0, padding, 0)
      addView(view)
    }
  }

  private fun askKey() {
    val editor = ApiKeyBoxes.create(requireContext(), provider.apiKeys(prefs))
    val dialog =
      AlertDialog.Builder(requireContext())
        .setTitle(getString(R.string.title_pref_gemini_api_key_of, getString(provider.label)))
        .setMessage(getString(R.string.ai_provider_key_message, getString(provider.label)))
        .setView(editor.view)
        .setPositiveButton(R.string.gemini_api_key_save) { _, _ ->
          provider.setApiKeys(prefs, editor.keys())
          AiProvider.afterSetUpChanged(prefs, provider)
          build()
        }
        .setNegativeButton(android.R.string.cancel, null)
    if (provider.keyUrl.isNotEmpty()) {
      dialog.setNeutralButton(R.string.gemini_api_key_get) { _, _ ->
        try {
          startActivity(Intent(Intent.ACTION_VIEW, provider.keyUrl.toUri()))
        } catch (e: ActivityNotFoundException) {
          // No browser.
        }
      }
    }
    dialog.show()
  }

  private fun askAddress() {
    val address =
      field(
        R.string.ai_service_address_hint,
        provider.addressOf(prefs),
        InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI,
      )
    AlertDialog.Builder(requireContext())
      .setTitle(R.string.ai_provider_address)
      .setMessage(R.string.ai_provider_address_message)
      .setView(padded(address))
      .setPositiveButton(R.string.gemini_api_key_save) { _, _ ->
        val text = address.text.toString().trim()
        if (text.isNotEmpty() && !AiService.isValidAddress(text)) {
          Toast.makeText(requireContext(), R.string.ai_service_address_invalid, Toast.LENGTH_LONG).show()
        } else {
          AiProvider.setOtherAddress(prefs, text)
          AiProvider.afterSetUpChanged(prefs, provider)
          build()
        }
      }
      .setNegativeButton(android.R.string.cancel, null)
      .show()
  }

  /**
   * Lists the service's models once they are fetched, with a way to type a model name first.
   * Nothing opens until the list is ready; when it can't be fetched, the reason is shown and a
   * field for the model name opens.
   */
  private fun chooseModel() {
    val context = requireContext().applicationContext
    val address = provider.addressOf(prefs)
    if (!AiService.isValidAddress(address)) {
      Toast.makeText(context, R.string.ai_provider_needs_address, Toast.LENGTH_LONG).show()
      return
    }
    val keys = provider.apiKeys(prefs)
    if (keys.isEmpty() && provider != AiProvider.OTHER) {
      Toast.makeText(context, getString(R.string.ai_provider_needs_key, getString(provider.label)), Toast.LENGTH_LONG)
        .show()
      return
    }
    Toast.makeText(context, R.string.gemini_model_loading, Toast.LENGTH_SHORT).show()
    executor.execute {
      val result = runCatching {
        ApiKeyPool.runWithKeys(
          provider.id,
          keys,
          "",
          GeminiFailure::rateLimitBody,
        ) { k -> AiModels.list(provider, address, k) }
      }
      main.post {
        if (!isAdded) return@post
        result.fold(
          { models -> showModels(models) },
          { error ->
            val reason = (error as? IOException)?.message ?: error.javaClass.simpleName
            Toast.makeText(context, getString(R.string.gemini_model_list_failed, reason), Toast.LENGTH_LONG).show()
            // Not every service lists its models, so the model name can still be typed.
            askModel()
          },
        )
      }
    }
  }

  private fun showModels(listed: List<GeminiModel.Choice>) {
    val chosen = provider.model(prefs)
    val models = AiModels.withChosen(listed, chosen)
    val options =
      listOf(AiModelPickerDialog.Option(ENTER_MODEL, getString(R.string.ai_provider_enter_model), fixed = true)) +
        models.map(AiModelPickerDialog::option)
    AiModelPickerDialog.show(
      requireContext(),
      getString(R.string.title_pref_gemini_model_of, getString(provider.label)),
      options,
      chosen,
    ) { option ->
      if (!isAdded) return@show
      if (option.id == ENTER_MODEL) {
        askModel()
      } else {
        provider.setModel(prefs, option.id)
        // As when the model is typed: a service set up now is used if none in use is.
        AiProvider.afterSetUpChanged(prefs, provider)
        build()
      }
    }
  }

  private fun askModel() {
    val model =
      field(
        R.string.ai_service_model_hint,
        provider.model(prefs),
        InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS,
      )
    AlertDialog.Builder(requireContext())
      .setTitle(getString(R.string.title_pref_gemini_model_of, getString(provider.label)))
      .setView(padded(model))
      .setPositiveButton(R.string.gemini_api_key_save) { _, _ ->
        provider.setModel(prefs, model.text.toString())
        AiProvider.afterSetUpChanged(prefs, provider)
        build()
      }
      .setNegativeButton(android.R.string.cancel, null)
      .show()
  }

  companion object {
    const val ARG_PROVIDER = "provider"
    /** The option that asks for a model name; no model has this ID, which has a space. */
    private const val ENTER_MODEL = " enter model"
    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
  }
}
