/*
 * Copyright (C) 2012 Google Inc.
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

import static io.github.aaron_gh.sandfly.braille.brailledisplay.controller.TimedMessager.INDICATOR_START_OR_END;
import static io.github.aaron_gh.sandfly.braille.common.BrailleUserPreferences.BRAILLE_SHARED_PREFS_FILENAME;
import static io.github.aaron_gh.sandfly.braille.common.translate.EditBufferUtils.NO_CURSOR;
import static java.lang.Math.max;
import static java.lang.Math.min;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.SharedPreferences.OnSharedPreferenceChangeListener;
import android.text.style.ClickableSpan;
import android.util.Range;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.braille.brailledisplay.BrailleDisplayLog;
import io.github.aaron_gh.sandfly.braille.brailledisplay.analytics.BrailleDisplayAnalytics;
import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.ContentHelper.WrapStrategyRetriever;
import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.DisplayInfo.Source;
import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.TranslatorManager.OutputCodeChangedListener;
import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.wrapping.EditorWordWrapStrategy;
import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.wrapping.RowWrapper;
import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.wrapping.SimpleWrapStrategy;
import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.wrapping.WordWrapStrategy;
import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.wrapping.WrapStrategy;
import io.github.aaron_gh.sandfly.braille.common.BrailleUserPreferences;
import io.github.aaron_gh.sandfly.braille.common.R;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleCharacter;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleWord;
import io.github.aaron_gh.sandfly.braille.interfaces.SelectionRange;
import io.github.aaron_gh.sandfly.braille.translate.TranslationResult;
import com.google.auto.value.AutoValue;
import com.google.common.base.Preconditions;
import com.google.common.collect.Iterables;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import io.github.aaron_gh.sandfly.utils.output.OutputMirror;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ExecutionException;

/** Keeps track of the current display content and handles panning. */
public class CellsContentManager implements CellsContentConsumer {
  private static final String TAG = "CellsContentManager";

  /** Indicates the cursor is at which part of the text with a position. */
  @AutoValue
  abstract static class Cursor {
    enum Type {
      TEXT_FIELD,
      HOLDINGS,
      ACTION
    }

    static Cursor create(int position, Type cursorType) {
      return new AutoValue_CellsContentManager_Cursor(position, cursorType);
    }

    public abstract int position();

    public abstract Type type();
  }

  /** Provides the active status of the IME. */
  public interface ImeStatusProvider {
    boolean isImeOpen();
  }

  /** A callback used to send braille display dots toward the hardware. */
  public interface DotDisplayer {
    void displayDots(byte[] patterns, CharSequence text, int[] brailleToTextPositions);

    /** Shows the rows after the braille line on a multi-line display, row by row. */
    default void displayRows(byte[] cells) {}
  }

  private static final int WHAT_PULSE = 0;
  private final Context context;
  private final ImeStatusProvider imeStatusProvider;
  private final TranslatorManager translatorManager;
  private final CellContentUpdater cellContentUpdater;
  private final TimedMessager timedMessager;
  private final DotDisplayer inputEventListener;
  private WrapStrategy editingWrapStrategy;
  private WrapStrategy preferredWrapStrategy;
  private boolean panUpOverflow;
  private Range<Integer> holdingsRange;
  private List<Range<Integer>> onScreenRange;
  private Range<Integer> actionRange;
  private DisplayInfoWrapper commonDisplayInfoWrapper;
  private DisplayInfoWrapper timedMessagePopupWrapper;
  private DisplayInfoWrapper timedMessageAnnouncementWrapper;
  private DisplayInfoWrapper timedMessageCaptionWrapper;
  private final List<OnDisplayContentChangeListener> onDisplayContentChangeListeners =
      new ArrayList<>();
  private final CellContentOverlay pulseUpdate = new CellContentOverlay();

  // Multi-line displays: the rows after the braille line.
  private int lineCells;
  private int rowsAfterLine;
  private int rowWidth;
  private boolean pageMode;
  private boolean steadyCursor;
  private List<FollowingItem> followingItems = new ArrayList<>();

  /** In item overview, the following item at each cell of the braille line, or null. */
  private FollowingItem[] overviewItems = new FollowingItem[0];

  /** In item overview, the cells of the line that show the focused item. */
  private int overviewFocusedCells;
  private final Map<FollowingItem, TranslationResult> followingBraille = new HashMap<>();
  private FollowingItem[] rowItems = new FollowingItem[0];
  private int pageContentRows;
  private boolean pageContentContinues;
  private int firstItemNotShown;

