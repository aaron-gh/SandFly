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

package io.github.aaron_gh.sandfly.screenreader.eventprocessor

import android.view.KeyEvent.KEYCODE_VOLUME_DOWN
import android.view.KeyEvent.KEYCODE_VOLUME_UP
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class VolumeKeysTogetherTest {
  private val ran = mutableListOf<String>()
  private var canUse = true
  private var asked = 0
  private var locked = false

  private val together =
    VolumeKeysTogether(
      object : VolumeKeysTogether.Callbacks {
        override fun perform(command: String) {
          ran += command
        }
      }
    )

  /** A first press of [keyCode] at [time], as the service gives it: state first, then the event. */
  private fun down(keyCode: Int, time: Long): Boolean {
    together.onKeyState(keyCode, true, time)
    return together.onKeyEvent(keyCode, true, false, time, locked = { locked }) {
      asked++
      canUse
    }
  }

  private fun repeat(keyCode: Int, time: Long): Boolean =
    together.onKeyEvent(keyCode, true, true, time) { canUse }

  private fun up(keyCode: Int, time: Long): Boolean {
    together.onKeyState(keyCode, false, time)
    return together.onKeyEvent(keyCode, false, false, time) { canUse }
  }

  @Test
  fun unassigned_takesNothing() {
    assertFalse(down(KEYCODE_VOLUME_UP, 0))
    assertFalse(down(KEYCODE_VOLUME_DOWN, 50))
    assertFalse(up(KEYCODE_VOLUME_UP, 200))
    assertFalse(up(KEYCODE_VOLUME_DOWN, 210))
    assertEquals(0, asked)
    assertTrue(ran.isEmpty())
  }

  @Test
  fun quickPress_takesSecondKeyAndBothReleases_runsOnFirstRelease() {
    together.setCommand("TOGGLE_TOUCH_LOCK")
    // The first key goes where it goes; only the second shows the keys are together.
    assertFalse(down(KEYCODE_VOLUME_UP, 0))
    assertTrue(down(KEYCODE_VOLUME_DOWN, 80))
    assertTrue(repeat(KEYCODE_VOLUME_UP, 400))
    assertTrue(ran.isEmpty())
    assertTrue(up(KEYCODE_VOLUME_DOWN, 500))
    assertEquals(listOf("TOGGLE_TOUCH_LOCK"), ran)
    assertTrue(up(KEYCODE_VOLUME_UP, 520))
    assertEquals(listOf("TOGGLE_TOUCH_LOCK"), ran)
    // The next presses are ordinary again.
    assertFalse(down(KEYCODE_VOLUME_UP, 2000))
    assertFalse(up(KEYCODE_VOLUME_UP, 2100))
  }

  @Test
  fun secondKeyLate_isOrdinaryPress() {
    together.setCommand("TOGGLE_TOUCH_LOCK")
    assertFalse(down(KEYCODE_VOLUME_UP, 0))
    assertFalse(down(KEYCODE_VOLUME_DOWN, VolumeKeysTogether.TOGETHER_MS + 1))
    assertFalse(up(KEYCODE_VOLUME_DOWN, 600))
    assertFalse(up(KEYCODE_VOLUME_UP, 650))
    assertEquals(0, asked)
    assertTrue(ran.isEmpty())
  }

  @Test
  fun heldForAccessibilityShortcut_runsNothing_keepsReleases() {
    together.setCommand("TOGGLE_TOUCH_LOCK")
    assertFalse(down(KEYCODE_VOLUME_DOWN, 0))
    assertTrue(down(KEYCODE_VOLUME_UP, 30))
    assertTrue(up(KEYCODE_VOLUME_UP, 30 + 3000))
    assertTrue(up(KEYCODE_VOLUME_DOWN, 30 + 3010))
    assertTrue(ran.isEmpty())
  }

  @Test
  fun notAllowed_passesOn() {
    together.setCommand("TOGGLE_TOUCH_LOCK")
    canUse = false
    assertFalse(down(KEYCODE_VOLUME_UP, 0))
    assertFalse(down(KEYCODE_VOLUME_DOWN, 50))
    assertEquals(1, asked)
    assertFalse(up(KEYCODE_VOLUME_DOWN, 200))
    assertFalse(up(KEYCODE_VOLUME_UP, 210))
    assertTrue(ran.isEmpty())
  }

  @Test
  fun lostRelease_newPressStartsOver() {
    together.setCommand("TOGGLE_TOUCH_LOCK")
    down(KEYCODE_VOLUME_UP, 0)
    assertTrue(down(KEYCODE_VOLUME_DOWN, 50))
    up(KEYCODE_VOLUME_DOWN, 200)
    assertEquals(1, ran.size)
    // Volume up's release never came; its next press is an ordinary one.
    assertFalse(down(KEYCODE_VOLUME_UP, 5000))
    assertFalse(up(KEYCODE_VOLUME_UP, 5100))
    assertEquals(1, ran.size)
  }

  @Test
  fun screenOff_forgetsKeysDown() {
    together.setCommand("TOGGLE_TOUCH_LOCK")
    down(KEYCODE_VOLUME_UP, 0)
    together.forget()
    // Volume up's release was lost with the screen off; down alone is no pair.
    assertFalse(down(KEYCODE_VOLUME_DOWN, 100))
    assertEquals(0, asked)
  }

  @Test
  fun commandRemovedWhileHeld_keysStayTakenUntilReleased() {
    together.setCommand("TOGGLE_TOUCH_LOCK")
    down(KEYCODE_VOLUME_UP, 0)
    assertTrue(down(KEYCODE_VOLUME_DOWN, 40))
    together.setCommand(null)
    assertTrue(up(KEYCODE_VOLUME_UP, 100))
    assertTrue(up(KEYCODE_VOLUME_DOWN, 110))
    assertEquals(listOf("TOGGLE_TOUCH_LOCK"), ran)
  }

  /** Presses both keys together and releases them. Returns whether the second press was taken. */
  private fun pressBoth(start: Long): Boolean {
    down(KEYCODE_VOLUME_UP, start)
    val taken = down(KEYCODE_VOLUME_DOWN, start + 50)
    up(KEYCODE_VOLUME_DOWN, start + 200)
    up(KEYCODE_VOLUME_UP, start + 210)
    return taken
  }

  @Test
  fun locked_runsLockedCommand_unlockedRunsNormalOne() {
    together.setCommand("TOGGLE_TOUCH_LOCK", "READ_FROM_TOP")
    locked = true
    assertTrue(pressBoth(0))
    locked = false
    assertTrue(pressBoth(1000))
    assertEquals(listOf("READ_FROM_TOP", "TOGGLE_TOUCH_LOCK"), ran)
  }

  @Test
  fun locked_noLockedCommandOfItsOwn_runsNormalOne() {
    together.setCommand("TOGGLE_TOUCH_LOCK")
    locked = true
    assertTrue(pressBoth(0))
    assertEquals(listOf("TOGGLE_TOUCH_LOCK"), ran)
  }

  @Test
  fun lockedCommandOnly_unlocked_takesNothingAndAsksNothing() {
    together.setCommand(null, "READ_FROM_TOP")
    assertTrue(together.isUsed)
    assertFalse(pressBoth(0))
    assertEquals(0, asked)
    locked = true
    assertTrue(pressBoth(1000))
    assertEquals(listOf("READ_FROM_TOP"), ran)
  }

  @Test
  fun deviceUnlockedWhileHeld_runsCommandChosenAtSecondPress() {
    together.setCommand("TOGGLE_TOUCH_LOCK", "READ_FROM_TOP")
    locked = true
    down(KEYCODE_VOLUME_UP, 0)
    assertTrue(down(KEYCODE_VOLUME_DOWN, 50))
    locked = false
    up(KEYCODE_VOLUME_DOWN, 200)
    up(KEYCODE_VOLUME_UP, 210)
    assertEquals(listOf("READ_FROM_TOP"), ran)
  }
}
