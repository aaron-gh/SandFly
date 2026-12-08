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

package io.github.aaron_gh.sandfly.screenreader.actor

import io.github.aaron_gh.sandfly.screenreader.actor.TextReading.Next
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TextReadingTest {
  private val withModel: (Locale) -> Boolean = { true }
  private val noModel: (Locale) -> Boolean = { false }

  @Test
  fun readOnDevice_latinAndScriptsWithARecognizer() {
    for (tag in listOf("en-US", "de", "pt-BR", "vi", "tr", "zh-CN", "zh-Hant-TW", "ja", "ko", "hi")) {
      assertTrue(tag, TextReading.readOnDevice(Locale.forLanguageTag(tag), noModel))
    }
  }

  @Test
  fun readOnDevice_tesseractScriptsOnlyWithTheirModel() {
    val tags =
      listOf("ru", "uk", "bg", "ar", "ar-EG", "fa", "ur", "he", "iw", "th", "el", "hy", "ka", "bn")
    for (tag in tags) {
      assertFalse(tag, TextReading.readOnDevice(Locale.forLanguageTag(tag), noModel))
      assertTrue(tag, TextReading.readOnDevice(Locale.forLanguageTag(tag), withModel))
    }
  }

  @Test
  fun readOnDevice_notScriptsWithoutARecognizerOrModel() {
    for (tag in listOf("ckb", "ks", "pa-Arab", "mn-Mong")) {
      assertFalse(tag, TextReading.readOnDevice(Locale.forLanguageTag(tag), withModel))
    }
  }

  @Test
  fun readOnDevice_scriptInTheLocaleDecides() {
    assertTrue(TextReading.readOnDevice(Locale.forLanguageTag("sr-Latn"), noModel))
    assertFalse(TextReading.readOnDevice(Locale.forLanguageTag("pa-Arab"), withModel))
    assertFalse(TextReading.readOnDevice(Locale.forLanguageTag("uz-Cyrl"), noModel))
    assertTrue(TextReading.readOnDevice(Locale.forLanguageTag("uz-Cyrl"), withModel))
    assertTrue(TextReading.readOnDevice(Locale.forLanguageTag("uz"), noModel))
  }

  @Test
  fun readOnDevice_asksForTheModelOfTheLanguage() {
    val asked = ArrayList<String>()
    TextReading.readOnDevice(Locale.forLanguageTag("ar-EG")) { asked += it.toLanguageTag(); true }
    assertEquals(listOf("ar-EG"), asked)
  }

  @Test
  fun asksAiFirst_whenALanguageInUseIsNotReadAndAiIsAvailable() {
    val arabic = listOf(Locale.ENGLISH, Locale.forLanguageTag("ar"))
    assertTrue(TextReading.asksAiFirst(arabic, noModel, aiAvailable = true))
    assertFalse(TextReading.asksAiFirst(arabic, noModel, aiAvailable = false))
    val latin = listOf(Locale.ENGLISH, Locale.FRENCH)
    assertFalse(TextReading.asksAiFirst(latin, noModel, aiAvailable = true))
    val kurdish = listOf(Locale.ENGLISH, Locale.forLanguageTag("ckb"))
    assertTrue(TextReading.asksAiFirst(kurdish, withModel, aiAvailable = true))
  }

  @Test
  fun asksAiFirst_notWhenTheModelIsDownloaded() {
    for (tag in listOf("ru", "ar", "he", "th")) {
      val languages = listOf(Locale.forLanguageTag(tag))
      assertTrue(tag, TextReading.asksAiFirst(languages, noModel, aiAvailable = true))
      assertFalse(tag, TextReading.asksAiFirst(languages, withModel, aiAvailable = true))
    }
  }

  @Test
  fun next_speaksUsableText() {
    assertEquals(Next.SPEAK, TextReading.next("Open account", aiAvailable = true))
    assertEquals(Next.SPEAK, TextReading.next("42", aiAvailable = false))
    // One ideograph is a word.
    assertEquals(Next.SPEAK, TextReading.next("开", aiAvailable = false))
  }

  @Test
  fun next_asksAiWithoutUsableText() {
    for (text in listOf(null, "", "  \n", "-", "·:", "a")) {
      assertEquals(text.toString(), Next.ASK_AI, TextReading.next(text, aiAvailable = true))
      assertEquals(text.toString(), Next.NO_TEXT, TextReading.next(text, aiAvailable = false))
    }
  }
}
