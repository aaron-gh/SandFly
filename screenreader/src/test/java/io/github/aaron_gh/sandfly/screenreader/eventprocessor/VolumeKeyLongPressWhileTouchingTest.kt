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
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class VolumeKeyLongPressWhileTouchingTest {
  /** What happened, in order: "run X", "up", "down". */
  private val log = mutableListOf<String>()
  private var now = 0L
  private var taskAt = -1L
  private var task: Runnable? = null
  private var touching = true
  private var canUse = true

  private val timer =
    object : VolumeKeyPresses.Timer {
      override fun schedule(delayMs: Long, task: Runnable) {
        taskAt = now + delayMs
        this@VolumeKeyLongPressWhileTouchingTest.task = task
      }

      override fun cancel() {
        task = null
      }
    }

  private lateinit var presses: VolumeKeyLongPressWhileTouching

  @Before
  fun setUp() {
    presses =
      VolumeKeyLongPressWhileTouching(
        timer,
        object : VolumeKeyLongPressWhileTouching.Callbacks {
          override fun touching() = this@VolumeKeyLongPressWhileTouchingTest.touching

          override fun perform(command: String) {
            log += "run $command"
          }

          override fun shortPress(keyCode: Int) {
            log += if (keyCode == KEYCODE_VOLUME_UP) "up" else "down"
          }
        },
      )
    presses.setCommands(up = "FASTER", down = null, longPressMs = 400)
  }

  /** Moves the clock on by [ms], running the timer's task when it comes due. */
  private fun advance(ms: Long) {
    val end = now + ms
    val due = task
    if (due != null && taskAt <= end) {
      now = taskAt
      task = null
      due.run()
    }
    now = end
  }

  private fun down(key: Int, repeated: Boolean = false): Boolean {
    presses.onKeyState(key, down = true)
    return presses.onKeyDown(key, repeated) { canUse }
  }

  private fun up(key: Int): Boolean {
    presses.onKeyState(key, down = false)
    return presses.onKeyUp(key)
  }

  @Test
  fun longPress_runsCommandOnce_keepsRepeatsAndRelease() {
    assertTrue(down(KEYCODE_VOLUME_UP))
    advance(400)
    assertTrue(down(KEYCODE_VOLUME_UP, repeated = true))
    advance(1000)
    assertTrue(down(KEYCODE_VOLUME_UP, repeated = true))
    assertTrue(up(KEYCODE_VOLUME_UP))

    assertEquals(listOf("run FASTER"), log)
  }

  @Test
  fun shortPress_changesVolumeOnRelease() {
    assertTrue(down(KEYCODE_VOLUME_UP))
    advance(200)
    assertTrue(log.isEmpty())
    assertTrue(up(KEYCODE_VOLUME_UP))

    assertEquals(listOf("up"), log)
  }

  @Test
  fun keyWithoutCommand_isLeftToTheVolumeChange() {
    assertFalse(down(KEYCODE_VOLUME_DOWN))
    advance(1000)
    assertFalse(up(KEYCODE_VOLUME_DOWN))

    assertTrue(log.isEmpty())
  }

  @Test
  fun noFingerOnScreen_pressIsLeftAlone() {
    touching = false

    assertFalse(down(KEYCODE_VOLUME_UP))
    advance(1000)
    assertFalse(up(KEYCODE_VOLUME_UP))

    assertTrue(log.isEmpty())
  }

  @Test
  fun notUsable_pressIsLeftAlone() {
    canUse = false

    assertFalse(down(KEYCODE_VOLUME_UP))
    advance(1000)
    assertFalse(up(KEYCODE_VOLUME_UP))

    assertTrue(log.isEmpty())
  }

  @Test
  fun fingerLiftedBeforeLongPress_releaseChangesVolume() {
    assertTrue(down(KEYCODE_VOLUME_UP))
    touching = false
    advance(1000)
    assertTrue(up(KEYCODE_VOLUME_UP))

    assertEquals(listOf("up"), log)
  }

  @Test
  fun bothVolumeKeys_secondPassesAndFirstRunsNothing() {
    presses.setCommands(up = "FASTER", down = "SLOWER", longPressMs = 400)

    assertTrue(down(KEYCODE_VOLUME_UP))
    advance(100)
    assertFalse(down(KEYCODE_VOLUME_DOWN))
    advance(1000)
    assertTrue(up(KEYCODE_VOLUME_UP))
    assertFalse(up(KEYCODE_VOLUME_DOWN))

    assertTrue(log.isEmpty())
  }

  @Test
  fun otherKeyAlreadyHeld_pressPasses() {
    presses.onKeyState(KEYCODE_VOLUME_DOWN, down = true)

    assertFalse(down(KEYCODE_VOLUME_UP))
    advance(1000)

    assertTrue(log.isEmpty())
  }

  @Test
  fun cancel_forgetsThePress() {
    assertTrue(down(KEYCODE_VOLUME_UP))
    presses.cancel()
    advance(1000)
    assertFalse(up(KEYCODE_VOLUME_UP))

    assertTrue(log.isEmpty())
  }

  @Test
  fun releaseLost_nextPressStartsAgain() {
    assertTrue(down(KEYCODE_VOLUME_UP))
    advance(500)
    assertTrue(down(KEYCODE_VOLUME_UP))
    advance(500)
    assertTrue(up(KEYCODE_VOLUME_UP))

    assertEquals(listOf("run FASTER", "run FASTER"), log)
  }

  @Test
  fun noCommands_unused() {
    presses.setCommands(up = null, down = null, longPressMs = 400)

    assertFalse(presses.isUsed)
    assertFalse(down(KEYCODE_VOLUME_UP))
  }
}
