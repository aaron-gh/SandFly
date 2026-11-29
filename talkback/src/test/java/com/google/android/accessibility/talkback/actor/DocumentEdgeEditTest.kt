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

package com.google.android.accessibility.talkback.actor

import com.google.android.accessibility.talkback.actor.voicecommands.VoiceTextRanges.Plan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class DocumentEdgeEditTest {
  private val text = "First line.\nSecond line. "

  @Test
  fun copyToEnd_copiesFromTheCursorWithoutTheWhiteSpaceAtTheEnds() {
    assertEquals(Plan.Edit(12, 24), DocumentEdgeEdit.plan(text, 11, 11, copy = true, end = true))
  }

  @Test
  fun copyToStart_copiesFromTheCursorToTheStart() {
    assertEquals(Plan.Edit(0, 5), DocumentEdgeEdit.plan(text, 5, 5, copy = true, end = false))
  }

  @Test
  fun deleteToEnd_deletesEverythingAfterTheCursor() {
    assertEquals(Plan.Edit(11, 25), DocumentEdgeEdit.plan(text, 11, 11, copy = false, end = true))
  }

  @Test
  fun deleteToStart_deletesEverythingBeforeTheCursor() {
    assertEquals(Plan.Edit(0, 12), DocumentEdgeEdit.plan(text, 12, 12, copy = false, end = false))
  }

  @Test
  fun withASelection_goesFromItsEndOrStart() {
    assertEquals(Plan.Edit(9, 25), DocumentEdgeEdit.plan(text, 9, 3, copy = false, end = true))
    assertEquals(Plan.Edit(0, 3), DocumentEdgeEdit.plan(text, 9, 3, copy = false, end = false))
  }

  @Test
  fun atTheStartOrEnd_hasNothingToDo() {
    assertEquals(Plan.AtEdge(end = true), DocumentEdgeEdit.plan(text, 25, 25, copy = true, end = true))
    assertEquals(Plan.AtEdge(end = false), DocumentEdgeEdit.plan(text, 0, 0, copy = false, end = false))
    assertEquals(Plan.AtEdge(end = true), DocumentEdgeEdit.plan("", 0, 0, copy = false, end = true))
  }

  @Test
  fun deleteNeedsAFocusedFieldWithACursor() {
    assertTrue(DocumentEdgeEdit.hasKnownCursor(true, 3, 3))
    assertFalse(DocumentEdgeEdit.hasKnownCursor(true, -1, -1))
    assertFalse(DocumentEdgeEdit.hasKnownCursor(true, 0, -1))
    assertFalse(DocumentEdgeEdit.hasKnownCursor(false, 0, 0))
  }

  @Test
  fun noCursor_isTheEndOfTheText() {
    assertEquals(Plan.Edit(0, 25), DocumentEdgeEdit.plan(text, -1, -1, copy = false, end = false))
  }
}
