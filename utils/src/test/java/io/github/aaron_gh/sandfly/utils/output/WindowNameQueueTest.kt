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
import android.speech.tts.TextToSpeech.Engine
import io.github.aaron_gh.sandfly.utils.Performance.EventId
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * GitHub #380: a window name queued with "Always" while earlier speech is said, followed by the
 * first item of the new window.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WindowNameQueueTest {
  /** Records each text handed to the engine, and ends utterances when the test says so. */
  private class RecordingTts(context: Context) : FailoverTextToSpeech(context) {
    val spoken = mutableListOf<Pair<String, Boolean>>()
    val ids = mutableListOf<String>()
    var listener: FailoverTtsListener? = null

    override fun isReady(): Boolean = true

    override fun addListener(listener: FailoverTtsListener) {
      super.addListener(listener)
      this.listener = listener
    }

    override fun speak(
      text: CharSequence?,
      locale: Locale?,
      pitch: Float,
      rate: Float,
      params: MutableMap<String, String>?,
      customFlags: MutableMap<String, Int>?,
      stream: Int,
      volume: Float,
      preventDeviceSleep: Boolean,
      flushGlobalTtsQueue: Boolean,
      eventId: EventId?,
    ) {
      spoken.add(text.toString() to flushGlobalTtsQueue)
      ids.add(params!![Engine.KEY_PARAM_UTTERANCE_ID]!!)
    }

    /** Ends the utterance handed to the engine last, as the engine reports it. */
    fun finishLast() {
      listener!!.onUtteranceCompleted(ids.last(), true)
    }
  }

  private object Delegate : SpeechController.Delegate {
    override fun isAudioPlaybackActive() = false

    override fun isMicrophoneActiveAndHeadphoneOff() = false

    override fun isSsbActive() = false

    override fun isPhoneCallActive() = false

    override fun onSpeakingForcedFeedback() {}
  }

  private val context: Context = RuntimeEnvironment.getApplication()
  private val tts = RecordingTts(context)
  private val controller =
    SpeechControllerImpl(
      context,
      Delegate,
      FeedbackController(context),
      tts,
      /* removeUnnecessarySpans= */ false,
    )

  private fun speak(text: String, queueMode: Int) {
    controller.speak(text, null, SpeechController.SpeakOptions.create().setQueueMode(queueMode))
  }

  /** As ScreenFeedbackManager speaks a window name. */
  private fun speakWindowName(text: String, queueMode: Int) {
    controller.speak(
      text,
      null,
      SpeechController.SpeakOptions.create()
        .setQueueMode(queueMode)
        .setUtteranceGroup(SpeechController.UTTERANCE_GROUP_WINDOW_NAMES)
        .setFlags(FeedbackItem.FLAG_CLEAR_QUEUED_UTTERANCES_WITH_SAME_UTTERANCE_GROUP),
    )
  }

  @Test
  fun aQueuedNameIsSaidBeforeTheFirstItemThatFlushes() {
    speak("Long message", SpeechController.QUEUE_MODE_QUEUE)
    speakWindowName("Notification shade", SpeechController.QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH)
    speak("First item", SpeechController.QUEUE_MODE_FLUSH_ALL)

    // The name stops the message; the item waits for the name.
    assertEquals(listOf("Long message" to false, "Notification shade" to true), tts.spoken)
    tts.finishLast()
    assertEquals("First item", tts.spoken.last().first)
  }

  @Test
  fun aNewerNameReplacesAQueuedOne() {
    speak("Long message", SpeechController.QUEUE_MODE_QUEUE)
    speakWindowName("Telegram", SpeechController.QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH)
    speakWindowName("Notification shade", SpeechController.QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH)
    speak("First item", SpeechController.QUEUE_MODE_FLUSH_ALL)

    assertEquals(listOf("Long message" to false, "Notification shade" to true), tts.spoken)
    tts.finishLast()
    assertEquals(
      listOf("Long message", "Notification shade", "First item"),
      tts.spoken.map { it.first },
    )
  }

  @Test
  fun aNameBeingSaidIsNotReplaced() {
    speakWindowName("Telegram", SpeechController.QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH)
    speakWindowName("Notification shade", SpeechController.QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH)

    assertEquals(listOf("Telegram" to false), tts.spoken)
    tts.finishLast()
    assertEquals(listOf("Telegram", "Notification shade"), tts.spoken.map { it.first })
  }

  @Test
  fun otherQueuedSpeechIsStillFlushed() {
    speak("Long message", SpeechController.QUEUE_MODE_QUEUE)
    speak("Page 2 of 3", SpeechController.QUEUE_MODE_QUEUE)
    speak("First item", SpeechController.QUEUE_MODE_FLUSH_ALL)

    assertEquals(listOf("Long message" to false, "First item" to true), tts.spoken)
  }

  @Test
  fun cutOffByTheFirstItem_theItemStopsTheName() {
    speak("Long message", SpeechController.QUEUE_MODE_QUEUE)
    speakWindowName("Notification shade", SpeechController.QUEUE_MODE_INTERRUPT)
    speak("First item", SpeechController.QUEUE_MODE_FLUSH_ALL)

    assertEquals(
      listOf("Long message" to false, "Notification shade" to true, "First item" to true),
      tts.spoken,
    )
  }
}
