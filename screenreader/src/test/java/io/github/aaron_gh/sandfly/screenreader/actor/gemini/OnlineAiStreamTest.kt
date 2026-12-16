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

import io.github.aaron_gh.sandfly.screenreader.actor.gemini.DataFieldUtils.GeminiResponse
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.OnlineAiStream.SseReader
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.OnlineAiStream.StreamLimitException
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.OnlineAiStream.StreamedErrorException
import java.io.IOException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class OnlineAiStreamTest {
  private fun source(text: String) = Buffer().writeUtf8(text)

  private fun events(text: String): List<String> {
    val out = mutableListOf<String>()
    SseReader(source(text)).forEachData {
      out += it
      true
    }
    return out
  }

  @Test
  fun eventsJoinDataLinesAndSkipCommentsAndOtherFields() {
    val stream =
      ": keep-alive\r\nevent: message\r\ndata: {\"a\":\r\ndata:1}\r\nid: 7\r\n\r\n" +
        "data: second\n\ndata: last without a blank line"
    assertEquals(listOf("{\"a\":\n1}", "second", "last without a blank line"), events(stream))
  }

  @Test
  fun doneEndsTheStream() {
    assertEquals(listOf("one"), events("data: one\n\ndata: [DONE]\n\ndata: two\n\n"))
  }

  @Test
  fun aLineOverTheLimitIsRefused() {
    val long = "data: " + "x".repeat(OnlineAiStream.MAX_LINE_BYTES) + "\n\n"
    try {
      events(long)
      fail()
    } catch (e: StreamLimitException) {
      // Expected.
    }
  }

  @Test
  fun anEventOverTheLimitIsRefused() {
    val line = "data: " + "x".repeat(40_000) + "\n"
    try {
      events(line + line + "\n")
      fail()
    } catch (e: StreamLimitException) {
      // Expected.
    }
  }

  @Test
  fun aStreamOverTheLimitIsRefused() {
    val comment = ": " + "x".repeat(60_000) + "\n"
    val text = StringBuilder()
    while (text.length <= OnlineAiStream.MAX_STREAM_BYTES) text.append(comment)
    try {
      events(text.toString())
      fail()
    } catch (e: StreamLimitException) {
      // Expected.
    }
  }

  @Test
  fun geminiEventsGiveTheTextWithoutThoughts() {
    val chunks = mutableListOf<String>()
    val response =
      OnlineAiStream.parseGeminiEvents(
        source(
          "data: {\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"plan\",\"thought\":true},{\"text\":\"A cat \"}]}}]}\n\n" +
            "data: {\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"on a sofa.\"}]},\"finishReason\":\"STOP\"}]}\n\n"
        )
      ) {
        chunks += it
      }
    assertEquals(listOf("A cat ", "on a sofa."), chunks)
    assertEquals("A cat on a sofa.", response.text())
    assertEquals(DataFieldUtils.FINISH_REASON_STOP, response.finishReason())
  }

  @Test
  fun aGeminiErrorEventIsAFailure() {
    try {
      OnlineAiStream.parseGeminiEvents(
        source("data: {\"error\":{\"code\":503,\"message\":\"The model is overloaded.\",\"status\":\"UNAVAILABLE\"}}\n\n")
      ) {}
      fail()
    } catch (e: StreamedErrorException) {
      assertEquals(GeminiFailure.Kind.BUSY, e.failure.kind)
    }
  }

  @Test
  fun theTextIsBoundedAndReadingStopsAtTheLimit() {
    val piece = "x".repeat(10_000)
    val event = "data: {\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"$piece\"}]}}]}\n\n"
    var chunked = 0
    val response = OnlineAiStream.parseGeminiEvents(source(event.repeat(10))) { chunked += it.length }
    assertEquals(OnlineAiStream.MAX_TEXT_CHARS, response.text()!!.length)
    assertEquals(OnlineAiStream.MAX_TEXT_CHARS, chunked)
    assertEquals(DataFieldUtils.FINISH_REASON_STOP, response.finishReason())
  }

  @Test
  fun chatEventsGiveTheTextAndFinishReason() {
    val chunks = mutableListOf<String>()
    val response =
      OnlineAiStream.parseChatEvents(
        source(
          "data: {\"choices\":[{\"delta\":{\"role\":\"assistant\"}}]}\n\n" +
            "data: {\"choices\":[{\"delta\":{\"content\":\"A cat \"}}]}\n\n" +
            "data: {\"choices\":[{\"delta\":{\"content\":[{\"type\":\"text\",\"text\":\"on a sofa.\"}]},\"finish_reason\":\"length\"}]}\n\n" +
            "data: [DONE]\n\n"
        ),
        wantsJson = false,
      ) {
        chunks += it
      }
    assertEquals(listOf("A cat ", "on a sofa."), chunks)
    assertEquals("A cat on a sofa.", response.text())
    assertEquals(DataFieldUtils.FINISH_REASON_STOP, response.finishReason())
  }

  @Test
  fun aChatErrorEventIsAFailure() {
    try {
      OnlineAiStream.parseChatEvents(
        source("data: {\"choices\":[{\"delta\":{\"content\":\"A\"}}]}\n\ndata: {\"error\":{\"message\":\"Stopped.\",\"type\":\"server_error\"}}\n\n"),
        wantsJson = false,
      ) {}
      fail()
    } catch (e: StreamedErrorException) {
      assertEquals("Stopped.", e.failure.message)
    }
  }

  @Test
  fun boundedReadsCutOffOrRefuse() {
    assertEquals("abc", OnlineAiStream.readBounded(source("abcdef"), 3, truncate = true))
    assertEquals("abc", OnlineAiStream.readBounded(source("abc"), 3, truncate = false))
    try {
      OnlineAiStream.readBounded(source("abcd"), 3, truncate = false)
      fail()
    } catch (e: StreamLimitException) {
      // Expected.
    }
  }

  private class Recorder : OnlineAiStream.Listener {
    val chunks = mutableListOf<String>()
    val completed = mutableListOf<GeminiResponse>()
    val failures = mutableListOf<Pair<GeminiFailure, Boolean>>()
    var headers: Map<String, String>? = null
    var throwOnChunk = false

    override fun onChunk(delta: String) {
      if (throwOnChunk) throw IllegalStateException("listener broke")
      chunks += delta
    }

    override fun onComplete(response: GeminiResponse) {
      completed += response
    }

    override fun onFailure(
      failure: GeminiFailure,
      headers: Map<String, String>?,
      emittedAnyChunk: Boolean,
    ) {
      failures += failure to emittedAnyChunk
      this.headers = headers
    }
  }

  private fun response(code: Int, body: String, contentType: String = "application/json") =
    Response.Builder()
      .request(Request.Builder().url("https://example.com/").build())
      .protocol(Protocol.HTTP_1_1)
      .code(code)
      .message("x")
      .header("Retry-After", "1")
      .body(body.toResponseBody(contentType.toMediaType()))
      .build()

  private val geminiParser: (Response, (String) -> Unit) -> GeminiResponse = { res, onChunk ->
    OnlineAiStream.parseGeminiEvents(res.body.source(), onChunk)
  }

  @Test
  fun aJsonBodyThatIsNotJsonIsOneFailure() {
    val recorder = Recorder()
    OnlineAiStream.handleResponse(response(200, "not json"), { false }, recorder) { res, _ ->
      DataFieldUtils.parseGeminiResponse(JSONObject(res.body.string()))
    }
    assertEquals(1, recorder.failures.size)
    assertFalse(recorder.failures.single().second)
    assertTrue(recorder.completed.isEmpty())
  }

  @Test
  fun aFailureAfterTextSaysSo() {
    val recorder = Recorder()
    OnlineAiStream.handleResponse(response(200, "", "text/event-stream"), { false }, recorder) {
      _,
      onChunk ->
      onChunk("A cat")
      throw IOException("connection reset")
    }
    assertEquals(listOf("A cat"), recorder.chunks)
    assertEquals(GeminiFailure.Kind.NO_CONNECTION, recorder.failures.single().first.kind)
    assertTrue(recorder.failures.single().second)
  }

  @Test
  fun anExceptionFromTheListenerIsAFailure() {
    val recorder = Recorder().apply { throwOnChunk = true }
    OnlineAiStream.handleResponse(
      response(200, "data: {\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"A\"}]}}]}\n\n", "text/event-stream"),
      { false },
      recorder,
      geminiParser,
    )
    assertEquals(1, recorder.failures.size)
    assertTrue(recorder.completed.isEmpty())
  }

  @Test
  fun anErrorStatusIsAFailureWithItsHeaders() {
    val recorder = Recorder()
    OnlineAiStream.handleResponse(
      response(429, "{\"error\":{\"code\":429,\"message\":\"Quota exceeded.\",\"status\":\"RESOURCE_EXHAUSTED\"}}"),
      { false },
      recorder,
      geminiParser,
    )
    assertEquals(GeminiFailure.Kind.QUOTA, recorder.failures.single().first.kind)
    assertEquals("1", recorder.headers!!["Retry-After"])
  }

  @Test
  fun aCancelledRequestTellsNothing() {
    val recorder = Recorder()
    OnlineAiStream.handleResponse(response(200, "not json"), { true }, recorder, geminiParser)
    assertTrue(recorder.failures.isEmpty())
    assertTrue(recorder.completed.isEmpty())
  }

  @Test
  fun theStreamingAddressOfGemini() {
    assertEquals(
      "https://g/models/m:streamGenerateContent?alt=sse",
      OnlineAiStream.geminiStreamUrl("https://g/models/m:generateContent"),
    )
  }
}
