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

import io.github.aaron_gh.sandfly.utils.output.FeedbackItem
import io.github.aaron_gh.sandfly.utils.output.SpeechController
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** GitHub #380: a window name replaces a queued earlier one; other window speech doesn't. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WindowNameSpeakOptionsTest {
  private val clearQueued = FeedbackItem.FLAG_CLEAR_QUEUED_UTTERANCES_WITH_SAME_UTTERANCE_GROUP

  @Test
  fun aWindowName_replacesQueuedNames() {
    val options =
      ScreenFeedbackManager.speakOptions(
        SpeechController.QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH,
        FeedbackItem.FLAG_FORCE_FEEDBACK_EVEN_IF_PHONE_CALL_ACTIVE,
        /* windowName= */ true,
      )
    assertEquals(SpeechController.UTTERANCE_GROUP_WINDOW_NAMES, options.mUtteranceGroup)
    assertEquals(
      FeedbackItem.FLAG_FORCE_FEEDBACK_EVEN_IF_PHONE_CALL_ACTIVE or clearQueued,
      options.mFlags,
    )
    assertEquals(SpeechController.QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH, options.mQueueMode)
  }

  @Test
  fun otherWindowSpeech_keepsTheDefaultGroup() {
    val options =
      ScreenFeedbackManager.speakOptions(
        SpeechController.QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH,
        /* flags= */ 0,
        /* windowName= */ false,
      )
    assertEquals(SpeechController.UTTERANCE_GROUP_DEFAULT, options.mUtteranceGroup)
    assertEquals(0, options.mFlags)
  }
}