  /**
   * Creates an instance of this class and starts the internal thread to connect to the braille
   * display service. {@code contextArg} is used to connect to the display service. {@code
   * translator} is used for braille translation. The various listeners will be called as
   * appropriate and on the same thread that was used to create this object. The current thread must
   * have a prepared looper.
   */
  public CellsContentManager(
      Context context,
      ImeStatusProvider imeStatusProvider,
      TranslatorManager translatorManagerArg,
      DotDisplayer inputEventListenerArg) {
    this.context = context;
    this.imeStatusProvider = imeStatusProvider;
    translatorManager = translatorManagerArg;
    inputEventListener = inputEventListenerArg;
    cellContentUpdater = new CellContentUpdater();
    timedMessager = new TimedMessager(context, timedMessagerCallback);
  }

  public void start(int numTextCells) {
    start(numTextCells, /* rowsAfterLine= */ 0, /* rowWidth= */ 0, false, false);
  }

  /**
   * Starts with a braille line of {@code numTextCells} and {@code rowsAfterLine} more rows of
   * {@code rowWidth} cells. In {@code pageMode} the rows share one text area with the line, so
   * panning moves by a page. A {@code steadyCursor} never blinks, for displays that refresh slowly.
   */
  public void start(
      int numTextCells,
      int rowsAfterLine,
      int rowWidth,
      boolean pageMode,
      boolean steadyCursor) {
    this.lineCells = numTextCells;
    this.rowsAfterLine = Math.max(0, rowsAfterLine);
    this.rowWidth = rowWidth;
    this.pageMode = pageMode && this.rowsAfterLine > 0;
    this.steadyCursor = steadyCursor;
    rowItems = new FollowingItem[this.rowsAfterLine];
    preferredWrapStrategy = readingWrapStrategy(numTextCells);
    editingWrapStrategy = new EditorWordWrapStrategy(numTextCells);
    commonDisplayInfoWrapper =
        new DisplayInfoWrapper(
            new ContentHelper(
                translatorManager,
                wrapStrategyRetriever,
                () -> new BrailleCharacter(BrailleUserPreferences.readCursorDots(context)),
                () -> new BrailleCharacter(BrailleUserPreferences.readReviewCursorDots(context))));
    if (this.pageMode) {
      commonDisplayInfoWrapper.getContentHelper().setPage(rowWidth, this.rowsAfterLine);
    }
    timedMessagePopupWrapper =
        new DisplayInfoWrapper(
            new ContentHelper(translatorManager, new WordWrapStrategy(numTextCells)));
    timedMessageAnnouncementWrapper =
        new DisplayInfoWrapper(
            new ContentHelper(translatorManager, new WordWrapStrategy(numTextCells)));
    timedMessageCaptionWrapper =
        new DisplayInfoWrapper(
            new ContentHelper(translatorManager, new WordWrapStrategy(numTextCells)));
    translatorManager.addOnOutputTablesChangedListener(outputCodeChangedListener);
    BrailleUserPreferences.getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .registerOnSharedPreferenceChangeListener(onSharedPreferenceChangeListener);
  }

  /** The wrap strategy outside text fields, with whole words or a filled line. */
  private WrapStrategy readingWrapStrategy(int numTextCells) {
    return BrailleUserPreferences.readWordWrap(context)
        ? new WordWrapStrategy(numTextCells)
        : new SimpleWrapStrategy(numTextCells);
  }

  public void shutdown() {
    cellContentUpdater.cancelAll();
    translatorManager.removeOnOutputTablesChangedListener(outputCodeChangedListener);
    BrailleUserPreferences.getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .unregisterOnSharedPreferenceChangeListener(onSharedPreferenceChangeListener);
    onDisplayContentChangeListeners.clear();
  }

  /** Whether the display shows what SandFly speaks instead of the focused item. */
  private boolean showSpeech;

  /** Whether braille workspace is open, which the display shows alone. */
  private boolean brailleWorkspace;

  /** Makes the display show what SandFly speaks, or the focused item again. */
  public void setShowSpeech(boolean showSpeech) {
    this.showSpeech = showSpeech;
  }

  /**
   * Updates the display to reflect {@code content}. The {@code content} must not be modified after
   * this function is called.
   */
  /** While braille workspace is open, only it shows content on the display. */
  public void setBrailleWorkspace(boolean open) {
    brailleWorkspace = open;
  }

  @Override
  public void setContent(CellsContent content, Reason reason) {
    if (brailleWorkspace != (reason == Reason.BRAILLE_WORKSPACE)) {
      return;
    }
    if (showSpeech
        && reason != Reason.SPEECH
        && reason != Reason.SCREEN_OFF
        && reason != Reason.BRAILLE_WORKSPACE) {
      // The display shows what SandFly speaks instead of the focused item.
      return;
    }
    Preconditions.checkNotNull(content, "content can't be null");
    Preconditions.checkNotNull(content.getText(), "content text is null");
    content.setText(BrailleTextFilter.apply(content.getText()));
    OutputMirror.braille(content.getText());
    setFollowingItems(content.getFollowingItems());
    commonDisplayInfoWrapper.renewDisplayInfo(
        content.getText(), content.getPanStrategy(), content.isSplitParagraphs());
    BrailleDisplayAnalytics.getInstance(context)
        .logReadingBrailleCharacter(
            commonDisplayInfoWrapper.getDisplayInfo().displayedBraille().array().length);
    if (reason == Reason.NAVIGATE_TO_NEW_NODE && panUpOverflow) {
      refreshToTail();
    } else {
      refresh();
    }
    cellOnDisplayContentChanged();
    panUpOverflow = false;
  }

