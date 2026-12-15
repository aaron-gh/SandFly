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

import io.github.aaron_gh.sandfly.screenreader.directtouch.FakeSharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Test

class GeminiApiKeyTest {
  @Test
  fun parseKeysSplitsOnNewlinesAndDeduplicates() {
    assertEquals(
      listOf("key-one", "key-two", "short"),
      GeminiApiKey.parseKeys("  key-one \n\n key-two\r\nshort\nkey-one  "),
    )
  }

  @Test
  fun parseKeysPreservesCommasAndSemicolonsInsideSingleKey() {
    assertEquals(
      listOf("abc;def,ghi"),
      GeminiApiKey.parseKeys("abc;def,ghi"),
    )
    assertEquals(
      listOf("abc;def", "sk-short"),
      GeminiApiKey.parseKeys("abc;def\nsk-short"),
    )
  }

  @Test
  fun storageRoundTripsShortAndLongKeys() {
    val prefs = FakeSharedPreferences()
    val input = "sk-local\nAIzaSyD1234567890abcdef\nabc;def"
    GeminiApiKey.setUserKey(prefs, input)
    assertEquals(
      listOf("sk-local", "AIzaSyD1234567890abcdef", "abc;def"),
      GeminiApiKey.userKeys(prefs),
    )
    assertEquals("sk-local", GeminiApiKey.userKey(prefs))
    assertEquals("sk-local\nAIzaSyD1234567890abcdef\nabc;def", GeminiApiKey.rawUserKeys(prefs))
    assertEquals(
      GeminiApiKey.userKeys(prefs),
      GeminiApiKey.parseKeys(GeminiApiKey.rawUserKeys(prefs)),
    )
  }

  @Test
  fun aiProviderStoresAndReadsMultipleKeysOnePerLine() {
    val prefs = FakeSharedPreferences()
    AiProvider.OPENAI.setApiKey(prefs, "sk-1\nsk-2\nsk-1")
    assertEquals(listOf("sk-1", "sk-2"), AiProvider.OPENAI.apiKeys(prefs))
    assertEquals("sk-1", AiProvider.OPENAI.apiKey(prefs))
    assertEquals("sk-1\nsk-2", AiProvider.OPENAI.rawApiKeys(prefs))

    AiProvider.OPENAI.setApiKey(prefs, "   \n  ")
    assertEquals(emptyList<String>(), AiProvider.OPENAI.apiKeys(prefs))
    assertEquals("", AiProvider.OPENAI.apiKey(prefs))
  }
}
