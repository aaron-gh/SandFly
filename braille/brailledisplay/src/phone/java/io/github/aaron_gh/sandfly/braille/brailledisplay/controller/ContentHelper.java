/*
 * Copyright (C) 2023 Google Inc.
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

import static io.github.aaron_gh.sandfly.braille.common.translate.EditBufferUtils.NO_CURSOR;
import static java.lang.Math.max;
import static java.lang.Math.min;
import static java.util.Arrays.stream;

import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.SpannedString;
import android.text.style.ClickableSpan;
import android.util.Range;
import androidx.annotation.Nullable;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.braille.brailledisplay.BrailleDisplayLog;
import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.DisplayInfo.Source;
import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.wrapping.RowWrapper;
import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.wrapping.WrapStrategy;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleCharacter;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleWord;
import io.github.aaron_gh.sandfly.braille.interfaces.SelectionRange;
import io.github.aaron_gh.sandfly.braille.translate.TranslationResult;
import com.google.common.collect.ImmutableList;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

// TODO: Make this class more readable.
/** Helps to generate what to show on a braille display. */
public class ContentHelper {
  private static final String TAG = "ContentHelper";
  // Dot pattern used to overlay characters under a selection.
  private static final BrailleCharacter SELECTION_DOTS = new BrailleCharacter("78");

  /**
   * Cursor position last passed to the translate method of the translator. We use this because it
   * is more reliable than the position maps inside contracted words. In the common case where there
   * is just one selection/focus on the display at the same time, this gives better results.
   * Otherwise, we fall back on the position map, whic is also used for keeping the pan position.
   */
  private TranslationResult currentTranslationResult;
  /** Display content without overlays for cursors, focus etc. */
  private BrailleWord brailleContent = new BrailleWord();
  /** Braille content, potentially with dots overlaid for cursors and focus. */
  private BrailleWord overlaidBrailleContent = brailleContent;

  private CharSequence originalText;
  private boolean isSplitParagraphs;
  private final TranslatorManager translatorManager;
  private final WrapStrategyRetriever wrapStrategyRetriever;
  private final Supplier<BrailleCharacter> cursorDots;
  private final Supplier<BrailleCharacter> reviewCursorDots;

  /** Whether the content is the review cursor's line, whose cursor has the review cursor dots. */
  private boolean reviewCursor;

  /** The rows after the line of a multi-line display that pages, and their width; 0 otherwise. */
  private int pageRows;

  private int pageRowWidth;

  /** The source of the content shown before, to keep a text field's page while typing in it. */
  @Nullable private Source lastSource;

  /** Sets the rows of a multi-line display that pages, or 0 for a single line. */
  public void setPage(int rowWidth, int rows) {
    pageRowWidth = rowWidth;
    pageRows = rows;
  }

  /** Rows of a multi-line display after the shown line, as cell ranges, for routing keys. */
  private List<int[]> rowsAfterWindow = new ArrayList<>();

  /** The routing position of the first cell of the first row after the shown line. */
  private int rowsAfterWindowBase;

  private int rowsAfterWindowWidth;

  /** Callback for ContentHelper. */
  interface WrapStrategyRetriever {
    WrapStrategy getWrapStrategy();
  }

  public ContentHelper(
      TranslatorManager translatorManager, WrapStrategyRetriever wrapStrategyRetriever) {
    this(translatorManager, wrapStrategyRetriever, () -> SELECTION_DOTS);
  }

  /** {@code cursorDots} gives the dots that show a cursor, as opposed to a selection. */
  public ContentHelper(
      TranslatorManager translatorManager,
      WrapStrategyRetriever wrapStrategyRetriever,
      Supplier<BrailleCharacter> cursorDots) {
    this(translatorManager, wrapStrategyRetriever, cursorDots, cursorDots);
  }

