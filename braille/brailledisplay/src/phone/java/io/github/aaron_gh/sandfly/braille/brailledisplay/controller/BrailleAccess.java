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

import static io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent.*;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.text.Editable;
import android.text.InputType;
import android.text.Selection;
import android.text.SpannableStringBuilder;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import androidx.annotation.Nullable;
import io.github.aaron_gh.sandfly.braille.brailledisplay.BrailleDisplayLog;
import io.github.aaron_gh.sandfly.braille.brailledisplay.R;
import io.github.aaron_gh.sandfly.braille.brailledisplay.notes.BrailleNotes;
import io.github.aaron_gh.sandfly.braille.brltty.BrailleInputEvent;
import io.github.aaron_gh.sandfly.braille.common.BrailleCommonSandFlySpeaker;
import io.github.aaron_gh.sandfly.braille.common.BrailleCommonUtils;
import io.github.aaron_gh.sandfly.braille.common.BrailleUserPreferences;
import io.github.aaron_gh.sandfly.braille.common.ImeConnection;
import io.github.aaron_gh.sandfly.braille.common.translate.BrailleLanguages;
import io.github.aaron_gh.sandfly.braille.common.translate.BrailleLanguages.Code;
import io.github.aaron_gh.sandfly.braille.common.translate.EditBuffer;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleCharacter;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleDisplayForBrailleIme.ResultForDisplay;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Braille access: notes and a calculator on the braille display alone. While it is open, the keys
 * and cells of the display belong to it, and the screen and its screen reader work as usual.
 */
final class BrailleAccess {
  private static final String TAG = "BrailleAccess";

  /** What braille access needs from the braille display controller. */
  interface Host {
    /** Shows a line of text, such as a menu item. */
    void showText(CharSequence text);

    /** Shows text being edited, with its cursor. */
    void showEditor(ResultForDisplay result);

    /** The position on the display of a routing key in the edited text, or null. */
    @Nullable
    CellsContentManager.Cursor map(int routingPosition);

    boolean panUp();

    boolean panDown();

    void speak(CharSequence text);

    void commandFailed();

    /** Braille access closed: the display shows the screen again. */
    void onClosed();
  }

  private enum Screen {
    MENU,
    NOTES,
    EDITOR
  }

  private static final int MENU_NOTES = 0;
  private static final int MENU_CALCULATOR = 1;
  private static final int MENU_CLOSE = 2;

  private final Context context;
  private final Host host;
  private boolean active;
  private Screen screen = Screen.MENU;
  private int index;

  /** The notes of the notes list, after New note. */
  private List<File> notes = new ArrayList<>();

  // The editor: a note, or the calculator when note is null and calculator is true.
  @Nullable private File note;
  private boolean calculator;
  private Editable text;
  private EditableInputConnection inputConnection;
  private ImeConnection imeConnection;
  private EditBuffer editBuffer;

  /** The calculations of this session, kept while braille access stays open. */
  private final Editable calculations = new SpannableStringBuilder();

  BrailleAccess(Context context, Host host) {
    this.context = context;
    this.host = host;
  }

  boolean isActive() {
    return active;
  }

  /** Whether the display shows text being edited, a note or the calculator. */
  boolean isEditing() {
    return active && screen == Screen.EDITOR;
  }

  void open() {
    active = true;
    screen = Screen.MENU;
    index = 0;
    host.speak(context.getString(R.string.braille_access_title));
    showItem();
  }

  /** Closes braille access, saving the note being edited. */
  void close() {
    if (!active) {
      return;
    }
    leaveEditor();
    active = false;
    calculations.clear();
    host.speak(context.getString(R.string.braille_access_closed));
    host.onClosed();
  }

  /** Closes without showing or speaking anything, for a display that disconnected. */
  void closeQuietly() {
    if (!active) {
      return;
    }
    leaveEditor();
    active = false;
    calculations.clear();
  }

  /**
   * Handles a key while braille access is open. {@code raw} is the event of the keys, {@code
   * event} the command they run.
   */
  void onInput(BrailleInputEvent raw, BrailleInputEvent event) {
    if (event.getCommand() == CMD_BRAILLE_ACCESS) {
      close();
      return;
    }
    if (screen == Screen.EDITOR) {
      onEditorInput(raw, event);
    } else {
      onListInput(event);
    }
  }

