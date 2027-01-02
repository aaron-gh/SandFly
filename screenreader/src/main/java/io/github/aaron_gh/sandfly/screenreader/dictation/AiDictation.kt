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

package io.github.aaron_gh.sandfly.screenreader.dictation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Handler
import android.os.SystemClock
import android.os.Looper
import android.speech.SpeechRecognizer
import androidx.core.content.ContextCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.BuildConfig
import io.github.aaron_gh.sandfly.screenreader.Feedback
import io.github.aaron_gh.sandfly.screenreader.Feedback.EditText.Action.INSERT
import io.github.aaron_gh.sandfly.screenreader.Feedback.Speech.Action.SILENCE
import io.github.aaron_gh.sandfly.screenreader.Feedback.Speech.Action.UNSILENCE
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.AiProvider
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.AiService
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.ApiKeyPool
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiApiKey
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiModel
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.LocalModelManager
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.progress.DefaultProgressToneProvider
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.progress.ProgressTonePlayer
import io.github.aaron_gh.sandfly.screenreader.audio.AudioDeviceRouter
import io.github.aaron_gh.sandfly.screenreader.dictation.DictationSettings.Recognition
import io.github.aaron_gh.sandfly.screenreader.permission.PermissionUtils
import io.github.aaron_gh.sandfly.screenreader.report.AiResponseReport
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import io.github.aaron_gh.sandfly.utils.Role
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem
import io.github.aaron_gh.sandfly.utils.output.SpeechController
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.io.IOException
import java.net.SocketTimeoutException
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.RejectedExecutionException

/**
 * Dictate: types what the user says into the focused text field. The gesture starts recording and
 * the same gesture stops it; nothing stops it in between. The speech is then recognized as
 * Dictation settings say: by Google on-device speech recognition, Rambler (Gemini API), GigaAM,
 * Parakeet or Whisper on the phone, or Android's speech recognition. When Correct dictation with AI is on, the
 * AI service chosen for dictation cleans up the text as Gboard's Rambler does before it is typed:
 * filler words, false starts and self-corrections removed, punctuation and numbers formatted.
 * Rambler (Gemini API) text arrives cleaned up already.
 */
