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

package io.github.aaron_gh.sandfly.screenreader.preference.search

import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import io.github.aaron_gh.sandfly.screenreader.preference.search.SettingsSearch.Candidate
import io.github.aaron_gh.sandfly.screenreader.preference.search.SettingsSearch.EditorAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsSearchTest {

  @Test
  fun normalizeRemovesCaseAccentsAndExtraSpaces() {
    assertEquals("acao rapida", SettingsSearch.normalize("  Ação \t RÁPIDA "))
    assertEquals("istanbul", SettingsSearch.normalize("İstanbul"))
    assertEquals("fi", SettingsSearch.normalize("ﬁ"))
    assertEquals("", SettingsSearch.normalize(null))
    assertEquals("a", SettingsSearch.normalize("a\u200B"))
    assertEquals("ab", SettingsSearch.normalize("\uFEFFa\u200Cb\u2060"))
  }

  @Test
  fun wordsAreNormalizedAndSplitOnSpaces() {
    assertEquals(listOf("velocidade", "da", "fala"), SettingsSearch.words("  Velocidade da   FALA "))
    assertEquals(emptyList<String>(), SettingsSearch.words("   "))
  }

  @Test
  fun everyWordMustBeSomewhereInAnyOrder() {
    val texts = listOf<CharSequence?>("Velocidade da fala", null, "Voz")
    assertTrue(SettingsSearch.matches(SettingsSearch.words("fala VELOC"), texts))
    assertTrue(SettingsSearch.matches(SettingsSearch.words("vóz"), texts))
    assertTrue(SettingsSearch.matches(SettingsSearch.words("cidade"), texts))
    assertFalse(SettingsSearch.matches(SettingsSearch.words("fala volume"), texts))
    assertFalse(SettingsSearch.matches(emptyList(), texts))
  }

  @Test
  fun matchesInNamesComeFirst() {
    val candidates =
      listOf(
        Candidate("Swipe up then right", listOf("Read from top")),
        Candidate("Read from next item", listOf("Reading")),
        Candidate("Read from top", listOf("Reading")),
        Candidate("Speech rate"),
      )
    assertEquals(listOf(2, 0), SettingsSearch.find(candidates, SettingsSearch.words("top read")))
    assertEquals(listOf(1, 2), SettingsSearch.find(candidates, SettingsSearch.words("read from")).take(2))
    assertEquals(emptyList<Int>(), SettingsSearch.find(candidates, SettingsSearch.words("volume")))
  }

  @Test
  fun summaryShowsDetailsOnlyWhenTheNameDoesNotMatch() {
    val candidate = Candidate("Swipe up then right", listOf("Read from top"), "Gestures > One finger")
    assertEquals(
      "Gestures > One finger",
      SettingsSearch.summary(candidate, SettingsSearch.words("swipe up")),
    )
    assertEquals(
      "Read from top\nGestures > One finger",
      SettingsSearch.summary(candidate, SettingsSearch.words("top")),
    )
    val shown = Candidate("Read from top", listOf("Alt + Enter"), alwaysShowDetails = true)
    assertEquals("Alt + Enter", SettingsSearch.summary(shown, SettingsSearch.words("top")))
  }

  @Test
  fun summaryIsNullWithoutDetailsOrPath() {
    assertNull(SettingsSearch.summary(Candidate("Speech rate"), SettingsSearch.words("rate")))
    val blank = Candidate("Swipe up", listOf(null, " "), alwaysShowDetails = true)
    assertNull(SettingsSearch.summary(blank, SettingsSearch.words("swipe")))
  }

  @Test
  fun longDetailsAreShortened() {
    val candidate = Candidate("Name", listOf("x".repeat(300)))
    val summary = SettingsSearch.summary(candidate, SettingsSearch.words("xxx")).toString()
    assertTrue(summary.length < 130)
    assertTrue(summary.endsWith("…"))
  }

  @Test
  fun pathJoinsTitles() {
    assertEquals("Speech > Stopping speech", SettingsSearch.path(listOf("Speech", "Stopping speech")))
  }

  @Test
  fun keyboardSearchDoneAndGoActionsSearch() {
    for (action in listOf(EditorInfo.IME_ACTION_SEARCH, EditorInfo.IME_ACTION_DONE, EditorInfo.IME_ACTION_GO)) {
      assertEquals(EditorAction.SEARCH, SettingsSearch.editorAction(action, null, 0))
    }
    assertEquals(EditorAction.IGNORE, SettingsSearch.editorAction(EditorInfo.IME_ACTION_NEXT, null, 0))
  }

  @Test
  fun physicalEnterSearchesOnPressAndIsConsumedOnRelease() {
    assertEquals(
      EditorAction.SEARCH,
      SettingsSearch.editorAction(EditorInfo.IME_NULL, KeyEvent.ACTION_DOWN, 0),
    )
    assertEquals(
      EditorAction.CONSUME,
      SettingsSearch.editorAction(EditorInfo.IME_NULL, KeyEvent.ACTION_DOWN, 1),
    )
    assertEquals(
      EditorAction.CONSUME,
      SettingsSearch.editorAction(EditorInfo.IME_NULL, KeyEvent.ACTION_UP, 0),
    )
    assertEquals(EditorAction.IGNORE, SettingsSearch.editorAction(EditorInfo.IME_NULL, null, 0))
  }

  @Test
  fun emptyQueryFindsNothing() {
    assertEquals(emptyList<Int>(), SettingsSearch.find(listOf(Candidate("Speech")), SettingsSearch.words("  ")))
  }

  private fun find(names: List<String>, query: String): List<Int> =
    SettingsSearch.find(names.map { Candidate(it) }, SettingsSearch.words(query))

  @Test
  fun exactNameThenNamePrefixThenWholeWord() {
    val names = listOf("Keyboard echo", "Echo when typing", "Echo", "Typing echo")
    assertEquals(listOf(2, 1, 0, 3), find(names, "echo"))
  }

  @Test
  fun wholeWordThenWordStartThenInsideWord() {
    val names = listOf("Autoread", "Fast reading", "Fast read")
    assertEquals(listOf(2, 1, 0), find(names, "read"))
  }

  @Test
  fun manyWordsRankByTheWeakestWord() {
    val names = listOf("Autoread fast mode", "Read fast", "Fast reading mode")
    // "Read fast" is the words; "Fast reading mode" has both at word starts; "Autoread" has "read"
    // only inside a word.
    assertEquals(listOf(1, 2, 0), find(names, "read fast"))
  }

  @Test
  fun typosAreFoundLast() {
    val names = listOf("Speach rate", "Speech rate", "Speech volume")
    assertEquals(listOf(1, 2, 0), find(names, "speech"))
    assertEquals(listOf(0, 1), find(names, "rate speach"))
  }

  @Test
  fun typosAreFoundInDetailsToo() {
    val candidates = listOf(Candidate("Swipe up then right", listOf("Read from top")))
    assertEquals(listOf(0), SettingsSearch.find(candidates, SettingsSearch.words("raed")))
  }

  @Test
  fun swappedLettersAreOneTypo() {
    assertEquals(1, SettingsSearch.editDistance("vibrtaion", "vibration", 2))
    assertEquals(listOf(0), find(listOf("Vibration"), "vibrtaion"))
  }

  @Test
  fun wordsOfFewerThanFourLettersAreOnlyFoundAsTyped() {
    assertEquals(emptyList<Int>(), find(listOf("Fan"), "fen"))
    assertEquals(listOf(0), find(listOf("Rate"), "rqte"))
  }

  @Test
  fun typoLimitsByWordLength() {
    assertEquals(0, SettingsSearch.typoDistance("tex"))
    assertEquals(1, SettingsSearch.typoDistance("text"))
    assertEquals(1, SettingsSearch.typoDistance("braille"))
    assertEquals(2, SettingsSearch.typoDistance("keyboard"))
    assertEquals(0, SettingsSearch.typoDistance("x".repeat(41)))
    // Two typos are too many for a word of six letters.
    assertEquals(emptyList<Int>(), find(listOf("Speech"), "spaach"))
    // A word of eight letters is found with two, where its first letter is right.
    assertEquals(listOf(0), find(listOf("Keyboard"), "kayboerd"))
    assertEquals(listOf(0), find(listOf("Keyboard"), "neyboard"))
    assertEquals(emptyList<Int>(), find(listOf("Keyboard"), "neybaard"))
  }

  @Test
  fun editDistanceStopsAboveTheLimit() {
    assertEquals(0, SettingsSearch.editDistance("speech", "speech", 1))
    assertEquals(1, SettingsSearch.editDistance("speech", "speach", 1))
    assertEquals(2, SettingsSearch.editDistance("speech", "volume", 1))
    assertEquals(3, SettingsSearch.editDistance("ab", "abcde", 2))
  }

  @Test
  fun candidateKeepsItsNormalizedTexts() {
    val candidate = Candidate("Vibračná  ODOZVA", listOf(null, "Zvuk a vibrácie"))
    assertEquals("vibracna odozva", candidate.normalizedName)
    assertEquals(" zvuk a vibracie", candidate.normalizedDetails)
    assertEquals(listOf("vibracna", "odozva"), candidate.nameWords)
    assertEquals(listOf("zvuk", "a", "vibracie"), candidate.detailWords)
    assertSame(candidate.normalizedName, candidate.normalizedName)
    assertSame(candidate.normalizedDetails, candidate.normalizedDetails)
    assertSame(candidate.nameWords, candidate.nameWords)
    assertSame(candidate.detailWords, candidate.detailWords)
  }

  @Test
  fun repeatedSearchesOfTheSameCandidatesFindEachQuery() {
    val candidates =
      listOf(
        Candidate("Ticho pri nahrávaní", listOf("Reč > Zastavenie reči")),
        Candidate("Vibračná odozva", listOf("Zvuk a vibrácie")),
      )
    for (round in 1..2) {
      assertEquals(listOf(0), SettingsSearch.find(candidates, SettingsSearch.words("nahravani")))
      assertEquals(listOf(1), SettingsSearch.find(candidates, SettingsSearch.words("VIBRA")))
      assertEquals(listOf(0), SettingsSearch.find(candidates, SettingsSearch.words("zastavenie")))
      assertEquals(listOf(1), SettingsSearch.find(candidates, SettingsSearch.words("odozba")))
      assertEquals(
        emptyList<Int>(),
        SettingsSearch.find(candidates, SettingsSearch.words("hlasitost")),
      )
    }
  }
}
