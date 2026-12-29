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
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.BatteryManager;
import android.os.SystemClock;
import android.os.Looper;
import android.os.Handler;
import android.text.Editable;
import android.text.InputType;
import android.text.Selection;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.format.DateFormat;
import android.text.format.DateUtils;
import android.view.View;
import android.view.accessibility.AccessibilityEvent;
import android.view.inputmethod.EditorInfo;
import androidx.annotation.Nullable;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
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
import io.github.aaron_gh.sandfly.braille.interfaces.SelectionRange;
import io.github.aaron_gh.sandfly.utils.ClipboardHistory;
import io.github.aaron_gh.sandfly.utils.math.LinearMathParser;
import io.github.aaron_gh.sandfly.utils.math.MathEvaluator;
import io.github.aaron_gh.sandfly.utils.math.MathNode;
import io.github.aaron_gh.sandfly.utils.math.NemethReader;
import io.github.aaron_gh.sandfly.utils.math.NemethWriter;
import io.github.aaron_gh.sandfly.utils.output.SpeechHistory;
import java.io.File;
import java.io.IOException;
import java.text.Collator;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * The braille workspace: notes, a calculator, device messages, the time and battery, and apps, on
 * the braille display alone. While it is open, the keys and cells of the display belong to it, and
 * the screen and its screen reader work as usual.
 */
final class BrailleWorkspace {
  private static final String TAG = "BrailleWorkspace";

  /** Largest text of a note or the calculator, in characters. */
  private static final int MAX_TEXT = 500_000;

  /** Space chords that run nothing on the display; in a note they find text. */
  private static final int FIND = 0x0B; // dots 1 2 4

  private static final int FIND_NEXT = 0x12; // dots 2 5
  private static final int FIND_PREVIOUS = 0x21; // dots 1 6

  /** Space chords that undo and redo in a note, in place of their commands on the screen. */
  private static final int UNDO = 0x35; // dots 1 3 5 6

  private static final int REDO = 0x2E; // dots 2 3 4 6

  /** Most steps that can be undone. */
  private static final int MAX_UNDO = 100;

  /** Most characters kept for undo and redo together, so that a long note keeps fewer steps. */
  private static final int MAX_UNDO_CHARS = 2_000_000;

  /** What the braille workspace needs from the braille display controller. */
  interface Host {
    /** Shows a line of text, such as a list item. */
    void showText(CharSequence text);

    /**
     * Shows a list item, and on a multi-line display the items after it on the rows after the
     * braille line.
     */
    void showList(CharSequence item, List<FollowingItem> following);

    /** The item on the row of a routing key of a multi-line display, as given to showList. */
    @Nullable
    FollowingItem itemOnRow(int routingPosition);

    /** Shows text being edited, with its cursor. */
    void showEditor(ResultForDisplay result);

    /** The position in the edited text of a routing key, or null. */
    @Nullable
    CellsContentManager.Cursor map(int routingPosition);

    boolean panUp();

    boolean panDown();

    void speak(CharSequence text);

    void commandFailed();

    /** The device messages, most recent first. */
    List<String> deviceMessages();

    /** The print of one cell typed in the typing language, such as "a" for dot 1. */
    String printOf(int dots);

    /** The braille workspace closed: the display shows the screen again. */
    void onClosed();

    /** Speaks and shows a message, also while the workspace is closed, such as for a timer. */
    void alert(String message);

    /** The time pinned to the braille line changed, or was pinned or unpinned. */
    void onPinnedChanged();

    /**
     * The items of the window with accessibility focus, in reading order, and the index of the
     * focused one, or -1.
     */
    ScreenItems screenItems();

    /** Moves accessibility focus to an item of {@link #screenItems}. */
    boolean focusScreenItem(AccessibilityNodeInfoCompat node);

    /** The text of the captions that Live Caption shows, or null if it shows none. */
    @Nullable
    CharSequence liveCaptionText();

    /** The end of {@code text}, from the start of a word, that the display shows in full. */
    CharSequence endThatFits(CharSequence text);
  }

  /** An item of the screen: its braille text, its spoken text and its node. */
  record ScreenItem(String braille, String spoken, AccessibilityNodeInfoCompat node) {}

  /** The items of the screen and the index of the focused one, or -1. */
  record ScreenItems(List<ScreenItem> items, int focused) {}

  /**
   * An item of a list, and what choosing it does, if anything. {@code spoken}, if not null, is
   * spoken instead of the text.
   */
  private record Item(String text, @Nullable Runnable choose, @Nullable String spoken) {
    Item(String text, @Nullable Runnable choose) {
      this(text, choose, null);
    }
  }

  /** A bookmark in a note: a span that moves with the text around it. */
  private static final class Bookmark {}

  /** A state of a text, to undo or redo to. */
  private record State(String text, int cursor) {}

  /** A text being edited: a note, the calculator, or a typed line such as the text to find. */
  private final class Field {
    final Editable text;
    final ArrayDeque<State> undo = new ArrayDeque<>();
    final ArrayDeque<State> redo = new ArrayDeque<>();

    /** Whether the next typing starts a new step to undo: after anything but typing in a word. */
    boolean newStep = true;
    final EditableInputConnection inputConnection;
    final ImeConnection imeConnection;
    final EditBuffer editBuffer;

    Field(Editable text, boolean multiLine) {
      this.text = text;
      Selection.setSelection(text, text.length());
      inputConnection = new EditableInputConnection(new View(context), text);
      EditorInfo editorInfo = new EditorInfo();
      editorInfo.inputType =
          InputType.TYPE_CLASS_TEXT | (multiLine ? InputType.TYPE_TEXT_FLAG_MULTI_LINE : 0);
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
    }

    int cursor() {
      return inputConnection.selectionEnd();
    }

    /**
     * Remembers the text before a change, as a step to undo. Typing within a word is one step; a
     * space, a deletion or a new line ends it.
     */
    void remember(boolean typing) {
      if (!typing || newStep) {
        redo.clear();
        undo.push(new State(text.toString(), cursor()));
        trimUndo();
      }
      newStep = !typing;
    }

    /** Drops the oldest steps beyond {@link #MAX_UNDO} or {@link #MAX_UNDO_CHARS}. */
    void trimUndo() {
      long chars = 0;
      for (State state : undo) {
        chars += state.text().length();
      }
      for (State state : redo) {
        chars += state.text().length();
      }
      while (undo.size() > 1 && (undo.size() > MAX_UNDO || chars > MAX_UNDO_CHARS)) {
        chars -= undo.removeLast().text().length();
      }
    }

    /** Moves the text back to the step before, or on to the step after, if there is one. */
    boolean undoOrRedo(boolean isUndo) {
      commit();
      ArrayDeque<State> from = isUndo ? undo : redo;
      ArrayDeque<State> to = isUndo ? redo : undo;
      State state = from.poll();
      if (state == null) {
        return false;
      }
      to.push(new State(text.toString(), cursor()));
      trimUndo();
      List<Integer> marks = bookmarks();
      text.replace(0, text.length(), state.text());
      setBookmarks(marks);
      Selection.setSelection(text, Math.min(state.cursor(), text.length()));
      newStep = true;
      return true;
    }

