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

import io.github.aaron_gh.sandfly.gemineye.screenoverview.json.ChatHistoryItem
import io.github.aaron_gh.sandfly.gemineye.screenoverview.json.MessageType
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.ModelTranslation
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.ModelTranslationTest
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ru")
class QnaPromptTest {
  private val context = RuntimeEnvironment.getApplication()
  private val history =
    listOf(
      ChatHistoryItem("Кот на диване.", MessageType.MODEL),
      ChatHistoryItem("Какого он цвета?", MessageType.USER),
      ChatHistoryItem("Рыжий.", MessageType.MODEL),
    )

  @Test
  fun thePromptHasTheInstructionsTheConversationAndTheQuestion() {
    assertEquals(
      context.getString(R.string.image_qna_with_history) +
        "\nМОДЕЛЬ: Кот на диване.\nПОЛЬЗОВАТЕЛЬ: Какого он цвета?\nМОДЕЛЬ: Рыжий.\n" +
        context.getString(R.string.image_qna_with_history_postfix) +
        "\nПОЛЬЗОВАТЕЛЬ: Он спит?\nМОДЕЛЬ: ",
      QnaPrompt.build(context, GeminiActor.Action.IMAGE_QNA, "Он спит?", history),
    )
  }

  @Test
  fun aQuestionWithoutAConversationGoesAlone() {
    assertEquals(
      "Кто это?",
      QnaPrompt.build(context, GeminiActor.Action.IMAGE_QNA, "Кто это?", emptyList()),
    )
  }

  @Test
  fun languageOfAiAnswersAddsAnInstructionUnlessItIsTheDeviceLanguage() {
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    try {
      AiAnswerLanguage.set(prefs, AiAnswerLanguage.SOURCE)
      val describe = context.getString(R.string.image_caption_with_gemini_prefix)
      assertEquals(
        "$describe\n\nWrite all text in the language of the text in the image, or Russian when the image has no text.",
        QnaPrompt.build(context, GeminiActor.Action.IMAGE_DESCRIPTION, describe, emptyList()),
      )
      assertEquals(
        "Кто это?\n\nWrite all text in the language of the question.",
        QnaPrompt.build(context, GeminiActor.Action.IMAGE_QNA, "Кто это?", emptyList()),
      )
      AiAnswerLanguage.set(prefs, "fa")
      assertTrue(
        QnaPrompt.build(context, GeminiActor.Action.IMAGE_QNA, "Он спит?", history)
          .startsWith(context.getString(R.string.image_qna_with_history) + "\nWrite all text in Persian.\n")
      )
    } finally {
      AiAnswerLanguage.set(prefs, AiAnswerLanguage.DEVICE)
    }
  }

  @Test
  fun eachMessageIsTranslatedOnItsOwnInAnEnglishPrompt() {
    val translation = ModelTranslationTest.FakeTranslation(setOf("ru"))
    var prompt = ""
    QnaPrompt.buildInEnglish(
      context,
      GeminiActor.Action.IMAGE_QNA,
      "Он спит?",
      history,
      ModelTranslation.Bridge("ru", translation),
    ) {
      prompt = it
    }
    assertEquals(history.map { it.message } + "Он спит?", translation.asked)
    assertTrue(prompt, prompt.startsWith("This is a conversation between a user and an AI"))
    assertTrue(
      prompt,
      prompt.contains("\nMODEL: [ru>en] Кот на диване.\nUSER: [ru>en] Какого он цвета?\n"),
    )
    assertTrue(prompt, prompt.endsWith("\nUSER: [ru>en] Он спит?\nMODEL: "))
  }
}
