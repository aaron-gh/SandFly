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

package io.github.aaron_gh.sandfly.screenreader.report

import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.AudioPlaybackConfiguration
import android.media.AudioRecordingConfiguration
import android.media.MediaRecorder
import android.media.audiofx.AudioEffect
import android.os.Build
import androidx.annotation.VisibleForTesting
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit

/**
 * Notes for problem reports what plays and records each time that changes: the usage and output of
 * every player that plays, SandFly's own speech and sounds among them, the source of every
 * recording, the input it records from, the effects on it and whether Android silences it, and
 * the audio mode. While a call rings or is in progress, or while Android routes accessibility audio
 * to the earpiece, also the output of accessibility audio and the accessibility and ring volumes:
 * some phones don't give the output of each player. Kept in memory, so the notes are there on
 * phones whose log apps can't read.
 */
object AudioNotes {
  private const val TAG = "AudioNotes"

  /** The player state in [AudioPlaybackConfiguration.toString], which has no public getter. */
  private val STATE = Regex("""state:(\w+)""")

  /**
   * Writes the notes of the audio callbacks. Reading the audio mode and the recordings and
   * describing every player takes IPC calls and string work on each change, which happens for each
   * utterance and sound, so it is done here rather than on the main thread. One thread, so the notes
   * stay in order; it ends when idle, and when notes come faster than it writes them the oldest
   * waiting ones are dropped.
   */
  private val writer =
    ThreadPoolExecutor(
        1,
        1,
        WRITER_IDLE_SECONDS,
        TimeUnit.SECONDS,
        ArrayBlockingQueue(MAX_WAITING_NOTES),
        { runnable -> Thread(runnable, TAG).apply { isDaemon = true } },
        ThreadPoolExecutor.DiscardOldestPolicy(),
      )
      .apply { allowCoreThreadTimeOut(true) }

  private const val WRITER_IDLE_SECONDS = 5L
  private const val MAX_WAITING_NOTES = 8

  /** [note] on a background thread, for the audio callbacks. */
  @JvmStatic
  fun noteLater(
    audio: AudioManager,
    playing: List<AudioPlaybackConfiguration>? = null,
    recording: List<AudioRecordingConfiguration>? = null,
  ) {
    val playingCopy = playing?.toList()
    val recordingCopy = recording?.toList()
    writer.execute { note(audio, playingCopy, recordingCopy) }
  }

  /**
   * Notes what plays and records now. [playing] and [recording] are the configurations a callback
   * was given, or null to read them.
   */
  @JvmStatic
  fun note(
    audio: AudioManager,
    playing: List<AudioPlaybackConfiguration>? = null,
    recording: List<AudioRecordingConfiguration>? = null,
  ) {
    try {
      val players = (playing ?: audio.activePlaybackConfigurations).mapNotNull(::player)
      val recordings = (recording ?: audio.activeRecordingConfigurations).map(::recording)
      val mode = audio.mode
      val output = accessibilityOutput(audio)
      val levels =
        if (mode == AudioManager.MODE_NORMAL && output != AudioDeviceInfo.TYPE_BUILTIN_EARPIECE) {
          null
        } else {
          Levels(
            output?.let(::deviceName),
            audio.getStreamVolume(AudioManager.STREAM_ACCESSIBILITY),
            audio.getStreamMaxVolume(AudioManager.STREAM_ACCESSIBILITY),
            audio.getStreamVolume(AudioManager.STREAM_RING),
            audio.getStreamMaxVolume(AudioManager.STREAM_RING),
          )
        }
      ReportNotes.audio.add(describe(players, recordings, mode, levels))
    } catch (e: RuntimeException) {
      LogUtils.w(TAG, "Could not read the audio: %s", e)
    }
  }

