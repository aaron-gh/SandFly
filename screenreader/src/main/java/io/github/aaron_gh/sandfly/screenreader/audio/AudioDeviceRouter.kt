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

import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.media.AudioAttributes
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioPlaybackConfiguration
import android.media.AudioRecordingConfiguration
import android.media.MediaRecorder
import android.media.AudioTrack
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.telephony.TelephonyManager
import android.util.Log
import androidx.annotation.VisibleForTesting
import androidx.core.content.ContextCompat
import androidx.preference.ListPreference
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.report.AudioNotes
import io.github.aaron_gh.sandfly.screenreader.report.ReportNotes
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.monitor.OwnPlayback
import io.github.aaron_gh.sandfly.utils.ValueSteps
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech
import io.github.aaron_gh.sandfly.utils.output.OwnAudio
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.util.function.BooleanSupplier

/**
 * Manages audio output routing for TalkBack.
 *
 * Allows users to choose where TalkBack audio (sound feedback and speech) routes:
 * 1. System default (follows Android system routing policy)
 * 2. Phone speaker (forces output to the phone's built-in speaker, even when Bluetooth is connected)
 * 3. Specific connected external devices (e.g. "Storm wireless audio", "Bolt wired headphones").
 *    Bluetooth outputs are left to Android's routing; see [isBluetooth].
 *
 * Employs a zero-volume keep-alive audio track, communication device change listeners,
 * and broadcast monitors to maintain active audio playback state in Android's AudioDeviceBroker,
 * preventing Android's 6-second idle timeout from dropping the communication route back to Bluetooth.
 *
 * With the screen off, the track and the routing stop [SCREEN_OFF_IDLE_MS] after the screen turns
 * off or SandFly's last speech or sound, and are set up again before the next one, which
 * [OwnAudio] reports. Not while stopping them would move SandFly's audio to another output, see
 * [stoppingMovesAudio].
 */
