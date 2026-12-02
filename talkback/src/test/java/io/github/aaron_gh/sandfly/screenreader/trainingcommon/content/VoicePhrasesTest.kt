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

package com.google.android.accessibility.talkback.trainingcommon.content

import com.google.android.accessibility.talkback.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class VoicePhrasesTest {

  private val upper: (String) -> String = { it.uppercase() }

  /** The arrays the overview shows. */
  private val shown =
    intArrayOf(
      R.array.voice_commands_text_next,
      R.array.voice_commands_text_previous,
      R.array.voice_commands_text_start,
      R.array.voice_commands_text_end,
      R.array.voice_commands_text_move,
      R.array.voice_commands_text_select,
      R.array.voice_commands_text_copy,
      R.array.voice_commands_text_cut,
      R.array.voice_commands_text_delete,
      R.array.voice_commands_type_text,
      R.array.voice_commands_new_line,
      R.array.voice_commands_open,
      R.array.voice_commands_run,
      R.array.voice_commands_tap,
      R.array.voice_commands_call,
      R.array.voice_commands_message,
      R.array.voice_commands_describe_screen,
      R.array.voice_commands_describe_image,
      R.array.voice_commands_send_image_description,
      R.array.voice_commands_send_screen_description,
      R.array.voice_commands_send_previous,
      R.array.voice_commands_copy_result,
      R.array.voice_commands_wait,
    )

  @Test
  fun display_showsOptionalWordsAndPlaceholders() {
    assertEquals("move (the) (cursor) TARGET", VoicePhrases.display("move [the] [cursor] {target}", upper))
    assertEquals("describe (the/this) image", VoicePhrases.display("describe [the|this] image", upper))
    assertEquals("TARGET", VoicePhrases.display("{target}", upper))
  }

  @Test
  fun lines_putsEachPhraseOnALine() {
    assertEquals("call WHO\nphone WHO", VoicePhrases.lines(arrayOf("call {who}", "phone {who}"), upper))
  }

  @Test
  fun phrases_englishHaveNoPatternSyntaxLeft() {
    assertNoSyntax()
  }

  @Test
  @Config(qualifiers = "uk")
  fun phrases_ukrainianHaveNoPatternSyntaxLeft() {
    assertNoSyntax()
  }

  @Test
  fun phrases_englishUseThePlaceholderNames() {
    val context = RuntimeEnvironment.getApplication()
    val text = VoicePhrases.phrases(context, R.array.voice_commands_text_previous)
    assertTrue(text, text.contains("left (by) UNITS"))
    val chain = VoicePhrases.withChainWords(context, R.string.voice_commands_help_chain)
    assertTrue(chain, chain.contains("then"))
    val units = VoicePhrases.withUnitWords(context, R.string.voice_commands_help_text_field_units)
    assertTrue(units, units.contains("words") && units.contains("paragraph"))
  }

  private fun assertNoSyntax() {
    val context = RuntimeEnvironment.getApplication()
    for (array in shown) {
      val text = VoicePhrases.phrases(context, array)
      assertTrue(context.resources.getResourceEntryName(array), text.isNotBlank())
      for (mark in listOf("{", "}", "[", "]", "|")) {
        assertFalse(context.resources.getResourceEntryName(array) + ": " + text, text.contains(mark))
      }
    }
  }
}
