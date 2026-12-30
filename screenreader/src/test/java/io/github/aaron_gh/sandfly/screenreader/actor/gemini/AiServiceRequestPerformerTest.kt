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

import android.os.Looper
import com.android.volley.ClientError
import com.android.volley.Header
import com.android.volley.Network
import com.android.volley.NetworkResponse
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.ServerError
import com.android.volley.toolbox.NoCache
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.DataFieldUtils.GeminiResponse
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiRestRequestPerformer.GeminiRestResponseCallback
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import java.time.Duration
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers
import org.robolectric.util.ReflectionHelpers.ClassParameter

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AiServiceRequestPerformerTest {
  @Before
  fun setUp() {
    ApiKeyPool.clearAll()
  }

  private val validRequest =
    JSONObject()
      .put(
        "contents",
        JSONArray().put(JSONObject().put("parts", JSONArray().put(JSONObject().put("text", "hi")))),
      )

  @Test
  fun aFailureBeforeSendingComesAfterTheCallReturns() {
    val failures = mutableListOf<GeminiFailure>()
    val callback = recordingCallback(failures)
    AiServiceRequestPerformer(RuntimeEnvironment.getApplication())
      .performRequest("http://example.com", "model", listOf("key"), JSONObject(), callback)
    // The caller starts its progress tone here, which the failure has to stop.
    assertTrue(failures.isEmpty())
    shadowOf(Looper.getMainLooper()).idle()
    assertEquals(1, failures.size)
  }

  @Test
  fun cancelDuringInFlightRequestStopsRetryChain() {
    val queue = RecordingRequestQueue()
    val performer =
      AiServiceRequestPerformer(RuntimeEnvironment.getApplication(), queueOverride = queue)
    val failures = mutableListOf<GeminiFailure>()
    performer.performRequest(
      "https://example.com",
      "model",
      listOf("key"),
      validRequest,
      recordingCallback(failures),
    )

    assertEquals(1, queue.requests.size)
    val inFlight = queue.requests.single()
    performer.cancel()
    assertTrue(inFlight.isCanceled)

    inFlight.deliverError(ServerError(NetworkResponse(503, ByteArray(0), false, 0L, emptyList())))
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(10))

    assertEquals(1, queue.requests.size)
    assertTrue(failures.isEmpty())
  }

  @Test
  fun cancelDuringInFlightRequestDropsLateSuccess() {
    val queue = RecordingRequestQueue()
    val performer =
      AiServiceRequestPerformer(RuntimeEnvironment.getApplication(), queueOverride = queue)
    val responses = mutableListOf<GeminiResponse>()
    val failures = mutableListOf<GeminiFailure>()
    performer.performRequest(
      "https://example.com",
      "model",
      listOf("key"),
      validRequest,
      recordingCallback(failures, responses),
    )

    val inFlight = queue.requests.single()
    performer.cancel()
    assertTrue(inFlight.isCanceled)

    ReflectionHelpers.callInstanceMethod<Any>(
      inFlight,
      "deliverResponse",
      ClassParameter.from(Any::class.java, chatSuccessJson()),
    )
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(10))

    assertTrue(responses.isEmpty())
    assertTrue(failures.isEmpty())
  }

  @Test
  fun cancelWhileRetryIsPostedDropsPendingRetry() {
    val queue = RecordingRequestQueue()
    val performer =
      AiServiceRequestPerformer(RuntimeEnvironment.getApplication(), queueOverride = queue)
    val failures = mutableListOf<GeminiFailure>()
    performer.performRequest(
      "https://example.com",
      "model",
      listOf("key"),
      validRequest,
      recordingCallback(failures),
    )

    queue.requests.single().deliverError(
      ServerError(NetworkResponse(503, ByteArray(0), false, 0L, emptyList()))
    )
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(500))
    assertEquals(1, queue.requests.size)

    performer.cancel()
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(10))

    assertEquals(1, queue.requests.size)
    assertTrue(failures.isEmpty())
  }

  @Test
  fun cancelRetriesKeepsInitialAttemptAliveWithoutRetrying() {
    val queue = RecordingRequestQueue()
    val performer =
      AiServiceRequestPerformer(RuntimeEnvironment.getApplication(), queueOverride = queue)
    val responses = mutableListOf<GeminiResponse>()
    val failures = mutableListOf<GeminiFailure>()
    performer.performRequest(
      "https://example.com",
      "model",
      listOf("key"),
      validRequest,
      recordingCallback(failures, responses),
    )

    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(35))
    performer.cancelRetries()
    val first = queue.requests.single()
    assertFalse(first.isCanceled)

    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(7))
    ReflectionHelpers.callInstanceMethod<Any>(
      first,
      "deliverResponse",
      ClassParameter.from(Any::class.java, chatSuccessJson()),
    )
    assertEquals(1, responses.size)
    assertTrue(failures.isEmpty())

    // A later 503 after cancelRetries() fails at once instead of posting a retry.
    performer.performRequest(
      "https://example.com",
      "model",
      listOf("key"),
      validRequest,
      recordingCallback(failures, responses),
    )
    performer.cancelRetries()
    queue.requests[1].deliverError(
      ServerError(NetworkResponse(503, ByteArray(0), false, 0L, emptyList()))
    )
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(10))
    assertEquals(2, queue.requests.size)
    assertEquals(1, failures.size)
  }

  @Test
  fun nonRetryablePerformerDoesNotRetry503() {
    val queue = RecordingRequestQueue()
    val performer =
      AiServiceRequestPerformer(RuntimeEnvironment.getApplication(), retryWhenBusy = false, queue)
    val failures = mutableListOf<GeminiFailure>()
    performer.performRequest(
      "https://example.com",
      "model",
      listOf("key"),
      validRequest,
      recordingCallback(failures),
    )

    queue.requests.single().deliverError(
      ServerError(NetworkResponse(503, ByteArray(0), false, 0L, emptyList()))
    )
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(10))

    assertEquals(1, queue.requests.size)
    assertEquals(1, failures.size)
    assertEquals(503, failures.single().statusCode)
  }

  @Test
  fun server500WithoutRetryAfterIsNotRetried() {
    val queue = RecordingRequestQueue()
    val performer =
      AiServiceRequestPerformer(RuntimeEnvironment.getApplication(), queueOverride = queue)
    val failures = mutableListOf<GeminiFailure>()
    performer.performRequest(
      "https://example.com",
      "model",
      listOf("key"),
      validRequest,
      recordingCallback(failures),
    )

    queue.requests[0].deliverError(
      ServerError(NetworkResponse(500, ByteArray(0), false, 0L, emptyList()))
    )
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(10))

    assertEquals(1, queue.requests.size)
    assertEquals(1, failures.size)
    assertEquals(500, failures.single().statusCode)
  }

  @Test
  fun retryableStatusesAndRetryAfterAreRetried() {
    val queue = RecordingRequestQueue()
    val performer =
      AiServiceRequestPerformer(RuntimeEnvironment.getApplication(), queueOverride = queue)
    val failures = mutableListOf<GeminiFailure>()
    performer.performRequest(
      "https://example.com",
      "model",
      listOf("key"),
      validRequest,
      recordingCallback(failures),
    )

    // 529 (overloaded) retries after default round-0 delay (1_000 ms).
    queue.requests[0].deliverError(
      ServerError(NetworkResponse(529, ByteArray(0), false, 0L, emptyList()))
    )
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(999))
    assertEquals(1, queue.requests.size)
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(1))
    assertEquals(2, queue.requests.size)

    // 429 with Retry-After header waits the longer 2 s delay, then stops on 400.
    queue.requests[1].deliverError(
      ClientError(
        NetworkResponse(429, ByteArray(0), false, 0L, listOf(Header("Retry-After", "2")))
      )
    )
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(1_999))
    assertEquals(2, queue.requests.size)
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(1))
    assertEquals(3, queue.requests.size)

    queue.requests[2].deliverError(
      ClientError(NetworkResponse(400, ByteArray(0), false, 0L, emptyList()))
    )
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(10))

    assertEquals(3, queue.requests.size)
    assertEquals(1, failures.size)
    assertEquals(400, failures.single().statusCode)
  }

  @Test
  fun retryAfterLongerThanWindowIsNotRetried() {
    val queue = RecordingRequestQueue()
    val performer =
      AiServiceRequestPerformer(RuntimeEnvironment.getApplication(), queueOverride = queue)
    val failures = mutableListOf<GeminiFailure>()
    performer.performRequest(
      "https://example.com",
      "model",
      listOf("key"),
      validRequest,
      recordingCallback(failures),
    )

    queue.requests.single().deliverError(
      ClientError(
        NetworkResponse(429, ByteArray(0), false, 0L, listOf(Header("Retry-After", "1800")))
      )
    )
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(30))

    assertEquals(1, queue.requests.size)
    assertEquals(1, failures.size)
    assertEquals(429, failures.single().statusCode)
  }

  @Test
  fun retryKeepsLastAttemptInside35sAndStopsPastWindow() {
    val queue = RecordingRequestQueue()
    val performer =
      AiServiceRequestPerformer(RuntimeEnvironment.getApplication(), queueOverride = queue)
    val failures = mutableListOf<GeminiFailure>()
    performer.performRequest(
      "https://example.com",
      "model",
      listOf("key"),
      validRequest,
      recordingCallback(failures),
    )

    // Attempt 0 fails at 19 s; round-0 delay (1 s) starts attempt 1 at 20 s.
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(19))
    queue.requests[0].deliverError(
      ServerError(NetworkResponse(503, ByteArray(0), false, 0L, emptyList()))
    )
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1))
    assertEquals(2, queue.requests.size)
    // Remaining budget from 35 s at t=20 s is 15 s (not 60 s).
    assertEquals(15_000, queue.requests[1].retryPolicy.currentTimeout)

    // If attempt 1 fails at 21 s, round-1 delay (2 s) would exceed the 20 s window.
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1))
    queue.requests[1].deliverError(
      ServerError(NetworkResponse(503, ByteArray(0), false, 0L, emptyList()))
    )
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(10))

    assertEquals(2, queue.requests.size)
    assertEquals(1, failures.size)
    assertEquals(503, failures.single().statusCode)
  }

  @Test
  fun rotatesToSecondKeyOn429() {
    val queue = RecordingRequestQueue()
    val performer =
      AiServiceRequestPerformer(RuntimeEnvironment.getApplication(), queueOverride = queue)
    val responses = mutableListOf<GeminiResponse>()
    val failures = mutableListOf<GeminiFailure>()

    performer.performRequest(
      "https://example.com",
      "model",
      listOf("key-1", "key-2"),
      validRequest,
      recordingCallback(failures, responses),
    )

    assertEquals(1, queue.requests.size)
    assertEquals("Bearer key-1", queue.requests[0].headers["Authorization"])

    queue.requests[0].deliverError(
      ClientError(NetworkResponse(429, ByteArray(0), false, 0L, emptyList()))
    )
    shadowOf(Looper.getMainLooper()).idle()

    assertEquals(2, queue.requests.size)
    assertEquals("Bearer key-2", queue.requests[1].headers["Authorization"])

    ReflectionHelpers.callInstanceMethod<Any>(
      queue.requests[1],
      "deliverResponse",
      ClassParameter.from(Any::class.java, chatSuccessJson()),
    )
    shadowOf(Looper.getMainLooper()).idle()

    assertEquals(1, responses.size)
    assertTrue(failures.isEmpty())
  }

  @Test
  fun doesNotRotateOn401Or403() {
    val queue = RecordingRequestQueue()
    val performer =
      AiServiceRequestPerformer(RuntimeEnvironment.getApplication(), queueOverride = queue)
    val failures = mutableListOf<GeminiFailure>()

    performer.performRequest(
      "https://example.com",
      "model",
      listOf("key-1", "key-2"),
      validRequest,
      recordingCallback(failures),
    )
    queue.requests[0].deliverError(
      ClientError(NetworkResponse(401, ByteArray(0), false, 0L, emptyList()))
    )
    shadowOf(Looper.getMainLooper()).idle()

    assertEquals(1, queue.requests.size)
    assertEquals(1, failures.size)
    assertEquals(401, failures.single().statusCode)

    performer.performRequest(
      "https://example.com",
      "model",
      listOf("key-1", "key-2"),
      validRequest,
      recordingCallback(failures),
    )
    queue.requests[1].deliverError(
      ClientError(NetworkResponse(403, ByteArray(0), false, 0L, emptyList()))
    )
    shadowOf(Looper.getMainLooper()).idle()

    assertEquals(2, queue.requests.size)
    assertEquals(2, failures.size)
    assertEquals(403, failures.last().statusCode)
  }

  @Test
  fun cancelStopsRotationBeforeSecondKey() {
    val queue = RecordingRequestQueue()
    val performer =
      AiServiceRequestPerformer(RuntimeEnvironment.getApplication(), queueOverride = queue)
    val failures = mutableListOf<GeminiFailure>()

    performer.performRequest(
      "https://example.com",
      "model",
      listOf("key-1", "key-2"),
      validRequest,
      recordingCallback(failures),
    )
    performer.cancel()
    queue.requests.single().deliverError(
      ClientError(NetworkResponse(429, ByteArray(0), false, 0L, emptyList()))
    )
    shadowOf(Looper.getMainLooper()).idle()

    assertEquals(1, queue.requests.size)
    assertTrue(failures.isEmpty())
  }

  @Test
  fun localGemmaRequestPerformerRotatesAiServiceKeysOn429() {
    val context = RuntimeEnvironment.getApplication()
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    prefs.edit().clear().putString(AiProvider.PREF_ACTIVE, AiProvider.CLAUDE.id).commit()
    AiProvider.CLAUDE.setModel(prefs, "claude-test")
    AiProvider.CLAUDE.setApiKeys(prefs, listOf("key-1", "key-2"))

    val queue = RecordingRequestQueue()
    val aiService = AiServiceRequestPerformer(context, queueOverride = queue, use = AiUse.DESCRIPTIONS)
    val performer = LocalGemmaRequestPerformer(context, aiService, queue, AiUse.DESCRIPTIONS)
    val failures = mutableListOf<GeminiFailure>()

    performer.performRequest(
      emptyList(),
      "",
      validRequest,
      recordingCallback(failures),
    )

    assertEquals(1, queue.requests.size)
    assertEquals("Bearer key-1", queue.requests[0].headers["x-api-key"] ?: queue.requests[0].headers["Authorization"])
    queue.requests[0].deliverError(
      ClientError(NetworkResponse(429, ByteArray(0), false, 0L, emptyList()))
    )
    shadowOf(Looper.getMainLooper()).idle()

    assertEquals(2, queue.requests.size)
    assertEquals("Bearer key-2", queue.requests[1].headers["x-api-key"] ?: queue.requests[1].headers["Authorization"])
    assertTrue(failures.isEmpty())
  }

  @Test
  fun streamingRotatesToNextApiKeyOn429BeforeAnyChunk() {
    val keysUsed = mutableListOf<String>()
    val transport =
      AiServiceRequestPerformer.StreamTransport { _, apiKey, _, _, _, listener ->
        keysUsed += apiKey
        if (apiKey == "key-1") {
          listener.onFailure(GeminiFailure.fromResponse(429, """{"error":{"message":"Rate limit"}}"""), null, false)
        } else {
          listener.onComplete(AiService.parseChatResponse(chatSuccessJson(), false))
        }
        OnlineAiStream.Cancellable {}
      }
    val performer =
      AiServiceRequestPerformer(
        RuntimeEnvironment.getApplication(),
        queueOverride = RecordingRequestQueue(),
        streamTransport = transport,
      )
    val responses = mutableListOf<GeminiResponse>()
    val failures = mutableListOf<GeminiFailure>()
    val streamingCallback =
      object : GeminiRestResponseCallback {
        override fun streams() = true
        override fun onResponse(response: GeminiResponse) { responses += response }
        override fun onFailure(failure: GeminiFailure) { failures += failure }
        override fun onCancelled() {}
      }

    performer.performRequest(
      "https://example.com",
      "gpt-4o",
      listOf("key-1", "key-2"),
      validRequest,
      streamingCallback,
    )
    shadowOf(Looper.getMainLooper()).idle()

    assertEquals(listOf("key-1", "key-2"), keysUsed)
    assertTrue(failures.isEmpty())
    assertEquals("ok", responses.single().text())
  }

  private fun chatSuccessJson(): JSONObject =
    JSONObject()
      .put(
        "choices",
        JSONArray()
          .put(
            JSONObject()
              .put("message", JSONObject().put("content", "ok"))
              .put("finish_reason", "stop")
          ),
      )

  private fun recordingCallback(
    failures: MutableList<GeminiFailure>,
    responses: MutableList<GeminiResponse> = mutableListOf(),
  ) =
    object : GeminiRestResponseCallback {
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
}
