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

package com.google.android.accessibility.brailleime

/**
 * Which of the app's autocomplete suggestions for the field the braille keyboard is on. It is kept
 * by label, as the app changes the list while the user types.
 */
class FieldSuggestionCursor {
  /** The label of the suggestion moved to, or null before the first move. */
  var current: String? = null
    private set

  /**
   * Moves to the next or previous of [labels] from the current suggestion, or to the first or last
   * one when the current one isn't listed. Returns the index moved to, [NONE] when there are no
   * suggestions, or [END] when there is none further that way, which keeps the current one.
   */
  fun move(labels: List<String>, forward: Boolean): Int {
    if (labels.isEmpty()) {
      return NONE
    }
    val at = current?.let { labels.indexOf(it) } ?: -1
    val next =
      when {
        at < 0 -> if (forward) 0 else labels.size - 1
        forward -> at + 1
        else -> at - 1
      }
    if (next !in labels.indices) {
      return END
    }
    current = labels[next]
    return next
  }

  /** The index of the suggestion to choose: the current one, or else the first, or [NONE]. */
  fun choice(labels: List<String>): Int {
    if (labels.isEmpty()) {
      return NONE
    }
    val at = current?.let { labels.indexOf(it) } ?: -1
    return if (at >= 0) at else 0
  }

  fun reset() {
    current = null
  }

  companion object {
    const val NONE = -1
    const val END = -2
  }
}
