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

package io.github.aaron_gh.sandfly.utils.output

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.os.SystemClock
import androidx.annotation.VisibleForTesting
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.nio.ByteBuffer
import java.util.ArrayDeque
import java.util.concurrent.Executor
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.ScheduledThreadPoolExecutor
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.abs

/**
 * Plays Backtalk's sounds and speech on one low-latency audio track at the device's own sample
 * rate, so that Android can give it its fast path, which reaches the speaker tens of milliseconds
 * sooner than ordinary tracks. Short sounds are mixed together, and speech streams play one after
 * another, as they arrive from the engine.
 *
 * The track keeps running while there is something to play and for a moment after, so that the
 * next sound starts at once, then pauses. Its thread ends then, and nothing runs until the next
 * sound or speech. While an app records from the microphone, the track pauses as soon as what it
 * played has been heard: some apps, such as Gemini, don't take the user's voice while accessibility
 * audio plays, even silence. Speech and sounds that start while an app records play the usual
 * way instead, for the same reason.
 */
class LowLatencyAudio private constructor(context: Context, private val attributes: AudioAttributes) {
  /** Output frames per second. */
  val sampleRate: Int

  private val burstFrames: Int
  private val audioManager = context.getSystemService(AudioManager::class.java)
  private val prefs = SharedPreferencesUtils.getSharedPreferences(context)
  private val mainHandler = Handler(Looper.getMainLooper())
  @Suppress("PLATFORM_CLASS_MAPPED_TO_KOTLIN") private val lock = java.lang.Object()
  private val clips = ArrayList<PlayingClip>()
  private val streams = ArrayDeque<SpeechStream>()
  // Listener callbacks run here, in order, so that they never hold up the audio thread. Its thread
  // ends when there is nothing to report.
  private val callbacks = singleThreadExecutor("LowLatencyAudio callbacks")
  @Volatile private var track: AudioTrack?
  // Set when no track can be made, or the track stops taking audio and cannot be remade. Then audio
  // plays the usual way.
  @Volatile private var broken = false
  // Set by shutdown. Nothing plays again, and the track is released.
  @Volatile private var released = false
  // When the track last took audio, to find a track that has stopped.
  @Volatile private var lastWrite = 0L
  // Set by the watchdog when the track has taken no audio for WRITE_STUCK_MS.
  @Volatile private var remakeTrack = false
  // Set when a paused track without the fast path starts, until its first write completes. An
  // output such as Bluetooth can take a second or more to wake from standby, which is not a stuck
  // track, so the watchdog gives it WAKE_STUCK_MS longer.
  @Volatile private var waking = false
  // Whether the track has the fast path, and its underrun count when its buffer was last sized.
  @Volatile private var fastPath = false
  @Volatile private var underruns = 0
  // The fast path's buffer size, once it has had to grow, kept for new tracks and outputs until a
  // call ends.
  @Volatile private var fastFrames = 0
  // Set when the track starts, until its first write completes. Running short before that is only
  // the track starting, not a buffer too small.
  @Volatile private var starting = false
  // When the track last started playing, for the log.
  @Volatile private var trackStartedAt = 0L
  // Writes left before running short counts again after the buffer grew: the underruns of the same
  // starvation can be counted after it grew, and would grow it again.
  private var settleWrites = 0
  // The watchdog's checks, scheduled only while the audio thread runs.
  private var watchdog: ScheduledFuture<*>? = null
  private var thread: Thread? = null
  private var idleFrames = 0
  // Whether the track has audio queued since it last paused. Without the fast path, it pauses as
  // soon as its audio has been heard, after silentFrames of silence.
  private var primed = false
  private var silentFrames = 0
  // While held, speech streams keep what they have and keep receiving audio, but do not play.
  private var held = false
  // Whether this hold has filled up already, so it is reported once.
  private var holdFull = false
  // The media output the track is sent to while Android puts accessibility audio on the earpiece
  // outside a call, or null to play where Android routes it.
  @Volatile private var detour: AudioDeviceInfo? = null
  // Whether the detour is kept because the track itself went to the earpiece, while Android reports
  // another output for accessibility audio. It is kept until a call starts or the media output goes.
  private var stickyDetour = false
  // When the track was last sent to the media output again after it went to the earpiece.
  private var lastResend = 0L
  // The output types a track of this player had the fast path on, and the type the track plays on
  // now. A track that Android restores after its output was reset, such as when a call starts,
  // can come back without the fast path and keeps it lost. Guarded by [lock].
  private val fastOutputs = HashSet<Int>()
  private var routedType: Int? = null
  // Tracks made to get the fast path back since a track last had it, and when the last was made.
  private var regainAttempts = 0
  private var lastRegainAt = 0L
  // Tracks made to leave the outputs a ringtone or alarm shared with accessibility audio, since a
  // track last played on one output, and when the last was made. Guarded by [lock].
  private var sharedOutputAttempts = 0
  private var lastSharedOutputAt = 0L

  init {
    sampleRate =
      audioManager?.getProperty(AudioManager.PROPERTY_OUTPUT_SAMPLE_RATE)?.toIntOrNull()
        ?: DEFAULT_RATE
    burstFrames =
      audioManager?.getProperty(AudioManager.PROPERTY_OUTPUT_FRAMES_PER_BUFFER)?.toIntOrNull()
        ?: DEFAULT_BURST
    track = createTrack()
  }

  /**
   * A short sound, as frames of [channels] channels, 1 or 2, at [rate]. A mono sound is kept mono,
   * which takes half the memory, and plays on both sides.
   */
  class Clip
  internal constructor(
    internal val frames: FloatArray,
    internal val rate: Int,
    internal val channels: Int = 2,
  ) {
    /** How many samples the clip holds. */
    val size: Int
      get() = frames.size

    /** Its length, channels, and the silence before its sound starts, for the log. */
    fun describe(): String {
      val total = frames.size / channels
      val firstSound =
        (0 until total).firstOrNull { frame ->
          (0 until channels).any { abs(frames[frame * channels + it]) > AUDIBLE }
        } ?: total
      return "${total * 1000L / rate} ms, $channels channels, " +
        "${firstSound * 1000L / rate} ms before its sound"
    }

    private companion object {
      // About -54 dB.
      const val AUDIBLE = 0.002f
    }
  }

  private class PlayingClip(val clip: Clip, val left: Float, val right: Float, val step: Double) {
    var position = 0.0
  }

  /** Converts decoded audio to a clip for this output. */
  fun prepare(decoded: AudioDecoder.Decoded): Clip {
    val resampled =
      SincResampler(decoded.sampleRate, sampleRate, decoded.channels).let {
        val out = it.process(decoded.samples)
        out + it.flush()
      }
    return if (decoded.channels == 1) {
      Clip(resampled, sampleRate, channels = 1)
    } else {
      Clip(toStereo(resampled, decoded.channels), sampleRate)
    }
  }

  /** Plays [clip] at [left] and [right] volumes from 0 to 1, and [rate], 1 for its own speed. */
  fun play(clip: Clip, left: Float, right: Float, rate: Float) {
    // A clip made for a player at another rate, before this one replaced it, still plays in tune.
    // A NaN rate would never reach the clip's end, and a NaN volume would fill every burst.
    val speed = if (rate.isFinite()) rate.toDouble().coerceIn(0.25, 4.0) else 1.0
    val step = speed * clip.rate / sampleRate
    synchronized(lock) {
      if (released || broken) return
      clips += PlayingClip(clip, finiteVolume(left), finiteVolume(right), step)
      wake()
    }
  }

  /** Called on a callback thread as a speech stream plays. */
  interface StreamListener {
    /** The stream's first sound reached the output. */
    fun onStarted(id: String)

    /** Speech reached the word range [start] to [end] of the text. */
    fun onRange(id: String, start: Int, end: Int)

    /** The stream played to its end, or was stopped before it, if not [completed]. */
    fun onFinished(id: String, completed: Boolean)

    /** The engine finished without giving any audio, so the stream played nothing. */
    fun onNoAudio(id: String)

    /**
     * The stream waited at the front of the queue for [STALL_MS] without the engine giving it any
     * audio or finishing, so it was dropped, to let the speech after it play.
     */
    fun onStalled(id: String)

