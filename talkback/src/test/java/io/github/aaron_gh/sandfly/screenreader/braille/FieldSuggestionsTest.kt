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

package com.google.android.accessibility.talkback.braille

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FieldSuggestionsTest {
  @Test
  fun firstLookAfterTheKeyboardOpens_isNotAnnounced() {
    assertFalse(FieldSuggestionWatcher.shouldAnnounce(FieldSuggestionWatcher.UNKNOWN, 5))
  }

  @Test
  fun suggestionsThatAppearOrChange_areAnnounced() {
    assertTrue(FieldSuggestionWatcher.shouldAnnounce(0, 3))
    assertTrue(FieldSuggestionWatcher.shouldAnnounce(12, 4))
  }

  @Test
  fun sameNumberOrNone_isNotAnnounced() {
    assertFalse(FieldSuggestionWatcher.shouldAnnounce(4, 4))
    assertFalse(FieldSuggestionWatcher.shouldAnnounce(4, 0))
    assertFalse(FieldSuggestionWatcher.shouldAnnounce(0, 0))
  }

  @Test
  fun label_joinsTheTextsOfASuggestion() {
    assertEquals(
      "Jo Smith, Mobile 555 0100",
      FieldSuggestionFinder.joinLabel(listOf(" Jo Smith ", null, "", "Mobile 555 0100")),
    )
  }

  @Test
  fun label_leavesOutRepeats() {
    assertEquals("Jo Smith", FieldSuggestionFinder.joinLabel(listOf("Jo Smith", "Jo Smith")))
  }

  @Test
  fun label_ofNoText_isNull() {
    assertNull(FieldSuggestionFinder.joinLabel(listOf(null, " ")))
  }
}
