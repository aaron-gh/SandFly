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

package io.github.aaron_gh.sandfly.screenreader.notifications

import io.github.aaron_gh.sandfly.utils.output.SpeechController
import io.github.aaron_gh.sandfly.utils.output.OutputMirror
import android.content.Context
import android.media.AudioAttributes
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import androidx.annotation.MainThread
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.monitor.OwnPlayback
import io.github.aaron_gh.sandfly.utils.output.CapturePolicy
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech
import io.github.aaron_gh.sandfly.utils.output.OwnAudio
import io.github.aaron_gh.sandfly.utils.output.SpeechChunker
import io.github.aaron_gh.sandfly.utils.output.VoiceProfiles.VoiceProfile
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.util.Locale

/**
 * A speech engine of its own for notifications, set up from one of the user's voice profiles, so
 * that notifications are read in another engine or voice than SandFly's. It plays at the volume
 * SandFly's speech plays at, unless a text is given another audio usage.
 *
 * The engine is connected only while there is something to say, and released [IDLE_MS] after, as
 * an engine kept connected while idle can be stopped by Android or the engine itself, and the
 * connection doesn't come back. Text the engine fails, or takes without starting to say it, is said
 * in SandFly's voice instead, and text it stops saying without reporting it is ended.
 */
class NotificationVoice(private val context: Context) {
  /** Told when an utterance starts and when it ends, on the main thread. */
  interface Listener {
    fun onStart()

    /** [spoken] is false when it was stopped or failed. */
    fun onDone(spoken: Boolean)

    /** The engine didn't start or didn't take the text, so nothing was said. */
    fun onUnavailable()
  }

  private class Request(
    val id: String,
    val text: CharSequence,
    val flush: Boolean,
    val locale: Locale?,
    val listener: Listener?,
    /** The audio usage it plays with, or null for that of SandFly's speech. */
    val usage: Int?,
    /** The pitch it is said at, as a multiple of the profile's. */
    val pitch: Float,
  ) {
    /** Whether it was sent again on a new connection after the engine didn't take it. */
    var retried = false
  }

  /** A piece of request [request], played with audio [usage]. */
  private class Piece(val request: String, val first: Boolean, val last: Boolean, val usage: Int)

  private val handler = Handler(Looper.getMainLooper())
  private var tts: TextToSpeech? = null
  private var profile: VoiceProfile? = null
  private var ready = false
  private val pending = mutableListOf<Request>()
  private val listeners = HashMap<String, Listener>()
  /** The piece of a request each utterance the engine speaks is. */
  private val pieces = HashMap<String, Piece>()
  /** Whether [pieces] had any when last reported. */
  private var reportedPlaying = false
  /** Requests the engine took and hasn't started saying, in the order they were sent. */
  private val unstarted = LinkedHashMap<String, Request>()
  /** Requests the engine is saying. */
  private val speaking = HashSet<String>()
  /** Since when the engine, saying nothing, has had text to start on. */
  private var waitingSince = 0L
  /** Since when the engine has said nothing while a request it started hasn't ended, or 0. */
  private var quietSince = 0L
  private var nextId = 0
  /** The engine's voice named in the profile, found once, since listing voices is slow. */
  private var foundVoice: Voice? = null
  private var foundVoiceName: String? = null
  /**
   * Whether nothing is said or waiting. Text without a listener, such as the summary and the time,
   * is only in [unstarted] and [speaking].
   */
  private val isIdle: Boolean
    get() = listeners.isEmpty() && pending.isEmpty() && unstarted.isEmpty() && speaking.isEmpty()

  private val release = Runnable {
    if (isIdle) {
      LogUtils.d(TAG, "Releasing %s", profile?.engine)
      disconnect()
    }
  }
  private val initTimeout = Runnable {
    LogUtils.e(TAG, "%s didn't start within %d ms", profile?.engine, INIT_TIMEOUT_MS)
    unavailable()
  }
  private val startTimeout = Runnable { checkStarted() }
  private val voiceRetry = Runnable { waitForVoice() }
  /** Since when the engine has been started without taking the profile's voice. */
  private var voiceWaitSince = 0L
  /**
   * The engine and voice that weren't taken within [VOICE_WAIT_MS], or listed as not installed.
   * Kept across connections, so that text for a missing voice isn't held on each one.
   */
  private var missingVoice: Pair<String, String>? = null
  private val speakingCheck = Runnable { checkSpeaking() }

