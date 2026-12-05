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

package io.github.aaron_gh.sandfly.screenreader.listreading

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReadQueueTest {

  @Test
  fun readsOneAtATimeAndWaitsBetweenStarts() {
    val queue = ReadQueue(maxPending = 5, minGapMs = 500)
    queue.add(listOf("a", "b"))
    assertEquals(0L, queue.waitMs(1_000))
    assertEquals("a", queue.take(1_000))
    // Nothing starts while an item is spoken.
    assertEquals(-1L, queue.waitMs(1_100))
    assertNull(queue.take(1_100))
    queue.done()
    assertEquals(300L, queue.waitMs(1_200))
    assertNull(queue.take(1_200))
    assertEquals("b", queue.take(1_500))
    queue.done()
    assertEquals(-1L, queue.waitMs(3_000))
  }

  @Test
  fun keepsOnlyTheNewestWaiting() {
    val queue = ReadQueue(maxPending = 3, minGapMs = 0)
    queue.add(listOf("1", "2", "3", "4", "5"))
    assertEquals(3, queue.size)
    assertEquals("3", queue.take(0))
  }

  @Test
  fun clearDropsEverything() {
    val queue = ReadQueue(maxPending = 3, minGapMs = 0)
    queue.add(listOf("1", "2"))
    queue.take(0)
    queue.clear()
    assertEquals(-1L, queue.waitMs(10))
    queue.add(listOf("3"))
    assertEquals("3", queue.take(10))
  }
}
