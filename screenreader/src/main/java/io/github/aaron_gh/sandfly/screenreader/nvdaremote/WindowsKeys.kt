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

package io.github.aaron_gh.sandfly.screenreader.nvdaremote

import android.view.KeyEvent

/**
 * Keys as NVDA Remote sends them, Windows virtual keys with set 1 scan codes and the extended flag
 * of a US keyboard, and Android key codes.
 */
object WindowsKeys {
  /** A key of a Windows keyboard. */
  data class WinKey(val vk: Int, val scan: Int, val extended: Boolean)

  const val VK_SHIFT = 0x10
  const val VK_CONTROL = 0x11
  const val VK_MENU = 0x12
  const val VK_INSERT = 0x2D
  const val VK_LSHIFT = 0xA0
  const val VK_LCONTROL = 0xA2
  const val VK_LMENU = 0xA4
  const val VK_LWIN = 0x5B

  /** NVDA sends this before releasing modifiers when control returns to the computer. */
  const val VK_NONE = 0xFF

  private val LETTER_SCANS =
    intArrayOf(
      0x1E, 0x30, 0x2E, 0x20, 0x12, 0x21, 0x22, 0x23, 0x17, 0x24, 0x25, 0x26, 0x32,
      0x31, 0x18, 0x19, 0x10, 0x13, 0x1F, 0x14, 0x16, 0x2F, 0x11, 0x2D, 0x15, 0x2C,
    )

