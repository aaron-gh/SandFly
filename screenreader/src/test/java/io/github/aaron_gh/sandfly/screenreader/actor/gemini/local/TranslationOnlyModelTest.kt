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

/** A model that only translates answers translations on its own, and nothing else. */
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
    val file = manager.store.file(hyMt)
    file.parentFile!!.mkdirs()
    RandomAccessFile(file, "rw").use { it.setLength(hyMt.sizeBytes) }
  }

  @After
  fun cleanUp() {
    manager.store.delete(hyMt)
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
    // Offered while on-device AI is off; the models of On-device AI are not.
    assertEquals(listOf(hyMt), manager.translationChoices())
  }
}
