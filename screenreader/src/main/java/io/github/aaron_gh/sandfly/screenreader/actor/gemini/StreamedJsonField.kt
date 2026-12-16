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
 * Reads the string value of the field [name] from a JSON answer as it streams in, so that a screen
 * description can be spoken before the whole JSON object has arrived. Escapes are decoded, also
 * when one is split between deltas. Only the first such field is read, and at most [maxChars] of it.
 */
internal class StreamedJsonField(name: String, private val maxChars: Int = MAX_CHARS) {
  private val key = "\"$name\""
  private var matched = 0
  private var state = State.KEY
  private val escape = StringBuilder()
  private var emitted = 0

  private enum class State {
    KEY,
    COLON,
    VALUE_START,
    VALUE,
    DONE,
  }

  /** Reads [delta] and returns the part of the value it holds, decoded, or an empty string. */
  fun append(delta: String): String {
    if (state == State.DONE) return ""
    val out = StringBuilder()
    for (c in delta) {
      when (state) {
        State.KEY ->
          if (c == key[matched]) {
            matched++
            if (matched == key.length) {
              matched = 0
              state = State.COLON
            }
          } else {
            matched = if (c == key[0]) 1 else 0
          }
        State.COLON ->
          state =
            when {
              c == ':' -> State.VALUE_START
              c.isWhitespace() -> State.COLON
              // The name was a value, such as "type": "summary".
              else -> State.KEY.also { matched = if (c == key[0]) 1 else 0 }
            }
        State.VALUE_START ->
          state =
            when {
              c == '"' -> State.VALUE
              c.isWhitespace() -> State.VALUE_START
              // Not a string, such as null.
              else -> State.DONE
            }
        State.VALUE -> {
          if (escape.isNotEmpty()) {
            escape.append(c)
            decodeEscape()?.let { out.append(it) }
          } else if (c == '\\') {
            escape.append(c)
          } else if (c == '"') {
            state = State.DONE
          } else {
            out.append(c)
          }
        }
        State.DONE -> {}
      }
      if (state == State.DONE) break
    }
    val room = maxChars - emitted
    if (out.length > room) {
      out.setLength(maxOf(0, room))
      state = State.DONE
    }
    emitted += out.length
    return out.toString()
  }

  // The character of a complete escape in escape, which it then clears, or null while incomplete.
  private fun decodeEscape(): String? {
    val kind = escape[1]
    if (kind == 'u') {
      if (escape.length < 6) return null
      val code = escape.substring(2, 6).toIntOrNull(16)
      escape.setLength(0)
      return code?.toChar()?.toString().orEmpty()
    }
    escape.setLength(0)
    return when (kind) {
      'n' -> "\n"
      't' -> "\t"
      'r' -> ""
      'b',
      'f' -> ""
      else -> kind.toString()
    }
  }

  companion object {
    const val MAX_CHARS = SentenceStreamBuffer.MAX_TEXT_CHARS
  }
}
