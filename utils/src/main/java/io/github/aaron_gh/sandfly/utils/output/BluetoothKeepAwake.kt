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

package io.github.aaron_gh.sandfly.utils.output

import android.content.Context
import android.content.SharedPreferences
import android.media.AudioAttributes
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRouting
import android.media.AudioTrack
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.annotation.VisibleForTesting
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.monitor.OwnPlayback
import java.util.concurrent.Executor
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Audio output > Keep Bluetooth devices awake: while speech plays on a Bluetooth output, plays a
 * looping near-silent track for the chosen time after SandFly's last speech or sound, so that the
 * headphones keep their audio stream and don't cut off the start of the next speech as they wake.
 * The track uses the usage of speech ([FailoverTextToSpeech.speechUsage]), so it keeps the same
 * stream active, and plays digital silence or quiet white noise at the chosen level, for
 * headphones whose noise gate treats very quiet audio as silence.
 *
 * The track is a static buffer that loops, so no thread writes to it. It stops when the time
 * passes, when it moves off Bluetooth, during calls, while an app records from the microphone,
 * when the setting is turned off and when the service stops, and starts again with the next speech
 * or sound. With the setting off, nothing is registered and [noteAudio] returns at once.
 */
object BluetoothKeepAwake {
  private const val TAG = "BluetoothKeepAwake"

  /** The list: [OFF], [ALWAYS] or milliseconds after the last speech or sound. */
  const val PREF_DURATION = "pref_bluetooth_keep_awake"

  /** The noise level: [NOISE_SILENT] or a level in dBFS, such as "-70". */
  const val PREF_NOISE = "pref_bluetooth_keep_awake_noise"

  const val OFF = 0L
  const val ALWAYS = -1L
  const val NOISE_SILENT = "silent"

  /** The quietest and loudest noise levels accepted, in dBFS. */
  @VisibleForTesting const val MIN_NOISE_DB = -100
  @VisibleForTesting const val MAX_NOISE_DB = -40

  /** The track: mono 16-bit samples at this rate, looping one second. */
  private const val RATE = 48_000
  @VisibleForTesting const val LOOP_FRAMES = RATE
  private const val NOISE_SEED = 1029L

  /** After a track couldn't be made, how long to wait before trying again. */
  private const val RETRY_MS = 60_000L

  /** How long the worker thread is kept with nothing to do. */
  private const val THREAD_KEEP_ALIVE_MS = 5_000L

  private const val NEVER = Long.MIN_VALUE

  @Volatile private var session: Session? = null

  // The usage of the track playing now, or null while none plays.
  @Volatile private var playingUsage: Int? = null

  // How long tracks that have stopped played, since SandFly started, and when the one playing now
  // started, in elapsed realtime, or 0.
  @Volatile private var playedMs = 0L
  @Volatile private var playingSince = 0L

  private val mainHandler by lazy { Handler(Looper.getMainLooper()) }

  // Makes and releases the track off the main thread. Its thread ends when it has nothing to do.
  private val worker: Executor =
    ThreadPoolExecutor(1, 1, THREAD_KEEP_ALIVE_MS, TimeUnit.MILLISECONDS, LinkedBlockingQueue()) {
        Thread(it, TAG)
      }
      .apply { allowCoreThreadTimeOut(true) }

  /** Starts following the setting, for when the service starts. */
  @JvmStatic
  fun start(context: Context) {
    val started =
      synchronized(this) {
        session ?: Session(context.applicationContext).also { session = it }
      }
    started.reload()
  }

  /** Reads the settings again, after one changed. */
  @JvmStatic
  fun reload() {
    session?.reload()
  }

  /** Stops the track and stops following the setting, for when the service stops. */
  @JvmStatic
  fun shutdown() {
    val ending = synchronized(this) { session.also { session = null } } ?: return
    ending.stop()
  }

  /** SandFly started or finished speech, or played a sound. Returns at once with the setting off. */
  @JvmStatic
  fun noteAudio() {
    session?.noteAudio()
  }

