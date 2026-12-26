/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.screenreader.web

import android.graphics.Rect
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.NavigationTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** A page read into the browse buffer, as Chromium reports it. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BrowseBuffersTest {

  private lateinit var page: AccessibilityNodeInfo
  private lateinit var heading: AccessibilityNodeInfo
  private lateinit var paragraph: AccessibilityNodeInfo
  private lateinit var link: AccessibilityNodeInfo
  private lateinit var linkText: AccessibilityNodeInfo
  private lateinit var columnHeader: AccessibilityNodeInfo
  private lateinit var buffer: BrowseBuffer

  @Before
  fun setUp() {
    BrowseBuffers.clear()
    page = node(Rect(0, 200, 1080, 2300), "rootWebArea").apply { className = "android.webkit.WebView" }
    heading =
      node(Rect(100, 300, 900, 360), "heading").apply {
        text = "Developers"
        className = "android.widget.TextView"
        extras.putCharSequence("AccessibilityNodeInfo.roleDescription", "heading 2")
      }
    paragraph =
      node(Rect(100, 400, 900, 500), "staticText").apply {
        text = "Share code with other developers."
        className = "android.widget.TextView"
      }
    link =
      node(Rect(100, 600, 500, 650), "link").apply {
        contentDescription = "New releases room"
        isClickable = true
        isFocusable = true
        addAction(AccessibilityNodeInfo.ACTION_CLICK)
      }
    linkText =
      node(Rect(100, 600, 500, 650), "staticText").apply {
        text = "New releases room"
        className = "android.widget.TextView"
      }
    shadowOf(link).addChild(linkText)
    // Chromium marks table headers as Android headings too.
    columnHeader =
      node(Rect(100, 800, 900, 850), "columnHeader").apply {
        text = "Name"
        className = "android.widget.TextView"
        isHeading = true
      }
    for (child in listOf(heading, paragraph, link, columnHeader)) shadowOf(page).addChild(child)
    buffer = BrowseBuffers.build(AccessibilityNodeInfoCompat.wrap(page))
  }

  private fun node(bounds: Rect, chromeRole: String) =
    AccessibilityNodeInfo().apply {
      setSource(View(RuntimeEnvironment.getApplication()))
      packageName = "com.android.chrome"
      className = "android.view.View"
      setBoundsInScreen(bounds)
      isVisibleToUser = true
      extras.putCharSequence("AccessibilityNodeInfo.chromeRole", chromeRole)
      addAction(AccessibilityNodeInfo.AccessibilityAction(1024, null))
      addAction(AccessibilityNodeInfo.AccessibilityAction(2048, null))
    }

  private fun wrap(node: AccessibilityNodeInfo) = AccessibilityNodeInfoCompat.wrap(node)

  @Test
  fun itemsAreInPageOrderAndALinksTextIsPartOfTheLink() {
    assertEquals(
      listOf(wrap(heading), wrap(paragraph), wrap(link), wrap(columnHeader)),
      buffer.items.map { it.node },
    )
  }

  @Test
  fun headingMovesStopAtChromiumHeadingsByLevelAndNotAtTableHeaders() {
    val anyHeading = buffer.next(-1, forward = true) {
      BrowseBuffers.accepts(buffer, it, -1, NavigationTarget.TARGET_HEADING)
    }
    assertEquals(0, anyHeading)
    assertEquals(-1, buffer.next(0, forward = true) {
      BrowseBuffers.accepts(buffer, it, 0, NavigationTarget.TARGET_HEADING)
    })
    assertEquals(2, BrowseBuffers.headingLevel(wrap(heading)))
    assertTrue(BrowseBuffers.accepts(buffer, 0, -1, NavigationTarget.TARGET_HTML_ELEMENT_HEADING_2))
    assertFalse(BrowseBuffers.accepts(buffer, 0, -1, NavigationTarget.TARGET_HTML_ELEMENT_HEADING_1))
  }

  @Test
  fun linkMovesStopAtLinks() {
    assertEquals(2, buffer.next(-1, forward = true) {
      BrowseBuffers.accepts(buffer, it, -1, NavigationTarget.TARGET_LINK)
    })
  }

  @Test
  fun aTouchFindsTheItemUnderTheFingerOrTheNearestWithinTheDistance() {
    assertEquals(2, buffer.itemAt(300f, 625f, 0f, SCREEN_WIDTH, SCREEN_HEIGHT))
    // In the gap just below the link.
    assertEquals(2, buffer.itemAt(300f, 670f, 40f, SCREEN_WIDTH, SCREEN_HEIGHT))
    assertEquals(-1, buffer.itemAt(300f, 720f, 40f, SCREEN_WIDTH, SCREEN_HEIGHT))
  }

  @Test
  fun thePageItselfIsBeforeItsFirstItem() {
    val found = buffer.indexOf(wrap(page))
    assertEquals(0, found)
    assertFalse(buffer.isAtOrInside(wrap(page), found))
    assertEquals(2, buffer.indexOf(wrap(linkText)))
    assertTrue(buffer.isAtOrInside(wrap(linkText), 2))
  }

  @Test
  fun charactersAndWordsMoveThroughTheTextOfItemAfterItem() {
    BrowseTextCursor.reset()
    val headingItem = wrap(heading)
    assertEquals("e", BrowseTextCursor.move(buffer, headingItem, byCharacter = true, forward = true)!!.text)
    BrowseTextCursor.reset()
    val first = BrowseTextCursor.move(buffer, headingItem, byCharacter = false, forward = true)!!
    // "Developers" is the heading's only word: the next is the paragraph's first.
    assertEquals("Share", first.text)
    assertEquals(wrap(paragraph), first.item)
    val second = BrowseTextCursor.move(buffer, wrap(paragraph), byCharacter = false, forward = true)!!
    assertEquals("code", second.text)
    assertEquals(null, second.item)
    BrowseTextCursor.reset()
    val back = BrowseTextCursor.move(buffer, wrap(paragraph), byCharacter = true, forward = false)!!
    assertEquals("s", back.text)
    assertEquals(wrap(heading), back.item)
  }

  @Test
  fun wordsLeaveOutSpacesAndPunctuation() {
    assertEquals(listOf(0 until 5, 6 until 10), BrowseTextCursor.words("Share code."))
  }

  private companion object {
    const val SCREEN_WIDTH = 1080
    const val SCREEN_HEIGHT = 2400
  }
}