    /**
     * The player stopped working, such as when its track could not be made again, so the stream
     * was dropped to play the usual way. Unlike [onStalled], the engine is not at fault.
     */
    fun onPlayerFailed(id: String)

    /**
     * The engine's audio has been digital silence for [SILENT_MS], as if it applied the zero volume
     * Backtalk gives it itself, so the stream plays nothing.
     */
    fun onSilent(id: String)

    /**
     * The engine took [ENGINE_PLAYED_MS] or longer to make speech with letters or digits, and gave
     * no sound for it: it played the speech itself, as an engine that passes speech on to other
     * engines does. The speech was heard, so the stream played nothing.
     */
    fun onPlayedByEngine(id: String)

    /**
     * Held speech reached [MAX_HELD_MS] of audio, so the stream takes no more of it. The held
     * speech should be dropped and said again the usual way when it resumes.
     */
    fun onHoldFull(id: String)

    /**
     * The engine has not finished making the stream it is working on and has given it nothing for
     * [ENGINE_QUIET_MS]. A battery saver, such as Samsung's Freecess, may have frozen the engine's
     * process, since the engine plays no audible audio itself. A call to the engine unfreezes it.
     * Reported again every [ENGINE_QUIET_MS] while the engine gives nothing.
     */
    fun onEngineQuiet(id: String)
  }

