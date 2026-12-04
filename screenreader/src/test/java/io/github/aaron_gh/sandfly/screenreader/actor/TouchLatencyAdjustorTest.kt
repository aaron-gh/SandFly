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

package io.github.aaron_gh.sandfly.screenreader.actor

import org.junit.Assert.assertEquals
import org.junit.Test

class TouchLatencyAdjustorTest {
  @Test
  fun theTypingFocusDelayControlReachesEachChoice() {
    val delays = generateSequence(300) { next(it, upward = false) }.toList()
    assertEquals(listOf(300, 250, 200, 150, 125, 100, 75, 60), delays)
    assertEquals(delays.reversed(), generateSequence(60) { next(it, upward = true) }.toList())
  }

  @Test
  fun aDelayThatIsNoChoiceMovesToTheNearestOne() {
    assertEquals(null, next(400, upward = true))
    assertEquals(300, next(400, upward = false))
    assertEquals(200, next(180, upward = true))
  }

  private fun next(current: Int, upward: Boolean) =
    TouchLatencyAdjustor.nextTypingFocusDelay(current, upward).takeIf { it >= 0 }
}
