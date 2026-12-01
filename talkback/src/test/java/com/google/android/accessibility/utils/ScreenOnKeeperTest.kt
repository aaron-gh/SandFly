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

package com.google.android.accessibility.utils

import com.google.android.accessibility.utils.ScreenOnKeeper.Companion.HIDE_DELAY_MS
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScreenOnKeeperTest {
  private var now = 1_000L
  private val shownChanges = mutableListOf<Boolean>()
  // When the pending timer call is due, or null.
  private var timerAt: Long? = null

  private val timer =
    object : ScreenOnKeeper.Timer {
      override fun schedule(delayMs: Long) {
        timerAt = now + delayMs
      }

      override fun cancel() {
        timerAt = null
      }
    }

  private val keeper = ScreenOnKeeper({ shownChanges.add(it) }, timer) { now }

  /** Moves the clock to [time], running the timer call if it is due by then. */
  private fun advanceTo(time: Long) {
    val due = timerAt
    if (due != null && due <= time) {
      now = due
      timerAt = null
      keeper.onTimer()
    }
    now = time
  }

  @Test
  fun request_showsWindowOnce() {
    keeper.request(KeepScreenOn.SPEECH, 60_000)
    keeper.request(KeepScreenOn.READING, 60_000)

    assertTrue(keeper.isShown)
    assertEquals(listOf(true), shownChanges)
  }

  @Test
  fun release_removesWindowAfterDelay() {
    keeper.request(KeepScreenOn.SPEECH, 60_000)
    keeper.release(KeepScreenOn.SPEECH)

    assertTrue(keeper.isShown)
    advanceTo(now + HIDE_DELAY_MS - 1)
    assertTrue(keeper.isShown)
    advanceTo(now + 1)
    assertFalse(keeper.isShown)
    assertNull(timerAt)
    assertEquals(listOf(true, false), shownChanges)
  }

  @Test
  fun requestWithinDelay_keepsWindow() {
    keeper.request(KeepScreenOn.SPEECH, 60_000)
    keeper.release(KeepScreenOn.SPEECH)
    advanceTo(now + 500)
    keeper.request(KeepScreenOn.SPEECH, 60_000)
    advanceTo(now + HIDE_DELAY_MS)

    assertTrue(keeper.isShown)
    assertEquals(listOf(true), shownChanges)
  }

  @Test
  fun windowStaysWhileAnotherOwnerRequests() {
    keeper.request(KeepScreenOn.READING, 60_000)
    keeper.request(KeepScreenOn.SPEECH, 60_000)
    keeper.release(KeepScreenOn.SPEECH)
    advanceTo(now + HIDE_DELAY_MS * 2)

    assertTrue(keeper.isShown)
    keeper.release(KeepScreenOn.READING)
    advanceTo(now + HIDE_DELAY_MS)
    assertFalse(keeper.isShown)
  }

  @Test
  fun limit_endsRequest() {
    keeper.request(KeepScreenOn.SPEECH, 60_000)

    advanceTo(now + 59_999)
    assertTrue(keeper.isShown)
    advanceTo(now + 1)
    // The request ended; the window goes after the delay.
    advanceTo(now + HIDE_DELAY_MS)
    assertFalse(keeper.isShown)
    assertNull(timerAt)
  }

  @Test
  fun requestAgain_startsLimitAgain() {
    keeper.request(KeepScreenOn.READING, 60_000)
    advanceTo(now + 50_000)
    keeper.request(KeepScreenOn.READING, 60_000)
    advanceTo(now + 50_000)

    assertTrue(keeper.isShown)
  }

  @Test
  fun limit_ofOneOwnerLeavesTheOther() {
    keeper.request(KeepScreenOn.SPEECH, 10_000)
    keeper.request(KeepScreenOn.READING, 60_000)
    advanceTo(now + 10_000)
    advanceTo(now + HIDE_DELAY_MS)

    assertTrue(keeper.isShown)
    assertEquals(now + 48_000, timerAt)
  }

  @Test
  fun screenOff_removesWindowAtOnce_andIgnoresRequests() {
    keeper.request(KeepScreenOn.READING, 60_000)
    keeper.setScreenOn(false)

    assertFalse(keeper.isShown)
    assertNull(timerAt)
    keeper.request(KeepScreenOn.SPEECH, 60_000)
    assertFalse(keeper.isShown)

    keeper.setScreenOn(true)
    assertFalse(keeper.isShown)
    keeper.request(KeepScreenOn.SPEECH, 60_000)
    assertTrue(keeper.isShown)
  }

  @Test
  fun pause_removesWindowAtOnce_andIgnoresRequests() {
    keeper.request(KeepScreenOn.SPEECH, 60_000)
    keeper.setPaused(true)

    assertFalse(keeper.isShown)
    keeper.request(KeepScreenOn.READING, 60_000)
    assertFalse(keeper.isShown)

    keeper.setPaused(false)
    keeper.request(KeepScreenOn.READING, 60_000)
    assertTrue(keeper.isShown)
  }

  @Test
  fun releaseAll_removesWindowAtOnce() {
    keeper.request(KeepScreenOn.SPEECH, 60_000)
    keeper.request(KeepScreenOn.READING, 60_000)
    keeper.releaseAll()

    assertFalse(keeper.isShown)
    assertNull(timerAt)
    assertEquals(listOf(true, false), shownChanges)
  }

  @Test
  fun releaseAll_duringDelay_removesWindowAtOnce() {
    keeper.request(KeepScreenOn.SPEECH, 60_000)
    keeper.release(KeepScreenOn.SPEECH)
    keeper.releaseAll()

    assertFalse(keeper.isShown)
    assertNull(timerAt)
  }

  @Test
  fun releaseWithoutRequest_doesNothing() {
    keeper.release(KeepScreenOn.SPEECH)
    keeper.releaseAll()

    assertFalse(keeper.isShown)
    assertTrue(shownChanges.isEmpty())
  }

  @Test
  fun nonPositiveLimit_isIgnored() {
    keeper.request(KeepScreenOn.SPEECH, 0)

    assertFalse(keeper.isShown)
  }

  @Test
  fun describe_namesOwnersWhileShown() {
    assertEquals("not kept on", keeper.describe())

    keeper.request(KeepScreenOn.SPEECH, 60_000)
    keeper.request(KeepScreenOn.READING, 60_000)

    assertEquals("kept on for reading, speech", keeper.describe())
  }

  @Test
  fun describe_givesTimeUntilAndSinceRemoval() {
    keeper.request(KeepScreenOn.SPEECH, 60_000)
    keeper.release(KeepScreenOn.SPEECH)
    advanceTo(now + 500)

    assertEquals("kept on, removed in 1.5 s", keeper.describe())

    advanceTo(now + 1_500)
    advanceTo(now + 31_000)

    assertEquals("not kept on, removed 31.0 s before", keeper.describe())
  }

  @Test
  fun hold_showsWindowWithNoLimit() {
    assertTrue(keeper.setHeld(true))

    assertTrue(keeper.isShown)
    assertNull(timerAt)
    advanceTo(now + 60 * 60 * 1000L)
    assertTrue(keeper.isShown)
  }

  @Test
  fun holdEnd_removesWindowAtOnce() {
    keeper.setHeld(true)

    assertFalse(keeper.setHeld(false))

    assertFalse(keeper.isShown)
    assertEquals(listOf(true, false), shownChanges)
  }

  @Test
  fun holdEnd_keepsWindowForRequest() {
    keeper.setHeld(true)
    keeper.request(KeepScreenOn.SPEECH, 60_000)

    keeper.setHeld(false)

    assertTrue(keeper.isShown)
    keeper.release(KeepScreenOn.SPEECH)
    advanceTo(now + HIDE_DELAY_MS)
    assertFalse(keeper.isShown)
  }

  @Test
  fun requestEnd_keepsWindowWhileHeld() {
    keeper.setHeld(true)
    keeper.request(KeepScreenOn.SPEECH, 60_000)
    keeper.release(KeepScreenOn.SPEECH)

    advanceTo(now + 2 * 60_000)

    assertTrue(keeper.isShown)
    assertEquals(listOf(true), shownChanges)
  }

  @Test
  fun hold_lastsThroughScreenOff() {
    keeper.setHeld(true)

    keeper.setScreenOn(false)
    assertFalse(keeper.isShown)
    assertTrue(keeper.isHeld)

    keeper.setScreenOn(true)
    assertTrue(keeper.isShown)
    assertEquals(listOf(true, false, true), shownChanges)
  }

  @Test
  fun holdWhileScreenOff_showsWindowWhenScreenTurnsOn() {
    keeper.setScreenOn(false)

    assertTrue(keeper.setHeld(true))
    assertFalse(keeper.isShown)

    keeper.setScreenOn(true)
    assertTrue(keeper.isShown)
  }

  @Test
  fun pause_endsHold() {
    keeper.setHeld(true)

    keeper.setPaused(true)
    assertFalse(keeper.isShown)
    assertFalse(keeper.isHeld)
    assertFalse(keeper.setHeld(true))

    keeper.setPaused(false)
    assertFalse(keeper.isShown)
    assertTrue(keeper.setHeld(true))
    assertTrue(keeper.isShown)
  }

  @Test
  fun screenOnWithoutHold_showsNothing() {
    keeper.setScreenOn(false)
    keeper.setScreenOn(true)

    assertFalse(keeper.isShown)
    assertTrue(shownChanges.isEmpty())
  }

  @Test
  fun describe_namesCommandWhileHeld() {
    keeper.setHeld(true)

    assertEquals("kept on for command", keeper.describe())
  }

  @Test
  fun hold_keepsNothingOnWhileLocked() {
    keeper.setHeld(true)
    keeper.setScreenOn(false)
    keeper.setLocked(true)

    keeper.setScreenOn(true)
    assertFalse(keeper.isShown)
    assertTrue(keeper.isHeld)
    assertEquals("not kept on, removed 0.0 s before", keeper.describe())

    keeper.setLocked(false)
    assertTrue(keeper.isShown)
    assertEquals(listOf(true, false, true), shownChanges)
  }

  @Test
  fun holdWhileLocked_showsWindowAtUnlock() {
    keeper.setLocked(true)

    assertTrue(keeper.setHeld(true))
    assertFalse(keeper.isShown)

    keeper.setLocked(false)
    assertTrue(keeper.isShown)
  }

  @Test
  fun lock_removesHeldWindowAtOnce() {
    keeper.setHeld(true)

    keeper.setLocked(true)

    assertFalse(keeper.isShown)
    assertNull(timerAt)
  }

  @Test
  fun locked_speechRequestStillShowsWindow() {
    keeper.setLocked(true)

    keeper.request(KeepScreenOn.SPEECH, 60_000)

    assertTrue(keeper.isShown)
  }
}