  /**
   * Speech from an engine, played after the streams opened before it. Audio is written to it as
   * the engine makes it.
   */
  inner class SpeechStream internal constructor(
    val id: String,
    private val volume: Float,
    private val pan: Float,
    private val equalizer: SpeechEqualizer.Values?,
    private val expectsSound: Boolean,
    private val listener: StreamListener,
    private val speed: Float,
    private val pitch: Float,
  ) {
    private var resampler: SincResampler? = null
    // Changes the speed and pitch of the engine's audio when either isn't 1.
    private var sonic: Sonic? = null
    private var filter: SpeechEqualizer.Filter? = null
    private var inChannels = 1
    private var inRate = 0
    private var inFrames = 0L
    private var heardSound = false
    private var reportedSilent = false
    private var inEncoding = AudioFormat.ENCODING_PCM_16BIT
    private val pending = ArrayDeque<FloatArray>()
    private var headOffset = 0
    private var framesWritten = 0L
    private var framesPlayed = 0L
    private var started = false
    private var ranDry = false
    private var ended = false
    private var finished = false
    // When the engine last gave this stream anything, or it reached the front of the queue.
    private var lastActivity = SystemClock.uptimeMillis()
    // When this stream reached the front of the queue, or 0 before.
    private var headSince = 0L
    // When the stream was opened, and when the engine's first audio for it came, or 0 before, for
    // the log.
    private val openedAt = SystemClock.uptimeMillis()
    private var firstAudioAt = 0L
    // Word ranges by the output frame they start at.
    private val ranges = ArrayDeque<LongArray>()
    // When the engine started this speech, and when it finished making it, or 0 before.
    private var engineStartedAt = 0L
    private var endedAt = 0L
    // Whether the stream was dropped for getting no sound after the engine started it, and whether
    // the engine gave sound for it after that.
    private var stalledWithoutSound = false
    private var lateSound = false
    // When onEngineQuiet was last reported, or 0 before.
    private var reportedQuietAt = 0L
    // Whether the engine is made to wait for playback. See pace().
    private var paced = false

    /** The engine started making this speech. */
    fun engineStarted() {
      synchronized(lock) {
        if (engineStartedAt == 0L) engineStartedAt = SystemClock.uptimeMillis()
      }
    }

    /**
     * Whether the stream was dropped for getting no audio in time after the engine had started it.
     * The engine may be playing it itself; see [StreamListener.onPlayedByEngine].
     */
    fun wasStalledWithoutSound(): Boolean = synchronized(lock) { stalledWithoutSound }

    /**
     * Reports [StreamListener.onEngineQuiet] if the engine, still making this stream, has given it
     * nothing for [ENGINE_QUIET_MS] at [now], or since this was last reported. Called with [lock]
     * held.
     */
    internal fun reportIfEngineQuiet(now: Long) {
      if (ended || finished) return
      // A paced engine waits while there is audio to play.
      if (paced && framesWritten > framesPlayed) return
      val quiet = now - lastActivity
      if (quiet < ENGINE_QUIET_MS || now - reportedQuietAt < ENGINE_QUIET_MS) return
      reportedQuietAt = now
      LogUtils.d(TAG, "Speech %s got no audio for %d ms, calling the engine", id, quiet)
      callbacks.execute { listener.onEngineQuiet(id) }
    }

    /**
     * Marks the engine as made to wait for this stream's playback, so that it gives nothing while
     * the stream has audio to play.
     */
    fun pace() {
      synchronized(lock) { paced = true }
    }

    /** How much of this stream's audio is waiting to be played, in milliseconds. */
    fun queuedMs(): Long = synchronized(lock) { (framesWritten - framesPlayed) * 1000 / sampleRate }

    /** Whether the engine has given sound for this stream. */
    fun hasSound(): Boolean = synchronized(lock) { heardSound }

    /** Whether the engine gave sound for this stream after it was dropped as stalled. */
    fun hadLateSound(): Boolean = synchronized(lock) { lateSound }

    /** The engine's format, from the start of synthesis. */
    fun begin(rate: Int, encoding: Int, channels: Int) {
      val supported =
        AudioDecoder.isSupportedEncoding(encoding) &&
          SpatialSoundPlayer.isSupportedFormat(rate, channels)
      // Its filter takes a while to work out, so not while the audio thread waits for the lock.
      val built = if (supported) SincResampler(rate, sampleRate, channels) else null
      // Filtered after resampling, so that every engine's speech is filtered at the same rate.
      val builtFilter =
        if (built != null && equalizer != null) {
          SpeechEqualizer.Filter(equalizer.gains(), sampleRate, channels, equalizer.effects())
        } else {
          null
        }
      synchronized(lock) {
        lastActivity = SystemClock.uptimeMillis()
        if (engineStartedAt == 0L) engineStartedAt = lastActivity
        if (built == null) {
          // An engine can claim any format. One Backtalk cannot play is said the usual way.
          LogUtils.w(TAG, "Speech %s has unsupported format %d Hz %d ch %d", id, rate, channels, encoding)
          if (streams.remove(this)) abandon(playerFailed = false)
          return
        }
        inChannels = channels
        inRate = rate
        inEncoding = encoding
        resampler = built
        filter = builtFilter
        sonic =
          if (speed != 1f || pitch != 1f) {
            Sonic(rate, channels).also {
              it.speed = speed
              it.pitch = pitch
            }
          } else {
            null
          }
      }
    }

    /** [floats] at [speed] and [pitch]. Called with [lock] held. */
    private fun changed(floats: FloatArray): FloatArray {
      val sonic = sonic ?: return floats
      sonic.writeFloatToStream(floats, floats.size / inChannels)
      return availableFromSonic(sonic)
    }

    /** The rest of the audio held by [sonic]. Called with [lock] held. */
    private fun flushedFromSonic(): FloatArray {
      val sonic = sonic ?: return FloatArray(0)
      sonic.flushStream()
      return availableFromSonic(sonic)
    }

    private fun availableFromSonic(sonic: Sonic): FloatArray {
      val frames = sonic.samplesAvailable()
      if (frames == 0) return FloatArray(0)
      val out = FloatArray(frames * inChannels)
      sonic.readFloatFromStream(out, frames)
      return out
    }

    /** A piece of the engine's audio. */
    fun write(audio: ByteArray) {
      if (resampler == null) return
      if (finished && (!wasStalledWithoutSound() || hadLateSound())) return
      val samples = AudioDecoder.FloatList()
      AudioDecoder.toFloats(ByteBuffer.wrap(audio), inEncoding, samples)
      val floats = samples.toArray()
      synchronized(lock) {
        if (finished) {
          if (stalledWithoutSound && floats.any { it != 0f }) lateSound = true
          return
        }
        lastActivity = SystemClock.uptimeMillis()
        val resampler = resampler ?: return
        if (finished) return
        if (held && heldFrames() >= sampleRate * MAX_HELD_MS / 1000) {
          // A long pause would otherwise keep all the speech the engine goes on making.
          if (!holdFull) {
            holdFull = true
            LogUtils.w(TAG, "Held speech %s is full", id)
            callbacks.execute { listener.onHoldFull(id) }
          }
          return
        }
        if (framesWritten - framesPlayed >= sampleRate * MAX_QUEUED_MS / 1000) {
          // The engine makes speech as fast as it plays, so this much waiting means the track or
          // the engine is not behaving. Say it the usual way rather than keep it all.
          LogUtils.e(TAG, "Speech %s has too much audio waiting", id)
          if (streams.remove(this)) abandon(playerFailed = false)
          return
        }
        if (firstAudioAt == 0L) firstAudioAt = SystemClock.uptimeMillis()
        inFrames += floats.size / inChannels
        if (!heardSound && floats.any { it != 0f }) heardSound = true
        if (!heardSound && inRate > 0 && inFrames * 1000 / inRate >= SILENT_MS) reportSilent()
        add(toStereo(filtered(resampler.process(changed(floats))), inChannels))
      }
    }

    /**
     * The engine reached a word range, at [frame] of its audio, or at the end of the audio written
     * so far if [frame] is unknown.
     */
    fun range(start: Int, end: Int, frame: Int) {
      synchronized(lock) {
        if (finished) return
        // The engine's frame, before the speed change.
        val at =
          if (frame > 0 && inRate > 0) {
            (frame.toLong() * sampleRate / inRate / speed.toDouble()).toLong()
          } else {
            framesWritten
          }
        ranges += longArrayOf(at, start.toLong(), end.toLong())
      }
    }

    private fun reportSilent() {
      if (reportedSilent) return
      reportedSilent = true
      callbacks.execute { listener.onSilent(id) }
    }

    /** The engine finished making the audio. */
    fun end() {
      synchronized(lock) {
        if (finished) return
        // A short utterance that is all silence, such as a pause or punctuation, says nothing
        // about whether the engine silenced its audio. Only SILENT_MS of silence does.
        resampler?.let {
          val rest = flushedFromSonic()
          add(toStereo(filtered(it.process(rest) + it.flush()), inChannels))
        }
        ended = true
        endedAt = SystemClock.uptimeMillis()
        wake()
      }
    }

    private fun filtered(frames: FloatArray): FloatArray = filter?.process(frames) ?: frames

    private fun add(frames: FloatArray) {
      if (frames.isEmpty()) return
      pending += frames
      framesWritten += frames.size / 2
      wake()
    }

    /**
     * Whether this stream has finished, been stopped or been dropped, and has reported it. The
     * engine's callbacks for it after that are to be ignored.
     */
    val isFinished: Boolean
      get() = synchronized(lock) { finished }

    /** Frames written and not yet played. */
    internal fun pendingFrames(): Long = framesWritten - framesPlayed

    /** Whether the engine finished making the audio. */
    internal val isEnded: Boolean
      get() = ended

    /** How long since the engine last gave this stream anything, at [now]. */
    internal fun quietFor(now: Long): Long = now - lastActivity

    /** Mixes this stream's next frames into [out], and returns whether it has more to play. */
    internal fun mixInto(out: FloatArray, frames: Int): Boolean {
      var written = 0
      while (written < frames && pending.isNotEmpty()) {
        val head = pending.peekFirst()!!
        val available = head.size / 2 - headOffset
        val count = minOf(available, frames - written)
        val left = volume * minOf(1f, 1 - pan)
        val right = volume * minOf(1f, 1 + pan)
        for (i in 0 until count) {
          out[(written + i) * 2] += head[(headOffset + i) * 2] * left
          out[(written + i) * 2 + 1] += head[(headOffset + i) * 2 + 1] * right
        }
        written += count
        headOffset += count
        if (headOffset * 2 >= head.size) {
          pending.removeFirst()
          headOffset = 0
        }
      }
      if (started && !ended && written < frames && !ranDry) {
        // The engine has not kept up, so the speech has a gap.
        ranDry = true
        LogUtils.d(TAG, "Speech %s ran dry after %d frames", id, framesPlayed + written)
      }
      if (written > 0 && !started) {
        started = true
        val now = SystemClock.uptimeMillis()
        val firstAudio = firstAudioAt
        val trackStart = trackStartedAt
        callbacks.execute {
          LogUtils.d(
            TAG,
            "Speech %s plays %d ms after it was asked for: engine audio after %d ms, " +
              "track started %d ms before",
            id,
            now - openedAt,
            if (firstAudio == 0L) -1L else firstAudio - openedAt,
            now - trackStart,
          )
          listener.onStarted(id)
        }
      }
      framesPlayed += written
      while (ranges.isNotEmpty() && ranges.peekFirst()!![0] <= framesPlayed) {
        val range = ranges.removeFirst()
        callbacks.execute { listener.onRange(id, range[1].toInt(), range[2].toInt()) }
      }
      if (ended && pending.isEmpty()) {
        finish(completed = true)
        return false
      }
      return true
    }

    /**
     * Whether this stream, at the front of the queue since [now] or before, has waited [STALL_MS]
     * without the engine giving it audio or finishing, such as after the engine was shut down or
     * frozen.
     */
    internal fun isStalled(now: Long): Boolean {
      if (headSince == 0L) headSince = now
      return !ended && pending.isEmpty() && now - maxOf(lastActivity, headSince) > STALL_MS
    }

    /**
     * Ends this stream for another way to play it, without reporting that it finished.
     * [playerFailed] tells whether the player, rather than the engine, is why.
     */
    internal fun abandon(playerFailed: Boolean, stalled: Boolean = false) {
      stalledWithoutSound = stalled && engineStartedAt != 0L && !heardSound
      finished = true
      pending.clear()
      callbacks.execute {
        if (playerFailed) listener.onPlayerFailed(id) else listener.onStalled(id)
      }
    }

    internal fun finish(completed: Boolean) {
      if (finished) return
      finished = true
      pending.clear()
      val noAudio = completed && framesWritten == 0L
      val playedByEngine =
        completed &&
          expectsSound &&
          !heardSound &&
          (inRate == 0 || inFrames * 1000 / inRate < SILENT_MS) &&
          engineStartedAt != 0L &&
          endedAt - engineStartedAt >= ENGINE_PLAYED_MS
      callbacks.execute {
        when {
          playedByEngine -> listener.onPlayedByEngine(id)
          noAudio -> listener.onNoAudio(id)
          else -> listener.onFinished(id, completed)
        }
      }
    }

    /** Stops this stream, whether or not it has started playing. */
    fun stop() {
      synchronized(lock) {
        if (streams.remove(this)) finish(completed = false)
      }
    }

    /** Removes this stream without reporting anything, as if it had never been opened. */
    fun discard() {
      synchronized(lock) {
        streams.remove(this)
        finished = true
        pending.clear()
      }
    }

    /**
     * Removes this stream as [discard] does if it has not started playing or finished, and returns
     * whether it did.
     */
    fun discardUnplayed(): Boolean {
      synchronized(lock) {
        if (started || finished) return false
        streams.remove(this)
        finished = true
        pending.clear()
        return true
      }
    }
  }

  /**
   * Opens a speech stream at [volume] from 0 to 1 and [pan] from -1, left, to 1, right, filtered by
   * [equalizer] values (see [SpeechEqualizer]) unless null. It plays once the streams before it have
   * finished. [expectsSound] tells whether the speech has letters or digits, and so should have
   * sound. The engine's audio is played at [speed] times its speed and [pitch] times its pitch.
   */
  fun openStream(
    id: String,
    volume: Float,
    pan: Float,
    equalizer: SpeechEqualizer.Values?,
    expectsSound: Boolean,
    listener: StreamListener,
    speed: Float,
    pitch: Float,
  ): SpeechStream {
    synchronized(lock) {
      val stream =
        SpeechStream(
          id,
          finiteVolume(volume),
          if (pan.isFinite()) pan.coerceIn(-1f, 1f) else 0f,
          equalizer,
          expectsSound,
          listener,
          if (speed.isFinite() && speed > 0f) speed.coerceIn(MIN_SPEED, MAX_SPEED) else 1f,
          if (pitch.isFinite() && pitch > 0f) pitch.coerceIn(MIN_PITCH, MAX_PITCH) else 1f,
        )
      if (released || broken) {
        // Shut down or given up on since it was got: said the usual way instead.
        stream.abandon(playerFailed = true)
        return stream
      }
      streams += stream
      wake()
      return stream
    }
  }

