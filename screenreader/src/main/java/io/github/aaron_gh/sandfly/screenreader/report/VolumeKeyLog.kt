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

package io.github.aaron_gh.sandfly.screenreader.report

import android.media.AudioManager
import android.view.KeyEvent
import androidx.annotation.VisibleForTesting
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * The volume key presses that have commands, then the last volume key events the screen reader
 * received, whether each was kept from Android, and why presses passed, for problem reports. On
 * some phones the log reaches back only a few seconds at Debug level, so a report sent after the
 * volume key commands stopped working has none of the presses in it. Kept in memory only.
 */
object VolumeKeyLog {
  @VisibleForTesting internal const val MAX_ENTRIES = 60

  private val entries = ArrayDeque<String>()

  /** The volume key presses that have commands, as [setCommands] last gave them. */
  @Volatile private var commands: String? = null

  /**
   * Sets [text], the volume key presses that have commands and their command values, or null for
   * none, which [read] gives before the entries.
   */
  @JvmStatic
  fun setCommands(text: String?) {
    commands = text
  }

  /**
   * Records [event], a volume key event, and whether it was [kept] from Android, with [state], the
   * state of the volume key presses after it.
   */
  @JvmStatic
  fun onKeyEvent(event: KeyEvent, kept: Boolean, state: String) {
    val action =
      when (event.action) {
        KeyEvent.ACTION_DOWN -> if (event.repeatCount > 0) "repeat ${event.repeatCount}" else "down"
        KeyEvent.ACTION_UP -> "up"
        else -> "action ${event.action}"
      }
    add(
      "${KeyEvent.keyCodeToString(event.keyCode)} $action " +
        "${if (kept) "kept" else "passed to Android"}; $state"
    )
  }

  /** Records [text], such as why presses passed to Android or the command a press ran. */
  @JvmStatic
  fun note(text: String) {
    add(text)
  }

  /** The English name of an audio stream, for the log. */
  @JvmStatic
  fun streamName(stream: Int): String =
    when (stream) {
      AudioManager.USE_DEFAULT_STREAM_TYPE -> "default stream"
      AudioManager.STREAM_VOICE_CALL -> "call"
      AudioManager.STREAM_SYSTEM -> "system"
      AudioManager.STREAM_RING -> "ring"
      AudioManager.STREAM_MUSIC -> "media"
      AudioManager.STREAM_ALARM -> "alarm"
      AudioManager.STREAM_NOTIFICATION -> "notification"
      AudioManager.STREAM_DTMF -> "dial tones"
      AudioManager.STREAM_ACCESSIBILITY -> "accessibility"
      else -> "stream $stream"
    }

  @VisibleForTesting
  internal fun add(text: String) {
    val time = SimpleDateFormat("MM-dd HH:mm:ss.SSS", Locale.ROOT).format(Date())
    synchronized(entries) {
      entries.addLast("$time $text")
      while (entries.size > MAX_ENTRIES) entries.removeFirst()
    }
  }

  /**
   * The volume key presses that have commands, then the entries, oldest first, or null if no press
   * has a command and there are no entries.
   */
  @JvmStatic
  fun read(): String? {
    val commands = commands
    val lines = synchronized(entries) { entries.toList() }
    if (commands == null && lines.isEmpty()) return null
    return (listOf("Commands: ${commands ?: "none"}") + lines).joinToString("\n")
  }

  @VisibleForTesting
  internal fun clear() {
    commands = null
    synchronized(entries) { entries.clear() }
  }
}
