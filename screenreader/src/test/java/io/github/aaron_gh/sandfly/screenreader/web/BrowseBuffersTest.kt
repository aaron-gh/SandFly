/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.screenreader.web

import android.graphics.Rect
import android.view.View
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.NavigationTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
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
    assertEquals("D", BrowseTextCursor.move(buffer, headingItem, byCharacter = true, forward = true)!!.text)
    BrowseTextCursor.reset()
    // The first move forward in an item reads its first word.
    val own = BrowseTextCursor.move(buffer, headingItem, byCharacter = false, forward = true)!!
    assertEquals("Developers", own.text)
    assertEquals(null, own.item)
    // "Developers" is the heading's only word: the next is the paragraph's first.
    val first = BrowseTextCursor.move(buffer, headingItem, byCharacter = false, forward = true)!!
    assertEquals("Share", first.text)
    assertEquals(wrap(paragraph), first.item)
    val second = BrowseTextCursor.move(buffer, wrap(paragraph), byCharacter = false, forward = true)!!
    assertEquals("code", second.text)
    assertEquals(null, second.item)
    // A move back reads the word just read again, as in a text field.
    val again = BrowseTextCursor.move(buffer, wrap(paragraph), byCharacter = false, forward = false)!!
    assertEquals("code", again.text)
    assertEquals(null, again.item)
    assertEquals("Share", BrowseTextCursor.move(buffer, wrap(paragraph), byCharacter = false, forward = false)!!.text)
    val back = BrowseTextCursor.move(buffer, wrap(paragraph), byCharacter = false, forward = false)!!
    assertEquals("Developers", back.text)
    assertEquals(wrap(heading), back.item)
    BrowseTextCursor.reset()
    // The first move back in an item reads its last character or word.
    val last = BrowseTextCursor.move(buffer, wrap(paragraph), byCharacter = true, forward = false)!!
    assertEquals(".", last.text)
    assertEquals(null, last.item)
    BrowseTextCursor.reset()
    // The full stop is a word of its own, as in Chrome's own moves by word.
    assertEquals(".", BrowseTextCursor.move(buffer, wrap(paragraph), byCharacter = false, forward = false)!!.text)
    assertEquals("developers", BrowseTextCursor.move(buffer, wrap(paragraph), byCharacter = false, forward = false)!!.text)
    BrowseTextCursor.reset()
    val previous = BrowseTextCursor.move(buffer, headingItem, byCharacter = true, forward = false)!!
    assertEquals("s", previous.text)
    assertEquals(null, previous.item)
  }

  @Test
  fun wordsKeepPunctuationAndLeaveOutSpaces() {
    assertEquals(listOf(0 until 5, 5 until 6, 7 until 11, 11 until 12), BrowseTextCursor.words("Share, code."))
    // A no-break space and a soft hyphen on their own are not words.
    assertEquals(listOf(0 until 1, 2 until 3), BrowseTextCursor.words("a\u00A0b"))
    assertEquals(emptyList<IntRange>(), BrowseTextCursor.words(" \u00AD "))
  }

  @Test
  fun wordsThatEndInAMarkAreWords() {
    // GH590: an anusvara, a vowel sign and a virama end these Malayalam words.
    assertEquals(
      listOf(0 until 6, 7 until 15, 16 until 20),
      BrowseTextCursor.words("മലയാളം പറയുന്നു കാര്"),
    )
    assertEquals(
      listOf(0 until 6, 7 until 13),
      BrowseTextCursor.words("नमस्ते दुनिया"),
    )
  }

  // The target was in the first row. Its slot now belongs to another button with
  // the same name. The old row, if still in this list, is now the second one.
  private fun movedButton(
    listRole: String = "list",
    live: Boolean = true,
    movedOut: Boolean = false,
    label: String = "Details",
    role: String = "button",
    oldIndex: Int = 0,
    rowRole: String = "listItem",
  ): Pair<AccessibilityNodeInfoCompat?, AccessibilityNodeInfoCompat> {
    val replacement = text(label, role)
    val moved = block(rowRole, replacement)
    shadowOf(moved).setRefreshReturnValue(live)
    val other = text("Details", "button")
    val first = block("listItem", other)
    val list = if (movedOut) block(listRole, first) else block(listRole, first, moved)
    val page = block("rootWebArea", list)
    if (movedOut) shadowOf(page).addChild(block("list", moved))
    val original = wrap(text("Details", "button"))
    fun entry(button: AccessibilityNodeInfoCompat, row: AccessibilityNodeInfo, i: Int) =
      BrowseItem(
        button,
        Rect(),
        listOf(wrap(page), wrap(list), wrap(row)),
        true,
        "Details",
        path = intArrayOf(0, i, 0),
      )
    val items = listOf(entry(original, moved, oldIndex), entry(wrap(other), first, 1))
    return BrowseBuffers.findAgain(BrowseBuffer(wrap(page), items), 0) to wrap(replacement)
  }

  @Test
  fun aRedrawnButtonInTheSameRowCanBeFoundAfterAnInsertion() {
    val (found, expected) = movedButton()
    assertEquals(expected, found)
  }

  @Test
  fun aRedrawnButtonCanMoveUpFromBeyondTheNewEndOfItsList() {
    val (found, expected) = movedButton(oldIndex = 3)
    assertEquals(expected, found)
  }

  @Test
  fun aRowThatIsGoneOrInAnotherListCannotSupplyTheButton() {
    assertTrue(movedButton(live = false).first == null)
    assertTrue(movedButton(movedOut = true).first == null)
  }

  @Test
  fun theButtonInTheMovedRowStillNeedsItsOriginalNameAndRole() {
    assertTrue(movedButton(label = "Close").first == null)
    assertTrue(movedButton(role = "link").first == null)
  }

  @Test
  fun aNonListDoesNotLookUpTheChildByItsFormerRow() {
    assertTrue(movedButton(listRole = "group").first == null)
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

  @Test
  fun aParagraphOfTextRunsIsOneItemWithTheirText() {
    val paragraph = block("paragraph", text("Plain "), text("bold", "strong"), text(" text"))
    val page = pageOf(paragraph)
    assertEquals(listOf(wrap(paragraph)), page.items.map { it.node })
    assertEquals("Plain bold text", page.items[0].text)
  }

  @Test
  fun runsOnLinesOfTheirOwnAreItemsOfTheirOwn() {
    // The lines of an email and a contact's name and status, in blocks of their own with no space
    // between their texts.
    val email =
      block(
        "genericContainer",
        text("Thank you ", bounds = Rect(0, 300, 600, 340)),
        text("very much", "strong", Rect(600, 300, 1000, 340)),
        text("The problem is solved", bounds = Rect(0, 340, 1000, 380)),
        linkTo("Reply", "https://example.com/reply"),
      )
    assertEquals(
      listOf("Thank you very much", "The problem is solved", "Reply"),
      pageOf(email).items.map { it.text },
    )
    val contact =
      block(
        "paragraph",
        text("John Doe", bounds = Rect(0, 300, 500, 340)),
        text("Available", bounds = Rect(0, 340, 500, 380)),
      )
    assertEquals(listOf("John Doe", "Available"), pageOf(contact).items.map { it.text })
  }

  @Test
  fun runsSideBySideWithAGapAreItemsOfTheirOwn() {
    // Two stat cards in a row: the second card's label is beside the first card's number.
    val cards =
      block(
        "genericContainer",
        text("Category A", bounds = Rect(0, 300, 400, 340)),
        text("1", bounds = Rect(0, 340, 100, 380)),
        text("Category B", bounds = Rect(540, 300, 940, 340)),
        text("16", bounds = Rect(540, 340, 640, 380)),
      )
    assertEquals(listOf("Category A", "1", "Category B", "16"), pageOf(cards).items.map { it.text })
    // A flex row with a name at one end and a status at the other.
    val row =
      block("paragraph", text("Item Name", bounds = Rect(0, 300, 300, 340)), text("Available", bounds = Rect(800, 300, 1000, 340)))
    assertEquals(listOf("Item Name", "Available"), pageOf(row).items.map { it.text })
    // Right to left: the next run is to the left of the one before.
    val rtl =
      block("paragraph", text("مشکل", bounds = Rect(700, 300, 1000, 340)), text("حل شد", bounds = Rect(0, 300, 300, 340)))
    assertEquals(listOf("مشکل", "حل شد"), pageOf(rtl).items.map { it.text })
  }

  @Test
  fun runsOfOneLineAndTextThatWrapsStayOneItem() {
    val sameLine =
      block("paragraph", text("foo", bounds = Rect(0, 300, 100, 340)), text("bar", "strong", Rect(100, 300, 200, 340)))
    assertEquals(listOf("foobar"), pageOf(sameLine).items.map { it.text })
    // Bold words that wrap onto the next line, after a space.
    val wrapped =
      block(
        "paragraph",
        text("A long line of ", bounds = Rect(0, 300, 1000, 340)),
        text("bold", "strong", Rect(0, 340, 100, 380)),
        text(" text", bounds = Rect(100, 340, 300, 380)),
      )
    assertEquals(listOf("A long line of bold text"), pageOf(wrapped).items.map { it.text })
    // Chinese wraps anywhere, with no space.
    val chinese =
      block("paragraph", text("中文文本", bounds = Rect(0, 300, 1000, 340)), text("粗体", "strong", Rect(0, 340, 100, 380)))
    assertEquals(listOf("中文文本粗体"), pageOf(chinese).items.map { it.text })
  }

  @Test
  fun aHeadingWithRunsOnLinesOfTheirOwnIsOneItemWithASpaceBetweenThem() {
    val heading =
      block("heading", text("Title", bounds = Rect(0, 300, 500, 340)), text("Subtitle", bounds = Rect(0, 340, 500, 380)))
    val page = pageOf(heading)
    assertEquals(listOf(wrap(heading)), page.items.map { it.node })
    assertEquals("Title Subtitle", page.items[0].text)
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
  fun emptyParagraphsInsideWhatThePageListensToClicksOnAreNoItems() {
    // Gecko marks everything inside an element with a click listener clickable. A heading inside a
    // paragraph leaves empty paragraphs around it.
    fun clickable(node: AccessibilityNodeInfo) = node.apply { isClickable = true }
    val unlabelledButton = clickable(node(Rect(0, 500, 100, 540), "button"))
    val page =
      pageOf(
        clickable(block("paragraph", clickable(node(Rect(0, 300, 0, 300), "strong")))),
        clickable(text("Free or paid:", "heading")),
        clickable(node(Rect(0, 400, 1000, 400), "paragraph")),
        clickable(text("Free")),
        unlabelledButton,
      )
    assertEquals(listOf("Free or paid:", "Free", ""), page.items.map { it.text })
    assertEquals(wrap(unlabelledButton), page.items.last().node)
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

  @Test
  fun aPlaceInAReadInPartIsNotAnEarlierCopyOfItsItem() {
    BrowseBuffers.clear()
    val root = wrap(node(Rect(0, 200, 1080, 2300), "rootWebArea"))
    fun item(text: String): BrowseItem {
      val button = wrap(node(Rect(0, 300, 500, 340), "button").apply { this.text = text })
      return BrowseItem(button, Rect(), listOf(root), true, text)
    }
    fun read(vararg texts: String) = BrowseBuffer(root, texts.map(::item), complete = false)
    val whole = BrowseBuffer(root, listOf("Menu", "Burger", "Fries", "Drinks", "Burger").map(::item))
    BrowseBuffers.noteFocused(whole.items[4].node, whole, 4)

    // The page drew its items again: a new read reaches the featured Burger first.
    assertEquals(BrowseBuffers.PLACE_NOT_READ_YET, BrowseBuffers.placeIn(read("Menu", "Burger", "Fries"), false))
    assertEquals(
      BrowseBuffers.PLACE_NOT_READ_YET,
      BrowseBuffers.placeIn(read("Menu", "Burger", "Fries", "Drinks"), false),
    )
    assertEquals(4, BrowseBuffers.placeIn(read("Menu", "Burger", "Fries", "Drinks", "Burger"), false))
    // Read to its end, the page has only the earlier one.
    assertEquals(1, BrowseBuffers.placeIn(read("Menu", "Burger", "Fries"), true))
    // The page dropped an item before the place: found once no item to come can be nearer.
    assertEquals(
      BrowseBuffers.PLACE_NOT_READ_YET,
      BrowseBuffers.placeIn(read("Burger", "Fries", "Drinks", "Burger"), false),
    )
    assertEquals(3, BrowseBuffers.placeIn(read("Burger", "Fries", "Drinks", "Burger", "Salad"), false))
  }

  // Robolectric implements getChild(index) only. Asking for a batch returns the same child.
  @org.robolectric.annotation.Implements(AccessibilityNodeInfo::class)
  class ListChildren : org.robolectric.shadows.ShadowAccessibilityNodeInfo() {
    @org.robolectric.annotation.Implementation(minSdk = 33)
    protected fun getChild(index: Int, flags: Int): AccessibilityNodeInfo? = getChild(index)
  }

  private fun row(name: String) = block("listItem", text(name, "button"))

  private fun menu(vararg rows: AccessibilityNodeInfo): BrowseBuffer =
    pageOf(text("Before"), block("list", *rows), text("After"))

  @Test
  @Config(sdk = [32, 34], shadows = [ListChildren::class])
  fun aPartReadUsesThePageBuilderAndKeepsTheRestOfThePage() {
    val page = menu(row("Tea"), row("Water"), row("Coffee"))
    val read = BrowseBuffers.partForMove(page, 2, 1, page.items[2].node)!!
    val fresh = read.read(page.root)!!
    assertEquals(listOf("Tea", "Water", "Coffee"), fresh.map { it.text })
    assertEquals(page.items[1].path.toList(), fresh.first().path.toList())
    assertEquals(page.items[2].ancestors, fresh[1].ancestors)
    val result = read.replace(fresh)!!
    assertEquals(page.items.map { it.text }, result.items.map { it.text })
    assertTrue(result.items.first() === page.items.first())
    assertTrue(result.items.last() === page.items.last())
    assertTrue(result.items[1] === fresh.first())
    assertTrue(result.complete)
  }

  @Test
  fun aNewNodeAtThePivotDoesNotMatchByItsNameEvenInTheSamePlace() {
    val page = menu(row("Add"), row("Add"), row("Add"))
    val read = BrowseBuffers.partForMove(page, 2, 3, page.items[2].node)!!
    val fresh = page.items.subList(1, 4)
    assertTrue(read.replace(listOf(fresh[0], fresh[2])) == null)
    assertTrue(read.replace(listOf(fresh[0], fresh[1])) == null)
    assertTrue(read.replace(fresh) != null)
  }

  @Test
  fun aFocusRecoveredByPlaceDoesNotStartAReadOfTheOldList() {
    val page = menu(row("Tea"), row("Water"), row("Coffee"))
    val other = menu(row("Tea"), row("Water"), row("More")).items[2].node
    assertTrue(BrowseBuffers.partForMove(page, 2, 3, other) == null)
    val part = BrowseBuffer(page.root, page.items, complete = false)
    assertTrue(BrowseBuffers.partForMove(part, 2, 1, other) == null)
  }

  @Test
  fun onlyTheButtonActuallyFocusedAsAReplacementCanAnchorTheFreshList() {
    val page = menu(row("Tea"), row("Water"), row("Coffee"))
    val part = page.items.subList(1, 4)
    val tea = page.items[1]
    val replacement = wrap(text("Tea", "button"))
    val fresh = BrowseItem(replacement, Rect(), tea.ancestors, true, tea.text)
    val other = wrap(text("Tea", "button"))
    BrowseBuffers.noteFocused(replacement, page, 1)
    val read = checkNotNull(BrowseBuffers.partForMove(page, 1, 2, replacement))
    assertTrue(BrowseBuffers.partForMove(page, 1, 2, other) == null)
    assertTrue(read.replace(part) == null)
    val result = checkNotNull(read.replace(listOf(fresh) + part.drop(1)))
    assertEquals(1, result.itemIndex(replacement))
    assertEquals(-1, result.itemIndex(tea.node))
  }

  @Test
  fun aDifferentLabelRoleOrKnownStopCannotBeTreatedAsAReplacement() {
    val page = menu(row("Tea"), row("Water"), row("Tea"))
    for (node in listOf(wrap(text("Coffee", "button")), wrap(text("Tea", "link")), page.items[3].node)) {
      BrowseBuffers.noteFocused(node, page, 1)
      assertTrue(BrowseBuffers.partForMove(page, 1, 2, node) == null)
    }
  }

  @Test
  fun aReplacementDoesNotStartAReadOfTheBeginningOrOfAnotherList() {
    val tabs = pageWithTabs()
    val pivot = wrap(text("Pivot", "button"))
    BrowseBuffers.noteFocused(pivot, tabs, 2)
    assertTrue(BrowseBuffers.partForMove(tabs, 2, 1, pivot) == null)
    val page = pageOf(block("list", row("Tea")), block("list", row("Coffee")))
    val tea = wrap(text("Tea", "button"))
    BrowseBuffers.noteFocused(tea, page, 0)
    assertTrue(BrowseBuffers.partForMove(page, 0, 1, tea) == null)
  }

  @Test
  fun readingPastTheOldIndexIsNotEnoughAfterRowsMoved() {
    val page = menu(row("Tea"), row("Water"), row("Coffee"))
    val read = checkNotNull(BrowseBuffers.partForMove(page, 2, 1, page.items[2].node))
    val shifted = listOf(page.items.first()) + page.items.take(2)
    assertTrue(read.start(page.root, shifted))
    assertFalse(read.start(page.root, shifted))
  }

  @Test
  fun aFocusThatChangedTextDuringTheReadCannotSupplyTheMove() {
    val page = menu(row("Tea"), row("Water"), row("Coffee"))
    val item = page.items[2]
    val read = BrowseBuffers.partForMove(page, 2, 3, item.node)!!
    val changed = BrowseItem(item.node, Rect(), item.ancestors, true, "Juice")
    assertTrue(read.replace(listOf(page.items[1], changed, page.items[3])) == null)
  }

  @Test
  fun doNotReadAcrossListsOrForAnOutsideItemOrADialog() {
    val page = pageOf(block("list", row("A"), row("B")), block("list", row("C")))
    assertTrue(BrowseBuffers.partForMove(page, 1, 2, page.items[1].node) == null)
    assertTrue(BrowseBuffers.partForMove(page, -1, 0, page.root) == null)
    assertTrue(BrowseBuffers.partForMove(page, 1, 3, page.items[1].node) == null)
    assertTrue(BrowseBuffers.partForMove(buffer, 1, 2, buffer.items[1].node) == null)
    val modal = pageOf(text("Outside"), block("dialog", block("list", row("B"), row("C"))))
    assertTrue(BrowseBuffers.partForMove(modal, 1, 2, modal.items[1].node) == null)
  }

  @Test
  fun aListThatMovedOrBecameAnotherListCannotSupplyTheMove() {
    val page = menu(row("A"), row("B"))
    val read = BrowseBuffers.partForMove(page, 1, 2, page.items[1].node)!!
    val other = menu(row("A"), row("B"))
    assertTrue(read.read(other.root) == null)
  }

  @Test
  fun aLargeListWaitsForThePageRead() {
    val page = menu(*Array(49) { row("Row $it") })
    assertTrue(BrowseBuffers.partForMove(page, 2, 1, page.items[2].node) == null)
  }

  @Test
  @Config(shadows = [ListChildren::class])
  fun aListWithTooManyDescendantsCannotBeUsedInPart() {
    val page = menu(*Array(16) { i -> block("listItem", *Array(20) { text("$i $it", "button") }) })
    val read = BrowseBuffers.partForMove(page, 2, 1, page.items[2].node)!!
    assertTrue(read.read(page.root) == null)
  }

  private fun deliver(read: BrowseBuffers.PartRead, items: List<BrowseItem>) {
    val result = read.replace(items) ?: return
    BrowseBuffers.onPartRead(read, result, items.size)
  }

  private fun waitForList(page: BrowseBuffer, onMove: () -> Unit): BrowseBuffers.PartRead {
    val pivot = page.items[1].node
    BrowseBuffers.noteFocused(pivot, page, 1)
    BrowseBuffers.afterWholeRead(page.root.windowId) { last ->
      assertFalse(last)
      onMove()
    }
    BrowseBuffers.readForMove(page, 1, 2, pivot)
    return checkNotNull(BrowseBuffers.waitingPart)
  }

  @Test
  @Config(shadows = [ListChildren::class])
  fun aPartReadReleasesTheMoveOnlyOnce() {
    val page = menu(row("Tea"), row("Water"))
    var calls = 0
    val read = waitForList(page) { calls++ }
    val fresh = read.read(page.root)!!
    deliver(read, fresh)
    deliver(read, fresh)
    assertEquals(1, calls)
    assertFalse(BrowseBuffers.hasPendingMoves())
    assertTrue(BrowseBuffers.bufferOfPlace(page.root.windowId)!!.items[2] === fresh[1])
  }

  @Test
  @Config(shadows = [ListChildren::class])
  fun aDiscardedMoveCannotSupplyALaterMoveOnTheSamePage() {
    val page = menu(row("Tea"), row("Water"))
    var calls = 0
    val old = waitForList(page) { calls++ }
    BrowseBuffers.dropPendingMove()
    val next = waitForList(page) { calls++ }
    deliver(old, old.read(page.root)!!)
    assertEquals(0, calls)
    assertTrue(BrowseBuffers.hasPendingMoves())
    deliver(next, next.read(page.root)!!)
    assertEquals(1, calls)
  }

  @Test
  @Config(shadows = [ListChildren::class])
  fun aTouchElsewhereDropsThePartReadAndItsMove() {
    val page = menu(row("Tea"), row("Water"))
    val old = waitForList(page) { error("A touch dropped this move") }
    BrowseBuffers.onFocusSet(page.items[3].node, byTouch = true)
    deliver(old, old.read(page.root)!!)
    assertFalse(BrowseBuffers.hasPendingMoves())
    assertEquals(page.items[3].node, BrowseBuffers.focusedItem)
    assertTrue(page === BrowseBuffers.bufferOfPlace(page.root.windowId))
  }

  @Test
  fun aListMissingTheFocusLeavesTheMoveWaitingForTheWholePage() {
    val page = menu(row("Tea"), row("Water"))
    val read = waitForList(page) { error("The move should still be waiting") }
    deliver(read, listOf(page.items[2]))
    assertTrue(BrowseBuffers.hasPendingMoves())
    assertTrue(page === BrowseBuffers.bufferOfPlace(page.root.windowId))
  }

  @Test
  fun aListCanBeReadOnceOnlyBeforeThePageReachesTheMove() {
    val page = menu(row("Tea"), row("Water"))
    val first = BrowseBuffers.partForMove(page, 1, 2, page.items[1].node)!!
    assertFalse(first.start(buffer.root, emptyList()))
    assertTrue(first.start(page.root, page.items.take(1)))
    assertFalse(first.start(page.root, page.items.take(1)))
    val other = BrowseBuffers.partForMove(page, 1, 2, page.items[1].node)!!
    assertFalse(other.start(page.root, page.items.take(2)))
  }

  @Test
  fun aNewBufferSupersedesAnOlderPartReadEvenInTheSameWindow() {
    val page = menu(row("Tea"), row("Water"))
    val read = waitForList(page) { error("The page has changed") }
    val newer = BrowseBuffers.build(page.root)
    deliver(read, page.items.subList(1, 3))
    assertTrue(newer === BrowseBuffers.bufferOfPlace(page.root.windowId))
    assertTrue(BrowseBuffers.hasPendingMoves())
  }

  @Test
  fun aPartReadLeavesAPartialPagePartial() {
    val page = menu(row("Tea"), row("Water"))
    val part = BrowseBuffer(page.root, page.items.take(3), complete = false)
    val read = BrowseBuffers.partForMove(part, 1, 2, page.items[1].node)!!
    val result = read.replace(page.items.subList(1, 3))!!
    assertFalse(result.complete)
    assertEquals(listOf("Before", "Tea", "Water"), result.items.map { it.text })
  }

  private fun pageWithTabs(): BrowseBuffer {
    val page =
      pageOf(
        block("group", text("A", "button"), block("tabList", text("Tab", "tab"))),
        text("Pivot", "button"),
        text("After", "button"),
        text("Last", "button"),
      )
    assertEquals(listOf("A", "Tab", "Pivot", "After", "Last"), page.items.map { it.text })
    return BrowseBuffer(page.root, page.items, complete = false)
  }

  @Test
  @Config(shadows = [ListChildren::class])
  fun onlyAnotherCopyOfTheSameMissingItemNeedsTheStartReadAgain() {
    val part = pageWithTabs()
    val pivot = part.items[2].node
    val read = BrowseBuffers.partForMove(part, 2, 1, pivot)!!
    assertFalse(read.start(part.root, emptyList()))
    val other = BrowseBuffers.build(part.root)
    assertFalse(read.start(part.root, other.items))
    assertTrue(read.start(part.root, ArrayList(part.items)))
    assertFalse(read.start(part.root, part.items))
    val fresh = read.read(part.root)!!
    assertEquals(listOf("A", "Tab", "Pivot", "After"), fresh.map { it.text })
    val updated = read.replace(fresh.filter { it.text != "Tab" })!!
    assertEquals(listOf("A", "Pivot", "After"), updated.items.map { it.text })
    assertTrue(updated.items.last() === fresh.last())
    assertEquals(1, updated.itemIndex(pivot))
    assertFalse(updated.complete)
  }

  @Test
  fun theStartIsNotReadForAWholePageAForwardMoveOrADifferentPivot() {
    val part = pageWithTabs()
    val pivot = part.items[2].node
    val all = BrowseBuffer(part.root, part.items)
    assertTrue(BrowseBuffers.partForMove(all, 2, 1, pivot) == null)
    assertTrue(BrowseBuffers.partForMove(part, 2, 3, pivot) == null)
    assertTrue(BrowseBuffers.partForMove(part, 2, 1, part.root) == null)
  }

  @Test
  fun aMovedPivotCannotBringBackTheOldSuffix() {
    val part = pageWithTabs()
    val item = part.items[2]
    val read = BrowseBuffers.partForMove(part, 2, 1, item.node)!!
    val moved =
      BrowseItem(item.node, Rect(), item.ancestors, true, item.text, path = intArrayOf(21))
    val newStart = read.replace(listOf(part.items.first(), moved))!!
    assertEquals(2, newStart.size)
    assertFalse(newStart.complete)
    assertEquals(-1, newStart.itemIndex(part.items.last().node))
    assertTrue(read.replace(listOf(item)) == null)
    assertTrue(read.replace(part.items.take(2)) == null)
    assertTrue(read.replace(listOf(part.items.first(), item, moved, part.items.last())) == null)
  }

  @Test
  fun ignoreTheResultIfAnotherNodeNowHasFocus() {
    val page = menu(row("Tea"), row("Water"))
    val read = waitForList(page) { error("Another window has focus") }
    BrowseBuffers.noteFocused(buffer.root)
    deliver(read, page.items.subList(1, 3))
    assertTrue(page === BrowseBuffers.bufferOfPlace(page.root.windowId))
    assertTrue(BrowseBuffers.hasPendingMoves())
  }

  @Test
  fun doNotJoinItemsFromDifferentLists() {
    val page = pageOf(block("list", row("A"), row("B")), block("list", row("C")))
    val read = BrowseBuffers.partForMove(page, 0, 1, page.items.first().node)!!
    assertTrue(read.replace(page.items) == null)
    val change = read.replace(page.items.take(2))!!
    assertEquals(3, change.size)
    assertTrue(change.items[2] === page.items[2])
    assertTrue(read.replace(listOf(page.items.first())) == null)
  }

  @Test
  fun aListReadIsNotRequestedForAnotherFocusOrWithoutAWaitingMove() {
    val page = menu(row("Tea"), row("Water"))
    val first = page.items[1].node
    BrowseBuffers.noteFocused(first, page, 1)
    BrowseBuffers.readForMove(page, 1, 2, first)
    assertTrue(BrowseBuffers.waitingPart == null)
    BrowseBuffers.afterWholeRead(page.root.windowId) { error("Still waiting") }
    BrowseBuffers.readForMove(page, 2, 1, page.items[2].node)
    assertTrue(BrowseBuffers.waitingPart == null)
    BrowseBuffers.readForMove(page, 1, 2, first)
    assertTrue(BrowseBuffers.waitingPart != null)
    BrowseBuffers.dropPendingMove()
    assertTrue(BrowseBuffers.waitingPart == null)
  }

  @Test
  fun geckoKeepsItsOwnPageRead() {
    val page = menu(row("Tea"), row("Water"))
    val first = page.items[1].node
    first.extras.putCharSequence("AccessibilityNodeInfo.geckoRole", "button")
    assertTrue(BrowseBuffers.partForMove(page, 1, 2, first) == null)
  }

  @Test
  fun anItemMovedHereFromAnotherListCannotAppearTwice() {
    val page = pageOf(block("list", row("A"), row("B")), block("list", row("C")))
    val read = BrowseBuffers.partForMove(page, 0, 1, page.items[0].node)!!
    val moved = BrowseItem(page.items[2].node, Rect(), page.items[1].ancestors, true, "C")
    assertTrue(read.replace(listOf(page.items[0], moved)) == null)
    val line =
      BrowseItem(page.items[1].node, Rect(), page.items[1].ancestors, true, "BC", listOf(moved.node))
    assertTrue(read.replace(listOf(page.items[0], line)) == null)
    assertTrue(read.replace(page.items.take(2)) != null)
  }

  @Test
  fun progressAlreadyPostedCannotCancelAReadOfTheSameMissingItem() {
    val page = pageWithTabs()
    val pivot = page.items[2].node
    val copy = ArrayList(page.items)
    assertTrue(BrowseBuffers.canUseProgress(null, copy))
    BrowseBuffers.noteFocused(pivot, page, 2)
    BrowseBuffers.afterWholeRead(page.root.windowId) { error("Still waiting") }
    BrowseBuffers.readForMove(page, 2, 1, pivot)
    val read = checkNotNull(BrowseBuffers.waitingPart)
    assertFalse(BrowseBuffers.canUseProgress(null, copy))
    assertTrue(BrowseBuffers.canUseProgress(null, BrowseBuffers.build(page.root).items))
    assertTrue(BrowseBuffers.canUseProgress(read, copy))
    BrowseBuffers.dropPendingMove()
    assertTrue(BrowseBuffers.canUseProgress(null, copy))
  }

  @Test
  fun olderProgressFromADifferentRowCannotDisplaceAListRead() {
    val page = menu(row("Tea"), row("Water"))
    val read = waitForList(page) { error("Still waiting") }
    val shifted = listOf(page.items.first()) + page.items
    assertFalse(BrowseBuffers.canUseProgress(null, shifted))
    assertTrue(read.start(page.root, shifted))
    // A failed attempt still releases the next progress update.
    assertTrue(BrowseBuffers.canUseProgress(read, shifted))
    assertFalse(read.start(page.root, shifted))
    BrowseBuffers.dropPendingMove()
    assertTrue(BrowseBuffers.canUseProgress(null, shifted))
  }

  @Test
  fun progressAlreadyAtTheRightRowDoesNotWaitForANewRead() {
    val page = menu(row("Tea"), row("Water"))
    val read = waitForList(page) { error("Still waiting") }
    val fresh = page.items.take(2) + page.items.last()
    assertTrue(BrowseBuffers.canUseProgress(null, fresh))
    assertFalse(read.start(page.root, fresh))
    BrowseBuffers.dropPendingMove()
  }

  @Test
  fun theReaderMustHaveSeenThisRequestEvenWhenTheNextSwipeNeedsTheSameItem() {
    val page = menu(row("Tea"), row("Water"))
    val first = waitForList(page) { error("Superseded") }
    BrowseBuffers.dropPendingMove()
    val second = waitForList(page) { error("Still waiting") }
    assertFalse(BrowseBuffers.canUseProgress(first, page.items))
    assertTrue(BrowseBuffers.canUseProgress(first, page.items.take(2)))
    assertTrue(BrowseBuffers.canUseProgress(second, page.items))
    BrowseBuffers.dropPendingMove()
  }

  @Test
  fun aListReadCannotStartAgainWhileThePendingMoveRuns() {
    val page = menu(row("Tea"), row("Water"))
    val read =
      waitForList(page) {
        BrowseBuffers.afterWholeRead(page.root.windowId) { error("Second wait") }
        BrowseBuffers.readForMove(page, 1, 2, page.items[1].node)
      }
    deliver(read, page.items.subList(1, 3))
    assertTrue(BrowseBuffers.hasPendingMoves())
    assertTrue(BrowseBuffers.waitingPart == null)
  }

  @Test
  fun afterThePageScrolls_aTouchGoesByTheBufferOnlyWhereItsItemIsStillThere() {
    // The buffer keeps its own copy of the link's node, as a read from the page gives.
    val bufferedLink = buffer.items[2].node.unwrap()
    shadowOf(bufferedLink).setRefreshReturnValue(true)
    assertTrue(BrowseBuffers.isPlaceCurrent(page.windowId, buffer, 300f, 625f))
    BrowseBuffers.onAccessibilityEvent(
      AccessibilityEvent.obtain(AccessibilityEvent.TYPE_VIEW_SCROLLED).apply {
        shadowOf(this).setWindowId(page.windowId)
      }
    )
    // Not moved, as when only a part of the page scrolled.
    assertTrue(BrowseBuffers.isPlaceCurrent(page.windowId, buffer, 300f, 625f))
    // The page scrolled: the link is higher up, and the buffer has it where it was. (The read
    // that the first scroll started may already have finished.)
    link.setBoundsInScreen(Rect(100, 300, 500, 350))
    bufferedLink.setBoundsInScreen(Rect(100, 300, 500, 350))
    BrowseBuffers.onAccessibilityEvent(
      AccessibilityEvent.obtain(AccessibilityEvent.TYPE_VIEW_SCROLLED).apply {
        shadowOf(this).setWindowId(page.windowId)
      }
    )
    assertFalse(BrowseBuffers.isPlaceCurrent(page.windowId, buffer, 300f, 625f))
    // Nothing there in the buffer is no place to go by either.
    assertFalse(BrowseBuffers.isPlaceCurrent(page.windowId, buffer, 300f, 720f))
    // Read again: the buffer has the link where it is.
    val again = BrowseBuffers.build(wrap(page))
    assertTrue(BrowseBuffers.isPlaceCurrent(page.windowId, again, 300f, 325f))
  }

  @Test
  fun onlyAnUnreportedFocusConfirmedByThePageCanContinueBackwardEntry() {
    val first = buffer.items.first().node
    shadowOf(first.unwrap()).setRefreshReturnValue(true)
    first.isAccessibilityFocused = true
    BrowseBuffers.onFocusSet(first, false)
    assertNull(BrowseBuffers.unreportedBackwardPivot(buffer))
    val item = buffer.items.last().node
    shadowOf(item.unwrap()).setRefreshReturnValue(true)
    item.isAccessibilityFocused = true
    BrowseBuffers.onFocusSet(item, false)
    assertNull(BrowseBuffers.unreportedBackwardPivot(BrowseBuffer(wrap(page), buffer.items.dropLast(1))))
    assertEquals(item, BrowseBuffers.unreportedBackwardPivot(buffer))
    item.isAccessibilityFocused = false
    assertNull(BrowseBuffers.unreportedBackwardPivot(buffer))
    item.isAccessibilityFocused = true
    shadowOf(item.unwrap()).setRefreshReturnValue(false)
    assertNull(BrowseBuffers.unreportedBackwardPivot(buffer))
    shadowOf(item.unwrap()).setRefreshReturnValue(true)
    BrowseBuffers.isLateFocusEvent(item)
    assertNull(BrowseBuffers.unreportedBackwardPivot(buffer))
  }

  @Test
  fun enteringBackwardsWaitsForTheEndThroughSeveralPartialReads() {
    val root = wrap(page)
    BrowseBuffers.markPageChanged(root.windowId)
    val focused = mutableListOf<AccessibilityNodeInfoCompat>()
    BrowseBuffers.afterPageEnd(root) { focused.add(it.fromEnd(1)) }
    for (length in 1 until buffer.size) {
      BrowseBuffers.onReadProgress(root.windowId, root, buffer.items.take(length))
      assertTrue(BrowseBuffers.hasPendingMoves())
      assertTrue(focused.isEmpty())
    }
    BrowseBuffers.finishRead(root.windowId, root, buffer.items, true, 0)
    assertEquals(listOf(wrap(columnHeader)), focused)
    assertFalse(BrowseBuffers.hasPendingMoves())
  }

  @Test
  fun ordinaryMovesStillRunWhenMoreOfThePageIsRead() {
    val root = wrap(page)
    val called = mutableListOf<Boolean>()
    BrowseBuffers.markPageChanged(root.windowId)
    BrowseBuffers.afterWholeRead(root.windowId) { called.add(it) }
    BrowseBuffers.onReadProgress(root.windowId, root, buffer.items.take(2))
    assertEquals(listOf(false), called)
    assertFalse(BrowseBuffers.hasPendingMoves())
  }

  @Test
  fun aDifferentFocusCancelsBackwardEntry() {
    val root = wrap(page)
    BrowseBuffers.afterPageEnd(root) { error("Focus already moved") }
    BrowseBuffers.onFocusSet(wrap(link), true)
    BrowseBuffers.finishRead(root.windowId, root, buffer.items, true, 0)
    assertFalse(BrowseBuffers.hasPendingMoves())
  }

  @Test
  fun backwardEntryUsesTheLastAvailableItemWhenTheFinalReadIsIncomplete() {
    val root = wrap(page)
    val part = buffer.items.take(2)
    val focused = mutableListOf<AccessibilityNodeInfoCompat>()
    BrowseBuffers.markPageChanged(root.windowId)
    BrowseBuffers.afterPageEnd(root) {
      assertFalse(it.complete)
      focused.add(it.fromEnd(1))
    }
    BrowseBuffers.onReadProgress(root.windowId, root, part)
    assertTrue(focused.isEmpty())
    assertTrue(BrowseBuffers.hasPendingMoves())
    BrowseBuffers.finishRead(root.windowId, root, part, complete = false, changesAtStart = 0)
    assertEquals(listOf(wrap(paragraph)), focused)
    assertFalse(BrowseBuffers.hasPendingMoves())
  }

  @Test
  fun backwardEntryUsesAFinalPartialReadAtOnce() {
    val root = wrap(page)
    val part = buffer.items.take(2)
    BrowseBuffers.markPageChanged(root.windowId)
    BrowseBuffers.finishRead(root.windowId, root, part, complete = false, changesAtStart = 1)
    val focused = mutableListOf<AccessibilityNodeInfoCompat>()
    BrowseBuffers.afterPageEnd(root) {
      assertFalse(it.complete)
      focused.add(it.fromEnd(1))
    }
    assertEquals(listOf(wrap(paragraph)), focused)
    assertFalse(BrowseBuffers.hasPendingMoves())
  }

  @Test
  fun aMissingEmptyOrReplacedPageHasNoEndToFocus() {
    val root = wrap(page)
    fun finish(page: AccessibilityNodeInfoCompat, items: List<BrowseItem>?, complete: Boolean) {
      BrowseBuffers.build(root)
      BrowseBuffers.afterPageEnd(root) { error("No end on the original page") }
      BrowseBuffers.finishRead(root.windowId, page, items, complete, 0)
      assertFalse(BrowseBuffers.hasPendingMoves())
    }

    finish(root, null, complete = false)
    finish(root, emptyList(), complete = true)
    finish(root, emptyList(), complete = false)
    finish(wrap(node(Rect(), "rootWebArea")), buffer.items, complete = true)
    finish(wrap(node(Rect(), "rootWebArea")), buffer.items.take(2), complete = false)
  }

  @Test
  fun changingDirectionCancelsBackwardEntryEvenWhenTheReadFinishes() {
    val root = wrap(page)
    BrowseBuffers.afterPageEnd(root) { error("The move was cancelled") }
    BrowseBuffers.dropPendingMove()
    BrowseBuffers.finishRead(root.windowId, root, buffer.items, true, 0)
    assertFalse(BrowseBuffers.hasPendingMoves())
  }

  @Test
  fun backwardStepsStayWithinTheActiveDialog() {
    val dialog = wrap(node(Rect(), "dialog"))
    val items = buffer.items.mapIndexed { i, item ->
      if (i == 1 || i == 2) BrowseItem(item.node, item.bounds, item.ancestors + dialog, true) else item
    }
    val modal = BrowseBuffer(wrap(page), items)
    assertEquals(1..2, modal.scope)
    assertEquals(wrap(link), modal.fromEnd(1))
    assertEquals(wrap(paragraph), modal.fromEnd(2))
    assertEquals(wrap(paragraph), modal.fromEnd(5))
  }

  private companion object {
    const val SCREEN_WIDTH = 1080
    const val SCREEN_HEIGHT = 2400
  }
}
