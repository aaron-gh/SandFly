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

import android.content.Context
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.ModelFiles
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import java.io.File
import java.util.Locale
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

@RunWith(RobolectricTestRunner::class)
class TinyAsrDictationTest {
  private lateinit var context: Context
  private lateinit var models: WhisperModels

  @Before
  fun setUp() {
    context = RuntimeEnvironment.getApplication()
    TinyAsrSupport.setSupportedForTesting(true)
    SharedPreferencesUtils.getSharedPreferences(context).edit().clear().commit()
    models = WhisperModels.get(context)
    for (model in WhisperModels.Model.entries) {
      if (model.engine == WhisperModels.Engine.TINYASR) {
        models.deleteFiles(model)
      }
    }
  }

  @After
  fun tearDown() {
    TinyAsrSupport.setSupportedForTesting(null)
    for (model in WhisperModels.Model.entries) {
      if (model.engine == WhisperModels.Engine.TINYASR) {
        models.deleteFiles(model)
      }
    }
  }

  @Test
  fun tinyAsrModelsIncludeSileroVadWithPinnedRevisionAndSha256() {
    val tinyAsrModels =
      WhisperModels.Model.entries.filter { it.engine == WhisperModels.Engine.TINYASR }
    assertEquals(38, tinyAsrModels.size)
    for (model in tinyAsrModels) {
      assertEquals(64, model.sha256.length)
      assertTrue(model.uncompressedBytes >= model.sizeBytes)
      assertFalse(model.languages.isEmpty())
      val url = model.url(model.parts.last())
      assertTrue(url.startsWith("https://huggingface.co/TelegramMessenger/TinyASR/resolve/"))
      assertFalse(url.contains("/resolve/main/"))
      val vadPart = model.extraFiles.single()
      assertEquals("silero_vad.onnx.gz", vadPart.fileName)
      assertEquals(64, vadPart.sha256.length)
      assertTrue(vadPart.uncompressedBytes >= vadPart.sizeBytes)
      assertFalse(model.displayLabel(Locale.ENGLISH).isBlank())
    }
  }

  @Test
  fun tinyAsrModel_mapsAndroidLanguageCodes() {
    val hebrewModel = WhisperModels.Model.TINYASR_HE
    installFakeModel(hebrewModel)
    models.setActive(hebrewModel)
    assertEquals(hebrewModel, DictationSettings.tinyAsrModel(context, Locale("iw")))
    assertEquals("he", DictationSettings.tinyAsrLanguage(Locale("iw")))
    assertNull(DictationSettings.tinyAsrModel(context, Locale("fa")))

    val indonesianModel = WhisperModels.Model.TINYASR_ID_MS
    installFakeModel(indonesianModel)
    models.setActive(indonesianModel)
    assertEquals(indonesianModel, DictationSettings.tinyAsrModel(context, Locale("in")))
    assertEquals("id", DictationSettings.tinyAsrLanguage(Locale("in")))

    val nordicModel = WhisperModels.Model.TINYASR_NL_SV_NO_DA_IS_AF
    installFakeModel(nordicModel)
    models.setActive(nordicModel)
    assertEquals(nordicModel, DictationSettings.tinyAsrModel(context, Locale("nb")))
    assertEquals(nordicModel, DictationSettings.tinyAsrModel(context, Locale("nn")))
    assertEquals("no", DictationSettings.tinyAsrLanguage(Locale("nb")))
    assertEquals("no-Nynorsk", DictationSettings.tinyAsrLanguage(Locale("nn")))

    val chineseModel = WhisperModels.Model.TINYASR_ZH
    installFakeModel(chineseModel)
    models.setActive(chineseModel)
    assertEquals("zh", DictationSettings.tinyAsrLanguage(Locale.forLanguageTag("zh-CN")))
    assertEquals("zh-Hant", DictationSettings.tinyAsrLanguage(Locale.forLanguageTag("zh-Hant")))
    assertEquals("zh-Hant", DictationSettings.tinyAsrLanguage(Locale.forLanguageTag("zh-TW")))
    assertEquals("zh-Hant", DictationSettings.tinyAsrLanguage(Locale.forLanguageTag("zh-HK")))
    assertEquals("zh-Hant", DictationSettings.tinyAsrLanguage(Locale.forLanguageTag("zh-MO")))
    assertEquals(chineseModel, DictationSettings.tinyAsrModel(context, Locale.forLanguageTag("zh-TW")))

    val uzbekModel = WhisperModels.Model.TINYASR_UZ
    installFakeModel(uzbekModel)
    models.setActive(uzbekModel)
    assertEquals("uz", DictationSettings.tinyAsrLanguage(Locale.forLanguageTag("uz-Latn")))
    assertEquals("uz-Cyrl", DictationSettings.tinyAsrLanguage(Locale.forLanguageTag("uz-Cyrl")))
    assertEquals(uzbekModel, DictationSettings.tinyAsrModel(context, Locale.forLanguageTag("uz-Cyrl")))

    val kurdishModel = WhisperModels.Model.TINYASR_KU
    installFakeModel(kurdishModel)
    models.setActive(kurdishModel)
    assertEquals("ku", DictationSettings.tinyAsrLanguage(Locale.forLanguageTag("ku")))
    assertEquals("ku-Sorani", DictationSettings.tinyAsrLanguage(Locale.forLanguageTag("ckb")))
    assertEquals(kurdishModel, DictationSettings.tinyAsrModel(context, Locale.forLanguageTag("ckb")))
  }

