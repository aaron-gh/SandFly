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

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SentenceStreamBufferTest {
  private fun sentences(vararg deltas: String): List<String> {
    val buffer = SentenceStreamBuffer()
    val out = deltas.flatMap { buffer.append(it) }.toMutableList()
    buffer.flush()?.let { out += it }
    return out
  }

  @Test
  fun sentencesComeAsTheyCompleteAcrossDeltas() {
    val buffer = SentenceStreamBuffer()
    assertEquals(listOf("The cat sits on the mat."), buffer.append("The cat sits on the mat. It"))
    assertEquals(listOf("It sleeps all day long."), buffer.append(" sleeps all day long. Then"))
    assertEquals("Then", buffer.flush())
    assertNull(buffer.flush())
    assertEquals("The cat sits on the mat. It sleeps all day long. Then", buffer.fullText())
  }

  @Test
  fun aSentenceEndWaitsForWhatFollows() {
    val buffer = SentenceStreamBuffer()
    assertTrue(buffer.append("This is a sentence.").isEmpty())
    assertTrue(buffer.append("\"").isEmpty())
    assertEquals(listOf("This is a sentence.\""), buffer.append(" Next"))
  }

  @Test
  fun decimalsAbbreviationsInitialsAndEllipsesDontEndSentences() {
    assertEquals(
      listOf("The price is 3.5 dollars today.", "Dr. Smith is in the room now.", "J. Smith wrote this book.", "Wait... this goes on a while."),
      sentences(
        "The price is 3.5 dollars today. Dr. Smith is in the room now. ",
        "J. Smith wrote this book. Wait... this goes on a while.",
      ),
    )
  }

  @Test
  fun numberedItemsAndLinesEndAtTheLineBreak() {
    assertEquals(
      listOf("1. The first item here", "2. The second item here"),
      sentences("1. The first item here\n2. The second item here\n"),
    )
  }

  @Test
  fun aShortSentenceJoinsTheNextButAParagraphEndsIt() {
    assertEquals(listOf("Hi. This is a longer sentence."), sentences("Hi. This is a longer sentence. "))
    assertEquals(listOf("Title", "Body text that goes on."), sentences("Title\n\nBody text that goes on. "))
  }

  @Test
  fun cjkSentenceEnds() {
    assertEquals(listOf("这是一只猫。", "它在睡觉。"), sentences("这是一只猫。它在睡觉。"))
  }

  @Test
  fun hindiAndUrduSentencesComeAsTheyComplete() {
    val hindi = SentenceStreamBuffer()
    assertEquals(
      listOf("यह एक सुंदर तस्वीर है।"),
      hindi.append("यह एक सुंदर तस्वीर है। इसमें"),
    )
    assertEquals(listOf("इसमें दो लोग हैं।"), hindi.append(" दो लोग हैं। "))
    assertEquals(
      listOf("یہ ایک خوبصورت تصویر ہے۔", "کیا یہ ایک کتا ہے؟"),
      SentenceStreamBuffer().append("یہ ایک خوبصورت تصویر ہے۔ کیا یہ ایک کتا ہے؟ "),
    )
  }

  @Test
  fun aShortHindiSentenceAndAVerseNumberJoinTheNext() {
    assertEquals(
      listOf("हाँ। यह एक कुत्ता है।"),
      SentenceStreamBuffer().append("हाँ। यह एक कुत्ता है। "),
    )
    assertEquals(
      listOf("पहला श्लोक यहाँ है ॥", "१ ॥ दूसरा श्लोक यहाँ है ॥"),
      SentenceStreamBuffer().append("पहला श्लोक यहाँ है ॥ १ ॥ दूसरा श्लोक यहाँ है ॥ "),
    )
  }

  @Test
  fun oneCharacterAtATimeGivesTheSameSentences() {
    val text =
      "A photo of a beach at sunset. Two people walk along the water, about 3.5 m apart! " +
        "Is that a dog? Mr. Lee's boat (\"Blue\") is anchored offshore.\n\nNo other text is visible."
    val whole = sentences(text)
    val byCharacter = sentences(*text.map { it.toString() }.toTypedArray())
    assertEquals(whole, byCharacter)
    assertEquals(5, whole.size)
  }

  @Test
  fun textIsBoundedAndALongRunIsSaidInParts() {
    val buffer = SentenceStreamBuffer(maxTextChars = 2_000)
    val parts = mutableListOf<String>()
    repeat(500) { parts += buffer.append("word ") }
    assertEquals(2_000, buffer.fullText().length + 1)
    assertTrue(parts.isNotEmpty())
    assertTrue(parts.all { it.length <= 600 })
    assertTrue(buffer.append("more").isEmpty())
  }
}
