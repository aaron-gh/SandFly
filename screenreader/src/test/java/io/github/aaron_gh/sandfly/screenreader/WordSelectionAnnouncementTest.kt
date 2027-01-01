/*
 * Copyright 2026 SandFly contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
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
 * What a copying mode word move in a field says. A field answers every selection it is asked for
 * with an event of its own: it says the selection where it grew forward, and says nothing where it
 * grew towards the start, so that move is said here.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class WordSelectionAnnouncementTest {
  private val text = "ഞാൻ അവിടെ പോയിരുന്നു"

  /** How long a change waits for the field to say it before it is said here, and a little more. */
  private val afterTheWait = 250L

  private fun editText(selection: Int) =
    AccessibilityNodeInfoCompat.wrap(AccessibilityNodeInfo.obtain()).apply {
      className = "android.widget.EditText"
      packageName = "example.app"
      text = this@WordSelectionAnnouncementTest.text
      isEditable = true
      isFocused = true
      setTextSelection(selection, selection)
    }

  /** Says no phonetic letters, so a test hears only what copying mode says. */
  private class SilentPhoneticLetters : ProcessorPhoneticLetters(null, null) {
    override fun speakPhoneticLetterForTraversedText(
      isSandFlyPackage: Boolean,
      letter: String,
      eventId: Performance.EventId?,
    ) {}
  }

  /** A traversal in copying mode, with what it said. */
  private class Harness(val traversal: GranularityTraversal, val said: MutableList<String>)

  /** A traversal in copying mode over [node], which takes the selections it is asked for. */
  private fun harness(node: AccessibilityNodeInfoCompat): Harness {
    val said = mutableListOf<String>()
    val traversal =
      GranularityTraversal(SilentPhoneticLetters(), CopySelection().apply { start() }, null).apply {
        setChangeSink { selected, deselected -> said += "$selected$deselected" }
        setPipelineFeedbackReturner { feedback ->
          for (part in feedback.failovers()) {
            val action = part.nodeAction() ?: continue
            if (action.actionId() != AccessibilityNodeInfoCompat.ACTION_SET_SELECTION) {
              continue
            }
            val args = action.args()!!
            node.setTextSelection(
              args.getInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_START_INT),
              args.getInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_END_INT),
            )
          }
          true
        }
      }
    return Harness(traversal, said)
  }

  /** Waits out the delay a change is kept for, so what was kept is said. */
  private fun waitOutTheDelay() {
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(afterTheWait))
  }

  @Test
  fun aWordBackFromACollapsedCursorIsSaidOnceBySandFly() {
    val node = editText(text.length)
    val harness = harness(node)
    // The field says nothing for a selection grown towards the start, so the word is said here,
    // and the field's event for the move must not take it away.
    harness.traversal.traverseWordInFrameworkText(node, false, true, null)
    harness.traversal.cancelSelectionAnnouncement(node)
    waitOutTheDelay()
    assertEquals(listOf(text.substringAfterLast(' ')), harness.said)
  }

  @Test
  fun aSelectionGrownForwardInAFieldIsLeftToTheField() {
    val node = editText(0)
    val harness = harness(node)
    // The field says this selection itself, so nothing is said here.
    harness.traversal.traverseWordInFrameworkText(node, true, true, null)
    harness.traversal.cancelSelectionAnnouncement(node)
    waitOutTheDelay()
    assertTrue(harness.said.isEmpty())
  }

  @Test
  fun aMoveBackPastTheAnchorKeepsTheAnchorWhereItIs() {
    val node = editText(text.length)
    val selections = mutableListOf<Pair<Int, Int>>()
    val traversal =
      GranularityTraversal(SilentPhoneticLetters(), CopySelection().apply { start() }, null).apply {
        setPipelineFeedbackReturner { feedback ->
          for (part in feedback.failovers()) {
            val edit = part.edit() ?: continue
            if (edit.action() != Feedback.EditText.Action.SET_SELECTION) {
              continue
            }
            selections += edit.rangeStart() to edit.rangeEnd()
            node.setTextSelection(edit.rangeStart(), edit.rangeEnd())
          }
          true
        }
      }
    repeat(2) { traversal.traverseWordInFrameworkText(node, false, true, null) }
    // The end the selection began at stays the anchor and the cursor moves away from it, so the
    // field's own moves extend from the end the reading is going towards.
    assertEquals(2, selections.size)
    assertTrue(selections.all { (anchor, _) -> anchor == text.length })
    assertTrue(selections[1].second < selections[0].second)
  }

  @Test
  fun aSelectionCollapsedOnItsAnchorIsLeftToTheField() {
    val node = editText(0)
    val harness = harness(node)
    // One word forward selects the first word, and one word back collapses it onto the anchor.
    harness.traversal.traverseWordInFrameworkText(node, true, true, null)
    waitOutTheDelay()
    harness.said.clear()
    harness.traversal.traverseWordInFrameworkText(node, false, true, null)
    harness.traversal.cancelSelectionAnnouncement(node)
    waitOutTheDelay()
    // The field says the selection was cleared, so the word given up is not said here as well.
    assertTrue(harness.said.isEmpty())
  }
}
