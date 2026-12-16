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
import io.github.aaron_gh.sandfly.screenreader.nvdaremote.WindowsKeys.WinKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WindowsKeysTest {
  @Test
  fun lettersAndDigitsHaveWindowsScanCodes() {
    assertEquals(WinKey(0x41, 0x1E, false), WindowsKeys.fromAndroid(KeyEvent.KEYCODE_A, 0))
    assertEquals(WinKey(0x5A, 0x2C, false), WindowsKeys.fromAndroid(KeyEvent.KEYCODE_Z, 0))
    assertEquals(WinKey(0x31, 0x02, false), WindowsKeys.fromAndroid(KeyEvent.KEYCODE_1, 0))
    assertEquals(WinKey(0x30, 0x0B, false), WindowsKeys.fromAndroid(KeyEvent.KEYCODE_0, 0))
    assertEquals(WinKey(0x7A, 0x57, false), WindowsKeys.fromAndroid(KeyEvent.KEYCODE_F11, 0))
  }

  @Test
  fun navigationKeysAreExtended() {
    // Linux scan codes differ: KEY_UP is 103, Windows' Up is 0x48 with the extended flag.
    assertEquals(WinKey(0x26, 0x48, true), WindowsKeys.fromAndroid(KeyEvent.KEYCODE_DPAD_UP, 0))
    assertEquals(WinKey(0x2D, 0x52, true), WindowsKeys.fromAndroid(KeyEvent.KEYCODE_INSERT, 0))
    assertEquals(WinKey(0xA3, 0x1D, true), WindowsKeys.fromAndroid(KeyEvent.KEYCODE_CTRL_RIGHT, 0))
    assertEquals(WinKey(0x0D, 0x1C, true), WindowsKeys.fromAndroid(KeyEvent.KEYCODE_NUMPAD_ENTER, 0))
    assertEquals(WinKey(0x0D, 0x1C, false), WindowsKeys.fromAndroid(KeyEvent.KEYCODE_ENTER, 0))
  }

  @Test
  fun numpadFollowsNumLock() {
    assertEquals(WinKey(0x67, 0x47, false), WindowsKeys.fromAndroid(KeyEvent.KEYCODE_NUMPAD_7, KeyEvent.META_NUM_LOCK_ON))
    // Num Lock off: Home without the extended flag, NVDA's numpad 7 in the desktop layout.
    assertEquals(WinKey(0x24, 0x47, false), WindowsKeys.fromAndroid(KeyEvent.KEYCODE_NUMPAD_7, 0))
    assertEquals(WinKey(0x2D, 0x52, false), WindowsKeys.fromAndroid(KeyEvent.KEYCODE_NUMPAD_0, 0))
    assertEquals(WinKey(0x0C, 0x4C, false), WindowsKeys.fromAndroid(KeyEvent.KEYCODE_NUMPAD_5, 0))
  }

  @Test
  fun phoneKeysHaveNoWindowsKey() {
    assertNull(WindowsKeys.fromAndroid(KeyEvent.KEYCODE_VOLUME_DOWN, 0))
    assertNull(WindowsKeys.fromAndroid(KeyEvent.KEYCODE_BACK, 0))
    assertNull(WindowsKeys.fromAndroid(KeyEvent.KEYCODE_HOME, 0))
    assertNull(WindowsKeys.fromAndroid(KeyEvent.KEYCODE_POWER, 0))
  }

  @Test
  fun everyWindowsKeyMapsBack() {
    for (keyCode in 0..KeyEvent.getMaxKeyCode()) {
      val win = WindowsKeys.fromAndroid(keyCode, KeyEvent.META_NUM_LOCK_ON) ?: continue
      assertEquals("key code $keyCode", keyCode, WindowsKeys.toAndroid(win.vk, win.extended))
    }
  }

  @Test
  fun virtualKeysToAndroid() {
    assertEquals(KeyEvent.KEYCODE_CTRL_RIGHT, WindowsKeys.toAndroid(WindowsKeys.VK_CONTROL, true))
    assertEquals(KeyEvent.KEYCODE_CTRL_LEFT, WindowsKeys.toAndroid(WindowsKeys.VK_CONTROL, false))
    assertEquals(KeyEvent.KEYCODE_ALT_RIGHT, WindowsKeys.toAndroid(WindowsKeys.VK_MENU, true))
    assertEquals(KeyEvent.KEYCODE_DPAD_DOWN, WindowsKeys.toAndroid(0x28, false))
    assertEquals(KeyEvent.KEYCODE_UNKNOWN, WindowsKeys.toAndroid(0xAE, true))
    assertEquals(KeyEvent.KEYCODE_UNKNOWN, WindowsKeys.toAndroid(WindowsKeys.VK_NONE, false))
  }

  @Test
  fun typedCharactersOfAUsKeyboard() {
    assertEquals('a', WindowsKeys.typedChar(KeyEvent.KEYCODE_A, 0))
    assertEquals('A', WindowsKeys.typedChar(KeyEvent.KEYCODE_A, KeyEvent.META_SHIFT_ON))
    assertEquals('A', WindowsKeys.typedChar(KeyEvent.KEYCODE_A, KeyEvent.META_CAPS_LOCK_ON))
    assertEquals('a', WindowsKeys.typedChar(KeyEvent.KEYCODE_A, KeyEvent.META_CAPS_LOCK_ON or KeyEvent.META_SHIFT_ON))
    assertEquals('@', WindowsKeys.typedChar(KeyEvent.KEYCODE_2, KeyEvent.META_SHIFT_ON))
    assertEquals('"', WindowsKeys.typedChar(KeyEvent.KEYCODE_APOSTROPHE, KeyEvent.META_SHIFT_ON))
    assertEquals('7', WindowsKeys.typedChar(KeyEvent.KEYCODE_NUMPAD_7, KeyEvent.META_NUM_LOCK_ON))
    assertNull(WindowsKeys.typedChar(KeyEvent.KEYCODE_NUMPAD_7, 0))
    assertNull(WindowsKeys.typedChar(KeyEvent.KEYCODE_A, KeyEvent.META_CTRL_ON))
    assertNull(WindowsKeys.typedChar(KeyEvent.KEYCODE_TAB, 0))
  }
}
