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

package com.google.android.accessibility.talkback.keyboard

import android.view.KeyEvent

/**
 * The braille keys of the SandFly keyboard's braille input: which key of a physical keyboard is
 * which dot, and the cells that presses of them make. Keys are the positions of a US keyboard, as
 * Android's key codes are, whatever the layout types on them.
 *
 * - [Layout.PERKINS]: F D S for dots 1 2 3 and J K L for dots 4 5 6, as on a Perkins brailler,
 *   with A and semicolon for dots 7 and 8.
 * - [Layout.LEFT_HAND]: Q W E for dots 1 2 3 and A S D for dots 4 5 6, the cell turned on its side:
 *   the top row is its left column.
 * - [Layout.RIGHT_HAND]: Y U I for dots 1 2 3 and H J K for dots 4 5 6, the same on the right.
 *
 * With keys pressed together, a cell is typed when the last of its keys is released. With one key
 * at a time, each press adds its dot to the cell being built, or takes it away when the dot is
 * already in it, and Space types the cell.
 */
class BrailleKeys(var layout: Layout = Layout.PERKINS, var oneAtATime: Boolean = false) {

  enum class Layout(
    /** The setting value. */
    val value: String,
    /** The key code of each dot, from dot 1. */
    val keys: IntArray,
  ) {
    PERKINS(
      // The value it was saved with before it was named after the Perkins brailler.
      "both_hands",
      intArrayOf(
        KeyEvent.KEYCODE_F,
        KeyEvent.KEYCODE_D,
        KeyEvent.KEYCODE_S,
        KeyEvent.KEYCODE_J,
        KeyEvent.KEYCODE_K,
        KeyEvent.KEYCODE_L,
        KeyEvent.KEYCODE_A,
        KeyEvent.KEYCODE_SEMICOLON,
      ),
    ),
    LEFT_HAND(
      "left_hand",
      intArrayOf(
        KeyEvent.KEYCODE_Q,
        KeyEvent.KEYCODE_W,
        KeyEvent.KEYCODE_E,
        KeyEvent.KEYCODE_A,
        KeyEvent.KEYCODE_S,
        KeyEvent.KEYCODE_D,
      ),
    ),
    RIGHT_HAND(
      "right_hand",
      intArrayOf(
        KeyEvent.KEYCODE_Y,
        KeyEvent.KEYCODE_U,
        KeyEvent.KEYCODE_I,
        KeyEvent.KEYCODE_H,
        KeyEvent.KEYCODE_J,
        KeyEvent.KEYCODE_K,
      ),
    );

    /** The dot of [keyCode], 1 to 8, or 0 where it isn't a braille key. */
    fun dotOf(keyCode: Int): Int {
      val index = keys.indexOf(keyCode)
      return if (index < 0) 0 else index + 1
    }

    companion object {
      fun of(value: String?): Layout = entries.firstOrNull { it.value == value } ?: PERKINS
    }
  }

  /** The dots of the braille keys held down, and of the cell they make, as bits from dot 1. */
  private var held = 0
  private var chord = 0

  /** The dots of the cell being built one key at a time. */
  var pending = 0
    private set

  /** Whether any braille key is down. */
  val anyHeld: Boolean
    get() = held != 0

  /** Forgets the keys held and the cell being built. */
  fun reset() {
    held = 0
    chord = 0
    pending = 0
  }

  /** Clears the cell being built; returns whether it had dots. */
  fun clearPending(): Boolean {
    val had = pending != 0
    pending = 0
    return had
  }

  /**
   * Follows the press of braille key [dot]. Returns the dots of the cell being built one key at a
   * time after it, or -1 with keys pressed together, where the release types the cell.
   */
  fun press(dot: Int): Int {
    val bit = 1 shl (dot - 1)
    if (oneAtATime) {
      pending = pending xor bit
      return pending
    }
    held = held or bit
    chord = chord or bit
    return -1
  }

  /**
   * Follows the release of braille key [dot]. Returns the dots of the cell to type, with keys
   * pressed together when it was the last held, else 0.
   */
  fun release(dot: Int): Int {
    if (oneAtATime) return 0
    val bit = 1 shl (dot - 1)
    // A key pressed before braille input started.
    if (held and bit == 0) return 0
    held = held and bit.inv()
    if (held != 0) return 0
    val cell = chord
    chord = 0
    return cell
  }

  /** Takes the cell built one key at a time to type it, or 0 without one. */
  fun takePending(): Int {
    val cell = pending
    pending = 0
    return cell
  }

  companion object {
    /** The dot numbers of [dots], bits from dot 1, as text such as "125". */
    fun dotNumbers(dots: Int): String = buildString {
      for (dot in 1..8) if (dots and (1 shl (dot - 1)) != 0) append(dot)
    }
  }
}
