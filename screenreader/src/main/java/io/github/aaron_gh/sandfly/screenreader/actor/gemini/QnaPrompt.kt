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
import android.content.res.Configuration
import io.github.aaron_gh.sandfly.gemineye.screenoverview.json.ChatHistoryItem
import io.github.aaron_gh.sandfly.gemineye.screenoverview.json.MessageType
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.ModelTranslation
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.ui.ImageQnaChatAdapter.ImageQnaMessage
import java.util.Locale

/** The prompt of a question about an image or the screen, with the conversation before it. */
object QnaPrompt {
  private const val TAG = "QnaPrompt"

  /**
   * The conversation to send with [question]: the first of [messages], the description, and the
   * latest pairs of a question and its answer that fit the size limit, without error messages.
   */
  @JvmStatic
  fun history(
    context: Context,
    question: String,
    messages: List<ImageQnaMessage>,
  ): List<ChatHistoryItem> {
    val first = messages.firstOrNull() ?: return emptyList()
    val errors =
      setOf(
        context.getString(R.string.image_qna_voice_input_empty),
        context.getString(R.string.image_qna_answer_unavailable),
      )
    val pairs =
      messages
        .drop(1)
        .map { it.text.orEmpty().removeSuffix("\n") }
        .chunked(2)
        .toMutableList()
    val limit = GeminiConfiguration.imageQnaQuestionSizeLimit(context)
    while (pairs.isNotEmpty() && question.length + pairs.sumOf { it.sumOf(String::length) } >= limit) {
      pairs.removeAt(0)
    }
    return buildList {
      add(ChatHistoryItem(first.text.orEmpty(), MessageType.MODEL))
      for (pair in pairs) {
        pair.forEachIndexed { i, text ->
          if (text !in errors) {
            add(ChatHistoryItem(text, if (i == 0) MessageType.USER else MessageType.MODEL))
          }
        }
      }
    }
  }

  /**
   * [question] with the instructions and [history] before it, in the language of [context], or
   * [question] alone without any history. When Language of AI answers isn't the device language,
   * an instruction names the language of the answer.
   */
  @JvmStatic
  fun build(
    context: Context,
    action: GeminiActor.Action,
    question: String,
    history: List<ChatHistoryItem>,
  ): String {
    val subject = subject(context, action, question, history)
    return build(context, action, question, history, AiAnswerLanguage.addedInstruction(context, subject))
  }

  /**
   * What the request is about, for Language of AI answers: Describe image, without a question, is
   * about the image; the rest are questions.
   */
  private fun subject(
    context: Context,
    action: GeminiActor.Action,
    question: String,
    history: List<ChatHistoryItem>,
  ): AiAnswerLanguage.Subject =
    if (
      history.isEmpty() &&
        action == GeminiActor.Action.IMAGE_DESCRIPTION &&
        question == context.getString(R.string.image_caption_with_gemini_prefix)
    ) {
      AiAnswerLanguage.Subject.IMAGE
    } else {
      AiAnswerLanguage.Subject.QUESTION
    }

  private fun build(
    context: Context,
    action: GeminiActor.Action,
    question: String,
    history: List<ChatHistoryItem>,
    languageInstruction: String?,
  ): String {
    if (history.isEmpty()) {
      return if (languageInstruction == null) question else "$question\n\n$languageInstruction"
    }
    val screen =
      action == GeminiActor.Action.SCREEN_QNA || action == GeminiActor.Action.SCREEN_DESCRIPTION
    val lines = buildList {
      add(
        context.getString(
          if (screen) R.string.screen_qna_with_history else R.string.image_qna_with_history
        )
      )
      languageInstruction?.let { add(it) }
      for (item in history) {
        val prefix =
          if (item.messageType == MessageType.USER) R.string.image_qna_question_prefix
          else R.string.image_qna_answer_prefix
        add(context.getString(prefix, item.message))
      }
      add(context.getString(R.string.image_qna_with_history_postfix))
      add(context.getString(R.string.image_qna_question_prefix, question))
      add(context.getString(R.string.image_qna_answer_prefix, ""))
    }
    return lines.joinToString("\n").also { LogUtils.v(TAG, "Prompt is %d characters", it.length) }
  }

  /**
   * Gives [done] the prompt in English: the instructions are SandFly's English ones, and the
   * question and each message are translated on their own by [bridge].
   */
  @JvmStatic
  fun buildInEnglish(
    context: Context,
    action: GeminiActor.Action,
    question: String,
    history: List<ChatHistoryItem>,
    bridge: ModelTranslation.Bridge,
    done: (String) -> Unit,
  ) {
    bridge.toEnglish(history.map { it.message } + question) { english ->
      val configuration = Configuration(context.resources.configuration)
      configuration.setLocale(Locale.ENGLISH)
      val items = history.zip(english) { item, message -> item.copy(message = message) }
      done(
        // The answer is in English, which the bridge translates.
        build(context.createConfigurationContext(configuration), action, english.last(), items, null)
      )
    }
  }
}