  /** This is for BrailleIme to display the content. */
  public void setContent(
      List<Range<Integer>> onScreenRange,
      Range<Integer> holdingsRange,
      Range<Integer> actionRange,
      SelectionRange selection,
      TranslationResult overlayTranslationResult,
      boolean isMultiLine,
      boolean retranslate) {
    this.onScreenRange = onScreenRange;
    this.holdingsRange = holdingsRange;
    setFollowingItems(null);
    this.actionRange = actionRange;
    int beginningOfInput =
        onScreenRange.isEmpty()
            ? (holdingsRange.getLower() == NO_CURSOR
                ? min(selection.start, selection.end)
                : holdingsRange.getLower())
            : onScreenRange.get(0).getLower();
    int holdingsPosition =
        holdingsRange.getLower() == NO_CURSOR
            ? max(selection.start, selection.end)
            : holdingsRange.getUpper();
    int textCursorPosition =
        onScreenRange.isEmpty()
            ? max(selection.start, selection.end)
            : Iterables.getLast(onScreenRange).getUpper();
    commonDisplayInfoWrapper.renewDisplayInfo(
        retranslate ? CellsContent.PAN_KEEP : CellsContent.PAN_CURSOR,
        selection,
        beginningOfInput,
        max(holdingsPosition, textCursorPosition),
        isMultiLine,
        overlayTranslationResult,
        Source.IME);
    panUpOverflow = false;
    refresh();
    cellOnDisplayContentChanged();
  }

  @Override
  public void setTimedContent(
      TimedMessager.Type type, CellsContent content, int durationInMilliseconds) {
    Preconditions.checkNotNull(content, "content can't be null");
    Preconditions.checkNotNull(content.getText(), "content text is null");
    content.setText(BrailleTextFilter.apply(content.getText()));
    OutputMirror.braille(content.getText());
    // Replace end indicator with new coming caption.
    if (isStartOrEndIndicatorShowing()) {
      timedMessagePopupWrapper.clear();
    }
    timedMessager.setTimedMessage(type, content, durationInMilliseconds);
    if (type == TimedMessager.Type.ANNOUNCEMENT) {
      BrailleDisplayAnalytics.getInstance(context).logPopupUsage();
    } else if (type == TimedMessager.Type.CAPTION) {
      BrailleDisplayAnalytics.getInstance(context).logCaptionUsage();
    }
  }

  @Override
  public AccessibilityNodeInfoCompat getAccessibilityNode(int byteIndex) {
    return getCurrentDisplayInfoWrapper().getContentHelper().getAccessibilityNodeInfo(byteIndex);
  }

  @Override
  public int getTextIndexInWhole(int routingKeyIndex) {
    return getCurrentDisplayInfoWrapper().getContentHelper().getTextCursorPosition(routingKeyIndex);
  }

  @Override
  public Optional<ClickableSpan[]> getClickableSpans(int routingKeyIndex) {
    return getCurrentDisplayInfoWrapper().getContentHelper().getClickableSpans(routingKeyIndex);
  }

  /** Dismisses current timed message and shows next type of timed message if possible. */
  @Override
  public void dismissTimedMessage() {
    TimedMessager.Type type = getCurrentTimedMessageType();
    if (type != null) {
      timedMessager.clearAllTimedMessage(type);
    }
  }

  /** Checks whether split point exists. */
  public boolean hasSplitPoints() {
    return editingWrapStrategy.hasSplitPoints();
  }

  /** Returns the length of current show content. */
  public int getCurrentShowContentLength() {
    return getCurrentDisplayInfoWrapper().getDisplayInfo().displayedBraille().array().length;
  }

  /** Checks whether the timed message is showing. */
  @Override
  public boolean isTimedMessageDisplaying() {
    if (isPopupShowing() || isAnnouncementShowing() || isCaptionShowing()) {
      BrailleDisplayLog.v(TAG, "timedMessage is displaying");
      return true;
    }
    return false;
  }

  @Override
  public boolean isCaptionShowing() {
    return getCurrentDisplayInfoWrapper() == timedMessageCaptionWrapper;
  }

  @Override
  public boolean showLatestCaption() {
    boolean result = timedMessager.showLatestCaption();
    if (result || isCaptionShowing()) {
      refreshToTail();
      result = true;
    }
    return result;
  }

