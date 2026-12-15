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

package io.github.aaron_gh.sandfly.screenreader.translation

import io.github.aaron_gh.sandfly.screenreader.actor.gemini.AiProvider
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.AiUse
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.LocalModel
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.OnDeviceAiSettings
import io.github.aaron_gh.sandfly.screenreader.directtouch.FakeSharedPreferences
import io.github.aaron_gh.sandfly.screenreader.translation.TranslationChoice.Model
import io.github.aaron_gh.sandfly.screenreader.translation.TranslationChoice.Provider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TranslationChoiceTest {
  private val hyMt = LocalModel.translationOnlyChoices.first()

  @Test
  fun theDefaultIsMlKitOrSameAsAiServicesWithoutIt() {
    assertEquals(TranslationChoice.MlKit, TranslationChoice.current(FakeSharedPreferences(), true))
    assertEquals(TranslationChoice.SameAsAiServices, TranslationChoice.current(FakeSharedPreferences(), false))
  }

  @Test
  fun eachChoiceIsReadBackAsItWasSet() {
    val prefs = FakeSharedPreferences()
    for (choice in
      listOf(
        TranslationChoice.MlKit,
        Model(hyMt),
        Model(LocalModel.E2B),
        TranslationChoice.SameAsAiServices,
        Provider(AiProvider.CLAUDE, "claude-haiku-5"),
        Provider(AiProvider.GEMINI),
        TranslationChoice.Web(TranslationService.DEEPL),
      )) {
      TranslationChoice.set(prefs, choice)
      assertEquals(choice, TranslationChoice.current(prefs, true))
    }
  }

  @Test
  fun aChoiceClearsTheOthers() {
    val prefs = FakeSharedPreferences()
    TranslationChoice.set(prefs, Provider(AiProvider.CLAUDE, "claude-haiku-5"))
    TranslationChoice.set(prefs, Model(hyMt))
    assertNull(AiUse.TRANSLATION.chosenService(prefs))
    TranslationChoice.set(prefs, Provider(AiProvider.CLAUDE))
    assertNull(prefs.getString(OnDeviceAiSettings.PREF_TRANSLATION_MODEL, null))
    TranslationChoice.set(prefs, TranslationChoice.Web(TranslationService.MICROSOFT))
    assertNull(AiUse.TRANSLATION.chosenService(prefs))
    assertEquals(TranslationService.MICROSOFT, TranslationSettings.service(prefs, true))
  }

  @Test
  fun aReplacedModelShowsAsItsReplacement() {
    val prefs = FakeSharedPreferences()
    TranslationChoice.set(prefs, Model(LocalModel.fromId("lfm25-vl-3b")!!))
    assertEquals(Model(LocalModel.fromId("lfm3-vl-2b")!!), TranslationChoice.current(prefs, true))
  }

  /** Translation service AI service, with all three settings of earlier versions set. */
  private fun oldSettings(model: LocalModel): FakeSharedPreferences =
    FakeSharedPreferences().apply {
      TranslationSettings.setService(this, TranslationService.AI)
      OnDeviceAiSettings.setTranslationModel(this, model)
      AiUse.TRANSLATION.setChoice(this, AiProvider.CLAUDE, "claude-haiku-5")
    }

  @Test
  fun migration_keepsTheModelThatOnDeviceAiUsed() {
    val prefs = oldSettings(LocalModel.E4B)
    TranslationChoice.migrate(prefs, onDeviceAiAnswered = true)
    assertEquals(Model(LocalModel.E4B), TranslationChoice.current(prefs, true))
  }

  @Test
  fun migration_keepsOnDeviceAiOverTheAiServiceForTranslation() {
    val prefs = oldSettings(LocalModel.E4B)
    OnDeviceAiSettings.setTranslationModel(prefs, null)
    TranslationChoice.migrate(prefs, onDeviceAiAnswered = true)
    assertEquals(TranslationChoice.SameAsAiServices, TranslationChoice.current(prefs, true))
  }

  @Test
  fun migration_dropsAModelThatWasNotUsedWithOnDeviceAiOff() {
    val prefs = oldSettings(LocalModel.E4B)
    TranslationChoice.migrate(prefs, onDeviceAiAnswered = false)
    assertEquals(Provider(AiProvider.CLAUDE, "claude-haiku-5"), TranslationChoice.current(prefs, true))
  }

  @Test
  fun migration_keepsAModelThatOnlyTranslates() {
    val prefs = oldSettings(hyMt)
    TranslationChoice.migrate(prefs, onDeviceAiAnswered = false)
    assertEquals(Model(hyMt), TranslationChoice.current(prefs, true))
  }

  @Test
  fun migration_leavesOtherServicesAndRunsOnce() {
    val prefs = oldSettings(LocalModel.E4B)
    TranslationSettings.setService(prefs, TranslationService.DEEPL)
    TranslationChoice.migrate(prefs, onDeviceAiAnswered = false)
    assertEquals(TranslationChoice.Web(TranslationService.DEEPL), TranslationChoice.current(prefs, true))
    // A later run changes nothing.
    OnDeviceAiSettings.setTranslationModel(prefs, LocalModel.E4B)
    TranslationChoice.migrate(prefs, onDeviceAiAnswered = false)
    assertEquals(LocalModel.E4B.id, prefs.getString(OnDeviceAiSettings.PREF_TRANSLATION_MODEL, null))
  }
}
