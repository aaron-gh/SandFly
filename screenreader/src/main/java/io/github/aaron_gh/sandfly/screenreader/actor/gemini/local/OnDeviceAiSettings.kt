/*
 * Copyright 2026 Backtalk contributors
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

package io.github.aaron_gh.sandfly.screenreader.actor.gemini.local

import android.content.SharedPreferences
import io.github.aaron_gh.sandfly.screenreader.acceleration.Accelerators

/** The settings for running Describe image and Describe screen on the phone instead of the cloud. */
object OnDeviceAiSettings {
  const val PREF_PROVIDER = "pref_on_device_ai_provider"
  const val PREF_MODEL = "pref_on_device_ai_model"
  /** On-device model for translation, in Translation settings; absent for Same as On-device AI. */
  const val PREF_TRANSLATION_MODEL = "pref_on_device_ai_translation_model"
  /** The GPU switch of earlier versions, read once to set [PREF_PROCESSOR]. */
  private const val PREF_GPU = "pref_on_device_ai_gpu"
  const val PREF_PROCESSOR = "pref_on_device_ai_processor"
  const val PREF_SHORT_PROMPTS = "pref_on_device_ai_short_prompts"
  const val PREF_TIMEOUT = "pref_on_device_ai_timeout_seconds"
  const val PREF_IGNORE_MEMORY_LIMITS = "pref_on_device_ai_ignore_memory_limits"
  /** Set once [keepLfm3WhereLfm25450mWasDeleted] has run. */
  private const val PREF_LFM25_450M_RETURNED = "pref_on_device_ai_lfm25_450m_returned"

  const val PROVIDER_CLOUD = "cloud"
  const val PROVIDER_DEVICE = "device"

  /** Android reports a little less RAM than the phone's label says, so allow for that. */
  private const val RAM_SLACK = 0.85

  fun isOnDevice(prefs: SharedPreferences): Boolean =
    prefs.getString(PREF_PROVIDER, PROVIDER_CLOUD) == PROVIDER_DEVICE

  fun setOnDevice(prefs: SharedPreferences, onDevice: Boolean) {
    prefs.edit().putString(PREF_PROVIDER, if (onDevice) PROVIDER_DEVICE else PROVIDER_CLOUD).apply()
  }

  /**
   * The model the user chose, or the model that replaced it: see [current]. When they have not
   * chosen one, this is [defaultModel] for a phone with [totalRamBytes] of RAM, or Gemma 4 E2B when
   * the RAM is not known.
   */
  fun preferredModel(
    prefs: SharedPreferences,
    totalRamBytes: Long? = null,
    isInstalled: (LocalModel) -> Boolean = { false },
  ): LocalModel =
    npuModel().takeIf { processor(prefs) == Processor.NPU }
      ?: LocalModel.fromId(prefs.getString(PREF_MODEL, null))
        ?.takeIf { it.npuChip == null && !it.translationOnly }
        ?.let { current(it, totalRamBytes, isInstalled) }
      ?: totalRamBytes?.let { defaultModel(it) }
      ?: LocalModel.E2B

  /**
   * [model], or the model that replaced it. A replaced model stays when its replacement needs more
   * memory than a phone with [totalRamBytes] of RAM has and its file is still installed. Null for a
   * replaced model with neither.
   */
  fun current(
    model: LocalModel,
    totalRamBytes: Long?,
    isInstalled: (LocalModel) -> Boolean,
  ): LocalModel? {
    val replacement = LocalModel.fromId(model.replacedBy) ?: return model
    return when {
      totalRamBytes == null || fits(replacement, totalRamBytes) -> replacement
      isInstalled(model) -> model
      else -> null
    }
  }

  /** Whether a phone with [totalRamBytes] of RAM has enough memory for [model]. */
  fun fits(model: LocalModel, totalRamBytes: Long): Boolean =
    totalRamBytes >= model.minTotalRamBytes * RAM_SLACK

  /**
   * Whether a model file of [modelBytes] can load now, with [availableBytes] of memory free, as
   * Android counts it. A model that loads into less memory than its own size pushes the phone so low
   * that Android stops apps, and in the end the model itself.
   */
  fun hasFreeMemoryFor(modelBytes: Long, availableBytes: Long, lowMemory: Boolean): Boolean =
    !lowMemory && availableBytes >= modelBytes

