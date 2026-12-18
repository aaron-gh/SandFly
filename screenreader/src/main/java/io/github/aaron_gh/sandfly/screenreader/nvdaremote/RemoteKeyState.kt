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

import android.os.SystemClock
import android.view.InputDevice
import android.view.KeyCharacterMap
import android.view.KeyEvent

/**
 * The keys NVDA on a computer holds down on this phone: turns its key messages into Android key
 * events, with the modifiers held and Caps Lock, and repeats of a held key. At most [MAX_HELD]
 * keys are held; a key pressed beyond that releases the one held longest.
 *
 * As Android's input dispatcher does for a physical keyboard, Meta+Backspace becomes Back and
 * Meta+Enter becomes Home, without Meta, from the down to the up.
 */
class RemoteKeyState(private val clock: () -> Long = SystemClock::uptimeMillis) {
  /** A key event, and the character it types on a US keyboard for a down. */
  data class Key(val event: KeyEvent, val typed: Char?)

  /** A held key: [keyCode] is what its events carry, which Meta [replaced] for Back and Home. */
  private class Held(val keyCode: Int, val replaced: Boolean, val downTime: Long, var repeats: Int)

  private val held = LinkedHashMap<Int, Held>()
  private var capsLock = false

  /**
   * The key events for [message]: its own, after the up of the key held longest when [MAX_HELD]
   * are held. None for keys this phone has no key for, and for the up of a key that isn't held.
   */
  fun translate(message: NvdaProtocol.Message.Key): List<Key> {
    if (message.vkCode == 0 || message.vkCode == WindowsKeys.VK_NONE) return emptyList()
    val keyCode = WindowsKeys.toAndroid(message.vkCode, message.extended)
    if (keyCode == KeyEvent.KEYCODE_UNKNOWN) return emptyList()
    val now = clock()
    val out = ArrayList<Key>(2)
    if (message.pressed) {
      var current = held[keyCode]
      if (current != null) {
        current.repeats++
      } else {
        if (held.size >= MAX_HELD) {
          val oldest = held.keys.first()
          out += Key(up(held.remove(oldest)!!, now), null)
        }
        val sent = replacement(keyCode, metaState())
        current = Held(sent, sent != keyCode, now, 0)
        held[keyCode] = current
        if (keyCode == KeyEvent.KEYCODE_CAPS_LOCK) capsLock = !capsLock
      }
      val meta = metaOf(current) or numLockOf(message)
      val event = event(current.downTime, now, KeyEvent.ACTION_DOWN, current.keyCode, current.repeats, meta)
      out += Key(event, WindowsKeys.typedChar(current.keyCode, meta))
    } else {
      val current = held.remove(keyCode) ?: return emptyList()
      out += Key(event(current.downTime, now, KeyEvent.ACTION_UP, current.keyCode, 0, metaOf(current) or numLockOf(message)), null)
    }
    return out
  }

  /** Releases every held key, other keys before modifiers, and returns their key ups. */
  fun releaseAll(): List<KeyEvent> {
    val now = clock()
    val order = held.keys.sortedBy { if (KeyEvent.isModifierKey(it)) 1 else 0 }
    val ups = ArrayList<KeyEvent>(order.size)
    for (keyCode in order) {
      val current = held.remove(keyCode) ?: continue
      ups += up(current, now)
    }
    return ups
  }

  val heldCount: Int
    get() = held.size

  private fun up(key: Held, now: Long): KeyEvent =
    event(key.downTime, now, KeyEvent.ACTION_UP, key.keyCode, 0, metaOf(key))

  /** The modifiers held, without Meta for a key that Meta replaced. */
  private fun metaOf(key: Held): Int =
    if (key.replaced) metaState() and META_ANY.inv() else metaState()

  private fun metaState(): Int {
    var meta = 0
    if (KeyEvent.KEYCODE_SHIFT_LEFT in held) meta = meta or KeyEvent.META_SHIFT_ON or KeyEvent.META_SHIFT_LEFT_ON
    if (KeyEvent.KEYCODE_SHIFT_RIGHT in held) meta = meta or KeyEvent.META_SHIFT_ON or KeyEvent.META_SHIFT_RIGHT_ON
    if (KeyEvent.KEYCODE_CTRL_LEFT in held) meta = meta or KeyEvent.META_CTRL_ON or KeyEvent.META_CTRL_LEFT_ON
    if (KeyEvent.KEYCODE_CTRL_RIGHT in held) meta = meta or KeyEvent.META_CTRL_ON or KeyEvent.META_CTRL_RIGHT_ON
    if (KeyEvent.KEYCODE_ALT_LEFT in held) meta = meta or KeyEvent.META_ALT_ON or KeyEvent.META_ALT_LEFT_ON
    if (KeyEvent.KEYCODE_ALT_RIGHT in held) meta = meta or KeyEvent.META_ALT_ON or KeyEvent.META_ALT_RIGHT_ON
    if (KeyEvent.KEYCODE_META_LEFT in held) meta = meta or KeyEvent.META_META_ON or KeyEvent.META_META_LEFT_ON
    if (KeyEvent.KEYCODE_META_RIGHT in held) meta = meta or KeyEvent.META_META_ON or KeyEvent.META_META_RIGHT_ON
    if (capsLock) meta = meta or KeyEvent.META_CAPS_LOCK_ON
    return meta
  }

  /** Num Lock for the numpad digits and decimal point, which Windows sends only with it on. */
  private fun numLockOf(message: NvdaProtocol.Message.Key): Int =
    if (message.vkCode in 0x60..0x69 || message.vkCode == 0x6E) KeyEvent.META_NUM_LOCK_ON else 0

  private fun event(downTime: Long, now: Long, action: Int, keyCode: Int, repeats: Int, meta: Int) =
    KeyEvent(
      downTime,
      now,
      action,
      keyCode,
      repeats,
      meta,
      KeyCharacterMap.VIRTUAL_KEYBOARD,
      0,
      0,
      InputDevice.SOURCE_KEYBOARD,
    )

  companion object {
    const val MAX_HELD = 16

    private const val META_ANY = KeyEvent.META_META_ON or KeyEvent.META_META_LEFT_ON or KeyEvent.META_META_RIGHT_ON

    /** Back for Meta+Backspace and Home for Meta+Enter, as on a physical keyboard; else [keyCode]. */
    private fun replacement(keyCode: Int, metaState: Int): Int =
      when {
        metaState and KeyEvent.META_META_ON == 0 -> keyCode
        keyCode == KeyEvent.KEYCODE_DEL -> KeyEvent.KEYCODE_BACK
        keyCode == KeyEvent.KEYCODE_ENTER -> KeyEvent.KEYCODE_HOME
        else -> keyCode
      }
  }
}