    void commit() {
      editBuffer.commit(imeConnection);
    }

    /** The pages of the text, and the one the cursor is on, as last shown. */
    List<Integer> pageStarts = List.of(0);

    int page;
    int pageStart;
    int lastShownPage = -1;

    /** Works out the pages and the page of the cursor. */
    void updatePage() {
      pageStarts =
          text.length() > TextPages.PAGE_CHARS
              ? TextPages.starts(text, TextPages.PAGE_CHARS)
              : List.of(0);
      page = TextPages.pageOf(pageStarts, cursor());
      pageStart = pageStarts.get(page);
    }

    int pageCount() {
      return pageStarts.size();
    }

    /** The page of the text that the cursor is on, as the braille display shows it. */
    ResultForDisplay result(String hint) {
      updatePage();
      int pageEnd = TextPages.endOf(pageStarts, page, text.length());
      if (page + 1 < pageStarts.size() && pageEnd > pageStart && text.charAt(pageEnd - 1) == '\n') {
        // The line break that ends a page would show as an empty line before the next page.
        pageEnd--;
      }
      int start = inputConnection.selectionStart() - pageStart;
      int end = inputConnection.selectionEnd() - pageStart;
      int pageLength = pageEnd - pageStart;
      return ResultForDisplay.builder()
          .setHoldingsInfo(editBuffer.getHoldingsInfo(imeConnection))
          .setOnScreenText(text.subSequence(pageStart, pageEnd).toString())
          .setTextSelection(
              new SelectionRange(
                  Math.max(0, Math.min(start, pageLength)), Math.max(0, Math.min(end, pageLength))))
          .setIsMultiLine(true)
          .setHint(hint)
          .setAction("")
          .setTextMasked(false)
          .setRetranslate(false)
          .build();
    }

    /** The positions of the bookmarks, in order. */
    List<Integer> bookmarks() {
      Bookmark[] marks = text.getSpans(0, text.length(), Bookmark.class);
      List<Integer> positions = new ArrayList<>();
      for (Bookmark mark : marks) {
        positions.add(text.getSpanStart(mark));
      }
      positions.sort(null);
      return positions;
    }

    void setBookmarks(List<Integer> positions) {
      for (Bookmark mark : text.getSpans(0, text.length(), Bookmark.class)) {
        text.removeSpan(mark);
      }
      for (int position : positions) {
        addBookmark(position);
      }
    }

    void addBookmark(int position) {
      int at = Math.max(0, Math.min(position, text.length()));
      // A mark stays before text typed at its place, so a bookmark at a line start stays there.
      text.setSpan(new Bookmark(), at, at, Spanned.SPAN_MARK_MARK);
    }

    /** The bookmark on the line of {@code position}, or null. */
    @Nullable
    Bookmark bookmarkOnLine(int position) {
      int start = TextMoves.lineStart(text, position);
      int end = TextMoves.lineEnd(text, position);
      Bookmark[] marks = text.getSpans(start, end, Bookmark.class);
      for (Bookmark mark : marks) {
        int at = text.getSpanStart(mark);
        if (at >= start && at <= end) {
          return mark;
        }
      }
      return null;
    }

    /** Types the dots of a key without Space: dot 7 deletes, others type. */
    void type(int dots) {
      if (nemethCalculator) {
        typeCell(dots);
        return;
      }
      if (dots == 0x40) {
        editBuffer.deleteCharacterBackward(imeConnection);
      } else if (dots != 0) {
        editBuffer.appendBraille(imeConnection, new BrailleCharacter((byte) dots));
      }
    }
  }

  /**
   * Types a cell of the Nemeth calculator as it is, or with dot 7 deletes the one before the
   * cursor; 0 types a blank cell.
   */
  private void typeCell(int dots) {
    Field current = field;
    int cursor = current.cursor();
    if (dots == 0x40) {
      if (cursor > 0) {
        current.text.delete(cursor - 1, cursor);
      } else {
        host.commandFailed();
      }
      return;
    }
    current.text.insert(cursor, String.valueOf((char) (0x2800 + (dots & 0x3F))));
  }

  private final Context context;
  private final Host host;
  private boolean active;

  /** Whether the calculator takes and shows Nemeth Code, as the math braille code is Nemeth. */
  private boolean nemethCalculator;

  // The list shown, when no field is.
  private List<Item> items = new ArrayList<>();
  private int index;
  private Runnable back = this::close;

  // The note or calculator being edited, or null.
  @Nullable private Field field;
  @Nullable private File note;
  private boolean calculator;
  private Runnable leaveField = () -> {};

  /** Whether a list, such as the note menu, shows over the note being edited. */
  private boolean listOverField;

  // A line typed for something, such as the text to find, or null.
  @Nullable private Field prompt;
  private String promptHint = "";
  private java.util.function.Consumer<String> promptDone = text -> {};
  private Runnable promptCancel = () -> {};
  private String lastFind = "";

  /** The calculations, kept while the braille workspace stays open. */
  private final Editable calculations = new SpannableStringBuilder();

  BrailleWorkspace(Context context, Host host) {
    this.context = context;
    this.host = host;
  }

  boolean isActive() {
    return active;
  }

  /** Whether the display shows text being edited. */
  boolean isEditing() {
    return active && (prompt != null || (field != null && !listOverField));
  }

  void open() {
    active = true;
    host.speak(context.getString(R.string.braille_workspace_title));
    showMenu(0);
  }

  /** Closes the braille workspace, saving the note being edited. */
  void close() {
    if (!active) {
      return;
    }
    closeQuietly();
    host.speak(context.getString(R.string.braille_workspace_closed));
    host.onClosed();
  }

  /** Closes without showing or speaking anything, for a display that disconnected. */
  void closeQuietly() {
    if (!active) {
      return;
    }
    SpeechHistory.INSTANCE.setPaused(false);
    stopCaptions();
    prompt = null;
    listOverField = false;
    saveField();
    field = null;
    active = false;
    calculations.clear();
    lastFind = "";
  }

  /**
   * Handles a key while the braille workspace is open. {@code raw} is the event of the keys,
   * {@code event} the command they run.
   */
  void onInput(BrailleInputEvent raw, BrailleInputEvent event) {
    if (event.getCommand() == CMD_BRAILLE_WORKSPACE) {
      close();
    } else if (captions) {
      onCaptionsInput(event);
    } else if (prompt != null) {
      onFindInput(raw, event);
    } else if (field != null && !listOverField) {
      onFieldInput(raw, event);
    } else {
      onListInput(raw, event);
    }
  }

  // Lists.

  private void showList(List<Item> newItems, int selected, Runnable onBack) {
    items = newItems;
    index = Math.max(0, Math.min(selected, items.size() - 1));
    back = onBack;
    showItem();
  }

  /** Most items after the current one given to the rows of a multi-line display. */
  private static final int MAX_ROW_ITEMS = 40;

  /** The items after the current one shown on the rows, in order. */
  private List<FollowingItem> rowItems = new ArrayList<>();

