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

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.util.Locale

/**
 * Android speech recognition that goes on until [stop]: each time the recognizer ends after a
 * pause, its text is kept and it starts again. [onDone] gets all the text, on the main thread, once
 * [stop] is called and the last part is recognized; [onFailed] gets the error that ended it early.
 * With [once], recognition ends when the recognizer ends after a pause, and [onDone] gets its text.
 *
 * A restarted part begins with the recognizer's own start sound, which some recognizers report as
 * the beginning of speech. With [filtersOwnSound], [onSpeech] is not called for the start and end of
 * speech that fall within [OWN_SOUND_MS] of a restart, so those sounds don't restart the caller's
 * silence timeout. The first part is never filtered, because the caller starts it on purpose.
 */
internal class ContinuousRecognition(
  private val context: Context,
  /** The recognition service to use, or null for the one chosen in Android's settings. */
  private val service: ComponentName?,
  private val onDone: (String) -> Unit,
  private val onFailed: (Int) -> Unit,
  /** Runs on the main thread whenever the recognizer hears speech. */
  private val onSpeech: () -> Unit = {},
  /** Whether recognition ends at the first pause instead of starting again. */
  private val once: Boolean = false,
  /** Whether to ignore a restarted recognizer's own start sound as speech. */
  private val filtersOwnSound: Boolean = false,
  /** Whether [service] adds punctuation and capital letters. */
  private val punctuation: Boolean = true,
  /** Whether [service] masks offensive words. */
  private val blockOffensiveWords: Boolean = true,
  /**
   * The language to recognize instead of the phone's, such as the keyboard's, or null. Without it,
   * the recognizer chosen in Android's settings uses its own language.
   */
  private val language: Locale? = null,
  /**
   * The languages, as language tags with [language]'s first, that [service] may switch among while
   * it recognizes speech, or empty for none. Used on Android 14 and later.
   */
  private val switchLanguages: List<String> = emptyList(),
) : RecognitionListener {
  private var recognizer: SpeechRecognizer? = null
  private val parts = mutableListOf<String>()
  private var stopping = false
  private var finished = false
  /** When the part being recognized was started, to tell its own sounds from speech. */
  private var partStartedAt = 0L
  private val handler = Handler(Looper.getMainLooper())
  /** Errors since the last result, so that a recognizer that keeps failing isn't restarted forever. */
  private var errors = 0
  /** When listening last started, and the parts in a row that ended at once without any text. */
  private var listenedAt = 0L
  private var emptyParts = 0
  private val listenAgain = Runnable { if (!finished && !stopping) listen(newPart = false) }

  /** Starts recognizing. Returns false when Android has no speech recognition. */
  fun start(): Boolean {
    if (service == null && !SpeechRecognizer.isRecognitionAvailable(context)) return false
    recognizer =
      try {
        SpeechRecognizer.createSpeechRecognizer(context, service)
      } catch (e: RuntimeException) {
        LogUtils.w(TAG, "No speech recognizer: %s", e)
        return false
      }.also { it.setRecognitionListener(this) }
    if (switchesLanguages()) LogUtils.i(TAG, "Language switch among %s", switchLanguages)
    listen(newPart = false)
    return true
  }

  /**
   * Starts listening. Only a new part, [newPart] true, opens its own-sound window; the first part
   * and a retry over a running part don't, so their speech events are reported as they are.
   */
  private fun listen(newPart: Boolean) {
    listenedAt = SystemClock.elapsedRealtime()
    if (newPart) partStartedAt = listenedAt
    val pause = if (once) ONCE_PAUSE_MS else PAUSE_MS
    val intent =
      Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        .putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
        .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        .putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        // Asks for the pause before the recognizer ends; not every recognizer follows it.
        .putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, pause)
        .putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, pause)
    if (service != null) {
      // On the phone, with punctuation and capital letters where the recognizer can add them.
      intent
        .putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
        .putExtra(RecognizerIntent.EXTRA_LANGUAGE, (language ?: Locale.getDefault()).toLanguageTag())
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        if (punctuation) {
          intent.putExtra(
            RecognizerIntent.EXTRA_ENABLE_FORMATTING,
            RecognizerIntent.FORMATTING_OPTIMIZE_QUALITY,
          )
        }
        intent.putExtra(RecognizerIntent.EXTRA_MASK_OFFENSIVE_WORDS, blockOffensiveWords)
      }
      if (switchesLanguages()) {
        // Google's recognizer switches only on the phone, with EXTRA_PREFER_OFFLINE.
        intent
          .putExtra(
            RecognizerIntent.EXTRA_ENABLE_LANGUAGE_SWITCH,
            RecognizerIntent.LANGUAGE_SWITCH_BALANCED,
          )
          .putStringArrayListExtra(
            RecognizerIntent.EXTRA_LANGUAGE_SWITCH_ALLOWED_LANGUAGES,
            ArrayList(switchLanguages),
          )
      }
    } else if (language != null) {
      intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, language.toLanguageTag())
    }
    if (!once && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      // One listening session with results for each part, so that a recognizer that supports it
      // doesn't play its start sound again after each pause. Others end after a pause as before.
      intent.putExtra(
        RecognizerIntent.EXTRA_SEGMENTED_SESSION,
        RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS,
      )
      if (DictationSettings.usesGoogleService(context, service)) {
        intent.putExtra(
          RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS,
          GOOGLE_SESSION_MS,
        )
        // In a session, Google's recognizer uses its continuous transcription model for the free
        // form model, which types spoken punctuation such as "comma" as words. Its dictation model,
        // the one Gboard's voice typing uses, turns them into the marks.
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, GOOGLE_DICTATION_MODEL)
      } else {
        // Not an int: the Google app then passes the session on to Google's recognizer, but not the
        // session's results, so the text would be lost.
        intent.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, SESSION_MS)
      }
    }
    recognizer?.startListening(intent)
  }

  /** Whether [service] is asked to switch among [switchLanguages]. */
  private fun switchesLanguages(): Boolean =
    service != null &&
      switchLanguages.size > 1 &&
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE

  /** Ends recognition; [onDone] follows once the part spoken last is recognized. */
  fun stop() {
    if (finished || stopping) return
    stopping = true
    handler.removeCallbacks(listenAgain)
    recognizer?.stopListening()
    // Some recognizers say nothing more after they are stopped between parts.
    handler.postDelayed(::finish, STOP_WAIT_MS)
  }

  /** Ends recognition without [onDone]. */
  fun cancel() {
    finished = true
    release()
  }

  private fun finish() {
    if (finished) return
    finished = true
    release()
    onDone(parts.joinToString(" "))
  }

  private fun release() {
    handler.removeCallbacksAndMessages(null)
    recognizer?.setRecognitionListener(null)
    recognizer?.cancel()
    recognizer?.destroy()
    recognizer = null
  }

  /** The partial text of the part being recognized, kept in case the recognizer ends without it. */
  private var partial = ""

  override fun onResults(results: Bundle?) {
    val text =
      results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.trim()
        ?: partial.trim()
    partial = ""
    errors = 0
    if (text.isNotEmpty()) {
      addPart(parts, text)
      onSpeech()
    }
    nextPart(heard = text.isNotEmpty(), SpeechRecognizer.ERROR_NO_MATCH)
  }

  /**
   * Starts the next part after one that ended, with or without text [heard]. A recognizer that ends
   * at once again and again, as when it can't use the microphone or the language, isn't restarted
   * forever: after [MAX_ERRORS] such parts recognition ends, with [error] when there is no text.
   */
  private fun nextPart(heard: Boolean, error: Int) {
    val atOnce = SystemClock.elapsedRealtime() - listenedAt < EMPTY_PART_MS
    emptyParts = if (heard || !atOnce) 0 else emptyParts + 1
    when {
      stopping || once -> finish()
      emptyParts <= MAX_ERRORS -> listen(newPart = true)
      else -> {
        LogUtils.w(TAG, "%d parts ended at once without text, error %d", emptyParts, error)
        if (parts.isNotEmpty()) finish() else fail(error)
      }
    }
  }

  override fun onSegmentResults(segmentResults: Bundle) {
    val text =
      segmentResults.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.trim()
        ?: partial.trim()
    partial = ""
    errors = 0
    if (text.isNotEmpty()) {
      addPart(parts, text)
      onSpeech()
    }
  }

  override fun onEndOfSegmentedSession() {
    if (finished) return
    val heard = partial.isNotBlank()
    if (heard) addPart(parts, partial.trim())
    partial = ""
    nextPart(heard, SpeechRecognizer.ERROR_NO_MATCH)
  }

  override fun onPartialResults(partialResults: Bundle?) {
    partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.let {
      if (it.isNotBlank()) {
        partial = it
        onSpeech()
      }
    }
  }

  override fun onError(error: Int) {
    if (finished) return
    when (error) {
      // Silence: wait for more speech, unless the user has stopped.
      SpeechRecognizer.ERROR_NO_MATCH,
      SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> {
        val heard = partial.isNotBlank()
        if (heard) addPart(parts, partial.trim())
        partial = ""
        nextPart(heard, error)
      }
      SpeechRecognizer.ERROR_RECOGNIZER_BUSY,
      SpeechRecognizer.ERROR_CLIENT ->
        when {
          stopping -> finish()
          ++errors > MAX_ERRORS -> fail(error)
          else -> handler.postDelayed(listenAgain, RETRY_DELAY_MS)
        }
      else -> {
        LogUtils.w(TAG, "Speech recognition error %d", error)
        if (partial.isNotBlank()) addPart(parts, partial.trim())
        partial = ""
        if (parts.isNotEmpty()) finish() else fail(error)
      }
    }
  }

  private fun fail(error: Int) {
    finished = true
    release()
    onFailed(error)
  }

  override fun onReadyForSpeech(params: Bundle?) {}

  /** Whether a speech event now belongs to the start sound of a restarted part. */
  private fun hearsItsOwnSound(): Boolean =
    filtersOwnSound &&
      partStartedAt != 0L &&
      SystemClock.elapsedRealtime() - partStartedAt < OWN_SOUND_MS

  override fun onBeginningOfSpeech() {
    if (!hearsItsOwnSound()) onSpeech()
  }

  override fun onRmsChanged(rmsdB: Float) {}

  override fun onBufferReceived(buffer: ByteArray?) {}

  override fun onEndOfSpeech() {
    if (!hearsItsOwnSound()) onSpeech()
  }

  override fun onEvent(eventType: Int, params: Bundle?) {}

  internal companion object {
    private const val TAG = "ContinuousRecognition"

    /**
     * Adds [text], the text of a part, to [parts]. Some recognizers give each part with the text of
     * all the parts before it; such a part replaces them, so that the earlier text isn't typed again.
     * Words are compared without case and punctuation, as the recognizer can punctuate the earlier
     * text differently the second time. A part that only repeats the earlier text is kept, as the
     * user may have said it again.
     */
    @JvmStatic
    fun addPart(parts: MutableList<String>, text: String) {
      if (parts.isNotEmpty()) {
        val before = words(parts.joinToString(" "))
        val now = words(text)
        if (before.isNotEmpty() && now.size > before.size && now.subList(0, before.size) == before) {
          LogUtils.i(TAG, "Part repeats the %d parts before it; replacing them", parts.size)
          parts.clear()
        }
      }
      parts.add(text)
    }

    /** The words of [text]: its runs of letters and digits, in lower case. */
    private fun words(text: String): List<String> {
      val words = ArrayList<String>()
      val word = StringBuilder()
      var i = 0
      while (i <= text.length) {
        val cp = if (i < text.length) text.codePointAt(i) else ' '.code
        if (Character.isLetterOrDigit(cp)) {
          word.appendCodePoint(Character.toLowerCase(cp))
        } else if (word.isNotEmpty()) {
          words += word.toString()
          word.setLength(0)
        }
        i += if (i < text.length) Character.charCount(cp) else 1
      }
      return words
    }

    private const val PAUSE_MS = 10_000L
    /** The pause that ends recognition [once], as for the other ways of recognizing. */
    private const val ONCE_PAUSE_MS = AiDictation.LISTEN_PAUSE_MS
    // Longer than AudioCapture records, so that only stop() ends the session.
    private const val SESSION_MS = 60 * 60 * 1000L
    /**
     * The longest session Google's recognizer takes, which must be an int. It ignores a long or a
     * longer time, and then ends after each pause. When the time is over, it ends at the next pause.
     */
    private const val GOOGLE_SESSION_MS = 5 * 60 * 1000
    /**
     * The language model that has Google's recognizer use its dictation model in a session, which
     * otherwise uses its continuous transcription model.
     */
    const val GOOGLE_DICTATION_MODEL = "smart_dictation"
    private const val STOP_WAIT_MS = 5_000L
    private const val RETRY_DELAY_MS = 300L
    private const val MAX_ERRORS = 5
    /** A part without text this short ended before anything could be said. */
    private const val EMPTY_PART_MS = 1_000L
    /**
     * A start or end of speech reported this soon after a part is restarted is the recognizer's own
     * start sound rather than the user's voice: Google's recognizer reports that as speech, and it
     * would restart the caller's silence timeout forever.
     */
    private const val OWN_SOUND_MS = 1_000L
  }
}
