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
import com.google.android.accessibility.talkback.keyboard.KeyFocusSync.Kind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Which keys passed to an app first give input focus to the item with accessibility focus. */
class KeyFocusSyncTest {
  @Test
  fun arrowsPagesAndTabMoveFocus() {
    for (key in
      listOf(
        KeyEvent.KEYCODE_DPAD_UP,
        KeyEvent.KEYCODE_DPAD_DOWN,
        KeyEvent.KEYCODE_DPAD_LEFT,
        KeyEvent.KEYCODE_DPAD_RIGHT,
        KeyEvent.KEYCODE_PAGE_UP,
        KeyEvent.KEYCODE_PAGE_DOWN,
        KeyEvent.KEYCODE_MOVE_HOME,
        KeyEvent.KEYCODE_MOVE_END,
        KeyEvent.KEYCODE_TAB,
      )) {
      assertEquals(Kind.MOVE, KeyFocusSync.kindOf(key, 0))
    }
  }

  @Test
  fun shiftTabMovesFocus() {
    val shift = KeyEvent.META_SHIFT_ON or KeyEvent.META_SHIFT_LEFT_ON
    assertEquals(Kind.MOVE, KeyFocusSync.kindOf(KeyEvent.KEYCODE_TAB, shift))
  }

  @Test
  fun enterActivates() {
    for (key in
      listOf(KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER, KeyEvent.KEYCODE_DPAD_CENTER)) {
      assertEquals(Kind.ACTIVATE, KeyFocusSync.kindOf(key, 0))
    }
  }

  @Test
  fun capsLockAndNumLockAreNotModifiers() {
    val locks = KeyEvent.META_CAPS_LOCK_ON or KeyEvent.META_NUM_LOCK_ON
    assertEquals(Kind.MOVE, KeyFocusSync.kindOf(KeyEvent.KEYCODE_DPAD_DOWN, locks))
    assertEquals(Kind.ACTIVATE, KeyFocusSync.kindOf(KeyEvent.KEYCODE_ENTER, locks))
  }

  @Test
  fun keysWithModifiersAreLeftAlone() {
    val modifiers =
      listOf(
        KeyEvent.META_SHIFT_ON,
        KeyEvent.META_ALT_ON,
        KeyEvent.META_CTRL_ON,
        KeyEvent.META_META_ON,
        KeyEvent.META_SYM_ON,
        KeyEvent.META_FUNCTION_ON,
      )
    for (meta in modifiers) {
      assertNull(KeyFocusSync.kindOf(KeyEvent.KEYCODE_DPAD_DOWN, meta))
      assertNull(KeyFocusSync.kindOf(KeyEvent.KEYCODE_ENTER, meta))
    }
    assertNull(KeyFocusSync.kindOf(KeyEvent.KEYCODE_TAB, KeyEvent.META_ALT_ON))
    assertNull(KeyFocusSync.kindOf(KeyEvent.KEYCODE_TAB, KeyEvent.META_CTRL_ON))
  }

  @Test
  fun otherKeysAreLeftAlone() {
    for (key in
      listOf(KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_A, KeyEvent.KEYCODE_ESCAPE, KeyEvent.KEYCODE_DEL)) {
      assertNull(KeyFocusSync.kindOf(key, 0))
    }
  }
}
