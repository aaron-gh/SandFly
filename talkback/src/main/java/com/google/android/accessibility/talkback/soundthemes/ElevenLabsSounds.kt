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

package com.google.android.accessibility.talkback.soundthemes

import android.content.SharedPreferences
import androidx.core.content.edit
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONException
import org.json.JSONObject

/**
 * ElevenLabs Sound Effects, with the person's own API key. Requests go from the phone to
 * ElevenLabs directly.
 */
object ElevenLabsSounds {
  const val PREF_API_KEY = "pref_elevenlabs_api_key"
  const val KEY_URL = "https://elevenlabs.io/app/api/api-keys"
  const val MODEL = "eleven_text_to_sound_v3"

  /** ElevenLabs credits for a second of audio when the length is given. */
  const val CREDITS_PER_SECOND = 40

  /** The shortest and longest audio ElevenLabs makes. */
  const val MIN_SECONDS = 0.5
  const val MAX_SECONDS = 30.0

  // ElevenLabs allows longer text, but prompts are a sentence or two.
  const val MAX_PROMPT_LENGTH = 450

  private const val URL_BASE = "https://api.elevenlabs.io/v1/sound-generation?output_format=wav_48000"
  private const val CONNECT_TIMEOUT_MS = 15_000
  private const val READ_TIMEOUT_MS = 90_000
  // 30 seconds of 48 kHz 16-bit stereo is under 6 MB.
  private const val MAX_RESPONSE_BYTES = 8 * 1024 * 1024
  private const val MAX_ERROR_BYTES = 64 * 1024
  private const val ATTEMPTS = 3

  /** A failed request: [status] is the HTTP status, or 0 without a connection. */
  class Failure(val status: Int, val code: String, message: String) : IOException(message)

  fun apiKey(prefs: SharedPreferences): String = prefs.getString(PREF_API_KEY, null)?.trim().orEmpty()

  fun setApiKey(prefs: SharedPreferences, key: String) {
    val clean = key.trim().filterNot { it.isWhitespace() }
    prefs.edit { if (clean.isEmpty()) remove(PREF_API_KEY) else putString(PREF_API_KEY, clean) }
  }

  /**
   * Generates [seconds] of audio for [prompt] and returns the WAV file. Retries when ElevenLabs is
   * busy. Blocks; not on the main thread.
   *
   * @throws Failure when ElevenLabs refuses or can't be reached
   */
  fun generate(key: String, prompt: String, seconds: Double): ByteArray {
    val body =
      JSONObject()
        .put("text", prompt.take(MAX_PROMPT_LENGTH))
        .put("duration_seconds", seconds.coerceIn(MIN_SECONDS, MAX_SECONDS))
        .put("prompt_influence", 0.5)
        .put("model_id", MODEL)
        .toString()
        .toByteArray(Charsets.UTF_8)
    var last: Failure? = null
    for (attempt in 0 until ATTEMPTS) {
      if (Thread.currentThread().isInterrupted) throw Failure(0, "cancelled", "Cancelled")
      try {
        return request(key, body)
      } catch (failure: Failure) {
        last = failure
        val busy = failure.status == 0 || failure.status == 429 || failure.status >= 500
        if (!busy) throw failure
        try {
          Thread.sleep(2_000L * (attempt + 1))
        } catch (e: InterruptedException) {
          Thread.currentThread().interrupt()
          throw Failure(0, "cancelled", "Cancelled")
        }
      }
    }
    throw last ?: Failure(0, "", "No answer")
  }

  private fun request(key: String, body: ByteArray): ByteArray {
    val connection =
      try {
        URL(URL_BASE).openConnection() as HttpURLConnection
      } catch (e: IOException) {
        throw Failure(0, "", e.toString())
      }
    try {
      connection.connectTimeout = CONNECT_TIMEOUT_MS
      connection.readTimeout = READ_TIMEOUT_MS
      connection.requestMethod = "POST"
      connection.doOutput = true
      connection.setRequestProperty("xi-api-key", key)
      connection.setRequestProperty("Content-Type", "application/json")
      connection.setRequestProperty("Accept", "audio/wav")
      connection.setFixedLengthStreamingMode(body.size)
      connection.outputStream.use { it.write(body) }
      val status = connection.responseCode
      if (status in 200..299) {
        return connection.inputStream.use { GeneratedAudio.readLimited(it, MAX_RESPONSE_BYTES) }
          ?: throw Failure(status, "too_large", "Answer too large")
      }
      val error = connection.errorStream?.use { GeneratedAudio.readLimited(it, MAX_ERROR_BYTES) }
      throw failure(status, error?.toString(Charsets.UTF_8).orEmpty())
    } catch (failure: Failure) {
      throw failure
    } catch (e: IOException) {
      throw Failure(0, "", e.toString())
    } finally {
      connection.disconnect()
    }
  }

  // ElevenLabs answers {"detail": {"status": "...", "message": "..."}} or {"detail": "..."}.
  private fun failure(status: Int, text: String): Failure {
    val detail =
      try {
        JSONObject(text).opt("detail")
      } catch (e: JSONException) {
        null
      }
    return when (detail) {
      is JSONObject -> Failure(status, detail.optString("status"), detail.optString("message"))
      is String -> Failure(status, "", detail)
      else -> Failure(status, "", "")
    }
  }
}
