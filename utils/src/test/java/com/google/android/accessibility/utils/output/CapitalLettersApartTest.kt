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

package com.google.android.accessibility.utils.output

import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.Spanned
import com.google.android.accessibility.utils.Performance.EventId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Report #750: spelling a phrase that starts with a capital letter said all of it at the pitch for
 * capital letters.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CapitalLettersApartTest {

  private fun capital(text: String): SpannableString =
    SpannableString(text).apply {
      setSpan(CapitalLetterSpan(), 0, text.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    }

  /** Spelled text as SpeechControllerImpl builds it, with each capital letter marked. */
  private fun spelled(vararg pieces: CharSequence): SpannableStringBuilder {
    val builder = SpannableStringBuilder()
    for (piece in pieces) {
      if (builder.isNotEmpty()) builder.append(", ")
      builder.append(piece)
    }
    return builder
  }

  private fun split(text: CharSequence): List<CharSequence> {
    val item = FeedbackItem(null as EventId?)
    item.addFragment(FeedbackFragment(text, null))
    FeedbackProcessingUtils.splitAtCapitalLetters(item)
    return item.fragments.map { it.text }
  }

  /** Whether speech gives [text] the pitch or sound for capital letters, as SpeechControllerImpl. */
  private fun hasCapitalFeedback(text: CharSequence): Boolean =
    (text.length == 1 && Character.isUpperCase(text[0])) ||
      CapitalLetterSpan.covers(text) ||
      CapitalLetterSpan.leads(text)

  @Test
  fun capitalAtTheStart_isApartFromTheRest() {
    val parts = split(spelled(capital("П"), "р", "и"))
    assertEquals(listOf("П", ", р, и"), parts.map { it.toString() })
    assertTrue(hasCapitalFeedback(parts[0]))
    assertFalse(hasCapitalFeedback(parts[1]))
  }

  @Test
  fun phoneticWordForACapital_isApartFromTheRest() {
    val parts = split(spelled(capital("П Павел"), "р роман"))
    assertEquals(listOf("П Павел", ", р роман"), parts.map { it.toString() })
    assertTrue(hasCapitalFeedback(parts[0]))
    assertFalse(hasCapitalFeedback(parts[1]))
  }

  @Test
  fun eachCapital_isApart() {
    val parts = split(spelled(capital("A"), "b", capital("C"), capital("D"), "e"))
    assertEquals(listOf("A", ", b, ", "C", ", ", "D", ", e"), parts.map { it.toString() })
    assertEquals(
      listOf(true, false, true, false, true, false),
      parts.map { hasCapitalFeedback(it) },
    )
  }

  @Test
  fun textWithoutMarks_isOneFragment() {
    assertEquals(listOf("a, b"), split(spelled("a", "b")).map { it.toString() })
    assertEquals(listOf("A"), split(capital("A")).map { it.toString() })
  }

  @Test
  fun soundsAndVibrations_comeWithTheFirstPiece() {
    val item = FeedbackItem(null as EventId?)
    item.addFragment(FeedbackFragment(spelled("a", capital("B")), setOf(7), setOf(8), null, null))
    FeedbackProcessingUtils.splitAtCapitalLetters(item)
    assertEquals(2, item.fragments.size)
    assertEquals(setOf(7), item.fragments[0].earcons)
    assertEquals(setOf(8), item.fragments[0].haptics)
    assertTrue(item.fragments[1].earcons.isEmpty())
    assertTrue(item.fragments[1].haptics.isEmpty())
  }
}
