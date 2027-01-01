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

package io.github.aaron_gh.sandfly.screenreader.dictation

import io.github.aaron_gh.sandfly.whisper.TinyAsrModel
import org.junit.Assert.assertEquals
import org.junit.Test

class TinyAsrModelTest {
  @Test
  fun parseJsonPieces_joinsWordsAndSkipsMalformedLines() {
    val raw =
      listOf(
          """[{"text":"Hello","join":false},{"text":",","join":true},{"text":"world","join":false}]""",
          "not valid json {",
          """[{"text":"!","join":true},{"text":"Next","join":false}]""",
        )
        .joinToString("\n")
    assertEquals("Hello, world! Next", TinyAsrModel.parseJsonPieces(raw))
    assertEquals("", TinyAsrModel.parseJsonPieces("   \n\n  "))
  }
}
