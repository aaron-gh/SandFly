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

package io.github.aaron_gh.sandfly.utils.input;

import static org.junit.Assert.assertEquals;
import static org.robolectric.Shadows.shadowOf;

import android.os.SystemClock;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.EditText;
import io.github.aaron_gh.sandfly.utils.input.TextEventFilter.TypingInput;
import io.github.aaron_gh.sandfly.utils.monitor.InputModeTracker;
import io.github.aaron_gh.sandfly.utils.output.ActorStateProvider;
import io.github.aaron_gh.sandfly.utils.output.EditTextActionHistory;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/** Characters the braille keyboard said as it typed them are not echoed again. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class TextEventInterpreterSpokenTypingTest {
  private final EditTextActionHistory actionHistory = new EditTextActionHistory();
  private final SpokenTyping spokenTyping = new SpokenTyping();
  private TypingInput typingInput = TypingInput.BRAILLE_KEYBOARD;
  private TextEventInterpreter interpreter;
  private AccessibilityNodeInfo node;

  @Before
  public void setUp() {
    TextEventHistory history = new TextEventHistory();
    TextCursorTracker tracker = new TextCursorTracker();
    TextEventFilter filter =
        new TextEventFilter(RuntimeEnvironment.getApplication(), tracker, history);
    filter.setBrailleInputReader(() -> typingInput);
    filter.setBrailleKeyboardSpokenTyping(spokenTyping);
    interpreter =
        new TextEventInterpreter(
            RuntimeEnvironment.getApplication(),
            tracker,
            new InputModeTracker(),
            history,
            new ActorStateProvider() {
              @Override
              public EditTextActionHistory.Provider editHistory() {
                return actionHistory.provider;
              }
            },
            /* voiceActionDelegate= */ null,
            /* voiceDictationDelegate= */ null,
            filter,
            /* cacheAndDropFrequentEvents= */ false,
            /* readLineWhenMoveToAdjacentLineByUpDownKey= */ false);
    node = new EditText(RuntimeEnvironment.getApplication()).createAccessibilityNodeInfo();
    node.setFocused(true);
    node.setEditable(true);
    node.setVisibleToUser(true);
  }

  /** The composing "ab" replaced by "abc", as the braille keyboard types the "c". */
  private TextEventInterpretation typeC(long time) {
    AccessibilityEvent event = AccessibilityEvent.obtain(AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED);
    shadowOf(event).setSourceNode(node);
    event.setPackageName("com.example");
    event.setClassName(EditText.class.getName());
    event.setEventTime(time);
    event.setBeforeText("ab");
    event.getText().add("abc");
    event.setFromIndex(0);
    event.setRemovedCount(2);
    event.setAddedCount(3);
    event.setItemCount(3);
    return interpreter.interpret(
        event, /* shouldEchoAddedText= */ true, /* shouldEchoInitialWords= */ true);
  }

  @Test
  public void characterSpokenByTheBrailleKeyboardIsNotEchoed() {
    long now = SystemClock.uptimeMillis();
    spokenTyping.record("c", now);
    TextEventInterpretation interpretation = typeC(now + 20);
    assertEquals(TextEventInterpretation.TEXT_ADD, interpretation.getEvent());
    assertEquals("", interpretation.getAddedText().toString());
  }

  @Test
  public void characterNotSpokenIsEchoed() {
    TextEventInterpretation interpretation = typeC(SystemClock.uptimeMillis());
    assertEquals("c", interpretation.getAddedText().toString());
  }

  @Test
  public void otherTypingIsEchoed() {
    long now = SystemClock.uptimeMillis();
    spokenTyping.record("c", now);
    typingInput = null;
    TextEventInterpretation interpretation = typeC(now + 20);
    assertEquals("c", interpretation.getAddedText().toString());
  }

  /** Na, ma and a halant, before the braille keyboard types sa. */
  private static final String HALF_MA = "\u0928\u092e\u094d";

  /** Na, ma, sa and the halant, which the braille table moved after the sa. */
  private static final String HALF_SA = "\u0928\u092e\u0938\u094d";

  /**
   * The text HALF_MA replaced by HALF_SA, reported from [fromIndex] on, as the whole composing text
   * (0) or only the part that changed (2).
   */
  private TextEventInterpretation replaceHalant(long time, int fromIndex, boolean echo) {
    AccessibilityEvent event = AccessibilityEvent.obtain(AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED);
    shadowOf(event).setSourceNode(node);
    event.setPackageName("com.example");
    event.setClassName(EditText.class.getName());
    event.setEventTime(time);
    event.setBeforeText(HALF_MA);
    event.getText().add(HALF_SA);
    event.setFromIndex(fromIndex);
    event.setRemovedCount(HALF_MA.length() - fromIndex);
    event.setAddedCount(HALF_SA.length() - fromIndex);
    event.setItemCount(HALF_SA.length());
    return interpreter.interpret(
        event, /* shouldEchoAddedText= */ echo, /* shouldEchoInitialWords= */ echo);
  }

  @Test
  public void replacementByTheBrailleKeyboardTranslationIsNotSaidAsAReplacement() {
    long now = SystemClock.uptimeMillis();
    spokenTyping.recordReplacement(HALF_MA, HALF_SA, now);
    TextEventInterpretation interpretation = replaceHalant(now + 20, 0, /* echo= */ true);
    assertEquals(TextEventInterpretation.TEXT_ADD, interpretation.getEvent());
    assertEquals("", interpretation.getAddedText().toString());
    assertEquals("", interpretation.getRemovedText().toString());
  }

  @Test
  public void replacementReportedAsTheChangedPartIsNotSaidAsAReplacement() {
    long now = SystemClock.uptimeMillis();
    spokenTyping.recordReplacement(HALF_MA, HALF_SA, now);
    TextEventInterpretation interpretation = replaceHalant(now + 20, 2, /* echo= */ true);
    assertEquals(TextEventInterpretation.TEXT_ADD, interpretation.getEvent());
    assertEquals("", interpretation.getAddedText().toString());
  }

  @Test
  public void replacementByTheBrailleKeyboardTranslationIsNotSaidWithEchoOff() {
    long now = SystemClock.uptimeMillis();
    spokenTyping.recordReplacement(HALF_MA, HALF_SA, now);
    TextEventInterpretation interpretation = replaceHalant(now + 20, 0, /* echo= */ false);
    assertEquals(TextEventInterpretation.TEXT_ADD, interpretation.getEvent());
  }

  @Test
  public void replacementNotMadeByTheBrailleKeyboardIsSaid() {
    TextEventInterpretation interpretation =
        replaceHalant(SystemClock.uptimeMillis(), 0, /* echo= */ true);
    assertEquals(TextEventInterpretation.TEXT_REPLACE, interpretation.getEvent());
    assertEquals(HALF_SA, interpretation.getAddedText().toString());
  }

  @Test
  public void replacementWhileTypingWithAnotherKeyboardIsSaid() {
    long now = SystemClock.uptimeMillis();
    spokenTyping.recordReplacement(HALF_MA, HALF_SA, now);
    typingInput = null;
    TextEventInterpretation interpretation = replaceHalant(now + 20, 0, /* echo= */ true);
    assertEquals(TextEventInterpretation.TEXT_REPLACE, interpretation.getEvent());
  }
}
