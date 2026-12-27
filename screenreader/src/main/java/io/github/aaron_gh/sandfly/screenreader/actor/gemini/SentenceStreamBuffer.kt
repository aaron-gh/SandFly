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

/**
 * Collects the text of a streamed answer and returns each sentence once it is complete, so that it
 * can be spoken while the rest arrives. Decimals, abbreviations, initials and numbered list items
 * don't end a sentence, and a sentence is at least [minSentenceChars] long unless a line ends it.
 *
 * The search for the end of a sentence goes on from where the last one stopped, so each delta costs
 * time for its own length only. At most [maxTextChars] of text are kept; the rest is dropped.
 */
class SentenceStreamBuffer
@JvmOverloads
constructor(
  private val minSentenceChars: Int = DEFAULT_MIN_SENTENCE_CHARS,
  private val maxTextChars: Int = MAX_TEXT_CHARS,
) {
  private val pending = StringBuilder()
  private val full = StringBuilder()
  // The first character of pending whose part in a sentence end isn't decided yet.
  private var scanFrom = 0

  /** Adds [delta] and returns the sentences it completed, in order. */
  fun append(delta: String): List<String> {
    if (delta.isEmpty() || full.length >= maxTextChars) return emptyList()
    val kept = if (delta.length > maxTextChars - full.length) delta.substring(0, maxTextChars - full.length) else delta
    full.append(kept)
    if (pending.isEmpty()) {
      val start = kept.indexOfFirst { !it.isWhitespace() }
      if (start < 0) return emptyList()
      pending.append(kept, start, kept.length)
    } else {
      pending.append(kept)
    }
    val sentences = ArrayList<String>(2)
    while (true) {
      var end = findBoundary()
      if (end < 0 && pending.length > MAX_SENTENCE_CHARS) {
        // No end in sight: a long run is said in parts, split at a space where there is one.
        val space = pending.lastIndexOf(" ", MAX_SENTENCE_CHARS)
        end = if (space > minSentenceChars) space + 1 else MAX_SENTENCE_CHARS
      }
      if (end < 0) break
      val sentence = pending.substring(0, end).trim()
      pending.delete(0, end)
      var blank = 0
      while (blank < pending.length && pending[blank].isWhitespace()) blank++
      pending.delete(0, blank)
      scanFrom = 0
      if (sentence.isNotEmpty()) sentences.add(sentence)
    }
    return sentences
  }

  /** Returns the text after the last sentence, at the end of the answer, or null when there is none. */
  fun flush(): String? {
    val tail = pending.toString().trim()
    pending.setLength(0)
    scanFrom = 0
    return tail.ifEmpty { null }
  }

  /** All the text so far. */
  fun fullText(): String = full.toString().trim()

  /**
   * The end of the first sentence in pending, just after its last character, or -1 when there is
   * none yet. Moves [scanFrom] to the first character that more text could still make an end.
   */
  private fun findBoundary(): Int {
    val len = pending.length
    var i = scanFrom
    while (i < len) {
      val c = pending[i]
      if (c == '\n') {
        val next = i + 1
        if (next >= len) {
          if (i >= minSentenceChars) return next
          // A short line may still be followed by another line break, which ends a paragraph.
          scanFrom = i
          return -1
        }
        if (pending[next] == '\n') {
          if (trimmedLength(i) > 0) return next + 1
        } else if (i >= minSentenceChars) {
          return next
        }
      } else if (c in CJK_SENTENCE_ENDS) {
        val end = consumeClosing(i + 1)
        if (end >= len) {
          scanFrom = i
          return -1
        }
        if (trimmedLength(end) > 0) return end
      } else if (c in SENTENCE_ENDS) {
        val end = consumeClosing(i + 1)
        if (end >= len) {
          // Whether it ends a sentence depends on what follows.
          scanFrom = i
          return -1
        }
        if (
          pending[end].isWhitespace() &&
            !isFalsePeriod(i, c) &&
            (trimmedLength(end) >= minSentenceChars || pending[end] == '\n')
        ) {
          return end
        }
      }
      i++
    }
    scanFrom = len
    return -1
  }

  private fun consumeClosing(start: Int): Int {
    var i = start
    while (i < pending.length && pending[i] in CLOSING_CHARS) i++
    return i
  }

  private fun isFalsePeriod(index: Int, c: Char): Boolean {
    if (c != '.') return false
    // An ellipsis ends with its last dot.
    if (index + 1 < pending.length && pending[index + 1] == '.') return true
    val start = wordStart(index)
    val length = index - start
    if (length in 1..3 && (start == 0 || pending[start - 1] == '\n')) {
      // A numbered list item such as "1. " at the start of a line.
      var digits = true
      for (j in start until index) {
        if (!pending[j].isDigit()) {
          digits = false
          break
        }
      }
      if (digits) return true
    }
    // An initial, such as "J." or "e.".
    if (length == 1 && pending[start].isLetter()) return true
    if (length in 2..MAX_ABBREVIATION) {
      if (pending.substring(start, index).lowercase() in ABBREVIATIONS) return true
    }
    return false
  }

  private fun wordStart(end: Int): Int {
    var start = end
    val limit = maxOf(0, end - MAX_WORD_LOOKBACK)
    while (start > limit) {
      val previous = pending[start - 1]
      if (previous.isWhitespace() || previous == '(' || previous == '"') break
      start--
    }
    return start
  }

  // Pending starts with a character that isn't a space, so only the end is trimmed.
  private fun trimmedLength(end: Int): Int {
    var right = end
    while (right > 0 && pending[right - 1].isWhitespace()) right--
    return right
  }

  companion object {
    const val DEFAULT_MIN_SENTENCE_CHARS = 12
    /** The most text a streamed answer keeps. */
    const val MAX_TEXT_CHARS = 32 * 1024
    // A run without a sentence end is said in parts of about this length.
    private const val MAX_SENTENCE_CHARS = 600
    private const val MAX_WORD_LOOKBACK = 32
    private const val MAX_ABBREVIATION = 6
    // These end a sentence when a space follows. The danda and double danda end one in Hindi and
    // other Indian languages, and the last two are the Urdu full stop and Arabic question mark.
    private const val SENTENCE_ENDS = ".!?\u0964\u0965\u06d4\u061f"
    private const val CJK_SENTENCE_ENDS = "。！？"
    private const val CLOSING_CHARS = "\"')]}»”’"
    private val ABBREVIATIONS =
      setOf(
        "mr", "mrs", "ms", "dr", "prof", "sr", "jr", "st", "vs", "etc", "eg", "e.g", "ie", "i.e",
        "no", "fig", "vol", "approx", "ca", "cf", "inc", "ltd", "co", "mt",
      )
  }
}
