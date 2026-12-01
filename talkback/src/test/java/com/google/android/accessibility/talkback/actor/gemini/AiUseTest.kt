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

package com.google.android.accessibility.talkback.actor.gemini

import com.google.android.accessibility.talkback.directtouch.FakeSharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AiUseTest {
  private fun withClaudeAndOpenAi(): FakeSharedPreferences {
    val prefs = FakeSharedPreferences()
    AiProvider.CLAUDE.setApiKey(prefs, "claude-key")
    AiProvider.CLAUDE.setModel(prefs, "claude-model")
    AiProvider.OPENAI.setApiKey(prefs, "openai-key")
    AiProvider.OPENAI.setModel(prefs, "openai-model")
    AiProvider.setActive(prefs, AiProvider.CLAUDE)
    return prefs
  }

  @Test
  fun everyUseIsTheServiceInUseByDefault() {
    val prefs = withClaudeAndOpenAi()
    for (use in AiUse.entries) {
      assertNull(use.chosenService(prefs))
      assertEquals(AiProvider.CLAUDE, use.provider(prefs))
      assertEquals("claude-model", AiService.model(prefs, use))
      assertEquals("claude-key", AiService.apiKey(prefs, use))
      assertFalse(use.isChosenNotReady(prefs))
    }
  }

  @Test
  fun eachUseHasItsOwnServiceAndModel() {
    val prefs = withClaudeAndOpenAi()
    AiUse.TRANSLATION.setChoice(prefs, AiProvider.OPENAI, " openai-mini ")
    assertEquals(AiProvider.OPENAI, AiUse.TRANSLATION.provider(prefs))
    assertEquals("https://api.openai.com/v1", AiService.address(prefs, AiUse.TRANSLATION))
    assertEquals("openai-mini", AiService.model(prefs, AiUse.TRANSLATION))
    assertEquals("openai-key", AiService.apiKey(prefs, AiUse.TRANSLATION))
    assertEquals("api.openai.com", AiService.host(prefs, AiUse.TRANSLATION))
    // Descriptions and the rest still use the service in use.
    assertEquals(AiProvider.CLAUDE, AiUse.DESCRIPTIONS.provider(prefs))
    assertEquals("claude-model", AiService.model(prefs, AiUse.DESCRIPTIONS))
    assertEquals(AiProvider.CLAUDE, AiUse.GENERAL.provider(prefs))
    // Without a model of its own, the model in the service's settings.
    AiUse.DESCRIPTIONS.setChoice(prefs, AiProvider.OPENAI)
    assertEquals("openai-model", AiService.model(prefs, AiUse.DESCRIPTIONS))
    assertEquals("", AiUse.DESCRIPTIONS.chosenModel(prefs))
  }

  @Test
  fun sameAsAiServicesClearsTheModel() {
    val prefs = withClaudeAndOpenAi()
    AiUse.DESCRIPTIONS.setChoice(prefs, AiProvider.OPENAI, "openai-mini")
    AiUse.DESCRIPTIONS.setChoice(prefs, null)
    assertNull(AiUse.DESCRIPTIONS.chosenService(prefs))
    assertEquals("", AiUse.DESCRIPTIONS.chosenModel(prefs))
    assertEquals("claude-model", AiService.model(prefs, AiUse.DESCRIPTIONS))
    AiUse.DESCRIPTIONS.setChoice(prefs, AiProvider.NONE)
    assertNull(AiUse.DESCRIPTIONS.chosenService(prefs))
  }

  @Test
  fun aChosenServiceThatIsNotSetUpGivesWayToTheServiceInUse() {
    val prefs = withClaudeAndOpenAi()
    AiUse.TRANSLATION.setChoice(prefs, AiProvider.OPENAI, "openai-mini")
    AiProvider.OPENAI.setApiKey(prefs, "")
    assertTrue(AiUse.TRANSLATION.isChosenNotReady(prefs))
    assertEquals(AiProvider.CLAUDE, AiUse.TRANSLATION.provider(prefs))
    // The chosen model belongs to the chosen service, not to the one that answers instead.
    assertEquals("claude-model", AiService.model(prefs, AiUse.TRANSLATION))
    assertTrue(AiService.isSetUp(prefs, AiUse.TRANSLATION))
  }

  @Test
  fun aUseCanChooseAServiceWhileNoneIsInUse() {
    val prefs = withClaudeAndOpenAi()
    AiProvider.setActive(prefs, AiProvider.NONE)
    assertFalse(AiService.isSetUp(prefs, AiUse.DESCRIPTIONS))
    AiUse.DESCRIPTIONS.setChoice(prefs, AiProvider.OPENAI)
    assertTrue(AiService.isSetUp(prefs, AiUse.DESCRIPTIONS))
    assertFalse(AiService.isSetUp(prefs, AiUse.TRANSLATION))
  }

  @Test
  fun geminiForAUseAsksItsModelThenFlashLite() {
    val prefs = withClaudeAndOpenAi()
    AiProvider.GEMINI.setApiKey(prefs, "gemini-key")
    assertEquals(GeminiModel.chain(prefs), AiUse.DESCRIPTIONS.geminiChain(prefs))
    AiUse.DESCRIPTIONS.setChoice(prefs, AiProvider.GEMINI, "gemini-3.8-pro")
    assertEquals(AiProvider.GEMINI, AiUse.DESCRIPTIONS.provider(prefs))
    assertFalse(AiService.isSetUp(prefs, AiUse.DESCRIPTIONS))
    assertEquals(
      listOf("gemini-3.8-pro", GeminiModel.FALLBACK),
      AiUse.DESCRIPTIONS.geminiChain(prefs),
    )
    // The Gemini model in Gemini settings stays for other uses.
    assertEquals(GeminiModel.chain(prefs), AiUse.GENERAL.geminiChain(prefs))
    assertEquals(GeminiModel.chain(prefs), AiUse.TRANSLATION.geminiChain(prefs))
  }

  @Test
  fun sandflyProKeepsItsOwnModel() {
    val prefs = withClaudeAndOpenAi()
    AiUse.TRANSLATION.setChoice(prefs, AiProvider.SANDFLY_PRO, "other-model")
    assertEquals("", AiUse.TRANSLATION.chosenModel(prefs))
  }
}
