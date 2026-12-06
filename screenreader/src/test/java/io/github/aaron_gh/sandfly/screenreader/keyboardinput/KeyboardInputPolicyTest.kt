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

package io.github.aaron_gh.sandfly.screenreader.keyboardinput

import android.os.Binder
import android.os.Looper
import android.view.KeyEvent
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class KeyboardInputPolicyTest {
  private val f1 = KeyTarget(keyCodes = setOf(KeyEvent.KEYCODE_F1))
  private val declaration =
    KeyboardInputDeclaration(
      listOf(
        KeyRule(null, null, background = false, keyCodes = null),
        KeyRule(null, "connected", background = true, keyCodes = setOf(KeyEvent.KEYCODE_F1)),
      )
    )

  @After
  fun tearDown() {
    KeyboardInputRequests.clear()
    KeyboardInputRequests.onChanged = null
  }

  @Test
  fun requestWinsOverDeclaration() {
    assertEquals(
      f1,
      KeyboardInputPolicy.appTarget(KeyRequest(f1, background = false), declaration, null, front()),
    )
    assertEquals(
      KeyTarget.NONE,
      KeyboardInputPolicy.appTarget(
        KeyRequest(KeyTarget.NONE, background = false),
        declaration,
        null,
        front(),
      ),
    )
    assertEquals(KeyTarget.ALL, KeyboardInputPolicy.appTarget(null, declaration, null, front()))
  }

  @Test
  fun backgroundNeedsAskingAndAnUnlockedDevice() {
    val back = KeyboardInputPlace(inFront = false, activity = null, deviceLocked = false)
    val backLocked = back.copy(deviceLocked = true)
    val all = KeyRequest(KeyTarget.ALL, background = true)

    assertEquals(
      KeyTarget.NONE,
      KeyboardInputPolicy.appTarget(KeyRequest(KeyTarget.ALL, false), null, null, back),
    )
    assertEquals(KeyTarget.ALL, KeyboardInputPolicy.appTarget(all, null, null, back))
    assertEquals(KeyTarget.NONE, KeyboardInputPolicy.appTarget(all, null, null, backLocked))
    assertEquals(f1, KeyboardInputPolicy.appTarget(null, declaration, "connected", back))
    assertEquals(KeyTarget.NONE, KeyboardInputPolicy.appTarget(null, declaration, null, back))
    // In front, a locked device changes nothing.
    assertEquals(
      KeyTarget.ALL,
      KeyboardInputPolicy.appTarget(all, null, null, front().copy(deviceLocked = true)),
    )
  }

  @Test
  fun requestsAndStatesFollowTheClient() {
    val client = Binder()
    val packages = listOf("com.example.remote")
    val changed = mutableListOf<List<String>>()
    KeyboardInputRequests.onChanged = { changed += it }

    KeyboardInputRequests.setRequest(1000, packages, client, KeyRequest(KeyTarget.ALL, true))
    KeyboardInputRequests.setState(1000, packages, client, "connected")
    KeyboardInputRequests.setState(1000, packages, client, "connected")

    assertEquals(KeyRequest(KeyTarget.ALL, true), KeyboardInputRequests.request("com.example.remote"))
    assertEquals("connected", KeyboardInputRequests.state("com.example.remote"))
    // The same state again is no change; a request is, as it ends the user's hold.
    assertEquals(2, changed.size)

    // A new process passes a new binder, which drops what the old one asked for.
    KeyboardInputRequests.setRequest(1000, packages, Binder(), null)
    shadowOf(Looper.getMainLooper()).idle()

    assertNull(KeyboardInputRequests.request("com.example.remote"))
    assertNull(KeyboardInputRequests.state("com.example.remote"))
  }

  private fun front() = KeyboardInputPlace(inFront = true, activity = null, deviceLocked = false)
}
