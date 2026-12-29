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

import android.view.KeyEvent
import io.github.aaron_gh.sandfly.utils.input.LatchedKeyModifiers
import io.github.aaron_gh.sandfly.screenreader.R
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class KeyPressesTest {
  private val context = RuntimeEnvironment.getApplication()

  @After
  fun clear() {
    LatchedKeyModifiers.clear()
  }

  @Test
  fun keysParseWithTheirModifiers() {
    assertEquals(KeyPresses.Key(KeyEvent.KEYCODE_TAB, 0), KeyPresses.parse("TAB"))
    val shiftTab = KeyPresses.parse("SHIFT+TAB")!!
    assertEquals(KeyEvent.KEYCODE_TAB, shiftTab.keyCode)
    assertTrue(shiftTab.metaState and KeyEvent.META_SHIFT_ON != 0)
    val controlC = KeyPresses.parse("ctrl+c")!!
    assertEquals(KeyEvent.KEYCODE_C, controlC.keyCode)
    assertTrue(controlC.metaState and KeyEvent.META_CTRL_ON != 0)
    assertNull(KeyPresses.parse("CTRL"))
    assertNull(KeyPresses.parse("HYPER+TAB"))
    assertNull(KeyPresses.parse("NOT_A_KEY"))
    assertNull(KeyPresses.parse("TAB+"))
  }

  @Test
  fun everyKeyboardKeysValueIsHandled() {
    val values =
      listOf(
        R.string.shortcut_value_press_key_tab,
        R.string.shortcut_value_press_key_shift_tab,
        R.string.shortcut_value_press_key_escape,
        R.string.shortcut_value_press_key_enter,
        R.string.shortcut_value_press_key_up,
        R.string.shortcut_value_press_key_down,
        R.string.shortcut_value_press_key_left,
        R.string.shortcut_value_press_key_right,
        R.string.shortcut_value_press_key_home,
        R.string.shortcut_value_press_key_end,
        R.string.shortcut_value_press_key_page_up,
        R.string.shortcut_value_press_key_page_down,
        R.string.shortcut_value_press_key_forward_delete,
      )
    for (id in values) {
      val value = context.getString(id)
      assertTrue(value, KeyPresses.handles(value))
      assertTrue(value, KeyPresses.parse(value.removePrefix(KeyPresses.PRESS_PREFIX)) != null)
    }
    assertTrue(KeyPresses.handles(context.getString(R.string.shortcut_value_key_modifier_control)))
    for (number in 1..12) {
      assertTrue(KeyPresses.parse("F$number") != null)
    }
  }

  @Test
  fun lettersOfTypedCellsHaveTheirKeys() {
    assertEquals("C", LatchedKeyModifiers.letterOf(0b1001))
    assertEquals("Z", LatchedKeyModifiers.letterOf(0b110101))
    assertEquals("A", LatchedKeyModifiers.letterOf(0b1000001))
    assertTrue(LatchedKeyModifiers.isCapital(0b1000001))
    assertNull(LatchedKeyModifiers.letterOf(0b111111))
  }

  @Test
  fun modifiersStayOnUntilTheNextKey() {
    LatchedKeyModifiers.toggle(KeyEvent.META_CTRL_ON)
    assertEquals(KeyEvent.META_CTRL_ON, LatchedKeyModifiers.get())
    assertEquals(KeyEvent.META_CTRL_ON, LatchedKeyModifiers.take())
    assertEquals(0, LatchedKeyModifiers.get())
  }
}
