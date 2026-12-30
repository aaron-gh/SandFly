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

import android.os.Looper
import com.android.volley.Network
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.toolbox.NoCache
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.DataFieldUtils.GeminiResponse
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiRestRequestPerformer.GeminiRestResponseCallback
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Streamed description requests to Gemini and to an AI service. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class StreamingRequestTest {
  private val request =
    JSONObject()
      .put(
        "contents",
        JSONArray().put(JSONObject().put("parts", JSONArray().put(JSONObject().put("text", "hi")))),
      )

  private class Sent(val url: String, val body: JSONObject, val listener: OnlineAiStream.Listener) {
    var cancelled = false
  }

  private class Recorder(private val streams: Boolean = true) : GeminiRestResponseCallback {
    val chunks = mutableListOf<String>()
    val responses = mutableListOf<GeminiResponse>()
    val failures = mutableListOf<GeminiFailure>()

    override fun streams() = streams

    override fun onChunk(text: String) {
      chunks += text
    }

    override fun onResponse(response: GeminiResponse) {
      responses += response
    }

    override fun onFailure(failure: GeminiFailure) {
      failures += failure
    }

    override fun onCancelled() {}
  }

  private class RecordingRequestQueue :
    RequestQueue(NoCache(), Network { throw AssertionError("Unexpected network call") }) {
    val requests = mutableListOf<Request<*>>()

    override fun <T> add(request: Request<T>): Request<T> {
      super.add(request)
      requests += request
      return request
    }
  }

  private fun idle() = shadowOf(Looper.getMainLooper()).idle()

  private fun gemini(sent: MutableList<Sent>, queue: RequestQueue = RecordingRequestQueue()) =
    GeminiRestRequestPerformer(queue, /* retryWhenBusy= */ true) { url, _, body, _, listener ->
      val s = Sent(url, body, listener)
      sent += s
      OnlineAiStream.Cancellable { s.cancelled = true }
    }

  private val urls =
    listOf(
      "https://g/models/gemini-2.0-flash:generateContent",
      "https://g/models/gemini-2.0-flash-lite:generateContent",
    )

  private fun text(text: String): GeminiResponse =
    GeminiResponse.builder().setText(text).setFinishReason(DataFieldUtils.FINISH_REASON_STOP).build()

  @Test
  fun aGeminiDescriptionStreamsAndABusyModelHandsItOn() {
    val sent = mutableListOf<Sent>()
    val callback = Recorder()
    gemini(sent).performRequest(urls, "key", request, callback)
    assertEquals(urls[0], sent.single().url)

    sent[0].listener.onFailure(GeminiFailure.fromResponse(503, "{}"), null, false)
    idle()
    assertEquals(urls[1], sent[1].url)

    sent[1].listener.onChunk("A cat")
    sent[1].listener.onComplete(text("A cat"))
    idle()
    assertEquals(listOf("A cat"), callback.chunks)
    assertEquals("A cat", callback.responses.single().text())
    assertTrue(callback.failures.isEmpty())
  }

  @Test
  fun aFailureAfterTextIsReportedNotSentAgain() {
    val sent = mutableListOf<Sent>()
    val callback = Recorder()
    gemini(sent).performRequest(urls, "key", request, callback)
    sent[0].listener.onChunk("A cat")
    sent[0].listener.onFailure(GeminiFailure.fromResponse(503, "{}"), null, true)
    idle()
    assertEquals(1, sent.size)
    assertEquals(1, callback.failures.size)
  }

  @Test
  fun cancellingStopsTheStreamAndDropsWhatComesAfter() {
    val sent = mutableListOf<Sent>()
    val callback = Recorder()
    val performer = gemini(sent)
    performer.performRequest(urls, "key", request, callback)
    performer.cancelExistingRequestIfNeeded()
    assertTrue(sent[0].cancelled)
    sent[0].listener.onChunk("late")
    sent[0].listener.onComplete(text("late"))
    idle()
    assertTrue(callback.chunks.isEmpty())
    assertTrue(callback.responses.isEmpty())
  }

  @Test
  fun otherRequestsAreSentAsOne() {
    val sent = mutableListOf<Sent>()
    val queue = RecordingRequestQueue()
    gemini(sent, queue).performRequest(urls, "key", request, Recorder(streams = false))
    assertTrue(sent.isEmpty())
    assertEquals(1, queue.requests.size)
  }

  private fun aiService(sent: MutableList<Sent>, queue: RequestQueue) =
    AiServiceRequestPerformer(
      RuntimeEnvironment.getApplication(),
      queueOverride = queue,
      streamTransport = { url, _, body, _, _, listener ->
        val s = Sent(url, body, listener)
        sent += s
        OnlineAiStream.Cancellable { s.cancelled = true }
      },
    )

  @Test
  fun anAiServiceDescriptionAsksForStream() {
    val sent = mutableListOf<Sent>()
    val callback = Recorder()
    aiService(sent, RecordingRequestQueue())
      .performRequest("https://streams.example.com/v1", "model", listOf("key"), request, callback)
    assertEquals("https://streams.example.com/v1/chat/completions", sent.single().url)
    assertTrue(sent.single().body.getBoolean("stream"))
    sent[0].listener.onChunk("A cat")
    sent[0].listener.onComplete(text("A cat"))
    idle()
    assertEquals(listOf("A cat"), callback.chunks)
    assertEquals(1, callback.responses.size)
  }

  @Test
  fun aServiceThatRefusesStreamIsAskedAsOneFromThenOn() {
    val sent = mutableListOf<Sent>()
    val queue = RecordingRequestQueue()
    val performer = aiService(sent, queue)
    performer.performRequest("https://nostream.example.com/v1", "model", listOf("key"), request, Recorder())
    sent[0].listener.onFailure(
      GeminiFailure.fromResponse(400, "{\"error\":{\"message\":\"stream is not supported\"}}"),
      null,
      false,
    )
    idle()
    assertEquals(1, queue.requests.size)
    assertFalse(String(queue.requests[0].body).contains("\"stream\""))

    performer.performRequest("https://nostream.example.com/v1", "model", listOf("key"), request, Recorder())
    assertEquals(1, sent.size)
    assertEquals(2, queue.requests.size)
  }
}
