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

import android.content.Context
import android.content.SharedPreferences
import android.icu.text.ListFormatter
import android.net.ConnectivityManager
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import android.text.InputType
import android.text.format.Formatter
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.preference.EditTextPreference
import androidx.preference.Preference
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySuitePreference
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySuitePreferenceCategory
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.AiProvider
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.LocalModelManager
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.ModelFiles
import io.github.aaron_gh.sandfly.screenreader.dictation.DictationSettings.Recognition
import io.github.aaron_gh.sandfly.screenreader.dictation.WhisperModels.Model
import io.github.aaron_gh.sandfly.screenreader.dictation.WhisperModels.State
import io.github.aaron_gh.sandfly.screenreader.preference.base.SandFlyBaseFragment
import io.github.aaron_gh.sandfly.screenreader.translation.TranslationLanguages
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import java.util.Locale

/**
 * Dictation settings: how speech is recognized, the Whisper, GigaAM and Parakeet models for
 * recognition on the phone, and the AI service that corrects dictation.
 */
class DictationFragment : SandFlyBaseFragment(R.xml.dictation_preferences) {
  private lateinit var prefs: SharedPreferences
  private lateinit var models: WhisperModels
  private lateinit var recognitionPref: Preference
  private lateinit var aiServicePref: Preference
  private lateinit var languagesPref: Preference
  private lateinit var googleDownloadPref: Preference
  private val modelPrefs = mutableMapOf<Model, Preference>()
  private var whisperProcessorPref: Preference? = null
  private var announcedMilestone = -1
  private var downloading: Model? = null

  private val listener: () -> Unit = { if (isAdded) refresh() }
  // The rows of the user's own model files, by engine.
  private val customModelPrefs = mutableMapOf<WhisperModels.Engine, Preference>()
  // The engines whose model file of the user's is being copied in.
  private val copyingCustom = mutableSetOf<WhisperModels.Engine>()

  public override fun getTitle(): CharSequence = getText(R.string.title_pref_dictation)