  private void showItem() {
    Item item = items.get(index);
    showListOnDisplay();
    host.speak(item.spoken() != null ? item.spoken() : item.text());
  }

  /** Shows the current item, and the items after it on the rows of a multi-line display. */
  private void showListOnDisplay() {
    rowItems = new ArrayList<>();
    for (int i = index + 1; i < items.size() && rowItems.size() < MAX_ROW_ITEMS; i++) {
      rowItems.add(new FollowingItem(items.get(i).text(), /* node= */ null));
    }
    host.showList(items.get(index).text(), rowItems);
  }

  private void showMenu(int selected) {
    List<Item> menu = new ArrayList<>();
    menu.add(new Item(string(R.string.braille_workspace_notes), () -> showNotes(0)));
    menu.add(new Item(string(R.string.braille_workspace_calculator), this::openCalculator));
    menu.add(new Item(string(R.string.braille_workspace_messages), this::showMessages));
    menu.add(new Item(string(R.string.braille_workspace_speech_history), this::showSpeechHistory));
    menu.add(new Item(string(R.string.braille_workspace_clipboard), this::showClipboard));
    menu.add(new Item(string(R.string.braille_workspace_time_battery), this::showTimeAndBattery));
    menu.add(new Item(string(R.string.braille_workspace_timer), () -> showTimers(0)));
    menu.add(new Item(string(R.string.braille_workspace_screen_items), this::showScreenItems));
    menu.add(new Item(string(R.string.braille_workspace_live_caption), this::showCaptions));
    menu.add(new Item(string(R.string.braille_workspace_apps), this::showApps));
    menu.add(new Item(string(R.string.braille_workspace_close), this::close));
    showList(menu, selected, this::close);
  }

  private static final int MENU_SPEECH_HISTORY = 3;
  private static final int MENU_CLIPBOARD = 4;
  private static final int MENU_TIME_AND_BATTERY = 5;
  private static final int MENU_TIMER = 6;
  private static final int MENU_SCREEN_ITEMS = 7;
  private static final int MENU_LIVE_CAPTION = 8;
  private static final int MENU_APPS = 9;

  // The timer and the stopwatch, which go on while the workspace is closed.
  private final Handler timerHandler = new Handler(Looper.getMainLooper());

  /** When the timer ends, in uptime milliseconds, or 0 with no timer. */
  private long timerEnd;

  private final Runnable timerDone = this::onTimerDone;

  private void onTimerDone() {
    timerEnd = 0;
    host.alert(string(R.string.braille_workspace_timer_done));
    pinnedChanged();
  }

  /** When the stopwatch started, in uptime milliseconds, or 0 while it is stopped. */
  private long stopwatchStart;

  /** The time on the stopwatch before it last started. */
  private long stopwatchElapsed;

  private static String duration(long millis) {
    return DateUtils.formatElapsedTime(Math.max(0, (millis + 999) / 1000));
  }

  private long stopwatchTime() {
    return stopwatchElapsed + (stopwatchStart == 0 ? 0 : SystemClock.uptimeMillis() - stopwatchStart);
  }

  /** The timer and stopwatch list while it shows, kept up to date each second. */
  @Nullable private List<Item> timerItems;

  private final Runnable timerTick = this::tickTimers;

  private void showTimers(int selected) {
    timerItems = timerItems(selected);
    showList(timerItems, selected, () -> showMenu(MENU_TIMER));
    timerHandler.removeCallbacks(timerTick);
    timerHandler.postDelayed(timerTick, TIMER_TICK_MS);
  }

  /** Shows the time of the timer and stopwatch again, while their list shows, without speech. */
  private void tickTimers() {
    if (!active || captions || timerItems == null || items != timerItems || prompt != null
        || (field != null && !listOverField)) {
      timerItems = null;
      return;
    }
    timerItems = timerItems(index);
    items = timerItems;
    index = Math.min(index, items.size() - 1);
    showListOnDisplay();
    timerHandler.postDelayed(timerTick, TIMER_TICK_MS);
  }

  private static final long TIMER_TICK_MS = 1000;

  private List<Item> timerItems(int selected) {
    List<Item> list = new ArrayList<>();
    if (timerEnd > 0 || timerPaused > 0) {
      String left = duration(timerLeft());
      list.add(
          new Item(
              context.getString(
                  timerPaused > 0
                      ? R.string.braille_workspace_timer_paused_left
                      : R.string.braille_workspace_timer_left,
                  left),
              null));
      list.add(
          new Item(
              string(
                  timerPaused > 0
                      ? R.string.braille_workspace_resume_timer
                      : R.string.braille_workspace_pause_timer),
              () -> {
                pauseOrResumeTimer();
                showTimers(1);
              }));
      list.add(
          new Item(
              string(R.string.braille_workspace_cancel_timer),
              () -> {
                timerHandler.removeCallbacks(timerDone);
                timerEnd = 0;
                timerPaused = 0;
                host.speak(string(R.string.braille_workspace_timer_cancelled));
                pinnedChanged();
                showTimers(0);
              }));
    } else {
      list.add(
          new Item(
              string(R.string.braille_workspace_set_timer),
              () ->
                  openPrompt(
                      string(R.string.braille_workspace_timer_minutes),
                      "",
                      this::startTimer,
                      () -> showTimers(0))));
    }
    int stopwatchIndex = list.size();
    if (stopwatchStart != 0) {
      list.add(
          new Item(
              context.getString(
                  R.string.braille_workspace_stop_stopwatch, duration(stopwatchTime())),
              () -> {
                stopOrResumeStopwatch();
                pinnedChanged();
                showTimers(stopwatchIndex);
              }));
    } else {
      list.add(
          new Item(
              stopwatchElapsed == 0
                  ? string(R.string.braille_workspace_start_stopwatch)
                  : context.getString(
                      R.string.braille_workspace_resume_stopwatch, duration(stopwatchElapsed)),
              () -> {
                stopOrResumeStopwatch();
                pinnedChanged();
                showTimers(stopwatchIndex);
              }));
      if (stopwatchElapsed > 0) {
        list.add(
            new Item(
                string(R.string.braille_workspace_reset_stopwatch),
                () -> {
                  stopwatchElapsed = 0;
                  pinnedChanged();
                  showTimers(stopwatchIndex);
                }));
      }
    }
    list.add(pinItem(PIN_TIMER, R.string.braille_workspace_pin_timer, () -> showTimers(0)));
    list.add(pinItem(PIN_STOPWATCH, R.string.braille_workspace_pin_stopwatch, () -> showTimers(0)));
    return list;
  }

  // A time pinned to an end of the braille line: the time, the timer or the stopwatch.

  private static final int PIN_NONE = 0;
  private static final int PIN_TIME = 1;
  private static final int PIN_TIMER = 2;
  private static final int PIN_STOPWATCH = 3;

  private int pinned = PIN_NONE;
  private boolean pinLeft;
  @Nullable private String lastPinnedText;
  private final Runnable pinTick = this::tickPinned;

  /** Whether the pinned time is at the left end of the line. */
  boolean isPinnedLeft() {
    return pinLeft;
  }

