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

package com.google.android.accessibility.utils.output

import com.google.android.accessibility.utils.output.FeedbackItem.FLAG_COMMAND_FEEDBACK
import com.google.android.accessibility.utils.output.FeedbackItem.FLAG_NO_DEVICE_SLEEP
import com.google.android.accessibility.utils.output.SpeechController.UTTERANCE_GROUP_DEFAULT
import com.google.android.accessibility.utils.output.SpeechController.UTTERANCE_GROUP_NOTIFICATIONS
import java.util.function.BooleanSupplier
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class SpeechScreenHoldTest {
  private val unlocked = BooleanSupplier { false }
  private val locked = BooleanSupplier { true }
  private val notAsked = BooleanSupplier { throw AssertionError("lock state asked") }

  @Test
  fun anySpeech_keepsScreenOnWhileUnlocked() {
    assertTrue(SpeechScreenHold.keepsScreenOn(0, UTTERANCE_GROUP_DEFAULT, true, unlocked))
    assertTrue(
      SpeechScreenHold.keepsScreenOn(FLAG_COMMAND_FEEDBACK, UTTERANCE_GROUP_DEFAULT, true, unlocked)
    )
  }

  @Test
  fun unflaggedSpeech_onLockScreen_doesNotKeepScreenOn() {
    assertFalse(SpeechScreenHold.keepsScreenOn(0, UTTERANCE_GROUP_DEFAULT, true, locked))
  }

  @Test
  fun focusSpeech_keepsScreenOnAlsoOnLockScreen() {
    assertTrue(
      SpeechScreenHold.keepsScreenOn(FLAG_NO_DEVICE_SLEEP, UTTERANCE_GROUP_DEFAULT, true, notAsked)
    )
  }

  @Test
  fun screenOff_nothingKeepsScreenOn() {
    assertFalse(
      SpeechScreenHold.keepsScreenOn(FLAG_NO_DEVICE_SLEEP, UTTERANCE_GROUP_DEFAULT, false, notAsked)
    )
    assertFalse(SpeechScreenHold.keepsScreenOn(0, UTTERANCE_GROUP_DEFAULT, false, notAsked))
  }

  @Test
  fun notificationReadout_doesNotKeepScreenOn() {
    assertFalse(SpeechScreenHold.keepsScreenOn(0, UTTERANCE_GROUP_NOTIFICATIONS, true, notAsked))
  }
}
