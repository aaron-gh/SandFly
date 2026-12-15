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

package io.github.aaron_gh.sandfly.screenreader.actor.gemini.local

import io.github.aaron_gh.sandfly.screenreader.actor.gemini.AiProvider
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.AiTextRequests
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.AiUse
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import java.io.RandomAccessFile
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * A model chosen for translation answers translations on its own, without on-device AI, and
 * nothing else; an AI service chosen for translation is used instead of on-device AI.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TranslationOnlyModelTest {
  private val context = RuntimeEnvironment.getApplication()
  private val prefs = SharedPreferencesUtils.getSharedPreferences(context)
  private val manager = newManager()
  private val hyMt = LocalModel.translationOnlyChoices.first()

  @Before
  fun installTheModel() {
    // A sparse file of the right size counts as installed.
    install(hyMt)
  }

  @After
  fun cleanUp() {
    manager.store.delete(hyMt)
    manager.store.delete(LocalModel.E2B)
    prefs.edit().clear().commit()
  }

  @Test
  fun itTranslatesWithoutOnDeviceAiOrAModelOfIt() {
    OnDeviceAiSettings.setTranslationModel(prefs, hyMt)
    assertFalse(manager.isReady())
    assertFalse(manager.answersRequests())
    assertTrue(manager.answersRequests(AiUse.TRANSLATION))
    assertTrue(AiTextRequests.isSetUp(context, AiUse.TRANSLATION))
    assertEquals(hyMt, manager.activeModel(AiUse.TRANSLATION))
    assertEquals(hyMt, manager.translationOnlyModel())
  }

  @Test
  fun itAnswersNothingElse() {
    OnDeviceAiSettings.setTranslationModel(prefs, hyMt)
    OnDeviceAiSettings.setOnDevice(prefs, true)
    assertNull(manager.activeModel())
    for (use in AiUse.entries.filter { it != AiUse.TRANSLATION }) {
      assertFalse(use.name, manager.answersRequests(use))
      assertNull(use.name, manager.activeModel(use))
    }
  }

  /**
   * The manager for this test's application: the one for the process may hold another test's
   * application, with its own preferences and files.
   */
  private fun newManager(): LocalModelManager {
    LocalModelManager::class.java.getDeclaredField("instance").apply {
      isAccessible = true
      set(null, null)
    }
    return LocalModelManager.get(context)
  }

  @Test
  fun itIsNotUsedUntilItIsChosen() {
    assertFalse(manager.answersRequests(AiUse.TRANSLATION))
    assertNull(manager.translationOnlyModel())
    assertEquals(listOf(hyMt), manager.translationOnlyChoices())
    assertTrue(manager.downloadedModels().isEmpty())
  }

  @Test
  fun aModelOfOnDeviceAiChosenForTranslationTranslatesWithOnDeviceAiOff() {
    install(LocalModel.E2B)
    OnDeviceAiSettings.setTranslationModel(prefs, LocalModel.E2B)
    assertFalse(manager.answersRequests())
    assertTrue(manager.answersRequests(AiUse.TRANSLATION))
    assertEquals(LocalModel.E2B, manager.activeModel(AiUse.TRANSLATION))
    assertNull(manager.translationOnlyModel())
    assertFalse(manager.answersRequests(AiUse.DESCRIPTIONS))
    assertEquals(listOf(LocalModel.E2B), manager.downloadedModels())
  }

  @Test
  fun anAiServiceChosenForTranslationIsUsedInsteadOfOnDeviceAi() {
    install(LocalModel.E2B)
    OnDeviceAiSettings.setOnDevice(prefs, true)
    assertTrue(manager.answersRequests(AiUse.TRANSLATION))
    AiUse.TRANSLATION.setChoice(prefs, AiProvider.CLAUDE, "claude-haiku-5")
    assertFalse(manager.answersRequests(AiUse.TRANSLATION))
    assertTrue(manager.answersRequests(AiUse.DESCRIPTIONS))
  }

  private fun install(model: LocalModel) {
    val file = manager.store.file(model)
    file.parentFile!!.mkdirs()
    RandomAccessFile(file, "rw").use { it.setLength(model.sizeBytes) }
  }
}
