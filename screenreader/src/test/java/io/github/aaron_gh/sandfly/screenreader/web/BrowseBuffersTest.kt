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

  private fun pageOf(vararg children: AccessibilityNodeInfo): BrowseBuffer {
    BrowseBuffers.clear()
    val root = node(Rect(0, 200, 1080, 2300), "rootWebArea").apply { className = "android.webkit.WebView" }
    for (child in children) shadowOf(root).addChild(child)
    return BrowseBuffers.build(AccessibilityNodeInfoCompat.wrap(root))
  }

  private fun text(value: String, role: String = "staticText", bounds: Rect = Rect(0, 300, 500, 340)) =
    node(bounds, role).apply {
      text = value
      className = "android.widget.TextView"
    }

  private fun block(role: String, vararg children: AccessibilityNodeInfo) =
    node(Rect(0, 300, 1000, 400), role).apply { for (child in children) shadowOf(this).addChild(child) }

  private fun stopIn(group: AccessibilityNodeInfo, label: String = "Add", role: String = "button") =
    BrowseItem(wrap(text(label, role)), Rect(), listOf(wrap(page), wrap(group)), true, label)

  private fun remember(items: List<BrowseItem>, index: Int) {
    BrowseBuffers.noteFocused(items[index].node, BrowseBuffer(wrap(page), items), index)
  }

  @Test
  fun aPrefixWithTheSameButtonInAnEarlierListHasNotReachedThePlace() {
    val first = stopIn(block("list"))
    val later = block("list")
    remember(listOf(first, stopIn(later)), 1)
    val part = BrowseBuffer(wrap(page), listOf(first), complete = false)

    assertEquals(BrowseBuffers.PLACE_NOT_READ_YET, BrowseBuffers.placeIn(part, settled = false))
    // The item in the original list moved farther away than the label in the first list.
    val more = listOf(first, stopIn(later, "Details"), stopIn(later, role = "link"), stopIn(later))
    assertEquals(3, BrowseBuffers.placeIn(BrowseBuffer(wrap(page), more, false), false))
    assertEquals(3, BrowseBuffers.placeIn(BrowseBuffer(wrap(page), more), true))
  }

  @Test
  fun theFocusedNodeWinsEvenIfAnotherCopyHasItsOldIndex() {
    val list = block("list")
    val original = stopIn(list)
    remember(listOf(original), 0)

    val partial = BrowseBuffer(wrap(page), listOf(stopIn(list), original), false)
    assertEquals(1, BrowseBuffers.placeIn(partial, false))
  }

  @Test
  fun whenTheListIsReplacedAFinishedReadCanStillFindTheItem() {
    val old = block("list")
    remember(listOf(stopIn(old, "Before"), stopIn(old)), 1)
    val replacement = block("list")
    val read = BrowseBuffer(wrap(page), listOf(stopIn(replacement), stopIn(replacement, "After")))

    assertEquals(0, BrowseBuffers.placeIn(read, settled = true))
  }

  @Test
  fun outsideListsAPartialReadStillUsesTheNearestMatchByTextAndRole() {
    val old = block("genericContainer")
    remember(listOf(stopIn(old, "Before"), stopIn(old)), 1)
    val group = block("genericContainer")
    val read = BrowseBuffer(wrap(page), listOf(stopIn(group), stopIn(group), stopIn(group, "Next")), false)

    assertEquals(1, BrowseBuffers.placeIn(read, settled = false))
  }

  @Test
  fun aButtonInANestedListIsNotAButtonOfItsParentList() {
    val outer = block("list")
    remember(listOf(stopIn(outer)), 0)
    val path = listOf(wrap(page), wrap(outer), wrap(block("listItem")), wrap(block("list")))
    val nested = BrowseItem(wrap(text("Add", "button")), Rect(), path, true, "Add")
    val partial = BrowseBuffer(wrap(page), listOf(nested), complete = false)

    assertEquals(BrowseBuffers.PLACE_NOT_READ_YET, BrowseBuffers.placeIn(partial, false))
    // Completion still permits the old fallback if the only copy left is elsewhere.
    assertEquals(0, BrowseBuffers.placeIn(partial, true))
    val more = BrowseBuffer(wrap(page), listOf(nested, stopIn(outer)), complete = false)
    assertEquals(1, BrowseBuffers.placeIn(more, false))
  }

  @Test
  fun anotherPageCannotResumeThePlaceOfAList() {
    val group = block("list")
    remember(listOf(stopIn(group)), 0)
    val different = BrowseBuffer(wrap(block("webArea")), listOf(stopIn(group)), false)
    assertEquals(-1, BrowseBuffers.placeIn(different, false))
  }

  @Test
  fun aParagraphOfTextRunsIsOneItemWithTheirText() {
    val paragraph = block("paragraph", text("Plain "), text("bold", "strong"), text(" text"))
    val page = pageOf(paragraph)
    assertEquals(listOf(wrap(paragraph)), page.items.map { it.node })
    assertEquals("Plain bold text", page.items[0].text)
  }

  @Test
  fun aBlockWithAHeadingIsNotOneLine() {
    val heading = text("Post 1", "heading")
    val body = text("Body", "paragraph")
    val article = block("article", heading, body)
    val page = pageOf(article)
    assertEquals(listOf(wrap(heading), wrap(body)), page.items.map { it.node })
  }

  @Test
  fun bulletsAreNoStopsButNumbersAre() {
    val page = pageOf(text("•", "listMarker"), text("One"), text("3.", "listMarker"), text("Three"))
    assertEquals(listOf("One", "3.", "Three"), page.items.map { it.text })
  }

  @Test
  fun anEditableRegionIsOneItem() {
    val editor =
      block("textField", text("Editable"), text(" text")).apply {
        isEditable = true
        isFocusable = true
      }
    val page = pageOf(editor)
    assertEquals(listOf(wrap(editor)), page.items.map { it.node })
  }

  @Test
  fun movesAndTouchesStayInAShownDialog() {
    val before = text("Behind the dialog", bounds = Rect(0, 300, 1000, 340))
    val title = text("Dialog title", "heading", Rect(100, 800, 900, 850))
    val close =
      node(Rect(100, 900, 400, 950), "button").apply {
        text = "Close"
        isClickable = true
        isFocusable = true
      }
    val dialog = block("dialog", title, close)
    val page = pageOf(before, dialog)
    assertEquals(1..2, page.scope)
    assertEquals(-1, page.next(2, forward = true) { true })
    assertEquals(2, page.next(1, forward = true) { true })
    assertEquals(-1, page.next(1, forward = false) { true })
    assertEquals(-1, page.itemAt(500f, 320f, 0f, SCREEN_WIDTH, SCREEN_HEIGHT))
  }

  @Test
  fun listsHoldThePagesHeadingsAndNamedLandmarks() {
    val headings = BrowseBuffers.listOf(buffer, NavigationTarget.TARGET_HEADING)
    assertEquals(listOf("Developers"), headings.map { it.text })
    assertEquals(wrap(heading), headings[0].item)

    val inside = text("Home", "link").apply { isFocusable = true; isClickable = true }
    val nav =
      block("navigation", inside).apply {
        contentDescription = "Primary"
        wrap(this).roleDescription = "navigation"
      }
    val page = pageOf(nav)
    val landmarks = BrowseBuffers.listOf(page, NavigationTarget.TARGET_HTML_ELEMENT_ARIA_LANDMARK)
    assertEquals(listOf("Primary, navigation"), landmarks.map { it.text })
    assertEquals(wrap(inside), landmarks[0].item)
  }

  private fun cell(value: String, role: String = "cell") = block(role, text(value))

  @Test
  fun tableMovesGoByRowAndColumn() {
    val table =
      block(
        "table",
        block("row", cell("Name", "columnHeader"), cell("Score", "columnHeader")),
        block("row", cell("Ann", "rowHeader"), cell("9")),
        block("row", cell("Bob", "rowHeader"), cell("7")),
      )
    val page = pageOf(text("Before"), table)
    assertEquals(listOf("Before", "Name", "Score", "Ann", "9", "Bob", "7"), page.items.map { it.text })
    // From Score, down a row is 9, then 7, then the table's edge.
    assertEquals(4, BrowseBuffers.tableMove(page, 2, byRow = true, forward = true))
    assertEquals(6, BrowseBuffers.tableMove(page, 4, byRow = true, forward = true))
    assertEquals(-1, BrowseBuffers.tableMove(page, 6, byRow = true, forward = true))
    assertEquals(3, BrowseBuffers.tableMove(page, 4, byRow = false, forward = false))
    assertEquals(-1, BrowseBuffers.tableMove(page, 3, byRow = false, forward = false))
    assertEquals(BrowseBuffers.NOT_IN_TABLE, BrowseBuffers.tableMove(page, 0, byRow = true, forward = true))
  }

  @Test
  fun tableEdgesAreTheRowsColumnsAndTablesFirstAndLastCells() {
    val table =
      block(
        "table",
        block("row", cell("Name", "columnHeader"), cell("Score", "columnHeader")),
        block("row", cell("Ann", "rowHeader"), cell("9")),
        block("row", cell("Bob", "rowHeader"), cell("7")),
      )
    val page = pageOf(table)
    // Items: Name 0, Score 1, Ann 2, 9 3, Bob 4, 7 5.
    assertEquals(3, BrowseBuffers.tableEdge(page, 2, BrowseBuffers.EDGE_OF_ROW, forward = true))
    assertEquals(-1, BrowseBuffers.tableEdge(page, 3, BrowseBuffers.EDGE_OF_ROW, forward = true))
    assertEquals(4, BrowseBuffers.tableEdge(page, 0, BrowseBuffers.EDGE_OF_COLUMN, forward = true))
    assertEquals(1, BrowseBuffers.tableEdge(page, 5, BrowseBuffers.EDGE_OF_COLUMN, forward = false))
    assertEquals(5, BrowseBuffers.tableEdge(page, 0, BrowseBuffers.EDGE_OF_TABLE, forward = true))
    assertEquals(0, BrowseBuffers.tableEdge(page, 5, BrowseBuffers.EDGE_OF_TABLE, forward = false))
  }

  private fun linkTo(name: String, url: String) =
    node(Rect(0, 300, 200, 340), "link").apply {
      contentDescription = name
      isFocusable = true
      isClickable = true
      extras.putCharSequence("AccessibilityNodeInfo.targetUrl", url)
    }

  @Test
  fun linksActivatedAreVisited() {
    val first = linkTo("First", "https://example.com/1")
    val second = linkTo("Second", "https://example.com/2")
    val page = pageOf(first, second)
    BrowseBuffers.noteActivated(wrap(second))
    val visited = page.next(-1, forward = true) {
      BrowseBuffers.accepts(page, it, -1, NavigationTarget.TARGET_HTML_ELEMENT_VISITED_LINK)
    }
    val unvisited = page.next(-1, forward = true) {
      BrowseBuffers.accepts(page, it, -1, NavigationTarget.TARGET_HTML_ELEMENT_UNVISITED_LINK)
    }
    assertEquals(1, visited)
    assertEquals(0, unvisited)
  }

  @Test
  fun aHeadingInsideALinkIsPartOfTheLinkAndMakesItAHeadingStop() {
    val heading =
      text("Result title", "heading").apply {
        isClickable = true
        wrap(this).roleDescription = "heading 3"
      }
    val link =
      node(Rect(0, 300, 1000, 400), "link").apply {
        isFocusable = true
        isClickable = true
        shadowOf(this).addChild(heading)
        shadowOf(this).addChild(text("example.com").apply { isClickable = true })
      }
    val page = pageOf(link)
    assertEquals(listOf(wrap(link)), page.items.map { it.node })
    assertTrue(BrowseBuffers.accepts(page, 0, -1, NavigationTarget.TARGET_HEADING))
    assertTrue(BrowseBuffers.accepts(page, 0, -1, NavigationTarget.TARGET_HTML_ELEMENT_HEADING_3))
  }

  @Test
  fun aLinksImageIsNoSecondStopForLinks() {
    val image = node(Rect(0, 300, 100, 340), "image").apply { contentDescription = "Logo" }
    val link =
      node(Rect(0, 300, 100, 340), "link").apply {
        contentDescription = "Logo"
        isFocusable = true
        isClickable = true
        shadowOf(this).addChild(image)
      }
    val page = pageOf(link)
    assertEquals(1, BrowseBuffers.listOf(page, NavigationTarget.TARGET_LINK).size)
  }

  private companion object {
    const val SCREEN_WIDTH = 1080
    const val SCREEN_HEIGHT = 2400
  }
}
