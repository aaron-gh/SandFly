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

package io.github.aaron_gh.sandfly.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RootRetryTimesTest {
  private val times = RootRetryTimes()

  @Test
  fun aWindowNotTriedIsAsked() {
    assertFalse(times.isWaiting(1, 1_000))
  }

  @Test
  fun aQuickFailureWaitsTheShortestTime() {
    times.onFailed(1, 1_000, 1_000)
    assertTrue(times.isWaiting(1, 1_249))
    assertFalse(times.isWaiting(1, 1_250))
    // Other windows are asked.
    assertFalse(times.isWaiting(2, 1_100))
  }

  @Test
  fun aSlowFailureWaitsTwiceAsLong() {
    times.onFailed(1, 1_000, 1_400)
    assertTrue(times.isWaiting(1, 2_199))
    assertFalse(times.isWaiting(1, 2_200))
  }

  @Test
  fun theWaitIsAtMostTwoSeconds() {
    times.onFailed(1, 1_000, 6_000)
    assertTrue(times.isWaiting(1, 7_999))
    assertFalse(times.isWaiting(1, 8_000))
  }

  @Test
  fun aFetchedRootEndsTheWait() {
    times.onFailed(1, 1_000, 1_000)
    times.onFetched(1)
    assertFalse(times.isWaiting(1, 1_001))
  }

  @Test
  fun closedWindowsAreForgotten() {
    times.onFailed(1, 1_000, 1_000)
    times.onFailed(2, 1_000, 1_000)
    times.retainShown { it == 2 }
    assertFalse(times.isWaiting(1, 1_001))
    assertTrue(times.isWaiting(2, 1_001))
  }

  @Test
  fun theOldestWindowMakesRoomWhenFull() {
    for (id in 0 until RootRetryTimes.MAX_WINDOWS) {
      times.onFailed(id, 1_000, 1_000)
    }
    times.onFailed(RootRetryTimes.MAX_WINDOWS, 1_000, 1_000)
    assertEquals(RootRetryTimes.MAX_WINDOWS, times.size())
    assertFalse(times.isWaiting(0, 1_001))
    assertTrue(times.isWaiting(1, 1_001))
    assertTrue(times.isWaiting(RootRetryTimes.MAX_WINDOWS, 1_001))
  }
}
