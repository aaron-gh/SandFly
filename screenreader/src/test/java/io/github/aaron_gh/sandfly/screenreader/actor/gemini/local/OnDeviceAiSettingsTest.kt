/*
 * Copyright 2026 Backtalk contributors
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

import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.OnDeviceAiSettings.Support
import io.github.aaron_gh.sandfly.screenreader.directtouch.FakeSharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OnDeviceAiSettingsTest {
  private val gib = 1024L * 1024L * 1024L
  private val arm64 = listOf("arm64-v8a", "armeabi-v7a")

  @Test
  fun cloudIsTheDefaultProvider() {
    assertFalse(OnDeviceAiSettings.isOnDevice(FakeSharedPreferences()))
  }

  @Test
  fun providerAndModelAreRemembered() {
    val prefs = FakeSharedPreferences()
    OnDeviceAiSettings.setOnDevice(prefs, true)
    OnDeviceAiSettings.setPreferredModel(prefs, LocalModel.E4B)
    assertTrue(OnDeviceAiSettings.isOnDevice(prefs))
    assertEquals(LocalModel.E4B, OnDeviceAiSettings.preferredModel(prefs))
    OnDeviceAiSettings.setOnDevice(prefs, false)
    assertFalse(OnDeviceAiSettings.isOnDevice(prefs))
  }

  @Test
  fun smallerModelIsTheDefault() {
    assertEquals(LocalModel.E2B, OnDeviceAiSettings.preferredModel(FakeSharedPreferences()))
  }

  @Test
  fun lfm3ReplacesTheLargerLfm25Models() {
    val lfm3 = LocalModel.fromId("lfm3-vl-2b")!!
    val replaced = LocalModel.replacedModels(lfm3).map { it.id }
    assertEquals(listOf("lfm25-vl-1.6b", "lfm25-vl-3b"), replaced)
    assertTrue(lfm3 in LocalModel.choices)
    assertTrue(LocalModel.choices.none { it.id in replaced })
    assertTrue(LocalModel.fromId("lfm25-vl-450m") in LocalModel.choices)
    assertTrue(lfm3.thinksByDefault)
    assertEquals(1, LocalModel.entries.count { it.thinksByDefault })
    // Every replacement is a model that is offered.
    LocalModel.entries.mapNotNull { it.replacedBy }.forEach {
      assertTrue(it, LocalModel.fromId(it) in LocalModel.choices)
    }
  }

  @Test
  fun aChosenReplacedModelBecomesItsReplacement() {
    val prefs = FakeSharedPreferences()
    OnDeviceAiSettings.setPreferredModel(prefs, LocalModel.fromId("lfm25-vl-3b")!!)
    assertEquals("lfm3-vl-2b", OnDeviceAiSettings.preferredModel(prefs).id)
    assertEquals("lfm3-vl-2b", OnDeviceAiSettings.preferredModel(prefs, 8 * gib).id)
  }

  @Test
  fun aReplacedModelStaysWhenItsReplacementDoesNotFitAndItIsDownloaded() {
    val prefs = FakeSharedPreferences()
    val lfm25 = LocalModel.fromId("lfm25-vl-1.6b")!!
    OnDeviceAiSettings.setPreferredModel(prefs, lfm25)
    assertEquals(lfm25, OnDeviceAiSettings.preferredModel(prefs, 4 * gib) { it == lfm25 })
    assertEquals(
      OnDeviceAiSettings.defaultModel(4 * gib),
      OnDeviceAiSettings.preferredModel(prefs, 4 * gib) { false },
    )
  }

  @Test
  fun lfm25450mStaysChosenOnAnyPhone() {
    val prefs = FakeSharedPreferences()
    val lfm25 = LocalModel.fromId("lfm25-vl-450m")!!
    OnDeviceAiSettings.setPreferredModel(prefs, lfm25)
    assertEquals(lfm25, OnDeviceAiSettings.preferredModel(prefs, 3 * gib) { it == lfm25 })
    assertEquals(lfm25, OnDeviceAiSettings.preferredModel(prefs, 6 * gib) { it == lfm25 })
    assertEquals(lfm25, OnDeviceAiSettings.preferredModel(prefs, 8 * gib) { false })
    assertTrue(lfm25 in OnDeviceAiSettings.modelsFor(3 * gib) { false })
  }

  @Test
  fun lfm3StaysChosenWhereItsDownloadDeletedLfm25450m() {
    val lfm25 = LocalModel.fromId("lfm25-vl-450m")!!
    val lfm3 = LocalModel.fromId("lfm3-vl-2b")!!
    val prefs = FakeSharedPreferences()
    OnDeviceAiSettings.setPreferredModel(prefs, lfm25)
    OnDeviceAiSettings.keepLfm3WhereLfm25450mWasDeleted(prefs) { it == lfm3 }
    assertEquals(lfm3, OnDeviceAiSettings.preferredModel(prefs, 8 * gib) { it == lfm3 })
    // Only once: a later choice of 450M stays.
    OnDeviceAiSettings.setPreferredModel(prefs, lfm25)
    OnDeviceAiSettings.keepLfm3WhereLfm25450mWasDeleted(prefs) { it == lfm3 }
    assertEquals(lfm25, OnDeviceAiSettings.preferredModel(prefs, 8 * gib) { it == lfm3 })
  }

  @Test
  fun lfm25450mStaysChosenWhileItsFileIsThereOrLfm3IsNot() {
    val lfm25 = LocalModel.fromId("lfm25-vl-450m")!!
    val prefs = FakeSharedPreferences()
    OnDeviceAiSettings.setPreferredModel(prefs, lfm25)
    OnDeviceAiSettings.keepLfm3WhereLfm25450mWasDeleted(prefs) { true }
    assertEquals(lfm25, OnDeviceAiSettings.preferredModel(prefs, 8 * gib) { true })
    val other = FakeSharedPreferences()
    OnDeviceAiSettings.setPreferredModel(other, lfm25)
    OnDeviceAiSettings.keepLfm3WhereLfm25450mWasDeleted(other) { false }
    assertEquals(lfm25, OnDeviceAiSettings.preferredModel(other, 8 * gib) { false })
  }

  @Test
  fun modelsThatNeedMoreMemoryAreHidden() {
    val models = OnDeviceAiSettings.modelsFor(8 * gib) { false }
    assertTrue(LocalModel.E4B in models)
    assertFalse(models.any { it.id == "gemma4-12b" })
    assertTrue(models.all { OnDeviceAiSettings.fits(it, 8 * gib) })
  }

  @Test
  fun installedModelsStayListedEvenWhenTooBig() {
    val models = OnDeviceAiSettings.modelsFor(4 * gib) { it == LocalModel.E4B }
    assertTrue(LocalModel.E4B in models)
    assertFalse(LocalModel.E2B in models)
  }

  @Test
  fun aReplacedModelInUseIsListed() {
    val lfm25 = LocalModel.fromId("lfm25-vl-1.6b")!!
    val prefs = FakeSharedPreferences()
    OnDeviceAiSettings.setPreferredModel(prefs, lfm25)
    val models = OnDeviceAiSettings.modelsFor(4 * gib) { it == lfm25 }
    assertTrue(OnDeviceAiSettings.preferredModel(prefs, 4 * gib) { it == lfm25 } in models)
    // Not when its replacement fits, nor when it isn't installed.
    assertFalse(lfm25 in OnDeviceAiSettings.modelsFor(8 * gib) { it == lfm25 })
    assertFalse(lfm25 in OnDeviceAiSettings.modelsFor(4 * gib) { false })
  }

  @Test
  fun defaultIsE2bWhenItFits() {
    assertEquals(LocalModel.E2B, OnDeviceAiSettings.defaultModel(8 * gib))
    assertEquals(LocalModel.E2B, OnDeviceAiSettings.preferredModel(FakeSharedPreferences(), 6 * gib))
  }

  @Test
  fun defaultIsTheLargestModelThatFitsOnSmallPhones() {
    val model = OnDeviceAiSettings.defaultModel(4 * gib)
    assertTrue(OnDeviceAiSettings.fits(model, 4 * gib))
    val largest =
      LocalModel.choices.filter { OnDeviceAiSettings.fits(it, 4 * gib) }.maxOf { it.sizeBytes }
    assertEquals(largest, model.sizeBytes)
  }

  @Test
  fun theLargestModelNeedsASixteenGigPhone() {
    val gemma12b = LocalModel.entries.single { it.id == "gemma4-12b" }
    // A 12 GB phone reports about 10.9 GB, and was stopped by Android loading this model.
    assertEquals(
      Support.NOT_ENOUGH_RAM,
      OnDeviceAiSettings.support(gemma12b, (10.9 * gib).toLong(), arm64),
    )
    assertEquals(Support.OK, OnDeviceAiSettings.support(gemma12b, (14.8 * gib).toLong(), arm64))
  }

  @Test
  fun aModelLoadsOnlyWhenTheFreeMemoryHoldsIt() {
    val model = 3 * gib
    assertTrue(OnDeviceAiSettings.hasFreeMemoryFor(model, 4 * gib, lowMemory = false))
    assertTrue(OnDeviceAiSettings.hasFreeMemoryFor(model, model, lowMemory = false))
    assertFalse(OnDeviceAiSettings.hasFreeMemoryFor(model, 2 * gib, lowMemory = false))
  }

  @Test
  fun aModelDoesNotLoadWhenAndroidIsLowOnMemory() {
    assertFalse(OnDeviceAiSettings.hasFreeMemoryFor(gib, 8 * gib, lowMemory = true))
  }

  @Test
  fun a32BitPhoneIsUnsupported() {
    assertEquals(
      Support.UNSUPPORTED_CPU,
      OnDeviceAiSettings.support(LocalModel.E2B, 12 * gib, listOf("armeabi-v7a")),
    )
  }

  @Test
  fun anEightGigPhoneThatReportsLessRamStillRunsBothModels() {
    // An 8 GB phone reports about 7.3 GB to Android.
    val reported = (7.3 * gib).toLong()
    assertEquals(Support.OK, OnDeviceAiSettings.support(LocalModel.E2B, reported, arm64))
    assertEquals(Support.OK, OnDeviceAiSettings.support(LocalModel.E4B, reported, arm64))
  }

  @Test
  fun aFourGigPhoneIsTooSmall() {
    assertEquals(
      Support.NOT_ENOUGH_RAM,
      OnDeviceAiSettings.support(LocalModel.E2B, (3.7 * gib).toLong(), arm64),
    )
  }

  @Test
  fun aSixGigPhoneRunsTheSmallModelButNotTheLargeOne() {
    val reported = (5.5 * gib).toLong()
    assertEquals(Support.OK, OnDeviceAiSettings.support(LocalModel.E2B, reported, arm64))
    assertEquals(Support.NOT_ENOUGH_RAM, OnDeviceAiSettings.support(LocalModel.E4B, reported, arm64))
  }

  @Test
  fun timeoutDefaultsToThreeMinutesAndKeepsAValidChoice() {
    val prefs = FakeSharedPreferences()
    assertEquals(180, OnDeviceAiSettings.timeoutSeconds(prefs))
    OnDeviceAiSettings.setTimeoutSeconds(prefs, 300)
    assertEquals(300, OnDeviceAiSettings.timeoutSeconds(prefs))
  }

  @Test
  fun anUnknownTimeoutFallsBackToTheDefault() {
    val prefs = FakeSharedPreferences()
    OnDeviceAiSettings.setTimeoutSeconds(prefs, 7)
    assertEquals(180, OnDeviceAiSettings.timeoutSeconds(prefs))
  }

  @Test
  fun shortPromptsAreOffUntilTheUserTurnsThemOn() {
    val prefs = FakeSharedPreferences()
    assertFalse(OnDeviceAiSettings.shortPrompts(prefs))
    OnDeviceAiSettings.setShortPrompts(prefs, true)
    assertTrue(OnDeviceAiSettings.shortPrompts(prefs))
  }

  @Test
  fun theCpuIsUsedWhereNothingElseCanRunModels() {
    // The test machine has no OpenCL driver or Tensor NPU that Android lists for apps.
    val prefs = FakeSharedPreferences()
    OnDeviceAiSettings.setProcessor(prefs, OnDeviceAiSettings.Processor.GPU)
    assertEquals(OnDeviceAiSettings.Processor.CPU, OnDeviceAiSettings.processor(prefs))
    assertEquals(listOf(OnDeviceAiSettings.Processor.CPU), OnDeviceAiSettings.availableProcessors())
  }

  @Test
  fun npuModelsAreNotChoices() {
    assertTrue(LocalModel.choices.none { it.npuChip != null })
    assertEquals(4, LocalModel.entries.count { it.npuChip != null })
  }

  @Test
  fun translationUsesTheOnDeviceAiModelByDefault() {
    assertNull(OnDeviceAiSettings.translationModel(FakeSharedPreferences()) { true })
  }

  @Test
  fun aDownloadedModelIsUsedForTranslation() {
    val prefs = FakeSharedPreferences()
    OnDeviceAiSettings.setTranslationModel(prefs, LocalModel.E4B)
    assertEquals(LocalModel.E4B, OnDeviceAiSettings.translationModel(prefs) { it == LocalModel.E4B })
    assertTrue(OnDeviceAiSettings.isTranslationModel(prefs, LocalModel.E4B))
    assertFalse(OnDeviceAiSettings.isTranslationModel(prefs, LocalModel.E2B))
    OnDeviceAiSettings.setTranslationModel(prefs, null)
    assertNull(OnDeviceAiSettings.translationModel(prefs) { true })
    assertFalse(OnDeviceAiSettings.isTranslationModel(prefs, LocalModel.E4B))
  }

  @Test
  fun aTranslationModelThatIsNotDownloadedFallsBackToTheOnDeviceAiModel() {
    val prefs = FakeSharedPreferences()
    OnDeviceAiSettings.setTranslationModel(prefs, LocalModel.E4B)
    assertNull(OnDeviceAiSettings.translationModel(prefs) { it == LocalModel.E2B })
    // The choice stays, for when the model is downloaded again.
    assertTrue(OnDeviceAiSettings.isTranslationModel(prefs, LocalModel.E4B))
  }

  @Test
  fun aReplacedTranslationModelBecomesItsDownloadedReplacement() {
    val prefs = FakeSharedPreferences()
    val lfm3 = LocalModel.fromId("lfm3-vl-2b")!!
    OnDeviceAiSettings.setTranslationModel(prefs, LocalModel.fromId("lfm25-vl-3b")!!)
    assertEquals(lfm3, OnDeviceAiSettings.translationModel(prefs, 8 * gib) { it == lfm3 })
  }

  @Test
  fun translationOnlyModelsAreOfferedOnlyForTranslation() {
    val hyMt = LocalModel.fromId("hy-mt3-1.8b")!!
    assertTrue(hyMt.translationOnly)
    assertEquals(listOf(hyMt), LocalModel.translationOnlyChoices)
    assertTrue(LocalModel.choices.none { it.translationOnly })
    assertTrue(OnDeviceAiSettings.modelsFor(64 * gib) { true }.none { it.translationOnly })
    assertFalse(OnDeviceAiSettings.defaultModel(4 * gib).translationOnly)
    // A choice of it for On-device AI, as from an older settings file, is not used.
    val prefs = FakeSharedPreferences()
    OnDeviceAiSettings.setPreferredModel(prefs, hyMt)
    assertEquals(LocalModel.E2B, OnDeviceAiSettings.preferredModel(prefs))
    OnDeviceAiSettings.setTranslationModel(prefs, hyMt)
    assertEquals(hyMt, OnDeviceAiSettings.translationModel(prefs) { it == hyMt })
  }

  @Test
  fun translationOnlyModelsAreOfferedWhenTheyFitOrAreDownloaded() {
    val hyMt = LocalModel.fromId("hy-mt3-1.8b")!!
    assertEquals(listOf(hyMt), OnDeviceAiSettings.translationOnlyModelsFor(4 * gib) { false })
    assertTrue(OnDeviceAiSettings.translationOnlyModelsFor(3 * gib) { false }.isEmpty())
    assertEquals(listOf(hyMt), OnDeviceAiSettings.translationOnlyModelsFor(3 * gib) { it == hyMt })
  }

  @Test
  fun npuModelsAreNotUsedForTranslation() {
    val prefs = FakeSharedPreferences()
    OnDeviceAiSettings.setTranslationModel(prefs, LocalModel.entries.first { it.npuChip != null })
    assertNull(OnDeviceAiSettings.translationModel(prefs) { true })
  }
}
