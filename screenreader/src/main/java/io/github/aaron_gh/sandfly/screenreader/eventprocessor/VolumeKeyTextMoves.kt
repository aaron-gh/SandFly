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

package io.github.aaron_gh.sandfly.screenreader.eventprocessor

import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.selector.SelectorController.Setting

/**
 * Volume keys > Volume keys move through text: while the reading control, or the navigation
 * setting of the focused item, moves through text, volume up moves to the previous character,
 * word, line, sentence or paragraph and volume down to the next, as swiping up and down does.
 */
object VolumeKeyTextMoves {
  private val TEXT_READING_CONTROLS =
    setOf(
      Setting.GRANULARITY_CHARACTERS,
      Setting.GRANULARITY_WORDS,
      Setting.GRANULARITY_LINES,
      Setting.GRANULARITY_SENTENCES,
      Setting.GRANULARITY_PARAGRAPHS,
    )

  /** Whether the reading control [setting] moves through text. */
  @JvmStatic fun isTextReadingControl(setting: Setting): Boolean = setting in TEXT_READING_CONTROLS

  /**
   * The command, as a gesture value resource, that a press of volume up, [isUp], or volume down
   * runs: moving by the reading control, [byReadingControl], or by the navigation setting.
   */
  @JvmStatic
  fun command(isUp: Boolean, byReadingControl: Boolean): Int =
    when {
      byReadingControl && isUp -> R.string.shortcut_value_selected_setting_previous_action
      byReadingControl -> R.string.shortcut_value_selected_setting_next_action
      isUp -> R.string.shortcut_value_previous_by_navigation_setting
      else -> R.string.shortcut_value_next_by_navigation_setting
    }
}