class AudioDeviceRouter @JvmOverloads constructor(
  private val context: Context,
  private val audioManager: AudioManager? =
    context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager,
) {

  sealed class AudioTarget {
    object SystemDefault : AudioTarget()
    object PhoneSpeaker : AudioTarget()
    object AnyExternal : AudioTarget()
    /** Any connected wired or USB output, as chosen in Output with these devices. */
    object Wired : AudioTarget()
    data class SpecificDevice(val type: Int, val name: String) : AudioTarget()

    companion object {
      /** The saved values of the Audio output device choices. */
      const val VALUE_DEFAULT = "default"
      const val VALUE_SPEAKER = "speaker"
      const val VALUE_WIRED = "wired"
      const val DEVICE_PREFIX = "device:"

      /** The saved value of the choice of a connected output. */
      @JvmStatic fun deviceValue(type: Int, name: String): String = "$DEVICE_PREFIX$type:$name"

      /**
       * The index in [values], the Audio output device choices, of the saved value [current]: the
       * same value, or the connected output of the same name, or for any external output the first
       * connected one. -1 if none is, such as for an output no longer connected.
       */
      @JvmStatic
      fun indexOfChoice(values: List<String>, current: String?): Int {
        val exact = values.indexOf(current.orEmpty())
        if (exact >= 0) return exact
        return when (val target = parse(current)) {
          SystemDefault -> values.indexOf(VALUE_DEFAULT)
          PhoneSpeaker -> values.indexOf(VALUE_SPEAKER)
          Wired -> values.indexOf(VALUE_WIRED)
          AnyExternal -> values.indexOfFirst { it.startsWith(DEVICE_PREFIX) }
          is SpecificDevice ->
            values.indexOfFirst {
              val choice = parse(it)
              choice is SpecificDevice && choice.name.equals(target.name, ignoreCase = true)
            }
        }
      }

      /**
       * The index in [values] of the choice after, or before, the saved value [current], as
       * [ValueSteps] goes. From a value that isn't among them, the first choice, or the last going
       * back. -1 if there are no choices.
       */
      @JvmStatic
      fun adjacentChoice(values: List<String>, current: String?, isNext: Boolean): Int {
        if (values.isEmpty()) return -1
        val index = indexOfChoice(values, current)
        if (index < 0) return if (isNext) 0 else values.lastIndex
        return ValueSteps.step(index, values.size, isNext)
      }

      fun parse(value: String?): AudioTarget {
        if (value.isNullOrEmpty() || value == "default") return SystemDefault
        if (value == "speaker") return PhoneSpeaker
        if (value == VALUE_WIRED) return Wired
        if (value == "bluetooth_or_wired") return AnyExternal
        if (value.startsWith("device:")) {
          val parts = value.split(":", limit = 3)
          if (parts.size >= 3) {
            val type = parts[1].toIntOrNull() ?: 0
            val name = parts[2]
            return SpecificDevice(type, name)
          } else if (parts.size == 2) {
            return SpecificDevice(0, parts[1])
          }
        }
        return SystemDefault
      }
    }
  }

  // The target the user chose as Audio output device.
  private var chosenTarget: AudioTarget = AudioTarget.SystemDefault
  // The target routing follows: while an output listed in Change output with these devices is
  // connected, such as a Bluetooth speaker, the output chosen in Output with these devices,
  // otherwise the chosen target.
  private val currentTarget: AudioTarget
    get() = speakerDevicesRoute ?: chosenTarget
  private var isMonitoring: Boolean = false
  private var audioDeviceCallback: AudioDeviceCallback? = null
  private var communicationDeviceListener: Any? = null
  private var eventReceiver: BroadcastReceiver? = null
  private val mainHandler = Handler(Looper.getMainLooper())
  private var lastEnsureRoutingTimeMs: Long = 0L
  @Volatile private var isRoutingActive: Boolean = false
  @Volatile private var isPhoneCallActive: Boolean = false
  // Another app is listening the way a call or a voice assistant does, such as Gemini. It needs the
  // communication device, so holding it on the speaker left Gemini unable to hear the user.
  @Volatile private var isVoiceInputActive: Boolean = false
  private val stepsAside: Boolean
    get() = isPhoneCallActive || isVoiceInputActive
  private var keepAliveTrack: AudioTrack? = null
  @Volatile private var isScreenOn: Boolean =
    context.getSystemService(PowerManager::class.java)?.isInteractive ?: true
  // The screen is off and the keep-alive track and routing were stopped while SandFly was idle.
  // Speech and sounds stay on the accessibility stream meanwhile, as when they are routed.
  private var parked = false
  private val isParked: Boolean
    get() = parked && !isScreenOn
  private val screenOffPark = Runnable { parkIfIdle() }
  private val ownAudioListener = Runnable {
    if (Looper.myLooper() == Looper.getMainLooper()) beforeOwnAudio()
    else mainHandler.post { beforeOwnAudio() }
  }

  /** Whether SandFly's speech plays or waits to, which keeps the routing set up. */
  var speechPlaying: BooleanSupplier? = null

  private var speakerphoneSetByUs = false
  // Outputs that move SandFly's audio to another output while connected, the output chosen for
  // then, and the target routing follows while one of them is connected, null while none is.
  @Volatile private var speakerDevices: Set<String> = emptySet()
  @Volatile private var speakerDevicesOutput: AudioTarget = AudioTarget.PhoneSpeaker
  @Volatile private var speakerDevicesRoute: AudioTarget? = null
  // Whether this router asked for a communication device. Clearing one it never set still makes
  // Android pick the communication route again, which during a call could move the call to a
  // watch whose phone calls setting is off.
  private var communicationDeviceSetByUs = false
  private var otherPlaybackCount = 0
  private val playbackCallback =
    object : AudioManager.AudioPlaybackCallback() {
      override fun onPlaybackConfigChanged(configs: MutableList<AudioPlaybackConfiguration>?) {
        audioManager?.let { AudioNotes.noteLater(it, playing = configs.orEmpty()) }
        // Another app (a media player, say) starting or stopping makes Android re-pick routes,
        // which can silently drop ours. Re-assert when the set of other players changes; our own
        // accessibility-usage tracks are ignored so we do not react to ourselves.
        // The Bluetooth keep-awake track is left out too.
        val count =
          configs?.let { OwnPlayback.withoutPlayers(it) }?.count {
            it.audioAttributes.usage != AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY
          } ?: 0
        if (count == otherPlaybackCount) return
        otherPlaybackCount = count
        Log.i(TAG, "Other playback changed (count=$count), re-asserting routing")
        isRoutingActive = false
        scheduleReassertion()
      }
    }

  private val recordingCallback =
    object : AudioManager.AudioRecordingCallback() {
      override fun onRecordingConfigChanged(configs: MutableList<AudioRecordingConfiguration>?) {
        audioManager?.let { AudioNotes.noteLater(it, recording = configs.orEmpty()) }
        val active = isVoiceInput(configs)
        if (active == isVoiceInputActive) return
        isVoiceInputActive = active
        note("Voice input ${if (active) "started" else "stopped"} in another app")
        applyRouting()
        if (!active) {
          scheduleReassertion()
          for (waiting in afterVoiceInput.toList()) {
            mainHandler.removeCallbacks(waiting)
            mainHandler.postDelayed(waiting, ROUTE_SETTLE_MS)
          }
        }
      }
    }

  /** What waits for [afterVoiceInput]. */
  private val afterVoiceInput = ArrayList<Runnable>()

  /**
   * Runs [action] on the main thread once routing is set up again after another app's voice input
   * ended, or after [timeoutMs]; at once when routing isn't stepping aside for voice input. A sound
   * played before then starts on the output used meanwhile and moves to the routed output while it
   * plays.
   */
  fun afterVoiceInput(timeoutMs: Long, action: Runnable) {
    if (
      !isMonitoring ||
        !isVoiceInputActive ||
        isPhoneCallActive ||
        currentTarget == AudioTarget.SystemDefault
    ) {
      action.run()
      return
    }
    val waiting =
      object : Runnable {
        override fun run() {
          if (!afterVoiceInput.remove(this)) return
          mainHandler.removeCallbacks(this)
          action.run()
        }
      }
    afterVoiceInput.add(waiting)
    mainHandler.postDelayed(waiting, timeoutMs)
  }

  private var reassertionStep = 0
  private val reassertionRunnable =
    object : Runnable {
      override fun run() {
        if (currentTarget == AudioTarget.SystemDefault || isParked) return
        ensureRoutingInternal(force = false)
        if (reassertionStep < REASSERTION_DELAYS_MS.size) {
          mainHandler.postDelayed(this, REASSERTION_DELAYS_MS[reassertionStep++])
        }
      }
    }

  private val prefChangeListener =
    SharedPreferences.OnSharedPreferenceChangeListener { prefs, key ->
      if (key == context.getString(R.string.pref_audio_output_device_key)) {
        val newPref =
          SharedPreferencesUtils.getStringPref(
            prefs,
            context.resources,
            R.string.pref_audio_output_device_key,
            R.string.pref_audio_output_device_default,
          )
        Log.i(TAG, "SharedPreference changed for audio output device: $newPref")
        setPreferredDevice(newPref)
      } else if (key == context.getString(R.string.pref_speaker_devices_key) ||
          key == context.getString(R.string.pref_speaker_devices_output_key)) {
        speakerDevices = SpeakerDevices.chosen(prefs, context)
        speakerDevicesOutput = SpeakerDevices.output(prefs, context)
        if (updateSpeakerDeviceConnected()) {
          applyRouting()
          scheduleReassertion()
        }
      }
    }

  init {
    instance = this
    try {
      val prefs = SharedPreferencesUtils.getSharedPreferences(context)
      val savedPref =
        SharedPreferencesUtils.getStringPref(
          prefs,
          context.resources,
          R.string.pref_audio_output_device_key,
          R.string.pref_audio_output_device_default,
        )
      chosenTarget = AudioTarget.parse(savedPref)
      speakerDevices = SpeakerDevices.chosen(prefs, context)
      speakerDevicesOutput = SpeakerDevices.output(prefs, context)
      updateSpeakerDeviceConnected()
      // Nothing is routed yet, whatever a previous run left behind.
      setRouteForced(false)
      Log.i(TAG, "AudioDeviceRouter initialized with target: $currentTarget (raw pref: '$savedPref')")
      prefs.registerOnSharedPreferenceChangeListener(prefChangeListener)
    } catch (e: Exception) {
      Log.e(TAG, "Error initializing AudioDeviceRouter preferences", e)
    }
  }

  /** Sets the preferred audio output target from the preference string value. */
  fun setPreferredDevice(prefValue: String?) {
    val target = AudioTarget.parse(prefValue)
    if (target != chosenTarget) {
      note("Audio output device changed from ${describe(chosenTarget)} to ${describe(target)}")
      LogUtils.d(TAG, "Audio output target changed from %s to %s", chosenTarget, target)
      chosenTarget = target
      applyRouting()
      scheduleReassertion()
    }
  }

  /** Starts listening for audio device connectivity changes and applies initial routing. */
  fun startMonitoring() {
    if (isMonitoring) return
    val am = audioManager ?: return

    val callback =
      object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) {
          rememberOutputs(addedDevices?.toList().orEmpty())
          updateSpeakerDeviceConnected()
          note("Outputs added: ${describe(addedDevices)}")
          LogUtils.d(TAG, "Audio devices added, updating routing for target: %s", currentTarget)
          applyRouting()
          scheduleReassertion()
        }

        override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) {
          updateSpeakerDeviceConnected()
          note("Outputs removed: ${describe(removedDevices)}")
          LogUtils.d(TAG, "Audio devices removed, updating routing for target: %s", currentTarget)
          applyRouting()
          scheduleReassertion()
        }
      }
    audioDeviceCallback = callback
    am.registerAudioDeviceCallback(callback, mainHandler)

    registerCommunicationDeviceListener(am)
    registerBroadcastReceiver()
    am.registerAudioPlaybackCallback(playbackCallback, mainHandler)
    // The phone state broadcast only tells changes, so a call already on, such as when the service
    // restarts during one, is read now, before routing changes the call's audio.
    isPhoneCallActive = phoneCallNow(am)
    isVoiceInputActive = isVoiceInput(am.activeRecordingConfigurations)
    am.registerAudioRecordingCallback(recordingCallback, mainHandler)
    OwnAudio.setListener(ownAudioListener)
    AudioNotes.note(am)

    isMonitoring = true
    rememberOutputs(am.getDevices(AudioManager.GET_DEVICES_OUTPUTS).toList())
    updateSpeakerDeviceConnected()
    applyRouting()
    scheduleReassertion()
  }

  /**
   * Whether a phone call is ringing or on now. Without the phone permission, from the audio mode.
   */
  private fun phoneCallNow(am: AudioManager): Boolean {
    val state =
      try {
        @Suppress("DEPRECATION") context.getSystemService(TelephonyManager::class.java)?.callState
      } catch (e: SecurityException) {
        null
      }
    if (state != null) return state != TelephonyManager.CALL_STATE_IDLE
    return am.mode == AudioManager.MODE_IN_CALL || am.mode == AudioManager.MODE_RINGTONE
  }

  /** Re-evaluates and applies audio routing according to the selected target. */
  fun applyRouting() {
    val am = audioManager ?: return
    if (stepsAside) {
      note(if (isPhoneCallActive) "Routing stopped for a call" else "Routing stopped for voice input")
      stopKeepAlive()
      clearDeviceRouting(am)
      return
    }
    if (isParked) {
      val device = getTargetAudioDevice()
      if (device == null) {
        stopKeepAlive()
        return
      }
      // The next speech or sound sets the routing up again, unless another output connected
      // meanwhile would take its start.
      if (!stoppingMovesAudio(am, device)) return
      note("Screen off: another output is connected, setting up routing again")
      parked = false
    }

    note("Applying audio routing for target: ${describe(currentTarget)}")
    LogUtils.d(TAG, "Applying audio routing for target: %s", currentTarget)
    when (val target = currentTarget) {
      is AudioTarget.SystemDefault -> {
        stopKeepAlive()
        clearDeviceRouting(am)
      }
      is AudioTarget.PhoneSpeaker -> {
        val speaker = speakerToForce(am)
        if (speaker != null) {
          startKeepAlive(speaker)
          setDeviceRouting(am, speaker, forceSpeakerOn = true)
        } else {
          note(
            "No routing to the phone speaker: external output " +
              "${describe(findExternalDevice(am))}, speaker ${describe(findSpeakerDevice(am))}"
          )
          stopKeepAlive()
          clearDeviceRouting(am)
        }
      }
      is AudioTarget.AnyExternal,
      is AudioTarget.Wired,
      is AudioTarget.SpecificDevice -> {
        val external = externalDevice(am, target)
        if (external != null && !isBluetooth(external.type)) {
          startKeepAlive(external)
          setDeviceRouting(am, external, forceSpeakerOn = false)
        } else {
          if (external != null) {
            note("${external.productName} is Bluetooth, leaving the route to Android")
          }
          stopKeepAlive()
          clearDeviceRouting(am)
        }
      }
    }
  }

  /**
   * The connected external output for [target], or null. While an output listed in Change output
   * with these devices is connected, never another output than the one chosen for then, which
   * would be the listed one.
   */
  private fun externalDevice(am: AudioManager, target: AudioTarget): AudioDeviceInfo? =
    when (target) {
      is AudioTarget.AnyExternal -> findExternalDevice(am)
      is AudioTarget.Wired -> findWiredDevice(am)
      is AudioTarget.SpecificDevice ->
        findSpecificDevice(am, target)
          ?: if (speakerDevicesRoute == null) findExternalDevice(am) else null
      else -> null
    }

  /**
   * Fast check invoked before speech or auditory feedback to ensure routing is
   * active and has not been cleared by Android or Bluetooth connection handshakes.
   */
  fun ensureRouting() {
    if (currentTarget == AudioTarget.SystemDefault) return
    if (stepsAside) return
    // With the screen off, accessibility events alone don't set the stopped routing up again.
    if (isParked) return
    val now = SystemClock.uptimeMillis()
    // At most twice a second, as this runs for every accessibility event and every feedback. While
    // the chosen output is missing, the device callback applies the routing when it comes back.
    if (now - lastEnsureRoutingTimeMs < 500) return
    lastEnsureRoutingTimeMs = now
    ensureRoutingInternal(force = false)
  }

  /**
   * SandFly's speech or a sound is about to play, or speech ended. With the screen off, sets the
   * stopped routing up again, at once, or starts the time until it stops again.
   */
  @VisibleForTesting
  fun beforeOwnAudio() {
    if (isScreenOn || currentTarget == AudioTarget.SystemDefault || stepsAside) return
    if (parked) {
      note("Screen off: setting up routing again for speech or a sound")
      parked = false
      lastEnsureRoutingTimeMs = SystemClock.uptimeMillis()
      applyRouting()
      // No track could start: speech and sounds go back to the chosen stream.
      if (keepAliveTrack == null) setRouteForced(false) else scheduleReassertion()
    } else if (keepAliveTrack != null) {
      schedulePark()
    }
  }

  @VisibleForTesting internal fun isKeepAlivePlaying(): Boolean = keepAliveTrack != null

  private fun schedulePark() {
    mainHandler.removeCallbacks(screenOffPark)
    mainHandler.postDelayed(screenOffPark, SCREEN_OFF_IDLE_MS)
  }

  /**
   * With the screen off and SandFly idle, stops the keep-alive track and the routing until the
   * next speech or sound. While speech plays, its end starts the time again.
   */
  private fun parkIfIdle() {
    if (isScreenOn || stepsAside || keepAliveTrack == null) return
    if (speechPlaying?.asBoolean == true || OwnPlayback.counts().isNotEmpty()) return
    val am = audioManager ?: return
    val device = getTargetAudioDevice()
    if (device != null && stoppingMovesAudio(am, device)) return
    mainHandler.removeCallbacks(reassertionRunnable)
    parked = true
    releaseKeepAlive()
    clearDeviceRouting(am)
    note("Screen off: keep-alive track and routing stopped until the next speech or sound")
  }

  /**
   * Whether stopping the routing to [target] would move SandFly's audio to another output. Setting
   * the routing up again takes Android about 200 ms, so the start of the next speech or sound, such
   * as on waking the phone, played on the other output, such as a Bluetooth speaker, before moving.
   */
  private fun stoppingMovesAudio(am: AudioManager, target: AudioDeviceInfo): Boolean =
    stoppingMovesAudio(
      target.type,
      am.getDevices(AudioManager.GET_DEVICES_OUTPUTS).count {
        isExternalDevice(it) && !(it.type == target.type && it.id == target.id)
      },
    )

  private fun ensureRoutingInternal(force: Boolean) {
    if (currentTarget == AudioTarget.SystemDefault) return
    if (stepsAside) return
    val am = audioManager ?: return

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      val targetDevice = getTargetAudioDevice()
      if (targetDevice == null) {
        // The chosen device is not available (yet). Drop our request instead of leaving a stale
        // route behind; the device callback re-applies it when the device shows up.
        if (isRoutingActive) {
          note("No output for ${describe(currentTarget)}, routing stopped")
          stopKeepAlive()
          clearDeviceRouting(am)
        }
        return
      }
      if (keepAliveTrack == null || keepAliveTrack?.playState != AudioTrack.PLAYSTATE_PLAYING) {
        startKeepAlive(targetDevice)
      }
      val currentComm = am.communicationDevice
      if (force ||
          currentComm == null ||
          currentComm.id != targetDevice.id ||
          !accessibilityAudioGoesToTarget(am, targetDevice)) {
        note(
          "Setting the communication device again: ${describe(targetDevice)}, was " +
            describe(currentComm)
        )
        setDeviceRouting(am, targetDevice, currentTarget is AudioTarget.PhoneSpeaker)
      } else {
        isRoutingActive = true
      }
    } else {
      if (currentTarget is AudioTarget.PhoneSpeaker) {
        setLegacySpeakerphone(am, true)
      }
    }
  }

  /**
   * On Android 13+, asks the system where audio with TalkBack's own attributes would really play,
   * so a route that looks right on paper but still ends up on the wrong output is caught. Returns
   * true when the answer cannot be determined.
   */
  private fun accessibilityAudioGoesToTarget(am: AudioManager, targetDevice: AudioDeviceInfo): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
    return try {
      val attrs =
        AudioAttributes.Builder()
          .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
          .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
          .build()
      val devices = am.getAudioDevicesForAttributes(attrs)
      if (devices.isEmpty()) return true
      val onSpeaker = devices.any { it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }
      if (targetDevice.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER) onSpeaker else !onSpeaker
    } catch (e: Exception) {
      Log.w(TAG, "getAudioDevicesForAttributes failed", e)
      true
    }
  }

  /**
   * Starts a silent looping audio track in TalkBack's process.
   * This maintains mPlaybackActive=true for TalkBack in Android's AudioDeviceBroker,
   * completely preventing Android's 6-second CHECK_MODE_FOR_UID_PERIOD_MS timeout
   * from resetting the communication route while typing or searching.
   *
   * IMPORTANT: We write pure PCM silence (all zeros 0x00) into the buffer, but we
   * DO NOT call track.setVolume(0.0f). Calling setVolume(0.0f) causes Android's
   * PlaybackActivityMonitor to register the track as muted ("event:muted source:clientVolume"),
   * which makes apc.isActive() return false, causing AudioDeviceBroker's 6-second inactivity check
   * to believe playback is inactive! By keeping volume at default (1.0f) with a buffer of 0x00 PCM samples,
   * the output is 100% physically silent, but the system correctly considers playback ACTIVE.
   */
  private fun startKeepAlive(device: AudioDeviceInfo? = null) {
    if (keepAliveTrack != null) {
      if (device != null) {
        try {
          keepAliveTrack?.preferredDevice = device
        } catch (e: Exception) {
          Log.w(TAG, "Failed to set preferredDevice on existing keepAliveTrack", e)
        }
      }
      return
    }
    try {
      val sampleRate = 16000
      val channelConfig = AudioFormat.CHANNEL_OUT_MONO
      val audioFormat = AudioFormat.ENCODING_PCM_16BIT
      val minBufferSize =
        AudioTrack.getMinBufferSize(sampleRate, channelConfig, audioFormat).coerceAtLeast(1024)
      val silentBuffer = ByteArray(minBufferSize) // All zeros = silence

      val audioAttributes =
        AudioAttributes.Builder()
          .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
          .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
          .build()

      val format =
        AudioFormat.Builder()
          .setSampleRate(sampleRate)
          .setChannelMask(channelConfig)
          .setEncoding(audioFormat)
          .build()

      val track =
        AudioTrack.Builder()
          .setAudioAttributes(audioAttributes)
          .setAudioFormat(format)
          .setBufferSizeInBytes(minBufferSize)
          .setTransferMode(AudioTrack.MODE_STATIC)
          .build()

      val written = track.write(silentBuffer, 0, silentBuffer.size)
      if (written > 0) {
        val frameCount = silentBuffer.size / 2
        val loopResult = track.setLoopPoints(0, frameCount, -1) // Loop forever
        Log.i(TAG, "track.setLoopPoints(0, $frameCount, -1) returned $loopResult")
      }
      if (device != null) {
        track.preferredDevice = device
      }
      // Do NOT call track.setVolume(0.0f)! The PCM buffer is already 100% zeros (silence).
      track.play()
      keepAliveTrack = track
      keepAliveSince = SystemClock.elapsedRealtime()
      parked = false
      setRouteForced(true)
      if (!isScreenOn) schedulePark()
      note("Keep-alive audio track started on ${describe(device)}, play state ${track.playState}")
    } catch (e: Exception) {
      Log.e(TAG, "Failed to start keep-alive audio track", e)
      ReportNotes.audioOutput.add("Keep-alive audio track failed to start: $e")
    }
  }

  private fun stopKeepAlive() {
    mainHandler.removeCallbacks(screenOffPark)
    parked = false
    releaseKeepAlive()
    setRouteForced(false)
  }

  private fun releaseKeepAlive() {
    val track = keepAliveTrack ?: return
    keepAliveTrack = null
    keepAlivePlayedMs += SystemClock.elapsedRealtime() - keepAliveSince
    keepAliveSince = 0L
    try {
      if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
        track.stop()
      }
      track.release()
      note("Keep-alive audio track stopped")
    } catch (e: Exception) {
      Log.e(TAG, "Error stopping keep-alive audio track", e)
    }
  }

  /**
   * Tells speech and sounds whether Backtalk routes them, while the keep-alive track plays. Only
   * accessibility audio follows the route, so they use the accessibility stream then, and the
   * user's choice of stream otherwise.
   */
  private fun setRouteForced(forced: Boolean) {
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    if (prefs.getBoolean(FailoverTextToSpeech.PREF_ROUTE_FORCED_KEY, false) != forced) {
      prefs.edit().putBoolean(FailoverTextToSpeech.PREF_ROUTE_FORCED_KEY, forced).apply()
    }
  }

  /**
   * Schedules repeated re-assertion passes to ensure routing is kept across Bluetooth
   * profile negotiations (which can take 1-2 seconds) or screen on/off transitions.
   */
  fun scheduleReassertion() {
    if (currentTarget == AudioTarget.SystemDefault) return
    mainHandler.removeCallbacks(reassertionRunnable)
    mainHandler.post(reassertionRunnable.also { reassertionStep = 0 })
  }

  private fun registerCommunicationDeviceListener(am: AudioManager) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      val listener =
        AudioManager.OnCommunicationDeviceChangedListener { device ->
          note("Communication device changed to ${describe(device)}")
          handleCommunicationDeviceChanged(device)
        }
      communicationDeviceListener = listener
      val executor = ContextCompat.getMainExecutor(context)
      am.addOnCommunicationDeviceChangedListener(executor, listener)
      Log.i(TAG, "Registered OnCommunicationDeviceChangedListener")
    }
  }

  private fun unregisterCommunicationDeviceListener(am: AudioManager) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      (communicationDeviceListener as? AudioManager.OnCommunicationDeviceChangedListener)?.let {
        am.removeOnCommunicationDeviceChangedListener(it)
      }
      communicationDeviceListener = null
    }
  }

  private fun handleCommunicationDeviceChanged(device: AudioDeviceInfo?) {
    if (currentTarget == AudioTarget.SystemDefault) return
    if (stepsAside || isParked) return
    val am = audioManager ?: return
    val targetDevice = getTargetAudioDevice()
    if (targetDevice == null) return
    if (device == null || device.id != targetDevice.id) {
      note("Setting the communication device back to ${describe(targetDevice)}")
      isRoutingActive = false
      setDeviceRouting(am, targetDevice, currentTarget is AudioTarget.PhoneSpeaker)
      scheduleReassertion()
    } else {
      isRoutingActive = true
    }
  }

  private fun registerBroadcastReceiver() {
    if (eventReceiver != null) return
    val filter =
      IntentFilter().apply {
        addAction(Intent.ACTION_SCREEN_ON)
        addAction(Intent.ACTION_SCREEN_OFF)
        addAction(Intent.ACTION_USER_PRESENT)
        addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
        addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
        addAction("android.bluetooth.a2dp.profile.action.CONNECTION_STATE_CHANGED")
        addAction("android.bluetooth.headset.profile.action.CONNECTION_STATE_CHANGED")
        addAction(AudioManager.ACTION_AUDIO_BECOMING_NOISY)
        addAction(TelephonyManager.ACTION_PHONE_STATE_CHANGED)
      }
    val receiver =
      object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
          val action = intent?.action ?: return
          Log.i(TAG, "Broadcast received: $action for currentTarget: $currentTarget")

          if (action == TelephonyManager.ACTION_PHONE_STATE_CHANGED) {
            val state = intent.getStringExtra(TelephonyManager.EXTRA_STATE)
            isPhoneCallActive =
              (state == TelephonyManager.EXTRA_STATE_RINGING ||
                state == TelephonyManager.EXTRA_STATE_OFFHOOK)
            note("Phone call state changed: $state (isPhoneCallActive: $isPhoneCallActive)")
            if (isPhoneCallActive) {
              stopKeepAlive()
              audioManager?.let { clearDeviceRouting(it) }
              return
            } else {
              applyRouting()
              return
            }
          }

          if (
            action == Intent.ACTION_SCREEN_ON ||
              action == Intent.ACTION_SCREEN_OFF ||
              action == Intent.ACTION_USER_PRESENT
          ) {
            audioManager?.let { note("${action.substringAfterLast('.')}: ${routingState(it)}") }
          } else {
            note(action)
          }
          when (action) {
            Intent.ACTION_SCREEN_OFF -> {
              isScreenOn = false
              if (keepAliveTrack != null) schedulePark()
            }
            Intent.ACTION_SCREEN_ON,
            Intent.ACTION_USER_PRESENT -> {
              isScreenOn = true
              mainHandler.removeCallbacks(screenOffPark)
            }
          }
          applyRouting()
          scheduleReassertion()
        }
      }
    eventReceiver = receiver
    try {
      context.registerReceiver(receiver, filter)
      Log.i(TAG, "Registered screen, Bluetooth, and telephony broadcast receiver")
    } catch (e: Exception) {
      Log.e(TAG, "Failed to register broadcast receiver", e)
    }
  }

  private fun unregisterBroadcastReceiver() {
    eventReceiver?.let {
      try {
        context.unregisterReceiver(it)
      } catch (e: Exception) {
        Log.e(TAG, "Failed to unregister broadcast receiver", e)
      }
      eventReceiver = null
    }
  }

  /** Shuts down the router, clearing device overrides and unregistering callbacks. */
  fun shutdown() {
    OwnAudio.removeListener(ownAudioListener)
    stopKeepAlive()
    val am = audioManager
    if (am != null) {
      audioDeviceCallback?.let { am.unregisterAudioDeviceCallback(it) }
      unregisterCommunicationDeviceListener(am)
      am.unregisterAudioPlaybackCallback(playbackCallback)
      am.unregisterAudioRecordingCallback(recordingCallback)
      clearDeviceRouting(am)
    }
    unregisterBroadcastReceiver()
    try {
      val prefs = SharedPreferencesUtils.getSharedPreferences(context)
      prefs.unregisterOnSharedPreferenceChangeListener(prefChangeListener)
    } catch (e: Exception) {
      Log.e(TAG, "Failed to unregister prefChangeListener", e)
    }
    mainHandler.removeCallbacksAndMessages(null)
    afterVoiceInput.clear()
    audioDeviceCallback = null
    isMonitoring = false
    isRoutingActive = false
    if (instance == this) {
      instance = null
    }
  }

  /**
   * The output set as the communication device, or null if Android routes the audio, as for System
   * default and Bluetooth outputs.
   */
  fun getTargetAudioDevice(): AudioDeviceInfo? {
    val am = audioManager ?: return null
    return when (val target = currentTarget) {
      is AudioTarget.SystemDefault -> null
      is AudioTarget.PhoneSpeaker -> speakerToForce(am)
      is AudioTarget.AnyExternal,
      is AudioTarget.Wired,
      is AudioTarget.SpecificDevice -> externalDevice(am, target)?.takeUnless { isBluetooth(it.type) }
    }
  }

  /**
   * Whether speech plays on another output than media, as when Audio output keeps speech on the
   * phone speaker while media plays on a Bluetooth speaker. Speech then doesn't lower media's
   * volume.
   */
  fun isSpeechApartFromMedia(): Boolean {
    if (keepAliveTrack == null || stepsAside) return false
    val am = audioManager ?: return false
    val speech = getTargetAudioDevice() ?: return false
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
      // The phone speaker is forced only while an external output is connected, which media uses.
      return currentTarget is AudioTarget.PhoneSpeaker
    }
    val media =
      try {
        am.getAudioDevicesForAttributes(MEDIA_ATTRIBUTES)
      } catch (e: RuntimeException) {
        Log.w(TAG, "Could not read the media output", e)
        return false
      }
    return isApart(speech.id, media.map { it.id })
  }

  private fun setDeviceRouting(am: AudioManager, device: AudioDeviceInfo, forceSpeakerOn: Boolean) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      // Do not touch isSpeakerphoneOn here. On Android 12+ setSpeakerphoneOn(false) removes this
      // app's communication-device request, which undoes the call below and lets the sound fall
      // back to the speaker.
      val success =
        try {
          am.setCommunicationDevice(device)
        } catch (e: IllegalArgumentException) {
          // Not a valid communication device (for example a plain A2DP sink).
          Log.w(TAG, "setCommunicationDevice rejected ${device.productName} (type ${device.type})", e)
          ReportNotes.audioOutput.add("setCommunicationDevice rejected ${describe(device)}")
          false
        }
      isRoutingActive = success
      if (success) communicationDeviceSetByUs = true
      note("setCommunicationDevice(${describe(device)}): $success")
      LogUtils.d(
        TAG,
        "setCommunicationDevice(%s - type %d): %b",
        device.productName,
        device.type,
        success,
      )
    } else {
      setLegacySpeakerphone(am, forceSpeakerOn)
      isRoutingActive = forceSpeakerOn
    }
  }

  /**
   * Android 11 and older only: speakerphone is a global switch shared with the dialer. Only turn it
   * off again if this router turned it on, and never touch it during a call, so a speaker the user
   * chose in the call screen is left alone.
   */
  @Suppress("DEPRECATION")
  private fun setLegacySpeakerphone(am: AudioManager, on: Boolean) {
    if (isPhoneCallActive) return
    if (on) {
      if (!am.isSpeakerphoneOn) {
        am.isSpeakerphoneOn = true
        speakerphoneSetByUs = true
        note("isSpeakerphoneOn set to true")
      }
    } else if (speakerphoneSetByUs) {
      am.isSpeakerphoneOn = false
      speakerphoneSetByUs = false
      note("isSpeakerphoneOn set to false")
    }
  }

  private fun clearDeviceRouting(am: AudioManager) {
    isRoutingActive = false
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      if (communicationDeviceSetByUs) {
        am.clearCommunicationDevice()
        communicationDeviceSetByUs = false
        note("clearCommunicationDevice() executed")
      }
    } else {
      setLegacySpeakerphone(am, false)
      // If a call is active the user owns the speaker setting now; forget that it was ours.
      speakerphoneSetByUs = false
    }
  }

  /**
   * The phone speaker. Never the earpiece: while Android doesn't offer the speaker for a moment, such
   * as when a call ends, routing to the earpiece kept speech there.
   */
  @VisibleForTesting
  fun findSpeakerDevice(am: AudioManager): AudioDeviceInfo? {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      val speaker = am.availableCommunicationDevices.find { it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }
      if (speaker != null) return speaker
    }
    return am.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
      .find { it.isSink && it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }
  }

  /**
   * The speaker to route to, only while headphones or another external output would take the sound
   * otherwise. Routing goes through the communication route, which plays on the speaker with the
   * speakerphone's tuning, noticeably quieter than the speaker as the system default. With nothing
   * external connected, the system default is already the speaker.
   */
  private fun speakerToForce(am: AudioManager): AudioDeviceInfo? =
    if (findExternalDevice(am) != null) findSpeakerDevice(am) else null

  /**
   * Notes whether an output listed in Change output with these devices is connected, and the
   * target to follow then. Returns true when either changed.
   */
  private fun updateSpeakerDeviceConnected(): Boolean {
    val am = audioManager ?: return false
    val route =
      if (speakerDevices.isEmpty()) {
        null
      } else {
        val outputs =
          am.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
            .filter { isExternalDevice(it) }
            .map { it.type to getDeviceDisplayName(it, context) }
        if (SpeakerDevices.anyChosen(outputs.map { it.second }, speakerDevices)) {
          SpeakerDevices.target(speakerDevicesOutput, outputs, speakerDevices)
        } else {
          null
        }
      }
    if (route == speakerDevicesRoute) return false
    speakerDevicesRoute = route
    Log.i(TAG, "Output listed in Change output with these devices: ${route ?: "gone"}")
    return true
  }

  /** Remembers the external outputs among [devices], to offer them for the phone speaker. */
  private fun rememberOutputs(devices: List<AudioDeviceInfo>) {
    val names = devices.filter { isExternalDevice(it) }.map { getDeviceDisplayName(it, context) }
    if (names.isEmpty()) return
    try {
      SpeakerDevices.remember(SharedPreferencesUtils.getSharedPreferences(context), context, names)
    } catch (e: RuntimeException) {
      Log.w(TAG, "Could not remember audio outputs", e)
    }
  }

  @VisibleForTesting
  fun findExternalDevice(am: AudioManager): AudioDeviceInfo? {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      val commDevices = am.availableCommunicationDevices
      val ext = commDevices.find { isExternalDevice(it) }
      if (ext != null) return ext
    }
    val allDevices = am.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
    return allDevices.find { isExternalDevice(it) }
  }

  /**
   * A connected wired or USB output that isn't listed in Change output with these devices, as
   * communication device where Android offers one.
   */
  private fun findWiredDevice(am: AudioManager): AudioDeviceInfo? {
    val listed = speakerDevices
    fun usable(dev: AudioDeviceInfo) =
      dev.isSink &&
        isWired(dev.type) &&
        listed.none { it.equals(getDeviceDisplayName(dev, context), ignoreCase = true) }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      am.availableCommunicationDevices.find { usable(it) }?.let { return it }
    }
    return am.getDevices(AudioManager.GET_DEVICES_OUTPUTS).find { usable(it) }
  }

  @VisibleForTesting
  fun findSpecificDevice(am: AudioManager, target: AudioTarget.SpecificDevice): AudioDeviceInfo? {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      val commDevices = am.availableCommunicationDevices.filter { isExternalDevice(it) }
      val commMatch = commDevices.find { dev ->
        (target.type == 0 || dev.type == target.type) &&
          getDeviceDisplayName(dev, context).equals(target.name, ignoreCase = true)
      } ?: commDevices.find { dev ->
        getDeviceDisplayName(dev, context).equals(target.name, ignoreCase = true)
      } ?: commDevices.find { dev ->
        dev.productName?.toString()?.equals(target.name, ignoreCase = true) == true
      }
      if (commMatch != null) {
        return commMatch
      }
    }

    val allDevices = am.getDevices(AudioManager.GET_DEVICES_OUTPUTS).filter { isExternalDevice(it) }
    return allDevices.find { dev ->
      (target.type == 0 || dev.type == target.type) &&
        getDeviceDisplayName(dev, context).equals(target.name, ignoreCase = true)
    } ?: allDevices.find { dev ->
      getDeviceDisplayName(dev, context).equals(target.name, ignoreCase = true)
    } ?: allDevices.find { dev ->
      dev.productName?.toString()?.equals(target.name, ignoreCase = true) == true
    }
  }

  /** Logs [text] and notes it in the Audio output log of problem reports. */
  private fun note(text: String) {
    Log.i(TAG, text)
    ReportNotes.audioOutput.add(text)
  }

  /**
   * The routing state for the Audio output log: the target, the keep-alive track, the
   * communication device and what stops routing, and on Android 13 and later where Android sends
   * accessibility audio.
   */
  private fun routingState(am: AudioManager): String {
    val track = keepAliveTrack
    val keepAlive =
      when {
        track == null -> "none"
        track.playState == AudioTrack.PLAYSTATE_PLAYING -> "playing"
        else -> "play state ${track.playState}"
      }
    val state =
      StringBuilder("target ")
        .append(describe(currentTarget))
        .append(", keep-alive track ")
        .append(keepAlive)
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        state.append(", communication device ").append(describe(am.communicationDevice))
      } else {
        @Suppress("DEPRECATION") state.append(", speakerphone ").append(am.isSpeakerphoneOn)
      }
      // The keep-alive track counts among them while Android takes it as playing.
      val started =
        am.activePlaybackConfigurations.count {
          it.audioAttributes.usage == AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY &&
            it.toString().contains("state:started")
        }
      state.append(", accessibility players started ").append(started)
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val accessibility =
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
        state
          .append(", accessibility audio to ")
          .append(am.getAudioDevicesForAttributes(accessibility).joinToString { describe(it) })
      }
    } catch (e: RuntimeException) {
      state.append(", ").append(e)
    }
    if (isPhoneCallActive) state.append(", call")
    if (isVoiceInputActive) state.append(", voice input")
    if (parked) state.append(", parked")
    return state.toString()
  }

  companion object {
    private const val TAG = "AudioDeviceRouter"

    private fun describe(device: AudioDeviceInfo?): String =
      if (device == null) "none" else "${device.productName} (type ${device.type})"

    private fun describe(devices: Array<out AudioDeviceInfo>?): String =
      devices?.joinToString { describe(it) }.orEmpty().ifEmpty { "none" }

    private fun describe(target: AudioTarget): String =
      when (target) {
        AudioTarget.SystemDefault -> "System default"
        AudioTarget.PhoneSpeaker -> "Phone speaker"
        AudioTarget.AnyExternal -> "any external output"
        AudioTarget.Wired -> "wired output"
        is AudioTarget.SpecificDevice -> "${target.name} (type ${target.type})"
      }
    // With the screen off, how long the routing stays set up after the screen turns off or after
    // SandFly's last speech or sound.
    @VisibleForTesting const val SCREEN_OFF_IDLE_MS = 4_000L
    /**
     * How long after routing is set up again a sound waiting for [afterVoiceInput] plays: Android
     * raises the volume of the output it moved accessibility audio to over about 130 ms.
     */
    @VisibleForTesting const val ROUTE_SETTLE_MS = 150L

    /**
     * Whether stopping the routing to an output of [targetType] moves SandFly's audio elsewhere,
     * with [otherExternalOutputs] external outputs connected besides it: always for the phone
     * speaker, which is routed to only while an external output is connected, and otherwise
     * while another external output is connected, which Android may route the audio to.
     */
    @VisibleForTesting
    @JvmStatic
    fun stoppingMovesAudio(targetType: Int, otherExternalOutputs: Int): Boolean =
      targetType == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER || otherExternalOutputs > 0

    // Gaps between re-assertion passes, covering slow Bluetooth profile switches.
    private val REASSERTION_DELAYS_MS = longArrayOf(150L, 300L, 500L, 800L, 1200L, 2000L)
    private val MEDIA_ATTRIBUTES by lazy {
      AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).build()
    }

    /**
     * Whether the output [speechId] is none of the outputs [mediaIds] that media plays on. Not when
     * the media outputs are unknown.
     */
    @VisibleForTesting
    @JvmStatic
    fun isApart(speechId: Int, mediaIds: List<Int>): Boolean =
      mediaIds.isNotEmpty() && speechId !in mediaIds

    @Volatile
    @JvmStatic
    var instance: AudioDeviceRouter? = null
      private set

    // When the keep-alive track playing now started, in elapsed realtime, or 0.
    @Volatile private var keepAliveSince = 0L
    // How long keep-alive tracks that have stopped played, since SandFly started.
    @Volatile private var keepAlivePlayedMs = 0L

    /**
     * How long the silent keep-alive track has played since SandFly started, in milliseconds. It
     * plays while Audio output sends audio to a chosen output, and Android counts it as SandFly's
     * audio playback.
     */
    @JvmStatic
    fun keepAlivePlayedMs(): Long {
      val since = keepAliveSince
      return keepAlivePlayedMs + if (since == 0L) 0L else SystemClock.elapsedRealtime() - since
    }

    /**
     * Whether another app is listening as a call or a voice assistant does. A voice recorder, which
     * uses the plain microphone, worked all along, so it doesn't count, nor do SandFly's own
     * recordings, which use the microphone whatever the communication device.
     */
    @VisibleForTesting
    @JvmStatic
    fun isVoiceInput(configs: List<AudioRecordingConfiguration>?): Boolean =
      configs.orEmpty().any {
        (it.clientAudioSource == MediaRecorder.AudioSource.VOICE_COMMUNICATION ||
          it.clientAudioSource == MediaRecorder.AudioSource.VOICE_RECOGNITION) &&
          !isOwnRecording(it.clientAudioSessionId)
      }

    /** The audio sessions of SandFly's latest recordings. Android doesn't reuse them soon. */
    private val ownRecordings = ArrayDeque<Int>()
    private const val OWN_RECORDINGS_KEPT = 8

    /**
     * Notes that SandFly records with audio session [sessionId], before it starts recording, so that
     * routing stays as it is while it records.
     */
    @JvmStatic
    fun noteOwnRecording(sessionId: Int) {
      if (sessionId <= 0) return
      synchronized(ownRecordings) {
        if (sessionId in ownRecordings) return
        ownRecordings.addLast(sessionId)
        while (ownRecordings.size > OWN_RECORDINGS_KEPT) ownRecordings.removeFirst()
      }
    }

    private fun isOwnRecording(sessionId: Int): Boolean =
      synchronized(ownRecordings) { sessionId in ownRecordings }

    /**
     * Whether an output of [type] is Bluetooth. As a communication device, Android uses a Bluetooth
     * headset's call profile (HFP, or LE Audio's conversational mode), which switches the headset
     * to call mode. Bluetooth outputs therefore never become the communication device, and audio
     * reaches them through Android's own routing, as with System default.
     */
    @VisibleForTesting
    @JvmStatic
    fun isBluetooth(type: Int): Boolean =
      when (type) {
        AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
        AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
        AudioDeviceInfo.TYPE_BLE_HEADSET,
        AudioDeviceInfo.TYPE_BLE_SPEAKER,
        AudioDeviceInfo.TYPE_BLE_BROADCAST -> true
        else -> false
      }

    /** Whether an output of [type] is wired: wired or USB headphones, a headset or a USB output. */
    @JvmStatic
    fun isWired(type: Int): Boolean =
      when (type) {
        AudioDeviceInfo.TYPE_WIRED_HEADSET,
        AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
        AudioDeviceInfo.TYPE_USB_HEADSET,
        AudioDeviceInfo.TYPE_USB_DEVICE -> true
        else -> false
      }

    /** Checks whether an [AudioDeviceInfo] represents an external device. */
    fun isExternalDevice(device: AudioDeviceInfo): Boolean {
      if (!device.isSink) return false
      return when (device.type) {
        AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
        AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
        AudioDeviceInfo.TYPE_BLE_HEADSET,
        AudioDeviceInfo.TYPE_BLE_SPEAKER,
        AudioDeviceInfo.TYPE_BLE_BROADCAST,
        AudioDeviceInfo.TYPE_WIRED_HEADSET,
        AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
        AudioDeviceInfo.TYPE_USB_HEADSET,
        AudioDeviceInfo.TYPE_USB_DEVICE,
        AudioDeviceInfo.TYPE_HEARING_AID -> true
        else -> false
      }
    }

    /** Returns human-readable display name for an [AudioDeviceInfo]. */
    fun getDeviceDisplayName(device: AudioDeviceInfo, context: Context): String {
      val productName = device.productName?.toString()?.trim()
      if (!productName.isNullOrEmpty() &&
          !productName.equals("null", ignoreCase = true) &&
          !productName.equals("unknown", ignoreCase = true)) {
        return productName
      }
      return when (device.type) {
        AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
        AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
        AudioDeviceInfo.TYPE_BLE_HEADSET,
        AudioDeviceInfo.TYPE_BLE_SPEAKER,
        AudioDeviceInfo.TYPE_BLE_BROADCAST ->
          context.getString(R.string.value_audio_output_device_bluetooth_default)
        AudioDeviceInfo.TYPE_WIRED_HEADSET ->
          context.getString(R.string.value_audio_output_device_wired_headset)
        AudioDeviceInfo.TYPE_WIRED_HEADPHONES ->
          context.getString(R.string.value_audio_output_device_wired_headphones)
        AudioDeviceInfo.TYPE_USB_HEADSET ->
          context.getString(R.string.value_audio_output_device_usb_headset)
        AudioDeviceInfo.TYPE_USB_DEVICE ->
          context.getString(R.string.value_audio_output_device_usb_device)
        else ->
          context.getString(R.string.value_audio_output_device_bluetooth_or_wired)
      }
    }

    /**
     * The Audio output device choices, as saved value and name: System default, Phone speaker, and
     * each connected external output, once by name.
     */
    @JvmStatic
    fun outputChoices(context: Context): List<Pair<String, String>> {
      val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
      val devices = audioManager?.getDevices(AudioManager.GET_DEVICES_OUTPUTS) ?: emptyArray()
      return outputChoices(context, devices.filter { isExternalDevice(it) })
    }

    private fun outputChoices(
      context: Context,
      externalDevices: List<AudioDeviceInfo>,
    ): List<Pair<String, String>> {
      val choices = mutableListOf<Pair<String, String>>()
      choices.add(
        AudioTarget.VALUE_DEFAULT to context.getString(R.string.value_audio_output_device_default)
      )
      choices.add(
        AudioTarget.VALUE_SPEAKER to context.getString(R.string.value_audio_output_device_speaker)
      )
      val seenNames = mutableSetOf<String>()
      for (dev in externalDevices) {
        val displayName = getDeviceDisplayName(dev, context)
        if (seenNames.add(displayName)) {
          choices.add(AudioTarget.deviceValue(dev.type, displayName) to displayName)
        }
      }
      return choices
    }

    /**
     * Dynamically populates entries and entry values for the audio output device [ListPreference].
     */
    @JvmStatic
    fun updatePreference(preference: ListPreference, context: Context) {
      val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
      val connectedDevices =
        audioManager?.getDevices(AudioManager.GET_DEVICES_OUTPUTS) ?: emptyArray()

      val externalDevices = connectedDevices.filter { isExternalDevice(it) }

      val choices = outputChoices(context, externalDevices)
      val entries = choices.map { it.second }
      val entryValues = choices.map { it.first }

      preference.entries = entries.toTypedArray<CharSequence>()
      preference.entryValues = entryValues.toTypedArray<CharSequence>()

      val currentValue = preference.value
      val currentTarget = AudioTarget.parse(currentValue)
      val summaryText = when (currentTarget) {
        is AudioTarget.SystemDefault ->
          context.getString(R.string.value_audio_output_device_default)
        is AudioTarget.PhoneSpeaker ->
          context.getString(R.string.value_audio_output_device_speaker)
        is AudioTarget.Wired ->
          context.getString(R.string.value_audio_output_device_wired_headphones)
        is AudioTarget.SpecificDevice -> {
          val matchIndex = entryValues.indexOfFirst {
            it == currentValue || it.endsWith(":${currentTarget.name}")
          }
          if (matchIndex >= 0) {
            entries[matchIndex]
          } else {
            "${currentTarget.name} (${context.getString(R.string.value_audio_output_device_disconnected)})"
          }
        }
        is AudioTarget.AnyExternal -> {
          if (externalDevices.isNotEmpty()) {
            getDeviceDisplayName(externalDevices.first(), context)
          } else {
            context.getString(R.string.value_audio_output_device_default)
          }
        }
      }
      preference.summary = summaryText
    }
  }
}
