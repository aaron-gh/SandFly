/*
 * Copyright (C) 2025 The Android Open Source Project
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

package io.github.aaron_gh.sandfly.screenreader.actor.gemini.ui

import android.content.Context
import io.github.aaron_gh.sandfly.screenreader.Pipeline.FeedbackReturner
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiActor.Action
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.ui.ImageQnaChatAdapter.ImageQnaMessage
import io.github.aaron_gh.sandfly.screenreader.imagecaption.ImageCaptionUtils
import io.github.aaron_gh.sandfly.screenreader.imagecaption.Result

/**
 * Controller for the Image Q&A chatting UI.
 *
 * @param context
 * @param pipeline
 * @param descriptionResults A list of image description, OCR, and icon descriptions. The list may
 *   contain null items if not available. Image description should be first.
 */
class ImageQnAChatController(
  context: Context,
  pipeline: FeedbackReturner,
  action: Action,
  descriptionResults: List<Result?>,
) : BaseQnAChatController(context, pipeline, action) {

  init {
    addNewMessage(
      isLoading = false,
      // TODO: replace this with a custom message type that shows a separate layout
      //  holding all the fields
      ImageQnaMessage(ImageQnaChatAdapter.TYPE_MODEL_MESSAGE).apply {
        text = descriptionText(descriptionResults)
      },
    )
  }

  /**
   * Replaces the description, the first message, as when a description that streamed in is
   * complete, so that questions about it have all of it.
   */
  fun replaceDescription(descriptionResults: List<Result?>) {
    val state = uiState.value as? UiState.Chatting ?: return
    val first = state.messages.firstOrNull() ?: return
    val replaced =
      ImageQnaMessage(ImageQnaChatAdapter.TYPE_MODEL_MESSAGE)
        .apply { text = descriptionText(descriptionResults) }
        .setThumbUp(first.isThumbUp)
        .setThumbDown(first.isThumbDown)
    _uiState.value = UiState.Chatting(listOf(replaced) + state.messages.drop(1), state.isLoading)
  }

  private fun descriptionText(descriptionResults: List<Result?>): String =
    descriptionResults
      .filterNotNull()
      .mapNotNull { result ->
        val resultText = result.text()
        if (resultText.isNullOrBlank()) return@mapNotNull null

        return@mapNotNull when (result.type()) {
          // this always comes first, so it doesn't need a header
          ImageCaptionUtils.CaptionType.IMAGE_DESCRIPTION -> resultText
          ImageCaptionUtils.CaptionType.OCR ->
            context.getString(R.string.detailed_image_description_ocr_result, resultText)
          ImageCaptionUtils.CaptionType.ICON_LABEL ->
            context.getString(R.string.detailed_image_description_icon_result, resultText)
          ImageCaptionUtils.CaptionType.SCREEN_OVERVIEW -> resultText
        }
      }
      .joinToString("\n\n")
}
