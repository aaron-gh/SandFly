/* Copyright 2027 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.screenreader.web

import android.graphics.Rect
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Moves by line on web pages, by where a fake page draws the characters of its items. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ScreenLinesTest {

  /** A page that draws each item's text in lines starting at the given offsets. */
  private class FakeLocations : CharacterLocations {
    val lineStarts = HashMap<AccessibilityNodeInfoCompat, List<Int>>()
    var requests = 0
    var failing = false

    override fun supports(node: AccessibilityNodeInfoCompat, text: String) =
      lineStarts.containsKey(node)

    override fun of(
      node: AccessibilityNodeInfoCompat,
      text: String,
      start: Int,
      end: Int,
    ): List<Rect?>? {
      requests++
      if (failing) return null
      val starts = lineStarts[node] ?: return null
      return (start until end).map { i ->
        if (text[i] == '\n') {
          null
        } else {
          val line = starts.indexOfLast { it <= i }
          val left = (i - starts[line]) * 10
          val top = 100 + line * 24
          Rect(left, top, left + 10, top + 20)
        }
      }
    }
  }

  private val locations = FakeLocations()
  private lateinit var page: AccessibilityNodeInfoCompat
  private lateinit var title: AccessibilityNodeInfoCompat
  private lateinit var paragraph: AccessibilityNodeInfoCompat
  private lateinit var end: AccessibilityNodeInfoCompat
  private lateinit var buffer: BrowseBuffer

  @Before
  fun setUp() {
    BrowseTextCursor.reset()
    BrowseTextCursor.characterLocations = locations
    page = node()
    title = node()
    paragraph = node()
    end = node()
    buffer =
      BrowseBuffer(
        page,
        listOf(
          BrowseItem(title, Rect(), listOf(page), true, "Title"),
          BrowseItem(paragraph, Rect(), listOf(page), true, "One two three four five six"),
          BrowseItem(end, Rect(), listOf(page), true, "End"),
        ),
      )
    locations.lineStarts[title] = listOf(0)
    locations.lineStarts[paragraph] = listOf(0, 8, 19)
  }

  @After
  fun tearDown() {
    BrowseTextCursor.characterLocations = PageCharacterLocations
    BrowseTextCursor.reset()
  }

  private fun node(): AccessibilityNodeInfoCompat =
    AccessibilityNodeInfoCompat.wrap(
      AccessibilityNodeInfo().apply {
        setSource(View(RuntimeEnvironment.getApplication()))
        packageName = "com.android.chrome"
      }
    )

  private fun line(focused: AccessibilityNodeInfoCompat, forward: Boolean) =
    BrowseTextCursor.moveByLine(buffer, focused, forward)

  @Test
  fun aWrappedItemIsReadLineByLineAndItemsOfOneLineAreMovedToWhole() {
    // From an item of one line into the wrapped one: its first line, with focus moving to it.
    val first = line(title, forward = true)!!
    assertEquals("One two", first.text)
    assertEquals(paragraph, first.item)
    val second = line(paragraph, forward = true)!!
    assertEquals("three four", second.text)
    assertNull(second.item)
    assertEquals(8, second.start)
    assertEquals(19, second.end)
    assertEquals("five six", line(paragraph, forward = true)!!.text)
    // Past the last line: the next item, of one line, is moved to by item.
    assertNull(line(paragraph, forward = true))
    // Back reads the line just read again, as moves by word do.
    assertEquals("five six", line(paragraph, forward = false)!!.text)
    assertEquals("three four", line(paragraph, forward = false)!!.text)
    assertEquals("One two", line(paragraph, forward = false)!!.text)
    assertNull(line(paragraph, forward = false))
  }

  @Test
  fun aMoveBackIntoAWrappedItemReadsItsLastLine() {
    locations.lineStarts[end] = listOf(0)
    val last = line(end, forward = false)!!
    assertEquals("five six", last.text)
    assertEquals(paragraph, last.item)
    assertEquals("three four", line(paragraph, forward = false)!!.text)
  }

  @Test
  fun inAWrappedItemReachedOtherwiseTheFirstMoveReadsItsFirstOrLastLine() {
    assertEquals("One two", line(paragraph, forward = true)!!.text)
    BrowseTextCursor.reset()
    assertEquals("five six", line(paragraph, forward = false)!!.text)
  }

  @Test
  fun anItemOfOneLineIsMovedToByItem() {
    locations.lineStarts[paragraph] = listOf(0)
    assertNull(line(title, forward = true))
    assertNull(line(paragraph, forward = true))
  }

  @Test
  fun withoutPlacesOfCharactersItemsAreMovedToByItem() {
    locations.lineStarts.remove(paragraph)
    assertNull(line(title, forward = true))
    locations.lineStarts[paragraph] = listOf(0, 8, 19)
    locations.failing = true
    assertNull(line(paragraph, forward = true))
  }

  @Test
  fun anItemOfSeveralRunsIsMovedToByItem() {
    val run = node()
    val joined =
      BrowseBuffer(
        page,
        listOf(
          BrowseItem(title, Rect(), listOf(page), true, "Title"),
          BrowseItem(paragraph, Rect(), listOf(page), true, "One two three four five six", listOf(run)),
        ),
      )
    assertNull(BrowseTextCursor.moveByLine(joined, title, forward = true))
  }

  @Test
  fun lineBreaksEndLinesAndEmptyLinesArePassed() {
    val text = "First\n\nSecond"
    val lines = ScreenLines(paragraph, text, locations, ScreenLines.Budget(8, Long.MAX_VALUE))
    locations.lineStarts[paragraph] = listOf(0)
    assertEquals(true, lines.hasSeveralLines())
    assertEquals(0 until 6, lines.lineAfter(0))
    assertEquals(7 until 13, lines.lineAfter(6))
    assertNull(lines.lineAfter(13))
    assertEquals(0 until 6, lines.lineBefore(7))
  }

  @Test
  fun aLineStartingAtThePartOfTheTextAskedForNextIsFound() {
    val text = "a".repeat(300)
    locations.lineStarts[paragraph] = listOf(0, ScreenLines.CHUNK)
    val lines = ScreenLines(paragraph, text, locations, ScreenLines.Budget(8, Long.MAX_VALUE))
    assertEquals(0 until ScreenLines.CHUNK, lines.lineAfter(0))
    assertEquals(ScreenLines.CHUNK until 300, lines.lineAfter(ScreenLines.CHUNK))
    assertEquals(0 until ScreenLines.CHUNK, lines.lineBefore(ScreenLines.CHUNK))
    assertEquals(2, locations.requests)
  }

  @Test
  fun aMoveAsksThePageForAtMostItsBudget() {
    val text = "a".repeat(ScreenLines.CHUNK * 12)
    locations.lineStarts[paragraph] = listOf(0)
    val lines = ScreenLines(paragraph, text, locations, ScreenLines.Budget(8, Long.MAX_VALUE))
    assertNull(lines.hasSeveralLines())
    assertTrue(lines.failed)
    assertEquals(8, locations.requests)
    // Nor after its time.
    locations.requests = 0
    val late = ScreenLines(paragraph, "ab", locations, ScreenLines.Budget(8, -1))
    assertNull(late.hasSeveralLines())
    assertEquals(0, locations.requests)
  }

  @Test
  fun raisedOrLargerCharactersAreOnTheSameLine() {
    val letter = Rect(0, 100, 10, 120)
    assertFalse(ScreenLines.isBelow(letter, Rect(10, 94, 16, 108)))
    assertFalse(ScreenLines.isBelow(letter, Rect(10, 108, 16, 126)))
    assertFalse(ScreenLines.isBelow(letter, Rect(10, 90, 24, 124)))
    assertTrue(ScreenLines.isBelow(letter, Rect(0, 124, 10, 144)))
  }
}
