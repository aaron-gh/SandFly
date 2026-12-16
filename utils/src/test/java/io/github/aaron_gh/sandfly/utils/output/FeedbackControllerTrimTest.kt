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

import android.content.ComponentCallbacks2
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@Suppress("DEPRECATION")
class FeedbackControllerTrimTest {
  @Test
  fun decodedSounds_droppedWhenAndroidIsShortOfMemory() {
    assertTrue(FeedbackController.dropsDecodedSounds(ComponentCallbacks2.TRIM_MEMORY_BACKGROUND))
    assertTrue(FeedbackController.dropsDecodedSounds(ComponentCallbacks2.TRIM_MEMORY_MODERATE))
    assertTrue(FeedbackController.dropsDecodedSounds(ComponentCallbacks2.TRIM_MEMORY_COMPLETE))
    assertTrue(
      FeedbackController.dropsDecodedSounds(ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL)
    )
  }

  @Test
  fun decodedSounds_keptWhenScreensAreLeftOrMemoryIsOnlyLow() {
    assertFalse(FeedbackController.dropsDecodedSounds(ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN))
    assertFalse(FeedbackController.dropsDecodedSounds(ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW))
    assertFalse(
      FeedbackController.dropsDecodedSounds(ComponentCallbacks2.TRIM_MEMORY_RUNNING_MODERATE)
    )
  }
}
