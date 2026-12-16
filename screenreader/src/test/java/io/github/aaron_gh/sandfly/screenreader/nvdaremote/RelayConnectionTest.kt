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

import android.os.Handler
import android.os.Looper
import io.github.aaron_gh.sandfly.screenreader.nvdaremote.NvdaProtocol.Message
import io.github.aaron_gh.sandfly.screenreader.nvdaremote.RelayConnection.State
import java.time.Duration
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RelayConnectionTest {
  private class FakeTransport(val listener: RelayTransport.Listener) : RelayTransport {
    val sent = mutableListOf<String>()
    var started = false
    var closed = false

    override fun start() {
      started = true
    }

    override fun send(line: String, droppable: Boolean): Boolean {
      sent += line
      return true
    }

    override fun close() {
      closed = true
    }

    fun open() = listener.onOpen(this)

    fun receive(line: String) = listener.onMessage(this, NvdaProtocol.decode(line)!!)

    fun drop() = listener.onClosed(this, "dropped")
  }

  private val transports = mutableListOf<FakeTransport>()
  private val states = mutableListOf<State>()
  private val messages = mutableListOf<Message>()
  private val serverErrors = mutableListOf<String>()
  private val untrusted = mutableListOf<String>()

  private val connection =
    RelayConnection(
      Handler(Looper.getMainLooper()),
      "key",
      NvdaProtocol.Role.CONTROLLED,
      { listener -> FakeTransport(listener).also { transports += it } },
      object : RelayConnection.Events {
        override fun onStateChanged(state: State) {
          states += state
        }

        override fun onMessage(message: Message) {
          messages += message
        }

        override fun onUntrusted(fingerprint: String) {
          untrusted += fingerprint
        }

        override fun onServerError(code: String) {
          serverErrors += code
        }
      },
      ReconnectBackoff { 1.0 },
    )

  private fun idle() = shadowOf(Looper.getMainLooper()).idle()

  private fun idleFor(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

  private fun join(transport: FakeTransport) {
    transport.open()
    transport.receive("""{"type":"channel_joined","channel":"key","clients":[]}""")
    idle()
  }

  @Test
  fun sendsVersionAndJoinWhenOpen() {
    connection.start()
    val first = transports.single()
    assertTrue(first.started)
    first.open()
    idle()
    assertEquals("protocol_version", JSONObject(first.sent[0]).getString("type"))
    assertEquals("join", JSONObject(first.sent[1]).getString("type"))
    assertEquals("slave", JSONObject(first.sent[1]).getString("connection_type"))
    assertEquals(State.CONNECTING, connection.state)
    first.receive("""{"type":"channel_joined","channel":"key","clients":[]}""")
    idle()
    assertEquals(State.JOINED, connection.state)
  }

  @Test
  fun reconnectsAfterDropWithBackoff() {
    connection.start()
    join(transports[0])
    transports[0].drop()
    idle()
    assertEquals(State.RECONNECTING, connection.state)
    assertEquals(1, transports.size)
    idleFor(ReconnectBackoff.INITIAL_MS)
    assertEquals(2, transports.size)
    assertTrue(transports[1].started)
  }

  @Test
  fun callbacksOfAReplacedTransportAreIgnored() {
    connection.start()
    join(transports[0])
    // The network changed: a new connection replaces the first.
    connection.reconnectNow()
    assertTrue(transports[0].closed)
    join(transports[1])
    assertEquals(State.JOINED, connection.state)
    // The first transport's reader ends late, and still sends what it had read.
    transports[0].receive("""{"type":"cancel","origin":1}""")
    transports[0].drop()
    idleFor(ReconnectBackoff.MAX_MS)
    assertEquals(State.JOINED, connection.state)
    assertEquals(2, transports.size)
    assertFalse(transports[1].closed)
    assertFalse(messages.any { it is Message.Cancel })
  }

  @Test
  fun callbacksAfterStopAreIgnored() {
    connection.start()
    join(transports[0])
    connection.stop()
    assertTrue(transports[0].closed)
    transports[0].drop()
    idleFor(ReconnectBackoff.MAX_MS)
    assertEquals(State.STOPPED, connection.state)
    assertEquals(1, transports.size)
  }

  @Test
  fun serverErrorStopsTheConnection() {
    connection.start()
    join(transports[0])
    transports[0].receive("""{"type":"error","error":"invalid_parameters"}""")
    idle()
    assertEquals(listOf("invalid_parameters"), serverErrors)
    assertEquals(State.STOPPED, connection.state)
    assertTrue(transports[0].closed)
  }

  @Test
  fun errorFromAnotherClientDoesNotStopTheConnection() {
    connection.start()
    join(transports[0])
    transports[0].receive("""{"type":"error","error":"x","origin":4}""")
    idle()
    assertEquals(State.JOINED, connection.state)
    assertTrue(serverErrors.isEmpty())
    assertFalse(transports[0].closed)
  }

  @Test
  fun untrustedCertificateStopsWithoutReconnecting() {
    connection.start()
    transports[0].listener.onUntrusted(transports[0], "ab")
    transports[0].drop()
    idleFor(ReconnectBackoff.MAX_MS)
    assertEquals(listOf("ab"), untrusted)
    assertEquals(State.STOPPED, connection.state)
    assertEquals(1, transports.size)
  }

  @Test
  fun sendsOnlyWhileJoined() {
    connection.start()
    assertFalse(connection.send("x", droppable = true))
    join(transports[0])
    assertTrue(connection.send("x", droppable = true))
  }

  @Test
  fun backoffDoublesUpToFiveMinutesWithJitter() {
    val low = ReconnectBackoff { 0.0 }
    assertEquals(500L, low.next())
    assertEquals(1_000L, low.next())
    assertEquals(2_000L, low.next())
    val high = ReconnectBackoff { 1.0 }
    var last = 0L
    repeat(40) { last = high.next() }
    assertEquals(ReconnectBackoff.MAX_MS, last)
    high.reset()
    assertEquals(ReconnectBackoff.INITIAL_MS, high.next())
    val any = ReconnectBackoff()
    repeat(30) {
      val wait = any.next()
      assertTrue(wait in 500L..ReconnectBackoff.MAX_MS)
    }
  }
}
