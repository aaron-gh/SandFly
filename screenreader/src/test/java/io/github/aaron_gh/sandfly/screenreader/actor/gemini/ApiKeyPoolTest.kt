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

import java.io.IOException
import java.util.Calendar
import java.util.TimeZone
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
  fun rotatesAndBansForRetryInSecondsWhenProvided() {
    val keys = listOf("key-1", "key-2")
    val now = 1_700_000_000_000L
    val quotaFailure =
      GeminiFailure(
        GeminiFailure.Kind.QUOTA,
        statusCode = 429,
        message = "Rate limit exceeded. Please retry in 12.5s.",
      )

    val shouldRotate =
      ApiKeyPool.onFailure("gemini", keys[0], "gemini-2.5-flash", quotaFailure, keys.size, now)

    assertTrue(shouldRotate)
    // 12.5s + 0.5s buffer = 13_000 ms
    assertTrue(ApiKeyPool.isBanned("gemini", keys[0], "gemini-2.5-flash", now + 12_999L))
    assertEquals(
      listOf("key-2"),
      ApiKeyPool.availableKeys("gemini", keys, "gemini-2.5-flash", now + 12_999L),
    )
    assertFalse(ApiKeyPool.isBanned("gemini", keys[0], "gemini-2.5-flash", now + 13_000L))
  }

  @Test
  fun rotatesAndBansForDefaultShortCooldownWithoutRetryHint() {
    val keys = listOf("key-1", "key-2")
    val now = 1_700_000_000_000L
    val quotaFailure = GeminiFailure(GeminiFailure.Kind.QUOTA, statusCode = 429, message = "Rate limit")

    val shouldRotate =
      ApiKeyPool.onFailure("gemini", keys[0], "gemini-2.5-flash", quotaFailure, keys.size, now)

    assertTrue(shouldRotate)
    assertTrue(ApiKeyPool.isBanned("gemini", keys[0], "gemini-2.5-flash", now + 14_999L))
    assertFalse(ApiKeyPool.isBanned("gemini", keys[0], "gemini-2.5-flash", now + 15_000L))
  }

  @Test
  fun dailyQuotaBansUntilNextPacificMidnight() {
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
    val nextPacificMidnight = ApiKeyPool.nextPacificMidnightMs(now)
    val cal = Calendar.getInstance(TimeZone.getTimeZone("America/Los_Angeles")).apply {
      timeInMillis = nextPacificMidnight
    }
    assertEquals(0, cal.get(Calendar.HOUR_OF_DAY))
    assertEquals(0, cal.get(Calendar.MINUTE))

    ApiKeyPool.onFailure("gemini", "key-1", "gemini-2.5-flash", failure, 2, now)

    assertTrue(ApiKeyPool.isBanned("gemini", "key-1", "gemini-2.5-flash", nextPacificMidnight - 1))
    assertFalse(ApiKeyPool.isBanned("gemini", "key-1", "gemini-2.5-flash", nextPacificMidnight))
  }

  @Test
  fun insufficientQuotaBansUntilNextPacificMidnight() {
    val now = 1_700_000_000_000L
    val nextPacificMidnight = ApiKeyPool.nextPacificMidnightMs(now)
    val failure =
      GeminiFailure(
        GeminiFailure.Kind.QUOTA,
        statusCode = 429,
        message = "You exceeded your current quota: insufficient_quota.",
      )

    ApiKeyPool.onFailure("openai", "key-1", "gpt-4o", failure, 2, now)
    assertTrue(ApiKeyPool.isBanned("openai", "key-1", "gpt-4o", now + 5 * 60_000L))
    assertFalse(ApiKeyPool.isBanned("openai", "key-1", "gpt-4o", nextPacificMidnight))
  }

  @Test
  fun openAiInsufficientQuotaCodeAndTypeBanUntilNextPacificMidnight() {
    val now = 1_700_000_000_000L
    val nextPacificMidnight = ApiKeyPool.nextPacificMidnightMs(now)
    val body =
      """{"error":{"message":"You exceeded your current quota, please check your plan and billing details.","type":"insufficient_quota","code":"insufficient_quota"}}"""
    val failure = GeminiFailure.fromResponse(429, body)

    assertTrue(failure.isDailyQuota)
    ApiKeyPool.onFailure("openai", "key-1", "gpt-4o", failure, 2, now)
    assertTrue(ApiKeyPool.isBanned("openai", "key-1", "gpt-4o", now + 5 * 60_000L))
    assertFalse(ApiKeyPool.isBanned("openai", "key-1", "gpt-4o", nextPacificMidnight))
  }

  @Test
  fun geminiPerDayQuotaFailureViolationBansUntilNextPacificMidnight() {
    val now = 1_700_000_000_000L
    val nextPacificMidnight = ApiKeyPool.nextPacificMidnightMs(now)
    val body =
      """{"error":{"code":429,"message":"Quota exceeded.","status":"RESOURCE_EXHAUSTED","details":[{"@type":"type.googleapis.com/google.rpc.QuotaFailure","violations":[{"quotaId":"GenerateRequestsPerDayPerProjectPerModel-FreeTier"}]}]}}"""
    val failure = GeminiFailure.fromResponse(429, body)

    assertTrue(failure.isDailyQuota)
    ApiKeyPool.onFailure("gemini", "key-1", "gemini-2.5-flash", failure, 2, now)
    assertTrue(ApiKeyPool.isBanned("gemini", "key-1", "gemini-2.5-flash", now + 5 * 60_000L))
    assertFalse(ApiKeyPool.isBanned("gemini", "key-1", "gemini-2.5-flash", nextPacificMidnight))
  }

  @Test
  fun whenAllKeysAreBannedReturnsOnlySoonestExpiringKey() {
    val keys = listOf("key-1", "key-2", "key-3")
    val now = 1_700_000_000_000L
    ApiKeyPool.onFailure(
      "gemini",
      "key-1",
      "m",
      GeminiFailure(GeminiFailure.Kind.QUOTA, 429, message = "retry in 30s"),
      keys.size,
      now,
    )
    ApiKeyPool.onFailure(
      "gemini",
      "key-2",
      "m",
      GeminiFailure(GeminiFailure.Kind.QUOTA, 429, message = "retry in 5s"),
      keys.size,
      now,
    )
    ApiKeyPool.onFailure(
      "gemini",
      "key-3",
      "m",
      GeminiFailure(GeminiFailure.Kind.QUOTA, 429, message = "retry in 20s"),
      keys.size,
      now,
    )

    assertEquals(listOf("key-2"), ApiKeyPool.availableKeys("gemini", keys, "m", now + 1_000L))
  }

  @Test
  fun doesNotRotateOn403Or401Or400Or503() {
    val keys = listOf("key-1", "key-2")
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
    val keys = listOf("key-1", "key-2", "key-3")
    ApiKeyPool.noteSuccess("openai", keys[1])
    assertEquals(
      listOf("key-2", "key-3", "key-1"),
      ApiKeyPool.availableKeys("openai", keys, "gpt-4o"),
    )
  }

  @Test
  fun runWithKeysRotatesOn429AndStopsOnNonQuotaError() {
    val keys = listOf("k1", "k2")
    val seen = mutableListOf<String>()
    val result =
      ApiKeyPool.runWithKeys(
        "gemini",
        keys,
        "m",
        { e -> if ((e as? IOException)?.message?.contains("429") == true) e.message else null },
      ) { k ->
        seen.add(k)
        if (k == "k1") throw IOException("HTTP 429: Please retry in 2s")
        "ok"
      }

    assertEquals("ok", result)
    assertEquals(listOf("k1", "k2"), seen)
    assertEquals(listOf("k2"), ApiKeyPool.availableKeys("gemini", keys, "m"))
  }

  @Test
  fun banMapEnforcesSizeLimit() {
    val now = 1_700_000_000_000L
    val failure = GeminiFailure(GeminiFailure.Kind.QUOTA, 429, message = "retry in 60s")
    for (i in 0 until 200) {
      ApiKeyPool.onFailure("other", "key-$i", "model-$i", failure, 2, now + i)
    }
    assertFalse(ApiKeyPool.isBanned("other", "key-0", "model-0", now + 200))
    assertTrue(ApiKeyPool.isBanned("other", "key-199", "model-199", now + 200))
  }
}
