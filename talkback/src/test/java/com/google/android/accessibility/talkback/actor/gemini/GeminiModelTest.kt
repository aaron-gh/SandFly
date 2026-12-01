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

package com.google.android.accessibility.talkback.actor.gemini

import com.google.android.accessibility.talkback.BuildConfig
import com.google.android.accessibility.talkback.directtouch.FakeSharedPreferences
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class GeminiModelTest {
  @Test
  fun automaticAsksTheBuiltInModelThenFlashLite() {
    assertEquals(
      listOf(BuildConfig.GEMINI_MODEL, GeminiModel.FALLBACK),
      GeminiModel.chain(FakeSharedPreferences()),
    )
  }

  @Test
  fun aChosenModelComesFirst() {
    val prefs = FakeSharedPreferences()
    GeminiModel.setChosen(prefs, " gemini-3.6-flash ")
    assertEquals(listOf("gemini-3.6-flash", GeminiModel.FALLBACK), GeminiModel.chain(prefs))
    GeminiModel.setChosen(prefs, GeminiModel.FALLBACK)
    assertEquals(listOf(GeminiModel.FALLBACK), GeminiModel.chain(prefs))
    GeminiModel.setChosen(prefs, "")
    assertEquals("", GeminiModel.chosen(prefs))
  }

  @Test
  fun theListKeepsModelsThatDescribeImages() {
    val body =
      """
      {"models": [
        {"name": "models/gemini-3.8-flash", "displayName": "Gemini 3.8 Flash",
         "supportedGenerationMethods": ["generateContent", "countTokens"]},
        {"name": "models/gemini-3.8-flash-tts", "displayName": "TTS",
         "supportedGenerationMethods": ["generateContent"]},
        {"name": "models/gemini-embedding-001", "supportedGenerationMethods": ["embedContent"]},
        {"name": "models/gemini-3.1-flash-lite", "supportedGenerationMethods": ["generateContent"]},
        {"name": "models/imagen-4", "supportedGenerationMethods": ["predict"]},
        {"name": "models/gemini-3.8-computer-use-preview",
         "supportedGenerationMethods": ["generateContent"]},
        {"name": "models/gemini-3.8-flash-native-audio",
         "supportedGenerationMethods": ["bidiGenerateContent"]}
      ]}
      """
    assertEquals(
      listOf(
        GeminiModel.Choice("gemini-3.8-flash", "Gemini 3.8 Flash"),
        GeminiModel.Choice("gemini-3.1-flash-lite", "gemini-3.1-flash-lite"),
      ),
      GeminiModel.parse(body),
    )
    assertThrows(IOException::class.java) { GeminiModel.parse("not json") }
  }
}

class AiModelsTest {
  @Test
  fun theListKeepsChatModels() {
    val body =
      """
      {"data": [
        {"id": "claude-opus-5", "display_name": "Claude Opus 5"},
        {"id": "text-embedding-3-large"},
        {"id": "whisper-1"},
        {"id": "mistral-large-latest", "name": "Mistral Large"},
        {"id": "gpt-6"}
      ]}
      """
    assertEquals(
      listOf(
        GeminiModel.Choice("claude-opus-5", "Claude Opus 5"),
        GeminiModel.Choice("mistral-large-latest", "Mistral Large"),
        GeminiModel.Choice("gpt-6", "gpt-6"),
      ),
      AiModels.parse(body),
    )
  }

  private fun ids(body: String, provider: AiProvider, images: Boolean = true): List<String> =
    AiModels.parse(body, provider, images).map { it.id }

  @Test
  fun openAiListKeepsOnlyChatModels() {
    val names =
      listOf(
        "gpt-6",
        "gpt-6-mini",
        "o5",
        "chatgpt-6o-latest",
        "whisper-1",
        "tts-1-hd",
        "gpt-6o-mini-tts",
        "dall-e-3",
        "gpt-image-2",
        "text-embedding-3-small",
        "omni-moderation-latest",
        "gpt-6o-realtime-preview",
        "gpt-realtime-mini",
        "gpt-6o-audio-preview",
        "gpt-audio",
        "gpt-6o-transcribe",
        "gpt-6o-search-preview",
        "computer-use-preview",
        "gpt-6-codex",
        "codex-mini-latest",
        "o5-deep-research",
        "gpt-3.5-turbo-instruct",
        "davinci-002",
        "babbage-002",
        "sora-3",
      )
    val body = """{"data": [${names.joinToString { """{"id": "$it", "owned_by": "openai"}""" }}]}"""
    assertEquals(
      listOf("gpt-6", "gpt-6-mini", "o5", "chatgpt-6o-latest"),
      ids(body, AiProvider.OPENAI),
    )
  }

