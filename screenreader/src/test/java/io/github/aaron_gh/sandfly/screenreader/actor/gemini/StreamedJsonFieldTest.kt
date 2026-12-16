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

package io.github.aaron_gh.sandfly.screenreader.actor.gemini

import org.junit.Assert.assertEquals
import org.junit.Test

class StreamedJsonFieldTest {
  private fun read(field: StreamedJsonField, vararg deltas: String) =
    deltas.joinToString("") { field.append(it) }

  @Test
  fun theValueIsReadAsItArrivesWithEscapesSplitBetweenDeltas() {
    val field = StreamedJsonField("summary")
    assertEquals("", field.append("```json\n{\"type\": \"summary\", \"sum"))
    assertEquals("A chat", field.append("mary\" : \"A chat"))
    assertEquals(" with \"Sam\".\nHe ", field.append(" with \\\"Sam\\\".\\nHe "))
    assertEquals("", field.append("\\u00"))
    assertEquals("é", field.append("e9"))
    assertEquals(" asks.", field.append(" asks.\", \"top_images\": [\"x\"]}"))
    assertEquals("", field.append("\"summary\": \"again\""))
  }

  @Test
  fun aValueThatIsNotAStringGivesNothing() {
    assertEquals("", read(StreamedJsonField("summary"), "{\"summary\": null, \"x\": \"y\"}"))
  }

  @Test
  fun theValueIsBounded() {
    val field = StreamedJsonField("summary", maxChars = 5)
    assertEquals("Hello", read(field, "{\"summary\": \"Hello there\"}"))
  }
}
