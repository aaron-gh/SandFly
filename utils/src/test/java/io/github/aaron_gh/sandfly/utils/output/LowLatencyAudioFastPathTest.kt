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

import io.github.aaron_gh.sandfly.utils.output.LowLatencyAudio.Companion.regainDelayMs
import io.github.aaron_gh.sandfly.utils.output.LowLatencyAudio.Companion.shouldRegainFastPath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LowLatencyAudioFastPathTest {
  private val longAgo = 10_000_000L

  @Test
  fun lostFastPathOnOutputThatHadIt_remadeAtOnce() {
    assertTrue(shouldRegainFastPath(false, true, true, 0, longAgo))
  }

  @Test
  fun trackWithFastPath_kept() {
    assertFalse(shouldRegainFastPath(true, true, true, 0, longAgo))
  }

  @Test
  fun outputThatNeverHadFastPath_kept() {
    assertFalse(shouldRegainFastPath(false, true, false, 0, longAgo))
  }

  @Test
  fun duringCallOrRingtone_kept() {
    assertFalse(shouldRegainFastPath(false, false, true, 0, longAgo))
  }

  @Test
  fun secondAttempt_waitsFiveSeconds() {
    assertFalse(shouldRegainFastPath(false, true, true, 1, 4_999))
    assertTrue(shouldRegainFastPath(false, true, true, 1, 5_000))
  }

  @Test
  fun retriesBackOffUpToFiveMinutes() {
    assertEquals(0L, regainDelayMs(0))
    assertEquals(5_000L, regainDelayMs(1))
    assertEquals(10_000L, regainDelayMs(2))
    assertEquals(20_000L, regainDelayMs(3))
    assertEquals(300_000L, regainDelayMs(7))
    assertEquals(300_000L, regainDelayMs(1_000))
    assertFalse(shouldRegainFastPath(false, true, true, 50, 299_999))
  }
}
