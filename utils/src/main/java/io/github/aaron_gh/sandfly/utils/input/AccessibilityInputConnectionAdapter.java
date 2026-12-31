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

import android.accessibilityservice.InputMethod;
import android.accessibilityservice.InputMethod.AccessibilityInputConnection;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.KeyEvent;
import android.view.inputmethod.CompletionInfo;
import android.view.inputmethod.CorrectionInfo;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputContentInfo;
import android.view.inputmethod.SurroundingText;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

/**
 * An {@link InputConnection} over the system's connection for accessibility services, for code
 * written for input methods. That connection has no composing text, so this one keeps the composing
 * range itself and replaces it as an input method's composing text would be replaced.
 */
@RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
final class AccessibilityInputConnectionAdapter implements InputConnection {

  /** Characters read on each side of the cursor for the whole text of a field. */
  static final int FIELD_TEXT_LIMIT = 100_000;

  private final InputMethod inputMethod;
  private int composingStart = -1;
  private int composingEnd = -1;

  AccessibilityInputConnectionAdapter(InputMethod inputMethod) {
    this.inputMethod = inputMethod;
  }

  int composingStart() {
    return composingStart;
  }

  int composingEnd() {
    return composingEnd;
  }

  void forgetComposingText() {
    composingStart = -1;
    composingEnd = -1;
  }

  private boolean hasComposingText() {
    return composingStart >= 0 && composingEnd > composingStart;
  }

  @Nullable
  private AccessibilityInputConnection connection() {
    return inputMethod.getCurrentInputConnection();
  }

  @Nullable
  private SurroundingText surrounding(int before, int after) {
    AccessibilityInputConnection connection = connection();
    return connection == null ? null : connection.getSurroundingText(before, after, 0);
  }

  /** The selection in the whole text, start before end, or null. */
  @Nullable
  private int[] selection() {
    SurroundingText text = surrounding(0, 0);
    if (text == null || text.getSelectionStart() < 0) {
      return null;
    }
    int start = text.getOffset() + Math.min(text.getSelectionStart(), text.getSelectionEnd());
    int end = text.getOffset() + Math.max(text.getSelectionStart(), text.getSelectionEnd());
    return new int[] {start, end};
  }

  @Override
  @Nullable
  public CharSequence getTextBeforeCursor(int n, int flags) {
    SurroundingText text = surrounding(Math.max(0, n), 0);
    if (text == null) {
      return null;
    }
    int start = Math.min(text.getSelectionStart(), text.getSelectionEnd());
    return text.getText().subSequence(0, clamp(start, text.getText().length()));
  }

  @Override
  @Nullable
  public CharSequence getTextAfterCursor(int n, int flags) {
    SurroundingText text = surrounding(0, Math.max(0, n));
    if (text == null) {
      return null;
    }
    int length = text.getText().length();
    int end = Math.max(text.getSelectionStart(), text.getSelectionEnd());
    return text.getText().subSequence(clamp(end, length), length);
  }

  @Override
  @Nullable
  public CharSequence getSelectedText(int flags) {
    SurroundingText text = surrounding(0, 0);
    if (text == null || text.getSelectionStart() == text.getSelectionEnd()) {
      return null;
    }
    int length = text.getText().length();
    int start = clamp(Math.min(text.getSelectionStart(), text.getSelectionEnd()), length);
    int end = clamp(Math.max(text.getSelectionStart(), text.getSelectionEnd()), length);
    return text.getText().subSequence(start, end);
  }

  @Override
  @Nullable
  public SurroundingText getSurroundingText(int beforeLength, int afterLength, int flags) {
    AccessibilityInputConnection connection = connection();
    return connection == null
        ? null
        : connection.getSurroundingText(beforeLength, afterLength, flags);
  }

  @Override
  public int getCursorCapsMode(int reqModes) {
    AccessibilityInputConnection connection = connection();
    return connection == null ? 0 : connection.getCursorCapsMode(reqModes);
  }

