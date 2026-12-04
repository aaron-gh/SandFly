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
import android.media.AudioAttributes
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.ParcelFileDescriptor
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import androidx.annotation.RequiresApi
import java.io.File
import java.util.Locale
import java.util.function.Consumer

/**
 * A connection to a speech engine whose calls can't block the main thread for long.
 *
 * TextToSpeech holds a lock while it calls the engine, and [stop] and [speak] return only when the
 * engine has stopped, so an engine that doesn't answer blocks every later call too. The calls are
 * made in order by [EngineCalls]. Speech and stops the engine doesn't answer in [SPEECH_LIMIT_MS]
 * count as accepted, and are made when it answers unless later ones have replaced them. When the
 * engine doesn't return from a call for long, the next call runs [onStuck] on the main thread.
 * [isSpeaking] isn't passed on, as it is asked on another thread.
 */
class EngineTextToSpeech
@JvmOverloads
constructor(
  context: Context,
  listener: OnInitListener,
  engine: String?,
  onStuck: Consumer<EngineTextToSpeech>? = null,
) : TextToSpeech(context, listener, engine) {

  /** A listener that tells speech the engine was never given apart from speech it stopped. */
  abstract class ProgressListener : UtteranceProgressListener() {
    /** Later speech or a stop replaced the speech before the engine, which didn't answer, got it. */
    abstract fun onDropped(utteranceId: String)
  }

  // Null while the constructor of TextToSpeech runs.
  private val calls: EngineCalls? = EngineCalls {
    if (onStuck != null) mainHandler.post { onStuck.accept(this) }
  }
  @Volatile private var progress: UtteranceProgressListener? = null

  private fun <T> settings(late: T, run: () -> T): T {
    val calls = calls ?: return run()
    val limit =
      if (Looper.myLooper() == Looper.getMainLooper()) SETTINGS_LIMIT_MS else NO_LIMIT_MS
    return calls.call(limit, late, run = run)
  }

  private fun speech(flush: Boolean, utteranceId: String?, run: () -> Int): Int {
    val calls = calls ?: return run()
    if (flush) calls.dropReplaced()
    return calls.call(
      SPEECH_LIMIT_MS,
      SUCCESS,
      keep = true,
      replaceable = true,
      // As TextToSpeech reports speech flushed before it was said.
      onDropped =
        utteranceId?.let { id -> { mainHandler.post { reportDropped(id) } } },
      run = run,
    )
  }

  private fun reportDropped(utteranceId: String) {
    when (val listener = progress) {
      is ProgressListener -> listener.onDropped(utteranceId)
      else -> listener?.onStop(utteranceId, false)
    }
  }

  override fun speak(text: CharSequence?, queueMode: Int, params: Bundle?, utteranceId: String?): Int {
    // The caller can change the bundle after this returns.
    val copy = params?.let { Bundle(it) }
    return speech(queueMode != QUEUE_ADD, utteranceId) {
      super.speak(text, queueMode, copy, utteranceId)
    }
  }

  override fun synthesizeToFile(
    text: CharSequence?,
    params: Bundle?,
    file: File?,
    utteranceId: String?,
  ): Int {
    val copy = params?.let { Bundle(it) }
    return speech(flush = false, utteranceId) {
      super.synthesizeToFile(text, copy, file, utteranceId)
    }
  }

  @RequiresApi(Build.VERSION_CODES.R)
  override fun synthesizeToFile(
    text: CharSequence,
    params: Bundle,
    fileDescriptor: ParcelFileDescriptor,
    utteranceId: String,
  ): Int {
    val copy = Bundle(params)
    return speech(flush = false, utteranceId) {
      super.synthesizeToFile(text, copy, fileDescriptor, utteranceId)
    }
  }

  /** Drops the speech that the engine hasn't been given, and reports it as dropped. */
  fun dropWaitingSpeech() {
    calls?.dropReplaced()
  }

  override fun stop(): Int = speech(flush = true, utteranceId = null) { super.stop() }

  override fun setOnUtteranceProgressListener(listener: UtteranceProgressListener?): Int {
    progress = listener
    return super.setOnUtteranceProgressListener(listener)
  }

  override fun setAudioAttributes(audioAttributes: AudioAttributes?): Int {
    val calls = calls ?: return super.setAudioAttributes(audioAttributes)
    return calls.call(SPEECH_LIMIT_MS, SUCCESS, keep = true) {
      super.setAudioAttributes(audioAttributes)
    }
  }

  override fun setSpeechRate(speechRate: Float): Int = settings(ERROR) { super.setSpeechRate(speechRate) }

  override fun setPitch(pitch: Float): Int = settings(ERROR) { super.setPitch(pitch) }

  override fun setLanguage(loc: Locale?): Int =
    settings(LANG_NOT_SUPPORTED) { super.setLanguage(loc) }

  override fun setVoice(voice: Voice?): Int = settings(ERROR) { super.setVoice(voice) }

  override fun getVoice(): Voice? = settings(null) { super.getVoice() }

  override fun getDefaultVoice(): Voice? = settings(null) { super.getDefaultVoice() }

  override fun getVoices(): Set<Voice>? = settings(null) { super.getVoices() }

  override fun getAvailableLanguages(): Set<Locale>? =
    settings(null) { super.getAvailableLanguages() }

  override fun isLanguageAvailable(loc: Locale?): Int =
    settings(LANG_NOT_SUPPORTED) { super.isLanguageAvailable(loc) }

  @Deprecated("Deprecated in Java")
  override fun getFeatures(locale: Locale?): Set<String>? =
    settings(null) { @Suppress("DEPRECATION") super.getFeatures(locale) }

  override fun shutdown() {
    val calls = calls ?: return super.shutdown()
    progress = null
    calls.dropReplaced()
    calls.call(SPEECH_LIMIT_MS, Unit, keep = true) { super.shutdown() }
    calls.shutdown()
  }

  private companion object {
    val mainHandler = Handler(Looper.getMainLooper())

    /** Longer than any engine that works takes to accept speech or to stop. */
    const val SPEECH_LIMIT_MS = 300L

    /** For the voice and language on the main thread. Less than Android's 5 seconds for an ANR. */
    const val SETTINGS_LIMIT_MS = 3_000L
    const val NO_LIMIT_MS = Long.MAX_VALUE / 2
  }
}
