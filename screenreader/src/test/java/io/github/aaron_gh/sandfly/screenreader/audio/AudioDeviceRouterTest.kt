/*
 * Copyright 2026 Backtalk contributors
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
import android.content.Intent
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.MediaRecorder
import android.os.Looper
import android.os.PowerManager
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.audio.AudioDeviceRouter.AudioTarget
import io.github.aaron_gh.sandfly.screenreader.report.ReportNotes
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech
import io.github.aaron_gh.sandfly.utils.output.OwnAudio
import java.time.Duration
import java.util.function.BooleanSupplier
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.AudioDeviceInfoBuilder
import org.robolectric.util.ReflectionHelpers

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AudioDeviceRouterTest {
  private val context: Context = RuntimeEnvironment.getApplication()
  private val audioManager = context.getSystemService(AudioManager::class.java)
  private val audio = shadowOf(audioManager)
  private val power = shadowOf(context.getSystemService(PowerManager::class.java))
  private val prefs = SharedPreferencesUtils.getSharedPreferences(context)
  private var router: AudioDeviceRouter? = null
  private var speaking = false

  @After
  fun tearDown() {
    router?.shutdown()
  }

  private fun idle(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

  /** An output of [type]. */
  private fun output(type: Int): AudioDeviceInfo {
    val device = AudioDeviceInfoBuilder.newBuilder().setType(type).build()
    // The builder leaves the role out; 2 is AudioPort.ROLE_SINK.
    ReflectionHelpers.setField(ReflectionHelpers.getField<Any>(device, "mPort"), "mRole", 2)
    return device
  }

  /** A router with wired headphones connected and chosen as Audio output, the screen on. */
  private fun wiredRouter(): AudioDeviceRouter {
    val jack = output(AudioDeviceInfo.TYPE_WIRED_HEADPHONES)
    audio.setOutputDevices(listOf(jack))
    audio.setAvailableCommunicationDevices(listOf(jack))
    return startRouter(AudioTarget.VALUE_WIRED)
  }

  /**
   * A router with a Bluetooth speaker connected and Phone speaker chosen as Audio output, the
   * screen on.
   */
  private fun speakerRouter(): AudioDeviceRouter {
    val speaker = output(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER)
    audio.setOutputDevices(listOf(speaker, output(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP)))
    audio.setAvailableCommunicationDevices(listOf(speaker))
    return startRouter(AudioTarget.VALUE_SPEAKER)
  }

  private fun startRouter(target: String): AudioDeviceRouter {
    prefs
      .edit()
      .putString(context.getString(R.string.pref_audio_output_device_key), target)
      .commit()
    power.setIsInteractive(true)
    return AudioDeviceRouter(context).also {
      it.speechPlaying = BooleanSupplier { speaking }
      it.startMonitoring()
      router = it
      idle(0)
    }
  }

  private fun screen(on: Boolean) {
    power.setIsInteractive(on)
    context.sendBroadcast(Intent(if (on) Intent.ACTION_SCREEN_ON else Intent.ACTION_SCREEN_OFF))
    idle(0)
  }

  private fun routeForced() = prefs.getBoolean(FailoverTextToSpeech.PREF_ROUTE_FORCED_KEY, false)

  @Test
  fun screenOff_stopsKeepAliveAndRoutingAfterIdleTime() {
    val router = wiredRouter()
    assertTrue(router.isKeepAlivePlaying())
    assertTrue(routeForced())

    screen(on = false)
    idle(AudioDeviceRouter.SCREEN_OFF_IDLE_MS - 100)
    assertTrue(router.isKeepAlivePlaying())
    idle(200)
    assertFalse(router.isKeepAlivePlaying())
    assertNull(audioManager.communicationDevice)
    // Speech stays on the accessibility stream, ready for the next routing.
    assertTrue(routeForced())

    // Accessibility events alone don't set it up again.
    router.ensureRouting()
    idle(1_000)
    assertFalse(router.isKeepAlivePlaying())
  }

  @Test
  fun screenOff_speechSetsRoutingUpAgainBeforeItPlays_andStopsAfterIdleTime() {
    val router = wiredRouter()
    screen(on = false)
    idle(AudioDeviceRouter.SCREEN_OFF_IDLE_MS + 100)
    assertFalse(router.isKeepAlivePlaying())

    OwnAudio.noteAudio()
    assertTrue(router.isKeepAlivePlaying())
    assertEquals(AudioDeviceInfo.TYPE_WIRED_HEADPHONES, audioManager.communicationDevice?.type)

    idle(AudioDeviceRouter.SCREEN_OFF_IDLE_MS + 100)
    assertFalse(router.isKeepAlivePlaying())
  }

  @Test
  fun screenOff_routingStaysWhileSpeechPlays_andStopsAfterItEnds() {
    val router = wiredRouter()
    screen(on = false)
    speaking = true
    OwnAudio.noteAudio()
    idle(AudioDeviceRouter.SCREEN_OFF_IDLE_MS * 3)
    assertTrue(router.isKeepAlivePlaying())

    speaking = false
    // The end of the speech.
    OwnAudio.noteAudio()
    idle(AudioDeviceRouter.SCREEN_OFF_IDLE_MS - 100)
    assertTrue(router.isKeepAlivePlaying())
    idle(200)
    assertFalse(router.isKeepAlivePlaying())
  }

  @Test
  fun screenOnBeforeIdleTime_keepsRouting() {
    val router = wiredRouter()
    screen(on = false)
    idle(AudioDeviceRouter.SCREEN_OFF_IDLE_MS / 2)
    screen(on = true)
    idle(AudioDeviceRouter.SCREEN_OFF_IDLE_MS * 2)
    assertTrue(router.isKeepAlivePlaying())
  }

  @Test
  fun screenOn_setsStoppedRoutingUpAgain() {
    val router = wiredRouter()
    screen(on = false)
    idle(AudioDeviceRouter.SCREEN_OFF_IDLE_MS + 100)
    assertFalse(router.isKeepAlivePlaying())

    screen(on = true)
    assertTrue(router.isKeepAlivePlaying())
    assertEquals(AudioDeviceInfo.TYPE_WIRED_HEADPHONES, audioManager.communicationDevice?.type)
  }

  @Test
  fun screenOff_phoneSpeakerWithBluetoothConnected_keepsRouting() {
    val router = speakerRouter()
    assertTrue(router.isKeepAlivePlaying())
    assertEquals(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER, audioManager.communicationDevice?.type)

    screen(on = false)
    idle(AudioDeviceRouter.SCREEN_OFF_IDLE_MS * 3)
    // Stopping would play the start of the next speech, such as on waking the phone, on the
    // Bluetooth speaker.
    assertTrue(router.isKeepAlivePlaying())
    assertEquals(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER, audioManager.communicationDevice?.type)
  }

  @Test
  fun screenOff_wiredWithBluetoothConnected_keepsRouting() {
    val router = wiredRouter()
    audio.addOutputDevice(output(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP), true)
    idle(0)
    screen(on = false)
    idle(AudioDeviceRouter.SCREEN_OFF_IDLE_MS * 3)
    assertTrue(router.isKeepAlivePlaying())
    assertEquals(AudioDeviceInfo.TYPE_WIRED_HEADPHONES, audioManager.communicationDevice?.type)
  }

  @Test
  fun stoppedRouting_otherOutputConnects_setsRoutingUpAgain() {
    val router = wiredRouter()
    screen(on = false)
    idle(AudioDeviceRouter.SCREEN_OFF_IDLE_MS + 100)
    assertFalse(router.isKeepAlivePlaying())

    audio.addOutputDevice(output(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP), true)
    idle(0)
    assertTrue(router.isKeepAlivePlaying())
    assertEquals(AudioDeviceInfo.TYPE_WIRED_HEADPHONES, audioManager.communicationDevice?.type)
    idle(AudioDeviceRouter.SCREEN_OFF_IDLE_MS * 3)
    assertTrue(router.isKeepAlivePlaying())
  }

  @Test
  fun stoppingMovesAudio_forThePhoneSpeakerOrWithAnotherOutput() {
    assertTrue(AudioDeviceRouter.stoppingMovesAudio(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER, 1))
    assertTrue(AudioDeviceRouter.stoppingMovesAudio(AudioDeviceInfo.TYPE_WIRED_HEADPHONES, 1))
    assertFalse(AudioDeviceRouter.stoppingMovesAudio(AudioDeviceInfo.TYPE_WIRED_HEADPHONES, 0))
    assertFalse(AudioDeviceRouter.stoppingMovesAudio(AudioDeviceInfo.TYPE_USB_HEADSET, 0))
  }

  @Test
  fun shutdown_whileStopped_clearsRouteForced() {
    val router = wiredRouter()
    screen(on = false)
    idle(AudioDeviceRouter.SCREEN_OFF_IDLE_MS + 100)
    router.shutdown()
    this.router = null
    assertFalse(routeForced())
    // No longer told about speech.
    OwnAudio.noteAudio()
    assertFalse(router.isKeepAlivePlaying())
  }

  private fun recording(vararg sessions: Int) {
    audio.setActiveRecordingConfigurations(
      sessions.map {
        audio.createActiveRecordingConfiguration(it, MediaRecorder.AudioSource.VOICE_RECOGNITION, "")
      },
      true,
    )
    idle(0)
  }

  @Test
  fun ownRecording_keepsRouting() {
    val router = wiredRouter()
    AudioDeviceRouter.noteOwnRecording(4_201)
    recording(4_201)
    assertTrue(router.isKeepAlivePlaying())
    assertEquals(AudioDeviceInfo.TYPE_WIRED_HEADPHONES, audioManager.communicationDevice?.type)
    recording()
    assertTrue(router.isKeepAlivePlaying())
  }

  @Test
  fun otherAppsVoiceInput_stepsAsideUntilItEnds() {
    val router = wiredRouter()
    AudioDeviceRouter.noteOwnRecording(4_202)
    recording(4_202, 4_203)
    assertFalse(router.isKeepAlivePlaying())
    recording()
    assertTrue(router.isKeepAlivePlaying())
  }

  @Test
  fun afterVoiceInput_runsAtOnceWithoutOtherAppsVoiceInput() {
    val router = wiredRouter()
    AudioDeviceRouter.noteOwnRecording(4_204)
    recording(4_204)
    var ran = 0
    router.afterVoiceInput(500) { ran++ }
    assertEquals(1, ran)
    idle(1_000)
    assertEquals(1, ran)
  }

  @Test
  fun afterVoiceInput_waitsUntilRoutingIsSetUpAgain() {
    val router = wiredRouter()
    recording(4_205)
    var keepAliveWhenRun: Boolean? = null
    var ran = 0
    router.afterVoiceInput(500) {
      ran++
      keepAliveWhenRun = router.isKeepAlivePlaying()
    }
    idle(100)
    assertEquals(0, ran)
    recording()
    assertEquals(0, ran)
    idle(AudioDeviceRouter.ROUTE_SETTLE_MS)
    assertEquals(1, ran)
    assertEquals(true, keepAliveWhenRun)
    idle(1_000)
    assertEquals(1, ran)
  }

  @Test
  fun afterVoiceInput_runsAfterTheTimeoutWhileVoiceInputGoesOn() {
    val router = wiredRouter()
    recording(4_206)
    var ran = 0
    router.afterVoiceInput(500) { ran++ }
    idle(499)
    assertEquals(0, ran)
    idle(1)
    assertEquals(1, ran)
    recording()
    idle(1_000)
    assertEquals(1, ran)
  }

  @Test
  fun isApart_onlyWhenMediaUsesOtherOutputs() {
    assertTrue(AudioDeviceRouter.isApart(2, listOf(8)))
    assertFalse(AudioDeviceRouter.isApart(2, listOf(2)))
    assertFalse(AudioDeviceRouter.isApart(2, listOf(8, 2)))
    assertFalse(AudioDeviceRouter.isApart(2, emptyList()))
  }

  @Test
  fun audioTarget_standardValuesParseCorrectly() {
    assertEquals(AudioTarget.SystemDefault, AudioTarget.parse("default"))
    assertEquals(AudioTarget.PhoneSpeaker, AudioTarget.parse("speaker"))
    assertEquals(AudioTarget.AnyExternal, AudioTarget.parse("bluetooth_or_wired"))
  }

  @Test
  fun audioTarget_specificDevicesParseCorrectly() {
    val storm = AudioTarget.parse("device:2:Storm wireless audio")
    assertTrue(storm is AudioTarget.SpecificDevice)
    assertEquals(2, (storm as AudioTarget.SpecificDevice).type)
    assertEquals("Storm wireless audio", storm.name)

    val bolt = AudioTarget.parse("device:3:Bolt wired headphones")
    assertTrue(bolt is AudioTarget.SpecificDevice)
    assertEquals(3, (bolt as AudioTarget.SpecificDevice).type)
    assertEquals("Bolt wired headphones", bolt.name)
  }

  @Test
  fun audioTarget_wiredParsesAndIsFoundAmongChoices() {
    assertEquals(AudioTarget.Wired, AudioTarget.parse(AudioTarget.VALUE_WIRED))
    assertEquals(1, AudioTarget.indexOfChoice(listOf("speaker", "wired", "device:8:Storm"), "wired"))
    assertEquals(-1, AudioTarget.indexOfChoice(choices, "wired"))
  }

  @Test
  fun isWired_wiredAndUsbOutputsOnly() {
    assertTrue(AudioDeviceRouter.isWired(AudioDeviceInfo.TYPE_WIRED_HEADPHONES))
    assertTrue(AudioDeviceRouter.isWired(AudioDeviceInfo.TYPE_WIRED_HEADSET))
    assertTrue(AudioDeviceRouter.isWired(AudioDeviceInfo.TYPE_USB_HEADSET))
    assertTrue(AudioDeviceRouter.isWired(AudioDeviceInfo.TYPE_USB_DEVICE))
    assertFalse(AudioDeviceRouter.isWired(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP))
    assertFalse(AudioDeviceRouter.isWired(AudioDeviceInfo.TYPE_HEARING_AID))
    assertFalse(AudioDeviceRouter.isWired(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER))
  }

  @Test
  fun audioTarget_fallbacksToSystemDefault() {
    assertEquals(AudioTarget.SystemDefault, AudioTarget.parse(""))
    assertEquals(AudioTarget.SystemDefault, AudioTarget.parse(null))
    assertEquals(AudioTarget.SystemDefault, AudioTarget.parse("unknown_value"))
  }

  @Test
  fun audioTarget_multipleConnectedDevicesParseCorrectly() {
    val zebronics = AudioTarget.parse("device:8:Zebronics bluetooth speaker")
    assertTrue(zebronics is AudioTarget.SpecificDevice)
    assertEquals(8, (zebronics as AudioTarget.SpecificDevice).type)
    assertEquals("Zebronics bluetooth speaker", zebronics.name)

    val bolt = AudioTarget.parse("device:3:Bolt earphones")
    assertTrue(bolt is AudioTarget.SpecificDevice)
    assertEquals(3, (bolt as AudioTarget.SpecificDevice).type)
    assertEquals("Bolt earphones", bolt.name)
  }

  private val choices =
    listOf("default", "speaker", "device:8:Storm wireless audio", "device:3:Bolt wired headphones")

  @Test
  fun adjacentChoice_cyclesForwardAndWraps() {
    assertEquals(1, AudioTarget.adjacentChoice(choices, "default", isNext = true))
    assertEquals(3, AudioTarget.adjacentChoice(choices, "device:8:Storm wireless audio", isNext = true))
    assertEquals(0, AudioTarget.adjacentChoice(choices, "device:3:Bolt wired headphones", isNext = true))
  }

  @Test
  fun adjacentChoice_cyclesBackwardAndWraps() {
    assertEquals(3, AudioTarget.adjacentChoice(choices, "default", isNext = false))
    assertEquals(0, AudioTarget.adjacentChoice(choices, "speaker", isNext = false))
  }

  @Test
  fun adjacentChoice_unsavedValueIsSystemDefault() {
    assertEquals(1, AudioTarget.adjacentChoice(choices, null, isNext = true))
    assertEquals(1, AudioTarget.adjacentChoice(choices, "", isNext = true))
  }

  @Test
  fun adjacentChoice_findsAConnectedOutputByName() {
    // Saved with another device type, such as when the same headset connected over another profile.
    assertEquals(2, AudioTarget.indexOfChoice(choices, "device:7:storm wireless audio"))
    assertEquals(3, AudioTarget.adjacentChoice(choices, "device:7:Storm wireless audio", isNext = true))
  }

  @Test
  fun adjacentChoice_fromADisconnectedOutputStartsAtAnEnd() {
    assertEquals(-1, AudioTarget.indexOfChoice(choices, "device:8:Zebronics bluetooth speaker"))
    assertEquals(0, AudioTarget.adjacentChoice(choices, "device:8:Zebronics bluetooth speaker", isNext = true))
    assertEquals(3, AudioTarget.adjacentChoice(choices, "device:8:Zebronics bluetooth speaker", isNext = false))
  }

  @Test
  fun adjacentChoice_anyExternalIsTheFirstConnectedOutput() {
    assertEquals(2, AudioTarget.indexOfChoice(choices, "bluetooth_or_wired"))
    assertEquals(-1, AudioTarget.indexOfChoice(listOf("default", "speaker"), "bluetooth_or_wired"))
  }

  @Test
  fun adjacentChoice_noChoices() {
    assertEquals(-1, AudioTarget.adjacentChoice(emptyList(), "default", isNext = true))
  }

  @Test
  fun screenChanges_noteTheRoutingStateForProblemReports() {
    ReportNotes.audioOutput.clear()
    speakerRouter()
    screen(on = false)
    screen(on = true)

    val notes = ReportNotes.audioOutput.read().orEmpty()
    assertTrue(notes, notes.contains("Keep-alive audio track started"))
    assertTrue(notes, notes.contains("SCREEN_OFF: target Phone speaker, keep-alive track playing"))
    assertTrue(notes, notes.contains("SCREEN_ON: target Phone speaker, keep-alive track playing"))
  }

  @Test
  fun deviceValue_parsesBack() {
    val value = AudioTarget.deviceValue(8, "Storm wireless audio")
    assertEquals(AudioTarget.SpecificDevice(8, "Storm wireless audio"), AudioTarget.parse(value))
  }

  @Test
  fun isBluetooth_bluetoothOutputsAreNotCommunicationDevices() {
    assertTrue(AudioDeviceRouter.isBluetooth(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP))
    assertTrue(AudioDeviceRouter.isBluetooth(AudioDeviceInfo.TYPE_BLUETOOTH_SCO))
    assertTrue(AudioDeviceRouter.isBluetooth(AudioDeviceInfo.TYPE_BLE_HEADSET))
    assertTrue(AudioDeviceRouter.isBluetooth(AudioDeviceInfo.TYPE_BLE_SPEAKER))
    assertFalse(AudioDeviceRouter.isBluetooth(AudioDeviceInfo.TYPE_WIRED_HEADPHONES))
    assertFalse(AudioDeviceRouter.isBluetooth(AudioDeviceInfo.TYPE_USB_HEADSET))
    assertFalse(AudioDeviceRouter.isBluetooth(AudioDeviceInfo.TYPE_HEARING_AID))
    assertFalse(AudioDeviceRouter.isBluetooth(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER))
  }
}
