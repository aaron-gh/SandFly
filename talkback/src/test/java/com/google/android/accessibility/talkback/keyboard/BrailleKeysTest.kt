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
import com.google.android.accessibility.talkback.keyboard.BrailleKeys.Layout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class BrailleKeysTest {
  @Test
  fun layouts() {
    assertEquals(1, Layout.BOTH_HANDS.dotOf(KeyEvent.KEYCODE_F))
    assertEquals(3, Layout.BOTH_HANDS.dotOf(KeyEvent.KEYCODE_S))
    assertEquals(6, Layout.BOTH_HANDS.dotOf(KeyEvent.KEYCODE_L))
    assertEquals(7, Layout.BOTH_HANDS.dotOf(KeyEvent.KEYCODE_A))
    assertEquals(0, Layout.BOTH_HANDS.dotOf(KeyEvent.KEYCODE_G))
    assertEquals(1, Layout.LEFT_HAND.dotOf(KeyEvent.KEYCODE_Q))
    assertEquals(4, Layout.LEFT_HAND.dotOf(KeyEvent.KEYCODE_A))
    assertEquals(6, Layout.LEFT_HAND.dotOf(KeyEvent.KEYCODE_D))
    assertEquals(0, Layout.LEFT_HAND.dotOf(KeyEvent.KEYCODE_F))
    assertEquals(3, Layout.RIGHT_HAND.dotOf(KeyEvent.KEYCODE_I))
    assertEquals(5, Layout.RIGHT_HAND.dotOf(KeyEvent.KEYCODE_J))
    assertEquals(Layout.RIGHT_HAND, Layout.of("right_hand"))
    assertEquals(Layout.BOTH_HANDS, Layout.of(null))
  }

  @Test
  fun keysTogetherTypeOnTheLastRelease() {
    val keys = BrailleKeys()
    assertEquals(-1, keys.press(1))
    keys.press(2)
    assertTrue(keys.anyHeld)
    assertEquals(0, keys.release(1))
    // Dot 4 pressed while dot 2 is still down joins the cell.
    keys.press(4)
    assertEquals(0, keys.release(2))
    assertEquals("124", BrailleKeys.dotNumbers(keys.release(4)))
    assertFalse(keys.anyHeld)
    // A release of a key pressed before braille input started types nothing.
    assertEquals(0, keys.release(3))
  }

  @Test
  fun oneKeyAtATimeBuildsTheCell() {
    val keys = BrailleKeys(oneAtATime = true)
    assertEquals("1", BrailleKeys.dotNumbers(keys.press(1)))
    assertEquals("13", BrailleKeys.dotNumbers(keys.press(3)))
    // A second press takes the dot away.
    assertEquals("1", BrailleKeys.dotNumbers(keys.press(3)))
    assertEquals(0, keys.release(1))
    keys.press(5)
    assertEquals("15", BrailleKeys.dotNumbers(keys.takePending()))
    assertEquals(0, keys.pending)
    keys.press(2)
    assertTrue(keys.clearPending())
    assertFalse(keys.clearPending())
  }
}
