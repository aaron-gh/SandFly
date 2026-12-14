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

package io.github.aaron_gh.sandfly.screenreader.eventprocessor

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.AudioPlaybackConfiguration
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.telephony.TelephonyManager
import android.view.KeyEvent
import androidx.annotation.VisibleForTesting
import io.github.aaron_gh.sandfly.utils.FeatureSupport
import io.github.aaron_gh.sandfly.utils.monitor.OwnPlayback
import io.github.aaron_gh.sandfly.utils.output.BluetoothKeepAwake
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech

/**
 * Volume key presses while accessibility audio plays and for [ACTIVE_AFTER_STOP_MS] after it stops.
 * One UI, and some other phones, as reported for an itel phone, adjust the accessibility stream for
 * these presses, so speech and the spoken volume itself keep the media volume from changing. These
 * presses are kept from Android and adjust the stream that Android uses when accessibility audio is
 * not active: on Samsung phones the one One UI chooses, on other phones the media volume, which
 * Android changes by default from Android 9.
 *
 * With [speechVolumeWhileSpeaking], presses while accessibility audio plays are left to One UI on
 * Samsung phones. On other phones, [SpeechVolumeKeys] takes the presses while SandFly speaks before
 * they come here.
 */
class AccessibilityAudioVolumeKeys(
  private val context: Context,
  /** Runs when a kept press changes the volume. */
  private val onVolumeAdjusted: () -> Unit,
) {
  private val audioManager = context.getSystemService(AudioManager::class.java)
  private val volume = VolumeKeyVolume(context)
  private val handler = Handler(Looper.getMainLooper())
  private val keptKeys = mutableSetOf<Int>()
  private var started = false
  private var playing = false
  private var stoppedAt = NEVER
  // Whether the only accessibility audio playing is the Bluetooth keep-awake track.
  private var keepAwakeOnly = false

  /** Volume keys > Volume keys change speech volume while speaking. */
  var speechVolumeWhileSpeaking = false

  private val playback =
    object : AudioManager.AudioPlaybackCallback() {
      override fun onPlaybackConfigChanged(configs: MutableList<AudioPlaybackConfiguration>) {
        onPlaybackChanged(configs)
      }
    }

  fun start() {
    val audio = audioManager ?: return
    // TVs have no accessibility stream; their volume keys stay with Android.
    if (started || !FeatureSupport.hasAccessibilityAudioStream(context)) return
    started = true
    audio.registerAudioPlaybackCallback(playback, handler)
    onPlaybackChanged(audio.activePlaybackConfigurations)
  }

  fun stop() {
    if (!started) return
    started = false
    audioManager?.unregisterAudioPlaybackCallback(playback)
    keptKeys.clear()
  }

  /** Forgets the keys held, whose releases may not come with the screen off. */
  fun onScreenOff() {
    keptKeys.clear()
  }

  /**
   * Handles a volume key event and returns whether it is kept from Android. [canUse] says whether
   * SandFly may take the press now.
   */
  fun onKeyEvent(event: KeyEvent, canUse: () -> Boolean): Boolean {
    if (!started || !VolumeKeyPresses.isVolumeKey(event.keyCode)) return false
    return when (event.action) {
      KeyEvent.ACTION_DOWN -> {
        val repeated = event.repeatCount > 0
        if (!repeated) {
          keptKeys.remove(event.keyCode)
          if (
            suggestedStream() != AudioManager.USE_DEFAULT_STREAM_TYPE && !isAppCall() && canUse()
          ) {
            keptKeys.add(event.keyCode)
          }
        }
        if (event.keyCode !in keptKeys) return false
        volume.adjust(event.keyCode, repeated, suggestedStream(), showUi = true)
        onVolumeAdjusted()
        true
      }
      KeyEvent.ACTION_UP -> keptKeys.remove(event.keyCode)
      else -> false
    }
  }

  /**
   * The stream to suggest to Android for a press now: [AudioManager.USE_DEFAULT_STREAM_TYPE] unless
   * Android may adjust the accessibility stream because of speech and sounds, and that press is not
   * left to it.
   */
  fun suggestedStream(): Int {
    if (
      !started ||
        !FailoverTextToSpeech.shouldUseAccessibilityStream(context) ||
        !(keepAwakeOnly ||
          keepsFromAccessibilityStream(
            playing,
            stoppedAt,
            SystemClock.uptimeMillis(),
            speechVolumeWhileSpeaking && isSamsung(),
          ))
    ) {
      return AudioManager.USE_DEFAULT_STREAM_TYPE
    }
    val samsung = isSamsung()
    return streamWithoutAccessibilityAudio(
      samsung,
      mediaVolumeOnly = samsung && adjustsMediaVolumeOnly(),
      voiceCapable = isVoiceCapable(),
    )
  }

  /** Whether an app call is going on, whose volume the keys are left to change. */
  fun isAppCall(): Boolean {
    val audio = audioManager ?: return false
    return VolumeKeyPresses.isAppCall(
      OwnPlayback.otherUsages(audio.activePlaybackConfigurations),
      FailoverTextToSpeech.speechUsage(context),
      audio.mode,
    )
  }

  private fun onPlaybackChanged(configs: List<AudioPlaybackConfiguration>) {
    val players =
      configs.count { it.audioAttributes.usage == AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY }
    val keepAwake = BluetoothKeepAwake.playingUsage() == AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY
    val nowPlaying = speechPlays(players, keepAwake)
    if (playing && !nowPlaying) {
      stoppedAt = SystemClock.uptimeMillis()
    }
    playing = nowPlaying
    keepAwakeOnly = players > 0 && !nowPlaying
  }

  /** Reads One UI's Settings > Sounds and vibration > Volume > Use Volume keys for media. */
  private fun adjustsMediaVolumeOnly(): Boolean =
    try {
      Settings.System.getInt(context.contentResolver, ADJUST_MEDIA_VOLUME_ONLY, 1) > 0
    } catch (e: RuntimeException) {
      true
    }

  private fun isVoiceCapable(): Boolean =
    context.getSystemService(TelephonyManager::class.java)?.isVoiceCapable ?: true

  companion object {
    private const val SAMSUNG = "samsung"
    private const val ADJUST_MEDIA_VOLUME_ONLY = "adjust_media_volume_only"

    /** One UI's 1 s, and the delay until the playback callback reports the stop. */
    private const val ACTIVE_AFTER_STOP_MS = 1_500L
    private const val NEVER = Long.MIN_VALUE

    /**
     * Whether the device runs One UI, which changes the speech volume itself for presses while
     * accessibility audio plays, and chooses the stream for presses without it by its own setting.
     */
    @JvmStatic fun isSamsung(): Boolean = Build.MANUFACTURER.equals(SAMSUNG, ignoreCase = true)

    /**
     * Whether speech or sounds play, with [players] accessibility players playing, one of them the
     * Bluetooth keep-awake track if [keepAwake]. The keep-awake track keeps One UI on the
     * accessibility stream, so presses are kept from it, but it isn't speech.
     */
    @VisibleForTesting
    @JvmStatic
    fun speechPlays(players: Int, keepAwake: Boolean): Boolean =
      players > (if (keepAwake) 1 else 0)

    /** Whether the accessibility stream counts as active at [now], as One UI counts it. */
    @VisibleForTesting
    @JvmStatic
    fun isAccessibilityStreamActive(playing: Boolean, stoppedAt: Long, now: Long): Boolean =
      playing || (stoppedAt != NEVER && now - stoppedAt < ACTIVE_AFTER_STOP_MS)

    /**
     * Whether a press at [now] is kept from the accessibility stream. With
     * [speechVolumeWhileSpeaking], presses while accessibility audio plays are not, and only those
     * in the time after it stops are.
     */
    @VisibleForTesting
    @JvmStatic
    fun keepsFromAccessibilityStream(
      playing: Boolean,
      stoppedAt: Long,
      now: Long,
      speechVolumeWhileSpeaking: Boolean,
    ): Boolean =
      if (playing) {
        !speechVolumeWhileSpeaking
      } else {
        isAccessibilityStreamActive(playing = false, stoppedAt, now)
      }

    /**
     * The stream Android adjusts for a press when no stream is active: on a [samsung] phone, the
     * media volume with One UI's Use Volume keys for media on ([mediaVolumeOnly]) or on a phone that
     * can't make calls, otherwise the ring volume; on other phones, the media volume.
     */
    @VisibleForTesting
    @JvmStatic
    fun streamWithoutAccessibilityAudio(
      samsung: Boolean,
      mediaVolumeOnly: Boolean,
      voiceCapable: Boolean,
    ): Int =
      if (!samsung || mediaVolumeOnly || !voiceCapable) {
        AudioManager.STREAM_MUSIC
      } else {
        AudioManager.STREAM_RING
      }
  }
}
