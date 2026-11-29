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
 * The keys that the keyboard shortcut dialog keeps for itself: Enter alone saves, Backspace alone
 * clears, Ctrl + Backspace sets the default shortcut and Escape alone cancels. With Record Enter,
 * Backspace and Escape on, the dialog records them as it records other keys.
 */
object ShortcutDialogKeys {
  /** What a key the dialog keeps does. */
  enum class Role {
    SAVE,
    CLEAR,
    RESET,
    CANCEL,
  }

  /**
   * The role of [keyCode] pressed with [modifiers], as [KeyComboManager.modifiersOf] gives them,
   * a held SandFly key among them, or null when the dialog records the key. Ctrl + Backspace
   * resets only where [resets]; [recordsThem] is Record Enter, Backspace and Escape.
   */
  @JvmStatic
  fun roleOf(keyCode: Int, modifiers: Int, resets: Boolean, recordsThem: Boolean): Role? {
    if (recordsThem) {
      return null
    }
    val alone = modifiers == KeyComboModel.NO_MODIFIER
    return when (keyCode) {
      KeyEvent.KEYCODE_ENTER -> if (alone) Role.SAVE else null
      KeyEvent.KEYCODE_ESCAPE -> if (alone) Role.CANCEL else null
      KeyEvent.KEYCODE_DEL ->
        when {
          alone -> Role.CLEAR
          resets && modifiers == KeyEvent.META_CTRL_ON -> Role.RESET
          else -> null
        }
      else -> null
    }
  }

  /** Whether [keyCode] is Enter, Backspace or Escape, which the dialog can keep. */
  @JvmStatic
  fun isDialogKey(keyCode: Int): Boolean =
    keyCode == KeyEvent.KEYCODE_ENTER ||
      keyCode == KeyEvent.KEYCODE_DEL ||
      keyCode == KeyEvent.KEYCODE_ESCAPE
}
