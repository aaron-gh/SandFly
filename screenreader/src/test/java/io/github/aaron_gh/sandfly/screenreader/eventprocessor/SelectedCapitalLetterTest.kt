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

package io.github.aaron_gh.sandfly.screenreader.eventprocessor

import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.compositor.CompositorUtils
import io.github.aaron_gh.sandfly.utils.SpannableUtils
import io.github.aaron_gh.sandfly.utils.output.CapitalLetterSpan
import io.github.aaron_gh.sandfly.utils.output.SpeechControllerImpl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** The capital letter feedback of a character selected by character, as in "capital A, selected". */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SelectedCapitalLetterTest {
  private val context = RuntimeEnvironment.getApplication()

  private fun selected(text: String, sayCapital: Boolean, feedback: Int): CharSequence =
    CompositorUtils.joinCharSequences(
      "",
      SpannableUtils.getSpannedFormattedString(
        context.getString(R.string.template_text_selected),
        ProcessorPhoneticLetters.withCapitalLetterFeedback(context, text, sayCapital, feedback),
      ),
    )

  @Test
  fun saysCapitalBeforeOneCapitalLetter() {
    val feedback = SpeechControllerImpl.CAPITAL_LETTERS_TYPE_SPEAK_CAP
    assertEquals("capital A, selected", selected("A", true, feedback).toString())
    assertEquals("a, selected", selected("a", true, feedback).toString())
    assertEquals("Ab, selected", selected("Ab", true, feedback).toString())
  }

  @Test
  fun marksOneCapitalLetterForPitchOrSound() {
    for (feedback in
      listOf(
        SpeechControllerImpl.CAPITAL_LETTERS_TYPE_PITCH,
        SpeechControllerImpl.CAPITAL_LETTERS_TYPE_SOUND_FEEDBACK,
      )) {
      val text = selected("A", false, feedback)
      assertEquals("A, selected", text.toString())
      assertTrue(CapitalLetterSpan.leads(text))
      assertFalse(CapitalLetterSpan.leads(selected("a", false, feedback)))
      assertFalse(CapitalLetterSpan.leads(selected("Ab", false, feedback)))
    }
  }

  @Test
  fun leavesCapitalLettersWithoutFeedback() {
    assertFalse(CapitalLetterSpan.leads(selected("A", false, 0)))
  }
}