  /** Maps the click index on the braille display to its index in the whole content. */
  public Cursor map(int positionOnBrailleDisplay) throws ExecutionException {
    ContentHelper contentHelper = getCurrentDisplayInfoWrapper().getContentHelper();
    int bytePositionInWhole = contentHelper.toWholeContentIndex(positionOnBrailleDisplay);
    if (bytePositionInWhole == NO_CURSOR) {
      throw new ExecutionException("Can't move cursor to " + positionOnBrailleDisplay, null);
    } else if (actionRange.contains(bytePositionInWhole)) {
      return Cursor.create(NO_CURSOR, Cursor.Type.ACTION);
    } else if (holdingsRange.contains(bytePositionInWhole)) {
      return Cursor.create(bytePositionInWhole - holdingsRange.getLower(), Cursor.Type.HOLDINGS);
    } else if (holdingsRange.getLower() != NO_CURSOR) {
      return Cursor.create(
          bytePositionInWhole > holdingsRange.getLower()
              ? holdingsRange.getUpper() - holdingsRange.getLower() + 1
              : NO_CURSOR,
          Cursor.Type.HOLDINGS);
    }
    int indexOnTextFieldText = NO_CURSOR;
    for (Range<Integer> range : onScreenRange) {
      if (range.contains(bytePositionInWhole)) {
        indexOnTextFieldText +=
            contentHelper.transferByteIndexToTextIndex(bytePositionInWhole)
                - contentHelper.transferByteIndexToTextIndex(range.getLower())
                + 1;
        return Cursor.create(indexOnTextFieldText, Cursor.Type.TEXT_FIELD);
      }
      if (bytePositionInWhole > range.getUpper()) {
        int upperTextIndex = contentHelper.transferByteIndexToTextIndex(range.getUpper());
        int lowerTextIndex = contentHelper.transferByteIndexToTextIndex(range.getLower());
        indexOnTextFieldText += upperTextIndex - lowerTextIndex + 1;
      }
    }
    // The routing button user clicks on cannot move any cursor.
    throw new ExecutionException("Can't move cursor to " + positionOnBrailleDisplay, null);
  }

  /**
   * Returns {@code true} if panning the displayed info up successfully, {@code false} if reach to
   * the end.
   */
  @CanIgnoreReturnValue
  public boolean panUp() {
    if (overviewActive()) {
      // Item overview shows the start of each item; panning moves to the previous item.
      return false;
    }
    DisplayInfoWrapper displayInfoWrapper = getCurrentDisplayInfoWrapper();
    if (displayInfoWrapper.panUp()) {
      refresh();
      cellOnDisplayContentChanged();
    } else {
      TimedMessager.Type type = getCurrentTimedMessageType();
      if (type != null) {
        timedMessager.onReachedBeginningOrEnd(type);
      } else {
        panUpOverflow = true;
        return false;
      }
    }
    return true;
  }

  /**
   * Returns {@code true} if panning the displayed info down successfully, {@code false} if reach to
   * the end.
   */
  @CanIgnoreReturnValue
  public boolean panDown() {
    if (overviewActive()) {
      return false;
    }
    DisplayInfoWrapper displayInfoWrapper = getCurrentDisplayInfoWrapper();
    if (displayInfoWrapper.panDown()) {
      refresh();
      cellOnDisplayContentChanged();
    } else {
      TimedMessager.Type type = getCurrentTimedMessageType();
      if (type != null) {
        timedMessager.onReachedBeginningOrEnd(type);
      } else {
        return false;
      }
    }
    return true;
  }

  private void refreshToTail() {
    DisplayInfoWrapper displayInfoWrapper = getCurrentDisplayInfoWrapper();
    while (displayInfoWrapper.panDown()) {
      // Empty.
    }
    if (pageMode) {
      // Show the last page, not only the last line.
      for (int i = 0; i < rowsAfterLine && displayInfoWrapper.panUp(); i++) {
        // Empty.
      }
    }
    refresh();
  }

  /** Whether this display has rows after the braille line. */
  public boolean hasRowsAfterLine() {
    return rowsAfterLine > 0;
  }

  /** Whether panning moves by a page of rows. */
  public boolean isPageMode() {
    return pageMode;
  }

  /** Number of rows after the braille line. */
  @Override
  public int getOverviewItemCount() {
    int cells = overviewCellsPerItem();
    return cells <= 0 ? 0 : lineCells / (cells + 1) + 1;
  }

  /**
   * In item overview, the following item that the routing key at {@code position} is on, or null.
   * Returns null too for the cells of the focused item.
   */
  @Nullable
  public FollowingItem getOverviewItemAt(int position) {
    if (!overviewActive() || position < 0 || position >= overviewItems.length) {
      return null;
    }
    return overviewItems[position];
  }

  /** Whether item overview shows the routing key at {@code position} as a cell of the focused item. */
  public boolean isOverviewFocusedCell(int position) {
    return !overviewActive() || position < overviewFocusedCells;
  }

