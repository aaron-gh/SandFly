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

package io.github.aaron_gh.sandfly.braille.translate.liblouis

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The UK English tables, en-gb-g1.utb and en-GB-g2.ctb, back-translate what the braille keyboard
 * types: punctuation as punctuation, l as l, and short forms only as whole words.
 */
class BritishBrailleTableTest {
  private fun rules(name: String): List<String> =
    File("src/phone/tables/$name")
      .readLines()
      .map { it.substringBefore('#').trim().replace(Regex("\\s+"), " ") }
      .filter { it.isNotEmpty() }

  private val grade1 = rules("en-gb-g1.utb")
  private val grade2 = rules("en-GB-g2.ctb")

  @Test
  fun punctuationBackTranslatesAsPunctuation() {
    // The lowered digits of ukchardefs.cti read these cells as 1, 2, 3, 6 and 8 otherwise.
    for (rule in listOf("always , 2", "always ; 23", "always : 25", "always ! 235", "always ? 236")) {
      assertTrue(rule, rule in grade1)
    }
  }

  @Test
  fun poundSignBackTranslatesOnlyBeforeNumberSign() {
    // begnum matches before letters a to j, so "like" typed in letters gave "£9ke".
    assertFalse("begnum £ 123" in grade1)
    assertTrue("noback begnum £ 123" in grade1)
    assertTrue("nofor begnum £ 123-3456" in grade1)
  }

  @Test
  fun shortFormsBackTranslateOnlyAsWholeWords() {
    val shortForms =
      grade2.filter { it.startsWith("noback always ") }.map { it.split(" ") }
        .filter { it[2].all(Char::isLetter) && it[2] in WHOLE_WORD_SHORT_FORMS }
    assertEquals(WHOLE_WORD_SHORT_FORMS.size, shortForms.size)
    for (rule in shortForms) {
      assertFalse(rule[2], "always ${rule[2]} ${rule[3]}" in grade2)
      assertTrue(rule[2], "nofor word ${rule[2]} ${rule[3]}" in grade2)
    }
  }

  @Test
  fun wordsWithShortFormsAreIncluded() {
    assertTrue("include en-GB-g2-back-words.cti" in grade2)
    val words = rules("en-GB-g2-back-words.cti")
    assertTrue(words.isNotEmpty())
    for (rule in words) {
      assertTrue(rule, rule.matches(Regex("nofor word [a-z']+ [1-6]+(-[1-6]+)*")))
    }
    assertTrue("nofor word friends 124-1235-234" in words)
  }

  private companion object {
    val WHOLE_WORD_SHORT_FORMS =
      setOf(
        "about", "above", "according", "across", "after", "afterward", "because", "before",
        "behind", "below", "beneath", "beside", "between", "beyond", "blind", "blinded", "braille",
        "could", "children", "deceive", "deceiving", "declare", "declaring", "first", "friend",
        "good", "great", "immediate", "letter", "much", "necessary", "paid", "perceive",
        "perceiving", "perhaps", "quick", "receive", "receiving", "rejoice", "rejoicing", "should",
        "together", "would",
      )
  }
}