  /** Stops every speech stream, which each report that they were stopped. */
  fun stopStreams() {
    synchronized(lock) {
      held = false
      while (streams.isNotEmpty()) streams.removeFirst().finish(completed = false)
    }
  }

  /** The frames held speech has waiting, while held. */
  private fun heldFrames(): Long = streams.sumOf { it.pendingFrames() }

  /**
   * Holds speech where it is, mid-word if need be, so that [resume] carries on from exactly there,
   * and returns the ID of the speech stream held, or null if there is no speech to hold. The streams
   * keep receiving the engine's audio meanwhile, up to [MAX_HELD_MS]. Sounds still play.
   */
  fun hold(): String? =
    synchronized(lock) {
      val head = streams.peekFirst() ?: return null
      held = true
      holdFull = false
      head.id
    }

  /** Carries on playing held speech. */
  fun resume() {
    synchronized(lock) {
      held = false
      holdFull = false
      wake()
    }
  }

  /**
   * Stops everything and releases the track. Speech streams report that they were stopped. The
   * player cannot be used again: [get] makes a new one.
   */
  fun shutdown() {
    synchronized(lock) {
      if (released) return
      released = true
      held = false
      clips.clear()
      while (streams.isNotEmpty()) streams.removeFirst().finish(completed = false)
      if (thread == null) {
        track?.release()
        track = null
      } else {
        // The audio thread releases the track as it ends.
        interrupt(track)
        lock.notifyAll()
      }
    }
  }

  /** Starts the audio thread and its watchdog if they are not running. Called with [lock] held. */
  private fun wake() {
    idleFrames = 0
    // A thread waiting for speech carries on with it.
    lock.notifyAll()
    if (thread != null || released || broken) return
    lastWrite = SystemClock.uptimeMillis()
    remakeTrack = false
    waking = false
    thread = Thread(::run, "LowLatencyAudio").apply { start() }
    // Separate from the audio thread, so that a stuck track cannot stop it.
    watchdog =
      WATCHDOG.scheduleWithFixedDelay(
        ::checkForStalls,
        WATCHDOG_MS,
        WATCHDOG_MS,
        TimeUnit.MILLISECONDS,
      )
  }

  /** Makes a write blocked on [output] return, so the audio thread can go on. */
  private fun interrupt(output: AudioTrack?) {
    try {
      output?.pause()
    } catch (e: IllegalStateException) {
      // Released already.
    }
  }

  /**
   * Drops a speech stream the engine stopped feeding, and gives up on the track if it stopped taking
   * audio, so that speech never waits in silence. Abandoned speech is said the usual way.
   */
  private fun checkForStalls() {
    synchronized(lock) {
      if (thread == null) return
      val now = SystemClock.uptimeMillis()
      val head = if (held) null else streams.peekFirst()
      if (head != null && head.isStalled(now)) {
        streams.removeFirst()
        head.abandon(playerFailed = false, stalled = true)
        LogUtils.w(TAG, "Speech %s got no audio in time", head.id)
      }
      // The engine makes the streams in order, so the first it has not finished is the one it is
      // making, or the next it makes.
      streams.firstOrNull { !it.isEnded }?.reportIfEngineQuiet(now)
      val stuckFor = now - lastWrite
      val extra = if (waking) WAKE_STUCK_MS else 0L
      if (stuckFor > TRACK_STUCK_MS + extra) {
        LogUtils.e(TAG, "Track took no audio for %d ms", stuckFor)
        giveUp()
      } else if (stuckFor > WRITE_STUCK_MS + extra && !remakeTrack) {
        // Android stopped taking audio on this track, such as after its output changed.
        LogUtils.w(TAG, "Track took no audio for %d ms, making a new one", stuckFor)
        remakeTrack = true
        interrupt(track)
      }
    }
  }

  /**
   * Replaces the track with a new one, which takes the output Android picks now. A track keeps the
   * output it was made for in some cases, such as the earpiece after a call. The new track starts
   * with the smallest fast path buffer again: the mixer runs short more often during a call, and a
   * buffer grown then delayed every sound after the call until SandFly restarted.
   */
  private fun remake() {
    synchronized(lock) {
      if (released || broken) return
      fastFrames = 0
      if (thread != null) {
        remakeTrack = true
        interrupt(track)
        return
      }
      track?.release()
      primed = false
      track = createTrack()
      if (track == null) giveUp()
    }
  }

  /** Stops using the low-latency track: everything waiting plays the usual way. */
  private fun giveUp() {
    synchronized(lock) {
      broken = true
      clips.clear()
      while (streams.isNotEmpty()) streams.removeFirst().abandon(playerFailed = true)
      if (thread == null) {
        track?.release()
        track = null
      } else {
        interrupt(track)
        lock.notifyAll()
      }
    }
  }