  /** Cells per item of item overview, or 0 when it is off or the display has rows. */
  private int overviewCellsPerItem() {
    if (rowsAfterLine > 0) {
      return 0;
    }
    return Math.min(BrailleUserPreferences.readItemOverviewCells(context), lineCells);
  }

  /** Whether the braille line shows item overview now: the focused item, outside text fields. */
  private boolean overviewActive() {
    if (brailleWorkspace || overviewCellsPerItem() <= 0) {
      return false;
    }
    DisplayInfoWrapper wrapper = getCurrentDisplayInfoWrapper();
    return wrapper == commonDisplayInfoWrapper
        && wrapper.hasDisplayInfo()
        && wrapper.getDisplayInfo().source() == Source.DEFAULT
        && !imeStatusProvider.isImeOpen();
  }

  /** The braille line of item overview: the focused item, then the following items. */
  private byte[] overviewLine(byte[] focused) {
    List<BrailleWord> braille = new ArrayList<>();
    for (FollowingItem item : followingItems) {
      braille.add(brailleOf(item).cells());
    }
    int[] itemAt = new int[lineCells];
    byte[] line = composeOverview(focused, braille, overviewCellsPerItem(), lineCells, itemAt);
    FollowingItem[] items = new FollowingItem[line.length];
    overviewFocusedCells = 0;
    for (int i = 0; i < line.length; i++) {
      if (itemAt[i] >= 0) {
        items[i] = followingItems.get(itemAt[i]);
      } else if (itemAt[i] == OVERVIEW_FOCUSED) {
        overviewFocusedCells = i + 1;
      }
    }
    overviewItems = items;
    return line;
  }

  /** In {@link #composeOverview}, a cell of the focused item. */
  static final int OVERVIEW_FOCUSED = -1;

  /** In {@link #composeOverview}, a blank cell between items. */
  static final int OVERVIEW_BLANK = -2;

  /**
   * Composes an item overview line of at most {@code lineCells}: {@code perItem} cells of the
   * focused item, then of each following item, with a blank cell between items. {@code itemAt}
   * gets, for each cell, the index of the following item, {@link #OVERVIEW_FOCUSED} or {@link
   * #OVERVIEW_BLANK}.
   */
  static byte[] composeOverview(
      byte[] focused, List<BrailleWord> following, int perItem, int lineCells, int[] itemAt) {
    byte[] line = new byte[lineCells];
    int position = min(min(focused.length, perItem), lineCells);
    System.arraycopy(focused, 0, line, 0, position);
    Arrays.fill(itemAt, 0, position, OVERVIEW_FOCUSED);
    for (int index = 0; index < following.size() && position + 1 < lineCells; index++) {
      itemAt[position] = OVERVIEW_BLANK;
      position++;
      BrailleWord braille = following.get(index);
      int length = min(min(braille.size(), perItem), lineCells - position);
      System.arraycopy(braille.subword(0, length).toByteArray(), 0, line, position, length);
      Arrays.fill(itemAt, position, position + length, index);
      position += length;
    }
    return Arrays.copyOf(line, position);
  }

  public int getRowsAfterLine() {
    return rowsAfterLine;
  }

  /**
   * Pans down a page: past the rows of this content that are shown. Returns {@code false} if the
   * rows already show the rest of the content.
   */
  @CanIgnoreReturnValue
  public boolean panDownPage() {
    if (!pageContentContinues) {
      return isTimedMessageDisplaying() && panDown();
    }
    // The next page starts where the last row ends. The line can be narrower than the rows, so
    // panning by a number of lines could show part of the page again.
    DisplayInfoWrapper wrapper = getCurrentDisplayInfoWrapper();
    ContentHelper helper = wrapper.getContentHelper();
    int next = helper.pageEnd(rowWidth, rowsAfterLine);
    if (next <= helper.displayStart() || !wrapper.panTo(next)) {
      return panLines(pageContentRows + 1, /* down= */ true);
    }
    refresh();
    cellOnDisplayContentChanged();
    return true;
  }

  /**
   * Pans up a page: to the earliest line whose page still reaches the start of the shown one.
   * Returns {@code false} if the start of the content is already shown.
   */
  @CanIgnoreReturnValue
  public boolean panUpPage() {
    DisplayInfoWrapper wrapper = getCurrentDisplayInfoWrapper();
    if (!wrapper.hasDisplayInfo() || rowWidth <= 0) {
      return panLines(rowsAfterLine + 1, /* down= */ false);
    }
    ContentHelper helper = wrapper.getContentHelper();
    int shownStart = helper.displayStart();
    int previous = shownStart;
    boolean moved = false;
    while (wrapper.panUp()) {
      moved = true;
      if (helper.pageEnd(rowWidth, rowsAfterLine) < shownStart) {
        wrapper.panTo(previous);
        break;
      }
      previous = helper.displayStart();
    }
    if (!moved) {
      return panUp();
    }
    refresh();
    cellOnDisplayContentChanged();
    return true;
  }

