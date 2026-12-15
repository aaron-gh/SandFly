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

package io.github.aaron_gh.sandfly.screenreader.report

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class LateInputNotesTest {
  @After
  fun tearDown() {
    LateInputNotes.clear()
    ReportNotes.lateInput.clear()
  }

  @Test
  fun touchEndHandledInTime_leavesNoNote() {
    LateInputNotes.onTouchEnd(eventTimeMs = 1_000, nowMs = 1_000 + LateInputNotes.LATE_MS - 1)

    assertNull(ReportNotes.lateInput.read())
  }

  @Test
  fun lateTouchEnd_isNotedWithTheTimeSinceTheWindowChange() {
    LateInputNotes.onWindowChange(nowMs = 10_000)
    LateInputNotes.onTouchEnd(eventTimeMs = 12_500, nowMs = 13_950)

    val note = ReportNotes.lateInput.read()!!
    assertTrue(
      note,
      note.endsWith(
        "Touch end handled 1450 ms after Android sent it, 2.5 s after a window change"
      ),
    )
  }

  @Test
  fun slowHover_isNotedWithHowLongItsHandlingTook() {
    LateInputNotes.onHoverHandled(eventTimeMs = 5_000, startMs = 5_050, endMs = 5_400)

    val note = ReportNotes.lateInput.read()!!
    assertTrue(
      note,
      note.endsWith(
        "Hover handled 400 ms after the app sent it, in 350 ms, " +
          "no window change in the 10 s before"
      ),
    )
  }

  @Test
  fun quickHover_leavesNoNote() {
    LateInputNotes.onHoverHandled(eventTimeMs = 5_000, startMs = 5_000, endMs = 5_100)

    assertNull(ReportNotes.lateInput.read())
  }

  @Test
  fun note_namesTheMainThreadWork() {
    assertEquals(
      "Touch end handled 400 ms after Android sent it, 0.0 s after a window change. " +
        "Main thread: 180 ms HandlerCaller\$MyHandler",
      LateInputNotes.note(
        "Touch end handled 400 ms after Android sent it",
        windowChangeMs = 2_000,
        eventTimeMs = 1_900,
        work = "180 ms HandlerCaller\$MyHandler",
      ),
    )
  }

  @Test
  fun note_windowChangeLongBefore_isNotNamed() {
    assertEquals(
      "Hover, no window change in the 10 s before",
      LateInputNotes.note("Hover", windowChangeMs = 0, eventTimeMs = 20_000, work = null),
    )
  }
}
