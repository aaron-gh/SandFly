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

package io.github.aaron_gh.sandfly.screenreader.report

import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.utils.input.TextEventInterpretation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The notes of the Text navigation log in problem reports (#892). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TextMoveNotesTest {
  private fun paragraph() =
    AccessibilityNodeInfoCompat.wrap(AccessibilityNodeInfo.obtain()).apply {
      className = "android.widget.TextView"
      packageName = "com.gsmarena.android"
      text = "Also, something unavoidable with clip-on buds is sound leakage."
      movementGranularities =
        AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_CHARACTER or
          AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_WORD
      isVisibleToUser = true
      isAccessibilityFocused = true
    }

  @Test
  fun moveNote_namesTheItemAndWhoMoved_withLengthsNotTexts() {
    assertEquals(
      "WORD next by the app: moved. Item 1 of 1: android.widget.TextView in " +
        "com.gsmarena.android, granularities 3, text 63, description 0",
      TextMoveNotes.moveNote("WORD", true, paragraph(), 0, 1, "the app", true),
    )
  }

  @Test
  fun moveNote_namesStatesThatChangeWhoMoves() {
    val node =
      paragraph().apply {
        contentDescription = "Paragraph"
        isFocusable = true
        isFocused = true
        isAccessibilityFocused = false
        isVisibleToUser = false
      }
    assertEquals(
      "CHARACTER previous by SandFly: not moved. Item 2 of 3: android.widget.TextView in " +
        "com.gsmarena.android, granularities 3, text 63, description 9, input focus, " +
        "no accessibility focus, not visible",
      TextMoveNotes.moveNote("CHARACTER", false, node, 1, 3, "SandFly", false),
    )
  }

  @Test
  fun appEventNote_givesIndicesCountsAndOutcome() {
    assertEquals(
      "TYPE_VIEW_TEXT_TRAVERSED_AT_MOVEMENT_GRANULARITY from com.gsmarena.android, class " +
        "android.widget.TextView, granularity 2, next, 6-15, item count 0, event text 63: " +
        "interpreted as not spoken: Text is empty.",
      TextMoveNotes.appEventNote(
        AccessibilityEvent.TYPE_VIEW_TEXT_TRAVERSED_AT_MOVEMENT_GRANULARITY,
        "com.gsmarena.android",
        "android.widget.TextView",
        AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_WORD,
        AccessibilityNodeInfoCompat.ACTION_NEXT_AT_MOVEMENT_GRANULARITY,
        6,
        15,
        0,
        63,
        "interpreted as " +
          TextMoveNotes.outcomeOf(
            TextEventInterpretation(
                AccessibilityEvent.TYPE_VIEW_TEXT_TRAVERSED_AT_MOVEMENT_GRANULARITY
              )
              .setInvalid("Text is empty.")
          ),
      ),
    )
  }

  @Test
  fun outcomeOf_namesTheInterpretation() {
    assertEquals(
      "SELECTION_TEXT_TRAVERSAL",
      TextMoveNotes.outcomeOf(
        TextEventInterpretation(TextEventInterpretation.SELECTION_TEXT_TRAVERSAL)
      ),
    )
    assertEquals("nothing", TextMoveNotes.outcomeOf(null))
  }

  @Test
  fun isNoted_traversalsAlways_selectionsOnlySoonAfterAMove() {
    val traversed = AccessibilityEvent.TYPE_VIEW_TEXT_TRAVERSED_AT_MOVEMENT_GRANULARITY
    val selection = AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED
    assertTrue(TextMoveNotes.isNoted(traversed, 100_000, 0))
    assertTrue(TextMoveNotes.isNoted(selection, 10_500, 10_000))
    assertFalse(
      TextMoveNotes.isNoted(
        selection,
        10_001 + TextMoveNotes.SELECTION_EVENT_WINDOW_MS,
        10_000,
      )
    )
    assertFalse(TextMoveNotes.isNoted(selection, 9_000, 10_000))
    assertFalse(TextMoveNotes.isNoted(AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED, 10_100, 10_000))
  }
}
