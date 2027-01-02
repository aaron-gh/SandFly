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
import android.content.pm.PackageManager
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
 * The track is media audio, which shares the Bluetooth output with speech, and plays digital
 * silence or quiet white noise at the chosen level, for headphones whose noise gate treats very
 * quiet audio as silence. It is registered with [OwnPlayback], so that what watches the audio of
 * other apps leaves it out, and [isMusicActive] leaves it out of whether media plays.
 *
 * The track is a static buffer that loops, so no thread writes to it. It stops when the time
 * passes, when it moves off Bluetooth, during calls, while an app records from the microphone,
 * when the setting is turned off and when the service stops, and starts again with the next speech
 * or sound.
 *
 * With Audio output > Low-latency audio off, the same object plays a silent tail after each speech
 * and sound instead, for as long as the low-latency track plays silence after them
 * ([LowLatencyAudio.idleMsNow]), so that the audio HAL doesn't put the output in standby between
 * swipes and cut the start or end of the next sound. The tail is accessibility audio, as sounds and
 * speech are, on no chosen output, so it plays where they do. It isn't played on watches, whose
 * settings have no switch for Low-latency audio, while speech uses another volume than the
 * accessibility volume, or while Audio output routes SandFly's audio, whose own track keeps the
 * output awake. It stops during calls and while an app records from the microphone. After the tail,
 * the track pauses, and is released [TAIL_RELEASE_MS] after the last speech or sound. Only one
 * track is made at a time: while the Bluetooth track plays, no tail is needed.
 *
 * With neither on, nothing is registered and [noteAudio] returns at once.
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

  /** The silent tail loops a tenth of a second. */
  private const val TAIL_FRAMES = RATE / 10

  /** How long after the last speech or sound the paused tail track is released. */
  @VisibleForTesting const val TAIL_RELEASE_MS = 10_000L
  private const val NOISE_SEED = 1029L

  /** After a track couldn't be made, how long to wait before trying again. */
  private const val RETRY_MS = 60_000L

  /** How long the worker thread is kept with nothing to do. */
  private const val THREAD_KEEP_ALIVE_MS = 5_000L

  private const val NEVER = Long.MIN_VALUE

  @Volatile private var session: Session? = null

  // Whether the track plays now.
  @Volatile private var playing = false

  // How long tracks that have stopped played, since SandFly started, and when the one playing now
  // started, in elapsed realtime, or 0.
  @Volatile private var playedMs = 0L
  @Volatile private var playingSince = 0L

  private val mainHandler by lazy { Handler(Looper.getMainLooper()) }

  /**
   * Media audio, which shares the Bluetooth output with speech. Its content type sets it apart from
   * the music of other apps in [OwnPlayback].
   */
  private val ATTRIBUTES: AudioAttributes by lazy {
    AudioAttributes.Builder()
      .setUsage(AudioAttributes.USAGE_MEDIA)
      .setContentType(AudioAttributes.CONTENT_TYPE_UNKNOWN)
      .build()
  }

  /** The silent tail: accessibility audio, as SandFly's sounds and speech. */
  private val TAIL_ATTRIBUTES: AudioAttributes by lazy {
    AudioAttributes.Builder()
      .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
      .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
      .build()
  }

  /** Which track plays, or is wanted. */
  enum class Track {
    NONE,
    /** Keep Bluetooth devices awake: media audio, looping silence or quiet noise. */
    BLUETOOTH,
    /** The tail after speech and sounds with Low-latency audio off: silent accessibility audio. */
    TAIL,
  }

  // How long silent tails have played since SandFly started, and when the one playing now started,
  // in elapsed realtime, or 0.
  @Volatile private var tailPlayedMs = 0L
  @Volatile private var tailPlayingSince = 0L

  // Makes and releases the track off the main thread. Its thread ends when it has nothing to do.
  private val worker: Executor =
    ThreadPoolExecutor(1, 1, THREAD_KEEP_ALIVE_MS, TimeUnit.MILLISECONDS, LinkedBlockingQueue()) {
        Thread(it, TAG)
      }
      .apply { allowCoreThreadTimeOut(true) }

  /** Starts following the settings, for when the service starts. */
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

  /**
   * SandFly started or finished speech, or played a sound. Returns at once with neither track in
   * use.
   */
  @JvmStatic
  fun noteAudio() {
    session?.noteAudio()
  }

  /** An app started or stopped recording from the microphone. */
  @JvmStatic
  fun microphoneChanged() {
    session?.queueUpdate()
  }

  /** Whether the Bluetooth keep-awake track plays now. The silent tail doesn't count. */
  @JvmStatic fun isPlaying(): Boolean = playing

  /** How long the keep-awake track has played since SandFly started, in milliseconds. */
  @JvmStatic
  fun playedMs(): Long {
    val since = playingSince
    return playedMs + if (since == 0L) 0L else SystemClock.elapsedRealtime() - since
  }

  /** How long the silent tail has played since SandFly started, in milliseconds. */
  @JvmStatic
  fun tailPlayedMs(): Long {
    val since = tailPlayingSince
    return tailPlayedMs + if (since == 0L) 0L else SystemClock.elapsedRealtime() - since
  }

  /**
   * Whether the silent tail plays at all: with Low-latency audio off ([lowLatency]), not on a
   * watch, with speech at the accessibility volume ([speechUsage]), and while Audio output doesn't
   * route SandFly's audio ([routeForced]).
   */
  @VisibleForTesting
  @JvmStatic
  fun tailAllowed(lowLatency: Boolean, watch: Boolean, speechUsage: Int, routeForced: Boolean): Boolean =
    !lowLatency &&
      !watch &&
      speechUsage == AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY &&
      !routeForced

  /**
   * The track wanted: none while [blocked], by a call, a recording or the service stopping, the
   * Bluetooth track while it is wanted ([bluetooth]), otherwise the tail while it is ([tail]).
   */
  @VisibleForTesting
  @JvmStatic
  fun trackFor(blocked: Boolean, bluetooth: Boolean, tail: Boolean): Track =
    when {
      blocked -> Track.NONE
      bluetooth -> Track.BLUETOOTH
      tail -> Track.TAIL
      else -> Track.NONE
    }

  /**
   * Whether a paused tail track is kept at elapsed realtime [now], with the last speech or sound at
   * [lastAudioAt]: until [TAIL_RELEASE_MS] after it, and not while [blocked].
   */
  @VisibleForTesting
  @JvmStatic
  fun keepsPausedTail(blocked: Boolean, lastAudioAt: Long, now: Long): Boolean =
    !blocked && withinDuration(TAIL_RELEASE_MS, lastAudioAt, now)

  /**
   * [AudioManager.isMusicActive], leaving out the keep-awake track while it plays and for
   * [OwnPlayback.END_MS] after, so that it doesn't count as media playing.
   */
  @JvmStatic
  fun isMusicActive(audio: AudioManager): Boolean {
    if (!audio.isMusicActive) return false
    if (!OwnPlayback.hasPlayers()) return true
    return try {
      OwnPlayback.withoutPlayers(audio.activePlaybackConfigurations).any {
        it.audioAttributes.volumeControlStream == AudioManager.STREAM_MUSIC
      }
    } catch (e: RuntimeException) {
      true
    }
  }

  /** Whether the keep-awake track is the only media playing now. */
  @JvmStatic
  fun isOnlyMusic(audio: AudioManager): Boolean = playing && !isMusicActive(audio)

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

  /** Follows the settings while the service runs. */
  private class Session(private val context: Context) {
    private val prefs: SharedPreferences = SharedPreferencesUtils.getSharedPreferences(context)
    private val audio: AudioManager? = context.getSystemService(AudioManager::class.java)
    private val isWatch = context.packageManager.hasSystemFeature(PackageManager.FEATURE_WATCH)
    @Volatile private var durationMs = OFF
    @Volatile private var noiseDb: Int? = null
    // Whether the silent tail plays after speech and sounds, see [tailAllowed].
    @Volatile private var tail = false
    @Volatile private var lastAudioAt = NEVER
    @Volatile private var stopped = false
    // Whether a Bluetooth output is connected, while the callbacks are registered.
    @Volatile private var bluetoothConnected = false
    // Whether a track, either one, plays now.
    @Volatile private var trackPlaying = false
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
    private var trackKind = Track.NONE
    private var trackNoise: Int? = null
    private var failedAt = NEVER
    private val routing = AudioRouting.OnRoutingChangedListener { queueUpdate() }
    private val timeUp = Runnable { queueUpdate() }

    /** Reads the settings, and registers the callbacks only while a track can play. */
    fun reload() {
      val duration = durationOf(prefs.getString(PREF_DURATION, null))
      val noise = noiseLevelOf(prefs.getString(PREF_NOISE, null))
      val tailOn =
        tailAllowed(
          lowLatency =
            prefs.getBoolean(
              FailoverTextToSpeech.PREF_LOW_LATENCY_AUDIO_KEY,
              FailoverTextToSpeech.lowLatencyAudioDefault(context),
            ),
          watch = isWatch,
          speechUsage = FailoverTextToSpeech.speechUsage(context),
          routeForced = prefs.getBoolean(FailoverTextToSpeech.PREF_ROUTE_FORCED_KEY, false),
        )
      val changed = duration != durationMs || noise != noiseDb || tailOn != tail
      durationMs = duration
      noiseDb = noise
      tail = tailOn
      mainHandler.post { watch(!stopped && (durationMs != OFF || tail)) }
      if (changed) queueUpdate()
    }

    fun noteAudio() {
      if (stopped || (durationMs == OFF && !tail)) return
      lastAudioAt = SystemClock.elapsedRealtime()
      // While a track plays, its timer finds the new time when it runs out.
      if (!trackPlaying && (tail || bluetoothConnected)) queueUpdate()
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

    /** Starts, keeps, pauses or stops the track. On the worker thread. */
    private fun update() {
      val now = SystemClock.elapsedRealtime()
      val last = lastAudioAt
      val blocked =
        stopped || LowLatencyAudio.isMicrophoneInUse() || audio?.mode != AudioManager.MODE_NORMAL
      val bluetooth =
        !blocked &&
          bluetoothConnected &&
          withinDuration(durationMs, last, now) &&
          playsOnBluetooth()
      val tailMs = LowLatencyAudio.idleMsNow().toLong()
      val wanted = trackFor(blocked, bluetooth, tail && withinDuration(tailMs, last, now))
      mainHandler.removeCallbacks(timeUp)
      if (wanted == Track.NONE) {
        if (trackKind == Track.TAIL && tail && keepsPausedTail(blocked, last, now)) {
          // Kept for the next speech or sound, as making a track takes longer than playing one.
          pauseTail()
          remainingMs(TAIL_RELEASE_MS, last, now)?.let { mainHandler.postDelayed(timeUp, it) }
        } else {
          release()
        }
        // Speech or a sound that came meanwhile saw the track playing and didn't ask again.
        if (!blocked && lastAudioAt != last) queueUpdate()
        return
      }
      if (track != null &&
          (trackKind != wanted || (wanted == Track.BLUETOOTH && trackNoise != noiseDb))) {
        release()
      }
      if (track == null) {
        if (failedAt != NEVER && now - failedAt < RETRY_MS) return
        create(wanted)
        if (track == null) return
      } else if (!trackPlaying) {
        resumeTail()
        if (track == null) return
      }
      val keepMs = if (wanted == Track.BLUETOOTH) durationMs else tailMs
      remainingMs(keepMs, last, now)?.let { mainHandler.postDelayed(timeUp, it) }
    }

    /**
     * Whether media plays on a Bluetooth output: where the Bluetooth track plays, while it does,
     * otherwise where Android routes media, or before Android 13, whether a Bluetooth output other
     * than a call headset is connected.
     */
    private fun playsOnBluetooth(): Boolean {
      if (trackKind == Track.BLUETOOTH) {
        track?.routedDevice?.let {
          return isBluetooth(it.type)
        }
      }
      val audio = audio ?: return false
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        audio.getAudioDevicesForAttributes(ATTRIBUTES).firstOrNull()?.let {
          return isBluetooth(it.type)
        }
      }
      return audio.getDevices(AudioManager.GET_DEVICES_OUTPUTS).any {
        isBluetooth(it.type) && it.type != AudioDeviceInfo.TYPE_BLUETOOTH_SCO
      }
    }

    private fun create(kind: Track) {
      val bluetooth = kind == Track.BLUETOOTH
      val noise = if (bluetooth) noiseDb else null
      val attributes = if (bluetooth) ATTRIBUTES else TAIL_ATTRIBUTES
      val samples = noise(noise, if (bluetooth) LOOP_FRAMES else TAIL_FRAMES)
      var made: AudioTrack? = null
      try {
        val created =
          AudioTrack.Builder()
            .setAudioAttributes(attributes)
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
        created.setLoopPoints(0, samples.size, -1)
        if (bluetooth) created.addOnRoutingChangedListener(routing, mainHandler)
        // Before it plays, so that what watches the audio of other apps leaves it out. The volume
        // stays at 1: a muted track doesn't count as playing.
        OwnPlayback.setPlayer(this, attributes.usage, attributes.contentType)
        if (bluetooth) playing = true
        created.play()
        track = created
        trackKind = kind
        trackNoise = noise
        trackPlaying = true
        failedAt = NEVER
        if (bluetooth) {
          playingSince = SystemClock.elapsedRealtime()
          LogUtils.d(TAG, "Track started, noise %s dBFS", noise ?: "none")
        } else {
          tailPlayingSince = SystemClock.elapsedRealtime()
          LogUtils.d(TAG, "Silent tail track started")
        }
      } catch (e: Throwable) {
        LogUtils.e(TAG, "Cannot play the keep-awake track: %s", e)
        failedAt = SystemClock.elapsedRealtime()
        made?.let {
          if (bluetooth) it.removeOnRoutingChangedListener(routing)
          it.release()
        }
        if (bluetooth) playing = false
        trackPlaying = false
        OwnPlayback.removePlayer(this)
      }
    }

    /** Pauses the tail track, which stays made. On the worker thread. */
    private fun pauseTail() {
      val current = track ?: return
      if (!trackPlaying) return
      try {
        current.pause()
      } catch (e: IllegalStateException) {
        release()
        return
      }
      trackPlaying = false
      val since = tailPlayingSince
      if (since != 0L) tailPlayedMs += SystemClock.elapsedRealtime() - since
      tailPlayingSince = 0L
    }

    /** Plays the paused tail track again, or releases it if it can't. On the worker thread. */
    private fun resumeTail() {
      val current = track ?: return
      try {
        current.play()
      } catch (e: IllegalStateException) {
        LogUtils.e(TAG, "Cannot play the silent tail again: %s", e)
        release()
        return
      }
      trackPlaying = true
      tailPlayingSince = SystemClock.elapsedRealtime()
    }

    /** Stops and releases the track. On the worker thread. */
    private fun release() {
      val current = track ?: return
      val kind = trackKind
      track = null
      trackKind = Track.NONE
      try {
        if (kind == Track.BLUETOOTH) current.removeOnRoutingChangedListener(routing)
        current.stop()
      } catch (e: IllegalStateException) {
        // Stopped already.
      } finally {
        current.release()
      }
      val now = SystemClock.elapsedRealtime()
      if (kind == Track.BLUETOOTH) {
        val since = playingSince
        if (since != 0L) playedMs += now - since
        playingSince = 0L
        playing = false
      } else {
        val since = tailPlayingSince
        if (since != 0L) tailPlayedMs += now - since
        tailPlayingSince = 0L
      }
      trackPlaying = false
      OwnPlayback.removePlayer(this)
      LogUtils.d(TAG, if (kind == Track.BLUETOOTH) "Track stopped" else "Silent tail track released")
    }
  }
}
