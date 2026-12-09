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

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BatteryNotesTest {
  private fun stat(id: Int, name: String, utime: Long, stime: Long): String =
    "$id ($name) S 1 2 3 0 -1 4194368 100 0 0 0 $utime $stime 0 0 20 0 30 0 100 0 0"

  @Test
  fun threadsOfOneKindAreAddedTogetherBusiestFirst() {
    val times =
      BatteryNotes.threadTimes(
        listOf(
          stat(100, "aron_gh.sandfly", 300, 100),
          stat(101, "binder:100_1", 50, 50),
          stat(102, "binder:100_A", 100, 0),
          stat(103, "RenderThread", 500, 200),
          stat(104, "pool-3-thread-2", 1, 1),
        ),
        ticks = 100,
        mainId = 100,
      )
    assertEquals(listOf("RenderThread", "main", "binder", "pool-3-thread"), times.keys.toList())
    assertEquals(7_000L, times["RenderThread"])
    assertEquals(4_000L, times["main"])
    assertEquals(2_000L, times["binder"])
  }

  @Test
  fun threadNameWithBracketsAndSpaces() {
    val times = BatteryNotes.threadTimes(listOf(stat(5, "a (b) c", 10, 0)), 100, mainId = 1)
    assertEquals(100L, times["a (b) c"])
  }

  @Test
  fun durations() {
    assertEquals("350 ms", BatteryNotes.duration(350))
    assertEquals("42s", BatteryNotes.duration(42_000))
    assertEquals("3m 5s", BatteryNotes.duration(185_000))
    assertEquals("1h 33m 49s", BatteryNotes.duration(5_629_000))
  }

  @Test
  fun describeGivesThisProcessAndAudio() {
    val text = BatteryNotes.describe(RuntimeEnvironment.getApplication())
    assertNotNull(text)
    assertTrue(text!!, text.contains("This process: running"))
    assertTrue(text, text.contains("Low-latency track: played"))
  }
}
