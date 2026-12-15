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

import io.github.aaron_gh.sandfly.screenreader.BuildConfig
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.directtouch.FakeSharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class GeminiModelFallbackTest {
  @Test
  fun defaultFallbackUsesBuiltInThenFlashLite() {
    val prefs = FakeSharedPreferences()
    assertEquals("", GeminiModel.fallback(prefs))
    assertEquals(
      listOf(BuildConfig.GEMINI_MODEL, GeminiModel.FALLBACK),
      GeminiModel.chain(prefs),
    )
  }

  @Test
  fun disabledFallbackStopsAfterPrimaryModel() {
    val prefs = FakeSharedPreferences()
    GeminiModel.setFallback(prefs, GeminiModel.FALLBACK_NONE)
    assertEquals(GeminiModel.FALLBACK_NONE, GeminiModel.fallback(prefs))
    assertEquals(listOf(BuildConfig.GEMINI_MODEL), GeminiModel.chain(prefs))

    GeminiModel.setChosen(prefs, "gemini-2.5-pro")
    assertEquals(listOf("gemini-2.5-pro"), GeminiModel.chain(prefs))
  }

  @Test
  fun customFallbackIsUsedAndDeduplicatedAgainstPrimary() {
    val prefs = FakeSharedPreferences()
    GeminiModel.setFallback(prefs, " gemini-2.5-flash-lite ")
    assertEquals("gemini-2.5-flash-lite", GeminiModel.fallback(prefs))
    assertEquals(
      listOf(BuildConfig.GEMINI_MODEL, "gemini-2.5-flash-lite"),
      GeminiModel.chain(prefs),
    )

    GeminiModel.setChosen(prefs, "gemini-2.5-flash-lite")
    assertEquals(listOf("gemini-2.5-flash-lite"), GeminiModel.chain(prefs))

    GeminiModel.setFallback(prefs, "")
    assertEquals("", GeminiModel.fallback(prefs))
    assertEquals(
      listOf("gemini-2.5-flash-lite", GeminiModel.FALLBACK),
      GeminiModel.chain(prefs),
    )
  }

  @Test
  fun aiUseDescriptionsRespectsFallbackSetting() {
    val prefs = FakeSharedPreferences()
    AiUse.DESCRIPTIONS.setChoice(prefs, AiProvider.GEMINI, "gemini-3.8-pro")
    assertEquals(
      listOf("gemini-3.8-pro", GeminiModel.FALLBACK),
      AiUse.DESCRIPTIONS.geminiChain(prefs),
    )

    GeminiModel.setFallback(prefs, "gemini-2.5-flash-lite")
    assertEquals(
      listOf("gemini-3.8-pro", "gemini-2.5-flash-lite"),
      AiUse.DESCRIPTIONS.geminiChain(prefs),
    )

    GeminiModel.setFallback(prefs, GeminiModel.FALLBACK_NONE)
    assertEquals(listOf("gemini-3.8-pro"), AiUse.DESCRIPTIONS.geminiChain(prefs))
  }

  @Test
  fun chosenEqualToFallbackWithDefaultFallbackProducesSingleElementChain() {
    val prefs = FakeSharedPreferences()
    GeminiModel.setChosen(prefs, GeminiModel.FALLBACK)
    assertEquals("", GeminiModel.fallback(prefs))
    assertEquals(listOf(GeminiModel.FALLBACK), GeminiModel.chain(prefs))
  }

  @Test
  fun summariesStayIndependentBetweenPrimaryAndFallback() {
    val context = RuntimeEnvironment.getApplication()
    val prefs = FakeSharedPreferences()

    assertEquals(
      context.getString(R.string.summary_pref_gemini_model_automatic),
      GeminiModelPreference.primarySummary(context, prefs),
    )
    assertEquals(
      context.getString(R.string.summary_pref_gemini_fallback_model_automatic),
      GeminiModelPreference.fallbackSummary(context, prefs),
    )

    GeminiModel.setFallback(prefs, GeminiModel.FALLBACK_NONE)
    assertEquals(
      context.getString(R.string.summary_pref_gemini_model_no_fallback),
      GeminiModelPreference.primarySummary(context, prefs),
    )
    assertEquals(
      context.getString(R.string.ai_provider_none),
      GeminiModelPreference.fallbackSummary(context, prefs),
    )

    GeminiModel.setChosen(prefs, "gemini-2.5-pro")
    GeminiModel.setFallback(prefs, "gemini-2.5-flash")
    assertEquals("gemini-2.5-pro", GeminiModelPreference.primarySummary(context, prefs))
    assertEquals("gemini-2.5-flash", GeminiModelPreference.fallbackSummary(context, prefs))

    GeminiModel.setFallback(prefs, "")
    assertEquals(
      context.getString(R.string.summary_pref_gemini_model_chosen, "gemini-2.5-pro"),
      GeminiModelPreference.primarySummary(context, prefs),
    )
    assertEquals(
      context.getString(R.string.summary_pref_gemini_fallback_model_automatic),
      GeminiModelPreference.fallbackSummary(context, prefs),
    )
  }
}