  /** The text of the pinned time now, or null when nothing is pinned or it has no time. */
  @Nullable
  String pinnedText() {
    return switch (pinned) {
      case PIN_TIME -> DateFormat.getTimeFormat(context).format(new Date());
      case PIN_TIMER -> timerEnd > 0 || timerPaused > 0 ? duration(timerLeft()) : null;
      case PIN_STOPWATCH -> duration(stopwatchTime());
      default -> null;
    };
  }

  /** A routing key on the pinned time: pauses or resumes it, or for the time, says it. */
  void togglePinned() {
    switch (pinned) {
      case PIN_TIME ->
          host.speak(
              DateFormat.getTimeFormat(context).format(new Date())
                  + ", "
                  + DateUtils.formatDateTime(
                      context,
                      System.currentTimeMillis(),
                      DateUtils.FORMAT_SHOW_WEEKDAY | DateUtils.FORMAT_SHOW_DATE));
      case PIN_TIMER -> pauseOrResumeTimer();
      case PIN_STOPWATCH -> stopOrResumeStopwatch();
      default -> {}
    }
    pinnedChanged();
  }

  /** The item that pins {@code what} to an end of the line, or unpins it. */
  private Item pinItem(int what, int title, Runnable back) {
    if (pinned == what) {
      return new Item(
          string(R.string.braille_workspace_unpin),
          () -> {
            pinned = PIN_NONE;
            pinnedChanged();
            back.run();
          });
    }
    return new Item(
        string(title),
        () -> {
          List<Item> sides = new ArrayList<>();
          sides.add(new Item(string(R.string.status_cell_left), () -> pin(what, true, back)));
          sides.add(new Item(string(R.string.status_cell_right), () -> pin(what, false, back)));
          showList(sides, 0, back);
        });
  }

  private void pin(int what, boolean left, Runnable back) {
    pinned = what;
    pinLeft = left;
    pinnedChanged();
    back.run();
  }

  /** Tells the display about a change of the pinned time, and keeps it up to date each second. */
  private void pinnedChanged() {
    timerHandler.removeCallbacks(pinTick);
    lastPinnedText = pinnedText();
    host.onPinnedChanged();
    if (pinned != PIN_NONE) {
      timerHandler.postDelayed(pinTick, TIMER_TICK_MS);
    }
  }

  private void tickPinned() {
    if (pinned == PIN_NONE) {
      return;
    }
    String text = pinnedText();
    if (!java.util.Objects.equals(text, lastPinnedText)) {
      lastPinnedText = text;
      host.onPinnedChanged();
    }
    timerHandler.postDelayed(pinTick, TIMER_TICK_MS);
  }

  /** Shows what the workspace showed, after the display's cells were set up again. */
  void showAgain() {
    if (captions) {
      captionsShown = null;
      showCaptionText();
    } else if (prompt != null) {
      showFind();
    } else if (field != null && !listOverField) {
      showField();
    } else if (!items.isEmpty()) {
      index = Math.min(index, items.size() - 1);
      showListOnDisplay();
    }
  }

  // The timer's pause.

  /** The time left on the timer while it is paused, or 0. */
  private long timerPaused;

  private long timerLeft() {
    return timerPaused > 0 ? timerPaused : Math.max(0, timerEnd - SystemClock.uptimeMillis());
  }

  private void pauseOrResumeTimer() {
    if (timerPaused > 0) {
      timerEnd = SystemClock.uptimeMillis() + timerPaused;
      timerPaused = 0;
      timerHandler.postAtTime(timerDone, timerEnd);
      host.speak(string(R.string.braille_workspace_timer_resumed));
    } else if (timerEnd > 0) {
      timerPaused = Math.max(1, timerEnd - SystemClock.uptimeMillis());
      timerEnd = 0;
      timerHandler.removeCallbacks(timerDone);
      host.speak(string(R.string.braille_workspace_timer_paused));
    }
  }

  private void stopOrResumeStopwatch() {
    if (stopwatchStart != 0) {
      stopwatchElapsed = stopwatchTime();
      stopwatchStart = 0;
      host.speak(duration(stopwatchElapsed));
    } else {
      stopwatchStart = SystemClock.uptimeMillis();
      host.speak(string(R.string.braille_workspace_stopwatch_started));
    }
  }

  /** Starts a timer for the minutes typed, which can be a calculation such as 90/60. */
  private void startTimer(String typed) {
    String minutes = Calculator.evaluate(typed.trim());
    double value;
    try {
      value = minutes == null ? -1 : Double.parseDouble(minutes);
    } catch (NumberFormatException e) {
      value = -1;
    }
    if (value <= 0 || value > 24 * 60) {
      host.speak(string(R.string.braille_workspace_not_minutes));
      showTimers(0);
      return;
    }
    long millis = Math.round(value * 60_000);
    timerHandler.removeCallbacks(timerDone);
    timerEnd = SystemClock.uptimeMillis() + millis;
    timerPaused = 0;
    timerHandler.postAtTime(timerDone, timerEnd);
    host.speak(context.getString(R.string.braille_workspace_timer_set, duration(millis)));
    pinnedChanged();
    showTimers(0);
  }

  /** The clipboard history, newest first; choosing an entry copies it again. */
  private void showClipboard() {
    List<Item> list = new ArrayList<>();
    for (String text : ClipboardHistory.entries(context)) {
      list.add(
          new Item(
              text,
              () -> {
                if (ClipboardHistory.copy(context, text)) {
                  host.speak(string(R.string.braille_workspace_copied));
                } else {
                  host.commandFailed();
                }
              }));
    }
    if (list.isEmpty()) {
      list.add(new Item(string(R.string.braille_workspace_no_clipboard), null));
    }
    showList(list, 0, () -> showMenu(MENU_CLIPBOARD));
  }

  private void showNotes(int selected) {
    List<Item> list = new ArrayList<>();
    list.add(new Item(string(R.string.braille_notes_new), () -> openNote(null)));
    List<File> files = BrailleNotes.list(context);
    for (int i = 0; i < files.size(); i++) {
      File file = files.get(i);
      list.add(new Item(titleOf(file), () -> openNote(file)));
    }
    showList(list, selected, () -> showMenu(0));
  }

  private String titleOf(File file) {
    String title = null;
    try {
      title = BrailleNotes.readTitle(file);
    } catch (IOException e) {
      BrailleDisplayLog.w(TAG, "can't read " + file.getName(), e);
    }
    return title != null ? title : string(R.string.braille_notes_empty);
  }

  private void showMessages() {
    List<Item> list = new ArrayList<>();
    for (String message : host.deviceMessages()) {
      list.add(new Item(message, null));
    }
    if (list.isEmpty()) {
      list.add(new Item(string(R.string.braille_workspace_no_messages), null));
    }
    showList(list, 0, () -> showMenu(2));
  }

  /** What SandFly spoke, newest first. The workspace's own speech isn't added while it shows. */
  private void showSpeechHistory() {
    List<Item> list = new ArrayList<>();
    for (String text : SpeechHistory.entries()) {
      list.add(new Item(text, null));
    }
    if (list.isEmpty()) {
      list.add(new Item(string(R.string.braille_workspace_no_speech), null));
    }
    SpeechHistory.INSTANCE.setPaused(true);
    showList(
        list,
        0,
        () -> {
          SpeechHistory.INSTANCE.setPaused(false);
          showMenu(MENU_SPEECH_HISTORY);
        });
  }

