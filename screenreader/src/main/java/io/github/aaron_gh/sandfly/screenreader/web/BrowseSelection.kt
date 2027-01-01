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

package io.github.aaron_gh.sandfly.screenreader.web

import android.text.TextUtils
import io.github.aaron_gh.sandfly.utils.output.CopySelection

/**
 * The selection of copying mode over a page's browse buffer.
 *
 * A page gives no selection of its own in static text to copy: Chromium refuses a selection set in
 * it. The buffer's text is SandFly's own, so what a move covers is kept here instead, and Copy
 * copies it, as it does the selection of a text field.
 */
object BrowseSelection {

  /**
   * Keeps what [move] covered in [selection], which is the selection of copying mode. Returns what
   * the move selected and deselected, or null when it covered nothing or there is no selection to
   * keep it in.
   */
  @JvmStatic
  fun record(
    selection: CopySelection,
    move: BrowseTextCursor.Move,
    forward: Boolean,
  ): CopySelection.Change? {
    val node = move.itemNode
    if (move.index < 0 || node == null || move.start < 0 || move.end < 0) {
      return null
    }
    val change = selection.move(node, move.itemText, move.start, move.end, forward) ?: return null
    if (TextUtils.isEmpty(change.selected) && TextUtils.isEmpty(change.deselected)) {
      return null
    }
    return change
  }
}