  @Test
  fun openAiOnlyNamesApplyToOpenAi() {
    val body = """{"data": [{"id": "llama-5-70b-instruct"}, {"id": "qwen-coder-codex"}]}"""
    assertEquals(listOf("llama-5-70b-instruct", "qwen-coder-codex"), ids(body, AiProvider.OTHER))
    assertEquals(emptyList<String>(), ids(body, AiProvider.OPENAI))
  }

  @Test
  fun openRouterModalitiesDecide() {
    val body =
      """
      {"data": [
        {"id": "anthropic/claude-opus-5", "name": "Anthropic: Claude Opus 5",
         "architecture": {"input_modalities": ["text", "image", "file"],
                          "output_modalities": ["text"]}},
        {"id": "deepseek/deepseek-v4",
         "architecture": {"input_modalities": ["text"], "output_modalities": ["text"]}},
        {"id": "google/gemini-3-flash-image",
         "architecture": {"input_modalities": ["text", "image"],
                          "output_modalities": ["image", "text"]}},
        {"id": "openai/gpt-6o-voice",
         "architecture": {"input_modalities": ["text", "image"],
                          "output_modalities": ["text", "audio"]}},
        {"id": "some/model-without-architecture"}
      ]}
      """
    assertEquals(
      listOf("anthropic/claude-opus-5", "some/model-without-architecture"),
      ids(body, AiProvider.OPENROUTER),
    )
    assertEquals(
      listOf("anthropic/claude-opus-5", "deepseek/deepseek-v4", "some/model-without-architecture"),
      ids(body, AiProvider.OPENROUTER, images = false),
    )
  }

  @Test
  fun mistralCapabilitiesDecide() {
    val body =
      """
      {"data": [
        {"id": "mistral-large-latest", "capabilities": {"completion_chat": true, "vision": true}},
        {"id": "codestral-latest", "capabilities": {"completion_chat": true, "vision": false}},
        {"id": "mistral-ocr-latest", "capabilities": {"completion_chat": false, "vision": true}},
        {"id": "mistral-embed", "capabilities": {"completion_chat": false}}
      ]}
      """
    assertEquals(listOf("mistral-large-latest"), ids(body, AiProvider.MISTRAL))
    assertEquals(
      listOf("mistral-large-latest", "codestral-latest"),
      ids(body, AiProvider.MISTRAL, images = false),
    )
  }

  @Test
  fun groqInactiveTypedAndSafetyModelsAreLeftOut() {
    val body =
      """
      {"data": [
        {"id": "llama-5-scout", "active": true},
        {"id": "old-model", "active": false},
        {"id": "meta-llama/llama-guard-5"},
        {"id": "playai-tts"},
        {"id": "whisper-large-v4"},
        {"id": "black-forest-labs/flux-3", "type": "image"},
        {"id": "togethercomputer/m2-bert", "type": "embedding"},
        {"id": "mixtral-9x7b", "type": "chat"}
      ]}
      """
    assertEquals(listOf("llama-5-scout", "mixtral-9x7b"), ids(body, AiProvider.GROQ))
  }

  @Test
  fun anthropicKeepsEveryModel() {
    val body =
      """
      {"data": [
        {"id": "claude-opus-5", "type": "model", "display_name": "Claude Opus 5"},
        {"id": "claude-haiku-5", "type": "model", "display_name": "Claude Haiku 5"}
      ]}
      """
    assertEquals(listOf("claude-opus-5", "claude-haiku-5"), ids(body, AiProvider.CLAUDE))
  }

  @Test
  fun theChosenModelStaysListed() {
    val models = listOf(GeminiModel.Choice("gpt-6", "gpt-6"))
    assertEquals(models, AiModels.withChosen(models, "gpt-6"))
    assertEquals(models, AiModels.withChosen(models, ""))
    assertEquals(
      listOf(GeminiModel.Choice("gpt-6o-audio-preview", "gpt-6o-audio-preview")) + models,
      AiModels.withChosen(models, "gpt-6o-audio-preview"),
    )
  }
}