  private void showTimeAndBattery() {
    long now = System.currentTimeMillis();
    List<Item> list = new ArrayList<>();
    list.add(new Item(DateFormat.getTimeFormat(context).format(new Date(now)), null));
    list.add(
        new Item(
            DateUtils.formatDateTime(
                context,
                now,
                DateUtils.FORMAT_SHOW_WEEKDAY
                    | DateUtils.FORMAT_SHOW_DATE
                    | DateUtils.FORMAT_SHOW_YEAR),
            null));
    BatteryManager battery = context.getSystemService(BatteryManager.class);
    if (battery != null) {
      int level = battery.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
      if (level >= 0 && level <= 100) {
        list.add(
            new Item(
                context.getString(
                    battery.isCharging()
                        ? R.string.braille_workspace_battery_charging
                        : R.string.braille_workspace_battery,
                    level),
                null));
      }
    }
    list.add(pinItem(PIN_TIME, R.string.braille_workspace_pin_time, this::showTimeAndBattery));
    showList(list, 0, () -> showMenu(MENU_TIME_AND_BATTERY));
  }

  private void showApps() {
    PackageManager packageManager = context.getPackageManager();
    Intent launcher = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
    List<ResolveInfo> activities = packageManager.queryIntentActivities(launcher, 0);
    List<Item> list = new ArrayList<>();
    for (ResolveInfo info : activities) {
      String label = info.loadLabel(packageManager).toString();
      Intent intent =
          new Intent(Intent.ACTION_MAIN)
              .addCategory(Intent.CATEGORY_LAUNCHER)
              .setClassName(info.activityInfo.packageName, info.activityInfo.name)
              .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
      list.add(new Item(label, () -> openApp(intent)));
    }
    Collator collator = Collator.getInstance();
    list.sort((a, b) -> collator.compare(a.text(), b.text()));
    if (list.isEmpty()) {
      host.commandFailed();
      return;
    }
    showList(list, 0, () -> showMenu(MENU_APPS));
  }

  /** Lists the items of the screen; choosing one closes the workspace and moves focus to it. */
  private void showScreenItems() {
    ScreenItems screen = host.screenItems();
    if (screen.items().isEmpty()) {
      host.commandFailed();
      return;
    }
    List<Item> list = new ArrayList<>();
    for (ScreenItem item : screen.items()) {
      list.add(new Item(item.braille(), () -> focusScreenItem(item.node()), item.spoken()));
    }
    showList(list, Math.max(0, screen.focused()), () -> showMenu(MENU_SCREEN_ITEMS));
  }

  private void focusScreenItem(AccessibilityNodeInfoCompat node) {
    close();
    if (!host.focusScreenItem(node)) {
      host.commandFailed();
    }
  }

  // Live Caption.

  /** The package of Live Caption, which shows captions of media in a window of its own. */
  static final String LIVE_CAPTION_PACKAGE = "com.google.android.as";

  /** How long changes of the captions are gathered before the display shows them. */
  private static final long CAPTIONS_DELAY_MS = 150;

  /** Whether the display shows Live Caption's captions. */
  private boolean captions;

  /** The captions shown, so that the same text isn't shown again. */
  @Nullable private String captionsShown;

  /** Whether the display shows the captions again soon. */
  private boolean captionsUpdatePending;

  private final Runnable captionsUpdate = this::updateCaptions;

  private void updateCaptions() {
    captionsUpdatePending = false;
    showCaptionText();
  }

  private void showCaptions() {
    captions = true;
    captionsShown = null;
    host.speak(string(R.string.braille_workspace_live_caption));
    showCaptionText();
  }

  private void showCaptionText() {
    if (!captions) {
      return;
    }
    CharSequence text = host.liveCaptionText();
    String shown =
        text == null || text.toString().trim().isEmpty()
            ? string(R.string.braille_workspace_no_captions)
            : host.endThatFits(text.toString().trim()).toString();
    if (!shown.equals(captionsShown)) {
      captionsShown = shown;
      host.showText(shown);
    }
  }

  private void stopCaptions() {
    captions = false;
    captionsShown = null;
    captionsUpdatePending = false;
    timerHandler.removeCallbacks(captionsUpdate);
  }

  /** An accessibility event while the workspace is open: Live Caption's captions may change. */
  void onAccessibilityEvent(AccessibilityEvent event) {
    if (!captions || !LIVE_CAPTION_PACKAGE.contentEquals(nullToEmpty(event.getPackageName()))) {
      return;
    }
    if (!captionsUpdatePending) {
      captionsUpdatePending = true;
      timerHandler.postDelayed(captionsUpdate, CAPTIONS_DELAY_MS);
    }
  }

  private static CharSequence nullToEmpty(@Nullable CharSequence text) {
    return text == null ? "" : text;
  }

  private void onCaptionsInput(BrailleInputEvent event) {
    switch (event.getCommand()) {
      case CMD_GLOBAL_BACK, CMD_KEY_DEL, CMD_KEY_DEL_SEPARATE_KEY -> {
        stopCaptions();
        showMenu(MENU_LIVE_CAPTION);
      }
      case CMD_NAV_PAN_UP, CMD_NAV_PAN_UP_SEPARATE_KEY -> {
        if (!host.panUp()) {
          host.commandFailed();
        }
      }
      case CMD_NAV_PAN_DOWN, CMD_NAV_PAN_DOWN_SEPARATE_KEY -> {
        if (!host.panDown()) {
          host.commandFailed();
        }
      }
      default -> host.commandFailed();
    }
  }

  /** Opens an app on the screen; the display shows the screen again. */
  private void openApp(Intent intent) {
    close();
    try {
      context.startActivity(intent);
    } catch (RuntimeException e) {
      BrailleDisplayLog.w(TAG, "can't open " + intent.getComponent(), e);
      host.commandFailed();
    }
  }

  private void onListInput(BrailleInputEvent raw, BrailleInputEvent event) {
    int dots = typedDots(raw);
    if (dots != 0 && dots != 0x40 && dots != 0x80) {
      jumpToLetter(dots & 0x3F);
      return;
    }
    switch (event.getCommand()) {
      case CMD_NAV_PAN_DOWN, CMD_NAV_PAN_DOWN_SEPARATE_KEY -> {
        // A long item, such as a message, is read to its end before the next.
        if (host.panDown()) {
          return;
        }
        if (index + 1 < items.size()) {
          index++;
          showItem();
        } else {
          host.commandFailed();
        }
      }
      case CMD_NAV_PAN_UP, CMD_NAV_PAN_UP_SEPARATE_KEY -> {
        if (host.panUp()) {
          return;
        }
        if (index > 0) {
          index--;
          showItem();
        } else {
          host.commandFailed();
        }
      }
      case CMD_NAV_ITEM_NEXT, CMD_NAV_LINE_NEXT -> {
        if (index + 1 < items.size()) {
          index++;
          showItem();
        } else {
          host.commandFailed();
        }
      }
      case CMD_NAV_ITEM_PREVIOUS, CMD_NAV_LINE_PREVIOUS -> {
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
        index = items.size() - 1;
        showItem();
      }
      case CMD_KEY_ENTER, CMD_KEY_ENTER_SEPARATE_KEY, CMD_ACTIVATE_CURRENT, CMD_ROUTE -> {
        if (event.getCommand() == CMD_ROUTE) {
          // On a multi-line display, a routing key on a row chooses that row's item.
          int row = rowItems.indexOf(host.itemOnRow(event.getArgument()));
          if (row >= 0) {
            index = index + 1 + row;
            showItem();
            if (items.get(index).choose() == null) {
              return;
            }
          }
        }
        Runnable choose = items.get(index).choose();
        if (choose != null) {
          choose.run();
        } else {
          host.speak(items.get(index).text());
        }
      }
      case CMD_GLOBAL_BACK, CMD_KEY_DEL, CMD_KEY_DEL_SEPARATE_KEY -> back.run();
      default -> host.commandFailed();
    }
  }