  /**
   * The models to offer on a phone with [totalRamBytes] of RAM: the ones that fit, any that are
   * already on the phone, so that they can still be chosen or deleted, and [replacedInUse].
   */
  fun modelsFor(totalRamBytes: Long, isInstalled: (LocalModel) -> Boolean): List<LocalModel> =
    LocalModel.choices.filter { fits(it, totalRamBytes) || isInstalled(it) } +
      replacedInUse(totalRamBytes, isInstalled)

  /**
   * The models that only translate to offer in On-device model for translation on a phone with
   * [totalRamBytes] of RAM: the ones that fit and any that are already on the phone.
   */
  fun translationOnlyModelsFor(
    totalRamBytes: Long,
    isInstalled: (LocalModel) -> Boolean,
  ): List<LocalModel> =
    LocalModel.translationOnlyChoices.filter { fits(it, totalRamBytes) || isInstalled(it) }

  /**
   * The replaced models that stay in use on a phone with [totalRamBytes] of RAM, as [current] keeps
   * them: installed, with a replacement that needs more memory. They are listed so that the one in
   * use shows as chosen.
   */
  fun replacedInUse(totalRamBytes: Long, isInstalled: (LocalModel) -> Boolean): List<LocalModel> =
    LocalModel.entries.filter {
      it.npuChip == null && it.replacedBy != null && current(it, totalRamBytes, isInstalled) == it
    }

  /**
   * The model to use when the user has not chosen one: Gemma 4 E2B when it fits, otherwise the
   * largest model that fits, preferring ones that are not experimental.
   */
  fun defaultModel(totalRamBytes: Long): LocalModel {
    if (fits(LocalModel.E2B, totalRamBytes)) {
      return LocalModel.E2B
    }
    return LocalModel.choices
      .filter { fits(it, totalRamBytes) }
      .sortedWith(compareBy<LocalModel> { it.experimental }.thenByDescending { it.sizeBytes })
      .firstOrNull() ?: LocalModel.E2B
  }

  fun setPreferredModel(prefs: SharedPreferences, model: LocalModel) {
    prefs.edit().putString(PREF_MODEL, model.id).apply()
  }

  /**
   * The model chosen in On-device model for translation, or the model that replaced it, while it is
   * installed. Null for Same as On-device AI, and for a chosen model that is no longer installed, so
   * that translation uses the model of On-device AI.
   */
  fun translationModel(
    prefs: SharedPreferences,
    totalRamBytes: Long? = null,
    isInstalled: (LocalModel) -> Boolean,
  ): LocalModel? =
    LocalModel.fromId(prefs.getString(PREF_TRANSLATION_MODEL, null))
      ?.takeIf { it.npuChip == null }
      ?.let { current(it, totalRamBytes, isInstalled) }
      ?.takeIf(isInstalled)

  /** Uses [model] for translation, or the model of On-device AI when it is null. */
  fun setTranslationModel(prefs: SharedPreferences, model: LocalModel?) {
    val editor = prefs.edit()
    if (model == null) editor.remove(PREF_TRANSLATION_MODEL)
    else editor.putString(PREF_TRANSLATION_MODEL, model.id)
    editor.apply()
  }

  /** Whether [model] is the one chosen in On-device model for translation, installed or not. */
  fun isTranslationModel(prefs: SharedPreferences, model: LocalModel): Boolean =
    prefs.getString(PREF_TRANSLATION_MODEL, null) == model.id

  /**
   * LFM2.5-VL 450M was replaced by LFM3-VL 2B for a while: a choice of it showed LFM3-VL 2B, and
   * downloading LFM3-VL 2B deleted the 450M file. Now that 450M is offered again, a phone where
   * that happened keeps LFM3-VL 2B chosen instead of the deleted 450M. Runs once.
   */
  fun keepLfm3WhereLfm25450mWasDeleted(
    prefs: SharedPreferences,
    isInstalled: (LocalModel) -> Boolean,
  ) {
    if (prefs.getBoolean(PREF_LFM25_450M_RETURNED, false)) return
    val editor = prefs.edit().putBoolean(PREF_LFM25_450M_RETURNED, true)
    val lfm25 = LocalModel.fromId("lfm25-vl-450m")
    val lfm3 = LocalModel.fromId("lfm3-vl-2b")
    if (
      lfm25 != null &&
        lfm3 != null &&
        prefs.getString(PREF_MODEL, null) == lfm25.id &&
        !isInstalled(lfm25) &&
        isInstalled(lfm3)
    ) {
      editor.putString(PREF_MODEL, lfm3.id)
    }
    editor.apply()
  }

