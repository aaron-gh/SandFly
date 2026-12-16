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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StreamedDescriptionTest {
  private class FakeSpeaker : StreamedDescription.Speaker {
    val said = mutableListOf<String>()
    val done = mutableListOf<SpeechController.UtteranceCompleteRunnable>()
    val delayed = mutableListOf<Runnable>()
    var speaking = false

    override fun say(text: CharSequence, done: SpeechController.UtteranceCompleteRunnable) {
      said += text.toString()
      this.done += done
    }

    override fun isSpeaking() = speaking

    override fun postDelayed(action: Runnable, delayMs: Long) {
      delayed += action
    }
  }

  private class FakeWindow : StreamedDescription.Window {
    val opened = mutableListOf<String>()
    val updates = mutableListOf<String>()

    override fun open(text: String) {
      opened += text
    }

    override fun update(text: String) {
      updates += text
    }
  }

  @Test
  fun aSpokenDescriptionIsSaidSentenceBySentence() {
    val speaker = FakeSpeaker()
    val stream = StreamedDescription(speaker, window = null)
    stream.onChunk("A beach at sunset with sand. Two ")
    assertEquals(listOf("A beach at sunset with sand."), speaker.said)
    stream.onChunk("people walk by")
    stream.finish()
    assertEquals(listOf("A beach at sunset with sand.", "Two people walk by"), speaker.said)
    assertTrue(stream.presented)
  }

  @Test
  fun anInterruptedSentenceStopsTheRestButNotTheStream() {
    val speaker = FakeSpeaker()
    val stream = StreamedDescription(speaker, window = null)
    stream.onChunk("A beach at sunset with sand. ")
    speaker.done.single().run(SpeechController.STATUS_INTERRUPTED)
    stream.onChunk("Two people walk along the water. ")
    stream.finish()
    assertEquals(listOf("A beach at sunset with sand."), speaker.said)
    assertTrue(stream.speechStopped)
    assertTrue(stream.presented)
  }

  @Test
  fun otherSpeechAfterTheQueuedSentencesStopsTheRest() {
    val speaker = FakeSpeaker()
    val stream = StreamedDescription(speaker, window = null)
    stream.onChunk("A beach at sunset with sand. ")
    speaker.done.single().run(SpeechController.STATUS_SPOKEN)
    // The user moved on while the next sentence was on its way.
    speaker.speaking = true
    stream.onChunk("Two people walk along the water. ")
    assertEquals(1, speaker.said.size)
    assertTrue(stream.speechStopped)
  }

  @Test
  fun queuedSentencesFollowEachOtherWhileSpeechPlays() {
    val speaker = FakeSpeaker()
    val stream = StreamedDescription(speaker, window = null)
    speaker.speaking = true
    stream.onChunk("A beach at sunset with sand. Two people walk along the water. ")
    assertEquals(2, speaker.said.size)
    assertFalse(stream.speechStopped)
  }

  @Test
  fun theWindowOpensAtTheFirstTextAndSentencesWaitForItToSettle() {
    val speaker = FakeSpeaker()
    val window = FakeWindow()
    val stream = StreamedDescription(speaker, window)
    stream.onChunk("A beach")
    assertEquals(listOf("A beach"), window.opened)
    stream.onChunk(" at sunset with sand. Two")
    assertEquals(listOf("A beach at sunset with sand. Two"), window.updates)
    assertTrue(speaker.said.isEmpty())
    speaker.delayed.single().run()
    assertEquals(listOf("A beach at sunset with sand."), speaker.said)
    stream.finish()
    assertEquals(listOf("A beach at sunset with sand.", "Two"), speaker.said)
    assertTrue(stream.presented)
  }

  @Test
  fun aWindowNeverOpenedLeavesTheResultToTheUsualWindow() {
    val speaker = FakeSpeaker()
    val stream = StreamedDescription(speaker, FakeWindow())
    stream.finish()
    assertFalse(stream.presented)
    assertTrue(speaker.said.isEmpty())
  }

  @Test
  fun anAbandonedStreamSaysNothingMore() {
    val speaker = FakeSpeaker()
    val stream = StreamedDescription(speaker, window = null)
    stream.onChunk("A beach at sunset with sand. Two")
    stream.abandon()
    stream.onChunk(" people walk along the water. ")
    stream.finish()
    assertEquals(listOf("A beach at sunset with sand."), speaker.said)
  }
}
