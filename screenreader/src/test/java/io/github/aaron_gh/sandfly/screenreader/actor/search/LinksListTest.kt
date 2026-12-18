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

package io.github.aaron_gh.sandfly.screenreader.actor.search

import android.text.SpannableString
import android.text.Spanned
import android.text.style.ClickableSpan
import android.text.style.URLSpan
import android.view.View
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Show links list lists each link in an item's text, such as the links of a Telegram message, whose
 * text holds them as clickable spans. Report 959.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class LinksListTest {
  private class Span : ClickableSpan() {
    override fun onClick(widget: View) {}
  }

  private fun text(value: String, vararg links: Pair<String, ClickableSpan>): SpannableString {
    val text = SpannableString(value)
    for ((label, span) in links) {
      val start = value.indexOf(label)
      text.setSpan(span, start, start + label.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    }
    return text
  }

  @Test
  fun eachLinkInTheTextIsListedByItsTextInOrder() {
    val read = URLSpan("https://t-j.ru/sex-for-all/")
    val here = Span()
    // Spans set out of text order.
    val message =
      text("Ugam\nTap here for the video. Read the article", "Read the article" to read, "here" to here)

    val links = SearchScreenNodeStrategy.linksToList(message)

    assertEquals(listOf("here", "Read the article"), links.map { it.label.toString() })
    assertSame(here, links[0].span)
    assertSame(read, links[1].span)
  }

  @Test
  fun aLinkThatIsAllOfTheTextIsListedAsTheItem() {
    assertTrue(SearchScreenNodeStrategy.linksToList(text(" Open site ", "Open site" to Span())).isEmpty())
  }

  @Test
  fun oneLinkInLongerTextIsListedOnItsOwn() {
    val links = SearchScreenNodeStrategy.linksToList(text("See the site for more", "site" to Span()))
    assertEquals(listOf("site"), links.map { it.label.toString() })
  }

  @Test
  fun textWithoutLinksListsNoLinks() {
    assertTrue(SearchScreenNodeStrategy.linksToList("Plain message").isEmpty())
    assertTrue(SearchScreenNodeStrategy.linksToList(null).isEmpty())
  }

  @Test
  fun aBlankLinkIsLeftOut() {
    val links =
      SearchScreenNodeStrategy.linksToList(text("A  B link", " " to Span(), "link" to Span()))
    assertEquals(listOf("link"), links.map { it.label.toString() })
  }

  @Test
  fun linksInTheTextAreListedWhenTheDescriptionHasNone() {
    // A Nekogram message: the description repeats the text, and only the text keeps the links
    // (report 1111).
    val value = "Download: Pixeldrain\nFlash guide: XDA\nFirmware: GitHub"
    val message = text(value, "Pixeldrain" to Span(), "XDA" to Span(), "GitHub" to Span())

    val withLinks = SearchScreenNodeStrategy.textWithLinks(SpannableString(value), message)

    assertSame(message, withLinks)
    assertEquals(
      listOf("Pixeldrain", "XDA", "GitHub"),
      SearchScreenNodeStrategy.linksToList(withLinks).map { it.label.toString() },
    )
  }

  @Test
  fun linksInTheDescriptionComeFirst() {
    val description = text("Open the site", "site" to Span())
    val text = text("Read more", "more" to Span())
    assertSame(description, SearchScreenNodeStrategy.textWithLinks(description, text))
  }

  @Test
  fun anItemWithoutLinksHasNoTextWithLinks() {
    assertNull(SearchScreenNodeStrategy.textWithLinks("Message", "Message"))
    assertNull(SearchScreenNodeStrategy.textWithLinks(null, null))
  }
}