  // Lists: the menu and the notes.

  private int itemCount() {
    return screen == Screen.MENU ? 3 : notes.size() + 1;
  }

  private String itemText(int i) {
    if (screen == Screen.MENU) {
      return context.getString(
          switch (i) {
            case MENU_NOTES -> R.string.braille_access_notes;
            case MENU_CALCULATOR -> R.string.braille_access_calculator;
            default -> R.string.braille_access_close;
          });
    }
    if (i == 0) {
      return context.getString(R.string.braille_notes_new);
    }
    File file = notes.get(i - 1);
    String title = null;
    try {
      title = BrailleNotes.readTitle(file);
    } catch (IOException e) {
      BrailleDisplayLog.w(TAG, "can't read " + file.getName(), e);
    }
    return title != null ? title : context.getString(R.string.braille_notes_empty);
  }

  private void showItem() {
    String item = itemText(index);
    host.showText(item);
    host.speak(item);
  }

  private void onListInput(BrailleInputEvent event) {
    switch (event.getCommand()) {
      case CMD_NAV_ITEM_NEXT, CMD_NAV_LINE_NEXT, CMD_NAV_PAN_DOWN, CMD_NAV_PAN_DOWN_SEPARATE_KEY -> {
        if (index + 1 < itemCount()) {
          index++;
          showItem();
        } else {
          host.commandFailed();
        }
      }
      case CMD_NAV_ITEM_PREVIOUS, CMD_NAV_LINE_PREVIOUS, CMD_NAV_PAN_UP,
          CMD_NAV_PAN_UP_SEPARATE_KEY -> {
        if (index > 0) {
          index--;
          showItem();
        } else {
          host.commandFailed();
        }
      }
      case CMD_NAV_TOP, CMD_NAV_TOP_OR_KEY_ACTIVATE -> {
        index = 0;
        showItem();
      }
      case CMD_NAV_BOTTOM, CMD_NAV_BOTTOM_OR_KEY_ACTIVATE -> {
        index = itemCount() - 1;
        showItem();
      }
      case CMD_KEY_ENTER, CMD_KEY_ENTER_SEPARATE_KEY, CMD_ACTIVATE_CURRENT, CMD_ROUTE -> choose();
      case CMD_GLOBAL_BACK, CMD_KEY_DEL, CMD_KEY_DEL_SEPARATE_KEY -> back();
      default -> host.commandFailed();
    }
  }

  private void choose() {
    if (screen == Screen.MENU) {
      switch (index) {
        case MENU_NOTES -> {
          screen = Screen.NOTES;
          notes = BrailleNotes.list(context);
          index = 0;
          showItem();
        }
        case MENU_CALCULATOR -> openEditor(/* file= */ null, /* isCalculator= */ true);
        default -> close();
      }
    } else {
      openEditor(index == 0 ? null : notes.get(index - 1), /* isCalculator= */ false);
    }
  }

  private void back() {
    if (screen == Screen.NOTES) {
      screen = Screen.MENU;
      index = MENU_NOTES;
      showItem();
    } else {
      close();
    }
  }

  // The editor.

  private void openEditor(@Nullable File file, boolean isCalculator) {
    String content = "";
    if (file != null) {
      try {
        content = BrailleNotes.read(file);
      } catch (IOException e) {
        host.speak(context.getString(R.string.braille_notes_open_failed));
        return;
      }
    }
    note = file;
    calculator = isCalculator;
    text = isCalculator ? calculations : new SpannableStringBuilder(content);
    Selection.setSelection(text, text.length());
    inputConnection = new EditableInputConnection(new View(context), text);
    EditorInfo editorInfo = new EditorInfo();
    editorInfo.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE;
    imeConnection =
        new ImeConnection(inputConnection, editorInfo, ImeConnection.AnnounceType.NORMAL);
    Code code = BrailleUserPreferences.readCurrentActiveInputCodeAndCorrect(context);
    boolean contracted =
        BrailleUserPreferences.readContractedMode(context) && code.isSupportsContracted(context);
    editBuffer =
        BrailleLanguages.createEditBuffer(
            context,
            BrailleCommonSandFlySpeaker.getInstance(),
            code,
            BrailleUserPreferences.readTranslatorFactory(context),
            contracted);
    screen = Screen.EDITOR;
    host.speak(
        isCalculator
            ? context.getString(R.string.braille_access_calculator)
            : (file == null ? context.getString(R.string.braille_notes_new) : itemText(index)));
    showEditor();
  }

