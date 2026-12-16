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

package io.github.aaron_gh.sandfly.screenreader.keyboard

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackspaceAtStartTest {
  private fun atStart(
    start: Int,
    end: Int,
    hint: Boolean = false,
    empty: Boolean = false,
    password: Boolean = false,
  ) = BackspaceAtStart.isAtStart(start, end, hint, empty, password)

  @Test
  fun nothingToDeleteAtTheStartWithNothingSelected() {
    assertTrue(atStart(0, 0))
    assertTrue(atStart(0, 0, empty = true))
    assertTrue(atStart(3, 3, hint = true))
  }

  @Test
  fun somethingToDeleteAfterTheStartOrWithASelection() {
    assertFalse(atStart(1, 1))
    assertFalse(atStart(0, 4))
    assertFalse(atStart(4, 0))
  }

  @Test
  fun withoutACursorOnlyAnEmptyFieldThatIsNotAPassword() {
    assertTrue(atStart(-1, -1, empty = true))
    assertFalse(atStart(-1, -1))
    assertFalse(atStart(-1, -1, empty = true, password = true))
  }

  @Test
  fun eachPressAtTheStartPlays() {
    val backspace = BackspaceAtStart()
    assertTrue(backspace.shouldPlay(repeatCount = 0, atStart = true))
    assertTrue(backspace.shouldPlay(repeatCount = 0, atStart = true))
    assertFalse(backspace.shouldPlay(repeatCount = 0, atStart = false))
  }

  @Test
  fun aHeldKeyPlaysOnceWhenItReachesTheStart() {
    val backspace = BackspaceAtStart()
    assertFalse(backspace.shouldPlay(repeatCount = 0, atStart = false))
    assertFalse(backspace.shouldPlay(repeatCount = 1, atStart = false))
    assertTrue(backspace.shouldPlay(repeatCount = 2, atStart = true))
    assertFalse(backspace.shouldPlay(repeatCount = 3, atStart = true))
    assertFalse(backspace.shouldPlay(repeatCount = 4, atStart = true))
  }

  @Test
  fun aKeyHeldAtTheStartPlaysOnlyOnThePress() {
    val backspace = BackspaceAtStart()
    assertTrue(backspace.shouldPlay(repeatCount = 0, atStart = true))
    assertFalse(backspace.shouldPlay(repeatCount = 1, atStart = true))
  }
}
