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

import android.os.NetworkOnMainThreadException
import java.io.Closeable
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TlsRelayTransportTest {
  private class Socket(private val failure: RuntimeException? = null) : Closeable {
    var closes = 0

    override fun close() {
      closes++
      failure?.let { throw it }
    }
  }

  @Test
  fun socketClosedOnTheMainThreadIsClosedOnAnotherThread() {
    val socket = Socket()
    val queued = mutableListOf<Runnable>()
    TlsRelayTransport.closeSocket(socket, onMainThread = true, run = { queued += it })
    assertEquals(0, socket.closes)
    assertEquals(1, queued.size)
    queued.single().run()
    assertEquals(1, socket.closes)
  }

  @Test
  fun socketClosedOnAnotherThreadIsClosedAtOnce() {
    val socket = Socket()
    TlsRelayTransport.closeSocket(socket, onMainThread = false, run = { throw AssertionError() })
    assertEquals(1, socket.closes)
  }

  @Test
  fun runtimeExceptionFromCloseIsCaught() {
    // As Conscrypt's close throws on the main thread (report 1090).
    val socket = Socket(NetworkOnMainThreadException())
    TlsRelayTransport.closeSocket(socket, onMainThread = false)
    assertTrue(socket.closes == 1)
  }
}
