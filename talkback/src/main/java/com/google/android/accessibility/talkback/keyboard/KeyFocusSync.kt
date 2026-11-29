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
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import com.google.android.accessibility.talkback.actor.FocusActor
import com.google.android.accessibility.talkback.focusmanagement.AccessibilityFocusMonitor
import com.google.android.accessibility.utils.AccessibilityNodeInfoUtils
import com.google.android.accessibility.utils.Performance.EventId
import com.google.android.accessibility.utils.WebInterfaceUtils
import com.google.android.libraries.accessibility.utils.log.LogUtils

/**
 * Gives input focus to the item with accessibility focus before a navigation key goes to the app,
 * so that the app moves on from that item. Otherwise the first such key after the screen was
 * touched only takes the window out of touch mode, which gives input focus to the window's first
 * item, and accessibility focus follows it there. Later keys move on from wherever input focus was
 * left, not from the item explored by touch since.
 */
object KeyFocusSync {
  private const val TAG = "KeyFocusSync"

  private const val MODIFIERS =
    KeyEvent.META_SHIFT_MASK or
      KeyEvent.META_ALT_MASK or
      KeyEvent.META_CTRL_MASK or
      KeyEvent.META_META_MASK or
      KeyEvent.META_SYM_ON or
      KeyEvent.META_FUNCTION_ON

  /** How a key passed to the app uses input focus. */
  internal enum class Kind {
    /** Moves input focus, such as an arrow or Tab. */
    MOVE,
    /** Activates the item with input focus, such as Enter. */
    ACTIVATE,
  }

  /** Returns how the key moves or uses input focus, or null for a key that doesn't. */
  @JvmStatic
  internal fun kindOf(keyCode: Int, metaState: Int): Kind? {
    val modifiers = metaState and MODIFIERS
    val noModifiers = modifiers == 0
    return when (keyCode) {
      KeyEvent.KEYCODE_DPAD_UP,
      KeyEvent.KEYCODE_DPAD_DOWN,
      KeyEvent.KEYCODE_DPAD_LEFT,
      KeyEvent.KEYCODE_DPAD_RIGHT,
      KeyEvent.KEYCODE_PAGE_UP,
      KeyEvent.KEYCODE_PAGE_DOWN,
      KeyEvent.KEYCODE_MOVE_HOME,
      KeyEvent.KEYCODE_MOVE_END -> if (noModifiers) Kind.MOVE else null
      KeyEvent.KEYCODE_TAB ->
        if ((modifiers and KeyEvent.META_SHIFT_MASK.inv()) == 0) {
          Kind.MOVE
        } else {
          null
        }
      KeyEvent.KEYCODE_ENTER,
      KeyEvent.KEYCODE_NUMPAD_ENTER,
      KeyEvent.KEYCODE_DPAD_CENTER -> if (noModifiers) Kind.ACTIVATE else null
      else -> null
    }
  }

  /**
   * Called for a key press that goes to the app. An arrow, Tab, Page Up/Down or Home/End moves
   * input focus to the item with accessibility focus first. Enter does so only while no item in
   * the window has input focus, when the key would otherwise only leave touch mode; while an item
   * has it, Enter goes to that item, as apps expect.
   */
  @JvmStatic
  fun beforeKeyToApp(
    event: KeyEvent,
    focusMonitor: AccessibilityFocusMonitor?,
    focuser: FocusActor?,
    eventId: EventId?,
  ) {
    if (event.action != KeyEvent.ACTION_DOWN || event.repeatCount != 0) return
    if (focusMonitor == null || focuser == null || eventId == null) return
    val kind = kindOf(event.keyCode, event.metaState) ?: return
    val node = focusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false) ?: return
    if (!needsInputFocus(node)) return
    val window = AccessibilityNodeInfoUtils.getWindow(node) ?: return
    // Keys go to the window with input focus; one in another window would move it there.
    if (!window.isFocused) return
    if (kind == Kind.ACTIVATE &&
      window.root?.findFocus(AccessibilityNodeInfoCompat.FOCUS_INPUT) != null
    ) {
      return
    }
    LogUtils.d(TAG, "Input focus to the accessibility focus before key %d", event.keyCode)
    focuser.setInputFocus(node, eventId)
  }

  /**
   * Whether [node] can take input focus and hasn't got it. Text fields are left alone, since input
   * focus starts editing some of them; web content moves its own input focus.
   */
  private fun needsInputFocus(node: AccessibilityNodeInfoCompat): Boolean =
    node.isFocusable &&
      !node.isFocused &&
      !node.isEditable &&
      !WebInterfaceUtils.supportsWebActions(node)
}
