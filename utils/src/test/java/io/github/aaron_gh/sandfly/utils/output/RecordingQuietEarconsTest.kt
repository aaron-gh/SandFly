/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils.output

import android.content.Context
import android.os.Bundle
import io.github.aaron_gh.sandfly.utils.Performance.EventId
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Speech that Quiet while recording or a held recording leaves out has its sounds left out too, so
 * that they aren't recorded (report 1267). Their vibrations still play.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RecordingQuietEarconsTest {
  private class SilentTts(context: Context) : FailoverTextToSpeech(context) {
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
    ) {}
  }

  /** Records the sounds and the vibrations of sounds played. */
  private class RecordingFeedback(context: Context) : FeedbackController(context) {
    val sounds = mutableListOf<Int>()
    val vibrations = mutableListOf<Int>()

    override fun playAuditory(
      resId: Int,
      rate: Float,
      volume: Float,
      x: Float,
      y: Float,
      eventId: EventId?,
    ) {
      sounds.add(resId)
      vibrations.add(resId)
    }

    override fun playAuditoryWithoutHaptic(
      resId: Int,
      rate: Float,
      volume: Float,
      x: Float,
      y: Float,
      eventId: EventId?,
    ) {
      sounds.add(resId)
    }

    override fun playSoundVibration(resId: Int, eventId: EventId?) {
      vibrations.add(resId)
    }
  }

  private class Delegate(
    private val microphone: Boolean,
    private val recordingQuiet: Boolean,
    private val held: Boolean = false,
  ) : SpeechController.Delegate {
    override fun isAudioPlaybackActive() = false

    override fun isMicrophoneActiveAndHeadphoneOff() = microphone

    override fun isHeldRecordingQuiet() = held

    override fun isRecordingQuiet() = recordingQuiet

    override fun isSsbActive() = false

    override fun isPhoneCallActive() = false

    override fun onSpeakingForcedFeedback() {}
  }

  private val context: Context = RuntimeEnvironment.getApplication()
  private val feedback = RecordingFeedback(context)

  private fun speakWithEarcon(delegate: Delegate, flags: Int = 0) {
    val controller =
      SpeechControllerImpl(
        context,
        delegate,
        feedback,
        SilentTts(context),
        /* removeUnnecessarySpans= */ false,
      )
    controller.speak(
      "New message",
      setOf(EARCON),
      /* haptics= */ null,
      SpeechController.QUEUE_MODE_QUEUE,
      flags,
      /* utteranceGroup= */ 0,
      /* speechParams= */ null,
      Bundle(),
      /* startAction= */ null,
      /* rangeStartCallback= */ null,
      /* completedAction= */ null,
      /* eventId= */ null,
    )
  }

  @Test
  fun quietWhileRecordingLeavesOutTheSoundAndKeepsTheVibration() {
    speakWithEarcon(Delegate(microphone = true, recordingQuiet = true))
    assertEquals(emptyList<Int>(), feedback.sounds)
    assertEquals(listOf(EARCON), feedback.vibrations)
  }

  @Test
  fun heldRecordingLeavesOutTheSound() {
    speakWithEarcon(Delegate(microphone = false, recordingQuiet = false, held = true))
    assertEquals(emptyList<Int>(), feedback.sounds)
  }

  @Test
  fun voiceInputAloneKeepsTheSound() {
    // Speech is left out during dictation, but not by Quiet while recording.
    speakWithEarcon(Delegate(microphone = true, recordingQuiet = false))
    assertEquals(listOf(EARCON), feedback.sounds)
  }

  @Test
  fun speechSpokenDuringTheRecordingKeepsTheSound() {
    speakWithEarcon(
      Delegate(microphone = true, recordingQuiet = true),
      FeedbackItem.FLAG_FORCE_FEEDBACK_EVEN_IF_MICROPHONE_ACTIVE,
    )
    assertEquals(listOf(EARCON), feedback.sounds)
  }

  @Test
  fun noRecordingKeepsTheSound() {
    speakWithEarcon(Delegate(microphone = false, recordingQuiet = false))
    assertEquals(listOf(EARCON), feedback.sounds)
  }

  private companion object {
    const val EARCON = 42
  }
}
