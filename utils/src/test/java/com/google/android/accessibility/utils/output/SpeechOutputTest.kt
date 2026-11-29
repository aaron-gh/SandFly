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

import android.media.AudioDeviceInfo
import com.google.android.accessibility.utils.output.SpeechEqualizer.Output
import org.junit.Assert.assertEquals
import org.junit.Test

class SpeechOutputTest {
  @Test
  fun outputTypesHaveTheirKinds() {
    assertEquals(Output.SPEAKER, SpeechOutput.outputOf(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER))
    assertEquals(Output.SPEAKER, SpeechOutput.outputOf(AudioDeviceInfo.TYPE_BUILTIN_EARPIECE))
    assertEquals(Output.WIRED, SpeechOutput.outputOf(AudioDeviceInfo.TYPE_WIRED_HEADPHONES))
    assertEquals(Output.WIRED, SpeechOutput.outputOf(AudioDeviceInfo.TYPE_USB_HEADSET))
    assertEquals(Output.BLUETOOTH, SpeechOutput.outputOf(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP))
    assertEquals(Output.BLUETOOTH, SpeechOutput.outputOf(AudioDeviceInfo.TYPE_BLE_HEADSET))
    assertEquals(Output.BLUETOOTH, SpeechOutput.outputOf(AudioDeviceInfo.TYPE_HEARING_AID))
    assertEquals(Output.ALL, SpeechOutput.outputOf(AudioDeviceInfo.TYPE_HDMI))
    assertEquals(Output.ALL, SpeechOutput.outputOf(AudioDeviceInfo.TYPE_REMOTE_SUBMIX))
    assertEquals(Output.ALL, SpeechOutput.outputOf(null))
  }

  @Test
  fun bluetoothMediaComesBeforeWiredAndTheSpeaker() {
    val speaker = AudioDeviceInfo.TYPE_BUILTIN_SPEAKER
    val wired = AudioDeviceInfo.TYPE_WIRED_HEADSET
    assertEquals(Output.SPEAKER, SpeechOutput.likelyOutput(listOf(speaker)))
    assertEquals(Output.WIRED, SpeechOutput.likelyOutput(listOf(speaker, wired)))
    assertEquals(
      Output.BLUETOOTH,
      SpeechOutput.likelyOutput(listOf(speaker, wired, AudioDeviceInfo.TYPE_BLUETOOTH_A2DP)),
    )
    // A headset's call audio alone doesn't carry media.
    assertEquals(
      Output.SPEAKER,
      SpeechOutput.likelyOutput(listOf(speaker, AudioDeviceInfo.TYPE_BLUETOOTH_SCO)),
    )
  }
}
