package io.github.aaron_gh.sandfly.braille.brailledisplay.controller.wrapping;

import io.github.aaron_gh.sandfly.braille.interfaces.BrailleWord;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Breaks braille into rows of a multi-line display at spaces, and at forced breaks such as
 * newlines. Spaces at the start of a row are left out.
 */
public final class RowWrapper {

  /** The rows found, as cell ranges, and whether braille is left after them. */
  public static final class Result {
    /** Each row as {start, end}, end exclusive. */
    public final List<int[]> rows;

    /** Whether cells other than spaces are left after the last row. */
    public final boolean continues;

    public Result(List<int[]> rows, boolean continues) {
      this.rows = rows;
      this.continues = continues;
    }
  }

  private RowWrapper() {}

  /**
   * Breaks {@code cells} from {@code start} into at most {@code maxRows} rows of {@code width}
   * cells. A row never continues past a position in {@code forcedBreaks}.
   */
  public static Result wrap(
      BrailleWord cells, Set<Integer> forcedBreaks, int start, int width, int maxRows) {
    List<int[]> rows = new ArrayList<>();
    int size = cells.size();
    if (width <= 0 || maxRows <= 0) {
      return new Result(rows, skipSpaces(cells, Math.max(0, start)) < size);
    }
    int position = Math.max(0, start);
    while (rows.size() < maxRows) {
      position = skipSpaces(cells, position);
      if (position >= size) {
        return new Result(rows, false);
      }
      int end = Math.min(position + width, size);
      int forced = firstForcedBreak(forcedBreaks, position, end);
      if (forced > position) {
        end = forced;
      } else if (end < size && !isSpace(cells, end)) {
        int lastSpace = -1;
        for (int i = end - 1; i > position; i--) {
          if (isSpace(cells, i)) {
            lastSpace = i;
            break;
          }
        }
        if (lastSpace > position) {
          end = lastSpace;
        }
      }
      int rowEnd = end;
      while (rowEnd > position && isSpace(cells, rowEnd - 1)) {
        rowEnd--;
      }
      rows.add(new int[] {position, Math.max(rowEnd, position)});
      position = end;
    }
    return new Result(rows, skipSpaces(cells, position) < size);
  }

  private static int firstForcedBreak(Set<Integer> forcedBreaks, int start, int end) {
    int first = -1;
    for (int point : forcedBreaks) {
      if (point > start && point <= end && (first < 0 || point < first)) {
        first = point;
      }
    }
    return first;
  }

  private static int skipSpaces(BrailleWord cells, int position) {
    while (position < cells.size() && isSpace(cells, position)) {
      position++;
    }
    return position;
  }

  private static boolean isSpace(BrailleWord cells, int index) {
    return cells.get(index).isEmpty();
  }
}
