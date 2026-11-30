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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Checks that soft hyphens and word joiners don't split words in speech (GitHub #337). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class InvisibleCharactersTest {

  @Test
  fun softHyphensAndJoinersAreRemoved() {
    assertEquals(
      "Aby korzystać ze śledzenia przesyłki, włącz inteligentne funkcje.",
      InvisibleCharacters.strip(
          "Aby ko\u00ADrzy\u00ADstać ze śle\u00ADdze\u00ADnia prze\u00ADsył\u00ADki, włącz in\u2060te\uFEFFli\u00ADgent\u00ADne funk\u00ADcje."
        )
        .toString(),
    )
  }

  @Test
  fun textWithoutThemIsLeftAsItIs() {
    assertNull(InvisibleCharacters.strip("funkcje"))
  }

  @Test
  fun aSoftHyphenOnItsOwnKeepsItsName() {
    assertNull(InvisibleCharacters.strip("\u00AD"))
  }

  @Test
  fun spansKeepTheirPlace() {
    val text = SpannableString("włącz in\u00ADte\u00ADli\u00ADgent\u00ADne funk\u00ADcje")
    text.setSpan(URLSpan("https://example.com"), 6, text.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    val stripped = InvisibleCharacters.strip(text) as Spanned
    assertEquals("włącz inteligentne funkcje", stripped.toString())
    val span = stripped.getSpans(0, stripped.length, URLSpan::class.java).single()
    assertEquals(6, stripped.getSpanStart(span))
    assertEquals(stripped.length, stripped.getSpanEnd(span))
    assertTrue(stripped.none(InvisibleCharacters::isInvisible))
  }
}
