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

package io.github.aaron_gh.sandfly.screenreader.actor.gemini

import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.gemineye.api.AccessibilityTree
import io.github.aaron_gh.sandfly.gemineye.screenoverview.json.ChatHistoryItem
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiActor.ErrorReason
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiActor.FinishReason
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.screenqa.OverviewResponse

/** Called back when the Gemini model has a response */
interface GeminiResponseCallback<T> {
  fun onResponse(finishReason: FinishReason, response: T)

  fun onError(errorReason: ErrorReason)

  /**
   * Whether the text of a description is passed on as it arrives, through [onChunk], which only
   * online AI services do.
   */
  fun streams(): Boolean = false

  /** A piece of the text of the description, on the main thread, before [onResponse]. */
  fun onChunk(text: String) {}
}

/** Different commands you can send Gemini */
sealed interface GeminiCommand {

  /**
   * A common request that can be used for any Gemini action.
   *
   * @param action The action to perform.
   * @param text The text to send to Gemini.
   * @param screenshot The screenshot to send to Gemini.
   * @param manualTrigger Whether the request is triggered by user manually.
   * @param listener The listener to call back when the Gemini response is received.
   * @param history The conversation before [text], a question.
   */
  data class CommonRequest
  @JvmOverloads
  constructor(
    val action: GeminiActor.Action,
    val text: String,
    val screenshot: ByteArray,
    val manualTrigger: Boolean,
    val listener: GeminiActor.GeminiResponseListener,
    val history: List<ChatHistoryItem> = emptyList(),
  ) : GeminiCommand

  /** Generates a summary of the screen along with top actions and images */
  data class ScreenOverview(
    val screenshot: ByteArray,
    val focusedNode: AccessibilityNodeInfoCompat,
    val listener: GeminiResponseCallback<OverviewResponse>,
  ) : GeminiCommand

  data class ScreenQuery(
    val screenshot: ByteArray,
    val a11yTree: AccessibilityTree,
    val query: String,
    val chatHistory: List<ChatHistoryItem>?,
    val listener: GeminiResponseCallback<OverviewResponse>,
  ) : GeminiCommand
}
