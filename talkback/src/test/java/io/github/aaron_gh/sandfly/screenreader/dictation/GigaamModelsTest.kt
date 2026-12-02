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

package com.google.android.accessibility.talkback.dictation

import androidx.core.content.edit
import com.google.android.accessibility.talkback.actor.gemini.local.ModelServer
import com.google.android.accessibility.talkback.dictation.DictationSettings.Recognition
import com.google.android.accessibility.talkback.dictation.WhisperModels.Engine
import com.google.android.accessibility.talkback.dictation.WhisperModels.Model
import com.google.android.accessibility.utils.SharedPreferencesUtils
import java.util.Locale
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class GigaamModelsTest {
  private val context = RuntimeEnvironment.getApplication()
  private val models = WhisperModels.get(context)
  private val prefs = SharedPreferencesUtils.getSharedPreferences(context)
  private val gigaam = Model.entries.filter { it.engine == Engine.GIGAAM }
  private val russian = Locale.forLanguageTag("ru-RU")

  @Before
  fun setUp() {
    removeFiles()
    prefs.edit { clear() }
  }

  @After
  fun tearDown() = removeFiles()

  private fun removeFiles() {
    Model.entries.forEach { models.file(it).delete() }
    models.customFile().delete()
  }

  private fun install(model: Model) {
    models.file(model).apply { parentFile!!.mkdirs() }.writeBytes(ByteArray(10))
  }

  @Test
  fun gigaamModelsAreGgufFilesAtAFixedRevision() {
    assertEquals(2, gigaam.size)
    for (model in gigaam) {
      assertTrue(model.fileName.endsWith(".gguf"))
      assertTrue(model.fileName.startsWith("gigaam-v3-e2e-rnnt-"))
      assertTrue(model.url.startsWith("https://huggingface.co/cstr/gigaam-v3-GGUF/resolve/"))
      assertFalse(model.url.contains("/resolve/main/"))
      assertTrue(model.url.endsWith("/" + model.fileName))
      assertTrue(model.sha256.matches(Regex("[0-9a-f]{64}")))
      assertTrue(model.sizeBytes in 100_000_000L..300_000_000L)
      assertFalse(model.shortContext)
    }
  }

  @Test
  fun gigaamModelsDownloadFromTheMirrorToo() {
    val url = ModelServer.urlOn(ModelServer.HF_MIRROR, Model.GIGAAM_Q8.url)
    assertTrue(url.startsWith("https://hf-mirror.com/cstr/gigaam-v3-GGUF/resolve/"))
  }

  @Test
  fun modelIdsAndFilesAreUnique() {
    assertEquals(Model.entries.size, Model.entries.map { it.id }.toSet().size)
    assertEquals(Model.entries.size, Model.entries.map { models.file(it) }.toSet().size)
  }

  @Test
  fun gigaamModelsAreKeptApartFromWhisperModels() {
    assertNotEquals(models.file(Model.TINY).parentFile, models.file(Model.GIGAAM_Q8).parentFile)
    assertEquals(models.customFile().parentFile, models.file(Model.TINY).parentFile)
  }

  @Test
  fun aGigaamModelIsNotAWhisperModel() {
    install(Model.GIGAAM_Q4)
    assertNull(models.activeModel())
    assertNull(models.activeWhisper())
    assertEquals(Model.GIGAAM_Q4, models.activeGigaam())
    assertTrue(models.isActive(Model.GIGAAM_Q4))
  }

  @Test
  fun aWhisperModelIsNotAGigaamModel() {
    install(Model.TINY)
    assertNull(models.activeGigaam())
    assertEquals(Model.TINY, models.activeModel())
  }

  @Test
  fun eachEngineKeepsItsOwnChoice() {
    install(Model.TINY)
    install(Model.BASE)
    install(Model.GIGAAM_Q8)
    install(Model.GIGAAM_Q4)
    models.setActive(Model.BASE)
    models.setActive(Model.GIGAAM_Q4)
    assertEquals(Model.BASE, models.activeModel())
    assertEquals(Model.GIGAAM_Q4, models.activeGigaam())
    assertFalse(models.isActive(Model.GIGAAM_Q8))
  }

  @Test
  fun aDownloadedGigaamModelDoesNotChangeTheWhisperChoice() {
    install(Model.TINY)
    models.setActive(Model.TINY)
    install(Model.GIGAAM_Q8)
    models.chooseDownloaded(Model.GIGAAM_Q8)
    assertEquals(Model.TINY.id, models.chosenId())
    assertEquals(Model.GIGAAM_Q8, models.activeGigaam())
  }

  @Test
  fun aDownloadedGigaamModelDoesNotReplaceTheChosenOne() {
    install(Model.GIGAAM_Q4)
    models.setActive(Model.GIGAAM_Q4)
    install(Model.GIGAAM_Q8)
    models.chooseDownloaded(Model.GIGAAM_Q8)
    assertEquals(Model.GIGAAM_Q4, models.activeGigaam())
  }

  @Test
  fun gigaamRecognizesOnlyRussian() {
    install(Model.GIGAAM_Q8)
    DictationSettings.setRecognition(prefs, Recognition.GIGAAM)
    assertEquals(
      Recognition.GIGAAM,
      DictationSettings.effectiveRecognition(context, prefs, language = russian),
    )
    assertNotEquals(
      Recognition.GIGAAM,
      DictationSettings.effectiveRecognition(context, prefs, language = Locale.ENGLISH),
    )
    assertNull(DictationSettings.gigaamModel(context, Locale.ENGLISH))
  }

  @Test
  fun gigaamNeedsADownloadedModel() {
    DictationSettings.setRecognition(prefs, Recognition.GIGAAM)
    assertNotEquals(
      Recognition.GIGAAM,
      DictationSettings.effectiveRecognition(context, prefs, language = russian),
    )
  }

  @Test
  fun automaticPrefersGigaamToWhisperForRussian() {
    install(Model.TINY)
    install(Model.GIGAAM_Q8)
    val skip = setOf(Recognition.GOOGLE, Recognition.RAMBLER)
    assertEquals(
      Recognition.GIGAAM,
      DictationSettings.effectiveRecognition(context, prefs, skip, russian),
    )
    assertEquals(
      Recognition.WHISPER,
      DictationSettings.effectiveRecognition(context, prefs, skip, Locale.GERMAN),
    )
  }
}
