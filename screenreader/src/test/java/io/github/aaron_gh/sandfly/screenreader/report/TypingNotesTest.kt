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
import io.github.aaron_gh.sandfly.utils.Performance
import io.github.aaron_gh.sandfly.utils.Performance.EventId
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The notes of the Typing log in problem reports (#1101, #1113). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TypingNotesTest {
  @Before
  fun setUp() {
    TypingNotes.reset()
    ReportNotes.typing.clear()
  }

  @After
  fun tearDown() {
    TypingNotes.reset()
    ReportNotes.typing.clear()
  }

  private fun deletion(packageName: String = "com.komorebi.memo"): AccessibilityEvent =
    AccessibilityEvent(AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED).apply {
      this.packageName = packageName
      className = "android.widget.EditText"
      beforeText = "Привет мир"
      text.add("Привет ми")
      fromIndex = 9
      removedCount = 1
      addedCount = 0
    }

  @Test
  fun changeNote_givesCountsAndLengthsNotTexts() {
    assertEquals(
      "Text change from com.komorebi.memo, class android.widget.EditText, from 9, removed 1, " +
        "added 0, before 10, text 9 in 1 item, description 0: TEXT_REMOVE",
      TypingNotes.changeNote(
        "com.komorebi.memo",
        "android.widget.EditText",
        9,
        1,
        0,
        10,
        1,
        9,
        0,
        false,
        "TEXT_REMOVE",
      ),
    )
  }

  @Test
  fun changeNote_namesPasswordsAndMissingBeforeText() {
    assertEquals(
      "Text change from no package, class none, from 0, removed 0, added 1, before none, " +
        "text 1 in 2 items, description 4, password: dropped, its item is not visible",
      TypingNotes.changeNote(
        null,
        null,
        0,
        0,
        1,
        -1,
        2,
        1,
        4,
        true,
        "dropped, its item is not visible",
      ),
    )
  }

  @Test
  fun speechNote_quotesSpeechThatIsNotInTheField() {
    assertEquals(
      "Said 120 ms after it, for TYPE_WINDOW_CONTENT_CHANGED from com.tiflo.keyboard, class " +
        "android.view.View, content change types 4: \"memo\"",
      TypingNotes.speechNote(
        120,
        "TYPE_WINDOW_CONTENT_CHANGED",
        "com.tiflo.keyboard, class android.view.View, content change types 4",
        "memo",
        listOf("Привет мир", "Привет ми"),
        false,
      ),
    )
  }

  @Test
  fun speechNote_givesTheLengthOfTheField_sText() {
    assertEquals(
      "Said 5 ms after it, for TYPE_VIEW_TEXT_CHANGED: 1 character, in the field's text",
      TypingNotes.speechNote(
        5,
        "TYPE_VIEW_TEXT_CHANGED",
        null,
        "р",
        listOf("Привет мир", "Привет ми"),
        false,
      ),
    )
    assertEquals(
      "Said 5 ms after it, for no event: 6 characters, in the field's text",
      TypingNotes.speechNote(5, null, null, " ПРИВЕТ ", listOf("Привет мир"), false),
    )
  }

  @Test
  fun speechNote_givesOnlyLengthsWithAPasswordFocusedOrForLongSpeech() {
    assertEquals(
      "Said 0 ms after it, for TYPE_VIEW_TEXT_CHANGED: 4 characters, password focused",
      TypingNotes.speechNote(0, "TYPE_VIEW_TEXT_CHANGED", null, "memo", emptyList(), true),
    )
    val long = "x".repeat(TypingNotes.MAX_QUOTED + 1)
    assertEquals(
      "Said 0 ms after it, for TYPE_VIEW_FOCUSED: 41 characters",
      TypingNotes.speechNote(0, "TYPE_VIEW_FOCUSED", null, long, emptyList(), false),
    )
    assertEquals(
      "Said 0 ms after it, for TYPE_VIEW_FOCUSED: nothing",
      TypingNotes.speechNote(0, "TYPE_VIEW_FOCUSED", null, " ", emptyList(), false),
    )
  }

  @Test
  fun isInWindow_coversTheTwoSecondsAfterAChange() {
    assertTrue(TypingNotes.isInWindow(1000, 1000))
    assertTrue(TypingNotes.isInWindow(1000 + TypingNotes.SPEECH_WINDOW_MS, 1000))
    assertFalse(TypingNotes.isInWindow(1001 + TypingNotes.SPEECH_WINDOW_MS, 1000))
    assertFalse(TypingNotes.isInWindow(999, 1000))
  }

  @Test
  fun aDeletionAndItsSpeech_areNotedWithTheEventTheSpeechIsFor() {
    val event = deletion()
    val eventId =
      EventId(
        event.eventTime,
        Performance.EVENT_TYPE_ACCESSIBILITY,
        AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED,
      )
    TypingNotes.onEvent(event, eventId)
    TypingNotes.onTextChange(event, "TEXT_REMOVE")
    TypingNotes.onSpeech(eventId, "р", passwordFocused = false)
    TypingNotes.onSpeech(null, "memo", passwordFocused = false)

    val lines = ReportNotes.typing.read()!!.lines().map { it.substringAfter(' ').substringAfter(' ') }
    assertEquals(
      listOf(
        "Text change from com.komorebi.memo, class android.widget.EditText, from 9, removed 1, " +
          "added 0, before 10, text 9 in 1 item, description 0: TEXT_REMOVE",
        "Said 0 ms after it, for TYPE_VIEW_TEXT_CHANGED from com.komorebi.memo, class " +
          "android.widget.EditText: 1 character, in the field's text",
        "Said 0 ms after it, for no event: \"memo\"",
      ),
      lines.map { it.replace(Regex("Said \\d+ ms"), "Said 0 ms") },
    )
  }

  @Test
  fun typingInSandFly_isLeftOut_andEndsTheNotesOfSpeech() {
    TypingNotes.onTextChange(deletion(), "TEXT_REMOVE")
    ReportNotes.typing.clear()

    TypingNotes.onTextChange(deletion("io.github.aaron_gh.sandfly"), "TEXT_REMOVE")
    TypingNotes.onSpeech(null, "memo", passwordFocused = false)

    assertNull(ReportNotes.typing.read())
  }

  @Test
  fun otherEvents_areLeftOut() {
    val event =
      AccessibilityEvent(AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED).apply {
        packageName = "com.komorebi.memo"
      }
    TypingNotes.onTextChange(event, "SELECTION_MOVE_CURSOR_NO_SELECTION")
    TypingNotes.onSpeech(null, "memo", passwordFocused = false)

    assertNull(ReportNotes.typing.read())
  }
}
