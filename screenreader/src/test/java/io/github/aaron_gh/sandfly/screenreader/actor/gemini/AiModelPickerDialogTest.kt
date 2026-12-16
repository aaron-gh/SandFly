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

package io.github.aaron_gh.sandfly.screenreader.actor.gemini

import io.github.aaron_gh.sandfly.screenreader.actor.gemini.AiModelPickerDialog.Option
import io.github.aaron_gh.sandfly.screenreader.preference.search.SettingsSearch
import org.junit.Assert.assertEquals
import org.junit.Test

class AiModelPickerDialogTest {
  private val options =
    listOf(Option("", "Automatic", fixed = true), Option("none", "None", fixed = true)) +
      listOf(
          GeminiModel.Choice("gemini-2.5-flash", "Gemini 2.5 Flash"),
          GeminiModel.Choice("gemini-2.5-pro", "Gemini 2.5 Pro"),
          GeminiModel.Choice("gpt-5-mini", "gpt-5-mini"),
        )
        .map(AiModelPickerDialog::option)

  private fun ids(query: String) =
    AiModelPickerDialog.visible(options, SettingsSearch.words(query)).map { it.id }

  @Test
  fun withoutWords_everyOptionIsListed() {
    assertEquals(listOf("", "none", "gemini-2.5-flash", "gemini-2.5-pro", "gpt-5-mini"), ids(""))
    assertEquals(listOf("", "none", "gemini-2.5-flash", "gemini-2.5-pro", "gpt-5-mini"), ids("  "))
  }

  @Test
  fun words_listTheModelsThatHaveEveryWord_withoutFixedOptions() {
    assertEquals(listOf("gemini-2.5-flash", "gemini-2.5-pro"), ids("gemini"))
    assertEquals(listOf("gemini-2.5-pro"), ids("PRO 2.5"))
    assertEquals(listOf("gpt-5-mini"), ids("gpt mini"))
    assertEquals(emptyList<String>(), ids("auto"))
    assertEquals(emptyList<String>(), ids("claude"))
  }

  @Test
  fun option_showsNameAndId_orTheIdAlone() {
    assertEquals("Gemini 2.5 Flash, gemini-2.5-flash", options[2].label)
    assertEquals("gpt-5-mini", options[4].label)
  }
}
