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

package io.github.aaron_gh.sandfly.screenreader.actor.voicecommands

import androidx.annotation.VisibleForTesting

/**
 * The last [MAX] voice commands typed in braille or on a physical keyboard, oldest first. Kept in
 * memory only, so they are gone when SandFly stops. Main thread only.
 */
object TypedCommandHistory {
  const val MAX = 20

  private val entries = ArrayList<String>()

  val commands: List<String>
    get() = entries.toList()

  /** Adds [text] as the newest command, moved there when it was typed before. */
  fun add(text: String) {
    add(entries, text, MAX)
  }

  @VisibleForTesting
  fun clear() {
    entries.clear()
  }

  /** Adds [text], trimmed, to the end of [list], without an earlier copy, and keeps the last [max]. */
  @VisibleForTesting
  fun add(list: MutableList<String>, text: String, max: Int) {
    val command = text.trim()
    if (command.isEmpty()) return
    list.remove(command)
    list.add(command)
    while (list.size > max) list.removeAt(0)
  }
}

/**
 * Moves through the typed commands, as Up Arrow and Down Arrow do in a shell: [previous] goes to
 * older commands, [next] to newer ones and then to an empty line. Main thread only.
 */
class TypedCommandRecall(
  private val history: () -> List<String> = { TypedCommandHistory.commands }
) {
  private var commands: List<String> = emptyList()
  /** The command shown, or -1 for the line after the newest. */
  private var position = -1

  /** Goes back to the line after the newest command, with the commands typed so far. */
  fun reset() {
    commands = history()
    position = -1
  }

  /** The command before the one shown, or the oldest again; null when no command was typed. */
  fun previous(): String? {
    if (commands.isEmpty()) return null
    position = if (position < 0) commands.size - 1 else maxOf(0, position - 1)
    return commands[position]
  }

  /**
   * The command after the one shown, or "" after the newest; null on the line after the newest,
   * which stays as it is.
   */
  fun next(): String? {
    if (position < 0) return null
    if (position >= commands.size - 1) {
      position = -1
      return ""
    }
    position++
    return commands[position]
  }
}
