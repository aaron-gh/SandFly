/*
 * Copyright 2027 SandFly contributors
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

import android.view.accessibility.AccessibilityEvent;

/**
 * Which cell a grid, table or list shows on the braille display when it names the cell it moved
 * to while input focus is on it and SandFly focus stays on it or an item in it, as Google Sheets
 * does with the arrow keys: it announces the cell, or reports it selected or focused, and SandFly
 * focus doesn't move.
 */
final class CollectionCells {
  /** The event types a collection names its cell with. */
  static final int EVENT_MASK =
      AccessibilityEvent.TYPE_ANNOUNCEMENT
          | AccessibilityEvent.TYPE_VIEW_SELECTED
          | AccessibilityEvent.TYPE_VIEW_FOCUSED;

  /** What the display shows for an event. */
  enum Shown {
    /** Nothing: the event goes the usual way. */
    NONE,
    /** The event's text. */
    EVENT_TEXT,
    /** The event's source, a cell in the collection. */
    CELL,
  }

  private CollectionCells() {}

  /**
   * What to show for an event of {@code eventType} whose source is the collection itself ({@code
   * fromCollection}) or an item in it. {@code inputFocused} is whether the collection or the source
   * has input focus, {@code focusInCollection} whether SandFly focus is on the collection or an
   * item in it, and {@code focusOnSource} whether SandFly focus is on the source.
   */
  static Shown shown(
      int eventType,
      boolean fromCollection,
      boolean inputFocused,
      boolean focusInCollection,
      boolean focusOnSource) {
    if (!inputFocused || !focusInCollection) {
      return Shown.NONE;
    }
    switch (eventType) {
      case AccessibilityEvent.TYPE_ANNOUNCEMENT:
        return Shown.EVENT_TEXT;
      case AccessibilityEvent.TYPE_VIEW_SELECTED:
        if (fromCollection) {
          return Shown.EVENT_TEXT;
        }
        return focusOnSource ? Shown.NONE : Shown.CELL;
      case AccessibilityEvent.TYPE_VIEW_FOCUSED:
        // The collection itself taking input focus names no cell.
        return (fromCollection || focusOnSource) ? Shown.NONE : Shown.CELL;
      default:
        return Shown.NONE;
    }
  }
}
