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

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ApiKeyPoolTest {
  @Before
  fun setUp() {
    ApiKeyPool.clearAll()
  }

  @Test
  fun parseKeysSupportsCommasAndNewlinesAndDeduplicates() {
    val keys =
      GeminiApiKey.parseKeys(
        "AIzaKeyOne123456, AIzaKeyTwo123456\nAIzaKeyOne123456\r\nAIzaKeyThree1234"
      )
    assertEquals(listOf("AIzaKeyOne123456", "AIzaKeyTwo123456", "AIzaKeyThree1234"), keys)
  }

  @Test
  fun parseKeysSupportsMultipleKeysOnNewlines() {
    val keys = GeminiApiKey.parseKeys("AIzaKeyOne123456\nAIzaKeyTwo123456")
    assertEquals(listOf("AIzaKeyOne123456", "AIzaKeyTwo123456"), keys)
  }

  @Test
  fun rotatesAndBansForFiveMinutesOnRateLimitQuota() {
    val keys = listOf("key-1-aaaaaaaaaaaa", "key-2-bbbbbbbbbbbb")
    val now = 1_700_000_000_000L
    val quotaFailure = GeminiFailure(GeminiFailure.Kind.QUOTA, statusCode = 429, message = "Rate limit")

    val shouldRotate =
      ApiKeyPool.onFailure("gemini", keys[0], "gemini-2.5-flash", quotaFailure, keys.size, now)

    assertTrue(shouldRotate)
    assertTrue(ApiKeyPool.isBanned("gemini", keys[0], "gemini-2.5-flash", now + 60_000L))
    assertEquals(
      listOf("key-2-bbbbbbbbbbbb"),
      ApiKeyPool.availableKeys("gemini", keys, "gemini-2.5-flash", now + 60_000L),
    )
    assertFalse(ApiKeyPool.isBanned("gemini", keys[0], "gemini-2.5-flash", now + 5 * 60_000L))
  }

  @Test
  fun dailyQuotaBansUntilNextUtcMidnight() {
    val body =
      """
      {
        "error": {
          "code": 429,
          "status": "RESOURCE_EXHAUSTED",
          "message": "Quota exceeded",
          "details": [
            {
              "@type": "type.googleapis.com/google.rpc.QuotaFailure",
              "violations": [{"quotaId": "GenerateRequestsPerDayPerProjectPerModel-FreeTier"}]
            }
          ]
        }
      }
      """.trimIndent()
    val failure = GeminiFailure.fromResponse(429, body)
    assertEquals(GeminiFailure.Kind.QUOTA, failure.kind)
    assertTrue(failure.isDailyQuota)

    val now = 1_700_000_000_000L
    val nextMidnight = ApiKeyPool.nextUtcMidnightMs(now)
    ApiKeyPool.onFailure("gemini", "key-1-aaaaaaaaaaaa", "gemini-2.5-flash", failure, 2, now)

    assertTrue(ApiKeyPool.isBanned("gemini", "key-1-aaaaaaaaaaaa", "gemini-2.5-flash", nextMidnight - 1))
    assertFalse(ApiKeyPool.isBanned("gemini", "key-1-aaaaaaaaaaaa", "gemini-2.5-flash", nextMidnight))
  }

  @Test
  fun doesNotRotateOn403Or401Or400Or503() {
    val keys = listOf("key-1-aaaaaaaaaaaa", "key-2-bbbbbbbbbbbb")
    val now = 1_700_000_000_000L
    val forbidden = GeminiFailure.fromResponse(403, """{"error":{"message":"Forbidden"}}""")
    val unauthorized = GeminiFailure.fromResponse(401, """{"error":{"message":"Unauthorized"}}""")
    val badRequest = GeminiFailure.fromResponse(400, """{"error":{"message":"Bad request"}}""")
    val busy = GeminiFailure.fromResponse(503, """{"error":{"message":"Service unavailable"}}""")

    assertFalse(ApiKeyPool.onFailure("gemini", keys[0], "m", forbidden, keys.size, now))
    assertFalse(ApiKeyPool.onFailure("gemini", keys[0], "m", unauthorized, keys.size, now))
    assertFalse(ApiKeyPool.onFailure("gemini", keys[0], "m", badRequest, keys.size, now))
    assertFalse(ApiKeyPool.onFailure("gemini", keys[0], "m", busy, keys.size, now))
    assertFalse(ApiKeyPool.isBanned("gemini", keys[0], "m", now))
  }

  @Test
  fun remembersLastWorkingKeyOrder() {
    val keys = listOf("key-1-aaaaaaaaaaaa", "key-2-bbbbbbbbbbbb", "key-3-cccccccccccc")
    ApiKeyPool.noteSuccess("openai", keys[1])
    assertEquals(
      listOf("key-2-bbbbbbbbbbbb", "key-3-cccccccccccc", "key-1-aaaaaaaaaaaa"),
      ApiKeyPool.availableKeys("openai", keys, "gpt-4o"),
    )
  }
}