  /** Moves to the next item that starts with the letter of {@code dots}. */
  private void jumpToLetter(int dots) {
    if (dots == 0) {
      return;
    }
    String print = host.printOf(dots);
    if (print.isEmpty()) {
      host.commandFailed();
      return;
    }
    String letter = print.substring(0, 1).toLowerCase(Locale.getDefault());
    for (int step = 1; step <= items.size(); step++) {
      int i = (index + step) % items.size();
      if (items.get(i).text().toLowerCase(Locale.getDefault()).startsWith(letter)) {
        index = i;
        showItem();
        return;
      }
    }
    host.commandFailed();
  }

  /** The dots of a key without Space or Backspace, or 0. */
  private static int typedDots(BrailleInputEvent raw) {
    if (raw.getCommand() != CMD_BRAILLE_KEY
        || (raw.getArgument() & (DOTS_WITH_SPACE | DOTS_WITH_BACKSPACE)) != 0) {
      return 0;
    }
    return raw.getArgument() & 0xFF;
  }

  /** Whether the keys are Space alone, which some displays report with no dots. */
  private static boolean isSpace(BrailleInputEvent raw) {
    return raw.getCommand() == CMD_BRAILLE_KEY
        && (raw.getArgument() & 0xFF) == 0
        && (raw.getArgument() & DOTS_WITH_BACKSPACE) == 0;
  }

  /** The dots of a Space chord, whatever it runs, or 0. */
  private static int spaceChordDots(BrailleInputEvent raw) {
    if (raw.getCommand() != CMD_BRAILLE_KEY
        || (raw.getArgument() & DOTS_WITH_SPACE) == 0
        || (raw.getArgument() & DOTS_WITH_BACKSPACE) != 0) {
      return 0;
    }
    return raw.getArgument() & 0xFF;
  }

  /** The dots of a Space chord that runs no command, or 0. */
  private static int unassignedSpaceChord(BrailleInputEvent raw, BrailleInputEvent event) {
    if (event.getCommand() != CMD_BRAILLE_KEY
        || raw.getCommand() != CMD_BRAILLE_KEY
        || (raw.getArgument() & DOTS_WITH_SPACE) == 0) {
      return 0;
    }
    return raw.getArgument() & 0xFF;
  }

  // Notes and the calculator.

  private void openNote(@Nullable File file) {
    String content = "";
    if (file != null) {
      try {
        content = BrailleNotes.read(file);
      } catch (IOException e) {
        host.speak(string(R.string.braille_notes_open_failed));
        return;
      }
    }
    note = file;
    calculator = false;
    field = new Field(new SpannableStringBuilder(content), /* multiLine= */ true);
    if (file != null) {
      field.setBookmarks(BrailleNotes.readBookmarks(file));
      // Opens where the cursor was left, or at the start of a long note.
      int position = BrailleNotes.readPosition(file);
      if (position < 0) {
        position = content.length() > TextPages.PAGE_CHARS ? 0 : content.length();
      }
      Selection.setSelection(field.text, Math.min(position, content.length()));
    }
    // A saved note is the most recently changed one, first after New note.
    leaveField = () -> showNotes(note != null && note.exists() ? 1 : 0);
    host.speak(file == null ? string(R.string.braille_notes_new) : titleOf(file));
    showField();
  }

  private void openCalculator() {
    note = null;
    calculator = true;
    nemethCalculator = BrailleUserPreferences.readMathCodeIsNemeth(context);
    field = new Field(calculations, /* multiLine= */ true);
    leaveField = () -> showMenu(1);
    host.speak(string(R.string.braille_workspace_calculator));
    showField();
  }

  /** Saves the note being edited, if any. */
  private void saveField() {
    if (field == null) {
      return;
    }
    field.commit();
    if (calculator) {
      return;
    }
    String content = field.text.toString();
    try {
      if (content.trim().isEmpty()) {
        if (note != null && !note.delete()) {
          BrailleDisplayLog.w(TAG, "can't delete " + note.getName());
        }
        if (note != null) {
          BrailleNotes.writeBookmarks(note, List.of(), -1);
        }
        return;
      }
      if (note == null) {
        note = BrailleNotes.create(context);
      }
      BrailleNotes.write(note, content);
      BrailleNotes.writeBookmarks(note, field.bookmarks(), field.cursor());
    } catch (IOException e) {
      host.speak(string(R.string.braille_notes_save_failed));
    }
  }

  private void showField() {
    host.showEditor(field.result(""));
    if (field.pageCount() > 1 && field.page != field.lastShownPage) {
      host.speak(
          context.getString(
              R.string.braille_workspace_page, field.page + 1, field.pageCount()));
    }
    field.lastShownPage = field.page;
  }

  /** Pans forward, and at the end of a page, goes on to the next page. */
  boolean panForward() {
    if (field == null || listOverField || prompt != null) {
      return host.panDown();
    }
    if (host.panDown()) {
      return true;
    }
    return goToPage(field.page + 1, /* atEnd= */ false);
  }

  /** Pans back, and at the start of a page, goes back to the end of the page before. */
  private boolean panBack() {
    if (host.panUp()) {
      return true;
    }
    return goToPage(field.page - 1, /* atEnd= */ true);
  }

  /** Moves the cursor to the start, or the end, of page {@code page}, if there is one. */
  private boolean goToPage(int page, boolean atEnd) {
    field.updatePage();
    if (page < 0 || page >= field.pageCount()) {
      return false;
    }
    field.commit();
    int position =
        atEnd
            ? Math.max(
                field.pageStarts.get(page),
                TextPages.endOf(field.pageStarts, page, field.text.length()) - 1)
            : field.pageStarts.get(page);
    field.editBuffer.moveTextFieldCursor(field.imeConnection, position);
    field.newStep = true;
    showField();
    return true;
  }

