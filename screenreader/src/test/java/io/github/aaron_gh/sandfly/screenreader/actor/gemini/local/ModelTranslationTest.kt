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

import io.github.aaron_gh.sandfly.screenreader.translation.OnDeviceTranslation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ModelTranslationTest {
  /** Translates by tagging the text with the language pair, or fails for "fail". */
  class FakeTranslation(private val downloaded: Set<String>) : OnDeviceTranslation {
    val asked = mutableListOf<String>()

    override val languages = setOf("en", "ru", "de")

    override fun detect(text: String, done: (language: String?, unavailable: Boolean) -> Unit) =
      done(null, false)

    override fun downloaded(done: (Set<String>) -> Unit) = done(downloaded)

    override fun download(language: String, wifiOnly: Boolean, done: (Boolean) -> Unit) =
      done(false)

    override fun isDownloading(language: String) = false

    override fun delete(language: String, done: (Boolean) -> Unit) = done(false)

    override fun translate(text: String, from: String, to: String, done: (String?) -> Unit) {
      asked += text
      done(if (text == "fail") null else "[$from>$to] $text")
    }

    override fun close() {}
  }

  private fun model(id: String) = LocalModel.entries.first { it.id == id }

  private fun bridge(translation: OnDeviceTranslation, language: String = "ru") =
    ModelTranslation.Bridge(language, translation)

  @Test
  fun modelsWithAListNeedTranslationForOtherLanguages() {
    val lfm = model("lfm25-vl-450m")
    assertTrue(ModelTranslation.needsTranslation(lfm, "ru"))
    assertFalse(ModelTranslation.needsTranslation(lfm, "de"))
    assertFalse(ModelTranslation.needsTranslation(lfm, "en"))
    assertFalse(ModelTranslation.needsTranslation(lfm, "zh-Hans"))
    assertFalse(ModelTranslation.needsTranslation(model("lfm25-vl-3b"), "ru"))
    assertTrue(ModelTranslation.needsTranslation(model("lfm25-vl-1.6b"), "pt"))
    assertFalse(ModelTranslation.needsTranslation(model("lfm3-vl-2b"), "ar"))
    assertFalse(ModelTranslation.needsTranslation(model("lfm3-vl-2b"), "ru"))
    assertTrue(ModelTranslation.needsTranslation(model("lfm3-vl-2b"), "nl"))
    assertTrue(ModelTranslation.needsTranslation(model("smolvlm2-500m"), "de"))
  }

  @Test
  fun modelsWithoutAListAndNoModelNeedNone() {
    assertFalse(ModelTranslation.needsTranslation(model("e2b"), "ru"))
    assertFalse(ModelTranslation.needsTranslation(null, "ru"))
  }

  @Test
  fun aBridgeNeedsTheDownloadedLanguage() {
    var result: ModelTranslation.Bridge? = null
    ModelTranslation.prepare(FakeTranslation(setOf("ru")), "ru", "lfm25-vl-450m") { result = it }
    assertNotNull(result)
    assertEquals("ru", result!!.language)

    var missing: ModelTranslation.Bridge? = bridge(FakeTranslation(emptySet()))
    ModelTranslation.prepare(FakeTranslation(setOf("de")), "ru", "lfm25-vl-450m") { missing = it }
    assertNull(missing)
  }

  @Test
  fun aBridgeTranslatesAnswersIntoTheChosenLanguage() {
    var result: ModelTranslation.Bridge? = null
    ModelTranslation.prepare(FakeTranslation(setOf("ru", "de")), "ru", "lfm25-vl-450m", "de") { result = it }
    var question: String? = null
    var answer: String? = null
    result!!.toEnglish("Что на фото?") { question = it }
    result!!.fromEnglish("A cat") { answer = it }
    assertEquals("[ru>en] Что на фото?", question)
    assertEquals("[en>de] A cat", answer)

    var missing: ModelTranslation.Bridge? = bridge(FakeTranslation(emptySet()))
    ModelTranslation.prepare(FakeTranslation(setOf("ru")), "ru", "lfm25-vl-450m", "de") { missing = it }
    assertNull(missing)

    // A device in English asks as it is.
    var english: ModelTranslation.Bridge? = null
    ModelTranslation.prepare(FakeTranslation(setOf("de")), "en", "lfm25-vl-450m", "de") { english = it }
    var asked: String? = null
    english!!.toEnglish("What is this?") { asked = it }
    assertEquals("What is this?", asked)
  }

  @Test
  fun translatesBothWaysAndKeepsTheTextWhenTranslationFails() {
    val bridge = bridge(FakeTranslation(setOf("ru")))
    var question: String? = null
    var answer: String? = null
    var failed: String? = null
    bridge.toEnglish("Что на фото?") { question = it }
    bridge.fromEnglish("A cat.") { answer = it }
    bridge.fromEnglish("fail") { failed = it }
    assertEquals("[ru>en] Что на фото?", question)
    assertEquals("[en>ru] A cat.", answer)
    assertEquals("fail", failed)
  }

  @Test
  fun blankTextIsNotTranslated() {
    val translation = FakeTranslation(setOf("ru"))
    var result: String? = null
    bridge(translation).fromEnglish(" ") { result = it }
    assertEquals(" ", result)
    assertTrue(translation.asked.isEmpty())
  }

  @Test
  fun translatesAListInOrder() {
    var result: List<String>? = null
    bridge(FakeTranslation(setOf("ru"))).toEnglish(listOf("один", "два", "")) { result = it }
    assertEquals(listOf("[ru>en] один", "[ru>en] два", ""), result)
  }
}
