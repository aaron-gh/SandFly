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

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DictationLanguagesTest {
  private fun hints(vararg languages: String, phone: String = "de-DE") =
    DictationLanguages.ramblerHints(languages.toSet(), listOf(Locale.forLanguageTag(phone)))

  @Test
  fun noLanguagesGiveNoHintsAndNoNote() {
    assertEquals(emptyList<String>(), hints())
    assertEquals("", DictationLanguages.correctionNote(emptySet()))
    assertEquals(AiDictation.prompt("", "hi"), AiDictation.prompt("", "hi", languages = emptySet()))
  }

  @Test
  fun hintsFollowTheRegionOfThePhone() {
    assertEquals(listOf("bn-BD", "en-US"), hints("en", "bn"))
    assertEquals(listOf("bn-IN", "en-IN"), hints("en", "bn", phone = "hi-IN"))
    assertEquals(listOf("es-ES"), hints("es", phone = "es-ES"))
    assertEquals(listOf("pt-BR"), hints("pt"))
  }

  @Test
  fun hintsUseTheCodesOfTheService() {
    assertEquals(
      listOf("fil-PH", "nb-NO", "pa-Guru-IN", "yue-Hant-HK", "cmn-Hans-CN"),
      hints("no", "fil", "pa", "yue", "zh-Hans"),
    )
  }

  @Test
  fun aLanguageTheServiceLacksLeavesTheLanguageDetected() {
    assertEquals(emptyList<String>(), hints("en", "zh-Hant"))
  }

  @Test
  fun everyLanguageCanBeChosenAndStored() {
    val all = DictationLanguages.sorted()
    assertEquals(all.toSet(), DictationLanguages.known(all.toSet() + "xx"))
    assertEquals(all.size, all.toSet().size)
    assertTrue("yue" in all)
  }

  @Test
  fun correctionPromptNamesTheLanguages() {
    val prompt = AiDictation.prompt("", "hi", languages = setOf("en", "bn"))
    assertTrue(prompt.contains("Bangla, English") || prompt.contains("Bengali, English"))
    assertFalse(AiDictation.prompt("", "hi").contains("languages:"))
  }

  private fun switch(
    vararg languages: String,
    installed: List<String> = listOf("en-US", "en-GB", "fil-PH", "de-DE"),
    primary: String = "en-US",
    phone: String = "en-US",
  ) =
    DictationLanguages.googleSwitchLanguages(
      languages.toSet(),
      installed,
      Locale.forLanguageTag(primary),
      listOf(Locale.forLanguageTag(phone)),
    )

  @Test
  fun googleSwitch_primaryFirstThenTheOtherDownloadedLanguages() {
    assertEquals(listOf("en-US", "fil-PH"), switch("en", "fil"))
    assertEquals(listOf("fil-PH", "en-US"), switch("en", "fil", primary = "fil-PH"))
    assertEquals(listOf("en-US", "de-DE", "fil-PH"), switch("fil", "de"))
  }

  @Test
  fun googleSwitch_choosesThePackOfTheRegionInUse() {
    assertEquals(listOf("fil-PH", "en-GB"), switch("en", "fil", primary = "fil-PH", phone = "en-GB"))
    assertEquals(listOf("en-GB", "fil-PH"), switch("fil", primary = "en-GB"))
  }

  @Test
  fun googleSwitch_noneWithoutTwoDownloadedLanguages() {
    assertEquals(emptyList<String>(), switch())
    assertEquals(emptyList<String>(), switch("en"))
    assertEquals(emptyList<String>(), switch("en", "ja"))
    assertEquals(emptyList<String>(), switch("en", "fil", installed = listOf("en-US")))
    // The language recognized has no language pack.
    assertEquals(emptyList<String>(), switch("fil", "de", primary = "ja-JP"))
  }
}
