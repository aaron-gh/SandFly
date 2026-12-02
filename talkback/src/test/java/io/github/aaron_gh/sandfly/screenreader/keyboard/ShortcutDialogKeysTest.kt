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
import com.google.android.accessibility.talkback.keyboard.ShortcutDialogKeys.Role
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class ShortcutDialogKeysTest {
  private fun role(
    keyCode: Int,
    modifiers: Int = 0,
    resets: Boolean = true,
    records: Boolean = false,
  ) = ShortcutDialogKeys.roleOf(keyCode, modifiers, resets, records)

  @Test
  fun keysAlone_saveClearAndCancel() {
    assertEquals(Role.SAVE, role(KeyEvent.KEYCODE_ENTER))
    assertEquals(Role.CLEAR, role(KeyEvent.KEYCODE_DEL))
    assertEquals(Role.CANCEL, role(KeyEvent.KEYCODE_ESCAPE))
  }

  @Test
  fun ctrlBackspace_resetsOnlyWhereTheDialogResets() {
    assertEquals(Role.RESET, role(KeyEvent.KEYCODE_DEL, KeyEvent.META_CTRL_ON))
    assertNull(role(KeyEvent.KEYCODE_DEL, KeyEvent.META_CTRL_ON, resets = false))
  }

  @Test
  fun withOtherModifiers_recorded() {
    assertNull(role(KeyEvent.KEYCODE_ENTER, KeyEvent.META_ALT_ON))
    assertNull(role(KeyEvent.KEYCODE_ESCAPE, KeyEvent.META_SHIFT_ON))
    assertNull(role(KeyEvent.KEYCODE_DEL, KeyEvent.META_CTRL_ON or KeyEvent.META_ALT_ON))
    // A held SandFly key, such as Insert, is a modifier too.
    assertNull(role(KeyEvent.KEYCODE_ENTER, KeyComboModel.HELD_KEY_MODIFIER))
  }

  @Test
  fun recordingThem_recordsEveryOne() {
    assertNull(role(KeyEvent.KEYCODE_ENTER, records = true))
    assertNull(role(KeyEvent.KEYCODE_DEL, records = true))
    assertNull(role(KeyEvent.KEYCODE_ESCAPE, records = true))
    assertNull(role(KeyEvent.KEYCODE_DEL, KeyEvent.META_CTRL_ON, records = true))
  }

  @Test
  fun otherKeys_recorded() {
    assertNull(role(KeyEvent.KEYCODE_DPAD_LEFT))
    assertNull(role(KeyEvent.KEYCODE_SPACE))
  }

  @Test
  fun isDialogKey_enterBackspaceAndEscapeOnly() {
    assertTrue(ShortcutDialogKeys.isDialogKey(KeyEvent.KEYCODE_ENTER))
    assertTrue(ShortcutDialogKeys.isDialogKey(KeyEvent.KEYCODE_DEL))
    assertTrue(ShortcutDialogKeys.isDialogKey(KeyEvent.KEYCODE_ESCAPE))
    assertFalse(ShortcutDialogKeys.isDialogKey(KeyEvent.KEYCODE_BACK))
    assertFalse(ShortcutDialogKeys.isDialogKey(KeyEvent.KEYCODE_TAB))
  }
}
