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
package io.github.aaron_gh.sandfly.braille.brailledisplay.controller;

import android.text.Editable;
import android.text.Selection;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.BaseInputConnection;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;

/**
 * An input connection to text kept in memory, not in a text field on the screen, so that braille
 * typed on the display edits it as it would a text field.
 */
final class EditableInputConnection extends BaseInputConnection {
  private final Editable editable;

  EditableInputConnection(View view, Editable editable) {
    super(view, /* fullEditor= */ true);
    this.editable = editable;
    if (Selection.getSelectionStart(editable) < 0) {
      Selection.setSelection(editable, editable.length());
    }
  }

  @Override
  public Editable getEditable() {
    return editable;
  }

  int selectionStart() {
    return Math.max(0, Math.min(Selection.getSelectionStart(editable), editable.length()));
  }

  int selectionEnd() {
    return Math.max(0, Math.min(Selection.getSelectionEnd(editable), editable.length()));
  }

  @Override
  public ExtractedText getExtractedText(ExtractedTextRequest request, int flags) {
    ExtractedText extracted = new ExtractedText();
    extracted.text = editable.toString();
    extracted.startOffset = 0;
    extracted.selectionStart = selectionStart();
    extracted.selectionEnd = selectionEnd();
    return extracted;
  }

  @Override
  public boolean sendKeyEvent(KeyEvent event) {
    if (event.getAction() != KeyEvent.ACTION_DOWN) {
      return true;
    }
    int start = Math.min(selectionStart(), selectionEnd());
    int end = Math.max(selectionStart(), selectionEnd());
    switch (event.getKeyCode()) {
      case KeyEvent.KEYCODE_DEL -> {
        if (start != end) {
          editable.delete(start, end);
        } else if (start > 0) {
          editable.delete(start - Character.charCount(Character.codePointBefore(editable, start)), start);
        }
        return true;
      }
      case KeyEvent.KEYCODE_FORWARD_DEL -> {
        if (start != end) {
          editable.delete(start, end);
        } else if (end < editable.length()) {
          editable.delete(end, end + Character.charCount(Character.codePointAt(editable, end)));
        }
        return true;
      }
      case KeyEvent.KEYCODE_ENTER -> {
        commitText("\n", 1);
        return true;
      }
      case KeyEvent.KEYCODE_DPAD_LEFT -> {
        Selection.setSelection(editable, Math.max(0, start - 1));
        return true;
      }
      case KeyEvent.KEYCODE_DPAD_RIGHT -> {
        Selection.setSelection(editable, Math.min(editable.length(), end + 1));
        return true;
      }
      default -> {
        return false;
      }
    }
  }
}
