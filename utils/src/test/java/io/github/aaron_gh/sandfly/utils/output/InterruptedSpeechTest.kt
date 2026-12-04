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
import io.github.aaron_gh.sandfly.utils.Performance.EventId
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** New speech stops the speech it interrupts, also when other speech is said before it. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class InterruptedSpeechTest {
  /** Records each text handed to the engine, with whether it stops what the engine is saying. */
  private class RecordingTts(context: Context) : FailoverTextToSpeech(context) {
    val spoken = mutableListOf<Pair<String, Boolean>>()

    override fun isReady(): Boolean = true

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
    controller.speak(text, queueMode, /* flags= */ 0, /* speechParams= */ null, /* eventId= */ null)
  }

  @Test
  fun anAnnouncementSaidBeforeTheNewSpeechStopsTheInterruptedItem() {
    speak("Selected, Message", SpeechController.QUEUE_MODE_QUEUE)
    speak(
      "2 selected",
      SpeechController.QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH_CAN_IGNORE_INTERRUPTS,
    )
    speak("Next message", SpeechController.QUEUE_MODE_INTERRUPT)

    assertEquals(listOf("Selected, Message" to false, "2 selected" to true), tts.spoken)
  }

  @Test
  fun anAnnouncementBeingSaidIsNotStoppedByNewSpeech() {
    speak(
      "2 selected",
      SpeechController.QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH_CAN_IGNORE_INTERRUPTS,
    )
    speak("Next message", SpeechController.QUEUE_MODE_INTERRUPT)

    assertEquals(listOf("2 selected" to false), tts.spoken)
  }
}
