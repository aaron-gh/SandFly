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

package io.github.aaron_gh.sandfly.screenreader.feedbackpolicy

import io.github.aaron_gh.sandfly.utils.output.SpeechController.QUEUE_MODE_INTERRUPT
import io.github.aaron_gh.sandfly.utils.output.SpeechController.QUEUE_MODE_QUEUE
import io.github.aaron_gh.sandfly.utils.output.SpeechController.QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** SandFly-reports #1077: Keyboard shown interrupts speech. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class KeyboardShownInterruptsTest {
  @Test
  fun keyboardShownWithTheSwitchOn_firstPartInterrupts() {
    assertEquals(QUEUE_MODE_INTERRUPT, mode(windowName = false, first = true, interrupt = true))
  }

  @Test
  fun keyboardShownWithTheSwitchOn_laterPartsKeepTheirMode() {
    assertEquals(
      QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH,
      mode(windowName = false, first = false, interrupt = true),
    )
    assertEquals(
      QUEUE_MODE_QUEUE,
      mode(firstItem = true, windowName = true, first = false, interrupt = true),
    )
  }

  @Test
  fun withoutIt_windowSpeechWaitsForEarlierSpeech() {
    assertEquals(
      QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH,
      mode(windowName = false, first = true, interrupt = false),
    )
    assertEquals(
      QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH,
      mode(windowName = true, first = true, interrupt = false),
    )
  }

  @Test
  fun windowNameUntilFirstItem_isUnchanged() {
    assertEquals(
      QUEUE_MODE_INTERRUPT,
      mode(firstItem = true, windowName = true, first = true, interrupt = false),
    )
    assertEquals(
      QUEUE_MODE_QUEUE,
      mode(firstItem = true, windowName = true, first = false, interrupt = false),
    )
  }

  private fun mode(
    firstItem: Boolean = false,
    windowName: Boolean,
    first: Boolean,
    interrupt: Boolean,
  ) = ScreenFeedbackManager.queueMode(firstItem, windowName, first, interrupt)
}
