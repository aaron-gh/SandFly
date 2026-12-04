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

package io.github.aaron_gh.sandfly.screenreader.braille

import io.github.aaron_gh.sandfly.braille.common.SandFlySpeaker
import io.github.aaron_gh.sandfly.screenreader.compositor.EventFeedback
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions
import org.junit.Assert.assertEquals
import org.junit.Test

/** The speech that Voice for keyboard echo applies to is marked. */
class KeyboardEchoFlagTest {
  @Test
  fun onlyTypedTextOfTheBrailleKeyboardIsMarked() {
    val marked = mutableListOf<Boolean>()
    val speaker =
      object : SandFlySpeaker {
        override fun speak(text: CharSequence, delayMs: Int, speakOptions: SpeakOptions) {
          marked += isEcho(speakOptions.mFlags)
        }
      }
    speaker.speak("Braille keyboard")
    speaker.speakTyped("a")
    assertEquals(listOf(false, true), marked)
  }

  @Test
  fun typedTextIsMarkedOnlyWhenItIsEcho() {
    val feedback = EventFeedback.builder()
    assertEquals(false, isEcho(feedback.build().outputSpeechFlags))
    assertEquals(true, isEcho(feedback.setKeyboardEcho(true).build().outputSpeechFlags))
  }

  private fun isEcho(flags: Int) = flags and FeedbackItem.FLAG_KEYBOARD_ECHO != 0
}
