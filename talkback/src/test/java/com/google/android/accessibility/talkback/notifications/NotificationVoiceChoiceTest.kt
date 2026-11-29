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

package com.google.android.accessibility.talkback.notifications

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NotificationVoiceChoiceTest {
  private val sandFly = NotificationReader.SANDFLY_VOICE

  @Test
  fun aDifferentVoiceIsReadOverSandFlysSpeechWithTheSwitchOn() {
    assertTrue(NotificationReader.readsOverSpeech("3", overOtherVoice = true, limited = false))
    assertFalse(NotificationReader.readsOverSpeech("3", overOtherVoice = false, limited = false))
    assertFalse(NotificationReader.readsOverSpeech("3", overOtherVoice = true, limited = true))
  }

  @Test
  fun sandFlysOwnVoiceAlwaysWaitsForSandFlysSpeech() {
    assertFalse(NotificationReader.readsOverSpeech(sandFly, overOtherVoice = true, limited = false))
  }
}
