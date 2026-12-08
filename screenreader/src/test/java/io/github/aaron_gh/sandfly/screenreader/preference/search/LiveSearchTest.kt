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

package io.github.aaron_gh.sandfly.screenreader.preference.search

import org.junit.Assert.assertEquals
import org.junit.Test

class LiveSearchTest {

  @Test
  fun chosenResultIsFocusedWhereItIsNow() {
    assertEquals(2, LiveSearch.rowToFocus(listOf("x", "y", "a"), "a", 0))
  }

  @Test
  fun rowInThePlaceOfAResultNoLongerFoundIsFocused() {
    // The added command left the list: the one after it takes its place.
    assertEquals(1, LiveSearch.rowToFocus(listOf("a", "c", "d"), "b", 1))
    // The last one left: the one before it.
    assertEquals(1, LiveSearch.rowToFocus(listOf("a", "b"), "c", 2))
  }

  @Test
  fun nothingIsFocusedWithoutResults() {
    assertEquals(-1, LiveSearch.rowToFocus(emptyList(), "a", 0))
  }
}