  private fun run() {
    Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_AUDIO)
    val buffer = FloatArray(burstFrames * 2)
    while (true) {
      val output: AudioTrack
      synchronized(lock) {
        val current = track
        val idle = clips.isEmpty() && (streams.isEmpty() || held)
        if (released || broken || current == null || (idle && idleFrames >= idleLimit())) {
          end(current)
          return
        }
        output = current
        if (!fastPath) {
          // Silence queued without the fast path would delay the next sound by the whole buffer, so
          // silence plays only until the audio before it has been heard. Then the track pauses.
          val audible = hasAudio()
          if (primed && !audible && silentFrames >= output.bufferSizeInFrames) pauseAndFlush(output)
          if (!primed && !readyToStart(output)) {
            if (idle) {
              end(current)
              return
            }
            // Speech waiting for the engine. The thread stays, so the watchdog can drop a stall.
            lastWrite = SystemClock.uptimeMillis()
            lock.wait(REST_MS)
            continue
          }
          buffer.fill(0f)
          mix(buffer)
          // A stream that ended with nothing left finishes without starting the track.
          if (!primed && !audible) continue
          silentFrames = if (audible) 0 else silentFrames + burstFrames
        } else {
          buffer.fill(0f)
          mix(buffer)
        }
        primed = true
        if (idle) idleFrames += burstFrames
      }
      if (!remakeTrack && play(output) && write(output, buffer)) continue
      if (released || broken) continue
      // Android stopped taking audio on this track, such as after its output changed. Make a new
      // one, or play the usual way from now on.
      synchronized(lock) {
        track = null
        primed = false
      }
      output.release()
      val fresh = createTrack()
      synchronized(lock) {
        remakeTrack = false
        track = fresh
        if (fresh == null) giveUp()
      }
    }
  }

  /**
   * Ends the audio thread and its watchdog. The track is paused for the next sound, or released if
   * it will not be used again. Called with [lock] held.
   */
  private fun end(output: AudioTrack?) {
    thread = null
    watchdog?.cancel(false)
    watchdog = null
    if (released || broken) {
      track = null
      primed = false
      output?.release()
      return
    }
    if (output != null) {
      pauseAndFlush(output)
      regainFastPathIfDue(output)
      ROUTES.execute { leaveSharedOutputs() }
    }
  }

  /**
   * Makes a new track while nothing plays if the track plays on several outputs at once while
   * Android routes this audio to one output. While a ringtone or alarm plays, such as the sound of
   * switching the ringer mode to Sound, Android routes accessibility audio to the speaker and the
   * headphones together. A track made or restored then stays on both outputs after the sound ends.
   * Runs on [ROUTES], as it asks Android for the outputs.
   */
  private fun leaveSharedOutputs() {
    val am = audioManager ?: return
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || released || broken) return
    val output = track ?: return
    val shared =
      try {
        playsOnSharedOutputs(
          output.routedDevice?.type,
          am.getAudioDevicesForAttributes(attributes).size,
          normalMode,
          detour != null,
        )
      } catch (e: RuntimeException) {
        return
      }
    synchronized(lock) {
      if (output !== track || thread != null || released || broken) return
      if (!shared) {
        sharedOutputAttempts = 0
        return
      }
      val now = SystemClock.uptimeMillis()
      if (now - lastSharedOutputAt < regainDelayMs(sharedOutputAttempts)) return
      sharedOutputAttempts++
      lastSharedOutputAt = now
      LogUtils.d(
        TAG,
        "Track plays on several outputs while Android routes its audio to one, making a new one" +
          " (attempt %d)",
        sharedOutputAttempts,
      )
      output.release()
      primed = false
      track = createTrack()
      if (track == null) giveUp()
    }
  }

  /**
   * Records whether the track has the fast path on the output it plays on now, and makes a new
   * track if it lost it there while nothing plays. Runs on [ROUTES], which may ask Android for the
   * output.
   */
  private fun checkFastPath() {
    if (released || broken) return
    val output = track ?: return
    val type =
      try {
        output.routedDevice?.type
      } catch (e: RuntimeException) {
        return
      }
    synchronized(lock) {
      if (output !== track || released || broken) return
      routedType = type
      val fast =
        try {
          output.performanceMode == AudioTrack.PERFORMANCE_MODE_LOW_LATENCY
        } catch (e: IllegalStateException) {
          return
        }
      if (fast) {
        if (type != null) fastOutputs += type
        regainAttempts = 0
      } else if (thread == null) {
        regainFastPathIfDue(output)
      }
    }
  }

  /** Lets a track that lost the fast path be made again at once, after the audio mode changed. */
  private fun allowFastPathRetry() {
    synchronized(lock) { regainAttempts = 0 }
  }

  /**
   * Replaces [output], which nothing plays on, with a new track if it lost the fast path on an
   * output a track had it on before, at most as often as [regainDelayMs] allows. Called with [lock]
   * held.
   */
  private fun regainFastPathIfDue(output: AudioTrack) {
    val fast =
      try {
        output.performanceMode == AudioTrack.PERFORMANCE_MODE_LOW_LATENCY
      } catch (e: IllegalStateException) {
        return
      }
    val now = SystemClock.uptimeMillis()
    if (
      !shouldRegainFastPath(
        fast,
        normalMode,
        routedType?.let { it in fastOutputs } ?: false,
        regainAttempts,
        now - lastRegainAt,
      )
    ) {
      return
    }
    regainAttempts++
    lastRegainAt = now
    LogUtils.d(
      TAG,
      "Track lost the fast path on output type %d, making a new one (attempt %d)",
      routedType,
      regainAttempts,
    )
    output.release()
    primed = false
    track = createTrack()
    if (track == null) giveUp()
  }

  /** Pauses the track and drops what it has queued. Called with [lock] held. */
  private fun pauseAndFlush(output: AudioTrack) {
    primed = false
    try {
      if (output.playState == AudioTrack.PLAYSTATE_PLAYING) {
        output.pause()
        output.flush()
      }
    } catch (e: IllegalStateException) {
      // Released already.
    }
  }

  /** Whether the next burst has any sound or speech in it. Called with [lock] held. */
  private fun hasAudio(): Boolean {
    if (clips.isNotEmpty()) return true
    val head = if (held) null else streams.peekFirst()
    return head != null && head.pendingFrames() > 0
  }

  /**
   * Whether there is enough to start the paused track on without the fast path, which waits for a
   * full buffer before it plays: a sound, which is all there at once, or speech that fills the
   * buffer, has ended, or has stopped coming for REST_MS. Called with [lock] held.
   */
  private fun readyToStart(output: AudioTrack): Boolean {
    if (clips.isNotEmpty()) return true
    if (held) return false
    val head = streams.peekFirst() ?: return false
    val pending = head.pendingFrames()
    return head.isEnded ||
      pending >= output.bufferSizeInFrames ||
      (pending > 0 && head.quietFor(SystemClock.uptimeMillis()) >= REST_MS)
  }

  private fun play(output: AudioTrack): Boolean =
    try {
      if (output.playState != AudioTrack.PLAYSTATE_PLAYING) {
        output.play()
        trackStartedAt = SystemClock.uptimeMillis()
        trackStarts.incrementAndGet()
        starting = true
        // The mixer can run short while the track fills after it starts, which is not a buffer
        // too small. Counted, it grew the buffer each time a sound followed a pause.
        settleWrites = 2 * output.bufferSizeInFrames / burstFrames
        if (!fastPath) waking = true
      }
      true
    } catch (e: IllegalStateException) {
      false
    }

  /**
   * Writes [buffer], waiting until the track has room, and returns whether the track took it all.
   * The thread sleeps while it waits, and wakes once for each burst played. A track that stops
   * taking audio is paused by the watchdog, which ends the wait.
   */
  private fun write(output: AudioTrack, buffer: FloatArray): Boolean {
    val count =
      try {
        output.write(buffer, 0, buffer.size, AudioTrack.WRITE_BLOCKING)
      } catch (e: IllegalStateException) {
        return false
      }
    if (count != buffer.size) return false
    playedMicros.addAndGet(buffer.size / 2 * 1_000_000L / sampleRate)
    OutputMirror.audio(this, buffer, sampleRate)
    lastWrite = SystemClock.uptimeMillis()
    waking = false
    try {
      keepUp(output)
    } catch (e: IllegalStateException) {
      return false
    }
    return true
  }

  /** The most the fast path's buffer grows to. */
  private fun maxFastFrames(): Int =
    maxOf(burstFrames * QUEUED_BURSTS, sampleRate * MAX_FAST_BUFFER_MS / 1000)

  private fun idleLimit(): Int =
    sampleRate * idleMs(microphoneInUse, isTyping(SystemClock.uptimeMillis())) / 1000

  /** Mixes the next burst of every sound and the speech stream at the head of the queue. */
  private fun mix(out: FloatArray) {
    val iterator = clips.iterator()
    while (iterator.hasNext()) {
      val playing = iterator.next()
      val frames = playing.clip.frames
      val channels = playing.clip.channels
      // A mono clip reads its one channel for both sides.
      val right = channels - 1
      val total = frames.size / channels
      for (i in 0 until burstFrames) {
        val position = playing.position
        val index = position.toInt()
        if (index >= total) break
        val next = minOf(index + 1, total - 1)
        val fraction = (position - index).toFloat()
        val at = index * channels
        val after = next * channels
        out[i * 2] += (frames[at] * (1 - fraction) + frames[after] * fraction) * playing.left
        out[i * 2 + 1] +=
          (frames[at + right] * (1 - fraction) + frames[after + right] * fraction) * playing.right
        playing.position += playing.step
      }
      if (!(playing.position < total)) iterator.remove()
    }
    val head = if (held) null else streams.peekFirst()
    if (head != null && !head.mixInto(out, burstFrames)) streams.removeFirst()
    // NaN passes coerceIn. In a float track it plays as a full-scale pop and then silence.
    for (i in out.indices) out[i] = out[i].let { if (it.isNaN()) 0f else it.coerceIn(-1f, 1f) }
  }

  private fun createTrack(): AudioTrack? =
    try {
      val minBytes =
        AudioTrack.getMinBufferSize(
          sampleRate,
          AudioFormat.CHANNEL_OUT_STEREO,
          AudioFormat.ENCODING_PCM_FLOAT,
        )
      AudioTrack.Builder()
        .setAudioAttributes(attributes)
        .setAudioFormat(
          AudioFormat.Builder()
            .setEncoding(AudioFormat.ENCODING_PCM_FLOAT)
            .setSampleRate(sampleRate)
            .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
            .build()
        )
        .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
        .setTransferMode(AudioTrack.MODE_STREAM)
        .setBufferSizeInBytes(minBytes)
        .build()
        .also {
          detour?.let { device -> it.setPreferredDevice(device) }
          fitBuffer(it)
          // Moving to another output, such as Bluetooth, can lose or gain the fast path.
          it.addOnRoutingChangedListener(
            { routed ->
              fitBuffer(routed as AudioTrack)
              ROUTES.execute {
                LogUtils.d(TAG, "Track on %s", describe(routed.routedDevice))
                followMedia()
                checkFastPath()
              }
            },
            mainHandler,
          )
        }
    } catch (e: RuntimeException) {
      LogUtils.e(TAG, "Cannot create a low-latency track: %s", e)
      null
    }

  /**
   * Queues two bursts on the fast path, so new sound waits no longer than that, or more if it ran
   * short before. The burst Android reports can be smaller than the fast mixer's period, such as 144
   * frames for a 192 frame period. Other outputs, such as Bluetooth without the fast path, mix a
   * much larger period at a time, so the buffer starts at SLOW_BUFFER_MS there. Both grow in
   * [keepUp] until the mixer stops running short.
   */
  private fun fitBuffer(output: AudioTrack) {
    try {
      val fast = output.performanceMode == AudioTrack.PERFORMANCE_MODE_LOW_LATENCY
      output.setBufferSizeInFrames(
        if (fast) maxOf(burstFrames * QUEUED_BURSTS, minOf(fastFrames, maxFastFrames()))
        else sampleRate * SLOW_BUFFER_MS / 1000
      )
      underruns = output.underrunCount
      fastPath = fast
      LogUtils.d(
        TAG,
        "Track at %d Hz, %d frames, low latency=%b",
        sampleRate,
        output.bufferSizeInFrames,
        fast,
      )
    } catch (e: IllegalStateException) {
      // Released already.
    }
  }

  /**
   * Sends the track to the media output while Android puts accessibility audio on the earpiece
   * outside a call or while a call rings, and back to Android's choice when it stops. After a call
   * on One UI, accessibility audio can stay on the earpiece while other audio goes back to Bluetooth
   * or the speaker. Runs on [ROUTES]: asking Android for outputs can take hundreds of milliseconds
   * while a call starts. With Keep speech on the phone while casting, also sends the track to a
   * local output while Android routes it to a Wi-Fi display, which the capture policy does not
   * cover.
   */
  private fun followMedia() {
    val am = audioManager ?: return
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || released || broken) return
    val output = track ?: return
    val target =
      try {
        val ours = am.getAudioDevicesForAttributes(attributes).firstOrNull()?.type
        val media = am.getAudioDevicesForAttributes(MEDIA_ATTRIBUTES).firstOrNull()
        val routed = output.routedDevice?.type
        val send =
          sendToMedia(am.mode, ours, routed, media?.type, stickyDetour, detour != null)
        stickyDetour =
          send && ours != AudioDeviceInfo.TYPE_BUILTIN_EARPIECE && ours != media?.type
        if (CapturePolicy.keepsOffCasts(prefs) && playsOnCast(ours, routed)) {
          localOutput(am.getDevices(AudioManager.GET_DEVICES_OUTPUTS).toList())
        } else {
          media.takeIf { send }
        }
      } catch (e: RuntimeException) {
        LogUtils.w(TAG, "Cannot find the media output: %s", e)
        return
      }
    val moved = detour?.id != target?.id
    detour = target
    if (moved) {
      // The voice effects of each output follow where the track plays.
      SpeechOutput.recheckAll()
    }
    try {
      if (output.preferredDevice?.id == target?.id) {
        if (target == null || output.routedDevice?.type != AudioDeviceInfo.TYPE_BUILTIN_EARPIECE) {
          return
        }
        // The track was sent to the media output while it still played there, which Android
        // ignores, and then went to the earpiece with the rest of accessibility audio. Setting
        // the same device again is ignored too, so it is cleared first.
        val now = SystemClock.uptimeMillis()
        if (now - lastResend < ROUTE_SETTLE_MS) {
          recheckRoute(lastResend + ROUTE_SETTLE_MS)
          return
        }
        lastResend = now
        LogUtils.d(TAG, "Track went to the earpiece, sending it to %s again", describe(target))
        output.setPreferredDevice(null)
      } else if (target == null) {
        LogUtils.d(TAG, "Track plays where Android routes it again")
      } else {
        LogUtils.d(TAG, "Sending the track to %s", describe(target))
      }
      output.setPreferredDevice(target)
    } catch (e: IllegalStateException) {
      // Released already.
    }
  }

  /** Checks the track's route again at [uptime], once however often it is asked. */
  private fun recheckRoute(uptime: Long) {
    routeHandler.removeCallbacksAndMessages(recheckToken)
    routeHandler.postAtTime({ ROUTES.execute { followMedia() } }, recheckToken, uptime)
  }

  private val recheckToken = Any()

  /**
   * Grows the buffer after the mixer ran short, which otherwise pops, or crackles and slows audio
   * down. A full buffer delays new sound by its length, so it grows only as far as it has to: a
   * burst at a time on the fast path, up to MAX_FAST_BUFFER_MS, and double without it. On the fast
   * path the grown size was kept for the life of the process, and reached the whole capacity of
   * the track, over 200 ms, so that sounds played well after the speech they came with.
   */
  private fun keepUp(output: AudioTrack) {
    val count = output.underrunCount
    if (starting || settleWrites > 0) {
      starting = false
      if (settleWrites > 0) settleWrites--
      underruns = count
      return
    }
    if (count <= underruns) return
    underruns = count
    val size = output.bufferSizeInFrames
    val limit =
      if (fastPath) minOf(maxFastFrames(), output.bufferCapacityInFrames)
      else output.bufferCapacityInFrames
    if (size >= limit) return
    val grown = if (fastPath) size + burstFrames else size * 2
    output.setBufferSizeInFrames(minOf(grown, limit))
    settleWrites = 2 * output.bufferSizeInFrames / burstFrames
    if (fastPath) {
      // Not kept for the next track while this one is being replaced, such as after a call.
      synchronized(lock) { if (!remakeTrack) fastFrames = output.bufferSizeInFrames }
    }
    LogUtils.d(TAG, "Track ran short, now %d frames", output.bufferSizeInFrames)
  }

  companion object {
    private const val TAG = "LowLatencyAudio"
    private const val DEFAULT_RATE = 48_000
    private const val DEFAULT_BURST = 192
    private const val QUEUED_BURSTS = 2
    // Two periods of a typical mixer without the fast path.
    private const val SLOW_BUFFER_MS = 40
    // The fast path's buffer at most, below the delay of speech from the engine's own track. A
    // fast track that still runs short has its thread held up, which more buffer only delays.
    private const val MAX_FAST_BUFFER_MS = 20
    // How long the audio thread waits for the engine's speech at a time, well within WRITE_STUCK_MS.
    private const val REST_MS = 100L
    // How long the fast track plays silence after the last sound or speech before it pauses. Each
    // moment it plays counts as SandFly's audio playback in Android's battery use.
    private const val IDLE_MS = 1_000
    // While the user types, longer than the usual time between keys, so that each key's sound and
    // speech start on a running track instead of starting it again.
    private const val TYPING_IDLE_MS = 2_000
    // How long after a key press on a physical keyboard the user counts as typing.
    private const val KEY_TYPING_MS = 5_000L
    // While an app records, long enough for the audio already queued to be heard.
    private const val MICROPHONE_IDLE_MS = 100
    // How long the callback thread is kept with nothing to do.
    private const val THREAD_KEEP_ALIVE_MS = 5_000L

    /** The most audio held speech keeps, at about 384 KB a second. */
    const val MAX_HELD_MS = 10_000L

    /** The most audio a speech stream may have waiting to play while not held. */
    private const val MAX_QUEUED_MS = 30_000L
    // The speed and pitch a stream can change its engine's audio by.
    private const val MIN_SPEED = 0.25f
    private const val MAX_SPEED = 6f
    private const val MIN_PITCH = 0.25f
    private const val MAX_PITCH = 4f

    /** How long a stream at the front of the queue waits for audio before it is dropped. */
    const val STALL_MS = 4_000L

    /** How much digital silence from the engine means it silenced the audio itself. */
    const val SILENT_MS = 500L

    /**
     * How long making speech without sound may take before it means that the engine played the
     * speech itself. Engines make speech much faster than it plays.
     */
    const val ENGINE_PLAYED_MS = 250L

    /** How long the engine may give a stream it is making nothing before it is called. */
    const val ENGINE_QUIET_MS = 250L

    /** How often the watchdog looks for stalled speech and a stuck track. */
    private const val WATCHDOG_MS = 250L

    /** How long the track may take no audio before it is remade. */
    private const val WRITE_STUCK_MS = 300L

    /** How long the track may take no audio before the watchdog gives up on it. */
    private const val TRACK_STUCK_MS = 1_500L

    /** How much longer a track without the fast path may take to wake from standby. */
    private const val WAKE_STUCK_MS = 2_000L

    private val instances = HashMap<Int, LowLatencyAudio>()

    private val MEDIA_ATTRIBUTES by lazy {
      AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
        .build()
    }

    /**
     * Whether a track without the fast path ([fast] false) should be made again to get it back: in
     * [normal] audio mode, on an output a track had the fast path on before ([hadFastPathThere]),
     * and once [sinceLastAttempt] milliseconds since the last attempt reach [regainDelayMs] for the
     * [attempts] made so far. Outputs that never gave a track the fast path, such as Bluetooth,
     * never qualify.
     */
    @VisibleForTesting
    @JvmStatic
    fun shouldRegainFastPath(
      fast: Boolean,
      normal: Boolean,
      hadFastPathThere: Boolean,
      attempts: Int,
      sinceLastAttempt: Long,
    ): Boolean =
      !fast && normal && hadFastPathThere && sinceLastAttempt >= regainDelayMs(attempts)

    /**
     * How long after the last attempt to get the fast path back the next may be made, after
     * [attempts] attempts: at once for the first, then doubling from [REGAIN_FIRST_RETRY_MS] up to
     * [REGAIN_MAX_RETRY_MS].
     */
    @VisibleForTesting
    @JvmStatic
    fun regainDelayMs(attempts: Int): Long =
      if (attempts <= 0) 0L
      else minOf(REGAIN_FIRST_RETRY_MS shl minOf(attempts - 1, 16), REGAIN_MAX_RETRY_MS)

    private const val REGAIN_FIRST_RETRY_MS = 5_000L
    private const val REGAIN_MAX_RETRY_MS = 300_000L

    /** How long after an output or mode change the tracks' routes are checked again. */
    private const val ROUTE_SETTLE_MS = 1_000L

    private val routeHandler by lazy { Handler(Looper.getMainLooper()) }

    // Checks the players' routes, in order, off the main thread.
    private val ROUTES = singleThreadExecutor("LowLatencyAudio routes")

    /**
     * Whether a track should play on the media output, of type [mediaOutput], rather than where
     * Android routes it: outside a call, ringing included, while Android routes accessibility audio
     * ([ours]) or the track itself ([routed]) to the earpiece. While a call rings, the Pixel with
     * Android 17 already sets the earpiece as the communication device, which accessibility audio
     * follows. [sticky] keeps it there after the track went to the
     * earpiece, until a call starts or the media output goes. A track already sent there
     * ([detoured]) stays while Android routes accessibility audio to the media output as well.
     */
    @VisibleForTesting
    @JvmStatic
    fun sendToMedia(
      mode: Int,
      ours: Int?,
      routed: Int?,
      mediaOutput: Int?,
      sticky: Boolean,
      detoured: Boolean = false,
    ): Boolean =
      (mode == AudioManager.MODE_NORMAL || mode == AudioManager.MODE_RINGTONE) &&
        mediaOutput != null &&
        mediaOutput != AudioDeviceInfo.TYPE_BUILTIN_EARPIECE &&
        (ours == AudioDeviceInfo.TYPE_BUILTIN_EARPIECE ||
          routed == AudioDeviceInfo.TYPE_BUILTIN_EARPIECE ||
          sticky ||
          // While other audio plays on the media output, One UI routes accessibility audio there
          // too, and back to the earpiece when it stops.
          (detoured && ours == mediaOutput))

    /**
     * Whether a track is left on several outputs at once: Android reports no single output it plays
     * on ([routed] null), as for the speaker and headphones together, while it routes the track's
     * audio to one output ([androidOutputs]), in [normal] audio mode, and the track is not sent to
     * an output of SandFly's choice ([detoured]).
     */
    @VisibleForTesting
    @JvmStatic
    fun playsOnSharedOutputs(
      routed: Int?,
      androidOutputs: Int,
      normal: Boolean,
      detoured: Boolean,
    ): Boolean = normal && !detoured && routed == null && androidOutputs == 1

    /**
     * Whether accessibility audio ([ours]) or the track itself ([routed]) plays on a Wi-Fi display.
     */
    @VisibleForTesting
    @JvmStatic
    fun playsOnCast(ours: Int?, routed: Int?): Boolean =
      ours == AudioDeviceInfo.TYPE_REMOTE_SUBMIX || routed == AudioDeviceInfo.TYPE_REMOTE_SUBMIX

    /** The output on the phone, or connected to it, that plays audio kept off a cast. */
    private fun localOutput(outputs: List<AudioDeviceInfo>): AudioDeviceInfo? =
      LOCAL_OUTPUTS.firstNotNullOfOrNull { type -> outputs.find { it.isSink && it.type == type } }

    // Preferred outputs while casting, headphones and hearing aids before the phone speaker.
    private val LOCAL_OUTPUTS =
      listOf(
        AudioDeviceInfo.TYPE_HEARING_AID,
        AudioDeviceInfo.TYPE_BLE_HEADSET,
        AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
        AudioDeviceInfo.TYPE_WIRED_HEADSET,
        AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
        AudioDeviceInfo.TYPE_USB_HEADSET,
        AudioDeviceInfo.TYPE_BUILTIN_SPEAKER,
      )

    /** An output's name and type, for the log. */
    private fun describe(device: AudioDeviceInfo?): String =
      if (device == null) "no output" else "${device.productName} (type ${device.type})"

    // Runs every player's watchdog while its audio thread runs. Its thread ends when none is.
    private val WATCHDOG =
      ScheduledThreadPoolExecutor(1) { Thread(it, "LowLatencyAudio watchdog") }
        .apply {
          setKeepAliveTime(THREAD_KEEP_ALIVE_MS, TimeUnit.MILLISECONDS)
          allowCoreThreadTimeOut(true)
          removeOnCancelPolicy = true
        }

    /** An executor running tasks in order on one thread, which ends when it has nothing to do. */
    private fun singleThreadExecutor(name: String): Executor =
      ThreadPoolExecutor(
          1,
          1,
          THREAD_KEEP_ALIVE_MS,
          TimeUnit.MILLISECONDS,
          LinkedBlockingQueue(),
        ) {
          Thread(it, name)
        }
        .apply { allowCoreThreadTimeOut(true) }

    /**
     * How long, in milliseconds, a track with the fast path plays silence after the last sound or
     * speech before it pauses: briefly while an app records from the microphone ([microphone]),
     * longer while the user types ([typing]).
     */
    @VisibleForTesting
    @JvmStatic
    fun idleMs(microphone: Boolean, typing: Boolean): Int =
      when {
        microphone -> MICROPHONE_IDLE_MS
        typing -> TYPING_IDLE_MS
        else -> IDLE_MS
      }

    /** [idleMs] now, with the microphone and typing as they are. */
    @JvmStatic
    fun idleMsNow(): Int = idleMs(microphoneInUse, isTyping(SystemClock.uptimeMillis()))

    // Whether a keyboard window is on screen, set by [setKeyboardShown].
    @Volatile private var keyboardShown = false

    // When a key on a physical keyboard was last pressed, in uptime milliseconds.
    @Volatile private var lastKeyAt = Long.MIN_VALUE / 2

    /**
     * Tells the players whether a keyboard window is on screen. While one is, their tracks run for
     * [TYPING_IDLE_MS] after each sound instead of [IDLE_MS], so that the next key's sound and
     * speech don't wait for the track to start again.
     */
    @JvmStatic
    fun setKeyboardShown(shown: Boolean) {
      keyboardShown = shown
    }

    /** Tells the players that a key on a physical keyboard was pressed; see [setKeyboardShown]. */
    @JvmStatic
    fun noteKeyPressed() {
      lastKeyAt = SystemClock.uptimeMillis()
    }

    /** Whether the user counts as typing at uptime [now]. */
    @VisibleForTesting
    @JvmStatic
    fun isTyping(now: Long): Boolean = keyboardShown || now - lastKeyAt < KEY_TYPING_MS

    /** Whether an app is recording from the microphone, set by [setMicrophoneInUse]. */
    @Volatile private var microphoneInUse = false

    /**
     * Whether an app is recording from the microphone. Speech and sounds then play the usual way:
     * some apps, such as Gemini, don't hear the user while the accessibility service itself plays
     * audio, but do while the speech engine plays it.
     */
    @JvmStatic fun isMicrophoneInUse(): Boolean = microphoneInUse

    /**
     * Tells the players whether an app is recording from the microphone, so that while one is,
     * their tracks pause soon after each sound rather than running on in silence.
     */
    @JvmStatic
    fun setMicrophoneInUse(inUse: Boolean) {
      if (inUse && !microphoneInUse) microphoneSince = SystemClock.uptimeMillis()
      val changed = inUse != microphoneInUse
      microphoneInUse = inUse
      // The Bluetooth keep-awake track and the silent tail stop while an app records, for the same
      // reason.
      if (changed) BluetoothKeepAwake.microphoneChanged()
    }

    // When the recording under way started, in uptime milliseconds.
    @Volatile private var microphoneSince = 0L

    /** Whether an app started recording from the microphone within the last [ms] milliseconds. */
    @JvmStatic
    fun startedRecordingWithin(ms: Long): Boolean =
      microphoneInUse && SystemClock.uptimeMillis() - microphoneSince < ms

    /** The players made so far, without making new ones. */
    @JvmStatic
    fun players(): List<LowLatencyAudio> = synchronized(instances) { instances.values.toList() }

    // Audio written to every track since SandFly started, in microseconds of playing time.
    private val playedMicros = AtomicLong()
    // How many times a track was started since SandFly started.
    private val trackStarts = AtomicInteger()

    /**
     * How long the tracks have played since SandFly started, silence included, in milliseconds.
     * Android counts that time as SandFly's audio playback.
     */
    @JvmStatic fun playedMs(): Long = playedMicros.get() / 1000

    /** How many times a track was started, after a pause or when new, since SandFly started. */
    @JvmStatic fun trackStarts(): Int = trackStarts.get()

    /**
     * Makes every player's track again, so that it plays where Android sends audio now. Called when a
     * call ends: a track that played during the call could stay on the call's output.
     */
    @JvmStatic
    fun remakeTracks() {
      val players = synchronized(instances) { instances.values.toList() }
      LogUtils.d(TAG, "A call ended, making %d low-latency tracks again", players.size)
      for (player in players) player.remake()
    }

    /**
     * The output the player for audio of [usage] sends its track to instead of where Android routes
     * that audio, or null if it plays where Android routes it or there is no player.
     */
    @JvmStatic
    fun detourFor(usage: Int): AudioDeviceInfo? = synchronized(instances) { instances[usage] }?.detour

    /** Whether a player sends its track to the media output, away from the earpiece. */
    @JvmStatic fun isAvoidingEarpiece(): Boolean = players().any { it.detour != null }

    /** Stops every speech stream of every player made so far, without making new ones. */
    @JvmStatic
    fun stopAllStreams() {
      val players = synchronized(instances) { instances.values.toList() }
      for (player in players) player.stopStreams()
    }

    /**
     * Shuts down every player, releasing their tracks, for when the setting is turned off or the
     * service stops. Players are made again when next needed.
     */
    @JvmStatic
    fun shutdownAll() {
      val players = synchronized(instances) { instances.values.toList().also { instances.clear() } }
      for (player in players) player.shutdown()
      stopWatchingRoutes()
      // A detour of the players ends with them.
      SpeechOutput.recheckAll()
    }

    /**
     * Checks every player's route now and once Android has settled, for when the mode, the outputs
     * or the communication device change.
     */
    @JvmStatic
    fun followMediaAll() {
      val check =
        Runnable {
          ROUTES.execute {
            for (player in players()) {
              player.followMedia()
              player.checkFastPath()
            }
          }
        }
      routeHandler.removeCallbacksAndMessages(FOLLOW_MEDIA_TOKEN)
      routeHandler.post(check)
      routeHandler.postAtTime(check, FOLLOW_MEDIA_TOKEN, SystemClock.uptimeMillis() + ROUTE_SETTLE_MS)
    }

    private val FOLLOW_MEDIA_TOKEN = Any()

    // Whether the audio mode was a call's when last seen.
    @Volatile private var inCall = false

    // Whether the audio mode was MODE_NORMAL when last seen. Before Android 12, which doesn't report
    // mode changes, it counts as normal.
    @Volatile private var normalMode = true

    /** The listeners [watchRoutes] registered, to remove them again. */
    private class RouteWatcher(
      val audioManager: AudioManager,
      val modeListener: AudioManager.OnModeChangedListener,
      val communicationListener: AudioManager.OnCommunicationDeviceChangedListener,
      val deviceCallback: AudioDeviceCallback,
    )

    private var routeWatcher: RouteWatcher? = null

    /**
     * From Android 12, which reports mode changes, remakes the tracks whenever a call ends, and checks
     * their routes when the mode, the outputs or the communication device change.
     */
    private fun watchRoutes(context: Context) {
      if (routeWatcher != null || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
      val audioManager = context.getSystemService(AudioManager::class.java) ?: return
      inCall = isCallMode(audioManager.mode)
      normalMode = audioManager.mode == AudioManager.MODE_NORMAL
      val modeListener =
        AudioManager.OnModeChangedListener { mode ->
          val wasInCall = inCall
          inCall = isCallMode(mode)
          val wasNormal = normalMode
          normalMode = mode == AudioManager.MODE_NORMAL
          // A track restored without the fast path during a call or ringtone can get it back now.
          if (normalMode && !wasNormal) for (player in players()) player.allowFastPathRetry()
          if (wasInCall && mode == AudioManager.MODE_NORMAL) remakeTracks()
          followMediaAll()
        }
      val communicationListener =
        AudioManager.OnCommunicationDeviceChangedListener { followMediaAll() }
      val deviceCallback =
        object : AudioDeviceCallback() {
          override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) =
            followMediaAll()

          override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) =
            followMediaAll()
        }
      try {
        audioManager.addOnModeChangedListener({ it.run() }, modeListener)
        audioManager.addOnCommunicationDeviceChangedListener({ it.run() }, communicationListener)
        audioManager.registerAudioDeviceCallback(deviceCallback, routeHandler)
        routeWatcher = RouteWatcher(audioManager, modeListener, communicationListener, deviceCallback)
      } catch (e: RuntimeException) {
        LogUtils.w(TAG, "Cannot follow the audio mode and outputs: %s", e)
      }
    }

    private fun stopWatchingRoutes() {
      val watcher = synchronized(instances) { routeWatcher.also { routeWatcher = null } } ?: return
      routeHandler.removeCallbacksAndMessages(FOLLOW_MEDIA_TOKEN)
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        runCatching { watcher.audioManager.removeOnModeChangedListener(watcher.modeListener) }
        runCatching {
          watcher.audioManager.removeOnCommunicationDeviceChangedListener(watcher.communicationListener)
        }
        runCatching { watcher.audioManager.unregisterAudioDeviceCallback(watcher.deviceCallback) }
      }
    }

    private fun isCallMode(mode: Int): Boolean =
      mode == AudioManager.MODE_IN_CALL || mode == AudioManager.MODE_IN_COMMUNICATION

    /**
     * The player for [attributes]' usage, one for each kind of audio, or null if the device cannot
     * make a low-latency track, and audio should play the usual way.
     */
    @JvmStatic
    fun get(context: Context, attributes: AudioAttributes): LowLatencyAudio? =
      synchronized(instances) {
        watchRoutes(context.applicationContext)
        instances
          .getOrPut(attributes.usage) { LowLatencyAudio(context.applicationContext, attributes) }
          .takeIf { it.track != null && !it.broken }
      }

    /** [volume] from 0 to 1, or 0 when it is NaN or infinite. */
    internal fun finiteVolume(volume: Float): Float =
      if (volume.isFinite()) volume.coerceIn(0f, 1f) else 0f

    /** Turns interleaved audio with [channels] channels into stereo frames. */
    @JvmStatic
    fun toStereo(samples: FloatArray, channels: Int): FloatArray =
      when (channels) {
        2 -> samples
        1 -> FloatArray(samples.size * 2) { samples[it / 2] }
        else -> {
          val frames = samples.size / channels
          FloatArray(frames * 2) { i -> samples[(i / 2) * channels + (i % 2)] }
        }
      }
  }
}
