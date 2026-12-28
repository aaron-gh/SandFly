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

/**
 * Copies of SandFly's output for another device: the text it speaks, its sounds and vibrations,
 * what its braille display shows and the audio of its low-latency output. Nothing is copied while
 * no listener is set.
 */
object OutputMirror {
  interface Listener {
    /**
     * Text queued for speech, with the queue mode and flags of SpeechController. [text] is a copy,
     * without spans.
     */
    fun onSpeech(text: CharSequence, queueMode: Int, flags: Int) {}

    /** Speech was stopped, on SpeechController's handler thread. */
    fun onSpeechInterrupted() {}

    /** A sound played, by its resource entry name. */
    fun onSound(name: String) {}

    /** A vibration played, as a pattern in the format of HapticPatternParser. */
    fun onVibration(pattern: IntArray) {}

    /** The braille display was given this text, as a copy without spans. */
    fun onBraille(text: CharSequence) {}
  }

  /** Audio as written to an output: interleaved stereo floats. */
  fun interface AudioListener {
    /**
     * Called on the output's audio thread for each buffer, which must not be kept. [source]
     * tells the outputs apart.
     */
    fun onAudio(source: Any, buffer: FloatArray, sampleRate: Int)
  }

  @JvmStatic
  @Volatile
  var listener: Listener? = null
    set(value) {
      field = value
      watcher?.invoke()
    }

  @JvmStatic
  @Volatile
  var audioListener: AudioListener? = null
    set(value) {
      field = value
      watcher?.invoke()
    }

  /**
   * Told when [listener] or [audioListener] is set or cleared, on the thread that changed it, so
   * that a remote control feature can tell when another one took them over.
   */
  @JvmStatic @Volatile var watcher: (() -> Unit)? = null

  /**
   * Shows text on this phone's braille display. Set while a braille display is connected and
   * running, null otherwise. Call it on the main thread.
   */
  @JvmStatic @Volatile var brailleSink: ((CharSequence) -> Unit)? = null

  /**
   * Shows the text that SandFly speaks on this phone's braille display, while the braille display
   * shows speech. Null otherwise. Called on the speech thread.
   */
  @JvmStatic @Volatile var brailleSpeechSink: ((CharSequence) -> Unit)? = null

  /** The speech shown on the braille display, and when it last changed. */
  private val shownSpeech = StringBuilder()
  private var shownSpeechMs = 0L

  /** Queued speech this soon after the last is shown after it, rather than instead of it. */
  private const val SPEECH_JOIN_MS = 2000L

  @JvmStatic
  fun speech(text: CharSequence?, queueMode: Int, flags: Int) {
    if (text.isNullOrEmpty()) return
    brailleSpeechSink?.let { sink -> sink(speechForBraille(text, queueMode)) }
    // A copy: the caller may change its text afterwards.
    listener?.onSpeech(text.toString(), queueMode, flags)
  }

  /**
   * Returns the speech to show for [text]: queued speech soon after the last is added to it, other
   * speech replaces it.
   */
  @Synchronized
  private fun speechForBraille(text: CharSequence, queueMode: Int): String {
    val now = android.os.SystemClock.uptimeMillis()
    // SpeechController.QUEUE_MODE_QUEUE is 0.
    if (queueMode != 0 || now - shownSpeechMs > SPEECH_JOIN_MS || shownSpeech.length > 2000) {
      shownSpeech.setLength(0)
    }
    if (shownSpeech.isNotEmpty()) shownSpeech.append(' ')
    shownSpeech.append(text)
    shownSpeechMs = now
    return shownSpeech.toString()
  }

  @JvmStatic
  fun speechInterrupted() {
    listener?.onSpeechInterrupted()
  }

  @JvmStatic
  fun sound(name: String?) {
    if (name != null) listener?.onSound(name)
  }

  @JvmStatic
  fun vibration(pattern: IntArray) {
    listener?.onVibration(pattern)
  }

  @JvmStatic
  fun braille(text: CharSequence?) {
    if (!text.isNullOrEmpty()) listener?.onBraille(text.toString())
  }

  @JvmStatic
  fun audio(source: Any, buffer: FloatArray, sampleRate: Int) {
    audioListener?.onAudio(source, buffer, sampleRate)
  }
}