  @Test
  fun bytesToDownload_accountsForGzPartialFiles() {
    val model = WhisperModels.Model.TINYASR_FA
    val folder = models.file(model).parentFile!!
    folder.mkdirs()
    val asrGz = File(folder, model.fileName)
    val asrPart = ModelFiles.partFile(asrGz)
    asrPart.writeBytes(ByteArray(1_000))
    val expected = model.totalBytes - 1_000L
    assertEquals(expected, models.bytesToDownload(model))
  }

  @Test
  fun spaceNeeded_includesUncompressedSizeOfUnextractedGzParts() {
    val model = WhisperModels.Model.TINYASR_FA
    val expected =
      model.totalBytes + model.parts.sumOf { it.uncompressedBytes }
    assertEquals(expected, models.spaceNeeded(model))

    // Once VAD is extracted, only the ASR part's compressed + uncompressed sizes are needed.
    val vadTarget = models.tinyAsrFiles(model).vad
    vadTarget.parentFile!!.mkdirs()
    vadTarget.writeBytes(byteArrayOf(1))
    val vadPart = model.extraFiles.single()
    val asrPart = model.parts.last()
    assertEquals(asrPart.sizeBytes + asrPart.uncompressedBytes, models.spaceNeeded(model))
  }

  @Test
  fun deleteFiles_removesGzGzPartTmpAndEmptyFolder() {
    val model = WhisperModels.Model.TINYASR_FA
    val folder = models.file(model).parentFile!!
    folder.mkdirs()
    for (part in model.parts) {
      val target = File(folder, part.fileName.removeSuffix(".gz"))
      target.writeBytes(byteArrayOf(1))
      ModelFiles.partFile(target).writeBytes(byteArrayOf(2))
      File(folder, "${target.name}.tmp").writeBytes(byteArrayOf(3))
      val gz = File(folder, part.fileName)
      gz.writeBytes(byteArrayOf(4))
      ModelFiles.partFile(gz).writeBytes(byteArrayOf(5))
    }
    models.deleteFiles(model)
    assertFalse(folder.exists())
  }

  private fun installFakeModel(model: WhisperModels.Model) {
    val files = models.tinyAsrFiles(model)
    files.asr.parentFile!!.mkdirs()
    files.asr.writeBytes(byteArrayOf(1))
    files.vad.writeBytes(byteArrayOf(1))
  }
}
