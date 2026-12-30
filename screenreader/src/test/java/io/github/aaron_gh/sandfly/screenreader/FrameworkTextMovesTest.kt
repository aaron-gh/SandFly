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

import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.ACTION_NEXT_AT_MOVEMENT_GRANULARITY
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.ACTION_PREVIOUS_AT_MOVEMENT_GRANULARITY
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_CHARACTER
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_LINE
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_PARAGRAPH
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_WORD
import io.github.aaron_gh.sandfly.screenreader.FrameworkTextMoves.Records
import io.github.aaron_gh.sandfly.screenreader.FrameworkTextMoves.Records.Verdict
import io.github.aaron_gh.sandfly.utils.Performance.EventId
import io.github.aaron_gh.sandfly.utils.input.TextEventInterpretation
import io.github.aaron_gh.sandfly.utils.output.EmojiSpeech
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Moves through text the app moves through, spoken before the app makes them. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class FrameworkTextMovesTest {
  private val context = RuntimeEnvironment.getApplication()

  private class Spoken(val event: AccessibilityEvent, val interpretation: TextEventInterpretation) {
    val text: String
      get() = interpretation.traversedText.toString()
  }

  private val spoken = mutableListOf<Spoken>()
  private var stops = 0

  private val speaker =
    object : FrameworkTextMoves.Speaker {
      override fun canSpeak() = true

      override fun speak(
        event: AccessibilityEvent,
        node: AccessibilityNodeInfoCompat,
        interpretation: TextEventInterpretation,
        eventId: EventId?,
      ) {
        spoken.add(Spoken(event, interpretation))
      }

      override fun stop() {
        stops++
      }
    }

  private val moves = FrameworkTextMoves(context).apply { setSpeaker(speaker) }

  @After
  fun tearDown() {
    EmojiSpeech.setMode(context, EmojiSpeech.MODE_ENGINE)
  }

  private fun textView(nodeText: String) =
    AccessibilityNodeInfoCompat.wrap(AccessibilityNodeInfo.obtain()).apply {
      className = "android.widget.TextView"
      packageName = "com.example"
      text = nodeText
      movementGranularities = ALL_GRANULARITIES
    }

  private fun editText(nodeText: String, start: Int, end: Int = start) =
    AccessibilityNodeInfoCompat.wrap(AccessibilityNodeInfo.obtain()).apply {
      className = "android.widget.EditText"
      packageName = "com.example"
      text = nodeText
      isEditable = true
      isFocused = true
      movementGranularities = ALL_GRANULARITIES
      setTextSelection(start, end)
    }

  /** A text view whose selection SandFly cleared as it locked navigation to it. */
  private fun clearedTextView(nodeText: String) =
    textView(nodeText).also { moves.onSelectionCleared(listOf(it)) }

  private fun speak(
    node: AccessibilityNodeInfoCompat,
    granularity: Int,
    forward: Boolean,
    focus: AccessibilityNodeInfoCompat? = null,
    selectionMode: Boolean = false,
  ): FrameworkTextMoves.Move? {
    val move = moves.speakFirst(node, focus, granularity, forward, selectionMode, null)
    moves.onMoveDone(node, move, /* moved= */ true)
    return move
  }

  @Test
  fun theFirstMoveAfterTheSelectionIsClearedIsSpoken() {
    val node = clearedTextView("Hello, world!")
    assertNotNull(speak(node, MOVEMENT_GRANULARITY_WORD, forward = true))
    val first = spoken.single()
    assertEquals("Hello", first.text)
    assertEquals(TextEventInterpretation.SELECTION_TEXT_TRAVERSAL, first.interpretation.event)
    assertEquals(
      AccessibilityEvent.TYPE_VIEW_TEXT_TRAVERSED_AT_MOVEMENT_GRANULARITY,
      first.event.eventType,
    )
    assertEquals(0, first.event.fromIndex)
    assertEquals(5, first.event.toIndex)
    assertEquals(ACTION_NEXT_AT_MOVEMENT_GRANULARITY, first.event.action)
    assertEquals(MOVEMENT_GRANULARITY_WORD, first.event.movementGranularity)
    assertEquals("com.example", first.event.packageName)
  }

  @Test
  fun theFirstMoveBackStartsAtTheEnd() {
    val node = clearedTextView("Hello, world!")
    speak(node, MOVEMENT_GRANULARITY_WORD, forward = false)
    assertEquals("world", spoken.single().text)
    assertEquals(ACTION_PREVIOUS_AT_MOVEMENT_GRANULARITY, spoken.single().event.action)
  }

  @Test
  fun movesFollowThePositionAndRepeatAWordOnChangingDirection() {
    val node = clearedTextView("one two three")
    speak(node, MOVEMENT_GRANULARITY_WORD, forward = true)
    speak(node, MOVEMENT_GRANULARITY_WORD, forward = true)
    speak(node, MOVEMENT_GRANULARITY_WORD, forward = false)
    speak(node, MOVEMENT_GRANULARITY_WORD, forward = false)
    assertEquals(listOf("one", "two", "two", "one"), spoken.map { it.text })
  }

  @Test
  fun charactersAndParagraphsShareThePosition() {
    val node = clearedTextView("ab\ncd")
    speak(node, MOVEMENT_GRANULARITY_CHARACTER, forward = true)
    speak(node, MOVEMENT_GRANULARITY_PARAGRAPH, forward = true)
    speak(node, MOVEMENT_GRANULARITY_PARAGRAPH, forward = true)
    speak(node, MOVEMENT_GRANULARITY_CHARACTER, forward = false)
    assertEquals(listOf("a", "b", "cd", "d"), spoken.map { it.text })
  }

  @Test
  fun nothingIsSpokenAtTheEndOfTheText() {
    val node = clearedTextView("ab")
    speak(node, MOVEMENT_GRANULARITY_WORD, forward = true)
    assertNull(speak(node, MOVEMENT_GRANULARITY_WORD, forward = true))
    assertEquals(1, spoken.size)
  }

  @Test
  fun anUnknownPositionLeavesTheMoveToTheApp() {
    // No selection was cleared, so the app's position is its own.
    assertNull(speak(textView("Hello"), MOVEMENT_GRANULARITY_WORD, forward = true))
    assertTrue(spoken.isEmpty())
  }

  @Test
  fun aMoveSandFlyMadeItselfLeavesThePositionItMovedTo() {
    // SandFly moved the cursor over the word and said it, so the app's event for the move is not
    // said again, and the next word is worked out from the end of this one.
    val node = textView("ഞാൻ അവിടെ")
    moves.onCursorMovedSpoken(node, /* forward= */ true, MOVEMENT_GRANULARITY_WORD, 0, 3)
    assertEquals(3, moves.position(node))
  }

  @Test
  fun theSelectionEventOfAMoveInAnEditBoxIsNotSaidAgain() {
    val records = FrameworkTextMoves.Records<String>({ 0L })
    records.onSpoken(
      "box",
      FrameworkTextMoves.Records.Pending(
        "box", /* editing= */ true, /* forward= */ true, MOVEMENT_GRANULARITY_WORD, 3, 9, 9, 0L),
    )
    assertEquals(FrameworkTextMoves.Records.Verdict.SPOKEN, records.onSelection("box", 9, 9))
  }

  @Test
  fun theAppEventForAMoveSandFlyMadeIsNotSaidAgainWhateverShapeItComesIn() {
    // A field that reports the move as a selection over the word, rather than a cursor at its end,
    // as a Telegram client's own text editor does.
    val records = FrameworkTextMoves.Records<String>({ 0L })
    records.onSpoken(
      "box",
      FrameworkTextMoves.Records.Pending(
        "box", /* editing= */ true, /* forward= */ true, MOVEMENT_GRANULARITY_WORD, 3, 9, 9, 0L),
    )
    records.expectEcho("box", 3, 9, 9, 0L)
    assertEquals(FrameworkTextMoves.Records.Verdict.SPOKEN, records.onSelection("box", 3, 9))
  }

  @Test
  fun aTraversalEventForAMoveSandFlyMadeIsNotSaidAgain() {
    // A field that reports the move as a traversal at another granularity than the one asked for.
    val records = FrameworkTextMoves.Records<String>({ 0L })
    records.onSpoken(
      "box",
      FrameworkTextMoves.Records.Pending(
        "box", /* editing= */ false, /* forward= */ true, MOVEMENT_GRANULARITY_WORD, 3, 9, 9, 0L),
    )
    records.expectEcho("box", 3, 9, 9, 0L)
    assertEquals(
      FrameworkTextMoves.Records.Verdict.SPOKEN,
      records.onTraversed("box", /* forward= */ true, MOVEMENT_GRANULARITY_CHARACTER, 3, 9),
    )
  }

  @Test
  fun aSelectionEventAfterTheEchoIsSaid() {
    // One move is one echo: a selection the user makes next, from an arrow key or a braille
    // routing key, must not be swallowed by an echo left over from the move before it.
    val records = FrameworkTextMoves.Records<String>({ 0L })
    records.expectEcho("box", 3, 9, 9, 0L)
    assertEquals(FrameworkTextMoves.Records.Verdict.SPOKEN, records.onSelection("box", 9, 9))
    assertEquals(FrameworkTextMoves.Records.Verdict.NOT_SPOKEN, records.onSelection("box", 9, 12))
  }

  @Test
  fun anEventAfterTheEchoHasExpiredIsSaid() {
    var now = 0L
    val records = FrameworkTextMoves.Records<String>({ now })
    records.expectEcho("box", 3, 9, 9, now)
    now = 3_001L
    assertEquals(FrameworkTextMoves.Records.Verdict.NOT_SPOKEN, records.onSelection("box", 9, 9))
  }

  @Test
  fun aSnappedCursorIsReportedAsCorrected() {
    // The field kept the cursor where it was, so its event reports a move other than the one spoken
    // first, and that is what CORRECTED is for.
    val records = FrameworkTextMoves.Records<String>({ 0L })
    records.onSpoken(
      "box",
      FrameworkTextMoves.Records.Pending(
        "box", /* editing= */ true, /* forward= */ true, MOVEMENT_GRANULARITY_WORD, 3, 9, 9, 0L),
    )
    records.expectEcho("box", 3, 9, 9, 0L)
    assertEquals(FrameworkTextMoves.Records.Verdict.CORRECTED, records.onSelection("box", 6, 6))
  }

  @Test
  fun aMoveNotSpokenFirstLeavesThePositionUnknownUntilItsEvent() {
    val node = clearedTextView("one two")
    moves.onCursorSet(node)
    assertNull(speak(node, MOVEMENT_GRANULARITY_WORD, forward = true))
    assertNull(speak(node, MOVEMENT_GRANULARITY_WORD, forward = true))
    assertTrue(spoken.isEmpty())
  }

  @Test
  fun aSurrogatePairIsSpokenAsTheAppsEventIsSpoken() {
    // The traversal event for a character is spoken as its first UTF-16 unit.
    val text = "𝐀b"
    val node = clearedTextView(text)
    val move = speak(node, MOVEMENT_GRANULARITY_CHARACTER, forward = true)!!
    assertEquals(0, move.start)
    assertEquals(2, move.end)
    assertEquals(text.substring(0, 1), spoken.single().text)
    speak(node, MOVEMENT_GRANULARITY_CHARACTER, forward = true)
    assertEquals("b", spoken.last().text)
  }

  @Test
  fun anEmojiCharacterIsLeftToTheAppWhenSandFlyNamesEmoji() {
    EmojiSpeech.setMode(context, EmojiSpeech.MODE_NAMES)
    val node = clearedTextView("😀a")
    assertNull(speak(node, MOVEMENT_GRANULARITY_CHARACTER, forward = true))
  }

  @Test
  fun wordsAreLeftToTheAppWhenSandFlyStopsOnEmojiWords() {
    EmojiSpeech.setMode(context, EmojiSpeech.MODE_NAMES)
    val node = clearedTextView("hi 😀 there")
    assertNull(speak(node, MOVEMENT_GRANULARITY_WORD, forward = true))
  }

  @Test
  fun wordsSplitByDictionaryAreLeftToTheApp() {
    val node = clearedTextView("中文字")
    assertNotNull(speak(node, MOVEMENT_GRANULARITY_CHARACTER, forward = true))
    assertNull(speak(node, MOVEMENT_GRANULARITY_WORD, forward = true))
    // The app's position is then learned from its event before more is spoken first.
    assertNull(speak(node, MOVEMENT_GRANULARITY_CHARACTER, forward = true))
  }

  @Test
  fun linesAreLeftToTheApp() {
    val node = clearedTextView("one\ntwo")
    assertNull(speak(node, MOVEMENT_GRANULARITY_LINE, forward = true))
  }

  @Test
  fun selectionModeIsLeftToTheApp() {
    val node = clearedTextView("one two")
    assertNull(speak(node, MOVEMENT_GRANULARITY_WORD, forward = true, selectionMode = true))
  }

  @Test
  fun passwordsAreLeftToTheApp() {
    val node = clearedTextView("secret").apply { isPassword = true }
    assertNull(speak(node, MOVEMENT_GRANULARITY_CHARACTER, forward = true))
  }

  @Test
  fun textSpokenFromItsDescriptionIsLeftToTheApp() {
    val node = clearedTextView("one two").apply { contentDescription = "other" }
    assertNull(speak(node, MOVEMENT_GRANULARITY_WORD, forward = true))
  }

  @Test
  fun aGranularityTheNodeLacksIsLeftToTheApp() {
    val node =
      clearedTextView("one two").apply {
        movementGranularities = MOVEMENT_GRANULARITY_CHARACTER
      }
    assertNull(speak(node, MOVEMENT_GRANULARITY_WORD, forward = true))
  }

  @Test
  fun anEditTextMovesFromItsCursorAsACursorMove() {
    val field = editText("one two", 3)
    assertNotNull(speak(field, MOVEMENT_GRANULARITY_WORD, forward = true, focus = field))
    val move = spoken.single()
    assertEquals(
      TextEventInterpretation.SELECTION_MOVE_CURSOR_NO_SELECTION,
      move.interpretation.event,
    )
    // From the cursor to the end of the word, as the field's cursor move reports it.
    assertEquals(" two", move.text)
    assertEquals(AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED, move.event.eventType)
    assertEquals(7, move.event.fromIndex)
    assertEquals(7, move.event.toIndex)
    // So that the end of the field is said.
    assertEquals(7, move.event.itemCount)
  }

  @Test
  fun anEditTextMovesBackByCharacterFromItsCursor() {
    val field = editText("abc", 2)
    speak(field, MOVEMENT_GRANULARITY_CHARACTER, forward = false, focus = field)
    assertEquals("b", spoken.single().text)
    assertEquals(1, spoken.single().event.toIndex)
  }

  @Test
  fun anEditTextNeedsItsCursorReadForTheMove() {
    val field = editText("one two", 3)
    assertNull(speak(field, MOVEMENT_GRANULARITY_WORD, forward = true, focus = null))
  }

  @Test
  fun anEditTextWithASelectionIsLeftToTheApp() {
    val field = editText("one two", 0, 3)
    assertNull(speak(field, MOVEMENT_GRANULARITY_WORD, forward = true, focus = field))
  }

  @Test
  fun anEditTextShowingItsHintIsLeftToTheApp() {
    val field = editText("Search", 0).apply { isShowingHintText = true }
    assertNull(speak(field, MOVEMENT_GRANULARITY_WORD, forward = true, focus = field))
  }

  @Test
  fun aMoveTheAppDidNotMakeStopsItsSpeechAndSpeakingFirst() {
    val node = clearedTextView("one two")
    val move = moves.speakFirst(node, null, MOVEMENT_GRANULARITY_WORD, true, false, null)
    moves.onMoveDone(node, move, /* moved= */ false)
    assertEquals(1, stops)
    assertNull(speak(node, MOVEMENT_GRANULARITY_WORD, forward = true))
  }

  @Test
  fun thePositionIsGivenOnceKnown() {
    val node = textView("one two")
    assertEquals(-1, moves.position(node))
    moves.onSelectionCleared(listOf(node))
    assertEquals(-1, moves.position(node))
    speak(node, MOVEMENT_GRANULARITY_WORD, forward = true)
    assertEquals(3, moves.position(node))
    moves.onCursorSet(node)
    assertEquals(-1, moves.position(node))
  }

  @Test
  fun clearingForgetsThePositions() {
    val node = clearedTextView("one two")
    moves.clear()
    assertNull(speak(node, MOVEMENT_GRANULARITY_WORD, forward = true))
  }

  // The positions and events, followed for any kind of node.

  private var now = 1000L
  private val records = Records<String> { now }

  private fun spokenMove(
    node: String,
    start: Int,
    end: Int,
    forward: Boolean = true,
    editing: Boolean = false,
    granularity: Int = MOVEMENT_GRANULARITY_WORD,
  ) {
    records.onSpoken(
      node,
      Records.Pending(
        node,
        editing,
        forward,
        granularity,
        start,
        end,
        if (forward) end else start,
        now,
      ),
    )
  }

  @Test
  fun theEventOfAMoveSpokenFirstIsNotSpokenAgain() {
    records.setNoPosition("a")
    spokenMove("a", 0, 3)
    assertEquals(3, records.position("a"))
    assertEquals(Verdict.SPOKEN, records.onTraversed("a", true, MOVEMENT_GRANULARITY_WORD, 0, 3))
    // The event is used once.
    assertEquals(Verdict.NOT_SPOKEN, records.onTraversed("a", true, MOVEMENT_GRANULARITY_WORD, 0, 3))
  }

  @Test
  fun anotherMoveIsSpokenFromTheEventAndEndsSpeakingFirst() {
    records.setNoPosition("a")
    spokenMove("a", 0, 3)
    assertEquals(
      Verdict.CORRECTED,
      records.onTraversed("a", true, MOVEMENT_GRANULARITY_WORD, 0, 4),
    )
    assertEquals(Records.UNKNOWN, records.position("a"))
  }

  @Test
  fun eventsOfOtherNodesAreNotMatched() {
    records.setNoPosition("a")
    spokenMove("a", 0, 3)
    assertEquals(
      Verdict.NOT_SPOKEN,
      records.onTraversed("b", true, MOVEMENT_GRANULARITY_WORD, 0, 3),
    )
    assertEquals(Verdict.SPOKEN, records.onTraversed("a", true, MOVEMENT_GRANULARITY_WORD, 0, 3))
  }

  @Test
  fun fastMovesMatchTheirEventsInOrder() {
    records.setNoPosition("a")
    spokenMove("a", 0, 3)
    spokenMove("a", 4, 7)
    spokenMove("a", 4, 7, forward = false)
    assertEquals(4, records.position("a"))
    assertEquals(Verdict.SPOKEN, records.onTraversed("a", true, MOVEMENT_GRANULARITY_WORD, 0, 3))
    assertEquals(Verdict.SPOKEN, records.onTraversed("a", true, MOVEMENT_GRANULARITY_WORD, 4, 7))
    assertEquals(Verdict.SPOKEN, records.onTraversed("a", false, MOVEMENT_GRANULARITY_WORD, 4, 7))
  }

  @Test
  fun aMissingEventOfAnEarlierMoveIsNotWaitedFor() {
    records.setNoPosition("a")
    spokenMove("a", 0, 3)
    spokenMove("a", 4, 7)
    assertEquals(Verdict.SPOKEN, records.onTraversed("a", true, MOVEMENT_GRANULARITY_WORD, 4, 7))
    assertEquals(Verdict.NOT_SPOKEN, records.onTraversed("a", true, MOVEMENT_GRANULARITY_WORD, 0, 3))
  }

  @Test
  fun aDifferentGranularityOrDirectionDoesNotMatch() {
    records.setNoPosition("a")
    spokenMove("a", 0, 1, granularity = MOVEMENT_GRANULARITY_CHARACTER)
    assertEquals(
      Verdict.CORRECTED,
      records.onTraversed("a", false, MOVEMENT_GRANULARITY_CHARACTER, 0, 1),
    )
  }

  @Test
  fun oldMovesAreNotWaitedFor() {
    records.setNoPosition("a")
    spokenMove("a", 0, 3)
    now += 5000
    assertEquals(Verdict.NOT_SPOKEN, records.onTraversed("a", true, MOVEMENT_GRANULARITY_WORD, 0, 3))
  }

  @Test
  fun anEditTextsCursorMoveAndTraversalAreBothLeftOut() {
    spokenMove("field", 3, 7, editing = true)
    assertEquals(Verdict.SPOKEN, records.onSelection("field", 7, 7))
    assertEquals(
      Verdict.SPOKEN,
      records.onTraversed("field", true, MOVEMENT_GRANULARITY_WORD, 3, 7),
    )
    // A later cursor move, such as from typing, is the app's.
    assertEquals(Verdict.NOT_SPOKEN, records.onSelection("field", 8, 8))
  }

  @Test
  fun anEditTextsCursorElsewhereIsSpokenFromTheEvent() {
    spokenMove("field", 3, 7, editing = true)
    assertEquals(Verdict.CORRECTED, records.onSelection("field", 8, 8))
    assertEquals(
      Verdict.NOT_SPOKEN,
      records.onTraversed("field", true, MOVEMENT_GRANULARITY_WORD, 3, 8),
    )
  }

  @Test
  fun selectionEventsOfOtherTextAreNotMatched() {
    records.setNoPosition("a")
    spokenMove("a", 0, 3)
    assertEquals(Verdict.NOT_SPOKEN, records.onSelection("a", 3, 3))
    assertEquals(Verdict.SPOKEN, records.onTraversed("a", true, MOVEMENT_GRANULARITY_WORD, 0, 3))
  }

  @Test
  fun thePositionIsLearnedFromTheEventOfAMoveNotSpokenFirst() {
    records.onUnspokenMove("a")
    assertEquals(Records.UNKNOWN, records.position("a"))
    assertEquals(Verdict.NOT_SPOKEN, records.onTraversed("a", true, MOVEMENT_GRANULARITY_WORD, 4, 7))
    assertEquals(7, records.position("a"))
    records.onUnspokenMove("a")
    records.onTraversed("a", false, MOVEMENT_GRANULARITY_WORD, 4, 7)
    assertEquals(4, records.position("a"))
  }

  @Test
  fun thePositionWaitsForTheEventsOfAllMovesNotSpokenFirst() {
    records.onUnspokenMove("a")
    records.onUnspokenMove("a")
    records.onTraversed("a", true, MOVEMENT_GRANULARITY_WORD, 0, 3)
    assertEquals(Records.UNKNOWN, records.position("a"))
    records.onTraversed("a", true, MOVEMENT_GRANULARITY_WORD, 4, 7)
    assertEquals(7, records.position("a"))
  }

  @Test
  fun aMoveNoOneAskedForMakesThePositionUnknown() {
    records.setNoPosition("a")
    assertEquals(Records.NO_POSITION, records.position("a"))
    // Such as the event of a move made before the selection was cleared.
    records.onTraversed("a", true, MOVEMENT_GRANULARITY_WORD, 0, 3)
    assertEquals(Records.UNKNOWN, records.position("a"))
  }

  @Test
  fun eventsOfMovesBeforeTheCursorWasSetDoNotTellThePosition() {
    records.onUnspokenMove("a")
    records.forget("a")
    records.onTraversed("a", true, MOVEMENT_GRANULARITY_WORD, 0, 3)
    assertEquals(Records.UNKNOWN, records.position("a"))
    records.onUnspokenMove("a")
    records.onTraversed("a", true, MOVEMENT_GRANULARITY_WORD, 4, 7)
    assertEquals(7, records.position("a"))
  }

  @Test
  fun aFailedSpokenMoveEndsSpeakingFirst() {
    records.setNoPosition("a")
    spokenMove("a", 0, 3)
    records.onSpokenMoveFailed("a")
    assertEquals(Records.UNKNOWN, records.position("a"))
    assertEquals(Verdict.NOT_SPOKEN, records.onTraversed("a", true, MOVEMENT_GRANULARITY_WORD, 0, 3))
    // Until navigation is locked to the item again.
    records.clear()
    records.setNoPosition("a")
    assertEquals(Records.NO_POSITION, records.position("a"))
  }

  @Test
  fun recordsAreBounded() {
    for (i in 0 until 100) {
      records.setNoPosition("node$i")
      spokenMove("node$i", 0, 3)
    }
    assertEquals(Records.UNKNOWN, records.position("node0"))
    assertEquals(3, records.position("node99"))
    assertEquals(
      Verdict.NOT_SPOKEN,
      records.onTraversed("node0", true, MOVEMENT_GRANULARITY_WORD, 0, 3),
    )
    assertEquals(
      Verdict.SPOKEN,
      records.onTraversed("node99", true, MOVEMENT_GRANULARITY_WORD, 0, 3),
    )
  }

  private companion object {
    const val ALL_GRANULARITIES =
      MOVEMENT_GRANULARITY_CHARACTER or
        MOVEMENT_GRANULARITY_WORD or
        MOVEMENT_GRANULARITY_LINE or
        MOVEMENT_GRANULARITY_PARAGRAPH
  }
}
