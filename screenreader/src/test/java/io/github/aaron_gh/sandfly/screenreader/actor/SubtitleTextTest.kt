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

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SubtitleTextTest {
  @Test
  fun everyLineIsNewAtFirst() {
    assertEquals(
      listOf("Where are you going?", "Home."),
      SubtitleText.newLines(emptyList(), listOf("Where are you going?", "Home.")),
    )
  }

  @Test
  fun theSameTextIsNotNew() {
    val lines = listOf("Where are you going?")
    assertEquals(emptyList<String>(), SubtitleText.newLines(lines, lines))
  }

  @Test
  fun caseSpacingAndPunctuationDontMatter() {
    assertEquals(
      emptyList<String>(),
      SubtitleText.newLines(listOf("Where are you going?"), listOf("where  are you going")),
    )
  }

  @Test
  fun aFewMisreadLettersDontMakeANewLine() {
    assertEquals(
      emptyList<String>(),
      SubtitleText.newLines(listOf("Where are you going?"), listOf("Wh3re are yov going?")),
    )
  }

  @Test
  fun anotherLineIsNew() {
    assertEquals(
      listOf("I don't know."),
      SubtitleText.newLines(listOf("Where are you going?"), listOf("I don't know.")),
    )
  }

  @Test
  fun onlyTheLineAddedBelowIsNew() {
    assertEquals(
      listOf("To the station."),
      SubtitleText.newLines(
        listOf("Where are you going?"),
        listOf("Where are you going?", "To the station."),
      ),
    )
  }

  @Test
  fun linesSplitOrJoinedAreNotNew() {
    val previous = listOf("Where are you going?", "To the station.")
    assertEquals(
      emptyList<String>(),
      SubtitleText.newLines(previous, listOf("Where are you going? To the station.")),
    )
    assertEquals(
      emptyList<String>(),
      SubtitleText.newLines(listOf("Where are you going? To the station."), previous),
    )
  }

  @Test
  fun partOfAWordIsNotTheSameText() {
    assertEquals(listOf("No."), SubtitleText.newLines(listOf("I know."), listOf("No.")))
  }

  @Test
  fun linesWithoutLettersAreLeftOut() {
    assertEquals(
      listOf("Hello"),
      SubtitleText.newLines(emptyList(), listOf("1:23 / 45:00", "  ", "...", "Hello")),
    )
  }

  @Test
  fun lettersOfAnyScriptCount() {
    assertEquals(listOf("Привет"), SubtitleText.newLines(emptyList(), listOf("Привет")))
    assertEquals(
      emptyList<String>(),
      SubtitleText.newLines(listOf("Куда ты идёшь?"), listOf("куда ты идёшь")),
    )
  }

  @Test
  fun same_comparesNormalizedLines() {
    assertTrue(SubtitleText.same("where are you going", "where are you going"))
    assertTrue(SubtitleText.same("where are you going", "wh3re are yov going"))
    assertFalse(SubtitleText.same("where are you going", "where are you"))
    assertFalse(SubtitleText.same("yes", "no"))
  }

  @Test
  fun normalize_keepsLettersAndDigits() {
    assertEquals("it s 10 o clock", SubtitleText.normalize("  It's 10 o'clock!  "))
  }

  @Test
  fun longTextIsCut() {
    val long = List(SubtitleText.MAX_LINES + 5) { "Line number $it" }
    assertEquals(SubtitleText.MAX_LINES, SubtitleText.newLines(emptyList(), long).size)
    assertEquals(SubtitleText.MAX_CHARS, SubtitleText.normalize("a".repeat(1000)).length)
  }
}
