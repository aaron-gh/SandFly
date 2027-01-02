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

package io.github.aaron_gh.sandfly.screenreader.dictation

import android.os.Bundle
import androidx.preference.Preference
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySuitePreference
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.dictation.WhisperModels.Model
import io.github.aaron_gh.sandfly.screenreader.preference.base.SandFlyBaseFragment
import java.text.Collator
import java.util.Locale

/** TinyASR models: a row for each language pack, which downloads, stops, uses, or deletes it. */
class TinyAsrModelsFragment : SandFlyBaseFragment(R.xml.tinyasr_models_preferences) {
  private lateinit var models: WhisperModels
  private val modelPrefs = LinkedHashMap<Model, Preference>()
  private var announcedMilestone = -1
  private var downloading: Model? = null
  private val listener: () -> Unit = { if (isAdded) refresh() }

  public override fun getTitle(): CharSequence = getText(R.string.title_pref_tinyasr_models)

  override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
    super.onCreatePreferences(savedInstanceState, rootKey)
    val context = requireContext()
    models = WhisperModels.get(context)
    val locale = Locale.getDefault()
    val collator = Collator.getInstance(locale)
    val sorted =
      Model.entries
        .filter { it.engine == WhisperModels.Engine.TINYASR }
        .sortedWith(compareBy(collator) { it.displayLabel(locale) })
    for ((index, model) in sorted.withIndex()) {
      val row =
        AccessibilitySuitePreference(context).apply {
          key = "pref_dictation_whisper_${model.id}"
          isPersistent = false
          order = index
          title = model.displayLabel(locale)
          setOnPreferenceClickListener {
            DictationModelUi.onModelClicked(context, models, model)
            true
          }
        }
      preferenceScreen.addPreference(row)
      modelPrefs[model] = row
    }
  }

  override fun onStart() {
    super.onStart()
    models.addListener(listener)
    refresh()
  }

  override fun onStop() {
    models.removeListener(listener)
    super.onStop()
  }

  private fun refresh() {
    val context = requireContext()
    val state = models.state
    for ((model, row) in modelPrefs) {
      row.summary = DictationModelUi.modelSummary(context, models, model, state)
    }
    val progress =
      DictationModelUi.announceProgress(
        context,
        view,
        models,
        state,
        announcedMilestone,
        downloading,
      )
    announcedMilestone = progress.first
    downloading = progress.second
  }
}
