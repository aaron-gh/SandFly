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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VolumeKeyTextMovesTest {
  @Test
  fun textReadingControlsMoveThroughText() {
    assertTrue(VolumeKeyTextMoves.isTextReadingControl(Setting.GRANULARITY_CHARACTERS))
    assertTrue(VolumeKeyTextMoves.isTextReadingControl(Setting.GRANULARITY_WORDS))
    assertTrue(VolumeKeyTextMoves.isTextReadingControl(Setting.GRANULARITY_LINES))
    assertTrue(VolumeKeyTextMoves.isTextReadingControl(Setting.GRANULARITY_SENTENCES))
    assertTrue(VolumeKeyTextMoves.isTextReadingControl(Setting.GRANULARITY_PARAGRAPHS))
  }

  @Test
  fun otherReadingControlsKeepTheVolume() {
    assertFalse(VolumeKeyTextMoves.isTextReadingControl(Setting.GRANULARITY_DEFAULT))
    assertFalse(VolumeKeyTextMoves.isTextReadingControl(Setting.GRANULARITY_HEADINGS))
    assertFalse(VolumeKeyTextMoves.isTextReadingControl(Setting.GRANULARITY_LINKS))
    assertFalse(VolumeKeyTextMoves.isTextReadingControl(Setting.GRANULARITY_CONTROLS))
    assertFalse(VolumeKeyTextMoves.isTextReadingControl(Setting.GRANULARITY_WINDOWS))
    assertFalse(VolumeKeyTextMoves.isTextReadingControl(Setting.SPEECH_RATE))
    assertFalse(VolumeKeyTextMoves.isTextReadingControl(Setting.ACTIONS))
  }

  @Test
  fun volumeUpMovesBackAndVolumeDownOn() {
    assertEquals(
      R.string.shortcut_value_selected_setting_previous_action,
      VolumeKeyTextMoves.command(isUp = true, byReadingControl = true),
    )
    assertEquals(
      R.string.shortcut_value_selected_setting_next_action,
      VolumeKeyTextMoves.command(isUp = false, byReadingControl = true),
    )
    assertEquals(
      R.string.shortcut_value_previous_by_navigation_setting,
      VolumeKeyTextMoves.command(isUp = true, byReadingControl = false),
    )
    assertEquals(
      R.string.shortcut_value_next_by_navigation_setting,
      VolumeKeyTextMoves.command(isUp = false, byReadingControl = false),
    )
  }
}
