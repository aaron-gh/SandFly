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

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AiDictationTest {
  @Test
  fun textChangesDuringAndJustAfterTypingAreFromTheTyping() {
    assertTrue(AiDictation.isTypingChange(1_000, 1_000, 1_050))
    assertTrue(AiDictation.isTypingChange(1_050 + AiDictation.TYPING_CHANGE_MS, 1_000, 1_050))
    assertTrue(!AiDictation.isTypingChange(999, 1_000, 1_050))
    assertTrue(!AiDictation.isTypingChange(1_051 + AiDictation.TYPING_CHANGE_MS, 1_000, 1_050))
  }

  @Test
  fun noTextChangeIsFromTypingThatNeverRan() {
    val never = Long.MIN_VALUE / 2
    assertTrue(!AiDictation.isTypingChange(0, never, never))
    assertTrue(!AiDictation.isTypingChange(Long.MAX_VALUE / 2, never, never))
  }

  @Test
  fun answersKeepTheirTextWithoutWrapping() {
    assertEquals("Hello, world.", AiDictation.cleanUp("  Hello, world.\n"))
    assertEquals("Hello, world.", AiDictation.cleanUp("\"\"\"Hello, world.\"\"\""))
    assertEquals("Hello, world.", AiDictation.cleanUp("```\nHello, world.\n```"))
    assertEquals("\"Quoted,\" she said.", AiDictation.cleanUp("\"Quoted,\" she said."))
  }

  @Test
  fun aSpokenListIsACorrection() {
    val heard = "buy milk eggs bread butter and cheese"
    assertTrue(AiDictation.isCorrection(heard, "Buy:\n- milk\n- eggs\n- bread\n- butter\n- cheese"))
  }

  @Test
  fun anExplanationIsNotACorrection() {
    assertTrue(!AiDictation.isCorrection("see you", ""))
    assertTrue(!AiDictation.isCorrection("see you", "Sure.\nHere\nit is:\nSee you."))
    assertTrue(!AiDictation.isCorrection("see you", "The text was already correct. ".repeat(3)))
  }

  @Test
  fun promptHasTheRecognizedSpeechAndRecentContext() {
    val before = "x".repeat(1000) + "Dear Sam,"
    val prompt = AiDictation.prompt(before, "thanks for the help")
    assertTrue(prompt.contains("\"\"\"thanks for the help\"\"\""))
    assertTrue(prompt.contains("Dear Sam,\"\"\""))
    assertTrue(!prompt.contains("x".repeat(301)))
    // Rambler's cleanup, not only punctuation.
    assertTrue(prompt.contains("filler words"))
    assertTrue(prompt.contains("keep only the correction"))
  }

  @Test
  fun ownCorrectionPromptReplacesTheInstructionsButKeepsTheSpeech() {
    val prompt = AiDictation.prompt("Hi,", "see you tomorrow", "Translate it into Polish.")
    assertTrue(prompt.startsWith("Translate it into Polish."))
    assertTrue(!prompt.contains("filler words"))
    assertTrue(prompt.contains("\"\"\"see you tomorrow\"\"\""))
    assertTrue(prompt.contains("Hi,\"\"\""))
  }

  @Test
  fun speechInputStopsAfterSilenceWhateverTheSetting() {
    assertEquals(AiDictation.LISTEN_NOTHING_SAID_MS, AiDictation.silenceLimitMs(true, false, 0))
    assertEquals(AiDictation.LISTEN_PAUSE_MS, AiDictation.silenceLimitMs(true, true, 0))
    assertEquals(AiDictation.LISTEN_PAUSE_MS, AiDictation.silenceLimitMs(true, true, 30_000))
  }

  @Test
  fun dictateStopsAfterSilenceOnlyAsSet() {
    assertEquals(0L, AiDictation.silenceLimitMs(false, true, 0))
    assertEquals(5_000L, AiDictation.silenceLimitMs(false, true, 5_000))
    assertEquals(5_000L, AiDictation.silenceLimitMs(false, false, 5_000))
  }
}
