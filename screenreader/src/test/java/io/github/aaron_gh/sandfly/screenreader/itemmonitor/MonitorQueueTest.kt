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

package io.github.aaron_gh.sandfly.screenreader.itemmonitor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MonitorQueueTest {

  @Test
  fun passesOverTheTextAtTheStart() {
    val queue = MonitorQueue(minGapMs = 500, initial = "10%")
    queue.offer("10%")
    assertEquals(-1L, queue.waitMs(1_000))
    assertNull(queue.take(1_000))
  }

  @Test
  fun speaksChangesOneAtATimeAndWaitsBetweenStarts() {
    val queue = MonitorQueue(minGapMs = 500, initial = "10%")
    queue.offer("20%")
    assertEquals("20%", queue.take(1_000))
    // Nothing starts while a text is spoken.
    queue.offer("30%")
    assertEquals(-1L, queue.waitMs(1_100))
    queue.done()
    assertEquals(300L, queue.waitMs(1_200))
    assertNull(queue.take(1_200))
    assertEquals("30%", queue.take(1_500))
    assertEquals("30%", queue.lastText)
  }

  @Test
  fun theNewestTextWins() {
    val queue = MonitorQueue(minGapMs = 500, initial = "a")
    queue.offer("b")
    queue.offer("c")
    assertEquals("c", queue.take(0))
    queue.done()
    // Back to the text spoken last before the next could start: nothing to say.
    queue.offer("d")
    queue.offer("c")
    assertEquals(-1L, queue.waitMs(1_000))
  }

  @Test
  fun passesOverEmptyText() {
    val queue = MonitorQueue(minGapMs = 0, initial = null)
    queue.offer(null)
    queue.offer("  ")
    assertEquals(-1L, queue.waitMs(0))
    queue.offer("Done")
    assertEquals("Done", queue.take(0))
  }
}
