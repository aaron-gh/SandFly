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
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognitionService
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import org.robolectric.shadows.ShadowSpeechRecognizer
import org.robolectric.shadows.ShadowSystemClock

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ContinuousRecognitionTest {
  private var done: String? = null

  private fun recognition(once: Boolean) =
    ContinuousRecognition(
      RuntimeEnvironment.getApplication(),
      null,
      onDone = { done = it },
      onFailed = {},
      once = once,
    )

  private fun results(text: String) =
    Bundle().apply { putStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION, arrayListOf(text)) }

  @Test
  fun once_endsWithTheFirstResult() {
    val recognition = recognition(once = true)
    recognition.onResults(results("next heading"))
    assertEquals("next heading", done)
  }

  @Test
  fun once_endsWhenNothingIsHeard() {
    val recognition = recognition(once = true)
    recognition.onError(SpeechRecognizer.ERROR_NO_MATCH)
    assertEquals("", done)
  }

  @Test
  fun once_keepsThePartialTextWhenTheRecognizerEndsWithout() {
    val recognition = recognition(once = true)
    recognition.onPartialResults(results("faster"))
    recognition.onError(SpeechRecognizer.ERROR_SPEECH_TIMEOUT)
    assertEquals("faster", done)
  }

  @Test
  fun continuous_goesOnAfterAResultUntilStopped() {
    val recognition = recognition(once = false)
    recognition.onResults(results("first part"))
    assertNull(done)
    recognition.stop()
    recognition.onResults(results("second part"))
    assertEquals("first part second part", done)
  }

  @Test
  fun continuous_partsThatRepeatTheEarlierTextReplaceIt() {
    val recognition = recognition(once = false)
    recognition.onSegmentResults(results("My name is Tom."))
    recognition.onSegmentResults(results("My name is Tom. I am 20 years old."))
    recognition.onSegmentResults(results("My name is Tom, I am 20 years old. I have two sisters."))
    recognition.stop()
    recognition.onEndOfSegmentedSession()
    assertEquals("My name is Tom, I am 20 years old. I have two sisters.", done)
  }

  @Test
  fun continuous_restartedPartsThatRepeatTheEarlierTextReplaceIt() {
    val recognition = recognition(once = false)
    recognition.onResults(results("first part"))
    recognition.stop()
    recognition.onResults(results("First part, second part"))
    assertEquals("First part, second part", done)
  }

  /** The intent that starts recognition with [service]. */
  private fun startIntent(service: ComponentName?, once: Boolean = false): Intent {
    val context = RuntimeEnvironment.getApplication()
    ContinuousRecognition(context, service, onDone = {}, onFailed = {}, once = once).start()
    ShadowLooper.idleMainLooper()
    return shadowOf(ShadowSpeechRecognizer.getLatestSpeechRecognizer()).lastRecognizerIntent
  }

  @Test
  fun google_getsASessionItAccepts() {
    val intent = startIntent(DictationSettings.GOOGLE_SERVICE)
    val length = intent.getStringExtra(RecognizerIntent.EXTRA_SEGMENTED_SESSION)
    assertEquals(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, length)
    // Google's recognizer reads an int of at most five minutes.
    assertEquals(5 * 60_000, intent.getIntExtra(length, 0))
  }

  @Test
  fun google_sessionUsesTheDictationModel() {
    val intent = startIntent(DictationSettings.GOOGLE_SERVICE)
    assertEquals(
      ContinuousRecognition.GOOGLE_DICTATION_MODEL,
      intent.getStringExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL),
    )
  }

  @Test
  fun google_onceUsesTheFreeFormModel() {
    val intent = startIntent(DictationSettings.GOOGLE_SERVICE, once = true)
    assertEquals(
      RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
      intent.getStringExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL),
    )
  }

  @Test
  fun google_getsASessionItAcceptsAsTheServiceChosenInAndroid() {
    val length = RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS
    val resolver = RuntimeEnvironment.getApplication().contentResolver
    val packages = shadowOf(RuntimeEnvironment.getApplication().packageManager)
    packages.addServiceIfNotPresent(DictationSettings.GOOGLE_SERVICE)
    packages.addIntentFilterForService(
      DictationSettings.GOOGLE_SERVICE,
      IntentFilter(RecognitionService.SERVICE_INTERFACE),
    )
    val chosen = "voice_recognition_service"
    Settings.Secure.putString(resolver, chosen, DictationSettings.GOOGLE_SERVICE.flattenToString())
    val google = startIntent(null)
    assertEquals(5 * 60_000, google.getIntExtra(length, 0))
    assertEquals(
      ContinuousRecognition.GOOGLE_DICTATION_MODEL,
      google.getStringExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL),
    )
    Settings.Secure.putString(resolver, chosen, "com.example/.Recognizer")
    val other = startIntent(null)
    assertEquals(0, other.getIntExtra(length, 0))
    assertEquals(
      RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
      other.getStringExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL),
    )
  }

  @Test
  fun google_onceHasNoSession() {
    val intent = startIntent(DictationSettings.GOOGLE_SERVICE, once = true)
    assertFalse(intent.hasExtra(RecognizerIntent.EXTRA_SEGMENTED_SESSION))
    assertFalse(intent.hasExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS))
  }

  @Test
  fun segmentedSession_keepsEveryPart() {
    val recognition = recognition(once = false)
    recognition.onSegmentResults(results("first part"))
    recognition.onSegmentResults(results("second part"))
    recognition.stop()
    recognition.onSegmentResults(results("third part"))
    recognition.onEndOfSegmentedSession()
    assertEquals("first part second part third part", done)
  }

  private fun continuousWithFailure() =
    ContinuousRecognition(
      RuntimeEnvironment.getApplication(),
      null,
      onDone = { done = it },
      onFailed = { failure = it },
    )

  private var failure = 0

  @Test
  fun continuous_endsWhenPartsKeepEndingAtOnceWithoutText() {
    val recognition = continuousWithFailure()
    repeat(20) { recognition.onError(SpeechRecognizer.ERROR_NO_MATCH) }
    assertEquals(SpeechRecognizer.ERROR_NO_MATCH, failure)
    assertNull(done)
  }

  @Test
  fun continuous_keepsTheTextWhenPartsKeepEndingAtOnce() {
    val recognition = continuousWithFailure()
    recognition.onResults(results("first part"))
    repeat(20) { recognition.onError(SpeechRecognizer.ERROR_SPEECH_TIMEOUT) }
    assertEquals("first part", done)
    assertEquals(0, failure)
  }

  @Test
  fun continuous_goesOnThroughSilence() {
    val recognition = continuousWithFailure()
    repeat(20) {
      ShadowSystemClock.advanceBy(Duration.ofSeconds(5))
      recognition.onError(SpeechRecognizer.ERROR_SPEECH_TIMEOUT)
    }
    assertEquals(0, failure)
    assertNull(done)
  }

  @Test
  fun addPart_keepsAPartSaidAgain() {
    val parts = mutableListOf("Yes.")
    ContinuousRecognition.addPart(parts, "yes")
    assertEquals(listOf("Yes.", "yes"), parts)
  }

  @Test
  fun addPart_comparesWholeWords() {
    val parts = mutableListOf("Tom")
    ContinuousRecognition.addPart(parts, "Tomorrow is fine")
    assertEquals(listOf("Tom", "Tomorrow is fine"), parts)
  }

  @Test
  fun addPart_keepsAPartThatRepeatsOnlyTheLastPart() {
    val parts = mutableListOf("Hello there.", "Thank you")
    ContinuousRecognition.addPart(parts, "Thank you very much")
    assertEquals(listOf("Hello there.", "Thank you", "Thank you very much"), parts)
  }

  /** Recognition with the own-sound filter on, counting the times speech is reported. */
  private fun filteredRecognition() =
    ContinuousRecognition(
      RuntimeEnvironment.getApplication(),
      null,
      onDone = { done = it },
      onFailed = {},
      onSpeech = { speech++ },
      filtersOwnSound = true,
    )

  private var speech = 0

  @Test
  fun filter_firstPartIsNotFiltered() {
    val recognition = filteredRecognition()
    // Before any part is restarted, partStartedAt is unset: the caller started this part itself.
    recognition.onBeginningOfSpeech()
    recognition.onEndOfSpeech()
    assertEquals(2, speech)
  }

  @Test
  fun filter_restartedPartIgnoresItsOwnSounds() {
    val recognition = filteredRecognition()
    recognition.onResults(results("first part")) // restarts listening: the window opens
    speech = 0
    recognition.onBeginningOfSpeech() // the start sound the recognizer reports as speech
    recognition.onEndOfSpeech()
    assertEquals(0, speech)
  }

  @Test
  fun filter_speechAfterTheWindowIsReported() {
    val recognition = filteredRecognition()
    recognition.onResults(results("first part"))
    speech = 0
    // Past the one second that a restarted part's own start sound takes to be reported.
    ShadowSystemClock.advanceBy(Duration.ofMillis(1_100))
    recognition.onBeginningOfSpeech()
    assertEquals(1, speech)
  }

  @Test
  fun filter_off_systemRecognizerKeepsSpeechEvents() {
    val recognition =
      ContinuousRecognition(
        RuntimeEnvironment.getApplication(),
        null,
        onDone = { done = it },
        onFailed = {},
        onSpeech = { speech++ },
      )
    recognition.onResults(results("first part"))
    speech = 0
    recognition.onBeginningOfSpeech()
    assertEquals(1, speech)
  }
}
