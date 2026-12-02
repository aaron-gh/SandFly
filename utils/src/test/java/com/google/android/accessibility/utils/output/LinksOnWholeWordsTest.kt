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
import android.text.Spanned
import android.text.style.URLSpan
import com.google.android.accessibility.utils.Performance.EventId
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Checks that a link starting or ending inside a word doesn't split the word (GitHub #337). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LinksOnWholeWordsTest {

  private val text = "Aby korzystać ze śledzenia przesyłki, włącz inteligentne funkcje."

  @Before
  fun setUp() {
    LanguageSwitch.setVoiceLanguage(Locale.US)
  }

  private fun linked(start: Int, end: Int): SpannableString =
    SpannableString(text).apply {
      setSpan(URLSpan("https://example.com"), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    }

  @Test
  fun aLinkInsideWordsIsWidenedToTheWholeWords() {
    // "ko|rzystać ... funk|cje"
    val widened = FeedbackProcessingUtils.linksOnWholeWords(
      linked(text.indexOf("rzystać"), text.indexOf("cje."))
    )
    val link = widened.getSpans(0, widened.length, URLSpan::class.java).single()
    assertEquals(text.indexOf("korzystać"), widened.getSpanStart(link))
    assertEquals(text.indexOf("."), widened.getSpanEnd(link))
  }

  @Test
  fun aLinkOnWholeWordsIsLeftAsItIs() {
    val original = linked(text.indexOf("włącz"), text.indexOf("."))
    assertSame(original, FeedbackProcessingUtils.linksOnWholeWords(original))
  }

  @Test
  fun theAppTextKeepsItsLink() {
    val original = linked(text.indexOf("rzystać"), text.indexOf("cje."))
    FeedbackProcessingUtils.linksOnWholeWords(original)
    val link = original.getSpans(0, original.length, URLSpan::class.java).single()
    assertEquals(text.indexOf("rzystać"), original.getSpanStart(link))
  }

  @Test
  fun noFragmentEndsInsideAWord() {
    val item = FeedbackItem(null as EventId?)
    item.addFragment(FeedbackFragment(linked(text.indexOf("rzystać"), text.indexOf("cje.")), null))
    FeedbackProcessingUtils.addFormattingCharacteristics(
      RuntimeEnvironment.getApplication(),
      item,
      /* usePunctuation= */ false,
      SpeechControllerImpl.InlineFormattingHistory(""),
      TextFormattingUtils.OPTION_NONE,
      TextFormattingUtils.FEEDBACK_MODE_NONE,
      /* removeUnnecessarySpans= */ false,
    )
    assertEquals(
      listOf("Aby ", "korzystać ze śledzenia przesyłki, włącz inteligentne funkcje."),
      item.fragments.map { it.text.toString() },
    )
  }
}
