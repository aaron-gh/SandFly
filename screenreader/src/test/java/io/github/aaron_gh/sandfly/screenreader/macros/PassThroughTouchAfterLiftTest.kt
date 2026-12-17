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

package io.github.aaron_gh.sandfly.screenreader.macros

import android.os.Handler
import android.os.Looper
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** The swipe commands, run from a hold gesture, send their touch only once the finger lifts. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PassThroughTouchAfterLiftTest {
  private val handler = Handler(Looper.getMainLooper())
  private val results = mutableListOf<Boolean>()
  private var fingerDown = true
  private var stopped = false

  private fun waitForLift() =
    PassThroughTouch.afterLift(handler, { fingerDown }, { stopped }) { results += it }

  private fun advance(ms: Long) {
    val looper = shadowOf(Looper.getMainLooper())
    looper.idle()
    looper.idleFor(ms, TimeUnit.MILLISECONDS)
  }

  @Test
  fun noFingerDownGoesAtOnce() {
    fingerDown = false
    waitForLift()

    assertEquals(listOf(true), results)
  }

  @Test
  fun waitsWhileTheFingerIsDown() {
    waitForLift()
    advance(2_000)

    assertTrue(results.isEmpty())
  }

  @Test
  fun goesOnceTheFingerLifts() {
    waitForLift()
    advance(1_000)
    fingerDown = false
    advance(PassThroughTouch.LIFT_POLL_MS)

    assertEquals(listOf(true), results)
  }

  @Test
  fun givesUpWhenTheFingerStaysDown() {
    waitForLift()
    advance(PassThroughTouch.MAX_LIFT_WAIT_MS + PassThroughTouch.LIFT_POLL_MS)
    fingerDown = false
    advance(1_000)

    assertEquals(listOf(false), results)
  }

  @Test
  fun givesUpWhenStopped() {
    waitForLift()
    advance(500)
    stopped = true
    fingerDown = false
    advance(PassThroughTouch.LIFT_POLL_MS)

    assertEquals(listOf(false), results)
  }
}
