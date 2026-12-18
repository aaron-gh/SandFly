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

import android.accessibilityservice.AccessibilityService
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.annotation.MainThread
import androidx.annotation.RequiresApi
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.screenreader.SandFlyService

/**
 * Gives keys from NVDA that SandFly didn't take to the focused input: on Android 13 and later
 * through the input connection of the field with input focus, otherwise by setting its text. With
 * no text field, Enter activates the item with SandFly focus.
 *
 * Back and Home, which [RemoteKeyState] makes of Meta+Backspace and Meta+Enter, go back and home,
 * as on a physical keyboard. So does Escape, and Alt+Escape goes home, except where an input
 * connection belongs to an input that isn't a text field, such as a terminal, which gets Escape.
 * Text fields don't take Escape, and the input connection doesn't tell whether a key was used.
 */
@MainThread
internal class RemoteKeyInput(private val service: SandFlyService) {
  /** Keys whose down went to the input connection, so that their up goes there too. */
  private val connectionKeys = HashSet<Int>()

  fun deliver(event: KeyEvent, typed: Char?) {
    try {
      if (toGlobalAction(event)) return
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && toConnection(event, typed)) return
      if (event.action == KeyEvent.ACTION_UP) return
      val field = service.findFocus(AccessibilityNodeInfo.FOCUS_INPUT)?.takeIf { it.isEditable }
      if (field != null) {
        edit(field, event, typed)
      } else if (event.repeatCount == 0) {
        act(event)
      }
    } catch (e: RuntimeException) {
      // The field or window went away while the key was given to it.
      LogUtils.w(TAG, "Key not delivered: %s", e)
    }
  }

  /**
   * Performs the global action for the down of Back, Home or Escape, once for a held key. Returns
   * false for other keys, ups, and Escape that goes to the input connection.
   */
  private fun toGlobalAction(event: KeyEvent): Boolean {
    if (event.action != KeyEvent.ACTION_DOWN) return false
    val escapeToConnection =
      event.keyCode == KeyEvent.KEYCODE_ESCAPE &&
        if (event.repeatCount > 0) {
          event.keyCode in connectionKeys
        } else {
          Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            service.inputMethod?.currentInputConnection != null &&
            service.findFocus(AccessibilityNodeInfo.FOCUS_INPUT)?.isEditable != true
        }
    val action = globalAction(event.keyCode, event.metaState, escapeToConnection) ?: return false
    if (event.repeatCount == 0) service.performGlobalAction(action)
    return true
  }

  /** Forgets keys given to the input connection, when their ups won't come. */
  fun reset() {
    connectionKeys.clear()
  }

  /**
   * Gives [event] to the input connection of the field with input focus. Returns false when there
   * is none, or for the up of a key whose down didn't go there.
   */
  @RequiresApi(Build.VERSION_CODES.TIRAMISU)
  private fun toConnection(event: KeyEvent, typed: Char?): Boolean {
    if (event.action == KeyEvent.ACTION_UP) {
      if (!connectionKeys.remove(event.keyCode)) return false
      service.inputMethod?.currentInputConnection?.sendKeyEvent(event)
      return true
    }
    val connection = service.inputMethod?.currentInputConnection ?: return false
    if (typed != null) {
      connection.commitText(typed.toString(), 1, null)
    } else {
      connection.sendKeyEvent(event)
      if (connectionKeys.size < RemoteKeyState.MAX_HELD) connectionKeys += event.keyCode
    }
    return true
  }

  /** Types into [field] without an input connection: characters, Backspace, Delete and Enter. */
  private fun edit(field: AccessibilityNodeInfo, event: KeyEvent, typed: Char?) {
    val text = if (field.isShowingHintText) "" else field.text?.toString().orEmpty()
    var start = field.textSelectionStart
    var end = field.textSelectionEnd
    if (start < 0 || end < 0 || start > text.length || end > text.length) {
      start = text.length
      end = text.length
    }
    val from = minOf(start, end)
    val to = maxOf(start, end)
    val (changed, cursor) =
      when {
        typed != null -> text.replaceRange(from, to, typed.toString()) to from + 1
        event.keyCode == KeyEvent.KEYCODE_DEL ->
          when {
            from < to -> text.removeRange(from, to) to from
            from > 0 -> text.offsetByCodePoints(from, -1).let { text.removeRange(it, from) to it }
            else -> return
          }
        event.keyCode == KeyEvent.KEYCODE_FORWARD_DEL ->
          when {
            from < to -> text.removeRange(from, to) to from
            to < text.length -> text.removeRange(from, text.offsetByCodePoints(to, 1)) to from
            else -> return
          }
        event.keyCode == KeyEvent.KEYCODE_ENTER || event.keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER -> {
          if (!field.isMultiLine) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
              field.performAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_IME_ENTER.id)
            }
            return
          }
          text.replaceRange(from, to, "\n") to from + 1
        }
        else -> return
      }
    val args = Bundle()
    args.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, changed)
    if (field.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)) {
      val selection = Bundle()
      selection.putInt(AccessibilityNodeInfo.ACTION_ARGUMENT_SELECTION_START_INT, cursor)
      selection.putInt(AccessibilityNodeInfo.ACTION_ARGUMENT_SELECTION_END_INT, cursor)
      field.performAction(AccessibilityNodeInfo.ACTION_SET_SELECTION, selection)
    }
  }

  /** Enter activates the item with SandFly focus. */
  private fun act(event: KeyEvent) {
    when (event.keyCode) {
      KeyEvent.KEYCODE_ENTER,
      KeyEvent.KEYCODE_NUMPAD_ENTER ->
        service.findFocus(AccessibilityNodeInfo.FOCUS_ACCESSIBILITY)?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
    }
  }

  internal companion object {
    private const val TAG = "NvdaRemoteKeyInput"

    /**
     * The global action for [keyCode] with [metaState], or null for a key the input gets: Back and
     * Home, and Escape unless [escapeToConnection]: Alt+Escape goes home, other Escape back.
     */
    fun globalAction(keyCode: Int, metaState: Int, escapeToConnection: Boolean): Int? =
      when (keyCode) {
        KeyEvent.KEYCODE_BACK -> AccessibilityService.GLOBAL_ACTION_BACK
        KeyEvent.KEYCODE_HOME -> AccessibilityService.GLOBAL_ACTION_HOME
        KeyEvent.KEYCODE_ESCAPE ->
          when {
            escapeToConnection -> null
            metaState and KeyEvent.META_ALT_ON != 0 -> AccessibilityService.GLOBAL_ACTION_HOME
            else -> AccessibilityService.GLOBAL_ACTION_BACK
          }
        else -> null
      }
  }
}
