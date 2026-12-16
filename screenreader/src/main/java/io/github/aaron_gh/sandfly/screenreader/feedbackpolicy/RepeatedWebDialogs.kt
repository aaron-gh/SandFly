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

package io.github.aaron_gh.sandfly.screenreader.feedbackpolicy

import java.util.function.BooleanSupplier

/**
 * Finds a web dialog's pane-appeared event that repeats the last one spoken, for the same dialog:
 * Chromium sends one each time the dialog's content is created, also while the dialog stays open.
 * A repeat is one within [REPEAT_MS] of the spoken one, or one while accessibility focus is inside
 * the dialog. [clear] forgets the dialog, when a pane disappears or the windows change, so that a
 * dialog opened again is spoken again.
 */
class RepeatedWebDialogs {
  /** The dialog last spoken, compared with equals, as nodes are by their window and ID. */
  private var lastDialog: Any? = null
  private var lastMs = 0L

  /**
   * Returns whether the pane-appeared event of [dialog] repeats the last one spoken, and otherwise
   * records it as spoken. [focusInside] is asked only for the dialog last spoken.
   */
  fun isRepeated(dialog: Any, nowMs: Long, focusInside: BooleanSupplier): Boolean {
    if (dialog == lastDialog && (nowMs - lastMs < REPEAT_MS || focusInside.asBoolean)) {
      return true
    }
    lastDialog = dialog
    lastMs = nowMs
    return false
  }

  fun clear() {
    lastDialog = null
  }

  companion object {
    const val REPEAT_MS = 1500L
  }
}
