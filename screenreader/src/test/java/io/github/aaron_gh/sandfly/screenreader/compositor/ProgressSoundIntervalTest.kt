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

package io.github.aaron_gh.sandfly.screenreader.compositor

import io.github.aaron_gh.sandfly.screenreader.R
import org.junit.Assert.assertEquals
import org.junit.Test

/** R1103: progress bars play Progress changed, no more often than every 250 ms. */
class ProgressSoundIntervalTest {
  @Test
  fun theProgressSoundPlaysAtMostEvery250Ms() {
    // Far from any time another test used.
    val start = 1_000_000L
    assertEquals(R.raw.progress_changed, EarconFeedbackUtils.progressSound(start))
    assertEquals(-1, EarconFeedbackUtils.progressSound(start + 100))
    assertEquals(-1, EarconFeedbackUtils.progressSound(start + 249))
    assertEquals(
      R.raw.progress_changed,
      EarconFeedbackUtils.progressSound(start + EarconFeedbackUtils.PROGRESS_SOUND_INTERVAL_MS),
    )
  }

  @Test
  fun aClockThatWentBackPlaysTheSound() {
    assertEquals(R.raw.progress_changed, EarconFeedbackUtils.progressSound(2_000_000L))
    assertEquals(R.raw.progress_changed, EarconFeedbackUtils.progressSound(1_500_000L))
  }
}
