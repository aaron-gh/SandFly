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

package io.github.aaron_gh.sandfly.screenreader.granularediting

import android.content.Context
import androidx.annotation.VisibleForTesting
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils
import java.text.BreakIterator

/**
 * Character count and Character count of focused item: the length of the text in an edit box or
 * in the focused item, in characters and words, and in an edit box the characters selected.
 */
object CharacterCount {
  /** The most items read inside a focused item without text of its own, such as a list row. */
  private const val MAX_INNER_ITEMS = 200
  private const val MAX_DEPTH = 10

  /**
   * What the command says for the edit box [node]: "12 characters, 3 words", or only the characters
   * in a password field, whose words can't be told apart, followed by the characters selected, such
   * as "5 selected", when text is selected. A hint shown in an empty box counts as none.
   */
  @JvmStatic
  fun describe(context: Context, node: AccessibilityNodeInfoCompat): String {
    val text =
      if (node.isShowingHintText) "" else AccessibilityNodeInfoUtils.getText(node)?.toString() ?: ""
    val counted = describe(context, listOf(text), words = !node.isPassword)
    val selected = selectedCharacters(text, node.textSelectionStart, node.textSelectionEnd)
    if (selected <= 0) {
      return counted
    }
    return context.getString(
      R.string.character_count_template,
      counted,
      context.resources.getQuantityString(R.plurals.character_count_selected, selected, selected),
    )
  }

  /**
   * What Character count of focused item says for [node]: as [describe] for an edit box, or else
   * the characters and words of its text, or of the texts of the items in it when it has none.
   */
  @JvmStatic
  fun describeItem(context: Context, node: AccessibilityNodeInfoCompat): String =
    if (AccessibilityNodeInfoUtils.isEditField(node)) {
      describe(context, node)
    } else {
      describe(context, itemTexts(node), words = true)
    }

  /** "12 characters, 3 words" for [texts] together, or only the characters without [words]. */
  @VisibleForTesting
  @JvmStatic
  fun describe(context: Context, texts: List<String>, words: Boolean): String {
    val characters = texts.sumOf { characters(it) }
    val res = context.resources
    val said = res.getQuantityString(R.plurals.character_count_characters, characters, characters)
    if (!words) {
      return said
    }
    val wordCount = texts.sumOf { words(it) }
    return context.getString(
      R.string.character_count_template,
      said,
      res.getQuantityString(R.plurals.character_count_words, wordCount, wordCount),
    )
  }

  /**
   * The characters of [text] between the selection ends [start] and [end], in either order, or 0
   * when nothing is selected or the ends are outside the text.
   */
  @VisibleForTesting
  @JvmStatic
  fun selectedCharacters(text: String, start: Int, end: Int): Int {
    val from = minOf(start, end).coerceAtLeast(0)
    val to = maxOf(start, end).coerceAtMost(text.length)
    return if (from < to) characters(text.substring(from, to)) else 0
  }

  /**
   * The text of [node]: its text, or else its description, or else the texts of the items in it
   * that are shown, up to [MAX_INNER_ITEMS] items.
   */
  private fun itemTexts(node: AccessibilityNodeInfoCompat): List<String> {
    ownText(node)?.let {
      return listOf(it)
    }
    val texts = ArrayList<String>()
    val budget = intArrayOf(MAX_INNER_ITEMS)
    for (i in 0 until node.childCount) {
      addInnerTexts(node.getChild(i), texts, depth = 1, budget)
    }
    return texts
  }

  private fun addInnerTexts(
    node: AccessibilityNodeInfoCompat?,
    texts: MutableList<String>,
    depth: Int,
    budget: IntArray,
  ) {
    if (node == null || budget[0] <= 0 || depth > MAX_DEPTH || !node.isVisibleToUser) {
      return
    }
    budget[0]--
    val own = ownText(node)
    if (own != null) {
      texts.add(own)
      return
    }
    for (i in 0 until node.childCount) {
      addInnerTexts(node.getChild(i), texts, depth + 1, budget)
    }
  }

  private fun ownText(node: AccessibilityNodeInfoCompat): String? =
    AccessibilityNodeInfoUtils.getText(node)?.toString()?.takeIf { it.isNotBlank() }
      ?: node.contentDescription?.toString()?.takeIf { it.isNotBlank() }

  /** The characters of [text] as they are seen: an emoji or a letter with its accent is one. */
  @VisibleForTesting
  @JvmStatic
  fun characters(text: String): Int {
    val boundary = BreakIterator.getCharacterInstance()
    boundary.setText(text)
    var count = 0
    while (boundary.next() != BreakIterator.DONE) {
      count++
    }
    return count
  }

  /**
   * The words of [text]: the pieces between word boundaries that have a letter or digit. Android's
   * word boundaries split Chinese and Japanese text into words too.
   */
  @VisibleForTesting
  @JvmStatic
  fun words(text: String): Int {
    val boundary = BreakIterator.getWordInstance()
    boundary.setText(text)
    var count = 0
    var start = boundary.first()
    var end = boundary.next()
    while (end != BreakIterator.DONE) {
      if (hasLetterOrDigit(text, start, end)) {
        count++
      }
      start = end
      end = boundary.next()
    }
    return count
  }

  private fun hasLetterOrDigit(text: String, start: Int, end: Int): Boolean {
    var i = start
    while (i < end) {
      val codePoint = text.codePointAt(i)
      if (Character.isLetterOrDigit(codePoint)) {
        return true
      }
      i += Character.charCount(codePoint)
    }
    return false
  }
}
