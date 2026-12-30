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

package io.github.aaron_gh.sandfly.screenreader

import io.github.aaron_gh.sandfly.utils.monitor.RecentUserInput
import java.time.Duration
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowSystemClock

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class HeldRecordingTest {
  private val recording = HeldRecording()

  @Before
  fun leaveNoRecentInput() {
    // RecentUserInput is shared by all tests.
    RecentUserInput.mark()
    ShadowSystemClock.advanceBy(Duration.ofHours(1))
  }

  /** The touch that holds the record button down, then the recording it starts. */
  private fun holdAndStartRecording() {
    RecentUserInput.mark()
    ShadowSystemClock.advanceBy(Duration.ofMillis(150))
    recording.onRecordingStarted(touchPassedToApp = true)
  }

  private fun lift() {
    RecentUserInput.mark()
    recording.onTouchInteractionEnded()
  }

  @Test
  fun recordingStartedDuringAHoldIsQuietDespiteTheTouch() {
    holdAndStartRecording()
    assertTrue(recording.isQuiet())
  }

  @Test
  fun liftThatLocksTheRecordingDoesNotCount() {
    holdAndStartRecording()
    ShadowSystemClock.advanceBy(Duration.ofMillis(900))
    lift()
    assertTrue(recording.isQuiet())
    // The app's scroll after the lock is spoken a second later.
    ShadowSystemClock.advanceBy(Duration.ofMillis(1_000))
    assertTrue(recording.isQuiet())
  }

  @Test
  fun touchAfterTheHoldIsAnswered() {
    holdAndStartRecording()
    ShadowSystemClock.advanceBy(Duration.ofMillis(900))
    lift()
    ShadowSystemClock.advanceBy(Duration.ofMillis(3_000))
    RecentUserInput.mark()
    assertFalse(recording.isQuiet())
    ShadowSystemClock.advanceBy(Duration.ofMillis(2_500))
    assertTrue(recording.isQuiet())
  }

  @Test
  fun onlyTheFirstLiftEndsTheHold() {
    holdAndStartRecording()
    lift()
    ShadowSystemClock.advanceBy(Duration.ofMillis(3_000))
    // Touch exploration to the send button: its start and its end both count.
    RecentUserInput.mark()
    ShadowSystemClock.advanceBy(Duration.ofMillis(800))
    lift()
    ShadowSystemClock.advanceBy(Duration.ofMillis(100))
    assertFalse(recording.isQuiet())
  }

  @Test
  fun recordingStartedWithoutAHoldIsNotQuiet() {
    RecentUserInput.mark()
    ShadowSystemClock.advanceBy(Duration.ofMillis(3_000))
    recording.onRecordingStarted(touchPassedToApp = false)
    assertFalse(recording.isQuiet())
  }

  @Test
  fun holdIsDownUntilTheFirstLift() {
    holdAndStartRecording()
    assertTrue(recording.isHoldDown())
    lift()
    assertFalse(recording.isHoldDown())
  }

  @Test
  fun recordingStartedWithoutAHoldIsNotHeldDown() {
    recording.onRecordingStarted(touchPassedToApp = false)
    assertFalse(recording.isHoldDown())
  }

  @Test
  fun stoppedRecordingIsNotQuiet() {
    holdAndStartRecording()
    recording.onRecordingStopped()
    assertFalse(recording.isQuiet())
    assertFalse(recording.isHoldDown())
  }
}
