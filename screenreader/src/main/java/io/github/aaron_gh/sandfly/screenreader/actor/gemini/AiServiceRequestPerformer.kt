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
import com.android.volley.Response
import com.android.volley.toolbox.JsonObjectRequest
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiRestRequestPerformer.GeminiRestResponseCallback
import io.github.aaron_gh.sandfly.screenreader.sandflyai.SandflyAi
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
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
  private val streamTransport: StreamTransport =
    StreamTransport { url, apiKey, body, wantsJson, readTimeoutMs, listener ->
      OnlineAiStream.streamChat(url, apiKey, body, wantsJson, readTimeoutMs, listener)
    },
) {
  /** Sends a streamed chat request; a fake one in tests. */
  fun interface StreamTransport {
    fun stream(
      url: String,
      apiKey: String,
      body: JSONObject,
      wantsJson: Boolean,
      readTimeoutMs: Int,
      listener: OnlineAiStream.Listener,
    ): OnlineAiStream.Cancellable
  }

  private val appContext = context.applicationContext
  private val requestQueue: RequestQueue by lazy {
    queueOverride ?: GeminiRestRequestPerformer.sharedQueue(appContext)
  }
  private val mainHandler = Handler(Looper.getMainLooper())
  private val retryToken = Any()
  private val requestTag = Any()
  private val cancelGeneration = AtomicLong()
  private val retryGeneration = AtomicLong()
  // The streamed requests that are running, so that cancelling stops them.
  private val activeStreams = ConcurrentHashMap.newKeySet<OnlineAiStream.Cancellable>()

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
    // A service that refused stream once is sent requests as one from then on. SandFly Pro before
    // streaming ignores stream and answers as one, which is read as such.
    if (callback.streams() && !endpointsWithoutStreaming.contains(endpointKey(address, model))) {
      chatRequest.put("stream", true)
      sendStreaming(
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
      return
    }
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

  /**
   * Streams [chatRequest], which asks for stream. A busy service is asked again as for a request sent
   * as one, but not once text has arrived. A service that refuses stream gets the request again, as
   * one.
   */
  private fun sendStreaming(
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
    var call: OnlineAiStream.Cancellable? = null
    val listener =
      object : OnlineAiStream.Listener {
        override fun onChunk(delta: String) {
          mainHandler.post { if (gen == cancelGeneration.get()) callback.onChunk(delta) }
        }

        override fun onComplete(response: DataFieldUtils.GeminiResponse) {
          mainHandler.post {
            call?.let { activeStreams.remove(it) }
            if (gen == cancelGeneration.get()) {
              if (!sandflyPro) ApiKeyPool.noteSuccess(scope, apiKey)
              callback.onResponse(response)
            }
          }
        }

        override fun onFailure(
          failure: GeminiFailure,
          headers: Map<String, String>?,
          emittedAnyChunk: Boolean,
        ) {
          mainHandler.post {
            call?.let { activeStreams.remove(it) }
            if (gen != cancelGeneration.get()) return@post
            if (!emittedAnyChunk && rejectedStreaming(failure)) {
              LogUtils.w(TAG, "AI service refused stream, sending as one: %s", failure.logMessage)
              rememberNoStreaming(endpointKey(address, model))
              chatRequest.remove("stream")
              send(
                address,
                model,
                scope,
                keysToTry,
                totalKeys,
                keyIndex,
                chatRequest,
                wantsJson,
                sandflyPro,
                callback,
                0,
                firstAt,
                gen,
                retryGeneration.get(),
              )
              return@post
            }
            val reported = failure(failure.fromAiService(), sandflyPro)
            if (
              !emittedAnyChunk &&
                !sandflyPro &&
                ApiKeyPool.onFailure(scope, apiKey, model, reported, totalKeys) &&
                keyIndex + 1 < keysToTry.size
            ) {
              LogUtils.w(TAG, "AI service quota reached, trying next API key: %s", reported.logMessage)
              sendStreaming(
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
              return@post
            }
            val delayMs =
              if (emittedAnyChunk) -1L
              else retryDelayMs(reported, headers, round, firstAt, retryGen, sandflyPro)
            if (delayMs < 0) {
              callback.onFailure(reported)
              return@post
            }
            LogUtils.w(TAG, "AI service busy, retrying in %d ms: %s", delayMs, reported.logMessage)
            mainHandler.postAtTime(
              {
                if (gen == cancelGeneration.get() && retryGen == retryGeneration.get()) {
                  sendStreaming(
                    address,
                    model,
                    scope,
                    keysToTry,
                    totalKeys,
                    keyIndex,
                    chatRequest,
                    wantsJson,
                    sandflyPro,
                    callback,
                    round + 1,
                    firstAt,
                    gen,
                    retryGen,
                  )
                }
              },
              retryToken,
              SystemClock.uptimeMillis() + delayMs,
            )
          }
        }
      }
    call =
      streamTransport.stream(
        AiService.chatUrl(address),
        apiKey,
        chatRequest,
        wantsJson,
        attemptTimeoutMs(round, firstAt),
        listener,
      )
    activeStreams.add(call)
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
          Response.ErrorListener { error ->
            if (gen == cancelGeneration.get()) {
              val failure =
                failure(GeminiFailure.fromVolleyError(error).fromAiService(), sandflyPro)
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
                return@ErrorListener
              }
              val headers = error.networkResponse?.headers
              val delayMs = retryDelayMs(failure, headers, round, firstAt, retryGen, sandflyPro)
              if (delayMs >= 0) {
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
                  SystemClock.uptimeMillis() + delayMs,
                )
              } else {
                callback.onFailure(failure)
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
    request.retryPolicy =
      DefaultRetryPolicy(
        attemptTimeoutMs(round, firstAt),
        MAX_RETRIES,
        DefaultRetryPolicy.DEFAULT_BACKOFF_MULT,
      )
    requestQueue.add(request)
  }

  private fun attemptTimeoutMs(round: Int, firstAt: Long): Int =
    if (round == 0) {
      TIMEOUT_MS
    } else {
      val elapsedMs = maxOf(0L, SystemClock.uptimeMillis() - firstAt)
      maxOf(1_000, minOf(TIMEOUT_MS, (MAX_RETRY_TOTAL_MS - elapsedMs).toInt()))
    }

  /**
   * How long to wait before asking again after [failure] in [round], or -1 when the request isn't
   * asked again.
   */
  private fun retryDelayMs(
    failure: GeminiFailure,
    headers: Map<String, String>?,
    round: Int,
    firstAt: Long,
    retryGen: Long,
    sandflyPro: Boolean,
  ): Long {
    val elapsedMs = maxOf(0L, SystemClock.uptimeMillis() - firstAt)
    val retryAfterMs = GeminiFailure.parseRetryAfterMs(headers)
    val delayMs =
      if (round < BUSY_RETRY_DELAYS_MS.size) maxOf(BUSY_RETRY_DELAYS_MS[round], retryAfterMs) else 0L
    val nextStartElapsedMs = elapsedMs + delayMs
    val retry =
      retryWhenBusy &&
        retryGen == retryGeneration.get() &&
        !sandflyPro &&
        isRetryable(failure.statusCode, headers) &&
        round < BUSY_RETRY_DELAYS_MS.size &&
        nextStartElapsedMs <= RETRY_WINDOW_MS &&
        MAX_RETRY_TOTAL_MS - nextStartElapsedMs >= MIN_RETRY_TIMEOUT_MS
    return if (retry) delayMs else -1L
  }

  fun cancel() {
    cancelGeneration.incrementAndGet()
    retryGeneration.incrementAndGet()
    mainHandler.removeCallbacksAndMessages(retryToken)
    requestQueue.cancelAll(requestTag)
    for (call in activeStreams) call.cancel()
    activeStreams.clear()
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
  private fun failure(failure: GeminiFailure, sandflyPro: Boolean): GeminiFailure {
    if (!sandflyPro || failure.statusCode != HTTP_PAYMENT_REQUIRED || failure.message.isEmpty()) {
      return failure
    }
    SandflyAi.features?.onAiServiceRefused(appContext)
    return GeminiFailure.spoken(failure.message, failure.statusCode)
  }

  internal companion object {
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
    private const val MAX_REMEMBERED_ENDPOINTS = 32
    private val endpointsWithoutStreaming = ConcurrentHashMap.newKeySet<String>()

    /** Whether the service refused the request because it asked for stream. */
    fun rejectedStreaming(failure: GeminiFailure): Boolean =
      (failure.statusCode == 400 || failure.statusCode == 422) &&
        failure.message.lowercase(Locale.ROOT).contains("stream")

    private fun endpointKey(address: String, model: String): String =
      "${address.trim().trimEnd('/').lowercase(Locale.ROOT)}|${model.trim()}"

    private fun rememberNoStreaming(key: String) {
      if (endpointsWithoutStreaming.size >= MAX_REMEMBERED_ENDPOINTS) endpointsWithoutStreaming.clear()
      endpointsWithoutStreaming.add(key)
    }
  }
}
