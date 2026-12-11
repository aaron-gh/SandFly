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

package io.github.aaron_gh.sandfly.screenreader.actor

/**
 * Which lines of recognized subtitle text are new. Recognition of the same subtitle differs a
 * little from one screenshot to the next, so lines are compared without case, punctuation and
 * spacing, and a line that differs from an earlier one in few letters is the same line.
 */
object SubtitleText {
  /** Lines compared at most, so that a screen full of text costs little. */
  const val MAX_LINES = 20

  /** Letters of a line compared at most. */
  const val MAX_CHARS = 200

  /** Lines at least this alike, as a share of the longer one, are the same line. */
  private const val SAME_LINE = 0.8

  /**
   * The lines of [current] to speak: those with letters, which are not in [previous]. Lines without
   * letters, such as the time of a video, are left out.
   */
  fun newLines(previous: List<String>, current: List<String>): List<String> {
    val before = previous.take(MAX_LINES).map(::normalize).filter { it.isNotEmpty() }
    // Spaces at both ends, so that whole words are matched.
    val all = before.joinToString(" ", prefix = " ", postfix = " ")
    return current.take(MAX_LINES).filter { line ->
      val text = normalize(line)
      text.any { it.isLetter() } &&
        // Also part of a line, or lines joined, as recognition splits and joins them.
        !all.contains(" $text ") &&
        before.none { same(it, text) }
    }
  }

  /** [line] in lower case, with only its letters and digits, words separated by one space. */
  fun normalize(line: String): String =
    line
      .take(MAX_CHARS)
      .lowercase()
      .map { if (it.isLetterOrDigit()) it else ' ' }
      .joinToString("")
      .split(' ')
      .filter { it.isNotEmpty() }
      .joinToString(" ")

  /** Whether normalized lines [a] and [b] differ in few enough letters to be the same line. */
  fun same(a: String, b: String): Boolean {
    if (a == b) return true
    val longer = maxOf(a.length, b.length)
    if (longer == 0) return true
    // Lines too different in length can't be alike enough.
    if (minOf(a.length, b.length) < longer * SAME_LINE) return false
    return 1.0 - distance(a, b).toDouble() / longer >= SAME_LINE
  }

  /** The Levenshtein distance of [a] and [b]. */
  private fun distance(a: String, b: String): Int {
    var row = IntArray(b.length + 1) { it }
    var next = IntArray(b.length + 1)
    for (i in a.indices) {
      next[0] = i + 1
      for (j in b.indices) {
        val change = if (a[i] == b[j]) 0 else 1
        next[j + 1] = minOf(next[j] + 1, row[j + 1] + 1, row[j] + change)
      }
      val swap = row
      row = next
      next = swap
    }
    return row[b.length]
  }
}