  private boolean panLines(int count, boolean down) {
    DisplayInfoWrapper displayInfoWrapper = getCurrentDisplayInfoWrapper();
    int panned = 0;
    while (panned < count && (down ? displayInfoWrapper.panDown() : displayInfoWrapper.panUp())) {
      panned++;
    }
    if (panned == 0) {
      return down ? panDown() : panUp();
    }
    refresh();
    cellOnDisplayContentChanged();
    return true;
  }

  /** The first following item that the rows don't show in full, or null. */
  @Nullable
  public AccessibilityNodeInfoCompat getNextPageItem() {
    if (firstItemNotShown < followingItems.size()) {
      return followingItems.get(firstItemNotShown).node();
    }
    return null;
  }

  /**
   * The following item shown on a row after the braille line, counted from 0, or null if that row
   * shows the current content or nothing.
   */
  @Nullable
  public FollowingItem getItemOnRow(int rowAfterLine) {
    if (rowAfterLine < 0 || rowAfterLine >= rowItems.length) {
      return null;
    }
    return rowItems[rowAfterLine];
  }

  /** Number of rows that {@code text} takes on this display, at most {@code limit}. */
  public int countRows(CharSequence text, int limit) {
    TranslationResult translation = translate(text);
    return Math.max(
        1,
        RowWrapper.wrap(translation.cells(), newlines(translation), 0, rowWidth, limit)
            .rows
            .size());
  }

  private void setFollowingItems(List<FollowingItem> items) {
    followingItems = items == null ? new ArrayList<>() : items;
    followingBraille.keySet().retainAll(new HashSet<>(followingItems));
  }

  private TranslationResult translate(CharSequence text) {
    CharSequence filtered = BrailleTextFilter.apply(text);
    TranslationResult result =
        translatorManager.getOutputTranslator().translate(filtered, NO_CURSOR);
    return result != null ? result : TranslationResult.createUnknown(filtered, NO_CURSOR);
  }

  private TranslationResult brailleOf(FollowingItem item) {
    TranslationResult braille = followingBraille.get(item);
    if (braille == null) {
      braille = translate(item.text());
      followingBraille.put(item, braille);
    }
    return braille;
  }

  /** Cell positions that start a new row because of a newline. */
  private static Set<Integer> newlines(TranslationResult translation) {
    Set<Integer> breaks = new HashSet<>();
    CharSequence text = translation.text();
    List<Integer> textToCell = translation.textToBraillePositions();
    int numCells = translation.cells().size();
    for (int i = 0; text != null && i < text.length(); i++) {
      if (text.charAt(i) == '\n') {
        breaks.add(i + 1 < textToCell.size() ? textToCell.get(i + 1) : numCells);
      }
    }
    return breaks;
  }

  /** Shows the rows after the braille line: the rest of the content, then following items. */
  private void composeRows() {
    if (rowsAfterLine <= 0 || rowWidth <= 0) {
      return;
    }
    byte[] cells = new byte[rowsAfterLine * rowWidth];
    rowItems = new FollowingItem[rowsAfterLine];
    pageContentRows = 0;
    pageContentContinues = false;
    firstItemNotShown = 0;
    DisplayInfoWrapper wrapper = getCurrentDisplayInfoWrapper();
    int row = 0;
    if (wrapper.hasDisplayInfo()) {
      ContentHelper helper = wrapper.getContentHelper();
      RowWrapper.Result content = helper.rowsAfterWindow(lineCells, rowWidth, rowsAfterLine);
      for (int[] range : content.rows) {
        byte[] rowCells = helper.overlaidCells(range[0], range[1]);
        System.arraycopy(rowCells, 0, cells, row * rowWidth, min(rowCells.length, rowWidth));
        row++;
      }
      pageContentRows = content.rows.size();
      pageContentContinues = content.continues;
      boolean showItems =
          !content.continues
              && wrapper == commonDisplayInfoWrapper
              && wrapper.getDisplayInfo().source() == Source.DEFAULT
              && !imeStatusProvider.isImeOpen()
              && BrailleUserPreferences.readFollowingItemsEnabled(context);
      if (showItems) {
        for (int index = 0; index < followingItems.size() && row < rowsAfterLine; index++) {
          FollowingItem item = followingItems.get(index);
          TranslationResult translation = brailleOf(item);
          BrailleWord braille = translation.cells();
          RowWrapper.Result itemRows =
              RowWrapper.wrap(braille, newlines(translation), 0, rowWidth, rowsAfterLine - row);
          for (int[] range : itemRows.rows) {
            byte[] rowCells = braille.subword(range[0], range[1]).toByteArray();
            System.arraycopy(rowCells, 0, cells, row * rowWidth, min(rowCells.length, rowWidth));
            rowItems[row] = item;
            row++;
          }
          if (itemRows.continues) {
            break;
          }
          firstItemNotShown = index + 1;
        }
      }
    }
    inputEventListener.displayRows(cells);
  }