  /** Saves the note and leaves the editor, if it is open. */
  private void leaveEditor() {
    if (screen != Screen.EDITOR) {
      return;
    }
    editBuffer.commit(imeConnection);
    if (!calculator) {
      saveNote();
    }
    screen = calculator ? Screen.MENU : Screen.NOTES;
    editBuffer = null;
    inputConnection = null;
    imeConnection = null;
  }

  private void saveNote() {
    String content = text.toString();
    try {
      if (content.trim().isEmpty()) {
        if (note != null && !note.delete()) {
          BrailleDisplayLog.w(TAG, "can't delete " + note.getName());
        }
        return;
      }
      if (note == null) {
        note = BrailleNotes.create(context);
      }
      BrailleNotes.write(note, content);
    } catch (IOException e) {
      host.speak(context.getString(R.string.braille_notes_save_failed));
    }
  }

  private void showEditor() {
    host.showEditor(
        ResultForDisplay.builder()
            .setHoldingsInfo(editBuffer.getHoldingsInfo(imeConnection))
            .setOnScreenText(text.toString())
            .setTextSelection(BrailleCommonUtils.getTextSelection(inputConnection))
            .setIsMultiLine(true)
            .setHint("")
            .setAction("")
            .setTextMasked(false)
            .setRetranslate(false)
            .build());
  }

  private void onEditorInput(BrailleInputEvent raw, BrailleInputEvent event) {
    if (raw.getCommand() == CMD_BRAILLE_KEY
        && (raw.getArgument() & (DOTS_WITH_SPACE | DOTS_WITH_BACKSPACE)) == 0) {
      // Dots without Space type, apart from dot 7 and dot 8 alone.
      int dots = raw.getArgument() & 0xFF;
      if (dots == 0x40) {
        editBuffer.deleteCharacterBackward(imeConnection);
      } else if (dots == 0x80) {
        enter();
      } else if (dots != 0) {
        editBuffer.appendBraille(imeConnection, new BrailleCharacter((byte) dots));
      }
      showEditor();
      return;
    }
    if (raw.getCommand() == CMD_BRAILLE_KEY && raw.getArgument() == DOTS_WITH_SPACE) {
      editBuffer.appendSpace(imeConnection);
      showEditor();
      return;
    }
    switch (event.getCommand()) {
      case CMD_KEY_DEL, CMD_KEY_DEL_SEPARATE_KEY ->
          editBuffer.deleteCharacterBackward(imeConnection);
      case CMD_DEL_WORD -> editBuffer.deleteWord(imeConnection);
      case CMD_KEY_ENTER, CMD_KEY_ENTER_SEPARATE_KEY, CMD_ACTIVATE_CURRENT -> enter();
      case CMD_TRANSLATE_NOW -> editBuffer.commit(imeConnection);
      case CMD_NAV_CHARACTER_NEXT -> {
        if (!editBuffer.moveCursorForward(imeConnection)) {
          host.commandFailed();
        }
      }
      case CMD_NAV_CHARACTER_PREVIOUS -> {
        if (!editBuffer.moveCursorBackward(imeConnection)) {
          host.commandFailed();
        }
      }
      case CMD_NAV_WORD_NEXT -> moveTo(TextMoves.nextWord(text, cursor()));
      case CMD_NAV_WORD_PREVIOUS -> moveTo(TextMoves.previousWord(text, cursor()));
      case CMD_NAV_LINE_NEXT -> moveTo(TextMoves.nextLine(text, cursor()));
      case CMD_NAV_LINE_PREVIOUS -> moveTo(TextMoves.previousLine(text, cursor()));
      case CMD_NAV_TOP, CMD_NAV_TOP_OR_KEY_ACTIVATE -> moveTo(0);
      case CMD_NAV_BOTTOM, CMD_NAV_BOTTOM_OR_KEY_ACTIVATE -> moveTo(text.length());
      case CMD_NAV_PAN_UP, CMD_NAV_PAN_UP_SEPARATE_KEY -> {
        if (!host.panUp()) {
          host.commandFailed();
        }
        return;
      }
      case CMD_NAV_PAN_DOWN, CMD_NAV_PAN_DOWN_SEPARATE_KEY -> {
        if (!host.panDown()) {
          host.commandFailed();
        }
        return;
      }
      case CMD_ROUTE -> route(event.getArgument());
      case CMD_SELECTION_COPY -> copy();
      case CMD_SELECTION_PASTE -> paste();
      case CMD_GLOBAL_BACK -> {
        leaveEditor();
        if (screen == Screen.NOTES) {
          notes = BrailleNotes.list(context);
          index = 0;
        } else {
          index = MENU_CALCULATOR;
        }
        showItem();
        return;
      }
      default -> {
        host.commandFailed();
        return;
      }
    }
    showEditor();
  }

