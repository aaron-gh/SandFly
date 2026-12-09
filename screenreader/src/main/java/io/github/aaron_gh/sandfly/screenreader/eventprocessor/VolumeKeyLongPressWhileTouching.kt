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
 * Volume keys > Volume up long press while touching the screen, and Volume down long press while
 * touching the screen: a volume key with such a command, pressed while a finger is on the screen,
 * is kept from the speech volume change of a finger on the screen until it is known to be a long
 * press. Holding it runs the command once; releasing it sooner changes the speech volume as a press
 * with a finger on the screen does.
 */
class VolumeKeyLongPressWhileTouching(
  private val timer: VolumeKeyPresses.Timer,
  private val callbacks: Callbacks,
) {
  interface Callbacks {
    /** Whether a finger is on the screen now, and the commands may run. */
    fun touching(): Boolean

    /** Runs the command with gesture value [command]. */
    fun perform(command: String)

    /** Changes the volume as a press of [keyCode] with a finger on the screen does. */
    fun shortPress(keyCode: Int)
  }

  private enum class State {
    /** The key is held, not yet for the long press. */
    HELD,
    /** The long press ran its command; the release is kept. */
    DONE,
    /** Nothing more happens until the key is released, which is kept. */
    IGNORED,
  }

  private var upCommand: String? = null
  private var downCommand: String? = null
  private var longPressMs = 400L

  /** The key of the press being handled, or 0 when there is none. */
  private var key = 0
  private var state = State.HELD

  /** Whether each volume key is pressed now, whether or not this handles its press. */
  private var volumeUpDown = false
  private var volumeDownDown = false

  /** Sets the commands of the long presses, null for none, and the long press time. */
  fun setCommands(up: String?, down: String?, longPressMs: Long) {
    upCommand = up
    downCommand = down
    this.longPressMs = longPressMs
    if (up == null && down == null) {
      cancel()
    }
  }

  /** Whether either key has a command. */
  val isUsed: Boolean
    get() = upCommand != null || downCommand != null

  /** Notes that [keyCode] was pressed ([down]) or released, for every volume key event. */
  fun onKeyState(keyCode: Int, down: Boolean) {
    when (keyCode) {
      KeyEvent.KEYCODE_VOLUME_UP -> volumeUpDown = down
      KeyEvent.KEYCODE_VOLUME_DOWN -> volumeDownDown = down
    }
  }

  /**
   * Handles a press, or a [repeated] press while the key is held, and returns whether it is kept.
   * [canUse] says whether the command may run now, apart from the finger on the screen; it is asked
   * only for the first press of a key with a command while a finger is on the screen.
   */
  fun onKeyDown(keyCode: Int, repeated: Boolean, canUse: () -> Boolean): Boolean {
    if (!VolumeKeyPresses.isVolumeKey(keyCode)) {
      return false
    }
    if (repeated) {
      return keyCode == key
    }
    if (key != 0) {
      if (keyCode != key) {
        // Both volume keys: the accessibility shortcut, or unlocking touch. The release of the
        // first key stays kept, as its press was.
        timer.cancel()
        state = State.IGNORED
        return false
      }
      // The release went elsewhere.
      cancel()
    }
    val command = commandFor(keyCode) ?: return false
    if (isDown(otherKey(keyCode)) || !callbacks.touching() || !canUse()) {
      return false
    }
    key = keyCode
    state = State.HELD
    timer.schedule(longPressMs) { onHeld(command) }
    return true
  }

  /** Handles a release and returns whether it is kept. */
  fun onKeyUp(keyCode: Int): Boolean {
    if (key == 0 || keyCode != key) {
      return false
    }
    timer.cancel()
    val shortPress = state == State.HELD
    reset()
    if (shortPress) {
      callbacks.shortPress(keyCode)
    }
    return true
  }

  /** Forgets the press, without running a command or changing the volume. */
  fun cancel() {
    timer.cancel()
    reset()
  }

  /** Forgets the press and which keys are pressed, as releases may not come with the screen off. */
  fun onScreenOff() {
    cancel()
    volumeUpDown = false
    volumeDownDown = false
  }

  /** The press being handled, for problem reports, such as "touch long press: up DONE". */
  fun describe(): String =
    "touch long press: " +
      if (key == 0) "none" else "${if (key == KeyEvent.KEYCODE_VOLUME_UP) "up" else "down"} $state"

  private fun onHeld(command: String) {
    if (key == 0 || state != State.HELD) {
      return
    }
    if (!callbacks.touching()) {
      // The finger lifted first: the release changes the speech volume, as the finger was on the
      // screen at the key down.
      return
    }
    state = State.DONE
    callbacks.perform(command)
  }

  private fun reset() {
    key = 0
    state = State.HELD
  }

  private fun commandFor(keyCode: Int): String? =
    when (keyCode) {
      KeyEvent.KEYCODE_VOLUME_UP -> upCommand
      KeyEvent.KEYCODE_VOLUME_DOWN -> downCommand
      else -> null
    }

  private fun isDown(keyCode: Int): Boolean =
    when (keyCode) {
      KeyEvent.KEYCODE_VOLUME_UP -> volumeUpDown
      KeyEvent.KEYCODE_VOLUME_DOWN -> volumeDownDown
      else -> false
    }

  private fun otherKey(keyCode: Int): Int =
    if (keyCode == KeyEvent.KEYCODE_VOLUME_UP) {
      KeyEvent.KEYCODE_VOLUME_DOWN
    } else {
      KeyEvent.KEYCODE_VOLUME_UP
    }
}
