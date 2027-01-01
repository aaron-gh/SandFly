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

package io.github.aaron_gh.sandfly.screenreader

import android.os.Looper
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.ProcessorPhoneticLetters
import io.github.aaron_gh.sandfly.utils.Performance
import io.github.aaron_gh.sandfly.utils.output.CopySelection
import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * What a copying mode move says, and where the selection is kept.
 *
 * <p>A field answers every selection it is asked for with an event of its own: it says the selection
 * where the selection grew forward, and says nothing where it grew towards the start, so the move
 * towards the start is said here. A page refuses a range set in its own text outright, so the
 * selection of a page is kept here, as a screen reader that selects in a page keeps it, and the copy
 * comes from it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SelectionAnnouncementTest {
  private val text = "ഞാൻ അവിടെ പോയിരുന്നു"

  /** How long a change waits for the app to say it before it is said here, and a little more. */
  private val afterTheWait = 250L

  private fun editText(selection: Int) =
    AccessibilityNodeInfoCompat.wrap(AccessibilityNodeInfo.obtain()).apply {
      className = "android.widget.EditText"
      packageName = "example.app"
      text = this@SelectionAnnouncementTest.text
      isEditable = true
      isFocused = true
      setTextSelection(selection, selection)
    }

  /** Text the app moves through itself, as a page in a browser is. */
  private fun appText() =
    AccessibilityNodeInfoCompat.wrap(AccessibilityNodeInfo.obtain()).apply {
      className = "android.widget.TextView"
      packageName = "com.android.chrome"
      text = this@SelectionAnnouncementTest.text
      isVisibleToUser = true
      isEnabled = true
      addAction(AccessibilityNodeInfoCompat.ACTION_NEXT_HTML_ELEMENT)
      movementGranularities = AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_WORD
      setTextSelection(
        this@SelectionAnnouncementTest.text.length,
        this@SelectionAnnouncementTest.text.length,
      )
    }

  /** Says no phonetic letters, so a test hears only what copying mode says. */
  private class SilentPhoneticLetters : ProcessorPhoneticLetters(null, null) {
    override fun speakPhoneticLetterForTraversedText(
      isSandFlyPackage: Boolean,
      letter: String,
      eventId: Performance.EventId?,
    ) {}
  }

  /** A traversal in copying mode, with what it said and the selection it keeps. */
  private class Harness(
    val traversal: GranularityTraversal,
    val selection: CopySelection,
    val said: MutableList<String>,
  )

  /**
   * A traversal in copying mode over [node]. [takesTheRange] is whether the app takes a selection
   * set in its own text: a page does not, and leaves its selection where it was.
   */
  private fun harness(node: AccessibilityNodeInfoCompat, takesTheRange: Boolean): Harness {
    val selection = CopySelection().apply { start() }
    val said = mutableListOf<String>()
    val traversal =
      GranularityTraversal(SilentPhoneticLetters(), selection, /* context= */ null).apply {
        setChangeSink { selected, deselected -> said += "$selected$deselected" }
        setPipelineFeedbackReturner { feedback ->
          for (part in feedback.failovers()) {
            val action = part.nodeAction() ?: continue
            if (action.actionId() != AccessibilityNodeInfoCompat.ACTION_SET_SELECTION) {
              continue
            }
            if (!takesTheRange) {
              continue
            }
            val args = action.args()!!
            node.setTextSelection(
              args.getInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_START_INT),
              args.getInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_END_INT),
            )
          }
          takesTheRange
        }
      }
    return Harness(traversal, selection, said)
  }

  /** Waits out the delay a change is kept for, so what was kept is said. */
  private fun waitOutTheDelay() {
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(afterTheWait))
  }

  @Test
  fun aFieldSaysItsMoveTowardsTheStartThoughCopyingModeKeepsNoSelectionForIt() {
    // A field keeps the app's own selection, so copying mode never records one for it. The move is
    // still said, worked out from the ranges.
    val node = editText(text.length)
    val said = mutableListOf<String>()
    val selection = CopySelection()
    val traversal = GranularityTraversal(SilentPhoneticLetters(), selection, null).apply {
      setChangeSink { selected, deselected -> said += "$selected$deselected" }
      setPipelineFeedbackReturner { feedback ->
        for (part in feedback.failovers()) {
          val action = part.nodeAction() ?: continue
          if (action.actionId() != AccessibilityNodeInfoCompat.ACTION_SET_SELECTION) continue
          val args = action.args()!!
          node.setTextSelection(
            args.getInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_START_INT),
            args.getInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_END_INT),
          )
        }
        true
      }
    }
    assertTrue(!selection.isActive())
    traversal.traverseCharacterInFrameworkText(node, false, true, null)
    traversal.cancelSelectionAnnouncement(node)
    waitOutTheDelay()
    assertEquals(listOf(text.substring(text.length - 1)), said)
  }

  @Test
  fun aSelectionGrownTowardsTheStartInAFieldIsSaidHere() {
    val node = editText(text.length)
    val harness = harness(node, takesTheRange = true)
    // The field answers this move with an event of its own that says nothing, so it must not take
    // the change away.
    harness.traversal.traverseCharacterInFrameworkText(node, false, true, null)
    harness.traversal.cancelSelectionAnnouncement(node)
    waitOutTheDelay()
    assertEquals(listOf(text.substring(text.length - 1)), harness.said)
  }

  @Test
  fun givingUpSelectedTextOnAMoveForwardInAFieldIsSaidHere() {
    val node = editText(3)
    val harness = harness(node, takesTheRange = true)
    // A move back keeps the end of the selection and takes in the character before it.
    harness.traversal.traverseCharacterInFrameworkText(node, false, true, null)
    waitOutTheDelay()
    harness.said.clear()
    // The move forward gives that character up again. The field's own event does not read a move
    // that moves the start of the selection, so the unselect is said here.
    harness.traversal.traverseCharacterInFrameworkText(node, true, true, null)
    harness.traversal.cancelSelectionAnnouncement(node)
    waitOutTheDelay()
    assertEquals(listOf(text.substring(2, 3)), harness.said)
  }

  @Test
  fun aSelectionGrownForwardInAFieldIsLeftToTheField() {
    val node = editText(0)
    val harness = harness(node, takesTheRange = true)
    // The field says this selection itself, so nothing is said here.
    harness.traversal.traverseCharacterInFrameworkText(node, true, true, null)
    harness.traversal.cancelSelectionAnnouncement(node)
    waitOutTheDelay()
    assertTrue(harness.said.isEmpty())
  }

  @Test
  fun aSelectionGrownForwardInAPageIsLeftToThePage() {
    val node = appText()
    node.setTextSelection(0, 0)
    val harness = harness(node, takesTheRange = true)
    // The page says this selection itself, so nothing is said here.
    harness.traversal.traverseCharacterInFrameworkText(node, true, true, null)
    harness.traversal.cancelSelectionAnnouncement(node)
    waitOutTheDelay()
    assertTrue(harness.said.isEmpty())
  }

  @Test
  fun aSelectionGrownTowardsTheStartInAPageIsSaidHere() {
    val node = appText()
    val harness = harness(node, takesTheRange = true)
    // A page says nothing for a selection it grew towards the start, so its event must not take
    // away what was kept here.
    harness.traversal.traverseCharacterInFrameworkText(node, false, true, null)
    harness.traversal.cancelSelectionAnnouncement(node)
    waitOutTheDelay()
    assertEquals(listOf(text.substring(text.length - 1)), harness.said)
  }

  @Test
  fun whatAPageTakesAsItsSelectionIsPartOfTheCopy() {
    val node = appText()
    node.setTextSelection(0, 0)
    val harness = harness(node, takesTheRange = true)
    val range = harness.traversal.traverseCharacterInFrameworkText(node, true, true, null)!!
    // Ending copying mode copies what is selected here, so the character the page selected is part
    // of what is copied.
    assertEquals(
      text.substring(range[0], range[1]),
      harness.selection.selectedText().toString(),
    )
  }

  @Test
  fun aPageThatRefusesTheRangeHasItsSelectionKeptHere() {
    val node = appText()
    val harness = harness(node, takesTheRange = false)
    // The page takes nothing, so the first stop is kept and said here, and the copy comes from it.
    harness.traversal.traverseCharacterInFrameworkText(node, false, true, null)
    assertEquals(listOf(text.substring(text.length - 1)), harness.said)
    assertTrue(harness.selection.hasContent())
    // The next stop carries on from where that one ended, and says the character before it.
    harness.traversal.traverseCharacterInFrameworkText(node, false, true, null)
    assertEquals(2, harness.said.size)
    assertEquals(text.substring(text.length - 2, text.length - 1), harness.said[1])
    assertEquals(text.substring(text.length - 2), harness.selection.allText().toString())
  }

  @Test
  fun aPageThatRefusesTheRangeMovesForwardFromItsStart() {
    val node = appText()
    node.setTextSelection(0, 0)
    val harness = harness(node, takesTheRange = false)
    harness.traversal.traverseCharacterInFrameworkText(node, true, true, null)
    harness.traversal.traverseCharacterInFrameworkText(node, true, true, null)
    assertEquals(listOf(text.substring(0, 1), text.substring(1, 2)), harness.said)
    assertEquals(text.substring(0, 2), harness.selection.allText().toString())
  }
}
