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

package io.github.aaron_gh.sandfly.screenreader.gesture

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LateTouchTimersTest {
  private var now = 10_000L
  private val timers = LateTouchTimers { now }

  @Test
  fun eventsBeforeAnyInteractionStartAreNotLate() {
    timers.onMotionEvent(now - 300)

    assertFalse(timers.late)
    assertEquals(now - 200, timers.runTime(now - 200))
  }

  @Test
  fun eventOfATouchPassedOnAtOnceKeepsItsTimerTime() {
    timers.onTouchInteractionStart(now - 2)
    timers.onMotionEvent(now - 5)

    assertFalse(timers.late)
    assertEquals(now + 10, timers.runTime(now + 10))
  }

  @Test
  fun eventThatWaitedOnTheMainThreadKeepsATimerTimeThatHasPassed() {
    // The interaction started as the finger went down; the main thread handles it 300 ms later.
    timers.onTouchInteractionStart(now - 300)
    timers.onMotionEvent(now - 300)

    assertFalse(timers.late)
    assertEquals(now - 150, timers.runTime(now - 150))
  }

  @Test
  fun eventHeldBackBeforeItsInteractionStartedRunsTimersAfterTheBurst() {
    timers.onTouchInteractionStart(now)
    assertEquals(400, timers.onMotionEvent(now - 400))

    assertTrue(timers.late)
    assertEquals(now + LateTouchTimers.BURST_WAIT_MS, timers.runTime(now - 150))
    assertEquals(now + 500, timers.runTime(now + 500))
  }

  @Test
  fun eventAfterTheInteractionStartedIsNotLate() {
    timers.onTouchInteractionStart(now - 400)
    timers.onMotionEvent(now - 600)
    assertTrue(timers.late)

    timers.onMotionEvent(now - 10)

    assertFalse(timers.late)
  }
}