  @Override
  @Nullable
  public ExtractedText getExtractedText(ExtractedTextRequest request, int flags) {
    SurroundingText text = surrounding(FIELD_TEXT_LIMIT, FIELD_TEXT_LIMIT);
    if (text == null) {
      return null;
    }
    ExtractedText extracted = new ExtractedText();
    extracted.text = text.getText();
    extracted.startOffset = text.getOffset();
    extracted.partialStartOffset = -1;
    extracted.partialEndOffset = -1;
    extracted.selectionStart = text.getSelectionStart();
    extracted.selectionEnd = text.getSelectionEnd();
    return extracted;
  }

  @Override
  public boolean deleteSurroundingText(int beforeLength, int afterLength) {
    AccessibilityInputConnection connection = connection();
    if (connection == null) {
      return false;
    }
    if (hasComposingText()) {
      int[] selection = selection();
      if (selection != null) {
        int beforeStart = Math.max(0, selection[0] - beforeLength);
        int afterEnd = selection[1] + afterLength;
        composingStart =
            afterDeletions(composingStart, beforeStart, selection[0], selection[1], afterEnd);
        composingEnd =
            afterDeletions(composingEnd, beforeStart, selection[0], selection[1], afterEnd);
        if (composingEnd <= composingStart) {
          forgetComposingText();
        }
      } else {
        forgetComposingText();
      }
    }
    connection.deleteSurroundingText(beforeLength, afterLength);
    return true;
  }

  /** Where {@code position} is after [beforeStart, cursorStart) and [cursorEnd, afterEnd) go. */
  private static int afterDeletions(
      int position, int beforeStart, int cursorStart, int cursorEnd, int afterEnd) {
    int result = position;
    result -= overlap(0, position, cursorEnd, afterEnd);
    result -= overlap(0, position, beforeStart, cursorStart);
    return result;
  }

  private static int overlap(int start, int end, int otherStart, int otherEnd) {
    return Math.max(0, Math.min(end, otherEnd) - Math.max(start, otherStart));
  }

  @Override
  public boolean deleteSurroundingTextInCodePoints(int beforeLength, int afterLength) {
    CharSequence before = getTextBeforeCursor(beforeLength * 2, 0);
    CharSequence after = getTextAfterCursor(afterLength * 2, 0);
    int beforeChars = 0;
    if (before != null) {
      int index = before.length();
      for (int i = 0; i < beforeLength && index > 0; i++) {
        index -= Character.charCount(Character.codePointBefore(before, index));
      }
      beforeChars = before.length() - index;
    }
    int afterChars = 0;
    if (after != null) {
      int index = 0;
      for (int i = 0; i < afterLength && index < after.length(); i++) {
        index += Character.charCount(Character.codePointAt(after, index));
      }
      afterChars = index;
    }
    return deleteSurroundingText(beforeChars, afterChars);
  }

  @Override
  public boolean setComposingText(CharSequence text, int newCursorPosition) {
    AccessibilityInputConnection connection = connection();
    if (connection == null) {
      return false;
    }
    int start;
    if (hasComposingText()) {
      start = composingStart;
      connection.setSelection(composingStart, composingEnd);
    } else {
      int[] selection = selection();
      if (selection == null) {
        return false;
      }
      start = selection[0];
    }
    connection.commitText(text, 1, null);
    if (text.length() == 0) {
      forgetComposingText();
      return true;
    }
    composingStart = start;
    composingEnd = start + text.length();
    if (newCursorPosition != 1) {
      int cursor =
          newCursorPosition > 0
              ? composingEnd + newCursorPosition - 1
              : composingStart + newCursorPosition;
      cursor = Math.max(0, cursor);
      connection.setSelection(cursor, cursor);
    }
    return true;
  }

  @Override
  public boolean setComposingRegion(int start, int end) {
    if (start == end) {
      forgetComposingText();
    } else {
      composingStart = Math.min(start, end);
      composingEnd = Math.max(start, end);
    }
    return true;
  }

  @Override
  public boolean finishComposingText() {
    forgetComposingText();
    return true;
  }