  private void onFieldInput(BrailleInputEvent raw, BrailleInputEvent event) {
    int dots = typedDots(raw);
    if (dots == 0x80) {
      field.remember(/* typing= */ false);
      enter();
      showField();
      return;
    }
    if (dots != 0) {
      field.remember(/* typing= */ dots != 0x40);
      field.type(dots);
      showField();
      return;
    }
    if (isSpace(raw) && calculator && nemethCalculator) {
      field.remember(/* typing= */ true);
      typeCell(0);
      showField();
      return;
    }
    if (isSpace(raw)) {
      field.remember(/* typing= */ true);
      field.editBuffer.appendSpace(field.imeConnection);
      // The next word is a step of its own.
      field.newStep = true;
      showField();
      return;
    }
    int spaceChord = spaceChordDots(raw);
    if (!calculator && (spaceChord == UNDO || spaceChord == REDO)) {
      if (field.undoOrRedo(spaceChord == UNDO)) {
        host.speak(string(spaceChord == UNDO ? R.string.braille_workspace_undo : R.string.braille_workspace_redo));
        showField();
      } else {
        host.commandFailed();
      }
      return;
    }
    int chord = unassignedSpaceChord(raw, event);
    if (!calculator && chord == FIND) {
      field.commit();
      openPrompt(
          string(R.string.braille_workspace_find),
          lastFind,
          text -> {
            lastFind = text;
            findText(lastFind, /* forward= */ true);
            showField();
          },
          this::showField);
      return;
    }
    if (!calculator && (chord == FIND_NEXT || chord == FIND_PREVIOUS)) {
      findText(lastFind, chord == FIND_NEXT);
      showField();
      return;
    }
    EditBuffer editBuffer = field.editBuffer;
    ImeConnection imeConnection = field.imeConnection;
    Editable text = field.text;
    switch (event.getCommand()) {
      case CMD_KEY_DEL, CMD_KEY_DEL_SEPARATE_KEY -> {
        field.remember(/* typing= */ false);
        editBuffer.deleteCharacterBackward(imeConnection);
      }
      case CMD_DEL_WORD -> {
        field.remember(/* typing= */ false);
        editBuffer.deleteWord(imeConnection);
      }
      case CMD_KEY_ENTER, CMD_KEY_ENTER_SEPARATE_KEY, CMD_ACTIVATE_CURRENT -> {
        field.remember(/* typing= */ false);
        enter();
      }
      case CMD_TRANSLATE_NOW -> field.commit();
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
      case CMD_NAV_WORD_NEXT -> moveTo(TextMoves.nextWord(text, field.cursor()));
      case CMD_NAV_WORD_PREVIOUS -> moveTo(TextMoves.previousWord(text, field.cursor()));
      case CMD_NAV_LINE_NEXT -> moveTo(TextMoves.nextLine(text, field.cursor()));
      case CMD_NAV_LINE_PREVIOUS -> moveTo(TextMoves.previousLine(text, field.cursor()));
      case CMD_NAV_TOP, CMD_NAV_TOP_OR_KEY_ACTIVATE -> moveTo(0);
      case CMD_NAV_BOTTOM, CMD_NAV_BOTTOM_OR_KEY_ACTIVATE -> moveTo(text.length());
      case CMD_NAV_PAN_UP, CMD_NAV_PAN_UP_SEPARATE_KEY -> {
        if (!panBack()) {
          host.commandFailed();
        }
        return;
      }
      case CMD_NAV_PAN_DOWN, CMD_NAV_PAN_DOWN_SEPARATE_KEY -> {
        if (!panForward()) {
          host.commandFailed();
        }
        return;
      }
      case CMD_SCROLL_FORWARD, CMD_SCROLL_BACKWARD -> {
        field.updatePage();
        int page = field.page + (event.getCommand() == CMD_SCROLL_FORWARD ? 1 : -1);
        if (!goToPage(page, /* atEnd= */ false)) {
          host.commandFailed();
        }
        return;
      }
      case CMD_OPEN_SANDFLY_MENU -> {
        if (calculator) {
          host.commandFailed();
        } else {
          showNoteMenu();
        }
        return;
      }
      case CMD_ROUTE -> route(event.getArgument());
      case CMD_SELECTION_COPY -> copy();
      case CMD_SELECTION_PASTE -> {
        field.remember(/* typing= */ false);
        paste();
      }
      case CMD_GLOBAL_BACK -> {
        saveField();
        field = null;
        leaveField.run();
        return;
      }
      default -> {
        host.commandFailed();
        return;
      }
    }
    showField();
  }

  private void moveTo(int position) {
    field.commit();
    field.newStep = true;
    if (position < 0) {
      host.commandFailed();
      return;
    }
    field.editBuffer.moveTextFieldCursor(field.imeConnection, position);
    speakLineAt(position);
  }

  private void speakLineAt(int position) {
    Editable text = field.text;
    int end = Math.min(TextMoves.lineEnd(text, position), text.length());
    host.speak(text.subSequence(position, Math.max(position, end)));
  }

  private void route(int routingPosition) {
    CellsContentManager.Cursor cursor = host.map(routingPosition);
    if (cursor == null) {
      host.commandFailed();
      return;
    }
    switch (cursor.type()) {
      case HOLDINGS -> field.editBuffer.moveHoldingsCursor(field.imeConnection, cursor.position());
      case TEXT_FIELD ->
          field.editBuffer.moveTextFieldCursor(
              field.imeConnection, field.pageStart + cursor.position());
      case ACTION -> {}
    }
  }

  // The note menu, over the note being edited.

  private void showNoteMenu() {
    field.commit();
    field.updatePage();
    List<Item> menu = new ArrayList<>();
    Bookmark here = field.bookmarkOnLine(field.cursor());
    if (here == null) {
      menu.add(
          new Item(
              string(R.string.braille_workspace_add_bookmark),
              () -> {
                field.addBookmark(field.cursor());
                host.speak(string(R.string.braille_workspace_bookmark_added));
                backToField();
              }));
    } else {
      menu.add(
          new Item(
              string(R.string.braille_workspace_remove_bookmark),
              () -> {
                field.text.removeSpan(here);
                host.speak(string(R.string.braille_workspace_bookmark_removed));
                backToField();
              }));
    }
    if (!field.bookmarks().isEmpty()) {
      menu.add(new Item(string(R.string.braille_workspace_bookmarks), this::showBookmarks));
    }
    if (field.pageCount() > 1) {
      menu.add(new Item(string(R.string.braille_workspace_go_to_page), this::showPages));
    }
    menu.add(new Item(string(R.string.braille_workspace_delete_note), this::confirmDeleteNote));
    listOverField = true;
    showList(menu, 0, this::backToField);
  }

  private void confirmDeleteNote() {
    List<Item> list = new ArrayList<>();
    list.add(new Item(string(R.string.braille_workspace_keep_note), this::showNoteMenu));
    list.add(new Item(string(R.string.braille_workspace_delete_note_confirm), this::deleteNote));
    showList(list, 0, this::showNoteMenu);
  }

  /** Deletes the note being edited, with its bookmarks, and shows the notes. */
  private void deleteNote() {
    prompt = null;
    listOverField = false;
    if (note != null) {
      BrailleNotes.writeBookmarks(note, List.of(), -1);
      if (!note.delete()) {
        host.speak(string(R.string.braille_notes_delete_failed));
        showField();
        return;
      }
    }
    field = null;
    note = null;
    host.speak(string(R.string.braille_workspace_note_deleted));
    showNotes(0);
  }