  /** {@code reviewCursorDots} gives the dots of the review cursor. */
  public ContentHelper(
      TranslatorManager translatorManager,
      WrapStrategyRetriever wrapStrategyRetriever,
      Supplier<BrailleCharacter> cursorDots,
      Supplier<BrailleCharacter> reviewCursorDots) {
    this.translatorManager = translatorManager;
    this.wrapStrategyRetriever = wrapStrategyRetriever;
    this.cursorDots = cursorDots;
    this.reviewCursorDots = reviewCursorDots;
  }

  public ContentHelper(TranslatorManager translatorManager, WrapStrategy wrapStrategy) {
    this(translatorManager, () -> wrapStrategy);
  }

  /** Generates display info needed by a displayer. */
  public DisplayInfo generateDisplayInfo(
      CharSequence text, int panStrategy, boolean isSplitParagraphs) {
    originalText = text;
    TranslationResult translationResult =
        translatorManager.getOutputTranslator().translate(text, NO_CURSOR);
    SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder(text);
    Range<Integer> selectionRangeToTranslate =
        DisplaySpans.findSelectionRange(spannableStringBuilder);
    int cursorByteStart =
        textToDisplayPosition(translationResult, selectionRangeToTranslate.getLower());
    int cursorByteEnd =
        textToDisplayPosition(translationResult, selectionRangeToTranslate.getUpper());
    return generateDisplayInfo(
        panStrategy,
        new SelectionRange(cursorByteStart, cursorByteEnd),
        /* beginningOfInput= */ 0,
        /* endOfInput= */ 0,
        isSplitParagraphs,
        translationResult,
        Source.DEFAULT,
        DisplaySpans.isReviewCursor(text));
  }

  /** Generates display info needed by a displayer. */
  @CanIgnoreReturnValue
  public DisplayInfo generateDisplayInfo(
      int panStrategy,
      SelectionRange selection,
      int beginningOfInput,
      int endOfInput,
      boolean isSplitParagraphs,
      TranslationResult translationResult,
      Source source) {
    return generateDisplayInfo(
        panStrategy,
        selection,
        beginningOfInput,
        endOfInput,
        isSplitParagraphs,
        translationResult,
        source,
        /* reviewCursor= */ false);
  }

  private DisplayInfo generateDisplayInfo(
      int panStrategy,
      SelectionRange selection,
      int beginningOfInput,
      int endOfInput,
      boolean isSplitParagraphs,
      TranslationResult translationResult,
      Source source,
      boolean reviewCursor) {
    this.reviewCursor = reviewCursor;
    WrapStrategy wrapStrategy = wrapStrategyRetriever.getWrapStrategy();
    // A text field's page on a multi-line display, kept while its cursor stays on it.
    int keptPageStart = -1;
    byte[] cellsBeforePage = null;
    if (pageRows > 0
        && source == Source.IME
        && lastSource == Source.IME
        && currentTranslationResult != null) {
      keptPageStart = wrapStrategy.getDisplayStart();
      cellsBeforePage =
          brailleContent.subword(0, min(keptPageStart, brailleContent.size())).toByteArray();
    }
    lastSource = source;
    int newPanPosition =
        getPanPosition(
            panStrategy,
            translationResult.text(),
            currentTranslationResult,
            translationResult,
            wrapStrategy.getDisplayStart(),
            wrapStrategy.getDisplayEnd());
    this.isSplitParagraphs = isSplitParagraphs;
    if (max(selection.start, selection.end) >= translationResult.cells().size()) {
      translationResult = TranslationResult.appendOneEmptyCell(translationResult);
    }
    currentTranslationResult = translationResult;
    brailleContent = translationResult.cells();
    overlaidBrailleContent = new BrailleWord(brailleContent);
    markSelection(selection.start, selection.end);
    wrapStrategy.setContent(isSplitParagraphs, translationResult, beginningOfInput, endOfInput);
    if (newPanPosition >= 0) {
      wrapStrategy.panTo(newPanPosition, /* fix= */ false);
    } else {
      wrapStrategy.panTo(selection.end, /* fix= */ true);
      if (cellsBeforePage != null) {
        keepPage(wrapStrategy, keptPageStart, cellsBeforePage, selection.end);
      }
    }
    return getDisplayInfo(
        translationResult.text(),
        wrapStrategy.getDisplayStart(),
        wrapStrategy.getDisplayEnd(),
        currentTranslationResult.brailleToTextPositions(),
        source);
  }