  private void refresh() {
    DisplayInfo displayInfoTarget = getCurrentDisplayInfoWrapper().getDisplayInfo();
    if (displayInfoTarget == null) {
      BrailleDisplayLog.v(TAG, "no displayInfoTarget");
      getCurrentDisplayInfoWrapper().clear();
      composeRows();
      return;
    }
    cellContentUpdater.cancelAll();
    BrailleWord overlaidBraille =
        new BrailleWord(displayInfoTarget.displayedOverlaidBraille().array());
    int blinkingIntervalMs =
        displayInfoTarget.blink() && !steadyCursor
            ? BrailleUserPreferences.readBlinkingIntervalMs(context)
            : 0;
    if (blinkingIntervalMs > 0) {
      pulseUpdate.setOverlay(
          Arrays.asList(
              new BrailleWord(displayInfoTarget.displayedBraille().array()), overlaidBraille));
      cellContentUpdater.schedule(WHAT_PULSE, pulser, blinkingIntervalMs);
    } else {
      // Both frames show the overlay: nothing blinks, or an interval of 0 keeps the cursor steady.
      pulseUpdate.setOverlay(Arrays.asList(overlaidBraille, overlaidBraille));
    }
    refreshSelf();
    composeRows();
  }

  private void refreshSelf() {
    DisplayInfo displayInfoTarget = getCurrentDisplayInfoWrapper().getDisplayInfo();
    if (displayInfoTarget == null) {
      getCurrentDisplayInfoWrapper().clear();
      return;
    }
    byte[] toDisplay = pulseUpdate.getOverlay().toByteArray();
    int[] brailleToText =
        displayInfoTarget.displayedBrailleToTextPositions().stream()
            .mapToInt(Integer::intValue)
            .toArray();
    if (overviewActive()) {
      toDisplay = overviewLine(toDisplay);
      brailleToText = Arrays.copyOf(brailleToText, min(brailleToText.length, overviewFocusedCells));
    } else {
      overviewItems = new FollowingItem[0];
    }
    inputEventListener.displayDots(toDisplay, displayInfoTarget.displayedText(), brailleToText);
  }

  @Nullable
  private TimedMessager.Type getCurrentTimedMessageType() {
    TimedMessager.Type type = null;
    if (isPopupShowing()) {
      type = TimedMessager.Type.POPUP;
    } else if (isAnnouncementShowing()) {
      type = TimedMessager.Type.ANNOUNCEMENT;
    } else if (isCaptionShowing()) {
      type = TimedMessager.Type.CAPTION;
    }
    return type;
  }

  /** Whether the shown content continues before the display. */
  public boolean hasTextBefore() {
    DisplayInfoWrapper wrapper = getCurrentDisplayInfoWrapper();
    return wrapper.hasDisplayInfo() && wrapper.getContentHelper().hasTextBefore();
  }

  /** Whether the shown content continues after the display. */
  public boolean hasTextAfter() {
    DisplayInfoWrapper wrapper = getCurrentDisplayInfoWrapper();
    return wrapper.hasDisplayInfo() && wrapper.getContentHelper().hasTextAfter();
  }

  private DisplayInfoWrapper getCurrentDisplayInfoWrapper() {
    // Timed message has higher priority than common message.
    if (timedMessagePopupWrapper.hasDisplayInfo()) {
      BrailleDisplayLog.v(TAG, "popup wrapper");
      return timedMessagePopupWrapper;
    } else if (timedMessageAnnouncementWrapper.hasDisplayInfo()) {
      BrailleDisplayLog.v(TAG, "announcement wrapper");
      return timedMessageAnnouncementWrapper;
    } else if (timedMessageCaptionWrapper.hasDisplayInfo()) {
      BrailleDisplayLog.v(TAG, "caption wrapper");
      return timedMessageCaptionWrapper;
    }
    BrailleDisplayLog.v(TAG, "common wrapper");
    return commonDisplayInfoWrapper;
  }

  private boolean isPopupShowing() {
    return getCurrentDisplayInfoWrapper() == timedMessagePopupWrapper;
  }

  private boolean isAnnouncementShowing() {
    return getCurrentDisplayInfoWrapper() == timedMessageAnnouncementWrapper;
  }

  private boolean isStartOrEndIndicatorShowing() {
    return isPopupShowing()
        && timedMessagePopupWrapper
            .getDisplayInfo()
            .displayedText()
            .toString()
            .equals(INDICATOR_START_OR_END);
  }

  private final Runnable pulser =
      () -> {
        pulseUpdate.update();
        refreshSelf();
      };