  private void showBookmarks() {
    List<Item> list = new ArrayList<>();
    field.updatePage();
    for (int position : field.bookmarks()) {
      list.add(new Item(lineLabel(position), () -> jumpTo(position)));
    }
    showList(list, 0, this::showNoteMenu);
  }

  private void showPages() {
    List<Item> list = new ArrayList<>();
    List<Integer> starts = field.pageStarts;
    for (int page = 0; page < starts.size(); page++) {
      int start = starts.get(page);
      list.add(new Item(lineLabel(start), () -> jumpTo(start)));
    }
    showList(list, field.page, this::showNoteMenu);
  }

  /** The page of {@code position} and the start of its line, for a list item. */
  private String lineLabel(int position) {
    Editable text = field.text;
    int start = TextMoves.lineStart(text, position);
    int end = Math.min(TextMoves.lineEnd(text, position), start + 60);
    return context.getString(
        R.string.braille_workspace_page_line,
        TextPages.pageOf(field.pageStarts, position) + 1,
        text.subSequence(start, end).toString().trim());
  }

  private void jumpTo(int position) {
    listOverField = false;
    field.editBuffer.moveTextFieldCursor(
        field.imeConnection, Math.max(0, Math.min(position, field.text.length())));
    field.newStep = true;
    showField();
  }

  private void backToField() {
    listOverField = false;
    showField();
  }

  /** In a note, a new line; in the calculator, the result of the line. */
  private void enter() {
    field.commit();
    if (!calculator) {
      field.editBuffer.appendNewline(field.imeConnection);
      return;
    }
    Editable text = field.text;
    int position = field.cursor();
    int start = TextMoves.lineStart(text, position);
    int end = TextMoves.lineEnd(text, position);
    String line = text.subSequence(start, end).toString();
    String result;
    String answer;
    if (nemethCalculator) {
      // The equals sign of Nemeth Code, with the space that it needs on each side.
      int equals = line.indexOf(NEMETH_EQUALS);
      String expression = (equals >= 0 ? line.substring(0, equals) : line).trim();
      MathNode node = NemethReader.INSTANCE.parse(expression.replace('\u2800', ' ').trim());
      Double value = MathEvaluator.evaluate(node);
      result = value == null ? null : Calculator.format(value);
      answer =
          result == null
              ? null
              : NemethWriter.INSTANCE.write(
                  MathNode.Companion.row(List.of(node, new MathNode.Op("="), numberNode(result))));
    } else {
      int equals = line.indexOf('=');
      String expression = (equals >= 0 ? line.substring(0, equals) : line).trim();
      result = Calculator.evaluate(expression);
      if (result == null) {
        // Fractions, roots, π and the like, as typed math.
        Double value = MathEvaluator.evaluate(LinearMathParser.INSTANCE.parse(expression));
        result = value == null ? null : Calculator.format(value);
      }
      answer = result == null ? null : expression + " = " + result;
    }
    if (answer == null) {
      host.speak(string(R.string.braille_workspace_not_a_calculation));
      return;
    }
    text.replace(start, end, answer);
    int lineEnd = start + answer.length();
    if (lineEnd == text.length()) {
      text.append('\n');
    }
    Selection.setSelection(text, Math.min(text.length(), lineEnd + 1));
    host.speak(result);
  }

  /** Nemeth Code's equals sign between spaces. */
  private static final String NEMETH_EQUALS = "\u2800\u2828\u2805\u2800";

  /** A number, with a minus sign before it if it is negative. */
  private static MathNode numberNode(String number) {
    return number.startsWith("-")
        ? MathNode.Companion.row(
            List.of(new MathNode.Op("\u2212"), new MathNode.Num(number.substring(1))))
        : new MathNode.Num(number);
  }

  private void copy() {
    field.commit();
    int start = Math.min(field.inputConnection.selectionStart(), field.inputConnection.selectionEnd());
    int end = Math.max(field.inputConnection.selectionStart(), field.inputConnection.selectionEnd());
    CharSequence copied =
        start == end ? field.text.toString() : field.text.subSequence(start, end).toString();
    if (!ClipboardHistory.copy(context, copied)) {
      host.commandFailed();
      return;
    }
    host.speak(string(R.string.braille_workspace_copied));
  }

  private void paste() {
    field.commit();
    ClipboardManager clipboard = context.getSystemService(ClipboardManager.class);
    ClipData clip = clipboard == null ? null : clipboard.getPrimaryClip();
    if (clip == null || clip.getItemCount() == 0) {
      host.commandFailed();
      return;
    }
    CharSequence pasted = clip.getItemAt(0).coerceToText(context);
    if (pasted == null
        || pasted.length() == 0
        || field.text.length() + pasted.length() > MAX_TEXT) {
      host.commandFailed();
      return;
    }
    field.inputConnection.commitText(pasted.toString(), 1);
  }

  // Finding text in a note.

  /** Asks for a line of text, labelled {@code hint}; dot 8 gives it to {@code done}. */
  private void openPrompt(
      String hint,
      String text,
      java.util.function.Consumer<String> done,
      Runnable cancel) {
    prompt = new Field(new SpannableStringBuilder(text), /* multiLine= */ false);
    promptHint = hint;
    promptDone = done;
    promptCancel = cancel;
    host.speak(hint);
    showFind();
  }

  private void showFind() {
    host.showEditor(prompt.result(promptHint));
  }

  private void onFindInput(BrailleInputEvent raw, BrailleInputEvent event) {
    int dots = typedDots(raw);
    if (dots == 0x80
        || event.getCommand() == CMD_KEY_ENTER
        || event.getCommand() == CMD_KEY_ENTER_SEPARATE_KEY) {
      prompt.commit();
      String text = prompt.text.toString();
      prompt = null;
      promptDone.accept(text);
      return;
    }
    if (event.getCommand() == CMD_GLOBAL_BACK) {
      prompt = null;
      promptCancel.run();
      return;
    }
    if (dots != 0) {
      prompt.type(dots);
    } else if (isSpace(raw)) {
      prompt.editBuffer.appendSpace(prompt.imeConnection);
    } else if (event.getCommand() == CMD_KEY_DEL || event.getCommand() == CMD_KEY_DEL_SEPARATE_KEY) {
      prompt.editBuffer.deleteCharacterBackward(prompt.imeConnection);
    } else {
      host.commandFailed();
      return;
    }
    showFind();
  }

  /** Moves the cursor to the next or previous place of {@code wanted}, from the cursor. */
  private void findText(String wanted, boolean forward) {
    if (wanted.isEmpty()) {
      host.commandFailed();
      return;
    }
    int position =
        TextSearch.find(field.text.toString(), wanted, field.cursor(), forward);
    if (position < 0) {
      host.speak(string(R.string.braille_workspace_not_found));
      return;
    }
    field.editBuffer.moveTextFieldCursor(field.imeConnection, position);
    speakLineAt(position);
  }

  private String string(int id) {
    return context.getString(id);
  }
}
