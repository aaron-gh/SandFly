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

package io.github.aaron_gh.sandfly.screenreader.translation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TranslateFieldCommandTest {
  private fun translated(text: String, start: Int, end: Int): String? =
    TranslateFieldCommand.rangeToTranslate(text, start, end)?.let { text.substring(it) }

  @Test
  fun allTheTextWhenNothingIsSelected() {
    assertEquals("Hello world", translated("Hello world", 5, 5))
    assertEquals("Hello world", translated("Hello world", -1, -1))
  }

  @Test
  fun onlyTheSelectionInEitherDirection() {
    assertEquals("world", translated("Hello world", 6, 11))
    assertEquals("world", translated("Hello world", 11, 6))
  }

  @Test
  fun whiteSpaceAroundTheTextStays() {
    assertEquals("Hello\nworld", translated("  Hello\nworld\n", 0, 0))
    assertEquals("world", translated("Hello world bye", 5, 12))
  }

  @Test
  fun nothingWithoutText() {
    assertNull(translated("", 0, 0))
    assertNull(translated(" \n", 0, 0))
    assertNull(translated("Hello world", 5, 6))
  }

  @Test
  fun aSelectionPastTheEndIsCut() {
    assertEquals("world", translated("Hello world", 6, 40))
    assertNull(translated("Hello", 8, 12))
  }
}
