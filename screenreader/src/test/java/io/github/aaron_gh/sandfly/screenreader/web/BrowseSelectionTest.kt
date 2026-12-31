/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.screenreader.web

import android.graphics.Rect
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.utils.output.CopySelection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * Copying mode over a page's browse buffer: a page gives no selection of its own in static text, so
 * what each move covers is kept in SandFly's selection, and Copy copies that.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BrowseSelectionTest {
  /** Two characters, then a space, then two more, so a move covers one character each time. */
  private val text = "ഞാ അവ"

  private lateinit var page: AccessibilityNodeInfo
  private lateinit var paragraph: AccessibilityNodeInfo
  private lateinit var buffer: BrowseBuffer

  @Before
  fun setUp() {
    BrowseBuffers.clear()
    BrowseTextCursor.reset()
    page = node(Rect(0, 200, 1080, 2300), "rootWebArea").apply {
      className = "android.webkit.WebView"
    }
    paragraph = node(Rect(100, 400, 900, 500), "staticText").apply {
      text = this@BrowseSelectionTest.text
      className = "android.widget.TextView"
    }
    shadowOf(page).addChild(paragraph)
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
    }

  private fun selection() = CopySelection().apply { start() }

  private fun move(forward: Boolean, byCharacter: Boolean = true) =
    BrowseTextCursor.move(
      buffer,
      AccessibilityNodeInfoCompat.wrap(paragraph),
      byCharacter,
      forward,
    )!!

  @Test
  fun eachCharacterMoveForwardIsKeptInTheSelection() {
    val selection = selection()
    val first = BrowseSelection.record(selection, move(forward = true), true)
    assertEquals(text.substring(0, 1), first!!.selected.toString())
    val second = BrowseSelection.record(selection, move(forward = true), true)
    assertEquals(text.substring(1, 2), second!!.selected.toString())
    // The selection keeps both stops, in the order they were moved over.
    assertEquals(text.substring(0, 2), selection.allText().toString())
  }

  @Test
  fun aMoveBackTakesTheLastCharacterOutOfTheSelection() {
    val selection = selection()
    BrowseSelection.record(selection, move(forward = true), true)
    BrowseSelection.record(selection, move(forward = true), true)
    val back = BrowseSelection.record(selection, move(forward = false), false)
    assertEquals(text.substring(1, 2), back!!.deselected.toString())
    assertTrue(back.selected.isEmpty())
    assertEquals(text.substring(0, 1), selection.allText().toString())
  }

  @Test
  fun aWordMoveIsKeptAsTheWholeWord() {
    val selection = selection()
    val first = BrowseSelection.record(selection, move(forward = true, byCharacter = false), true)!!
    val selected = first.selected.toString()
    assertTrue(selected.isNotEmpty())
    // What is kept is a whole word of the item's text, not part of one.
    assertTrue(
      BrowseTextCursor.words(text).any { word -> text.substring(word.first, word.last + 1) == selected },
    )
    assertEquals(selected, selection.allText().toString())
  }

  @Test
  fun aMovePastTheEndOfThePageIsNotKept() {
    val selection = selection()
    var kept: CopySelection.Change? = null
    repeat(text.length + 2) { kept = BrowseSelection.record(selection, move(forward = true), true) }
    // The last move has no text and nothing to keep.
    assertNull(kept)
    assertTrue(selection.allText().toString().length <= text.length)
  }
}
