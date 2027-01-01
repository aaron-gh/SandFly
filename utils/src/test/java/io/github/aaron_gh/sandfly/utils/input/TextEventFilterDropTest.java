/*
 * Copyright 2026 Backtalk contributors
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

package io.github.aaron_gh.sandfly.utils.input;

import static org.junit.Assert.assertEquals;
import static org.robolectric.Shadows.shadowOf;

import android.os.SystemClock;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.EditText;
import io.github.aaron_gh.sandfly.utils.PerformActionUtils;
import io.github.aaron_gh.sandfly.utils.monitor.RecentUserInput;
import io.github.aaron_gh.sandfly.utils.monitor.VoiceActionDelegate;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowSystemClock;

/** Which text changes that come straight after another one are still sent on. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class TextEventFilterDropTest {
  private static final long START = 10_000;

  private final List<TextEventInterpretation> sent = new ArrayList<>();
  private TextEventFilter filter;

  @Before
  public void setUp() {
    filter =
        new TextEventFilter(
            RuntimeEnvironment.getApplication(),
            /* textCursorTracker= */ null,
            new TextEventHistory());
    filter.addListener(interpretation -> sent.add(interpretation.interpretation));
  }

  private void change(long time, String initialWord) {
    change(time, TextEventInterpretation.TEXT_ADD, initialWord);
  }

  private void change(long time, int kind, String initialWord) {
    AccessibilityEvent event = AccessibilityEvent.obtain(AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED);
    event.setEventTime(time);
    event.setPackageName("app");
    TextEventInterpretation interpretation = new TextEventInterpretation(kind);
    interpretation.setInitialWord(initialWord);
    filter.filterAndSendInterpretation(event, /* eventId= */ null, interpretation);
  }

  /** A selection change in a focused field, which SandFly speaks unless it drops it. */
  private void selection(long time, int eventType, int kind) {
    AccessibilityEvent event = AccessibilityEvent.obtain(eventType);
    event.setEventTime(time);
    event.setPackageName("app");
    AccessibilityNodeInfo field =
        new EditText(RuntimeEnvironment.getApplication()).createAccessibilityNodeInfo();
    field.setFocused(true);
    field.setEditable(true);
    shadowOf(event).setSourceNode(field);
    filter.filterAndSendInterpretation(
        event, /* eventId= */ null, new TextEventInterpretation(kind));
  }

  @Test
  public void cursorMoveIsDroppedWhileTheKeyboardSpeaksTyping() {
    filter.setOnScreenKeyboardEchoSuppressor(() -> true);
    selection(
        START,
        AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED,
        TextEventInterpretation.SELECTION_MOVE_CURSOR_NO_SELECTION);
    assertEquals(0, sent.size());
  }

  @Test
  public void cursorMoveIsSentWhileTheKeyboardDoesNotSpeakTyping() {
    filter.setOnScreenKeyboardEchoSuppressor(() -> false);
    selection(
        START,
        AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED,
        TextEventInterpretation.SELECTION_MOVE_CURSOR_NO_SELECTION);
    assertEquals(1, sent.size());
  }

  @Test
  public void traversalIsSentWhileTheKeyboardSpeaksTyping() {
    filter.setOnScreenKeyboardEchoSuppressor(() -> true);
    selection(
        START,
        AccessibilityEvent.TYPE_VIEW_TEXT_TRAVERSED_AT_MOVEMENT_GRANULARITY,
        TextEventInterpretation.SELECTION_TEXT_TRAVERSAL);
    assertEquals(1, sent.size());
  }

  @Test
  public void selectAllBySandFlyIsSentWhileTheKeyboardSpeaksTyping() {
    filter.setOnScreenKeyboardEchoSuppressor(() -> true);
    selection(
        START,
        AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED,
        TextEventInterpretation.SELECTION_SELECT_ALL);
    assertEquals(1, sent.size());
  }

  @Test
  public void removalIsDroppedWhileTheKeyboardSpeaksTyping() {
    filter.setOnScreenKeyboardEchoSuppressor(() -> true);
    change(START, TextEventInterpretation.TEXT_REMOVE, "");
    change(START + 500, TextEventInterpretation.TEXT_REPLACE, "");
    assertEquals(0, sent.size());
  }

  @Test
  public void removalIsSentWhileTheKeyboardDoesNotSpeakTyping() {
    filter.setOnScreenKeyboardEchoSuppressor(() -> false);
    change(START, TextEventInterpretation.TEXT_REMOVE, "");
    assertEquals(1, sent.size());
  }

  @Test
  public void physicalKeyboardRemovalIsSentWhileTheKeyboardSpeaksTyping() {
    filter.setOnScreenKeyboardEchoSuppressor(() -> true);
    filter.setLastKeyEventTime(START - 10);
    change(START, TextEventInterpretation.TEXT_REMOVE, "");
    assertEquals(1, sent.size());
  }

  @Test
  public void cursorMoveIsDroppedWhileTheHandwritingKeyboardIsOpen() {
    filter.setEchoSuppressor(time -> true);
    selection(
        START,
        AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED,
        TextEventInterpretation.SELECTION_MOVE_CURSOR_WITH_SELECTION);
    assertEquals(0, sent.size());
  }

  @Test
  public void cursorMoveBySandFlyIsSentWhileTheHandwritingKeyboardIsOpen() {
    filter.setEchoSuppressor(time -> true);
    // A move by the reading control that a gesture of the handwriting keyboard ran.
    PerformActionUtils.setLastActionOutsideKeyboard(START - 100);
    try {
      selection(
          START,
          AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED,
          TextEventInterpretation.SELECTION_MOVE_CURSOR_NO_SELECTION);
      assertEquals(1, sent.size());
      // Later moves are the keyboard's own, which it says itself.
      selection(
          START + 2_000,
          AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED,
          TextEventInterpretation.SELECTION_MOVE_CURSOR_NO_SELECTION);
      assertEquals(1, sent.size());
    } finally {
      PerformActionUtils.setLastActionOutsideKeyboard(Long.MIN_VALUE / 2);
    }
  }

  @Test
  public void removalIsDroppedWhileTheHandwritingKeyboardIsOpen() {
    filter.setEchoSuppressor(time -> true);
    change(START, TextEventInterpretation.TEXT_REMOVE, "");
    change(START + 500, TextEventInterpretation.TEXT_CLEAR, "");
    assertEquals(0, sent.size());
  }

  @Test
  public void removalIsSentWhileTheHandwritingKeyboardIsClosed() {
    filter.setEchoSuppressor(time -> false);
    change(START, TextEventInterpretation.TEXT_REMOVE, "");
    assertEquals(1, sent.size());
  }

  @Test
  public void physicalKeyboardRemovalIsSentWhileTheHandwritingKeyboardIsOpen() {
    filter.setEchoSuppressor(time -> true);
    filter.setLastKeyEventTime(START - 10);
    change(START, TextEventInterpretation.TEXT_REMOVE, "");
    assertEquals(1, sent.size());
  }

  @Test
  public void changeOfTextSandFlySpokeIsDropped() {
    filter.setTextChangeSuppressor(time -> time == START);
    change(START, TextEventInterpretation.TEXT_ADD, "");
    change(START + 500, TextEventInterpretation.TEXT_REPLACE, "");
    assertEquals(1, sent.size());
    assertEquals(TextEventInterpretation.TEXT_REPLACE, sent.get(0).getEvent());
  }

  /** A change of [added] and [removed] characters in a field, a password field when [password]. */
  private void passwordChange(long time, boolean password, int added, int removed) {
    AccessibilityEvent event = AccessibilityEvent.obtain(AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED);
    event.setEventTime(time);
    event.setPackageName("app");
    event.setPassword(password);
    event.setAddedCount(added);
    event.setRemovedCount(removed);
    filter.filterAndSendInterpretation(
        event,
        /* eventId= */ null,
        new TextEventInterpretation(
            removed > 0 && added == 0
                ? TextEventInterpretation.TEXT_REMOVE
                : TextEventInterpretation.TEXT_ADD));
  }

  /** A cursor move over [traversed] in a focused field, a password field when [password]. */
  private void passwordMove(long time, boolean password, String traversed) {
    AccessibilityEvent event =
        AccessibilityEvent.obtain(AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED);
    event.setEventTime(time);
    event.setPackageName("app");
    event.setPassword(password);
    AccessibilityNodeInfo field =
        new EditText(RuntimeEnvironment.getApplication()).createAccessibilityNodeInfo();
    field.setFocused(true);
    field.setEditable(true);
    shadowOf(event).setSourceNode(field);
    TextEventInterpretation interpretation =
        new TextEventInterpretation(TextEventInterpretation.SELECTION_MOVE_CURSOR_NO_SELECTION);
    interpretation.setTraversedText(traversed);
    filter.filterAndSendInterpretation(event, /* eventId= */ null, interpretation);
  }

  @Test
  public void passwordCharacterIsDroppedWhileTheSandFlyKeyboardSaysIt() {
    filter.setPasswordCharacterSuppressor(() -> true);
    passwordChange(START, /* password= */ true, /* added= */ 1, /* removed= */ 0);
    passwordChange(START + 1000, /* password= */ true, /* added= */ 0, /* removed= */ 1);
    passwordChange(START + 2000, /* password= */ true, /* added= */ 1, /* removed= */ 1);
    passwordMove(START + 3000, /* password= */ true, "\u2022");
    assertEquals(0, sent.size());
  }

  @Test
  public void passwordCharacterIsSentWhileTheSandFlyKeyboardDoesNotSayIt() {
    filter.setPasswordCharacterSuppressor(() -> false);
    passwordChange(START, /* password= */ true, /* added= */ 1, /* removed= */ 0);
    passwordMove(START + 1000, /* password= */ true, "\u2022");
    assertEquals(2, sent.size());
  }

  @Test
  public void longerPasswordChangesAndOtherFieldsAreSent() {
    filter.setPasswordCharacterSuppressor(() -> true);
    // Pasted text and a move over more than one character, which the keyboard doesn't say.
    passwordChange(START, /* password= */ true, /* added= */ 8, /* removed= */ 0);
    passwordMove(START + 1000, /* password= */ true, "\u2022\u2022\u2022");
    // A field that isn't a password field.
    passwordChange(START + 2000, /* password= */ false, /* added= */ 1, /* removed= */ 0);
    passwordMove(START + 3000, /* password= */ false, "a");
    assertEquals(4, sent.size());
  }

  @Test
  public void changeSoonAfterAnotherIsDropped() {
    change(START, "");
    change(START + 50, "");
    assertEquals(1, sent.size());
  }

  @Test
  public void wordEndingChangeAfterACorrectionIsKept() {
    change(START, "");
    change(START + 50, "non-normal ");
    assertEquals(2, sent.size());
    assertEquals("non-normal ", sent.get(1).getInitialWord().toString());
  }

  @Test
  public void secondWordEndingChangeIsDropped() {
    change(START, "hello ");
    change(START + 50, "hello ");
    assertEquals(1, sent.size());
  }

  /** Makes an app record the microphone outside a call when [recording]. */
  private void recordOutsideCall(boolean recording) {
    filter.setVoiceActionDelegate(
        new VoiceActionDelegate() {
          @Override
          public boolean isMicrophoneActiveOutsideCall() {
            return recording;
          }
        });
  }

  /** Moves the clock well past the last user input, which a test before may have marked. */
  private static void passUserInput() {
    long sinceInput = SystemClock.uptimeMillis() - RecentUserInput.lastInputUptimeMs();
    ShadowSystemClock.advanceBy(Duration.ofMillis(Math.max(0, 3000 - sinceInput)));
  }

  @Test
  public void changeWhileAnAppRecordsAndTheUserDidNothingIsDropped() {
    recordOutsideCall(true);
    passUserInput();
    change(START, TextEventInterpretation.TEXT_REPLACE, "");
    assertEquals(0, sent.size());
  }

  @Test
  public void changeRightAfterUserInputWhileAnAppRecordsIsSent() {
    recordOutsideCall(true);
    passUserInput();
    RecentUserInput.mark();
    change(START, TextEventInterpretation.TEXT_REPLACE, "");
    assertEquals(1, sent.size());
  }

  @Test
  public void changeWhileNoAppRecordsIsSent() {
    recordOutsideCall(false);
    passUserInput();
    change(START, TextEventInterpretation.TEXT_REPLACE, "");
    assertEquals(1, sent.size());
  }
}
