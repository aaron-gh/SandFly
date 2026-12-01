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

package com.google.android.accessibility.brailleime

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FieldSuggestionCursorTest {
  private val contacts = listOf("Jo Smith", "John Brown", "Joan Lee")

  @Test
  fun noSuggestions_isNone() {
    val cursor = FieldSuggestionCursor()
    assertEquals(FieldSuggestionCursor.NONE, cursor.move(emptyList(), forward = true))
    assertEquals(FieldSuggestionCursor.NONE, cursor.choice(emptyList()))
    assertNull(cursor.current)
  }

  @Test
  fun firstMove_goesToTheFirstOrLast() {
    assertEquals(0, FieldSuggestionCursor().move(contacts, forward = true))
    assertEquals(2, FieldSuggestionCursor().move(contacts, forward = false))
  }

  @Test
  fun moves_stopAtTheEnds() {
    val cursor = FieldSuggestionCursor()
    assertEquals(0, cursor.move(contacts, forward = true))
    assertEquals(1, cursor.move(contacts, forward = true))
    assertEquals(2, cursor.move(contacts, forward = true))
    assertEquals(FieldSuggestionCursor.END, cursor.move(contacts, forward = true))
    assertEquals("Joan Lee", cursor.current)
    assertEquals(1, cursor.move(contacts, forward = false))
    assertEquals(0, cursor.move(contacts, forward = false))
    assertEquals(FieldSuggestionCursor.END, cursor.move(contacts, forward = false))
    assertEquals("Jo Smith", cursor.current)
  }

  @Test
  fun listFilteredByTyping_keepsTheSuggestionByLabel() {
    val cursor = FieldSuggestionCursor()
    cursor.move(contacts, forward = true)
    cursor.move(contacts, forward = true)
    // "Joh" leaves John Brown, now first, followed by a new match.
    val filtered = listOf("John Brown", "Johanna White")
    assertEquals(0, cursor.choice(filtered))
    assertEquals(1, cursor.move(filtered, forward = true))
  }

  @Test
  fun suggestionGoneFromTheList_startsAgain() {
    val cursor = FieldSuggestionCursor()
    cursor.move(contacts, forward = true)
    val filtered = listOf("John Brown", "Joan Lee")
    assertEquals(0, cursor.choice(filtered))
    assertEquals(0, cursor.move(filtered, forward = true))
  }

  @Test
  fun choiceWithoutAMove_isTheFirst() {
    val cursor = FieldSuggestionCursor()
    assertEquals(0, cursor.choice(contacts))
    cursor.move(contacts, forward = false)
    assertEquals(2, cursor.choice(contacts))
    cursor.reset()
    assertEquals(0, cursor.choice(contacts))
  }
}
