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

package com.google.android.accessibility.talkback

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PipelineHintDropTest {
  @Test
  fun pauseOrResumeDropsWaitingHints() {
    val part = Feedback.speech(Feedback.Speech.Action.PAUSE_OR_RESUME).build()
    assertTrue(Pipeline.dropsWaitingHints(part))
  }

  @Test
  fun interruptingAllFeedbackDropsWaitingHints() {
    assertTrue(Pipeline.dropsWaitingHints(Feedback.part().setInterruptAllFeedback(true).build()))
  }

  @Test
  fun otherSpeechActionsKeepWaitingHints() {
    assertFalse(Pipeline.dropsWaitingHints(Feedback.speech(Feedback.Speech.Action.SILENCE).build()))
    assertFalse(Pipeline.dropsWaitingHints(Feedback.part().setInterruptGentle(true).build()))
  }
}
