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
import com.android.volley.NetworkError
import com.android.volley.TimeoutError
import com.android.volley.VolleyError
import io.github.aaron_gh.sandfly.screenreader.R
import java.io.IOException
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * Why a request to Gemini failed: what went wrong, the HTTP status, and Google's own message. It
 * gives a full description for the log and a short one for the user, so that the user hears whether
 * the key, the usage limit, Google's servers or the connection is to blame.
 */
class GeminiFailure(
  val kind: Kind,
  /** The HTTP status Google answered with, or 0 when there was no answer. */
  val statusCode: Int = 0,
  /** Google's status name, such as RESOURCE_EXHAUSTED, or empty. */
  val status: String = "",
  /** Google's explanation, or what failed on the phone. Never contains the API key. */
  val message: String = "",
  /** Whether the request went to the other AI service the user set up, rather than to Gemini. */
  val aiService: Boolean = false,
  /** Whether a quota failure indicates the daily quota limit was exceeded. */
  val isDailyQuota: Boolean = false,
) {
  enum class Kind {
    /** The phone could not reach Google. */
    NO_CONNECTION,
    /** Google did not answer in time. */
    TIMEOUT,
    /** Google rejected the API key: wrong, expired, restricted or blocked. */
    API_KEY,
    /** The key's usage limit was reached. */
    QUOTA,
    /** Google's servers are overloaded or had an internal error. */
    BUSY,
    /** Anything else. */
    OTHER,
    /** A message written for the user, said as it is, such as why SandFly Pro can't be used. */
    SPOKEN,
  }

  /** A full description for the log. */
  val logMessage: String
    get() =
      buildString {
        append(kind)
        if (statusCode > 0) append(", HTTP ").append(statusCode)
        if (status.isNotEmpty()) append(' ').append(status)
        if (message.isNotEmpty()) append(": ").append(message)
      }

  /** The same failure, from the other AI service the user set up. */
  fun fromAiService(): GeminiFailure = GeminiFailure(kind, statusCode, status, message, true, isDailyQuota)

  /** What to tell the user. */
  fun userMessage(context: Context): String =
    when (kind) {
      Kind.NO_CONNECTION -> context.getString(R.string.gemini_network_error)
      Kind.TIMEOUT ->
        context.getString(
          if (aiService) R.string.ai_service_error_timeout else R.string.gemini_error_timeout
        )
      Kind.API_KEY ->
        context.getString(
          if (aiService) R.string.ai_service_error_api_key else R.string.gemini_error_api_key
        )
      Kind.QUOTA ->
        context.getString(
          if (aiService) R.string.ai_service_error_quota else R.string.gemini_error_quota
        )
      Kind.BUSY ->
        context.getString(
          if (aiService) R.string.ai_service_error_busy else R.string.gemini_error_busy
        )
      Kind.SPOKEN -> message
      Kind.OTHER -> {
        val shortMessage = firstSentence(message)
        when {
          statusCode < 400 -> context.getString(R.string.gemini_error_message)
          shortMessage.isEmpty() ->
            context.getString(
              if (aiService) R.string.ai_service_error_with_code else R.string.gemini_error_with_code,
              statusCode,
            )
          else ->
            context.getString(
              if (aiService) R.string.ai_service_error_with_details
              else R.string.gemini_error_with_details,
              statusCode,
              shortMessage,
            )
        }
      }
    }

  override fun toString(): String = logMessage

  companion object {
    private const val MAX_SPOKEN_DETAILS = 200
    // Longer than the retry windows, so that a longer wait ends the retries.
    private const val MAX_RETRY_AFTER_MS = 60_000L
    private const val MAX_RETRY_AFTER_SECONDS = MAX_RETRY_AFTER_MS / 1_000L

    /** A failure on the phone, such as an answer that could not be read. */
    @JvmStatic
    fun other(message: String): GeminiFailure = GeminiFailure(Kind.OTHER, message = message)

    /** A failure whose [message] is said to the user as it is. */
    @JvmStatic
    @JvmOverloads
    fun spoken(message: String, statusCode: Int = 0): GeminiFailure =
      GeminiFailure(Kind.SPOKEN, statusCode, message = message, aiService = true)

    /** Reads the failure from the error Volley reports for a request. */
    @JvmStatic
    fun fromVolleyError(error: VolleyError): GeminiFailure {
      val response = error.networkResponse
      if (response != null && response.statusCode >= 400) {
        return fromResponse(response.statusCode, response.data?.toString(Charsets.UTF_8))
      }
      val message = error.message ?: error.javaClass.simpleName
      return when (error) {
        is TimeoutError -> GeminiFailure(Kind.TIMEOUT, message = message)
        // Includes NoConnectionError: no answer came back from Google.
        is NetworkError -> GeminiFailure(Kind.NO_CONNECTION, message = message)
        else -> other(error.toString())
      }
    }

    /** Reads the failure from Google's HTTP status and the error body it sent. */
    @JvmStatic
    fun fromResponse(statusCode: Int, body: String?): GeminiFailure {
      val error = errorObject(body)
      val status = error?.optString("status").orEmpty()
      val message = error?.optString("message").orEmpty().ifEmpty { body?.trim().orEmpty() }
      val kind =
        when {
          isApiKeyError(statusCode, error, message) -> Kind.API_KEY
          statusCode == 504 -> Kind.TIMEOUT
          isBusyError(statusCode, status, message) -> Kind.BUSY
          statusCode == 429 -> Kind.QUOTA
          else -> Kind.OTHER
        }
      val isDailyQuota = kind == Kind.QUOTA && isDailyQuotaResponse(error, message)
      return GeminiFailure(kind, statusCode, status, message, isDailyQuota = isDailyQuota)
    }

    /** Whether [headers] includes a non-blank `Retry-After` HTTP header. */
    @JvmStatic
    fun hasRetryAfter(headers: Map<String, String>?): Boolean =
      headers?.entries?.any {
        it.key.equals("Retry-After", ignoreCase = true) && it.value.isNotBlank()
      } == true

    /**
     * Parses a numeric `Retry-After` HTTP header (in seconds) into milliseconds, clamped to
     * [MAX_RETRY_AFTER_MS], or returns 0 when absent or unparseable. A retry that would start past
     * the retry window after this wait is not sent.
     */
    @JvmStatic
    fun parseRetryAfterMs(headers: Map<String, String>?): Long {
      if (headers.isNullOrEmpty()) return 0L
      val value =
        headers.entries.firstOrNull { it.key.equals("Retry-After", ignoreCase = true) }?.value
          ?: return 0L
      val seconds = value.trim().toLongOrNull() ?: return 0L
      if (seconds <= 0L) return 0L
      return minOf(seconds, MAX_RETRY_AFTER_SECONDS) * 1_000L
    }

    /**
     * The HTTP status, the service's status name and the first sentence of its message, such as
     * "HTTP 400 INVALID_ARGUMENT: API key not valid.", for a failed list of models. A [body] that is
     * not a JSON error, such as an HTML page, adds nothing.
     */
    @JvmStatic
    fun httpReason(statusCode: Int, body: String?): String {
      val error = errorObject(body)
      val status = error?.optString("status").orEmpty()
      val details = firstSentence(error?.optString("message").orEmpty())
      return buildString {
        append("HTTP ").append(statusCode)
        if (status.isNotEmpty()) append(' ').append(status)
        if (details.isNotEmpty()) append(": ").append(details)
      }
    }

    private fun isApiKeyError(statusCode: Int, error: JSONObject?, message: String): Boolean {
      if (statusCode == 401 || statusCode == 403) {
        return true
      }
      if (statusCode != 400) {
        return false
      }
      val details = error?.optJSONArray("details")
      if (details != null) {
        for (i in 0 until details.length()) {
          if (details.optJSONObject(i)?.optString("reason")?.startsWith("API_KEY") == true) {
            return true
          }
        }
      }
      return message.contains("API key", ignoreCase = true)
    }

    private fun isBusyError(statusCode: Int, status: String, message: String): Boolean {
      if (statusCode >= 500) return true
      if (status.equals("UNAVAILABLE", ignoreCase = true)) return true
      if (statusCode == 429) {
        val mentionsQuota =
          message.contains("quota", ignoreCase = true) ||
            message.contains("billing", ignoreCase = true)
        if (!mentionsQuota && isHighDemandMessage(message)) {
          return true
        }
      }
      return false
    }

    private fun isHighDemandMessage(message: String): Boolean =
      message.contains("high demand", ignoreCase = true) ||
        message.contains("overloaded", ignoreCase = true) ||
        message.contains("temporarily unavailable", ignoreCase = true)

    private fun isDailyQuotaResponse(error: JSONObject?, message: String): Boolean {
      if (ApiKeyPool.isDailyQuotaMessage(message)) return true
      val code = error?.optString("code").orEmpty()
      val type = error?.optString("type").orEmpty()
      if (ApiKeyPool.isDailyQuotaMessage(code) || ApiKeyPool.isDailyQuotaMessage(type)) return true
      val details = error?.optJSONArray("details") ?: return false
      for (i in 0 until details.length()) {
        val item = details.optJSONObject(i) ?: continue
        if (!item.optString("@type").contains("QuotaFailure", ignoreCase = true)) continue
        val violations = item.optJSONArray("violations") ?: continue
        for (j in 0 until violations.length()) {
          val quotaId = violations.optJSONObject(j)?.optString("quotaId")?.lowercase().orEmpty()
          if ("perday" in quotaId || "requestsperday" in quotaId || "daily" in quotaId) {
            return true
          }
        }
      }
      return false
    }

    /** Google sends {"error": {...}}, and sometimes a list holding that object. */
    private fun errorObject(body: String?): JSONObject? {
      val text = body?.trim().orEmpty()
      return try {
        when {
          text.startsWith("{") -> JSONObject(text).optJSONObject("error")
          text.startsWith("[") -> JSONArray(text).optJSONObject(0)?.optJSONObject("error")
          else -> null
        }
      } catch (e: JSONException) {
        null
      }
    }

    /** The first line and sentence of Google's message, which is enough to say what happened. */
    @JvmStatic
    fun firstSentence(message: String): String {
      var text = message.trim().lineSequence().firstOrNull().orEmpty().trim()
      val end = text.indexOf(". ")
      if (end >= 0) {
        text = text.substring(0, end + 1)
      }
      return if (text.length > MAX_SPOKEN_DETAILS) text.take(MAX_SPOKEN_DETAILS).trimEnd() + "…"
      else text
    }

    /** Returns the bounded error body when [error] is an HTTP 429 [HttpStatusException]. */
    fun rateLimitBody(error: Throwable): String? =
      (error as? HttpStatusException)?.takeIf { it.code == 429 }?.errorBody
  }

  /** An HTTP failure carrying [code] and the bounded [errorBody] alongside the user [message]. */
  class HttpStatusException(val code: Int, val errorBody: String, message: String) :
    IOException(message)
}
