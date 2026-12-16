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

package io.github.aaron_gh.sandfly.screenreader.braille

import io.github.aaron_gh.sandfly.screenreader.selector.SelectorController.Setting
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The braille keyboard switches granularity only with a cursor granularity and one more. */
class BrailleGranularitySwitchTest {
  private fun valid(vararg available: Setting) =
    SandFlyForBrailleImeImpl.isSwitchGranularityValid(available.toList())

  @Test
  fun needsACursorGranularityAndOneMore() {
    assertFalse(valid())
    assertFalse(valid(Setting.GRANULARITY_WORDS))
    assertFalse(valid(Setting.GRANULARITY_TYPO, Setting.TABLET_HELD_UP_FACES_AWAY))
    assertTrue(valid(Setting.GRANULARITY_WORDS, Setting.GRANULARITY_LINES))
    assertTrue(valid(Setting.GRANULARITY_CHARACTERS, Setting.GRANULARITY_TYPO))
    assertTrue(valid(Setting.GRANULARITY_PARAGRAPHS, Setting.TABLET_HELD_UP_FACES_AWAY))
  }

  @Test
  fun ignoresOtherReadingControls() {
    assertFalse(valid(Setting.GRANULARITY_WORDS, Setting.SPEECH_RATE, Setting.ACTIONS))
  }
}
