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
package io.github.aaron_gh.sandfly.screenreader.sandflyai

import android.view.KeyEvent
import io.github.aaron_gh.sandfly.utils.output.OutputMirror
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ProHooksTest {
  private val seen = mutableListOf<String>()

  @After
  fun tearDown() {
    ProHooks.keyInterceptor = null
    ProHooks.commandInterceptor = null
    ProHooks.gesturesActElsewhere = null
    OutputMirror.listener = null
    // Ends any press a test left taken.
    ProHooks.interceptKey(up(KeyEvent.KEYCODE_VOLUME_DOWN))
    ProHooks.interceptKey(up(KeyEvent.KEYCODE_VOLUME_UP))
  }

  private fun down(code: Int, repeat: Int = 0) =
    KeyEvent(0L, 0L, KeyEvent.ACTION_DOWN, code, repeat)

  private fun up(code: Int) = KeyEvent(0L, 0L, KeyEvent.ACTION_UP, code, 0)

  private fun takeAll() {
    ProHooks.keyInterceptor = { event ->
      seen += "${event.action}/${event.repeatCount}"
      true
    }
  }

  @Test
  fun interceptorSetDuringPress_upStaysWithSandFly() {
    assertFalse(ProHooks.interceptKey(down(KeyEvent.KEYCODE_VOLUME_DOWN)))
    takeAll()
    assertFalse(ProHooks.interceptKey(down(KeyEvent.KEYCODE_VOLUME_DOWN, repeat = 1)))
    assertFalse(ProHooks.interceptKey(up(KeyEvent.KEYCODE_VOLUME_DOWN)))
    assertTrue(seen.isEmpty())
  }

  @Test
  fun interceptorRemovedDuringPress_upTakenFromSandFly() {
    takeAll()
    assertTrue(ProHooks.interceptKey(down(KeyEvent.KEYCODE_VOLUME_DOWN)))
    ProHooks.keyInterceptor = null
    assertTrue(ProHooks.interceptKey(down(KeyEvent.KEYCODE_VOLUME_DOWN, repeat = 1)))
    assertTrue(ProHooks.interceptKey(up(KeyEvent.KEYCODE_VOLUME_DOWN)))
    // The next press goes to SandFly.
    assertFalse(ProHooks.interceptKey(down(KeyEvent.KEYCODE_VOLUME_DOWN)))
    assertFalse(ProHooks.interceptKey(up(KeyEvent.KEYCODE_VOLUME_DOWN)))
  }

  @Test
  fun interceptorThatTookDown_getsUpWhateverItReturns() {
    var take = true
    ProHooks.keyInterceptor = { event ->
      seen += "${event.action}"
      take
    }
    assertTrue(ProHooks.interceptKey(down(KeyEvent.KEYCODE_A)))
    take = false
    assertTrue(ProHooks.interceptKey(up(KeyEvent.KEYCODE_A)))
    assertEquals(listOf("${KeyEvent.ACTION_DOWN}", "${KeyEvent.ACTION_UP}"), seen)
  }

  @Test
  fun keyTakenBefore_upStillReachesInterceptor() {
    takeAll()
    assertTrue(ProHooks.interceptKey(down(KeyEvent.KEYCODE_VOLUME_DOWN)))
    // Touch lock takes the up of both volume keys after unlocking.
    ProHooks.onKeyTakenBefore(up(KeyEvent.KEYCODE_VOLUME_UP))
    ProHooks.onKeyTakenBefore(up(KeyEvent.KEYCODE_VOLUME_DOWN))
    assertEquals(listOf("${KeyEvent.ACTION_DOWN}/0", "${KeyEvent.ACTION_UP}/0"), seen)
    // The press ended: the next up isn't the interceptor's.
    ProHooks.keyInterceptor = null
    assertFalse(ProHooks.interceptKey(up(KeyEvent.KEYCODE_VOLUME_DOWN)))
  }

  @Test
  fun automatedCommand_flaggedOnlyWhileIntercepted() {
    val flags = mutableListOf<Boolean>()
    ProHooks.commandInterceptor = { _ ->
      flags += ProHooks.isAutomatedCommand()
      false
    }
    assertFalse(ProHooks.interceptAutomatedCommand("NEXT"))
    assertFalse(ProHooks.interceptCommand("NEXT"))
    assertEquals(listOf(true, false), flags)
    assertFalse(ProHooks.isAutomatedCommand())
  }

  @Test
  fun mirroredSpeech_isCopy() {
    var received: CharSequence? = null
    OutputMirror.listener =
      object : OutputMirror.Listener {
        override fun onSpeech(text: CharSequence, queueMode: Int, flags: Int) {
          received = text
        }
      }
    val text = StringBuilder("one")
    OutputMirror.speech(text, 0, 0)
    text.append(" two")
    assertEquals("one", received.toString())
  }

  @Test
  fun gesturesActElsewhere_onlyWhileTheHookSaysSo() {
    assertFalse(ProHooks.doGesturesActElsewhere())
    var elsewhere = true
    ProHooks.gesturesActElsewhere = { elsewhere }
    assertTrue(ProHooks.doGesturesActElsewhere())
    elsewhere = false
    assertFalse(ProHooks.doGesturesActElsewhere())
  }
}
