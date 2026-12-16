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

package io.github.aaron_gh.sandfly.screenreader.eventprocessor

import android.view.KeyEvent

/**
 * Volume keys > Volume up and down together: runs its command when both volume keys are pressed
 * together and released quickly, while touch isn't locked (touch lock takes both keys first to
 * unlock). While the device is locked, the command of When the screen is locked runs instead, when
 * it has one.
 *
 * The second key counts only when it goes down within [TOGETHER_MS] of the first, and the command
 * runs when the first of the two is released within [MAX_HOLD_MS] of the second going down, so that
 * holding both keys for the accessibility shortcut of Android runs nothing. From the second key's
 * press on, both keys' repeats and releases are kept from Android, as touch lock keeps them; the
 * first key's press has gone where it went before the second came.
 *
 * Times are the events' times, in the uptime clock.
 */
class VolumeKeysTogether(private val callbacks: Callbacks) {

  interface Callbacks {
    /** Runs the command with gesture value [command]. */
    fun perform(command: String)
  }

  /** The command, or null when Volume up and down together is unassigned. */
  private var command: String? = null
  /** The command while the device is locked, or null when there is none then. */
  private var lockedCommand: String? = null

  /** When each key went down, or [NOT_DOWN] while it is up. */
  private var upDownAt = NOT_DOWN
  private var downDownAt = NOT_DOWN

  /** When the second key went down, for the keys taken; [NOT_DOWN] when they aren't. */
  private var takenAt = NOT_DOWN
  /** The command of the keys taken, which runs at most once, on the first release. */
  private var takenCommand: String? = null
  /** The keys whose repeats and release are kept from Android. */
  private val keptKeys = mutableSetOf<Int>()

  /**
   * Sets the command, null for none, and the command while the device is locked, [lockedCommand],
   * which is [command] unless When the screen is locked has its own. Keys already taken stay taken
   * until released.
   */
  fun setCommand(command: String?, lockedCommand: String? = command) {
    this.command = command
    this.lockedCommand = lockedCommand
  }

  /** Whether Volume up and down together has a command, locked or not. */
  val isUsed: Boolean
    get() = command != null || lockedCommand != null

  /**
   * Notes that [keyCode] went down ([down], a first press, not a repeat) or up at [time]. Called for
   * every volume key event before anything else can take it.
   */
  fun onKeyState(keyCode: Int, down: Boolean, time: Long) {
    val at = if (down) time else NOT_DOWN
    when (keyCode) {
      KeyEvent.KEYCODE_VOLUME_UP -> upDownAt = at
      KeyEvent.KEYCODE_VOLUME_DOWN -> downDownAt = at
    }
  }

  /**
   * Handles a volume key event: a first press, a [repeated] press or a release ([down] false) of
   * [keyCode] at [time]. Returns whether it is kept from Android: for a first press, that both keys
   * were taken now, so whatever counted the first key's press should forget it. [locked] says
   * whether the device is locked, which chooses the command, and [canUse] whether the keys may be
   * taken now; both are asked only when the second key goes down in time, [canUse] only when there
   * is a command for the device as it is.
   */
  fun onKeyEvent(
    keyCode: Int,
    down: Boolean,
    repeated: Boolean,
    time: Long,
    locked: () -> Boolean = { false },
    canUse: () -> Boolean,
  ): Boolean {
    if (!VolumeKeyPresses.isVolumeKey(keyCode)) {
      return false
    }
    if (!down) {
      if (!keptKeys.remove(keyCode)) {
        return false
      }
      val command = takenCommand
      takenCommand = null
      if (command != null && time - takenAt <= MAX_HOLD_MS) {
        callbacks.perform(command)
      }
      if (keptKeys.isEmpty()) {
        takenAt = NOT_DOWN
      }
      return true
    }
    if (repeated) {
      return keyCode in keptKeys
    }
    if (keyCode in keptKeys) {
      // A new press of a kept key: its release was lost, such as with the screen turning off.
      forgetTaken()
    }
    if (!isUsed) {
      return false
    }
    val otherAt = downAt(otherKey(keyCode))
    if (takenAt != NOT_DOWN || otherAt == NOT_DOWN || time - otherAt !in 0..TOGETHER_MS) {
      return false
    }
    val command = (if (locked()) lockedCommand else command) ?: return false
    if (!canUse()) {
      return false
    }
    takenAt = time
    takenCommand = command
    keptKeys += listOf(KeyEvent.KEYCODE_VOLUME_UP, KeyEvent.KEYCODE_VOLUME_DOWN)
    return true
  }

  /** Forgets the keys taken and the keys down, whose releases may not come with the screen off. */
  fun forget() {
    forgetTaken()
    upDownAt = NOT_DOWN
    downDownAt = NOT_DOWN
  }

  private fun forgetTaken() {
    keptKeys.clear()
    takenAt = NOT_DOWN
    takenCommand = null
  }

  /** The keys down and taken, for problem reports. */
  fun describe(): String =
    when {
      keptKeys.isEmpty() -> "together: none taken"
      takenCommand != null -> "together: ${keptKeys.size} taken, command pending"
      else -> "together: ${keptKeys.size} taken"
    }

  private fun downAt(keyCode: Int): Long =
    if (keyCode == KeyEvent.KEYCODE_VOLUME_UP) upDownAt else downDownAt

  private fun otherKey(keyCode: Int): Int =
    if (keyCode == KeyEvent.KEYCODE_VOLUME_UP) KeyEvent.KEYCODE_VOLUME_DOWN
    else KeyEvent.KEYCODE_VOLUME_UP

  companion object {
    private const val NOT_DOWN = Long.MIN_VALUE

    /** Longest time from the first key's press to the second's for them to count as together. */
    const val TOGETHER_MS = 250L

    /**
     * Longest time from the second key's press to the first release for the command to run, well
     * under the 3 seconds of the accessibility shortcut.
     */
    const val MAX_HOLD_MS = 1000L
  }
}