  /**
   * Moves the display starting and ending positions to the left of the current content and returns
   * the display info.
   */
  @Nullable
  @CanIgnoreReturnValue
  public DisplayInfo panUp(Source source) {
    WrapStrategy wrapStrategy = wrapStrategyRetriever.getWrapStrategy();
    return wrapStrategy.panUp()
        ? getDisplayInfo(
            currentTranslationResult.text(),
            wrapStrategy.getDisplayStart(),
            wrapStrategy.getDisplayEnd(),
            currentTranslationResult.brailleToTextPositions(),
            source)
        : null;
  }

  /**
   * Moves the display starting and ending positions to the left of the current content and returns
   * the display info.
   */
  @Nullable
  public DisplayInfo panDown(Source source) {
    WrapStrategy wrapStrategy = wrapStrategyRetriever.getWrapStrategy();
    return wrapStrategy.panDown()
        ? getDisplayInfo(
            currentTranslationResult.text(),
            wrapStrategy.getDisplayStart(),
            wrapStrategy.getDisplayEnd(),
            currentTranslationResult.brailleToTextPositions(),
            source)
        : null;
  }

  /** Retranslates the display info. This should only called when output language changes */
  @Nullable
  public DisplayInfo retranslate() {
    if (originalText == null) {
      return null;
    }
    return generateDisplayInfo(originalText, CellsContent.PAN_KEEP, isSplitParagraphs);
  }

  /** Gets the text position of given byte position. */
  public int transferByteIndexToTextIndex(int bytePosition) {
    return displayToTextPosition(currentTranslationResult, bytePosition);
  }

  /**
   * Breaks the content after the shown line into rows of a multi-line display. A routing key at
   * {@code lineWidth + row * width + column} afterwards routes to the cell in that row.
   */
  public RowWrapper.Result rowsAfterWindow(int lineWidth, int width, int maxRows) {
    rowsAfterWindowBase = lineWidth;
    rowsAfterWindowWidth = width;
    if (currentTranslationResult == null) {
      rowsAfterWindow = new ArrayList<>();
      return new RowWrapper.Result(rowsAfterWindow, false);
    }
    int start = wrapStrategyRetriever.getWrapStrategy().getNextLineStart();
    RowWrapper.Result result =
        RowWrapper.wrap(brailleContent, forcedBreaks(), start, width, maxRows);
    rowsAfterWindow = result.rows;
    return result;
  }

  /**
   * The first cell of the content after a page of a multi-line display: the shown line, then
   * {@code maxRows} rows of {@code width} cells. Blank cells after the page are skipped.
   */
  public int pageEnd(int width, int maxRows) {
    if (currentTranslationResult == null) {
      return 0;
    }
    int start = wrapStrategyRetriever.getWrapStrategy().getNextLineStart();
    RowWrapper.Result result =
        RowWrapper.wrap(brailleContent, forcedBreaks(), start, width, maxRows);
    int end = result.rows.isEmpty() ? start : result.rows.get(result.rows.size() - 1)[1];
    while (end < brailleContent.size() && brailleContent.get(end).isEmpty()) {
      end++;
    }
    return end;
  }

