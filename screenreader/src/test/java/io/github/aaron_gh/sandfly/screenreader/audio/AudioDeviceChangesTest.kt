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

package io.github.aaron_gh.sandfly.screenreader.audio

import android.content.Context
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Looper
import io.github.aaron_gh.sandfly.screenreader.audio.AudioDeviceChanges.Change
import io.github.aaron_gh.sandfly.screenreader.audio.AudioDeviceChanges.Kind
import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.AudioDeviceInfoBuilder

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AudioDeviceChangesTest {
  private val context: Context = RuntimeEnvironment.getApplication()
  private val audio = shadowOf(context.getSystemService(AudioManager::class.java))

  private class Recorder(var wanted: Boolean = true) : AudioDeviceChanges.Listener {
    val received = mutableListOf<Change>()

    override fun wantsChanges(): Boolean = wanted

    override fun onChanges(changes: List<Change>) {
      received += changes
    }
  }

  private fun output(type: Int): AudioDeviceInfo = AudioDeviceInfoBuilder.newBuilder().setType(type).build()

  private fun idle(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

  @Test
  fun changes_listConnectedThenDisconnected() {
    val before = mapOf("Car" to Kind.BLUETOOTH, "Jack" to Kind.WIRED)
    val after = mapOf("Jack" to Kind.WIRED, "Buds" to Kind.BLUETOOTH)
    assertEquals(
      listOf(Change("Buds", Kind.BLUETOOTH, connected = true), Change("Car", Kind.BLUETOOTH, connected = false)),
      AudioDeviceChanges.changes(before, after),
    )
    assertEquals(emptyList<Change>(), AudioDeviceChanges.changes(after, after))
  }

  @Test
  fun kindOf_bluetoothHearingAidsAndWired_notTheSpeaker() {
    assertEquals(Kind.BLUETOOTH, AudioDeviceChanges.kindOf(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP))
    assertEquals(Kind.BLUETOOTH, AudioDeviceChanges.kindOf(AudioDeviceInfo.TYPE_BLE_HEADSET))
    assertEquals(Kind.BLUETOOTH, AudioDeviceChanges.kindOf(AudioDeviceInfo.TYPE_HEARING_AID))
    assertEquals(Kind.WIRED, AudioDeviceChanges.kindOf(AudioDeviceInfo.TYPE_WIRED_HEADPHONES))
    assertEquals(Kind.WIRED, AudioDeviceChanges.kindOf(AudioDeviceInfo.TYPE_USB_HEADSET))
    assertNull(AudioDeviceChanges.kindOf(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER))
  }

  @Test
  fun oneHeadsetWithTwoProfiles_isOneChange_afterItSettles() {
    val recorder = Recorder()
    val changes = AudioDeviceChanges(context, recorder)
    changes.start()

    audio.addOutputDevice(output(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP), true)
    idle(500)
    audio.addOutputDevice(output(AudioDeviceInfo.TYPE_BLUETOOTH_SCO), true)
    idle(AudioDeviceChanges.SETTLE_MS - 100)
    assertEquals(emptyList<Change>(), recorder.received)
    idle(200)
    changes.shutdown()

    // Both profiles have the name of the headset.
    assertEquals(listOf(Kind.BLUETOOTH to true), recorder.received.map { it.kind to it.connected })
  }

  @Test
  fun outputsConnectedAtStart_andQuickReconnects_areNotChanges() {
    val a2dp = output(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP)
    audio.addOutputDevice(a2dp, false)
    val recorder = Recorder()
    val changes = AudioDeviceChanges(context, recorder)
    changes.start()
    idle(AudioDeviceChanges.SETTLE_MS * 2)

    audio.removeOutputDevice(a2dp, true)
    idle(300)
    audio.addOutputDevice(a2dp, true)
    idle(AudioDeviceChanges.SETTLE_MS * 2)
    changes.shutdown()

    assertEquals(emptyList<Change>(), recorder.received)
  }

  @Test
  fun unwantedChanges_areNotDelivered_butStillKnown() {
    val recorder = Recorder(wanted = false)
    val changes = AudioDeviceChanges(context, recorder)
    changes.start()
    val jack = output(AudioDeviceInfo.TYPE_WIRED_HEADPHONES)
    audio.addOutputDevice(jack, true)
    idle(AudioDeviceChanges.SETTLE_MS * 2)
    assertEquals(emptyList<Change>(), recorder.received)

    recorder.wanted = true
    audio.removeOutputDevice(jack, true)
    idle(AudioDeviceChanges.SETTLE_MS * 2)
    changes.shutdown()

    assertEquals(1, recorder.received.size)
    assertEquals(Kind.WIRED to false, recorder.received[0].kind to recorder.received[0].connected)
  }

  @Test
  fun afterShutdown_nothingIsDelivered() {
    val recorder = Recorder()
    val changes = AudioDeviceChanges(context, recorder)
    changes.start()
    audio.addOutputDevice(output(AudioDeviceInfo.TYPE_WIRED_HEADSET), true)
    changes.shutdown()
    idle(AudioDeviceChanges.SETTLE_MS * 2)

    assertEquals(emptyList<Change>(), recorder.received)
  }
}
