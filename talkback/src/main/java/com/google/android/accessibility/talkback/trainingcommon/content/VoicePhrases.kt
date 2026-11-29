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

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.ArrayRes
import androidx.annotation.StringRes
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.talkback.trainingcommon.TrainingIpcClient.ServiceData
import com.google.android.accessibility.talkback.trainingcommon.content.Text.Paragraph

/**
 * Text of the Voice command overview made from the phrases that voice commands accept, the
 * string arrays of strings_voice_commands_sandfly.xml, so that the overview lists what is
 * understood in the language of the phrases.
 */
object VoicePhrases {

  /** The display names of the placeholders in the phrases, such as {text}. */
  private val PLACEHOLDERS =
    mapOf(
      "target" to R.string.voice_commands_help_placeholder_target,
      "units" to R.string.voice_commands_help_placeholder_units,
      "unit" to R.string.voice_commands_help_placeholder_unit,
      "who" to R.string.voice_commands_help_placeholder_who,
      "whoandtext" to R.string.voice_commands_help_placeholder_who_and_text,
      "text" to R.string.voice_commands_help_placeholder_text,
      "app" to R.string.voice_commands_help_placeholder_app,
      "n" to R.string.voice_commands_help_placeholder_number,
      "command" to R.string.voice_commands_help_placeholder_command,
      "label" to R.string.voice_commands_help_placeholder_label,
    )

  /** The arrays of the words for text units, as the text editing phrases take them. */
  private val UNIT_WORDS =
    intArrayOf(
      R.array.voice_commands_text_characters,
      R.array.voice_commands_text_words,
      R.array.voice_commands_text_sentences,
      R.array.voice_commands_text_lines,
      R.array.voice_commands_text_paragraphs,
    )

  private val PLACEHOLDER = Regex("\\{([a-z]+)\\}")
  private val OPTIONAL = Regex("\\[([^\\]]*)\\]")

  /**
   * [pattern] as shown: optional words in parentheses with a slash between choices, and each
   * placeholder replaced by [placeholder] of its name, such as "move (the) (cursor) TARGET".
   */
  @JvmStatic
  fun display(pattern: String, placeholder: (String) -> String): String =
    pattern
      .replace(OPTIONAL) { "(" + it.groupValues[1].replace('|', '/') + ")" }
      .replace(PLACEHOLDER) { placeholder(it.groupValues[1]) }
      .trim()

  /** The phrases of [patterns], one on each line. */
  @JvmStatic
  fun lines(patterns: Array<String>, placeholder: (String) -> String): String =
    patterns.map { display(it, placeholder) }.filter { it.isNotEmpty() }.joinToString("\n")

  private fun placeholder(context: Context): (String) -> String = { name ->
    PLACEHOLDERS[name]?.let(context::getString) ?: name.uppercase()
  }

  /** The phrases of the array [arrayResId], one on each line. */
  @JvmStatic
  fun phrases(context: Context, @ArrayRes arrayResId: Int): String =
    lines(context.resources.getStringArray(arrayResId), placeholder(context))

  /**
   * [textResId] with the words for text units as its first argument and those words with the words
   * for the whole text as its second.
   */
  @JvmStatic
  fun withUnitWords(context: Context, @StringRes textResId: Int): String {
    val units = UNIT_WORDS.flatMap { context.resources.getStringArray(it).asList() }
    val whole = context.resources.getStringArray(R.array.voice_commands_text_whole).asList()
    return context.getString(
      textResId,
      units.joinToString(", "),
      (units + whole).joinToString(", "),
    )
  }

  /** [textResId] with the words that join chained voice commands as its argument. */
  @JvmStatic
  fun withChainWords(context: Context, @StringRes textResId: Int): String =
    context.getString(
      textResId,
      context.resources.getStringArray(R.array.voice_commands_chain_words).joinToString(", "),
    )

  /** Makes a page's text when the page is shown. */
  fun interface TextMaker {
    fun make(context: Context): String
  }

  /** A text of a page that is made when it is shown, with a bullet point if [bullet] is true. */
  class GeneratedText(private val bullet: Boolean, private val maker: TextMaker) :
    PageContentConfig() {
    override fun createView(
      inflater: LayoutInflater,
      container: ViewGroup,
      context: Context,
      data: ServiceData,
    ): View =
      Text(Paragraph.builder(maker.make(context)).setBulletPoint(bullet).build())
        .createView(inflater, container, context, data)
  }
}
