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

package io.github.aaron_gh.sandfly.screenreader.applauncher

import io.github.aaron_gh.sandfly.screenreader.gesture.OpenAppActions
import org.junit.Assert.assertEquals
import org.junit.Test

class AppNameSearchTest {
  private val apps =
    listOf(
        "Calculator",
        "Camera",
        "GPay",
        "Google Maps",
        "Música",
        "Pay Bills",
        "PDFReader",
        "WhatsApp",
        "WhatsApp Business",
        "Wallet",
        "YouTube",
      )
      .map { OpenAppActions.App(it, "OPEN_APP:$it") }

  private fun matching(letters: String) = AppNameSearch.matching(apps, letters).map { it.label }

  @Test
  fun matchesTheStartOfTheName_ignoringCase() {
    assertEquals(listOf("WhatsApp", "WhatsApp Business"), matching("wha"))
    assertEquals(listOf("WhatsApp", "WhatsApp Business"), matching("WHA"))
  }

  @Test
  fun namesThatStartWithTheLetters_comeBeforeLaterWords() {
    assertEquals(listOf("Google Maps"), matching("ma"))
    assertEquals(listOf("Calculator", "Camera"), matching("ca"))
  }

  @Test
  fun capitalisedPartsOfWords_matchAfterLaterWords() {
    assertEquals(listOf("YouTube"), matching("tube"))
    assertEquals(listOf("WhatsApp", "WhatsApp Business"), matching("app"))
    assertEquals(listOf("PDFReader"), matching("reader"))
    assertEquals(listOf("Pay Bills", "GPay"), matching("pay"))
    assertEquals(listOf("WhatsApp Business"), matching("bus"))
  }

  @Test
  fun spacesAndAccentsDontCount() {
    assertEquals(listOf("WhatsApp Business"), matching("whatsappb"))
    assertEquals(listOf("Música"), matching("musi"))
  }

  @Test
  fun otherItems_matchByTheirLabels() {
    val entries = listOf("com.whatsapp" to "WhatsApp", "com.google.android.apps.maps" to "Google Maps")
    assertEquals(
      listOf("com.google.android.apps.maps"),
      AppNameSearch.matching(entries, "maps") { it.second }.map { it.first },
    )
  }

  @Test
  fun noLetters_matchNothing() {
    assertEquals(emptyList<String>(), matching(""))
    assertEquals(emptyList<String>(), matching("xyz"))
    assertEquals(emptyList<String>(), matching("ube"))
    assertEquals(emptyList<String>(), matching("dfr"))
  }
}
