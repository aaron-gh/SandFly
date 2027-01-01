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

import static android.view.accessibility.AccessibilityEvent.TYPE_ANNOUNCEMENT;
import static android.view.accessibility.AccessibilityEvent.TYPE_VIEW_CLICKED;
import static android.view.accessibility.AccessibilityEvent.TYPE_VIEW_FOCUSED;
import static android.view.accessibility.AccessibilityEvent.TYPE_VIEW_SELECTED;
import static io.github.aaron_gh.sandfly.braille.brailledisplay.controller.CollectionCells.Shown.CELL;
import static io.github.aaron_gh.sandfly.braille.brailledisplay.controller.CollectionCells.Shown.EVENT_TEXT;
import static io.github.aaron_gh.sandfly.braille.brailledisplay.controller.CollectionCells.Shown.NONE;
import static org.junit.Assert.assertEquals;

import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.CollectionCells.Shown;
import org.junit.Test;

public class CollectionCellsTest {
  private static Shown fromGrid(int type) {
    return CollectionCells.shown(
        type,
        /* fromCollection= */ true,
        /* inputFocused= */ true,
        /* focusInCollection= */ true,
        /* focusOnSource= */ true);
  }

  private static Shown fromCell(int type, boolean focusOnCell) {
    return CollectionCells.shown(
        type,
        /* fromCollection= */ false,
        /* inputFocused= */ true,
        /* focusInCollection= */ true,
        focusOnCell);
  }

  @Test
  public void gridWithFocus_showsItsAnnouncementsAndSelections() {
    assertEquals(EVENT_TEXT, fromGrid(TYPE_ANNOUNCEMENT));
    assertEquals(EVENT_TEXT, fromGrid(TYPE_VIEW_SELECTED));
  }

  @Test
  public void gridTakingInputFocus_namesNoCell() {
    assertEquals(NONE, fromGrid(TYPE_VIEW_FOCUSED));
  }

  @Test
  public void cellSelectedOrFocused_showsTheCellUnlessSandFlyFocusIsOnIt() {
    assertEquals(CELL, fromCell(TYPE_VIEW_SELECTED, /* focusOnCell= */ false));
    assertEquals(CELL, fromCell(TYPE_VIEW_FOCUSED, /* focusOnCell= */ false));
    assertEquals(NONE, fromCell(TYPE_VIEW_SELECTED, /* focusOnCell= */ true));
    assertEquals(NONE, fromCell(TYPE_VIEW_FOCUSED, /* focusOnCell= */ true));
    assertEquals(EVENT_TEXT, fromCell(TYPE_ANNOUNCEMENT, /* focusOnCell= */ false));
  }

  @Test
  public void withoutInputFocusOrSandFlyFocusInTheCollection_showsNothing() {
    for (int type : new int[] {TYPE_ANNOUNCEMENT, TYPE_VIEW_SELECTED, TYPE_VIEW_FOCUSED}) {
      assertEquals(NONE, CollectionCells.shown(type, true, false, true, true));
      assertEquals(NONE, CollectionCells.shown(type, true, true, false, false));
      assertEquals(NONE, CollectionCells.shown(type, false, false, true, false));
      assertEquals(NONE, CollectionCells.shown(type, false, true, false, false));
    }
  }

  @Test
  public void otherEvents_showNothing() {
    assertEquals(NONE, fromGrid(TYPE_VIEW_CLICKED));
    assertEquals(NONE, fromCell(TYPE_VIEW_CLICKED, false));
  }
}
