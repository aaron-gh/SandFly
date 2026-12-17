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

import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** The models an AI service with an OpenAI-compatible API offers, from its list of models. */
object AiModels {
  private const val TIMEOUT_MS = 15_000
  private const val MAX_LIST_BYTES = 4 * 1024 * 1024
  private const val MAX_MODELS = 500
  private const val ANTHROPIC_VERSION = "2023-06-01"

  /** Models for other uses than chat, or that can't answer with text: by a part of their id. */
  private val NOT_FOR_CHAT =
    listOf(
      "embed",
      "whisper",
      "tts",
      "dall-e",
      "gpt-image",
      "imagen",
      "moderation",
      "davinci",
      "babbage",
      "transcribe",
      "rerank",
      "realtime",
      "audio",
      "guard",
      "sora",
      "stable-diffusion",
      "flux",
      "kolors",
      "cosyvoice",
      "sensevoice",
    )

  /**
   * OpenAI models that its chat completions API doesn't take, which only its list names: it gives
   * no other information about a model.
   */
  private val OPENAI_NOT_FOR_CHAT =
    listOf("search-preview", "computer-use", "codex", "deep-research", "instruct")

  /** Model types, where a service gives one, of models for other uses than chat. */
  private val TYPES_NOT_FOR_CHAT =
    setOf(
      "embedding",
      "embeddings",
      "image",
      "audio",
      "moderation",
      "rerank",
      "transcribe",
      "tts",
      "video",
    )

  /**
   * The models of [provider] at [address], with [apiKey]. Throws [IOException] with the reason when
   * the service can't be asked.
   */
  @Throws(IOException::class)
  fun list(
    provider: AiProvider,
    address: String,
    apiKey: String,
    images: Boolean = true,
  ): List<GeminiModel.Choice> {
    val connection = URL(address.trim().trimEnd('/') + "/models").openConnection() as HttpURLConnection
    try {
      connection.connectTimeout = TIMEOUT_MS
      connection.readTimeout = TIMEOUT_MS
      if (apiKey.isNotEmpty()) {
        connection.setRequestProperty("Authorization", "Bearer $apiKey")
        // Claude's own list of models takes its key in this header.
        if (provider == AiProvider.CLAUDE) connection.setRequestProperty("x-api-key", apiKey)
      }
      if (provider == AiProvider.CLAUDE) {
        connection.setRequestProperty("anthropic-version", ANTHROPIC_VERSION)
      }
      val code = connection.responseCode
      if (code != HttpURLConnection.HTTP_OK) {
        val error = GeminiModel.errorBody(connection).orEmpty()
        throw GeminiFailure.HttpStatusException(code, error, GeminiFailure.httpReason(code, error))
      }
      val body =
        connection.inputStream.use { input ->
          val out = ByteArrayOutputStream()
          val buffer = ByteArray(8192)
          while (out.size() <= MAX_LIST_BYTES) {
            val read = input.read(buffer)
            if (read < 0) break
            out.write(buffer, 0, read)
          }
          if (out.size() > MAX_LIST_BYTES) throw IOException("The list is too long")
          out.toByteArray().decodeToString()
        }
      return parse(body, provider, images)
    } finally {
      connection.disconnect()
    }
  }

  /**
   * The models in a list of models, `{"data": [{"id": ...}]}`, as these services give it, that
   * answer chat requests, and with [images] those that also take images, as far as the service
   * says. Information about a model is used where the service gives it: OpenRouter's input and
   * output modalities, Mistral's capabilities, Groq's active flag and a model type; otherwise parts
   * of the id show models for other uses, such as speech or image generation.
   */
  @Throws(IOException::class)
  fun parse(
    body: String,
    provider: AiProvider = AiProvider.OTHER,
    images: Boolean = true,
  ): List<GeminiModel.Choice> =
    try {
      val data = JSONObject(body).optJSONArray("data") ?: return emptyList()
      (0 until data.length())
        .mapNotNull { data.optJSONObject(it) }
        .filter { isForChat(it, provider, images) }
        .map { model ->
          val id = model.optString("id")
          val name =
            model.optString("display_name").ifBlank { model.optString("name") }.ifBlank { id }
          GeminiModel.Choice(id, name)
        }
        .distinctBy { it.id }
        .take(MAX_MODELS)
    } catch (e: JSONException) {
      throw IOException("The list could not be read")
    }

  private fun isForChat(model: JSONObject, provider: AiProvider, images: Boolean): Boolean {
    val id = model.optString("id").lowercase()
    if (id.isEmpty() || NOT_FOR_CHAT.any { it in id }) return false
    if (provider == AiProvider.OPENAI && OPENAI_NOT_FOR_CHAT.any { it in id }) return false
    if (model.optString("type").lowercase() in TYPES_NOT_FOR_CHAT) return false
    // Groq lists models it no longer serves as inactive.
    if (!model.optBoolean("active", true)) return false
    model.optJSONObject("architecture")?.let { architecture ->
      val input = architecture.optJSONArray("input_modalities")?.strings()
      val output = architecture.optJSONArray("output_modalities")?.strings()
      // Text only: models that also make images or speech are for those.
      if (output != null && output != setOf("text")) return false
      if (images && input != null && "image" !in input) return false
    }
    model.optJSONObject("capabilities")?.let { capabilities ->
      if (!capabilities.optBoolean("completion_chat", true)) return false
      if (images && !capabilities.optBoolean("vision", true)) return false
    }
    return true
  }

  private fun JSONArray.strings(): Set<String> =
    (0 until length()).mapNotNull { optString(it).lowercase().ifEmpty { null } }.toSet()

  /**
   * [models] with [chosen] first when it isn't among them, such as a model typed in or one the
   * filter leaves out, so that the model in use can still be chosen again.
   */
  fun withChosen(models: List<GeminiModel.Choice>, chosen: String): List<GeminiModel.Choice> =
    if (chosen.isEmpty() || models.any { it.id == chosen }) models
    else listOf(GeminiModel.Choice(chosen, chosen)) + models
}
