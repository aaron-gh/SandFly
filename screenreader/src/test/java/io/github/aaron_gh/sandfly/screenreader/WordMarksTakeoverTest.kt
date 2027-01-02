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
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.ACTION_SET_SELECTION
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_CHARACTER
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_LINE
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_PARAGRAPH
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_WORD
import io.github.aaron_gh.sandfly.screenreader.FrameworkTextMoves.Records
import io.github.aaron_gh.sandfly.screenreader.compositor.GlobalVariables
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.ProcessorPhoneticLetters
import io.github.aaron_gh.sandfly.utils.monitor.CollectionState
import io.github.aaron_gh.sandfly.utils.monitor.InputModeTracker
import io.github.aaron_gh.sandfly.utils.output.CopySelection
import java.util.function.Consumer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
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
 * GH590: in text that the app moves through, such as a text field, Android's moves by word skip a
 * word that ends in a vowel sign, virama or other mark going back, and stop at it going forward.
 * SandFly makes those moves itself, and leaves every other move to the app.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class WordMarksTakeoverTest {
  private val context = RuntimeEnvironment.getApplication()

  /** Words at 0-6, 7-15 and 16-20, each ending in a mark. */
  private val malayalam = "മലയാളം പറയുന്നു കാര്"

  private val allGranularities =
    MOVEMENT_GRANULARITY_CHARACTER or
      MOVEMENT_GRANULARITY_WORD or
      MOVEMENT_GRANULARITY_LINE or
      MOVEMENT_GRANULARITY_PARAGRAPH

  private lateinit var traversal: GranularityTraversal
  private val copySelection = CopySelection()
  private val feedback = mutableListOf<Feedback>()
  private val spoken = mutableListOf<String>()

  /** Whether the app takes the selection SandFly sets. */
  private var appTakesSelection = true

  /** A node whose reads from the app are counted, and whose selection the app sets. */
  private class Node(info: AccessibilityNodeInfo) : AccessibilityNodeInfoCompat(info) {
    var refreshes = 0

    override fun refresh(): Boolean {
      refreshes++
      return true
    }
  }

  @Before
  fun setUp() {
    val service = Robolectric.buildService(SandFlyService::class.java).get()
    val globalVariables = GlobalVariables(service, InputModeTracker(), CollectionState(), null)
    traversal =
      GranularityTraversal(ProcessorPhoneticLetters(service, globalVariables), copySelection, context)
    traversal.setPipelineFeedbackReturner(
      Pipeline.FeedbackReturner { f ->
        feedback.add(f)
        if (appTakesSelection) applySelection(f)
        appTakesSelection
      }
    )
    traversal.spokenForTest = Consumer { spoken.add(it.toString()) }
  }

  private var current: Node? = null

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
          movementGranularities = allGranularities
          setTextSelection(start, end)
        }
      )
      .also { current = it }

  private fun textView(nodeText: String, start: Int = -1, end: Int = start): Node =
    Node(
        AccessibilityNodeInfo.obtain().apply {
          className = "android.widget.TextView"
          packageName = "com.example"
          text = nodeText
          movementGranularities = allGranularities
          addAction(AccessibilityNodeInfo.ACTION_SET_SELECTION)
          setTextSelection(start, end)
        }
      )
      .also { current = it }

  private fun move(
    node: AccessibilityNodeInfoCompat,
    forward: Boolean,
    selectionMode: Boolean = false,
    granularity: Int = MOVEMENT_GRANULARITY_WORD,
    recordedPosition: Int = Records.UNKNOWN,
    focus: AccessibilityNodeInfoCompat? = null,
  ) =
    traversal.traverseWhereTheAppMovesElsewhere(
      node,
      focus,
      granularity,
      forward,
      selectionMode,
      recordedPosition,
      null,
    )

  private fun lastEdit() = feedback.last().failovers()[0].edit()!!

  @Test
  fun everyWordOfAFieldIsReachedForward() {
    val field = editText(malayalam, 0)
    for ((start, end) in listOf(0 to 6, 7 to 15, 16 to 20)) {
      val moved = move(field, forward = true)
      assertNotNull(moved)
      assertEquals(end, moved!!.cursor)
      assertEquals(end, moved.anchor)
      assertEquals(Feedback.EditText.Action.SET_SELECTION, lastEdit().action())
      assertEquals(malayalam.substring(start, end), spoken.last())
      assertEquals(end, field.textSelectionEnd)
    }
    // At the end, the move is left to the app, which stops there.
    assertNull(move(field, forward = true))
  }

  @Test
  fun everyWordOfAFieldIsReachedBack() {
    val field = editText(malayalam, malayalam.length)
    for ((start, end) in listOf(16 to 20, 7 to 15, 0 to 6)) {
      val moved = move(field, forward = false)
      assertNotNull(moved)
      assertEquals(start, moved!!.cursor)
      assertEquals(malayalam.substring(start, end), spoken.last())
    }
    assertNull(move(field, forward = false))
  }

  @Test
  fun aWordEndingInALetterIsLeftToTheApp() {
    // "ഭലം" would end in an anusvara; "ഭല" ends in a letter, which Android's words end at.
    val field = editText("ഭല കാര്", 0)
    assertNull(move(field, forward = true))
    assertTrue(feedback.isEmpty())
    assertTrue(spoken.isEmpty())
  }

  @Test
  fun textWithoutMarksIsLeftToTheAppWithoutReadingTheNodeAgain() {
    for (text in listOf("Hello, world!", "Привет, мир", "שלום עולם", "café au lait")) {
      val field = editText(text, 0)
      assertNull(move(field, forward = true))
      assertNull(move(field, forward = false))
      assertEquals(text, 0, field.refreshes)
    }
    assertTrue(feedback.isEmpty())
  }

  @Test
  fun textWithWordsFoundByDictionaryIsLeftToTheApp() {
    val field = editText("മലയാളം 中文", 0)
    assertNull(move(field, forward = true))
    assertTrue(feedback.isEmpty())
  }

  @Test
  fun theFocusReadForTheMoveIsNotReadAgain() {
    val field = editText(malayalam, 0)
    assertNotNull(move(field, forward = true, focus = field))
    assertEquals(0, field.refreshes)
    assertEquals(6, field.textSelectionEnd)
  }

  @Test
  fun otherGranularitiesAreLeftToTheApp() {
    val field = editText(malayalam, 0)
    assertNull(move(field, forward = true, granularity = MOVEMENT_GRANULARITY_CHARACTER))
    assertNull(move(field, forward = true, granularity = MOVEMENT_GRANULARITY_PARAGRAPH))
    assertEquals(0, field.refreshes)
  }

  @Test
  fun aFieldWithASelectionIsLeftToTheAppOutsideSelectionMode() {
    val field = editText(malayalam, 0, 6)
    assertNull(move(field, forward = true))
  }

  @Test
  fun aPasswordOrAFieldShowingItsHintIsLeftToTheApp() {
    val password = editText(malayalam, 0).apply { isPassword = true }
    assertNull(move(password, forward = true))
    val hint = editText(malayalam, 0).apply { isShowingHintText = true }
    assertNull(move(hint, forward = true))
  }

  @Test
  fun aSelectionTheAppRefusesLeavesTheMoveToTheApp() {
    appTakesSelection = false
    val field = editText(malayalam, 0)
    assertNull(move(field, forward = true))
    assertTrue(spoken.isEmpty())
  }

  @Test
  fun selectionModeSelectsEachWordForward() {
    val field = editText(malayalam, 0)
    val first = move(field, forward = true, selectionMode = true)!!
    assertEquals(0, first.anchor)
    assertEquals(6, first.cursor)
    assertEquals(0, lastEdit().rangeStart())
    assertEquals(6, lastEdit().rangeEnd())
    assertEquals("മലയാളം, selected", spoken.last())

    val second = move(field, forward = true, selectionMode = true)!!
    assertEquals(0, second.anchor)
    assertEquals(15, second.cursor)
    assertEquals(" പറയുന്നു, selected", spoken.last())

    // Back over the word deselects it, and the anchor stays.
    val back = move(field, forward = false, selectionMode = true)!!
    assertEquals(0, back.anchor)
    assertEquals(7, back.cursor)
    assertEquals("പറയുന്നു, unselected", spoken.last())
  }

  @Test
  fun selectionModeSelectsEachWordBackFromTheAnchor() {
    val end = malayalam.length
    val field = editText(malayalam, end)
    val first = move(field, forward = false, selectionMode = true)!!
    // The anchor stays at the end; the cursor is before it.
    assertEquals(end, first.anchor)
    assertEquals(16, first.cursor)
    assertEquals(end, lastEdit().rangeStart())
    assertEquals(16, lastEdit().rangeEnd())
    assertEquals("കാര്, selected", spoken.last())

    val second = move(field, forward = false, selectionMode = true)!!
    assertEquals(end, second.anchor)
    assertEquals(7, second.cursor)
    assertEquals("പറയുന്നു , selected", spoken.last())

    val forward = move(field, forward = true, selectionMode = true)!!
    assertEquals(15, forward.cursor)
    assertEquals("പറയുന്നു, unselected", spoken.last())
  }

  @Test
  fun aTextViewWithoutASelectionMovesFromItsRecordedPosition() {
    val text = textView(malayalam)
    assertNull(move(text, forward = true, recordedPosition = Records.UNKNOWN))
    val first = move(text, forward = true, recordedPosition = Records.NO_POSITION)!!
    assertEquals(6, first.cursor)
    val action = feedback.last().failovers()[0].nodeAction()!!
    assertEquals(ACTION_SET_SELECTION, action.actionId())
    assertEquals(6, action.args()!!.getInt(ACTION_ARGUMENT_SELECTION_START_INT))
    assertEquals(6, action.args()!!.getInt(ACTION_ARGUMENT_SELECTION_END_INT))
    assertEquals("മലയാളം", spoken.last())
    // Going back from the end, the first word back is the last one.
    val fresh = textView(malayalam)
    val last = move(fresh, forward = false, recordedPosition = Records.NO_POSITION)!!
    assertEquals(16, last.cursor)
  }

  @Test
  fun aTextViewMovesFromItsSelection() {
    val text = textView(malayalam, 15)
    val moved = move(text, forward = false)!!
    assertEquals(7, moved.cursor)
    assertEquals("പറയുന്നു", spoken.last())
  }

  @Test
  fun aTextViewCannotTakeASelectionMadeBackward() {
    // A view takes a selection from its lower end only, so the move is left to the app.
    val text = textView(malayalam, 20).apply { unwrap().isTextSelectable = true; isFocused = true }
    assertNull(move(text, forward = false, selectionMode = true))
    assertTrue(feedback.isEmpty())
  }

  @Test
  fun copyingModeInATextViewSelectsWhatTheMoveWentOver() {
    copySelection.start()
    val text = textView(malayalam, 0)
    val moved = move(text, forward = true, selectionMode = true)!!
    // SandFly keeps the selection; the view's position follows the move.
    assertEquals(6, moved.anchor)
    assertEquals(6, moved.cursor)
    assertEquals("മലയാളം", copySelection.selectedText().toString())
    assertTrue(spoken.last().contains("മലയാളം"))
  }

  @Test
  fun aSelectionChangeIsWhatTheCursorPassed() {
    val text = "one two three"
    fun change(anchor: Int, old: Int, new: Int) =
      GranularityTraversal.selectionChange(text, anchor, old, new).map { it.toString() }
    assertEquals(listOf("one", ""), change(0, 0, 3))
    assertEquals(listOf(" two", ""), change(0, 3, 7))
    assertEquals(listOf("", " two"), change(0, 7, 3))
    assertEquals(listOf("three", ""), change(13, 13, 8))
    assertEquals(listOf("", "three"), change(13, 8, 13))
    // Across the anchor: the old selection goes, the new one is selected.
    assertEquals(listOf("one ", "two"), change(4, 7, 0))
    assertEquals(listOf("", ""), change(2, 2, 2))
  }
}