  /**
   * Shows the page from {@code pageStart} again if the content before it is unchanged and the
   * cursor at {@code cursor} is still on it, so that typing doesn't move the line to the top.
   */
  private void keepPage(
      WrapStrategy wrapStrategy, int pageStart, byte[] cellsBeforePage, int cursor) {
    if (pageStart > brailleContent.size()
        || !java.util.Arrays.equals(
            cellsBeforePage, brailleContent.subword(0, pageStart).toByteArray())) {
      return;
    }
    int cursorLine = wrapStrategy.getDisplayStart();
    wrapStrategy.panToLineStart(pageStart);
    int start = wrapStrategy.getDisplayStart();
    int end = pageEnd(pageRowWidth, pageRows);
    boolean onPage =
        cursor >= start && (cursor < end || (cursor == end && end >= brailleContent.size() - 1));
    if (!onPage) {
      wrapStrategy.panTo(cursorLine, /* fix= */ true);
    }
  }

  /** The first cell of the shown line. */
  public int displayStart() {
    return currentTranslationResult == null
        ? 0
        : wrapStrategyRetriever.getWrapStrategy().getDisplayStart();
  }

  /** Shows the line that starts at cell {@code position}, or returns null if there is no content. */
  @Nullable
  public DisplayInfo panTo(int position, Source source) {
    if (currentTranslationResult == null) {
      return null;
    }
    WrapStrategy wrapStrategy = wrapStrategyRetriever.getWrapStrategy();
    wrapStrategy.panToLineStart(position);
    return getDisplayInfo(
        currentTranslationResult.text(),
        wrapStrategy.getDisplayStart(),
        wrapStrategy.getDisplayEnd(),
        currentTranslationResult.brailleToTextPositions(),
        source);
  }

  /** Whether the content continues before the shown part. */
  public boolean hasTextBefore() {
    return currentTranslationResult != null && wrapStrategyRetriever.getWrapStrategy().canPanUp();
  }

  /** Whether the content continues after the shown part. */
  public boolean hasTextAfter() {
    return currentTranslationResult != null
        && wrapStrategyRetriever.getWrapStrategy().canPanDown();
  }

  /** The cells of a range of the content, with dots for cursors and selections. */
  public byte[] overlaidCells(int start, int end) {
    return overlaidBrailleContent.subword(start, end).toByteArray();
  }

  private Set<Integer> forcedBreaks() {
    Set<Integer> breaks = new HashSet<>();
    if (!isSplitParagraphs || currentTranslationResult == null) {
      return breaks;
    }
    CharSequence text = currentTranslationResult.text();
    ImmutableList<Integer> textToCell = currentTranslationResult.textToBraillePositions();
    int numCells = currentTranslationResult.cells().size();
    for (int i = 0; i < text.length(); ++i) {
      if (text.charAt(i) == '\n') {
        breaks.add((i + 1 < textToCell.size()) ? textToCell.get(i + 1) : numCells);
      }
    }
    return breaks;
  }

  /** Converts to the byte index of whole content. */
  public int toWholeContentIndex(int routingPosition) {
    if (!rowsAfterWindow.isEmpty()
        && rowsAfterWindowWidth > 0
        && routingPosition >= rowsAfterWindowBase) {
      int offset = routingPosition - rowsAfterWindowBase;
      int row = offset / rowsAfterWindowWidth;
      if (row < rowsAfterWindow.size()) {
        int[] range = rowsAfterWindow.get(row);
        int index = range[0] + offset % rowsAfterWindowWidth;
        return index < range[1] ? index : NO_CURSOR;
      }
      return NO_CURSOR;
    }
    // Offset argument by pan position and make sure it is less than the next split position.
    // For example it's 4-cell braille display. "hello" will be displayed in two pages.
    // First page: "hell"
    // Second page: "o"
    // If user is at the second page and clicks on the second routing button, it's out of range.
    WrapStrategy wrapStrategy = wrapStrategyRetriever.getWrapStrategy();
    int offsetArgument = routingPosition + wrapStrategy.getDisplayStart();
    if (offsetArgument >= wrapStrategy.getDisplayEnd()) {
      // The event is outside the currently displayed content, drop the event.
      BrailleDisplayLog.i(
          "User clicked on outside of the currently displayed content: " + offsetArgument, null);
      return NO_CURSOR;
    }
    return offsetArgument;
  }