  /** An app started or stopped recording from the microphone. */
  @JvmStatic
  fun microphoneChanged() {
    session?.queueUpdate()
  }

  /** The usage of the keep-awake track playing now, or null while none plays. */
  @JvmStatic fun playingUsage(): Int? = playingUsage

  /** How long the keep-awake track has played since SandFly started, in milliseconds. */
  @JvmStatic
  fun playedMs(): Long {
    val since = playingSince
    return playedMs + if (since == 0L) 0L else SystemClock.elapsedRealtime() - since
  }

  /**
   * [AudioManager.isMusicActive], leaving out the keep-awake track while it plays at the media
   * volume, so that it doesn't count as media playing.
   */
  @JvmStatic
  fun isMusicActive(audio: AudioManager): Boolean {
    if (!audio.isMusicActive) return false
    val usage = playingUsage ?: return true
    if (streamOfUsage(usage) != AudioManager.STREAM_MUSIC) return true
    return try {
      OwnPlayback.others(audio.activePlaybackConfigurations).any {
        it.audioAttributes.volumeControlStream == AudioManager.STREAM_MUSIC
      }
    } catch (e: RuntimeException) {
      true
    }
  }

  /** The volume stream of [usage], for the usages SandFly audio channel uses. */
  private fun streamOfUsage(usage: Int): Int =
    AudioAttributes.Builder().setUsage(usage).build().volumeControlStream

  /** The duration of the list value [value], [OFF] for none or one not known. */
  @JvmStatic
  fun durationOf(value: String?): Long {
    val parsed = value?.toLongOrNull() ?: return OFF
    return if (parsed == ALWAYS || parsed > 0) parsed else OFF
  }

  /** The noise level of the list value [value] in dBFS, or null for digital silence. */
  @VisibleForTesting
  @JvmStatic
  fun noiseLevelOf(value: String?): Int? =
    value?.toIntOrNull()?.takeIf { it in MIN_NOISE_DB..MAX_NOISE_DB }

  /**
   * Whether the track plays at elapsed realtime [now], with the setting at [durationMs] and the
   * last speech or sound at [lastAudioAt], or [NEVER].
   */
  @VisibleForTesting
  @JvmStatic
  fun withinDuration(durationMs: Long, lastAudioAt: Long, now: Long): Boolean =
    when {
      durationMs == ALWAYS -> true
      durationMs <= 0 || lastAudioAt == NEVER -> false
      else -> now - lastAudioAt < durationMs
    }

  /**
   * How long after [now] the track stops if no speech or sound comes, or null if it doesn't stop by
   * itself.
   */
  @VisibleForTesting
  @JvmStatic
  fun remainingMs(durationMs: Long, lastAudioAt: Long, now: Long): Long? =
    if (durationMs <= 0 || lastAudioAt == NEVER) null
    else maxOf(0L, lastAudioAt + durationMs - now)

  /** Whether the output of type [type] is Bluetooth. */
  @VisibleForTesting
  @JvmStatic
  fun isBluetooth(type: Int?): Boolean =
    when (type) {
      AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
      AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
      AudioDeviceInfo.TYPE_BLE_HEADSET,
      AudioDeviceInfo.TYPE_BLE_SPEAKER,
      AudioDeviceInfo.TYPE_BLE_BROADCAST,
      AudioDeviceInfo.TYPE_HEARING_AID -> true
      else -> false
    }

  /**
   * [frames] mono 16-bit samples of white noise at [levelDb] dBFS RMS, or digital silence for null.
   * The noise is uniform, whose RMS is its peak over the square root of 3.
   */
  @VisibleForTesting
  @JvmStatic
  fun noise(levelDb: Int?, frames: Int, random: Random = Random(NOISE_SEED)): ShortArray {
    val samples = ShortArray(frames)
    if (levelDb == null) return samples
    val peak = 10.0.pow(levelDb / 20.0) * sqrt(3.0) * Short.MAX_VALUE
    for (i in samples.indices) {
      val value = ((random.nextDouble() * 2 - 1) * peak).roundToInt()
      samples[i] = value.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
    }
    return samples
  }

