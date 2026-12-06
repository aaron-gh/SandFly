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

import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.preference.Preference
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.preference.base.SandFlyBaseFragment
import io.github.aaron_gh.sandfly.screenreader.translation.TranslationLanguages
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import java.util.Locale

/**
 * AI services: the AI service in use, the settings of each service, such as its API key and model,
 * the language of AI answers, and the on-device model.
 */
class AiServicesFragment : SandFlyBaseFragment(R.xml.ai_services_preferences) {

  public override fun getTitle(): CharSequence = getText(R.string.title_pref_category_ai_services)

  override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
    super.onCreatePreferences(savedInstanceState, rootKey)
    AiProviderPreferences.setUp(this)
    findPreference<Preference>(KEY_ANSWER_LANGUAGE)?.setOnPreferenceClickListener {
      chooseAnswerLanguage()
      true
    }
    showAnswerLanguage()
  }

  override fun onResume() {
    super.onResume()
    AiProviderPreferences.refresh(this)
  }

  private fun deviceLabel(): String =
    getString(R.string.translation_device_language, TranslationLanguages.name(TranslationLanguages.of(Locale.getDefault())))

  private fun showAnswerLanguage() {
    val setting = AiAnswerLanguage.setting(SharedPreferencesUtils.getSharedPreferences(requireContext()))
    findPreference<Preference>(KEY_ANSWER_LANGUAGE)?.summary =
      when (setting) {
        AiAnswerLanguage.DEVICE -> deviceLabel()
        AiAnswerLanguage.SOURCE -> getString(R.string.ai_answer_language_source)
        else -> TranslationLanguages.name(setting)
      }
  }

  /** Device language, Language of the question or text, then every language by name. */
  private fun chooseAnswerLanguage() {
    val prefs = SharedPreferencesUtils.getSharedPreferences(requireContext())
    val values = listOf(AiAnswerLanguage.DEVICE, AiAnswerLanguage.SOURCE) + TranslationLanguages.sorted()
    val labels =
      listOf(deviceLabel(), getString(R.string.ai_answer_language_source)) +
        values.drop(2).map { TranslationLanguages.name(it) }
    AlertDialog.Builder(requireContext())
      .setTitle(R.string.title_pref_ai_answer_language)
      .setSingleChoiceItems(labels.toTypedArray(), values.indexOf(AiAnswerLanguage.setting(prefs))) { dialog, which ->
        dialog.dismiss()
        AiAnswerLanguage.set(prefs, values[which])
        showAnswerLanguage()
      }
      .setNegativeButton(android.R.string.cancel, null)
      .show()
  }

  private companion object {
    const val KEY_ANSWER_LANGUAGE = "pref_ai_answer_language_choice"
  }
}