  private int cursor() {
    return inputConnection.selectionEnd();
  }

  private void moveTo(int position) {
    editBuffer.commit(imeConnection);
    if (position < 0) {
      host.commandFailed();
      return;
    }
    editBuffer.moveTextFieldCursor(imeConnection, position);
    int end = TextMoves.lineEnd(text, position);
    host.speak(text.subSequence(position, Math.max(position, Math.min(end, text.length()))));
  }

  private void route(int routingPosition) {
    CellsContentManager.Cursor cursor = host.map(routingPosition);
    if (cursor == null) {
      host.commandFailed();
      return;
    }
    switch (cursor.type()) {
      case HOLDINGS -> editBuffer.moveHoldingsCursor(imeConnection, cursor.position());
      case TEXT_FIELD -> editBuffer.moveTextFieldCursor(imeConnection, cursor.position());
      case ACTION -> {}
    }
  }

  /** In a note, a new line; in the calculator, the result of the line. */
  private void enter() {
    editBuffer.commit(imeConnection);
    if (!calculator) {
      editBuffer.appendNewline(imeConnection);
      return;
    }
    int position = cursor();
    int start = TextMoves.lineStart(text, position);
    int end = TextMoves.lineEnd(text, position);
    String line = text.subSequence(start, end).toString();
    int equals = line.indexOf('=');
    String expression = equals >= 0 ? line.substring(0, equals) : line;
    String result = Calculator.evaluate(expression.trim());
    if (result == null) {
      host.speak(context.getString(R.string.braille_access_not_a_calculation));
      return;
    }
    String answer = expression.trim() + " = " + result;
    text.replace(start, end, answer);
    int lineEnd = start + answer.length();
    if (lineEnd == text.length()) {
      text.append('\n');
    }
    Selection.setSelection(text, Math.min(text.length(), lineEnd + 1));
    host.speak(result);
  }

  private void copy() {
    editBuffer.commit(imeConnection);
    int start = Math.min(inputConnection.selectionStart(), inputConnection.selectionEnd());
    int end = Math.max(inputConnection.selectionStart(), inputConnection.selectionEnd());
    CharSequence copied = start == end ? text.toString() : text.subSequence(start, end).toString();
    ClipboardManager clipboard = context.getSystemService(ClipboardManager.class);
    if (clipboard == null) {
      host.commandFailed();
      return;
    }
    clipboard.setPrimaryClip(ClipData.newPlainText(null, copied));
    host.speak(context.getString(R.string.braille_access_copied));
  }

  private void paste() {
    editBuffer.commit(imeConnection);
    ClipboardManager clipboard = context.getSystemService(ClipboardManager.class);
    ClipData clip = clipboard == null ? null : clipboard.getPrimaryClip();
    if (clip == null || clip.getItemCount() == 0) {
      host.commandFailed();
      return;
    }
    CharSequence pasted = clip.getItemAt(0).coerceToText(context);
    if (pasted == null || pasted.length() == 0 || text.length() + pasted.length() > MAX_TEXT) {
      host.commandFailed();
      return;
    }
    inputConnection.commitText(pasted.toString(), 1);
  }

  /** Largest text of a note or the calculator, in characters. */
  private static final int MAX_TEXT = 500_000;
}
