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
  private val withCyrillicModel: (Locale) -> Boolean = { true }
  private val noCyrillicModel: (Locale) -> Boolean = { false }

  @Test
  fun readOnDevice_latinAndScriptsWithARecognizer() {
    for (tag in listOf("en-US", "de", "pt-BR", "vi", "tr", "zh-CN", "zh-Hant-TW", "ja", "ko", "hi")) {
      assertTrue(tag, TextReading.readOnDevice(Locale.forLanguageTag(tag), noCyrillicModel))
    }
  }

  @Test
  fun readOnDevice_notScriptsWithoutARecognizer() {
    for (tag in listOf("ar", "ar-EG", "fa", "ur", "he", "iw", "th", "el", "hy", "ka", "am", "bn", "ta")) {
      assertFalse(tag, TextReading.readOnDevice(Locale.forLanguageTag(tag), withCyrillicModel))
    }
  }

  @Test
  fun readOnDevice_scriptInTheLocaleDecides() {
    assertTrue(TextReading.readOnDevice(Locale.forLanguageTag("sr-Latn"), noCyrillicModel))
    assertFalse(TextReading.readOnDevice(Locale.forLanguageTag("pa-Arab"), withCyrillicModel))
    assertFalse(TextReading.readOnDevice(Locale.forLanguageTag("uz-Cyrl"), noCyrillicModel))
    assertTrue(TextReading.readOnDevice(Locale.forLanguageTag("uz-Cyrl"), withCyrillicModel))
  }

  @Test
  fun readOnDevice_cyrillicOnlyWithItsModel() {
    for (tag in listOf("ru", "uk", "bg")) {
      assertFalse(tag, TextReading.readOnDevice(Locale.forLanguageTag(tag), noCyrillicModel))
      assertTrue(tag, TextReading.readOnDevice(Locale.forLanguageTag(tag), withCyrillicModel))
    }
  }

  @Test
  fun asksAiFirst_whenALanguageInUseIsNotReadAndAiIsAvailable() {
    val arabic = listOf(Locale.ENGLISH, Locale.forLanguageTag("ar"))
    assertTrue(TextReading.asksAiFirst(arabic, noCyrillicModel, aiAvailable = true))
    assertFalse(TextReading.asksAiFirst(arabic, noCyrillicModel, aiAvailable = false))
    val latin = listOf(Locale.ENGLISH, Locale.FRENCH)
    assertFalse(TextReading.asksAiFirst(latin, noCyrillicModel, aiAvailable = true))
  }

  @Test
  fun asksAiFirst_forCyrillicWithoutItsModel() {
    val russian = listOf(Locale.forLanguageTag("ru"))
    assertTrue(TextReading.asksAiFirst(russian, noCyrillicModel, aiAvailable = true))
    assertFalse(TextReading.asksAiFirst(russian, withCyrillicModel, aiAvailable = true))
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
