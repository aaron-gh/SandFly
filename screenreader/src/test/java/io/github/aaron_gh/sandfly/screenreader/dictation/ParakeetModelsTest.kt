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

package io.github.aaron_gh.sandfly.screenreader.dictation

import androidx.core.content.edit
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.ModelFiles
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.ModelServer
import io.github.aaron_gh.sandfly.screenreader.dictation.DictationSettings.Recognition
import io.github.aaron_gh.sandfly.screenreader.dictation.WhisperModels.Engine
import io.github.aaron_gh.sandfly.screenreader.dictation.WhisperModels.Model
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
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
class ParakeetModelsTest {
  private val context = RuntimeEnvironment.getApplication()
  private val models = WhisperModels.get(context)
  private val prefs = SharedPreferencesUtils.getSharedPreferences(context)
  private val parakeet = Model.PARAKEET_V3
  private val skip = setOf(Recognition.GOOGLE, Recognition.RAMBLER)

  @Before
  fun setUp() {
    removeFiles()
    prefs.edit { clear() }
    ParakeetSupport.setSupportedForTesting(true)
  }

  @After
  fun tearDown() {
    removeFiles()
    ParakeetSupport.setSupportedForTesting(null)
  }

  private fun removeFiles() {
    for (model in Model.entries) {
      models.files(model).forEach {
        it.delete()
        ModelFiles.partFile(it).delete()
      }
    }
  }

  private fun install(model: Model) {
    models.files(model).forEach { it.apply { parentFile!!.mkdirs() }.writeBytes(ByteArray(10)) }
  }

  @Test
  fun parakeetIsTheOnlyModelOfItsEngine() {
    assertEquals(listOf(parakeet), Model.entries.filter { it.engine == Engine.PARAKEET })
  }

  @Test
  fun parakeetFilesAreAtAFixedRevision() {
    val prefix =
      "https://huggingface.co/csukuangfj/sherpa-onnx-nemo-parakeet-tdt-0.6b-v3-int8/resolve/"
    assertEquals(
      listOf("tokens.txt", "decoder.int8.onnx", "joiner.int8.onnx", "encoder.int8.onnx"),
      parakeet.parts.map { it.fileName },
    )
    for (part in parakeet.parts) {
      val url = parakeet.url(part)
      assertTrue(url, url.startsWith(prefix))
      assertFalse(url.contains("/resolve/main/"))
      assertTrue(url.endsWith("/" + part.fileName))
      assertTrue(part.sha256.matches(Regex("[0-9a-f]{64}")))
      assertTrue(part.sizeBytes > 0)
    }
    assertEquals(parakeet.url, parakeet.url(parakeet.parts.last()))
    val hashes = parakeet.parts.map { it.sha256 }
    assertEquals(hashes.size, hashes.toSet().size)
  }

  @Test
  fun parakeetSizeCountsAllItsFiles() {
    assertEquals(670_576_784L, parakeet.totalBytes)
    assertEquals(652_282_294L, parakeet.sizeBytes)
    // Single-file models are as large as their file.
    assertEquals(Model.TINY.sizeBytes, Model.TINY.totalBytes)
    assertEquals(listOf(Model.TINY.fileName), Model.TINY.parts.map { it.fileName })
  }

  @Test
  fun parakeetDownloadsFromTheMirrorToo() {
    val url = ModelServer.urlOn(ModelServer.HF_MIRROR, parakeet.url(parakeet.parts.first()))
    assertTrue(url.startsWith("https://hf-mirror.com/csukuangfj/"))
  }

  @Test
  fun parakeetFilesAreInAFolderOfTheirOwn() {
    val folder = models.file(parakeet).parentFile!!
    assertEquals(parakeet.id, folder.name)
    assertEquals("parakeet", folder.parentFile!!.name)
    assertTrue(models.files(parakeet).all { it.parentFile == folder })
    val files = models.parakeetFiles(parakeet)
    assertEquals(models.file(parakeet), files.encoder)
    assertEquals(
      models.files(parakeet).toSet(),
      setOf(files.encoder, files.decoder, files.joiner, files.tokens),
    )
    // Whisper's and GigaAM's files are not in it.
    assertNotEquals(folder, models.file(Model.TINY).parentFile)
    assertNotEquals(folder, models.file(Model.GIGAAM_Q8).parentFile)
  }

  @Test
  fun parakeetIsInstalledOnlyWithAllItsFiles() {
    install(parakeet)
    assertTrue(models.isInstalled(parakeet))
    models.parakeetFiles(parakeet).joiner.delete()
    assertFalse(models.isInstalled(parakeet))
    assertNull(models.activeParakeet())
  }

