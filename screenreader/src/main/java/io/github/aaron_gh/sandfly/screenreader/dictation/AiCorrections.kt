/*
 * Copyright 2027 SandFly contributors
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
import io.github.aaron_gh.sandfly.screenreader.BuildConfig
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.AiProvider
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.AiService
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.ApiKeyPool
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiApiKey
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiModel
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.LocalModelManager
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.io.IOException
import java.net.SocketTimeoutException

/**
 * Text requests to the AI service for dictation, [DictationSettings.correctingService]: Correct
 * dictation with AI and Correct text field with AI. Each call blocks, so call it off the main
 * thread.
 */
internal object AiCorrections {
  private const val TAG = "AiCorrections"
  private const val HTTP_TOO_MANY_REQUESTS = 429
  private const val HTTP_UNAVAILABLE = 503

  /**
   * Asks [corrector], an [AiProvider] id or [DictationSettings.AI_DEVICE], to answer [prompt].
   * Each Gemini model gets [geminiTimeoutMs] before the next is asked. Returns null when SandFly
   * Pro has no licence or [corrector] is unknown; throws when the request fails.
   */
  @Throws(IOException::class)
  fun ask(
    context: Context,
    prefs: SharedPreferences,
    corrector: String,
    prompt: String,
    geminiTimeoutMs: Int,
  ): String? {
    if (corrector == DictationSettings.AI_DEVICE) {
      return LocalModelManager.get(context).llm()?.generate(prompt, null)
    }
    val provider = AiProvider.of(corrector) ?: return null
    // SandFly Pro without a licence: the text stays as it is.
    if (provider == AiProvider.SANDFLY_PRO && provider.apiKey(prefs).isEmpty()) return null
    if (provider == AiProvider.GEMINI) {
      val keys = GeminiApiKey.effectiveKeys(prefs, BuildConfig.GEMINI_API_KEY)
      var failure: IOException? = null
      // The next model is asked when one is busy or slow, as for descriptions.
      for (model in GeminiModel.chain(prefs)) {
        try {
          return ApiKeyPool.runWithKeys(
            AiProvider.GEMINI.id,
            keys,
            model,
            ::rateLimitBody,
          ) { key -> DictationRequests.askGemini(key, model, prompt, geminiTimeoutMs) }
        } catch (e: DictationRequests.HttpException) {
          if (e.code != HTTP_TOO_MANY_REQUESTS && e.code != HTTP_UNAVAILABLE) throw e
          failure = e
        } catch (e: SocketTimeoutException) {
          failure = e
        }
        LogUtils.w(TAG, "%s gave no answer: %s", model, failure)
      }
      throw failure ?: IOException("No Gemini model")
    }
    val model = provider.model(prefs)
    val address = AiService.chatUrl(provider.addressOf(prefs))
    return ApiKeyPool.runWithKeys(
      provider.id,
      provider.apiKeys(prefs),
      model,
      ::rateLimitBody,
    ) { key -> DictationRequests.askChat(address, key, model, prompt) }
  }

  /** The body of a rate limit answer, for [ApiKeyPool] to try the next key. */
  fun rateLimitBody(error: Throwable): String? =
    (error as? DictationRequests.HttpException)?.takeIf { it.code == HTTP_TOO_MANY_REQUESTS }?.errorBody
}
