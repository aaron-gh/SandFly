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

package io.github.aaron_gh.sandfly.screenreader

import org.junit.Assert.assertEquals
import org.junit.Test

class MainThreadStallLoggerTest {
  private fun frame(number: Int) =
    StackTraceElement("io.github.Example", "method$number", "Example.java", number)

  @Test
  fun stallNoteNamesTheInnermostFramesOnOneLine() {
    assertEquals(
      "Blocked for 850 ms: Example.method1:1 < Example.method2:2",
      MainThreadStallLogger.stallNote(850, arrayOf(frame(1), frame(2))),
    )
    assertEquals("Blocked for 100 ms", MainThreadStallLogger.stallNote(100, null))
  }

  @Test
  fun stallNoteIsBounded() {
    val note = MainThreadStallLogger.stallNote(100, Array(60) { frame(it) })

    assertEquals(12, note.split(" < ").size)
  }

  @Test
  fun describeMessage_namesTheCallbackClass() {
    assertEquals(
      "FocusProcessorForLogicalNavigation\$\$ExternalSyntheticLambda28",
      MainThreadStallLogger.describeMessage(
        "<<<<< Finished to Handler (android.os.Handler) {b542f04} " +
          "io.github.aaron_gh.sandfly.screenreader.focusmanagement." +
          "FocusProcessorForLogicalNavigation\$\$ExternalSyntheticLambda28@880e57"
      ),
    )
  }

  @Test
  fun describeMessage_withoutCallback_namesTheHandlerClass() {
    assertEquals(
      "HandlerCaller\$MyHandler",
      MainThreadStallLogger.describeMessage(
        "<<<<< Finished to Handler (com.android.internal.os.HandlerCaller\$MyHandler) {7211cb4} null"
      ),
    )
  }

  @Test
  fun describeMessage_unknownFormat_isKeptShort() {
    assertEquals("x".repeat(80), MainThreadStallLogger.describeMessage("x".repeat(200)))
  }

  @Test
  fun workSince_whileStallsAreNotLogged_isNull() {
    assertEquals(null, MainThreadStallLogger.workSince(0))
  }
}