class AiDictation(
  private val service: SandFlyService,
  private val pipeline: Pipeline.FeedbackReturner,
) {
  private enum class Phase {
    IDLE,
    RECORDING,
    /** Recording ended; the speech is being recognized or corrected. */
    WORKING,
  }

  private val prefs = SharedPreferencesUtils.getSharedPreferences(service)
  private val handler = Handler(Looper.getMainLooper())
  private val worker =
    Executors.newSingleThreadExecutor { Thread(it, "dictation").apply { isDaemon = true } }
  /**
   * AI correction runs apart from recognition: a correction that outlasts its timeout keeps going
   * until its request ends, and the next dictation would wait behind it.
   */
  private val correctors =
    Executors.newCachedThreadPool { Thread(it, "dictation-correction").apply { isDaemon = true } }
  /** Stops recordings: releasing the microphone takes a while. */
  private val stopper =
    Executors.newSingleThreadExecutor { Thread(it, "dictation-stop").apply { isDaemon = true } }
  private val tones =
    ProgressTonePlayer(
      DefaultProgressToneProvider(),
      { tone -> pipeline.returnFeedback(EVENT_ID_UNTRACKED, tone.tone) },
      { WORK_TONES_MS },
      {},
    )
  private var phase = Phase.IDLE
  private var field: AccessibilityNodeInfoCompat? = null
  /** When recording started, and when speech was last heard, for stopping after silence. */
  @Volatile private var recordingStartedAt = 0L
  @Volatile private var lastSpeechAt = 0L
  /** Whether speech was heard since recording started. */
  @Volatile private var speechHeard = false
  /** Tenths of a second that sounded like speech since the start chime, counted while recording. */
  @Volatile private var speechTenths = 0
  private val autoStop =
    object : Runnable {
      override fun run() {
        if (phase != Phase.RECORDING) return
        val wait = silenceLimitMs(onText != null, speechHeard, DictationSettings.autoStopMs(prefs))
        if (wait <= 0) return
        val silent = SystemClock.elapsedRealtime() - lastSpeechAt
        if (silent >= wait) stopRecording() else handler.postDelayed(this, minOf(wait - silent, AUTO_STOP_CHECK_MS))
      }
    }
  /** Gets the text instead of a field, for [listen], or null. */
  private var onText: ((String?) -> Unit)? = null
  /** Whether the text for [listen] is corrected when Correct dictation with AI is on. */
  private var listenCorrects = true
  /**
   * Whether [listen] is for Start voice editing, which listens again and again: nothing recognized
   * isn't said, and no stop chime plays when no speech was heard.
   */
  private var listenSession = false
  /** The error that ended the last [listen] without text, or 0. */
  var lastListenError = 0
    private set

  init {
    SandflyDictation.instance = this
  }
  private var recognition = Recognition.ANDROID
  /**
   * The keyboard's language, which a dictation into a field recognizes instead of the phone's, as
   * the keyboard's own voice typing does; null for the phone's.
   */
  private var language: Locale? = null
  private var capture: AudioCapture? = null
  private var continuous: ContinuousRecognition? = null
  @Volatile private var transcriber: SpeechTranscriber? = null
  /** The Rambler live transcription session of the dictation being recorded, if any. */
  private var live: RamblerLive? = null
  /** The stop chime while it waits for Audio output routing, or null. */
  private var pendingChime: Runnable? = null
  /** Counts dictations, so that the result of one that was given up on is ignored. */
  private var generation = 0
  /** Types the recognized text when the correction takes too long, or null when none waits. */
  private var giveUp: Runnable? = null
  /**
   * When Dictate last started and finished typing text that it spoke, in uptime milliseconds, for
   * [typedSpokenText].
   */
  @Volatile private var spokenTypingStart = NEVER
  @Volatile private var spokenTypingEnd = NEVER

  /**
   * Starts recording for text to type into [node], or stops recording when it is on. While a
   * correction is awaited, types the recognized text at once instead.
   */
  fun start(node: AccessibilityNodeInfoCompat?): Boolean {
    when (phase) {
      Phase.RECORDING -> {
        stopRecording()
        return true
      }
      Phase.WORKING -> {
        giveUp?.let {
          handler.removeCallbacks(it)
          it.run()
        }
        return true
      }
      Phase.IDLE -> {}
    }
    if (node == null || Role.getRole(node) != Role.ROLE_EDIT_TEXT) {
      speak(service.getString(R.string.not_editable))
      return false
    }
    if (
      ContextCompat.checkSelfPermission(service, Manifest.permission.RECORD_AUDIO) !=
        PackageManager.PERMISSION_GRANTED
    ) {
      PermissionUtils.requestPermissions(service, Manifest.permission.RECORD_AUDIO)
      return false
    }
    val keyboard = DictationSettings.keyboardLanguage(service)
    val languages = DictationSettings.languages(prefs)
    language = DictationSettings.fieldLanguage(keyboard, languages, Locale.getDefault())
    val used = DictationSettings.effectiveRecognition(service, prefs, skip(node), spokenLanguage())
    LogUtils.i(
      TAG,
      "Dictating with %s in %s, %s (keyboard %s)",
      used,
      spokenLanguage().toLanguageTag(),
      when (language) {
        null -> "the phone's language"
        keyboard -> "the keyboard's language"
        else -> "the Dictation language"
      },
      keyboard?.toLanguageTag() ?: "none or the phone's",
    )
    if (!startRecording(used)) {
      speak(service.getString(R.string.dictation_unavailable))
      return false
    }
    field = node
    listenSession = false
    phase = Phase.RECORDING
    pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.sound(R.raw.chime_up))
    // Speech would be recorded with the user's.
    pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.speech(SILENCE))
    return true
  }

  /**
   * Starts recording for text to give to [callback] instead of typing it, or stops recording when
   * it is on, as [start] does for a field. Recording also stops after a pause in speech, or when
   * nothing is said; Auto stop after silence applies to Dictate only. [callback] gets the
   * recognized and, when that is on and [correct] is true, corrected text, or null when nothing was
   * recognized or recording could not start; [lastListenError] then tells which. With [session],
   * for Start voice editing, nothing recognized isn't said, the start chime plays only with
   * [startChime], and the stop chime only when speech was heard.
   */
  fun listen(
    correct: Boolean = true,
    session: Boolean = false,
    startChime: Boolean = true,
    callback: (String?) -> Unit,
  ): Boolean {
    lastListenError = 0
    if (phase != Phase.IDLE) {
      // A dictation into a field goes on; an earlier listen stops. Either way this caller is
      // answered, or it would wait for good.
      if (onText != null) start(null)
      callback(null)
      return false
    }
    if (
      ContextCompat.checkSelfPermission(service, Manifest.permission.RECORD_AUDIO) !=
        PackageManager.PERMISSION_GRANTED
    ) {
      PermissionUtils.requestPermissions(service, Manifest.permission.RECORD_AUDIO)
      callback(null)
      return false
    }
    field = null
    onText = callback
    listenCorrects = correct
    listenSession = session
    // Voice commands and questions are in the phone's language.
    language = null
    if (!startRecording(DictationSettings.effectiveRecognition(service, prefs))) {
      onText = null
      listenSession = false
      speak(service.getString(R.string.dictation_unavailable))
      callback(null)
      return false
    }
    phase = Phase.RECORDING
    if (!session || startChime) {
      pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.sound(R.raw.chime_up))
    }
    pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.speech(SILENCE))
    return true
  }

  /**
   * Stops [listen] and drops what was recorded, without giving it to the callback, as when voice
   * editing ends. Does nothing while a dictation into a field goes on.
   */
  fun cancelListen() {
    if (phase == Phase.IDLE || onText == null) return
    generation++
    giveUp?.let { handler.removeCallbacks(it) }
    continuous?.cancel()
    continuous = null
    capture?.let { stopCapture(it) }
    capture = null
    live?.cancel()
    live = null
    transcriber?.cancel()
    onText = null
    finish()
    listenSession = false
  }

  /**
   * Plays the stop chime, unless [listen] for voice editing heard no speech. While Audio output
   * routing steps aside for another app's recording, such as Google's speech recognition, the chime
   * waits until routing is set up again, or it would move to another output while it plays.
   */
  private fun stopChime() {
    if (listenSession && !speechHeard) return
    val chime =
      object : Runnable {
        override fun run() {
          if (pendingChime !== this) return
          pendingChime = null
          pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.sound(R.raw.chime_down))
        }
      }
    pendingChime = chime
    AudioDeviceRouter.instance?.afterVoiceInput(STOP_CHIME_WAIT_MS, chime) ?: chime.run()
  }

  /**
   * Stops [recorder] on [stopper], and gives [then] what it recorded on the main thread, once the
   * microphone is released.
   */
  private fun stopCapture(recorder: AudioCapture, then: ((ByteArray) -> Unit)? = null) {
    val stop = Runnable {
      val pcm = recorder.stop()
      if (then != null) handler.post { then(pcm) }
    }
    try {
      stopper.execute(stop)
    } catch (e: RejectedExecutionException) {
      stop.run()
    }
  }

  /** Whether a dictation or [listen] is recording, or recognizing what it recorded. */
  val isActive: Boolean
    get() = phase != Phase.IDLE

  /** Whether [listen] is recording, or recognizing what it recorded. */
  val isListening: Boolean
    get() = phase != Phase.IDLE && onText != null

  /** Stops recording a dictation into a field, as when the key held for it is released. */
  fun stopFieldRecording() {
    if (phase == Phase.RECORDING && onText == null) stopRecording()
  }

  /**
   * A dictated password stays on the phone, so Rambler, which sends the audio to Gemini, isn't used
   * for one.
   */
  private fun skip(node: AccessibilityNodeInfoCompat?): Set<Recognition> =
    if (node?.isPassword == true) setOf(Recognition.RAMBLER) else emptySet()

  /**
   * The language hints Rambler gets from Dictation languages. Voice commands get none, as they are
   * in the phone's language.
   */
  private fun ramblerHints(): List<String> {
    if (onText != null && !listenCorrects) return emptyList()
    val locales = service.resources.configuration.locales
    return DictationLanguages.ramblerHints(
      DictationSettings.languages(prefs),
      List(locales.size()) { locales[it] },
    )
  }

  /**
   * The languages Google on-device speech recognition switches among, from Dictation languages and
   * its downloaded language packs. Voice commands get none, as they are in the phone's language.
   */
  private fun googleSwitchLanguages(): List<String> {
    if (onText != null && !listenCorrects) return emptyList()
    val installed = GoogleSpeechLanguages.installedLanguages() ?: return emptyList()
    val locales = service.resources.configuration.locales
    return DictationLanguages.googleSwitchLanguages(
      DictationSettings.languages(prefs),
      installed,
      spokenLanguage(),
      List(locales.size()) { locales[it] },
    )
  }

  /**
   * The languages Whisper detects the speech's language among, from Dictation languages. Voice
   * commands get none, as they are in the phone's language.
   */
  private fun whisperCandidates(): List<String> {
    if (onText != null && !listenCorrects) return emptyList()
    return WhisperLanguages.candidates(DictationSettings.languages(prefs))
  }

  /** Starts recording for [used]. Returns false when it can't. */
  private fun startRecording(used: Recognition): Boolean {
    // The last stop chime plays before the start chime, and isn't recorded.
    pendingChime?.run()
    recognition = used
    // Silence counts from the start too, so that recording stops when nothing is said.
    recordingStartedAt = SystemClock.elapsedRealtime()
    lastSpeechAt = recordingStartedAt
    speechHeard = false
    speechTenths = 0
    handler.removeCallbacks(autoStop)
    if (silenceLimitMs(onText != null, false, DictationSettings.autoStopMs(prefs)) > 0) {
      handler.postDelayed(autoStop, AUTO_STOP_CHECK_MS)
    }
    if (used == Recognition.GOOGLE || used == Recognition.ANDROID) {
      val request = generation
      val component = if (used == Recognition.GOOGLE) DictationSettings.GOOGLE_SERVICE else null
      val recognizer =
        ContinuousRecognition(
          service,
          component,
          onDone = { text -> if (request == generation) recognized(text, cleaned = false) },
          onFailed = { error -> if (request == generation) recognitionFailed(used, error) },
          onSpeech = ::heardSpeech,
          // Listening ends at a pause; starting again would play the recognizer's start sound.
          once = onText != null,
          // Google's recognizer reports that sound as speech, so its restarted parts are filtered.
          filtersOwnSound = DictationSettings.usesGoogleService(service, component),
          punctuation = DictationSettings.punctuation(prefs),
          blockOffensiveWords = DictationSettings.blocksOffensiveWords(prefs),
          language = language,
          switchLanguages = if (used == Recognition.GOOGLE) googleSwitchLanguages() else emptyList(),
        )
      if (!recognizer.start()) return false
      continuous = recognizer
      return true
    }
    // Rambler live transcription transcribes while the user speaks.
    val session =
      if (used == Recognition.RAMBLER && DictationSettings.ramblerLive(prefs)) {
        RamblerLive(
            DictationSettings.ramblerKey(prefs),
            onSpeech = ::transcribedSpeech,
            languages = ramblerHints(),
          )
          .also { it.start() }
      } else {
        null
      }
    val recorder =
      AudioCapture(
        onLimit = { handler.post { if (phase == Phase.RECORDING) stopRecording() } },
        onChunk = session?.let { live -> { pcm -> live.send(pcm) } },
        onSpeech = ::heardSpeech,
        ignoreSpeechMs = CHIME_MS,
      )
    if (!recorder.start()) {
      session?.cancel()
      return false
    }
    capture = recorder
    live = session
    return true
  }

  private fun heardSpeech() {
    val now = SystemClock.elapsedRealtime()
    lastSpeechAt = now
    // The start chime isn't speech.
    if (now - recordingStartedAt >= CHIME_MS) {
      speechHeard = true
      speechTenths++
    }
  }

  /**
   * Rambler live transcription sent text while recording: speech, even when the microphone level
   * was too low for [AudioCapture] to count it.
   */
  private fun transcribedSpeech() {
    val now = SystemClock.elapsedRealtime()
    if (now - recordingStartedAt < CHIME_MS) return
    lastSpeechAt = now
    speechHeard = true
    // So that Whisper still runs when the session's text isn't used.
    if (speechTenths < MIN_SPEECH_TENTHS) speechTenths = MIN_SPEECH_TENTHS
  }

  private fun stopRecording() {
    handler.removeCallbacks(autoStop)
    val spoken = speechTenths >= MIN_SPEECH_TENTHS
    val speech = capture?.speechRange()
    val levels = capture?.levels()
    LogUtils.i(
      TAG,
      "Recording stopped after %d ms with %s: speech %d tenths, last %d ms ago, loudest %s, noise %s",
      SystemClock.elapsedRealtime() - recordingStartedAt,
      recognition,
      speechTenths,
      SystemClock.elapsedRealtime() - lastSpeechAt,
      levels?.first,
      levels?.second,
    )
    phase = Phase.WORKING
    pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.speech(UNSILENCE))
    continuous?.let {
      continuous = null
      it.stop()
      stopChime()
      return
    }
    val recorder = capture
    capture = null
    val request = ++generation
    if (recorder == null) {
      stopChime()
      recordingStopped(request, ByteArray(0), spoken, speech)
      return
    }
    // The stop chime plays once the microphone is released: until then it would play on the output
    // used while recording.
    stopCapture(recorder) { pcm ->
      if (request != generation) return@stopCapture
      stopChime()
      recordingStopped(request, pcm, spoken, speech)
    }
  }

  /**
   * Recognizes [pcm], recorded for dictation [request]. [spoken] is whether it had any speech in
   * it, and [speech] the bytes it was in.
   */
  private fun recordingStopped(request: Int, pcm: ByteArray, spoken: Boolean, speech: IntRange?) {
    if (!AudioCapture.hasSpeechLength(pcm)) {
      live?.cancel()
      live = null
      recognized("", cleaned = false)
      return
    }
    val used = recognition
    val locale = spokenLanguage()
    tones.play(/* playTone= */ true, /* delayPlayTone= */ true)
    live?.let { session ->
      live = null
      session.finish { text ->
        if (request != generation) return@finish
        if (text != null) {
          tones.stop()
          recognized(text, cleaned = true)
        } else {
          // The session failed: the whole recording goes the usual way.
          LogUtils.w(TAG, "Live transcription failed, sending the recording")
          transcribeRecording(request, used, pcm, spoken, speech, locale)
        }
      }
      return
    }
    transcribeRecording(request, used, pcm, spoken, speech, locale)
  }

  /**
   * Recognizes [pcm] on the worker thread, then types it, unless a newer dictation started.
   * [spoken] is whether the recording had any speech in it, [speech] the bytes it was in, and
   * [locale] its language.
   */
  private fun transcribeRecording(
    request: Int,
    used: Recognition,
    pcm: ByteArray,
    spoken: Boolean,
    speech: IntRange?,
    locale: Locale,
  ) {
    val hints = ramblerHints()
    val candidates = whisperCandidates()
    worker.execute {
      val result =
        try {
          transcribe(used, pcm, spoken, speech, locale, hints, candidates)
        } catch (e: Exception) {
          LogUtils.e(TAG, "Transcription failed: %s", e)
          null
        } catch (e: OutOfMemoryError) {
          LogUtils.e(TAG, "Transcription failed: %s", e)
          null
        }
      handler.post {
        if (request != generation) return@post
        tones.stop()
        if (result == null) {
          finish()
          speak(service.getString(R.string.dictation_transcription_failed))
          if (onText != null) lastListenError = SandflyDictation.LISTEN_TRANSCRIPTION_FAILED
          deliver(null)
        } else {
          recognized(result.first, cleaned = result.second)
        }
      }
    }
  }

  /**
   * Recognizes the speech in [pcm] with [used], or on the phone when Rambler fails: with GigaAM for
   * Russian when a GigaAM model is downloaded, else with Parakeet for its languages when a Parakeet
   * model is downloaded, else with Whisper. Returns the text and whether it is already cleaned up,
   * or null when it couldn't be recognized. None runs when [spoken] is false, and each is given
   * only the audio around [speech]: Whisper makes up text for silence. Whisper is told the speech
   * is in [locale]'s language, or detects it among [candidates], and Rambler gets [hints].
   */
  private fun transcribe(
    used: Recognition,
    pcm: ByteArray,
    spoken: Boolean,
    speech: IntRange?,
    locale: Locale,
    hints: List<String>,
    candidates: List<String>,
  ): Pair<String, Boolean>? {
    if (used == Recognition.RAMBLER) {
      try {
        val keys = GeminiApiKey.effectiveKeys(prefs, BuildConfig.GEMINI_API_KEY)
        return ApiKeyPool.runWithKeys(
          AiProvider.GEMINI.id,
          keys,
          DictationRequests.RAMBLER_MODEL,
          ::rateLimitBody,
        ) { key ->
          DictationRequests.transcribe(key, AudioCapture.toWav(pcm), hints)
        } to true
      } catch (e: IOException) {
        LogUtils.w(TAG, "Rambler failed: %s", e)
      }
    }
    if (!spoken) {
      LogUtils.i(TAG, "No speech recorded, so it isn't transcribed on the phone")
      return "" to false
    }
    val models = WhisperModels.get(service)
    val gigaam =
      if (used == Recognition.WHISPER || used == Recognition.PARAKEET) null
      else DictationSettings.gigaamFile(service, locale)
    val parakeet =
      if (used == Recognition.WHISPER || gigaam != null) null
      else DictationSettings.parakeetModel(service, locale)
    val keepMs = ModelRetention.keepLoadedMs(prefs)
    val engine =
      (if (gigaam != null) {
        WhisperEngines.gigaamTranscriber(service, gigaam, keepMs)
      } else if (parakeet != null) {
        WhisperEngines.parakeetTranscriber(service, models.parakeetFiles(parakeet), keepMs)
      } else {
        val whisper = models.activeWhisper() ?: return null
        WhisperEngines.transcriber(
          service,
          whisper.file,
          DictationSettings.whisperOnGpu(prefs),
          installKey(),
          whisper.shortContext,
          keepMs,
        )
      }) ?: return null
    transcriber = engine
    try {
      val audio = AudioCapture.trim(pcm, speech, WHISPER_LEAD_MS, WHISPER_TAIL_MS)
      return engine
        .transcribe(AudioCapture.toFloats(audio), WhisperLanguages.code(locale), candidates)
        ?.let { it to false }
    } finally {
      transcriber = null
    }
  }

  /** When this install of SandFly was installed or updated, which tells it from others. */
  private fun installKey(): String =
    try {
      service.packageManager.getPackageInfo(service.packageName, 0).lastUpdateTime.toString()
    } catch (e: PackageManager.NameNotFoundException) {
      ""
    }

  private fun recognitionFailed(used: Recognition, error: Int) {
    continuous = null
    // Without a language pack for the phone's language, the next way of recognizing takes over,
    // while recording is still on.
    if (
      used == Recognition.GOOGLE &&
        phase == Phase.RECORDING &&
        error in LANGUAGE_ERRORS &&
        startRecording(
          DictationSettings.effectiveRecognition(
            service,
            prefs,
            skip(field) + Recognition.GOOGLE,
            spokenLanguage(),
          )
        )
    ) {
      LogUtils.w(
        TAG,
        "Google on-device recognition has no language pack for %s, using %s",
        spokenLanguage().toLanguageTag(),
        recognition,
      )
      return
    }
    // While recording, finish() unsilences speech and plays the stop chime.
    finish()
    if (onText != null) lastListenError = error
    speak(
      service.getString(
        when (error) {
          SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> R.string.voice_commands_no_mic_permissions
          SpeechRecognizer.ERROR_NO_MATCH,
          SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> R.string.dictation_nothing_recognized
          else -> R.string.dictation_unavailable
        }
      )
    )
    deliver(null)
  }

  /**
   * Types [text], recognized from the user's speech, after correcting it when that is on, or gives
   * it to the [listen] callback.
   */
  private fun recognized(text: String, cleaned: Boolean) {
    val target = field
    val heard = text.trim()
    if ((target == null && onText == null) || heard.isEmpty()) {
      finish()
      if (!(onText != null && listenSession)) {
        speak(service.getString(R.string.dictation_nothing_recognized))
      }
      deliver(null)
      return
    }
    // Spoken punctuation from the engines on the phone becomes marks, unless an AI service corrects
    // the text, which does that itself.
    val plain =
      if (target != null && convertsSpokenPunctuation(cleaned)) {
        SpokenPunctuation.convert(heard, spokenLanguage())
      } else {
        heard
      }
    // A dictated password stays on the phone.
    val corrector =
      if (
        cleaned ||
          target?.isPassword == true ||
          (target == null && !listenCorrects) ||
          !DictationSettings.correctsWithAi(service, prefs)
      )
        null
      else DictationSettings.correctingService(service, prefs)
    if (corrector == null) {
      finish()
      type(target, plain)
      return
    }
    val request = ++generation
    val fallback = Runnable {
      if (request != generation) return@Runnable
      generation++
      LogUtils.w(TAG, "No correction in time, typing the recognized text")
      finish()
      speak(service.getString(R.string.dictation_not_corrected))
      type(target, plain)
    }
    giveUp = fallback
    handler.postDelayed(fallback, correctionTimeoutMs(corrector))
    tones.play(/* playTone= */ true, /* delayPlayTone= */ false)
    val instructions =
      prefs.getString(service.getString(R.string.pref_dictation_correction_prompt_key), null)
        ?.takeIf { it.isNotBlank() }
        ?.take(MAX_INSTRUCTIONS)
        ?: DEFAULT_INSTRUCTIONS
    val prompt =
      prompt(
        target?.let { textBeforeCursor(it) }.orEmpty(),
        heard,
        instructions,
        DictationSettings.languages(prefs),
      )
    correctors.execute {
      val start = SystemClock.elapsedRealtime()
      val answer =
        try {
          correct(corrector, prompt).also {
            val ms = SystemClock.elapsedRealtime() - start
            LogUtils.i(TAG, "%s answered in %d ms", corrector, ms)
          }
        } catch (e: Exception) {
          LogUtils.w(TAG, "No correction: %s", e)
          null
        } catch (e: OutOfMemoryError) {
          LogUtils.w(TAG, "No correction: %s", e)
          null
        }
      handler.post {
        if (request != generation) return@post
        generation++
        handler.removeCallbacks(fallback)
        finish()
        AiResponseReport.record(answer)
        val corrected = answer?.let(::cleanUp)
        if (corrected != null && isCorrection(heard, corrected)) {
          type(target, corrected)
        } else {
          if (corrected != null) {
            LogUtils.w(
              TAG,
              "Answer isn't a correction: %d characters for %d",
              corrected.length,
              heard.length,
            )
          }
          speak(service.getString(R.string.dictation_not_corrected))
          type(target, plain)
        }
      }
    }
  }

  private fun rateLimitBody(error: Throwable): String? =
    (error as? DictationRequests.HttpException)?.takeIf { it.code == HTTP_TOO_MANY_REQUESTS }?.errorBody

  /** Asks [corrector], an [AiProvider] id or [DictationSettings.AI_DEVICE], to answer [prompt]. */
  private fun correct(corrector: String, prompt: String): String? {
    if (corrector == DictationSettings.AI_DEVICE) {
      return LocalModelManager.get(service).llm()?.generate(prompt, null)
    }
    val provider = AiProvider.of(corrector) ?: return null
    // SandFly Pro without a licence: the text stays as recognized.
    if (provider == AiProvider.SANDFLY_PRO && provider.apiKey(prefs).isEmpty()) return null
    if (provider == AiProvider.GEMINI) {
      val keys = GeminiApiKey.effectiveKeys(prefs, BuildConfig.GEMINI_API_KEY)
      var failure: IOException? = null
      // The next model is asked when one is busy or slow, as for descriptions.
      for (model in GeminiModel.chain(prefs)) {
        try {
          return ApiKeyPool.runWithKeys(
            AiProvider.GEMINI.id,
            keys,
            model,
            ::rateLimitBody,
          ) { key -> DictationRequests.askGemini(key, model, prompt, GEMINI_TIMEOUT_MS) }
        } catch (e: DictationRequests.HttpException) {
          if (e.code != HTTP_TOO_MANY_REQUESTS && e.code != HTTP_UNAVAILABLE) throw e
          failure = e
        } catch (e: SocketTimeoutException) {
          failure = e
        }
        LogUtils.w(TAG, "%s gave no correction: %s", model, failure)
      }
      throw failure ?: IOException("No Gemini model")
    }
    val model = provider.model(prefs)
    val address = AiService.chatUrl(provider.addressOf(prefs))
    return ApiKeyPool.runWithKeys(
      provider.id,
      provider.apiKeys(prefs),
      model,
      ::rateLimitBody,
    ) { key -> DictationRequests.askChat(address, key, model, prompt) }
  }

  private fun correctionTimeoutMs(corrector: String): Long =
    if (corrector == DictationSettings.AI_DEVICE) DEVICE_CORRECTION_TIMEOUT_MS else CORRECTION_TIMEOUT_MS

  private fun finish() {
    // Recognition can end by itself while recording, such as Google's after a pause.
    if (phase == Phase.RECORDING) {
      handler.removeCallbacks(autoStop)
      continuous = null
      pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.speech(UNSILENCE))
      stopChime()
    }
    // For the next dictation: a language pack downloaded since the last one is used from then on.
    if (phase != Phase.IDLE) GoogleSpeechLanguages.refresh(service)
    phase = Phase.IDLE
    giveUp = null
    tones.stop()
  }

  /** Stops recording and drops what was recorded, as when SandFly turns off. */
  fun shutdown() {
    generation++
    giveUp?.let { handler.removeCallbacks(it) }
    continuous?.cancel()
    continuous = null
    capture?.let { stopCapture(it) }
    capture = null
    pendingChime = null
    live?.cancel()
    live = null
    transcriber?.cancel()
    if (phase == Phase.RECORDING) pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.speech(UNSILENCE))
    // Not finish()'s chime and unsilencing, as SandFly is turning off.
    phase = Phase.IDLE
    field = null
    deliver(null)
    finish()
    worker.shutdown()
    correctors.shutdown()
    stopper.shutdown()
    if (SandflyDictation.instance === this) SandflyDictation.instance = null
  }

  /** Gives [text] to the [listen] callback, if one waits. */
  private fun deliver(text: String?) {
    val callback = onText ?: return
    onText = null
    listenSession = false
    callback(text)
  }

  /** The language the speech is in: the keyboard's for a dictation into a field, or the phone's. */
  private fun spokenLanguage(): Locale = language ?: Locale.getDefault()

  /**
   * Whether Convert spoken punctuation applies to recognized text that isn't [cleaned] up already:
   * text from Whisper, GigaAM or Parakeet, also after Rambler failed, but not text from Google's
   * or Android's speech recognition.
   */
  private fun convertsSpokenPunctuation(cleaned: Boolean): Boolean =
    !cleaned &&
      recognition != Recognition.GOOGLE &&
      recognition != Recognition.ANDROID &&
      DictationSettings.convertsSpokenPunctuation(prefs)

  /**
   * Types [text] at the cursor of [target], with the spaces it needs beside the text around it, or
   * gives it to the [listen] callback.
   */
  private fun type(target: AccessibilityNodeInfoCompat?, text: String) {
    field = null
    if (target == null) {
      deliver(text.ifEmpty { null })
      return
    }
    if (text.isEmpty()) return
    val start = SystemClock.uptimeMillis()
    if (!target.refresh()) {
      speak(service.getString(R.string.dictation_field_gone))
      return
    }
    val typed = spaced(textBeforeCursor(target), text, textAfterCursor(target))
    // The braille keyboard keeps the braille being typed apart from the field's text, so text for
    // the field it types into goes through it.
    if (
      !(target.isFocused && service.typeWithBrailleKeyboard(typed)) &&
        !pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.edit(target, INSERT).setText(typed))
    ) {
      speak(service.getString(R.string.dictation_field_gone))
      return
    }
    // A dictated password isn't spoken.
    if (!DictationSettings.speaksText(prefs) || target.isPassword) return
    // The field's text change events come after this, and are left unspoken.
    spokenTypingStart = start
    spokenTypingEnd = SystemClock.uptimeMillis()
    pipeline.returnFeedback(
      EVENT_ID_UNTRACKED,
      Feedback.speech(
          text,
          SpeakOptions.create()
            .setQueueMode(SpeechController.QUEUE_MODE_QUEUE)
            .setFlags(FeedbackItem.FLAG_FORCE_FEEDBACK_ALL),
        )
        .setDelayMs(SPEECH_DELAY_MS),
    )
  }

  /**
   * Whether a text change at [eventTime], in uptime milliseconds, came from the last text typed
   * with Speak dictated text on.
   */
  fun typedSpokenText(eventTime: Long): Boolean =
    isTypingChange(eventTime, spokenTypingStart, spokenTypingEnd)

  private fun speak(text: String) {
    pipeline.returnFeedback(
      EVENT_ID_UNTRACKED,
      Feedback.speech(
          text,
          SpeakOptions.create()
            .setFlags(FeedbackItem.FLAG_NO_HISTORY or FeedbackItem.FLAG_FORCE_FEEDBACK_ALL),
        )
        // After speech is no longer silenced for recording, as voice commands do.
        .setDelayMs(SPEECH_DELAY_MS),
    )
  }

  internal companion object {
    private const val TAG = "AiDictation"
    /** How often stopping after silence checks, at most. */
    private const val AUTO_STOP_CHECK_MS = 250L
    /** Speech input for [listen] stops after a pause this long once speech was heard. */
    const val LISTEN_PAUSE_MS = 2_000L
    /** Speech input for [listen] stops when nothing is said for this long from the start. */
    const val LISTEN_NOTHING_SAID_MS = 8_000L
    /** Sound this soon after recording starts is the start chime, not speech. */
    private const val CHIME_MS = 600L
    /** How long the stop chime waits at most for Audio output routing to be set up again. */
    private const val STOP_CHIME_WAIT_MS = 500L
    /** Tenths of a second of speech a recording needs before it is transcribed on the phone. */
    private const val MIN_SPEECH_TENTHS = 2
    /**
     * Audio kept before the first and after the last sound like speech for Whisper, for the quiet
     * start and end of words that aren't loud enough to count as speech.
     */
    private const val WHISPER_LEAD_MS = 400L
    private const val WHISPER_TAIL_MS = 600L
    /** How long progress tones play while speech is recognized or corrected. */
    private const val WORK_TONES_MS = 10 * 60_000L
    private const val HTTP_TOO_MANY_REQUESTS = 429
    private const val HTTP_UNAVAILABLE = 503
    /** SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED and ERROR_LANGUAGE_UNAVAILABLE. */
    private val LANGUAGE_ERRORS = setOf(12, 13)
    /** How much of the text before the cursor the AI service gets, for context. */
    private const val CONTEXT_CHARACTERS = 300
    /** The recognized text is typed when the correction takes longer than this. */
    private const val CORRECTION_TIMEOUT_MS = 20_000L
    /** How long each Gemini model gets, so that the next can answer before the correction times out. */
    private const val GEMINI_TIMEOUT_MS = 10_000
    /** A model on the phone is slower than one in the cloud. */
    private const val DEVICE_CORRECTION_TIMEOUT_MS = 60_000L
    private const val SPEECH_DELAY_MS = 100
    /** Far in the past, without overflowing when [TYPING_CHANGE_MS] is added. */
    private const val NEVER = Long.MIN_VALUE / 2
    /** How long after typing the field's text change events still come from it. */
    const val TYPING_CHANGE_MS = 1_000L

    /**
     * Whether a text change at [eventTime] came from typing that ran from [start] to [end]: during
     * it or up to [TYPING_CHANGE_MS] after it.
     */
    fun isTypingChange(eventTime: Long, start: Long, end: Long): Boolean =
      eventTime >= start && eventTime <= end + TYPING_CHANGE_MS

    /**
     * How long silence lasts before recording stops by itself, or 0 for never: for [listen], a
     * pause after speech or a longer wait for any; for Dictate, Auto stop after silence, [setting].
     */
    fun silenceLimitMs(listening: Boolean, speechHeard: Boolean, setting: Long): Long =
      when {
        !listening -> setting
        speechHeard -> LISTEN_PAUSE_MS
        else -> LISTEN_NOTHING_SAID_MS
      }

    fun textBeforeCursor(node: AccessibilityNodeInfoCompat): String {
      if (node.isShowingHintText || AccessibilityNodeInfoUtils.isEmptyEditTextRegardlessOfHint(node)) return ""
      val text = node.text?.toString() ?: return ""
      return text.substring(0, insertedAt(node, text).first)
    }

    fun textAfterCursor(node: AccessibilityNodeInfoCompat): String {
      if (node.isShowingHintText || AccessibilityNodeInfoUtils.isEmptyEditTextRegardlessOfHint(node)) return ""
      val text = node.text?.toString() ?: return ""
      return text.substring(insertedAt(node, text).second)
    }

    /**
     * The part of [text] that typed text replaces, as TextEditActor.insert takes it: the
     * selection, or the start of the field when it reports no cursor, as a field without input
     * focus can.
     */
    private fun insertedAt(node: AccessibilityNodeInfoCompat, text: String): Pair<Int, Int> {
      val selection = AccessibilityNodeInfoUtils.getSelectionIndexesSafe(node)
      return minOf(selection.first, text.length) to minOf(selection.second, text.length)
    }

    /** [text] with a space before it and after it where the text around it needs one. */
    fun spaced(before: String, text: String, after: String): String {
      val leading =
        before.isNotEmpty() &&
          !before.last().isWhitespace() &&
          before.last() !in OPENING &&
          text.first() !in CLOSING
      val trailing = after.isNotEmpty() && after.first().isLetterOrDigit()
      return (if (leading) " " else "") + text + (if (trailing) " " else "")
    }

    /**
     * Whether [answer] is a correction of [heard], not something else, such as an answer to it or
     * an explanation, which would be much longer. A spoken list has a line for each item, so the
     * answer can have as many lines as [heard] has words.
     */
    fun isCorrection(heard: String, answer: String): Boolean =
      answer.isNotEmpty() &&
        answer.length <= heard.length * 2 + 40 &&
        answer.lines().count { it.isNotBlank() } <= maxOf(3, heard.trim().split(WHITESPACE).size)

    private val WHITESPACE = Regex("\\s+")

    /**
     * Asks for the cleanup that Gboard's Rambler does on Google's servers: filler words and false
     * starts removed, self-corrections resolved, and punctuation, numbers and lists formatted.
     */
    /**
     * Asks a model to correct [heard], typed after [before], following [instructions]: the
     * Correction prompt setting, or [DEFAULT_INSTRUCTIONS]. [languages] are Dictation languages.
     */
    fun prompt(
      before: String,
      heard: String,
      instructions: String = DEFAULT_INSTRUCTIONS,
      languages: Set<String> = emptySet(),
    ): String =
      instructions.trim() +
        "\n\n" +
        DictationLanguages.correctionNote(languages).let { if (it.isEmpty()) "" else "$it\n\n" } +
        "Text already in the field before the cursor, for context only:\n" +
        "\"\"\"${quoted(before.takeLast(CONTEXT_CHARACTERS))}\"\"\"\n\n" +
        "Recognized speech:\n\"\"\"${quoted(heard)}\"\"\""

    /** What the model is asked to do with recognized speech, unless the user wrote their own. */
    const val DEFAULT_INSTRUCTIONS =
      "The text below came from speech recognition and will be typed into a text field. " +
        "Clean it up as a careful typist would:\n" +
        "- Remove filler words (such as \"um\", \"uh\", \"like\", \"you know\"), stutters, " +
        "repeated words and false starts.\n" +
        "- Where the speaker corrects themselves, keep only the correction: \"meet at two, no, " +
        "three\" becomes \"meet at three\".\n" +
        "- Add punctuation and capital letters, and correct words that speech recognition " +
        "probably misheard.\n" +
        "- Turn spoken punctuation, such as \"comma\" or \"new line\", into the marks.\n" +
        "- Write numbers, times, dates and amounts as digits where that is usual, and a spoken " +
        "list as a list.\n" +
        "Keep the speaker's meaning, wording and language otherwise. Don't answer, add to or " +
        "explain it. Reply with the cleaned-up text only."

    /** The most of the Correction prompt setting that is sent. */
    private const val MAX_INSTRUCTIONS = 4_000

    /** Text that can't end the triple quotes around it. */
    private fun quoted(text: String): String = text.replace("\"\"\"", "'''")

    /** Removes the triple quotes or code fence that a model put around its answer. */
    fun cleanUp(answer: String): String {
      var text = answer.trim()
      if (text.startsWith("```")) {
        text = text.removePrefix("```").substringAfter('\n', text.removePrefix("```"))
        text = text.removeSuffix("```").trim()
      }
      if (text.startsWith("\"\"\"") && text.endsWith("\"\"\"") && text.length >= 6) {
        text = text.substring(3, text.length - 3).trim()
      }
      return text
    }

    private const val OPENING = "([{\"“‘«¿¡"
    private const val CLOSING = ".,;:!?)]}…'’”»\n"
  }
}