  @Test
  fun bytesToDownloadLeaveOutDownloadedFilesAndParts() {
    assertEquals(parakeet.totalBytes, models.bytesToDownload(parakeet))
    val files = models.parakeetFiles(parakeet)
    files.tokens.apply { parentFile!!.mkdirs() }.writeBytes(ByteArray(10))
    ModelFiles.partFile(files.encoder).writeBytes(ByteArray(1000))
    val tokens = parakeet.parts.first { it.fileName == "tokens.txt" }.sizeBytes
    assertEquals(parakeet.totalBytes - tokens - 1000, models.bytesToDownload(parakeet))
  }

  @Test
  fun aParakeetModelIsNotAWhisperOrGigaamModel() {
    install(parakeet)
    assertNull(models.activeModel())
    assertNull(models.activeWhisper())
    assertNull(models.activeGigaam())
    assertEquals(parakeet, models.activeParakeet())
    assertTrue(models.isActive(parakeet))
  }

  @Test
  fun aDownloadedParakeetModelDoesNotChangeTheOtherChoices() {
    install(Model.TINY)
    models.setActive(Model.TINY)
    install(parakeet)
    models.chooseDownloaded(parakeet)
    assertEquals(Model.TINY.id, models.chosenId())
    assertEquals(parakeet, models.activeParakeet())
  }

  @Test
  fun parakeetRecognizesItsLanguages() {
    install(parakeet)
    DictationSettings.setRecognition(prefs, Recognition.PARAKEET)
    for (language in listOf("en", "de", "fr", "pl", "uk", "ru")) {
      assertEquals(
        Recognition.PARAKEET,
        DictationSettings.effectiveRecognition(
          context,
          prefs,
          language = Locale.forLanguageTag(language),
        ),
      )
    }
    assertNotEquals(
      Recognition.PARAKEET,
      DictationSettings.effectiveRecognition(context, prefs, language = Locale.JAPANESE),
    )
    assertNull(DictationSettings.parakeetModel(context, Locale.JAPANESE))
    assertEquals(25, DictationSettings.PARAKEET_LANGUAGES.size)
  }

  @Test
  fun parakeetNeedsADownloadedModel() {
    DictationSettings.setRecognition(prefs, Recognition.PARAKEET)
    assertNotEquals(
      Recognition.PARAKEET,
      DictationSettings.effectiveRecognition(context, prefs, language = Locale.ENGLISH),
    )
  }

  @Test
  fun automaticPrefersGigaamThenParakeetThenWhisper() {
    install(Model.TINY)
    install(parakeet)
    assertEquals(
      Recognition.PARAKEET,
      DictationSettings.effectiveRecognition(context, prefs, skip, Locale.GERMAN),
    )
    assertEquals(
      Recognition.WHISPER,
      DictationSettings.effectiveRecognition(context, prefs, skip, Locale.JAPANESE),
    )
    val russian = Locale.forLanguageTag("ru-RU")
    assertEquals(
      Recognition.PARAKEET,
      DictationSettings.effectiveRecognition(context, prefs, skip, russian),
    )
    install(Model.GIGAAM_Q4)
    assertEquals(
      Recognition.GIGAAM,
      DictationSettings.effectiveRecognition(context, prefs, skip, russian),
    )
  }

  @Test
  fun parakeetNeedsA64BitArmPhone() {
    val enough = 8L * 1024 * 1024 * 1024
    assertTrue(ParakeetSupport.supports("arm64-v8a", enough))
    assertFalse(ParakeetSupport.supports("armeabi-v7a", enough))
    assertFalse(ParakeetSupport.supports("x86_64", enough))
    assertFalse(ParakeetSupport.supports(null, enough))
  }

  @Test
  fun parakeetNeedsAPhoneWithSixGigabytes() {
    // What Android reports on phones sold with 6 GB and with 4 GB.
    val sixGb = 5_600_000_000L
    val fourGb = 3_700_000_000L
    assertTrue(ParakeetSupport.supports("arm64-v8a", sixGb))
    assertFalse(ParakeetSupport.supports("arm64-v8a", fourGb))
    assertFalse(ParakeetSupport.supports("arm64-v8a", ParakeetSupport.MIN_TOTAL_RAM_BYTES - 1))
    assertTrue(ParakeetSupport.supports("arm64-v8a", ParakeetSupport.MIN_TOTAL_RAM_BYTES))
  }

  @Test
  fun aPhoneThatCannotRunParakeetSkipsIt() {
    install(Model.TINY)
    install(parakeet)
    ParakeetSupport.setSupportedForTesting(false)
    assertNull(models.activeParakeet())
    assertFalse(models.isActive(parakeet))
    assertNull(DictationSettings.parakeetModel(context, Locale.GERMAN))
    assertEquals(
      Recognition.WHISPER,
      DictationSettings.effectiveRecognition(context, prefs, skip, Locale.GERMAN),
    )
    DictationSettings.setRecognition(prefs, Recognition.PARAKEET)
    assertEquals(
      Recognition.WHISPER,
      DictationSettings.effectiveRecognition(context, prefs, skip, Locale.GERMAN),
    )
  }
}
