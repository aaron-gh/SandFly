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

package io.github.aaron_gh.sandfly.screenreader.actor.gemini

import io.github.aaron_gh.sandfly.utils.output.SpeechController

/**
 * Says a Describe image or Describe screen result sentence by sentence while an online AI service
 * streams it, and shows it in the result window as it arrives when the result goes to the window.
 *
 * The sentences are queued speech, which is interrupted like any description: once one of them is
 * interrupted, as by a swipe or a stop command, or something else is said after all of them ended,
 * the rest of the description isn't said. The request goes on, so that the result window gets the
 * whole text, and the description is saved and given to a voice command.
 *
 * Main thread only.
 */
internal class StreamedDescription(
  private val speaker: Speaker,
  /** The result window, or null when the result is spoken only. */
  val window: Window?,
) {
  /** Says the sentences. */
  interface Speaker {
    /** Queues [text] and calls [done] with the [SpeechController] status when it ends. */
    fun say(text: CharSequence, done: SpeechController.UtteranceCompleteRunnable)

    /** Whether speech is playing. */
    fun isSpeaking(): Boolean

    /** Runs [action] on the main thread after [delayMs]. */
    fun postDelayed(action: Runnable, delayMs: Long)
  }

  /** The result window. */
  interface Window {
    /** Opens the window with [text], without speaking its focus. */
    fun open(text: String)

    /** Shows [text], the description so far. */
    fun update(text: String)
  }

  private val buffer = SentenceStreamBuffer()
  // Sentences that wait while the window opens, whose own speech would interrupt them.
  private val waiting = ArrayDeque<String>()
  private var settled = true
  private var unfinishedUtterances = 0
  private var ended = false

  /** Whether a sentence was said. */
  var spokeAny = false
    private set

  /** Whether the user stopped the speech; nothing more of the description is said. */
  var speechStopped = false
    private set

  /** Whether the result window was opened for the description. */
  var windowOpened = false
    private set

  /**
   * Whether the stream presented the description, so that the result isn't said or shown again:
   * spoken or stopped by the user, or in the window opened for it.
   */
  val presented: Boolean
    get() = if (window == null) spokeAny || speechStopped else windowOpened

  /** Whether any text arrived. */
  val hasText: Boolean
    get() = buffer.fullText().isNotEmpty()

  /** Takes [text], the next piece of the description. */
  fun onChunk(text: String) {
    if (ended) return
    val sentences = buffer.append(text)
    if (window != null) {
      val shown = buffer.fullText()
      if (shown.isNotEmpty()) {
        if (windowOpened) {
          window.update(shown)
        } else {
          windowOpened = true
          settled = false
          window.open(shown)
          speaker.postDelayed(
            {
              settled = true
              while (waiting.isNotEmpty()) say(waiting.removeFirst())
            },
            WINDOW_SETTLE_MS,
          )
        }
      }
    }
    for (sentence in sentences) say(sentence)
  }

  /**
   * Ends a complete description: the text after the last sentence is said. In the result window it
   * is said only when the window is open; otherwise the window opens with the whole description.
   */
  fun finish() {
    if (ended) return
    ended = true
    val tail = buffer.flush() ?: return
    if (window == null || windowOpened) say(tail)
  }

  /** Ends a description that failed: nothing more is said, and the failure is said as usual. */
  fun abandon() {
    ended = true
    waiting.clear()
  }

  private fun say(sentence: String) {
    if (speechStopped) return
    if (!settled) {
      waiting.addLast(sentence)
      return
    }
    // Something else is being said after all of the description that was queued ended.
    if (spokeAny && unfinishedUtterances == 0 && speaker.isSpeaking()) {
      stopSpeech()
      return
    }
    spokeAny = true
    unfinishedUtterances++
    speaker.say(sentence) { status ->
      unfinishedUtterances--
      if (status != SpeechController.STATUS_SPOKEN) stopSpeech()
    }
  }

  private fun stopSpeech() {
    speechStopped = true
    waiting.clear()
  }

  companion object {
    /** How long sentences wait after the window opens, for its own feedback to pass. */
    const val WINDOW_SETTLE_MS = 700L
  }
}