  /** Keys that are the same whatever the Num Lock state, by Android key code. */
  private val FIXED: Map<Int, WinKey> =
    HashMap<Int, WinKey>().apply {
      for (i in 0 until 26) put(KeyEvent.KEYCODE_A + i, WinKey(0x41 + i, LETTER_SCANS[i], false))
      // 1 to 9 have scan codes 2 to 10, and 0 has 11.
      for (i in 1..9) put(KeyEvent.KEYCODE_0 + i, WinKey(0x30 + i, 0x01 + i, false))
      put(KeyEvent.KEYCODE_0, WinKey(0x30, 0x0B, false))
      for (i in 0 until 10) put(KeyEvent.KEYCODE_F1 + i, WinKey(0x70 + i, 0x3B + i, false))
      put(KeyEvent.KEYCODE_F11, WinKey(0x7A, 0x57, false))
      put(KeyEvent.KEYCODE_F12, WinKey(0x7B, 0x58, false))
      put(KeyEvent.KEYCODE_ESCAPE, WinKey(0x1B, 0x01, false))
      put(KeyEvent.KEYCODE_GRAVE, WinKey(0xC0, 0x29, false))
      put(KeyEvent.KEYCODE_MINUS, WinKey(0xBD, 0x0C, false))
      put(KeyEvent.KEYCODE_EQUALS, WinKey(0xBB, 0x0D, false))
      put(KeyEvent.KEYCODE_DEL, WinKey(0x08, 0x0E, false))
      put(KeyEvent.KEYCODE_TAB, WinKey(0x09, 0x0F, false))
      put(KeyEvent.KEYCODE_LEFT_BRACKET, WinKey(0xDB, 0x1A, false))
      put(KeyEvent.KEYCODE_RIGHT_BRACKET, WinKey(0xDD, 0x1B, false))
      put(KeyEvent.KEYCODE_BACKSLASH, WinKey(0xDC, 0x2B, false))
      put(KeyEvent.KEYCODE_CAPS_LOCK, WinKey(0x14, 0x3A, false))
      put(KeyEvent.KEYCODE_SEMICOLON, WinKey(0xBA, 0x27, false))
      put(KeyEvent.KEYCODE_APOSTROPHE, WinKey(0xDE, 0x28, false))
      put(KeyEvent.KEYCODE_ENTER, WinKey(0x0D, 0x1C, false))
      put(KeyEvent.KEYCODE_SHIFT_LEFT, WinKey(VK_LSHIFT, 0x2A, false))
      put(KeyEvent.KEYCODE_COMMA, WinKey(0xBC, 0x33, false))
      put(KeyEvent.KEYCODE_PERIOD, WinKey(0xBE, 0x34, false))
      put(KeyEvent.KEYCODE_SLASH, WinKey(0xBF, 0x35, false))
      put(KeyEvent.KEYCODE_SHIFT_RIGHT, WinKey(0xA1, 0x36, false))
      put(KeyEvent.KEYCODE_CTRL_LEFT, WinKey(VK_LCONTROL, 0x1D, false))
      put(KeyEvent.KEYCODE_META_LEFT, WinKey(VK_LWIN, 0x5B, true))
      put(KeyEvent.KEYCODE_ALT_LEFT, WinKey(VK_LMENU, 0x38, false))
      put(KeyEvent.KEYCODE_SPACE, WinKey(0x20, 0x39, false))
      put(KeyEvent.KEYCODE_ALT_RIGHT, WinKey(0xA5, 0x38, true))
      put(KeyEvent.KEYCODE_META_RIGHT, WinKey(0x5C, 0x5C, true))
      put(KeyEvent.KEYCODE_MENU, WinKey(0x5D, 0x5D, true))
      put(KeyEvent.KEYCODE_CTRL_RIGHT, WinKey(0xA3, 0x1D, true))
      put(KeyEvent.KEYCODE_INSERT, WinKey(VK_INSERT, 0x52, true))
      put(KeyEvent.KEYCODE_MOVE_HOME, WinKey(0x24, 0x47, true))
      put(KeyEvent.KEYCODE_PAGE_UP, WinKey(0x21, 0x49, true))
      put(KeyEvent.KEYCODE_FORWARD_DEL, WinKey(0x2E, 0x53, true))
      put(KeyEvent.KEYCODE_MOVE_END, WinKey(0x23, 0x4F, true))
      put(KeyEvent.KEYCODE_PAGE_DOWN, WinKey(0x22, 0x51, true))
      put(KeyEvent.KEYCODE_DPAD_UP, WinKey(0x26, 0x48, true))
      put(KeyEvent.KEYCODE_DPAD_LEFT, WinKey(0x25, 0x4B, true))
      put(KeyEvent.KEYCODE_DPAD_DOWN, WinKey(0x28, 0x50, true))
      put(KeyEvent.KEYCODE_DPAD_RIGHT, WinKey(0x27, 0x4D, true))
      put(KeyEvent.KEYCODE_SYSRQ, WinKey(0x2C, 0x37, true))
      put(KeyEvent.KEYCODE_SCROLL_LOCK, WinKey(0x91, 0x46, false))
      put(KeyEvent.KEYCODE_BREAK, WinKey(0x13, 0x45, false))
      put(KeyEvent.KEYCODE_NUM_LOCK, WinKey(0x90, 0x45, true))
      put(KeyEvent.KEYCODE_NUMPAD_DIVIDE, WinKey(0x6F, 0x35, true))
      put(KeyEvent.KEYCODE_NUMPAD_MULTIPLY, WinKey(0x6A, 0x37, false))
      put(KeyEvent.KEYCODE_NUMPAD_SUBTRACT, WinKey(0x6D, 0x4A, false))
      put(KeyEvent.KEYCODE_NUMPAD_ADD, WinKey(0x6B, 0x4E, false))
      put(KeyEvent.KEYCODE_NUMPAD_ENTER, WinKey(0x0D, 0x1C, true))
    }

  /** Scan codes of numpad 0 to 9. */
  private val NUMPAD_SCANS = intArrayOf(0x52, 0x4F, 0x50, 0x51, 0x4B, 0x4C, 0x4D, 0x47, 0x48, 0x49)

  /**
   * Virtual keys of numpad 0 to 9 with Num Lock off, which NVDA's desktop layout uses: Insert, End,
   * Down, Page Down, Left, Clear, Right, Home, Up, Page Up, without the extended flag.
   */
  private val NUMPAD_NAVIGATION = intArrayOf(0x2D, 0x23, 0x28, 0x22, 0x25, 0x0C, 0x27, 0x24, 0x26, 0x21)

