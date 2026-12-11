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

package io.github.aaron_gh.sandfly.screenreader.listreading

import androidx.core.view.accessibility.AccessibilityNodeInfoCompat

/**
 * The text of a row of a list, as its new item is read: the descriptions and texts of the row and
 * the nodes in it, in order, such as the name and the message of a chat row. A node with a
 * description stands for the nodes in it. Text typed in fields and password fields is left out.
 */
internal object RowText {

  /** The most nodes of one row read. */
  private const val MAX_ROW_NODES = 12

  /** The most characters of a row's text. */
  private const val MAX_LENGTH = 500

  private const val SEPARATOR = ", "

  /**
   * Returns the text of [row], or null when it has none. Each node read takes one from [budget],
   * shared by the rows of one reading; nothing more is read once it is 0. With [states], the state
   * description of each node read follows its text, such as the percent of a progress bar.
   */
  fun of(row: AccessibilityNodeInfoCompat, budget: IntArray, states: Boolean = false): String? {
    val parts = mutableListOf<String>()
    val pending = ArrayDeque<AccessibilityNodeInfoCompat>()
    pending.addLast(row)
    var read = 0
    var length = 0
    while (pending.isNotEmpty() && read < MAX_ROW_NODES && length < MAX_LENGTH) {
      val node = pending.removeFirst()
      if (node !== row) {
        if (budget[0] <= 0) break
        budget[0]--
      }
      read++
      if (node.isPassword) continue
      val state = if (states) node.stateDescription?.toString()?.trim() else null
      val description = node.contentDescription?.toString()?.trim()
      if (!description.isNullOrEmpty()) {
        parts += description
        length += description.length
        if (!state.isNullOrEmpty()) {
          parts += state
          length += state.length
        }
        continue
      }
      if (!node.isEditable) {
        val text = node.text?.toString()?.trim()
        if (!text.isNullOrEmpty()) {
          parts += text
          length += text.length
        }
      }
      if (!state.isNullOrEmpty()) {
        parts += state
        length += state.length
      }
      // Depth first, so that the parts keep the order of the row; only as many as can be read.
      val room = MAX_ROW_NODES - read - pending.size
      for (i in minOf(node.childCount, room) - 1 downTo 0) {
        node.getChild(i)?.let(pending::addFirst)
      }
    }
    return parts.joinToString(SEPARATOR).take(MAX_LENGTH).ifEmpty { null }
  }
}