  /** Follows the setting while the service runs. */
  private class Session(private val context: Context) {
    private val prefs: SharedPreferences = SharedPreferencesUtils.getSharedPreferences(context)
    private val audio: AudioManager? = context.getSystemService(AudioManager::class.java)
    @Volatile private var durationMs = OFF
    @Volatile private var noiseDb: Int? = null
    @Volatile private var lastAudioAt = NEVER
    @Volatile private var stopped = false
    // Whether a Bluetooth output is connected, while the callbacks are registered.
    @Volatile private var bluetoothConnected = false
    private val updateQueued = AtomicBoolean(false)

    // Used on the main thread: whether the output and mode callbacks are registered.
    private var watching = false
    private val devices =
      object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) =
          outputsChanged()

        override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) =
          outputsChanged()
      }
    private var modeListener: Any? = null

    // Used on the worker thread.
    private var track: AudioTrack? = null
    private var trackUsage = 0
    private var trackNoise: Int? = null
    private var failedAt = NEVER
    private val routing = AudioRouting.OnRoutingChangedListener { queueUpdate() }
    private val timeUp = Runnable { queueUpdate() }

    /** Reads the settings, and registers the callbacks only while the setting is on. */
    fun reload() {
      val duration = durationOf(prefs.getString(PREF_DURATION, null))
      val noise = noiseLevelOf(prefs.getString(PREF_NOISE, null))
      val changed = duration != durationMs || noise != noiseDb
      durationMs = duration
      noiseDb = noise
      mainHandler.post { watch(!stopped && durationMs != OFF) }
      // The audio channel may have changed, which the track follows.
      if (changed || durationMs != OFF) queueUpdate()
    }

    fun noteAudio() {
      if (durationMs == OFF || stopped) return
      lastAudioAt = SystemClock.elapsedRealtime()
      if (playingUsage == null && bluetoothConnected) queueUpdate()
    }

    /** Notes whether a Bluetooth output is connected, and checks the track. On the main thread. */
    private fun outputsChanged() {
      bluetoothConnected =
        try {
          audio?.getDevices(AudioManager.GET_DEVICES_OUTPUTS)?.any { isBluetooth(it.type) } == true
        } catch (e: RuntimeException) {
          true
        }
      queueUpdate()
    }

    fun stop() {
      stopped = true
      mainHandler.post { watch(false) }
      queueUpdate()
    }

    /** Checks on the worker thread whether the track plays, once however often it is asked. */
    fun queueUpdate() {
      if (updateQueued.compareAndSet(false, true)) {
        worker.execute {
          updateQueued.set(false)
          try {
            update()
          } catch (e: Throwable) {
            LogUtils.e(TAG, "Cannot update the keep-awake track: %s", e)
            release()
          }
        }
      }
    }

    /** Registers the callbacks that start and stop the track, or removes them. On the main thread. */
    private fun watch(wanted: Boolean) {
      val audio = audio ?: return
      if (wanted == watching) return
      watching = wanted
      try {
        if (wanted) {
          // Called once with the outputs connected now.
          audio.registerAudioDeviceCallback(devices, mainHandler)
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val listener = AudioManager.OnModeChangedListener { queueUpdate() }
            audio.addOnModeChangedListener({ mainHandler.post(it) }, listener)
            modeListener = listener
          }
        } else {
          mainHandler.removeCallbacks(timeUp)
          bluetoothConnected = false
          audio.unregisterAudioDeviceCallback(devices)
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (modeListener as? AudioManager.OnModeChangedListener)?.let {
              audio.removeOnModeChangedListener(it)
            }
            modeListener = null
          }
        }
      } catch (e: RuntimeException) {
        LogUtils.w(TAG, "Cannot follow the outputs: %s", e)
      }
    }

    /** Starts, keeps or stops the track. On the worker thread. */
    private fun update() {
      val now = SystemClock.elapsedRealtime()
      val usage = FailoverTextToSpeech.speechUsage(context)
      val wanted =
        !stopped &&
          bluetoothConnected &&
          withinDuration(durationMs, lastAudioAt, now) &&
          !LowLatencyAudio.isMicrophoneInUse() &&
          audio?.mode == AudioManager.MODE_NORMAL &&
          playsOnBluetooth(usage)
      if (!wanted) {
        mainHandler.removeCallbacks(timeUp)
        release()
        return
      }
      if (track != null && (trackUsage != usage || trackNoise != noiseDb)) release()
      if (track == null) {
        if (failedAt != NEVER && now - failedAt < RETRY_MS) return
        create(usage)
      }
      mainHandler.removeCallbacks(timeUp)
      remainingMs(durationMs, lastAudioAt, now)?.let { mainHandler.postDelayed(timeUp, it) }
    }

    /**
     * Whether audio of [usage] plays on a Bluetooth output: where the track plays, while it does,
     * otherwise where Android routes the usage, or before Android 13, whether a Bluetooth output
     * other than a call headset is connected.
     */
    private fun playsOnBluetooth(usage: Int): Boolean {
      track?.routedDevice?.let {
        return isBluetooth(it.type)
      }
      LowLatencyAudio.detourFor(usage)?.let {
        return isBluetooth(it.type)
      }
      val audio = audio ?: return false
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        audio.getAudioDevicesForAttributes(attributes(usage)).firstOrNull()?.let {
          return isBluetooth(it.type)
        }
      }
      return audio.getDevices(AudioManager.GET_DEVICES_OUTPUTS).any {
        isBluetooth(it.type) && it.type != AudioDeviceInfo.TYPE_BLUETOOTH_SCO
      }
    }

    private fun create(usage: Int) {
      val noise = noiseDb
      val samples = noise(noise, LOOP_FRAMES)
      var made: AudioTrack? = null
      try {
        val created =
          AudioTrack.Builder()
            .setAudioAttributes(attributes(usage))
            .setAudioFormat(
              AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(RATE)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()
            )
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(samples.size * 2)
            .build()
        made = created
        if (created.write(samples, 0, samples.size) != samples.size) {
          throw IllegalStateException("the track took only part of the buffer")
        }
        created.setLoopPoints(0, LOOP_FRAMES, -1)
        // The low-latency track can play away from where Android routes speech.
        LowLatencyAudio.detourFor(usage)?.let { created.preferredDevice = it }
        created.addOnRoutingChangedListener(routing, mainHandler)
        // Before it plays, so that what watches the audio of other apps leaves it out. The volume
        // stays at 1: a muted track doesn't count as playing.
        OwnPlayback.update(this, setOf(usage))
        playingUsage = usage
        created.play()
        track = created
        trackUsage = usage
        trackNoise = noise
        failedAt = NEVER
        playingSince = SystemClock.elapsedRealtime()
        LogUtils.d(TAG, "Track started, usage %d, noise %s dBFS", usage, noise ?: "none")
      } catch (e: Throwable) {
        LogUtils.e(TAG, "Cannot play the keep-awake track: %s", e)
        failedAt = SystemClock.elapsedRealtime()
        made?.let {
          it.removeOnRoutingChangedListener(routing)
          it.release()
        }
        playingUsage = null
        OwnPlayback.update(this, emptySet())
      }
    }

    /** Stops and releases the track. On the worker thread. */
    private fun release() {
      val playing = track ?: return
      track = null
      try {
        playing.removeOnRoutingChangedListener(routing)
        playing.stop()
      } catch (e: IllegalStateException) {
        // Stopped already.
      } finally {
        playing.release()
      }
      val since = playingSince
      if (since != 0L) playedMs += SystemClock.elapsedRealtime() - since
      playingSince = 0L
      playingUsage = null
      OwnPlayback.update(this, emptySet())
      LogUtils.d(TAG, "Track stopped")
    }

    private fun attributes(usage: Int): AudioAttributes =
      AudioAttributes.Builder()
        .setUsage(usage)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()
  }
}