  /**
   * The Windows key for the Android key [keyCode] pressed with [metaState], or null for keys a
   * Windows keyboard doesn't have, such as Back and the volume keys. Numpad keys are digits with Num
   * Lock on and navigation keys without it, as on Windows.
   */
  fun fromAndroid(keyCode: Int, metaState: Int): WinKey? {
    FIXED[keyCode]?.let {
      return it
    }
    val numLock = metaState and KeyEvent.META_NUM_LOCK_ON != 0
    if (keyCode in KeyEvent.KEYCODE_NUMPAD_0..KeyEvent.KEYCODE_NUMPAD_9) {
      val digit = keyCode - KeyEvent.KEYCODE_NUMPAD_0
      val vk = if (numLock) 0x60 + digit else NUMPAD_NAVIGATION[digit]
      return WinKey(vk, NUMPAD_SCANS[digit], false)
    }
    if (keyCode == KeyEvent.KEYCODE_NUMPAD_DOT) {
      return WinKey(if (numLock) 0x6E else 0x2E, 0x53, false)
    }
    return null
  }

  /**
   * The Android key code for the Windows virtual key [vk], or [KeyEvent.KEYCODE_UNKNOWN]. Navigation
   * keys without the extended flag, the numpad with Num Lock off, are the same navigation keys.
   * Volume and media keys are left out: they would change this phone's volume and playback.
   */
  fun toAndroid(vk: Int, extended: Boolean): Int =
    when (vk) {
      in 0x41..0x5A -> KeyEvent.KEYCODE_A + (vk - 0x41)
      in 0x30..0x39 -> KeyEvent.KEYCODE_0 + (vk - 0x30)
      in 0x70..0x7B -> KeyEvent.KEYCODE_F1 + (vk - 0x70)
      in 0x60..0x69 -> KeyEvent.KEYCODE_NUMPAD_0 + (vk - 0x60)
      0x08 -> KeyEvent.KEYCODE_DEL
      0x09 -> KeyEvent.KEYCODE_TAB
      0x0C -> KeyEvent.KEYCODE_CLEAR
      0x0D -> if (extended) KeyEvent.KEYCODE_NUMPAD_ENTER else KeyEvent.KEYCODE_ENTER
      VK_SHIFT, VK_LSHIFT -> KeyEvent.KEYCODE_SHIFT_LEFT
      0xA1 -> KeyEvent.KEYCODE_SHIFT_RIGHT
      VK_CONTROL -> if (extended) KeyEvent.KEYCODE_CTRL_RIGHT else KeyEvent.KEYCODE_CTRL_LEFT
      VK_LCONTROL -> KeyEvent.KEYCODE_CTRL_LEFT
      0xA3 -> KeyEvent.KEYCODE_CTRL_RIGHT
      VK_MENU -> if (extended) KeyEvent.KEYCODE_ALT_RIGHT else KeyEvent.KEYCODE_ALT_LEFT
      VK_LMENU -> KeyEvent.KEYCODE_ALT_LEFT
      0xA5 -> KeyEvent.KEYCODE_ALT_RIGHT
      0x13 -> KeyEvent.KEYCODE_BREAK
      0x14 -> KeyEvent.KEYCODE_CAPS_LOCK
      0x1B -> KeyEvent.KEYCODE_ESCAPE
      0x20 -> KeyEvent.KEYCODE_SPACE
      0x21 -> KeyEvent.KEYCODE_PAGE_UP
      0x22 -> KeyEvent.KEYCODE_PAGE_DOWN
      0x23 -> KeyEvent.KEYCODE_MOVE_END
      0x24 -> KeyEvent.KEYCODE_MOVE_HOME
      0x25 -> KeyEvent.KEYCODE_DPAD_LEFT
      0x26 -> KeyEvent.KEYCODE_DPAD_UP
      0x27 -> KeyEvent.KEYCODE_DPAD_RIGHT
      0x28 -> KeyEvent.KEYCODE_DPAD_DOWN
      0x2C -> KeyEvent.KEYCODE_SYSRQ
      VK_INSERT -> KeyEvent.KEYCODE_INSERT
      0x2E -> KeyEvent.KEYCODE_FORWARD_DEL
      VK_LWIN -> KeyEvent.KEYCODE_META_LEFT
      0x5C -> KeyEvent.KEYCODE_META_RIGHT
      0x5D -> KeyEvent.KEYCODE_MENU
      0x6A -> KeyEvent.KEYCODE_NUMPAD_MULTIPLY
      0x6B -> KeyEvent.KEYCODE_NUMPAD_ADD
      0x6D -> KeyEvent.KEYCODE_NUMPAD_SUBTRACT
      0x6E -> KeyEvent.KEYCODE_NUMPAD_DOT
      0x6F -> KeyEvent.KEYCODE_NUMPAD_DIVIDE
      0x90 -> KeyEvent.KEYCODE_NUM_LOCK
      0x91 -> KeyEvent.KEYCODE_SCROLL_LOCK
      0xA6 -> KeyEvent.KEYCODE_BACK
      0xBA -> KeyEvent.KEYCODE_SEMICOLON
      0xBB -> KeyEvent.KEYCODE_EQUALS
      0xBC -> KeyEvent.KEYCODE_COMMA
      0xBD -> KeyEvent.KEYCODE_MINUS
      0xBE -> KeyEvent.KEYCODE_PERIOD
      0xBF -> KeyEvent.KEYCODE_SLASH
      0xC0 -> KeyEvent.KEYCODE_GRAVE
      0xDB -> KeyEvent.KEYCODE_LEFT_BRACKET
      0xDC, 0xE2 -> KeyEvent.KEYCODE_BACKSLASH
      0xDD -> KeyEvent.KEYCODE_RIGHT_BRACKET
      0xDE -> KeyEvent.KEYCODE_APOSTROPHE
      else -> KeyEvent.KEYCODE_UNKNOWN
    }