  /** The output Android routes accessibility audio to now, or null if unknown. */
  private fun accessibilityOutput(audio: AudioManager): Int? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      audio.getAudioDevicesForAttributes(ACCESSIBILITY).firstOrNull()?.type
    } else {
      null
    }

  private val ACCESSIBILITY by lazy {
    AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY).build()
  }

  /**
   * Where accessibility audio goes and the accessibility and ring volumes, noted while a call rings
   * or is in progress, or while accessibility audio goes to the earpiece. [output] is null if
   * unknown.
   */
  data class Levels(
    val output: String?,
    val accessibility: Int,
    val accessibilityMax: Int,
    val ring: Int,
    val ringMax: Int,
  )

  /** The usage and output of [config], or null when it isn't playing. */
  private fun player(config: AudioPlaybackConfiguration): String? {
    val state = STATE.find(config.toString())?.groupValues?.get(1)
    if (state != null && state != "started") return null
    val usage = usageName(config.audioAttributes.usage)
    val device =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) config.audioDeviceInfo else null
    return if (device == null) usage else "$usage (${deviceName(device.type)})"
  }

  private fun recording(config: AudioRecordingConfiguration): String {
    val source = sourceName(config.clientAudioSource)
    val silenced = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && config.isClientSilenced
    val device = config.audioDevice?.let { deviceName(it.type) }
    val effects =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        (config.clientEffects + config.effects).map(::effectName).distinct()
      } else {
        emptyList()
      }
    return recordingText(source, silenced, device, effects)
  }

  /**
   * A recording as noted: its [source], the input [device] it records from if known, the [effects]
   * applied to it, such as echo cancellation, and whether Android [silenced] it.
   */
  @VisibleForTesting
  @JvmStatic
  fun recordingText(
    source: String,
    silenced: Boolean,
    device: String?,
    effects: List<String>,
  ): String {
    val details = listOfNotNull(device, effects.joinToString(", ").ifEmpty { null })
    val text = if (details.isEmpty()) source else "$source (${details.joinToString("; ")})"
    return if (silenced) "$text, silenced" else text
  }

  private fun effectName(effect: AudioEffect.Descriptor): String =
    when (effect.type) {
      AudioEffect.EFFECT_TYPE_AEC -> "echo cancellation"
      AudioEffect.EFFECT_TYPE_NS -> "noise suppression"
      AudioEffect.EFFECT_TYPE_AGC -> "gain control"
      else -> effect.name ?: effect.type.toString()
    }

  /**
   * One note: [players] and [recordings] as [player] and [recording] give them, [mode], and the
   * [levels] if noted.
   */
  @VisibleForTesting
  @JvmStatic
  @JvmOverloads
  fun describe(
    players: List<String>,
    recordings: List<String>,
    mode: Int,
    levels: Levels? = null,
  ): String {
    val playing = if (players.isEmpty()) "nothing" else players.joinToString(", ")
    val recorded = if (recordings.isEmpty()) "nothing" else recordings.joinToString(", ")
    val note = "Playing: $playing; recording: $recorded; mode: ${modeName(mode)}"
    if (levels == null) return note
    val output = levels.output ?: "unknown output"
    return "$note; accessibility audio: $output, volume ${levels.accessibility} of " +
      "${levels.accessibilityMax}; ring volume: ${levels.ring} of ${levels.ringMax}"
  }

  @VisibleForTesting
  @JvmStatic
  fun usageName(usage: Int): String =
    when (usage) {
      AudioAttributes.USAGE_MEDIA -> "media"
      AudioAttributes.USAGE_VOICE_COMMUNICATION -> "voice communication"
      AudioAttributes.USAGE_VOICE_COMMUNICATION_SIGNALLING -> "call signalling"
      AudioAttributes.USAGE_ALARM -> "alarm"
      AudioAttributes.USAGE_NOTIFICATION -> "notification"
      AudioAttributes.USAGE_NOTIFICATION_RINGTONE -> "ringtone"
      AudioAttributes.USAGE_NOTIFICATION_EVENT -> "notification event"
      AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY -> "accessibility"
      AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE -> "navigation"
      AudioAttributes.USAGE_ASSISTANCE_SONIFICATION -> "sonification"
      AudioAttributes.USAGE_GAME -> "game"
      AudioAttributes.USAGE_ASSISTANT -> "assistant"
      AudioAttributes.USAGE_UNKNOWN -> "unknown"
      else -> "usage $usage"
    }

  private fun sourceName(source: Int): String =
    when (source) {
      MediaRecorder.AudioSource.MIC -> "microphone"
      MediaRecorder.AudioSource.CAMCORDER -> "camcorder"
      MediaRecorder.AudioSource.VOICE_RECOGNITION -> "voice recognition"
      MediaRecorder.AudioSource.VOICE_COMMUNICATION -> "voice communication"
      MediaRecorder.AudioSource.UNPROCESSED -> "unprocessed"
      MediaRecorder.AudioSource.VOICE_PERFORMANCE -> "voice performance"
      MediaRecorder.AudioSource.DEFAULT -> "default"
      else -> "source $source"
    }

  private fun deviceName(type: Int): String =
    when (type) {
      AudioDeviceInfo.TYPE_BUILTIN_SPEAKER -> "speaker"
      AudioDeviceInfo.TYPE_BUILTIN_EARPIECE -> "earpiece"
      AudioDeviceInfo.TYPE_WIRED_HEADSET -> "wired headset"
      AudioDeviceInfo.TYPE_WIRED_HEADPHONES -> "wired headphones"
      AudioDeviceInfo.TYPE_BLUETOOTH_SCO -> "Bluetooth call"
      AudioDeviceInfo.TYPE_BLUETOOTH_A2DP -> "Bluetooth"
      AudioDeviceInfo.TYPE_BLE_HEADSET -> "Bluetooth LE headset"
      AudioDeviceInfo.TYPE_BLE_SPEAKER -> "Bluetooth LE speaker"
      AudioDeviceInfo.TYPE_USB_DEVICE,
      AudioDeviceInfo.TYPE_USB_HEADSET -> "USB"
      AudioDeviceInfo.TYPE_BUILTIN_MIC -> "built-in microphone"
      AudioDeviceInfo.TYPE_TELEPHONY -> "telephony"
      AudioDeviceInfo.TYPE_REMOTE_SUBMIX -> "remote submix"
      else -> "device $type"
    }

  @VisibleForTesting
  @JvmStatic
  fun modeName(mode: Int): String =
    when (mode) {
      AudioManager.MODE_NORMAL -> "normal"
      AudioManager.MODE_RINGTONE -> "ringtone"
      AudioManager.MODE_IN_CALL -> "in call"
      AudioManager.MODE_IN_COMMUNICATION -> "in communication"
      AudioManager.MODE_CALL_SCREENING -> "call screening"
      else -> "mode $mode"
    }
}