  override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
    super.onCreatePreferences(savedInstanceState, rootKey)
    val context = requireContext()
    prefs = SharedPreferencesUtils.getSharedPreferences(context)
    models = WhisperModels.get(context)
    recognitionPref = onClick("pref_dictation_recognition_choice") { chooseRecognition() }
    aiServicePref = onClick("pref_dictation_ai_service_choice") { chooseAiService() }
    languagesPref = onClick("pref_dictation_languages_choice") { chooseLanguages() }
    setUpCorrectionPrompt()
    googleDownloadPref =
      onClick("pref_dictation_google_download") {
        GoogleSpeechLanguages.download(requireContext())
      }
    if (!WhisperEngines.isAvailable()) return
    // Made here, since the settings filter removes categories that are empty in the XML.
    val category =
      AccessibilitySuitePreferenceCategory(context).apply {
        key = "pref_dictation_whisper_models"
        order = 3
        setTitle(R.string.title_pref_whisper_models)
      }
    preferenceScreen.addPreference(category)
    val gigaamCategory =
      AccessibilitySuitePreferenceCategory(context).apply {
        key = "pref_dictation_gigaam_models"
        order = 3
        setTitle(R.string.title_pref_gigaam_models)
      }
    preferenceScreen.addPreference(gigaamCategory)
    val parakeetCategory =
      AccessibilitySuitePreferenceCategory(context).apply {
        key = "pref_dictation_parakeet_models"
        order = 3
        setTitle(R.string.title_pref_parakeet_models)
      }
    // Only on phones that can run Parakeet.
    val parakeet = ParakeetSupport.isSupported(context)
    if (parakeet) preferenceScreen.addPreference(parakeetCategory)
    val tinyAsrCategory =
      AccessibilitySuitePreferenceCategory(context).apply {
        key = "pref_dictation_tinyasr_models"
        order = 3
        setTitle(R.string.title_pref_tinyasr_models)
      }
    val tinyAsr = WhisperEngines.tinyAsrAvailable()
    if (tinyAsr) preferenceScreen.addPreference(tinyAsrCategory)
    for (model in Model.entries) {
      if (model.engine == WhisperModels.Engine.PARAKEET && !parakeet) continue
      if (model.engine == WhisperModels.Engine.TINYASR && !tinyAsr) continue
      val row =
        AccessibilitySuitePreference(context).apply {
          key = "pref_dictation_whisper_${model.id}"
          isPersistent = false
          title = model.label
          setOnPreferenceClickListener {
            onModelClicked(model)
            true
          }
        }
      when (model.engine) {
        WhisperModels.Engine.WHISPER -> category
        WhisperModels.Engine.GIGAAM -> gigaamCategory
        WhisperModels.Engine.PARAKEET -> parakeetCategory
        WhisperModels.Engine.TINYASR -> tinyAsrCategory
      }.addPreference(row)
      modelPrefs[model] = row
    }
    category.addPreference(
      customModelRow(context, WhisperModels.Engine.WHISPER, "pref_dictation_whisper_custom")
    )
    gigaamCategory.addPreference(
      customModelRow(context, WhisperModels.Engine.GIGAAM, "pref_dictation_gigaam_custom")
    )
    // Only phones whose GPU Whisper can use have a choice.
    if (WhisperEngines.gpuAvailable()) {
      whisperProcessorPref =
        AccessibilitySuitePreference(context).apply {
          key = "pref_dictation_whisper_processor"
          isPersistent = false
          setTitle(R.string.pref_on_device_ai_processor)
          setOnPreferenceClickListener {
            chooseWhisperProcessor()
            true
          }
        }
      category.addPreference(whisperProcessorPref!!)
    }
  }

  /**
   * Shows the correction prompt, or the built-in one while the setting is empty, which the text
   * field starts with. Saving the built-in prompt unchanged, or nothing, keeps the built-in one.
   */
  private fun setUpCorrectionPrompt() {
    val preference =
      findPreference<EditTextPreference>(getString(R.string.pref_dictation_correction_prompt_key))
        ?: return
    preference.setSummaryProvider {
      (it as EditTextPreference).text?.takeIf { text -> text.isNotBlank() }
        ?: AiDictation.DEFAULT_INSTRUCTIONS
    }
    preference.setOnBindEditTextListener { edit ->
      edit.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
      if (edit.text.isNullOrBlank()) edit.setText(AiDictation.DEFAULT_INSTRUCTIONS)
    }
    preference.setOnPreferenceChangeListener { pref, value ->
      val text = (value as String).trim()
      if (text == AiDictation.DEFAULT_INSTRUCTIONS || text.isEmpty()) {
        (pref as EditTextPreference).text = ""
        false
      } else {
        true
      }
    }
  }

  /** The row of the user's own model file of [engine]. */
  private fun customModelRow(context: Context, engine: WhisperModels.Engine, rowKey: String): Preference =
    AccessibilitySuitePreference(context)
      .apply {
        key = rowKey
        isPersistent = false
        setTitle(R.string.title_pref_whisper_custom_model)
        setOnPreferenceClickListener {
          onCustomModelClicked(engine)
          true
        }
      }
      .also { customModelPrefs[engine] = it }

  /** Chooses a model file of the user's own for [engine], or offers to use, replace or delete it. */
  private fun onCustomModelClicked(engine: WhisperModels.Engine) {
    if (engine in copyingCustom) return
    val name = models.customName(engine)
    if (name == null) {
      chooseCustomModel(engine)
      return
    }
    val use = getString(R.string.dictation_whisper_use)
    val replace = getString(R.string.whisper_custom_model_replace)
    val delete = getString(R.string.manage_models_delete)
    val actions =
      if (models.isCustomActive(engine)) arrayOf(replace, delete) else arrayOf(use, replace, delete)
    AlertDialog.Builder(requireContext())
      .setTitle(name)
      .setItems(actions) { _, which ->
        when (actions[which]) {
          use -> models.useCustom(engine)
          replace -> chooseCustomModel(engine)
          else -> models.deleteCustom(engine)
        }
      }
      .setNegativeButton(R.string.on_device_ai_cancel, null)
      .show()
  }

  private fun chooseCustomModel(engine: WhisperModels.Engine) {
    try {
      val picker = if (engine == WhisperModels.Engine.GIGAAM) pickCustomGigaam else pickCustomModel
      picker.launch(arrayOf("*/*"))
    } catch (e: android.content.ActivityNotFoundException) {
      toast(getString(R.string.on_device_ai_error_storage))
    }
  }

  private val pickCustomModel = customModelPicker(WhisperModels.Engine.WHISPER)
  private val pickCustomGigaam = customModelPicker(WhisperModels.Engine.GIGAAM)

  /** Copies in the file the user picks as their own model file of [engine]. */
  private fun customModelPicker(engine: WhisperModels.Engine) =
    registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri == null || !isAdded) return@registerForActivityResult
      val context = requireContext()
      var name = uri.lastPathSegment.orEmpty()
      var size = -1L
      try {
        context.contentResolver
          .query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)
          ?.use { cursor ->
            if (cursor.moveToFirst()) {
              cursor.getString(0)?.let { name = it }
              if (!cursor.isNull(1)) size = cursor.getLong(1)
            }
          }
      } catch (e: RuntimeException) {
        // The name and size are only for the list and the space check.
      }
      copyingCustom += engine
      refresh()
      models.importCustom(context, uri, name, size, engine) { failure ->
        copyingCustom -= engine
        if (!isAdded) return@importCustom
        refresh()
        failure?.let {
          toast(
            getString(
              when (it) {
                WhisperModels.ImportFailure.NOT_A_MODEL ->
                  if (engine == WhisperModels.Engine.GIGAAM) R.string.gigaam_custom_model_not_gigaam
                  else R.string.whisper_custom_model_not_whisper
                WhisperModels.ImportFailure.LOW_SPACE -> R.string.on_device_ai_error_low_space
                WhisperModels.ImportFailure.STORAGE -> R.string.on_device_ai_error_storage
              }
            )
          )
        }
      }
    }

  private fun toast(text: String) {
    android.widget.Toast.makeText(requireContext(), text, android.widget.Toast.LENGTH_LONG).show()
  }

  private fun chooseWhisperProcessor() {
    val labels = arrayOf(getString(R.string.processor_cpu), getString(R.string.processor_gpu))
    AlertDialog.Builder(requireContext())
      .setTitle(R.string.pref_on_device_ai_processor)
      .setSingleChoiceItems(labels, if (DictationSettings.whisperOnGpu(prefs)) 1 else 0) { dialog, which ->
        dialog.dismiss()
        DictationSettings.setWhisperOnGpu(prefs, which == 1)
        refresh()
      }
      .setNegativeButton(R.string.on_device_ai_cancel, null)
      .show()
  }

  override fun onStart() {
    super.onStart()
    models.addListener(listener)
    refresh()
    GoogleSpeechLanguages.refresh(requireContext()) { if (isAdded) refresh() }
  }

  override fun onStop() {
    models.removeListener(listener)
    super.onStop()
  }

  private fun refresh() {
    val context = requireContext()
    recognitionPref.summary = recognitionSummary(context)
    googleDownloadPref.title =
      getString(R.string.dictation_google_download, Locale.getDefault().displayLanguage)
    // Only with a Gemini API key, which Rambler needs.
    findPreference<Preference>(DictationSettings.PREF_RAMBLER_LIVE)?.isVisible =
      DictationSettings.ramblerKey(prefs).isNotEmpty()
    // Only Google speech recognition takes these.
    val google =
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        DictationSettings.googleInstalled(context)
    findPreference<Preference>(DictationSettings.PREF_PUNCTUATION)?.isVisible = google
    findPreference<Preference>(DictationSettings.PREF_BLOCK_OFFENSIVE)?.isVisible = google
    googleDownloadPref.isVisible =
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        DictationSettings.googleInstalled(context) &&
        GoogleSpeechLanguages.hasPhoneLanguage() == false
    val state = models.state
    for ((model, row) in modelPrefs) {
      row.summary =
        when {
          state is State.Downloading && state.model == model ->
            getString(R.string.pref_on_device_ai_downloading, models.percent(state))
          state is State.Failed && state.model == model -> getString(errorText(state.failure))
          models.isActive(model) -> getString(R.string.ai_provider_in_use)
          models.isInstalled(model) ->
            "${size(model)}, ${getString(R.string.on_device_ai_tag_downloaded)}"
          else -> size(model)
        }
    }
    for ((engine, row) in customModelPrefs) {
      val name = models.customName(engine)
      row.summary =
        when {
          engine in copyingCustom -> getString(R.string.whisper_custom_model_copying)
          name == null ->
            getString(
              if (engine == WhisperModels.Engine.GIGAAM) R.string.gigaam_custom_model_choose
              else R.string.whisper_custom_model_choose
            )
          models.isCustomActive(engine) -> "$name, ${getString(R.string.ai_provider_in_use)}"
          else -> "$name, " + Formatter.formatShortFileSize(context, models.customFile(engine).length())
        }
    }
    aiServicePref.summary = aiServiceSummary(context)
    val languages = DictationSettings.languages(prefs)
    languagesPref.summary =
      if (languages.isEmpty()) getString(R.string.translation_untranslated_none)
      else
        ListFormatter.getInstance()
          .format(DictationLanguages.sorted(languages).map { TranslationLanguages.name(it) })
    whisperProcessorPref?.summary =
      getString(if (DictationSettings.whisperOnGpu(prefs)) R.string.processor_gpu else R.string.processor_cpu)
    announceProgress(state)
  }

  private fun recognitionSummary(context: Context): String {
    val chosen = DictationSettings.recognition(prefs)
    val effective = DictationSettings.effectiveRecognition(context, prefs)
    return when {
      chosen == Recognition.AUTOMATIC ->
        getString(R.string.dictation_recognition_automatic_using, recognitionLabel(effective))
      chosen == effective -> recognitionLabel(chosen)
      // Only Russian uses it, which may not be the phone's language.
      chosen == Recognition.GIGAAM ->
        if (models.activeGigaamFile() != null) {
          recognitionLabel(chosen)
        } else {
          getString(R.string.dictation_gigaam_needs_model)
        }
      // Only its languages use it, which may not include the phone's. On a phone that can't run
      // it, such as after a restore from another phone, the choice works as Automatic.
      chosen == Recognition.PARAKEET && !ParakeetSupport.isSupported(context) ->
        getString(R.string.dictation_recognition_automatic_using, recognitionLabel(effective))
      chosen == Recognition.PARAKEET ->
        if (models.activeParakeet() != null) {
          recognitionLabel(chosen)
        } else {
          getString(R.string.dictation_parakeet_needs_model)
        }
      chosen == Recognition.TINYASR && !WhisperEngines.tinyAsrAvailable() ->
        getString(R.string.dictation_recognition_automatic_using, recognitionLabel(effective))
      chosen == Recognition.TINYASR ->
        if (models.activeTinyAsr() != null) {
          recognitionLabel(chosen)
        } else {
          getString(R.string.dictation_tinyasr_needs_model)
        }
      chosen == Recognition.GOOGLE -> getString(R.string.dictation_google_unavailable)
      chosen == Recognition.RAMBLER -> getString(R.string.dictation_rambler_needs_key)
      else -> getString(R.string.dictation_whisper_needs_model)
    }
  }

  private fun recognitionLabel(recognition: Recognition): String =
    getString(
      when (recognition) {
        Recognition.AUTOMATIC -> R.string.dictation_recognition_automatic
        Recognition.GOOGLE -> R.string.dictation_recognition_google
        Recognition.RAMBLER -> R.string.dictation_recognition_rambler
        Recognition.WHISPER -> R.string.dictation_recognition_whisper
        Recognition.GIGAAM -> R.string.dictation_recognition_gigaam
        Recognition.PARAKEET -> R.string.dictation_recognition_parakeet
        Recognition.TINYASR -> R.string.dictation_recognition_tinyasr
        Recognition.ANDROID -> R.string.dictation_recognition_android
      }
    )

  private fun chooseRecognition() {
    val onPhone =
      setOf(Recognition.WHISPER, Recognition.GIGAAM, Recognition.PARAKEET, Recognition.TINYASR)
    val parakeet = ParakeetSupport.isSupported(requireContext())
    val tinyAsr = WhisperEngines.tinyAsrAvailable()
    val choices =
      Recognition.entries.filter {
        (it !in onPhone || WhisperEngines.isAvailable()) &&
          (it != Recognition.PARAKEET || parakeet) &&
          (it != Recognition.TINYASR || tinyAsr)
      }
    AlertDialog.Builder(requireContext())
      .setTitle(R.string.title_pref_dictation_recognition)
      .setSingleChoiceItems(
        choices.map { recognitionLabel(it) }.toTypedArray(),
        choices.indexOf(DictationSettings.recognition(prefs)),
      ) { dialog, which ->
        dialog.dismiss()
        DictationSettings.setRecognition(prefs, choices[which])
        refresh()
      }
      .setNegativeButton(R.string.on_device_ai_cancel, null)
      .show()
  }

  private fun chooseLanguages() {
    val languages = DictationLanguages.sorted()
    val chosen = DictationSettings.languages(prefs).toMutableSet()
    AlertDialog.Builder(requireContext())
      .setTitle(R.string.title_pref_dictation_languages)
      .setMultiChoiceItems(
        languages.map { TranslationLanguages.name(it) }.toTypedArray(),
        languages.map { it in chosen }.toBooleanArray(),
      ) { _, which, checked ->
        if (checked) chosen += languages[which] else chosen -= languages[which]
      }
      .setPositiveButton(R.string.gemini_api_key_save) { _, _ ->
        DictationSettings.setLanguages(prefs, chosen)
        refresh()
      }
      .setNegativeButton(R.string.on_device_ai_cancel, null)
      .show()
  }

  /** [DictationSettings.AI_SAME], the services that are set up, and on-device AI when installed. */
  private fun aiServiceChoices(context: Context): List<String> =
    buildList {
      add(DictationSettings.AI_SAME)
      AiProvider.entries
        .filter { it != AiProvider.NONE && it.isReady(prefs) }
        .forEach { add(it.id) }
      if (LocalModelManager.get(context).isReady()) add(DictationSettings.AI_DEVICE)
    }

  private fun aiServiceLabel(service: String): String =
    when (service) {
      DictationSettings.AI_SAME -> getString(R.string.dictation_ai_same)
      DictationSettings.AI_DEVICE -> getString(R.string.title_pref_on_device_ai)
      else -> AiProvider.of(service)?.let { getString(it.label) } ?: service
    }

  private fun aiServiceSummary(context: Context): String {
    val label = aiServiceLabel(DictationSettings.aiService(prefs))
    return if (DictationSettings.correctingService(context, prefs) == null) {
      getString(R.string.ai_provider_chosen_not_ready, label)
    } else {
      label
    }
  }

  private fun chooseAiService() {
    val context = requireContext()
    val choices = aiServiceChoices(context)
    AlertDialog.Builder(context)
      .setTitle(R.string.title_pref_dictation_ai_service)
      .setSingleChoiceItems(
        choices.map { aiServiceLabel(it) }.toTypedArray(),
        choices.indexOf(DictationSettings.aiService(prefs)),
      ) { dialog, which ->
        dialog.dismiss()
        DictationSettings.setAiService(prefs, choices[which])
        refresh()
      }
      .setNegativeButton(R.string.on_device_ai_cancel, null)
      .show()
  }

  private fun onModelClicked(model: Model) {
    val state = models.state
    when {
      state is State.Downloading -> if (state.model == model) models.cancelDownload()
      models.isInstalled(model) -> modelActions(model)
      isMetered() ->
        AlertDialog.Builder(requireContext())
          .setTitle(R.string.on_device_ai_metered_title)
          .setMessage(size(model))
          .setPositiveButton(R.string.on_device_ai_metered_download) { _, _ -> models.startDownload(model) }
          .setNegativeButton(R.string.on_device_ai_cancel, null)
          .show()
      else -> models.startDownload(model)
    }
  }

  /** Offers to use or delete a downloaded model. */
  private fun modelActions(model: Model) {
    val use = getString(R.string.dictation_whisper_use)
    val delete = getString(R.string.manage_models_delete)
    val actions = if (models.isActive(model)) arrayOf(delete) else arrayOf(use, delete)
    AlertDialog.Builder(requireContext())
      .setTitle(model.label)
      .setItems(actions) { _, which ->
        if (actions[which] == use) {
          models.setActive(model)
        } else {
          confirmDelete(model)
        }
      }
      .setNegativeButton(R.string.on_device_ai_cancel, null)
      .show()
  }

  private fun confirmDelete(model: Model) {
    AlertDialog.Builder(requireContext())
      .setTitle(getString(R.string.manage_models_delete_title, model.label))
      .setMessage(getString(R.string.manage_models_delete_message, size(model)))
      .setPositiveButton(R.string.manage_models_delete) { _, _ -> models.delete(model) }
      .setNegativeButton(R.string.on_device_ai_cancel, null)
      .show()
  }

  /** Speaks each quarter of the download and its end, because the numbers change silently. */
  private fun announceProgress(state: State) {
    val view = view ?: return
    if (state is State.Downloading) {
      val milestone = models.percent(state) / 25 * 25
      if (milestone > announcedMilestone) {
        view.announceForAccessibility(getString(R.string.on_device_ai_announce_progress, milestone))
      }
      announcedMilestone = milestone
      downloading = state.model
    } else {
      downloading?.let {
        if (models.isInstalled(it)) {
          view.announceForAccessibility(getString(R.string.on_device_ai_announce_done))
        }
      }
      announcedMilestone = -1
      downloading = null
    }
  }

  private fun size(model: Model): String =
    Formatter.formatShortFileSize(requireContext(), model.totalBytes)

  private fun isMetered(): Boolean =
    (requireContext().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager)
      .isActiveNetworkMetered

  private fun errorText(failure: ModelFiles.Failure) =
    when (failure) {
      ModelFiles.Failure.NETWORK -> R.string.on_device_ai_error_network
      ModelFiles.Failure.HTTP -> R.string.on_device_ai_error_http
      ModelFiles.Failure.SIZE_MISMATCH,
      ModelFiles.Failure.HASH_MISMATCH -> R.string.on_device_ai_error_corrupt
      ModelFiles.Failure.STORAGE -> R.string.on_device_ai_error_storage
      ModelFiles.Failure.LOW_SPACE -> R.string.on_device_ai_error_low_space
      ModelFiles.Failure.TIME_LIMIT -> R.string.on_device_ai_error_time_limit
    }

  private fun onClick(key: String, action: () -> Unit): Preference =
    findPreference<Preference>(key)!!.apply {
      setOnPreferenceClickListener {
        action()
        true
      }
    }
}