  /** The profile the voice is set up from. */
  val currentProfile: VoiceProfile?
    get() = profile

  /** Sets up the voice from [profile]. A new engine is connected for the next text. */
  @MainThread
  fun use(profile: VoiceProfile) {
    val previous = this.profile
    this.profile = profile
    if (previous?.engine != profile.engine) {
      disconnect()
      if (pending.isNotEmpty()) connect()
    } else if (ready) {
      applyVoice()
    }
  }

  private fun connect() {
    // A connection starting already takes the pending requests when it's ready.
    if (tts != null) return
    val profile = profile ?: return
    LogUtils.d(TAG, "Connecting %s", profile.engine)
    ready = false
    var connection: TextToSpeech? = null
    connection =
      TextToSpeech(
        context,
        { status -> handler.post { onInit(connection, status) } },
        profile.engine.ifEmpty { null },
      )
    tts = connection
    handler.postDelayed(initTimeout, INIT_TIMEOUT_MS)
  }

  /** Ends the connection, and the requests sent on it. */
  private fun disconnect() {
    handler.removeCallbacks(release)
    handler.removeCallbacks(initTimeout)
    handler.removeCallbacks(startTimeout)
    handler.removeCallbacks(speakingCheck)
    handler.removeCallbacks(voiceRetry)
    val sent = listeners.values.toList()
    listeners.clear()
    pieces.clear()
    unstarted.clear()
    speaking.clear()
    reportPlayback()
    runCatching { tts?.shutdown() }
    tts = null
    ready = false
    foundVoice = null
    foundVoiceName = null
    sent.forEach { it.onDone(false) }
  }

  /** Gives up on the engine for the requests waiting for it. */
  private fun unavailable() {
    val waiting = pending.toList()
    pending.clear()
    disconnect()
    waiting.forEach { it.listener?.onUnavailable() }
  }

  /** Releases the engine once nothing is said or waiting. */
  private fun releaseWhenIdle() {
    handler.removeCallbacks(release)
    if (isIdle) handler.postDelayed(release, IDLE_MS)
  }

  private fun onInit(connection: TextToSpeech?, status: Int) {
    val tts = tts
    if (tts == null || tts !== connection) return
    handler.removeCallbacks(initTimeout)
    if (status != TextToSpeech.SUCCESS) {
      LogUtils.e(TAG, "%s didn't start: %d", profile?.engine, status)
      unavailable()
      return
    }
    tts.setOnUtteranceProgressListener(
      object : UtteranceProgressListener() {
        override fun onStart(utteranceId: String) {
          handler.post {
            val piece = pieces[utteranceId] ?: return@post
            if (!piece.first) return@post
            unstarted.remove(piece.request)
            speaking += piece.request
            handler.removeCallbacks(startTimeout)
            watchSpeaking()
            listeners[piece.request]?.onStart()
          }
        }

        override fun onDone(utteranceId: String) {
          handler.post {
            val piece = pieces.remove(utteranceId) ?: return@post
            reportPlayback()
            if (piece.last) {
              speaking.remove(piece.request)
              listeners.remove(piece.request)?.onDone(true)
              watchStart()
            }
            releaseWhenIdle()
          }
        }

        @Deprecated("Deprecated in Java")
        override fun onError(utteranceId: String) {
          handler.post { onFailed(utteranceId, TextToSpeech.ERROR) }
        }

        override fun onError(utteranceId: String, errorCode: Int) {
          handler.post { onFailed(utteranceId, errorCode) }
        }

        override fun onStop(utteranceId: String, interrupted: Boolean) {
          handler.post { endRequest(utteranceId) }
        }
      }
    )
    voiceWaitSince = SystemClock.uptimeMillis()
    waitForVoice()
  }

