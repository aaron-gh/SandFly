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

package com.google.android.accessibility.talkback.keyboard

import com.google.android.accessibility.talkback.keyboard.Abbreviations.Entry
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class AbbreviationsTest {
  private val ueb = Abbreviations.table(emptyList(), ueb = true)

  private fun expanded(before: String, after: Char? = null, table: Map<String, String> = ueb) =
    Abbreviations.expansion(before, after, table, locale = Locale.US)?.text

  @Test
  fun wordsignsAndShortforms() {
    assertEquals("but", expanded("b"))
    assertEquals("today", expanded("I'll go td"))
    assertEquals("such", expanded("it's sch"))
    assertEquals("child", expanded("the ch"))
  }

  @Test
  fun everyContractionSpellsLettersAndIsNoEnglishWordOfItsOwn() {
    for ((letters, word) in Abbreviations.UEB) {
      assertTrue(letters, letters.all { it in 'a'..'z' })
      assertTrue(letters, letters != word)
    }
    for (word in listOf("bet", "ben", "alt", "a", "i", "o", "and", "the")) {
      assertNull(word, Abbreviations.UEB[word])
    }
  }

  @Test
  fun punctuationAfterIsKept() {
    assertEquals("you,", expanded("see y,"))
    assertEquals("you.\"", expanded("\"see y.\""))
    assertEquals("(today)", expanded("(td)").let { "(" + it })
  }

  @Test
  fun apostropheEndings() {
    assertEquals("you'll", expanded("y'll"))
    assertEquals("it’s", expanded("x’s"))
    assertNull(expanded("y'all"))
  }

  @Test
  fun capitalOnlyAtSentenceStart() {
    assertEquals("But", expanded("B"))
    assertEquals("Today", expanded("Done. Td"))
    assertNull(expanded("plan B"))
    // Acronyms.
    assertNull(expanded("TD"))
    assertNull(expanded("an SD"))
    assertNull(expanded("tD"))
  }

  @Test
  fun notInsideAddressesNumbersOrWords() {
    assertNull(expanded("e.g."))
    assertNull(expanded("U.S."))
    assertNull(expanded("4th"))
    assertNull(expanded("well-b"))
    assertNull(expanded("@td"))
    assertNull(expanded("td", after = 'a'))
    assertNull(expanded("abc"))
  }

  @Test
  fun userAbbreviationsComeFirst() {
    val table =
      Abbreviations.table(
        listOf(Entry("omw", "on my way"), Entry("st", "st"), Entry("b", "be")),
        ueb = true,
      )
    assertEquals("on my way", expanded("omw", table = table))
    assertEquals("On my way", expanded("Omw", table = table))
    assertEquals("be", expanded("b", table = table))
    // Added with itself as its text: never expanded.
    assertNull(expanded("st", table = table))
    assertNull(expanded("b", table = Abbreviations.table(emptyList(), ueb = false)))
  }

  @Test
  fun savedEntriesReadBack() {
    val entries = listOf(Entry("omw", "on my way"), Entry("addr", "1 Main St., Springfield"))
    assertEquals(entries, Abbreviations.parse(Abbreviations.format(entries)))
    assertEquals("can't", Abbreviations.normalizeAbbreviation(" Can’t "))
    assertNull(Abbreviations.normalizeAbbreviation("'s"))
    assertNull(Abbreviations.normalizeAbbreviation("a b"))
    assertNull(Abbreviations.normalizeAbbreviation("r2d2"))
    assertTrue(!Abbreviations.isValidText("two\nlines"))
  }
}