  @Nullable
  private DisplayInfo getDisplayInfo(
      CharSequence text,
      int displayStart,
      int displayEnd,
      List<Integer> brailleToTextPositions,
      Source source) {
    if (text == null) {
      return null;
    }
    if (displayEnd < displayStart) {
      return null;
    }

    // Compute equivalent text and mapping.
    int textLeft =
        displayStart >= brailleToTextPositions.size()
            ? 0
            : brailleToTextPositions.get(displayStart);
    int textRight =
        displayEnd >= brailleToTextPositions.size()
            ? text.length()
            : brailleToTextPositions.get(displayEnd);
    // TODO: Prevent out of order brailleToTextPositions.
    if (textRight < textLeft) {
      textRight = textLeft;
    }
    StringBuilder newText = new StringBuilder(text.subSequence(textLeft, textRight));
    int[] trimmedBrailleToTextPositions = new int[displayEnd - displayStart];
    for (int i = 0; i < trimmedBrailleToTextPositions.length; i++) {
      if (displayStart + i < brailleToTextPositions.size()) {
        trimmedBrailleToTextPositions[i] = brailleToTextPositions.get(displayStart + i) - textLeft;
      } else {
        trimmedBrailleToTextPositions[i] = newText.length();
        newText.append(' ');
      }
    }

    // Store all data needed by refresh().
    BrailleWord displayedBraille = brailleContent.subword(displayStart, displayEnd);
    BrailleWord displayedOverlaidBraille;
    if (brailleContent != overlaidBrailleContent) {
      displayedOverlaidBraille = overlaidBrailleContent.subword(displayStart, displayEnd);
    } else {
      displayedOverlaidBraille = displayedBraille;
    }
    return DisplayInfo.builder()
        .setDisplayedBraille(ByteBuffer.wrap(displayedBraille.toByteArray()))
        .setDisplayedOverlaidBraille(ByteBuffer.wrap(displayedOverlaidBraille.toByteArray()))
        .setDisplayedText(newText.toString())
        .setDisplayedBrailleToTextPositions(
            stream(trimmedBrailleToTextPositions).boxed().collect(Collectors.toList()))
        .setBlink(!displayedBraille.equals(displayedOverlaidBraille))
        .setSource(source)
        .build();
  }

  /**
   * Gets the AccessibilityNodeInfoCompat of given byte position. When byte index is out of content
   * range or no matching accessibility node found will return null.
   */
  @Nullable
  public AccessibilityNodeInfoCompat getAccessibilityNodeInfo(int routingKeyIndex) {
    int byteIndexInWhole = toWholeContentIndex(routingKeyIndex);
    if (byteIndexInWhole == NO_CURSOR) {
      return null;
    }
    return DisplaySpans.getAccessibilityNodeFromPosition(
        displayToTextPosition(currentTranslationResult, byteIndexInWhole),
        currentTranslationResult.text());
  }

  /** Activates the clickable span in the index if possible. */
  public Optional<ClickableSpan[]> getClickableSpans(int byteIndex) {
    int textIndexInWhole = getTextCursorPosition(byteIndex);
    if (textIndexInWhole == NO_CURSOR) {
      return Optional.empty();
    }
    SpannableString spannableString = new SpannableString(currentTranslationResult.text());
    ClickableSpan[] spans =
        spannableString.getSpans(textIndexInWhole, textIndexInWhole, ClickableSpan.class);
    return Optional.of(spans);
  }

  /** Maps routing key to corresponding text cursor position. */
  public int getTextCursorPosition(int routingKeyIndex) {
    return transferByteIndexToTextIndex(toWholeContentIndex(routingKeyIndex));
  }

