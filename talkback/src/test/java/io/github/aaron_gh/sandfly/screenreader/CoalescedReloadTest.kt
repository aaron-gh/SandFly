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

package com.google.android.accessibility.talkback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CoalescedReloadTest {
  private val queue = ArrayDeque<Runnable>()
  private val reloads = mutableListOf<Set<String?>>()
  private var onReload: (Set<String?>) -> Unit = {}
  private val coalesced =
    CoalescedReload(
      post = { queue.addLast(it) },
      removePosted = { queue.remove(it) },
      reload = {
        reloads += it
        onReload(it)
      },
    )

  private fun runQueue() {
    while (queue.isNotEmpty()) queue.removeFirst().run()
  }

  @Test
  fun aLoneChange_reloadsAtOnce() {
    coalesced.onChanged("a")
    assertEquals(listOf(setOf("a")), reloads)
    runQueue()
    assertEquals(listOf(setOf("a")), reloads)
  }

  @Test
  fun aBatchOfChanges_reloadsAtOnceAndOnceMoreForTheRest() {
    for (i in 1..100) coalesced.onChanged("key$i")
    assertEquals(1, reloads.size)
    runQueue()
    assertEquals(2, reloads.size)
    assertEquals(99, reloads[1].size)
  }

  @Test
  fun changesQueuedBeforeTheReload_areReloadedWithIt() {
    coalesced.onChanged("a")
    // Other messages already in the queue, such as changes from another thread, come first.
    queue.addFirst(Runnable { coalesced.onChanged("b") })
    queue.addFirst(Runnable { coalesced.onChanged("c") })
    runQueue()
    assertEquals(listOf(setOf("a"), setOf("c", "b")), reloads)
  }

  @Test
  fun afterTheMainThreadGetsToIt_aChangeReloadsAtOnceAgain() {
    coalesced.onChanged("a")
    runQueue()
    coalesced.onChanged("b")
    assertEquals(listOf(setOf("a"), setOf("b")), reloads)
  }

  @Test
  fun aChangeDuringAReload_isReloadedAfterIt_notInsideIt() {
    var depth = 0
    onReload = {
      depth++
      assertEquals(1, depth)
      if (it == setOf("a")) coalesced.onChanged("written by the reload")
      depth--
    }
    coalesced.onChanged("a")
    assertEquals(listOf(setOf<String?>("a")), reloads)
    runQueue()
    assertEquals(listOf(setOf<String?>("a"), setOf<String?>("written by the reload")), reloads)
  }

  @Test
  fun cancel_dropsTheWaitingReload() {
    coalesced.onChanged("a")
    coalesced.onChanged("b")
    coalesced.cancel()
    assertTrue(queue.isEmpty())
    runQueue()
    assertEquals(listOf(setOf("a")), reloads)
  }

  @Test
  fun keyFor_passesTheSpecialKeyOrAllWhenSeveralChanged() {
    assertEquals("a", CoalescedReload.keyFor(setOf("a"), "cache"))
    assertNull(CoalescedReload.keyFor(setOf("a", null), "cache"))
    assertEquals("cache", CoalescedReload.keyFor(setOf("a", "cache"), "cache"))
    assertEquals("a", CoalescedReload.keyFor(setOf("a", "b"), "cache"))
  }
}
