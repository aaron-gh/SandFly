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

package io.github.aaron_gh.sandfly.utils.output

import android.os.SystemClock
import io.github.aaron_gh.sandfly.utils.output.LowLatencyAudio.Companion.idleMs
import io.github.aaron_gh.sandfly.utils.output.LowLatencyAudio.Companion.isTyping
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LowLatencyAudioIdleTest {
  @After
  fun tearDown() {
    LowLatencyAudio.setKeyboardShown(false)
  }

  @Test
  fun trackPausesOneSecondAfterTheLastSound() {
    assertEquals(1_000, idleMs(microphone = false, typing = false))
  }

  @Test
  fun trackRunsTwoSecondsWhileTyping() {
    assertEquals(2_000, idleMs(microphone = false, typing = true))
  }

  @Test
  fun microphoneTakesPrecedenceOverTyping() {
    assertEquals(100, idleMs(microphone = true, typing = true))
  }

  @Test
  fun keyboardWindowCountsAsTyping() {
    val now = SystemClock.uptimeMillis() + 60_000
    assertFalse(isTyping(now))
    LowLatencyAudio.setKeyboardShown(true)
    assertTrue(isTyping(now))
    LowLatencyAudio.setKeyboardShown(false)
    assertFalse(isTyping(now))
  }

  @Test
  fun physicalKeyCountsAsTypingForFiveSeconds() {
    LowLatencyAudio.noteKeyPressed()
    val pressed = SystemClock.uptimeMillis()
    assertTrue(isTyping(pressed + 4_999))
    assertFalse(isTyping(pressed + 5_000))
  }

  @Test
  fun idleTimeNowFollowsTheKeyboard() {
    // Also the time of the silent tail with Low-latency audio off, in BluetoothKeepAwake.
    LowLatencyAudio.setKeyboardShown(true)
    assertEquals(2_000, LowLatencyAudio.idleMsNow())
  }
}