  private int findMatchingPanPosition(
      Spanned oldSpanned,
      Spanned newSpanned,
      TranslationResult oldTranslationResult,
      TranslationResult newTranslationResult,
      int oldDisplayStart,
      int oldDisplayEnd) {
    if (oldSpanned == null || newSpanned == null) {
      return NO_CURSOR;
    }
    return PanPositionMatcher.matchDisplayPosition(
        oldSpanned,
        oldTranslationResult.brailleToTextPositions(),
        oldTranslationResult.textToBraillePositions(),
        newSpanned,
        newTranslationResult.brailleToTextPositions(),
        newTranslationResult.textToBraillePositions(),
        oldDisplayStart,
        oldDisplayEnd);
  }

  private int getPanPosition(
      int panStrategy,
      CharSequence newText,
      TranslationResult oldTranslationResult,
      TranslationResult newTranslationResult,
      int oldDisplayStart,
      int oldDisplayEnd) {
    // Adjust the pan position according to the panning strategy.
    // Setting the position to -1 below means that the cursor position
    // returned by markCursor() will be used instead; if the pan
    // position is >= 0, then the cursor position will be ignored.
    // If the pan position is -1 and the cursor position is also -1
    // (no cursor), then the wrap strategy will reset the display to the
    // beginning of the line.
    int panPosition = NO_CURSOR;
    switch (panStrategy) {
      case CellsContent.PAN_RESET -> panPosition = 0;
      case CellsContent.PAN_KEEP -> {
        if (oldTranslationResult != null && oldTranslationResult.text() != null) {
          // We don't align the display position to the size of the display in this case so that
          // content doesn't jump around on the display if content before the current display
          // position changes size.
          panPosition =
              findMatchingPanPosition(
                  new SpannedString(oldTranslationResult.text()),
                  new SpannedString(newText),
                  oldTranslationResult,
                  newTranslationResult,
                  oldDisplayStart,
                  oldDisplayEnd);
        }
      }
      case CellsContent.PAN_CURSOR -> {}
      default -> BrailleDisplayLog.e(TAG, "Unknown pan strategy: " + panStrategy);
    }
    return panPosition;
  }

  /** Marks selection spans. If start is equal to end, only mark in overlaid braille. */
  private void markSelection(int start, int end) {
    if (start == NO_CURSOR || end == NO_CURSOR) {
      return;
    }
    if (start == end) {
      overlaidBrailleContent.set(
          start,
          overlaidBrailleContent
              .get(start)
              .union(reviewCursor ? reviewCursorDots.get() : cursorDots.get()));
    } else {
      for (int i = min(start, end); i < max(start, end) && i < overlaidBrailleContent.size(); ++i) {
        brailleContent.set(i, brailleContent.get(i).union(SELECTION_DOTS));
        overlaidBrailleContent.set(i, overlaidBrailleContent.get(i).union(SELECTION_DOTS));
      }
    }
  }

  private static int displayToTextPosition(
      TranslationResult translationResult, int displayPosition) {
    ImmutableList<Integer> posMap = translationResult.brailleToTextPositions();
    // Any position past-the-end of the position map maps to the
    // corresponding past-the-end position in the braille.
    if (displayPosition < 0) {
      return NO_CURSOR;
    } else if (displayPosition >= posMap.size()) {
      return translationResult.textToBraillePositions().size();
    }
    return posMap.get(displayPosition);
  }

  /** Returns braille character index of a text character index. May return {@link #NO_CURSOR}. */
  private static int textToDisplayPosition(TranslationResult translationResult, int textPosition) {
    ImmutableList<Integer> posMap = translationResult.textToBraillePositions();
    // Any position past-the-end of the position map maps to the
    // corresponding past-the-end position in the braille.
    if (textPosition < 0) {
      return NO_CURSOR;
    } else if (textPosition >= posMap.size()) {
      return translationResult.brailleToTextPositions().size();
    }
    return posMap.get(textPosition);
  }
}