  /** The processors a model can run on. */
  enum class Processor(val id: String) {
    CPU("cpu"),
    /** The GPU, through OpenCL. */
    GPU("gpu"),
    /** The NPU of a Google Tensor or Snapdragon chip, with the model built for it. */
    NPU("npu"),
  }

  /** The processors this phone has: the CPU, and the GPU and NPU when models can run on them. */
  fun availableProcessors(): List<Processor> =
    listOfNotNull(
      Processor.CPU,
      Processor.GPU.takeIf { Accelerators.hasOpenCl },
      Processor.NPU.takeIf { npuModel() != null },
    )

  /** The processor the user chose, or the CPU when this phone doesn't have it. */
  fun processor(prefs: SharedPreferences): Processor {
    val chosen =
      Processor.entries.firstOrNull { it.id == prefs.getString(PREF_PROCESSOR, null) }
        ?: if (prefs.getBoolean(PREF_GPU, false)) Processor.GPU else Processor.CPU
    return chosen.takeIf { it in availableProcessors() } ?: Processor.CPU
  }

  fun setProcessor(prefs: SharedPreferences, processor: Processor) {
    prefs.edit().putString(PREF_PROCESSOR, processor.id).remove(PREF_GPU).apply()
  }

  /** The model built for this phone's NPU, or null when it has none that a model is built for. */
  fun npuModel(): LocalModel? =
    Accelerators.npuChip?.let { chip -> LocalModel.entries.firstOrNull { it.npuChip == chip } }

  /** Whether Describe screen asks for less detail, to answer sooner. Off keeps the full prompt. */
  fun shortPrompts(prefs: SharedPreferences): Boolean = prefs.getBoolean(PREF_SHORT_PROMPTS, false)

  fun setShortPrompts(prefs: SharedPreferences, short: Boolean) {
    prefs.edit().putBoolean(PREF_SHORT_PROMPTS, short).apply()
  }

  /**
   * Whether to let the user choose a model that needs more memory than the phone has, and load it
   * without checking for free memory. A developer setting, to test what happens when Android stops
   * the model.
   */
  fun ignoreMemoryLimits(prefs: SharedPreferences): Boolean =
    prefs.getBoolean(PREF_IGNORE_MEMORY_LIMITS, false)

  /** How long to wait for an answer, in seconds, that the user can pick from. */
  val TIMEOUT_CHOICES_SECONDS = listOf(60, 120, 180, 300, 600)

  /** The cloud gives up after 35 seconds, which a model on the phone often cannot meet. */
  const val DEFAULT_TIMEOUT_SECONDS = 180

  fun timeoutSeconds(prefs: SharedPreferences): Int =
    prefs.getInt(PREF_TIMEOUT, DEFAULT_TIMEOUT_SECONDS).takeIf { it in TIMEOUT_CHOICES_SECONDS }
      ?: DEFAULT_TIMEOUT_SECONDS

  fun setTimeoutSeconds(prefs: SharedPreferences, seconds: Int) {
    prefs.edit().putInt(PREF_TIMEOUT, seconds).apply()
  }

  /** Why a phone can or cannot run on-device AI. */
  enum class Support {
    OK,
    /** The model library only ships for 64-bit ARM. */
    UNSUPPORTED_CPU,
    NOT_ENOUGH_RAM,
  }

  fun support(model: LocalModel, totalRamBytes: Long, supportedAbis: List<String>): Support =
    when {
      "arm64-v8a" !in supportedAbis -> Support.UNSUPPORTED_CPU
      !fits(model, totalRamBytes) -> Support.NOT_ENOUGH_RAM
      else -> Support.OK
    }
}
