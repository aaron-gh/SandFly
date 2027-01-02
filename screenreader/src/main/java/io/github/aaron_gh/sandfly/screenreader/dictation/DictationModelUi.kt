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
import android.net.ConnectivityManager
import android.text.format.Formatter
import android.view.View
import androidx.appcompat.app.AlertDialog
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.ModelFiles
import io.github.aaron_gh.sandfly.screenreader.dictation.WhisperModels.Model
import io.github.aaron_gh.sandfly.screenreader.dictation.WhisperModels.State

/** Shared UI helpers for dictation model lists in [DictationFragment] and [TinyAsrModelsFragment]. */
internal object DictationModelUi {
  fun modelSummary(context: Context, models: WhisperModels, model: Model, state: State): String =
    when {
      state is State.Downloading && state.model == model ->
        context.getString(R.string.pref_on_device_ai_downloading, models.percent(state))
      state is State.Failed && state.model == model ->
        context.getString(errorText(state.failure))
      models.isActive(model) -> context.getString(R.string.ai_provider_in_use)
      models.isInstalled(model) ->
        "${size(context, model)}, ${context.getString(R.string.on_device_ai_tag_downloaded)}"
      else -> size(context, model)
    }

  fun onModelClicked(context: Context, models: WhisperModels, model: Model) {
    val state = models.state
    when {
      state is State.Downloading -> if (state.model == model) models.cancelDownload()
      models.isInstalled(model) -> modelActions(context, models, model)
      isMetered(context) ->
        AlertDialog.Builder(context)
          .setTitle(R.string.on_device_ai_metered_title)
          .setMessage(size(context, model))
          .setPositiveButton(R.string.on_device_ai_metered_download) { _, _ -> models.startDownload(model) }
          .setNegativeButton(R.string.on_device_ai_cancel, null)
          .show()
      else -> models.startDownload(model)
    }
  }

  private fun modelActions(context: Context, models: WhisperModels, model: Model) {
    val use = context.getString(R.string.dictation_whisper_use)
    val delete = context.getString(R.string.manage_models_delete)
    val actions = if (models.isActive(model)) arrayOf(delete) else arrayOf(use, delete)
    AlertDialog.Builder(context)
      .setTitle(model.displayLabel())
      .setItems(actions) { _, which ->
        if (actions[which] == use) {
          models.setActive(model)
        } else {
          confirmDelete(context, models, model)
        }
      }
      .setNegativeButton(R.string.on_device_ai_cancel, null)
      .show()
  }

  private fun confirmDelete(context: Context, models: WhisperModels, model: Model) {
    AlertDialog.Builder(context)
      .setTitle(context.getString(R.string.manage_models_delete_title, model.displayLabel()))
      .setMessage(context.getString(R.string.manage_models_delete_message, size(context, model)))
      .setPositiveButton(R.string.manage_models_delete) { _, _ -> models.delete(model) }
      .setNegativeButton(R.string.on_device_ai_cancel, null)
      .show()
  }

  fun announceProgress(
    context: Context,
    view: View?,
    models: WhisperModels,
    state: State,
    previousMilestone: Int,
    previousDownloading: Model?,
  ): Pair<Int, Model?> {
    if (view == null) return previousMilestone to previousDownloading
    return if (state is State.Downloading) {
      val milestone = models.percent(state) / 25 * 25
      if (milestone > previousMilestone) {
        view.announceForAccessibility(
          context.getString(R.string.on_device_ai_announce_progress, milestone)
        )
      }
      milestone to state.model
    } else {
      previousDownloading?.let {
        if (models.isInstalled(it)) {
          view.announceForAccessibility(context.getString(R.string.on_device_ai_announce_done))
        }
      }
      -1 to null
    }
  }

  fun size(context: Context, model: Model): String =
    Formatter.formatShortFileSize(context, model.totalBytes)

  private fun isMetered(context: Context): Boolean =
    (context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager)
      .isActiveNetworkMetered

  fun errorText(failure: ModelFiles.Failure): Int =
    when (failure) {
      ModelFiles.Failure.NETWORK -> R.string.on_device_ai_error_network
      ModelFiles.Failure.HTTP -> R.string.on_device_ai_error_http
      ModelFiles.Failure.SIZE_MISMATCH,
      ModelFiles.Failure.HASH_MISMATCH -> R.string.on_device_ai_error_corrupt
      ModelFiles.Failure.STORAGE -> R.string.on_device_ai_error_storage
      ModelFiles.Failure.LOW_SPACE -> R.string.on_device_ai_error_low_space
      ModelFiles.Failure.TIME_LIMIT -> R.string.on_device_ai_error_time_limit
    }
}
