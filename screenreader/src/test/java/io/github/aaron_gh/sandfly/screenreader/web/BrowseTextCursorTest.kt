/* Copyright 2027 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.screenreader.web

import android.graphics.Rect
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.utils.input.IndicMarkStops
import io.github.aaron_gh.sandfly.utils.output.CopySelection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** The text cursor of browse mode, on items whose text is given. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BrowseTextCursorTest {

  private lateinit var page: AccessibilityNodeInfoCompat

  @Before
  fun setUp() {
    BrowseTextCursor.reset()
    page = node()
  }

  private fun node(): AccessibilityNodeInfoCompat =
    AccessibilityNodeInfoCompat.wrap(
      AccessibilityNodeInfo().apply {
        setSource(View(RuntimeEnvironment.getApplication()))
        packageName = "com.android.chrome"
      }
    )

  private fun bufferOf(vararg texts: String): BrowseBuffer =
    BrowseBuffer(page, texts.map { BrowseItem(node(), Rect(), listOf(page), true, it) })

  private fun characters(text: String): List<String> {
    val result = ArrayList<String>()
    var offset = 0
    while (true) {
      val character = BrowseTextCursor.character(text, offset, forward = true) ?: break
      assertEquals(offset, character.first)
      result.add(text.substring(character.first, character.last + 1))
      offset = character.last + 1
    }
    return result
  }

  private fun charactersBack(text: String): List<String> {
    val result = ArrayList<String>()
    var offset = text.length
    while (true) {
      val character = BrowseTextCursor.character(text, offset, forward = false) ?: break
      assertEquals(offset, character.last + 1)
      result.add(0, text.substring(character.first, character.last + 1))
      offset = character.first
    }
    return result
  }

  @Test
  fun aCharacterIsAWholeGraphemeCluster() {
    // An emoji of two surrogates, one of three joined by a zero-width joiner, and a flag.
    val emoji = "a\uD83D\uDC4D\uD83D\uDC69\u200D\uD83D\uDCBB\uD83C\uDDEB\uD83C\uDDF7b"
    val expected =
      listOf("a", "\uD83D\uDC4D", "\uD83D\uDC69\u200D\uD83D\uDCBB", "\uD83C\uDDEB\uD83C\uDDF7", "b")
    assertEquals(expected, characters(emoji))
    assertEquals(expected, charactersBack(emoji))
    // A letter with a combining acute accent.
    assertEquals(listOf("C", "a", "f", "e\u0301"), characters("Cafe\u0301"))
    // Hindi ki and Tamil tamil: vowel signs and the virama stay with their consonant.
    assertEquals(listOf("\u0915\u093F", "\u0924\u093E"), characters("\u0915\u093F\u0924\u093E"))
    assertEquals(
      listOf("\u0BA4", "\u0BAE\u0BBF", "\u0BB4\u0BCD"),
      charactersBack("\u0BA4\u0BAE\u0BBF\u0BB4\u0BCD"),
    )
  }

  @Test
  fun anOffsetInsideAClusterGivesTheWholeCluster() {
    val text = "x\uD83D\uDC4Dy"
    assertEquals(1..2, BrowseTextCursor.character(text, 2, forward = true))
    assertEquals(1..2, BrowseTextCursor.character(text, 2, forward = false))
  }

  @Test
  fun thereIsNoCharacterPastTheEnds() {
    assertNull(BrowseTextCursor.character("ab", 2, forward = true))
    assertNull(BrowseTextCursor.character("ab", 0, forward = false))
    assertNull(BrowseTextCursor.character("", 0, forward = true))
  }

  @Test
  fun characterMovesGoOverWholeEmojiFromItemToItem() {
    val buffer = bufferOf("a\uD83D\uDC4D", "\uD83C\uDDEB\uD83C\uDDF7b")
    val first = buffer.items[0].node
    val second = buffer.items[1].node
    assertEquals("a", BrowseTextCursor.move(buffer, first, byCharacter = true, forward = true)!!.text)
    assertEquals(
      "\uD83D\uDC4D",
      BrowseTextCursor.move(buffer, first, byCharacter = true, forward = true)!!.text.toString(),
    )
    val flag = BrowseTextCursor.move(buffer, first, byCharacter = true, forward = true)!!
    assertEquals("\uD83C\uDDEB\uD83C\uDDF7", flag.text.toString())
    assertEquals(second, flag.item)
    assertEquals("b", BrowseTextCursor.move(buffer, second, byCharacter = true, forward = true)!!.text)
    // Back: the character just read, then the flag, then the emoji of the item before.
    assertEquals("b", BrowseTextCursor.move(buffer, second, byCharacter = true, forward = false)!!.text)
    assertEquals(
      "\uD83C\uDDEB\uD83C\uDDF7",
      BrowseTextCursor.move(buffer, second, byCharacter = true, forward = false)!!.text.toString(),
    )
    val back = BrowseTextCursor.move(buffer, second, byCharacter = true, forward = false)!!
    assertEquals("\uD83D\uDC4D", back.text.toString())
    assertEquals(first, back.item)
  }

  /** Moves the cursor and selects what it moved over, as selection mode does on a page. */
  private fun select(
    selection: CopySelection,
    buffer: BrowseBuffer,
    focused: AccessibilityNodeInfoCompat,
    byCharacter: Boolean,
    forward: Boolean,
  ): CopySelection.Change? {
    val move = BrowseTextCursor.move(buffer, focused, byCharacter, forward)!!
    return if (move.item != null) {
      selection.moveInto(move.node, move.itemText, move.start, move.end, forward)
    } else {
      selection.move(move.node, move.itemText, move.start, move.end, forward)
    }
  }

  @Test
  fun aMoveSaysWhereInTheItemsTextItMoved() {
    val buffer = bufferOf("Share code", "Next")
    val first = buffer.items[0].node
    val word = BrowseTextCursor.move(buffer, first, byCharacter = false, forward = true)!!
    assertEquals(first, word.node)
    assertEquals("Share code", word.itemText)
    assertEquals(0, word.start)
    assertEquals(5, word.end)
    BrowseTextCursor.move(buffer, first, byCharacter = false, forward = true)
    val next = BrowseTextCursor.move(buffer, first, byCharacter = false, forward = true)!!
    assertEquals(buffer.items[1].node, next.node)
    assertEquals("Next", next.itemText)
    assertEquals(0 until 4, next.start until next.end)
    val past = BrowseTextCursor.move(buffer, buffer.items[1].node, byCharacter = false, forward = true)!!
    assertNull(past.node)
  }

  @Test
  fun selectionModeSelectsTheWordsAndCharactersMovedOverFromItemToItem() {
    val buffer = bufferOf("Share code", "Next")
    val first = buffer.items[0].node
    val second = buffer.items[1].node
    val selection = CopySelection()
    selection.start()
    assertEquals("Share", select(selection, buffer, first, false, true)!!.selected.toString())
    assertEquals(" code", select(selection, buffer, first, false, true)!!.selected.toString())
    assertEquals("N", select(selection, buffer, first, true, true)!!.selected.toString())
    assertEquals("Share code\nN", selection.selectedText().toString())
    // Back over the N, and back into the first item over the word selected going forward.
    assertEquals("N", select(selection, buffer, second, true, false)!!.deselected.toString())
    val back = select(selection, buffer, second, false, false)!!
    assertEquals("code", back.deselected.toString())
    assertEquals("", back.selected.toString())
    assertEquals("Share", selection.selectedText().toString())
    assertEquals("Share", selection.end().toString())
  }

  @After
  fun tearDown() {
    IndicMarkStops.setOn(false)
  }

  @Test
  fun characterStopsOnEachIndicMarkWhenTheSwitchIsOn() {
    // Hindi "कि" (letter + vowel sign), Devanagari ka with nukta + virama.
    val text = "\u0915\u093F \u0915\u093C\u094D"
    assertEquals(0..1, BrowseTextCursor.character(text, 0, forward = true))
    IndicMarkStops.setOn(true)
    assertEquals(0..0, BrowseTextCursor.character(text, 0, forward = true))
    assertEquals(1..1, BrowseTextCursor.character(text, 1, forward = true))
    assertEquals(1..1, BrowseTextCursor.character(text, 2, forward = false))
    assertEquals(0..0, BrowseTextCursor.character(text, 1, forward = false))
    // The nukta stays with its letter.
    assertEquals(3..4, BrowseTextCursor.character(text, 3, forward = true))
    assertEquals(5..5, BrowseTextCursor.character(text, 5, forward = true))
    assertEquals(3..4, BrowseTextCursor.character(text, 5, forward = false))
    // Other scripts are unchanged.
    assertEquals(0..1, BrowseTextCursor.character("e\u0301", 0, forward = true))
  }
}