  @Override
  public boolean commitText(CharSequence text, int newCursorPosition) {
    AccessibilityInputConnection connection = connection();
    if (connection == null) {
      return false;
    }
    if (hasComposingText()) {
      connection.setSelection(composingStart, composingEnd);
      forgetComposingText();
    }
    connection.commitText(text, newCursorPosition, null);
    return true;
  }

  @Override
  public boolean commitCompletion(CompletionInfo text) {
    return false;
  }

  @Override
  public boolean commitCorrection(CorrectionInfo correctionInfo) {
    return false;
  }

  @Override
  public boolean setSelection(int start, int end) {
    AccessibilityInputConnection connection = connection();
    if (connection == null) {
      return false;
    }
    connection.setSelection(start, end);
    return true;
  }

  @Override
  public boolean performEditorAction(int editorAction) {
    AccessibilityInputConnection connection = connection();
    if (connection == null) {
      return false;
    }
    connection.performEditorAction(editorAction);
    return true;
  }

  @Override
  public boolean performContextMenuAction(int id) {
    AccessibilityInputConnection connection = connection();
    if (connection == null) {
      return false;
    }
    connection.performContextMenuAction(id);
    return true;
  }

  @Override
  public boolean beginBatchEdit() {
    return true;
  }

  @Override
  public boolean endBatchEdit() {
    return true;
  }

  /**
   * Sends a key to the field. Delete and Forward delete are made as edits of the text instead,
   * since apps don't all take key events from this connection.
   */
  @Override
  public boolean sendKeyEvent(KeyEvent event) {
    AccessibilityInputConnection connection = connection();
    if (connection == null) {
      return false;
    }
    int keyCode = event.getKeyCode();
    if (keyCode == KeyEvent.KEYCODE_DEL || keyCode == KeyEvent.KEYCODE_FORWARD_DEL) {
      return event.getAction() != KeyEvent.ACTION_DOWN || delete(keyCode == KeyEvent.KEYCODE_DEL);
    }
    if (event.getAction() == KeyEvent.ACTION_DOWN
        && (keyCode == KeyEvent.KEYCODE_ENTER
            || keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER
            || keyCode == KeyEvent.KEYCODE_TAB
            || keyCode == KeyEvent.KEYCODE_SPACE)) {
      forgetComposingText();
    }
    connection.sendKeyEvent(event);
    return true;
  }

  /** Deletes the selection, or the character before or after the cursor. */
  private boolean delete(boolean backward) {
    AccessibilityInputConnection connection = connection();
    int[] selection = selection();
    if (connection == null || selection == null) {
      return false;
    }
    if (selection[0] == selection[1]) {
      return backward
          ? deleteSurroundingTextInCodePoints(1, 0)
          : deleteSurroundingTextInCodePoints(0, 1);
    }
    if (hasComposingText()) {
      composingStart =
          afterDeletions(composingStart, selection[0], selection[0], selection[1], selection[1]);
      composingEnd =
          afterDeletions(composingEnd, selection[0], selection[0], selection[1], selection[1]);
      if (composingEnd <= composingStart) {
        forgetComposingText();
      }
    }
    connection.commitText("", 1, null);
    return true;
  }

  @Override
  public boolean clearMetaKeyStates(int states) {
    AccessibilityInputConnection connection = connection();
    if (connection == null) {
      return false;
    }
    connection.clearMetaKeyStates(states);
    return true;
  }

  @Override
  public boolean reportFullscreenMode(boolean enabled) {
    return false;
  }

  @Override
  public boolean performPrivateCommand(String action, Bundle data) {
    return false;
  }

  @Override
  public boolean requestCursorUpdates(int cursorUpdateMode) {
    return false;
  }

  @Override
  @Nullable
  public Handler getHandler() {
    return null;
  }

  @Override
  public void closeConnection() {
    forgetComposingText();
  }

  @Override
  public boolean commitContent(InputContentInfo inputContentInfo, int flags, Bundle opts) {
    return false;
  }

  private static int clamp(int value, int length) {
    return Math.max(0, Math.min(value, length));
  }
}
