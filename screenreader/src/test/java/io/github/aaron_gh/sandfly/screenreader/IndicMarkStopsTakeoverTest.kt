/*
 * Copyright 2027 SandFly contributors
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

package io.github.aaron_gh.sandfly.screenreader

import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_END_INT
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_START_INT
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_CHARACTER
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_WORD
import io.github.aaron_gh.sandfly.screenreader.FrameworkTextMoves.Records
import io.github.aaron_gh.sandfly.screenreader.compositor.GlobalVariables
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.ProcessorPhoneticLetters
import io.github.aaron_gh.sandfly.utils.Performance.EventId
import io.github.aaron_gh.sandfly.utils.input.IndicMarkStops
import io.github.aaron_gh.sandfly.utils.monitor.CollectionState
import io.github.aaron_gh.sandfly.utils.monitor.InputModeTracker
import io.github.aaron_gh.sandfly.utils.output.CopySelection
import java.util.function.Consumer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * GH590: with Stop on each mark in Indic scripts on, a move by character through text that the
 * app moves through stops on a letter and on each mark after it, where the app moves over them
 * together. SandFly makes those moves itself, and leaves every other move to the app.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class IndicMarkStopsTakeoverTest {
  private val context = RuntimeEnvironment.getApplication()

  /**
   * Ka, vowel sign U, na, virama: two characters to the break rules of Android and of every Java
   * version, four stops here. The marks are non-spacing, which older break rules also keep with
   * their letter, unlike spacing marks such as vowel sign AA.
   */
  private val kun = "\u0D15\u0D41\u0D28\u0D4D"
  private val stops = listOf("\u0D15", "\u0D41", "\u0D28", "\u0D4D")

  private lateinit var traversal: GranularityTraversal
  private val feedback = mutableListOf<Feedback>()
  private val spoken = mutableListOf<String>()

  /** A node whose reads from the app are counted. */
  private class Node(info: AccessibilityNodeInfo) : AccessibilityNodeInfoCompat(info) {
    var refreshes = 0

    override fun refresh(): Boolean {
      refreshes++
      return true
    }
  }

  private var current: Node? = null

  @Before
  fun setUp() {
    val service = Robolectric.buildService(SandFlyService::class.java).get()
    val globalVariables = GlobalVariables(service, InputModeTracker(), CollectionState(), null)
    traversal =
      GranularityTraversal(
        // The phonetic word after a letter needs the service's compositor, which isn't made here.
        object : ProcessorPhoneticLetters(service, globalVariables) {
          override fun speakPhoneticLetterForTraversedText(
            isSandFlyPackage: Boolean,
            letter: String,
            eventId: EventId?,
          ) {}
        },
        CopySelection(),
        context,
      )
    traversal.setPipelineFeedbackReturner(
      Pipeline.FeedbackReturner { f ->
        feedback.add(f)
        applySelection(f)
        true
      }
    )
    traversal.spokenForTest = Consumer { spoken.add(it.toString()) }
    IndicMarkStops.setOn(true)
  }

  @After
  fun tearDown() {
    IndicMarkStops.setOn(false)
  }

  /** Sets the selection of the node, as the app does. */
  private fun applySelection(f: Feedback) {
    val part = f.failovers()[0]
    val node = current ?: return
    part.edit()?.let { node.setTextSelection(it.rangeStart(), it.rangeEnd()) }
    part.nodeAction()?.args()?.let {
      node.setTextSelection(
        it.getInt(ACTION_ARGUMENT_SELECTION_START_INT),
        it.getInt(ACTION_ARGUMENT_SELECTION_END_INT),
      )
    }
  }

  private fun editText(nodeText: String, start: Int, end: Int = start): Node =
    Node(
        AccessibilityNodeInfo.obtain().apply {
          className = "android.widget.EditText"
          packageName = "com.example"
          text = nodeText
          isEditable = true
          isFocused = true
          movementGranularities = MOVEMENT_GRANULARITY_CHARACTER or MOVEMENT_GRANULARITY_WORD
          setTextSelection(start, end)
        }
      )
      .also { current = it }

  private fun move(node: AccessibilityNodeInfoCompat, forward: Boolean, selectionMode: Boolean = false) =
    traversal.traverseWhereTheAppMovesElsewhere(
      node,
      null,
      MOVEMENT_GRANULARITY_CHARACTER,
      forward,
      selectionMode,
      Records.UNKNOWN,
      null,
    )

  private fun edits() = feedback.mapNotNull { it.failovers()[0].edit() }

  @Test
  fun eachLetterAndMarkIsAStopForward() {
    val field = editText(kun, 0)
    for ((index, stop) in stops.withIndex()) {
      val moved = move(field, forward = true)!!
      assertEquals(index + 1, moved.cursor)
      assertEquals(index + 1, field.textSelectionEnd)
      assertEquals(stop, spoken.last())
    }
    assertNull(move(field, forward = true))
  }

  @Test
  fun eachLetterAndMarkIsAStopBack() {
    val field = editText(kun, kun.length)
    for (index in stops.indices.reversed()) {
      val moved = move(field, forward = false)!!
      assertEquals(index, moved.cursor)
      assertEquals(stops[index], spoken.last())
    }
    assertNull(move(field, forward = false))
  }

  @Test
  fun aLetterWithANuktaIsOneStop() {
    // Ka with nukta, vowel sign I.
    val field = editText("\u0915\u093C\u093F", 0)
    assertEquals(2, move(field, forward = true)!!.cursor)
    assertEquals("\u0915\u093C", spoken.last())
    assertEquals(3, move(field, forward = true)!!.cursor)
    assertEquals("\u093F", spoken.last())
  }

  @Test
  fun aCharacterTheAppMovesOverAsSandFlyDoesIsLeftToTheApp() {
    // Ka alone, then a space: the same stops either way.
    val field = editText("\u0D15 \u0D15\u0D3F", 0)
    assertNull(move(field, forward = true))
    assertTrue(feedback.isEmpty())
  }

  @Test
  fun withTheSettingOffEverythingIsLeftToTheAppWithoutReadingTheNodeAgain() {
    IndicMarkStops.setOn(false)
    val field = editText(kun, 0)
    assertNull(move(field, forward = true))
    assertNull(move(field, forward = false))
    assertEquals(0, field.refreshes)
    assertTrue(feedback.isEmpty())
  }

  @Test
  fun otherScriptsAreLeftToTheAppWithoutReadingTheNodeAgain() {
    for (text in
      listOf(
        "Hello",
        "cafe\u0301",
        "\u0645\u064E\u0631\u0652",
        "\u05E9\u05B8\u05C1",
        "\u0E44\u0E21\u0E48",
        "\uD83D\uDC4D\uD83C\uDFFD",
        "中文",
        "a\u00ADb\u200Bc",
      )) {
      val field = editText(text, 0)
      assertNull(text, move(field, forward = true))
      assertEquals(text, 0, field.refreshes)
    }
    assertTrue(feedback.isEmpty())
  }

  @Test
  fun selectionModeSelectsEachStopForwardAndBack() {
    val field = editText(kun, 0)
    for ((index, stop) in stops.withIndex()) {
      val moved = move(field, forward = true, selectionMode = true)!!
      assertEquals(0, moved.anchor)
      assertEquals(index + 1, moved.cursor)
      assertEquals(0, edits().last().rangeStart())
      assertEquals(index + 1, edits().last().rangeEnd())
      assertEquals("$stop, selected", spoken.last())
    }
    val back = move(field, forward = false, selectionMode = true)!!
    assertEquals(0, back.anchor)
    assertEquals(3, back.cursor)
    assertEquals("${stops[3]}, unselected", spoken.last())
  }

  @Test
  fun selectionModeBackFromTheEndKeepsTheAnchorAtTheEnd() {
    val end = kun.length
    val field = editText(kun, end)
    val first = move(field, forward = false, selectionMode = true)!!
    assertEquals(end, first.anchor)
    assertEquals(3, first.cursor)
    assertEquals(end, edits().last().rangeStart())
    assertEquals(3, edits().last().rangeEnd())
    assertEquals("${stops[3]}, selected", spoken.last())
    val second = move(field, forward = false, selectionMode = true)!!
    assertEquals(2, second.cursor)
    assertEquals("${stops[2]}, selected", spoken.last())
    val forward = move(field, forward = true, selectionMode = true)!!
    assertEquals(3, forward.cursor)
    assertEquals("${stops[2]}, unselected", spoken.last())
  }
}