  /**
   * The character that [keyCode] types with [metaState] on a US keyboard, or null for keys that
   * type nothing and for keys pressed with Ctrl, Alt or Meta.
   */
  fun typedChar(keyCode: Int, metaState: Int): Char? {
    if (metaState and (KeyEvent.META_CTRL_ON or KeyEvent.META_ALT_ON or KeyEvent.META_META_ON) != 0) {
      return null
    }
    val shift = metaState and KeyEvent.META_SHIFT_ON != 0
    val caps = metaState and KeyEvent.META_CAPS_LOCK_ON != 0
    if (keyCode in KeyEvent.KEYCODE_A..KeyEvent.KEYCODE_Z) {
      val base = if (shift != caps) 'A' else 'a'
      return base + (keyCode - KeyEvent.KEYCODE_A)
    }
    if (keyCode in KeyEvent.KEYCODE_0..KeyEvent.KEYCODE_9) {
      val digit = keyCode - KeyEvent.KEYCODE_0
      return if (shift) ")!@#$%^&*("[digit] else '0' + digit
    }
    if (keyCode in KeyEvent.KEYCODE_NUMPAD_0..KeyEvent.KEYCODE_NUMPAD_9) {
      return if (metaState and KeyEvent.META_NUM_LOCK_ON != 0) {
        '0' + (keyCode - KeyEvent.KEYCODE_NUMPAD_0)
      } else {
        null
      }
    }
    return when (keyCode) {
      KeyEvent.KEYCODE_SPACE -> ' '
      KeyEvent.KEYCODE_MINUS -> if (shift) '_' else '-'
      KeyEvent.KEYCODE_EQUALS -> if (shift) '+' else '='
      KeyEvent.KEYCODE_LEFT_BRACKET -> if (shift) '{' else '['
      KeyEvent.KEYCODE_RIGHT_BRACKET -> if (shift) '}' else ']'
      KeyEvent.KEYCODE_BACKSLASH -> if (shift) '|' else '\\'
      KeyEvent.KEYCODE_SEMICOLON -> if (shift) ':' else ';'
      KeyEvent.KEYCODE_APOSTROPHE -> if (shift) '"' else '\''
      KeyEvent.KEYCODE_GRAVE -> if (shift) '~' else '`'
      KeyEvent.KEYCODE_COMMA -> if (shift) '<' else ','
      KeyEvent.KEYCODE_PERIOD -> if (shift) '>' else '.'
      KeyEvent.KEYCODE_SLASH -> if (shift) '?' else '/'
      KeyEvent.KEYCODE_NUMPAD_DIVIDE -> '/'
      KeyEvent.KEYCODE_NUMPAD_MULTIPLY -> '*'
      KeyEvent.KEYCODE_NUMPAD_SUBTRACT -> '-'
      KeyEvent.KEYCODE_NUMPAD_ADD -> '+'
      KeyEvent.KEYCODE_NUMPAD_DOT ->
        if (metaState and KeyEvent.META_NUM_LOCK_ON != 0) '.' else null
      else -> null
    }
  }
}