  private final WrapStrategyRetriever wrapStrategyRetriever =
      new WrapStrategyRetriever() {
        @Override
        public WrapStrategy getWrapStrategy() {
          return imeStatusProvider.isImeOpen() ? editingWrapStrategy : preferredWrapStrategy;
        }
      };

  private final OutputCodeChangedListener outputCodeChangedListener =
      new OutputCodeChangedListener() {
        @Override
        public void onOutputCodeChanged() {
          followingBraille.clear();
          commonDisplayInfoWrapper.retranslate();
          timedMessagePopupWrapper.retranslate();
          timedMessageAnnouncementWrapper.retranslate();
          timedMessageCaptionWrapper.retranslate();
          refresh();
          cellOnDisplayContentChanged();
        }
      };

  private final OnSharedPreferenceChangeListener onSharedPreferenceChangeListener =
      new OnSharedPreferenceChangeListener() {
        @Override
        public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
          if (context.getString(R.string.pref_bd_word_wrap_key).equals(key)
              || context.getString(R.string.pref_bd_cursor_dots_key).equals(key)
              || context.getString(R.string.pref_bd_review_cursor_dots_key).equals(key)) {
            preferredWrapStrategy = readingWrapStrategy(lineCells);
            commonDisplayInfoWrapper.retranslate();
            refresh();
            cellOnDisplayContentChanged();
          } else if (context.getString(R.string.pref_bd_blinking_interval_key).equals(key)
              || context.getString(R.string.pref_bd_following_items_key).equals(key)) {
            refresh();
          } else if (context.getString(R.string.pref_bd_caption_key).equals(key)) {
            if (!BrailleUserPreferences.readCaptionEnabled(context)) {
              timedMessager.clearAllTimedMessage(TimedMessager.Type.CAPTION);
            }
          } else if (context.getString(R.string.pref_bd_popup_announcement_key).equals(key)) {
            if (!BrailleUserPreferences.readPopupMessageEnabled(context)) {
              timedMessager.clearAllTimedMessage(TimedMessager.Type.POPUP);
            }
          }
        }
      };
  private final TimedMessager.Callback timedMessagerCallback =
      new TimedMessager.Callback() {
        @Override
        public void onTimedMessageDisplayed(TimedMessager.Type type, CellsContent content) {
          BrailleDisplayLog.v(TAG, "onTimedMessageDisplayed: " + type);
          DisplayInfoWrapper wrapper = null;
          boolean refresh = false;
          switch (type) {
            case POPUP -> {
              wrapper = timedMessagePopupWrapper;
              refresh = true;
            }
            case ANNOUNCEMENT -> {
              wrapper = timedMessageAnnouncementWrapper;
              refresh = !isPopupShowing();
            }
            case CAPTION -> {
              wrapper = timedMessageCaptionWrapper;
              refresh = !isPopupShowing() && !isAnnouncementShowing();
            }
          }
          BrailleDisplayLog.v(TAG, "refresh: " + refresh);
          if (wrapper != null) {
            wrapper.renewDisplayInfo(
                content.getText(), content.getPanStrategy(), content.isSplitParagraphs());
          }
          if (refresh) {
            refresh();
            cellOnDisplayContentChanged();
          }
        }

        @Override
        public void onTimedMessageCleared(TimedMessager.Type type) {
          BrailleDisplayLog.v(TAG, "onTimedMessageCleared: " + type);
          DisplayInfoWrapper wrapper =
              switch (type) {
                case POPUP -> timedMessagePopupWrapper;
                case ANNOUNCEMENT -> timedMessageAnnouncementWrapper;
                case CAPTION -> timedMessageCaptionWrapper;
              };
          if (wrapper != null) {
            wrapper.clear();
            refresh();
            cellOnDisplayContentChanged();
          }
        }
      };

  /** Interface definition for a callback to be invoked when the display content is changed. */
  interface OnDisplayContentChangeListener {
    void onDisplayContentChanged();
  }

  /** Adds a listener to be called when display content have changed. */
  public void addOnDisplayContentChangeListener(OnDisplayContentChangeListener listener) {
    onDisplayContentChangeListeners.add(listener);
  }

  /** Removes a display content change listener. */
  public void removeOnDisplayContentChangeListener(OnDisplayContentChangeListener listener) {
    onDisplayContentChangeListeners.remove(listener);
  }

  private void cellOnDisplayContentChanged() {
    for (OnDisplayContentChangeListener listener : onDisplayContentChangeListeners) {
      listener.onDisplayContentChanged();
    }
  }

  @VisibleForTesting
  WrapStrategyRetriever testing_getWrapStrategyRetriever() {
    return wrapStrategyRetriever;
  }

  @SuppressWarnings("VisibleForTestingUsed")
  @VisibleForTesting
  void testing_setContentHelper(ContentHelper contentHelper) {
    commonDisplayInfoWrapper.testing_setContentHelper(contentHelper);
  }
}
