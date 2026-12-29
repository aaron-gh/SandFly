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

package io.github.aaron_gh.sandfly.screenreader.keypresses

import android.accessibilityservice.AccessibilityService
import android.os.Build
import android.os.SystemClock
import android.view.InputDevice
import android.view.KeyCharacterMap
import android.view.KeyEvent
import io.github.aaron_gh.sandfly.braille.common.LatchedKeyModifiers
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.shizuku.ShizukuShell
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.utils.FeatureSupport
import java.util.function.Consumer

/**
 * The Keyboard keys commands: they press a key, such as Tab or an arrow, or turn on Control, Alt or
 * Shift for the next key. In the text field being edited the key goes through the accessibility
 * input connection; elsewhere it goes through Shizuku.
 */
object KeyPresses {
  private const val TAG = "KeyPresses"

  /** Value prefix of the commands that press a key, such as `PRESS_KEY:SHIFT+TAB`. */
  const val PRESS_PREFIX = "PRESS_KEY:"

  /** Value prefix of the commands that turn on a modifier for the next key. */
  const val MODIFIER_PREFIX = "KEY_MODIFIER:"

  private val MODIFIERS =
    mapOf(
      "CTRL" to (KeyEvent.META_CTRL_ON or KeyEvent.META_CTRL_LEFT_ON),
      "ALT" to (KeyEvent.META_ALT_ON or KeyEvent.META_ALT_LEFT_ON),
      "SHIFT" to (KeyEvent.META_SHIFT_ON or KeyEvent.META_SHIFT_LEFT_ON),
    )

  private val MODIFIER_NAMES =
    mapOf(
      "CTRL" to R.string.key_modifier_control,
      "ALT" to R.string.key_modifier_alt,
      "SHIFT" to R.string.key_modifier_shift,
    )

  /** Returns whether [value] is a Keyboard keys command. */
  @JvmStatic
  fun handles(value: String): Boolean =
    value.startsWith(PRESS_PREFIX) || value.startsWith(MODIFIER_PREFIX)

  /** Parsed `[CTRL+][ALT+][SHIFT+]NAME`: the key code and its meta state, or null. */
  internal data class Key(val keyCode: Int, val metaState: Int)

  internal fun parse(text: String): Key? {
    val parts = text.uppercase().split('+').map { it.trim() }
    if (parts.isEmpty() || parts.any { it.isEmpty() }) return null
    var meta = 0
    for (modifier in parts.dropLast(1)) {
      meta = meta or (MODIFIERS[modifier] ?: return null)
    }
    val name = parts.last()
    val keyCode = KeyEvent.keyCodeFromString("KEYCODE_$name")
    if (keyCode == KeyEvent.KEYCODE_UNKNOWN || MODIFIERS.containsKey(name)) return null
    return Key(keyCode, meta)
  }

  /** Runs the Keyboard keys command [value]; [say] speaks a result. */
  @JvmStatic
  fun run(service: AccessibilityService, value: String, say: Consumer<CharSequence>): Boolean {
    if (value.startsWith(MODIFIER_PREFIX)) {
      val name = value.removePrefix(MODIFIER_PREFIX)
      val meta = MODIFIERS[name] ?: return false
      val label = service.getString(MODIFIER_NAMES.getValue(name))
      val on = LatchedKeyModifiers.toggle(meta) and meta != 0
      say.accept(if (on) label else service.getString(R.string.template_key_modifier_off, label))
      return true
    }
    val key = parse(value.removePrefix(PRESS_PREFIX)) ?: return false
    return press(service, key.keyCode, key.metaState or LatchedKeyModifiers.take(), say)
  }

  /**
   * Presses [keyCode] with [metaState]: in the text field being edited through the accessibility
   * input connection, elsewhere through Shizuku when it allows SandFly.
   */
  @JvmStatic
  fun press(
    service: AccessibilityService,
    keyCode: Int,
    metaState: Int,
    say: Consumer<CharSequence>,
  ): Boolean {
    val now = SystemClock.uptimeMillis()
    val down = event(now, KeyEvent.ACTION_DOWN, keyCode, metaState)
    val up = event(now, KeyEvent.ACTION_UP, keyCode, metaState)
    if (
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        FeatureSupport.supportInputConnectionByA11yService()
    ) {
      val connection = service.inputMethod?.currentInputConnection
      if (connection != null) {
        connection.sendKeyEvent(down)
        connection.sendKeyEvent(up)
        return true
      }
    }
    if (!ShizukuShell.isAllowed()) {
      say.accept(service.getString(R.string.keyboard_keys_need_shizuku))
      return false
    }
    ShizukuShell.call(service, { shell ->
      val error = shell.injectKey(down) ?: shell.injectKey(up)
      if (error != null) LogUtils.w(TAG, "Key %d not pressed: %s", keyCode, error)
      error == null
    }) {}
    return true
  }

  private fun event(time: Long, action: Int, keyCode: Int, metaState: Int) =
    KeyEvent(
      time,
      time,
      action,
      keyCode,
      /* repeat= */ 0,
      metaState,
      KeyCharacterMap.VIRTUAL_KEYBOARD,
      /* scancode= */ 0,
      KeyEvent.FLAG_SOFT_KEYBOARD or KeyEvent.FLAG_KEEP_TOUCH_MODE,
      InputDevice.SOURCE_KEYBOARD,
    )
}
