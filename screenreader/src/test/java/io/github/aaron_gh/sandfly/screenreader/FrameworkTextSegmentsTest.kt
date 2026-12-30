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

package io.github.aaron_gh.sandfly.screenreader

import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_CHARACTER
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_LINE
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_PARAGRAPH
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_WORD
import io.github.aaron_gh.sandfly.utils.input.GranularityIterator
import java.util.Locale
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The segments Android's views move over, worked out before the app moves. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class FrameworkTextSegmentsTest {
  private fun move(text: String, granularity: Int, forward: Boolean, cursor: Int): IntArray? =
    FrameworkTextSegments.move(text, granularity, forward, cursor, Locale.US)

  private fun next(text: String, granularity: Int, cursor: Int) = move(text, granularity, true, cursor)

  private fun previous(text: String, granularity: Int, cursor: Int) =
    move(text, granularity, false, cursor)

  /** The words of [text] in order, moved over from its start or from its end. */
  private fun words(text: String, forward: Boolean): List<String> {
    val found = mutableListOf<String>()
    var cursor = -1
    while (true) {
      val segment = move(text, MOVEMENT_GRANULARITY_WORD, forward, cursor) ?: break
      if (forward) {
        found.add(text.substring(segment[0], segment[1]))
        cursor = segment[1]
      } else {
        found.add(0, text.substring(segment[0], segment[1]))
        cursor = segment[0]
      }
    }
    return found
  }

  /** The characters of [text] in order, moved over from its start or from its end. */
  private fun characters(text: String, forward: Boolean): List<String> {
    val found = mutableListOf<String>()
    var cursor = -1
    while (true) {
      val segment = move(text, MOVEMENT_GRANULARITY_CHARACTER, forward, cursor) ?: break
      if (forward) {
        found.add(text.substring(segment[0], segment[1]))
        cursor = segment[1]
      } else {
        found.add(0, text.substring(segment[0], segment[1]))
        cursor = segment[0]
      }
    }
    return found
  }

  @Test
  fun charactersForwardFromNoPositionStartAtTheStart() {
    val text = "ab"
    assertArrayEquals(intArrayOf(0, 1), next(text, MOVEMENT_GRANULARITY_CHARACTER, -1))
    assertArrayEquals(intArrayOf(1, 2), next(text, MOVEMENT_GRANULARITY_CHARACTER, 1))
    assertNull(next(text, MOVEMENT_GRANULARITY_CHARACTER, 2))
  }

  @Test
  fun charactersBackFromNoPositionStartAtTheEnd() {
    val text = "ab"
    assertArrayEquals(intArrayOf(1, 2), previous(text, MOVEMENT_GRANULARITY_CHARACTER, -1))
    assertArrayEquals(intArrayOf(0, 1), previous(text, MOVEMENT_GRANULARITY_CHARACTER, 1))
    assertNull(previous(text, MOVEMENT_GRANULARITY_CHARACTER, 0))
  }

  @Test
  fun aSurrogatePairIsOneCharacter() {
    // U+1D400 MATHEMATICAL BOLD CAPITAL A, two UTF-16 units.
    val text = "𝐀b"
    assertArrayEquals(intArrayOf(0, 2), next(text, MOVEMENT_GRANULARITY_CHARACTER, -1))
    assertArrayEquals(intArrayOf(2, 3), next(text, MOVEMENT_GRANULARITY_CHARACTER, 2))
    assertArrayEquals(intArrayOf(0, 2), previous(text, MOVEMENT_GRANULARITY_CHARACTER, 2))
    // From inside the pair, as the app moves from a boundary.
    assertArrayEquals(intArrayOf(2, 3), next(text, MOVEMENT_GRANULARITY_CHARACTER, 1))
  }

  @Test
  fun anEmojiIsNotSplitInsideASurrogatePair() {
    // Android's break rules keep the thumb and its skin tone together; older JVM rules split the
    // two, but neither splits a surrogate pair.
    val text = "a👍🏽b"
    val forward = next(text, MOVEMENT_GRANULARITY_CHARACTER, 1)!!
    assertEquals(1, forward[0])
    assertTrue(forward[1] == 3 || forward[1] == 5)
    val back = previous(text, MOVEMENT_GRANULARITY_CHARACTER, 5)!!
    assertEquals(5, back[1])
    assertTrue(back[0] == 1 || back[0] == 3)
  }

  @Test
  fun wordsSkipPunctuationAndSpaces() {
    val text = "Hello, world!"
    assertArrayEquals(intArrayOf(0, 5), next(text, MOVEMENT_GRANULARITY_WORD, -1))
    assertArrayEquals(intArrayOf(7, 12), next(text, MOVEMENT_GRANULARITY_WORD, 5))
    assertNull(next(text, MOVEMENT_GRANULARITY_WORD, 12))
    assertArrayEquals(intArrayOf(7, 12), previous(text, MOVEMENT_GRANULARITY_WORD, -1))
    assertArrayEquals(intArrayOf(0, 5), previous(text, MOVEMENT_GRANULARITY_WORD, 7))
    assertNull(previous(text, MOVEMENT_GRANULARITY_WORD, 0))
  }

  @Test
  fun changingDirectionRepeatsTheWord() {
    // A view keeps one position, after the word moving forward and before it moving back.
    val text = "one two three"
    val first = next(text, MOVEMENT_GRANULARITY_WORD, -1)!!
    val second = next(text, MOVEMENT_GRANULARITY_WORD, first[1])!!
    assertArrayEquals(intArrayOf(4, 7), second)
    assertArrayEquals(intArrayOf(4, 7), previous(text, MOVEMENT_GRANULARITY_WORD, second[1]))
    assertArrayEquals(intArrayOf(0, 3), previous(text, MOVEMENT_GRANULARITY_WORD, 4))
    assertArrayEquals(intArrayOf(0, 3), next(text, MOVEMENT_GRANULARITY_WORD, 0))
  }

  @Test
  fun anApostropheStaysInsideAWord() {
    assertArrayEquals(intArrayOf(0, 5), next("don't stop", MOVEMENT_GRANULARITY_WORD, -1))
  }

  @Test
  fun wordsSkipEmojiAsAndroidDoes() {
    // "hi " 0-3, the emoji 3-5, " " 5-6, "there" 6-11.
    val text = "hi 😀 there"
    assertArrayEquals(intArrayOf(6, 11), next(text, MOVEMENT_GRANULARITY_WORD, 2))
    assertArrayEquals(intArrayOf(0, 2), previous(text, MOVEMENT_GRANULARITY_WORD, 6))
  }

  @Test
  fun wordsWithDigits() {
    val text = "Call 555 now"
    assertArrayEquals(intArrayOf(5, 8), next(text, MOVEMENT_GRANULARITY_WORD, 4))
  }

  @Test
  fun malayalamWordsEndInCombiningMarks() {
    // A Malayalam word ends in a vowel sign, a virama or an anusvara, none of which is a letter or
    // a digit, so a word is found by the whole segment and not by the character at its edge.
    val lines =
      mapOf(
        "ഞാൻ ഇവിടെ ഉണ്ട്" to listOf("ഞാൻ", "ഇവിടെ", "ഉണ്ട്"),
        "മലയാളം ഭാഷ ഞാൻ കേരളത്തിൽ" to listOf("മലയാളം", "ഭാഷ", "ഞാൻ", "കേരളത്തിൽ"),
        "ഇത് ഒരു വാക്യമാണ്. അടുത്തത്!" to listOf("ഇത്", "ഒരു", "വാക്യമാണ്", "അടുത്തത്"),
      )
    for ((text, expected) in lines) {
      assertEquals(text, expected, words(text, forward = true))
      assertEquals(text, expected, words(text, forward = false))
    }
  }

  @Test
  fun malayalamLettersAndTheirMarksAreCharactersEach() {
    // The framework stops on സു and ഖം; here a letter and each mark after it are a stop.
    val words =
      mapOf(
        "സുഖം" to listOf("സ", "ു", "ഖ", "ം"),
        "ആവിടെ" to listOf("ആ", "വ", "ി", "ട", "െ"),
        "ഞാൻ" to listOf("ഞ", "ാ", "ൻ"),
        "പോയിരുന്നോ" to listOf("പ", "ോ", "യ", "ി", "ര", "ു", "ന", "്", "ന", "ോ"),
      )
    for ((text, expected) in words) {
      assertEquals(text, expected, characters(text, forward = true))
      assertEquals(text, expected, characters(text, forward = false))
    }
  }

  @Test
  fun paragraphsSkipBlankLines() {
    val text = "one\n\ntwo\nthree"
    assertArrayEquals(intArrayOf(0, 3), next(text, MOVEMENT_GRANULARITY_PARAGRAPH, -1))
    assertArrayEquals(intArrayOf(5, 8), next(text, MOVEMENT_GRANULARITY_PARAGRAPH, 3))
    assertArrayEquals(intArrayOf(9, 14), next(text, MOVEMENT_GRANULARITY_PARAGRAPH, 8))
    assertNull(next(text, MOVEMENT_GRANULARITY_PARAGRAPH, 14))
    assertArrayEquals(intArrayOf(9, 14), previous(text, MOVEMENT_GRANULARITY_PARAGRAPH, -1))
    assertArrayEquals(intArrayOf(5, 8), previous(text, MOVEMENT_GRANULARITY_PARAGRAPH, 9))
    assertArrayEquals(intArrayOf(0, 3), previous(text, MOVEMENT_GRANULARITY_PARAGRAPH, 5))
    assertNull(previous(text, MOVEMENT_GRANULARITY_PARAGRAPH, 0))
  }

  @Test
  fun charactersAndParagraphsMatchTheIteratorsCopiedFromAndroid() {
    // GranularityIterator's character and paragraph iterators are copies of Android's.
    val texts =
      listOf("Hello, world!", "a\n\nb\nc\n", "\n\nx", "été", "𝐀 𝐁", "ഞാൻ ഇവിടെ ഉണ്ട്", "പോയിരുന്നോ")
    for (text in texts) {
      for (granularity in listOf(MOVEMENT_GRANULARITY_CHARACTER, MOVEMENT_GRANULARITY_PARAGRAPH)) {
        for (cursor in 0..text.length) {
          val iterator = GranularityIterator.getIteratorForGranularity(text, granularity)!!
          assertArrayEquals(
            "$text $granularity next $cursor",
            iterator.following(cursor),
            next(text, granularity, cursor),
          )
          assertArrayEquals(
            "$text $granularity previous $cursor",
            iterator.preceding(cursor),
            previous(text, granularity, cursor),
          )
        }
      }
    }
  }

  @Test
  fun linesAreLeftToTheApp() {
    assertFalse(FrameworkTextSegments.supports(MOVEMENT_GRANULARITY_LINE))
    assertNull(next("one\ntwo", MOVEMENT_GRANULARITY_LINE, -1))
  }

  @Test
  fun noSegmentOutsideTheText() {
    assertNull(next("", MOVEMENT_GRANULARITY_CHARACTER, -1))
    assertNull(next("ab", MOVEMENT_GRANULARITY_CHARACTER, 3))
    assertNull(previous("ab", MOVEMENT_GRANULARITY_CHARACTER, -2))
  }

  @Test
  fun dictionaryScriptsAreFound() {
    assertTrue(FrameworkTextSegments.hasDictionaryWords("hello 中文"))
    assertTrue(FrameworkTextSegments.hasDictionaryWords("สวัสดี"))
    assertFalse(FrameworkTextSegments.hasDictionaryWords("hello world"))
    assertFalse(FrameworkTextSegments.hasDictionaryWords("Привет"))
  }
}
