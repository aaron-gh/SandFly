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

package io.github.aaron_gh.sandfly.screenreader.actor.gemini

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import com.android.volley.DefaultRetryPolicy
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.VolleyError
import com.android.volley.toolbox.JsonObjectRequest
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiRestRequestPerformer.GeminiRestResponseCallback
import io.github.aaron_gh.sandfly.screenreader.sandflyai.SandflyAi
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.util.concurrent.atomic.AtomicLong
import org.json.JSONException
import org.json.JSONObject

/** Sends Gemini requests to the [AiService] the user set up for [use], as chat requests. */
internal class AiServiceRequestPerformer
@JvmOverloads
constructor(
  context: Context,
  private val retryWhenBusy: Boolean = true,
  queueOverride: RequestQueue? = null,
  private val use: AiUse = AiUse.GENERAL,
) {
  private val appContext = context.applicationContext
  private val requestQueue: RequestQueue by lazy {
    queueOverride ?: GeminiRestRequestPerformer.sharedQueue(appContext)
  }
  private val mainHandler = Handler(Looper.getMainLooper())
  private val retryToken = Any()
  private val requestTag = Any()
  private val cancelGeneration = AtomicLong()
  private val retryGeneration = AtomicLong()

  /**
   * Reports a failure found before sending, after [performRequest] returns, as Volley reports its
   * failures. The caller starts the progress tone after the request is made, so a failure reported
   * during the call would stop the tone before it starts.
   */
  private fun failLater(callback: GeminiRestResponseCallback, failure: GeminiFailure, gen: Long) {
    mainHandler.postAtTime(
      { if (gen == cancelGeneration.get()) callback.onFailure(failure) },
      retryToken,
      SystemClock.uptimeMillis(),
    )
  }

  fun performRequest(
    address: String,
    model: String,
    apiKey: String,
    geminiRequest: JSONObject,
    callback: GeminiRestResponseCallback,
  ) {
    performRequest(address, model, GeminiApiKey.parseKeys(apiKey), geminiRequest, callback)
  }

  fun performRequest(
    address: String,
    model: String,
    apiKeys: List<String>,
    geminiRequest: JSONObject,
    callback: GeminiRestResponseCallback,
  ) {
    val gen = cancelGeneration.get()
    val retryGen = retryGeneration.get()
    if (!AiService.isValidAddress(address)) {
      failLater(callback, GeminiFailure.other("The AI service address must start with https"), gen)
      return
    }
    val prefs = SharedPreferencesUtils.getSharedPreferences(appContext)
    val provider = use.provider(prefs)
    val sandflyPro = provider == AiProvider.SANDFLY_PRO
    if (sandflyPro) {
      SandflyAi.features?.aiServiceUnavailable(appContext)?.let {
        failLater(callback, GeminiFailure.spoken(it), gen)
        return
      }
    }
    val chatRequest =
      try {
        AiService.toChatRequest(geminiRequest, model)
      } catch (e: JSONException) {
        failLater(callback, GeminiFailure.other("Could not make the request: $e"), gen)
        return
      }
    val wantsJson = AiService.wantsJson(geminiRequest)
    val scope = provider.id
    val keysToTry =
      if (apiKeys.isEmpty()) listOf("") else ApiKeyPool.availableKeys(scope, apiKeys, model)
    send(
      address,
      model,
      scope,
      keysToTry,
      apiKeys.size,
      0,
      chatRequest,
      wantsJson,
      sandflyPro,
      callback,
      0,
      SystemClock.uptimeMillis(),
      gen,
      retryGen,
    )
  }

  private fun send(
    address: String,
    model: String,
    scope: String,
    keysToTry: List<String>,
    totalKeys: Int,
    keyIndex: Int,
    chatRequest: JSONObject,
    wantsJson: Boolean,
    sandflyPro: Boolean,
    callback: GeminiRestResponseCallback,
    round: Int,
    firstAt: Long,
    gen: Long,
    retryGen: Long,
  ) {
    if (gen != cancelGeneration.get()) return
    val apiKey = keysToTry[keyIndex]
    val request =
      object :
        JsonObjectRequest(
          Request.Method.POST,
          AiService.chatUrl(address),
          chatRequest,
          { response ->
            if (gen == cancelGeneration.get()) {
              try {
                val parsed = AiService.parseChatResponse(response, wantsJson)
                ApiKeyPool.noteSuccess(scope, apiKey)
                callback.onResponse(parsed)
              } catch (e: JSONException) {
                callback.onFailure(GeminiFailure.other("Could not read the answer: $e"))
              }
            }
          },
          { error ->
            if (gen == cancelGeneration.get()) {
              val failure = failure(error, sandflyPro)
              if (
                !sandflyPro &&
                  ApiKeyPool.onFailure(scope, apiKey, model, failure, totalKeys) &&
                  keyIndex + 1 < keysToTry.size
              ) {
                LogUtils.w(TAG, "AI service quota reached, trying next API key: %s", failure.logMessage)
                send(
                  address,
                  model,
                  scope,
                  keysToTry,
                  totalKeys,
                  keyIndex + 1,
                  chatRequest,
                  wantsJson,
                  false,
                  callback,
                  round,
                  firstAt,
                  gen,
                  retryGen,
                )
              } else {
              val headers = error.networkResponse?.headers
              val now = SystemClock.uptimeMillis()
              val elapsedMs = maxOf(0L, now - firstAt)
              val retryAfterMs = GeminiFailure.parseRetryAfterMs(headers)
              val delayMs =
                if (round < BUSY_RETRY_DELAYS_MS.size) {
                  maxOf(BUSY_RETRY_DELAYS_MS[round], retryAfterMs)
                } else {
                  0L
                }
              val nextStartElapsedMs = elapsedMs + delayMs
              if (
                retryWhenBusy &&
                  retryGen == retryGeneration.get() &&
                  !sandflyPro &&
                  isRetryable(failure.statusCode, headers) &&
                  round < BUSY_RETRY_DELAYS_MS.size &&
                  nextStartElapsedMs <= RETRY_WINDOW_MS &&
                  MAX_RETRY_TOTAL_MS - nextStartElapsedMs >= MIN_RETRY_TIMEOUT_MS
              ) {
                LogUtils.w(TAG, "AI service busy, retrying in %d ms: %s", delayMs, failure.logMessage)
                mainHandler.postAtTime(
                  {
                    if (gen == cancelGeneration.get() && retryGen == retryGeneration.get()) {
                      send(
                        address,
                        model,
                        scope,
                        keysToTry,
                        totalKeys,
                        keyIndex,
                        chatRequest,
                        wantsJson,
                        false,
                        callback,
                        round + 1,
                        firstAt,
                        gen,
                        retryGen,
                      )
                    }
                  },
                  retryToken,
                  now + delayMs,
                )
              } else {
                callback.onFailure(failure)
              }
              }
            }
          },
        ) {
        override fun getHeaders(): MutableMap<String, String> {
          val headers = HashMap(super.getHeaders())
          // Sent in a header rather than the address, which Volley and the system log.
          if (apiKey.isNotEmpty()) headers["Authorization"] = "Bearer $apiKey"
          return headers
        }
      }
    request.tag = requestTag
    val attemptTimeoutMs =
      if (round == 0) {
        TIMEOUT_MS
      } else {
        val elapsedMs = maxOf(0L, SystemClock.uptimeMillis() - firstAt)
        maxOf(1_000, minOf(TIMEOUT_MS, (MAX_RETRY_TOTAL_MS - elapsedMs).toInt()))
      }
    request.retryPolicy =
      DefaultRetryPolicy(attemptTimeoutMs, MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)
    requestQueue.add(request)
  }

  fun cancel() {
    cancelGeneration.incrementAndGet()
    retryGeneration.incrementAndGet()
    mainHandler.removeCallbacksAndMessages(retryToken)
    requestQueue.cancelAll(requestTag)
  }

  /** Stops pending and future retries while letting an already-sent initial request finish. */
  fun cancelRetries() {
    retryGeneration.incrementAndGet()
    mainHandler.removeCallbacksAndMessages(retryToken)
  }

  private fun isRetryable(statusCode: Int, headers: Map<String, String>?): Boolean {
    if (statusCode == 502 || statusCode == 503 || statusCode == 529) return true
    return GeminiFailure.hasRetryAfter(headers) && (statusCode == 429 || statusCode >= 500)
  }

  /**
   * The failure of a request. SandFly Pro's refusals (HTTP 402) carry a message written for the user,
   * such as that the code ended, and make the module check the licence again.
   */
  private fun failure(error: VolleyError, sandflyPro: Boolean): GeminiFailure {
    val failure = GeminiFailure.fromVolleyError(error).fromAiService()
    if (!sandflyPro || failure.statusCode != HTTP_PAYMENT_REQUIRED || failure.message.isEmpty()) {
      return failure
    }
    SandflyAi.features?.onAiServiceRefused(appContext)
    return GeminiFailure.spoken(failure.message, failure.statusCode)
  }

  private companion object {
    const val TAG = "AiServiceRequest"
    const val HTTP_PAYMENT_REQUIRED = 402
    // Services that run large models on demand can take longer than Gemini to answer.
    const val TIMEOUT_MS = 60_000
    const val MAX_RETRY_TOTAL_MS = 35_000L
    const val MIN_RETRY_TIMEOUT_MS = 8_000L
    // Retrying a request that timed out sends and pays for the same slow request again.
    const val MAX_RETRIES = 0
    val BUSY_RETRY_DELAYS_MS = longArrayOf(1_000L, 2_000L, 4_000L)
    const val RETRY_WINDOW_MS = 20_000L
  }
}
