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
import android.content.SharedPreferences
import io.github.aaron_gh.sandfly.screenreader.BuildConfig
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.LocalModelManager
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import java.util.function.Consumer
import org.json.JSONArray
import org.json.JSONObject

/**
 * Asks a text prompt of the on-device model, or of the AI service for [use], or Gemini. Main thread
 * only.
 *
 * @param announce speaks why the on-device model could not answer, such as low memory
 */
class AiTextRequests(
  context: Context,
  retryWhenBusy: Boolean = true,
  private val use: AiUse = AiUse.GENERAL,
  announce: Consumer<String>,
) {
  private val appContext = context.applicationContext
  private val prefs = SharedPreferencesUtils.getSharedPreferences(appContext)
  private val performer = LocalGemmaRequestPerformer(appContext, announce, retryWhenBusy, use)

  /**
   * Asks [prompt], for a JSON answer when [json]. [done] gets the answer or the failure, which is
   * null when the request was cancelled, on the main thread.
   */
  fun ask(prompt: String, json: Boolean, done: (String?, GeminiFailure?) -> Unit) {
    val request =
      JSONObject()
        .put(
          "contents",
          JSONArray()
            .put(JSONObject().put("role", "user").put("parts", JSONArray().put(JSONObject().put("text", prompt)))),
        )
    if (json) request.put("generationConfig", JSONObject().put("responseMimeType", "application/json"))
    send(request) { text, failure ->
      if (text != null && text.isEmpty()) done(null, GeminiFailure.other("Empty answer"))
      else done(text, failure)
    }
  }

  /**
   * Asks [prompt] about [jpeg], base64 JPEG, with temperature 0. [done] gets the answer, which is
   * empty when the model gave none, or the failure, which is null when the request was cancelled,
   * on the main thread.
   */
  fun askAboutImage(prompt: String, jpeg: String, done: (String?, GeminiFailure?) -> Unit) {
    val parts =
      JSONArray()
        .put(JSONObject().put("text", prompt))
        .put(JSONObject().put("inlineData", JSONObject().put("mimeType", "image/jpeg").put("data", jpeg)))
    val request =
      JSONObject()
        .put("contents", JSONArray().put(JSONObject().put("role", "user").put("parts", parts)))
        .put("generationConfig", JSONObject().put("temperature", 0.0))
    send(request, done)
  }

  private fun send(request: JSONObject, done: (String?, GeminiFailure?) -> Unit) {
    val urls = use.geminiChain(prefs).map { GEMINI_URL + it + ":generateContent" }
    performer.performRequest(
      urls,
      geminiKey(prefs, use),
      request,
      object : GeminiRestRequestPerformer.GeminiRestResponseCallback {
        override fun onResponse(response: DataFieldUtils.GeminiResponse) =
          done(response.text()?.trim().orEmpty(), null)

        override fun onFailure(failure: GeminiFailure) = done(null, failure)

        override fun onCancelled() = done(null, null)
      },
    )
  }

  fun cancel() = performer.cancelExistingRequestIfNeeded()

  companion object {
    private const val GEMINI_URL = "https://generativelanguage.googleapis.com/v1beta/models/"

    /**
     * Whether a request for [use] can be answered: the on-device model, another AI service or
     * Gemini is set up.
     */
    @JvmStatic
    @JvmOverloads
    fun isSetUp(context: Context, use: AiUse = AiUse.GENERAL): Boolean {
      val prefs = SharedPreferencesUtils.getSharedPreferences(context)
      return LocalModelManager.get(context).answersRequests(use) ||
        AiService.isSetUp(prefs, use) ||
        geminiKey(prefs, use).isNotEmpty()
    }

    // Gemini is asked only while it is the service for [use], as for Describe image.
    private fun geminiKey(prefs: SharedPreferences, use: AiUse): String =
      if (use.provider(prefs) != AiProvider.GEMINI) ""
      else GeminiApiKey.effectiveKeys(prefs, BuildConfig.GEMINI_API_KEY).joinToString("\n")
  }
}