  /**
   * Sets the profile's voice, then says the text waiting for the engine. An engine that has just
   * started may not have loaded its voices yet, so it lists none or refuses the voice; the voice is
   * tried again for [VOICE_WAIT_MS] before the text is said in the voice that could be set. A voice
   * listed as not installed, or one that wasn't taken within that time before, isn't waited for.
   */
  private fun waitForVoice() {
    if (tts == null) return
    val waited = SystemClock.uptimeMillis() - voiceWaitSince
    val voice = profile?.let { it.engine to it.voice }
    if (!applyVoice()) {
      // A voice listed as not installed stays so, and one missing before isn't waited for again.
      val notInstalled =
        foundVoiceName == profile?.voice &&
          foundVoice?.features?.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED) == true
      if (waited < VOICE_WAIT_MS && !notInstalled && missingVoice != voice) {
        handler.postDelayed(voiceRetry, VOICE_RETRY_MS)
        return
      }
      if (missingVoice != voice) {
        LogUtils.e(TAG, "%s didn't take voice %s within %d ms", profile?.engine, profile?.voice, waited)
      }
      missingVoice = voice
    } else {
      missingVoice = null
      if (waited > 0) {
        LogUtils.d(TAG, "%s took voice %s after %d ms", profile?.engine, profile?.voice, waited)
      }
    }
    ready = true
    val waiting = pending.toList()
    pending.clear()
    waiting.forEach { speakNow(it) }
    releaseWhenIdle()
  }

  /** Ends the request of a piece that stopped or failed, with the pieces after it. */
  private fun endRequest(utteranceId: String) {
    val request = pieces.remove(utteranceId)?.request ?: return
    pieces.values.removeAll { it.request == request }
    reportPlayback()
    unstarted.remove(request)
    speaking.remove(request)
    listeners.remove(request)?.onDone(false)
    watchStart()
    releaseWhenIdle()
  }

  /** A request the engine failed before saying any of it is said in SandFly's voice instead. */
  private fun onFailed(utteranceId: String, errorCode: Int) {
    val request = pieces[utteranceId]?.request?.let { unstarted[it] }
    if (request == null) {
      LogUtils.e(TAG, "%s failed to say %s: %d", profile?.engine, utteranceId, errorCode)
      endRequest(utteranceId)
      return
    }
    LogUtils.e(TAG, "%s failed to say %s, said in SandFly's voice: %d", profile?.engine, request.id, errorCode)
    forget(request.id)
    request.listener?.onUnavailable()
    watchStart()
    releaseWhenIdle()
  }

  /** Drops what is kept about request [id], without telling its listener. */
  private fun forget(id: String) {
    pieces.values.removeAll { it.request == id }
    reportPlayback()
    unstarted.remove(id)
    speaking.remove(id)
    listeners.remove(id)
  }

  /**
   * Checks that the engine starts saying the next request it took, once it says nothing, as an
   * engine can take text and never say it or report anything.
   */
  private fun watchStart() {
    handler.removeCallbacks(startTimeout)
    if (unstarted.isEmpty() || speaking.isNotEmpty()) return
    waitingSince = SystemClock.uptimeMillis()
    handler.postDelayed(startTimeout, START_TIMEOUT_MS)
  }

  private fun checkStarted() {
    if (unstarted.isEmpty() || speaking.isNotEmpty()) return
    val waited = SystemClock.uptimeMillis() - waitingSince
    // The engine can be saying another app's text, such as SandFly's when both use it.
    val busy = runCatching { tts?.isSpeaking }.getOrNull() == true
    if (busy && waited < BUSY_START_TIMEOUT_MS) {
      handler.postDelayed(startTimeout, START_TIMEOUT_MS)
      return
    }
    LogUtils.e(TAG, "%s didn't start saying the text within %d ms", profile?.engine, waited)
    // Sent again on a new connection, or said in SandFly's voice if that was done already.
    val waiting = unstarted.values.toList()
    waiting.forEach { forget(it.id) }
    disconnect()
    val (again, given) = waiting.partition { !it.retried }
    again.forEach { it.retried = true }
    pending += again
    given.forEach { it.listener?.onUnavailable() }
    if (pending.isNotEmpty()) connect() else releaseWhenIdle()
  }

  /**
   * Checks that the requests the engine is saying end, as an engine can stop saying text without
   * reporting it, such as when it is stopped while another app listens for voice input. A
   * notification left reading would hold back the notifications for other voices for good.
   */
  private fun watchSpeaking() {
    handler.removeCallbacks(speakingCheck)
    if (speaking.isEmpty()) return
    quietSince = 0L
    handler.postDelayed(speakingCheck, SPEAKING_CHECK_MS)
  }

  private fun checkSpeaking() {
    if (speaking.isEmpty()) return
    val now = SystemClock.uptimeMillis()
    // The engine is speaking while it says the pieces of a request, and between them.
    if (runCatching { tts?.isSpeaking }.getOrNull() == true) {
      quietSince = 0L
    } else if (quietSince == 0L) {
      quietSince = now
    } else if (now - quietSince >= QUIET_MS) {
      LogUtils.e(TAG, "%s stopped saying %s without ending it", profile?.engine, speaking.joinToString())
      val ended = speaking.toList()
      speaking.clear()
      ended.forEach { id -> pieces.values.removeAll { it.request == id } }
      reportPlayback()
      ended.forEach { id -> listeners.remove(id)?.onDone(false) }
      watchStart()
      releaseWhenIdle()
      return
    }
    handler.postDelayed(speakingCheck, SPEAKING_CHECK_MS)
  }

  /**
   * Sets the profile's voice as SandFly's own speech does: its voice, else its language, else the
   * engine's default voice. Each is tried in turn, since a listed voice can still fail to be set.
   *
   * @return whether the profile's voice was set, or it names none
   */
  private fun applyVoice(): Boolean {
    val tts = tts ?: return true
    val profile = profile ?: return true
    return runCatching {
        val voice = findVoice(tts, profile.voice)
        if (voice != null && tts.setVoice(voice) == TextToSpeech.SUCCESS) return@runCatching true
        if (
          profile.language.isNotEmpty() &&
            tts.setLanguage(Locale.forLanguageTag(profile.language)) >= TextToSpeech.LANG_AVAILABLE
        ) {
          return@runCatching profile.voice.isEmpty()
        }
        tts.defaultVoice?.let { tts.setVoice(it) }
        profile.voice.isEmpty()
      }
      .getOrDefault(false)
  }

  /**
   * Returns the engine's voice called [name], unless it needs downloading. The voices are listed
   * again while it isn't found, as an engine that has just started may not have listed it yet.
   */
  private fun findVoice(tts: TextToSpeech, name: String): Voice? {
    if (name.isEmpty()) return null
    if (foundVoiceName != name || foundVoice == null) {
      foundVoiceName = name
      foundVoice = runCatching { tts.voices }.getOrNull()?.firstOrNull { it?.name == name }
    }
    val installed =
      foundVoice?.features?.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED) != true
    return foundVoice?.takeIf { installed }
  }

  /**
   * Says [text], after what this voice is saying unless [flush]. [locale] is the language the
   * text is written in, when it was detected. The profile's rate, pitch, volume and phrases apply.
   * It plays with audio [usage], or that of SandFly's speech when null, at [pitch] times the
   * profile's pitch.
   */
  @MainThread
  fun speak(
    text: CharSequence,
    flush: Boolean,
    locale: Locale?,
    listener: Listener?,
    usage: Int? = null,
    pitch: Float = 1f,
  ) {
    handler.removeCallbacks(release)
    // Its own engine connection bypasses SandFly's speech, which copies the rest.
    OutputMirror.speech(text, if (flush) SpeechController.QUEUE_MODE_INTERRUPT else SpeechController.QUEUE_MODE_QUEUE, 0)
    val request = Request("notification_${nextId++}", text, flush, locale, listener, usage, pitch)
    if (ready) {
      speakNow(request)
      return
    }
    if (flush) {
      val dropped = pending.toList()
      pending.clear()
      dropped.forEach { it.listener?.onDone(false) }
    }
    pending += request
    if (tts == null) connect()
  }

  private fun speakNow(request: Request) {
    if (!ready) {
      // A new connection is starting, after the engine didn't take another request.
      pending += request
      if (tts == null) connect()
      return
    }
    val tts = tts
    val profile = profile
    LogUtils.d(TAG, "Saying %s with %s", request.id, profile?.engine)
    if (tts == null || profile == null) {
      request.listener?.onDone(false)
      releaseWhenIdle()
      return
    }
    // A detected language replaces the profile's for this text only, unless the profile's voice
    // speaks it: setting a language sets that language's default voice.
    val voiceLanguage = foundVoice?.locale?.language
    if (request.locale != null && request.locale.language == voiceLanguage) {
      applyVoice()
    } else if (
      request.locale != null && tts.isLanguageAvailable(request.locale) >= TextToSpeech.LANG_AVAILABLE
    ) {
      tts.setLanguage(request.locale)
    } else if (request.locale != null) {
      applyVoice()
    }
    // As SandFly's own speech does, the profile's rate and pitch are multiples of Android's
    // default text-to-speech rate and pitch, which an engine connection of its own doesn't apply.
    val resolver = context.contentResolver
    val defaultRate = Settings.Secure.getInt(resolver, Settings.Secure.TTS_DEFAULT_RATE, 100) / 100f
    val defaultPitch = Settings.Secure.getInt(resolver, Settings.Secure.TTS_DEFAULT_PITCH, 100) / 100f
    tts.setSpeechRate((profile.rate * defaultRate).coerceIn(0.1f, 6f))
    tts.setPitch((profile.pitch * defaultPitch * request.pitch).coerceIn(0.2f, 2f))
    val minVolume = context.resources.getInteger(R.integer.pref_speech_volume_min)
    val volume = maxOf(profile.volume, minVolume) / 100f
    val params =
      Bundle().apply { putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume.coerceIn(0f, 1f)) }
    OwnAudio.noteAudio()
    // Each text is sent with the audio attributes set when it is sent. OwnPlayback leaves out
    // players of this usage with the speech content type while the text is taken.
    val usage = request.usage ?: FailoverTextToSpeech.speechUsage(context)
    tts.setAudioAttributes(
      CapturePolicy.applyTo(
          AudioAttributes.Builder()
            .setUsage(usage)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH),
          SharedPreferencesUtils.getSharedPreferences(context),
        )
        .build()
    )
    request.listener?.let { listeners[request.id] = it }
    unstarted[request.id] = request
    val text = request.text.let { if (it.length > MAX_LENGTH) it.subSequence(0, MAX_LENGTH) else it }
    // With phrases on, long text is sent a sentence at a time, as SandFly's own speech sends it.
    val starts =
      if (profile.phrases) SpeechChunker.chunkStarts(text, request.locale ?: Locale.getDefault())
      else listOf(0)
    if (starts.size > 1) LogUtils.d(TAG, "speak: %s in %d pieces", request.id, starts.size)
    for (i in starts.indices) {
      val last = i == starts.lastIndex
      val pieceId = if (starts.size == 1) request.id else "${request.id}_$i"
      pieces[pieceId] = Piece(request.id, first = i == 0, last = last, usage = usage)
      val piece = text.subSequence(starts[i], if (last) text.length else starts[i + 1])
      val queueMode =
        if (i == 0 && request.flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
      if (tts.speak(piece, queueMode, params, pieceId) != TextToSpeech.SUCCESS) {
        LogUtils.e(TAG, "%s didn't take %s", profile.engine, pieceId)
        if (i == 0) {
          forget(request.id)
          if (request.retried) {
            request.listener?.onUnavailable()
            releaseWhenIdle()
          } else {
            // The connection is gone, such as after the engine was stopped: send it on a new one.
            request.retried = true
            disconnect()
            pending += request
            connect()
          }
        } else {
          // Finish the request with the pieces that were queued.
          pieces.remove(pieceId)
          val previousId = "${request.id}_${i - 1}"
          pieces[previousId] = Piece(request.id, first = i == 1, last = true, usage = usage)
        }
        break
      }
    }
    reportPlayback()
    // The detected language applies to this text only.
    if (request.locale != null) applyVoice()
    // Text sent behind other text the engine hasn't started on waits for the same check.
    if (unstarted.size == 1 && request.id in unstarted) watchStart()
  }

  /** Stops what the voice is saying and what waits to be said. */
  @MainThread
  fun stop() {
    // Text the engine hasn't started on ends now, so it isn't said in SandFly's voice later.
    val dropped = pending.toList() + unstarted.values
    pending.clear()
    dropped.forEach {
      forget(it.id)
      it.listener?.onDone(false)
    }
    handler.removeCallbacks(startTimeout)
    if (ready) runCatching { tts?.stop() }
    releaseWhenIdle()
  }

  /**
   * Stops the request of [listener] alone, waiting or being said. The engine's queue can only be
   * stopped whole, so the requests it took and hasn't started are sent to it again.
   */
  @MainThread
  fun stop(listener: Listener) {
    pending.firstOrNull { it.listener === listener }?.let {
      pending.remove(it)
      listener.onDone(false)
      releaseWhenIdle()
      return
    }
    val id = listeners.entries.firstOrNull { it.value === listener }?.key ?: return
    // New IDs, so the engine's late reports about the stopped text don't end them.
    val again =
      unstarted.values
        .filter { it.id != id }
        .map {
          Request("notification_${nextId++}", it.text, false, it.locale, it.listener, it.usage, it.pitch)
        }
    (unstarted.keys.toList() + id).forEach(::forget)
    handler.removeCallbacks(startTimeout)
    if (ready) runCatching { tts?.stop() }
    listener.onDone(false)
    again.forEach(::speakNow)
    releaseWhenIdle()
  }

  /** Whether the request of [listener] waits for the engine, which hasn't taken it yet. */
  @MainThread
  fun isWaiting(listener: Listener): Boolean = pending.any { it.listener === listener }

  /**
   * Whether the voice has text of someone other than [ours], waiting, taken by the engine or being
   * said. Text without a listener, such as the summary and the time, is always another's. The
   * engine's queue can only be stopped whole, so [ours] can be stopped alone only when this is false.
   */
  @MainThread
  fun hasRequestsOtherThan(ours: Collection<Listener>): Boolean {
    fun other(listener: Listener?) = listener == null || ours.none { it === listener }
    return pending.any { other(it.listener) } ||
      unstarted.values.any { other(it.listener) } ||
      speaking.any { other(listeners[it]) }
  }

  /**
   * Tells [OwnPlayback] the audio usages of the text the engine has taken and not finished, so that
   * its players don't count as another app's audio.
   */
  private fun reportPlayback() {
    OwnPlayback.update(this, pieces.values.mapTo(HashSet()) { it.usage })
    // The time Audio output's routing stays set up with the screen off counts from the end.
    val playing = pieces.isNotEmpty()
    if (reportedPlaying && !playing) OwnAudio.noteAudio()
    reportedPlaying = playing
  }

  @MainThread
  fun shutdown() {
    stop()
    disconnect()
    profile = null
  }

  private companion object {
    const val TAG = "NotificationVoice"
    /** How long the engine stays connected after the last text. */
    const val IDLE_MS = 10_000L
    /** How long the engine has to start before the text is said in SandFly's voice. */
    const val INIT_TIMEOUT_MS = 10_000L
    /** How long text waits for a started engine to take the profile's voice. */
    const val VOICE_WAIT_MS = 8_000L
    /** How often the profile's voice is tried while the text waits. */
    const val VOICE_RETRY_MS = 100L
    /** How long the engine has to start saying text it took, once it says nothing else. */
    const val START_TIMEOUT_MS = 5_000L
    /** How long the engine has to start saying text while it says another app's. */
    const val BUSY_START_TIMEOUT_MS = 20_000L
    /** How often the engine is checked for still saying the text it started. */
    const val SPEAKING_CHECK_MS = 2_000L
    /** How long the engine can say nothing before the text it started is ended. */
    const val QUIET_MS = 6_000L
    /** Android's limit on the text of one utterance. */
    val MAX_LENGTH = TextToSpeech.getMaxSpeechInputLength()
  }
}
