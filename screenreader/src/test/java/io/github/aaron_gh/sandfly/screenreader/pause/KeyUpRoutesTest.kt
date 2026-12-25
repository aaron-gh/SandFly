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

package io.github.aaron_gh.sandfly.screenreader.pause

import android.view.KeyEvent.ACTION_DOWN
import android.view.KeyEvent.ACTION_UP
import android.view.KeyEvent.KEYCODE_VOLUME_DOWN
import io.github.aaron_gh.sandfly.screenreader.pause.KeyUpRoutes.Route
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Checks where key-ups go across pause and resume (SandFly-reports #1164). */
class KeyUpRoutesTest {

  private val routes = KeyUpRoutes()

  private fun down(paused: Boolean, repeat: Int = 0) =
    routes.onKeyEvent(KEYCODE_VOLUME_DOWN, ACTION_DOWN, repeat, paused)

  private fun up(paused: Boolean) = routes.onKeyEvent(KEYCODE_VOLUME_DOWN, ACTION_UP, 0, paused)

  @Test
  fun keyHeldWhenPausedSendsItsKeyUpToKeyCombos() {
    assertNull(down(paused = false))
    routes.onPaused()
    assertEquals(Route.KEY_COMBOS, up(paused = true))
  }

  @Test
  fun lostKeyUpAfterPauseDoesNotTakeTheNextPress() {
    // Volume down long press pauses; its key-up doesn't arrive.
    down(paused = false)
    routes.onPaused()
    // The next press, the long-press resume key, gets its own key-up.
    assertNull(down(paused = true))
    assertNull(up(paused = true))
  }

  @Test
  fun resumeKeyHeldWhenResumedKeepsItsRepeatsAndKeyUp() {
    down(paused = true)
    routes.onResumed(KEYCODE_VOLUME_DOWN)
    assertEquals(Route.CONSUME, down(paused = false, repeat = 1))
    assertEquals(Route.CONSUME, up(paused = false))
    assertNull(down(paused = false))
    assertNull(up(paused = false))
  }

  @Test
  fun lostKeyUpAfterResumeDoesNotTakeTheNextPress() {
    // The held resume key resumes; its key-up doesn't arrive.
    down(paused = true)
    routes.onResumed(KEYCODE_VOLUME_DOWN)
    // The next short press goes to Volume keys as a whole, key-up too.
    assertNull(down(paused = false))
    assertNull(up(paused = false))
  }

  @Test
  fun otherKeyHeldWhenResumedPassesItsKeyUp() {
    down(paused = true)
    routes.onResumed(KeyUpRoutes.NO_KEY)
    assertEquals(Route.PASS, down(paused = false, repeat = 1))
    assertEquals(Route.PASS, up(paused = false))
  }

  @Test
  fun lostKeyUpOfKeyHeldWhenResumedDoesNotTakeTheNextPress() {
    down(paused = true)
    routes.onResumed(KeyUpRoutes.NO_KEY)
    assertNull(down(paused = false))
    assertNull(up(paused = false))
  }

  @Test
  fun consumedKeyUpSetAfterThePressIsKept() {
    assertNull(down(paused = true))
    routes.consumeKeyUp(KEYCODE_VOLUME_DOWN)
    routes.onResumed(KeyUpRoutes.NO_KEY)
    assertEquals(Route.CONSUME, up(paused = false))
  }

  @Test
  fun forgottenKeyHasNoRoute() {
    down(paused = false)
    routes.onPaused()
    routes.forget(KEYCODE_VOLUME_DOWN)
    assertNull(up(paused = true))
  }
}
